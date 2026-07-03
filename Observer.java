/*
 * Observer interface for the Observer design pattern.
 * A User implements this so they can receive tweets from people they follow.
 */
public interface Observer {
    void update(Object event);
}
