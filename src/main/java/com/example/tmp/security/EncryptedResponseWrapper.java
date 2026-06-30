package com.example.tmp.security;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintWriter;

public class EncryptedResponseWrapper extends HttpServletResponseWrapper {

    private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
    private final ServletOutputStream outputStream = new ServletOutputStream() {
        public void write(int b) { buffer.write(b); }
        public boolean isReady() { return true; }
        public void setWriteListener(WriteListener listener) {}
    };

    public EncryptedResponseWrapper(HttpServletResponse response) {
        super(response);
    }

    @Override
    public ServletOutputStream getOutputStream() {
        return outputStream;
    }

    @Override
    public PrintWriter getWriter() {
        return new PrintWriter(outputStream);
    }

    public byte[] getCapturedBody() {
        return buffer.toByteArray();
    }
}
