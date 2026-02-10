package ru.miacomsoft.extend;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Map;

/**
 * Утилита для работы с динамическим кодом
 */
public class DynamicCodeUtils {

    /**
     * Создает шаблон класса-расширения
     */
    public static String createExtensionTemplate(String className, String targetClass, String... methods) {
        StringBuilder template = new StringBuilder();

        template.append("package ru.miacomsoft.extend.generated;\n\n");
        template.append("import ru.miacomsoft.extend.extend;\n\n");
        template.append("@extend(").append(targetClass).append(".class)\n");
        template.append("public class ").append(className).append(" {\n\n");

        for (String method : methods) {
            template.append("    public void ").append(method).append("() {\n");
            template.append("        System.out.println(\"").append(method).append(" called\");\n");
            template.append("    }\n\n");
        }

        template.append("}\n");
        return template.toString();
    }

    /**
     * Сохраняет исходный код в файл
     */
    public static File saveSourceToFile(String sourceCode, String fileName) throws IOException {
        File file = new File(fileName);
        try (FileWriter writer = new FileWriter(file)) {
            writer.write(sourceCode);
        }
        return file;
    }

    /**
     * Компилирует и создает экземпляр динамического класса
     */
    public static <T> T createDynamicInstance(String className, String sourceCode) throws Exception {
        Class<?> clazz = DynamicCompiler.compileFromSource(className, sourceCode);
        return (T) clazz.getDeclaredConstructor().newInstance();
    }

    /**
     * Автоматическое обновление расширений при изменении файлов
     */
    public static void watchAndReload(String directory) {
        // Реализация File Watcher для автоматической перекомпиляции
        // В реальном приложении можно использовать WatchService API
        Thread watchThread = new Thread(() -> {
            try {
                long lastModified = 0;
                while (!Thread.currentThread().isInterrupted()) {
                    File dir = new File(directory);
                    File[] javaFiles = dir.listFiles((d, name) -> name.endsWith(".Java"));

                    if (javaFiles != null) {
                        for (File file : javaFiles) {
                            long currentModified = file.lastModified();
                            if (currentModified > lastModified) {
                                System.out.println("Detected change in " + file.getName() + ", recompiling...");
                                try {
                                    DynamicCompiler.compileAndLoadClass(file.getAbsolutePath());
                                } catch (Exception e) {
                                    System.err.println("Recompilation failed: " + e.getMessage());
                                }
                                lastModified = currentModified;
                            }
                        }
                    }

                    Thread.sleep(2000); // Проверка каждые 2 секунды
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        watchThread.setDaemon(true);
        watchThread.start();
    }
}