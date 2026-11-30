package texo;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static texo.TokenType.*;

class ParserTest {
    private Parser createParser(String source) {
        Lexer lexer = new Lexer(source);
        List<Token> tokens = lexer.scanTokens();

        assertFalse(
                lexer.hasErrors(),
                String.join("\n", lexer.getErrors())
        );

        return new Parser(tokens);
    }

    private Expr parse(String source) {
        Parser parser = createParser(source);
        Expr expression = parser.parseExpression();

        assertFalse(
                parser.hasErrors(),
                String.join("\n", parser.getErrors())
        );

        assertNotNull(expression);
        return expression;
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

    @Test
    void precedenceTest() {
        Expr expression = parse("2 + 3 * 4");

        assertInstanceOf(Expr.Binary.class, expression);

        Expr.Binary addition = (Expr.Binary) expression;

        assertEquals(ADD, addition.operator().type);
        assertEquals(2.0, ((Expr.Literal) addition.left()).value());

        assertInstanceOf(Expr.Binary.class, addition.right());

        Expr.Binary multi = (Expr.Binary) addition.right();

        assertEquals(MULTIPLY, multi.operator().type);

        assertEquals(3.0, ((Expr.Literal) multi.left()).value());
    }

    @Test
    void parenthPrecedence() {
        Expr expression = parse("(2 + 3) * 4");

        Expr.Binary multi = (Expr.Binary) expression;

        assertEquals(MULTIPLY, multi.operator().type);

        assertInstanceOf(Expr.Grouping.class, multi.left());

        Expr.Grouping grouping = (Expr.Grouping) multi.left();

        Expr.Binary addition = (Expr.Binary) grouping.expression();

        assertEquals(ADD, addition.operator().type);
    }

    @Test
    void parseUnary() {
        Expr expression = parse("-5");

        assertInstanceOf(Expr.Unary.class, expression);

        Expr.Unary unary = (Expr.Unary) expression;

        assertEquals(SUBTRACT, unary.operator().type);
        assertEquals(5.0, ((Expr.Literal) unary.right()).value());
    }

    @Test
    void reportNoCloseParen() {
        Parser parser = createParser("(2 + 3");

        Expr expression = parser.parseExpression();

        assertNull(expression);
        assertTrue(parser.hasErrors());

        assertTrue(parser.getErrors().get(0).contains("Expected ')'"));
    }

    @Test
    void parsesFunctionCall() {
        Expr expression = parse("multiply(2, 3 + 4)");

        assertInstanceOf(Expr.Call.class, expression);

        Expr.Call call = (Expr.Call) expression;

        assertInstanceOf(Expr.Variable.class, call.callee());

        Expr.Variable callee = (Expr.Variable) call.callee();

        assertEquals("multiply", callee.name().text);
        assertEquals(2, call.arguments().size());

        assertEquals(2.0, ((Expr.Literal) call.arguments().get(0)).value());

        assertInstanceOf(Expr.Binary.class, call.arguments().get(1));

        Expr.Binary addition = (Expr.Binary) call.arguments().get(1);

        assertEquals(ADD, addition.operator().type);
    }

    @Test
    void parseAssign() {
        Expr expression = parse("result = 2 + 3");

        assertInstanceOf(Expr.Assign.class, expression);

        Expr.Assign assignment = (Expr.Assign) expression;

        assertEquals("result", assignment.name().text);

        assertInstanceOf(Expr.Binary.class, assignment.value());

        Expr.Binary addition = (Expr.Binary) assignment.value();

        assertEquals(ADD, addition.operator().type);
    }

    @Test
    void assignmentGoesRight() {
        Expr expression = parse("a = b = 10");

        Expr.Assign first = (Expr.Assign) expression;

        assertEquals("a", first.name().text);
        assertInstanceOf(Expr.Assign.class, first.value());

        Expr.Assign second = (Expr.Assign) first.value();

        assertEquals("b", second.name().text);
        assertEquals(10.0, ((Expr.Literal) second.value()).value());
    }

    @Test
    void badAssignTarget() {
        Parser parser = createParser("(2 + 3) = 10");

        Expr expression = parser.parseExpression();

        assertNull(expression);
        assertTrue(parser.hasErrors());

        assertTrue(parser.getErrors().get(0).contains("Invalid assignment target"));
    }

    @Test
    void parsePrint() {
        List<Stmt> statements = parseProgram("print 2 + 3;");

        assertEquals(1, statements.size());
        assertInstanceOf(Stmt.Print.class, statements.get(0));

        Stmt.Print print = (Stmt.Print) statements.get(0);

        assertInstanceOf(Expr.Binary.class, print.expression());
    }

    @Test
    void parseMultipleStatements() {
        List<Stmt> statements = parseProgram("""
                result = 10;
                multiply(result);
                """);

        assertEquals(2, statements.size());

        Stmt.Expression first = (Stmt.Expression) statements.get(0);
        Stmt.Expression second = (Stmt.Expression) statements.get(1);

        assertInstanceOf(Expr.Assign.class, first.expression());
        assertInstanceOf(Expr.Call.class, second.expression());
    }

    @Test
    void parsesFuncDeclaration() {
        List<Stmt> statements = parseProgram("""
                start multiply in(a, b)
                    out a * b;
                end
                """);

        assertEquals(1, statements.size());

        Stmt.Function function = assertInstanceOf(Stmt.Function.class, statements.getFirst());

        assertEquals("multiply", function.name().text);
        assertEquals(2, function.parameters().size());
        assertEquals("a", function.parameters().get(0).text);
        assertEquals("b", function.parameters().get(1).text);
        assertEquals(1, function.body().size());

        Stmt.Return retStatment = assertInstanceOf(Stmt.Return.class, function.body().getFirst());

        Expr.Binary multi = assertInstanceOf(Expr.Binary.class, retStatment.value());

        assertEquals(MULTIPLY, multi.operator().type);
    }

    @Test
    void parseFunctionNoParameters() {
        List<Stmt> statements = parseProgram("""
                start greeting
                    print "Hello";
                end
                
                greeting();
                """);

        assertEquals(2, statements.size());

        Stmt.Function function = assertInstanceOf(Stmt.Function.class, statements.get(0));

        assertEquals("greeting", function.name().text);
        assertTrue(function.parameters().isEmpty());
        assertEquals(1, function.body().size());

        Stmt.Expression callStmt = assertInstanceOf(Stmt.Expression.class, statements.get(1));

        assertInstanceOf(Expr.Call.class, callStmt.expression());
    }

    @Test
    void reportMissingEnd() {
        Parser parser = createParser("""
                start broken
                    print "Missing end";
                """);

        parser.parse();

        assertTrue(parser.hasErrors());
        assertTrue(parser.getErrors().stream().anyMatch(error ->
                error.contains("Expected 'end' after function body.")));
    }

    @Test
    void parsesIfStatement() {
        List<Stmt> statements = parseProgram("""
                if score >= 10 then
                    print "big";
                end
                """);

        assertEquals(1, statements.size());

        Stmt.If ifStatement = assertInstanceOf(Stmt.If.class, statements.getFirst());

        Expr.Binary condition = assertInstanceOf(Expr.Binary.class, ifStatement.condition());

        assertEquals(GREATER_EQUAL, condition.operator().type);
        assertEquals(1, ifStatement.thenBranch().size());
        assertTrue(ifStatement.elseBranch().isEmpty());
        assertInstanceOf(Stmt.Print.class, ifStatement.thenBranch().getFirst());
    }

    @Test
    void parsesIfElse() {
        List<Stmt> statements = parseProgram("""
                if score >= 10 then
                    print "big";
                else
                    print "small";
                end
                """);
        Stmt.If ifStatement = assertInstanceOf(Stmt.If.class, statements.getFirst());

        assertEquals(1, ifStatement.thenBranch().size());
        assertEquals(1, ifStatement.elseBranch().size());

        assertInstanceOf(Stmt.Print.class, ifStatement.thenBranch().getFirst());
        assertInstanceOf(Stmt.Print.class, ifStatement.elseBranch().getFirst());
    }

    @Test
    void missingThen() {
        Parser parser = createParser("""
                if true
                    print "hello";
                end
                """);

        parser.parse();

        assertTrue(parser.hasErrors());
        assertTrue(parser.getErrors().stream().anyMatch(error ->
                error.contains("Expected 'then' after if condition.")));
    }

    @Test
    void parsesWhileStatement() {
        List<Stmt> statements = parseProgram("""
                while count < 10 do
                    print count;
                    count = count + 1;
                end
                """);

        assertEquals(1, statements.size());

        Stmt.While whileStatement = assertInstanceOf(Stmt.While.class, statements.getFirst());

        Expr.Binary condition = assertInstanceOf(Expr.Binary.class, whileStatement.condition());

        assertEquals(LESS, condition.operator().type);
        assertEquals(2, whileStatement.body().size());

        assertInstanceOf(Stmt.Print.class, whileStatement.body().get(0));

        Stmt.Expression assignmentStatement = assertInstanceOf(Stmt.Expression.class, whileStatement.body().get(1));

        assertInstanceOf(Expr.Assign.class, assignmentStatement.expression());
    }

    @Test
    void reportsNoDo() {
        Parser parser = createParser("""
                while count < 10
                    print count;
                end
                """);

        parser.parse();
        assertTrue(parser.hasErrors());
        assertTrue(parser.getErrors().stream().anyMatch(error ->
                error.contains("Expected 'do' after while condition.")));
    }

    @Test
    void rejectsUnreachableOutOutsideFunction() {
        Parser parser = createParser("""
            if false then
                out 99;
            end
            """);

        parser.parse();

        assertTrue(parser.getErrors().stream().anyMatch(error ->
                error.contains("'out' can only be used inside a function.")));
    }
}