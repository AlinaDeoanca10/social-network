package domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Race extends Entity<Long> {
    private String name;
    private RaceStatus status;
    private LocalDateTime dateCreated;
    private TipRata type; // FLYING, SWIMMING sau FLYING_AND_SWIMMING
    private List<User> participants = new ArrayList<>();

    public Race(Long id, String name, RaceStatus status, LocalDateTime date, TipRata type) {
        this.setId(id);
        this.name = name;
        this.status = status;
        this.dateCreated = date;
        this.type = type;
    }

    // Getters
    public String getName() { return name; }
    public RaceStatus getStatus() { return status; }

    public LocalDateTime getDateCreated() { return dateCreated; }

    public TipRata getType() { return type; }
    public List<User> getParticipants() { return participants; }

    // Setters
    public void setStatus(RaceStatus status) { this.status = status; }
    public void setName(String name) { this.name = name; }
    public void setType(TipRata type) { this.type = type; }

    public void addParticipant(User u) {
        if (u instanceof Duck && !participants.contains(u)) {
            participants.add(u);
        }
    }

    @Override
    public String toString() {
        return name + " [" + type + "] (" + status + ")";
    }
}