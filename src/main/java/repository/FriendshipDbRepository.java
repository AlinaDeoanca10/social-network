package repository;

import domain.Friendship;
import domain.User;
import domain.Page;
import domain.Pageable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FriendshipDbRepository implements Repository<Long, Friendship> {
    private final String url;
    private final String username;
    private final String password;
    private final Repository<Long, User> userRepo;
    private static final Logger logger = LoggerFactory.getLogger(FriendshipDbRepository.class);

    public FriendshipDbRepository(String url, String username, String password, Repository<Long, User> userRepo) {
        this.url = url;
        this.username = username;
        this.password = password;
        this.userRepo = userRepo;
    }

    private Friendship extractFriendship(ResultSet resultSet) throws SQLException {
        Long id = resultSet.getLong("id");
        Long idUser1 = resultSet.getLong("id_user1");
        Long idUser2 = resultSet.getLong("id_user2");

        Optional<User> u1 = userRepo.findById(idUser1);
        Optional<User> u2 = userRepo.findById(idUser2);

        if (u1.isEmpty() || u2.isEmpty()) {
            throw new SQLException("User inexistent pentru prietenia ID " + id);
        }

        return new Friendship(id, u1.get(), u2.get());
    }

    @Override
    public void add(Friendship entity) {
        String sql = "INSERT INTO friendships (id, id_user1, id_user2) VALUES (?, ?, ?)";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, entity.getId());
            ps.setLong(2, entity.getUser1().getId());
            ps.setLong(3, entity.getUser2().getId());

            ps.executeUpdate();
            logger.info("Friendship adaugat in DB: ID {}", entity.getId());

        } catch (SQLException e) {
            throw new RuntimeException("Eroare la adaugarea prieteniei: " + e.getMessage());
        }
    }

    @Override
    public Optional<Friendship> findById(Long id) {
        String sql = "SELECT * FROM friendships WHERE id = ?";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet resultSet = ps.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(extractFriendship(resultSet));
                }
            }

        } catch (SQLException e) {
            logger.error("Eroare la cautarea prieteniei: {}", e.getMessage());
        }

        return Optional.empty();
    }

    @Override
    public List<Friendship> findAll() {
        List<Friendship> friendships = new ArrayList<>();
        String sql = "SELECT * FROM friendships";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet resultSet = ps.executeQuery()) {

            while (resultSet.next()) {
                friendships.add(extractFriendship(resultSet));
            }

        } catch (SQLException e) {
            logger.error("Eroare la citirea prieteniilor: {}", e.getMessage());
        }

        return friendships;
    }

    @Override
    public Page<Friendship> findAll(Pageable pageable) {
        throw new UnsupportedOperationException("Paginarea nu este implementată pentru FriendshipDbRepository.");
    }

    @Override
    public void update(Friendship entity) {
        String sql = "UPDATE friendships SET id_user1 = ?, id_user2 = ? WHERE id = ?";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, entity.getUser1().getId());
            ps.setLong(2, entity.getUser2().getId());
            ps.setLong(3, entity.getId());

            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new RuntimeException("Update esuat: prietenia nu a fost gasita.");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Eroare la actualizarea prieteniei: " + e.getMessage());
        }
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM friendships WHERE id = ?";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.executeUpdate();
            logger.info("Friendship sters din DB: ID {}", id);

        } catch (SQLException e) {
            throw new RuntimeException("Eroare la stergerea prieteniei: " + e.getMessage());
        }
    }
}