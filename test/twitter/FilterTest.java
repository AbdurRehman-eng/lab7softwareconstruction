package twitter;

import static org.junit.Assert.*;

import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

public class FilterTest {

    /*
     * Testing strategy:
     * 
     * For writtenBy():
     * - No tweets
     * - No tweet by user
     * - One tweet by user
     * - Multiple tweets by user (case insensitivity)
     * 
     * For inTimespan():
     * - No tweets
     * - No tweets in timespan
     * - Tweets exactly on boundary
     * - Multiple tweets in timespan
     * 
     * For containing():
     * - Empty tweet list
     * - Empty words list
     * - No tweets containing words
     * - One tweet containing word (case-insensitive)
     * - Multiple tweets containing words
     * - Words adjacent to punctuation
     */

    private static final Instant d1 = Instant.parse("2016-02-17T10:00:00Z");
    private static final Instant d2 = Instant.parse("2016-02-17T11:00:00Z");
    private static final Instant d3 = Instant.parse("2016-02-17T12:00:00Z");

    private static final Tweet tweet1 = new Tweet(1, "alyssa", "is it reasonable to talk about rivest so much?", d1);
    private static final Tweet tweet2 = new Tweet(2, "bbitdiddle", "rivest talk in 30 minutes #hype", d2);
    private static final Tweet tweet3 = new Tweet(3, "alyssa", "Another tweet from Alyssa", d3);

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    // writtenBy tests

    @Test
    public void testWrittenBy_emptyList() {
        List<Tweet> result = Filter.writtenBy(Collections.emptyList(), "alyssa");
        assertTrue(result.isEmpty());
    }

    @Test
    public void testWrittenBy_noMatch() {
        List<Tweet> result = Filter.writtenBy(Arrays.asList(tweet1, tweet2), "carol");
        assertTrue(result.isEmpty());
    }

    @Test
    public void testWrittenBy_singleMatch() {
        List<Tweet> result = Filter.writtenBy(Arrays.asList(tweet1, tweet2), "alyssa");
        assertEquals(1, result.size());
        assertTrue(result.contains(tweet1));
    }

    @Test
    public void testWrittenBy_multipleMatches_caseInsensitive() {
        List<Tweet> result = Filter.writtenBy(Arrays.asList(tweet1, tweet2, tweet3), "ALYSSA");
        assertEquals(2, result.size());
        assertEquals(Arrays.asList(tweet1, tweet3), result);
    }

    // inTimespan tests

    @Test
    public void testInTimespan_emptyList() {
        Timespan ts = new Timespan(d1, d2);
        List<Tweet> result = Filter.inTimespan(Collections.emptyList(), ts);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testInTimespan_noTweetsInTimespan() {
        Timespan ts = new Timespan(Instant.parse("2016-02-17T12:01:00Z"), Instant.parse("2016-02-17T13:00:00Z"));
        List<Tweet> result = Filter.inTimespan(Arrays.asList(tweet1, tweet2), ts);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testInTimespan_tweetsOnBoundaries() {
        Timespan ts = new Timespan(d1, d2);
        List<Tweet> result = Filter.inTimespan(Arrays.asList(tweet1, tweet2, tweet3), ts);
        assertEquals(2, result.size());
        assertEquals(Arrays.asList(tweet1, tweet2), result);
    }

    @Test
    public void testInTimespan_multipleTweetsInTimespan() {
        Timespan ts = new Timespan(d1, d3);
        List<Tweet> result = Filter.inTimespan(Arrays.asList(tweet1, tweet2, tweet3), ts);
        assertEquals(3, result.size());
        assertEquals(Arrays.asList(tweet1, tweet2, tweet3), result);
    }

    // containing tests

    @Test
    public void testContaining_emptyTweetList() {
        List<Tweet> result = Filter.containing(Collections.emptyList(), Arrays.asList("talk"));
        assertTrue(result.isEmpty());
    }

    @Test
    public void testContaining_emptyWordsList() {
        List<Tweet> result = Filter.containing(Arrays.asList(tweet1, tweet2), Collections.emptyList());
        assertTrue(result.isEmpty());
    }

    @Test
    public void testContaining_noMatch() {
        List<Tweet> result = Filter.containing(Arrays.asList(tweet1, tweet2), Arrays.asList("python"));
        assertTrue(result.isEmpty());
    }

    @Test
    public void testContaining_singleMatch_caseInsensitive() {
        List<Tweet> result = Filter.containing(Arrays.asList(tweet1, tweet2), Arrays.asList("Talk"));
        assertEquals(2, result.size());
        assertTrue(result.contains(tweet1));
        assertTrue(result.contains(tweet2));
    }

    @Test
    public void testContaining_multipleMatches() {
        List<Tweet> result = Filter.containing(Arrays.asList(tweet1, tweet2, tweet3), Arrays.asList("talk", "another"));
        assertEquals(3, result.size());
        assertEquals(Arrays.asList(tweet1, tweet2, tweet3), result);
    }

    @Test
    public void testContaining_wordsAdjacentToPunctuation() {
        Tweet tweet4 = new Tweet(4, "carol", "Hello, talk! Are you there?", d1);
        List<Tweet> result = Filter.containing(Arrays.asList(tweet4), Arrays.asList("talk"));
        // Should NOT match 'talk!' since it includes punctuation
        assertTrue(result.isEmpty());
    }

}
