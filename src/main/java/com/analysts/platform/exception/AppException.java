package com.analysts.platform.exception;

public class AppException extends RuntimeException {

    private final int status;

    public AppException(int status, String message) {
        super(message);
        this.status = status;
    }

    /**
     * Возвращает HTTP-статус ответа.
     *
     * @return числовой HTTP-код статуса
     */
    public int getStatus() {
        return status;
    }

    /**
     * Создаёт исключение с кодом 404 Not Found.
     *
     * @param message сообщение об ошибке для клиента
     * @return экземпляр {@link AppException} со статусом 404
     */
    public static AppException notFound(String message) {
        return new AppException(404, message);
    }

    /**
     * Создаёт исключение с кодом 400 Bad Request.
     *
     * @param message сообщение об ошибке для клиента
     * @return экземпляр {@link AppException} со статусом 400
     */
    public static AppException badRequest(String message) {
        return new AppException(400, message);
    }

    /**
     * Создаёт исключение с кодом 401 Unauthorized.
     *
     * @param message сообщение об ошибке для клиента
     * @return экземпляр {@link AppException} со статусом 401
     */
    public static AppException unauthorized(String message) {
        return new AppException(401, message);
    }

    /**
     * Создаёт исключение с кодом 409 Conflict.
     *
     * @param message сообщение об ошибке для клиента
     * @return экземпляр {@link AppException} со статусом 409
     */
    public static AppException conflict(String message) {
        return new AppException(409, message);
    }
}
