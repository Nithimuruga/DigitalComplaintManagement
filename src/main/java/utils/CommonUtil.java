package utils;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.UUID;
public class CommonUtil {

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static String generateComplaintId() {
        Date now = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy");
        String year = sdf.format(now);
        
        long timestamp = System.currentTimeMillis() % 100000;
        return "CMP-" + year + "-" + String.format("%05d", timestamp);
    }

    public static String generateUniqueId() {
        return UUID.randomUUID().toString();
    }
    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "N/A";
        }
        return dateTime.format(formatter);
    }

    public static String formatDate(Date date, String pattern) {
        if (date == null) {
            return "N/A";
        }
        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
        return sdf.format(date);
    }

    public static LocalDateTime getCurrentDateTime() {
        return LocalDateTime.now();
    }
    public static LocalDateTime parseDateTime(String dateStr) {
        try {
            return LocalDateTime.parse(dateStr, formatter);
        } catch (Exception e) {
            return null;
        }
    }

    public static String getStatusBadgeColor(String status) {
        switch (status) {
            case "SUBMITTED":
                return "badge bg-secondary";
            case "PENDING":
                return "badge bg-warning";
            case "ASSIGNED":
                return "badge bg-info";
            case "IN_PROGRESS":
                return "badge bg-primary";
            case "RESOLVED":
                return "badge bg-success";
            case "CLOSED":
                return "badge bg-dark";
            case "REJECTED":
                return "badge bg-danger";
            default:
                return "badge bg-secondary";
        }
    }

    public static String getPriorityBadgeColor(String priority) {
        switch (priority) {
            case "LOW":
                return "badge bg-success";
            case "MEDIUM":
                return "badge bg-warning";
            case "HIGH":
                return "badge bg-danger";
            default:
                return "badge bg-secondary";
        }
    }

    public static String truncateString(String str, int length) {
        if (str == null) {
            return "";
        }
        if (str.length() <= length) {
            return str;
        }
        return str.substring(0, length) + "...";
    }

    public static String toProperCase(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }

    public static int getPaginationOffset(int pageNumber, int pageSize) {
        if (pageNumber <= 0) pageNumber = 1;
        return (pageNumber - 1) * pageSize;
    }

    public static long getDaysDifference(LocalDateTime startDate, LocalDateTime endDate) {
        if (startDate == null || endDate == null) {
            return 0;
        }
        return java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate);
    }
}
