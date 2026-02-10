package ru.miacomsoft.extend;

import java.util.*;
import java.util.regex.*;

public class MultipleInheritancePreprocessor {

    /**
     * Преобразует синтаксис множественного наследования в рабочий Java код
     */
    public static String preprocessMultipleInheritance(String sourceCode) {
        if (sourceCode == null || sourceCode.trim().isEmpty()) {
            return sourceCode;
        }

        // Разбиваем код на строки для анализа
        String[] lines = sourceCode.split("\\r?\\n");
        StringBuilder result = new StringBuilder();
        boolean inMultipleInheritance = false;
        String currentClass = null;
        List<String> parentClasses = new ArrayList<>();

        for (String line : lines) {
            String trimmedLine = line.trim();

            // Ищем объявление класса с множественным наследованием
            if (trimmedLine.matches("class\\s+\\w+\\s+extends\\s+\\w+(\\s*,\\s*\\w+)+\\s*\\{")) {
                inMultipleInheritance = true;

                // Извлекаем имя класса и родительские классы
                Matcher matcher = Pattern.compile("class\\s+(\\w+)\\s+extends\\s+([^{]+)").matcher(trimmedLine);
                if (matcher.find()) {
                    currentClass = matcher.group(1);
                    String extendsPart = matcher.group(2).replace("{", "").trim();

                    // Разделяем родительские классы
                    String[] parents = extendsPart.split("\\s*,\\s*");
                    parentClasses.clear();
                    for (String parent : parents) {
                        parentClasses.add(parent.trim());
                    }

                    if (parentClasses.size() > 1) {
                        // Преобразуем в аннотацию @extend и композицию
                        String transformed = transformMultipleInheritance(currentClass, parentClasses);
                        result.append(transformed).append("\n");
                        continue; // Пропускаем оригинальную строку
                    }
                }
            }

            // Если мы внутри класса с множественным наследованием, заменяем вызовы методов
            if (inMultipleInheritance && !parentClasses.isEmpty()) {
                line = replaceMethodCalls(line, parentClasses);
            }

            // Закрытие класса
            if (inMultipleInheritance && trimmedLine.equals("}")) {
                inMultipleInheritance = false;
                currentClass = null;
                parentClasses.clear();
            }

            result.append(line).append("\n");
        }

        return result.toString();
    }

    /**
     * Преобразует множественное наследование в аннотацию @extend и композицию
     */
    private static String transformMultipleInheritance(String className, List<String> parentClasses) {
        StringBuilder sb = new StringBuilder();

        // Первый родительский класс для extends
        String firstParent = parentClasses.get(0);

        // Добавляем аннотацию @extend
        sb.append("@extend({");
        for (int i = 1; i < parentClasses.size(); i++) {
            if (i > 1) sb.append(", ");
            sb.append(parentClasses.get(i)).append(".class");
        }
        sb.append("})\n");

        // Объявление класса с наследованием от первого родителя
        sb.append("class ").append(className).append(" extends ").append(firstParent).append(" {\n");

        // Добавляем поля для остальных родительских классов
        for (int i = 1; i < parentClasses.size(); i++) {
            String parent = parentClasses.get(i);
            String fieldName = parent.toLowerCase() + "Instance";
            sb.append("    private ").append(parent).append(" ").append(fieldName).append(" = new ").append(parent).append("();\n");
        }

        sb.append("\n");

        // Добавляем геттеры
        for (int i = 1; i < parentClasses.size(); i++) {
            String parent = parentClasses.get(i);
            String fieldName = parent.toLowerCase() + "Instance";
            sb.append("    public ").append(parent).append(" get").append(parent).append("() {\n");
            sb.append("        return ").append(fieldName).append(";\n");
            sb.append("    }\n\n");
        }

        return sb.toString();
    }

    /**
     * Заменяет вызовы методов родительских классов
     */
    private static String replaceMethodCalls(String line, List<String> parentClasses) {
        // Для упрощения заменяем только явные вызовы методов второго и последующих родителей
        // В реальной реализации нужно анализировать методы каждого родительского класса

        String result = line;
        for (int i = 1; i < parentClasses.size(); i++) {
            String parent = parentClasses.get(i);
            String fieldName = parent.toLowerCase() + "Instance";

            // Простая эвристика: если в строке есть вызов метода, добавляем префикс
            // Например: methodName() -> fieldName.methodName()
            // В реальном коде нужно использовать более сложный анализ

            // Для демонстрации просто добавляем комментарий
            if (line.contains("(") && line.contains(")") && !line.contains("//")) {
                // Не изменяем строку, но можем добавить преобразование позже
            }
        }

        return result;
    }

    /**
     * Альтернативный метод: полное преобразование исходного кода
     */
    public static String preprocessFull(String sourceCode) {
        // Удаляем package declaration если он есть (для упрощения)
        String code = sourceCode.replaceAll("^package\\s+[^;]+;\\s*", "");

        // Извлекаем все объявления классов
        List<ClassInfo> classes = extractClasses(code);

        // Преобразуем классы с множественным наследованием
        for (ClassInfo classInfo : classes) {
            if (classInfo.parents.size() > 1) {
                code = transformClass(code, classInfo);
            }
        }

        return code;
    }

    private static List<ClassInfo> extractClasses(String code) {
        List<ClassInfo> classes = new ArrayList<>();

        Pattern pattern = Pattern.compile("class\\s+(\\w+)(?:\\s+extends\\s+([^{]+))?\\s*\\{");
        Matcher matcher = pattern.matcher(code);

        while (matcher.find()) {
            ClassInfo info = new ClassInfo();
            info.name = matcher.group(1);

            if (matcher.group(2) != null) {
                String[] parents = matcher.group(2).split("\\s*,\\s*");
                for (String parent : parents) {
                    info.parents.add(parent.trim());
                }
            }

            // Находим тело класса
            int start = matcher.end();
            int end = findMatchingBrace(code, start - 1);
            info.body = code.substring(start, end);

            classes.add(info);
        }

        return classes;
    }

    private static int findMatchingBrace(String code, int start) {
        int count = 1;
        for (int i = start + 1; i < code.length(); i++) {
            char c = code.charAt(i);
            if (c == '{') count++;
            else if (c == '}') {
                count--;
                if (count == 0) return i;
            }
        }
        return code.length();
    }

    private static String transformClass(String code, ClassInfo classInfo) {
        StringBuilder result = new StringBuilder();

        // Добавляем импорты
        result.append("import ru.miacomsoft.extend.ExtendedObject;\n");
        result.append("import ru.miacomsoft.extend.extend;\n\n");

        // Аннотация @extend
        result.append("@extend({");
        for (int i = 0; i < classInfo.parents.size(); i++) {
            if (i > 0) result.append(", ");
            result.append(classInfo.parents.get(i)).append(".class");
        }
        result.append("})\n");

        // Объявление класса
        result.append("public class ").append(classInfo.name).append(" extends ExtendedObject {\n");
        result.append("    public ").append(classInfo.name).append("() {\n");
        result.append("        super();\n");
        result.append("    }\n\n");

        // Тело класса
        result.append(classInfo.body).append("\n");
        result.append("}\n");

        return result.toString();
    }

    static class ClassInfo {
        String name;
        List<String> parents = new ArrayList<>();
        String body;
    }
}