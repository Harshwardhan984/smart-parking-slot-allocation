package com.smartparking.model;

public class Lift {
    private Long id;
    private Long parkingAreaId;
    private String name;
    private int gridRow;
    private int gridCol;
    private String servesFloors;
    private boolean isActive;

    public Lift() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getParkingAreaId() { return parkingAreaId; }
    public void setParkingAreaId(Long parkingAreaId) { this.parkingAreaId = parkingAreaId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getGridRow() { return gridRow; }
    public void setGridRow(int gridRow) { this.gridRow = gridRow; }
    public int getGridCol() { return gridCol; }
    public void setGridCol(int gridCol) { this.gridCol = gridCol; }
    public String getServesFloors() { return servesFloors; }
    public void setServesFloors(String servesFloors) { this.servesFloors = servesFloors; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
}
