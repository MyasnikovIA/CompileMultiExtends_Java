package ru.miacomsoft.extend;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.*;

class ExtensionWrapper {
    final Object instance;
    final Class<?> extensionClass;
    final Map<String, List<Method>> methodCache = new HashMap<>();

    public ExtensionWrapper(Class<?> extensionClass) throws Exception {
        this.extensionClass = extensionClass;
        this.instance = createInstance(extensionClass);
        cacheMethods();
    }

    private Object createInstance(Class<?> clazz) throws Exception {
        // Пытаемся найти конструктор по умолчанию
        Constructor<?> constructor = clazz.getDeclaredConstructor();
        constructor.setAccessible(true);
        return constructor.newInstance();
    }

    private void cacheMethods() {
        Method[] methods = extensionClass.getDeclaredMethods();
        for (Method method : methods) {
            method.setAccessible(true);
            String methodName = method.getName();
            methodCache.computeIfAbsent(methodName, k -> new ArrayList<>()).add(method);
        }

        // Также кэшируем методы из родительских классов
        Class<?> superClass = extensionClass.getSuperclass();
        if (superClass != null && superClass != Object.class) {
            cacheMethodsFromClass(superClass);
        }
    }

    private void cacheMethodsFromClass(Class<?> clazz) {
        Method[] methods = clazz.getDeclaredMethods();
        for (Method method : methods) {
            int modifiers = method.getModifiers();
            // Добавляем только публичные и защищённые методы
            if (Modifier.isPublic(modifiers) || Modifier.isProtected(modifiers)) {
                method.setAccessible(true);
                String methodName = method.getName();
                List<Method> existingMethods = methodCache.get(methodName);
                if (existingMethods == null || existingMethods.stream()
                        .noneMatch(m -> Arrays.equals(m.getParameterTypes(), method.getParameterTypes()))) {
                    methodCache.computeIfAbsent(methodName, k -> new ArrayList<>()).add(method);
                }
            }
        }
    }

    public Object invoke(String methodName, Object... args) throws Exception {
        return invokeOnInstance(instance, methodName, args);
    }

    public Object invokeOnInstance(Object instance, String methodName, Object... args) throws Exception {
        List<Method> methods = methodCache.get(methodName);
        if (methods == null) {
            throw new NoSuchMethodException("Method '" + methodName + "' not found in " + extensionClass.getName());
        }

        // Ищем подходящий метод по параметрам
        for (Method method : methods) {
            if (isParametersCompatible(method, args)) {
                return method.invoke(instance, args);
            }
        }

        throw new NoSuchMethodException("No compatible method '" + methodName +
                "' with given parameters in " + extensionClass.getName());
    }

    private boolean isParametersCompatible(Method method, Object[] args) {
        Class<?>[] paramTypes = method.getParameterTypes();

        // Проверка количества параметров
        if (paramTypes.length != (args == null ? 0 : args.length)) {
            return false;
        }

        // Проверка типов параметров
        if (args != null) {
            for (int i = 0; i < paramTypes.length; i++) {
                if (args[i] != null && !isAssignable(paramTypes[i], args[i].getClass())) {
                    return false;
                }
            }
        }

        return true;
    }

    private boolean isAssignable(Class<?> target, Class<?> source) {
        if (target.isPrimitive()) {
            // Обработка примитивных типов
            return (target == int.class && source == Integer.class) ||
                    (target == long.class && source == Long.class) ||
                    (target == double.class && source == Double.class) ||
                    (target == float.class && source == Float.class) ||
                    (target == boolean.class && source == Boolean.class) ||
                    (target == char.class && source == Character.class) ||
                    (target == byte.class && source == Byte.class) ||
                    (target == short.class && source == Short.class);
        }
        return target.isAssignableFrom(source);
    }

    public boolean hasMethod(String methodName, Class<?>... paramTypes) {
        List<Method> methods = methodCache.get(methodName);
        if (methods == null) return false;

        if (paramTypes == null || paramTypes.length == 0) {
            return !methods.isEmpty();
        }

        return methods.stream().anyMatch(m -> Arrays.equals(m.getParameterTypes(), paramTypes));
    }

    public Object getInstance() {
        return instance;
    }

    public Class<?> getExtensionClass() {
        return extensionClass;
    }
}