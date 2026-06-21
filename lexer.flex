%%
%public
%class Lexer
%type Token
%line
%column

%{
    // Função auxiliar para criar os tokens mais facilmente com a linha atual
    private Token criarToken(TokenType type) {
        return new Token(type, yytext(), yyline + 1);
    }
%}

/* Macros de Expressões Regulares */
Letra      = [A-Za-z_]
Digito     = [0-9]
Id         = {Letra}({Letra}|{Digito})*
Inteiro    = {Digito}+
Real       = {Digito}+\.{Digito}+
Espaco     = [ \t\r\n]+
Comentario = "//".*

%%

<YYINITIAL> {
    {Espaco}       { /* Ignorar espaços em branco */ }
    {Comentario}   { /* Ignorar comentários */ }
    
    /* Palavras Reservadas */
    "let"          { return criarToken(TokenType.LET); }
    "print"        { return criarToken(TokenType.PRINT); }
    
    /* Tipos de Dados e Identificadores */
    {Real}         { return criarToken(TokenType.REAL); }
    {Inteiro}      { return criarToken(TokenType.INT); }
    {Id}           { return criarToken(TokenType.ID); }
    
    /* Operadores e Pontuação */
    "="            { return criarToken(TokenType.ASSIGN); }
    "+"            { return criarToken(TokenType.PLUS); }
    "-"            { return criarToken(TokenType.MINUS); }
    "*"            { return criarToken(TokenType.TIMES); }
    "/"            { return criarToken(TokenType.DIV); }
    "("            { return criarToken(TokenType.LPAREN); }
    ")"            { return criarToken(TokenType.RPAREN); }
    ";"            { return criarToken(TokenType.SEMICOLON); }
    
    /* Regra de Erro Léxico: Qualquer caractere que não deu match acima */
    [^]            { System.err.println("Erro Léxico na linha " + (yyline + 1) + ": Caractere inválido '" + yytext() + "'"); }
    
    <<EOF>>        { return criarToken(TokenType.EOF); }
}