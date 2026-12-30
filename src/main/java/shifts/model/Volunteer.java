package shifts.model;

import java.time.DayOfWeek;
import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;

/** A person who can be scheduled: skills, available weekdays and a weekly hour limit. */
public final class Volunteer {
    private final String name;
    private final Set<String> skills;
    private final Set<DayOfWeek> days;
    private final double maxHours;

    public Volunteer(String name, Set<String> skills, Set<DayOfWeek> days, double maxHours) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("volunteer name is required");
        }
        if (maxHours <= 0) {
            throw new IllegalArgumentException("max hours must be above zero for " + name);
        }
        this.name = name.trim();
        this.skills = Collections.unmodifiableSet(new TreeSet<>(skills));
        this.days = Collections.unmodifiableSet(new TreeSet<>(days));
        this.maxHours = maxHours;
    }

    public String name() { return name; }
    public Set<String> skills() { return skills; }
    public Set<DayOfWeek> days() { return days; }
    public double maxHours() { return maxHours; }

    /** True when the volunteer has the skill (compared without regard to case). */
    public boolean hasSkill(String role) {
        for (String s : skills) {
            if (s.equalsIgnoreCase(role)) {
                return true;
            }
        }
        return false;
    }

    public boolean availableOn(DayOfWeek day) {
        return days.contains(day);
    }

    @Override
    public String toString() {
        return name;
    }
}
