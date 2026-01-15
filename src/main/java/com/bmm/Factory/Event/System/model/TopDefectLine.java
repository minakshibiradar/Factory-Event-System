package com.bmm.Factory.Event.System.model;

//package com.bmm.factoryeventsystem.model;

import lombok.Data;
//import lombok.NoArgsConstructor;

/**
 * Response object for top defect lines query.
 */
@Data

public class TopDefectLine {

    private String lineId;
    private long totalDefects;
    private long eventCount;
    private double defectsPercent;

    public TopDefectLine(String lineId, long totalDefects, long eventCount) {
        this.lineId = lineId;
        this.totalDefects = totalDefects;
        this.eventCount = eventCount;
        this.defectsPercent = eventCount > 0
                ? Math.round((totalDefects * 100.0 / eventCount) * 100.0) / 100.0
                : 0.0;
    }

    public TopDefectLine() {
    }

    public TopDefectLine(String lineId, long totalDefects, long eventCount, double defectsPercent) {
        this.lineId = lineId;
        this.totalDefects = totalDefects;
        this.eventCount = eventCount;
        this.defectsPercent = defectsPercent;
    }

    public String getLineId() {
        return lineId;
    }

    public void setLineId(String lineId) {
        this.lineId = lineId;
    }

    public long getTotalDefects() {
        return totalDefects;
    }

    public void setTotalDefects(long totalDefects) {
        this.totalDefects = totalDefects;
    }

    public long getEventCount() {
        return eventCount;
    }

    public void setEventCount(long eventCount) {
        this.eventCount = eventCount;
    }

    public double getDefectsPercent() {
        return defectsPercent;
    }

    public void setDefectsPercent(double defectsPercent) {
        this.defectsPercent = defectsPercent;
    }
}
