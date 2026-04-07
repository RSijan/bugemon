package ulb.utils;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class Log {

    private static final Path LOG_FILE = Path.of("logs", "bugemon.log");
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private Log() {
    }

    /**
     * Logs an informational message.
     *
     * @param message the message to log
     */
    public static void log(String message) {
        write("INFO", message, null);
    }

    /**
     * Logs a warning message.
     *
     * @param message the warning details
     */
    public static void warn(String message) {
        write("WARN", message, null);
    }

    /**
     * Logs an error message.
     *
     * @param message the error description
     */
    public static void error(String message) {
        write("ERROR", message, null);
    }

    /**
     * Logs an error message along with the associated stack trace.
     *
     * @param message the error description
     * @param error   the exception or throwable to log
     */
    public static void error(String message, Throwable error) {
        write("ERROR", message, error);
    }

    /**
     * Writes a formatted log entry to the log file.
     * <p>
     * This method is synchronized to prevent concurrent modification of the log file.
     * It ensures the directory exists and appends the message with a timestamp and severity level.
     * </p>
     *
     * @param level   the severity level (e.g., INFO, WARN, ERROR)
     * @param message the message to record
     * @param error   an optional throwable whose stack trace will be appended if provided
     */
    private static synchronized void write(String level, String message, Throwable error) {
        try {
            Files.createDirectories(LOG_FILE.getParent());
            String line = String.format("%s | %s | %s%n", LocalDateTime.now().format(TIMESTAMP), level, message);
            Files.writeString(LOG_FILE, line, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            if (error != null) {
                StringWriter stackTraceBuffer = new StringWriter();
                error.printStackTrace(new PrintWriter(stackTraceBuffer));
                Files.writeString(LOG_FILE, stackTraceBuffer + System.lineSeparator(), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            }
        } catch (IOException ignored) {
            // Logging should never crash gameplay.
        }
    }
}
