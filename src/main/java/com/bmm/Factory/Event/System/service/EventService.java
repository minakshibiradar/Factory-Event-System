package com.bmm.Factory.Event.System.service;

//package com.bmm.factoryeventsystem.service;

import com.bmm.Factory.Event.System.model.*;
import com.bmm.Factory.Event.System.repository.EventRepository;
import com.bmm.Factory.Event.System.validator.EventValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service layer handling business logic for event processing.
 * Thread-safe with synchronized methods and database constraints.
 */
@Service
public class EventService {

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private EventValidator eventValidator;

    /**
     * Process a batch of events with deduplication, validation, and updates.
     * Thread-safe via synchronized method and database unique constraints.
     */
    @Transactional
    public synchronized BatchResponse processBatch(List<Map<String, Object>> eventMaps) {
        BatchResponse response = new BatchResponse();
        List<Event> eventsToSave = new ArrayList<>();

        for (Map<String, Object> eventMap : eventMaps) {
            try {
                Event event = mapToEvent(eventMap);

                // Validate event
                String validationError = eventValidator.validate(event);
                if (validationError != null) {
                    response.setRejected(response.getRejected() + 1);
                    response.addRejection(new Rejection(event.getEventId(), validationError));
                    continue;
                }

                // Set receivedTime to now (ignore any provided value)
                event.setReceivedTime(Instant.now());
                event.setPayloadHash(event.calculatePayloadHash());

                // Check for existing event
                Optional<Event> existingOpt = eventRepository.findByEventId(event.getEventId());

                if (existingOpt.isPresent()) {
                    Event existing = existingOpt.get();

                    // Compare payload hash
                    if (existing.getPayloadHash().equals(event.getPayloadHash())) {
                        // Identical duplicate - dedupe
                        response.setDeduped(response.getDeduped() + 1);
                    } else {
                        // Different payload - check receivedTime to decide update
                        if (event.getReceivedTime().isAfter(existing.getReceivedTime())) {
                            // Newer receivedTime - update
                            existing.setEventTime(event.getEventTime());
                            existing.setMachineId(event.getMachineId());
                            existing.setDurationMs(event.getDurationMs());
                            existing.setDefectCount(event.getDefectCount());
                            existing.setLineId(event.getLineId());
                            existing.setFactoryId(event.getFactoryId());
                            existing.setReceivedTime(event.getReceivedTime());
                            existing.setPayloadHash(event.getPayloadHash());
                            eventsToSave.add(existing);
                            response.setUpdated(response.getUpdated() + 1);
                        } else {
                            // Older receivedTime - ignore (treat as dedupe)
                            response.setDeduped(response.getDeduped() + 1);
                        }
                    }
                } else {
                    // New event - accept
                    eventsToSave.add(event);
                    response.setAccepted(response.getAccepted() + 1);
                }

            } catch (Exception e) {
                response.setRejected(response.getRejected() + 1);
                String eventId = eventMap.get("eventId") != null ?
                        eventMap.get("eventId").toString() : "UNKNOWN";
                response.addRejection(new Rejection(eventId, "PARSE_ERROR"));
            }
        }

        // Batch save all events
        if (!eventsToSave.isEmpty()) {
            eventRepository.saveAll(eventsToSave);
        }

        return response;
    }

    /**
     * Get statistics for a machine within a time range.
     */
    @Transactional(readOnly = true)
    public StatsResponse getStats(String machineId, Instant start, Instant end) {
        long eventsCount = eventRepository.countByMachineIdAndTimeRange(machineId, start, end);
        long defectsCount = eventRepository.sumDefectsByMachineIdAndTimeRange(machineId, start, end);

        // Calculate window hours
        double windowHours = Duration.between(start, end).getSeconds() / 3600.0;

        // Calculate average defect rate
        double avgDefectRate = windowHours > 0 ? defectsCount / windowHours : 0.0;
        avgDefectRate = Math.round(avgDefectRate * 10.0) / 10.0; // Round to 1 decimal

        // Determine status
        String status = avgDefectRate < 2.0 ? "Healthy" : "Warning";

        return new StatsResponse(
                machineId,
                start.toString(),
                end.toString(),
                eventsCount,
                defectsCount,
                avgDefectRate,
                status
        );
    }

    /**
     * Get top defect lines for a factory.
     */
    @Transactional(readOnly = true)
    public List<TopDefectLine> getTopDefectLines(String factoryId, Instant from,
                                                 Instant to, int limit) {
        List<Object[]> results = eventRepository.findTopDefectLinesByFactory(factoryId, from, to);

        return results.stream()
                .limit(limit)
                .map(row -> new TopDefectLine(
                        (String) row[0],
                        ((Number) row[1]).longValue(),
                        ((Number) row[2]).longValue()
                ))
                .collect(Collectors.toList());
    }

    /**
     * Helper method to convert Map to Event entity.
     */
    private Event mapToEvent(Map<String, Object> map) {
        Event event = new Event();
        event.setEventId((String) map.get("eventId"));
        event.setEventTime(Instant.parse((String) map.get("eventTime")));

        // receivedTime in payload is ignored - we set it to now()
        if (map.containsKey("receivedTime")) {
            // Validate it's parseable but don't use it
            Instant.parse((String) map.get("receivedTime"));
        }

        event.setMachineId((String) map.get("machineId"));
        event.setDurationMs(((Number) map.get("durationMs")).longValue());
        event.setDefectCount(((Number) map.get("defectCount")).intValue());

        // Optional fields
        if (map.containsKey("lineId")) {
            event.setLineId((String) map.get("lineId"));
        }
        if (map.containsKey("factoryId")) {
            event.setFactoryId((String) map.get("factoryId"));
        }

        return event;
    }
}
