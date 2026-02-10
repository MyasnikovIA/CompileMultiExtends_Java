package ru.miacomsoft.extend.example;

import ru.miacomsoft.extend.JavaStrExecut;

public class MinimalTest {

    public static void main(String[] args) {
        System.out.println("=== Minimal Test ===");

        try {
            // Создаем экземпляр компилятора
            JavaStrExecut compiler = new JavaStrExecut();

            // Простейший код
            String code = "System.out.println(\"Test successful-----!\");";

            // Пробуем скомпилировать
            boolean success = compiler.compile("TestFunction", code);

            if (success) {
                System.out.println("✓ Simple compilation successful!");

                // Пробуем выполнить
                JavaStrExecut.SimpleMap vars = new JavaStrExecut.SimpleMap();
                vars.put("test", "value");

                JavaStrExecut.SimpleMap result = compiler.runFunction(
                        "TestFunction",
                        vars,
                        new java.util.HashMap<>(),
                        new JavaStrExecut.SimpleList()
                );

                System.out.println("✓ Execution result: " + result);
            } else {
                System.out.println("✗ Simple compilation failed");
            }

        } catch (Exception e) {
            System.err.println("✗ Exception in minimal test:");
            e.printStackTrace();
        }
    }
}