import java.util.*;

public class PasswordAnalyzer {

    private static final Set<String> COMMON_PASSWORDS = new HashSet<>(Arrays.asList(
        "password", "123456", "12345678", "qwerty", "abc123",
        "letmein", "monkey", "football", "iloveyou", "admin",
        "welcome", "password123", "111111", "123123",
        "dragon", "master", "sunshine", "princess", "login",
        "passw0rd", "starwars", "shadow", "trustno1", "1q2w3e4r",
        "qwerty123", "123456789", "000000", "superman", "batman",
        "hello", "freedom", "baseball", "zaq12wsx", "hunter2"
    ));

    private static final String[] KEYBOARD_ROWS = {
        "qwertyuiop", "asdfghjkl", "zxcvbnm", "1234567890"
    };

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("Password Security Analyzer");
        System.out.println("Type a password to analyze, 'test' for samples, or 'quit' to exit.");
        while (true) {
            System.out.print("\nEnter password: ");
            if (!sc.hasNextLine()) break;
            String pwd = sc.nextLine();
            if (pwd.equalsIgnoreCase("quit")) break;
            if (pwd.equalsIgnoreCase("test")) {
                for (String t : new String[]{"password123", "P@ssw0rd!2024", "abc123",
                        "Tr0ub4dor&3", "aaaaaaaa", "Xk9#mQ2$vL7!", "qwerty!Aa1xyz"}) {
                    print(t, analyze(t));
                }
                continue;
            }
            print(pwd, analyze(pwd));
        }
        sc.close();
    }

    static void print(String pwd, AnalysisResult r) {
        System.out.println("Password: " + pwd);
        System.out.println("  Score: " + r.score + "/100");
        System.out.println("  Rating: " + r.rating);
        for (String note : r.feedback) System.out.println("  - " + note);
        System.out.println();
    }

    static AnalysisResult analyze(String pwd) {
        int score = 0;
        List<String> feedback = new ArrayList<>();

        // --- Length check ---
        if (pwd.length() >= 12) {
            score += 30;
        } else if (pwd.length() >= 8) {
            score += 15;
            feedback.add("Consider using 12+ characters for stronger security.");
        } else {
            feedback.add("Password is too short (under 8 characters).");
        }

        // --- Character variety checks ---
        boolean hasUpper = pwd.matches(".*[A-Z].*");
        boolean hasLower = pwd.matches(".*[a-z].*");
        boolean hasDigit = pwd.matches(".*[0-9].*");
        boolean hasSpecial = pwd.matches(".*[^a-zA-Z0-9].*");

        int varietyCount = 0;
        if (hasUpper) varietyCount++;
        if (hasLower) varietyCount++;
        if (hasDigit) varietyCount++;
        if (hasSpecial) varietyCount++;

        score += varietyCount * 10; // up to 40 points

        if (!hasUpper) feedback.add("Add an uppercase letter.");
        if (!hasLower) feedback.add("Add a lowercase letter.");
        if (!hasDigit) feedback.add("Add a number.");
        if (!hasSpecial) feedback.add("Add a special character (e.g. !, @, #).");

        boolean common = false;
        boolean pattern = false;

        // --- Common password detection ---
        if (COMMON_PASSWORDS.contains(pwd.toLowerCase())) {
            feedback.add("This is a commonly used password and easily guessed.");
            common = true;
        } else {
            score += 15;
        }

        // --- Pattern detection ---
        if (hasRepeatedChars(pwd)) {
            feedback.add("Avoid repeating the same character multiple times in a row.");
            pattern = true;
        } else {
            score += 10;
        }
        if (hasSequentialChars(pwd)) {
            feedback.add("Avoid sequential characters (e.g. abc, 123).");
            pattern = true;
        } else {
            score += 5;
        }

        if (hasKeyboardWalk(pwd)) {
            score -= 10;
            feedback.add("Avoid keyboard patterns (e.g. qwerty, asdf).");
            pattern = true;
        }

        // Caps applied last, after all points and penalties
        if (common) score = Math.min(score, 39);   // common passwords cap at Weak
        if (pattern) score = Math.min(score, 69);  // patterns cap at Moderate

        score = Math.max(0, Math.min(100, score));

        String rating;
        if (score >= 70) rating = "Strong";
        else if (score >= 40) rating = "Moderate";
        else rating = "Weak";

        if (feedback.isEmpty()) {
            feedback.add("No major issues detected.");
        }

        return new AnalysisResult(score, rating, feedback);
    }

    // Detects 3+ identical characters in a row
    static boolean hasRepeatedChars(String pwd) {
        for (int i = 0; i < pwd.length() - 2; i++) {
            if (pwd.charAt(i) == pwd.charAt(i + 1) && pwd.charAt(i + 1) == pwd.charAt(i + 2)) {
                return true;
            }
        }
        return false;
    }

    // Detects ascending sequences of 3+ characters
    static boolean hasSequentialChars(String pwd) {
        for (int i = 0; i < pwd.length() - 2; i++) {
            char a = pwd.charAt(i);
            char b = pwd.charAt(i + 1);
            char c = pwd.charAt(i + 2);
            if ((b == a + 1) && (c == b + 1)) {
                return true;
            }
        }
        return false;
    }

    // Detects 4+ character keyboard-row runs, forward or backward
    static boolean hasKeyboardWalk(String pwd) {
        String p = pwd.toLowerCase();
        for (String row : KEYBOARD_ROWS) {
            String rev = new StringBuilder(row).reverse().toString();
            for (int i = 0; i + 4 <= row.length(); i++) {
                if (p.contains(row.substring(i, i + 4)) || p.contains(rev.substring(i, i + 4))) return true;
            }
        }
        return false;
    }

    static class AnalysisResult {
        int score;
        String rating;
        List<String> feedback;

        AnalysisResult(int score, String rating, List<String> feedback) {
            this.score = score;
            this.rating = rating;
            this.feedback = feedback;
        }
    }
}