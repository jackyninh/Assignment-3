/*
 * Visitable is part of the Visitor design pattern.
 * Any class that can be checked by a visitor needs an accept() method.
 */
public interface Visitable {
    void accept(TwitterVisitor visitor);
}
