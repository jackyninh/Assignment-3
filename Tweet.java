import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/*
 * Tweet stores one message posted by a user.
 * I made this a separate class instead of just using a String so each tweet can also remember who posted it and when it was created.
 */
public class Tweet {
    private final User author;
    private final String message;
    private final long creationTime;
    private final LocalDateTime createdAt;

    public Tweet(User author, String message) {
        this.author = author;
        this.message = message;
        // Store both the long timestamp and LocalDateTime for easier display.
        this.creationTime = System.currentTimeMillis();
        this.createdAt = LocalDateTime.now();
    }

    public User getAuthor() {
        return author;
    }

    public String getMessage() {
        return message;
    }

    public long getCreationTime() {
        return creationTime;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Simple format used in the news feed list.
    public String toFeedString() {
        return author.getId() + ": " + message;
    }

    // More detailed format in case the timestamp is needed later.
    public String toDetailedString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy h:mm a");
        return author.getId() + " [" + createdAt.format(formatter) + "]: " + message;
    }

    @Override
    public String toString() {
        return toFeedString();
    }
}
