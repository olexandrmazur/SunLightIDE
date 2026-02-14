package org.example;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Utility {
    static File workspace = new File("workspace");
    static String getClassNameFromSource(String source) {
        Pattern pattern = Pattern.compile("class\\s+(\\w+)");
        Matcher matcher = pattern.matcher(source);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    static void refreshFileList(File currentDir, List fileList) {
        fileList.removeAll();

        if (!currentDir.equals(workspace)) {
            fileList.add("..");
        }

        File[] files = currentDir.listFiles();
        if (files != null) {
            for (File f : files) {
                if (f.isDirectory()) {
                    fileList.add("[DIR] " + f.getName());
                } else if (f.getName().endsWith(".java")) {
                    fileList.add(f.getName());
                }
            }
        }
    }
    static String getPackageNameFromSource(String source) {
        Pattern pattern = Pattern.compile("package\\s+([\\w\\.]+)\\s*;");
        Matcher matcher = pattern.matcher(source);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }
    public static void showDialog(Frame parent, File currentDir, List fileList, boolean isFolder) {
        Dialog dialog = new Dialog(parent, isFolder ? "Create New Folder" : "Create New Class", true);
        dialog.setLayout(new BorderLayout(10, 10));

        Panel centerPanel = new Panel(new GridLayout(1, 2, 5, 5));
        centerPanel.add(new Label(isFolder ? "Folder name:" : "Class name:"));
        TextField nameField = new TextField(20);
        centerPanel.add(nameField);

        dialog.add(centerPanel, BorderLayout.CENTER);

        Panel bottomPanel = new Panel();
        Button createButton = new Button("Create");
        Button cancelButton = new Button("Cancel");
        bottomPanel.add(createButton);
        bottomPanel.add(cancelButton);

        dialog.add(bottomPanel, BorderLayout.SOUTH);

        createButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                showMessage(parent, "Name cannot be empty!");
                return;
            }
            File newFile = new File(currentDir, name);
            try {
                boolean success;
                if (isFolder) {
                    success = newFile.mkdir();
                } else {
                    if (!name.endsWith(".java")) {
                        name += ".java";
                        newFile = new File(currentDir, name);
                    }
                    success = newFile.createNewFile();
                }
                if (success) {
                    showMessage(parent, (isFolder ? "Folder" : "File") + " created successfully.");
                    // Оновити список файлів
                    Utility.refreshFileList(currentDir, fileList);
                    dialog.dispose();
                } else {
                    showMessage(parent, "Failed to create " + (isFolder ? "folder." : "file."));
                }
            } catch (IOException ex) {
                showMessage(parent, "Error: " + ex.getMessage());
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    private static void showMessage(Frame parent, String message) {
        Dialog msgDialog = new Dialog(parent, "Info", true);
        msgDialog.setLayout(new FlowLayout());
        msgDialog.add(new Label(message));
        Button okButton = new Button("OK");
        okButton.addActionListener(e -> msgDialog.dispose());
        msgDialog.add(okButton);
        msgDialog.pack();
        msgDialog.setLocationRelativeTo(parent);
        msgDialog.setVisible(true);
    }

}
