package ru.miacomsoft;

public class Parent1 {
    public String name = "Default";
    public int age = 0;

    public void methodFromParent1() {
        System.out.println("Method from Parent1 called!");
        System.out.println("Name: " + name + ", Age: " + age);
    }

    public void commonMethod() {
        System.out.println("Common method from Parent1");
    }

}