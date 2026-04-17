package service;

import domain.Message;
import domain.ReplyMessage;
import domain.User;
import repository.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class MessageService {

    private final Repository<Long, Message> messageRepo;
    private final Repository<Long, User> userRepo;

    public MessageService(Repository<Long, Message> messageRepo,
                          Repository<Long, User> userRepo) {
        this.messageRepo = messageRepo;
        this.userRepo = userRepo;
    }

    // SEND NORMAL MESSAGE
    public void sendMessage(Long newId, Long senderId, Long receiverId, String content) {
        Optional<User> senderOpt = userRepo.findById(senderId);
        Optional<User> receiverOpt = userRepo.findById(receiverId);

        if (senderOpt.isEmpty() || receiverOpt.isEmpty()) {
            throw new RuntimeException("Expeditorul sau destinatarul nu există.");
        }

        Message message = new Message(
                newId,
                senderOpt.get(),
                receiverOpt.get(),
                content
        );

        messageRepo.add(message);
    }

    // SEND REPLY MESSAGE
    public void sendReply(Long newId,
                          Long senderId,
                          Long receiverId,
                          String content,
                          Message replyTo) {

        Optional<User> senderOpt = userRepo.findById(senderId);
        Optional<User> receiverOpt = userRepo.findById(receiverId);

        if (senderOpt.isEmpty() || receiverOpt.isEmpty()) {
            throw new RuntimeException("Expeditorul sau destinatarul nu există.");
        }

        ReplyMessage reply = new ReplyMessage(
                newId,
                senderOpt.get(),
                receiverOpt.get(),
                content,
                replyTo
        );

        messageRepo.add(reply);
    }

    //GET ALL
    public List<Message> getAllMessages() {
        return messageRepo.findAll();
    }

    // CONVERSATION (CU STREAM + SORTARE + REPLY)
    public List<Message> getConversation(Long user1Id, Long user2Id) {
        return messageRepo.findAll().stream()
                .filter(m ->
                        (m.getSender().getId().equals(user1Id) &&
                                m.getReceiver().getId().equals(user2Id)) ||

                                (m.getSender().getId().equals(user2Id) &&
                                        m.getReceiver().getId().equals(user1Id))
                )
                .sorted((m1, m2) ->
                        m1.getTimestamp().compareTo(m2.getTimestamp())
                )
                .collect(Collectors.toList());
    }

    // GENERARE AUTOMATA ID
    public Long generateNextId() {
        return messageRepo.findAll().stream()
                .mapToLong(Message::getId)
                .max()
                .orElse(0L) + 1;
    }
    public List<Message> getUserMessages(Long userId) {
        // Facem stream DOAR pe lista de mesaje (care este Iterable)
        return StreamSupport.stream(messageRepo.findAll().spliterator(), false)
                .filter(m -> {
                    // m.getSender() și m.getReceiver() sunt obiecte simple, nu liste
                    Long sId = m.getSender().getId();
                    Long rId = m.getReceiver().getId(); // Aici dădea eroarea cu spliterator

                    return sId.equals(userId) || rId.equals(userId);
                })
                .collect(Collectors.toList());
    }
}