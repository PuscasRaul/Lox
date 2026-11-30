package com.craftinginterpreters.lox;

import java.lang.Character;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.craftinginterpreters.lox.TokenType;

public class Scanner {
    private final String source;
    private final List<Token> tokens = new ArrayList<>();
    private int current = 0;
    private int start = 0;
    private int line = 1;
    private static final Map<String, TokenType> keywords;

    static {
        keywords = new HashMap<>();
        keywords.put("and",    TokenType.AND);
        keywords.put("class",  TokenType.CLASS);
        keywords.put("else",   TokenType.ELSE);
        keywords.put("false",  TokenType.FALSE);
        keywords.put("for",    TokenType.FOR);
        keywords.put("fun",    TokenType.FUN);
        keywords.put("if",     TokenType.IF);
        keywords.put("nil",    TokenType.NIL);
        keywords.put("or",     TokenType.OR);
        keywords.put("print",  TokenType.PRINT);
        keywords.put("return", TokenType.RETURN);
        keywords.put("super",  TokenType.SUPER);
        keywords.put("this",   TokenType.THIS);
        keywords.put("true",   TokenType.TRUE);
        keywords.put("var",    TokenType.VAR);
        keywords.put("while",  TokenType.WHILE);
    }

    public Scanner(String source) {
        this.source = source;
    }

    public List<Token> scanTokens() {
        while (!isAtEnd()) {
            start = current;
            scanToken();
        }

        tokens.add(new Token(TokenType.EOF, "", null, line));
            return tokens;
    }

    private boolean isAtEnd() {
        return this.current >= this.source.length();
    }

    private void scanToken() {
        char c = advance();
        switch (c) {
            case '(': addToken(TokenType.LEFT_PAREN); break;
            case ')': addToken(TokenType.RIGHT_PAREN); break;
            case '{': addToken(TokenType.LEFT_BRACE); break;
            case '}': addToken(TokenType.RIGHT_BRACE); break;
            case ',': addToken(TokenType.COMMA); break;
            case '.': addToken(TokenType.DOT); break;
            case '-': addToken(TokenType.MINUS); break;
            case '+': addToken(TokenType.PLUS); break;
            case ';': addToken(TokenType.SEMICOLON); break;
            case '*': addToken(TokenType.STAR); break;
            case '!':
                addToken(
                    match('=') ? TokenType.BANG_EQUAL : TokenType.BANG);
                break;
            case '>':
                addToken(
                    match('=') ? TokenType.GREATER_EQUAL : TokenType.GREATER);
                break;
            case '<':
                addToken(
                    match('=') ? TokenType.LESS_EQUAL : TokenType.LESS);
                break;
            case '=':
                addToken(
                     match('=') ? TokenType.EQUAL_EQUAL : TokenType.EQUAL);
                break;
            case '/':
                if (match('/'))
                    while (peek() != '\n' && isAtEnd() == false) advance();
                else
                    addToken(TokenType.SLASH);
                break;
            case ' ':
            case '\r':
            case '\t':
                break;
            case '\n':
                line++;
                break;
            case '"': string(); break;
            default:
                if (Character.isDigit(c)) {
                    number();
                    break;
                }
                else if (isAlpha(c)) {
                    identifier();
                    break;
                }
                Lox.error(this.line, "Unrecognized character");
                break;
        }
    }

    private boolean isAlphaNumeric(char c) {
        return c >= 'a' && c <= 'z'
            || c >= 'A' && c <= 'Z'
            || c >= '0' && c <= '9'
            || c == '_';
    }

    private boolean isAlpha(char c){
        return c >= 'a' && c <= 'z'
            || c >= 'A' && c <= 'Z'
            || c == '_';
    }

    private void identifier() {
        while (isAlphaNumeric(peek()) == true)
            advance();

        String value = source.substring(start, current);
        TokenType type = keywords.get(value);
        if (type == null)
            type = TokenType.IDENTIFIER;

        addToken(type);
    }

    private void number() {
        while (Character.isDigit(peek()) == true && isAtEnd() == false)
            advance();

        if (peek() == '.' && Character.isDigit(peekNext())) {
            advance();
            while (Character.isDigit(peek()) == true && isAtEnd() == false)
                advance();
        }

        /*
         * This error here might be redundant
         */
        if (isAtEnd() == true) {
            Lox.error(line, "Unexpected EOF");
            return;
        }

        Double value = Double.parseDouble(source.substring(start, current));
        addToken(TokenType.NUMBER, value);
    }

    private char peekNext() {
        if (current + 1 >= source.length())
            return '\0';

        return source.charAt(current + 1);
    }

    /*
     * This does not account for escaped strings
     * TODO: Homework, try to add escaped sequences
     */
    private void string() {
        while (peek() != '"' && isAtEnd() == false) {
            if (peek() == '\n')
                line++;
            advance();
        }

        if (isAtEnd()) {
            Lox.error(line, "Unexpected EOF in unterminated string");
            return;
        }

        advance();

        String value = source.substring(start, current);
        addToken(TokenType.STRING, value);
    }

    private char peek() {
        if (isAtEnd() == true)
            return '\0';

        return source.charAt(current);
    }

    private boolean match(char character) {
        if (isAtEnd() == true)
            return false;

        if (source.charAt(this.current) != character)
            return false;

        current++;
        return true;
    }

    private void addToken(TokenType type) {
        addToken(type, null);
    }

    private void addToken(TokenType type, Object literal) {
        String text = this.source.substring(this.start, this.current);
        this.tokens.add(new Token(type, text, literal, this.line));
    }

    private char advance() {
        return this.source.charAt(current++);
    }

}
