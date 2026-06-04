package src.splitwise.entities;

import java.util.UUID;

public class User {
    private final String id;
    private final String name;
    private final String email;

    // Constructor 1: For creating NEW users (Auto-generates a UUID)
    public User(String name, String email) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.email = email;
    }

    // Constructor 2: For loading EXISTING users from the Database
    public User(String id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
}
