import java.io.FileReader;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {

        if (args.length == 0) {
            System.out.println("Erro: Nenhum arquivo de entrada fornecido.");
            System.out.println("Uso correto: java Main <arquivo_de_codigo.txt>");
            return;
        }

        String caminhoArquivo = args[0];
        System.out.println("=== INICIANDO MINI COMPILADOR ===");
        System.out.println("Compilando o arquivo: " + caminhoArquivo + "\n");

        Lexer lexer;
        try {
            lexer = new Lexer(new FileReader(caminhoArquivo));
        } catch (FileNotFoundException e) {
            System.out.println("Erro: O arquivo '" + caminhoArquivo + "' nao foi encontrado.");
            return;
        }

        List<Token> tokens = new ArrayList<>();
        Token t;

        do {
            t = lexer.yylex();
            if (t != null) {
                tokens.add(t);
            }
        } while (t != null && t.type != TokenType.EOF);

        System.out.println("--- TOKENS RECONHECIDOS (LÉXICO) ---");
        for (Token tok : tokens) {
            System.out.println(tok);
        }
        System.out.println("\n");

        Parser parser = new Parser(tokens);
        Parser.Program ast = parser.parse();

        if (!parser.errors.isEmpty()) {
            System.out.println("--- ERROS SINTÁTICOS REPORTADOS ---");
            for (String err : parser.errors) {
                System.out.println(err);
            }
            System.out.println("\nRecuperação por Pânico (Panic Mode) foi ativada.");
        } else {
            System.out.println("--- ÁRVORE SINTÁTICA (SINTÁTICO) ---");
            System.out.println("Programa");
            for (Parser.AST stmt : ast.statements) {
                String str = stmt.toString();

                if (str.startsWith("Decl: ") || str.startsWith("Print: ")) {
                    String[] parts = str.split(" = ", 2);
                    if (parts.length == 2 && parts[1].startsWith("(") && parts[1].endsWith(")")) {
                        if (!parts[1].substring(1, parts[1].length() - 1).contains("(")) {
                            str = parts[0] + " = " + parts[1].substring(1, parts[1].length() - 1);
                        }
                    }
                }
                System.out.println("  " + str);
            }
        }
    }
}