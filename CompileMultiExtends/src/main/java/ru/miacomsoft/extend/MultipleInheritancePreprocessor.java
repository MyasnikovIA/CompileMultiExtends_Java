package ru.miacomsoft.extend;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MultipleInheritancePreprocessor {

    public static String preprocessMultipleInheritance(String sourceCode) {
        if (sourceCode == null || sourceCode.trim().isEmpty()) {
            return sourceCode;
        }

        // Регулярное выражение для поиска классов с множественным наследованием
        // Ищет: class Имя extends Родитель1, Родитель2, ... {
        Pattern pattern = Pattern.compile(
                "(\\s*)((?:public\\s+|private\\s+|protected\\s+|abstract\\s+|final\\s+|static\\s+)*)" +
                        "class\\s+(\\w+)\\s+extends\\s+([^{,]+(?:\\s*,\\s*[^{,]+)+)\\s*\\{",
                Pattern.MULTILINE
        );

        Matcher matcher = pattern.matcher(sourceCode);
        StringBuffer result = new StringBuffer();

        boolean hasMultipleInheritance = false;

        while (matcher.find()) {
            String whitespace = matcher.group(1);
            String modifiers = matcher.group(2); // Модификаторы (public, private и т.д.)
            String className = matcher.group(3);
            String parents = matcher.group(4).trim();

            String[] parentArray = parents.split("\\s*,\\s*");

            if (parentArray.length > 1) {
                hasMultipleInheritance = true;
                // Множественное наследование - преобразуем в систему @extend
                StringBuilder replacement = new StringBuilder();

                // Добавляем аннотацию @extend со всеми родителями
                replacement.append(whitespace).append("@extend({");
                for (int i = 0; i < parentArray.length; i++) {
                    if (i > 0) replacement.append(", ");
                    replacement.append(parentArray[i]).append(".class");
                }
                replacement.append("})\n");

                // Создаем новое объявление класса с наследованием от ExtendedObject
                // Сохраняем все модификаторы и имя класса
                replacement.append(whitespace);

                // Обрабатываем модификаторы
                String processedModifiers = "";
                if (modifiers != null && !modifiers.trim().isEmpty()) {
                    processedModifiers = modifiers;
                    // Убедимся, что есть public модификатор
                    if (!processedModifiers.contains("public")) {
                        processedModifiers = "public " + processedModifiers;
                    }
                } else {
                    processedModifiers = "public ";
                }

                replacement.append(processedModifiers.trim())
                        .append(" class ").append(className)
                        .append(" extends ExtendedObject {\n");

                matcher.appendReplacement(result, replacement.toString());
            } else {
                // Одиночное наследование - оставляем как есть
                matcher.appendReplacement(result, matcher.group(0));
            }
        }

        matcher.appendTail(result);

        String finalCode = result.toString();

        // Если было множественное наследование, добавляем необходимые импорты
        if (hasMultipleInheritance) {
            // Добавляем импорт для аннотации @extend
            boolean hasExtendImport = finalCode.contains("import ru.miacomsoft.extend.extend;") ||
                    finalCode.contains("import ru.miacomsoft.extend.extend ");

            boolean hasExtendedObjectImport = finalCode.contains("import ru.miacomsoft.extend.ExtendedObject;") ||
                    finalCode.contains("import ru.miacomsoft.extend.ExtendedObject ");

            StringBuilder imports = new StringBuilder();

            if (!hasExtendImport) {
                imports.append("import ru.miacomsoft.extend.extend;\n");
            }

            if (!hasExtendedObjectImport) {
                imports.append("import ru.miacomsoft.extend.ExtendedObject;\n");
            }

            // Если есть импорты для добавления, вставляем их после package
            if (imports.length() > 0) {
                if (finalCode.contains("package ")) {
                    int packageEnd = finalCode.indexOf(";", finalCode.indexOf("package "));
                    if (packageEnd != -1) {
                        StringBuilder newCode = new StringBuilder();
                        newCode.append(finalCode.substring(0, packageEnd + 1))
                                .append("\n")
                                .append(imports.toString())
                                .append(finalCode.substring(packageEnd + 1));
                        finalCode = newCode.toString();
                    }
                } else {
                    // Если нет package, добавляем в начало
                    finalCode = imports.toString() + finalCode;
                }
            }
        }

        return finalCode;
    }

    /**
     * Вспомогательный метод для разделения исходного кода на отдельные файлы
     * при множественном наследовании
     */
    public static java.util.Map<String, String> splitMultipleInheritanceCode(String sourceCode) {
        java.util.Map<String, String> files = new java.util.HashMap<>();

        if (sourceCode == null || sourceCode.trim().isEmpty()) {
            return files;
        }

        // Извлекаем package
        String packageName = null;
        if (sourceCode.contains("package ")) {
            int packageStart = sourceCode.indexOf("package ") + 8;
            int packageEnd = sourceCode.indexOf(";", packageStart);
            if (packageEnd != -1) {
                packageName = sourceCode.substring(packageStart, packageEnd).trim();
            }
        }

        // Ищем все классы в коде
        Pattern classPattern = Pattern.compile(
                "(?:public\\s+|private\\s+|protected\\s+|abstract\\s+|final\\s+|static\\s+)*" +
                        "class\\s+(\\w+)(?:\\s+extends\\s+[^{]+)?\\s*\\{",
                Pattern.MULTILINE | Pattern.DOTALL
        );

        Matcher classMatcher = classPattern.matcher(sourceCode);

        // Собираем позиции всех классов
        java.util.List<String> classNames = new java.util.ArrayList<>();
        java.util.List<Integer> startPositions = new java.util.ArrayList<>();
        java.util.List<Integer> endPositions = new java.util.ArrayList<>();

        while (classMatcher.find()) {
            String className = classMatcher.group(1);
            classNames.add(className);
            startPositions.add(classMatcher.start());
        }

        // Находим end позиции для каждого класса
        for (int i = 0; i < startPositions.size(); i++) {
            int start = startPositions.get(i);
            int end;

            if (i < startPositions.size() - 1) {
                end = startPositions.get(i + 1);
            } else {
                end = sourceCode.length();
            }

            // Находим закрывающую фигурную скобку для этого класса
            int braceCount = 0;
            boolean inString = false;
            char stringChar = '\0';

            for (int j = start; j < end; j++) {
                char c = sourceCode.charAt(j);

                if (!inString) {
                    if (c == '"' || c == '\'') {
                        inString = true;
                        stringChar = c;
                    } else if (c == '{') {
                        braceCount++;
                    } else if (c == '}') {
                        braceCount--;
                        if (braceCount == 0) {
                            end = j + 1;
                            break;
                        }
                    }
                } else {
                    if (c == stringChar && sourceCode.charAt(j - 1) != '\\') {
                        inString = false;
                    }
                }
            }

            endPositions.add(end);
        }

        // Извлекаем код каждого класса
        for (int i = 0; i < classNames.size(); i++) {
            String className = classNames.get(i);
            int start = startPositions.get(i);
            int end = endPositions.get(i);

            String classCode = sourceCode.substring(start, end);

            // Добавляем package, если он есть
            StringBuilder fullCode = new StringBuilder();
            if (packageName != null) {
                fullCode.append("package ").append(packageName).append(";\n\n");
            }

            // Для классов с множественным наследованием применяем препроцессинг
            if (classCode.contains("extends") && classCode.contains(",")) {
                classCode = preprocessMultipleInheritance(fullCode + classCode);
            } else {
                fullCode.append(classCode);
                classCode = fullCode.toString();
            }

            files.put(className + ".java", classCode);
        }

        return files;
    }

    /**
     * Тестовый метод для проверки работы препроцессора
     */
    public static void main(String[] args) {
        System.out.println("=== Тест MultipleInheritancePreprocessor ===");

        String testCode =
                "package test;\n" +
                        "\n" +
                        "class Animal {\n" +
                        "    public void eat() {\n" +
                        "        System.out.println(\"Animal eating\");\n" +
                        "    }\n" +
                        "}\n" +
                        "\n" +
                        "class Mammal {\n" +
                        "    public void breathe() {\n" +
                        "        System.out.println(\"Mammal breathing\");\n" +
                        "    }\n" +
                        "}\n" +
                        "\n" +
                        "// МНОЖЕСТВЕННОЕ НАСЛЕДОВАНИЕ!\n" +
                        "class Dog extends Animal, Mammal {\n" +
                        "    public void bark() {\n" +
                        "        System.out.println(\"Dog barking\");\n" +
                        "    }\n" +
                        "}\n";

        System.out.println("\n=== Исходный код ===");
        System.out.println(testCode);

        System.out.println("\n=== Преобразованный код ===");
        String processed = preprocessMultipleInheritance(testCode);
        System.out.println(processed);

        System.out.println("\n=== Разделение на файлы ===");
        java.util.Map<String, String> files = splitMultipleInheritanceCode(testCode);
        for (java.util.Map.Entry<String, String> entry : files.entrySet()) {
            System.out.println("\n--- " + entry.getKey() + " ---");
            System.out.println(entry.getValue());
        }
    }
}