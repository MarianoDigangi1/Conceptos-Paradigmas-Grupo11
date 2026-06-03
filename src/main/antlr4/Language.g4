grammar Language;

/*
 * ==========================================
 * REGLA INICIAL
 * El programa comienza con la regla 'program', que define la estructura general del código fuente.
 * Cada programa puede contener múltiples declaraciones de variables, asignaciones y sentencias de impresión.
 * seguidas por el fin del archivo (EOF).
 * ==========================================
 * REGLA DE SENTENCIA
 * La regla 'statement' define las sentencias válidas que pueden aparecer en el programa.
 * Cada sentencia puede ser:
 *  - Declaración de variable
 *  - Asignación de valor a una variable
 *  - Sentencia de impresión
 *  - Sentencia if
 *  - Sentencia switch
 * Esto permite que el programa contenga diferentes tipos de instrucciones en cualquier orden.
 */

program: statement* EOF ;

statement
    : variableDeclaration
    | assignment
    | printStatement
    | ifStatement
    | switchStatement
    | block
    ;

/*
 * ==========================================
 * DECLARACION DE VARIABLES
 *
 * entero edad = 25;
 * cadena nombre = "Mariano";
 * booleano estaActivo = verdadero;
 * flotante altura = 1.75;
 * ==========================================
 *
 * Expresion de bloque para agrupar múltiples sentencias
 */

variableDeclaration: type ID '=' expression ';' ;

block: '{' statement* '}';

assignment: ID '=' expression ';';

printStatement: 'print' '(' expression ')' ';' ;

ifStatement
    : 'if' '(' expression ')' block
      ('else' block)?
    ;

/*
 * ==========================================
 * Switch-case para control de flujo basado en el valor de una expresión
 *
 * switch (variable) {
 *   case valor1:
 *     // código a ejecutar si variable == valor1
 *     break;
 *   case valor2:
 *     // código a ejecutar si variable == valor2
 *     break;
 *   default:
 *     // código a ejecutar si variable no coincide con ningún caso
 * }
 * ==========================================
 */

switchStatement
    : 'switch' '(' expression ')' '{'
        caseStatement*
        defaultStatement?
      '}'
    ;

caseStatement
    : 'case' literal ':'
      statement*
      'break' ';'
    ;

defaultStatement: 'default' ':' statement* ;

type: 'entero'| 'cadena'| 'booleano'| 'flotante';

expression
    : expression '*' expression
    | expression '/' expression
    | expression '+' expression
    | expression '-' expression
    | expression '>' expression
    | expression '<' expression
    | expression '>=' expression
    | expression '<=' expression
    | expression '==' expression
    | expression '!=' expression
    | expression '&&' expression
    | expression '||' expression
    | '(' expression ')'
    | literal
    | ID
    ;

literal: INT | STRING| BOOL| FLOAT;

BOOL: 'verdadero'|'falso';

ID: [a-zA-Z_][a-zA-Z0-9_]*;

INT: [0-9]+;

FLOAT: [0-9]+ '.' [0-9]+;

STRING: '"' (~["\r\n])* '"';

COMMENT: '//' ~[\r\n]* -> skip;

WS: [ \t\r\n]+ -> skip;

