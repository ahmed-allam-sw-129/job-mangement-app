package com.example.project_pl2.models;

import java.io.*;
import java.util.ArrayList;
import java.util.List;


public class UserDAO {


    private static final String DATA_FILE = "src/main/resources/data/users.txt";
    private List<User> userList;

    public UserDAO() {

        this.userList = loadUsersFromFile();
    }


    private List<User> loadUsersFromFile() {
        List<User> users = new ArrayList<>();
        File file = new File(DATA_FILE);

        if (!file.exists()) {
            System.err.println("User data file not found. Creating default user.");

            User defaultUser = new User(1, "admin", "admin@app.com", "password123", "ProjectManager");
            users.add(defaultUser);
            saveUsersToFile(users);
            return users;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 5) {
                    try {
                        int userId = Integer.parseInt(parts[0].trim());
                        String username = parts[1].trim();
                        String email = parts[2].trim();
                        String passwordHash = parts[3].trim();
                        String role = parts[4].trim();
                        users.add(new User(userId, username, email, passwordHash, role));
                    } catch (NumberFormatException e) {
                        System.err.println("Skipping malformed line: " + line);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading user data file: " + e.getMessage());
        }
        return users;
    }


    public void saveUsersToFile(List<User> users) {
        File file = new File(DATA_FILE);
        try (PrintWriter pw = new PrintWriter(new FileWriter(file, false))) {
            for (User user : users) {

                String line = String.format("%d,%s,%s,%s,%s",
                        user.getUserId(), user.getUsername(), user.getEmail(),
                        user.getPasswordHash(), user.getRole());
                pw.println(line);
            }
        } catch (IOException e) {
            System.err.println("Error writing user data file: " + e.getMessage());
        }
    }


    public User getUserByUsername(String username) {
        for (User user : userList) {
            if (user.getUsername().equalsIgnoreCase(username)) {
                return user;
            }
        }
        return null;
    }
}
