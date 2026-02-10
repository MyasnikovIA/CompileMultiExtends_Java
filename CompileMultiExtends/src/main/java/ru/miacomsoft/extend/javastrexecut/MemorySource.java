package ru.miacomsoft.extend.javastrexecut;

import javax.tools.SimpleJavaFileObject;
import java.net.URI;

public class MemorySource extends SimpleJavaFileObject {
    private String src;

    public MemorySource(String name, String src) {
        // Правильный формат URI для пакетов
        super(URI.create("string:///" +
                (name.contains(".") ? name.replace('.', '/') : name) +
                Kind.SOURCE.extension), Kind.SOURCE);
        this.src = src;
    }

    @Override
    public CharSequence getCharContent(boolean ignoreEncodingErrors) {
        return src;
    }
}