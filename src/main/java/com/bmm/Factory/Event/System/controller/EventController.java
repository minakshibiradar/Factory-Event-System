package com.bmm.Factory.Event.System.controller;

//package com.bmm.factoryeventsystem.controller;

import com.bmm.Factory.Event.System.model.BatchResponse;
import com.bmm.Factory.Event.System.model.StatsResponse;
import com.bmm.Factory.Event.System.model.TopDefectLine;
import com.bmm.Factory.Event.System.service.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * REST controller for event ingestion and statistics queries.
 */
@RestController
@RequestMapping("/")
public class EventController {

    @Autowired
    private EventService eventService;

    /**
     * Batch ingestion endpoint.
     * POST /events/batch
     */
    @PostMapping("/events/batch")
    public ResponseEntity<BatchResponse> ingestBatch(@RequestBody List<Map<String, Object>> events) {
        BatchResponse response = eventService.processBatch(events);
        return ResponseEntity.ok(response);
    }

    /**
     * Statistics query endpoint.
     * GET /stats?machineId=M-001&start=...&end=...
     */
    @GetMapping("/stats")
    public ResponseEntity<StatsResponse> getStats(
            @RequestParam String machineId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) String start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) String end) {

        Instant startTime = Instant.parse(start);
        Instant endTime = Instant.parse(end);

        StatsResponse stats = eventService.getStats(machineId, startTime, endTime);
        return ResponseEntity.ok(stats);
    }

    /**
     * Top defect lines endpoint.
     * GET /stats/top-defect-lines?factoryId=F01&from=...&to=...&limit=10
     */
    @GetMapping("/stats/top-defect-lines")
    public ResponseEntity<List<TopDefectLine>> getTopDefectLines(
            @RequestParam String factoryId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) String from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) String to,
            @RequestParam(defaultValue = "10") int limit) {

        Instant fromTime = Instant.parse(from);
        Instant toTime = Instant.parse(to);

        List<TopDefectLine> topLines = eventService.getTopDefectLines(factoryId, fromTime, toTime, limit);
        return ResponseEntity.ok(topLines);
    }
}
