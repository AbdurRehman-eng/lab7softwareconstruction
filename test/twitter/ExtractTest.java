package twitter;

import static org.junit.Assert.*;

import java.time.Instant;
import java.util.*;

import org.junit.Test;

public class ExtractTest {

    private static final Instant d1 = Instant.parse("2016-02-17T10:00:00Z");
    private static final Instant d2 = Instant.parse("2016-02-17T11:00:00Z");
    private static final Instant d3 = Instant.parse("2016-02-17T09:30:00Z");

    private static final Tweet tweet1 = new Tweet(1, "alyssa", "is it reasonable to talk about rivest so much?", d1);
    private static final Tweet tweet2 = new Tweet(2, "bbitdiddle", "rivest talk in 30 minutes #hype", d2);
    private static final Tweet tweet3 = new Tweet(3, "carol", "Hey @Alyssa, check this out!", d3);
    private static final Tweet tweet4 = new Tweet(4, "dan", "Email me at bob@example.com", d2);
    private static final Tweet tweet5 = new Tweet(5, "erin", "Shout out to @bob and @Bob!", d2);

    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    // Testing getTimespan

    @Test
    public void testGetTimespan_twoTweets() {
        Timespan timespan = Extract.getTimespan(Arrays.asList(tweet1, tweet2));
        assertEquals(d1, timespan.getStart());
        assertEquals(d2, timespan.getEnd());
    }

    @Test
    public void testGetTimespan_oneTweet() {
        Timespan timespan = Extract.getTimespan(Arrays.asList(tweet1));
        assertEquals(d1, timespan.getStart());
        assertEquals(d1, timespan.getEnd());
    }

    @Test
    public void testGetTimespan_multipleTweetsUnordered() {
        Timespan timespan = Extract.getTimespan(Arrays.asList(tweet2, tweet3, tweet1));
        assertEquals(d3, timespan.getStart());
        assertEquals(d2, timespan.getEnd());
    }

    // Testing getMentionedUsers

    @Test
    public void testGetMentionedUsers_noMentions() {
        Set<String> mentions = Extract.getMentionedUsers(Arrays.asList(tweet1, tweet2));
        assertTrue(mentions.isEmpty());
    }

    @Test
    public void testGetMentionedUsers_singleMention() {
        Set<String> mentions = Extract.getMentionedUsers(Arrays.asList(tweet3));
        Set<String> expected = new HashSet<>(Arrays.asList("alyssa"));
        assertEquals(expected, mentions);
    }

    @Test
    public void testGetMentionedUsers_multipleMentionsAndDuplicates() {
        Set<String> mentions = Extract.getMentionedUsers(Arrays.asList(tweet3, tweet5));
        Set<String> expected = new HashSet<>(Arrays.asList("alyssa", "bob"));
        assertEquals(expected, mentions);
    }

    @Test
    public void testGetMentionedUsers_ignoreEmailLike() {
        Set<String> mentions = Extract.getMentionedUsers(Arrays.asList(tweet4));
        assertTrue(mentions.isEmpty());
    }

    @Test
    public void testGetMentionedUsers_caseInsensitive() {
        Tweet tweet = new Tweet(6, "frank", "@Bob @bob @BOB are all the same", d1);
        Set<String> mentions = Extract.getMentionedUsers(Arrays.asList(tweet));
        Set<String> expected = new HashSet<>(Arrays.asList("bob"));
        assertEquals(expected, mentions);
    }
}
