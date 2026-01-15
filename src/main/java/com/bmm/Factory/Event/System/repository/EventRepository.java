package com.bmm.Factory.Event.System.repository;

//package com.bmm.factoryeventsystem.repository;

import com.bmm.Factory.Event.System.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Event entity with custom queries for statistics.
 */
@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    /**
     * Find event by eventId for deduplication check.
     */
    Optional<Event> findByEventId(String eventId);

    /**
     * Find all events for a machine within a time window.
     * Start is inclusive, end is exclusive.
     */
    @Query("SELECT e FROM Event e WHERE e.machineId = :machineId " +
            "AND e.eventTime >= :start AND e.eventTime < :end")
    List<Event> findByMachineIdAndTimeRange(
            @Param("machineId") String machineId,
            @Param("start") Instant start,
            @Param("end") Instant end
    );

    /**
     * Count events for a machine within time range.
     */
    @Query("SELECT COUNT(e) FROM Event e WHERE e.machineId = :machineId " +
            "AND e.eventTime >= :start AND e.eventTime < :end")
    long countByMachineIdAndTimeRange(
            @Param("machineId") String machineId,
            @Param("start") Instant start,
            @Param("end") Instant end
    );

    /**
     * Sum defects for a machine within time range (excluding defectCount = -1).
     */
    @Query("SELECT COALESCE(SUM(e.defectCount), 0) FROM Event e " +
            "WHERE e.machineId = :machineId " +
            "AND e.eventTime >= :start AND e.eventTime < :end " +
            "AND e.defectCount >= 0")
    long sumDefectsByMachineIdAndTimeRange(
            @Param("machineId") String machineId,
            @Param("start") Instant start,
            @Param("end") Instant end
    );

    /**
     * Get top defect lines for a factory within time range.
     */
    @Query("SELECT e.lineId, " +
            "COALESCE(SUM(CASE WHEN e.defectCount >= 0 THEN e.defectCount ELSE 0 END), 0), " +
            "COUNT(e) " +
            "FROM Event e " +
            "WHERE e.factoryId = :factoryId " +
            "AND e.eventTime >= :start AND e.eventTime < :end " +
            "AND e.lineId IS NOT NULL " +
            "GROUP BY e.lineId " +
            "ORDER BY SUM(CASE WHEN e.defectCount >= 0 THEN e.defectCount ELSE 0 END) DESC")
    List<Object[]> findTopDefectLinesByFactory(
            @Param("factoryId") String factoryId,
            @Param("start") Instant start,
            @Param("end") Instant end
    );
}
