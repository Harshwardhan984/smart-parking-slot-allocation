package com.smartparking.dto;

import com.smartparking.model.ParkingSlot;
import java.util.List;

public class SlotFindResponse {
    private boolean found;
    private ParkingSlot recommendedSlot;
    private List<int[]> path; // list of [row, col] waypoints from gate to slot
    private String message;
    private int totalAvailable;
    private int totalOccupied;
    private Gate entryGate;

    public static class Gate {
        public int row;
        public int col;
        public String name;
    }

    public boolean isFound() { return found; }
    public void setFound(boolean found) { this.found = found; }
    public ParkingSlot getRecommendedSlot() { return recommendedSlot; }
    public void setRecommendedSlot(ParkingSlot recommendedSlot) { this.recommendedSlot = recommendedSlot; }
    public List<int[]> getPath() { return path; }
    public void setPath(List<int[]> path) { this.path = path; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public int getTotalAvailable() { return totalAvailable; }
    public void setTotalAvailable(int totalAvailable) { this.totalAvailable = totalAvailable; }
    public int getTotalOccupied() { return totalOccupied; }
    public void setTotalOccupied(int totalOccupied) { this.totalOccupied = totalOccupied; }
    public Gate getEntryGate() { return entryGate; }
    public void setEntryGate(Gate entryGate) { this.entryGate = entryGate; }
}
