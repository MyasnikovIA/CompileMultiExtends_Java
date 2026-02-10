package ru.miacomsoft.extend;

import java.io.File;
import java.io.IOException;
import java.net.JarURLConnection;
import java.net.URL;
import java.net.URLDecoder;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class ClassScanner {

    public Set<Class<?>> scanPackage(String packageName) {
        Set<Class<?>> classes = new HashSet<>();
        String path = packageName.replace('.', '/');

        try {
            ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
            Enumeration<URL> resources = classLoader.getResources(path);

            while (resources.hasMoreElements()) {
                URL resource = resources.nextElement();
                String protocol = resource.getProtocol();

                if ("file".equals(protocol)) {
                    // Работа с файловой системой (IDE, разработка)
                    File directory = new File(URLDecoder.decode(resource.getFile(), "UTF-8"));
                    if (directory.exists()) {
                        classes.addAll(findClassesInDirectory(directory, packageName));
                    }
                } else if ("jar".equals(protocol)) {
                    // Работа с JAR-файлами
                    classes.addAll(findClassesInJar(resource, packageName));
                }
            }
        } catch (Exception e) {
            System.err.println("Error scanning package " + packageName + ": " + e.getMessage());
            e.printStackTrace();
        }

        return classes;
    }

    private Set<Class<?>> findClassesInDirectory(File directory, String packageName) {
        Set<Class<?>> classes = new HashSet<>();

        if (!directory.exists()) {
            return classes;
        }

        File[] files = directory.listFiles();
        if (files == null) {
            return classes;
        }

        for (File file : files) {
            if (file.isDirectory()) {
                classes.addAll(findClassesInDirectory(file, packageName + "." + file.getName()));
            } else if (file.getName().endsWith(".class")) {
                String className = packageName + '.' +
                        file.getName().substring(0, file.getName().length() - 6);

                try {
                    Class<?> clazz = Class.forName(className);
                    classes.add(clazz);
                } catch (ClassNotFoundException e) {
                    System.err.println("Class not found: " + className);
                } catch (NoClassDefFoundError e) {
                    System.err.println("No class def found for: " + className);
                }
            }
        }

        return classes;
    }

    private Set<Class<?>> findClassesInJar(URL jarUrl, String packageName) throws IOException {
        Set<Class<?>> classes = new HashSet<>();
        String packagePath = packageName.replace('.', '/');

        JarURLConnection jarConnection = (JarURLConnection) jarUrl.openConnection();
        JarFile jarFile = jarConnection.getJarFile();

        Enumeration<JarEntry> entries = jarFile.entries();
        while (entries.hasMoreElements()) {
            JarEntry entry = entries.nextElement();
            String entryName = entry.getName();

            // Проверяем, что это файл .class в нужном пакете
            if (entryName.endsWith(".class") &&
                    entryName.startsWith(packagePath) &&
                    !entryName.contains("$")) { // Исключаем внутренние классы

                String className = entryName
                        .replace('/', '.')
                        .substring(0, entryName.length() - 6);
                try {
                    Class<?> clazz = Class.forName(className);
                    classes.add(clazz);
                } catch (ClassNotFoundException e) {
                    System.err.println("Class not found in JAR: " + className);
                } catch (NoClassDefFoundError e) {
                    System.err.println("No class def found for in JAR: " + className);
                }
            }
        }

        jarFile.close();
        return classes;
    }
}