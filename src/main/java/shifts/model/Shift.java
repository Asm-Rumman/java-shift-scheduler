package shifts.model;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;

/** One block of work on a weekday that needs a number of people with a given skill. */
public final class Shift {
    private final String id;
    private final DayOfWeek day;
    private final LocalTime start;
    private final LocalTime end;
    private final String role;
    private final int slots;

    public Shift(String id, DayOfWeek day, LocalTime start, LocalTime end, String role, int slots) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("shift id is required");
        }
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("shift " + id + " must end after it starts");
        }
        if (slots < 1) {
            throw new IllegalArgumentException("shift " + id + " needs at least one slot");
        }
        if (role == null || role.isBlank()) {
            throw new IllegalArgumentException("shift " + id + " needs a role");
        }
        this.id = id.trim();
        this.day = day;
        this.start = start;
        this.end = end;
        this.role = role.trim();
        this.slots = slots;
    }

    public String id() { return id; }
    public DayOfWeek day() { return day; }
    public LocalTime start() { return start; }
    public LocalTime end() { return end; }
    public String role() { return role; }
    public int slots() { return slots; }

    /** Length of the shift in hours. */
    public double hours() {
        return Duration.between(start, end).toMinutes() / 60.0;
    }

    /** True when both shifts fall on the same day and their times overlap. */
    public boolean overlaps(Shift other) {
        return day == other.day && start.isBefore(other.end) && other.start.isBefore(end);
    }

    @Override
    public String toString() {
        return id + " " + day + " " + start + "-" + end + " " + role;
    }
}
