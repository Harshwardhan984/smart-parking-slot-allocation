package com.smartparking.dto;

import java.time.LocalDateTime;

public class SlotFindRequest {
    private Long parkingAreaId;
    private Long entryGateId;
    private LocalDateTime startTime;
    private int durationMinutes;
    private String vehicleNumber;
    private String slotType;
    private int floor;

    public Long getParkingAreaId() { return parkingAreaId; }
    public void setParkingAreaId(Long parkingAreaId) { this.parkingAreaId = parkingAreaId; }
    public Long getEntryGateId() { return entryGateId; }
    public void setEntryGateId(Long entryGateId) { this.entryGateId = entryGateId; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }
    public String getVehicleNumber() { return vehicleNumber; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }
    public String getSlotType() { return slotType; }
    public void setSlotType(String slotType) { this.slotType = slotType; }
    public int getFloor() { return floor; }
    public void setFloor(int floor) { this.floor = floor; }
}
