package LexicalAnalyzer.ast;

public class DeclarationStatement implements Statement {

    private final String type;
    private final String name;
    private final Expression initializer;

    public DeclarationStatement(
            String type,
            String name,
            Expression initializer) {

        this.type = type;
        this.name = name;
        this.initializer = initializer;
    }

    public String getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public Expression getInitializer() {
        return initializer;
    }

    @Override
    public String toString() {
        return "Declaration(" + type + " " + name +
                (initializer != null ? " = " + initializer : "") +
                ")";
    }
}