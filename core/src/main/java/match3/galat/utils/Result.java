package match3.galat.utils;
/**
 * Result – obal pre výsledok operácie (úspech/neúspech s hodnotou alebo chybou)
 */
public class Result<T> {
    private final boolean success;
    private final T value;
    private final String errorMessage;

    public Result(boolean success, T value, String errorMessage) {
        this.success = success;
        this.value = value;
        this.errorMessage = errorMessage;
    }

    public static <T> Result<T> success(T value){
        return new Result<>(true, value, null);
    }

    public static <T> Result<T> failure(String errorMessage){
        return new Result<>(false, null, errorMessage);
    }

    public boolean isSuccess() {
        return success;
    }
    public T getValue() {
        return value;
    }
    public String getErrorMessage() {
        return errorMessage;
    }
    public boolean isFailure() {
        return !success;
    }
}
