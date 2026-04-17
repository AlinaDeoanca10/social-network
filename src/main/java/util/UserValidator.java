package util;

import domain.Duck;
import domain.Person;
import domain.User;
import exceptions.ValidationException;

public class UserValidator implements Validator<User> {

    @Override
    public void validate(User user) throws ValidationException {
        if (user.getUsername() == null || user.getUsername().isEmpty())
            throw new ValidationException("Username cannot be empty.");
        if (user.getEmail() == null || !user.getEmail().contains("@"))
            throw new ValidationException("Invalid email format.");
        if (user.getPassword() == null || user.getPassword().length() < 3)
            throw new ValidationException("Password too short.");

        if (user instanceof Person person) {
            if (person.getNivelEmpatie() < 0 || person.getNivelEmpatie() > 100) {
                throw new ValidationException("Empathy must be between 0 and 100.");
            }
        }
        else if (user instanceof Duck duck) {
            if (duck.getViteza() < 0 || duck.getViteza() > 100) {
                throw new ValidationException("Speed must be between 0 and 100.");
            }
            if (duck.getRezistenta() < 0 || duck.getRezistenta() > 100) {
                throw new ValidationException("Resistance must be between 0 and 100.");
            }
        }
    }
}