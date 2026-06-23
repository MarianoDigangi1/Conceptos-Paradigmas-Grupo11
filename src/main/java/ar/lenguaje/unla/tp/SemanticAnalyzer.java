package ar.lenguaje.unla.tp;

import org.antlr.v4.runtime.tree.AbstractParseTreeVisitor;

import java.util.HashSet;
import java.util.Set;

public class SemanticAnalyzer extends LanguageBaseVisitor<String> {
    private final SymbolTable symbolTable;
    private boolean hasErrors = false;

    public SemanticAnalyzer(SymbolTable symbolTable) {
        this.symbolTable = symbolTable;
    }

    public boolean hasErrors() {
        return hasErrors;
    }

    private void semanticError(String message) {
        hasErrors = true;
        System.err.println("[ERROR SEMANTICO] " + message);
    }

    /*
     * ==========================================
     * Declaración de variables
     * ==========================================
     */
    @Override
    public String visitVariableDeclaration(
            LanguageParser.VariableDeclarationContext ctx) {

        String variableName = ctx.ID().getText();
        String variableType = ctx.type().getText();

        if (symbolTable.exists(variableName)) {
            semanticError(
                    "La variable '" +
                            variableName +
                            "' ya fue declarada."
            );
            return null;
        }

        String expressionType =
                visit(ctx.expression());

        if (expressionType != null &&
                !variableType.equals(expressionType)) {

            semanticError(
                    "No se puede asignar a la variable '"+ variableName + "' un valor de tipo '" +
                            expressionType +
                            "' a una variable de tipo '" +
                            variableType +
                            "'."
            );
        }

        symbolTable.declare(
                variableName,
                variableType,
                null
        );

        return null;
    }

    /*
     * ==========================================
     * Asignaciones
     * ==========================================
     */
    @Override
    public String visitAssignment(
            LanguageParser.AssignmentContext ctx) {

        String variableName =
                ctx.ID().getText();

        if (!symbolTable.exists(variableName)) {

            semanticError(
                    "Variable no declarada: "
                            + variableName
            );

            return null;
        }

        String variableType =
                symbolTable.getType(variableName);

        String expressionType =
                visit(ctx.expression());

        if (expressionType != null &&
                !variableType.equals(expressionType)) {

            semanticError(
                    "Tipos incompatibles en asignación a '"
                            + variableName +
                            "'"
            );
        }

        return null;
    }

    /*
     * ==========================================
     * Switch
     * ==========================================
     */
    @Override
    public String visitSwitchStatement(
            LanguageParser.SwitchStatementContext ctx) {

        String switchType =
                visit(ctx.expression());

        Set<String> usedCases =
                new HashSet<>();

        for (LanguageParser.CaseStatementContext caseCtx :
                ctx.caseStatement()) {

            String caseValue =
                    caseCtx.literal().getText();

            if (usedCases.contains(caseValue)) {

                semanticError(
                        "Case duplicado: "
                                + caseValue
                );
            }

            usedCases.add(caseValue);

            String caseType =
                    visit(caseCtx.literal());

            if (switchType != null &&
                    !switchType.equals(caseType)) {

                semanticError(
                        "El case '" +
                                caseValue +
                                "' es incompatible con el tipo del switch."
                );
            }
        }

        return null;
    }

    /*
     * ==========================================
     * Expresiones
     * Devuelve el tipo de la expresión
     * ==========================================
     */
    @Override
    public String visitExpression(
            LanguageParser.ExpressionContext ctx) {

        /*
         * Variable
         */
        if (ctx.ID() != null) {

            String variableName =
                    ctx.ID().getText();

            if (!symbolTable.exists(variableName)) {

                semanticError(
                        "Variable no declarada: "
                                + variableName
                );

                return null;
            }

            return symbolTable.getType(variableName);
        }

        /*
         * Literal
         */
        if (ctx.literal() != null) {
            return visit(ctx.literal());
        }

        /*
         * Expresión entre paréntesis
         */
        if (ctx.expression().size() == 1) {
            return visit(ctx.expression(0));
        }

        /*
         * Operaciones binarias
         */
        if (ctx.expression().size() == 2) {

            String leftType =
                    visit(ctx.expression(0));

            String rightType =
                    visit(ctx.expression(1));

            if (leftType == null ||
                    rightType == null) {
                return null;
            }

            if (!leftType.equals(rightType)) {

                semanticError(
                        "Tipos incompatibles: "
                                + leftType +
                                " y " +
                                rightType
                );

                return null;
            }

            String operator =
                    ctx.getChild(1).getText();

            switch (operator) {

                case "+":
                case "-":
                case "*":
                    if (!leftType.equals("entero") &&
                            !leftType.equals("flotante")) {

                        semanticError(
                                "Operación aritmética inválida para tipo "
                                        + leftType
                        );
                    }

                    return leftType;

                case "/":
                    if (!leftType.equals("entero") &&
                            !leftType.equals("flotante")) {

                        semanticError(
                                "Operación aritmética inválida para tipo "
                                        + leftType
                        );
                    }

                    if (ctx.expression(1).literal() != null && ctx.expression(1).literal().INT() != null && ctx.expression(1).literal().INT().getText().equalsIgnoreCase("0")) {
                        String leftText = ctx.expression(0).getText();
                        semanticError(
                                "No se puede dividir por cero para la variable '" + leftText + "'"
                        );
                    }

                    return leftType;

                case ">":
                case "<":
                case ">=":
                case "<=":
                case "==":
                case "!=":

                    return "booleano";

                case "&&":
                case "||":

                    if (!leftType.equals("booleano")) {

                        semanticError(
                                "Operador lógico requiere booleanos."
                        );
                    }

                    return "booleano";
            }
        }

        return null;
    }

    /*
     * ==========================================
     * Literales
     * ==========================================
     */
    @Override
    public String visitLiteral(
            LanguageParser.LiteralContext ctx) {

        if (ctx.INT() != null)
            return "entero";

        if (ctx.FLOAT() != null)
            return "flotante";

        if (ctx.STRING() != null)
            return "cadena";

        if (ctx.BOOL() != null)
            return "booleano";

        return null;
    }
}