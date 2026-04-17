package domain;

import java.time.LocalDateTime;

/**
 * Reprezinta un mesaj trimis intre utilizatori
 */
public class Message {
    protected Long id;
    protected User sender;
    protected User receiver;
    protected String content;
    protected LocalDateTime timestamp;

    public Message(Long id, User sender, User receiver, String content) {
        this.id = id;
        this.sender = sender;
        this.receiver = receiver;
        this.content = content;
        this.timestamp = LocalDateTime.now();
    }


    public Message(Long id, User sender, User receiver, String content, LocalDateTime timestamp) {
        this.id = id;
        this.sender = sender;
        this.receiver = receiver;
        this.content = content;
        this.timestamp = timestamp;
    }

    public Long getId() {return id;}
    public User getSender() { return sender; }
    public User getReceiver() { return receiver; }
    public String getContent() { return content; }
    public LocalDateTime getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return "[" + timestamp + "] " + sender.getUsername() + " -> " + content;
    }

}