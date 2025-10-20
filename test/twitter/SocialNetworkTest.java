/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

public class SocialNetworkTest {

    /*
     * Testing strategy for guessFollowsGraph():
     * 
     * Partition the inputs as follows:
     * - tweets.size(): 0, 1, >1
     * - mentions in tweets: 0, 1, >1
     * - authors: same author, different authors
     * - username cases: same case, different cases
     * - self-mentions: author mentions themselves
     * 
     * Cover each part testing coverage.
     * 
     * Testing strategy for influencers():
     * 
     * Partition the inputs as follows:
     * - followsGraph.size(): 0, 1, >1
     * - follower counts: 0, 1, >1
     * - ties in follower count: no ties, some ties
     * - ordering: verify descending order by follower count
     * 
     * Cover each part testing coverage.
     */
    
    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }
    
    // Test Case 1: Empty List of Tweets
    @Test
    public void testGuessFollowsGraphEmpty() {
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(new ArrayList<>());
        
        assertTrue("expected empty graph", followsGraph.isEmpty());
    }
    
    // Test Case 2: Tweets Without Mentions
    @Test
    public void testGuessFollowsGraphNoMentions() {
        List<Tweet> tweets = new ArrayList<>();
        tweets.add(new Tweet(1, "alice", "Hello world!", java.time.Instant.parse("2016-02-17T10:00:00Z")));
        tweets.add(new Tweet(2, "bob", "Nice day today", java.time.Instant.parse("2016-02-17T11:00:00Z")));
        
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(tweets);
        
        // Users who don't mention anyone may or may not appear in the graph as keys with empty sets
        // So we just check that there are no actual follow relationships
        for (Set<String> follows : followsGraph.values()) {
            assertTrue("expected no follows", follows.isEmpty());
        }
    }
    
    // Test Case 3: Single Mention
    @Test
    public void testGuessFollowsGraphSingleMention() {
        List<Tweet> tweets = new ArrayList<>();
        tweets.add(new Tweet(1, "alice", "Hey @bob how are you?", java.time.Instant.parse("2016-02-17T10:00:00Z")));
        
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(tweets);
        
        assertTrue("alice should be in the graph", followsGraph.containsKey("alice"));
        assertTrue("alice should follow bob", followsGraph.get("alice").contains("bob"));
        assertEquals("alice should follow exactly one person", 1, followsGraph.get("alice").size());
    }
    
    // Test Case 4: Multiple Mentions
    @Test
    public void testGuessFollowsGraphMultipleMentions() {
        List<Tweet> tweets = new ArrayList<>();
        tweets.add(new Tweet(1, "alice", "Hello @bob and @charlie!", java.time.Instant.parse("2016-02-17T10:00:00Z")));
        
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(tweets);
        
        assertTrue("alice should be in the graph", followsGraph.containsKey("alice"));
        assertTrue("alice should follow bob", followsGraph.get("alice").contains("bob"));
        assertTrue("alice should follow charlie", followsGraph.get("alice").contains("charlie"));
        assertEquals("alice should follow exactly two people", 2, followsGraph.get("alice").size());
    }
    
    // Test Case 5: Multiple Tweets from One User
    @Test
    public void testGuessFollowsGraphMultipleTweetsOneUser() {
        List<Tweet> tweets = new ArrayList<>();
        tweets.add(new Tweet(1, "alice", "Hey @bob!", java.time.Instant.parse("2016-02-17T10:00:00Z")));
        tweets.add(new Tweet(2, "alice", "Thanks @charlie!", java.time.Instant.parse("2016-02-17T11:00:00Z")));
        tweets.add(new Tweet(3, "alice", "Hello again @bob", java.time.Instant.parse("2016-02-17T12:00:00Z")));
        
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(tweets);
        
        assertTrue("alice should be in the graph", followsGraph.containsKey("alice"));
        assertTrue("alice should follow bob", followsGraph.get("alice").contains("bob"));
        assertTrue("alice should follow charlie", followsGraph.get("alice").contains("charlie"));
        assertEquals("alice should follow exactly two people", 2, followsGraph.get("alice").size());
    }
    
    // Additional test: Case insensitivity
    @Test
    public void testGuessFollowsGraphCaseInsensitive() {
        List<Tweet> tweets = new ArrayList<>();
        tweets.add(new Tweet(1, "Alice", "Hey @BOB!", java.time.Instant.parse("2016-02-17T10:00:00Z")));
        tweets.add(new Tweet(2, "ALICE", "Thanks @bob!", java.time.Instant.parse("2016-02-17T11:00:00Z")));
        
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(tweets);
        
        // Usernames should be case-insensitive
        boolean aliceExists = followsGraph.containsKey("alice") || followsGraph.containsKey("Alice") || followsGraph.containsKey("ALICE");
        assertTrue("alice (any case) should be in the graph", aliceExists);
        
        // Find alice's entry
        Set<String> aliceFollows = null;
        for (Map.Entry<String, Set<String>> entry : followsGraph.entrySet()) {
            if (entry.getKey().equalsIgnoreCase("alice")) {
                aliceFollows = entry.getValue();
                break;
            }
        }
        
        assertNotNull("alice should have a follows set", aliceFollows);
        assertEquals("alice should follow exactly one person", 1, aliceFollows.size());
        
        // Check that bob is in the set (case-insensitive)
        boolean bobFollowed = false;
        for (String followed : aliceFollows) {
            if (followed.equalsIgnoreCase("bob")) {
                bobFollowed = true;
                break;
            }
        }
        assertTrue("alice should follow bob", bobFollowed);
    }
    
    // Additional test: User doesn't follow themselves
    @Test
    public void testGuessFollowsGraphNoSelfFollow() {
        List<Tweet> tweets = new ArrayList<>();
        tweets.add(new Tweet(1, "alice", "Hey @alice, reminder to self!", java.time.Instant.parse("2016-02-17T10:00:00Z")));
        
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(tweets);
        
        // User should not follow themselves
        if (followsGraph.containsKey("alice")) {
            for (String followed : followsGraph.get("alice")) {
                assertFalse("alice should not follow herself", followed.equalsIgnoreCase("alice"));
            }
        }
    }
    
    // Test Case 6: Empty Graph for influencers()
    @Test
    public void testInfluencersEmpty() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        
        assertTrue("expected empty list", influencers.isEmpty());
    }
    
    // Test Case 7: Single User Without Followers
    @Test
    public void testInfluencersSingleUserNoFollowers() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        Set<String> bobFollows = new HashSet<>();
        bobFollows.add("alice");
        followsGraph.put("bob", bobFollows);
        
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        
        assertEquals("expected two users in list", 2, influencers.size());
        // alice should be first (1 follower), bob should be second (0 followers)
        assertTrue("alice should be in the list", influencers.contains("alice") || influencers.contains("Alice"));
        assertTrue("bob should be in the list", influencers.contains("bob") || influencers.contains("Bob"));
        
        // Check ordering: alice (1 follower) before bob (0 followers)
        int aliceIndex = -1, bobIndex = -1;
        for (int i = 0; i < influencers.size(); i++) {
            if (influencers.get(i).equalsIgnoreCase("alice")) aliceIndex = i;
            if (influencers.get(i).equalsIgnoreCase("bob")) bobIndex = i;
        }
        assertTrue("alice should come before bob", aliceIndex < bobIndex);
    }
    
    // Test Case 8: Single Influencer
    @Test
    public void testInfluencersSingleInfluencer() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        Set<String> aliceFollows = new HashSet<>();
        aliceFollows.add("bob");
        followsGraph.put("alice", aliceFollows);
        
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        
        assertEquals("expected two users", 2, influencers.size());
        // bob has 1 follower, alice has 0
        String mostInfluential = influencers.get(0);
        assertTrue("bob should be most influential", mostInfluential.equalsIgnoreCase("bob"));
    }
    
    // Test Case 9: Multiple Influencers
    @Test
    public void testInfluencersMultiple() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        
        Set<String> aliceFollows = new HashSet<>();
        aliceFollows.add("bob");
        aliceFollows.add("charlie");
        followsGraph.put("alice", aliceFollows);
        
        Set<String> bobFollows = new HashSet<>();
        bobFollows.add("charlie");
        followsGraph.put("bob", bobFollows);
        
        Set<String> davidFollows = new HashSet<>();
        davidFollows.add("charlie");
        followsGraph.put("david", davidFollows);
        
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        
        // charlie: 3 followers, bob: 1 follower, alice: 0 followers, david: 0 followers
        assertEquals("expected four users", 4, influencers.size());
        
        // charlie should be first
        assertTrue("charlie should be most influential", influencers.get(0).equalsIgnoreCase("charlie"));
        
        // bob should be second
        assertTrue("bob should be second", influencers.get(1).equalsIgnoreCase("bob"));
    }
    
    // Test Case 10: Tied Influence
    @Test
    public void testInfluencersTied() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        
        Set<String> aliceFollows = new HashSet<>();
        aliceFollows.add("charlie");
        followsGraph.put("alice", aliceFollows);
        
        Set<String> bobFollows = new HashSet<>();
        bobFollows.add("david");
        followsGraph.put("bob", bobFollows);
        
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        
        // charlie and david each have 1 follower, alice and bob have 0
        assertEquals("expected four users", 4, influencers.size());
        
        // First two should be charlie and david (in some order)
        Set<String> topTwo = new HashSet<>();
        topTwo.add(influencers.get(0).toLowerCase());
        topTwo.add(influencers.get(1).toLowerCase());
        assertTrue("charlie should be in top two", topTwo.contains("charlie"));
        assertTrue("david should be in top two", topTwo.contains("david"));
        
        // Last two should be alice and bob (in some order)
        Set<String> bottomTwo = new HashSet<>();
        bottomTwo.add(influencers.get(2).toLowerCase());
        bottomTwo.add(influencers.get(3).toLowerCase());
        assertTrue("alice should be in bottom two", bottomTwo.contains("alice"));
        assertTrue("bob should be in bottom two", bottomTwo.contains("bob"));
    }

    /*
     * Warning: all the tests you write here must be runnable against any
     * SocialNetwork class that follows the spec. It will be run against several
     * staff implementations of SocialNetwork, which will be done by overwriting
     * (temporarily) your version of SocialNetwork with the staff's version.
     * DO NOT strengthen the spec of SocialNetwork or its methods.
     * 
     * In particular, your test cases must not call helper methods of your own
     * that you have put in SocialNetwork, because that means you're testing a
     * stronger spec than SocialNetwork says. If you need such helper methods,
     * define them in a different class. If you only need them in this test
     * class, then keep them in this test class.
     */

}
