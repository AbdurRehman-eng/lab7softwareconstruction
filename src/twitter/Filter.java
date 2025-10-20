package twitter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class Filter {

    public static List<Tweet> writtenBy(List<Tweet> tweets, String username) {
        List<Tweet> result = new ArrayList<>();
        String lowerUsername = username.toLowerCase();
        for (Tweet tweet : tweets) {
            if (tweet.getAuthor().toLowerCase().equals(lowerUsername)) {
                result.add(tweet);
            }
        }
        return result;
    }

    public static List<Tweet> inTimespan(List<Tweet> tweets, Timespan timespan) {
        List<Tweet> result = new ArrayList<>();
        Instant start = timespan.getStart();
        Instant end = timespan.getEnd();

        for (Tweet tweet : tweets) {
            Instant timestamp = tweet.getTimestamp();
            if (!timestamp.isBefore(start) && !timestamp.isAfter(end)) {
                result.add(tweet);
            }
        }
        return result;
    }

    public static List<Tweet> containing(List<Tweet> tweets, List<String> words) {
        List<Tweet> result = new ArrayList<>();
        if (words == null || words.isEmpty()) {
            return result;
        }

        // Normalize words list to lowercase for case-insensitive matching
        List<String> lowerWords = new ArrayList<>();
        for (String word : words) {
            lowerWords.add(word.toLowerCase());
        }

        for (Tweet tweet : tweets) {
            String text = tweet.getText().toLowerCase();
            // Split text by whitespace
            String[] tokens = text.split("\\s+");

            for (String token : tokens) {
                if (lowerWords.contains(token)) {
                    result.add(tweet);
                    break;  // Found a matching word, no need to check more words for this tweet
                }
            }
        }
        return result;
    }
}
