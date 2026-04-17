package domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Clasa abstracta care reprezinta un utilizator din rețea.
 * Poate fi de tip Person sau Duck.
 */
public abstract class User implements HasId<Long> {
    protected Long id;
    protected String username;
    protected String email;
    protected String password;
    protected List<String> eventHistory = new ArrayList<>();

    public User(Long id, String username, String email, String password) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
    }

    public void login() {
        System.out.println(username + " s-a autentificat.");
    }

    public void logout() {
        System.out.println(username + " s-a delogat.");
    }

    public void sendMessage(User receiver, String content) {
        receiver.receiveMessage(this, content);
    }

    public void receiveMessage(User sender, String content) {
        System.out.println(username + " a primit mesaj de la " + sender.getUsername() + ": " + content);
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return username;
    }

}