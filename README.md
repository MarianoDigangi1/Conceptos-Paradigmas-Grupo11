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

---
## Descripción del Lenguaje

### Tipos de datos

| Tipo     | Descripción          | Ejemplo                        |
|----------|----------------------|--------------------------------|
| entero   | Numero entero        | ``entero edad = 25;``          |
| flotante | Numero decimal       | `flotante altura = 1.75;`      |
| cadena   | Texto entre comillas | `cadena nombre = "Mariano";`   |
| booleano | Valor lógico         | `booleano activo = verdadero;` |

### Palabras reservadas

`entero`, `flotante`, `cadena`, `booleano`, `verdadero`, `falso`, `print`, `if`, `else`, `switch`, `case`, `default`, `break`

### Operadores soportados

| Categoría    | Operadores                       |
|--------------|----------------------------------|
| Aritméticos  | `+`, `-`, `*`, `/`               |
| Relacionales | `>`, `<`, `>=`, `<=`, `==`, `!=` |
| Lógicos      | `&&`, `\|\|`                     |

---

## Decisiones de Diseño

**Dos pasadas sobre el árbol sintáctico**
El intérprete realiza dos recorridos independientes del AST. La primera pasada ejecuta el `SemanticAnalyzer`, que valida tipos y uso de variables sin ejecutar nada. Si no hay errores, la segunda pasada ejecuta el `Interpreter`. Esto permite detener la ejecución ante errores semánticos sin ejecutar código potencialmente inválido.

**Tabla de símbolos plana**
La `SymbolTable` implementa un único scope global mediante un `HashMap`. No se implementaron scopes anidados dado que el lenguaje no incluye funciones en esta versión.

**Tipado estático y fuertemente tipado**
Toda variable debe declararse con su tipo antes de usarse. No se permiten conversiones implícitas entre tipos.

**Patrón de recorrido Visitor**
`SemanticAnalyzer` extiende `LanguageBaseVisitor<String>` (devuelve tipos) e `Interpreter` extiende `LanguageBaseVisitor<Object>` (devuelve valores).


---

## Compilacion y Ejecucion

### Requisitos
- Java 17
- Maven 3.6
- Intellij IDEA - En nuestro caso lo utilizamos debido a que no pudimos hacer funcionar las versiones de eclipse detalladas en el video.

### Compilar

```
mvn clean compile
// o
mvn clean generate-sources
```

### Formas de ejecución


### Ejecutar con un ejemplo especifico

```
mvn exec:java -Dexec.args="ejemplos/switch-ok.lang"
```

### Ejecutar desde el propio IDE 
```java
// Cambiar la siguiente linea en Main.java linea 41
String sourceFile = args.length > 0 ? args[0] : "ejemplos/<<NombreArchivo>>.lang";
```
El archivo por defecto es `ejemplos/expresiones-ok.lang`.

---

## Ejemplos incluidos

| Archivo                                  | Descripción                                     | Resultado esperado |
|-------------------------------------------|---------------------------------------------------|--------------------|
| `basico-tipo-datos-ok.lang`               | Declaración de los 4 tipos                      | Ejecución exitosa  |
| `basico-tipo-datos-error-lexer.lang`      | Carácter inválido `@`                            | Error léxico       |
| `basico-tipo-datos-error-sintaxis.lang`    | Falta `=` en declaración                        | Error sintáctico   |
| `basico-tipo-datos-error-semantica.lang` | Tipo incompatible en declaración                | Error semántico    |
| `expresiones-ok.lang`                    | Operaciones aritméticas, relacionales y lógicas  | Ejecución exitosa  |
| `expresiones-error-semantico.lang`         | Operaciones con tipos incompatibles             | Error semántico    |
| `condicionales-ok.lang`                   | Estructuras `if` / `if-else`                    | Ejecución exitosa  |
| `comentarios-ok.lang`                      | Comentarios de línea ignorados                    | Ejecución exitosa  |
| `switch-ok.lang`                         | Switch con `entero` y `cadena`                  | Ejecución exitosa  |
| `switch-error-semantico.lang`             | Case duplicado y tipo incompatible              | Error semántico    |
| `division-por-cero-error-semantico.lang`  | División por literal `0`                         | Error semántico    |