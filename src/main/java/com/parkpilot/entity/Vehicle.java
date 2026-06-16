package com.parkpilot.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "vehicles")
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "vehicle_number", nullable = false, unique = true)
    private String vehicleNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_type", nullable = false)
    private VehicleType vehicleType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Constructors
    public Vehicle() {}

    public Vehicle(Long id, String vehicleNumber, VehicleType vehicleType, User user) {
        this.id = id;
        this.vehicleNumber = vehicleNumber;
        this.vehicleType = vehicleType;
        this.user = user;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getVehicleNumber() { return vehicleNumber; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }

    public VehicleType getVehicleType() { return vehicleType; }
    public void setVehicleType(VehicleType vehicleType) { this.vehicleType = vehicleType; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    // Builder
    public static VehicleBuilder builder() {
        return new VehicleBuilder();
    }

    public static class VehicleBuilder {
        private Long id;
        private String vehicleNumber;
        private VehicleType vehicleType;
        private User user;

        public VehicleBuilder id(Long id) { this.id = id; return this; }
        public VehicleBuilder vehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; return this; }
        public VehicleBuilder vehicleType(VehicleType vehicleType) { this.vehicleType = vehicleType; return this; }
        public VehicleBuilder user(User user) { this.user = user; return this; }

        public Vehicle build() {
            return new Vehicle(id, vehicleNumber, vehicleType, user);
        }
    }
}
