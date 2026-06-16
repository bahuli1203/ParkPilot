package com.parkpilot.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "entry_exit_logs")
public class EntryExitLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "entry_time")
    private LocalDateTime entryTime;

    @Column(name = "exit_time")
    private LocalDateTime exitTime;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id", nullable = false)
    private Reservation reservation;

    // Constructors
    public EntryExitLog() {}

    public EntryExitLog(Long id, LocalDateTime entryTime, LocalDateTime exitTime, Reservation reservation) {
        this.id = id;
        this.entryTime = entryTime;
        this.exitTime = exitTime;
        this.reservation = reservation;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDateTime getEntryTime() { return entryTime; }
    public void setEntryTime(LocalDateTime entryTime) { this.entryTime = entryTime; }

    public LocalDateTime getExitTime() { return exitTime; }
    public void setExitTime(LocalDateTime exitTime) { this.exitTime = exitTime; }

    public Reservation getReservation() { return reservation; }
    public void setReservation(Reservation reservation) { this.reservation = reservation; }

    // Builder
    public static EntryExitLogBuilder builder() {
        return new EntryExitLogBuilder();
    }

    public static class EntryExitLogBuilder {
        private Long id;
        private LocalDateTime entryTime;
        private LocalDateTime exitTime;
        private Reservation reservation;

        public EntryExitLogBuilder id(Long id) { this.id = id; return this; }
        public EntryExitLogBuilder entryTime(LocalDateTime entryTime) { this.entryTime = entryTime; return this; }
        public EntryExitLogBuilder exitTime(LocalDateTime exitTime) { this.exitTime = exitTime; return this; }
        public EntryExitLogBuilder reservation(Reservation reservation) { this.reservation = reservation; return this; }

        public EntryExitLog build() {
            return new EntryExitLog(id, entryTime, exitTime, reservation);
        }
    }
}
