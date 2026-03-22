package com.hospital.orscheduler.solver;

import com.hospital.orscheduler.model.SurgeryAssignment;
import org.optaplanner.core.api.score.buildin.hardsoftlong.HardSoftLongScore;
import org.optaplanner.core.api.score.stream.Constraint;
import org.optaplanner.core.api.score.stream.ConstraintFactory;
import org.optaplanner.core.api.score.stream.ConstraintProvider;
import org.optaplanner.core.api.score.stream.Joiners;

public class OrSchedulingConstraintProvider implements ConstraintProvider {

    public OrSchedulingConstraintProvider() {
    }

    @Override
    public Constraint[] defineConstraints(ConstraintFactory factory) {
        return new Constraint[] {
                roomSpecialtyConstraint(factory),
                roomWorkingHoursConstraint(factory),
                roomOverlapConstraint(factory),
                surgeonOverlapConstraint(factory),
                minimizePatientWaiting(factory),
                minimizeMakespan(factory)
        };
    }

    private Constraint roomSpecialtyConstraint(ConstraintFactory factory) {
        return factory.forEach(SurgeryAssignment.class)
                .filter(a -> a.getOperatingRoom() != null &&
                        !a.getOperatingRoom().getSpecialtySupported().equalsIgnoreCase("general") &&
                        !a.getOperatingRoom().getSpecialtySupported().equalsIgnoreCase(a.getProcedureType()))
                .penalizeLong("room specialty mismatch",
                        HardSoftLongScore.ONE_HARD,
                        a -> 1000);
    }

    private Constraint roomWorkingHoursConstraint(ConstraintFactory factory) {
        return factory.forEach(SurgeryAssignment.class)
                .filter(a -> a.getOperatingRoom() != null && a.getStartMinute() != null)
                .filter(a -> {
                    int start = a.getStartMinute();
                    int end = a.getEndMinute();

                    int roomStart =
                            a.getOperatingRoom().getWorkingHoursStart().getHour() * 60 +
                            a.getOperatingRoom().getWorkingHoursStart().getMinute();

                    int roomEnd =
                            a.getOperatingRoom().getWorkingHoursEnd().getHour() * 60 +
                            a.getOperatingRoom().getWorkingHoursEnd().getMinute();

                    return start < roomStart || end > roomEnd;
                })
                .penalizeLong("room working hours",
                        HardSoftLongScore.ONE_HARD,
                        a -> 1000);
    }

    private Constraint roomOverlapConstraint(ConstraintFactory factory) {
        return factory.forEachUniquePair(SurgeryAssignment.class,
                        Joiners.equal(SurgeryAssignment::getOperatingRoom))
                .filter((a, b) ->
                        a.getStartMinute() != null &&
                        b.getStartMinute() != null &&
                        a.getStartMinute() < b.getEndMinute() &&
                        b.getStartMinute() < a.getEndMinute())
                .penalizeLong("room overlap",
                        HardSoftLongScore.ONE_HARD,
                        (a, b) -> 1);
    }

    private Constraint surgeonOverlapConstraint(ConstraintFactory factory) {
        return factory.forEachUniquePair(SurgeryAssignment.class,
                        Joiners.equal(SurgeryAssignment::getSurgeonId))
                .filter((a, b) ->
                        a.getStartMinute() != null &&
                        b.getStartMinute() != null &&
                        a.getStartMinute() < b.getEndMinute() &&
                        b.getStartMinute() < a.getEndMinute())
                .penalizeLong("surgeon overlap",
                        HardSoftLongScore.ONE_HARD,
                        (a, b) -> 1);
    }

    private Constraint minimizePatientWaiting(ConstraintFactory factory) {
        return factory.forEach(SurgeryAssignment.class)
                .filter(a -> a.getStartMinute() != null)
                .penalizeLong("patient waiting",
                        HardSoftLongScore.ONE_SOFT,
                        a -> a.getStartMinute());
    }

    private Constraint minimizeMakespan(ConstraintFactory factory) {
        return factory.forEach(SurgeryAssignment.class)
                .filter(a -> a.getStartMinute() != null)
                .penalizeLong("schedule length",
                        HardSoftLongScore.ONE_SOFT,
                        a -> a.getEndMinute());
    }
}