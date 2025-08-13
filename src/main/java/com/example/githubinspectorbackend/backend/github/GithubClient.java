package com.example.githubinspectorbackend.backend.github;

import com.example.githubinspectorbackend.backend.api.UserNotFoundException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class GithubClient {

    private final String baseUrl;
    private final String token;
    private final HttpClient http;
    private final ObjectMapper mapper;

    private static final Pattern LINK_REL_NEXT =
            Pattern.compile("<([^>]+)>;\\s*rel=\"next\"");

    public GithubClient(
            @Value("${github.base-url:https://api.github.com}") String baseUrl,
            @Value("${github.token:}") String token
    ) {
        this.baseUrl = stripTrailingSlash(baseUrl);
        this.token = token == null ? "" : token.trim();
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.mapper = new ObjectMapper();
    }

    public List<GhRepo> listUserRepos(String username) {
        String path = "/users/" + url(username) + "/repos?per_page=100";
        try {
            return fetchAllPages(path, new TypeReference<List<GhRepo>>() {}, true);
        } catch (GithubApiRawException e) {
            if (e.statusCode == 404) {
                throw new UserNotFoundException(username);
            }
            throw new GithubApiException(e.statusCode, e.message, e.body);
        }
    }

    public List<GhBranch> listRepoBranches(String owner, String repo) {
        String path = "/repos/" + url(owner) + "/" + url(repo) + "/branches?per_page=100";
        try {
            return fetchAllPages(path, new TypeReference<List<GhBranch>>() {}, false);
        } catch (GithubApiRawException e) {
            throw new GithubApiException(e.statusCode, e.message, e.body);
        }
    }

    private <T> List<T> fetchAllPages(String initialPath,
                                      TypeReference<List<T>> typeRef,
                                      boolean isUserCall) throws GithubApiRawException {
        List<T> all = new ArrayList<>();
        String nextUrl = baseUrl + initialPath;

        while (nextUrl != null) {
            HttpResponse<String> resp = sendGet(nextUrl);
            int code = resp.statusCode();

            if (code == 200) {
                List<T> page = parseList(resp.body(), typeRef);
                if (page != null && !page.isEmpty()) {
                    all.addAll(page);
                }
                nextUrl = parseNextFromLink(resp.headers().firstValue("Link").orElse(null));
            } else {
                String msg = "GitHub API error " + code + " for " + nextUrl;
                throw new GithubApiRawException(code, msg, resp.body());
            }
        }

        return all;
    }

    private HttpResponse<String> sendGet(String url) throws GithubApiRawException {
        HttpRequest.Builder b = HttpRequest.newBuilder()
                .GET()
                .uri(uri(url))
                .timeout(Duration.ofSeconds(20))
                .header(HttpHeaders.ACCEPT, "application/vnd.github+json")
                .header("X-GitHub-Api-Version", "2022-11-28");

        if (!token.isBlank()) {
            b.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        }

        try {
            HttpRequest req = b.build();
            return http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (IOException | InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new GithubApiRawException(0, "I/O error calling GitHub: " + ex.getMessage(), null);
        }
    }

    private static String parseNextFromLink(String linkHeader) {
        if (linkHeader == null || linkHeader.isBlank()) return null;
        Matcher m = LINK_REL_NEXT.matcher(linkHeader);
        if (m.find()) {
            return m.group(1);
        }
        return null;
    }

    private <T> List<T> parseList(String body, TypeReference<List<T>> typeRef) throws GithubApiRawException {
        try {
            if (body == null || body.isBlank()) return Collections.emptyList();
            return mapper.readValue(body, typeRef);
        } catch (IOException e) {
            throw new GithubApiRawException(0, "JSON parse error: " + e.getMessage(), body);
        }
    }

    private static String stripTrailingSlash(String s) {
        if (s == null) return "";
        if (s.endsWith("/")) return s.substring(0, s.length() - 1);
        return s;
    }

    private static String url(String s) {
        return s.replace(" ", "%20");
    }

    private static URI uri(String u) {
        try {
            return new URI(u);
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("Bad URI: " + u, e);
        }
    }

    private static class GithubApiRawException extends Exception {
        final int statusCode;
        final String message;
        final String body;
        GithubApiRawException(int statusCode, String message, String body) {
            super(message);
            this.statusCode = statusCode;
            this.message = message;
            this.body = body;
        }
    }
}
