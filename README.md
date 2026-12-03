# ParallelSortingAlgorithms-PPC

## Merge Sort

### Merge Sort Sequential

---
### Merge Sort Parallel with Fork/Join
- todas as threads partilham a mesma memória (shared memory), mas cada tarefa trabalha sobre uma região diferente do array, isto significa que:
    - As threads partilham a mesma memória.
    - Não são criadas cópias do array para cada thread.
    - As tarefas trabalham em intervalos diferentes do mesmo array.
    - Existe sincronização através de join() antes de juntar os resultados.

1. Existe 1 único array principal (arr) e 1 único array auxiliar (aux), partilhados por todas as tasks.
2. Cada task recebe limites (lo e hi) que determinam a parte dos arrays que uma dada thread pode alterar.

**Resumindo:**
    *"The Fork/Join implementation uses a shared memory model. All tasks share the same main array and auxiliary array, avoiding unnecessary memory allocations and copies. However, each task operates on a distinct portion of the arrays, preventing concurrent access conflicts. The parent task waits for both child tasks to finish using join() before merging their results."*

- pool.invoke(task inicial --> MergeSortForkJoin) --> executa a tarefa e espera que termine.
- pool.shutdown() --> impede a submissão de novas tarefas ao pool.

