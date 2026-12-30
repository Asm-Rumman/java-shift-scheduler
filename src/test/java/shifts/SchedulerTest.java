package shifts;

import shifts.model.Assignment;
import shifts.model.Shift;
import shifts.model.Volunteer;
import shifts.service.Schedule;
import shifts.service.Scheduler;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class SchedulerTest {
    private static Volunteer vol(String name, String skills, String days, double max) {
        Set<DayOfWeek> d = new java.util.HashSet<>();
        for (String x : days.split(";")) {
            d.add(DayOfWeek.valueOf(x));
        }
        return new Volunteer(name, Set.of(skills.split(";")), d, max);
    }

    private static Shift shift(String id, DayOfWeek day, String start, String end, String role, int slots) {
        return new Shift(id, day, LocalTime.parse(start), LocalTime.parse(end), role, slots);
    }

    public void testFillsSimpleShift() {
        List<Volunteer> v = List.of(vol("Amina", "cook", "MONDAY", 8));
        List<Shift> s = List.of(shift("S1", DayOfWeek.MONDAY, "09:00", "12:00", "cook", 1));
        Schedule result = new Scheduler().schedule(v, s);
        Check.isTrue(result.isComplete(), "complete");
        Check.equal(1, result.assignments().size(), "one assignment");
        Check.near(3.0, result.hours().get(v.get(0)), "hours");
    }

    public void testSkillAndDayMustMatch() {
        List<Volunteer> v = List.of(vol("Amina", "cook", "TUESDAY", 8), vol("Bilal", "driver", "MONDAY", 8));
        List<Shift> s = List.of(shift("S1", DayOfWeek.MONDAY, "09:00", "12:00", "cook", 1));
        Schedule result = new Scheduler().schedule(v, s);
        Check.isTrue(!result.isComplete(), "nobody is eligible");
        Check.equal(1, result.unfilled().get(s.get(0)), "missing one");
        Check.equal(0, result.assignments().size(), "no assignments");
    }

    public void testNeverExceedsMaxHours() {
        List<Volunteer> v = List.of(vol("Amina", "cook", "MONDAY;TUESDAY", 5));
        List<Shift> s = List.of(
                shift("S1", DayOfWeek.MONDAY, "09:00", "12:00", "cook", 1),
                shift("S2", DayOfWeek.TUESDAY, "09:00", "12:00", "cook", 1));
        Schedule result = new Scheduler().schedule(v, s);
        Check.equal(1, result.assignments().size(), "only one 3-hour shift fits in 5 hours");
        Check.equal(1, result.unfilled().size(), "the other stays open");
        Check.isTrue(result.hours().get(v.get(0)) <= 5.0, "within the limit");
    }

    public void testNoDoubleBookingOnOverlap() {
        List<Volunteer> v = List.of(vol("Amina", "cook", "MONDAY", 10));
        List<Shift> s = List.of(
                shift("S1", DayOfWeek.MONDAY, "09:00", "12:00", "cook", 1),
                shift("S2", DayOfWeek.MONDAY, "11:00", "13:00", "cook", 1));
        Schedule result = new Scheduler().schedule(v, s);
        Check.equal(1, result.assignments().size(), "overlapping shifts cannot both be taken");
    }

    public void testBackToBackShiftsAreAllowed() {
        List<Volunteer> v = List.of(vol("Amina", "cook", "MONDAY", 10));
        List<Shift> s = List.of(
                shift("S1", DayOfWeek.MONDAY, "09:00", "12:00", "cook", 1),
                shift("S2", DayOfWeek.MONDAY, "12:00", "15:00", "cook", 1));
        Check.isTrue(new Scheduler().schedule(v, s).isComplete(), "both fit");
    }

    public void testSamePersonNotUsedTwiceOnOneShift() {
        List<Volunteer> v = List.of(vol("Amina", "cook", "MONDAY", 10));
        List<Shift> s = List.of(shift("S1", DayOfWeek.MONDAY, "09:00", "12:00", "cook", 2));
        Schedule result = new Scheduler().schedule(v, s);
        Check.equal(1, result.assignments().size(), "one person fills one slot only");
        Check.equal(1, result.unfilled().get(s.get(0)), "second slot is open");
    }

    public void testWorkIsSharedEvenly() {
        List<Volunteer> v = List.of(vol("Amina", "cook", "MONDAY;TUESDAY", 20), vol("Bilal", "cook", "MONDAY;TUESDAY", 20));
        List<Shift> s = List.of(
                shift("S1", DayOfWeek.MONDAY, "09:00", "12:00", "cook", 1),
                shift("S2", DayOfWeek.TUESDAY, "09:00", "12:00", "cook", 1));
        Schedule result = new Scheduler().schedule(v, s);
        Check.near(3.0, result.hours().get(v.get(0)), "Amina");
        Check.near(3.0, result.hours().get(v.get(1)), "Bilal");
    }

    public void testScarceShiftIsStaffedFirst() {
        // Only Amina can drive; Bilal can drive or cook. Cooking first would be fine,
        // but the driving shift must not be starved because Amina took the cooking slot.
        List<Volunteer> v = List.of(vol("Amina", "cook;driver", "MONDAY", 4), vol("Bilal", "cook", "MONDAY", 4));
        List<Shift> s = List.of(
                shift("COOK", DayOfWeek.MONDAY, "09:00", "13:00", "cook", 1),
                shift("DRIVE", DayOfWeek.MONDAY, "09:00", "13:00", "driver", 1));
        Schedule result = new Scheduler().schedule(v, s);
        Check.isTrue(result.isComplete(), "both staffed: " + result.unfilled());
        for (Assignment a : result.assignments()) {
            if (a.shift().id().equals("DRIVE")) {
                Check.equal("Amina", a.volunteer().name(), "only Amina can drive");
            }
        }
    }

    public void testResultIsDeterministicAndSorted() {
        List<Volunteer> v = List.of(vol("Zed", "cook", "MONDAY;TUESDAY", 20), vol("Amy", "cook", "MONDAY;TUESDAY", 20));
        List<Shift> s = List.of(
                shift("A", DayOfWeek.MONDAY, "09:00", "10:00", "cook", 1),
                shift("B", DayOfWeek.TUESDAY, "09:00", "10:00", "cook", 1));
        Schedule one = new Scheduler().schedule(v, s);
        Schedule two = new Scheduler().schedule(v, s);
        List<String> first = new ArrayList<>();
        List<String> second = new ArrayList<>();
        for (Assignment a : one.assignments()) first.add(a.shift().id() + a.volunteer().name());
        for (Assignment a : two.assignments()) second.add(a.shift().id() + a.volunteer().name());
        Check.equal(first, second, "same input, same output");
        Check.equal("A", one.assignments().get(0).shift().id(), "Monday shift comes first");
        Check.equal("Amy", one.assignments().get(0).volunteer().name(), "tie goes to the name that sorts first");
        Check.equal("Zed", one.assignments().get(1).volunteer().name(), "second shift goes to the person with fewer hours");
    }

    public void testEmptyInputs() {
        Schedule result = new Scheduler().schedule(List.of(), List.of());
        Check.isTrue(result.isComplete() && result.assignments().isEmpty(), "nothing to do");
    }
}
