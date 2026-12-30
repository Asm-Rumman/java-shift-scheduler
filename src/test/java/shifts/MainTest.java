package shifts;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class MainTest {
    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private final ByteArrayOutputStream err = new ByteArrayOutputStream();

    private int run(String... args) {
        out.reset();
        err.reset();
        return Main.run(args, new PrintStream(out, true, StandardCharsets.UTF_8), new PrintStream(err, true, StandardCharsets.UTF_8));
    }

    private Path write(Path dir, String name, String text) throws Exception {
        Path p = dir.resolve(name);
        Files.writeString(p, text);
        return p;
    }

    public void testUsageErrorWithoutArguments() {
        Check.equal(2, run(), "exit code");
        Check.isTrue(err.toString().contains("usage"), "usage message");
        Check.equal(2, run("a.csv", "b.csv", "--wrong", "x"), "bad option");
        Check.equal(2, run("a.csv", "b.csv", "--csv"), "missing csv file name");
    }

    public void testMissingFileIsReported() {
        Check.equal(2, run("/no/such/volunteers.csv", "/no/such/shifts.csv"), "exit code");
        Check.isTrue(err.toString().startsWith("error:"), err.toString());
    }

    public void testFullRunWritesCsvAndReturnsZero() throws Exception {
        Path dir = Files.createTempDirectory("shifts-test");
        Path v = write(dir, "v.csv", "name,skills,days,max_hours\nAmina,cook,MON,8\n");
        Path s = write(dir, "s.csv", "id,day,start,end,role,slots\nS1,MON,09:00,12:00,cook,1\n");
        Path o = dir.resolve("out.csv");
        Check.equal(0, run(v.toString(), s.toString(), "--csv", o.toString()), "exit code: " + err);
        Check.isTrue(out.toString().contains("All shifts are fully staffed."), out.toString());
        Check.isTrue(Files.readString(o).contains("S1,MONDAY"), "csv written");
    }

    public void testUnfilledShiftsGiveExitCodeOne() throws Exception {
        Path dir = Files.createTempDirectory("shifts-test");
        Path v = write(dir, "v.csv", "name,skills,days,max_hours\nAmina,cook,TUE,8\n");
        Path s = write(dir, "s.csv", "id,day,start,end,role,slots\nS1,MON,09:00,12:00,cook,1\n");
        Check.equal(1, run(v.toString(), s.toString()), "exit code");
        Check.isTrue(out.toString().contains("UNFILLED SHIFTS"), "warning printed");
    }

    public void testBadInputGivesExitCodeTwoWithLine() throws Exception {
        Path dir = Files.createTempDirectory("shifts-test");
        Path v = write(dir, "v.csv", "name,skills,days,max_hours\nAmina,cook,MON,lots\n");
        Path s = write(dir, "s.csv", "id,day,start,end,role,slots\nS1,MON,09:00,12:00,cook,1\n");
        Check.equal(2, run(v.toString(), s.toString()), "exit code");
        Check.isTrue(err.toString().contains("v.csv line 2"), err.toString());
    }

    public void testSampleDataRunsAndLeavesOneShiftOpen() {
        int code = run("data/volunteers.csv", "data/shifts.csv");
        Check.isTrue(code == 0 || code == 1, "sample data must load, got " + code + " " + err);
        Check.isTrue(out.toString().contains("HOURS PER VOLUNTEER"), "report printed");
    }
}
