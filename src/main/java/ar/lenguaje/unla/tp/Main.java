package ar.lenguaje.unla.tp;

import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.ParseTree;

/**
 * Punto de entrada del intérprete.
 *
 * Pipeline completo:
 *   1. Leer el archivo fuente.
 *   2. Análisis léxico  (Lexer generado por ANTLR).
 *   3. Análisis sintáctico (Parser generado por ANTLR).
 *   4. Análisis semántico (SemanticAnalyzer).
 *   5. Ejecución (Interpreter).
 *
 * Uso:
 *   mvn compile
 *   mvn exec:java
 */
public class Main {

    public static void main(String[] args) {

        try {

            /**
             * "ejemplos/basico-tipo-datos-error-lexer.lang"
             * "ejemplos/basico-tipo-datos-error-semantica.lang"
             * "ejemplos/basico-tipo-datos-error-sintaxis.lang"
             * "ejemplos/basico-tipo-datos-ok.lang"
             * "ejemplos/comentarios-ok.lang"
             * "ejemplos/condicionales-ok.lang"
             * "ejemplos/division-por-cero-error-semantico.lang"
             * "ejemplos/expresiones-error-semantico.lang"
             * "ejemplos/expresiones-ok.lang"
             * "ejemplos/switch-error-semantico.lang"
             * "ejemplos/switch-ok.lang"
             */

            //inicia en caso de que no se corra por comando un source por defecto.
            String sourceFile = args.length > 0 ? args[0] : "ejemplos/basico-tipo-datos-ok.lang";

            CharStream input = CharStreams.fromFileName(sourceFile);

            System.out.println("\nEjecutando archivo: " + sourceFile);

            SyntaxErrorListener syntaxErrorListener =
                    new SyntaxErrorListener();
            LexicalErrorListener lexicalErrorListener =
                    new LexicalErrorListener();

            /*
             * ==========================================
             * Lexer
             * ==========================================
             */
            LanguageLexer lexer =
                    new LanguageLexer(input);

            lexer.removeErrorListeners();
            lexer.addErrorListener(lexicalErrorListener);

            CommonTokenStream tokens =
                    new CommonTokenStream(lexer);

            /*
             * ==========================================
             * Parser
             * ==========================================
             */
            LanguageParser parser =
                    new LanguageParser(tokens);

            parser.removeErrorListeners();
            parser.addErrorListener(syntaxErrorListener);

            ParseTree tree =
                    parser.program();

            if (lexicalErrorListener.hasLexicalErrors()) {

                System.out.println(
                        "\nSe obtuvieron errores léxicos. No se ejecuta el análisis sintáctico, semántico ni la interpretación."
                );

                return;
            }

            if (syntaxErrorListener.hasSyntaxErrors() || parser.getNumberOfSyntaxErrors() > 0) {
                System.out.println("\nSe encontraron errores sintácticos. No se ejecuta el análisis semántico ni la interpretación.");
                return;
            }

            /*
             * ==========================================
             * Mostrar árbol sintáctico
             * ==========================================
             */
            System.out.println("\n=== ARBOL SINTACTICO ===");
            System.out.println(
                    tree.toStringTree(parser)
            );

            /*
             * ==========================================
             * Analisis semántico
             * ==========================================
             */
            SymbolTable semanticTable =
                    new SymbolTable();

            SemanticAnalyzer semanticAnalyzer =
                    new SemanticAnalyzer(
                            semanticTable
                    );

            semanticAnalyzer.visit(tree);

            if (semanticAnalyzer.hasErrors()) {

                System.out.println(
                        "\nSe encontraron errores semánticos."
                );

                return;
            }

            System.out.println(
                    "\nAnalisis semántico finalizado correctamente."
            );

            /*
             * ==========================================
             * Interpretación
             * ==========================================
             */
            SymbolTable runtimeTable =
                    new SymbolTable();

            Interpreter interpreter =
                    new Interpreter(
                            runtimeTable
                    );

            System.out.println(
                    "\n=== EJECUCION ==="
            );

            interpreter.visit(tree);

            System.out.println(
                    "\n=== TABLA DE SIMBOLOS FINAL ==="
            );

            runtimeTable.printTable();

        } catch (Exception e) {

            System.err.println(
                    "Error durante la ejecución:"
            );

            e.printStackTrace();
        }
    }

    private static final class LexicalErrorListener extends BaseErrorListener {
        private boolean hasLexicalErrors;

        @Override
        public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol, int line, int charPositionInLine,
                        String msg, RecognitionException e) {
            hasLexicalErrors = true;
            System.err.println("[ERROR LEXICO] linea " + line + ":" + charPositionInLine + " " + msg);
        }

        public boolean hasLexicalErrors() {
            return hasLexicalErrors;
        }
    }

    private static final class SyntaxErrorListener extends BaseErrorListener {
            private boolean hasSyntaxErrors;

        @Override
        public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol, int line, int charPositionInLine,
                                String msg, RecognitionException e) {
            hasSyntaxErrors = true;
            System.err.println("[ERROR SINTACTICO] linea " + line + ":" + charPositionInLine + " " + msg);
        }

        public boolean hasSyntaxErrors() {
            return hasSyntaxErrors;
        }
    }
}