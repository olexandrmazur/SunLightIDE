package org.example;

import java.awt.*;
import java.io.*;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;

public class RunHandler {

    void runCode(TextArea editor, TextArea console, File projectDir) {
        try {
            String source = editor.getText();
            String className = Utility.getClassNameFromSource(source);
            String packageName = Utility.getPackageNameFromSource(source);

            if (className == null) {
                console.append("Не вдалося визначити ім'я класу!\n");
                return;
            }

            console.setText(""); // Очистити консоль

            // Спочатку компіляція
            boolean success = new CompileHandler().compileCode(editor, console, projectDir);
            if (!success) {
                console.append("Компіляція неуспішна. Запуск неможливий.\n");
                return;
            }

            redirectSystemStreams(console);

            // Створюємо class loader для каталогу projectDir
            URLClassLoader classLoader = URLClassLoader.newInstance(
                    new URL[]{projectDir.toURI().toURL()}
            );

            // Повне ім'я класу
            String fullClassName = (packageName == null || packageName.isEmpty())
                    ? className
                    : packageName + "." + className;

            // Завантажуємо клас
            Class<?> cls = Class.forName(fullClassName, true, classLoader);

            // Знаходимо метод main
            Method mainMethod = cls.getMethod("main", String[].class);
            String[] params = new String[]{}; // порожній масив
            mainMethod.invoke(null, (Object) params);

            console.append("\nЗапуск завершено.\n");

        } catch (Exception e) {
            console.append("\nПомилка при запуску:\n" + e + "\n");
            e.printStackTrace();
        }
    }

    private void redirectSystemStreams(TextArea console) {
        OutputStream out = new OutputStream() {
            @Override
            public void write(int b) {
                console.append(String.valueOf((char) b));
            }

            @Override
            public void write(byte[] b, int off, int len) {
                console.append(new String(b, off, len));
            }
        };

        System.setOut(new PrintStream(out, true));
        System.setErr(new PrintStream(out, true));
    }
}
