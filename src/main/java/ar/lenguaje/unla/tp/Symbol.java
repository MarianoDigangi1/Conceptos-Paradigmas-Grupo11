package ar.lenguaje.unla.tp;

public class Symbol {
    public final String name;
    public final String type;   // "int" | "float" | "string" | "bool"
    public Object value;        // valor en tiempo de ejecución (puede ser null)

    public Symbol(String name, String type, Object value) {
        this.name  = name;
        this.type  = type;
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public Object getValue() {
        return value;
    }

    public void setValue(Object value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return name + " : " + type + " = " + value;
    }
}