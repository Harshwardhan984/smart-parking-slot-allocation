package com.smartparking.controller;

import com.smartparking.dto.SlotFindRequest;
import com.smartparking.service.ParkingAreaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/public")
public class PublicController {

    @Autowired private ParkingAreaService service;

    @GetMapping("/areas")
    public ResponseEntity<?> listAreas() {
        return ResponseEntity.ok(service.getAllAreas());
    }

    @GetMapping("/areas/{id}/map")
    public ResponseEntity<?> getMap(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(service.getAreaWithFullMap(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/find-slot")
    public ResponseEntity<?> findSlot(@RequestBody SlotFindRequest req) {
        try {
            return ResponseEntity.ok(service.findNearestSlot(req));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/confirm-booking")
    public ResponseEntity<?> confirmBooking(@RequestBody Map<String, Object> body) {
        try {
            Long slotId = Long.valueOf(body.get("slotId").toString());
            SlotFindRequest req = new SlotFindRequest();
            req.setParkingAreaId(Long.valueOf(body.get("parkingAreaId").toString()));
            req.setEntryGateId(Long.valueOf(body.get("entryGateId").toString()));
            req.setVehicleNumber(body.get("vehicleNumber").toString());
            req.setDurationMinutes(Integer.parseInt(body.get("durationMinutes").toString()));

            String startTimeStr = body.get("startTime").toString();
            req.setStartTime(java.time.LocalDateTime.parse(startTimeStr));

            return ResponseEntity.ok(service.confirmBooking(req, slotId));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/areas/{id}/stats")
    public ResponseEntity<?> publicStats(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(service.getDashboardStats(id));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
