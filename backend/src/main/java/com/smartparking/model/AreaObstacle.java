package com.smartparking.model;

public class AreaObstacle {
    private Long id;
    private Long parkingAreaId;
    private String obstacleType; // WALL, PILLAR, STAIRS, WALKWAY, EXIT_SIGN, RESTROOM, CASHIER
    private int gridRow;
    private int gridCol;
    private int floor;
    private String label;

    public AreaObstacle() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getParkingAreaId() { return parkingAreaId; }
    public void setParkingAreaId(Long parkingAreaId) { this.parkingAreaId = parkingAreaId; }
    public String getObstacleType() { return obstacleType; }
    public void setObstacleType(String obstacleType) { this.obstacleType = obstacleType; }
    public int getGridRow() { return gridRow; }
    public void setGridRow(int gridRow) { this.gridRow = gridRow; }
    public int getGridCol() { return gridCol; }
    public void setGridCol(int gridCol) { this.gridCol = gridCol; }
    public int getFloor() { return floor; }
    public void setFloor(int floor) { this.floor = floor; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
}
