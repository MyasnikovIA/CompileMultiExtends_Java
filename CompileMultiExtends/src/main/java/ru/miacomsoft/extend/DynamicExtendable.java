package ru.miacomsoft.extend;

public interface DynamicExtendable {

    /**
     * Вызов метода по имени
     */
    Object call(String methodName, Object... args) throws Exception;

    /**
     * Получить экземпляр расширяющего класса
     */
    <T> T getExtension(Class<T> extensionClass);

    /**
     * Проверить наличие метода
     */
    boolean hasMethod(String methodName, Class<?>... paramTypes);

    /**
     * Получить все расширяющие классы
     */
    Class<?>[] getExtensions();
}