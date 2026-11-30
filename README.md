# Texo

## What Texo is

Texo is an experimental interpreted programming language built from scratch in Java as a CS final project. 
Right now, it is a small readable language and uses a lexer, parser, ASTs, and a interpreter. 
Texo programs run from ```.texo``` source files in the terminal.

![System diagram](docs/Project_Diagram.png)

## The Problem

I want a language I can continuously add features to as I need them and 
I want to fully understand the language, which Texo does.

## How It Works

Check out the documentation in the design file: [design.md](docs/design.md).

## V1 Features

Texo V1 supports:

- Numbers, strings, and booleans
- Arithmetic and comparison
- Implicitly declared variables
- Conditionals
- While loops
- Input and output from the terminal
- Functions with parameters and return values
- Local function scope
- Recursion
- Single-line and Multiline comments
- Lexer, Parser, and Runtime error reporting

### Example

```Texo
start factorial in(number)
    if number <= 1 then
        out 1;
    end
    
    out number * factorial(number - 1);
end

print factorial(5);
```
Output:
```120```

## Tech Stack

- **Language:** Bash / Java
- **Libraries:** JUnit
- **External tools:** IntelliJ IDEA, Git, GitHub

## Setup

Requirements: JDK 21+, Bash, curl for downloading JUnit

Clone the repo and run an example:

```bash
git clone https://github.com/TBurda8/Texo
cd Texo
./scripts/run.sh examples/hello.texo
```

Output: 

```Welcome to Texo!```

## Usage

Build Texo: ```./scripts/build.sh```

Run a Texo source file: ```./scripts/run.sh path/to/program.texo```

Run all tests: ```./scripts/test.sh```

## Project Structure

```bash
Texo/
  docs/ Language specification, grammar, documentation
  examples/ Example texo programs
  scripts/ Build, run, and test scripts
  src/texo/ Interpreter source code
  tests/texo/ JUnit test suite
```

## V1 Roadmap - Completed

- [x] Define language grammar and syntax
- [x] Implement lexer and tokenizer
- [x] Develop parser
- [x] Implement ASTs
- [x] Support for variables and expressions
- [x] Support conditionals and loops
- [x] Support errors
- [x] Implement functions and recursion
- [x] Support scope

### Schedule Feature

- [x] String concatenation using the `+` operator
    - This replaced the originally planned arrays feature so the extension
      could remain focused, testable, and complete.

### Future Work

- [ ] Arrays or other collection types
- [ ] Logical `and` and `or` operators
- [ ] Modules and imports
- [ ] Additional standard-library functions

## Demo

[Watch the 4 minute Texo video demo:](https://youtu.be/c3LCGA2fi-s)

## Documentation

docs/language-spec.md - language syntax and grammar
docs/design.md - design choices and reasoning
docs/grammar.ebnf - formal grammar written in EBNF notation
CHANGELOG.md - changelog for texo
LICENSE - MIT License
examples/ - texo programs
tests/ - tests for the language

## Acknowledgments

A particularly helpful source for some of the structure in Texo, mainly
the idea of recursive-descent parsing, the use of the ReturnSignal.java for 
exiting functions, and to establish good environments and scope,
was Robert Nystrom's [Crafting Interpreters](https://craftinginterpreters.com/).

## Author

Thomas Haraburda, https://github.com/TBurda8/
