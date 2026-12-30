package LexicalAnalyzer.lexer;

public class LexicalError {

    private String message;
    private String lexeme;
    private int line;
    private int column;

    public LexicalError(String message, String lexeme,
                        int line, int column) {

        this.message = message;
        this.lexeme = lexeme;
        this.line = line;
        this.column = column;
    }

    public String getMessage() {
        return message;
    }

    public String getLexeme() {
        return lexeme;
    }

    public int getLine() {
        return line;
    }

    public int getColumn() {
        return column;
    }

    @Override
    public String toString() {
        return "Error: " + message +
               " | Lexeme: " + lexeme +
               " | Line: " + line +
               " | Column: " + column;
    }
}
