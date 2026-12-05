package com.crm.automation.core.reporting;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.monte.media.Format;
import org.monte.media.FormatKeys;
import org.monte.media.math.Rational;
import org.monte.screenrecorder.ScreenRecorder;

import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;

import static org.monte.media.FormatKeys.EncodingKey;
import static org.monte.media.FormatKeys.FrameRateKey;
import static org.monte.media.FormatKeys.KeyFrameIntervalKey;
import static org.monte.media.FormatKeys.MIME_AVI;
import static org.monte.media.FormatKeys.MediaTypeKey;
import static org.monte.media.FormatKeys.MimeTypeKey;
import static org.monte.media.VideoFormatKeys.CompressorNameKey;
import static org.monte.media.VideoFormatKeys.DepthKey;
import static org.monte.media.VideoFormatKeys.ENCODING_AVI_TECHSMITH_SCREEN_CAPTURE;
import static org.monte.media.VideoFormatKeys.QualityKey;

/**
 * Desktop screen recorder (Monte). Records the whole screen, so it is meant for local,
 * non-headless, single-thread debugging runs. It is a no-op on headless machines.
 */
public final class VideoRecorder {

    private static final Logger LOG = LogManager.getLogger(VideoRecorder.class);
    private static final Path VIDEO_DIR = Path.of("target", "videos");
    private static final ThreadLocal<ScreenRecorder> RECORDER = new ThreadLocal<>();

    private VideoRecorder() {
    }

    public static void start() {
        if (GraphicsEnvironment.isHeadless()) {
            LOG.debug("Headless JVM - video recording skipped");
            return;
        }
        try {
            Files.createDirectories(VIDEO_DIR);
            Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
            ScreenRecorder recorder = new ScreenRecorder(
                    GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().getDefaultConfiguration(),
                    new Rectangle(0, 0, screen.width, screen.height),
                    new Format(MediaTypeKey, FormatKeys.MediaType.FILE, MimeTypeKey, MIME_AVI),
                    new Format(MediaTypeKey, FormatKeys.MediaType.VIDEO,
                            EncodingKey, ENCODING_AVI_TECHSMITH_SCREEN_CAPTURE,
                            CompressorNameKey, ENCODING_AVI_TECHSMITH_SCREEN_CAPTURE,
                            DepthKey, 24, FrameRateKey, Rational.valueOf(15),
                            QualityKey, 1.0f, KeyFrameIntervalKey, 15 * 60),
                    new Format(MediaTypeKey, FormatKeys.MediaType.VIDEO, EncodingKey, "black",
                            FrameRateKey, Rational.valueOf(30)),
                    null,
                    VIDEO_DIR.toFile());
            recorder.start();
            RECORDER.set(recorder);
        } catch (Exception e) {
            LOG.warn("Could not start video recording: {}", e.getMessage());
        }
    }

    /**
     * Stops recording. When {@code keep} is true the file is renamed after the test and returned;
     * otherwise it is deleted.
     */
    public static Optional<Path> stop(String testName, boolean keep) {
        ScreenRecorder recorder = RECORDER.get();
        if (recorder == null) {
            return Optional.empty();
        }
        try {
            recorder.stop();
            List<File> files = recorder.getCreatedMovieFiles();
            if (files.isEmpty()) {
                return Optional.empty();
            }
            Path recorded = files.get(files.size() - 1).toPath();
            if (!keep) {
                Files.deleteIfExists(recorded);
                return Optional.empty();
            }
            Path target = VIDEO_DIR.resolve(Attachments.fileName(testName, "avi"));
            return Optional.of(Files.move(recorded, target, StandardCopyOption.REPLACE_EXISTING));
        } catch (Exception e) {
            LOG.warn("Could not stop video recording: {}", e.getMessage());
            return Optional.empty();
        } finally {
            RECORDER.remove();
        }
    }
}
