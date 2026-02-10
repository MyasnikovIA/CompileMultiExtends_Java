package ru.miacomsoft.extend.example;

import ru.miacomsoft.extend.ExtendedDynamicCompiler;
import ru.miacomsoft.extend.ExtendedObject;

public class SimpleTestExample extends ExtendedObject {

    public static void main(String[] args) {
        try {
            System.out.println("=== Simple Test ===");

            // Самый простой код для тестирования
            String simpleCode =
                    "public String testMethod() {\n" +
                            "    return \"Hello from compiled code!\";\n" +
                            "}";

            System.out.println("Compiling simple code...");

            // Компилируем
            Class<?> extension = ExtendedDynamicCompiler.compileFromSource(
                    SimpleTestExample.class,
                    "SimpleExtension",
                    simpleCode
            );

            System.out.println("✓ Compiled: " + extension.getName());

            // Создаем объект
            SimpleTestExample obj = new SimpleTestExample();

            // Добавляем расширения
            ExtendedDynamicCompiler.addDynamicExtensions(obj);

            // Проверяем метод
            if (obj.hasMethod("testMethod")) {
                Object result = obj.call("testMethod");
                System.out.println("✓ Method called successfully: " + result);
            } else {
                System.out.println("✗ Method not found!");

                // Выводим все доступные методы
                System.out.println("Available methods:");
                java.lang.reflect.Method[] methods = obj.getClass().getMethods();
                for (java.lang.reflect.Method method : methods) {
                    System.out.println("  - " + method.getName());
                }
            }

        } catch (Exception e) {
            System.err.println("✗ Error occurred:");
            e.printStackTrace();
        }
    }
}