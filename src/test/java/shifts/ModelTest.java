package shifts;

import shifts.model.Shift;
import shifts.model.Volunteer;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;

public class ModelTest {
    private static Shift shift(String id, DayOfWeek d, String s, String e) {
        return new Shift(id, d, LocalTime.parse(s), LocalTime.parse(e), "cook", 1);
    }

    public void testShiftHours() {
        Check.near(2.5, shift("A", DayOfWeek.MONDAY, "09:00", "11:30").hours(), "hours");
    }

    public void testOverlapSameDay() {
        Shift a = shift("A", DayOfWeek.MONDAY, "09:00", "12:00");
        Check.isTrue(a.overlaps(shift("B", DayOfWeek.MONDAY, "11:00", "13:00")), "partial overlap");
        Check.isTrue(a.overlaps(shift("C", DayOfWeek.MONDAY, "10:00", "11:00")), "contained");
    }

    public void testBackToBackShiftsDoNotOverlap() {
        Shift a = shift("A", DayOfWeek.MONDAY, "09:00", "12:00");
        Check.isTrue(!a.overlaps(shift("B", DayOfWeek.MONDAY, "12:00", "14:00")), "touching ends");
    }

    public void testDifferentDaysNeverOverlap() {
        Shift a = shift("A", DayOfWeek.MONDAY, "09:00", "12:00");
        Check.isTrue(!a.overlaps(shift("B", DayOfWeek.TUESDAY, "09:00", "12:00")), "other day");
    }

    public void testShiftValidation() {
        Check.throwsA(IllegalArgumentException.class,
                () -> shift("A", DayOfWeek.MONDAY, "12:00", "09:00"), "end before start");
        Check.throwsA(IllegalArgumentException.class,
                () -> new Shift("A", DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(10, 0), "cook", 0), "zero slots");
        Check.throwsA(IllegalArgumentException.class,
                () -> new Shift(" ", DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(10, 0), "cook", 1), "blank id");
    }

    public void testVolunteerSkillsAreCaseInsensitive() {
        Volunteer v = new Volunteer("Amina", Set.of("Cook"), Set.of(DayOfWeek.MONDAY), 8);
        Check.isTrue(v.hasSkill("cook"), "lower case");
        Check.isTrue(!v.hasSkill("driver"), "other skill");
        Check.isTrue(v.availableOn(DayOfWeek.MONDAY) && !v.availableOn(DayOfWeek.TUESDAY), "availability");
    }

    public void testVolunteerValidation() {
        Check.throwsA(IllegalArgumentException.class,
                () -> new Volunteer("", Set.of(), Set.of(), 5), "blank name");
        Check.throwsA(IllegalArgumentException.class,
                () -> new Volunteer("Zed", Set.of(), Set.of(), 0), "zero hours");
    }
}
