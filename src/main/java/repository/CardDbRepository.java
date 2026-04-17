package repository;

import domain.Card;
import domain.Duck;
import domain.TipRata;
import domain.User;
import domain.Page;
import domain.Pageable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CardDbRepository implements Repository<Long, Card> {
    private final String url;
    private final String username;
    private final String password;
    private final Repository<Long, User> userRepo;
    private static final Logger logger = LoggerFactory.getLogger(CardDbRepository.class);

    public CardDbRepository(String url, String username, String password, Repository<Long, User> userRepo) {
        this.url = url;
        this.username = username;
        this.password = password;
        this.userRepo = userRepo;
    }

    private Card extractCard(ResultSet resultSet) throws SQLException {
        Long id = resultSet.getLong("id");
        String numeCard = resultSet.getString("nume_card");
        TipRata tip = TipRata.valueOf(resultSet.getString("tip_card"));

        Card card = new Card(id, numeCard, tip);

        String sql = "SELECT id_duck FROM card_members WHERE id_card = ?";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Long duckId = rs.getLong("id_duck");
                    Optional<User> u = userRepo.findById(duckId);

                    if (u.isPresent() && u.get() instanceof Duck d) {
                        card.adaugaRata(d);
                    } else {
                        logger.warn("Membru corupt in Card {}: Duck ID {} invalid", id, duckId);
                    }
                }
            }

        } catch (SQLException e) {
            logger.error("Eroare la citirea membrilor Cardului: {}", e.getMessage());
        }

        return card;
    }

    @Override
    public void add(Card entity) {
        String sql = "INSERT INTO cards (id, nume_card, tip_card) VALUES (?, ?, ?)";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, entity.getId());
            ps.setString(2, entity.getNumeCard());
            ps.setString(3, entity.getTip().name());
            ps.executeUpdate();

            logger.info("Card adaugat in DB: {}", entity.getNumeCard());

        } catch (SQLException e) {
            throw new RuntimeException("Eroare la adaugarea Cardului: " + e.getMessage());
        }
    }

    @Override
    public Optional<Card> findById(Long id) {
        String sql = "SELECT * FROM cards WHERE id = ?";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(extractCard(rs));
                }
            }

        } catch (SQLException e) {
            logger.error("Eroare la cautarea Cardului: {}", e.getMessage());
        }

        return Optional.empty();
    }

    @Override
    public List<Card> findAll() {
        List<Card> cards = new ArrayList<>();
        String sql = "SELECT * FROM cards";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                cards.add(extractCard(rs));
            }

        } catch (SQLException e) {
            logger.error("Eroare la citirea Cardurilor: {}", e.getMessage());
        }

        return cards;
    }

    // Implementarea metodei de paginare
    @Override
    public Page<Card> findAll(Pageable pageable) {
        throw new UnsupportedOperationException("Paginarea nu este implementată pentru CardDbRepository.");
    }

    @Override
    public void update(Card entity) {
        String sqlUpdate = "UPDATE cards SET nume_card = ?, tip_card = ? WHERE id = ?";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sqlUpdate)) {

            ps.setString(1, entity.getNumeCard());
            ps.setString(2, entity.getTip().name());
            ps.setLong(3, entity.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Eroare la actualizarea Cardului: " + e.getMessage());
        }

        String sqlDeleteMembers = "DELETE FROM card_members WHERE id_card = ?";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sqlDeleteMembers)) {

            ps.setLong(1, entity.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            logger.error("Eroare la stergerea membrilor vechi: {}", e.getMessage());
        }

        String sqlInsertMembers = "INSERT INTO card_members (id_card, id_duck) VALUES (?, ?)";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sqlInsertMembers)) {

            for (Duck d : entity.getMembri()) {
                ps.setLong(1, entity.getId());
                ps.setLong(2, d.getId());
                ps.addBatch();
            }
            ps.executeBatch();

        } catch (SQLException e) {
            logger.error("Eroare la adaugarea membrilor noi: {}", e.getMessage());
        }
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM cards WHERE id = ?";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.executeUpdate();
            logger.info("Card sters din DB: ID {}", id);

        } catch (SQLException e) {
            throw new RuntimeException("Eroare la stergerea Cardului: " + e.getMessage());
        }
    }
}