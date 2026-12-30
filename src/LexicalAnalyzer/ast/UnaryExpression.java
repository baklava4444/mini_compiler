package LexicalAnalyzer.ast;

public class UnaryExpression implements Expression {

    private final String operator;
    private final Expression operand;

    public UnaryExpression(String operator, Expression operand) {
        this.operator = operator;
        this.operand = operand;
    }

    public String getOperator() {
        return operator;
    }

    public Expression getOperand() {
        return operand;
    }

    @Override
    public String toString() {
        return "(" + operator + operand + ")";
    }
}