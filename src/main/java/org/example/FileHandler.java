package org.example;
import java.awt.*;
import java.io.*;
public class FileHandler {
    public static String createNewProject(Frame parent, File currentDir, List fileList) {
        Dialog dialog = new Dialog(parent, "New Project", true);
        dialog.setLayout(new FlowLayout());

        Label label = new Label("Project name:");
        TextField input = new TextField(20);
        Button okButton = new Button("Create");

        dialog.add(label);
        dialog.add(input);
        dialog.add(okButton);

        final String[] result = new String[1];

        okButton.addActionListener(e -> {
            String name = input.getText().trim();
            if (!name.isEmpty()) {
                File workspace = new File("workspace");
                if (!workspace.exists()) workspace.mkdirs();

                File newProjectDir = new File(workspace, name);
                if (newProjectDir.exists()) {
                    showMessage(parent, "Project already exists!");
                } else {
                    if (newProjectDir.mkdirs()) {
                        showMessage(parent, "Project '" + name + "' created.");
                        Utility.refreshFileList(currentDir,fileList);
                        result[0] = name;

                    } else {
                        showMessage(parent, "Failed to create project.");
                    }
                }
                dialog.setVisible(false);
            }
        });

        dialog.setSize(300, 120);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        return null;
    }

    private static void showMessage(Frame parent, String message) {
        Dialog d = new Dialog(parent, "Info", true);
        d.setLayout(new FlowLayout());
        d.add(new Label(message));
        Button b = new Button("OK");
        b.addActionListener(e -> d.setVisible(false));
        d.add(b);
        d.setSize(250, 100);
        d.setLocationRelativeTo(parent);
        d.setVisible(true);
    }
}
