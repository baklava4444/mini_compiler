a small concept base compiler :
wht this comopiler supports =>
program        → statement*

statement      → declaration
               | assignment
               | expression_statement

declaration    → type IDENTIFIER (= expression)? ;

assignment     → IDENTIFIER = expression ;

expression     → term (('+' | '-') term)*

term           → unary (('*' | '/') unary)*

unary          → ('+' | '-') unary
               | primary

primary        → NUMBER
               | IDENTIFIER
               | '(' expression ')'

type           → int | float | double | char

i will update it soon .....
