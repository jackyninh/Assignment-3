/*Visitor that counts the total messages in every user's news feed.*/
public class MessageTotalVisitor implements TwitterVisitor {
    private int count;

    @Override
    public void visitUser(User user) {
        count += user.getNewsFeed().size();
    }

    @Override
    public void visitGroup(UserGroup group) {
        // Groups do not directly store messages.
    }

    public int getCount() {
        return count;
    }
}
