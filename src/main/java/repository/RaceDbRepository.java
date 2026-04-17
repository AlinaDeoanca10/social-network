package repository;

import domain.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class RaceDbRepository implements Repository<Long, Race> {
    private final String url, username, password;
    private final Repository<Long, User> userRepo;

    public RaceDbRepository(String url, String username, String password, Repository<Long, User> userRepo) {
        this.url = url; this.username = username; this.password = password; this.userRepo = userRepo;
    }

    @Override
    public List<Race> findAll() {
        List<Race> races = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(url, username, password);
             PreparedStatement st = conn.prepareStatement("SELECT * FROM races");
             ResultSet rs = st.executeQuery()) {
            while (rs.next()) { races.add(extractRace(rs, conn)); }
        } catch (SQLException e) { e.printStackTrace(); }
        return races;
    }

    private Race extractRace(ResultSet rs, Connection conn) throws SQLException {
        String typeStr = rs.getString("type");
        TipRata type = (typeStr != null) ? TipRata.valueOf(typeStr) : TipRata.SWIMMING;

        Race race = new Race(
                rs.getLong("id"),
                rs.getString("name"),
                RaceStatus.valueOf(rs.getString("status")),
                rs.getTimestamp("date_created").toLocalDateTime(),
                type
        );
        loadParticipants(race, conn);
        return race;
    }

    private void loadParticipants(Race race, Connection conn) throws SQLException {
        String sql = "SELECT user_id FROM race_participants WHERE race_id = ?";
        try (PreparedStatement st = conn.prepareStatement(sql)) {
            st.setLong(1, race.getId());
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    userRepo.findById(rs.getLong("user_id")).ifPresent(race::addParticipant);
                }
            }
        }
    }

    @Override
    public void add(Race race) {
        String sql = "INSERT INTO races (id, name, status, date_created, type) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(url, username, password);
             PreparedStatement st = conn.prepareStatement(sql)) {
            st.setLong(1, race.getId());
            st.setString(2, race.getName());
            st.setString(3, race.getStatus().toString());
            st.setTimestamp(4, Timestamp.valueOf(race.getDateCreated()));
            st.setString(5, race.getType().toString());
            st.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void save(Race race) { add(race); }

    public void updateStatus(Long id, RaceStatus status) {
        String sql = "UPDATE races SET status = ? WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(url, username, password);
             PreparedStatement st = conn.prepareStatement(sql)) {
            st.setString(1, status.toString());
            st.setLong(2, id);
            st.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void addParticipantToRace(Long raceId, Long userId) {
        String sql = "INSERT INTO race_participants (race_id, user_id) VALUES (?, ?)";
        try (Connection conn = DriverManager.getConnection(url, username, password);
             PreparedStatement st = conn.prepareStatement(sql)) {
            st.setLong(1, raceId);
            st.setLong(2, userId);
            st.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void removeParticipant(Long raceId, Long userId) {
        String sql = "DELETE FROM race_participants WHERE race_id = ? AND user_id = ?";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, raceId);
            ps.setLong(2, userId);

            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Nu s-a putut șterge participantul din DB: " + e.getMessage());
        }
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM races WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(url, username, password);
             PreparedStatement st = conn.prepareStatement(sql)) {
            st.setLong(1, id);
            st.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override public Optional<Race> findById(Long id) { return findAll().stream().filter(r -> r.getId().equals(id)).findFirst(); }
    @Override public void update(Race entity) { /* implementare update */ }
    @Override public Page<Race> findAll(Pageable pageable) { return null; }
}