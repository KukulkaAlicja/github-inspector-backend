package com.example.githubinspectorbackend.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

public class MainController {

    @FXML private TextField usernameField;
    @FXML private TableView<RepoViewModel> repoTable;
    @FXML private TableColumn<RepoViewModel, String> nameColumn;
    @FXML private TableColumn<RepoViewModel, String> ownerColumn;
    @FXML private TableColumn<RepoViewModel, String> branchesColumn;
    @FXML private Label statusLabel;

    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    private static final String BASE = "http://localhost:8080";

    @FXML
    public void initialize() {
        nameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRepositoryName()));
        ownerColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOwnerLogin()));
        branchesColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBranches()));
    }

    @FXML
    private void onFetch() {
        String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
        if (username.isEmpty()) {
            statusLabel.setText("Podaj nazwę użytkownika GitHub.");
            return;
        }
        statusLabel.setText("Pobieram…");

        String url = BASE + "/api/users/" + username + "/repos";
        HttpRequest req = HttpRequest.newBuilder(URI.create(url)).GET().build();

        http.sendAsync(req, HttpResponse.BodyHandlers.ofString())
                .thenAccept(resp -> {
                    int code = resp.statusCode();
                    if (code == 200) {
                        try {
                            JsonNode root = mapper.readTree(resp.body());
                            List<RepoViewModel> rows = new ArrayList<>();
                            for (JsonNode r : root) {
                                String repoName = r.path("repositoryName").asText();
                                String owner = r.path("ownerLogin").asText();
                                List<String> parts = new ArrayList<>();
                                for (JsonNode b : r.withArray("branches")) {
                                    String bName = b.path("name").asText();
                                    String sha = b.path("lastCommitSha").asText();
                                    parts.add(bName + ":" + sha);
                                }
                                rows.add(new RepoViewModel(repoName, owner, String.join(", ", parts)));
                            }
                            Platform.runLater(() -> {
                                repoTable.getItems().setAll(rows);
                                statusLabel.setText("OK (" + rows.size() + " repo)");
                            });
                        } catch (Exception e) {
                            setStatus("Błąd JSON: " + e.getMessage());
                        }
                    } else if (code == 404) {
                        try {
                            JsonNode err = mapper.readTree(resp.body());
                            String msg = err.path("message").asText("User not found");
                            Platform.runLater(() -> repoTable.getItems().clear());
                            setStatus("404: " + msg);
                        } catch (Exception e) {
                            Platform.runLater(() -> repoTable.getItems().clear());
                            setStatus("404: User not found");
                        }
                    } else if (code == 429) {
                        setStatus("Przekroczony limit GitHuba (429). Spróbuj później.");
                    } else {
                        setStatus("HTTP " + code);
                    }
                })
                .exceptionally(ex -> { setStatus("Błąd połączenia: " + ex.getMessage()); return null; });
    }

    private void setStatus(String msg) {
        Platform.runLater(() -> statusLabel.setText(msg));
    }
}
