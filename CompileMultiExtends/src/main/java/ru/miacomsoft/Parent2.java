package ru.miacomsoft;

public class Parent2 {
    public String description = "No description";
    public boolean active = false;

    public void methodFromParent2() {
        System.out.println("Method from Parent2 called!");
    }

    public String methodWithParams(String param1, int param2) {
        return "Parent2: " + param1 + ", " + param2;
    }
}