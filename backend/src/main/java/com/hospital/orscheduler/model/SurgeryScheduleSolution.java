package com.hospital.orscheduler.model;

import lombok.*;
import org.optaplanner.core.api.domain.solution.PlanningEntityCollectionProperty;
import org.optaplanner.core.api.domain.solution.PlanningSolution;
import org.optaplanner.core.api.domain.solution.PlanningScore;
import org.optaplanner.core.api.domain.solution.ProblemFactCollectionProperty;
import org.optaplanner.core.api.domain.valuerange.ValueRangeProvider;
import org.optaplanner.core.api.score.buildin.hardsoftlong.HardSoftLongScore;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;

@PlanningSolution
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SurgeryScheduleSolution {

    @ProblemFactCollectionProperty
    private List<OperatingRoom> operatingRoomList;

    @ProblemFactCollectionProperty
    private List<Surgeon> surgeonList;

    @PlanningEntityCollectionProperty
    private List<SurgeryAssignment> assignmentList;

    private LocalDate scheduleDate;

    @PlanningScore
    private HardSoftLongScore score;

    @ValueRangeProvider(id = "operatingRoomRange")
    public List<OperatingRoom> getOperatingRoomRange() {
        return operatingRoomList;
    }

    @ValueRangeProvider(id = "startTimeRange")
    public List<Integer> getStartTimeRange() {
        int start = 7 * 60;
        int end = 19 * 60;
        return IntStream.rangeClosed(start, end)
                .filter(i -> i % 15 == 0)
                .boxed()
                .toList();
    }
}