package com.craftinginterpreters.lox;

import java.util.List;

public class Interpreter implements Expr.Visitor<Object>,
                                    Stmt.Visitor<Void>
{
    private Environment env = new Environment();

    public void interpret(List<Stmt> statements) {
        try {
            for (Stmt statement: statements) {
                execute(statement);
            }
        } catch (RuntimeError error) {
            Lox.runtimeError(error);
        }
    }

    @Override
    public Object visitVariableExpr(Expr.Variable var) {
        return env.get(var.name);
    }

    @Override
    public Void visitVarStmt(Stmt.Var var) {
        Object value = null;
        if (var.expression != null) {
            value = evaluate(var.expression);
        }
        env.define(var.name.lexeme, value);
        return null;
    }

    @Override
    public Void visitPrintStmt(Stmt.Print printStmt) {
        Object value = evaluate(printStmt.expression);
        System.out.println(stringify(value));
        return null;
    }

    @Override
    public Void visitExpressionStmt(Stmt.Expression exprStmt) {
        evaluate(exprStmt.expression);
        return null;
    }

    @Override
    public Object visitUnaryExpr(Expr.Unary unary) {
        Object right = evaluate(unary.right);
        switch (unary.operator.type) {
        case MINUS:
            checkNumberOperand(unary.operator, right);
            return -(double)(right);
        case BANG:
            return !isTruthy(right);
        default:
            return null;
        }
    }

    @Override
    public Object visitBinaryExpr(Expr.Binary binary) {
        Object left = evaluate(binary.left);
        Object right = evaluate(binary.right);

        switch (binary.operator.type) {
        case MINUS:
            checkNumberOperands(binary.operator, left,  right);
            return (double)left - (double)right;
        case SLASH:
            checkNumberOperands(binary.operator, left,  right);
            return (double)left / (double)right;
        case STAR:
            checkNumberOperands(binary.operator, left,  right);
            return (double)left * (double)right;
        case PLUS:
            if (left instanceof Double && right instanceof Double) {
                return (double)left + (double)right;
            }

            if (left instanceof String && right instanceof String) {
                return (String)left + (String)right;
            }

            throw new RuntimeError(
                                   binary.operator,
                                   "Operands must be two number or two strings"
                                   );
        case GREATER:
            checkNumberOperands(binary.operator, left,  right);
            return (double)left > (double)right;
        case GREATER_EQUAL:
            checkNumberOperands(binary.operator, left,  right);
            return (double)left >= (double)right;
        case LESS:
            checkNumberOperands(binary.operator, left,  right);
            return (double)left < (double)right;
        case LESS_EQUAL:
            checkNumberOperands(binary.operator, left,  right);
            return (double)left <= (double)right;
        case BANG_EQUAL:
            return !isEqual(left, right);
        case EQUAL_EQUAL:
            return isEqual(left, right);
        default:
            return null;
        }
    }

    @Override
    public Object visitGroupingExpr(Expr.Grouping grouping) {
        return evaluate(grouping.expression);
    }

    @Override
    public Object visitLiteralExpr(Expr.Literal literal) {
        return literal.value;
    }

    private Object evaluate(Expr expr) {
        return expr.accept(this);
    }

    private boolean isEqual(Object left, Object right) {
        if (left == null && right == null) return true;
        if (left == null) return false;

        return left.equals(right);
    }

    private boolean isTruthy(Object value) {
        if (value == null) return false;
        if (value instanceof Boolean) return (boolean)value;
        return true;
    }

    private void checkNumberOperand(Token operator, Object right) {
        if (right instanceof Double) return;
        throw new RuntimeError(operator, "Operand must be a number");
    }

    private void checkNumberOperands(Token operator, Object left, Object right) {
        if (right instanceof Double && left instanceof Double) return;
        throw new RuntimeError(operator, "Operands must be numbers");
    }

    private String stringify(Object value) {
        if (value == null) return "nil";

        if (value instanceof Double) {
            String text = value.toString();
            if (text.endsWith(".0")) {
                text = text.substring(0, text.length() - 2);
            }
            return text;
        }

        return value.toString();
    }

    private void execute(Stmt stmt) {
        stmt.accept(this);
    }
}
