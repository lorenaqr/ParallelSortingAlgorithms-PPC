package algorithms;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public class MasterWorkerPool implements AutoCloseable {
    private static final Runnable POISON_PILL = () -> {};
    // fila de espera --> Runnable é executado com run()
    private final BlockingQueue<Runnable> queue = new LinkedBlockingQueue<>();
    private final Thread[] workers;
    // mutex
    private final Object idleLock = new Object();
    private final AtomicInteger pending = new AtomicInteger(0);
    private final AtomicReference<Throwable> failure = new AtomicReference<>();

    public MasterWorkerPool(int numWorkers) {
        workers = new Thread[numWorkers];
        for (int i = 0; i < numWorkers; i++) {
            workers[i] = new Thread(this::workerLoop, "worker-" + i);
            workers[i].start();
        }
    }

    public void submit(Runnable task) {
        pending.incrementAndGet();
        queue.add(task);
    }

    public void awaitIdle() throws InterruptedException {
        synchronized (idleLock) {
            while (pending.get() > 0) {
                idleLock.wait();
            }
        }
        Throwable t = failure.getAndSet(null);
        if (t != null) {
            throw new RuntimeException("Uma tarefa falhou num worker", t);
        }
    }

    private void workerLoop() {
        try {
            while (true) {
                // retira a task da queue (se não existir, espera)
                Runnable task = queue.take();
                // sinal que indica que o worker deve parar
                if (task == POISON_PILL) {
                    return;
                }

                try {
                    // executa a task
                    task.run();
                } catch (Throwable t) {
                    failure.compareAndSet(null, t);
                } finally {
                    // informa que a task terminou
                    taskDone();
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void taskDone() {
        if (pending.decrementAndGet() == 0) {
            synchronized (idleLock) {
                idleLock.notifyAll();
            }
        }
    }

    @Override
    public void close() {
        for (int i = 0; i < workers.length; i++) {
            queue.add(POISON_PILL);
        }

        for (Thread w : workers) {
            try {
                w.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
