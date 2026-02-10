package ru.miacomsoft.extend.example;

import ru.miacomsoft.extend.JavaStrExecut;

public class TestMultipleInheritance {

    public static void main(String[] args) {
        System.out.println("=== Test Multiple Inheritance Syntax ===");

        try {
            JavaStrExecut compiler = new JavaStrExecut();

            // Ваш синтаксис: class TestClass extends MyClass1, MyClass2
            String sourceCode =
                    "package ru.miacomsoft.extend.example;\n" +
                            "\n" +
                            "// Базовые классы\n" +
                            "class DatabaseService {\n" +
                            "    public String dbName = \"default\";\n" +
                            "    \n" +
                            "    public void connect() {\n" +
                            "        System.out.println(\"Database connected: \" + dbName);\n" +
                            "    }\n" +
                            "    \n" +
                            "    public void disconnect() {\n" +
                            "        System.out.println(\"Database disconnected\");\n" +
                            "    }\n" +
                            "    \n" +
                            "    public String query(String sql) {\n" +
                            "        System.out.println(\"Executing query: \" + sql);\n" +
                            "        return \"Result of: \" + sql;\n" +
                            "    }\n" +
                            "}\n" +
                            "\n" +
                            "class LoggerService {\n" +
                            "    public String logPrefix = \"[APP]\";\n" +
                            "    \n" +
                            "    public void log(String message) {\n" +
                            "        System.out.println(logPrefix + \" [LOG] \" + message);\n" +
                            "    }\n" +
                            "    \n" +
                            "    public void error(String message) {\n" +
                            "        System.err.println(logPrefix + \" [ERROR] \" + message);\n" +
                            "    }\n" +
                            "    \n" +
                            "    public void warn(String message) {\n" +
                            "        System.out.println(logPrefix + \" [WARN] \" + message);\n" +
                            "    }\n" +
                            "}\n" +
                            "\n" +
                            "// ВАШ СИНТАКСИС: класс с множественным наследованием\n" +
                            "class MyService extends DatabaseService, LoggerService {\n" +
                            "    private String serviceName;\n" +
                            "    \n" +
                            "    public MyService(String name) {\n" +
                            "        this.serviceName = name;\n" +
                            "        log(\"Service \" + name + \" created\");\n" +
                            "    }\n" +
                            "    \n" +
                            "    public void executeOperation() {\n" +
                            "        connect();\n" +
                            "        log(\"Starting operation\");\n" +
                            "        \n" +
                            "        // Использование методов родителей\n" +
                            "        String result = query(\"SELECT * FROM users\");\n" +
                            "        log(\"Query result: \" + result);\n" +
                            "        \n" +
                            "        // Использование полей родителей\n" +
                            "        log(\"Database: \" + dbName);\n" +
                            "        log(\"Log prefix: \" + logPrefix);\n" +
                            "        \n" +
                            "        disconnect();\n" +
                            "        log(\"Operation completed\");\n" +
                            "    }\n" +
                            "    \n" +
                            "    public String getName() {\n" +
                            "        return serviceName;\n" +
                            "    }\n" +
                            "}\n" +
                            "\n" +
                            "// Тестовый класс для демонстрации\n" +
                            "class TestRunner {\n" +
                            "    public static void main(String[] args) {\n" +
                            "        System.out.println(\"=== Running MyService ===\");\n" +
                            "        \n" +
                            "        MyService service = new MyService(\"MultiInheritDemo\");\n" +
                            "        \n" +
                            "        System.out.println(\"\\n1. Testing inherited fields:\");\n" +
                            "        System.out.println(\"Service name: \" + service.getName());\n" +
                            "        \n" +
                            "        // Доступ к полям родительских классов\n" +
                            "        service.dbName = \"ProductionDB\";\n" +
                            "        service.logPrefix = \"[PROD]\";\n" +
                            "        \n" +
                            "        System.out.println(\"\\n2. Testing inherited methods:\");\n" +
                            "        service.executeOperation();\n" +
                            "        \n" +
                            "        System.out.println(\"\\n3. Testing individual parent methods:\");\n" +
                            "        service.connect();\n" +
                            "        service.log(\"Individual log test\");\n" +
                            "        service.warn(\"Warning test\");\n" +
                            "        service.error(\"Error test\");\n" +
                            "        service.disconnect();\n" +
                            "        \n" +
                            "        System.out.println(\"\\n=== Test completed ===\");\n" +
                            "    }\n" +
                            "}\n";

            // Сохраняем в файл
            java.io.File tempFile = new java.io.File("MyService.Java");
            try (java.io.FileWriter writer = new java.io.FileWriter(tempFile)) {
                writer.write(sourceCode);
            }

            System.out.println("Source code saved to: " + tempFile.getAbsolutePath());

            // Показываем оригинальный синтаксис
            System.out.println("\n=== Original Syntax (Your format) ===");
            System.out.println("class MyService extends DatabaseService, LoggerService { ... }");

            // Компилируем
            JavaStrExecut.CompileResult result = new JavaStrExecut.CompileResult(false);
            boolean compiled = compiler.compileFile(".", "MyService.Java", result);

            if (compiled) {
                System.out.println("\n✓ Compilation successful!");
                System.out.println("Source length: " + result.sourceCode.length() + " chars");

                // Показываем часть преобразованного кода
                System.out.println("\n=== First 500 chars of processed code ===");
                String processedCode = result.sourceCode;
                System.out.println(processedCode.substring(0, Math.min(500, processedCode.length())) + "...");

                // Получаем скомпилированный класс
                JavaStrExecut.CompileObject compileObject = compiler.getCompiledClass("MyService.Java");
                if (compileObject != null && compileObject.ClassNat != null) {
                    System.out.println("\n✓ Class loaded: " + compileObject.ClassNat.getName());

                    // Ищем и запускаем TestRunner
                    JavaStrExecut.CompileObject testRunnerObj = compiler.getCompiledClassByName("TestRunner");
                    if (testRunnerObj != null && testRunnerObj.ClassNat != null) {
                        System.out.println("✓ Found TestRunner class: " + testRunnerObj.ClassNat.getName());

                        try {
                            // Запускаем main метод TestRunner
                            java.lang.reflect.Method mainMethod = testRunnerObj.ClassNat.getMethod("main", String[].class);
                            mainMethod.invoke(null, (Object) new String[]{});
                            System.out.println("\n✓ TestRunner executed successfully!");
                        } catch (Exception e) {
                            System.err.println("Failed to run TestRunner: " + e.getMessage());
                            e.printStackTrace();
                        }
                    } else {
                        System.out.println("✗ TestRunner not found, testing MyService directly...");

                        try {
                            // Создаем экземпляр MyService
                            Object myService = compileObject.ClassNat.getConstructor(String.class).newInstance("TestService");

                            // Вызываем методы
                            java.lang.reflect.Method getNameMethod = compileObject.ClassNat.getMethod("getName");
                            Object name = getNameMethod.invoke(myService);
                            System.out.println("Service name: " + name);

                            java.lang.reflect.Method executeMethod = compileObject.ClassNat.getMethod("executeOperation");
                            executeMethod.invoke(myService);

                        } catch (Exception e) {
                            System.err.println("Direct test failed: " + e.getMessage());
                        }
                    }

                } else {
                    System.out.println("✗ Could not load compiled class");

                    // Альтернативный поиск
                    System.out.println("Trying alternative search...");
                    compileObject = compiler.getCompiledClassByName("MyService");
                    if (compileObject != null) {
                        System.out.println("✓ Found via name: " + compileObject.ClassNat.getName());
                    } else {
                        System.out.println("✗ Class not found in cache");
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
                    System.out.println("\n✓ Temporary file deleted");
                }
            }

        } catch (Exception e) {
            System.err.println("\n✗ Exception:");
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