package com.parkpilot.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "parking_slots")
public class ParkingSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "slot_number", nullable = false)
    private String slotNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "slot_type", nullable = false)
    private VehicleType slotType;

    @Enumerated(EnumType.STRING)
    @Column(name = "slot_status", nullable = false)
    private SlotStatus slotStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parking_lot_id", nullable = false)
    private ParkingLot parkingLot;

    // Constructors
    public ParkingSlot() {}

    public ParkingSlot(Long id, String slotNumber, VehicleType slotType, SlotStatus slotStatus, ParkingLot parkingLot) {
        this.id = id;
        this.slotNumber = slotNumber;
        this.slotType = slotType;
        this.slotStatus = slotStatus;
        this.parkingLot = parkingLot;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSlotNumber() { return slotNumber; }
    public void setSlotNumber(String slotNumber) { this.slotNumber = slotNumber; }

    public VehicleType getSlotType() { return slotType; }
    public void setSlotType(VehicleType slotType) { this.slotType = slotType; }

    public SlotStatus getSlotStatus() { return slotStatus; }
    public void setSlotStatus(SlotStatus slotStatus) { this.slotStatus = slotStatus; }

    public ParkingLot getParkingLot() { return parkingLot; }
    public void setParkingLot(ParkingLot parkingLot) { this.parkingLot = parkingLot; }

    // Builder
    public static ParkingSlotBuilder builder() {
        return new ParkingSlotBuilder();
    }

    public static class ParkingSlotBuilder {
        private Long id;
        private String slotNumber;
        private VehicleType slotType;
        private SlotStatus slotStatus;
        private ParkingLot parkingLot;

        public ParkingSlotBuilder id(Long id) { this.id = id; return this; }
        public ParkingSlotBuilder slotNumber(String slotNumber) { this.slotNumber = slotNumber; return this; }
        public ParkingSlotBuilder slotType(VehicleType slotType) { this.slotType = slotType; return this; }
        public ParkingSlotBuilder slotStatus(SlotStatus slotStatus) { this.slotStatus = slotStatus; return this; }
        public ParkingSlotBuilder parkingLot(ParkingLot parkingLot) { this.parkingLot = parkingLot; return this; }

        public ParkingSlot build() {
            return new ParkingSlot(id, slotNumber, slotType, slotStatus, parkingLot);
        }
    }
}
