package shifts.io;

import shifts.model.Shift;
import shifts.model.Volunteer;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

/**
 * Reads volunteers and shifts from simple comma separated files.
 *
 * volunteers: name,skills,days,max_hours   (skills and days separated by ;)
 * shifts:     id,day,start,end,role,slots
 *
 * Blank lines and lines starting with # are ignored. Fields cannot contain commas.
 */
public final class CsvLoader {
    private CsvLoader() {
    }

    public static List<Volunteer> loadVolunteers(Path file) throws CsvFormatException, IOException {
        try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            return parseVolunteers(r, file.getFileName().toString());
        }
    }

    public static List<Shift> loadShifts(Path file) throws CsvFormatException, IOException {
        try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            return parseShifts(r, file.getFileName().toString());
        }
    }

    public static List<Volunteer> parseVolunteers(String text) throws CsvFormatException, IOException {
        return parseVolunteers(new StringReader(text), "volunteers");
    }

    public static List<Shift> parseShifts(String text) throws CsvFormatException, IOException {
        return parseShifts(new StringReader(text), "shifts");
    }

    static List<Volunteer> parseVolunteers(Reader reader, String label) throws CsvFormatException, IOException {
        List<Volunteer> out = new ArrayList<>();
        Set<String> names = new HashSet<>();
        for (Row row : rows(reader, label, "name,skills,days,max_hours", 4)) {
            String name = row.cells[0];
            if (!names.add(name.toLowerCase(Locale.ROOT))) {
                throw row.error("duplicate volunteer \"" + name + "\"");
            }
            Set<String> skills = new TreeSet<>();
            for (String s : row.cells[1].split(";")) {
                if (!s.isBlank()) {
                    skills.add(s.trim());
                }
            }
            Set<DayOfWeek> days = new TreeSet<>();
            for (String d : row.cells[2].split(";")) {
                if (!d.isBlank()) {
                    days.add(parseDay(d, row));
                }
            }
            double max;
            try {
                max = Double.parseDouble(row.cells[3]);
            } catch (NumberFormatException e) {
                throw row.error("max_hours \"" + row.cells[3] + "\" is not a number");
            }
            try {
                out.add(new Volunteer(name, skills, days, max));
            } catch (IllegalArgumentException e) {
                throw row.error(e.getMessage());
            }
        }
        return out;
    }

    static List<Shift> parseShifts(Reader reader, String label) throws CsvFormatException, IOException {
        List<Shift> out = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        for (Row row : rows(reader, label, "id,day,start,end,role,slots", 6)) {
            if (!ids.add(row.cells[0].toLowerCase(Locale.ROOT))) {
                throw row.error("duplicate shift id \"" + row.cells[0] + "\"");
            }
            DayOfWeek day = parseDay(row.cells[1], row);
            LocalTime start = parseTime(row.cells[2], row);
            LocalTime end = parseTime(row.cells[3], row);
            int slots;
            try {
                slots = Integer.parseInt(row.cells[5]);
            } catch (NumberFormatException e) {
                throw row.error("slots \"" + row.cells[5] + "\" is not a whole number");
            }
            try {
                out.add(new Shift(row.cells[0], day, start, end, row.cells[4], slots));
            } catch (IllegalArgumentException e) {
                throw row.error(e.getMessage());
            }
        }
        return out;
    }

    private static DayOfWeek parseDay(String text, Row row) throws CsvFormatException {
        String t = text.trim().toUpperCase(Locale.ROOT);
        for (DayOfWeek d : DayOfWeek.values()) {
            if (d.name().equals(t) || d.name().substring(0, 3).equals(t)) {
                return d;
            }
        }
        throw row.error("unknown day \"" + text.trim() + "\" (use MON, TUE, ... or the full name)");
    }

    private static LocalTime parseTime(String text, Row row) throws CsvFormatException {
        try {
            return LocalTime.parse(text.trim());
        } catch (DateTimeParseException e) {
            throw row.error("time \"" + text.trim() + "\" must look like 09:00");
        }
    }

    /** Splits the input into rows, checks the header and the number of columns. */
    private static List<Row> rows(Reader reader, String label, String header, int columns)
            throws CsvFormatException, IOException {
        List<Row> out = new ArrayList<>();
        boolean headerSeen = false;
        int lineNo = 0;
        try (BufferedReader br = new BufferedReader(reader)) {
            String line;
            while ((line = br.readLine()) != null) {
                lineNo++;
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                String[] cells = line.split(",", -1);
                for (int i = 0; i < cells.length; i++) {
                    cells[i] = cells[i].trim();
                }
                if (!headerSeen) {
                    headerSeen = true;
                    if (!String.join(",", cells).equalsIgnoreCase(header)) {
                        throw new CsvFormatException(label + " line " + lineNo + ": header must be \"" + header + "\"");
                    }
                    continue;
                }
                Row row = new Row(label, lineNo, cells);
                if (cells.length != columns) {
                    throw row.error("expected " + columns + " columns but found " + cells.length);
                }
                for (int i = 0; i < columns; i++) {
                    if (cells[i].isEmpty() && i != 1 && i != 2) {
                        throw row.error("column " + (i + 1) + " is empty");
                    }
                }
                out.add(row);
            }
        }
        if (!headerSeen) {
            throw new CsvFormatException(label + ": file is empty");
        }
        return out;
    }

    private static final class Row {
        final String label;
        final int line;
        final String[] cells;

        Row(String label, int line, String[] cells) {
            this.label = label;
            this.line = line;
            this.cells = cells;
        }

        CsvFormatException error(String message) {
            return new CsvFormatException(label + " line " + line + ": " + message);
        }
    }
}
