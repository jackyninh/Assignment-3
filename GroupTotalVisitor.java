/*
 * Visitor that counts how many UserGroup objects exist in the tree.
 * Root is also a group, so it is included in the total.
 */
public class GroupTotalVisitor implements TwitterVisitor {
    private int count;

    @Override
    public void visitUser(User user) {
        // Users are ignored for group count.
    }

    @Override
    public void visitGroup(UserGroup group) {
        count++;
    }

    public int getCount() {
        return count;
    }
}
