package ru.miacomsoft.extend.example;

import ru.miacomsoft.extend.JavaStrExecut;

public class WorkingMultipleInheritanceExample {

    public static void main(String[] args) {
        System.out.println("=== Working Example ===");

        try {
            JavaStrExecut compiler = new JavaStrExecut();

            // Правильная структура: каждый класс в отдельном блоке
            String sourceCode =
                    "// === Class A ===\n" +
                            "class A {\n" +
                            "    public String name = \"Class A\";\n" +
                            "    \n" +
                            "    public void showA() {\n" +
                            "        System.out.println(\"This is \" + name);\n" +
                            "    }\n" +
                            "}\n" +
                            "\n" +
                            "// === Class B ===\n" +
                            "class B {\n" +
                            "    public int value = 100;\n" +
                            "    \n" +
                            "    public void showB() {\n" +
                            "        System.out.println(\"Value from B: \" + value);\n" +
                            "    }\n" +
                            "}\n" +
                            "\n" +
                            "// === Class C (multiple inheritance) ===\n" +
                            "class C extends A, B {\n" +
                            "    public void showAll() {\n" +
                            "        System.out.println(\"=== Class C inherits from A and B ===\");\n" +
                            "        showA();\n" +
                            "        showB();\n" +
                            "        System.out.println(\"Name from A: \" + name);\n" +
                            "        System.out.println(\"Value from B: \" + value);\n" +
                            "    }\n" +
                            "}\n" +
                            "\n" +
                            "// === Test Runner ===\n" +
                            "class TestRunner {\n" +
                            "    public static void main(String[] args) {\n" +
                            "        System.out.println(\"\\n*** Starting Test ***\");\n" +
                            "        \n" +
                            "        C obj = new C();\n" +
                            "        \n" +
                            "        // Test 1: Fields\n" +
                            "        System.out.println(\"\\nTest 1 - Fields:\");\n" +
                            "        System.out.println(\"obj.name = \" + obj.name);\n" +
                            "        System.out.println(\"obj.value = \" + obj.value);\n" +
                            "        \n" +
                            "        // Modify fields\n" +
                            "        obj.name = \"Modified A\";\n" +
                            "        obj.value = 999;\n" +
                            "        \n" +
                            "        // Test 2: Methods\n" +
                            "        System.out.println(\"\\nTest 2 - Methods:\");\n" +
                            "        obj.showA();\n" +
                            "        obj.showB();\n" +
                            "        \n" +
                            "        // Test 3: Combined method\n" +
                            "        System.out.println(\"\\nTest 3 - Combined:\");\n" +
                            "        obj.showAll();\n" +
                            "        \n" +
                            "        System.out.println(\"\\n*** Test Complete ***\");\n" +
                            "    }\n" +
                            "}\n";

            // Сохраняем
            java.io.File file = new java.io.File("MultipleInheritanceDemo.Java");
            try (java.io.FileWriter writer = new java.io.FileWriter(file)) {
                writer.write(sourceCode);
            }

            System.out.println("File saved: " + file.getAbsolutePath());

            // Компилируем
            JavaStrExecut.CompileResult result = new JavaStrExecut.CompileResult(false);
            boolean compiled = compiler.compileFile(".", "MultipleInheritanceDemo.Java", result);

            if (compiled) {
                System.out.println("\n✓ Compilation successful!");

                // Запускаем TestRunner
                JavaStrExecut.CompileObject testRunner = compiler.getCompiledClassByName("TestRunner");
                if (testRunner != null && testRunner.ClassNat != null) {
                    System.out.println("Found TestRunner, executing...");

                    java.lang.reflect.Method mainMethod = testRunner.ClassNat.getMethod("main", String[].class);
                    mainMethod.invoke(null, (Object) new String[]{});
                } else {
                    System.out.println("TestRunner not found");
                }
            } else {
                System.out.println("\n✗ Compilation failed!");
                if (result.sourceCode != null) {
                    System.out.println("\n=== Generated Code (first 500 chars) ===");
                    System.out.println(result.sourceCode.substring(0, Math.min(500, result.sourceCode.length())));
                }
            }

            // Cleanup
            if (file.exists()) {
                file.delete();
            }

        } catch (Exception e) {
            System.err.println("\n✗ Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
