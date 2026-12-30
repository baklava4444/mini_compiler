
package LexicalAnalyzer.Tests;

import java.util.List;

import LexicalAnalyzer.ProgramParser;
import LexicalAnalyzer.Statement;
import LexicalAnalyzer.SyntaxError;
import LexicalAnalyzer.lexer.Lexer;
import LexicalAnalyzer.lexer.Token;

public class ProgramParserTest {

    public static void main(String[] args) {

        String source = """
            int x = 10
            float y = 5.5;
            x = x + 5;
            """;

        Lexer lexer = new Lexer(source);

        List<Token> tokens = lexer.scan();

        ProgramParser parser = new ProgramParser(tokens);

        List<Statement> statements =
                parser.parseProgram();

        System.out.println("=== PARSED STATEMENTS ===");

        for (Statement stmt : statements) {
            System.out.println(stmt);
        }

        System.out.println("\n=== SYNTAX ERRORS ===");

        for (SyntaxError error : parser.getErrors()) {
            System.out.println(error);
        }

        System.out.println("\nTotal Statements: "
                + statements.size());

        System.out.println("Total Syntax Errors: "
                + parser.getErrors().size());
    }
}
