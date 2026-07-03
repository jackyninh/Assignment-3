import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/*
 * UserGroup represents a folder/group in the admin tree.
 * It can contain users and other groups, which is the Composite pattern.
 */
public class UserGroup extends TreeComponent {
    private final List<TreeComponent> children;

    public UserGroup(String id) {
        super(id);
        this.children = new ArrayList<TreeComponent>();
    }

    // Add either a User or another UserGroup to this group.
    public void addChild(TreeComponent child) {
        if (child != null && !children.contains(child)) {
            children.add(child);
        }
    }

    // Remove a child when an existing user is moved to another group.
    public void removeChild(TreeComponent child) {
        children.remove(child);
    }

    // Return a read-only list so outside classes cannot directly mess up the group.
    public List<TreeComponent> getChildren() {
        return Collections.unmodifiableList(children);
    }

    // Checks if this group already has a direct child with the same ID.
    public boolean containsChildId(String id) {
        if (id == null) {
            return false;
        }
        for (TreeComponent child : children) {
            if (child.getId().equals(id)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void accept(TwitterVisitor visitor) {
        // First let the visitor count/check this group.
        visitor.visitGroup(this);

        // Then pass the visitor to all children recursively.
        for (TreeComponent child : children) {
            child.accept(visitor);
        }
    }
}
