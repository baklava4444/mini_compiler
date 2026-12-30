package LexicalAnalyzer.lexer;

import LexicalAnalyzer.symbols.SymbolTable;
import LexicalAnalyzer.symbols.SymbolEntry;

import java.util.*;

public class Lexer {

    private final String source;

    private int  position = 0;
    private int line = 1;
    private int column = 1;

    private final List<Token> tokens = new ArrayList<>();
    private final List<LexicalError> errors = new ArrayList<>();
    private final SymbolTable symbolTable = new SymbolTable();
    private String currentDeclarationType = null;
    private boolean expectingDeclarationIdentifier = false;

    private final Set<String> keywords = new HashSet<>(
        Arrays.asList(
            "int", "float", "double", "char",
            "if", "else", "while", "for",
            "return", "void", "break", "continue"
        )
    );

    private final Set<String> operators = new HashSet<>(
        Arrays.asList(
            "+", "-", "*", "/", "%",
            "=", "==", "!=", "<", ">",
            "<=", ">=", "&&", "||", "!",
            "++", "--", "+=", "-=", "*=", "/="
        )
    );

    private final Set<Character> separators = new HashSet<>(
        Arrays.asList(
            ';', ',', '(', ')',
            '{', '}', '[', ']'
        )
    );

    public Lexer(String source) {
        this.source = source;
    }

    public SymbolTable getSymbolTable() {
        return symbolTable;
    }

    public List<LexicalError> getErrors() {
        return errors;
    }

    // Main scanning method
    public List<Token> scan() {

        while (!isAtEnd()) {

            skipWhitespaceAndComments();

            if (isAtEnd()) {
                break;
            }

            int startLine = line;
            int startColumn = column;

            char current = peek();

            // Identifier or Keyword
            if (Character.isLetter(current) || current == '_') {
                scanIdentifier(startLine, startColumn);
            }

            // Number
            else if (Character.isDigit(current)) {
                scanNumber(startLine, startColumn);
            }

            // String
            else if (current == '"') {
                scanString(startLine, startColumn);
            }

            // Operator
            else if (isOperatorStart(current)) {
                scanOperator(startLine, startColumn);
            }

            // Separator
            else if (separators.contains(current)) {

                String lexeme = String.valueOf(advance());

                

                addToken(
                    TokenType.SEPARATOR,
                    lexeme,
                    lexeme,
                    startLine,
                    startColumn
                );

                if (current == ',') {
                    if (currentDeclarationType != null) {
                            expectingDeclarationIdentifier = true;
                        }
                    }

                if (current == ';') {
                    currentDeclarationType = null;
                    expectingDeclarationIdentifier = false;
                }
            }

            // Unknown character
            else {

                String lexeme = String.valueOf(advance());

                addToken(
                    TokenType.UNKNOWN,
                    lexeme,
                    lexeme,
                    startLine,
                    startColumn
                );

                addError(
                    "Unknown character",
                    lexeme,
                    startLine,
                    startColumn
                );
            }
        }

        return tokens;
    }

    // Read identifiers and keywords
    private void scanIdentifier(int startLine, int startColumn) {

        StringBuilder text = new StringBuilder();

        while (!isAtEnd() &&
            (Character.isLetterOrDigit(peek()) || peek() == '_')) {

            text.append(advance());
        }

        String lexeme = text.toString();

        if (keywords.contains(lexeme)) {

            addToken(
                TokenType.KEYWORD,
                lexeme,
                lexeme,
                startLine,
                startColumn
            );

            if (isDataType(lexeme)) {
                currentDeclarationType = lexeme;
                expectingDeclarationIdentifier = true;
            }

        } else {

            String type = "Unknown";

            if (expectingDeclarationIdentifier) {
                type = currentDeclarationType;
                expectingDeclarationIdentifier = false;
            }

            SymbolEntry entry = symbolTable.add(lexeme, type);

            addToken(
                TokenType.IDENTIFIER,
                lexeme,
                String.valueOf(entry.getId()),
                startLine,
                startColumn
            );
        }
    }

    // Read integer and decimal numbers
    private void scanNumber(int startLine, int startColumn) {

        StringBuilder text = new StringBuilder();

        while (!isAtEnd() && Character.isDigit(peek())) {
            text.append(advance());
        }

        if (!isAtEnd() && peek() == '.' &&
            Character.isDigit(peekNext())) {

            text.append(advance());

            while (!isAtEnd() && Character.isDigit(peek())) {
                text.append(advance());
            }
        }

        String lexeme = text.toString();

        addToken(
            TokenType.NUMBER,
            lexeme,
            lexeme,
            startLine,
            startColumn
        );
    }

    // Read string literals
    private void scanString(int startLine, int startColumn) {

        StringBuilder text = new StringBuilder();

        text.append(advance()); // Opening quote

        while (!isAtEnd() && peek() != '"') {

            if (peek() == '\\' && !isAtEnd()) {
                text.append(advance());

                if (!isAtEnd()) {
                    text.append(advance());
                }
            } else {
                text.append(advance());
            }
        }

        if (!isAtEnd()) {

            text.append(advance()); // Closing quote

            String lexeme = text.toString();

            addToken(
                TokenType.STRING,
                lexeme,
                lexeme,
                startLine,
                startColumn
            );

        } else {

            addToken(
                TokenType.UNKNOWN,
                text.toString(),
                "Unterminated string",
                startLine,
                startColumn
            );
            addError(
                "Unterminated string",
                text.toString(),
                startLine,
                startColumn
            );
        }
    }

    private void addError(String message, String lexeme,
                        int errorLine, int errorColumn) {

        errors.add(
            new LexicalError(
                message,
                lexeme,
                errorLine,
                errorColumn
            )
        );
    }

    // Read operators using longest match
    
    private void scanOperator(int startLine, int startColumn) {

        String lexeme = String.valueOf(advance());

        if (!isAtEnd()) {

            String twoCharacters = lexeme + peek();

            if (operators.contains(twoCharacters)) {
                lexeme += advance();
            }
        }

        if (operators.contains(lexeme)) {

            addToken(
                TokenType.OPERATOR,
                lexeme,
                lexeme,
                startLine,
                startColumn
            );

        } else {

            addToken(
                TokenType.UNKNOWN,
                lexeme,
                lexeme,
                startLine,
                startColumn
            );

            addError(
                "Unknown operator",
                lexeme,
                startLine,
                startColumn
            );
        }
    }


    // Skip spaces, tabs, newlines and comments
    private void skipWhitespaceAndComments() {

        boolean skipping = true;

        while (skipping && !isAtEnd()) {

            char current = peek();

            if (Character.isWhitespace(current)) {
                advance();
            }

            else if (current == '/' && peekNext() == '/') {

                while (!isAtEnd() && peek() != '\n') {
                    advance();
                }
            }

            else {
                skipping = false;
            }
        }
    }

    private boolean isOperatorStart(char c) {

        return "+-*/%=!<>&|".indexOf(c) != -1;
    }

    private void addToken(
        TokenType type,
        String lexeme,
        String attribute,
        int tokenLine,
        int tokenColumn
    ) {

        tokens.add(
            new Token(
                type,
                lexeme,
                attribute,
                tokenLine,
                tokenColumn
            )
        );
    }

    private char peek() {
        return source.charAt(position);
    }

    private char peekNext() {

        if (position + 1 >= source.length()) {
            return '\0';
        }

        return source.charAt(position + 1);
    }

    private char advance() {

        char current = source.charAt(position);
        position++;

        if (current == '\n') {
            line++;
            column = 1;
        } else {
            column++;
        }

        return current;
    }

    private boolean isDataType(String word) {

        return word.equals("int") ||
            word.equals("float") ||
            word.equals("double") ||
            word.equals("char");
    }

    private boolean isAtEnd() {
        return position >= source.length();
    }
}

