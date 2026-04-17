package util;

import exceptions.ValidationException;

public class StrategyValidator<T> {
    private Validator<T> strategy;

    public void setStrategy(Validator<T> strategy) {
        this.strategy = strategy;
    }

    public void validate(T entity) throws ValidationException {
        if (strategy == null)
            throw new ValidationException("Validation strategy not set.");
        strategy.validate(entity);
    }
}