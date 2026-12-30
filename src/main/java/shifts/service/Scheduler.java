package shifts.service;

import shifts.model.Assignment;
import shifts.model.Shift;
import shifts.model.Volunteer;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Greedy scheduler. The hardest shifts (fewest eligible people per slot) go first, and each
 * slot is given to the eligible volunteer who has the fewest hours so far, so work is shared
 * evenly. A volunteer is eligible when they have the skill, are free that weekday, do not
 * overlap another assigned shift, are not already on this shift, and stay within their hour limit.
 *
 * The result is deterministic: ties are broken by name.
 */
public final class Scheduler {

    public Schedule schedule(List<Volunteer> volunteers, List<Shift> shifts) {
        Map<Volunteer, Double> hours = new LinkedHashMap<>();
        Map<Volunteer, List<Shift>> taken = new LinkedHashMap<>();
        for (Volunteer v : volunteers) {
            hours.put(v, 0.0);
            taken.put(v, new ArrayList<>());
        }

        List<Shift> order = new ArrayList<>(shifts);
        // Fewest candidates per slot first; the original order breaks ties because the sort is stable.
        order.sort(Comparator.comparingDouble(s -> (double) countCandidates(volunteers, s) / s.slots()));

        List<Assignment> assignments = new ArrayList<>();
        Map<Shift, Integer> missing = new LinkedHashMap<>();
        for (Shift shift : order) {
            int filled = 0;
            List<Volunteer> onShift = new ArrayList<>();
            for (int slot = 0; slot < shift.slots(); slot++) {
                Volunteer pick = null;
                for (Volunteer v : volunteers) {
                    if (onShift.contains(v) || !eligible(v, shift, hours.get(v), taken.get(v))) {
                        continue;
                    }
                    if (pick == null || better(v, pick, hours)) {
                        pick = v;
                    }
                }
                if (pick == null) {
                    break;
                }
                onShift.add(pick);
                taken.get(pick).add(shift);
                hours.put(pick, hours.get(pick) + shift.hours());
                assignments.add(new Assignment(shift, pick));
                filled++;
            }
            if (filled < shift.slots()) {
                missing.put(shift, shift.slots() - filled);
            }
        }
        assignments.sort(Comparator
                .comparing((Assignment a) -> a.shift().day())
                .thenComparing(a -> a.shift().start())
                .thenComparing(a -> a.shift().id())
                .thenComparing(a -> a.volunteer().name()));
        return new Schedule(assignments, missing, hours);
    }

    /** True when v is a better pick than best: fewer hours, then the name that sorts first. */
    private static boolean better(Volunteer v, Volunteer best, Map<Volunteer, Double> hours) {
        int byHours = Double.compare(hours.get(v), hours.get(best));
        if (byHours != 0) {
            return byHours < 0;
        }
        return v.name().compareToIgnoreCase(best.name()) < 0;
    }

    static boolean eligible(Volunteer v, Shift shift, double hoursSoFar, List<Shift> already) {
        if (!v.hasSkill(shift.role()) || !v.availableOn(shift.day())) {
            return false;
        }
        if (hoursSoFar + shift.hours() > v.maxHours() + 1e-9) {
            return false;
        }
        for (Shift s : already) {
            if (s.overlaps(shift)) {
                return false;
            }
        }
        return true;
    }

    private static int countCandidates(List<Volunteer> volunteers, Shift shift) {
        int n = 0;
        for (Volunteer v : volunteers) {
            if (v.hasSkill(shift.role()) && v.availableOn(shift.day()) && v.maxHours() + 1e-9 >= shift.hours()) {
                n++;
            }
        }
        return n;
    }
}
