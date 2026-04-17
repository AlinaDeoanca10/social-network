package domain;

import java.time.LocalDateTime;

public class FriendRequest {
    private Long id;
    private User fromUser;
    private User toUser;
    private RequestStatus status;
    private LocalDateTime date;

    public FriendRequest(Long id, User fromUser, User toUser, RequestStatus status, LocalDateTime date) {
        this.id = id;
        this.fromUser = fromUser;
        this.toUser = toUser;
        this.status = status;
        this.date = date;

    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getFromUser() {
        return fromUser;
    }

    public User getToUser() {
        return toUser;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public LocalDateTime getDate() {
        return date;
    }

    @Override
    public String toString() {
        return "Request from " + fromUser.getUsername() + " [" + status + "]";
    }
}