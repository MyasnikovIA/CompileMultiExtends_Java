package ru.miacomsoft.extend.example;


import ru.miacomsoft.extend.ExtendedDynamicCompiler;
import ru.miacomsoft.extend.MultipleInheritancePreprocessor;

public class MultipleInheritanceTest1 {

    public static void main(String[] args) throws Exception {
        System.out.println("=== Test 1: Multiple Inheritance ===");

        String sourceCode =
             //   "package test;\n" +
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

        // Препроцессинг
        String processed = MultipleInheritancePreprocessor.preprocessMultipleInheritance(sourceCode);



        // Компилируем
        Class<?> extension = ExtendedDynamicCompiler.compileFromSource(
                SimpleTestExample.class,
                "SimpleExtension",
                processed
        );

        System.out.println("\n=== Преобразованный код ===");
        System.out.println(processed);
    }
}