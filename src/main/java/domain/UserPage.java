package domain;

import java.util.List;

public class UserPage {
    private User user;
    private List<User> friends;
    private List<Message> messages;
    private List<Event> events;
    private List<FriendRequest> requests;

    public UserPage(User user, List<User> friends, List<Message> messages, List<Event> events, List<FriendRequest> requests) {
        this.user = user;
        this.friends = friends;
        this.messages = messages;
        this.events = events;
        this.requests = requests;
    }

    public User getUser() { return user; }
    public List<User> getFriends() { return friends; }
    public List<Message> getMessages() { return messages; }
    public List<Event> getEvents() { return events; }
    public List<FriendRequest> getRequests() { return requests; }

}