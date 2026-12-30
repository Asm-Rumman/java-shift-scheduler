package shifts.io;

/** Thrown when an input file cannot be read; the message names the file and line. */
public class CsvFormatException extends Exception {
    private static final long serialVersionUID = 1L;

    public CsvFormatException(String message) {
        super(message);
    }
}
