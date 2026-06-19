package com.smartparking.service;

import com.smartparking.dto.SlotFindRequest;
import com.smartparking.dto.SlotFindResponse;
import com.smartparking.model.*;
import com.smartparking.repository.BookingRepository;
import com.smartparking.repository.ParkingAreaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class ParkingAreaService {

    @Autowired private ParkingAreaRepository areaRepo;
    @Autowired private BookingRepository bookingRepo;

    // ---- Admin: Parking Area CRUD ----

    public List<ParkingArea> getAllAreas() {
        return areaRepo.findAll();
    }

    public ParkingArea getAreaWithFullMap(Long id) {
        ParkingArea area = areaRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Parking area not found: " + id));
        area.setGates(areaRepo.findGatesByArea(id));
        area.setLifts(areaRepo.findLiftsByArea(id));
        area.setSlots(areaRepo.findSlotsByArea(id));
        area.setObstacles(areaRepo.findObstaclesByArea(id));
        return area;
    }

    public ParkingArea createArea(ParkingArea area) {
        Long id = areaRepo.save(area);
        area.setId(id);
        return area;
    }

    public ParkingArea updateArea(Long id, ParkingArea area) {
        areaRepo.findById(id).orElseThrow(() -> new RuntimeException("Area not found"));
        area.setId(id);
        areaRepo.update(area);
        return area;
    }

    public void deleteArea(Long id) {
        areaRepo.delete(id);
    }

    // ---- Gates ----

    public Gate addGate(Long areaId, Gate gate) {
        gate.setParkingAreaId(areaId);
        Long id = areaRepo.saveGate(gate);
        gate.setId(id);
        return gate;
    }

    public void deleteGate(Long gateId) {
        areaRepo.deleteGate(gateId);
    }

    // ---- Lifts ----

    public Lift addLift(Long areaId, Lift lift) {
        lift.setParkingAreaId(areaId);
        Long id = areaRepo.saveLift(lift);
        lift.setId(id);
        return lift;
    }

    public void deleteLift(Long liftId) {
        areaRepo.deleteLift(liftId);
    }

    // ---- Slots ----

    public ParkingSlot addSlot(Long areaId, ParkingSlot slot) {
        slot.setParkingAreaId(areaId);
        slot.setStatus("AVAILABLE");
        Long id = areaRepo.saveSlot(slot);
        slot.setId(id);
        return slot;
    }

    public List<ParkingSlot> addSlotsBulk(Long areaId, List<ParkingSlot> slots) {
        List<ParkingSlot> saved = new ArrayList<>();
        for (ParkingSlot slot : slots) {
            slot.setParkingAreaId(areaId);
            slot.setStatus("AVAILABLE");
            Long id = areaRepo.saveSlot(slot);
            slot.setId(id);
            saved.add(slot);
        }
        return saved;
    }

    public void deleteSlot(Long slotId) {
        areaRepo.deleteSlot(slotId);
    }

    public void updateSlotStatus(Long slotId, String status) {
        areaRepo.updateSlotStatus(slotId, status);
    }

    // ---- Obstacles ----

    public AreaObstacle addObstacle(Long areaId, AreaObstacle obstacle) {
        obstacle.setParkingAreaId(areaId);
        Long id = areaRepo.saveObstacle(obstacle);
        obstacle.setId(id);
        return obstacle;
    }

    public void deleteObstacle(Long obstacleId) {
        areaRepo.deleteObstacle(obstacleId);
    }

    public void clearObstacles(Long areaId) {
        areaRepo.deleteObstaclesByArea(areaId);
    }

    // ---- User: Find Nearest Slot + BFS Path ----

    @Transactional
    public SlotFindResponse findNearestSlot(SlotFindRequest req) {
        // First expire stale bookings
        bookingRepo.expireOldBookings();

        SlotFindResponse response = new SlotFindResponse();

        // Load area & gate
        ParkingArea area = areaRepo.findById(req.getParkingAreaId())
                .orElseThrow(() -> new RuntimeException("Area not found"));

        Gate gate = areaRepo.findGateById(req.getEntryGateId())
                .orElseThrow(() -> new RuntimeException("Gate not found"));

        int floor = req.getFloor();
        List<ParkingSlot> availableSlots = areaRepo.findAvailableSlots(req.getParkingAreaId(), floor);
        List<ParkingSlot> allSlots = areaRepo.findSlotsByAreaAndFloor(req.getParkingAreaId(), floor);
        List<AreaObstacle> obstacles = areaRepo.findObstaclesByArea(req.getParkingAreaId());

        response.setTotalAvailable(availableSlots.size());
        response.setTotalOccupied(allSlots.size() - availableSlots.size());

        SlotFindResponse.Gate gateInfo = new SlotFindResponse.Gate();
        gateInfo.row = gate.getGridRow();
        gateInfo.col = gate.getGridCol();
        gateInfo.name = gate.getName();
        response.setEntryGate(gateInfo);

        if (availableSlots.isEmpty()) {
            response.setFound(false);
            response.setMessage("All parking slots are currently occupied. Please wait or try a different floor.");
            return response;
        }

        // Filter by slot type if requested
        if (req.getSlotType() != null && !req.getSlotType().isBlank() && !req.getSlotType().equals("ANY")) {
            List<ParkingSlot> typed = availableSlots.stream()
                    .filter(s -> s.getSlotType().equalsIgnoreCase(req.getSlotType()))
                    .toList();
            if (!typed.isEmpty()) availableSlots = typed;
        }

        // Build blocked set for BFS (obstacles + occupied slots)
        Set<String> blocked = new HashSet<>();
        for (AreaObstacle o : obstacles) {
            if (o.getFloor() == floor && !o.getObstacleType().equals("WALKWAY")) {
                blocked.add(o.getGridRow() + "," + o.getGridCol());
            }
        }
        for (ParkingSlot s : allSlots) {
            if (!s.getStatus().equals("AVAILABLE")) {
                blocked.add(s.getGridRow() + "," + s.getGridCol());
            }
        }

        // BFS from gate to find nearest available slot
        int rows = area.getGridRows();
        int cols = area.getGridCols();
        Set<String> availablePositions = new HashSet<>();
        Map<String, ParkingSlot> posToSlot = new HashMap<>();
        for (ParkingSlot s : availableSlots) {
            String key = s.getGridRow() + "," + s.getGridCol();
            availablePositions.add(key);
            posToSlot.put(key, s);
        }

        int[][] dirs = {{0,1},{0,-1},{1,0},{-1,0}};
        Queue<int[]> queue = new LinkedList<>();
        Map<String, int[]> parent = new HashMap<>();
        Set<String> visited = new HashSet<>();

        int startR = gate.getGridRow(), startC = gate.getGridCol();
        queue.add(new int[]{startR, startC});
        visited.add(startR + "," + startC);
        parent.put(startR + "," + startC, null);

        String foundKey = null;

        outer:
        while (!queue.isEmpty()) {
            int[] curr = queue.poll();
            String currKey = curr[0] + "," + curr[1];
            if (availablePositions.contains(currKey)) {
                foundKey = currKey;
                break outer;
            }
            for (int[] d : dirs) {
                int nr = curr[0] + d[0], nc = curr[1] + d[1];
                if (nr < 0 || nc < 0 || nr >= rows || nc >= cols) continue;
                String nKey = nr + "," + nc;
                if (visited.contains(nKey)) continue;
                if (blocked.contains(nKey) && !availablePositions.contains(nKey)) continue;
                visited.add(nKey);
                parent.put(nKey, curr);
                queue.add(new int[]{nr, nc});
            }
        }

        if (foundKey == null) {
            response.setFound(false);
            response.setMessage("No reachable parking slot found. The area may be blocked.");
            return response;
        }

        // Reconstruct path
        List<int[]> path = new ArrayList<>();
        String cur = foundKey;
        while (cur != null) {
            String[] parts = cur.split(",");
            path.add(0, new int[]{Integer.parseInt(parts[0]), Integer.parseInt(parts[1])});
            int[] p = parent.get(cur);
            cur = p != null ? p[0] + "," + p[1] : null;
        }

        ParkingSlot nearestSlot = posToSlot.get(foundKey);
        response.setFound(true);
        response.setRecommendedSlot(nearestSlot);
        response.setPath(path);
        response.setMessage("Slot " + nearestSlot.getSlotNumber() + " is available — " + (path.size() - 1) + " steps from your entry gate.");
        return response;
    }

    // ---- User: Confirm Booking ----

    @Transactional
    public Booking confirmBooking(SlotFindRequest req, Long slotId) {
        ParkingSlot slot = areaRepo.findSlotById(slotId)
                .orElseThrow(() -> new RuntimeException("Slot not found"));

        if (!slot.getStatus().equals("AVAILABLE")) {
            throw new RuntimeException("Slot is no longer available. Please search again.");
        }

        LocalDateTime end = req.getStartTime().plusMinutes(req.getDurationMinutes());

        Booking booking = new Booking();
        booking.setSlotId(slotId);
        booking.setParkingAreaId(req.getParkingAreaId());
        booking.setVehicleNumber(req.getVehicleNumber());
        booking.setEntryGateId(req.getEntryGateId());
        booking.setStartTime(req.getStartTime());
        booking.setEndTime(end);
        booking.setDurationMinutes(req.getDurationMinutes());

        Long bookingId = bookingRepo.save(booking);
        booking.setId(bookingId);

        // Mark slot as OCCUPIED
        areaRepo.updateSlotStatus(slotId, "OCCUPIED");
        slot.setStatus("OCCUPIED");
        booking.setSlotNumber(slot.getSlotNumber());
        booking.setCreatedAt(LocalDateTime.now());

        return booking;
    }

    // ---- Stats for admin dashboard ----

    public Map<String, Object> getDashboardStats(Long areaId) {
        ParkingArea area = areaRepo.findById(areaId)
                .orElseThrow(() -> new RuntimeException("Area not found"));
        List<ParkingSlot> all = areaRepo.findSlotsByArea(areaId);
        long available = all.stream().filter(s -> s.getStatus().equals("AVAILABLE")).count();
        long occupied = all.stream().filter(s -> s.getStatus().equals("OCCUPIED")).count();
        long maintenance = all.stream().filter(s -> s.getStatus().equals("MAINTENANCE")).count();
        int activeBookings = bookingRepo.countActiveByAreaId(areaId);

        Map<String, Object> stats = new HashMap<>();
        stats.put("areaName", area.getName());
        stats.put("totalSlots", all.size());
        stats.put("available", available);
        stats.put("occupied", occupied);
        stats.put("maintenance", maintenance);
        stats.put("activeBookings", activeBookings);
        stats.put("occupancyPercent", all.isEmpty() ? 0 : Math.round((occupied * 100.0) / all.size()));
        return stats;
    }
}
