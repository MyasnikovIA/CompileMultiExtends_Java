package ru.miacomsoft.extend;

import java.io.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ExtendedDynamicCompiler {

    private static final JavaStrExecut javaCompiler = new JavaStrExecut();
    private static final Map<String, Class<?>> dynamicExtensionsCache = new ConcurrentHashMap<>();
    private static final Map<Class<?>, Set<Class<?>>> dynamicExtensionsByBase = new ConcurrentHashMap<>();

    public static Class<?> compileAndLoadExtension(Class<?> baseClass, String sourceFilePath) throws Exception {
        String cacheKey = baseClass.getName() + ":" + sourceFilePath;

        if (dynamicExtensionsCache.containsKey(cacheKey)) {
            return dynamicExtensionsCache.get(cacheKey);
        }

        File sourceFile = new File(sourceFilePath);
        if (!sourceFile.exists()) {
            throw new FileNotFoundException("Source file not found: " + sourceFilePath);
        }

        // Компилируем файл
        JavaStrExecut.CompileResult compileResult = new JavaStrExecut.CompileResult(false);
        String rootPath = sourceFile.getParent() != null ? sourceFile.getParent() : ".";
        boolean compiled = javaCompiler.compileFile(rootPath, sourceFile.getName(), compileResult);

        if (!compiled) {
            String errorMsg = "Compilation failed";
            if (compileResult.errorMessage != null) {
                errorMsg += ": " + compileResult.errorMessage;
            }
            if (!compileResult.errors.isEmpty()) {
                errorMsg += "\nErrors:";
                for (JavaStrExecut.CompileError error : compileResult.errors) {
                    errorMsg += "\n- " + error.message + " at line " + error.lineNumber;
                }
            }
            throw new RuntimeException(errorMsg);
        }

        // Получаем скомпилированный класс
        JavaStrExecut.CompileObject compileObject = javaCompiler.getCompiledClass(sourceFile.getName());
        if (compileObject == null || compileObject.ClassNat == null) {
            // Пробуем найти по имени класса
            String className = sourceFile.getName().replace(".Java", "").replace(".java", "");
            compileObject = javaCompiler.getCompiledClassByName(className);
            if (compileObject == null) {
                throw new ClassNotFoundException("Failed to load compiled class from: " + sourceFilePath);
            }
        }

        // Регистрируем как расширение
        registerDynamicExtension(baseClass, compileObject.ClassNat);
        dynamicExtensionsCache.put(cacheKey, compileObject.ClassNat);

        System.out.println("✓ Successfully compiled: " + compileObject.ClassNat.getName());
        return compileObject.ClassNat;
    }

    public static Class<?> compileFromSource(Class<?> baseClass, String className, String sourceCode) throws Exception {
        String cacheKey = baseClass.getName() + ":" + className;

        if (dynamicExtensionsCache.containsKey(cacheKey)) {
            return dynamicExtensionsCache.get(cacheKey);
        }

        // Создаем полный исходный код
        String fullSourceCode = createExtensionSourceCode(baseClass, className, sourceCode);

        // Отладочный вывод
        System.out.println("=== Source Code to Compile ===");
        System.out.println(fullSourceCode);
        System.out.println("==============================");

        // Сохраняем во временный файл
        File tempFile = new File("temp_" + className + ".Java");
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(fullSourceCode);
        }

        try {
            // Компилируем
            JavaStrExecut.CompileResult compileResult = new JavaStrExecut.CompileResult(false);
            boolean compiled = javaCompiler.compileFile(".", tempFile.getName(), compileResult);

            if (!compiled) {
                StringBuilder errorMsg = new StringBuilder("Compilation failed");
                if (compileResult.errorMessage != null) {
                    errorMsg.append(": ").append(compileResult.errorMessage);
                }
                if (!compileResult.errors.isEmpty()) {
                    errorMsg.append("\nCompilation errors:");
                    for (JavaStrExecut.CompileError error : compileResult.errors) {
                        errorMsg.append("\n- Line ").append(error.lineNumber)
                                .append(": ").append(error.message);
                        if (error.startPosition > 0 && compileResult.sourceCode != null) {
                            // Показываем контекст ошибки
                            int start = Math.max(0, (int)error.startPosition - 20);
                            int end = Math.min(compileResult.sourceCode.length(), (int)error.endPosition + 20);
                            errorMsg.append("\n  Context: ...")
                                    .append(compileResult.sourceCode.substring(start, end))
                                    .append("...");
                        }
                    }
                }
                throw new RuntimeException(errorMsg.toString());
            }

            // Загружаем класс
            JavaStrExecut.CompileObject compileObject = javaCompiler.getCompiledClass(tempFile.getName());
            if (compileObject == null || compileObject.ClassNat == null) {
                compileObject = javaCompiler.getCompiledClassByName(className);
                if (compileObject == null) {
                    // Пробуем альтернативное имя
                    compileObject = javaCompiler.getCompiledClassByName("SpecialClassToCompileV3");
                }
                if (compileObject == null) {
                    throw new ClassNotFoundException("Failed to load compiled class: " + className);
                }
            }

            // Регистрируем расширение
            registerDynamicExtension(baseClass, compileObject.ClassNat);
            dynamicExtensionsCache.put(cacheKey, compileObject.ClassNat);

            System.out.println("✓ Class compiled successfully: " + compileObject.ClassNat.getName());
            return compileObject.ClassNat;
        } finally {
            if (tempFile.exists()) {
                tempFile.delete();
            }
        }
    }

    private static String createExtensionSourceCode(Class<?> baseClass, String className, String originalCode) {
        StringBuilder source = new StringBuilder();

        // Пакет
        source.append("package ru.miacomsoft.extend.generated;\n\n");

        // Импорты
        source.append("import ru.miacomsoft.extend.extend;\n");
        source.append("import ru.miacomsoft.extend.ExtendedObject;\n");
        source.append("import java.util.*;\n");
        source.append("import ru.miacomsoft.extend.JavaStrExecut.SimpleMap;\n");
        source.append("import ru.miacomsoft.extend.JavaStrExecut.SimpleList;\n");

        // Добавляем импорт базового класса с полным путем
        source.append("import ").append(baseClass.getName()).append(";\n\n");

        // Аннотация @extend
        source.append("@extend(").append(baseClass.getSimpleName()).append(".class)\n");

        // Класс
        source.append("public class ").append(className).append(" {\n\n");

        // Добавляем пользовательский код
        if (originalCode.contains("public class") || originalCode.contains("class ")) {
            source.append(originalCode);
        } else {
            source.append(originalCode).append("\n");
        }

        source.append("\n}\n");
        return source.toString();
    }

    private static void registerDynamicExtension(Class<?> baseClass, Class<?> extensionClass) {
        // Проверяем аннотацию
        extend annotation = extensionClass.getAnnotation(extend.class);
        if (annotation == null) {
            System.err.println("Warning: Class " + extensionClass.getName() +
                    " doesn't have @extend annotation");
            return;
        }

        // Добавляем в кэш ExtendedObject
        ExtendedObject.extendedClassesCache.put(extensionClass, annotation.value());

        // Создаем обертку для расширения
        try {
            ExtensionWrapper wrapper = new ExtensionWrapper(extensionClass);
            List<ExtensionWrapper> wrappers = ExtendedObject.extensionWrappersCache
                    .computeIfAbsent(extensionClass, k -> new ArrayList<>());
            wrappers.add(wrapper);

            // Сохраняем связь базовый класс -> расширение
            dynamicExtensionsByBase
                    .computeIfAbsent(baseClass, k -> new HashSet<>())
                    .add(extensionClass);

            System.out.println("✓ Extension registered: " +
                    extensionClass.getName() + " -> " + baseClass.getName());

        } catch (Exception e) {
            System.err.println("Failed to create extension wrapper: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static Set<Class<?>> getDynamicExtensions(Class<?> baseClass) {
        return dynamicExtensionsByBase.getOrDefault(baseClass, Collections.emptySet());
    }

    public static void addDynamicExtensions(ExtendedObject target) {
        try {
            Class<?> targetClass = target.getClass();
            Set<Class<?>> dynamicExtensions = getDynamicExtensions(targetClass);

            if (!dynamicExtensions.isEmpty()) {
                Field extensionsField = ExtendedObject.class.getDeclaredField("extensions");
                extensionsField.setAccessible(true);

                @SuppressWarnings("unchecked")
                List<ExtensionWrapper> extensions = (List<ExtensionWrapper>) extensionsField.get(target);

                // Добавляем обертки для динамических расширений
                for (Class<?> extensionClass : dynamicExtensions) {
                    List<ExtensionWrapper> wrappers = ExtendedObject.extensionWrappersCache.get(extensionClass);
                    if (wrappers != null && !wrappers.isEmpty()) {
                        boolean alreadyAdded = extensions.stream()
                                .anyMatch(w -> w.getExtensionClass().equals(extensionClass));
                        if (!alreadyAdded) {
                            extensions.add(wrappers.get(0));
                            System.out.println("✓ Added extension " + extensionClass.getSimpleName() +
                                    " to object");
                        }
                    }
                }

                // Обновляем кэш полей
                Method cacheFieldsMethod = ExtendedObject.class.getDeclaredMethod("cacheFields");
                cacheFieldsMethod.setAccessible(true);
                cacheFieldsMethod.invoke(target);
            }
        } catch (Exception e) {
            System.err.println("Failed to add dynamic extensions: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static class ExtensionBuilder {
        private Class<?> baseClass;
        private String className = "DynamicExtension";
        private final List<String> imports = new ArrayList<>();
        private final List<String> fields = new ArrayList<>();
        private final List<String> methods = new ArrayList<>();

        public ExtensionBuilder(Class<?> baseClass) {
            this.baseClass = baseClass;
            addDefaultImports();
        }

        private void addDefaultImports() {
            imports.add("import ru.miacomsoft.extend.extend;");
            imports.add("import ru.miacomsoft.extend.ExtendedObject;");
            imports.add("import java.util.*;");
            imports.add("import ru.miacomsoft.extend.JavaStrExecut.SimpleMap;");
            imports.add("import ru.miacomsoft.extend.JavaStrExecut.SimpleList;");
        }

        public ExtensionBuilder setClassName(String className) {
            this.className = className;
            return this;
        }

        public ExtensionBuilder addImport(String importStatement) {
            imports.add(importStatement);
            return this;
        }

        public ExtensionBuilder addField(String fieldDeclaration) {
            fields.add(fieldDeclaration);
            return this;
        }

        public ExtensionBuilder addMethod(String methodCode) {
            methods.add(methodCode);
            return this;
        }

        public ExtensionBuilder addSimpleMethod(String methodName, String returnType, String body) {
            String method = String.format(
                    "public %s %s() {\n    %s\n}",
                    returnType, methodName, body
            );
            methods.add(method);
            return this;
        }

        public Class<?> build() throws Exception {
            StringBuilder source = new StringBuilder();

            source.append("package ru.miacomsoft.extend.generated;\n\n");

            for (String imp : imports) {
                source.append(imp).append("\n");
            }
            source.append("\n");

            source.append("@extend(").append(baseClass.getSimpleName()).append(".class)\n");
            source.append("public class ").append(className).append(" {\n\n");

            for (String field : fields) {
                source.append("    ").append(field).append("\n");
            }
            if (!fields.isEmpty()) {
                source.append("\n");
            }

            for (String method : methods) {
                String indentedMethod = method.replace("\n", "\n    ");
                source.append("    ").append(indentedMethod).append("\n\n");
            }

            source.append("}\n");

            return compileFromSource(baseClass, className, source.toString());
        }
    }
}