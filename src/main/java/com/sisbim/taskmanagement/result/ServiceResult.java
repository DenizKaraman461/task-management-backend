package com.sisbim.taskmanagement.result;

public class ServiceResult<T> {

    private final T data;
    private final String message;
    private final int statusCode;
    private final boolean success;

    private ServiceResult(
            T data,
            String message,
            int statusCode,
            boolean success
    ) {
        this.data = data;
        this.message = message;
        this.statusCode = statusCode;
        this.success = success;
    }

    public static <T> ServiceResult<T> success(
            T data,
            String message,
            int statusCode
    ) {
        return new ServiceResult<>(
                data,
                message,
                statusCode,
                true
        );
    }

    public static <T> ServiceResult<T> failure(
            String message,
            int statusCode
    ) {
        return new ServiceResult<>(
                null,
                message,
                statusCode,
                false
        );
    }

    public T getData() {
        return data;
    }

    public String getMessage() {
        return message;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public boolean isSuccess() {
        return success;
    }
}