package com.example.githubinspectorbackend.backend.github;

public class GithubApiException extends RuntimeException {

    private final int statusCode;
    private final String responseBody;

    public GithubApiException(int statusCode, String message, String responseBody) {
        super(message);
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getResponseBody() {
        return responseBody;
    }
}
