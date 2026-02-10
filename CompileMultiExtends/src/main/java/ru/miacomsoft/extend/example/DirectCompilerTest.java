package ru.miacomsoft.extend.example;

import ru.miacomsoft.extend.JavaStrExecut;

public class DirectCompilerTest {

    public static void main(String[] args) {
        System.out.println("=== Direct JavaStrExecut Test with Package Support ===");

        try {
            JavaStrExecut compiler = new JavaStrExecut();

            // Тестовый класс С ПАКЕТОМ
            String sourceCode =
                    "package ru.miacomsoft.test;\n" +
                            "\n" +
                            "public class TestClass {\n" +
                            "    private String prefix = \"Greeting: \";\n" +
                            "    \n" +
                            "    public String hello(String name) {\n" +
                            "        return prefix + \"Hello, \" + name + \"!\";\n" +
                            "    }\n" +
                            "    \n" +
                            "    public int add(int a, int b) {\n" +
                            "        return a + b;\n" +
                            "    }\n" +
                            "    \n" +
                            "    public void setPrefix(String prefix) {\n" +
                            "        this.prefix = prefix;\n" +
                            "    }\n" +
                            "    \n" +
                            "    public String getPrefix() {\n" +
                            "        return this.prefix;\n" +
                            "    }\n" +
                            "}";

            // Сохраняем в файл
            java.io.File tempFile = new java.io.File("TestClass.Java");
            try (java.io.FileWriter writer = new java.io.FileWriter(tempFile)) {
                writer.write(sourceCode);
            }

            System.out.println("Source code saved to: " + tempFile.getAbsolutePath());
            System.out.println("Source contains package: " + sourceCode.contains("package"));

            // Компилируем
            JavaStrExecut.CompileResult result = new JavaStrExecut.CompileResult(false);
            boolean compiled = compiler.compileFile(".", "TestClass.Java", result);

            if (compiled) {
                System.out.println("✓ Compilation successful!");
                System.out.println("Source length: " + result.sourceCode.length() + " chars");

                // Пробуем найти скомпилированный класс
                JavaStrExecut.CompileObject compileObject = compiler.getCompiledClass("TestClass.Java");
                if (compileObject != null && compileObject.ClassNat != null) {
                    System.out.println("✓ Class loaded: " + compileObject.ClassNat.getName());
                    System.out.println("✓ Package: " + compileObject.ClassNat.getPackage());

                    // Тестируем методы
                    Object instance = compileObject.ClassNat.newInstance();

                    // Тест 1: hello method
                    java.lang.reflect.Method helloMethod = compileObject.ClassNat.getMethod("hello", String.class);
                    Object helloResult = helloMethod.invoke(instance, "World");
                    System.out.println("✓ hello('World'): " + helloResult);

                    // Тест 2: add method
                    java.lang.reflect.Method addMethod = compileObject.ClassNat.getMethod("add", int.class, int.class);
                    Object addResult = addMethod.invoke(instance, 5, 3);
                    System.out.println("✓ add(5, 3): " + addResult);

                    // Тест 3: getter/setter
                    java.lang.reflect.Method getPrefixMethod = compileObject.ClassNat.getMethod("getPrefix");
                    Object prefix1 = getPrefixMethod.invoke(instance);
                    System.out.println("✓ getPrefix(): " + prefix1);

                    java.lang.reflect.Method setPrefixMethod = compileObject.ClassNat.getMethod("setPrefix", String.class);
                    setPrefixMethod.invoke(instance, "NewPrefix: ");

                    Object prefix2 = getPrefixMethod.invoke(instance);
                    System.out.println("✓ getPrefix() after set: " + prefix2);

                    Object helloResult2 = helloMethod.invoke(instance, "Developer");
                    System.out.println("✓ hello('Developer') with new prefix: " + helloResult2);

                } else {
                    System.out.println("✗ Could not load compiled class");

                    // Пробуем найти по имени класса
                    compileObject = compiler.getCompiledClassByName("TestClass");
                    if (compileObject == null) {
                        compileObject = compiler.getCompiledClassByName("ru.miacomsoft.test.TestClass");
                    }

                    if (compileObject != null && compileObject.ClassNat != null) {
                        System.out.println("✓ Found via class name search: " + compileObject.ClassNat.getName());
                    } else {
                        System.out.println("✗ Class not found in cache");
                        System.out.println("Cache contents:");
                        for (String key : JavaStrExecut.InstanceClassName.keySet()) {
                            System.out.println("  - " + key);
                        }
                    }
                }
            } else {
                System.out.println("✗ Compilation failed!");
                if (result.errorMessage != null) {
                    System.out.println("Error message: " + result.errorMessage);
                }
                if (!result.errors.isEmpty()) {
                    System.out.println("Compilation errors:");
                    for (JavaStrExecut.CompileError error : result.errors) {
                        System.out.println("  Line " + error.lineNumber + ": " + error.message);
                        if (error.fullInfo != null) {
                            System.out.println("    Details: " + error.fullInfo);
                        }
                    }
                }
            }

            // Удаляем временный файл
            if (tempFile.exists()) {
                if (tempFile.delete()) {
                    System.out.println("✓ Temporary file deleted");
                }
            }

        } catch (Exception e) {
            System.err.println("✗ Exception:");
            e.printStackTrace();
            System.err.println("Exception type: " + e.getClass().getName());
            System.err.println("Message: " + e.getMessage());

            // Дополнительная диагностика
            if (e.getCause() != null) {
                System.err.println("Cause: " + e.getCause().getMessage());
            }
        }
    }
}