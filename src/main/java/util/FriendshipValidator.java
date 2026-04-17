package util;

import domain.Friendship;
import exceptions.ValidationException;

public class FriendshipValidator implements Validator<Friendship> {
    @Override
    public void validate(Friendship friendship) throws ValidationException {
        if (friendship.getUser1().equals(friendship.getUser2()))
            throw new ValidationException("A user cannot be friend with himself.");
    }
}