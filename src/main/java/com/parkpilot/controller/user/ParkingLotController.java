package com.parkpilot.controller.user;

import com.parkpilot.common.ApiResponse;
import com.parkpilot.dto.ParkingLotResponse;
import com.parkpilot.dto.ParkingSlotResponse;
import com.parkpilot.service.interfaces.ParkingLotService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/lots")
@Tag(name = "Parking Lot Controller", description = "Endpoints for finding parking lots and slots")
public class ParkingLotController {

    private final ParkingLotService parkingLotService;

    public ParkingLotController(ParkingLotService parkingLotService) {
        this.parkingLotService = parkingLotService;
    }

    @GetMapping
    @Operation(summary = "Search parking lots", description = "Searches for lots by name, address, or city. Returns all if query is empty.")
    public ResponseEntity<ApiResponse<List<ParkingLotResponse>>> searchLots(@RequestParam(required = false) String query) {
        List<ParkingLotResponse> lots = parkingLotService.searchParkingLots(query);
        return ResponseEntity.ok(ApiResponse.success("Lots retrieved successfully", lots));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get lot by ID", description = "Fetches details of a specific parking lot.")
    public ResponseEntity<ApiResponse<ParkingLotResponse>> getLotById(@PathVariable Long id) {
        ParkingLotResponse lot = parkingLotService.getParkingLotById(id);
        return ResponseEntity.ok(ApiResponse.success("Lot retrieved successfully", lot));
    }

    @GetMapping("/{id}/slots")
    @Operation(summary = "Get lot slots list", description = "Fetches all parking slots inside a specific parking lot.")
    public ResponseEntity<ApiResponse<List<ParkingSlotResponse>>> getSlotsByLotId(@PathVariable Long id) {
        List<ParkingSlotResponse> slots = parkingLotService.getSlotsByParkingLotId(id);
        return ResponseEntity.ok(ApiResponse.success("Slots retrieved successfully", slots));
    }
}
