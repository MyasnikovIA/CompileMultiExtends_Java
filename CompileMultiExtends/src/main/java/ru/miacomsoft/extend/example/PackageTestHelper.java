package ru.miacomsoft.extend.example;

import ru.miacomsoft.extend.JavaStrExecut;

public class PackageTestHelper {



    /**
     * Создает тестовый класс с разными package структурами
     */
    public static String createTestClass(String packageName, String className) {
        if (packageName == null || packageName.trim().isEmpty()) {
            return String.format(
                    "public class %s {\n" +
                            "    public String test() {\n" +
                            "        return \"Class without package: %s\";\n" +
                            "    }\n" +
                            "}",
                    className, className
            );
        } else {
            return String.format(
                    "package %s;\n\n" +
                            "public class %s {\n" +
                            "    public String test() {\n" +
                            "        return \"Package: %s, Class: %s\";\n" +
                            "    }\n" +
                            "    \n" +
                            "    public int calculate(int a, int b) {\n" +
                            "        return a * b;\n" +
                            "    }\n" +
                            "}",
                    packageName, className, packageName, className
            );
        }
    }

    /**
     * Тестирует компиляцию с разными package структурами
     */
    public static void testVariousPackages(JavaStrExecut compiler) {
        String[][] testCases = {
                // {package, className, description}
                {null, "NoPackageClass", "Class without package"},
                {"test", "SimplePackageClass", "Simple package"},
                {"ru.miacomsoft.test", "FullPackageClass", "Full package path"},
                {"com.example.deep.nested.pkg", "DeepNestedClass", "Deep nested package"}
        };

        for (String[] testCase : testCases) {
            String packageName = testCase[0];
            String className = testCase[1];
            String description = testCase[2];

            System.out.println("\n=== Testing: " + description + " ===");

            try {
                String sourceCode = createTestClass(packageName, className);
                String fileName = className + ".Java";

                // Сохраняем в файл
                java.io.File tempFile = new java.io.File(fileName);
                try (java.io.FileWriter writer = new java.io.FileWriter(tempFile)) {
                    writer.write(sourceCode);
                }

                // Компилируем
                JavaStrExecut.CompileResult result = new JavaStrExecut.CompileResult(false);
                boolean compiled = compiler.compileFile(".", fileName, result);

                if (compiled && result.compiledObject != null) {
                    JavaStrExecut.CompileObject compileObject = (JavaStrExecut.CompileObject) result.compiledObject;
                    System.out.println("✓ Success: " + compileObject.ClassNat.getName());

                    // Тестируем метод
                    Object instance = compileObject.ClassNat.newInstance();
                    java.lang.reflect.Method testMethod = compileObject.ClassNat.getMethod("test");
                    Object resultValue = testMethod.invoke(instance);
                    System.out.println("  test(): " + resultValue);

                    if (packageName != null) {
                        java.lang.reflect.Method calcMethod = compileObject.ClassNat.getMethod("calculate", int.class, int.class);
                        Object calcResult = calcMethod.invoke(instance, 6, 7);
                        System.out.println("  calculate(6, 7): " + calcResult);
                    }
                } else {
                    System.out.println("✗ Failed to compile");
                    if (!result.errors.isEmpty()) {
                        System.out.println("  Errors:");
                        for (JavaStrExecut.CompileError error : result.errors) {
                            System.out.println("    Line " + error.lineNumber + ": " + error.message);
                        }
                    }
                }

                // Удаляем временный файл
                if (tempFile.exists()) {
                    tempFile.delete();
                }

            } catch (Exception e) {
                System.out.println("✗ Exception: " + e.getClass().getSimpleName() + " - " + e.getMessage());
            }
        }
    }
}