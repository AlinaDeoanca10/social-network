package domain;

/**
 * Reprezinta un mesaj de tip raspuns (Reply) la un mesaj existent
 * Extinde clasa Message (moștenire)
 */
public class ReplyMessage extends Message {

    private Message replyTo;

    public ReplyMessage(Long id,
                        User sender,
                        User receiver,
                        String content,
                        Message replyTo) {

        super(id, sender, receiver, content);
        this.replyTo = replyTo;
    }

    public Message getReplyTo() {
        return replyTo;
    }

    @Override
    public String toString() {
        return "REPLY to [" + replyTo.getId() + "] " + super.toString();
    }
}
