package com.example.githubinspectorbackend.backend.github;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class GhBranch {
    private String name;
    private Commit commit;

    public GhBranch() {}

    public String getName() { return name; }
    public Commit getCommit() { return commit; }

    public void setName(String name) { this.name = name; }
    public void setCommit(Commit commit) { this.commit = commit; }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Commit {
        private String sha;

        public Commit() {}

        public String getSha() { return sha; }
        public void setSha(String sha) { this.sha = sha; }
    }
}
