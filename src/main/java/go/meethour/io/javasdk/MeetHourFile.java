package go.meethour.io.javasdk;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/**
 * A file to upload in a {@code multipart/form-data} request, such as the webinar registration
 * {@code banner} or the {@code file} of {@code uploadRegistrationMedia}.
 *
 * <p>File fields also accept a {@link Path}, a {@link File}, a {@code byte[]} or an {@link InputStream}
 * directly; use this class to set the file name or content type yourself. The content is read into
 * memory, so the request can be sent again after an automatic token refresh.
 */
public final class MeetHourFile {
    private static final String DEFAULT_TYPE = "application/octet-stream";

    private final String filename;
    private final String contentType;
    private final byte[] content;

    private MeetHourFile(String filename, String contentType, byte[] content) {
        this.filename = filename == null || filename.isBlank() ? "file" : filename;
        this.contentType = contentType == null || contentType.isBlank() ? guessType(this.filename) : contentType;
        this.content = Objects.requireNonNull(content, "content");
    }

    /** Reads a file from disk; name and content type come from the path. */
    public static MeetHourFile of(Path path) {
        try {
            String name = path.getFileName() == null ? "file" : path.getFileName().toString();
            String type = Files.probeContentType(path);
            return new MeetHourFile(name, type, Files.readAllBytes(path));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + path, e);
        }
    }

    public static MeetHourFile of(File file) {
        return of(file.toPath());
    }

    public static MeetHourFile of(byte[] content, String filename) {
        return new MeetHourFile(filename, null, content.clone());
    }

    public static MeetHourFile of(byte[] content, String filename, String contentType) {
        return new MeetHourFile(filename, contentType, content.clone());
    }

    /** Reads the stream to its end (it is not closed). */
    public static MeetHourFile of(InputStream stream, String filename) {
        return of(stream, filename, null);
    }

    public static MeetHourFile of(InputStream stream, String filename, String contentType) {
        try {
            return new MeetHourFile(filename, contentType, stream.readAllBytes());
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + filename, e);
        }
    }

    /** Wraps a value given for a file field, or returns null when it is not a file. */
    static MeetHourFile from(Object value) {
        if (value instanceof MeetHourFile) {
            return (MeetHourFile) value;
        }
        if (value instanceof Path) {
            return of((Path) value);
        }
        if (value instanceof File) {
            return of((File) value);
        }
        if (value instanceof byte[]) {
            return of((byte[]) value, "file");
        }
        if (value instanceof InputStream) {
            return of((InputStream) value, "file");
        }
        return null;
    }

    private static String guessType(String name) {
        String type = URLConnection.guessContentTypeFromName(name);
        return type == null ? DEFAULT_TYPE : type;
    }

    public String getFilename() {
        return filename;
    }

    public String getContentType() {
        return contentType;
    }

    /** A copy of the content. */
    public byte[] getContent() {
        return content.clone();
    }

    byte[] content() {
        return content;
    }
}
