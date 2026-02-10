package ru.miacomsoft;

import ru.miacomsoft.extend.ExtendedObject;
import ru.miacomsoft.extend.extend;

/**
 *  Пример класса с множественным наследованием, который собирается из в момент выполнения
 */
@extend({Parent1.class, Parent2.class, Parent3.class})
public class MyClass extends ExtendedObject {
    public MyClass() {
    }
}

