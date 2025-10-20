# Lab 07: Social Network Analysis - Implementation Summary

## Completed Tasks

### Task 1: Implemented `guessFollowsGraph()` method

**Location:** `src/twitter/SocialNetwork.java` (lines 48-80)

**Implementation Details:**
- Analyzes a list of tweets to infer a social network graph
- Extracts @-mentions from tweet text using regex pattern matching
- Creates a Map where each user maps to the set of users they mention
- Handles case-insensitive usernames (all converted to lowercase)
- Prevents self-follows (users cannot follow themselves)
- Returns an empty graph for empty tweet lists

**Algorithm:**
1. Parse each tweet to find all @-mentions using regex: `(?<=^|[^a-zA-Z0-9_-])@([a-zA-Z0-9_-]+)`
2. For each mention found, add it to the author's follows set
3. Normalize all usernames to lowercase for case-insensitive comparison
4. Filter out self-mentions

### Task 2: Implemented `influencers()` method

**Location:** `src/twitter/SocialNetwork.java` (lines 91-117)

**Implementation Details:**
- Analyzes a social network graph to find most influential users
- Counts followers for each user in the network
- Returns users sorted by follower count in descending order
- Handles users with equal follower counts

**Algorithm:**
1. Create a follower count map for all users
2. Iterate through the follows graph to count followers
3. Sort users by follower count in descending order
4. Return the sorted list

### Task 3: Comprehensive Test Suite

**Location:** `test/twitter/SocialNetworkTest.java`

**Test Cases Implemented (13 total):**

1. **testGuessFollowsGraphEmpty** - Empty list of tweets
2. **testGuessFollowsGraphNoMentions** - Tweets without mentions
3. **testGuessFollowsGraphSingleMention** - Single mention in a tweet
4. **testGuessFollowsGraphMultipleMentions** - Multiple mentions in one tweet
5. **testGuessFollowsGraphMultipleTweetsOneUser** - Multiple tweets from same user
6. **testGuessFollowsGraphCaseInsensitive** - Case insensitivity of usernames
7. **testGuessFollowsGraphNoSelfFollow** - Users don't follow themselves
8. **testInfluencersEmpty** - Empty graph for influencers
9. **testInfluencersSingleUserNoFollowers** - Single user without followers
10. **testInfluencersSingleInfluencer** - Single influencer
11. **testInfluencersMultiple** - Multiple influencers with different follower counts
12. **testInfluencersTied** - Users with equal influence
13. **testAssertionsEnabled** - Verify assertions are enabled

**Testing Strategy:**
- Partitioned inputs by size (0, 1, >1)
- Tested mentions count variations
- Tested case sensitivity
- Tested self-reference scenarios
- Tested follower count ordering
- Tested tie-breaking scenarios

## Test Results

All tests pass successfully:
```
JUnit version 4.13.2
.............
Time: 0.315

OK (13 tests)
```

## Key Implementation Features

### Case Insensitivity
- All usernames are converted to lowercase internally
- "Alice", "ALICE", and "alice" are treated as the same user

### No Self-Following
- The implementation explicitly prevents users from following themselves
- Self-mentions in tweets are ignored

### Flexible Graph Structure
- Users who don't mention anyone may or may not appear in the graph
- The spec allows for underdetermined postconditions, which the implementation handles correctly

### Robust Mention Detection
- Uses regex to properly identify @-mentions
- Handles mentions at beginning, middle, or end of tweets
- Avoids false positives like email addresses

## Files Modified

1. **src/twitter/SocialNetwork.java** - Implemented both methods
2. **test/twitter/SocialNetworkTest.java** - Added comprehensive test suite

## Dependencies Added

- JUnit 4.13.2 (lib/junit-4.13.2.jar)
- Hamcrest Core 1.3 (lib/hamcrest-core-1.3.jar)

## How to Run

### Compile Source Files:
```bash
javac -cp "src;lib/*" -d bin src/twitter/*.java
```

### Compile Tests:
```bash
javac -cp "src;test;lib/*" -d bin test/twitter/SocialNetworkTest.java
```

### Run Tests:
```bash
java -ea -cp "bin;lib/*" org.junit.runner.JUnitCore twitter.SocialNetworkTest
```

### Run Main Program (if MIT server were available):
```bash
java -ea -cp "bin;lib/*" twitter.Main
```

## Conclusion

All tasks from Lab 07 have been successfully completed following test-first programming principles:
1. ✅ Wrote comprehensive test cases
2. ✅ Implemented `guessFollowsGraph()` method
3. ✅ Implemented `influencers()` method
4. ✅ All 13 tests pass
5. ✅ Code follows specifications and handles edge cases

