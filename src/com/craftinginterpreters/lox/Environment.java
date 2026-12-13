package com.craftinginterpreters.lox;

import java.util.HashMap;
import java.util.Map;

public class Environment {
    private final Map<String, Object> values = new HashMap<>();

    void define(String name, Object value) {
        values.put(name, value);
    }

    Object get(Token name) {
        if (values.containsKey(name.lexeme) == false)
            throw new RuntimeError(name,
                "Undefined variable '" + name.lexeme + "'.");

        return values.get(name.lexeme);
    }
}
