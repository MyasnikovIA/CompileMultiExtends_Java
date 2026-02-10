package ru.miacomsoft.extend;

import javax.tools.*;
import java.io.*;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class DynamicCompiler {

    private static final String DEFAULT_SOURCE_FILE = "test.Java";
    private static final String COMPILE_DIR = "compiled_classes";
    private static final Map<String, Class<?>> compiledClassesCache = new ConcurrentHashMap<>();
    private static final List<URL> classpathUrls = new ArrayList<>();

    static {
        // Инициализация classpath из текущего контекста
        initializeClasspath();
        ensureCompileDirectory();
    }

    /**
     * Компилирует и загружает класс из файла test.Java
     * @return Скомпилированный класс
     */
    public static Class<?> compileAndLoadClass() throws Exception {
        return compileAndLoadClass(DEFAULT_SOURCE_FILE);
    }

    /**
     * Компилирует и загружает класс из указанного файла
     * @param sourceFilePath путь к файлу с исходным кодом
     * @return Скомпилированный класс
     */
    public static Class<?> compileAndLoadClass(String sourceFilePath) throws Exception {
        File sourceFile = new File(sourceFilePath);
        if (!sourceFile.exists()) {
            throw new FileNotFoundException("Source file not found: " + sourceFilePath);
        }

        // Читаем исходный код
        String sourceCode = Files.readString(sourceFile.toPath(), StandardCharsets.UTF_8);

        // Извлекаем имя класса из исходного кода
        String className = extractClassName(sourceCode);
        if (className == null) {
            throw new IllegalArgumentException("Cannot extract class name from source code");
        }

        // Проверяем кэш
        if (compiledClassesCache.containsKey(className)) {
            return compiledClassesCache.get(className);
        }

        // Компилируем
        boolean success = compileJavaSource(sourceFile, className);
        if (!success) {
            throw new RuntimeException("Compilation failed for class: " + className);
        }

        // Загружаем скомпилированный класс
        Class<?> compiledClass = loadCompiledClass(className);
        compiledClassesCache.put(className, compiledClass);

        // Автоматически регистрируем как расширение, если есть аннотация @extend
        registerAsExtensionIfAnnotated(compiledClass);

        return compiledClass;
    }

    /**
     * Динамически компилирует строку с исходным кодом
     * @param className имя класса (должно совпадать с именем в коде)
     * @param sourceCode исходный код класса
     * @return Скомпилированный и загруженный класс
     */
    public static Class<?> compileFromSource(String className, String sourceCode) throws Exception {
        // Создаем временный файл
        Path tempFile = Paths.get(COMPILE_DIR, className + ".java");
        Files.writeString(tempFile, sourceCode, StandardCharsets.UTF_8);

        try {
            return compileAndLoadClass(tempFile.toString());
        } finally {
            // Удаляем временный файл
            Files.deleteIfExists(tempFile);
        }
    }

    /**
     * Компилирует все .Java файлы в указанной директории
     */
    public static Map<String, Class<?>> compileAllInDirectory(String directoryPath) throws Exception {
        Map<String, Class<?>> results = new HashMap<>();
        File dir = new File(directoryPath);

        if (!dir.exists() || !dir.isDirectory()) {
            throw new IllegalArgumentException("Directory not found: " + directoryPath);
        }

        File[] javaFiles = dir.listFiles((d, name) -> name.endsWith(".Java") || name.endsWith(".java"));
        if (javaFiles == null) {
            return results;
        }

        for (File javaFile : javaFiles) {
            try {
                Class<?> clazz = compileAndLoadClass(javaFile.getAbsolutePath());
                results.put(clazz.getName(), clazz);
                System.out.println("Successfully compiled: " + clazz.getName());
            } catch (Exception e) {
                System.err.println("Failed to compile " + javaFile.getName() + ": " + e.getMessage());
            }
        }

        return results;
    }

    /**
     * Обновляет существующий скомпилированный класс (перекомпиляция)
     */
    public static Class<?> recompileClass(String className) throws Exception {
        // Удаляем из кэша
        compiledClassesCache.remove(className);

        // Ищем исходный файл
        Path sourceFile = findSourceFileForClass(className);
        if (sourceFile == null) {
            throw new FileNotFoundException("Source file for class " + className + " not found");
        }

        return compileAndLoadClass(sourceFile.toString());
    }

    /**
     * Получить все динамически скомпилированные классы
     */
    public static Set<Class<?>> getCompiledClasses() {
        return new HashSet<>(compiledClassesCache.values());
    }

    /**
     * Проверяет, был ли класс скомпилирован динамически
     */
    public static boolean isDynamicallyCompiled(Class<?> clazz) {
        return compiledClassesCache.containsValue(clazz);
    }

    /**
     * Сбрасывает все скомпилированные классы
     */
    public static void clearCompiledClasses() {
        compiledClassesCache.clear();
        // Можно также удалить скомпилированные файлы
        deleteCompiledFiles();
    }

    // ==================== ПРИВАТНЫЕ МЕТОДЫ ====================

    private static void initializeClasspath() {
        try {
            // Получаем classpath текущего приложения
            String classpath = System.getProperty("java.class.path");
            String[] paths = classpath.split(File.pathSeparator);

            for (String path : paths) {
                if (!path.trim().isEmpty()) {
                    File file = new File(path);
                    if (file.exists()) {
                        classpathUrls.add(file.toURI().toURL());
                    }
                }
            }

            // Добавляем директорию для скомпилированных классов
            classpathUrls.add(new File(COMPILE_DIR).toURI().toURL());

        } catch (Exception e) {
            System.err.println("Failed to initialize classpath: " + e.getMessage());
        }
    }

    private static void ensureCompileDirectory() {
        File dir = new File(COMPILE_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    private static String extractClassName(String sourceCode) {
        // Простая регулярка для извлечения имени класса
        // Ищет 'class ИмяКласса' или 'public class ИмяКласса'
        String[] lines = sourceCode.split("\\r?\\n");
        for (String line : lines) {
            line = line.trim();
            if (line.startsWith("public class ") || line.startsWith("class ")) {
                String[] parts = line.split("\\s+");
                for (int i = 0; i < parts.length; i++) {
                    if (parts[i].equals("class") || parts[i].equals("public") && i + 1 < parts.length && parts[i + 1].equals("class")) {
                        int classIndex = parts[i].equals("class") ? i + 1 : i + 2;
                        if (classIndex < parts.length) {
                            String className = parts[classIndex];
                            // Убираем возможные расширения или {
                            className = className.replace("{", "").trim();
                            if (className.contains("<")) {
                                className = className.substring(0, className.indexOf('<'));
                            }
                            return className;
                        }
                    }
                }
            }
        }
        return null;
    }

    private static boolean compileJavaSource(File sourceFile, String className) {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            throw new RuntimeException("Java Compiler not available. Make sure you're running with JDK, not JRE.");
        }

        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        StandardJavaFileManager fileManager = compiler.getStandardFileManager(diagnostics, null, StandardCharsets.UTF_8);

        try {
            // Подготавливаем classpath
            List<String> options = new ArrayList<>();
            options.add("-d");
            options.add(COMPILE_DIR);
            options.add("-cp");
            options.add(getClasspathString());

            // Подготавливаем исходные файлы
            Iterable<? extends JavaFileObject> compilationUnits = fileManager.getJavaFileObjectsFromFiles(
                    Collections.singletonList(sourceFile)
            );

            // Создаем задачу компиляции
            JavaCompiler.CompilationTask task = compiler.getTask(
                    null,
                    fileManager,
                    diagnostics,
                    options,
                    null,
                    compilationUnits
            );

            boolean success = task.call();

            // Вывод диагностики
            if (!success) {
                System.err.println("Compilation failed for: " + className);
                for (Diagnostic<? extends JavaFileObject> diagnostic : diagnostics.getDiagnostics()) {
                    System.err.printf("Line %d: %s%n",
                            diagnostic.getLineNumber(),
                            diagnostic.getMessage(null));
                }
            }

            return success;

        } catch (Exception e) {
            System.err.println("Compilation error: " + e.getMessage());
            return false;
        } finally {
            try {
                fileManager.close();
            } catch (IOException e) {
                System.err.println("Error closing file manager: " + e.getMessage());
            }
        }
    }

    private static Class<?> loadCompiledClass(String className) throws Exception {
        // Создаем специальный ClassLoader для загрузки скомпилированных классов
        URLClassLoader classLoader = new URLClassLoader(
                classpathUrls.toArray(new URL[0]),
                Thread.currentThread().getContextClassLoader()
        );

        try {
            return classLoader.loadClass(className);
        } catch (ClassNotFoundException e) {
            // Пробуем загрузить с учетом package
            Path classFile = Paths.get(COMPILE_DIR, className.replace('.', File.separatorChar) + ".class");
            if (!Files.exists(classFile)) {
                throw new ClassNotFoundException("Compiled class file not found: " + classFile);
            }

            // Используем пользовательский ClassLoader для загрузки
            return classLoader.loadClass(className);
        }
    }

    private static void registerAsExtensionIfAnnotated(Class<?> clazz) {
        if (clazz.isAnnotationPresent(extend.class)) {
            // Добавляем в кэш ExtendedObject
            ExtendedObject.extendedClassesCache.put(clazz, clazz.getAnnotation(extend.class).value());

            // Создаем обёртки для расширений
            try {
                List<ExtensionWrapper> wrappers = new ArrayList<>();
                for (Class<?> extClass : clazz.getAnnotation(extend.class).value()) {
                    try {
                        ExtensionWrapper wrapper = new ExtensionWrapper(extClass);
                        wrappers.add(wrapper);
                    } catch (Exception e) {
                        System.err.println("Failed to create extension wrapper for " +
                                extClass.getName() + ": " + e.getMessage());
                    }
                }
                ExtendedObject.extensionWrappersCache.put(clazz, wrappers);

                System.out.println("Dynamically compiled class registered as extension: " + clazz.getName());
            } catch (Exception e) {
                System.err.println("Failed to register dynamically compiled class as extension: " + e.getMessage());
            }
        }
    }

    private static String getClasspathString() {
        StringBuilder cp = new StringBuilder();
        for (URL url : classpathUrls) {
            if (cp.length() > 0) cp.append(File.pathSeparator);
            cp.append(new File(url.getPath()).getAbsolutePath());
        }
        return cp.toString();
    }

    private static Path findSourceFileForClass(String className) {
        // Ищем в нескольких возможных местах
        String[] possiblePaths = {
                DEFAULT_SOURCE_FILE,
                COMPILE_DIR + File.separator + className + ".java",
                className + ".java"
        };

        for (String path : possiblePaths) {
            File file = new File(path);
            if (file.exists()) {
                return file.toPath();
            }
        }

        return null;
    }

    private static void deleteCompiledFiles() {
        try {
            File dir = new File(COMPILE_DIR);
            if (dir.exists() && dir.isDirectory()) {
                File[] classFiles = dir.listFiles((d, name) -> name.endsWith(".class"));
                if (classFiles != null) {
                    for (File file : classFiles) {
                        file.delete();
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error deleting compiled files: " + e.getMessage());
        }
    }

    /**
     * Вспомогательный метод для горячей замены методов
     */
    public static void hotSwapMethod(Class<?> targetClass, String methodName, String newMethodSource) throws Exception {
        // Этот метод требует более сложной реализации с использованием
        // инструментов типа Java Instrumentation API
        // Здесь представлена упрощенная версия

        System.out.println("Hot-swapping method " + methodName + " in class " + targetClass.getName());

        // В реальной реализации здесь был бы код для:
        // 1. Перекомпиляции класса с измененным методом
        // 2. Перезагрузки класса с помощью ClassLoader
        // 3. Обновления кэшей в ExtendedObject

        throw new UnsupportedOperationException("Full hot-swap requires Java Instrumentation API");
    }
}