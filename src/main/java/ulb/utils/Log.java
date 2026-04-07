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
    private final String className;
    private static final Path LOG_FILE = Path.of("logs", "bugemon.log");
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Log(Class<?> clazz) {
        this.className = clazz.getSimpleName();
    }

    public void log(String message) {
        write("INFO", message, null);
    }

    public void warn(String message) {
        write("WARN", message, null);
    }

    public void error(String message, Throwable error) {
        write("ERROR", message, error);
    }

    private synchronized void write(String level, String message, Throwable error) {
        try {
            Files.createDirectories(LOG_FILE.getParent());
            String line = String.format("%s | %s | [%s] | %s%n",
                    LocalDateTime.now().format(TIMESTAMP),
                    level,
                    className,
                    message
            );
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
