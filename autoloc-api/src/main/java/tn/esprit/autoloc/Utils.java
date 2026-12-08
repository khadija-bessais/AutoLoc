package tn.esprit.autoloc;

public class Utils {

    private Utils() {
        throw new IllegalStateException("Utility class");
    }

    public static boolean isNotEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }
}