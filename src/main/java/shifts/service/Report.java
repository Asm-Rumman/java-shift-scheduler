package shifts.service;

import shifts.model.Assignment;
import shifts.model.Shift;
import shifts.model.Volunteer;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Turns a schedule into text for the terminal or CSV for a spreadsheet. */
public final class Report {
    private Report() {
    }

    public static String text(Schedule schedule, List<Shift> shifts) {
        StringBuilder sb = new StringBuilder();
        sb.append("WEEKLY SCHEDULE\n\n");
        List<Shift> sorted = new ArrayList<>(shifts);
        sorted.sort(Comparator.comparing(Shift::day).thenComparing(Shift::start).thenComparing(Shift::id));
        for (Shift s : sorted) {
            List<Volunteer> people = schedule.volunteersOn(s);
            List<String> names = new ArrayList<>();
            for (Volunteer v : people) {
                names.add(v.name());
            }
            names.sort(String.CASE_INSENSITIVE_ORDER);
            sb.append(String.format(Locale.ROOT, "%-4s %-3s %s-%s  %-10s %d/%d  %s%n",
                    s.id(), s.day().name().substring(0, 3), s.start(), s.end(), s.role(),
                    people.size(), s.slots(), names.isEmpty() ? "-" : String.join(", ", names)));
        }
        sb.append("\nHOURS PER VOLUNTEER\n");
        for (Map.Entry<Volunteer, Double> e : schedule.hours().entrySet()) {
            sb.append(String.format(Locale.ROOT, "%-12s %5.1f of %.1f%n", e.getKey().name(), e.getValue(), e.getKey().maxHours()));
        }
        sb.append('\n');
        if (schedule.isComplete()) {
            sb.append("All shifts are fully staffed.\n");
        } else {
            sb.append("UNFILLED SHIFTS\n");
            for (Map.Entry<Shift, Integer> e : schedule.unfilled().entrySet()) {
                sb.append(String.format(Locale.ROOT, "  %s is short by %d%n", e.getKey(), e.getValue()));
            }
        }
        return sb.toString();
    }

    public static String csv(Schedule schedule) {
        StringBuilder sb = new StringBuilder("shift_id,day,start,end,role,volunteer,hours\n");
        for (Assignment a : schedule.assignments()) {
            Shift s = a.shift();
            sb.append(String.format(Locale.ROOT, "%s,%s,%s,%s,%s,%s,%.2f%n",
                    s.id(), s.day(), s.start(), s.end(), s.role(), a.volunteer().name(), s.hours()));
        }
        return sb.toString();
    }
}
