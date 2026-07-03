/*
 * Subject interface for the Observer design pattern.
 * A User also acts as a Subject because followers observe that user's tweets.
 */
public interface Subject {
    void addObserver(Observer observer);
    void removeObserver(Observer observer);
    void notifyObservers(Object event);
}
