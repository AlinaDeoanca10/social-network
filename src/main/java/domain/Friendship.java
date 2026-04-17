package domain;

/**
 * Reprezinta o relație bidirecționala de prietenie intre doi utilizatori
 */
public class Friendship {
    private Long id;
    private User user1;
    private User user2;

    public Friendship(Long id, User user1, User user2) {
        this.id = id;
        this.user1 = user1;
        this.user2 = user2;
    }

    public Long getId() { return id; }
    public User getUser1() { return user1; }
    public User getUser2() { return user2; }

    @Override
    public String toString() {
        return "Friendship{" +
                "user1=" + user1.getUsername() +
                ", user2=" + user2.getUsername() +
                '}';
    }
}