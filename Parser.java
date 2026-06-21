import java.util.ArrayList;
import java.util.List;

public class Parser {
    private List<Token> tokens;
    private int pos = 0;
    private Token currentToken;
    public List<String> errors = new ArrayList<>();

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
        this.currentToken = tokens.isEmpty() ? null : tokens.get(0);
    }

    private void advance() {
        pos++;
        if (pos < tokens.size()) {
            currentToken = tokens.get(pos);
        }
    }

    private Token match(TokenType expected) throws ParseException {
        if (currentToken.type == expected) {
            Token t = currentToken;
            advance();
            return t;
        } else {
            reportError("Esperado '" + expected + "', mas encontrado '" + currentToken.value + "'");
            throw new ParseException();
        }
    }

    private void reportError(String message) {
        errors.add("Erro Sintático na linha " + currentToken.line + ": " + message);
    }

    private void synchronize() {
        advance();
        while (currentToken.type != TokenType.EOF) {
            if (currentToken.type == TokenType.LET || currentToken.type == TokenType.PRINT) {
                return;
            }
            if (currentToken.type == TokenType.SEMICOLON) {
                advance();
                return;
            }
            advance();
        }
    }

    static abstract class AST { }
    
    static class Program extends AST {
        List<AST> statements;
        Program(List<AST> statements) { this.statements = statements; }
    }
    
    static class Decl extends AST {
        String id; AST expr;
        Decl(String id, AST expr) { this.id = id; this.expr = expr; }
        @Override public String toString() { return "Decl: " + id + " = " + expr; }
    }
    
    static class PrintStmt extends AST {
        AST expr;
        PrintStmt(AST expr) { this.expr = expr; }
        @Override public String toString() { return "Print: " + expr; }
    }
    
    static class BinOp extends AST {
        AST left; String op; AST right;
        BinOp(AST left, String op, AST right) { this.left = left; this.op = op; this.right = right; }
        @Override public String toString() { return "(" + left + " " + op + " " + right + ")"; }
    }
    
    static class NumberNode extends AST {
        String value;
        NumberNode(String value) { this.value = value; }
        @Override public String toString() { return value; }
    }
    
    static class Var extends AST {
        String name;
        Var(String name) { this.name = name; }
        @Override public String toString() { return name; }
    }

    public Program parse() {
        List<AST> stmts = new ArrayList<>();
        while (currentToken.type != TokenType.EOF) {
            try {
                stmts.add(statement());
            } catch (ParseException e) {
                synchronize();
            }
        }
        return new Program(stmts);
    }

    private AST statement() throws ParseException {
        if (currentToken.type == TokenType.LET) {
            return declaration();
        } else if (currentToken.type == TokenType.PRINT) {
            return printStatement();
        } else {
            reportError("Comando inválido. Esperado 'let' ou 'print'");
            throw new ParseException();
        }
    }

    private AST declaration() throws ParseException {
        match(TokenType.LET);
        String id = match(TokenType.ID).value;
        match(TokenType.ASSIGN);
        AST expr = expression();
        match(TokenType.SEMICOLON);
        return new Decl(id, expr);
    }

    private AST printStatement() throws ParseException {
        match(TokenType.PRINT);
        AST expr = expression();
        match(TokenType.SEMICOLON);
        return new PrintStmt(expr);
    }

    private AST expression() throws ParseException {
        AST node = term();
        while (currentToken.type == TokenType.PLUS || currentToken.type == TokenType.MINUS) {
            String op = currentToken.value;
            advance();
            node = new BinOp(node, op, term());
        }
        return node;
    }

    private AST term() throws ParseException {
        AST node = factor();
        while (currentToken.type == TokenType.TIMES || currentToken.type == TokenType.DIV) {
            String op = currentToken.value;
            advance();
            node = new BinOp(node, op, factor());
        }
        return node;
    }

    private AST factor() throws ParseException {
        Token t = currentToken;
        if (t.type == TokenType.INT || t.type == TokenType.REAL) {
            advance();
            return new NumberNode(t.value);
        } else if (t.type == TokenType.ID) {
            advance();
            return new Var(t.value);
        } else if (t.type == TokenType.LPAREN) {
            advance();
            AST node = expression();
            match(TokenType.RPAREN);
            return node;
        } else {
            reportError("Fator inválido. Esperado número, variável ou '('");
            throw new ParseException();
        }
    }
    
    static class ParseException extends Exception {}
}