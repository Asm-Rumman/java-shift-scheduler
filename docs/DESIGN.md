# Design notes

## Why a greedy scheduler

The rules are easy to state and check, and a greedy pass is easy to explain to the people who use the roster. The scheduler does two things to make greedy work reasonably well:

1. **Hardest shifts first.** Each shift gets a score: the number of people who could ever do it (right skill, free that weekday, enough hours) divided by the number of slots. Shifts with the lowest score are staffed first, so a rare skill is not used up on an easy shift. The sort is stable, so the file order breaks ties.
2. **Least hours first.** For each slot the scheduler picks, among the people who are still eligible, the one with the fewest hours assigned so far. A tie goes to the name that sorts first, which keeps the result deterministic.

## Eligibility

A volunteer can take a shift when all of these hold:

- they have the skill named by the shift
- they are available on that weekday
- the shift fits in their remaining hours (a small tolerance avoids floating point surprises)
- it does not overlap a shift they already have (back-to-back shifts are fine)
- they are not already on this shift

## Known limit

Greedy choices cannot be undone. When two shifts compete for the same last person, the order decides who is left without help. The sample data shows it: the Friday sorting shift stays open. A bipartite matching with augmenting paths would find a full roster whenever one exists; that is listed as a next step in the README.

## Structure

- `model` holds plain immutable objects with validation in the constructors.
- `io` turns text into model objects and reports errors with file name and line number.
- `service` has the algorithm (`Scheduler`), its result (`Schedule`) and the output formatting (`Report`).
- `Main.run` takes streams and returns an exit code, so tests call it directly without starting a process.

## Tests without JUnit

`TestRunner` finds every public method starting with `test` in the listed classes, runs it, prints PASS or FAIL and exits with code 1 if anything failed. `Check` has the few assertions needed. This keeps `bash build.sh test` free of downloads.
