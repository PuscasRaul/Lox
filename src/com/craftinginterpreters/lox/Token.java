package com.craftinginterpreters.lox;

public class Token {

    final TokenType type;
    final String lexeme;
    final Object literal;
    final int line;

    public Token(
                 TokenType type,
                 String lexeme,
                 Object literal,
                 int line
                 ) {
       this.line = line;
       this.lexeme = lexeme;
       this.type = type;
       this.literal = literal;
    }

    public String toString() {
        return this.type + " " + this.lexeme + " " + this.literal;
    }
}
