# Intérprete de Lenguaje Imperativo con ANTLR4

## Conceptos y Paradigmas de Lenguajes de Programación

### Licenciatura en Sistemas - UNLa

---
## Integrantes

* **Scarella Cristian**
* **Di Gangi Mariano**
---

## Variante Asignada: Switch

## Descripción del lenguaje

Nuestro proyecto consiste en el desarrollo de un intérprete para un lenguaje de programación simple utilizando **ANTLR4** y **Java 17**.

Lo que buscamos con este lenguaje es que los tipos de datos, y los tipos resultantes de booleanos (true y false) sean declarados en castellano, y por el lado de las declaraciones de expresiones, condicionales y la variante switch sean desarrolladas en ingles. Esto mismo, nos permitió entender bién el funcionamiento de fondo de como se comunican entre los diferentes analizadores e interprete en la etapa de pre-ejecución del programa.

Algunos de los tipos de datos que tenemos son
- `entero`
- `flotante`
- `cadena`
- `booleano`

Tambien las palabras claves utilizadas para este lenguaje son:
- Impresiones: `print`
- Condicionales:  `if` `else` `verdadero` `falso`
- Switch: `switch` `case` `default` `break`
- Operadores aritméticos `+` `-` `*` `/`
- Operadores relacionales `>` `<` `>=` `<=` `==` `!=`
- Operadores lógicos `&&` `||`
---

## Decisiones de diseño tomadas

Una de las decisiones iniciales que habiamos pensado sobre el diseño, era que en el `Main.java` se pueda separar tanto el fallo del analizador léxico con del analizador sintactico cuando se ejecuta el método `ParseTree tree = parser.program();`.
Es decir que cuando haya errores lexicos y semanticos, primero de fallo el analizador léxico informado de esos errores, sin informar por consola que el analizador sintactico también falló.

Pero luego, observando mas en detalle con las pruebas que fuimos haciendo, fuimos entendiendo que teniamos varias limitantes por parte de **ANTLR** para la separacion de mensajes de fallo.

Ademas tambien pudimos entender que podria haber otro posible problema en el lenguaje, y es que en caso de que pudieramos haber realizado dicha separación, esta no hubiera sido lo suficientemente "flexible", ya que por ejemplo si un desarrollador utilizara este lenguaje con un programa de cientos de lineas de código, y este tuviera errores léxicos y sintacticos, tendria que hacer varias iteraciones. Primero corrigiendo todos los errores léxicos, y posteriormente a esas correcciones aparecerian todos los errores sintacticos. 

Es por ese motivo que decidimos dejarlo de forma unificada ya que creemos que es la forma mas eficiente y flexible.

La estructura del lenguaje se compone de:
1. Analizador léxico (generado por **ANTLR**)
2. Analizador sintactico (generado por **ANTLR**)
3. Analizador semantico
4. Ejecución por parte del interprete

Tanto para el analizador léxico como para el analizador sintactico se crearon dos clases estaticas sobre `Main.java` con los nombres de `LexicalErrorListener` y `SyntaxErrorListener` donde van a servir como "errorListener" y que van a estar escuchando y capturando los errores para ambos tipos de analizadores, y mostrando por consola que error y sobre que linea ocurrió.

Para el analizador semantico y para el interprete se crearon dos clases `Symbol.java` y `SymbolTable.java` donde se van a ir cargando todos los simbolos (nombre, tipo, y valor)
Para dicha tabla de simbolos utilizamos HashMap. 
Además para ambos utilizamos un patrón llamado **Visitor** que va a estar visualizando y cargando en la tabla dichos datos.

Para el analizador semantico (`SemanticAnalyzer.java`) se realizaron las validaciones correspondientes como cases no duplicados, divisiones por cero, validacion de asignaciones a diferentes tipos de datos, etc..

La diferencia principal del analizador semantico con el interprete (`Interpreter.java`), es que el interprete además va a realizar la ejecución de dicho código.

---

## Instrucciones de compilacion y Ejecucion

### Requisitos
- Java 17
- Maven 3.6
- Intellij IDEA - En nuestro caso lo utilizamos debido a que no pudimos hacer funcionar las versiones de eclipse detalladas en el video.

### Compilar

```bash
mvn clean compile
# o tambien
mvn clean generate-sources
```

### Formas de ejecución

#### Ejecutar con un ejemplo especifico

```bash
mvn exec:java -Dexec.args="ejemplos/switch-ok.lang"
```

#### Ejecutar desde el propio IDE 
```java
// Cambiar la siguiente linea en Main.java linea 41
String sourceFile = args.length > 0 ? args[0] : "ejemplos/<<nombre-ejemplo>>.lang";
```
El archivo por defecto es `ejemplos/expresiones-ok.lang`.

#### Nota importante
Todo el programa está sobre el branch `master`. En caso de que no funcionara dicha opcion, dejamos una alternativa para realizar la ejecución de dichas pruebas en `opcion-b-arranque` donde tiene una configuracion diferente del `pom.xml`

---

## Ejemplos de uso

Capturas del arbol sintactico para el ejemplo de un switch y como hace dicha creación.

![captura de analizador sintactico](image.png)


Ejemplos de casos exitosos, casos con errores léxico, y casos con errores semanticos 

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
| `switch-error-lexer.lang` | Error de caracter no valido en Case `case 3@:` | Error léxico |
| `switch-error-sintactico.lang` | palabra clave `imprimir` no está definida | Error sintactico |
| `switch-error-semantico.lang`             | Case duplicado y tipo incompatible              | Error semántico    |
| `division-por-cero-error-semantico.lang`  | División por literal `0`                         | Error semántico    |