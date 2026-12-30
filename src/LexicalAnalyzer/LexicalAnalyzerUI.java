
package LexicalAnalyzer;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

// Lexer
import LexicalAnalyzer.lexer.Lexer;
import LexicalAnalyzer.lexer.Token;
import LexicalAnalyzer.lexer.LexicalError;

// Parser
import LexicalAnalyzer.parser.ProgramParser;
import LexicalAnalyzer.parser.SyntaxError;

// AST
import LexicalAnalyzer.ast.Statement;

// Symbols
import LexicalAnalyzer.symbols.SymbolEntry;

public class LexicalAnalyzerUI extends JFrame {

    private static final Color BACKGROUND =
            new Color(245, 247, 250);

    private static final Color PANEL = Color.WHITE;

    private static final Color PRIMARY =
            new Color(42, 91, 150);

    private static final Color TEXT =
            new Color(35, 45, 58);

    private static final Color MUTED =
            new Color(110, 122, 138);

    // Source and output
    private final JTextArea sourceArea = new JTextArea();
    private final JTextArea outputArea = new JTextArea();

    // Tables
    private final DefaultTableModel tokenModel =
            createModel(new String[]{
                    "#", "Lexeme", "Token Type", "Attribute"
            });

    private final DefaultTableModel symbolModel =
            createModel(new String[]{
                    "ID", "Name", "Type", "Value"
            });

    private final DefaultTableModel lexicalErrorModel =
            createModel(new String[]{
                    "Line", "Column", "Error", "Description"
            });

    private final DefaultTableModel statementModel =
            createModel(new String[]{
                    "#", "Parsed Statement"
            });

    private final DefaultTableModel syntaxErrorModel =
            createModel(new String[]{
                    "Line", "Column", "Error", "Lexeme"
            });

    public LexicalAnalyzerUI() {

        setTitle("Lexical Analyzer | Compiler Construction");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setMinimumSize(new Dimension(1000, 700));

        setSize(1250, 820);

        setLocationRelativeTo(null);

        getContentPane().setBackground(BACKGROUND);

        setLayout(new BorderLayout(12, 12));

        add(createHeader(), BorderLayout.NORTH);

        add(createMainContent(), BorderLayout.CENTER);
    }

    // =========================
    // HEADER
    // =========================

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(PANEL);

        header.setBorder(
                new EmptyBorder(18, 22, 18, 22)
        );

        JPanel titlePanel = new JPanel(
                new GridLayout(2, 1, 0, 4)
        );

        titlePanel.setOpaque(false);

        JLabel title = new JLabel("Lexical Analyzer");

        title.setFont(
                new Font("SansSerif", Font.BOLD, 25)
        );

        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
                "COMPILER CONSTRUCTION / SOURCE CODE ANALYSIS"
        );

        subtitle.setFont(
                new Font("SansSerif", Font.PLAIN, 11)
        );

        subtitle.setForeground(MUTED);

        titlePanel.add(title);
        titlePanel.add(subtitle);

        JLabel status = new JLabel("  COMPILER VERSION  ");

        status.setFont(
                new Font("SansSerif", Font.BOLD, 11)
        );

        status.setForeground(PRIMARY);

        status.setOpaque(true);

        status.setBackground(new Color(232, 240, 250));

        status.setBorder(
                new EmptyBorder(8, 10, 8, 10)
        );

        header.add(titlePanel, BorderLayout.WEST);

        header.add(status, BorderLayout.EAST);

        return header;
    }

    // =========================
    // MAIN CONTENT
    // =========================

    private JPanel createMainContent() {

        JPanel main = new JPanel(new BorderLayout(12, 12));

        main.setOpaque(false);

        main.setBorder(
                new EmptyBorder(0, 16, 16, 16)
        );

        // SOURCE PANEL

        JPanel sourcePanel = createSection("Source Code");

        sourceArea.setFont(
                new Font("Monospaced", Font.PLAIN, 14)
        );

        sourceArea.setForeground(TEXT);

        sourceArea.setBackground(
                new Color(250, 251, 253)
        );

        sourceArea.setCaretColor(PRIMARY);

        sourceArea.setTabSize(4);

        sourceArea.setBorder(
                new EmptyBorder(12, 12, 12, 12)
        );

        sourceArea.setText(
                "// Write your source code here\n"
        );

        sourcePanel.add(
                new JScrollPane(sourceArea),
                BorderLayout.CENTER
        );

        // BUTTONS

        JPanel sourceButtons = new JPanel(new BorderLayout());

        sourceButtons.setOpaque(false);

        sourceButtons.setBorder(
                new EmptyBorder(10, 0, 0, 0)
        );

        JButton analyzeButton =
                createButton("Analyze", PRIMARY, Color.WHITE);

        JButton clearButton =
                createButton(
                        "Clear",
                        new Color(232, 236, 242),
                        TEXT
                );

        JPanel buttonGroup = new JPanel();

        buttonGroup.setOpaque(false);

        buttonGroup.setLayout(
                new BoxLayout(buttonGroup, BoxLayout.X_AXIS)
        );

        buttonGroup.add(analyzeButton);

        buttonGroup.add(
                Box.createHorizontalStrut(8)
        );

        buttonGroup.add(clearButton);

        JLabel hint = new JLabel(
                "Lexer + Parser Analysis"
        );

        hint.setForeground(MUTED);

        hint.setFont(
                new Font("SansSerif", Font.ITALIC, 11)
        );

        sourceButtons.add(buttonGroup, BorderLayout.WEST);

        sourceButtons.add(hint, BorderLayout.EAST);

        sourcePanel.add(
                sourceButtons,
                BorderLayout.SOUTH
        );

        // OUTPUT PANEL

        JPanel outputPanel = createSection("Analysis Summary");

        outputArea.setEditable(false);

        outputArea.setFont(
                new Font("Monospaced", Font.PLAIN, 13)
        );

        outputArea.setBackground(
                new Color(250, 251, 253)
        );

        outputArea.setForeground(TEXT);

        outputArea.setBorder(
                new EmptyBorder(12, 12, 12, 12)
        );

        outputArea.setText(
                "Analysis results will appear here..."
        );

        outputPanel.add(
                new JScrollPane(outputArea),
                BorderLayout.CENTER
        );

        // EDITOR SPLIT

        JSplitPane editorSplit = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                sourcePanel,
                outputPanel
        );

        editorSplit.setResizeWeight(0.58);

        editorSplit.setBorder(null);

        editorSplit.setOpaque(false);

        editorSplit.setDividerSize(8);

        editorSplit.setPreferredSize(
                new Dimension(1000, 280)
        );

        // RESULT TABS

        JTabbedPane resultsTabs = new JTabbedPane();

        resultsTabs.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        resultsTabs.addTab(
                "Tokens",
                createTablePanel(tokenModel)
        );

        resultsTabs.addTab(
                "Symbol Table",
                createTablePanel(symbolModel)
        );

        resultsTabs.addTab(
                "Lexical Errors",
                createTablePanel(lexicalErrorModel)
        );

        resultsTabs.addTab(
                "Statements",
                createTablePanel(statementModel)
        );

        resultsTabs.addTab(
                "Syntax Errors",
                createTablePanel(syntaxErrorModel)
        );

        JPanel resultsPanel =
                createSection("Compiler Analysis Results");

        resultsPanel.add(
                resultsTabs,
                BorderLayout.CENTER
        );

        // VERTICAL SPLIT

        JSplitPane verticalSplit = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                editorSplit,
                resultsPanel
        );

        verticalSplit.setResizeWeight(0.43);

        verticalSplit.setBorder(null);

        verticalSplit.setOpaque(false);

        verticalSplit.setDividerSize(8);

        main.add(
                verticalSplit,
                BorderLayout.CENTER
        );

        // ANALYZE BUTTON

        analyzeButton.addActionListener(
                e -> analyzeCode()
        );

        // CLEAR BUTTON

        clearButton.addActionListener(e -> clearResults());

        return main;
    }

    // =========================
    // ANALYZE CODE
    // =========================

    private void analyzeCode() {

        String source = sourceArea.getText();

        // Clear previous results
        clearTables();

        // 1. LEXICAL ANALYSIS

        Lexer lexer = new Lexer(source);

        List<Token> tokens = lexer.scan();

        // 2. PROGRAM PARSING

        ProgramParser parser =
                new ProgramParser(tokens);

        List<Statement> statements =
                parser.parseProgram();

        // 3. DISPLAY TOKENS

        int tokenCount = 1;

        for (Token token : tokens) {

            tokenModel.addRow(new Object[]{
                    tokenCount++,
                    token.getLexeme(),
                    token.getType(),
                    token.getAttributeValue()
            });
        }

        // 4. DISPLAY SYMBOL TABLE

        for (var entry :
                lexer.getSymbolTable()
                     .getEntries()
                     .entrySet()) {

            SymbolEntry symbol = entry.getValue();

            symbolModel.addRow(new Object[]{
                    symbol.getId(),
                    symbol.getName(),
                    symbol.getType(),
                    symbol.getValue()
            });
        }

        // 5. DISPLAY LEXICAL ERRORS

        for (LexicalError error : lexer.getErrors()) {

            lexicalErrorModel.addRow(new Object[]{
                    error.getLine(),
                    error.getColumn(),
                    "Lexical Error",
                    error.getMessage() + ": "
                            + error.getLexeme()
            });
        }

        // 6. DISPLAY PARSED STATEMENTS

        int statementCount = 1;

        for (Statement statement : statements) {

            statementModel.addRow(new Object[]{
                    statementCount++,
                    statement.toString()
            });
        }

        // 7. DISPLAY SYNTAX ERRORS

        for (SyntaxError error : parser.getErrors()) {

            syntaxErrorModel.addRow(new Object[]{
                    error.getLine(),
                    error.getColumn(),
                    error.getMessage(),
                    error.getLexeme()
            });
        }

        // 8. ANALYSIS SUMMARY

        int lexicalErrors =
                lexer.getErrors().size();

        int syntaxErrors =
                parser.getErrors().size();

        outputArea.setText(
                "COMPILER ANALYSIS COMPLETED\n\n" +

                "========== LEXICAL ANALYSIS ==========\n" +

                "Total Tokens: " + tokens.size() + "\n" +

                "Identifiers: " +
                lexer.getSymbolTable()
                     .getEntries()
                     .size() + "\n" +

                "Lexical Errors: " +
                lexicalErrors + "\n\n" +

                "========== SYNTAX ANALYSIS ==========\n" +

                "Parsed Statements: " +
                statements.size() + "\n" +

                "Syntax Errors: " +
                syntaxErrors + "\n\n" +

                "========== FINAL RESULT ==========\n" +

                "Total Errors: " +
                (lexicalErrors + syntaxErrors)
        );
    }

    // =========================
    // CLEAR RESULTS
    // =========================

    private void clearResults() {

        sourceArea.setText("");

        outputArea.setText(
                "Analysis results will appear here..."
        );

        clearTables();
    }

    private void clearTables() {

        tokenModel.setRowCount(0);

        symbolModel.setRowCount(0);

        lexicalErrorModel.setRowCount(0);

        statementModel.setRowCount(0);

        syntaxErrorModel.setRowCount(0);
    }

    // =========================
    // UI HELPERS
    // =========================

    private JPanel createSection(String title) {

        JPanel panel = new JPanel(
                new BorderLayout(0, 10)
        );

        panel.setBackground(PANEL);

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(228, 232, 238)
                        ),
                        new EmptyBorder(13, 14, 14, 14)
                )
        );

        JLabel heading = new JLabel(title);

        heading.setFont(
                new Font("SansSerif", Font.BOLD, 14)
        );

        heading.setForeground(TEXT);

        panel.add(heading, BorderLayout.NORTH);

        return panel;
    }

    private JPanel createTablePanel(
            DefaultTableModel model) {

        JPanel panel = new JPanel(new BorderLayout());

        panel.setBackground(PANEL);

        panel.setBorder(
                new EmptyBorder(10, 8, 8, 8)
        );

        JTable table = new JTable(model);

        table.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );

        table.setForeground(TEXT);

        table.setRowHeight(27);

        table.setGridColor(
                new Color(235, 238, 242)
        );

        table.setSelectionBackground(
                new Color(225, 237, 250)
        );

        table.setSelectionForeground(TEXT);

        table.setFillsViewportHeight(true);

        table.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        table.getTableHeader().setBackground(
                new Color(242, 245, 249)
        );

        table.getTableHeader().setForeground(TEXT);

        table.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(table);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        new Color(230, 234, 240)
                )
        );

        panel.add(
                scrollPane,
                BorderLayout.CENTER
        );

        return panel;
    }

    private JButton createButton(
            String text,
            Color background,
            Color foreground) {

        JButton button = new JButton(text);

        button.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        button.setForeground(foreground);

        button.setBackground(background);

        button.setFocusPainted(false);

        button.setBorder(
                new EmptyBorder(9, 18, 9, 18)
        );

        button.setCursor(
                new java.awt.Cursor(
                        java.awt.Cursor.HAND_CURSOR
                )
        );

        return button;
    }

    private static DefaultTableModel createModel(
            String[] columns) {

        return new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(
                    int row,
                    int column) {

                return false;
            }
        };
    }

    // =========================
    // MAIN
    // =========================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {

                UIManager.setLookAndFeel(
                        UIManager.getSystemLookAndFeelClassName()
                );

            } catch (Exception ignored) {

                // Use default look and feel
            }

            new LexicalAnalyzerUI().setVisible(true);
        });
    }
}
