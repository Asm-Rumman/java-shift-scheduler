package shifts;

import shifts.io.CsvLoader;
import shifts.model.Shift;
import shifts.model.Volunteer;
import shifts.service.Report;
import shifts.service.Schedule;
import shifts.service.Scheduler;

import java.util.List;

public class ReportTest {
    private static final String VOLS = "name,skills,days,max_hours\nAmina,cook,MON,8\nBilal,driver,MON,8\n";
    private static final String SHIFTS = "id,day,start,end,role,slots\nS1,MON,09:00,12:00,cook,1\nS2,MON,09:00,12:00,driver,2\n";

    private Schedule run(List<Shift> shifts, List<Volunteer> vols) {
        return new Scheduler().schedule(vols, shifts);
    }

    public void testTextReportShowsStaffingAndWarnings() throws Exception {
        List<Volunteer> v = CsvLoader.parseVolunteers(VOLS);
        List<Shift> s = CsvLoader.parseShifts(SHIFTS);
        String text = Report.text(run(s, v), s);
        Check.isTrue(text.contains("WEEKLY SCHEDULE"), "title");
        Check.isTrue(text.contains("S1") && text.contains("1/1") && text.contains("Amina"), "S1 line: " + text);
        Check.isTrue(text.contains("1/2") && text.contains("Bilal"), "S2 is half staffed");
        Check.isTrue(text.contains("UNFILLED SHIFTS") && text.contains("short by 1"), "warning");
        Check.isTrue(text.contains("HOURS PER VOLUNTEER") && text.contains("3.0 of 8.0"), "hours table");
    }

    public void testCompleteScheduleSaysSo() throws Exception {
        List<Volunteer> v = CsvLoader.parseVolunteers(VOLS);
        List<Shift> s = CsvLoader.parseShifts("id,day,start,end,role,slots\nS1,MON,09:00,12:00,cook,1\n");
        String text = Report.text(run(s, v), s);
        Check.isTrue(text.contains("All shifts are fully staffed."), text);
        Check.isTrue(!text.contains("UNFILLED"), "no warning");
    }

    public void testCsvOutput() throws Exception {
        List<Volunteer> v = CsvLoader.parseVolunteers(VOLS);
        List<Shift> s = CsvLoader.parseShifts(SHIFTS);
        String csv = Report.csv(run(s, v));
        String[] lines = csv.trim().split("\\R");
        Check.equal("shift_id,day,start,end,role,volunteer,hours", lines[0], "header");
        Check.equal(2, lines.length - 1, "one row per assignment (S2 has only one driver)");
        Check.isTrue(csv.contains("S1,MONDAY,09:00,12:00,cook,Amina,3.00"), csv);
    }
}
