package shifts.service;

import shifts.model.Assignment;
import shifts.model.Shift;
import shifts.model.Volunteer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The outcome of one scheduling run. */
public final class Schedule {
    private final List<Assignment> assignments;
    private final Map<Shift, Integer> unfilled;
    private final Map<Volunteer, Double> hours;

    Schedule(List<Assignment> assignments, Map<Shift, Integer> unfilled, Map<Volunteer, Double> hours) {
        this.assignments = Collections.unmodifiableList(new ArrayList<>(assignments));
        this.unfilled = Collections.unmodifiableMap(new LinkedHashMap<>(unfilled));
        this.hours = Collections.unmodifiableMap(new LinkedHashMap<>(hours));
    }

    public List<Assignment> assignments() { return assignments; }

    /** Shifts that could not be fully staffed, with the number of missing people. */
    public Map<Shift, Integer> unfilled() { return unfilled; }

    /** Total assigned hours per volunteer, including volunteers with none. */
    public Map<Volunteer, Double> hours() { return hours; }

    public List<Volunteer> volunteersOn(Shift shift) {
        List<Volunteer> out = new ArrayList<>();
        for (Assignment a : assignments) {
            if (a.shift() == shift) {
                out.add(a.volunteer());
            }
        }
        return out;
    }

    public boolean isComplete() {
        return unfilled.isEmpty();
    }
}
