package com.example.server.dto;

public class UserDTO {
    private String id;
    private String nom;
    private String prenom;
    private String email;
    private String role;
    private String telephone;
    private String dateNaissance;
    private String groupeSanguin;
    private boolean isBlocked;
    private boolean isArchived;

    // Constructors
    public UserDTO() {}

    public UserDTO(String id, String nom, String prenom, String email, String role,
                   String telephone, String dateNaissance, String groupeSanguin, 
                   boolean isBlocked, boolean isArchived) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.role = role;
        this.telephone = telephone;
        this.dateNaissance = dateNaissance;
        this.groupeSanguin = groupeSanguin;
        this.isBlocked = isBlocked;
        this.isArchived = isArchived;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getDateNaissance() {
        return dateNaissance;
    }

    public void setDateNaissance(String dateNaissance) {
        this.dateNaissance = dateNaissance;
    }

    public String getGroupeSanguin() {
        return groupeSanguin;
    }

    public void setGroupeSanguin(String groupeSanguin) {
        this.groupeSanguin = groupeSanguin;
    }

    public boolean isBlocked() {
        return isBlocked;
    }

    public void setBlocked(boolean blocked) {
        isBlocked = blocked;
    }

    public boolean isArchived() {
        return isArchived;
    }

    public void setArchived(boolean archived) {
        isArchived = archived;
    }
}
