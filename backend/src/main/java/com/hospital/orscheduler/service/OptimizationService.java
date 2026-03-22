package com.hospital.orscheduler.service;

import com.hospital.orscheduler.model.*;
import com.hospital.orscheduler.repository.*;
import lombok.RequiredArgsConstructor;
import org.optaplanner.core.api.solver.Solver;
import org.optaplanner.core.api.solver.SolverFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OptimizationService {

    private final SurgeryCaseRepository surgeryCaseRepository;
    private final OperatingRoomRepository operatingRoomRepository;
    private final SurgeonRepository surgeonRepository;
    private final SurgeryScheduleRepository surgeryScheduleRepository;

    public List<SurgerySchedule> optimizeDay(LocalDate date) {
        List<OperatingRoom> rooms = operatingRoomRepository.findAll();
        List<Surgeon> surgeons = surgeonRepository.findAll();
        List<SurgeryCase> cases = surgeryCaseRepository.findAll().stream()
                .filter(c -> c.getPlannedDate() != null && c.getPlannedDate().isEqual(date))
                .collect(Collectors.toList());

        List<SurgeryAssignment> assignments = cases.stream().map(sc -> SurgeryAssignment.builder()
                .caseId(sc.getCaseId())
                .procedureType(sc.getProcedureType())
                .surgeonId(sc.getSurgeonId())
                .durationMinutes((int) Math.max(30, sc.getEstimatedDurationMinutes()))
                .priority(sc.getPriority())
                .build()).toList();

        SurgeryScheduleSolution problem = SurgeryScheduleSolution.builder()
                .operatingRoomList(rooms)
                .surgeonList(surgeons)
                .assignmentList(assignments)
                .scheduleDate(date)
                .build();

        SolverFactory<SurgeryScheduleSolution> solverFactory = SolverFactory.createFromXmlResource("solver/orSchedulingSolverConfig.xml");
        Solver<SurgeryScheduleSolution> solver = solverFactory.buildSolver();
        SurgeryScheduleSolution solution = solver.solve(problem);

        LocalDateTime dayStart = date.atStartOfDay();

        List<SurgerySchedule> schedules = solution.getAssignmentList().stream()
                .filter(a -> a.getOperatingRoom() != null && a.getStartMinute() != null)
                .map(a -> SurgerySchedule.builder()
                        .caseId(a.getCaseId())
                        .orId(a.getOperatingRoom().getRoomId())
                        .startTime(dayStart.plusMinutes(a.getStartMinute()))
                        .endTime(dayStart.plusMinutes(a.getEndMinute()))
                        .assignedStaff(Collections.emptyList())
                        .equipmentAllocated(Collections.emptyList())
                        .build())
                .collect(Collectors.toList());

        surgeryScheduleRepository.deleteAll(surgeryScheduleRepository.findAll().stream()
                .filter(ss -> ss.getStartTime().toLocalDate().equals(date)).toList());

        return surgeryScheduleRepository.saveAll(schedules);
    }

}

