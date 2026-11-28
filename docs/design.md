## Design

### Overview - 

Texo is a tree- walk interpreter in Java. 
A source file passes through multiple stages before any output.

```bash
Texo source file 
        ->
      Lexer
        ->
      Tokens
        ->
      Parser
        ->
Abstract Syntax Tree
        ->
    Interpreter
        ->
   Program Output
```

#### Lexer 

Lexer.java converts the source file into a list of tokens, which
each contain the token type, source text, a literal value if it needs one
, a line number, and a column number.

It recognizes identifiers, keywords, numbers, strings, punctuation, operators, 
and comments.
It reports bad input. 
It than adds a end of file token after the file is scanned. 

#### Parser

Parser.java converts the token list into the abstract syntax tree.
It recursively goes down through grammar levels, going from assignment, to
equality, comparison, terms, factor, unary, call, and primary. This creates operator 
precedence. The parser also records errors and where they are, than reports them at the end.


#### Abstract Syntax Tree

Expr.java and Stmt.java are the AST through using sealed interfaces and Java records.
Expression nodes represent values and operations, which are literals, variables,
assignments, unary operations, binary operations, grouping, and function calls.
Statement nodes represent actions, which are expressions statements, printing, input
conditionals, loops, functions, and returns. Records are used to keep nodes small, understandable,
and immutable.

#### Interpreter

Interpreter.java passes through the AST and evaluates each node. 

Expressions create values and statements do actions. The interpreter also works the 
runtime behavior, like requirements, division by zero, undefined variables, arguments,
callable value issues, and using out. 

#### Environments and Scope

Environment.java stores variable names and their values. 

A environment can have a enclosing environment with it, and variables are looked up through a chain
of environments if there are multiple. The global program has one environment, and each function creates their own,
enclosed by the global.

Function parameters are inside the local environment, and assignments in the function are
local as well. The function can read values from the enclosing environment. 

Conditionals and loops use the current environment.

#### Functions

A function declaration is represented by TexoFunction.

Each function stores a AST declaration, parameter list, body, and it's environment. 

TexoCallable provides the argument count and the call operation for the function. 
Before calling a function, each argument is checked to match the parameters.

#### Return Values

The out keyword stops a function immediately, which is implemented through ReturnSignal,
a internal java exception. It carries the "Signal" through statements to TexoFunction, which
catches it and passes the result. It's not a error, it just is helpful is controlling 
how returns work. 

#### Errors

Texo reports three types of errors, Lexer errors, Parser errors, and Runtime errors.

Lexer errors are for invalid source chars and bad literals.
Parser errors are for bad program structure.
Runtime errors are for bad operations when executed. 

Errors have line and column info when it is possible. 

There are exit codes for the command line runner, 64 for invalid command use, 
65 for lexer or parser errors, 66 for missing or unreadable files, and 
70 for runtime errors. 



