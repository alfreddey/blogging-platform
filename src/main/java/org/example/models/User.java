package org.example.models;

public abstract class User {
    private String id;
    private String name;
    private String email;
    private String password;
    private String bio;

    public User(String name, String email, String password, String bio) {
        this.email = email;
        this.password = password;
        this.bio = bio;
        this.name = name;
    }

    public User() {}

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getName() {
        return name;
    }

    public String getBio() {
        return bio;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }
}
