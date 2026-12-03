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

- `pool.invoke(task inicial --> MergeSortForkJoin)` --> executa a tarefa e espera que termine.
- `pool.shutdown()` --> impede a submissão de novas tarefas ao pool.

### Merge Sort Parallel with Master-Worker
A principal diferença entre esta versão e a anterior é que, em vez de criar tarefas recursivamente para dividir o array, esta implementação:
1. Divide o array em blocos (chunks).
2. Envia cada bloco para um worker ordenar independentemente.
3. Espera que todos os blocos estejam ordenados.
4. Junta os blocos através de várias fases de merge, também executadas em paralelo.
5. No final, garante que o resultado está no array original.

Técnica chamada ping-pong buffering --> vantagem é não precisarmos de criar um novo array em cada operação de merge. Os dois buffers são reutilizados.

## Quick Sort
Escolha do pivot:
- Hoare Partition Scheme


### Quick Sort whit Master-Worker
O fluxo será:
1. O Master recebe o array.
2. O Master faz partition() e divide o array em duas partes.
3. O Master cria tarefas para as duas partições.
4. Distribui essas tarefas pelos workers através de pool.submit().
5. Os workers executam o QuickSort sequencial nas respetivas partições.
6. O Master espera que todas as tarefas terminem com pool.awaitIdle().

---
## Master-Worker Pool
**Classe responsável por gerir threads e distribuír trabalho.**
A fila onde são colocadas as tasks é uma ***BlockingQueue***, a sua vantagem é que, quando não existem tasks disponíveis, um worker pode ficar à espera sem estar constantemente a verificar se já apareceu trabalho.

Para 8 threads (e por ai...):
```txt
MasterWorkerPool
       |
       |--- worker-0
       |--- worker-1
       |--- worker-2
       |--- worker-3
       |--- worker-4
       |--- worker-5
       |--- worker-6
       |--- worker-7
```

Na implementação Master/Worker, o array é dividido em blocos cujo tamanho é definido pelo cutoff. Cada bloco é submetido a uma fila partilhada de tarefas, sendo ordenado independentemente por um worker através do Merge Sort sequencial. Depois de todos os blocos estarem ordenados, são executadas várias fases de merge em paralelo. Em cada fase, os workers combinam pares de blocos ordenados, duplicando progressivamente o tamanho dos blocos até obter um único array ordenado. O master coordena a distribuição das tarefas e sincroniza as diferentes fases.

## Cutoff and Chunk size
Para avaliar o impacto da granularidade no desempenho dos algoritmos paralelos, foram selecionados os seguintes valores para os parametros `cutoff` e `chunk size`:
```python
[
    256, #(2^8)
    512, #(2^x)
    1024, #(2^8)
    2048, #(2^x)
    4096, #(2^8)
    8192, #(2^x)
    16384, #(2^8)
]
```

A escolha destes valores teve como objetivo analisar diferentes níveis de granularidade, desde blocos pequenos, que originam um maior número de tarefas, até blocos maiores, que reduzem o número de tarefas e o respetivo overhead de gestão.

Foram utilizadas potências de dois para permitir um aumento progressivo e consistente do tamanho dos blocos, facilitando a comparação dos resultados.

Embora ambos os parâmetros controlem a granularidade do trabalho, têm funções distintas: 
- no **Fork/Join**, o `cutoff` determina quando uma tarefa deixa de ser subdividida e passa a executar o algoritmo sequencialmente; 
- no **Master/Worker**, o `chunk size` determina o tamanho dos blocos inicialmente distribuídos pelos workers.

A utilização dos mesmos valores nas duas implementações permite comparar o impacto de níveis de granularidade semelhantes, considerando também as diferenças entre as estratégias de paralelização.

A gama selecionada permite ainda observar o compromisso entre o overhead associado à criação e gestão de tarefas e a utilização dos recursos de processamento disponíveis.