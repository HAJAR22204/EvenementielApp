package com.eventmanagement.model;

public class Participant {

    private int id;
    private String name;
    private String email;
    private String organization;

    public Participant() {
    }

    public Participant(int id, String name, String email, String organization) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.organization = organization;
    }

    public Participant(String name, String email, String organization) {
        this.name = name;
        this.email = email;
        this.organization = organization;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getOrganization() {
        return organization;
    }

    public void setOrganization(String organization) {
        this.organization = organization;
    }
    @Override
    public String toString() {
    return name;   // ou firstName + " " + lastName
}
}