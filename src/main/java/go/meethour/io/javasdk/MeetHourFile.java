package go.meethour.io.javasdk;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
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
        this.filename = isBlank(filename) ? "file" : filename;
        this.contentType = isBlank(contentType) ? guessType(this.filename) : contentType;
        this.content = Objects.requireNonNull(content, "content");
    }

    /**
     * Reads a file from disk; name and content type come from the path. Needs Android API 26; use
     * {@link #of(File)} on older Android.
     */
    @JvmOnly
    public static MeetHourFile of(Path path) {
        try {
            String name = path.getFileName() == null ? "file" : path.getFileName().toString();
            String type = Files.probeContentType(path);
            return new MeetHourFile(name, type, Files.readAllBytes(path));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + path, e);
        }
    }

    /** Reads a file from disk; name and content type come from the file name. */
    public static MeetHourFile of(File file) {
        try {
            FileInputStream in = new FileInputStream(file);
            try {
                return new MeetHourFile(file.getName(), null, readAll(in));
            } finally {
                in.close();
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + file, e);
        }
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
            return new MeetHourFile(filename, contentType, readAll(stream));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + filename, e);
        }
    }

    /** Wraps a value given for a file field, or returns null when it is not a file. */
    static MeetHourFile from(Object value) {
        if (value instanceof MeetHourFile) {
            return (MeetHourFile) value;
        }
        if (PATH_TYPE != null && PATH_TYPE.isInstance(value)) {
            return fromPath(value);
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

    /** {@code java.nio.file.Path}, or null on Android before API 26. */
    private static final Class<?> PATH_TYPE = pathType();

    private static Class<?> pathType() {
        try {
            return Class.forName("java.nio.file.Path");
        } catch (ClassNotFoundException e) {
            return null;
        } catch (LinkageError e) {
            return null;
        }
    }

    @JvmOnly
    private static MeetHourFile fromPath(Object path) {
        return of((Path) path);
    }

    private static byte[] readAll(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int n;
        while ((n = in.read(buffer)) != -1) {
            out.write(buffer, 0, n);
        }
        return out.toByteArray();
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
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
