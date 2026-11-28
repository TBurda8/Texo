
# Texo Language Specification

**Version:** 1.0.0  
**Status:** Version 1 Complete, Future features in development

## 1. Language Overview

### 1.1 Design

Texo is a general-purpose programming language with lightweight syntax designed 
to be easy to read and understand.

Texo source files use the .texo extension.

Source code will be tokenized, parsed into an abstract syntax tree,
and then interpreted.

## 2. Lexical Structure

### 2.1 Whitespace

Spaces, tabs, carriage returns, and line breaks separate tokens and are otherwise ignored.

Texo does not use indentation to define blocks. Blocks end with the end keyword.

### 2.2 Comments

Single-line comments begin with `#`.

```texo
# This is a single-line comment.
```

Multiline comments begin with `#/` and end with `/#`.

```texo
#/
This is a multiline comment.
It can have multiple lines.
/#
```

### 2.3 Identifiers

Identifiers name variables and functions. They are case-sensitive and cannot be reserved keywords.

Current rules:

- The first character must be a letter or underscore (`_`).
- Remaining characters can include letters, digits, and underscores.
- Identifiers are case sensitive.
- Reserved keywords cannot be used as identifiers.

### 2.4 Reserved Keywords

| Keyword | Purpose |
| --- | --- |
| `start` | Begins a function declaration |
| `in` | Introduces function parameters |
| `out` | Returns a value from a function |
| `end` | Terminates a block |
| `print` | Writes to standard output |
| `if` | Begins conditional execution |
| `then` | Begins a conditional block |
| `else` | Introduces an alternative conditional branch |
| `while` | Begins a conditional loop |
| `do` | Begins a loop body |
| `put` | Reads user input |
| 'true' | Boolean true value |
| 'false' | Boolean false value |

### 2.5 Literals

| Literal type | Examples |
| --- | --- |
| Number | `0`, `10`, `0.5` |
| String | `"Hello World!"` |
| Boolean | `true`, `false` |

All numbers are floating point values, and whole numbers are printed without a 
trailing .0.

Strings currently do not support line breaks or escape sequences. Strings can be concatenated
with '+' operator. Both operands must be strings, combining with another value creates
a runtime error.

### 2.6 Operators and Delimiters

| Symbol | Purpose |
| --- | --- |
| `=` | Assignment |
| `+` | Addition and string concatenation |
| `-` | Subtraction |
| `*` | Multiplication |
| `/` | Division |
| `==` | Equality comparison |
| `!=` | Inequality comparison |
| `>` | Greater-than comparison |
| `<` | Less-than comparison |
| `>=` | Greater-than or Equals comparison |
| `<=` | Less-than or Equals comparison |
| `!` | Negation |
| `;` | Statement terminator |
| `,` | Separator |
| `(` `)` | Grouping |

## 3. Expressions

### 3.1 Value Types

Texo uses numbers, strings, booleans, functions, and a internal empty return value.

### 3.2 Operator Precedence

Standard arithmetic precedence. Parentheses override the usual order of operations.

| Operator | Type | Associativity |
| --- | --- | ---|
| () | Grouping | left-to-right |
| ! - | Unary Operators | right-to-left |
| * / | Arithmetic Operators | left-to-right|
| + - | Arithmetic Operators | left-to-right |
| >, >=, <, <= | Comparison | left-to-right |
| ==, != | Equality | left-to-right |
| = | Assignment | right-to-left |

### 3.3 Operator Associativity

Binary operators with equal precedence will be evaluated from left to right.
Unary operators and assignment group from right to left.

### 3.4 Grouping

Parentheses group expressions and override normal operator precedence.

## 4. Statements

Most statements end with semicolons. Block declarations and end keywords do not.

### 4.1 Variable Declarations

Variables are created implicitly on their first assignment, without a separate declaration keyword.

**Syntax:**

```texo
identifier = expression;
```

**Example:**

```texo
count = 10;
```

Rules:

- Variable names are case-sensitive.
- Assignment statements end with a semicolon (`;`).
- The right-hand expression is evaluated before the value is assigned.
- Referencing an undefined variable produces an error.

### 4.2 Assignment

Assignments to an existing variable update its stored value.

```texo
count = 10;
count = count + 5;
```

### 4.3 Output and Input

The `print` statement evaluates an expression and displays its value, with a line break after.

```texo
print count;
```

The 'put' statement reads line from input and assigns it to a variable. 
True or false become booleans, numeric input becomes numbers, and everything
else is made a string. If no input is available, Texo produces a runtime error.

### 4.4 Conditional Statements

Conditionals must evaluate to booleans.

**Single-line form:**

```texo
if condition then
   statement;
end
```

**Multiline form:**

```texo
if condition then
    statements
else
    statements
end
```

### 4.5 Loops

A while loop repeats while its condition evaluates to true.

## 5. Functions

### 5.1 Declaration

Functions are declared at the top level with start.

```texo
start multiply in(a, b)
    out a * b;
end
```

Functions without parameters can remove in.

```texo
start greeting
    print "Hello";
end
```

Empty parameter lists like ```in()``` are valid.

Nested function declarations are not supported.

### 5.2 Calls and Return

Functions are called with parentheses. Arguments are evaluated before the body, and must
match the parameter count. The out keyword exits the function and supplies the result. 
It cannot be used outside of functions, and if a function does not have it, the function
returns a internal empty value.

### 5.3 Scope

Each function creates a local environment.

Function parameters and assignments are stored locally. Functions can read values from their
enclosing environment. Assignments in a function do not overwrite enclosing variables.

Conditionals and loop bodies use the current environment and do not make separate scopes.

### 5.4 Recursion

Functions can call themselves recursively.

## 6. Errors

Texo reports three types of errors. Lexer, parser, and runtime. Location is included if possible.

## 7. Formal Grammar

The canonical Texo grammar is maintained in
[`docs/grammar.ebnf`](grammar.ebnf).

Some rules cannot be represented in the grammar, like variable existence, argument counts, 
operand types, and out placement.

## 8. Limitations

Texo V1 does not include:

- Collection types
- Logical and or or 
- Modules or imports
- Libraries
- Nested functions
- Block level scope
