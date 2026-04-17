package repository;

import domain.FriendRequest;
import domain.RequestStatus;
import domain.User;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FriendRequestDbRepository implements Repository<Long, FriendRequest> {
    private final String url;
    private final String username;
    private final String password;
    private final Repository<Long, User> userRepo;

    public FriendRequestDbRepository(String url, String username, String password, Repository<Long, User> userRepo) {
        this.url = url;
        this.username = username;
        this.password = password;
        this.userRepo = userRepo;
    }

    @Override
    public void add(FriendRequest request) {
        String sql = "INSERT INTO friend_requests (id, from_user_id, to_user_id, status, date_sent) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, request.getId());
            ps.setLong(2, request.getFromUser().getId());
            ps.setLong(3, request.getToUser().getId());
            ps.setString(4, request.getStatus().name());
            ps.setTimestamp(5, Timestamp.valueOf(request.getDate()));

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void update(FriendRequest request) {
        String sql = "UPDATE friend_requests SET status = ? WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, request.getStatus().name());
            ps.setLong(2, request.getId());

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<FriendRequest> findAll() {
        List<FriendRequest> requests = new ArrayList<>();
        String sql = "SELECT * FROM friend_requests";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Long id = rs.getLong("id");
                Long fromId = rs.getLong("from_user_id");
                Long toId = rs.getLong("to_user_id");

                // Convertim String din DB in Enum
                RequestStatus status = RequestStatus.valueOf(rs.getString("status"));
                LocalDateTime date = rs.getTimestamp("date_sent").toLocalDateTime();

                // Incarcam userii completi folosind userRepo
                Optional<User> fromUser = userRepo.findById(fromId);
                Optional<User> toUser = userRepo.findById(toId);

                if (fromUser.isPresent() && toUser.isPresent()) {
                    FriendRequest req = new FriendRequest(id, fromUser.get(), toUser.get(), status, date);
                    requests.add(req);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return requests;
    }

    @Override
    public Optional<FriendRequest> findById(Long id) {

        return Optional.empty();
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM friend_requests WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public domain.Page<FriendRequest> findAll(domain.Pageable pageable) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}