package ru.miacomsoft.extend.example;

import ru.miacomsoft.extend.JavaStrExecut;
import ru.miacomsoft.extend.JavaStrExecut.SimpleMap;

public class SimpleMultipleInheritanceTest {

    public static void main(String[] args) {
        System.out.println("=== Simple Multiple Inheritance Test ===");

        try {
            JavaStrExecut compiler = new JavaStrExecut();

            // Простой пример с вашим синтаксисом
            String simpleSource =
                    "// Простые базовые классы\n" +
                            "class A {\n" +
                            "    public String fieldA = \"Field from A\";\n" +
                            "    \n" +
                            "    public void methodA() {\n" +
                            "        System.out.println(\"Method A called\");\n" +
                            "    }\n" +
                            "}\n" +
                            "\n" +
                            "class B {\n" +
                            "    public int fieldB = 100;\n" +
                            "    \n" +
                            "    public void methodB() {\n" +
                            "        System.out.println(\"Method B called: \" + fieldB);\n" +
                            "    }\n" +
                            "}\n" +
                            "\n" +
                            "// ВАШ СИНТАКСИС: множественное наследование\n" +
                            "class C extends A, B {\n" +
                            "    public void testAll() {\n" +
                            "        System.out.println(\"=== Testing class C ===\");\n" +
                            "        \n" +
                            "        // Доступ к полям родителей\n" +
                            "        System.out.println(\"Field from A: \" + fieldA);\n" +
                            "        System.out.println(\"Field from B: \" + fieldB);\n" +
                            "        \n" +
                            "        // Вызов методов родителей\n" +
                            "        methodA();\n" +
                            "        methodB();\n" +
                            "        \n" +
                            "        System.out.println(\"=== Test completed ===\");\n" +
                            "    }\n" +
                            "}\n" +
                            "\n" +
                            "// Утилита для быстрого теста\n" +
                            "class TestUtil {\n" +
                            "    public static void runTest() {\n" +
                            "        System.out.println(\"\\n>>> Starting test <<<\");\n" +
                            "        C obj = new C();\n" +
                            "        \n" +
                            "        // Тест 1: Поля\n" +
                            "        System.out.println(\"\\nTest 1 - Fields:\");\n" +
                            "        System.out.println(\"obj.fieldA = \" + obj.fieldA);\n" +
                            "        System.out.println(\"obj.fieldB = \" + obj.fieldB);\n" +
                            "        \n" +
                            "        // Модифицируем поля\n" +
                            "        obj.fieldA = \"Modified A\";\n" +
                            "        obj.fieldB = 999;\n" +
                            "        \n" +
                            "        // Тест 2: Методы\n" +
                            "        System.out.println(\"\\nTest 2 - Methods:\");\n" +
                            "        obj.methodA();\n" +
                            "        obj.methodB();\n" +
                            "        \n" +
                            "        // Тест 3: Комплексный метод\n" +
                            "        System.out.println(\"\\nTest 3 - Complex method:\");\n" +
                            "        obj.testAll();\n" +
                            "        \n" +
                            "        System.out.println(\"\\n>>> Test passed! <<<\");\n" +
                            "    }\n" +
                            "}\n";

            // Сохраняем в файл
            java.io.File file = new java.io.File("SimpleTest.Java");
            try (java.io.FileWriter writer = new java.io.FileWriter(file)) {
                writer.write(simpleSource);
            }

            System.out.println("Compiling simple multiple inheritance example...");

            // Компилируем
            JavaStrExecut.CompileResult result = new JavaStrExecut.CompileResult(false);
            boolean compiled = compiler.compileFile(".", "SimpleTest.Java", result);

            if (compiled) {
                System.out.println("✓ Compilation successful!");

                // Ищем TestUtil и запускаем
                JavaStrExecut.CompileObject testUtil = compiler.getCompiledClassByName("TestUtil");
                if (testUtil != null && testUtil.ClassNat != null) {
                    System.out.println("Found TestUtil: " + testUtil.ClassNat.getName());

                    // Запускаем runTest
                    java.lang.reflect.Method runTestMethod = testUtil.ClassNat.getMethod("runTest");
                    runTestMethod.invoke(null);
                } else {
                    System.out.println("TestUtil not found, trying class C...");

                    // Пробуем класс C
                    JavaStrExecut.CompileObject classC = compiler.getCompiledClassByName("C");
                    if (classC != null && classC.ClassNat != null) {
                        Object cInstance = classC.ClassNat.newInstance();

                        // Тестируем напрямую
                        java.lang.reflect.Method testAllMethod = classC.ClassNat.getMethod("testAll");
                        testAllMethod.invoke(cInstance);
                    }
                }
            } else {
                System.out.println("✗ Compilation failed!");
            }

            // Удаляем файл
            if (file.exists()) {
                file.delete();
            }

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}