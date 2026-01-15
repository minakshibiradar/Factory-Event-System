package com.bmm.Factory.Event.System.model;

//package com.bmm.factoryeventsystem.model;
//
//import lombok.AllArgsConstructor;
//import lombok.Data;
//import lombok.NoArgsConstructor;
//
///**
// * Response object for machine statistics query.
// */
//@Data
//@NoArgsConstructor
//@AllArgsConstructor
public class StatsResponse {

    private String machineId;
    private String start;
    private String end;
    private long eventsCount;
    private long defectsCount;
    private double avgDefectRate;
    private String status;

    public StatsResponse() {
    }

    public StatsResponse(String machineId, String start, String end, long eventsCount, long defectsCount, double avgDefectRate, String status) {
        this.machineId = machineId;
        this.start = start;
        this.end = end;
        this.eventsCount = eventsCount;
        this.defectsCount = defectsCount;
        this.avgDefectRate = avgDefectRate;
        this.status = status;
    }

    public String getMachineId() {
        return machineId;
    }

    public void setMachineId(String machineId) {
        this.machineId = machineId;
    }

    public String getStart() {
        return start;
    }

    public void setStart(String start) {
        this.start = start;
    }

    public String getEnd() {
        return end;
    }

    public void setEnd(String end) {
        this.end = end;
    }

    public long getEventsCount() {
        return eventsCount;
    }

    public void setEventsCount(long eventsCount) {
        this.eventsCount = eventsCount;
    }

    public long getDefectsCount() {
        return defectsCount;
    }

    public void setDefectsCount(long defectsCount) {
        this.defectsCount = defectsCount;
    }

    public double getAvgDefectRate() {
        return avgDefectRate;
    }

    public void setAvgDefectRate(double avgDefectRate) {
        this.avgDefectRate = avgDefectRate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
