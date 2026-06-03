package ar.lenguaje.unla.tp;

import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;

import java.nio.file.Files;
import java.nio.file.Paths;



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
 *   mvn exec:java -Dexec.args="test.lang"
 */
public class Main {

    public static void main(String[] args) {

        try {

            CharStream input = CharStreams.fromFileName("test.lang");

            /*
             * ==========================================
             * Lexer
             * ==========================================
             */
            LanguageLexer lexer =
                    new LanguageLexer(input);

            CommonTokenStream tokens =
                    new CommonTokenStream(lexer);

            /*
             * ==========================================
             * Parser
             * ==========================================
             */
            LanguageParser parser =
                    new LanguageParser(tokens);

            ParseTree tree =
                    parser.program();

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
}