package org.example;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

public class SimpleJavaIDEWithFileManager extends Frame {
    File workspace = new File("workspace");
    File currentDir = workspace;
    TextArea editor = new TextArea();
    TextArea console = new TextArea();
    Button compileButton = new Button("Compile");
    Button runButton = new Button("Run");

    List fileList = new List();
    Button openButton = new Button("Open");
    Button saveButton = new Button("Save");

    Button newProjectButton = new Button("New Project");
    Button newFileButton = new Button("New Class");
    Button newFolderButton = new Button("New Folder");


    public SimpleJavaIDEWithFileManager() {
        super("My Java IDE with File Manager");

        String activeProject = "MyProject";


        if (!workspace.exists()) workspace.mkdirs();



        File projectDir = new File(workspace, activeProject);
        if (!projectDir.exists()) projectDir.mkdirs();

        setLayout(new BorderLayout());

        Panel leftPanel = new Panel(new BorderLayout());
        leftPanel.add(fileList, BorderLayout.CENTER);

        Panel fileButtons = new Panel();
        fileButtons.setLayout(new GridLayout(0, 1, 5, 5));
        fileButtons.add(openButton);
        fileButtons.add(saveButton);
        fileButtons.add(newFileButton);
        fileButtons.add(newFolderButton);

        leftPanel.add(fileButtons, BorderLayout.SOUTH);
        leftPanel.setPreferredSize(new Dimension(200, 600));

        add(leftPanel, BorderLayout.WEST);

        add(editor, BorderLayout.CENTER);

        console.setEditable(false);
        console.setBackground(Color.BLACK);
        console.setForeground(Color.GREEN);
        add(console, BorderLayout.SOUTH);
        console.setPreferredSize(new Dimension(800, 150));

        Panel buttons = new Panel();
        buttons.add(newProjectButton);
        buttons.add(compileButton);
        buttons.add(runButton);
        add(buttons, BorderLayout.NORTH);

        Utility.refreshFileList(currentDir,fileList);

        openButton.addActionListener(e -> openSelectedFile());
        saveButton.addActionListener(e -> saveToFile());

        compileButton.addActionListener(e -> new CompileHandler().compileCode(editor,console,projectDir));
        runButton.addActionListener(e -> new RunHandler().runCode(editor,console,projectDir));

        setSize(1000, 600);
        setVisible(true);

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                dispose();
                System.exit(0);
            }
        });

        newProjectButton.addActionListener(e -> {
            String projectName = FileHandler.createNewProject(this, currentDir, fileList);
            if (projectName != null && !projectName.isEmpty()) {
                currentDir = new File(workspace, projectName);
                Utility.refreshFileList(currentDir,fileList);
                console.append("Створено та активовано проект: " + projectName + "\n");
            }
        });
        newFolderButton.addActionListener(e -> {
            Dialog dialog = new Dialog(this, "New Folder", true);
            dialog.setLayout(new FlowLayout());

            TextField input = new TextField(20);
            Button create = new Button("Create");

            dialog.add(new Label("Folder name:"));
            dialog.add(input);
            dialog.add(create);

            create.addActionListener(ev -> {
                String name = input.getText().trim();
                if (!name.isEmpty()) {
                    File newDir = new File(currentDir, name);
                    if (newDir.mkdir()) {
                        console.append("Створено папку: " + name + "\n");
                        Utility.refreshFileList(currentDir,fileList);
                    } else {
                        console.append("Не вдалося створити папку: " + name + "\n");
                    }
                }
                dialog.setVisible(false);
            });

            dialog.setSize(250, 120);
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);
        });
        newFileButton.addActionListener(e -> {
            Dialog dialog = new Dialog(this, "New Java Class", true);
            dialog.setLayout(new FlowLayout());

            TextField input = new TextField(20);
            Button create = new Button("Create");

            dialog.add(new Label("Class name:"));
            dialog.add(input);
            dialog.add(create);

            create.addActionListener(ev -> {
                String name = input.getText().trim();
                if (!name.isEmpty() && name.matches("[A-Z][a-zA-Z0-9_]*")) {
                    File newFile = new File(currentDir, name + ".java");
                    if (!newFile.exists()) {
                        try (FileWriter writer = new FileWriter(newFile)) {
                            writer.write("public class " + name + " {\n\n    public static void main(String[] args) {\n        \n    }\n\n}");
                            console.append("Створено файл: " + name + ".java\n");
                            Utility.refreshFileList(currentDir,fileList);
                        } catch (IOException ex) {
                            console.append("Помилка при створенні файлу: " + ex.getMessage() + "\n");
                        }
                    } else {
                        console.append("Файл вже існує: " + name + ".java\n");
                    }
                } else {
                    console.append("Некоректне ім’я класу\n");
                }
                dialog.setVisible(false);
            });

            dialog.setSize(250, 120);
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);
        });


    }

    void openSelectedFile() {
        String selected = fileList.getSelectedItem();
        if (selected == null) return;

        if (selected.equals("..")) {
            currentDir = currentDir.getParentFile();
            if (currentDir == null) currentDir = workspace;
            Utility.refreshFileList(currentDir,fileList);
            console.append("Перейшли в папку: " + currentDir.getPath() + "\n");
            return;
        }

        if (selected.startsWith("[DIR] ")) {
            String dirName = selected.substring(6);
            File newDir = new File(currentDir, dirName);
            if (newDir.isDirectory()) {
                currentDir = newDir;
                Utility.refreshFileList(currentDir,fileList);
                console.append("Перейшли в папку: " + currentDir.getPath() + "\n");
            }
        } else {
            File file = new File(currentDir, selected);
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append("\n");
                }
                editor.setText(sb.toString());
                console.append("Відкрито файл: " + file.getPath() + "\n");
            } catch (IOException e) {
                console.append("Помилка при відкритті файлу: " + e.getMessage() + "\n");
            }
        }
    }


    void saveToFile() {
        String fileName = fileList.getSelectedItem();
        if (fileName == null) {
            console.append("Виберіть файл для збереження\n");
            return;
        }
        File file = new File(currentDir, fileName);
        try (FileWriter writer = new FileWriter(file)) {
            writer.write(editor.getText());
            console.append("Збережено файл: " + fileName + "\n");
            Utility.refreshFileList(currentDir,fileList);
        } catch (IOException e) {
            console.append("Помилка при збереженні файлу: " + e.getMessage() + "\n");
        }
    }
}