package ru.miacomsoft.extend.javastrexecut;

import javax.tools.SimpleJavaFileObject;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.net.URI;

public class MemoryByteCode extends SimpleJavaFileObject {
    private ByteArrayOutputStream oStream;
    private final String className;

    public MemoryByteCode(String name) {
        super(URI.create("byte:///" + name.replace('.', '/') + Kind.CLASS.extension), Kind.CLASS);
        this.className = name;
    }

    @Override
    public OutputStream openOutputStream() {
        oStream = new ByteArrayOutputStream();
        return oStream;
    }

    public byte[] getBytes() {
        return oStream != null ? oStream.toByteArray() : new byte[0];
    }

    public String getClassName() {
        return className;
    }
}