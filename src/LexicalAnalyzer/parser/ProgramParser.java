package LexicalAnalyzer.parser;

import java.util.ArrayList;
import java.util.List;

import LexicalAnalyzer.lexer.Token;
import LexicalAnalyzer.lexer.TokenType;
import LexicalAnalyzer.ast.*;

public class ProgramParser {

    private final List<Token> tokens;
    private int current = 0;

    private final List<SyntaxError> errors =
            new ArrayList<>();

    public ProgramParser(List<Token> tokens) {
        this.tokens = tokens;
    }

    // Entry point: parse the entire program
    public List<Statement> parseProgram() {

        current = 0;
        errors.clear();

        List<Statement> statements = new ArrayList<>();

        while (!isAtEnd()) {

            int start = current;

            try {

                Statement stmt = statement();

                if (stmt != null) {
                    statements.add(stmt);
                }

            } catch (RuntimeException e) {

                reportError(e.getMessage());

                synchronize(start);
            }
        }

        return statements;
    }

    // Choose the statement type
    private Statement statement() {

        if (isDataTypeToken()) {
            return declaration();
        }

        if (checkType(TokenType.IDENTIFIER)
                && checkNext("=")) {
            return assignment();
        }

        return expressionStatement();
    }

    // declaration → type IDENTIFIER (= expression)? ;
    private Statement declaration() {

        String type = advance().getLexeme();

        Token name = consumeType(
            TokenType.IDENTIFIER,
            "Expected variable name after data type."
        );

        Expression initializer = null;

        if (match("=")) {

            initializer = parseExpressionUntilSemicolon();

        }

        consumeSemicolon(
            "Expected ';' after declaration."
        );

        return new DeclarationStatement(
            type,
            name.getLexeme(),
            initializer
        );
    }

    // assignment → IDENTIFIER = expression ;
    private Statement assignment() {

        Token name = advance();

        consume(
            "=",
            "Expected '=' in assignment."
        );

        Expression value = parseExpressionUntilSemicolon();

        consumeSemicolon(
            "Expected ';' after assignment."
        );

        return new AssignmentStatement(
            name.getLexeme(),
            value
        );
    }

    // expressionStatement → expression ;
    private Statement expressionStatement() {

        Expression expr = parseExpressionUntilSemicolon();

        consumeSemicolon(
            "Expected ';' after expression."
        );

        return new ExpressionStatement(expr);
    }

    // Extract expression tokens and delegate to ExpressionParser
    private Expression parseExpressionUntilSemicolon() {

        List<Token> expressionTokens = new ArrayList<>();

        while (!isAtEnd() && !check(";")) {

            // Recover if a new declaration starts
            // after a missing semicolon.
            if (!expressionTokens.isEmpty()
                    && isDataTypeToken()) {
                break;
            }

            expressionTokens.add(advance());
        }

        ExpressionParser parser =
            new ExpressionParser(expressionTokens);

        Expression expression = parser.parse();

        errors.addAll(parser.getErrors());

        return expression;
    }

    // Consume semicolon
    private void consumeSemicolon(String message) {

        if (match(";")) {
            return;
        }

        reportError(message);
    }

    // Check data types
    private boolean isDataTypeToken() {

        if (!checkType(TokenType.KEYWORD)) {
            return false;
        }

        String word = peek().getLexeme();

        return word.equals("int")
            || word.equals("float")
            || word.equals("double")
            || word.equals("char");
    }

    // Check current token type
    private boolean checkType(TokenType type) {

        if (isAtEnd()) {
            return false;
        }

        return peek().getType() == type;
    }

    // Check next token
    private boolean checkNext(String lexeme) {

        if (current + 1 >= tokens.size()) {
            return false;
        }

        return tokens.get(current + 1)
                .getLexeme().equals(lexeme);
    }

    // Consume token by type
    private Token consumeType(
            TokenType type,
            String message) {

        if (checkType(type)) {
            return advance();
        }

        throw new RuntimeException(message);
    }

    // Consume token by lexeme
    private void consume(
            String lexeme,
            String message) {

        if (!match(lexeme)) {
            throw new RuntimeException(message);
        }
    }

    // Match one of the given lexemes
    private boolean match(String... lexemes) {

        for (String lexeme : lexemes) {

            if (check(lexeme)) {
                advance();
                return true;
            }
        }

        return false;
    }

    private boolean check(String lexeme) {

        if (isAtEnd()) {
            return false;
        }

        return peek().getLexeme().equals(lexeme);
    }

    private Token advance() {

        if (!isAtEnd()) {
            current++;
        }

        return previous();
    }

    private boolean isAtEnd() {
        return current >= tokens.size();
    }

    private Token peek() {
        return tokens.get(current);
    }

    private Token previous() {
        return tokens.get(current - 1);
    }

    // Record syntax error
    private void reportError(String message) {

        if (isAtEnd()) {

            int errorLine = 1;
            int errorColumn = 1;

            if (!tokens.isEmpty()) {

                Token last = tokens.get(tokens.size() - 1);

                errorLine = last.getLine();
                errorColumn = last.getColumn()
                        + last.getLexeme().length();
            }

            errors.add(new SyntaxError(
                message,
                "EOF",
                errorLine,
                errorColumn
            ));

            return;
        }

        Token token = peek();

        errors.add(new SyntaxError(
            message,
            token.getLexeme(),
            token.getLine(),
            token.getColumn()
        ));
    }

    // Basic error recovery
    private void synchronize(int start) {

        while (!isAtEnd()) {

            if (current > start && isDataTypeToken()) {
                return;
            }

            if (check(";")) {
                advance();
                return;
            }

            advance();
        }
    }

    public List<SyntaxError> getErrors() {
        return errors;
    }
}
