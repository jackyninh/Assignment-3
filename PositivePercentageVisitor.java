import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/*
 * Visitor that calculates the percentage of positive messages.
 * A message counts as positive if it contains at least one word from the positiveWords set below.
 */
public class PositivePercentageVisitor implements TwitterVisitor {
    private final Set<String> positiveWords;
    private int totalMessages;
    private int positiveMessages;

    public PositivePercentageVisitor() {
        // Simple list of positive words. This could be expanded if needed.
        List<String> words = Arrays.asList(
                "good", "great", "excellent", "awesome", "amazing",
                "cool", "nice", "happy", "love", "like", "best", "fun",
                "wonderful", "fantastic", "positive", "enjoy", "enjoyed"
        );
        positiveWords = new HashSet<String>(words);
    }

    @Override
    public void visitUser(User user) {
        // Check each tweet in this user's news feed.
        for (Tweet tweet : user.getNewsFeed()) {
            totalMessages++;
            if (isPositive(tweet.getMessage())) {
                positiveMessages++;
            }
        }
    }

    @Override
    public void visitGroup(UserGroup group) {
        // Groups do not directly store messages.
    }

    private boolean isPositive(String message) {
        /*
         * Split on anything that is not a letter so punctuation does not matter.
         * Example: "good!" becomes the token "good".
         */
        String[] tokens = message.toLowerCase().split("[^a-zA-Z]+");
        for (String token : tokens) {
            if (positiveWords.contains(token)) {
                return true;
            }
        }
        return false;
    }

    public int getTotalMessages() {
        return totalMessages;
    }

    public int getPositiveMessages() {
        return positiveMessages;
    }

    public double getPercentage() {
        if (totalMessages == 0) {
            return 0.0;
        }
        return (positiveMessages * 100.0) / totalMessages;
    }
}
