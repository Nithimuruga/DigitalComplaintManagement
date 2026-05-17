package utils;

import java.util.regex.Pattern;
public class ValidationUtil {

    private static final String EMAIL_PATTERN = "^[A-Za-z0-9+_.-]+@(.+)$";
    private static final String PHONE_PATTERN = "^[0-9]{10,15}$";
    private static final String USERNAME_PATTERN = "^[a-zA-Z0-9_]{3,20}$";

    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return Pattern.matches(EMAIL_PATTERN, email);
    }

    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        return Pattern.matches(PHONE_PATTERN, phone.replaceAll("-", ""));
    }

    public static boolean isValidUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        return Pattern.matches(USERNAME_PATTERN, username);
    }

    public static boolean isNullOrEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }
    public static String sanitizeInput(String input) {
        if (input == null) {
            return "";
        }
        return input.trim()
                .replace("'", "''")
                .replace("\"", "\"\"")
                .replace(";", "");
    }

    public static boolean isValidTitle(String title) {
        return title != null && !title.trim().isEmpty() && title.length() >= 5 && title.length() <= 200;
    }
    public static boolean isValidDescription(String description) {
        return description != null && !description.trim().isEmpty() && description.length() >= 10;
    }
    public static boolean isValidFileSize(long fileSize) {
        long maxSize = 5 * 1024 * 1024;
        return fileSize > 0 && fileSize <= maxSize;
    }
    public static boolean isAllowedFileType(String fileName) {
        if (fileName == null || fileName.trim().isEmpty() || !fileName.contains(".")) {
            return false;
        }
        String[] allowedExtensions = {".pdf", ".doc", ".docx", ".jpg", ".jpeg", ".png", ".gif", ".txt"};
        String extension = fileName.substring(fileName.lastIndexOf(".")).toLowerCase();
        for (String ext : allowedExtensions) {
            if (ext.equals(extension)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isValidInteger(String input) {
        return input != null && input.trim().matches("-?\\d+");
    }
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }
    public static boolean isValidRating(int rating) {
        return rating >= 1 && rating <= 5;
    }
}
