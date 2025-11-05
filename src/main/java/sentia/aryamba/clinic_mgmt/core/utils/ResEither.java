package sentia.aryamba.clinic_mgmt.core.utils;

import java.util.function.Function;

public class ResEither<Error, Value> {
    private final Error error;
    private final Value value;
    private final boolean isError;

    private ResEither(Error error, Value value, boolean isError) {
        this.error = error;
        this.value = value;
        this.isError = isError;
    }

    public static <T, S> ResEither<T, S> error(T value) {
        return new ResEither<>(value, null, true);
    }

    public static <T, S> ResEither<T, S> value(S value) {
        return new ResEither<>(null, value, false);
    }

    public boolean isError() {
        return isError;
    }

    public boolean isValue() {
        return !isError;
    }

    public Error getError() {
        if (!isError) {
            throw new IllegalStateException("Not an error value");
        }
        return error;
    }

    public Value getValue() {
        if (isError) {
            throw new IllegalStateException("Not a value");
        }
        return value;
    }

    public <NewError> ResEither<NewError, Value> mapError(Function<? super Error, ? extends NewError> mapper) {
        if (isError) {
            return ResEither.error(mapper.apply(error));
        }
        return ResEither.value(value);
    }

    public Value getOrThrow() {
        if (isError) {
            throw new IllegalStateException("Error value present: " + error);
        }
        return value;
    }
}
