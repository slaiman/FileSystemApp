package org.example;

import java.util.HashMap;
import java.util.Map;

public class FileSystemApp {
    private static class FileNode {
        boolean isFile;
        String content;
        Map<String, FileNode> children;

        FileNode(boolean isFile) {
            this.isFile = isFile;
            if (isFile) {
                this.content = "";
            } else {
                this.children = new HashMap<>();
            }
        }
    }

    private final FileNode root = new FileNode(false);

    private String[] parsePath(String path) {
        if (path == null || path.equals("/")) return new String[0];
        if (path.startsWith("/")) path = path.substring(1);
        return path.split("/");
    }

    public void ls(String path) {
        String[] parts = parsePath(path);
        FileNode current = root;
        for (String part : parts) {
            if (current.isFile || !current.children.containsKey(part)) {
                System.out.println("Path not found: " + path);
                return;
            }
            current = current.children.get(part);
        }
        if (current.isFile) {
            System.out.println("File: " + parts[parts.length - 1]);
        } else {
            System.out.println("Contents of '" + path + "': " + current.children.keySet());
        }
    }

    public void mkdir(String path) {
        String[] parts = parsePath(path);
        FileNode current = root;
        for (String part : parts) {
            if (current.isFile) return;
            current.children.putIfAbsent(part, new FileNode(false));
            current = current.children.get(part);
        }
        System.out.println("Created directory: " + path);
    }

    public void addContentToFile(String filePath, String content) {
        String[] parts = parsePath(filePath);
        FileNode current = root;
        for (int i = 0; i < parts.length - 1; i++) {
            current = current.children.get(parts[i]);
        }
        String fileName = parts[parts.length - 1];
        if (!current.children.containsKey(fileName)) {
            current.children.put(fileName, new FileNode(true));
        }
        current.children.get(fileName).content += content;
        System.out.println("Appended to: " + filePath);
    }

    public void readContentFromFile(String filePath) {
        String[] parts = parsePath(filePath);
        FileNode current = root;
        for (String part : parts) {
            current = current.children.get(part);
        }
        System.out.println("Content [" + filePath + "]: " + current.content);
    }

    public static void main(String[] args) {
        System.out.println("=== Project 1: In-Memory File System ===");
        FileSystemApp fs = new FileSystemApp();
        fs.mkdir("/home");
        fs.mkdir("/home/user");
        fs.addContentToFile("/home/user/notes.txt", "Hello World! Isolated Project Simulation.");
        fs.readContentFromFile("/home/user/notes.txt");
    }
}