package com.parkpilot;

import com.parkpilot.entity.*;
import com.parkpilot.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Arrays;
import java.util.List;

@SpringBootApplication
public class ParkPilotApplication {

    public static void main(String[] args) {
        SpringApplication.run(ParkPilotApplication.class, args);
    }

    @Bean
    public CommandLineRunner seedDatabase(
            UserRepository userRepository,
            ParkingLotRepository parkingLotRepository,
            ParkingSlotRepository parkingSlotRepository,
            VehicleRepository vehicleRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            if (userRepository.count() > 0) {
                return; // Database already seeded
            }

            // 1. Seed Users
            User admin = User.builder()
                    .name("Shravani Admin")
                    .email("admin@parkpilot.com")
                    .password(passwordEncoder.encode("admin123"))
                    .phoneNumber("9876543210")
                    .role(Role.ADMIN)
                    .build();

            User security = User.builder()
                    .name("Jitesh Security")
                    .email("security@parkpilot.com")
                    .password(passwordEncoder.encode("security123"))
                    .phoneNumber("8765432109")
                    .role(Role.SECURITY)
                    .build();

            User user = User.builder()
                    .name("John Doe")
                    .email("user@parkpilot.com")
                    .password(passwordEncoder.encode("user123"))
                    .phoneNumber("7654321098")
                    .role(Role.USER)
                    .build();

            userRepository.saveAll(Arrays.asList(admin, security, user));

            // 2. Seed Vehicle
            Vehicle vehicle = Vehicle.builder()
                    .vehicleNumber("MH-02-AB-1234")
                    .vehicleType(VehicleType.CAR)
                    .user(user)
                    .build();
            vehicleRepository.save(vehicle);

            // 3. Seed Parking Lots
            ParkingLot lot1 = ParkingLot.builder()
                    .name("City Center Smart Garage")
                    .address("101 Park Avenue")
                    .city("Mumbai")
                    .latitude(19.0760)
                    .longitude(72.8777)
                    .totalSlots(8)
                    .availableSlots(8)
                    .build();

            ParkingLot lot2 = ParkingLot.builder()
                    .name("Metro Station Hub")
                    .address("Ghatkopar West Metro Line")
                    .city("Mumbai")
                    .latitude(19.0864)
                    .longitude(72.9082)
                    .totalSlots(6)
                    .availableSlots(6)
                    .build();

            ParkingLot lot3 = ParkingLot.builder()
                    .name("Ocean Drive Parking Bay")
                    .address("45 Marina Bay Road")
                    .city("Goa")
                    .latitude(15.4909)
                    .longitude(73.8278)
                    .totalSlots(5)
                    .availableSlots(5)
                    .build();

            parkingLotRepository.saveAll(Arrays.asList(lot1, lot2, lot3));

            // 4. Seed Parking Slots for Lot 1
            List<String> slotNames1 = Arrays.asList("A-101", "A-102", "A-103", "A-104", "B-201", "B-202", "B-203", "EV-301");
            List<VehicleType> slotTypes1 = Arrays.asList(VehicleType.CAR, VehicleType.CAR, VehicleType.CAR, VehicleType.CAR, VehicleType.BIKE, VehicleType.BIKE, VehicleType.TRUCK, VehicleType.EV);
            for (int i = 0; i < slotNames1.size(); i++) {
                parkingSlotRepository.save(ParkingSlot.builder()
                        .slotNumber(slotNames1.get(i))
                        .slotType(slotTypes1.get(i))
                        .slotStatus(SlotStatus.AVAILABLE)
                        .parkingLot(lot1)
                        .build());
            }

            // Seed Parking Slots for Lot 2
            List<String> slotNames2 = Arrays.asList("M-01", "M-02", "M-03", "M-04", "M-05", "MEV-01");
            List<VehicleType> slotTypes2 = Arrays.asList(VehicleType.CAR, VehicleType.CAR, VehicleType.BIKE, VehicleType.BIKE, VehicleType.TRUCK, VehicleType.EV);
            for (int i = 0; i < slotNames2.size(); i++) {
                parkingSlotRepository.save(ParkingSlot.builder()
                        .slotNumber(slotNames2.get(i))
                        .slotType(slotTypes2.get(i))
                        .slotStatus(SlotStatus.AVAILABLE)
                        .parkingLot(lot2)
                        .build());
            }

            // Seed Parking Slots for Lot 3
            List<String> slotNames3 = Arrays.asList("S-10", "S-20", "S-30", "S-40", "SEV-02");
            List<VehicleType> slotTypes3 = Arrays.asList(VehicleType.CAR, VehicleType.CAR, VehicleType.BIKE, VehicleType.BIKE, VehicleType.EV);
            for (int i = 0; i < slotNames3.size(); i++) {
                parkingSlotRepository.save(ParkingSlot.builder()
                        .slotNumber(slotNames3.get(i))
                        .slotType(slotTypes3.get(i))
                        .slotStatus(SlotStatus.AVAILABLE)
                        .parkingLot(lot3)
                        .build());
            }
        };
    }
}
