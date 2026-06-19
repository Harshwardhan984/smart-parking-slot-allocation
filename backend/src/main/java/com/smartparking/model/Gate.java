package com.smartparking.model;

public class Gate {
    private Long id;
    private Long parkingAreaId;
    private String name;
    private String gateType; // ENTRY, EXIT, BOTH
    private int gridRow;
    private int gridCol;
    private int floor;
    private boolean isActive;

    public Gate() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getParkingAreaId() { return parkingAreaId; }
    public void setParkingAreaId(Long parkingAreaId) { this.parkingAreaId = parkingAreaId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getGateType() { return gateType; }
    public void setGateType(String gateType) { this.gateType = gateType; }
    public int getGridRow() { return gridRow; }
    public void setGridRow(int gridRow) { this.gridRow = gridRow; }
    public int getGridCol() { return gridCol; }
    public void setGridCol(int gridCol) { this.gridCol = gridCol; }
    public int getFloor() { return floor; }
    public void setFloor(int floor) { this.floor = floor; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
}
