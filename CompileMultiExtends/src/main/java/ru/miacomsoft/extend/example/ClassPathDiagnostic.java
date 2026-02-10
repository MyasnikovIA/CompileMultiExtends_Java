package ru.miacomsoft.extend.example;

import ru.miacomsoft.extend.ExtendedObject;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;

public class ClassPathDiagnostic {
    public static void printClassPath() {
        System.out.println("=== ClassPath Diagnostic ===");

        // System classpath
        System.out.println("System classpath:");
        String[] classpathEntries = System.getProperty("java.class.path").split(File.pathSeparator);
        for (String entry : classpathEntries) {
            System.out.println("  - " + entry);
        }

        // Context classloader URLs
        System.out.println("\nContext ClassLoader URLs:");
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        if (cl instanceof URLClassLoader) {
            URLClassLoader urlCl = (URLClassLoader) cl;
            for (URL url : urlCl.getURLs()) {
                System.out.println("  - " + url.getFile());
            }
        }

        // ExtendedObject location
        System.out.println("\nExtendedObject location:");
        try {
            URL location = ExtendedObject.class.getProtectionDomain()
                    .getCodeSource().getLocation();
            System.out.println("  - " + location.getFile());
        } catch (Exception e) {
            System.out.println("  - Could not determine: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        printClassPath();
    }
}