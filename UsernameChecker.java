import java.util.*;

public class UsernameChecker {

    static HashMap<String, Integer> users = new HashMap<>();
    static HashMap<String, Integer> attempts = new HashMap<>();

    public static boolean checkAvailability(String username) {
        attempts.put(username, attempts.getOrDefault(username, 0) + 1);
        return !users.containsKey(username);
    }

    public static List<String> suggestAlternatives(String username) {
        List<String> suggestions = new ArrayList<>();

        for (int i = 1; i <= 3; i++) {
            String suggestion = username + i;
            if (!users.containsKey(suggestion)) {
                suggestions.add(suggestion);
            }
        }

        String dotSuggestion = username.replace("_", ".");
        if (!users.containsKey(dotSuggestion)) {
            suggestions.add(dotSuggestion);
        }

        return suggestions;
    }

    public static String getMostAttempted() {
        String most = "";
        int max = 0;

        for (Map.Entry<String, Integer> entry : attempts.entrySet()) {
            if (entry.getValue() > max) {
                max = entry.getValue();
                most = entry.getKey();
            }
        }

        return most + " (" + max + " attempts)";
    }

    public static void main(String[] args) {

        users.put("john_doe", 1);
        users.put("admin", 2);

        String username = "john_doe";

        if (checkAvailability(username)) {
            System.out.println(username + " → available");
        } else {
            System.out.println(username + " → already taken");
            System.out.println("Suggestions: " + suggestAlternatives(username));
        }

        System.out.println("Most attempted: " + getMostAttempted());
    }
}