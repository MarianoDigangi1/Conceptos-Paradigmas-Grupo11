package ar.lenguaje.unla.tp;

public class Interpreter extends LanguageBaseVisitor<Object>{

    private final SymbolTable symbolTable;

    public Interpreter(SymbolTable symbolTable) {
        this.symbolTable = symbolTable;
    }

    /*
     * ==========================================
     * Declaración de variables
     * ==========================================
     */
    @Override
    public Object visitVariableDeclaration(
            LanguageParser.VariableDeclarationContext ctx) {

        String name = ctx.ID().getText();
        String type = ctx.type().getText();

        Object value =
                visit(ctx.expression());

        symbolTable.declare(
                name,
                type,
                value
        );

        return null;
    }

    /*
     * ==========================================
     * Asignaciones
     * ==========================================
     */
    @Override
    public Object visitAssignment(
            LanguageParser.AssignmentContext ctx) {

        String variable =
                ctx.ID().getText();

        Object value =
                visit(ctx.expression());

        symbolTable.setValue(
                variable,
                value
        );

        return null;
    }

    /*
     * ==========================================
     * Print
     * ==========================================
     */
    @Override
    public Object visitPrintStatement(
            LanguageParser.PrintStatementContext ctx) {

        Object value =
                visit(ctx.expression());

        System.out.println(value);

        return null;
    }

    /*
     * ==========================================
     * If
     * ==========================================
     */
    @Override
    public Object visitIfStatement(
            LanguageParser.IfStatementContext ctx) {

        Boolean condition =
                (Boolean) visit(ctx.expression());

        if (condition) {

            visit(ctx.block(0));

        } else {

            if (ctx.block().size() > 1) {
                visit(ctx.block(1));
            }
        }

        return null;
    }

    /*
     * ==========================================
     * Switch
     * ==========================================
     */
    @Override
    public Object visitSwitchStatement(
            LanguageParser.SwitchStatementContext ctx) {

        Object switchValue =
                visit(ctx.expression());

        boolean executed = false;

        for (LanguageParser.CaseStatementContext caseCtx :
                ctx.caseStatement()) {

            Object caseValue =
                    visit(caseCtx.literal());

            if (switchValue.equals(caseValue)) {

                executed = true;

                for (LanguageParser.StatementContext stmt :
                        caseCtx.statement()) {

                    visit(stmt);
                }

                break;
            }
        }

        if (!executed &&
                ctx.defaultStatement() != null) {

            visit(ctx.defaultStatement());
        }

        return null;
    }

    /*
     * ==========================================
     * Default
     * ==========================================
     */
    @Override
    public Object visitDefaultStatement(
            LanguageParser.DefaultStatementContext ctx) {

        for (LanguageParser.StatementContext stmt :
                ctx.statement()) {

            visit(stmt);
        }

        return null;
    }

    /*
     * ==========================================
     * Literales
     * ==========================================
     */
    @Override
    public Object visitLiteral(
            LanguageParser.LiteralContext ctx) {

        if (ctx.INT() != null)
            return Integer.parseInt(
                    ctx.INT().getText());

        if (ctx.FLOAT() != null)
            return Double.parseDouble(
                    ctx.FLOAT().getText());

        if (ctx.STRING() != null)
            return ctx.STRING()
                    .getText()
                    .replace("\"", "");

        if (ctx.BOOL() != null)
            return ctx.BOOL()
                    .getText()
                    .equals("verdadero");

        return null;
    }

    /*
     * ==========================================
     * Expresiones
     * ==========================================
     */
    @Override
    public Object visitExpression(
            LanguageParser.ExpressionContext ctx) {

        /*
         * Variable
         */
        if (ctx.ID() != null) {

            return symbolTable.getValue(
                    ctx.ID().getText());
        }

        /*
         * Literal
         */
        if (ctx.literal() != null) {

            return visit(ctx.literal());
        }

        /*
         * Paréntesis
         */
        if (ctx.expression().size() == 1) {

            return visit(
                    ctx.expression(0));
        }

        /*
         * Operaciones binarias
         */
        if (ctx.expression().size() == 2) {

            Object left =
                    visit(ctx.expression(0));

            Object right =
                    visit(ctx.expression(1));

            String op =
                    ctx.getChild(1).getText();

            switch (op) {

                case "+":
                    if(left instanceof Integer & right instanceof Integer) {
                      return ((Integer) left) + ((Integer) right);
                    }
                    return ((Number) left).doubleValue() + ((Number) right).doubleValue();

                case "-":
                    if(left instanceof Integer & right instanceof Integer) {
                        return ((Integer) left) - ((Integer) right);
                    }
                    return ((Number) left).doubleValue()
                            - ((Number) right).doubleValue();

                case "*":
                    if(left instanceof Integer & right instanceof Integer) {
                        return ((Integer) left) * ((Integer) right);
                    }
                    return ((Number) left).doubleValue()
                            * ((Number) right).doubleValue();

                case "/":
                    double divisor = ((Number) right).doubleValue();
                    if(divisor == 0) {
                        throw new RuntimeException("[ERROR] No se puede dividir por cero");
                    }
                    return ((Number) left).doubleValue() / divisor;

                case ">":
                    return ((Number) left).doubleValue()
                            > ((Number) right).doubleValue();

                case "<":
                    return ((Number) left).doubleValue()
                            < ((Number) right).doubleValue();

                case ">=":
                    return ((Number) left).doubleValue()
                            >= ((Number) right).doubleValue();

                case "<=":
                    return ((Number) left).doubleValue()
                            <= ((Number) right).doubleValue();

                case "==":
                    return left.equals(right);

                case "!=":
                    return !left.equals(right);

                case "&&":
                    return (Boolean) left
                            && (Boolean) right;

                case "||":
                    return (Boolean) left
                            || (Boolean) right;
            }
        }

        return null;
    }
}
