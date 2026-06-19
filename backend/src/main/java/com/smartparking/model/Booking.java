package com.smartparking.model;

import java.time.LocalDateTime;

public class Booking {
    private Long id;
    private Long slotId;
    private Long parkingAreaId;
    private String vehicleNumber;
    private Long entryGateId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int durationMinutes;
    private String status; // ACTIVE, COMPLETED, CANCELLED
    private LocalDateTime createdAt;

    // Transient
    private String slotNumber;
    private String entryGateName;
    private int slotGridRow;
    private int slotGridCol;

    public Booking() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getSlotId() { return slotId; }
    public void setSlotId(Long slotId) { this.slotId = slotId; }
    public Long getParkingAreaId() { return parkingAreaId; }
    public void setParkingAreaId(Long parkingAreaId) { this.parkingAreaId = parkingAreaId; }
    public String getVehicleNumber() { return vehicleNumber; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }
    public Long getEntryGateId() { return entryGateId; }
    public void setEntryGateId(Long entryGateId) { this.entryGateId = entryGateId; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getSlotNumber() { return slotNumber; }
    public void setSlotNumber(String slotNumber) { this.slotNumber = slotNumber; }
    public String getEntryGateName() { return entryGateName; }
    public void setEntryGateName(String entryGateName) { this.entryGateName = entryGateName; }
    public int getSlotGridRow() { return slotGridRow; }
    public void setSlotGridRow(int slotGridRow) { this.slotGridRow = slotGridRow; }
    public int getSlotGridCol() { return slotGridCol; }
    public void setSlotGridCol(int slotGridCol) { this.slotGridCol = slotGridCol; }
}
