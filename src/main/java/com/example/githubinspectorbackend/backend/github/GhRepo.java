package com.example.githubinspectorbackend.backend.github;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class GhRepo {
    private String name;
    private boolean fork;
    private Owner owner;

    public GhRepo() {}

    public String getName() { return name; }
    public boolean isFork() { return fork; }
    public Owner getOwner() { return owner; }

    public void setName(String name) { this.name = name; }
    public void setFork(boolean fork) { this.fork = fork; }
    public void setOwner(Owner owner) { this.owner = owner; }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Owner {
        private String login;

        public Owner() {}

        public String getLogin() { return login; }
        public void setLogin(String login) { this.login = login; }
    }
}
