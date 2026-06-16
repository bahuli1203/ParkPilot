package com.parkpilot.controller.user;

import com.parkpilot.common.ApiResponse;
import com.parkpilot.dto.VehicleRequest;
import com.parkpilot.dto.VehicleResponse;
import com.parkpilot.security.service.CustomUserDetails;
import com.parkpilot.service.interfaces.VehicleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
@Tag(name = "Vehicle Controller", description = "Endpoints for user vehicle registrations")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @PostMapping
    @Operation(summary = "Register a new vehicle", description = "Associates a vehicle number and type with the authenticated user account.")
    public ResponseEntity<ApiResponse<VehicleResponse>> addVehicle(
            @Valid @RequestBody VehicleRequest request,
            Authentication authentication
    ) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        VehicleResponse response = vehicleService.addVehicle(userDetails.getId(), request);
        return ResponseEntity.ok(ApiResponse.success("Vehicle registered successfully", response));
    }

    @GetMapping
    @Operation(summary = "Retrieve registered vehicles", description = "Fetches all vehicles registered to the authenticated user account.")
    public ResponseEntity<ApiResponse<List<VehicleResponse>>> getMyVehicles(Authentication authentication) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        List<VehicleResponse> vehicles = vehicleService.getVehiclesByUserId(userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success("Vehicles retrieved successfully", vehicles));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Unregister a vehicle", description = "Deletes a vehicle record from the user profile.")
    public ResponseEntity<ApiResponse<Void>> deleteVehicle(@PathVariable Long id) {
        vehicleService.deleteVehicle(id);
        return ResponseEntity.ok(ApiResponse.success("Vehicle deleted successfully", null));
    }
}
