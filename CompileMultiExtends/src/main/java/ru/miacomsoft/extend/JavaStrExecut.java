package ru.miacomsoft.extend;

import ru.miacomsoft.extend.javastrexecut.*;

import javax.tools.*;
import javax.tools.JavaCompiler.CompilationTask;
import java.io.*;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

/**
 * Класс предназначен для динамической компиляции и выполнения JAVA кода из текста
 */
public class JavaStrExecut {

    /**
     * Места хранения скомпилированных классов по хэш коду класса
     */
    public static Map<String, Object> InstanceClassHash = new HashMap<>();

    /**
     * Места хранения скомпилированных классов по читаемому имени класса
     */
    public static Map<String, Object> InstanceClassName = new HashMap<>();

    /**
     * Объект компилируемого класса
     */
    public static class CompileObject {
        public Class<?> ClassNat = null;
        public Object ObjectInstance = null;
        public String CodeText = null;
        public String HashClass = null;
        public Map<String, Method> methods = new HashMap<>();
        public long lastModified = 0;
    }

    /**
     * Информация об ошибке компиляции
     */
    public static class CompileError {
        public String message;
        public String code;
        public int columnNumber;
        public Diagnostic.Kind kind;
        public long startPosition;
        public long position;
        public long endPosition;
        public long lineNumber;
        public String fullInfo;
        public String errorString;

        public CompileError(Diagnostic<? extends JavaFileObject> diagnostic) {
            this.message = diagnostic.getMessage(null);
            this.code = diagnostic.getCode();
            this.columnNumber = (int) diagnostic.getColumnNumber();
            this.kind = diagnostic.getKind();
            this.startPosition = diagnostic.getStartPosition();
            this.position = diagnostic.getPosition();
            this.endPosition = diagnostic.getEndPosition();
            this.lineNumber = diagnostic.getLineNumber();
            this.fullInfo = diagnostic.getKind() + ":\t Line [" + diagnostic.getLineNumber() +
                    "] \t Position [" + diagnostic.getPosition() + "]\t" +
                    diagnostic.getMessage(Locale.ROOT);
            this.errorString = diagnostic.toString();
        }
    }

    /**
     * Результат компиляции
     */
    public static class CompileResult {
        public boolean success;
        public String sourceCode;
        public List<CompileError> errors = new ArrayList<>();
        public String errorMessage;
        public Object compiledObject;

        public CompileResult(boolean success) {
            this.success = success;
        }

        public void addError(CompileError error) {
            errors.add(error);
        }
    }

    /**
     * Простой Map для замены JSONObject
     */
    public static class SimpleMap extends HashMap<String, Object> {
        public SimpleMap() {
            super();
        }

        public SimpleMap(Map<String, Object> map) {
            super(map);
        }

        public void putString(String key, String value) {
            put(key, value);
        }

        public String getString(String key, String defaultValue) {
            Object value = get(key);
            return value != null ? value.toString() : defaultValue;
        }

        public boolean getBoolean(String key, boolean defaultValue) {
            Object value = get(key);
            if (value instanceof Boolean) {
                return (Boolean) value;
            } else if (value instanceof String) {
                return "true".equalsIgnoreCase((String) value);
            }
            return defaultValue;
        }
    }

    /**
     * Простой List для замены JSONArray
     */
    public static class SimpleList extends ArrayList<Object> {
        public SimpleList() {
            super();
        }

        public SimpleList(Collection<?> collection) {
            super(collection);
        }
    }

    /**
     * Выполнить команду Java
     */
    public SimpleMap exec(String code, SimpleMap vars, SimpleMap session) {
        SimpleMap res = new SimpleMap();
        if (session == null) {
            session = new SimpleMap();
        }
        if (vars == null) {
            vars = new SimpleMap();
        }

        String src = "" +
                "import java.util.HashMap; \n" +
                "import java.util.Map; \n" +
                "import ru.miacomsoft.extend.JavaStrExecut.SimpleMap; \n" +
                "public class SpecialClassToCompileV2 { \n" +
                "    public SimpleMap evalFunc(SimpleMap vars, SimpleMap session) {\n" +
                "        " + code + ";\n" +
                "        return vars;\n" +
                "    }\n" +
                "}\n";

        res.put("JAVA_CODE_SRC", src);
        String hashCrs = getMd5Hash(src);

        try {
            CompileObject compileObject;
            if (!InstanceClassHash.containsKey(hashCrs)) {
                SpecialClassLoader classLoader = new SpecialClassLoader();
                CompileResult compileResult = compileMemoryMemory(src, "SpecialClassToCompileV2", classLoader, null);

                if (!compileResult.success) {
                    res.put("JAVA_ERROR", "Compilation failed");
                    return res;
                }

                compileObject = new CompileObject();
                compileObject.ClassNat = Class.forName("SpecialClassToCompileV2", false, classLoader);
                compileObject.ObjectInstance = compileObject.ClassNat.newInstance();
                InstanceClassHash.put(hashCrs, compileObject);
            } else {
                compileObject = (CompileObject) InstanceClassHash.get(hashCrs);
            }

            Class<?>[] argTypes = new Class<?>[]{SimpleMap.class, SimpleMap.class};
            Method meth = compileObject.ClassNat.getMethod("evalFunc", argTypes);
            SimpleMap result = (SimpleMap) meth.invoke(compileObject.ObjectInstance, vars, session);
            res.putAll(result);
            res.put("JAVA_CODE_SRC", src);

        } catch (Exception e) {
            res.put("JAVA_ERROR", e);
        }
        return res;
    }

    /**
     * Компиляция кода с присваиванием имени
     */
    public boolean compile(String name, List<String> importPacket, List<String> jarResources, String code, CompileResult result) {
        boolean res = true;
        StringBuilder importPacketString = new StringBuilder();
        Set<String> importSet = new LinkedHashSet<>(importPacket);

        for (String imp : importSet) {
            importPacketString.append("\nimport ").append(imp).append(";");
        }

        String src = "" +
                "import java.util.HashMap; \n" +
                "import java.util.Map; \n" +
                "import java.util.List; \n" +
                "import java.util.ArrayList; \n" +
                "import ru.miacomsoft.extend.JavaStrExecut.SimpleMap; \n" +
                "import ru.miacomsoft.extend.JavaStrExecut.SimpleList; \n" +
                "\npublic class SpecialClassToCompileV3 { \n" +
                "    public SimpleMap evalFunc(SimpleMap vars, Map<String, Object> session, SimpleList data) {\n" +
                "        " + code + ";\n" +
                "        return vars;\n" +
                "    }\n" +
                "}\n";

        String hashCrs = getMd5Hash(src);
        result.sourceCode = src;
        result.success = false;

        if (!InstanceClassHash.containsKey(hashCrs)) {
            SpecialClassLoader classLoader = new SpecialClassLoader();
            CompileResult compileResult = compileMemoryMemory(src, "SpecialClassToCompileV3", classLoader, jarResources);

            if (!compileResult.success) {
                result.errors.addAll(compileResult.errors);
                return false;
            }

            try {
                CompileObject compileObject = new CompileObject();
                compileObject.ClassNat = Class.forName("SpecialClassToCompileV3", false, classLoader);
                compileObject.ObjectInstance = compileObject.ClassNat.newInstance();
                compileObject.CodeText = src;
                InstanceClassHash.put(hashCrs, compileObject);
                InstanceClassName.put(name, compileObject);
                System.out.println("COMPILE mem: " + name);
                result.success = true;
                result.compiledObject = compileObject;
            } catch (Exception e) {
                result.errorMessage = parseErrorRunJava(e);
                res = false;
            }
        }
        return res;
    }

    /**
     * Компилирует файл Java с поддержкой множественного наследования
     */
    public boolean compileFile(String rootPath, String requestPath, CompileResult result) {
        boolean res = true;
        String src = "";
        String resourcePath = rootPath + '/' + requestPath;

        try {
            File nameFileObj = new File(resourcePath);
            String nameFile = nameFileObj.getName();
            long lastModified = nameFileObj.lastModified();
            String hashCrs = "";

            if (!InstanceClassName.containsKey(requestPath)) {
                src = readFileToString(resourcePath);

                // ПРЕПРОЦЕССИНГ: преобразуем множественное наследование
                src = MultipleInheritancePreprocessor.preprocessMultipleInheritance(src);

                hashCrs = getMd5Hash(src);
                result.sourceCode = src;
                result.success = false;
            } else {
                CompileObject compileObject = (CompileObject) InstanceClassName.get(requestPath);
                result.sourceCode = compileObject.CodeText;
                hashCrs = compileObject.HashClass;
                result.success = false;
            }

            if (!InstanceClassHash.containsKey(hashCrs)) {
                SpecialClassLoader classLoader = new SpecialClassLoader();

                // Извлекаем имя класса из исходного кода
                String fullClassName = extractFullClassName(src);
                String simpleClassName = (fullClassName != null && fullClassName.contains("."))
                        ? fullClassName.substring(fullClassName.lastIndexOf('.') + 1)
                        : nameFile.substring(0, nameFile.length() - 5);

                CompileResult compileResult = compileMemoryMemory(src, fullClassName != null ? fullClassName : simpleClassName, classLoader, null);

                if (!compileResult.success) {
                    result.errors.addAll(compileResult.errors);
                    return false;
                }

                try {
                    CompileObject compileObject = new CompileObject();

                    // Получаем реальное имя загруженного класса
                    String loadedClassName = classLoader.getLoadedClassName();
                    if (loadedClassName == null) {
                        // Если не удалось получить из classLoader, пробуем сами
                        if (fullClassName != null) {
                            compileObject.ClassNat = Class.forName(fullClassName, false, classLoader);
                        } else {
                            compileObject.ClassNat = Class.forName(simpleClassName, false, classLoader);
                        }
                    } else {
                        compileObject.ClassNat = classLoader.loadClass(loadedClassName);
                    }

                    compileObject.ObjectInstance = compileObject.ClassNat.newInstance();
                    compileObject.CodeText = src;
                    compileObject.HashClass = hashCrs;

                    // Кэшируем методы класса
                    for (Method method : compileObject.ClassNat.getMethods()) {
                        compileObject.methods.put(method.getName(), method);
                    }

                    compileObject.lastModified = lastModified;
                    InstanceClassHash.put(hashCrs, compileObject);
                    InstanceClassName.put(requestPath, compileObject);

                    // Если класс имеет аннотацию @extend, регистрируем его
                    if (compileObject.ClassNat.isAnnotationPresent(ru.miacomsoft.extend.extend.class)) {
                        registerExtendedClass(compileObject.ClassNat);
                    }

                    System.out.println("✓ COMPILE File: " + requestPath + " -> " + compileObject.ClassNat.getName());
                    result.success = true;
                    result.compiledObject = compileObject;

                } catch (Exception e) {
                    result.errorMessage = parseErrorRunJava(e);
                    res = false;
                }
            } else {
                // Класс уже в кэше
                CompileObject compileObject = (CompileObject) InstanceClassHash.get(hashCrs);
                result.success = true;
                result.compiledObject = compileObject;
                System.out.println("✓ Using cached: " + compileObject.ClassNat.getName());
            }
        } catch (Exception e) {
            result.errorMessage = "Error reading file: " + resourcePath + " - " + e.getMessage();
            return false;
        }
        return res;
    }

    /**
     * Регистрирует класс с аннотацией @extend в системе ExtendedObject
     */
    private void registerExtendedClass(Class<?> clazz) {
        try {
            ru.miacomsoft.extend.extend annotation =
                    clazz.getAnnotation(ru.miacomsoft.extend.extend.class);

            if (annotation != null) {
                // Добавляем в статический кэш ExtendedObject
                java.lang.reflect.Field cacheField =
                        ru.miacomsoft.extend.ExtendedObject.class.getDeclaredField("extendedClassesCache");
                cacheField.setAccessible(true);

                @SuppressWarnings("unchecked")
                java.util.Map<Class<?>, Class<?>[]> cache =
                        (java.util.Map<Class<?>, Class<?>[]>) cacheField.get(null);

                cache.put(clazz, annotation.value());

                System.out.println("✓ Registered extended class: " + clazz.getName() +
                        " with " + annotation.value().length + " parents");
            }
        } catch (Exception e) {
            System.err.println("Failed to register extended class: " + e.getMessage());
        }
    }

    /**
     * Компилирует исходный код в памяти с поддержкой package
     */
    public CompileResult compileMemoryMemory(String src, String name, SpecialClassLoader classLoader, List<String> jarResources) {
        CompileResult result = new CompileResult(false);
        result.sourceCode = src;

        if (jarResources == null) {
            jarResources = new ArrayList<>();
        }

        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            result.errorMessage = "Java compiler not available. Make sure you're running with JDK.";
            return result;
        }

        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        StandardJavaFileManager standardFileManager = compiler.getStandardFileManager(diagnostics, null, null);

        // Создаем специальный FileManager для поддержки package
        SpecialJavaFileManager fileManager = new SpecialJavaFileManager(standardFileManager, classLoader);

        List<String> options = new ArrayList<>();
        StringBuilder classpath = new StringBuilder(System.getProperty("java.class.path"));

        for (String jar : jarResources) {
            File file = new File(jar);
            if (file.exists()) {
                classpath.append(File.pathSeparator).append(file.getAbsolutePath());
            }
        }

        options.addAll(Arrays.asList("-classpath", classpath.toString()));

        // Определяем имя класса из исходного кода
        String actualClassName = extractFullClassName(src);
        if (actualClassName == null) {
            actualClassName = name; // fallback
        }

        CompilationTask task = compiler.getTask(
                null,
                fileManager,
                diagnostics,
                options,
                null,
                Arrays.asList(new MemorySource(actualClassName, src))
        );

        boolean success = task.call();

        if (!success) {
            for (Diagnostic<? extends JavaFileObject> diagnostic : diagnostics.getDiagnostics()) {
                result.addError(new CompileError(diagnostic));
            }
            return result;
        }

        result.success = true;
        return result;
    }

    /**
     * Выполнить ранее скомпилированную функцию
     */
    public SimpleMap runFunction(String nameFunction, SimpleMap vars, Map<String, Object> session, SimpleList data) {
        SimpleMap res = new SimpleMap();
        if (session == null) {
            session = new HashMap<>();
        }
        if (vars == null) {
            vars = new SimpleMap();
        }
        if (data == null) {
            data = new SimpleList();
        }

        try {
            if (!InstanceClassName.containsKey(nameFunction)) {
                res.put("JAVA_ERROR", "Compile file not found");
            } else {
                CompileObject compileObject = (CompileObject) InstanceClassName.get(nameFunction);
                Class<?>[] argTypes = new Class<?>[]{SimpleMap.class, Map.class, SimpleList.class};
                Method meth = compileObject.ClassNat.getMethod("evalFunc", argTypes);
                SimpleMap result = (SimpleMap) meth.invoke(compileObject.ObjectInstance, vars, session, data);
                res.putAll(result);
            }
        } catch (InvocationTargetException e) {
            res.put("JAVA_ERROR", e.getClass().getName() + ": " + e.getMessage());
            System.err.println(e.getClass().getName() + ": " + e.getMessage());
        } catch (IllegalAccessException e) {
            res.put("JAVA_ERROR", e.getClass().getName() + ": " + e.getMessage());
            System.err.println(e.getClass().getName() + ": " + e.getMessage());
        } catch (NoSuchMethodException e) {
            res.put("JAVA_ERROR", e.getClass().getName() + ": " + e.getMessage());
            System.err.println(e.getClass().getName() + ": " + e.getMessage());
        } catch (Exception e) {
            res.put("JAVA_ERROR", e.getClass().getName() + ": " + e.getMessage());
            System.err.println(e.getClass().getName() + ": " + e.getMessage());
        }
        return res;
    }

    /**
     * Проверка наличия скомпилированной функции
     */
    public boolean existJavaFunction(String name) {
        return InstanceClassName.containsKey(name);
    }

    /**
     * Упрощенный метод компиляции
     */
    public boolean compile(String name, String code) {
        CompileResult result = new CompileResult(false);
        return compile(name, new ArrayList<>(), new ArrayList<>(), code, result);
    }

    /**
     * Вспомогательные методы
     */
    private String readFileToString(String filePath) throws IOException {
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        return content.toString();
    }

    public static String getMd5Hash(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(input.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String parseErrorRunJava(Exception exception) {
        StringBuilder sbError = new StringBuilder();
        sbError.append("Error occurred: ").append(exception.getMessage()).append("\n");
        sbError.append("Error type: ").append(exception.getClass().getName()).append("\n");

        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        exception.printStackTrace(pw);
        sbError.append("Stack trace:\n").append(sw.toString());

        return sbError.toString();
    }

    public static String parseErrorCompile(CompileResult result) {
        StringBuilder message = new StringBuilder("HTTP error compile Java file:\n");
        if (!result.errors.isEmpty()) {
            message.append("Found ").append(result.errors.size()).append(" error(s).\n");
            for (CompileError error : result.errors) {
                message.append("<pre>").append(error.errorString).append("</pre>\n");
            }
        }

        if (result.sourceCode != null && !result.errors.isEmpty()) {
            StringBuilder dstError = new StringBuilder();
            String srcCode = result.sourceCode;
            CompileError firstError = result.errors.get(0);

            dstError.append(srcCode.substring(0, (int) firstError.startPosition));
            if (firstError.startPosition == firstError.endPosition) {
                dstError.append("<span style=\"color: crimson;\">");
                dstError.append(" >#< ");
                dstError.append(firstError.message);
                dstError.append("</span>");
            } else {
                dstError.append("<span style=\"color: crimson;\">");
                dstError.append(srcCode.substring((int) firstError.startPosition, (int) firstError.endPosition));
                dstError.append("</span>");
            }
            dstError.append(srcCode.substring((int) firstError.endPosition));

            message.append("<br/><pre>").append(dstError).append("</pre>");
        }

        return message.toString();
    }

    public static String parseErrorCompileTerminal(CompileResult result) {
        StringBuilder message = new StringBuilder("HTTP error compile Java file:\n");
        if (!result.errors.isEmpty()) {
            message.append("Found ").append(result.errors.size()).append(" error(s).\n");
            for (CompileError error : result.errors) {
                message.append(error.errorString).append("\n");
            }
        }
        return message.toString();
    }

    /**
     * Получить скомпилированный класс по пути
     */
    public CompileObject getCompiledClass(String requestPath) {
        return (CompileObject) InstanceClassName.get(requestPath);
    }

    /**
     * Получить скомпилированный класс по имени
     */
    public CompileObject getCompiledClassByName(String className) {
        for (Object value : InstanceClassName.values()) {
            CompileObject obj = (CompileObject) value;
            if (obj.ClassNat.getSimpleName().equals(className) ||
                    obj.ClassNat.getName().equals(className)) {
                return obj;
            }
        }
        return null;
    }
    /**
     * Извлекает полное имя класса из исходного кода с учетом package
     */
    private static String extractFullClassName(String sourceCode) {
        if (sourceCode == null || sourceCode.trim().isEmpty()) {
            return null;
        }

        String[] lines = sourceCode.split("\\r?\\n");
        String packageName = null;
        String className = null;

        // Ищем package
        for (String line : lines) {
            line = line.trim();
            if (line.startsWith("package ")) {
                packageName = line.substring(8, line.indexOf(';')).trim();
                break;
            }
        }

        // Ищем класс
        for (String line : lines) {
            line = line.trim();
            if (line.startsWith("public class ") || line.startsWith("class ")) {
                // Убираем модификаторы
                line = line.replace("public ", "").replace("final ", "")
                        .replace("abstract ", "").replace("class ", "");

                // Извлекаем имя класса
                int endIndex = line.indexOf(' ');
                if (endIndex == -1) endIndex = line.indexOf('{');
                if (endIndex == -1) endIndex = line.length();

                className = line.substring(0, endIndex).trim();
                break;
            }
        }

        if (className == null) {
            return null;
        }

        if (packageName != null && !packageName.isEmpty()) {
            return packageName + "." + className;
        }

        return className;
    }
    /**
     * Компилирует исходный код с поддержкой множественного наследования
     */
    public boolean compileWithMultipleInheritance(String name, String code, CompileResult result) {
        // Препроцессинг: преобразуем множественное наследование
        String processedCode = MultipleInheritancePreprocessor.preprocessMultipleInheritance(code);

        // Логируем преобразование
        if (!processedCode.equals(code)) {
            System.out.println("✓ Множественное наследование преобразовано");
            System.out.println("Оригинальный код:");
            System.out.println(code.substring(0, Math.min(200, code.length())) + "...");
            System.out.println("\nПреобразованный код:");
            System.out.println(processedCode.substring(0, Math.min(300, processedCode.length())) + "...");
        }

        // Используем обычную компиляцию
        return compile(name, new ArrayList<>(), new ArrayList<>(), processedCode, result);
    }
}