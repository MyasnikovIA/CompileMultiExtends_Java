package ru.test;

import ru.miacomsoft.extend.ExtendedObject;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) throws Exception {
        // 1. Инициализировать
        ExtendedObject.init(Main.class);

        // 2. Создать экземпляр
        MyClass obj = new MyClass();

        // 3. Установить значения полей
        obj.set("name", "Original");
        obj.set("age", 30);

        // 4. Клонировать объект
        MyClass cloned = (MyClass) obj.clone();

        // 5. Изменить значения в клоне
        cloned.set("name", "Cloned");
        cloned.set("age", 25);

        // 6. Проверить, что оригинальный объект не изменился
        System.out.println("Original name: " + obj.get("name")); // "Original"
        System.out.println("Original age: " + obj.get("age")); // 30

        System.out.println("Cloned name: " + cloned.get("name")); // "Cloned"
        System.out.println("Cloned age: " + cloned.get("age")); // 25

        // 7. Использовать методы
        obj.call("methodFromParent1");
        cloned.call("methodFromParent1");

        // 8. Поверхностное копирование
        MyClass shallowCopy = (MyClass) obj.shallowCopy();

        // 9. Частичное клонирование
        MyClass partialClone = (MyClass) obj.cloneWithExtensions(Parent1.class);

        // 10. Получить статус клонирования
        System.out.println("Cloning status: " + partialClone.getCloningStatus());
    }
}