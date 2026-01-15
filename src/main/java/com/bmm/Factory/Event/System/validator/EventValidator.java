package com.bmm.Factory.Event.System.validator;

//package com.bmm.factoryeventsystem.validator;

import com.bmm.Factory.Event.System.model.Event;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Validator for event data based on business rules.
 */
@Component
public class EventValidator {

    private static final long MAX_DURATION_MS = 6 * 60 * 60 * 1000; // 6 hours in ms
    private static final long MAX_FUTURE_MINUTES = 15;

    /**
     * Validates an event according to business rules.
     *
     * @param event The event to validate
     * @return null if valid, or a rejection reason if invalid
     */
    public String validate(Event event) {
        // Validate duration
        if (event.getDurationMs() == null) {
            return "MISSING_DURATION";
        }
        if (event.getDurationMs() < 0) {
            return "INVALID_DURATION";
        }
        if (event.getDurationMs() > MAX_DURATION_MS) {
            return "INVALID_DURATION";
        }

        // Validate eventTime is not too far in the future
        if (event.getEventTime() == null) {
            return "MISSING_EVENT_TIME";
        }

        Instant now = Instant.now();
        Instant maxAllowedTime = now.plus(MAX_FUTURE_MINUTES, ChronoUnit.MINUTES);

        if (event.getEventTime().isAfter(maxAllowedTime)) {
            return "FUTURE_EVENT_TIME";
        }

        // Validate required fields
        if (event.getEventId() == null || event.getEventId().trim().isEmpty()) {
            return "MISSING_EVENT_ID";
        }
        if (event.getMachineId() == null || event.getMachineId().trim().isEmpty()) {
            return "MISSING_MACHINE_ID";
        }
        if (event.getDefectCount() == null) {
            return "MISSING_DEFECT_COUNT";
        }

        return null; // Valid
    }
}
