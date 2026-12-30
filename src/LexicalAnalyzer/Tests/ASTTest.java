package LexicalAnalyzer.Tests;

import LexicalAnalyzer.BinaryExpression;
import LexicalAnalyzer.AST.Expression;
import LexicalAnalyzer.AST.NumberExpression;

public class ASTTest {

    public static void main(String[] args) {

        Expression expression =
            new BinaryExpression(
                new NumberExpression("10"),
                "+",
                new BinaryExpression(
                    new NumberExpression("5"),
                    "*",
                    new NumberExpression("2")
                )
            );

        System.out.println(expression);
    }
}