package client;

import common.Protocol.AuctionDto;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;
import java.util.List;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.util.Duration;

/** Bộ đếm ngược thời gian độc lập cho từng phiên đấu giá. */
public class AuctionCountdown {

    private final Label displayLabel;
    private final Runnable onFinish;
    private Timeline timeline;

    public AuctionCountdown(Label displayLabel, Runnable onFinish) {
        this.displayLabel = displayLabel;
        this.onFinish = onFinish;
    }

    public void start(AuctionDto a) {
        stop();
        if (a == null) {
            displayLabel.setText("");
            return;
        }
        if ("FINISHED".equals(a.status())
                || "CANCELED".equals(a.status())
                || "PAID".equals(a.status())) {
            displayLabel.setText("Đã kết thúc");
            return;
        }

        LocalDateTime startTime = parseServerTime(a.start());
        LocalDateTime endTime = parseServerTime(a.end());
        if (endTime == null) {
            displayLabel.setText("Kết thúc: " + a.end());
            return;
        }
        if (startTime != null && endTime.isBefore(startTime)) {
            endTime = endTime.plusYears(1);
        }

        final LocalDateTime finalStart = startTime;
        final LocalDateTime finalEnd = endTime;
        update(finalStart, finalEnd);

        timeline =
                new Timeline(
                        new KeyFrame(Duration.seconds(1), event -> update(finalStart, finalEnd)));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    public void stop() {
        if (timeline != null) {
            timeline.stop();
            timeline = null;
        }
    }

    private void update(LocalDateTime startTime, LocalDateTime endTime) {
        LocalDateTime now = LocalDateTime.now();
        if (startTime != null && now.isBefore(startTime)) {
            long secondsToStart = ChronoUnit.SECONDS.between(now, startTime);
            displayLabel.setText("Bắt đầu sau: " + formatDuration(secondsToStart));
        } else if (now.isBefore(endTime)) {
            long secondsLeft = ChronoUnit.SECONDS.between(now, endTime);
            displayLabel.setText("Còn lại: " + formatDuration(secondsLeft));
        } else {
            displayLabel.setText("Đã kết thúc");
            stop();
            if (onFinish != null) {
                onFinish.run();
            }
        }
    }

    private String formatDuration(long totalSeconds) {
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }

    private LocalDateTime parseServerTime(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String text = raw.trim().replace('T', ' ');
        int currentYear = LocalDate.now().getYear();

        List<String> noYearPatterns = List.of("d/M H:m:s", "d/M H:m", "d-M H:m:s", "d-M H:m");
        for (String pattern : noYearPatterns) {
            try {
                DateTimeFormatter fmt =
                        new DateTimeFormatterBuilder()
                                .appendPattern(pattern)
                                .parseDefaulting(ChronoField.YEAR, currentYear)
                                .toFormatter();
                return LocalDateTime.parse(text, fmt);
            } catch (DateTimeParseException ignored) {
            }
        }

        List<DateTimeFormatter> fullFormatters =
                List.of(
                        DateTimeFormatter.ofPattern("d/M/yyyy H:m:s"),
                        DateTimeFormatter.ofPattern("yyyy-M-d H:m:s"),
                        DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        for (DateTimeFormatter fmt : fullFormatters) {
            try {
                return LocalDateTime.parse(text, fmt);
            } catch (DateTimeParseException ignored) {
            }
        }
        return null;
    }
}