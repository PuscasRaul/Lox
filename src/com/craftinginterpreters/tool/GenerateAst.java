package com.craftinginterpreters.tool;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.List;

public class GenerateAst {
    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            System.err.println("Usage: generate_ast <output directory>");
            System.exit(64);
        }
        String outputDir = args[0];
        defineAst(outputDir, "Expr", Arrays.asList(
            "Binary      : Expr left, Token operator, Expr right",
            "Grouping    : Expr expression",
            "Literal     : Object value",
            "Unary       : Token operator, Expr right",
            "Assignment  : Token name, Expr value",
            "Variable    : Token name"
        ));
        defineAst(outputDir, "Stmt", Arrays.asList(
            "Expression : Expr expression",
            "Print      : Expr expression",
            "Var        : Token name, Expr expression"

        ));
    }

    private static void defineAst(
        String outputDir,
        String basename,
        List<String> types
    ) throws IOException {
        String path = outputDir + '/' + basename + ".java";
        PrintWriter writer = new PrintWriter(new File(path), "UTF-8");

        writer.println("package com.craftinginterpreters.lox;");
        writer.println();
        writer.println("import java.util.List;");
        writer.println();
        writer.println(String.format("public abstract class %s {", basename));
        defineVisitor(writer, basename, types);
        for (String type : types) {
            String[] parts  = type.split(":");
            String classname = parts[0].trim();
            String fields = parts[1].trim();
            defineType(writer, basename, classname, fields);
        }
        writer.println();
        writer.println("    abstract <R>  R accept(Visitor<R> visitor);");
        writer.println("}");
        writer.close();
    }

    static void defineVisitor(
        PrintWriter writer,
        String baseName,
        List<String> types
    ) {
        writer.println("    interface Visitor<R> {" );
        for (String type : types) {
            String name = type.split(":")[0].trim();
            writer.println("        " +
                String.format("R visit%s (%s %s);",
                    name+baseName,
                    name,
                    baseName.toLowerCase()
                )
            );
        }
        writer.println("    }");
    }

    static void defineType(
        PrintWriter writer,
        String baseName,
        String className,
        String fieldList
    ) {
        writer.println("    " + String.format("static class %s extends %s {",
            className,
            baseName
        ));
        writer.println();
        writer.println("    " + "    " + String.format("%s(%s) {",
            className,
            fieldList)
        );
        writer.println();
        String[] fields = fieldList.split(", ");
        for (String field : fields) {
            String name = field.split(" ")[1];
            writer.println("            this." + name + " = " + name + ";");
        }
        writer.println("        }");

        writer.println("        @Override");
        writer.println("        <R> R accept(Visitor<R> visitor) {");
        writer.println("            " +
            String.format("return visitor.visit%s(this);", className+baseName)
        );
        writer.println("        }");
        writer.println();
        for (String field : fields) {
            writer.println("        final " + field + ";");
        }
        writer.println("    }");
    }
}
