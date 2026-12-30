package shifts;

import shifts.io.CsvFormatException;
import shifts.io.CsvLoader;
import shifts.model.Shift;
import shifts.model.Volunteer;

import java.time.DayOfWeek;
import java.util.List;

public class CsvLoaderTest {
    private static final String V_HEADER = "name,skills,days,max_hours\n";
    private static final String S_HEADER = "id,day,start,end,role,slots\n";

    public void testParsesVolunteers() throws Exception {
        List<Volunteer> list = CsvLoader.parseVolunteers("# comment\n" + V_HEADER
                + "Amina,cook;driver,MON;Wednesday,10\n\nBilal,sorter,fri,7.5\n");
        Check.equal(2, list.size(), "count");
        Volunteer a = list.get(0);
        Check.equal("Amina", a.name(), "name");
        Check.isTrue(a.hasSkill("driver") && a.hasSkill("cook"), "skills");
        Check.isTrue(a.availableOn(DayOfWeek.MONDAY) && a.availableOn(DayOfWeek.WEDNESDAY), "days");
        Check.near(7.5, list.get(1).maxHours(), "decimal hours");
    }

    public void testParsesShifts() throws Exception {
        List<Shift> list = CsvLoader.parseShifts(S_HEADER + "S1,MON,08:00,12:00,sorter,2\n");
        Check.equal(1, list.size(), "count");
        Shift s = list.get(0);
        Check.equal("S1", s.id(), "id");
        Check.near(4.0, s.hours(), "hours");
        Check.equal(2, s.slots(), "slots");
    }

    public void testWrongHeaderIsRejected() {
        CsvFormatException e = Check.throwsA(CsvFormatException.class,
                () -> CsvLoader.parseVolunteers("name,skill,days,max\nA,b,MON,5\n"), "bad header");
        Check.isTrue(e.getMessage().contains("header"), "message mentions header: " + e.getMessage());
    }

    public void testEmptyInputIsRejected() {
        Check.throwsA(CsvFormatException.class, () -> CsvLoader.parseShifts("\n# nothing\n"), "empty");
    }

    public void testErrorsNameTheLine() {
        CsvFormatException e = Check.throwsA(CsvFormatException.class,
                () -> CsvLoader.parseShifts(S_HEADER + "S1,MON,08:00,12:00,sorter,1\nS2,FUNDAY,08:00,12:00,sorter,1\n"), "bad day");
        Check.isTrue(e.getMessage().contains("line 3") && e.getMessage().contains("FUNDAY"), e.getMessage());
    }

    public void testBadNumbersAndTimes() {
        Check.throwsA(CsvFormatException.class,
                () -> CsvLoader.parseVolunteers(V_HEADER + "A,cook,MON,lots\n"), "hours not a number");
        Check.throwsA(CsvFormatException.class,
                () -> CsvLoader.parseShifts(S_HEADER + "S1,MON,8am,12:00,sorter,1\n"), "bad time");
        Check.throwsA(CsvFormatException.class,
                () -> CsvLoader.parseShifts(S_HEADER + "S1,MON,08:00,12:00,sorter,two\n"), "bad slots");
        Check.throwsA(CsvFormatException.class,
                () -> CsvLoader.parseShifts(S_HEADER + "S1,MON,12:00,08:00,sorter,1\n"), "end before start");
    }

    public void testWrongColumnCountAndEmptyRequiredField() {
        Check.throwsA(CsvFormatException.class,
                () -> CsvLoader.parseShifts(S_HEADER + "S1,MON,08:00,12:00,sorter\n"), "missing column");
        Check.throwsA(CsvFormatException.class,
                () -> CsvLoader.parseShifts(S_HEADER + "S1,MON,08:00,12:00,,1\n"), "empty role");
    }

    public void testDuplicatesAreRejected() {
        Check.throwsA(CsvFormatException.class,
                () -> CsvLoader.parseVolunteers(V_HEADER + "Amina,cook,MON,5\namina,cook,TUE,5\n"), "duplicate volunteer");
        Check.throwsA(CsvFormatException.class,
                () -> CsvLoader.parseShifts(S_HEADER + "S1,MON,08:00,09:00,a,1\ns1,TUE,08:00,09:00,a,1\n"), "duplicate shift");
    }
}
