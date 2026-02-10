package ru.miacomsoft.extend.javastrexecut;

import java.lang.reflect.Method;
import java.security.ProtectionDomain;

public class SpecialClassLoader extends ClassLoader {
    private MemoryByteCode byteCode;
    private String className;

    @Override
    protected Class<?> findClass(String name) throws ClassNotFoundException {
        try {
            if (byteCode == null) {
                throw new ClassNotFoundException("ByteCode not set for class: " + name);
            }

            byte[] bytes = byteCode.getBytes();
            if (bytes == null || bytes.length == 0) {
                throw new ClassNotFoundException("Empty bytecode for class: " + name);
            }

            // Используем имя из байт-кода, а не переданный параметр
            // defineClass сам извлечет имя из байт-кода
            Class<?> clazz = defineClass(null, bytes, 0, bytes.length);

            // Сохраняем реальное имя класса
            if (className == null) {
                className = clazz.getName();
            }

            return clazz;
        } catch (Exception e) {
            throw new ClassNotFoundException("Failed to define class: " + name, e);
        }
    }

    public void addClass(MemoryByteCode code) {
        this.byteCode = code;
    }

    public String getLoadedClassName() {
        return className;
    }
}