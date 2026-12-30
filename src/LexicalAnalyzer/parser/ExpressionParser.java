package LexicalAnalyzer.parser;

import LexicalAnalyzer.lexer.Token;
import LexicalAnalyzer.lexer.TokenType;
import LexicalAnalyzer.ast.*;

import java.util.List;
import java.util.ArrayList;

public class ExpressionParser {

    private final List<Token> tokens;
    private final List<SyntaxError> errors = new ArrayList<>();
    private int current = 0;

    public ExpressionParser(List<Token> tokens) {
        this.tokens = tokens;
    }

    // expression → term (('+' | '-') term)*
    private Expression expression() {

        Expression expr = term();

        while (match("+", "-")) {

            String operator = previous().getLexeme();

            Expression right = term();

            expr = new BinaryExpression(
                expr,
                operator,
                right
            );
        }

        return expr;
    }

    // term → unary (('*' | '/') unary)*
    private Expression term() {

        Expression expr = unary();

        while (match("*", "/")) {

            String operator = previous().getLexeme();

            Expression right = unary();

            expr = new BinaryExpression(
                expr,
                operator,
                right
            );
        }

        return expr;
    }

    // unary → ('+' | '-') unary | primary
    private Expression unary() {

        if (match("+", "-")) {

            String operator = previous().getLexeme();

            Expression right = unary();

            return new UnaryExpression(
                operator,
                right
            );
        }

        return primary();
    }

    // primary → NUMBER | IDENTIFIER | '(' expression ')'
    private Expression primary() {

        if (matchType(TokenType.NUMBER)) {

            return new NumberExpression(
                previous().getLexeme()
            );
        }

        if (matchType(TokenType.IDENTIFIER)) {

            return new IdentifierExpression(
                previous().getLexeme()
            );
        }

        if (match("(")) {

            Expression expr = expression();

            consume(")", "Expected ')' after expression.");

            return expr;
        }

        throw new RuntimeException(
            "Expected a number, identifier, or '('"
        );
    }

    // Checks whether current token matches one of the lexemes
    private boolean match(String... lexemes) {

        for (String lexeme : lexemes) {

            if (check(lexeme)) {
                advance();
                return true;
            }
        }

        return false;
    }

    private boolean matchType(TokenType type) {

        if (isAtEnd()) {
            return false;
        }

        if (peek().getType() == type) {
            advance();
            return true;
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

    private void consume(String lexeme, String message) {

        if (match(lexeme)) {
            return;
        }

        throw new RuntimeException(message);
    }

    private void reportError(String message) {

        if (isAtEnd()) {

            int errorLine = 1;
            int errorColumn = 1;

            if (!tokens.isEmpty()) {

                Token lastToken = tokens.get(tokens.size() - 1);

                errorLine = lastToken.getLine();
                errorColumn = lastToken.getColumn()
                        + lastToken.getLexeme().length();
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

    public List<SyntaxError> getErrors() {
        return errors;
    }

    public Expression parse() {

        errors.clear();

        if (tokens.isEmpty()) {
            reportError("Empty expression.");
            return null;
        }

        try {

            Expression expr = expression();

            if (!isAtEnd()) {
                reportError("Unexpected token after expression.");
                return null;
            }

            return expr;

        } catch (RuntimeException e) {

            reportError(e.getMessage());

            return null;
        }
    }
}
