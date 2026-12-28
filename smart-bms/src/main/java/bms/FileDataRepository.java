package bms;

import ioc.*;
import java.io.*;
import java.nio.file.*;

@Component
public class FileDataRepository implements DataRepository {
    public void save(Reading value) {
        try {
            Files.writeString(Path.of("Reading.log"), value + System.lineSeparator(),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
