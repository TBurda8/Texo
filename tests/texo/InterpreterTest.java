package texo;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.io.StringReader;

import static org.junit.jupiter.api.Assertions.*;

class InterpreterTest {

    private String runProgram(String source) {
        return runProgram(source, "");
    }

    private String runProgram(String source, String input) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();

        Interpreter interpreter = new Interpreter(new StringReader(input), new PrintStream(bytes));

        interpreter.interpret(parseProgram(source));

        return bytes.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    private List<Stmt> parseProgram(String source) {
        Lexer lexer = new Lexer(source);
        List<Token> tokens = lexer.scanTokens();

        assertFalse(lexer.hasErrors(), String.join("\n", lexer.getErrors()));

        Parser parser = new Parser(tokens);
        List<Stmt> statements = parser.parse();

        assertFalse(parser.hasErrors(), String.join("\n", parser.getErrors()));

        return statements;
    }

    private Expr parseExpression(String source) {
        Lexer lexer = new Lexer(source);
        List<Token> tokens = lexer.scanTokens();

        assertFalse(lexer.hasErrors(), String.join("\n", lexer.getErrors()));

        Parser parser = new Parser(tokens);
        Expr expression = parser.parseExpression();

        assertFalse(parser.hasErrors(), String.join("\n", parser.getErrors()));

        return expression;
    }

    private Object evaluate(String source) {
        return new Interpreter().evaluate(parseExpression(source));
    }

    @Test
    void evaluatePrecedence() {
        assertEquals(14.0, evaluate("2 + 3 * 4"));
        assertEquals(20.0, evaluate("(2 + 3) * 4"));
    }

    @Test
    void evaluateAddition() {
        assertEquals("One Two", evaluate("\"One\" + \" \" + \"Two\""));
        assertEquals(5.0, evaluate("4 + 1"));
        RuntimeError error = assertThrows(RuntimeError.class, () -> evaluate("\"hello\" + 2"));
        assertEquals("Operator '+' requires two numbers or two strings.", error.getMessage());
    }

    @Test
    void evaluateComparison() {
        assertEquals(true, evaluate("10 >= 5"));
        assertEquals(false, evaluate("10 < 5"));
        assertEquals(true, evaluate("3 == 3"));
    }

    @Test
    void evaluatesUnary() {
        assertEquals(-5.0, evaluate("-5"));
        assertEquals(true, evaluate("!false"));
    }

    @Test
    void reportsBadOperand() {
        RuntimeError error = assertThrows(
                RuntimeError.class, () -> evaluate("\"hello\" - 2")
        );

        assertTrue(error.getMessage().contains("requires numbers"));
    }

    @Test
    void reportsDivByZero() {
        RuntimeError error = assertThrows(
                RuntimeError.class, () -> evaluate("10 / 0")
        );

        assertEquals("Cannot divide by zero.", error.getMessage());
    }

    @Test
    void storesAndUpdatesVar() {
        Interpreter interpreter = new Interpreter();

        Object first = interpreter.evaluate(parseExpression("num = 10"));
        Object second = interpreter.evaluate(parseExpression("num = num + 5"));
        assertEquals(10.0, first);
        assertEquals(15.0, second);
    }

    @Test
    void chainDeclaration() {
        Interpreter interpreter = new Interpreter();

        assertEquals(10.0, interpreter.evaluate(parseExpression("a = b = 10")));
        assertEquals(10.0, interpreter.evaluate(parseExpression("a")));
        assertEquals(10.0, interpreter.evaluate(parseExpression("b")));
    }

    @Test
    void undefinedVar() {
        Interpreter interpreter = new Interpreter();

        RuntimeError error = assertThrows(RuntimeError.class, () -> interpreter.evaluate(
                parseExpression("missing")
        ));

        assertEquals("Undefined variable 'missing'.", error.getMessage());
    }

    @Test
    void executesAssignAndPrint() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();

        Interpreter interpreter = new Interpreter(new PrintStream(bytes));

        interpreter.interpret(parseProgram("""
                score = 10;
                score = score + 5;
                print score;
                """));
        String result = bytes.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");

        assertEquals("15\n", result);
    }

    @Test
    void printsTexoValues() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();

        Interpreter interpreter = new Interpreter(new PrintStream(bytes));

        interpreter.interpret(parseProgram("""
                print "hello";
                print true;
                print 2.5;
                print 2;
                """));

        String result = bytes.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");

        assertEquals("""
                hello
                true
                2.5
                2
                """, result);
    }

    @Test
    void correctIf() {
        assertEquals("""
                large
                small
                """, runProgram("""
                score = 12;
                
                if score >= 10 then
                    print "large";
                else
                    print "wrong";
                end
                
                if score < 10 then
                    print "wrong";
                else
                    print "small";
                end
                """));
    }

    @Test
    void executesWhile() {
        assertEquals("""
                0
                1
                2
                """, runProgram("""
                count = 0;
                
                while count < 3 do
                    print count;
                    count = count + 1;
                end
                """));
    }

    @Test
    void noNonBoolConditions() {
        RuntimeError error = assertThrows(
                RuntimeError.class, () -> runProgram("""
                        if 10 then
                            print "invalid";
                        end
                        """)
        );

        assertEquals("Conditions must evaluate to a boolean.", error.getMessage());
    }

    @Test
    void readsInput() {
        assertEquals("""
                Guy Name
                20
                accepted
                """, runProgram("""
                put name;
                put number;
                put accepted;
                
                print name;
                print number + 1;
                
                if accepted then
                    print "accepted";
                end
                """, """
                Guy Name
                19
                true
                """));
    }

    @Test
    void reportsMissingPut() {
        RuntimeError error = assertThrows(
                RuntimeError.class, () -> runProgram("""
                        put name;
                        print name;
                        """)
        );

        assertEquals("No input available for 'name'.", error.getMessage());
    }

    @Test
    void callsFunctionLocalScope() {
        assertEquals("""
                5
                100
                """, runProgram("""
                value = 100;
                
                start show in(value)
                    value = value + 1;
                    print value;
                end
                
                show(4);
                print value;
                """));
    }

    @Test
    void rejectBadArgs() {
        RuntimeError error = assertThrows(
                RuntimeError.class,
                () -> runProgram("""
                        start greet in(name)
                            print name;
                        end
                        
                        greet();
                        """)
        );

        assertEquals("Expected 1 arguments but received 0.", error.getMessage());
    }

    @Test
    void rejectsCallingNotFunc() {
        RuntimeError error = assertThrows(
                RuntimeError.class,
                () -> runProgram("""
                        number = 10;
                        number();
                        """)
        );

        assertEquals("Can only call functions.", error.getMessage());
    }

    @Test
    void functionReturnsVal() {
        assertEquals("""
                20
                """, runProgram("""
                start multiply in(a, b)
                    out a * b;
                end
                
                print multiply(4, 5);
                """));
    }

    @Test
    void returnStopsFunction() {
        assertEquals("""
                before
                5
                """, runProgram("""
                start example
                    print "before";
                    out 5;
                    print after;
                end
                
                print example();
                """));
    }

    @Test
    void functionRecursion() {
        assertEquals("""
                24
                """, runProgram("""
                start factorial in(number)
                    if number <= 1 then
                        out 1;
                    end
                    
                    out number * factorial(number - 1);
                end
                
                print factorial(4);
                """));
    }

    @Test
    void noReturnOutOfFunc() {
        RuntimeError error = assertThrows(
                RuntimeError.class,
                () -> runProgram("""
                        out 5;
                        """)
        );

        assertEquals("'out' can only be used inside a function.", error.getMessage());
    }

}