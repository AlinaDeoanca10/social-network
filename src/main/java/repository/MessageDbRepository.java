package repository;

import domain.Message;
import domain.ReplyMessage;
import domain.User;
import domain.Page;
import domain.Pageable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MessageDbRepository implements Repository<Long, Message> {

    private final String url;
    private final String username;
    private final String password;
    private final Repository<Long, User> userRepo;

    private static final Logger logger =
            LoggerFactory.getLogger(MessageDbRepository.class);

    public MessageDbRepository(String url,
                               String username,
                               String password,
                               Repository<Long, User> userRepo) {
        this.url = url;
        this.username = username;
        this.password = password;
        this.userRepo = userRepo;
    }

    private Message extractMessage(ResultSet resultSet) throws SQLException {

        Long id = resultSet.getLong("id");
        Long senderId = resultSet.getLong("sender_id");
        Long receiverId = resultSet.getLong("receiver_id");
        String content = resultSet.getString("content");

        Timestamp ts = resultSet.getTimestamp("timestamp");
        LocalDateTime timestamp = ts.toLocalDateTime();

        Long replyToId = resultSet.getLong("reply_to");
        boolean isReply = !resultSet.wasNull();

        Optional<User> senderOpt = userRepo.findById(senderId);
        Optional<User> receiverOpt = userRepo.findById(receiverId);

        if (senderOpt.isEmpty() || receiverOpt.isEmpty()) {
            throw new SQLException("User inexistent pentru mesajul ID " + id);
        }

        if (isReply) {
            Message repliedMsg = findById(replyToId).orElse(null);

            return new ReplyMessage(
                    id,
                    senderOpt.get(),
                    receiverOpt.get(),
                    content,
                    repliedMsg
            );
        }

        return new Message(
                id,
                senderOpt.get(),
                receiverOpt.get(),
                content,
                timestamp
        );
    }

    @Override
    public void add(Message entity) {

        String sql = """
        INSERT INTO messages (id, sender_id, receiver_id, content, timestamp, reply_to)
        VALUES (?, ?, ?, ?, ?, ?)
        """;

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, entity.getId());
            ps.setLong(2, entity.getSender().getId());
            ps.setLong(3, entity.getReceiver().getId());
            ps.setString(4, entity.getContent());
            ps.setTimestamp(5, Timestamp.valueOf(entity.getTimestamp()));

            if (entity instanceof ReplyMessage r) {
                ps.setLong(6, r.getReplyTo().getId());
            } else {
                ps.setNull(6, Types.BIGINT);
            }

            ps.executeUpdate();
            logger.info("Mesaj adaugat in DB: ID {}", entity.getId());

        } catch (SQLException e) {
            throw new RuntimeException("Eroare la adaugarea mesajului: " + e.getMessage());
        }
    }

    @Override
    public Optional<Message> findById(Long id) {

        String sql = "SELECT * FROM messages WHERE id = ?";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet resultSet = ps.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(extractMessage(resultSet));
                }
            }

        } catch (SQLException e) {
            logger.error("Eroare la cautarea mesajului: {}", e.getMessage());
        }

        return Optional.empty();
    }

    //  FIND ALL
    @Override
    public List<Message> findAll() {

        List<Message> messages = new ArrayList<>();
        String sql = "SELECT * FROM messages ORDER BY timestamp ASC";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet resultSet = ps.executeQuery()) {

            while (resultSet.next()) {
                messages.add(extractMessage(resultSet));
            }

        } catch (SQLException e) {
            logger.error("Eroare la citirea mesajelor: {}", e.getMessage());
        }

        return messages;
    }

    @Override
    public Page<Message> findAll(Pageable pageable) {
        throw new UnsupportedOperationException(
                "Paginarea nu este implementată pentru MessageDbRepository."
        );
    }

    // UPDATE
    @Override
    public void update(Message entity) {

        String sql = """
        UPDATE messages 
        SET sender_id = ?, receiver_id = ?, content = ? 
        WHERE id = ?
        """;

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, entity.getSender().getId());
            ps.setLong(2, entity.getReceiver().getId());
            ps.setString(3, entity.getContent());
            ps.setLong(4, entity.getId());

            if (ps.executeUpdate() == 0) {
                throw new RuntimeException("Update esuat: mesajul nu a fost gasit.");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Eroare la actualizarea mesajului: " + e.getMessage());
        }
    }

    // DELETE
    @Override
    public void delete(Long id) {

        String sql = "DELETE FROM messages WHERE id = ?";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.executeUpdate();
            logger.info("Mesaj sters din DB: ID {}", id);

        } catch (SQLException e) {
            throw new RuntimeException("Eroare la stergerea mesajului: " + e.getMessage());
        }
    }
}
