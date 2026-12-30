package go.meethour.io.javasdk;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks SDK API that uses Java SE classes Android 7.0 (API 24) does not have, such as
 * {@code java.time.Duration} and {@code java.nio.file.Path} (Android 8.0, API 26) or
 * {@code java.net.http} (not on Android at all). Everything else in the SDK works on API 24.
 *
 * <p>On Android, use the alternative named in each annotated member's documentation, for example
 * {@code timeoutMillis(long)} instead of {@code timeout(Duration)}.
 */
@Documented
@Retention(RetentionPolicy.CLASS)
@Target({ElementType.TYPE, ElementType.METHOD, ElementType.CONSTRUCTOR, ElementType.FIELD})
public @interface JvmOnly {
}
