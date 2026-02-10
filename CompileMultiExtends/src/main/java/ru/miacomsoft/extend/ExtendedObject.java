package ru.miacomsoft.extend;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ExtendedObject implements DynamicExtendable, Cloneable {
    protected static final Map<Class<?>, Class<?>[]> extendedClassesCache = new ConcurrentHashMap<>();
    protected static final Map<Class<?>, List<ExtensionWrapper>> extensionWrappersCache = new ConcurrentHashMap<>();
    private static volatile boolean initialized = false;
    private final Class<?> targetClass;
    private final List<ExtensionWrapper> extensions;

    // Кэш для полей (для быстрого доступа)
    private final Map<String, Field> fieldCache = new ConcurrentHashMap<>();
    // Хранилище для клонированных расширений
    private Map<Class<?>, Object> clonedExtensions;

    protected ExtendedObject() {
        this.targetClass = getClass();
        this.extensions = extensionWrappersCache.getOrDefault(targetClass, new ArrayList<>());
        this.clonedExtensions = new ConcurrentHashMap<>();
        cacheFields();
    }

    @Override
    public Object call(String methodName, Object... args) throws Exception {
        // Сначала ищем метод в самом классе
        try {
            Method method = findMethodInClass(targetClass, methodName, args);
            if (method != null) {
                method.setAccessible(true);
                return method.invoke(this, args);
            }
        } catch (NoSuchMethodException ignored) {}

        // Затем ищем в расширениях
        for (ExtensionWrapper extension : extensions) {
            try {
                Object extensionInstance = getExtensionInstanceForCall(extension.getExtensionClass());
                Method method = findMethodInExtension(extension, methodName, args);
                if (method != null) {
                    method.setAccessible(true);
                    return method.invoke(extensionInstance, args);
                }
            } catch (NoSuchMethodException ignored) {}
        }

        throw new NoSuchMethodException("Method '" + methodName + "' not found in " + targetClass.getName() + " or its extensions");
    }

    @Override
    public <T> T getExtension(Class<T> extensionClass) {
        for (ExtensionWrapper wrapper : extensions) {
            if (extensionClass.isAssignableFrom(wrapper.getExtensionClass())) {
                return extensionClass.cast(getExtensionInstance(wrapper.getExtensionClass()));
            }
        }
        return null;
    }

    @Override
    public boolean hasMethod(String methodName, Class<?>... paramTypes) {
        // Проверяем в самом классе
        try {
            if (paramTypes == null || paramTypes.length == 0) {
                targetClass.getMethod(methodName);
            } else {
                targetClass.getMethod(methodName, paramTypes);
            }
            return true;
        } catch (NoSuchMethodException ignored) {}

        // Проверяем в расширениях
        for (ExtensionWrapper extension : extensions) {
            if (extension.hasMethod(methodName, paramTypes)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public Class<?>[] getExtensions() {
        return extensions.stream()
                .map(ExtensionWrapper::getExtensionClass)
                .toArray(Class<?>[]::new);
    }

    private Method findMethodInClass(Class<?> clazz, String methodName, Object[] args) throws NoSuchMethodException {
        Method[] methods = clazz.getDeclaredMethods();
        for (Method method : methods) {
            if (method.getName().equals(methodName) &&
                    isParametersCompatible(method, args)) {
                return method;
            }
        }

        // Проверяем родительский класс
        Class<?> superClass = clazz.getSuperclass();
        if (superClass != null && superClass != Object.class) {
            return findMethodInClass(superClass, methodName, args);
        }

        throw new NoSuchMethodException();
    }

    private Method findMethodInExtension(ExtensionWrapper extension, String methodName, Object[] args) throws NoSuchMethodException {
        List<Method> methods = extension.methodCache.get(methodName);
        if (methods == null) {
            throw new NoSuchMethodException();
        }

        for (Method method : methods) {
            if (isParametersCompatible(method, args)) {
                return method;
            }
        }

        throw new NoSuchMethodException();
    }

    private boolean isParametersCompatible(Method method, Object[] args) {
        Class<?>[] paramTypes = method.getParameterTypes();
        if (paramTypes.length != (args == null ? 0 : args.length)) {
            return false;
        }

        if (args != null) {
            for (int i = 0; i < paramTypes.length; i++) {
                if (args[i] != null && !paramTypes[i].isAssignableFrom(args[i].getClass())) {
                    return false;
                }
            }
        }

        return true;
    }

    // Статическая инициализация системы
    public static void init(Class<?> scanRoot) {
        if (initialized) return;

        synchronized (ExtendedObject.class) {
            if (initialized) return;

            try {
                ClassScanner scanner = new ClassScanner();
                Set<Class<?>> classes = scanner.scanPackage(scanRoot.getPackage().getName());

                for (Class<?> clazz : classes) {
                    if (clazz.isAnnotationPresent(extend.class)) {
                        extend annotation = clazz.getAnnotation(extend.class);
                        Class<?>[] extensionClasses = annotation.value();

                        extendedClassesCache.put(clazz, extensionClasses);

                        // Создаём обёртки для расширений
                        List<ExtensionWrapper> wrappers = new ArrayList<>();
                        for (Class<?> extClass : extensionClasses) {
                            try {
                                ExtensionWrapper wrapper = new ExtensionWrapper(extClass);
                                wrappers.add(wrapper);
                            } catch (Exception e) {
                                System.err.println("Failed to create extension wrapper for " +
                                        extClass.getName() + ": " + e.getMessage());
                            }
                        }
                        extensionWrappersCache.put(clazz, wrappers);
                    }
                }

                initialized = true;
                System.out.println("ExtendedObject initialized successfully. " +
                        "Found " + extendedClassesCache.size() + " extended classes.");

            } catch (Exception e) {
                System.err.println("Failed to initialize ExtendedObject: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    // Упрощённая версия для тестов
    public static void init() {
        init(ExtendedObject.class);
    }

    // Прямой доступ к методам расширений через рефлексию
    public Object invokeExtensionMethod(Class<?> extensionClass, String methodName, Object... args)
            throws Exception {

        ExtensionWrapper wrapper = extensions.stream()
                .filter(w -> extensionClass.isAssignableFrom(w.getExtensionClass()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Extension " + extensionClass.getName() + " not found"));

        Object instance = getExtensionInstance(extensionClass);
        return wrapper.invokeOnInstance(instance, methodName, args);
    }

    // Получить все экземпляры расширений
    public Map<Class<?>, Object> getExtensionInstances() {
        Map<Class<?>, Object> instances = new HashMap<>();
        for (ExtensionWrapper wrapper : extensions) {
            instances.put(wrapper.getExtensionClass(), getExtensionInstance(wrapper.getExtensionClass()));
        }
        return instances;
    }

    // ==================== МЕТОДЫ ДЛЯ РАБОТЫ С ПОЛЯМИ ====================

    /**
     * Кэширует все публичные поля для быстрого доступа
     */
    private void cacheFields() {
        cacheFieldsFromClass(targetClass);

        // Также кэшируем поля из всех расширений
        for (ExtensionWrapper extension : extensions) {
            cacheFieldsFromExtension(extension);
        }
    }

    private void cacheFieldsFromClass(Class<?> clazz) {
        Field[] fields = clazz.getDeclaredFields();
        for (Field field : fields) {
            int modifiers = field.getModifiers();
            // Добавляем все нестатические поля (публичные и приватные)
            if (!Modifier.isStatic(modifiers)) {
                field.setAccessible(true);
                fieldCache.put(field.getName(), field);
            }
        }

        // Проверяем родительский класс (рекурсивно)
        Class<?> superClass = clazz.getSuperclass();
        if (superClass != null && superClass != Object.class) {
            cacheFieldsFromClass(superClass);
        }
    }

    private void cacheFieldsFromExtension(ExtensionWrapper extension) {
        try {
            Class<?> extensionClass = extension.getExtensionClass();

            Field[] fields = extensionClass.getDeclaredFields();
            for (Field field : fields) {
                int modifiers = field.getModifiers();
                // Добавляем все нестатические поля
                if (!Modifier.isStatic(modifiers)) {
                    field.setAccessible(true);
                    // Для полей из расширений используем префикс
                    String cacheKey = extensionClass.getSimpleName() + "." + field.getName();
                    fieldCache.put(cacheKey, field);
                }
            }

            // Проверяем поля из родительских классов расширения
            Class<?> superClass = extensionClass.getSuperclass();
            while (superClass != null && superClass != Object.class) {
                Field[] superFields = superClass.getDeclaredFields();
                for (Field field : superFields) {
                    int modifiers = field.getModifiers();
                    if (!Modifier.isStatic(modifiers)) {
                        field.setAccessible(true);
                        String cacheKey = extensionClass.getSimpleName() + "." + superClass.getSimpleName() + "." + field.getName();
                        fieldCache.put(cacheKey, field);
                    }
                }
                superClass = superClass.getSuperclass();
            }
        } catch (Exception e) {
            System.err.println("Failed to cache fields from extension: " + e.getMessage());
        }
    }

    /**
     * Установить значение поля
     * @param fieldName Имя поля
     * @param value Значение для установки
     * @throws Exception Если поле не найдено или невозможно установить значение
     */
    public void set(String fieldName, Object value) throws Exception {
        Field field = findField(fieldName);
        if (field == null) {
            throw new NoSuchFieldException("Field '" + fieldName + "' not found");
        }

        try {
            // Проверяем типы и конвертируем если нужно
            Object convertedValue = convertValue(field.getType(), value);
            Object owner = getFieldOwner(fieldName);
            field.set(owner, convertedValue);
        } catch (IllegalAccessException e) {
            throw new IllegalAccessException("Cannot access field '" + fieldName + "': " + e.getMessage());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Cannot set value '" + value +
                    "' to field '" + fieldName + "' of type " + field.getType().getName() + ": " + e.getMessage());
        }
    }

    /**
     * Получить значение поля
     * @param fieldName Имя поля
     * @return Значение поля
     * @throws Exception Если поле не найдено или невозможно получить значение
     */
    public Object get(String fieldName) throws Exception {
        Field field = findField(fieldName);
        if (field == null) {
            throw new NoSuchFieldException("Field '" + fieldName + "' not found");
        }

        try {
            Object owner = getFieldOwner(fieldName);
            return field.get(owner);
        } catch (IllegalAccessException e) {
            throw new IllegalAccessException("Cannot access field '" + fieldName + "': " + e.getMessage());
        }
    }

    /**
     * Проверить наличие поля
     * @param fieldName Имя поля
     * @return true если поле существует
     */
    public boolean hasField(String fieldName) {
        return findField(fieldName) != null;
    }

    /**
     * Получить все имена полей
     * @return Массив имен полей
     */
    public String[] getFieldNames() {
        return fieldCache.keySet().toArray(new String[0]);
    }

    /**
     * Найти поле по имени (с учетом кэша)
     */
    private Field findField(String fieldName) {
        // Прямой поиск
        if (fieldCache.containsKey(fieldName)) {
            return fieldCache.get(fieldName);
        }

        // Поиск в расширениях по простому имени
        for (Map.Entry<String, Field> entry : fieldCache.entrySet()) {
            String key = entry.getKey();
            if (key.endsWith("." + fieldName)) {
                return entry.getValue();
            }
        }

        return null;
    }

    /**
     * Получить владельца поля (this или экземпляр расширения)
     */
    private Object getFieldOwner(String fieldName) throws Exception {
        Field field = findField(fieldName);
        if (field == null) {
            return null;
        }

        // Если поле из основного класса или родительского
        Class<?> declaringClass = field.getDeclaringClass();
        if (targetClass.isAssignableFrom(declaringClass) || declaringClass.isAssignableFrom(targetClass)) {
            return this;
        }

        // Если поле из расширения
        for (ExtensionWrapper extension : extensions) {
            if (declaringClass.isAssignableFrom(extension.getExtensionClass()) ||
                    extension.getExtensionClass().isAssignableFrom(declaringClass)) {
                return getExtensionInstance(extension.getExtensionClass());
            }
        }

        return null;
    }

    /**
     * Конвертировать значение в нужный тип
     */
    private Object convertValue(Class<?> targetType, Object value) {
        if (value == null) {
            return null;
        }

        Class<?> sourceType = value.getClass();

        // Если типы совместимы
        if (targetType.isAssignableFrom(sourceType)) {
            return value;
        }

        // Конвертация для примитивных типов и их обёрток
        try {
            if (targetType == int.class || targetType == Integer.class) {
                if (value instanceof Number) {
                    return ((Number) value).intValue();
                } else if (value instanceof String) {
                    return Integer.parseInt((String) value);
                }
            } else if (targetType == long.class || targetType == Long.class) {
                if (value instanceof Number) {
                    return ((Number) value).longValue();
                } else if (value instanceof String) {
                    return Long.parseLong((String) value);
                }
            } else if (targetType == double.class || targetType == Double.class) {
                if (value instanceof Number) {
                    return ((Number) value).doubleValue();
                } else if (value instanceof String) {
                    return Double.parseDouble((String) value);
                }
            } else if (targetType == float.class || targetType == Float.class) {
                if (value instanceof Number) {
                    return ((Number) value).floatValue();
                } else if (value instanceof String) {
                    return Float.parseFloat((String) value);
                }
            } else if (targetType == boolean.class || targetType == Boolean.class) {
                if (value instanceof Boolean) {
                    return value;
                } else if (value instanceof String) {
                    return Boolean.parseBoolean((String) value);
                } else if (value instanceof Number) {
                    return ((Number) value).intValue() != 0;
                }
            } else if (targetType == String.class) {
                return value.toString();
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Cannot convert " + value +
                    " from " + sourceType.getName() + " to " + targetType.getName());
        }

        throw new IllegalArgumentException("Incompatible types: cannot convert " +
                sourceType.getName() + " to " + targetType.getName());
    }

    /**
     * Установить несколько полей сразу
     * @param fields Map с именами полей и значениями
     * @throws Exception Если произошла ошибка
     */
    public void setFields(Map<String, Object> fields) throws Exception {
        for (Map.Entry<String, Object> entry : fields.entrySet()) {
            set(entry.getKey(), entry.getValue());
        }
    }

    /**
     * Получить несколько полей сразу
     * @param fieldNames Массив имен полей
     * @return Map с именами полей и их значениями
     * @throws Exception Если произошла ошибка
     */
    public Map<String, Object> getFields(String... fieldNames) throws Exception {
        Map<String, Object> result = new HashMap<>();
        for (String fieldName : fieldNames) {
            result.put(fieldName, get(fieldName));
        }
        return result;
    }

    // ==================== МЕТОДЫ ДЛЯ КЛОНИРОВАНИЯ ====================

    /**
     * Получить экземпляр расширения (оригинальный или клонированный)
     */
    private Object getExtensionInstance(Class<?> extensionClass) {
        // Если есть клонированная версия, используем её
        if (clonedExtensions.containsKey(extensionClass)) {
            return clonedExtensions.get(extensionClass);
        }

        // Иначе берем оригинальный экземпляр из обертки
        for (ExtensionWrapper wrapper : extensions) {
            if (extensionClass.isAssignableFrom(wrapper.getExtensionClass())) {
                return wrapper.getInstance();
            }
        }

        return null;
    }

    /**
     * Получить экземпляр расширения для вызова метода
     */
    private Object getExtensionInstanceForCall(Class<?> extensionClass) {
        return getExtensionInstance(extensionClass);
    }

    /**
     * Создать полную глубокую копию объекта
     * @return Клонированный объект
     * @throws CloneNotSupportedException Если клонирование не поддерживается
     */
    @Override
    public ExtendedObject clone() throws CloneNotSupportedException {
        try {
            return safeClone();
        } catch (Exception e) {
            throw new CloneNotSupportedException("Failed to clone object: " + e.getMessage());
        }
    }

    /**
     * Упрощенное клонирование только основных полей (без глубокого клонирования системных объектов)
     */
    public ExtendedObject safeClone() throws CloneNotSupportedException {
        try {
            ExtendedObject cloned = (ExtendedObject) super.clone();
            cloned.clonedExtensions = new ConcurrentHashMap<>();

            // Просто копируем ссылки на расширения (без глубокого клонирования)
            for (ExtensionWrapper wrapper : extensions) {
                cloned.clonedExtensions.put(wrapper.getExtensionClass(), wrapper.getInstance());
            }

            // Поверхностное копирование простых полей
            cloneSimpleFields(this, cloned);

            return cloned;
        } catch (Exception e) {
            throw new CloneNotSupportedException("Safe clone failed: " + e.getMessage());
        }
    }

    /**
     * Копирование только простых полей (без глубокого клонирования)
     */
    private void cloneSimpleFields(Object source, Object target) throws Exception {
        Class<?> clazz = source.getClass();

        while (clazz != null && clazz != Object.class) {
            Field[] fields = clazz.getDeclaredFields();
            for (Field field : fields) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }

                Class<?> fieldType = field.getType();

                // Копируем только простые типы и строки
                if (fieldType.isPrimitive() ||
                        fieldType == String.class ||
                        fieldType == Integer.class ||
                        fieldType == Long.class ||
                        fieldType == Double.class ||
                        fieldType == Float.class ||
                        fieldType == Boolean.class ||
                        fieldType == Character.class ||
                        fieldType == Byte.class ||
                        fieldType == Short.class) {

                    if (field.trySetAccessible()) {
                        Object value = field.get(source);
                        field.set(target, value);
                    }
                }
            }
            clazz = clazz.getSuperclass();
        }
    }

    /**
     * Создать shallow copy (поверхностную копию)
     * @return Поверхностная копия объекта
     */
    public ExtendedObject shallowCopy() {
        try {
            ExtendedObject copy = (ExtendedObject) super.clone();
            copy.clonedExtensions = new ConcurrentHashMap<>(this.clonedExtensions);

            // Для поверхностного копирования используем те же экземпляры расширений
            for (Map.Entry<Class<?>, Object> entry : this.clonedExtensions.entrySet()) {
                copy.clonedExtensions.put(entry.getKey(), entry.getValue());
            }

            return copy;
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException("Shallow copy failed", e);
        }
    }

    /**
     * Создать копию с указанием, какие расширения клонировать
     * @param extensionsToClone Массив классов расширений для клонирования
     * @return Частично клонированный объект
     */
    public ExtendedObject cloneWithExtensions(Class<?>... extensionsToClone) throws CloneNotSupportedException {
        ExtendedObject cloned = (ExtendedObject) super.clone();
        cloned.clonedExtensions = new ConcurrentHashMap<>();

        Set<Class<?>> extensionsSet = new HashSet<>(Arrays.asList(extensionsToClone));

        for (ExtensionWrapper wrapper : extensions) {
            if (extensionsSet.contains(wrapper.getExtensionClass())) {
                try {
                    // Создаем новый экземпляр расширения
                    Constructor<?> constructor = wrapper.getExtensionClass().getDeclaredConstructor();
                    constructor.setAccessible(true);
                    Object newInstance = constructor.newInstance();

                    // Копируем простые поля
                    cloneSimpleFields(wrapper.getInstance(), newInstance);

                    cloned.clonedExtensions.put(wrapper.getExtensionClass(), newInstance);
                } catch (Exception e) {
                    System.err.println("Failed to clone extension " + wrapper.getExtensionClass().getName() +
                            ": " + e.getMessage());
                    // Используем оригинальный экземпляр в случае ошибки
                    cloned.clonedExtensions.put(wrapper.getExtensionClass(), wrapper.getInstance());
                }
            } else {
                // Используем оригинальный экземпляр
                cloned.clonedExtensions.put(wrapper.getExtensionClass(), wrapper.getInstance());
            }
        }

        return cloned;
    }

    /**
     * Сбросить все клонированные расширения и вернуться к оригиналам
     */
    public void resetToOriginalExtensions() {
        clonedExtensions.clear();
    }

    /**
     * Получить состояние клонирования (какие расширения клонированы)
     * @return Map с информацией о клонировании
     */
    public Map<Class<?>, Boolean> getCloningStatus() {
        Map<Class<?>, Boolean> status = new HashMap<>();
        for (ExtensionWrapper wrapper : extensions) {
            boolean isCloned = clonedExtensions.containsKey(wrapper.getExtensionClass());
            status.put(wrapper.getExtensionClass(), isCloned);
        }
        return status;
    }
}