package LexicalAnalyzer;

public class ParserTest {

    public static void main(String[] args) {

        String source = "10 + 5 * 2";

        Lexer lexer = new Lexer(source);
        var tokens = lexer.scan();

        ExpressionParser parser = new ExpressionParser(tokens);

        Expression ast = parser.parse();

        if (parser.getErrors().isEmpty()) {

            System.out.println("Parsing Successful!");
            System.out.println("AST: " + ast);

        } else {

            System.out.println("Syntax Errors:");

            for (SyntaxError error : parser.getErrors()) {
                System.out.println(error);
            }
        }
    }
}