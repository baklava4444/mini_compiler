package LexicalAnalyzer;

public class LexerTest {

    public static void main(String[] args) {

        String code = """
            int age = 20;
            int x = 10 @ 5;
            float price = 15.5;
            char name = "Ahmed;
            """;

        Lexer lexer = new Lexer(code);

        lexer.scan();

        System.out.println("===== TOKENS =====");

        for (Token token : lexer.scan()) {
            System.out.println(token);
        }

        System.out.println("\n===== ERRORS =====");

        for (LexicalError error : lexer.getErrors()) {
            System.out.println(error);
        }
    }
}
