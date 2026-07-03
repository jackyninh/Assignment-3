/*
 * Visitor that counts how many User objects exist in the tree.
 * This is used by the User Total button in the admin panel.
 */
public class UserTotalVisitor implements TwitterVisitor {
    private int count;

    @Override
    public void visitUser(User user) {
        count++;
    }

    @Override
    public void visitGroup(UserGroup group) {
        // Groups are ignored for user count.
    }

    public int getCount() {
        return count;
    }
}
