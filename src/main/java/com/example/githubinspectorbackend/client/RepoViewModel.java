package com.example.githubinspectorbackend.client;

import javafx.beans.property.SimpleStringProperty;

public class RepoViewModel {
    private final SimpleStringProperty repositoryName;
    private final SimpleStringProperty ownerLogin;
    private final SimpleStringProperty branches;

    public RepoViewModel(String repositoryName, String ownerLogin, String branches) {
        this.repositoryName = new SimpleStringProperty(repositoryName);
        this.ownerLogin = new SimpleStringProperty(ownerLogin);
        this.branches = new SimpleStringProperty(branches);
    }

    public String getRepositoryName() { return repositoryName.get(); }
    public String getOwnerLogin() { return ownerLogin.get(); }
    public String getBranches() { return branches.get(); }
}
