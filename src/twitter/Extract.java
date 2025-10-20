package twitter;

import java.time.Instant;
import java.util.*;

public class Extract {

    public static Timespan getTimespan(List<Tweet> tweets) {
        if (tweets.isEmpty()) {
            // Spec doesn’t say what to do exactly on empty list,
            // but throwing RuntimeException is reasonable
            throw new RuntimeException("Tweet list cannot be empty");
        }
        
        Instant start = tweets.get(0).getTimestamp();
        Instant end = tweets.get(0).getTimestamp();

        for (Tweet tweet : tweets) {
            Instant ts = tweet.getTimestamp();
            if (ts.isBefore(start)) {
                start = ts;
            }
            if (ts.isAfter(end)) {
                end = ts;
            }
        }
        return new Timespan(start, end);
    }

    public static Set<String> getMentionedUsers(List<Tweet> tweets) {
        Set<String> mentionedUsers = new HashSet<>();
        // Twitter usernames are alphanumeric + underscores (from Tweet spec)
        // The mention must not be preceded or followed by valid username characters
        // To avoid matching emails like bitdiddle@mit.edu, use word boundary checks

        // Regex explanation:
        // (?i) = case-insensitive
        // (?<=^|[^a-zA-Z0-9_]) ensures that @ is at start or preceded by non-username char
        // @([a-zA-Z0-9_]+) matches @username
        // (?![a-zA-Z0-9_]) ensures username is not followed by valid username char
        String regex = "(?i)(?<=^|[^a-zA-Z0-9_])@([a-zA-Z0-9_]+)(?![a-zA-Z0-9_])";

        for (Tweet tweet : tweets) {
            String text = tweet.getText();
            java.util.regex.Matcher matcher = java.util.regex.Pattern.compile(regex).matcher(text);
            while (matcher.find()) {
                String username = matcher.group(1).toLowerCase();
                mentionedUsers.add(username);
            }
        }

        return mentionedUsers;
    }
}
