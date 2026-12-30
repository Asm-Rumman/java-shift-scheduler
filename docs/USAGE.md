# Usage

## Command

<pre>
java -cp out/main shifts.Main VOLUNTEERS.csv SHIFTS.csv [--csv OUTPUT.csv]
</pre>

Build first with `bash build.sh build`. `bash build.sh run` runs the bundled sample data.

## volunteers.csv

Header line (exact): `name,skills,days,max_hours`

| Column | Meaning |
|--------|---------|
| name | unique, compared without regard to case |
| skills | one or more skills separated by `;`, for example `cook;driver` |
| days | weekdays separated by `;`, as `MON` to `SUN` or the full English name |
| max_hours | the most hours this person can work in the week (decimals allowed) |

## shifts.csv

Header line (exact): `id,day,start,end,role,slots`

| Column | Meaning |
|--------|---------|
| id | unique shift name, for example `S1` |
| day | `MON` to `SUN` or the full English name |
| start, end | 24-hour times such as `09:00`; end must be after start |
| role | the skill a volunteer needs (compared without regard to case) |
| slots | how many different people are needed, at least 1 |

Blank lines and lines starting with `#` are ignored in both files. Fields cannot contain commas.

## Output

The report lists every shift with `assigned/needed` and the names, then the hours per volunteer, then any unfilled shifts. With `--csv` a second file is written with one row per assignment: `shift_id,day,start,end,role,volunteer,hours`.

## Exit codes

| Code | Meaning |
|------|---------|
| 0 | all shifts fully staffed |
| 1 | roster printed, but at least one shift is short |
| 2 | wrong arguments, a file could not be read, or the input is invalid |
