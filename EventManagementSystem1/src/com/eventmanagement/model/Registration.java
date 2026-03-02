package com.eventmanagement.model;

import java.time.LocalDate;

public class Registration {

    private int id;
    private int eventId;
    private int participantId;
    private LocalDate registrationDate;

    public Registration() {
    }

    public Registration(int id, int eventId, int participantId, LocalDate registrationDate) {
        this.id = id;
        this.eventId = eventId;
        this.participantId = participantId;
        this.registrationDate = registrationDate;
    }

    public Registration(int eventId, int participantId, LocalDate registrationDate) {
        this.eventId = eventId;
        this.participantId = participantId;
        this.registrationDate = registrationDate;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getEventId() {
        return eventId;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    public int getParticipantId() {
        return participantId;
    }

    public void setParticipantId(int participantId) {
        this.participantId = participantId;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(LocalDate registrationDate) {
        this.registrationDate = registrationDate;
    }

    public LocalDate getDateInscription() {
    return registrationDate;
}
}