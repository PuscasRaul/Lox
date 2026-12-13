package com.craftinginterpreters.lox;

import com.craftinginterpreters.lox.Expr.Binary;
import com.craftinginterpreters.lox.Expr.Grouping;
import com.craftinginterpreters.lox.Expr.Literal;
import com.craftinginterpreters.lox.Expr.Unary;
import com.craftinginterpreters.lox.Expr.Visitor;

public class AstPrinter implements Visitor<String> {
    String print(Expr expr) {
        return expr.accept(this);
    }

    public String visitBinaryExpr(Binary expr) {
        return paranthesize(expr.operator.lexeme, expr.left, expr.right);
    }

    public String visitGroupingExpr(Grouping expr) {
        return paranthesize("group", expr.expression);
    }

    public String visitLiteralExpr(Literal expr) {
        if (expr.value == null) return "nil";
        return expr.value.toString();
    }

    public String visitUnaryExpr(Unary expr) {
        return paranthesize(expr.operator.lexeme, expr.right);
    }

    private String paranthesize(String name, Expr ...exprs) {
        StringBuilder builder = new StringBuilder();
        builder.append("(").append(name);
        for (Expr expr : exprs) {
            builder.append(expr.accept(this));
        }
        builder.append(")");
        return builder.toString();
    }
}
