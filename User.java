import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/*
 * User represents one Mini Twitter user.
 * It is part of the Composite pattern because it extends TreeComponent.
 * It also uses the Observer pattern because users can follow each other.
 */
public class User extends TreeComponent implements Subject, Observer {
    private final List<User> followers;
    private final List<User> following;
    private final List<Tweet> newsFeed;
    private final List<Tweet> ownTweets;
    private long lastUpdateTime;

    // These observers are the followers who need to receive this user's tweets.
    private final List<Observer> observers;

    // GUI windows listen here so they can refresh when this user's data changes.
    private final List<UserDataListener> dataListeners;

    public User(String id) {
        super(id);
        this.followers = new ArrayList<User>();
        this.following = new ArrayList<User>();
        this.newsFeed = new ArrayList<Tweet>();
        this.ownTweets = new ArrayList<Tweet>();
        // This starts at 0 because the user's feed has not been updated yet.
        this.lastUpdateTime = 0L;
        this.observers = new ArrayList<Observer>();
        this.dataListeners = new ArrayList<UserDataListener>();
    }

    // Makes this user follow another user.
    public boolean follow(User targetUser) {
        // Do not allow invalid follows, self follows, or duplicate follows.
        if (targetUser == null || targetUser == this || following.contains(targetUser)) {
            return false;
        }

        following.add(targetUser);
        targetUser.followers.add(this);

        // This is the Observer pattern: this user observes the target user's tweets.
        targetUser.addObserver(this);

        fireDataChanged();
        // The target user's window also needs to refresh because their followers list changed.
        targetUser.fireDataChanged();
        return true;
    }

    // Posts a tweet, adds it to this user's own feed, and notifies followers.
    public void postTweet(String message) {
        if (message == null || message.trim().isEmpty()) {
            return;
        }

        Tweet tweet = new Tweet(this, message.trim());
        ownTweets.add(tweet);
        newsFeed.add(tweet);

        // Posting a tweet updates this user's news feed, so their last update time changes.
        setLastUpdateTime(tweet.getCreationTime());
        fireDataChanged();

        // This sends the tweet to every follower automatically.
        notifyObservers(tweet);
    }

    @Override
    public void update(Object event) {
        // If someone this user follows posts a tweet, it appears in this user's news feed.
        if (event instanceof Tweet) {
            newsFeed.add((Tweet) event);

            // Followers also update their lastUpdateTime whenever their news feed receives a new tweet.
            Tweet tweet = (Tweet) event;
            setLastUpdateTime(tweet.getCreationTime());
            fireDataChanged();
        }
    }

    @Override
    public void addObserver(Observer observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(Object event) {
        // Copy the list so changes while notifying do not cause errors.
        List<Observer> snapshot = new ArrayList<Observer>(observers);
        for (Observer observer : snapshot) {
            observer.update(event);
        }
    }

    public void addDataListener(UserDataListener listener) {
        if (listener != null && !dataListeners.contains(listener)) {
            dataListeners.add(listener);
        }
    }

    public void removeDataListener(UserDataListener listener) {
        dataListeners.remove(listener);
    }

    // Notifies any open UserView windows that the user's following/feed changed.
    private void fireDataChanged() {
        List<UserDataListener> snapshot = new ArrayList<UserDataListener>(dataListeners);
        for (UserDataListener listener : snapshot) {
            listener.userDataChanged(this);
        }
    }

    public List<User> getFollowers() {
        return Collections.unmodifiableList(followers);
    }

    public List<User> getFollowing() {
        return Collections.unmodifiableList(following);
    }

    public List<Tweet> getNewsFeed() {
        return Collections.unmodifiableList(newsFeed);
    }

    public List<Tweet> getOwnTweets() {
        return Collections.unmodifiableList(ownTweets);
    }

    public long getLastUpdateTime() {
        return lastUpdateTime;
    }

    private void setLastUpdateTime(long lastUpdateTime) {
        this.lastUpdateTime = lastUpdateTime;
    }

    @Override
    public void accept(TwitterVisitor visitor) {
        visitor.visitUser(this);
    }
}
