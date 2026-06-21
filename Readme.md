Trabalho: Mini Compilador (Lexer + Parser)
Linguagem: MiniCalc

Arquivos inclusos:
- lexer.flex (Regras léxicas do JFlex)
- Código fonte em Java (Main, Parser, Token, TokenType, Lexer)
- testeAcerto.txt (Código de exemplo válido)
- testeDeErro.txt (Código de exemplo com erro para acionar o Panic Mode)

PASSO A PASSO PARA EXECUÇÃO (Terminal):

1. Para compilar todos os arquivos Java:
   javac *.java

2. TESTE 1 (Sucesso): Para ver a árvore sintática sendo gerada perfeitamente:
   java Main testeAcerto.txt

3. TESTE 2 (Panic Mode): Para testar a recuperação de erros sintáticos:
   java Main testeDeErro.txt