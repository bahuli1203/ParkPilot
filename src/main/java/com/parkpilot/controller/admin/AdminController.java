package com.parkpilot.controller.admin;

import com.parkpilot.common.ApiResponse;
import com.parkpilot.dto.*;
import com.parkpilot.service.interfaces.AnalyticsService;
import com.parkpilot.service.interfaces.ParkingLotService;
import com.parkpilot.service.interfaces.ParkingSlotService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Controller", description = "Endpoints for administrator configurations, analytics, and lot operations")
public class AdminController {

    private final ParkingLotService parkingLotService;
    private final ParkingSlotService parkingSlotService;
    private final AnalyticsService analyticsService;

    public AdminController(
            ParkingLotService parkingLotService,
            ParkingSlotService parkingSlotService,
            AnalyticsService analyticsService
    ) {
        this.parkingLotService = parkingLotService;
        this.parkingSlotService = parkingSlotService;
        this.analyticsService = analyticsService;
    }

    // ParkingLot CRUD
    @PostMapping("/lots")
    @Operation(summary = "Create parking lot", description = "Creates a new parking lot entity in the system.")
    public ResponseEntity<ApiResponse<ParkingLotResponse>> createLot(@Valid @RequestBody ParkingLotRequest request) {
        ParkingLotResponse response = parkingLotService.createParkingLot(request);
        return ResponseEntity.ok(ApiResponse.success("Parking lot created successfully", response));
    }

    @PutMapping("/lots/{id}")
    @Operation(summary = "Update parking lot", description = "Updates coordinates, capacity, and details of an existing lot.")
    public ResponseEntity<ApiResponse<ParkingLotResponse>> updateLot(@PathVariable Long id, @Valid @RequestBody ParkingLotRequest request) {
        ParkingLotResponse response = parkingLotService.updateParkingLot(id, request);
        return ResponseEntity.ok(ApiResponse.success("Parking lot updated successfully", response));
    }

    @DeleteMapping("/lots/{id}")
    @Operation(summary = "Delete parking lot", description = "Deletes a parking lot and all its slots from the system.")
    public ResponseEntity<ApiResponse<Void>> deleteLot(@PathVariable Long id) {
        parkingLotService.deleteParkingLot(id);
        return ResponseEntity.ok(ApiResponse.success("Parking lot deleted successfully", null));
    }

    // ParkingSlot CRUD
    @PostMapping("/lots/{lotId}/slots")
    @Operation(summary = "Create parking slot", description = "Appends a new parking slot to a specific parking lot.")
    public ResponseEntity<ApiResponse<ParkingSlotResponse>> createSlot(
            @PathVariable Long lotId,
            @Valid @RequestBody ParkingSlotRequest request
    ) {
        ParkingSlotResponse response = parkingSlotService.createParkingSlot(lotId, request);
        return ResponseEntity.ok(ApiResponse.success("Parking slot created successfully", response));
    }

    @PutMapping("/slots/{id}")
    @Operation(summary = "Update parking slot", description = "Modifies slot identification numbers, vehicle types, or statuses.")
    public ResponseEntity<ApiResponse<ParkingSlotResponse>> updateSlot(
            @PathVariable Long id,
            @Valid @RequestBody ParkingSlotRequest request
    ) {
        ParkingSlotResponse response = parkingSlotService.updateParkingSlot(id, request);
        return ResponseEntity.ok(ApiResponse.success("Parking slot updated successfully", response));
    }

    @DeleteMapping("/slots/{id}")
    @Operation(summary = "Delete parking slot", description = "Deletes a parking slot by ID.")
    public ResponseEntity<ApiResponse<Void>> deleteSlot(@PathVariable Long id) {
        parkingSlotService.deleteParkingSlot(id);
        return ResponseEntity.ok(ApiResponse.success("Parking slot deleted successfully", null));
    }

    // Analytics
    @GetMapping("/analytics")
    @Operation(summary = "Get system analytics", description = "Aggregates revenue reports, reservations counts, user lists, and occupancy metrics.")
    public ResponseEntity<ApiResponse<AnalyticsResponse>> getAnalytics() {
        AnalyticsResponse response = analyticsService.getDashboardAnalytics();
        return ResponseEntity.ok(ApiResponse.success("Analytics retrieved successfully", response));
    }
}
