package ru.miacomsoft.extend.example;

import ru.miacomsoft.extend.JavaStrExecut;

public class SimpleCompilationTest {

    public static void main(String[] args) {
        System.out.println("=== Simple Compilation Test ===");

        try {
            JavaStrExecut compiler = new JavaStrExecut();

            // Простой класс без зависимостей
            String simpleCode =
                    "package test.simple;\n\n" +
                            "public class SimpleTest {\n" +
                            "    public String hello() {\n" +
                            "        return \"Hello from compiled class!\";\n" +
                            "    }\n" +
                            "    \n" +
                            "    public int multiply(int a, int b) {\n" +
                            "        return a * b;\n" +
                            "    }\n" +
                            "}";

            // Сохраняем в файл
            java.io.File tempFile = new java.io.File("SimpleTest.Java");
            try (java.io.FileWriter writer = new java.io.FileWriter(tempFile)) {
                writer.write(simpleCode);
            }

            System.out.println("Source code saved to: " + tempFile.getAbsolutePath());

            // Компилируем
            JavaStrExecut.CompileResult result = new JavaStrExecut.CompileResult(false);
            boolean compiled = compiler.compileFile(".", "SimpleTest.Java", result);

            if (compiled) {
                System.out.println("✓ Compilation successful!");

                JavaStrExecut.CompileObject compileObject = compiler.getCompiledClass("SimpleTest.Java");
                if (compileObject != null && compileObject.ClassNat != null) {
                    System.out.println("✓ Class loaded: " + compileObject.ClassNat.getName());

                    // Тестируем методы
                    Object instance = compileObject.ClassNat.newInstance();

                    java.lang.reflect.Method helloMethod = compileObject.ClassNat.getMethod("hello");
                    Object helloResult = helloMethod.invoke(instance);
                    System.out.println("✓ hello(): " + helloResult);

                    java.lang.reflect.Method multiplyMethod = compileObject.ClassNat.getMethod("multiply", int.class, int.class);
                    Object multiplyResult = multiplyMethod.invoke(instance, 5, 7);
                    System.out.println("✓ multiply(5, 7): " + multiplyResult);

                } else {
                    System.out.println("✗ Could not load compiled class");
                }
            } else {
                System.out.println("✗ Compilation failed!");
                if (!result.errors.isEmpty()) {
                    System.out.println("Errors:");
                    for (JavaStrExecut.CompileError error : result.errors) {
                        System.out.println("  - Line " + error.lineNumber + ": " + error.message);
                        if (error.fullInfo != null) {
                            System.out.println("    Full info: " + error.fullInfo);
                        }
                    }
                }
            }

            // Удаляем временный файл
            if (tempFile.exists()) {
                tempFile.delete();
            }

        } catch (Exception e) {
            System.err.println("✗ Exception:");
            e.printStackTrace();
        }
    }
}