package com.craftinginterpreters.lox;

import com.craftinginterpreters.lox.Expr.Visitor;
import com.craftinginterpreters.lox.Expr.Unary;
import com.craftinginterpreters.lox.Expr.Binary;
import com.craftinginterpreters.lox.Expr.Grouping;
import com.craftinginterpreters.lox.Expr.Literal;

public class ExprRVPVisitor implements Visitor<String> {

    public String visitUnaryExpr(Unary expr) {
        return expr.accept(this) + expr.operator.lexeme;
    }

    public String visitBinaryExpr(Binary expr) {
        return
            expr.left.accept(this)
            + expr.right.accept(this)
            + expr.operator.lexeme;
    }

    public String visitGroupingExpr(Grouping expr) {
        return expr.expression.accept(this);
    }

    public String visitLiteralExpr(Literal expr) {
        return expr.value.toString();
    }
}
