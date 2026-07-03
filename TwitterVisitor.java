/*
 * Visitor interface for the Visitor design pattern.
 * The admin statistics buttons use visitors to count users, groups, messages, and positive messages without putting all that counting logic in the GUI.
 */
public interface TwitterVisitor {
    void visitUser(User user);
    void visitGroup(UserGroup group);
}
