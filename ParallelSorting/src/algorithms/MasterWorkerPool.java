package algorithms;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.atomic.AtomicReference;

public class MasterWorkerPool implements AutoCloseable {
    private static final Runnable POISON_PILL = () -> {};

    private final BlockingQueue<Runnable> queue = new LinkedBlockingDeque<>();
    private final Thread[] workers;

    private final Object idleLock = new Object();
    private int pending = 0; // Tarefas submetidas e ainda não concluídas

    private final AtomicReference<Throwable> failure = new AtomicReference<>();

    public MasterWorkerPool(int numWorkers){
        workers = new Thread[numWorkers];
        for(int i = 0; i < numWorkers; i++){
            workers[i] = new Thread(this::workerLoop, "worker-" + i);
            workers[i].start();
        }
    }

    public void submit(Runnable task){
        synchronized (idleLock){
            pending++;
        }
        queue.add(task);
    }

    public void awaitIdle() throws InterruptedException{
        synchronized (idleLock){
            while(pending > 0) {
                idleLock.wait();
            }
        }
        Throwable t = failure.getAndSet(null);
        if(t != null){
            throw new RuntimeException("Uma tarefa falhou num worker", t);
        }
    }

    private void workerLoop(){
        try{
            while(true){
                Runnable task = queue.take();
                if(task == POISON_PILL){
                    return; //fim de trabalho
                }

                try{
                    task.run();
                } catch (Throwable t){
                    failure.compareAndSet(null, t);
                } finally {
                    taskDone();
                }
            }
        } catch (InterruptedException e){
            Thread.currentThread().interrupt();
        }
    }

    private void taskDone(){
        synchronized (idleLock){
            if(--pending == 0){
                idleLock.notifyAll();
            }
        }
    }

    @Override
    public void close(){
        for(int i = 0; i < workers.length; i ++){
            queue.add(POISON_PILL);
        }

        for(Thread w : workers){
            try{
                w.join();
            } catch (InterruptedException e){
                Thread.currentThread().interrupt();
            }
        }
    }
}
