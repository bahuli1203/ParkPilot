package com.parkpilot.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "parking_lots")
public class ParkingLot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false)
    private String city;

    private Double latitude;

    private Double longitude;

    @Column(name = "total_slots", nullable = false)
    private Integer totalSlots;

    @Column(name = "available_slots", nullable = false)
    private Integer availableSlots;

    // Constructors
    public ParkingLot() {}

    public ParkingLot(Long id, String name, String address, String city, Double latitude, Double longitude, Integer totalSlots, Integer availableSlots) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.city = city;
        this.latitude = latitude;
        this.longitude = longitude;
        this.totalSlots = totalSlots;
        this.availableSlots = availableSlots;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public Integer getTotalSlots() { return totalSlots; }
    public void setTotalSlots(Integer totalSlots) { this.totalSlots = totalSlots; }

    public Integer getAvailableSlots() { return availableSlots; }
    public void setAvailableSlots(Integer availableSlots) { this.availableSlots = availableSlots; }

    // Builder
    public static ParkingLotBuilder builder() {
        return new ParkingLotBuilder();
    }

    public static class ParkingLotBuilder {
        private Long id;
        private String name;
        private String address;
        private String city;
        private Double latitude;
        private Double longitude;
        private Integer totalSlots;
        private Integer availableSlots;

        public ParkingLotBuilder id(Long id) { this.id = id; return this; }
        public ParkingLotBuilder name(String name) { this.name = name; return this; }
        public ParkingLotBuilder address(String address) { this.address = address; return this; }
        public ParkingLotBuilder city(String city) { this.city = city; return this; }
        public ParkingLotBuilder latitude(Double latitude) { this.latitude = latitude; return this; }
        public ParkingLotBuilder longitude(Double longitude) { this.longitude = longitude; return this; }
        public ParkingLotBuilder totalSlots(Integer totalSlots) { this.totalSlots = totalSlots; return this; }
        public ParkingLotBuilder availableSlots(Integer availableSlots) { this.availableSlots = availableSlots; return this; }

        public ParkingLot build() {
            return new ParkingLot(id, name, address, city, latitude, longitude, totalSlots, availableSlots);
        }
    }
}
