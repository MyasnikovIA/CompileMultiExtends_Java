package ru.miacomsoft.extend.example;

import ru.miacomsoft.extend.ExtendedDynamicCompiler;
import ru.miacomsoft.extend.ExtendedObject;
import ru.miacomsoft.extend.JavaStrExecut.SimpleMap;

public class StringCompilationExample extends ExtendedObject {

    public static void main(String[] args) {
        try {
            System.out.println("=== String Compilation Example ===");

            // Пример 1: Простой класс с одним методом
            String simpleClassCode =
                    "public String sayHello(String name) {\n" +
                            "    return \"Hello, \" + name + \" from string compilation!\";\n" +
                            "}\n" +
                            "\n" +
                            "public int addNumbers(int a, int b) {\n" +
                            "    return a + b;\n" +
                            "}";

            compileAndTest("SimpleClass", simpleClassCode);

            // Пример 2: Класс с полями и сложной логикой
            String complexClassCode =
                    "private String username = \"guest\";\n" +
                            "private int loginCount = 0;\n" +
                            "\n" +
                            "public String login(String user) {\n" +
                            "    this.username = user;\n" +
                            "    loginCount++;\n" +
                            "    return \"User '\" + user + \"' logged in. Total logins: \" + loginCount;\n" +
                            "}\n" +
                            "\n" +
                            "public String getInfo() {\n" +
                            "    return \"Current user: \" + username + \", Login count: \" + loginCount;\n" +
                            "}\n" +
                            "\n" +
                            "public SimpleMap processRequest(SimpleMap request) {\n" +
                            "    SimpleMap response = new SimpleMap();\n" +
                            "    response.put(\"status\", \"success\");\n" +
                            "    response.put(\"timestamp\", System.currentTimeMillis());\n" +
                            "    response.put(\"method\", request.getString(\"method\", \"GET\"));\n" +
                            "    \n" +
                            "    // Обработка данных\n" +
                            "    if (request.containsKey(\"data\")) {\n" +
                            "        Object data = request.get(\"data\");\n" +
                            "        response.put(\"processed_data\", \"Processed: \" + data.toString());\n" +
                            "    }\n" +
                            "    \n" +
                            "    return response;\n" +
                            "}";

            compileAndTest("UserService", complexClassCode);

            // Пример 3: Математические функции
            String mathClassCode =
                    "public double calculateCircleArea(double radius) {\n" +
                            "    return Math.PI * radius * radius;\n" +
                            "}\n" +
                            "\n" +
                            "public double calculateTriangleArea(double base, double height) {\n" +
                            "    return 0.5 * base * height;\n" +
                            "}\n" +
                            "\n" +
                            "public String fibonacci(int n) {\n" +
                            "    if (n <= 0) return \"Invalid input\";\n" +
                            "    \n" +
                            "    StringBuilder result = new StringBuilder();\n" +
                            "    int a = 0, b = 1;\n" +
                            "    \n" +
                            "    for (int i = 1; i <= n; i++) {\n" +
                            "        if (i > 1) result.append(\", \");\n" +
                            "        result.append(a);\n" +
                            "        \n" +
                            "        int next = a + b;\n" +
                            "        a = b;\n" +
                            "        b = next;\n" +
                            "    }\n" +
                            "    \n" +
                            "    return result.toString();\n" +
                            "}\n" +
                            "\n" +
                            "public boolean isPrime(int number) {\n" +
                            "    if (number <= 1) return false;\n" +
                            "    if (number <= 3) return true;\n" +
                            "    if (number % 2 == 0 || number % 3 == 0) return false;\n" +
                            "    \n" +
                            "    for (int i = 5; i * i <= number; i += 6) {\n" +
                            "        if (number % i == 0 || number % (i + 2) == 0) {\n" +
                            "            return false;\n" +
                            "        }\n" +
                            "    }\n" +
                            "    \n" +
                            "    return true;\n" +
                            "}";

            compileAndTest("MathUtils", mathClassCode);

            // Пример 4: Работа со строками
            String stringUtilsCode =
                    "public String reverse(String input) {\n" +
                            "    return new StringBuilder(input).reverse().toString();\n" +
                            "}\n" +
                            "\n" +
                            "public String toCamelCase(String input) {\n" +
                            "    if (input == null || input.isEmpty()) return input;\n" +
                            "    \n" +
                            "    String[] words = input.split(\"\\\\s+\");\n" +
                            "    StringBuilder result = new StringBuilder();\n" +
                            "    \n" +
                            "    for (int i = 0; i < words.length; i++) {\n" +
                            "        String word = words[i];\n" +
                            "        if (!word.isEmpty()) {\n" +
                            "            if (i == 0) {\n" +
                            "                result.append(word.toLowerCase());\n" +
                            "            } else {\n" +
                            "                result.append(Character.toUpperCase(word.charAt(0)));\n" +
                            "                result.append(word.substring(1).toLowerCase());\n" +
                            "            }\n" +
                            "        }\n" +
                            "    }\n" +
                            "    \n" +
                            "    return result.toString();\n" +
                            "}\n" +
                            "\n" +
                            "public int countWords(String text) {\n" +
                            "    if (text == null || text.trim().isEmpty()) return 0;\n" +
                            "    return text.trim().split(\"\\\\s+\").length;\n" +
                            "}\n" +
                            "\n" +
                            "public String extractEmails(String text) {\n" +
                            "    java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(\n" +
                            "        \"[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\\\.[A-Za-z]{2,6}\"\n" +
                            "    );\n" +
                            "    \n" +
                            "    java.util.regex.Matcher matcher = pattern.matcher(text);\n" +
                            "    StringBuilder emails = new StringBuilder();\n" +
                            "    \n" +
                            "    while (matcher.find()) {\n" +
                            "        if (emails.length() > 0) emails.append(\", \");\n" +
                            "        emails.append(matcher.group());\n" +
                            "    }\n" +
                            "    \n" +
                            "    return emails.toString();\n" +
                            "}";

            compileAndTest("StringUtils", stringUtilsCode);

            // Пример 5: Генерация данных
            String dataGeneratorCode =
                    "import java.util.Random;\n" +
                            "\n" +
                            "private Random random = new Random();\n" +
                            "\n" +
                            "public String generateRandomString(int length) {\n" +
                            "    String chars = \"ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789\";\n" +
                            "    StringBuilder sb = new StringBuilder();\n" +
                            "    \n" +
                            "    for (int i = 0; i < length; i++) {\n" +
                            "        sb.append(chars.charAt(random.nextInt(chars.length())));\n" +
                            "    }\n" +
                            "    \n" +
                            "    return sb.toString();\n" +
                            "}\n" +
                            "\n" +
                            "public int generateRandomNumber(int min, int max) {\n" +
                            "    return random.nextInt(max - min + 1) + min;\n" +
                            "}\n" +
                            "\n" +
                            "public SimpleMap generateUserProfile() {\n" +
                            "    SimpleMap profile = new SimpleMap();\n" +
                            "    String[] firstNames = {\"John\", \"Jane\", \"Bob\", \"Alice\", \"Charlie\", \"Diana\"};\n" +
                            "    String[] lastNames = {\"Smith\", \"Johnson\", \"Williams\", \"Brown\", \"Jones\", \"Garcia\"};\n" +
                            "    \n" +
                            "    profile.put(\"firstName\", firstNames[random.nextInt(firstNames.length)]);\n" +
                            "    profile.put(\"lastName\", lastNames[random.nextInt(lastNames.length)]);\n" +
                            "    profile.put(\"age\", random.nextInt(50) + 18);\n" +
                            "    profile.put(\"email\", profile.getString(\"firstName\", \"\").toLowerCase() + \n" +
                            "                  \".\" + profile.getString(\"lastName\", \"\").toLowerCase() + \n" +
                            "                  \"@example.com\");\n" +
                            "    profile.put(\"userId\", \"USER\" + String.format(\"%06d\", random.nextInt(1000000)));\n" +
                            "    \n" +
                            "    return profile;\n" +
                            "}\n" +
                            "\n" +
                            "public String generateLoremIpsum(int paragraphs) {\n" +
                            "    String[] words = {\"lorem\", \"ipsum\", \"dolor\", \"sit\", \"amet\", \"consectetur\", \n" +
                            "                      \"adipiscing\", \"elit\", \"sed\", \"do\", \"eiusmod\", \"tempor\", \n" +
                            "                      \"incididunt\", \"ut\", \"labore\", \"et\", \"dolore\", \"magna\", \"aliqua\"};\n" +
                            "    \n" +
                            "    StringBuilder lorem = new StringBuilder();\n" +
                            "    \n" +
                            "    for (int p = 0; p < paragraphs; p++) {\n" +
                            "        if (p > 0) lorem.append(\"\\n\\n\");\n" +
                            "        \n" +
                            "        int sentenceCount = random.nextInt(3) + 3;\n" +
                            "        for (int s = 0; s < sentenceCount; s++) {\n" +
                            "            int wordCount = random.nextInt(10) + 5;\n" +
                            "            \n" +
                            "            for (int w = 0; w < wordCount; w++) {\n" +
                            "                if (w > 0) lorem.append(\" \");\n" +
                            "                lorem.append(words[random.nextInt(words.length)]);\n" +
                            "            }\n" +
                            "            \n" +
                            "            lorem.append(\". \");\n" +
                            "        }\n" +
                            "    }\n" +
                            "    \n" +
                            "    return lorem.toString();\n" +
                            "}";

            compileAndTest("DataGenerator", dataGeneratorCode);

            // Пример 6: Использование Builder API
            useBuilderAPI();

            // Пример 7: Динамическая модификация существующего объекта
            dynamicObjectModification();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void compileAndTest(String className, String code) throws Exception {
        System.out.println("\n=== Compiling: " + className + " ===");

        // Компилируем класс из строки
        Class<?> extension = ExtendedDynamicCompiler.compileFromSource(
                StringCompilationExample.class,
                className,
                code
        );

        System.out.println("✓ Class compiled: " + extension.getName());

        // Создаем объект и добавляем расширения
        StringCompilationExample obj = new StringCompilationExample();
        ExtendedDynamicCompiler.addDynamicExtensions(obj);

        // Тестируем методы
        System.out.println("Testing methods:");

        // Простой метод sayHello (если есть)
        if (obj.hasMethod("sayHello")) {
            Object result = obj.call("sayHello", "Developer");
            System.out.println("  sayHello('Developer'): " + result);
        }

        // Метод addNumbers (если есть)
        if (obj.hasMethod("addNumbers")) {
            Object result = obj.call("addNumbers", 10, 20);
            System.out.println("  addNumbers(10, 20): " + result);
        }

        // Метод login (если есть)
        if (obj.hasMethod("login")) {
            Object result = obj.call("login", "admin");
            System.out.println("  login('admin'): " + result);
        }

        // Метод getInfo (если есть)
        if (obj.hasMethod("getInfo")) {
            Object result = obj.call("getInfo");
            System.out.println("  getInfo(): " + result);
        }

        // Метод calculateCircleArea (если есть)
        if (obj.hasMethod("calculateCircleArea")) {
            Object result = obj.call("calculateCircleArea", 5.0);
            System.out.println("  calculateCircleArea(5.0): " + result);
        }

        // Метод fibonacci (если есть)
        if (obj.hasMethod("fibonacci")) {
            Object result = obj.call("fibonacci", 10);
            System.out.println("  fibonacci(10): " + result);
        }

        // Метод reverse (если есть)
        if (obj.hasMethod("reverse")) {
            Object result = obj.call("reverse", "Hello World");
            System.out.println("  reverse('Hello World'): " + result);
        }

        // Метод generateRandomString (если есть)
        if (obj.hasMethod("generateRandomString")) {
            Object result = obj.call("generateRandomString", 10);
            System.out.println("  generateRandomString(10): " + result);
        }

        // Метод с SimpleMap параметром
        if (obj.hasMethod("processRequest")) {
            SimpleMap request = new SimpleMap();
            request.put("method", "POST");
            request.put("data", "Test data");
            request.put("id", 123);

            Object result = obj.call("processRequest", request);
            System.out.println("  processRequest(): " + result);
        }
    }

    private static void useBuilderAPI() throws Exception {
        System.out.println("\n=== Using Builder API ===");

        // Создаем расширение через Builder
        Class<?> extension = new ExtendedDynamicCompiler.ExtensionBuilder(
                StringCompilationExample.class
        )
                .setClassName("BuilderExample")
                .addImport("import java.util.Date;")
                .addField("private String createdBy = \"BuilderAPI\";")
                .addField("private Date creationDate = new Date();")
                .addSimpleMethod("getCreatedBy", "String", "return this.createdBy;")
                .addSimpleMethod("getCreationDate", "Date", "return this.creationDate;")
                .addMethod(
                        "public String formatInfo() {\n" +
                                "    return \"Created by: \" + createdBy + \n" +
                                "           \", Date: \" + creationDate + \n" +
                                "           \", Timestamp: \" + creationDate.getTime();\n" +
                                "}"
                )
                .addMethod(
                        "public SimpleMap toMap() {\n" +
                                "    SimpleMap map = new SimpleMap();\n" +
                                "    map.put(\"createdBy\", createdBy);\n" +
                                "    map.put(\"creationDate\", creationDate.toString());\n" +
                                "    map.put(\"timestamp\", creationDate.getTime());\n" +
                                "    map.put(\"formatted\", formatInfo());\n" +
                                "    return map;\n" +
                                "}"
                )
                .build();

        System.out.println("✓ Built class: " + extension.getName());

        // Тестируем
        StringCompilationExample obj = new StringCompilationExample();
        ExtendedDynamicCompiler.addDynamicExtensions(obj);

        if (obj.hasMethod("formatInfo")) {
            Object result = obj.call("formatInfo");
            System.out.println("  formatInfo(): " + result);
        }

        if (obj.hasMethod("toMap")) {
            Object result = obj.call("toMap");
            System.out.println("  toMap(): " + result);
        }
    }

    private static void dynamicObjectModification() throws Exception {
        System.out.println("\n=== Dynamic Object Modification ===");

        // Создаем объект
        StringCompilationExample obj = new StringCompilationExample();

        // Динамически добавляем методы
        String dynamicMethods =
                "private int modificationCount = 0;\n" +
                        "\n" +
                        "public String dynamicallyAddedMethod() {\n" +
                        "    modificationCount++;\n" +
                        "    return \"This method was added dynamically! Count: \" + modificationCount;\n" +
                        "}\n" +
                        "\n" +
                        "public void setCounter(int value) {\n" +
                        "    this.modificationCount = value;\n" +
                        "    System.out.println(\"Counter set to: \" + value);\n" +
                        "}\n" +
                        "\n" +
                        "public int getCounter() {\n" +
                        "    return modificationCount;\n" +
                        "}\n" +
                        "\n" +
                        "public String processDynamically(String input) {\n" +
                        "    return \"Dynamic processing: \" + input.toUpperCase() + \n" +
                        "           \" (modified \" + modificationCount + \" times)\";\n" +
                        "}";

        // Компилируем и добавляем
        ExtendedDynamicCompiler.compileFromSource(
                StringCompilationExample.class,
                "DynamicModification",
                dynamicMethods
        );

        ExtendedDynamicCompiler.addDynamicExtensions(obj);

        System.out.println("✓ Dynamic methods added to object");

        // Тестируем динамические методы
        System.out.println("Testing dynamic methods:");

        if (obj.hasMethod("dynamicallyAddedMethod")) {
            for (int i = 0; i < 3; i++) {
                Object result = obj.call("dynamicallyAddedMethod");
                System.out.println("  dynamicallyAddedMethod() [" + (i+1) + "]: " + result);
            }
        }

        if (obj.hasMethod("setCounter")) {
            obj.call("setCounter", 100);
        }

        if (obj.hasMethod("getCounter")) {
            Object result = obj.call("getCounter");
            System.out.println("  getCounter(): " + result);
        }

        if (obj.hasMethod("processDynamically")) {
            Object result = obj.call("processDynamically", "test input");
            System.out.println("  processDynamically('test input'): " + result);
        }

        // Проверяем поля
        System.out.println("\nObject fields:");
        String[] fields = obj.getFieldNames();
        for (String field : fields) {
            System.out.println("  - " + field);
        }
    }

    // Базовый метод для демонстрации
    public String originalMethod() {
        return "Original method from StringCompilationExample";
    }
}