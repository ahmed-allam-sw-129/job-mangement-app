package com.example.project_pl2.models;

import java.io.*;
import java.util.List;

abstract public class employee_model  {
    private static final String file = "C://java app//Project_PL2 (2)//src//main//resources//data//users.txt";
    private static final String temp = "C://java app//Project_PL2 (2)//src//main//resources//data//users.text";
    private static final String FILE_DELIMITER = ", ";
    public List<String> getAllEmployeesData() throws IOException {
        List<String> employees = new java.util.ArrayList<>();
        File originalFile = new File(file);
        if (!originalFile.exists()) {
            return employees;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(originalFile))) {
            String currentLine;
            while ((currentLine = reader.readLine()) != null) {
                if (!currentLine.trim().isEmpty()) {
                    employees.add(currentLine);
                }
            }
        }
        return employees;
    }
    public void saveemployee(String name , String password, String email , String username,String work){
        String data = String.format("%s%s%s%s%s%s%s%s%s",
                name, FILE_DELIMITER, password, FILE_DELIMITER, email, FILE_DELIMITER, username, FILE_DELIMITER, work);
        try (FileWriter writer = new FileWriter(file, true)) {
            writer.write(data + System.lineSeparator());
        }
        catch (IOException e) {
            System.out.println("error");
        }
    }
    public boolean deleteEmployeeData(String email, String password) throws IOException {
        File originalFile = new File(file);
        if (!originalFile.exists()) {
            return false;
        }
        File tempFile = new File(temp);
        boolean deleted = false;
        String searchPattern = FILE_DELIMITER + password + FILE_DELIMITER + email + FILE_DELIMITER;
        try (BufferedReader reader = new BufferedReader(new FileReader(originalFile));
             BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile, false))) {
            String currentLine;
            while ((currentLine = reader.readLine()) != null) {
                if (!currentLine.contains(searchPattern)) {
                    writer.write(currentLine + System.lineSeparator());
                } else {
                    deleted = true;
                }
            }
        }
        if (deleted) {
            if (!originalFile.delete()) {throw new IOException("Could not delete original file: " + originalFile.getName());}
            if (!tempFile.renameTo(originalFile)) {throw new IOException("Could not rename temp file to original file: " + tempFile.getName());}} else {tempFile.delete();}return deleted;
    }
    public boolean updateEmployeeData(String searchEmail, String searchPassword,
                                      String newName, String newEmail, String newUsername, String newPassword) throws IOException {
        File originalFile = new File(file);
        if (!originalFile.exists()) {
            return false;
        }
        File tempFile = new File(temp);
        boolean updated = false;
        String searchPattern = FILE_DELIMITER + searchPassword + FILE_DELIMITER + searchEmail + FILE_DELIMITER;
        try (BufferedReader reader = new BufferedReader(new FileReader(originalFile));
             BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile, false))) {
            String currentLine;
            while ((currentLine = reader.readLine()) != null) {
                if (currentLine.contains(searchPattern)) {
                    String[] parts = currentLine.split(FILE_DELIMITER);
                    String finalName = newName.isEmpty() ? parts[0] : newName;
                    String finalPassword = newPassword.isEmpty() ? parts[1] : newPassword;
                    String finalEmail = newEmail.isEmpty() ? parts[2] : newEmail;
                    String finalUsername = newUsername.isEmpty() ? parts[3] : newUsername;
                    String work = parts[4];
                    String newRecord = String.format("%s%s%s%s%s%s%s%s%s",
                            finalName, FILE_DELIMITER, finalPassword, FILE_DELIMITER, finalEmail, FILE_DELIMITER, finalUsername, FILE_DELIMITER, work);
                    writer.write(newRecord + System.lineSeparator());
                    updated = true;} else {
                    writer.write(currentLine + System.lineSeparator());}
            }
        }
        if (updated) {
            if (!originalFile.delete()) {
                throw new IOException("Could not delete original file: " + originalFile.getName());
            }
            if (!tempFile.renameTo(originalFile)) {
                throw new IOException("Could not rename temp file to original file: " + tempFile.getName());
            }
        } else {

            tempFile.delete();
        }
        return updated;
    }

}