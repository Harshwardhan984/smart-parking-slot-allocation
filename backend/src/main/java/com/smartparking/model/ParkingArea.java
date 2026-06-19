package com.smartparking.model;

import java.time.LocalDateTime;
import java.util.List;

public class ParkingArea {
    private Long id;
    private String name;
    private String description;
    private int totalFloors;
    private int gridRows;
    private int gridCols;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Transient fields for full map data
    private List<Gate> gates;
    private List<Lift> lifts;
    private List<ParkingSlot> slots;
    private List<AreaObstacle> obstacles;

    public ParkingArea() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getTotalFloors() { return totalFloors; }
    public void setTotalFloors(int totalFloors) { this.totalFloors = totalFloors; }
    public int getGridRows() { return gridRows; }
    public void setGridRows(int gridRows) { this.gridRows = gridRows; }
    public int getGridCols() { return gridCols; }
    public void setGridCols(int gridCols) { this.gridCols = gridCols; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public List<Gate> getGates() { return gates; }
    public void setGates(List<Gate> gates) { this.gates = gates; }
    public List<Lift> getLifts() { return lifts; }
    public void setLifts(List<Lift> lifts) { this.lifts = lifts; }
    public List<ParkingSlot> getSlots() { return slots; }
    public void setSlots(List<ParkingSlot> slots) { this.slots = slots; }
    public List<AreaObstacle> getObstacles() { return obstacles; }
    public void setObstacles(List<AreaObstacle> obstacles) { this.obstacles = obstacles; }
}
