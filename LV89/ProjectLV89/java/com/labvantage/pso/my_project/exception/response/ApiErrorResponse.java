package com.labvantage.pso.my_project.exception.response;

public class ApiErrorResponse {

    private boolean success;
    private String message;
    private String error;
    private int status;

    public ApiErrorResponse(boolean success, String message, String error, int status) {
        this.success = success;
        this.message = message;
        this.error = error;
        this.status = status;
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public String getError() { return error; }
    public int getStatus() { return status; }
}