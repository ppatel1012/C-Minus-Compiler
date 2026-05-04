/*
  Created By: POOJA
  File Name: cminus.flex
  To Build: jflex tiny.flex

  and then after the parser is created
    javac Lexer.java
*/
   

import java_cup.runtime.*;
      
%%

%class Lexer

%eofval{
  return null;
%eofval};

%line
%column
    
%cup
   
%{   
    private Symbol symbol(int type) {
        return new Symbol(type, yyline, yycolumn);
    }
    
    private Symbol symbol(int type, Object value) {
        return new Symbol(type, yyline, yycolumn, value);
    }
%}
   

LineTerminator = \r|\n|\r\n
WhiteSpace     = {LineTerminator} | [ \t\f]
digit          = [0-9]
number         = {digit}+
//letter         = [a-zA-Z]
id             = [_a-zA-Z][_a-zA-Z0-9]*

%%

"if"        { return symbol(sym.IF); }
"else"      { return symbol(sym.ELSE); }
"while"     { return symbol(sym.WHILE); }
"return"    { return symbol(sym.RETURN); }
"int"       { return symbol(sym.INT); }
"void"      { return symbol(sym.VOID); }
"bool"      { return symbol(sym.BOOL); }  /* added bool keyword */
"true"      { return symbol(sym.TRUE); }
"false"     { return symbol(sym.FALSE); }

"<="        { return symbol(sym.LTEQ); }
">="        { return symbol(sym.GTEQ); }
"=="        { return symbol(sym.EQEQ); }
"!="        { return symbol(sym.NOTEQ); }
"&&"        { return symbol(sym.AND); }
"||"        { return symbol(sym.OR); }
"~"         { return symbol(sym.NOT); }    /* added NOT operator */

"<"         { return symbol(sym.LT); }
">"         { return symbol(sym.GT); }
"="         { return symbol(sym.ASSIGN); }

"+"         { return symbol(sym.PLUS); }
"-"         { return symbol(sym.MINUS); }
"*"         { return symbol(sym.TIMES); }
"/"         { return symbol(sym.OVER); }

";"         { return symbol(sym.SEMI); }
","         { return symbol(sym.COMMA); }

"("         { return symbol(sym.LPAREN); }
")"         { return symbol(sym.RPAREN); }
"["         { return symbol(sym.LBRACK); }
"]"         { return symbol(sym.RBRACK); }
"{"         { return symbol(sym.LBRACE); }
"}"         { return symbol(sym.RBRACE); }

{id}        { return symbol(sym.ID, yytext()); }
{number}    { return symbol(sym.NUM, yytext()); }

"/*"([^*]|\*+[^*/])*\*+"/"    { /* skip comments */ }
"//".* { /* skip comment bruhe */ }

{WhiteSpace}+ { /* skip */ }

. { 
    System.err.println("Lexical error at line " + (yyline+1) +
                       " column " + (yycolumn+1) +
                       ": invalid character '" + yytext() + "'");
    return symbol(sym.ERROR, yytext());
}