# Intérprete de Lenguaje Imperativo con ANTLR4

## Conceptos y Paradigmas de Lenguajes de Programación

### Licenciatura en Sistemas - UNLa

---
## Integrantes

* **Scarella Cristian**
* **Di Gangi Mariano**
---

## Variante Asignada

**Variante 5: Switch**

La construcción diferencial implementada para este trabajo práctico es la estructura de selección múltiple `switch`, incluyendo soporte para:

* `switch`
* `case`
* `default`
* `break`

---

# Descripción General

Este proyecto consiste en el desarrollo de un intérprete para un lenguaje de programación imperativo simple utilizando **ANTLR4** y **Java**.

El intérprete implementa las siguientes etapas:

1. Análisis Léxico
2. Análisis Sintáctico
3. Análisis Semántico
4. Ejecución mediante Intérprete

La implementación utiliza el patrón **Visitor** generado automáticamente por ANTLR4 para recorrer el árbol sintáctico y realizar tanto las validaciones semánticas como la ejecución del programa.

SymbolTable sabe qué variables existen y qué información tienen.

| Variable | Tipo   | Valor   |
| -------- | ------ | ------- |
| edad     | int    | 25      |
| nombre   | string | Mariano |
| activo   | bool   | true    |
