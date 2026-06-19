package com.smartparking.controller;

import com.smartparking.model.*;
import com.smartparking.repository.BookingRepository;
import com.smartparking.service.ParkingAreaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired private ParkingAreaService service;
    @Autowired private BookingRepository bookingRepo;

    // ---- Parking Areas ----

    @GetMapping("/areas")
    public ResponseEntity<?> getAllAreas() {
        return ResponseEntity.ok(service.getAllAreas());
    }

    @GetMapping("/areas/{id}")
    public ResponseEntity<?> getArea(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(service.getAreaWithFullMap(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/areas")
    public ResponseEntity<?> createArea(@RequestBody ParkingArea area) {
        try {
            return ResponseEntity.ok(service.createArea(area));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/areas/{id}")
    public ResponseEntity<?> updateArea(@PathVariable Long id, @RequestBody ParkingArea area) {
        try {
            return ResponseEntity.ok(service.updateArea(id, area));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/areas/{id}")
    public ResponseEntity<?> deleteArea(@PathVariable Long id) {
        service.deleteArea(id);
        return ResponseEntity.ok(Map.of("message", "Area deleted"));
    }

    // ---- Gates ----

    @PostMapping("/areas/{areaId}/gates")
    public ResponseEntity<?> addGate(@PathVariable Long areaId, @RequestBody Gate gate) {
        return ResponseEntity.ok(service.addGate(areaId, gate));
    }

    @DeleteMapping("/gates/{id}")
    public ResponseEntity<?> deleteGate(@PathVariable Long id) {
        service.deleteGate(id);
        return ResponseEntity.ok(Map.of("message", "Gate deleted"));
    }

    // ---- Lifts ----

    @PostMapping("/areas/{areaId}/lifts")
    public ResponseEntity<?> addLift(@PathVariable Long areaId, @RequestBody Lift lift) {
        return ResponseEntity.ok(service.addLift(areaId, lift));
    }

    @DeleteMapping("/lifts/{id}")
    public ResponseEntity<?> deleteLift(@PathVariable Long id) {
        service.deleteLift(id);
        return ResponseEntity.ok(Map.of("message", "Lift deleted"));
    }

    // ---- Slots ----

    @PostMapping("/areas/{areaId}/slots")
    public ResponseEntity<?> addSlot(@PathVariable Long areaId, @RequestBody ParkingSlot slot) {
        return ResponseEntity.ok(service.addSlot(areaId, slot));
    }

    @PostMapping("/areas/{areaId}/slots/bulk")
    public ResponseEntity<?> addSlotsBulk(@PathVariable Long areaId, @RequestBody List<ParkingSlot> slots) {
        return ResponseEntity.ok(service.addSlotsBulk(areaId, slots));
    }

    @PatchMapping("/slots/{id}/status")
    public ResponseEntity<?> updateSlotStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        service.updateSlotStatus(id, body.get("status"));
        return ResponseEntity.ok(Map.of("message", "Status updated"));
    }

    @DeleteMapping("/slots/{id}")
    public ResponseEntity<?> deleteSlot(@PathVariable Long id) {
        service.deleteSlot(id);
        return ResponseEntity.ok(Map.of("message", "Slot deleted"));
    }

    // ---- Obstacles ----

    @PostMapping("/areas/{areaId}/obstacles")
    public ResponseEntity<?> addObstacle(@PathVariable Long areaId, @RequestBody AreaObstacle obstacle) {
        return ResponseEntity.ok(service.addObstacle(areaId, obstacle));
    }

    @DeleteMapping("/obstacles/{id}")
    public ResponseEntity<?> deleteObstacle(@PathVariable Long id) {
        service.deleteObstacle(id);
        return ResponseEntity.ok(Map.of("message", "Obstacle deleted"));
    }

    @DeleteMapping("/areas/{areaId}/obstacles")
    public ResponseEntity<?> clearObstacles(@PathVariable Long areaId) {
        service.clearObstacles(areaId);
        return ResponseEntity.ok(Map.of("message", "Obstacles cleared"));
    }

    // ---- Dashboard Stats ----

    @GetMapping("/areas/{id}/stats")
    public ResponseEntity<?> getStats(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(service.getDashboardStats(id));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ---- Bookings ----

    @GetMapping("/areas/{areaId}/bookings")
    public ResponseEntity<?> getBookings(@PathVariable Long areaId) {
        return ResponseEntity.ok(bookingRepo.findByAreaId(areaId));
    }

    @GetMapping("/areas/{areaId}/bookings/active")
    public ResponseEntity<?> getActiveBookings(@PathVariable Long areaId) {
        return ResponseEntity.ok(bookingRepo.findActiveByAreaId(areaId));
    }

    @PatchMapping("/bookings/{id}/cancel")
    public ResponseEntity<?> cancelBooking(@PathVariable Long id) {
        bookingRepo.findById(id).orElseThrow(() -> new RuntimeException("Booking not found"));
        bookingRepo.updateStatus(id, "CANCELLED");
        return ResponseEntity.ok(Map.of("message", "Booking cancelled"));
    }
}
