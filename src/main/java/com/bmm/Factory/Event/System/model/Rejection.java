package com.bmm.Factory.Event.System.model;

//package com.bmm.factoryeventsystem.model;

//import lombok.AllArgsConstructor;
//import lombok.Data;
//import lombok.NoArgsConstructor;

/**
 * Represents a rejected event with reason.
 */
//@Data
//@NoArgsConstructor
//@AllArgsConstructor
public class Rejection {

    private String eventId;
    private String reason;

    public Rejection() {
    }

    public Rejection(String eventId, String reason) {
        this.eventId = eventId;
        this.reason = reason;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}