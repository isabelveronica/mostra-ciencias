package edu.ifrs.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Representa o agendamento de apresentacao de um projeto em uma sala da Mostra de Ciencias.
 */
@Entity
@Table(name = "schedules", uniqueConstraints = {
        @UniqueConstraint(name = "uk_schedule_room_date_slot",
                columnNames = { "room_id", "presentation_date", "time_slot" })
})
public class Schedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "project_id", nullable = false)
    private Long projectId;

    @Column(name = "room_id", nullable = false)
    private Long roomId;

    @Column(name = "presentation_date", nullable = false)
    private LocalDate presentationDate;

    @Column(name = "time_slot", nullable = false)
    private String timeSlot;

    public Schedule() {
    }

    public Schedule(Long projectId, Long roomId, LocalDate presentationDate, String timeSlot) {
        this.projectId = projectId;
        this.roomId = roomId;
        this.presentationDate = presentationDate;
        this.timeSlot = timeSlot;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public LocalDate getPresentationDate() {
        return presentationDate;
    }

    public void setPresentationDate(LocalDate presentationDate) {
        this.presentationDate = presentationDate;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
    }
}
