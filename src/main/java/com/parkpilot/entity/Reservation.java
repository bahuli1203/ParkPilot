package com.parkpilot.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "booking_time", nullable = false)
    private LocalDateTime bookingTime;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "reservation_status", nullable = false)
    private ReservationStatus reservationStatus;

    @Column(name = "qr_code_path")
    private String qrCodePath;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parking_slot_id", nullable = false)
    private ParkingSlot parkingSlot;

    // Constructors
    public Reservation() {}

    public Reservation(Long id, LocalDateTime bookingTime, LocalDateTime startTime, LocalDateTime endTime, ReservationStatus reservationStatus, String qrCodePath, User user, ParkingSlot parkingSlot) {
        this.id = id;
        this.bookingTime = bookingTime;
        this.startTime = startTime;
        this.endTime = endTime;
        this.reservationStatus = reservationStatus;
        this.qrCodePath = qrCodePath;
        this.user = user;
        this.parkingSlot = parkingSlot;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDateTime getBookingTime() { return bookingTime; }
    public void setBookingTime(LocalDateTime bookingTime) { this.bookingTime = bookingTime; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public ReservationStatus getReservationStatus() { return reservationStatus; }
    public void setReservationStatus(ReservationStatus reservationStatus) { this.reservationStatus = reservationStatus; }

    public String getQrCodePath() { return qrCodePath; }
    public void setQrCodePath(String qrCodePath) { this.qrCodePath = qrCodePath; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public ParkingSlot getParkingSlot() { return parkingSlot; }
    public void setParkingSlot(ParkingSlot parkingSlot) { this.parkingSlot = parkingSlot; }

    // Builder
    public static ReservationBuilder builder() {
        return new ReservationBuilder();
    }

    public static class ReservationBuilder {
        private Long id;
        private LocalDateTime bookingTime;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private ReservationStatus reservationStatus;
        private String qrCodePath;
        private User user;
        private ParkingSlot parkingSlot;

        public ReservationBuilder id(Long id) { this.id = id; return this; }
        public ReservationBuilder bookingTime(LocalDateTime bookingTime) { this.bookingTime = bookingTime; return this; }
        public ReservationBuilder startTime(LocalDateTime startTime) { this.startTime = startTime; return this; }
        public ReservationBuilder endTime(LocalDateTime endTime) { this.endTime = endTime; return this; }
        public ReservationBuilder reservationStatus(ReservationStatus reservationStatus) { this.reservationStatus = reservationStatus; return this; }
        public ReservationBuilder qrCodePath(String qrCodePath) { this.qrCodePath = qrCodePath; return this; }
        public ReservationBuilder user(User user) { this.user = user; return this; }
        public ReservationBuilder parkingSlot(ParkingSlot parkingSlot) { this.parkingSlot = parkingSlot; return this; }

        public Reservation build() {
            return new Reservation(id, bookingTime, startTime, endTime, reservationStatus, qrCodePath, user, parkingSlot);
        }
    }
}
