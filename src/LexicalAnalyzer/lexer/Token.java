package LexicalAnalyzer.lexer;

public class Token {

    private TokenType type;
    private String lexeme;
    private String attributeValue;
    private int line;
    private int column;

    public Token(TokenType type, String lexeme,
                 String attributeValue, int line, int column) {

        this.type = type;
        this.lexeme = lexeme;
        this.attributeValue = attributeValue;
        this.line = line;
        this.column = column;
    }

    public TokenType getType() {
        return type;
    }

    public String getLexeme() {
        return lexeme;
    }

    public String getAttributeValue() {
        return attributeValue;
    }

    public int getLine() {
        return line;
    }

    public int getColumn() {
        return column;
    }

    @Override
    public String toString() {
        return "<" + type + ", " + attributeValue + ">";
    }
}
