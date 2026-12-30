package LexicalAnalyzer.ast;

public class NumberExpression implements Expression {

    private final String value;

    public NumberExpression(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return value;
    }
}