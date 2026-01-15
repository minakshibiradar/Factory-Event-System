package com.bmm.Factory.Event.System.model;

//package com.bmm.factoryeventsystem.model;

import jakarta.persistence.*;
//import lombok.AllArgsConstructor;
//import lombok.Data;
//import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Objects;

/**
 * Entity representing a machine event.
 * Stores event data with deduplication support via eventId.
 */
@Entity
@Table(name = "events", indexes = {
        @Index(name = "idx_event_id", columnList = "eventId", unique = true),
        @Index(name = "idx_machine_time", columnList = "machineId, eventTime"),
        @Index(name = "idx_event_time", columnList = "eventTime")
})
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String eventId;

    @Column(nullable = false)
    private Instant eventTime;

    @Column(nullable = false)
    private Instant receivedTime;

    @Column(nullable = false, length = 100)
    private String machineId;

    @Column(nullable = false)
    private Long durationMs;

    @Column(nullable = false)
    private Integer defectCount;

    @Column(length = 100)
    private String lineId;

    @Column(length = 100)
    private String factoryId;

    // Payload hash for detecting updates (same eventId, different data)
    @Column(nullable = false)
    private Integer payloadHash;

    // Constructor for creating new events
    public Event(String eventId, Instant eventTime, Instant receivedTime,
                 String machineId, Long durationMs, Integer defectCount) {
        this.eventId = eventId;
        this.eventTime = eventTime;
        this.receivedTime = receivedTime;
        this.machineId = machineId;
        this.durationMs = durationMs;
        this.defectCount = defectCount;
        this.payloadHash = calculatePayloadHash();
    }

    /**
     * Calculate hash of the payload for change detection.
     * Used to detect if event with same eventId has different data.
     */
    public Integer calculatePayloadHash() {
        return Objects.hash(eventTime, machineId, durationMs, defectCount, lineId, factoryId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Event event = (Event) o;
        return Objects.equals(eventId, event.eventId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(eventId);
    }

    public Event() {

    }

    public Event(Long id, String eventId, Instant eventTime, Instant receivedTime, String machineId, Long durationMs, Integer defectCount, String lineId, String factoryId, Integer payloadHash) {
        this.id = id;
        this.eventId = eventId;
        this.eventTime = eventTime;
        this.receivedTime = receivedTime;
        this.machineId = machineId;
        this.durationMs = durationMs;
        this.defectCount = defectCount;
        this.lineId = lineId;
        this.factoryId = factoryId;
        this.payloadHash = payloadHash;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public Instant getEventTime() {
        return eventTime;
    }

    public void setEventTime(Instant eventTime) {
        this.eventTime = eventTime;
    }

    public Instant getReceivedTime() {
        return receivedTime;
    }

    public void setReceivedTime(Instant receivedTime) {
        this.receivedTime = receivedTime;
    }

    public String getMachineId() {
        return machineId;
    }

    public void setMachineId(String machineId) {
        this.machineId = machineId;
    }

    public Long getDurationMs() {
        return durationMs;
    }

    public void setDurationMs(Long durationMs) {
        this.durationMs = durationMs;
    }

    public Integer getDefectCount() {
        return defectCount;
    }

    public void setDefectCount(Integer defectCount) {
        this.defectCount = defectCount;
    }

    public String getLineId() {
        return lineId;
    }

    public void setLineId(String lineId) {
        this.lineId = lineId;
    }

    public String getFactoryId() {
        return factoryId;
    }

    public void setFactoryId(String factoryId) {
        this.factoryId = factoryId;
    }

    public Integer getPayloadHash() {
        return payloadHash;
    }

    public void setPayloadHash(Integer payloadHash) {
        this.payloadHash = payloadHash;
    }
}
