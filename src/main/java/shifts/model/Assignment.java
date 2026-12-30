package shifts.model;

/** One volunteer placed on one shift. */
public record Assignment(Shift shift, Volunteer volunteer) {
}
