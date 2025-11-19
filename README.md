# Algoritmos y Teoría de Grafos en Stack Reactivo (Spring Boot + Neo4j)

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=flat-square&logo=java&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2.5-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Neo4j](https://img.shields.io/badge/Neo4j-Aura_DB-008CC1?style=flat-square&logo=neo4j&logoColor=white)
![Paradigm](https://img.shields.io/badge/Paradigm-Reactive_%26_Blocking-blueviolet?style=flat-square)

## Descripción del Proyecto

Este proyecto es una implementación backend diseñada para resolver problemas complejos de **teoría de grafos** y **optimización combinatoria**. Utiliza un modelo de dominio real basado en películas y actores (similar al grafo social de Hollywood).

El núcleo del proyecto reside en la implementación manual ("from scratch") de **6 algoritmos fundamentales** de las ciencias de la computación, expuestos a través de una API REST reactiva. El sistema demuestra cómo integrar algoritmos intensivos en CPU dentro de una arquitectura no bloqueante.

## Arquitectura y Tecnologías

La elección del stack tecnológico responde a la necesidad de manejar datos altamente conectados de manera eficiente y moderna.

| Tecnología | Justificación Técnica |
| :--- | :--- |
| **Java 17** | Lenguaje base robusto y tipado estáticamente. |
| **Spring Boot (WebFlux)** | Framework para construir una API **No-Bloqueante**. Se utiliza `Project Reactor` (`Mono`, `Flux`) para el manejo de flujos de datos asíncronos. |
| **Neo4j Aura (Cloud)** | Base de datos nativa de grafos. Permite modelar relaciones complejas (`CO_ACTED_WITH`) de forma natural y eficiente, superando a las bases relacionales en consultas de profundidad variable. |
| **Maven** | Gestión de dependencias y ciclo de vida del proyecto. |

### El Desafío de Ingeniería: Puente Reactivo-Bloqueante

Uno de los mayores desafíos fue integrar algoritmos clásicos (que son intrínsecamente bloqueantes y secuenciales) dentro del ciclo de eventos (Event Loop) de Netty sin congelar el servidor.

**Solución Implementada:**
Utilizamos el patrón `Wrapper Asíncrono` en la capa del Controlador:
1.  Envolvemos la ejecución del algoritmo en un `Mono.fromCallable()`.
2.  Delegamos la ejecución a un pool de hilos dedicado usando `.subscribeOn(Schedulers.boundedElastic())`.

Esto garantiza que el hilo principal del servidor permanezca libre para recibir nuevas peticiones mientras los algoritmos complejos se calculan en segundo plano.

---

## Algoritmos Implementados

Cada algoritmo ha sido desarrollado en Java puro sobre un grafo en memoria construido dinámicamente desde Neo4j.

| Algoritmo | Paradigma / Uso | Endpoint | Complejidad |
| :--- | :--- | :--- | :--- |
| **QuickSort** | Divide y Vencerás (Ordenamiento) | `/people/sorted` | $O(N \log N)$ |
| **BFS** | Grafos (Grados de Separación) | `/people/bfs-degrees` | $O(V + E)$ |
| **Dijkstra** | Greedy (Camino más corto ponderado) | `/people/dijkstra` | $O((V + E) \log V)$ |
| **Backtracking** | Fuerza Bruta / DFS (Todos los caminos) | `/people/all-paths` | $O(V!)$ |
| **Prog. Dinámica** | Optimización (Problema de la Mochila) | `/people/knapsack` | $O(N \cdot C)$ |
| **Branch & Bound** | Optimización (Poda de Árboles) | `/people/branch-and-bound` | $O(2^N)$ (Peor caso) |

---

## Instalación y Ejecución

### Prerrequisitos
* Java 17 JDK
* Maven
* Acceso a Internet (para conectar con Neo4j Aura)
