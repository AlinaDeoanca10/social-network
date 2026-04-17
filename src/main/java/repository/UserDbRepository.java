package repository;

import domain.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDbRepository implements Repository<Long, User> {
    private final String url;
    private final String username;
    private final String password;
    private static final Logger logger = LoggerFactory.getLogger(UserDbRepository.class);

    public UserDbRepository(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }

    private User extractUser(ResultSet resultSet) throws SQLException {
        Long id = resultSet.getLong("id");
        String username = resultSet.getString("username");
        String email = resultSet.getString("email");
        String password = resultSet.getString("password");
        String type = resultSet.getString("type");

        return switch (type) {
            case "PERSON" -> new Person(
                    id, username, email, password,
                    resultSet.getString("nume"),
                    resultSet.getString("prenume"),
                    resultSet.getString("ocupatie"),
                    resultSet.getDouble("empatie")
            );
            case "DUCK" -> {
                TipRata tipRata = TipRata.valueOf(resultSet.getString("tip_rata"));
                yield new Duck(
                        id, username, email, password,
                        tipRata,
                        resultSet.getDouble("viteza"),
                        resultSet.getDouble("rezistenta")
                );
            }
            default -> throw new IllegalArgumentException("Tip utilizator necunoscut: " + type);
        };
    }

    @Override
    public void add(User entity) {
        String sql = "INSERT INTO users (id, username, email, password, type, nume, prenume, ocupatie, empatie, tip_rata, viteza, rezistenta) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, entity.getId());
            ps.setString(2, entity.getUsername());
            ps.setString(3, entity.getEmail());
            ps.setString(4, entity.getPassword());

            if (entity instanceof Person person) {
                ps.setString(5, "PERSON");
                ps.setString(6, person.getNume());
                ps.setString(7, person.getPrenume());
                ps.setString(8, person.getOcupatie());
                ps.setDouble(9, person.getNivelEmpatie());
                ps.setNull(10, Types.VARCHAR);
                ps.setNull(11, Types.DOUBLE);
                ps.setNull(12, Types.DOUBLE);

            } else if (entity instanceof Duck duck) {
                ps.setString(5, "DUCK");
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.DOUBLE);
                ps.setString(10, duck.getTip().name());
                ps.setDouble(11, duck.getViteza());
                ps.setDouble(12, duck.getRezistenta());

            } else {
                throw new IllegalArgumentException("Tip entitate User nesuportat.");
            }

            ps.executeUpdate();
            logger.info("User adaugat in DB: {}", entity.getUsername());

        } catch (SQLException e) {
            throw new RuntimeException("Eroare la adaugarea userului: " + e.getMessage());
        }
    }

    @Override
    public Optional<User> findById(Long id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, id);
            try (ResultSet resultSet = ps.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(extractUser(resultSet));
                }
            }
        } catch (SQLException e) {
            logger.error("Eroare la cautarea userului: {}", e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet resultSet = ps.executeQuery()) {

            while (resultSet.next()) {
                users.add(extractUser(resultSet));
            }

        } catch (SQLException e) {
            logger.error("Eroare la citirea userilor: {}", e.getMessage());
        }
        return users;
    }

    @Override
    public Page<User> findAll(Pageable pageable) {
        List<User> users = new ArrayList<>();
        int totalElements = 0;

        String countSql = "SELECT COUNT(*) AS total FROM users";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(countSql);
             ResultSet resultSet = ps.executeQuery()) {

            if (resultSet.next()) {
                totalElements = resultSet.getInt("total");
            }
        } catch (SQLException e) {
            logger.error("Eroare la numararea userilor pentru paginare: {}", e.getMessage());
        }

        String dataSql = "SELECT * FROM users LIMIT ? OFFSET ?";
        int offset = pageable.getOffset();

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(dataSql)) {

            ps.setInt(1, pageable.getPageSize());
            ps.setInt(2, offset);

            try (ResultSet resultSet = ps.executeQuery()) {
                while (resultSet.next()) {
                    users.add(extractUser(resultSet));
                }
            }
        } catch (SQLException e) {
            logger.error("Eroare la citirea paginata a userilor: {}", e.getMessage());
        }

        return new Page<>(users, totalElements, pageable.getPageSize());
    }

    public Page<Duck> getAllDucks(Pageable pageable) {
        List<Duck> ducks = new ArrayList<>();
        int totalElements = 0;

        // 1. Numara totalul de Ducks
        String countSql = "SELECT COUNT(*) AS total FROM users WHERE type = 'DUCK'";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(countSql);
             ResultSet resultSet = ps.executeQuery()) {

            if (resultSet.next()) {
                totalElements = resultSet.getInt("total");
            }
        } catch (SQLException e) {
            logger.error("Eroare la numararea ratelor: {}", e.getMessage());
        }

        String dataSql = "SELECT * FROM users WHERE type = 'DUCK' ORDER BY id LIMIT ? OFFSET ?";
        int offset = pageable.getOffset();

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(dataSql)) {

            ps.setInt(1, pageable.getPageSize());
            ps.setInt(2, offset);

            try (ResultSet resultSet = ps.executeQuery()) {
                while (resultSet.next()) {
                    User u = extractUser(resultSet);
                    if (u instanceof Duck d) {
                        ducks.add(d);
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("Eroare la citirea paginata a ratelor: {}", e.getMessage());
        }

        return new Page<>(ducks, totalElements, pageable.getPageSize());
    }

    @Override
    public void update(User entity) {
        String sql = "UPDATE users SET username = ?, email = ?, password = ?, type = ?, nume = ?, prenume = ?, ocupatie = ?, empatie = ?, tip_rata = ?, viteza = ?, rezistenta = ? WHERE id = ?";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, entity.getUsername());
            ps.setString(2, entity.getEmail());
            ps.setString(3, entity.getPassword());

            if (entity instanceof Person person) {
                ps.setString(4, "PERSON");
                ps.setString(5, person.getNume());
                ps.setString(6, person.getPrenume());
                ps.setString(7, person.getOcupatie());
                ps.setDouble(8, person.getNivelEmpatie());
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.DOUBLE);
                ps.setNull(11, Types.DOUBLE);

            } else if (entity instanceof Duck duck) {
                ps.setString(4, "DUCK");
                ps.setNull(5, Types.VARCHAR);
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.DOUBLE);
                ps.setString(9, duck.getTip().name());
                ps.setDouble(10, duck.getViteza());
                ps.setDouble(11, duck.getRezistenta());

            } else {
                throw new IllegalArgumentException("Tip entitate User nesuportat.");
            }

            ps.setLong(12, entity.getId());

            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new RuntimeException("Update esuat: userul nu a fost gasit.");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Eroare la actualizare: " + e.getMessage());
        }
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM users WHERE id = ?";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.executeUpdate();
            logger.info("User sters din DB: ID {}", id);

        } catch (SQLException e) {
            throw new RuntimeException("Eroare la stergere user: " + e.getMessage());
        }
    }
}