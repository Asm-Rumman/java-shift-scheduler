package shifts;

import shifts.io.CsvFormatException;
import shifts.io.CsvLoader;
import shifts.model.Shift;
import shifts.model.Volunteer;
import shifts.service.Report;
import shifts.service.Schedule;
import shifts.service.Scheduler;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Command line entry point: java shifts.Main volunteers.csv shifts.csv [--csv out.csv] */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        System.exit(run(args, System.out, System.err));
    }

    /** Runs the program and returns the exit code: 0 ok, 1 unfilled shifts, 2 bad input. */
    public static int run(String[] args, PrintStream out, PrintStream err) {
        if (args.length < 2 || args.length == 3 || args.length > 4
                || (args.length == 4 && !args[2].equals("--csv"))) {
            err.println("usage: java shifts.Main <volunteers.csv> <shifts.csv> [--csv <output.csv>]");
            return 2;
        }
        try {
            List<Volunteer> volunteers = CsvLoader.loadVolunteers(Path.of(args[0]));
            List<Shift> shifts = CsvLoader.loadShifts(Path.of(args[1]));
            if (volunteers.isEmpty() || shifts.isEmpty()) {
                err.println("error: both files need at least one data row");
                return 2;
            }
            Schedule schedule = new Scheduler().schedule(volunteers, shifts);
            out.print(Report.text(schedule, shifts));
            if (args.length == 4) {
                Files.writeString(Path.of(args[3]), Report.csv(schedule), StandardCharsets.UTF_8);
                out.println("Wrote " + args[3]);
            }
            return schedule.isComplete() ? 0 : 1;
        } catch (CsvFormatException e) {
            err.println("error: " + e.getMessage());
            return 2;
        } catch (IOException e) {
            err.println("error: cannot read or write a file: " + e.getMessage());
            return 2;
        }
    }
}
