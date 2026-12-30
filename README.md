# java-shift-scheduler

A command-line volunteer shift scheduler written in plain Java 17+ (no libraries, no build tool). It reads volunteers and shifts from two CSV files, fills every shift fairly within each person's skills, weekdays and hour limit, and prints a weekly roster with a warning for any shift it could not staff.

> A learning project written for a portfolio. The sample people and shifts in `data/` are invented. It has not been used by any organisation.

## Problem it solves

Community groups, food banks and training programmes often build a weekly rota by hand: who is free on Wednesday, who can drive, who is already at their limit? Mistakes (a double booking, one person doing everything) are easy to make. This tool applies the same rules every time and shows clearly which shifts are still open.

## Features

- Volunteers with skills, available weekdays and a maximum number of hours per week
- Shifts with a weekday, start and end time, required skill and number of people needed
- Rules enforced: right skill, available that day, no overlapping shifts, never above the hour limit, nobody twice on the same shift
- Fair sharing: each slot goes to the eligible person with the fewest hours so far, and the hardest shifts are filled first so scarce skills are not wasted
- Clear report: staffing per shift (`2/2`), hours per volunteer, and a list of unfilled shifts
- Optional CSV export of the assignments for a spreadsheet
- Input errors name the file and line, for example `v.csv line 2: unknown day "FUNDAY"`
- Deterministic output: the same input always gives the same roster

## Tech stack

- Java 17 or newer (developed with JDK 21), standard library only
- Plain `javac` through a small `build.sh` script
- A tiny built-in test runner instead of JUnit, so the project builds with no downloads

## Project structure

<pre>
java-shift-scheduler/
  src/main/java/shifts/
    Main.java                  command line entry point and exit codes
    model/                     Volunteer, Shift, Assignment
    io/                        CsvLoader and CsvFormatException
    service/                   Scheduler, Schedule (result), Report
  src/test/java/shifts/
    Check.java, TestRunner.java   assertions and the test runner
    ModelTest, CsvLoaderTest, SchedulerTest, ReportTest, MainTest
  data/volunteers.csv          invented sample volunteers
  data/shifts.csv              invented sample shifts
  docs/USAGE.md                file formats and options
  docs/DESIGN.md               how the scheduler decides, and its limits
  build.sh                     build, test, run, clean
</pre>

## Setup

You need a JDK (17 or newer) with `javac` and `java` on your PATH, and a Bash shell (Linux, macOS, WSL or Git Bash on Windows).

<pre>
git clone https://github.com/Asm-Rumman/java-shift-scheduler.git
cd java-shift-scheduler
bash build.sh build
</pre>

## Usage

<pre>
bash build.sh run                                   # sample data

java -cp out/main shifts.Main volunteers.csv shifts.csv
java -cp out/main shifts.Main volunteers.csv shifts.csv --csv roster.csv
</pre>

Input files (see [docs/USAGE.md](docs/USAGE.md) for every rule):

<pre>
name,skills,days,max_hours          id,day,start,end,role,slots
Amina,cook;driver,MON;TUE;SAT,10   S1,MON,08:00,12:00,sorter,2
</pre>

Example output for the sample data (abridged):

<pre>
WEEKLY SCHEDULE

S1   MON 08:00-12:00  sorter     2/2  Bilal, Elena
S2   MON 10:00-13:00  driver     1/1  Dev
...
S8   FRI 10:00-14:00  sorter     0/1  -

HOURS PER VOLUNTEER
Amina          7.0 of 10.0
Bilal          8.0 of 8.0
...

UNFILLED SHIFTS
  S8 FRIDAY 10:00-14:00 sorter is short by 1
</pre>

Exit codes: `0` everything staffed, `1` the roster was produced but some shifts are unfilled, `2` bad command line, unreadable file or invalid input.

## Running the tests

<pre>
bash build.sh test
</pre>

This compiles everything with `-Xlint:all` and runs 34 tests: model rules (overlap, validation), CSV parsing and its error messages, the scheduler (skills, days, hour limits, double booking, fairness, scarce shifts first, determinism), the report text and CSV, and the whole program through `Main.run`, including the bundled sample data.

## Limitations and next steps

- The scheduler is greedy, not optimal. It can leave a shift open when a cleverer arrangement would fill every shift. In the sample data the Friday sorting shift stays open for this reason: the only available sorters have used their hours elsewhere. A matching or backtracking step is the natural next improvement
- One week only; there are no dates, holidays or leave
- Availability is by weekday, not by time of day
- CSV fields cannot contain commas or quotes
- No preference weighting (for example "Amina prefers mornings")
- Possible next steps: time-of-day availability, an optimal fill with augmenting paths, and an HTML roster

## License

MIT, see the LICENSE file.
