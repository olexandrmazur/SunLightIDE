package org.example;

import javax.tools.*;
import java.awt.*;
import java.io.*;
import java.util.Collections;

public class CompileHandler {

    public boolean compileCode(TextArea editor, TextArea console, File projectDir) {
        try {
            String source = editor.getText();
            String className = Utility.getClassNameFromSource(source);
            if (className == null) {
                console.append("Не вдалося визначити ім'я класу!\n");
                return false;
            }

            // Зберегти .java файл
            File sourceFile = new File(projectDir, className + ".java");
            try (FileWriter writer = new FileWriter(sourceFile)) {
                writer.write(source);
            }

            // Отримати компілятор
            JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
            if (compiler == null) {
                console.append("Компiлятор не знайдено! Запустіть IDE на JDK, а не JRE.\n");
                return false;
            }

            StandardJavaFileManager fileManager = compiler.getStandardFileManager(null, null, null);
            fileManager.setLocation(StandardLocation.CLASS_OUTPUT, Collections.singletonList(projectDir));

            Iterable<? extends JavaFileObject> compilationUnits =
                    fileManager.getJavaFileObjectsFromFiles(Collections.singletonList(sourceFile));

            ByteArrayOutputStream errStream = new ByteArrayOutputStream();
            JavaCompiler.CompilationTask task = compiler.getTask(
                    new OutputStreamWriter(errStream),
                    fileManager,
                    null,
                    null,
                    null,
                    compilationUnits
            );

            boolean success = task.call();
            fileManager.close();

            if (success) {
                console.append("Компiляцiя успiшна!\n");
                return true;
            } else {
                console.append("Помилки компiляцiї:\n");
                console.append(errStream.toString() + "\n");
                return false;
            }

        } catch (IOException e) {
            console.append("Помилка: " + e.getMessage() + "\n");
            return false;
        }
    }
}
