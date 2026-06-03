package ar.lenguaje.unla.tp;

import java.util.HashMap;
import java.util.Map;

/**
 * Tabla de símbolos con soporte de scopes anidados.
 *
 * Cada instancia representa un scope (bloque). Cuando se entra a un
 * bloque nuevo (if, switch, etc.) se crea un scope hijo que tiene
 * referencia al padre.  Al salir del bloque se "destruye" el hijo y
 * se vuelve al padre.
 *
 * Esto permite que una variable declarada dentro de un bloque no sea
 * visible fuera de él (scope léxico).
 */
public class SymbolTable {

    private final Map<String, Symbol> symbols = new HashMap<>();

    /**
     * Declara una nueva variable.
     */
    public void declare(String name, String type, Object value) {

        if (symbols.containsKey(name)) {
            throw new RuntimeException(
                    "Variable ya declarada: " + name);
        }

        symbols.put(name, new Symbol(name, type, value));
    }

    //Veritifca si existe la variable
    public boolean exists(String name) {
        return symbols.containsKey(name);
    }


    // Obtiene el símbolo completo.
    public Symbol get(String name) {

        if (!exists(name)) {
            throw new RuntimeException(
                    "Variable no declarada: " + name);
        }

        return symbols.get(name);
    }

    /**
     * Obtiene el tipo de una variable.
     */
    public String getType(String name) {
        return get(name).getType();
    }

    /**
     * Obtiene el valor de una variable.
     */
    public Object getValue(String name) {
        return get(name).getValue();
    }

    /**
     * Actualiza el valor de una variable.
     */
    public void setValue(String name, Object value) {

        if (!exists(name)) {
            throw new RuntimeException(
                    "Variable no declarada: " + name);
        }

        symbols.get(name).setValue(value);
    }

    /**
     * Imprime la tabla de símbolos.
     */
    public void printTable() {

        System.out.println("\n===== SYMBOL TABLE =====");

        symbols.forEach((name, symbol) ->
                System.out.printf(
                        "%s -> %s = %s%n",
                        name,
                        symbol.getType(),
                        symbol.getValue()
                ));

        System.out.println("========================\n");
    }
}