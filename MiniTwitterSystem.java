import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/*
 * MiniTwitterSystem is the main model/controller for the program.
 * This class uses the Singleton design pattern so the whole program shares one Mini Twitter system instead of creating separate copies.
 */
public class MiniTwitterSystem {
    private static MiniTwitterSystem instance;

    // Root is the top group that holds every user and group in the system.
    private final UserGroup root;

    // These maps make it fast to find a user or group by ID.
    private final Map<String, User> usersById;
    private final Map<String, UserGroup> groupsById;

    // Private constructor prevents other classes from using new MiniTwitterSystem().
    private MiniTwitterSystem() {
        this.root = new UserGroup("Root");
        this.usersById = new HashMap<String, User>();
        this.groupsById = new HashMap<String, UserGroup>();
        this.groupsById.put(root.getId(), root);
    }

    // Singleton accessor. This creates the system once, then returns the same one every time.
    public static MiniTwitterSystem getInstance() {
        if (instance == null) {
            instance = new MiniTwitterSystem();
        }
        return instance;
    }

    public UserGroup getRoot() {
        return root;
    }

    // Checks both users and groups because IDs have to be unique across the whole program.
    public boolean idExists(String id) {
        return usersById.containsKey(id) || groupsById.containsKey(id);
    }

    public User getUser(String id) {
        return usersById.get(id);
    }

    public UserGroup getGroup(String id) {
        return groupsById.get(id);
    }

    // Creates a new user and adds it to the selected parent group.
    public User addUser(String id, UserGroup parentGroup) {
        String cleanedId = cleanId(id);
        validateNewId(cleanedId);

        if (parentGroup == null) {
            parentGroup = root;
        }

        User user = new User(cleanedId);
        parentGroup.addChild(user);
        usersById.put(cleanedId, user);
        return user;
    }

    // Creates a new group and adds it to the selected parent group.
    public UserGroup addGroup(String id, UserGroup parentGroup) {
        String cleanedId = cleanId(id);
        validateNewId(cleanedId);

        if (parentGroup == null) {
            parentGroup = root;
        }

        UserGroup group = new UserGroup(cleanedId);
        parentGroup.addChild(group);
        groupsById.put(cleanedId, group);
        return group;
    }

    /*
     * Moves an already existing user into another group.
     * This keeps the rule from the assignment that one user can only be in one group.
     * So instead of making a duplicate user, the user is removed from the old group first.
     */
    public void moveUserToGroup(String userId, UserGroup newParentGroup) {
        String cleanedId = cleanId(userId);
        if (cleanedId.isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be empty.");
        }

        User user = usersById.get(cleanedId);
        if (user == null) {
            throw new IllegalArgumentException("The user '" + cleanedId + "' does not exist.");
        }

        if (newParentGroup == null) {
            newParentGroup = root;
        }

        UserGroup oldParentGroup = findParentGroup(root, user);
        if (oldParentGroup == newParentGroup) {
            throw new IllegalArgumentException("The user '" + cleanedId + "' is already in group '"
                    + newParentGroup.getId() + "'.");
        }

        if (oldParentGroup != null) {
            oldParentGroup.removeChild(user);
        }
        newParentGroup.addChild(user);
    }

    // Recursively searches the group tree to find which group currently holds a user/group.
    private UserGroup findParentGroup(UserGroup currentGroup, TreeComponent targetComponent) {
        for (TreeComponent child : currentGroup.getChildren()) {
            if (child == targetComponent) {
                return currentGroup;
            }

            if (child instanceof UserGroup) {
                UserGroup result = findParentGroup((UserGroup) child, targetComponent);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }


    /*Checks whether every user/group ID is valid.*/
    public String verifyAllIds() {
        List<String> problems = new ArrayList<String>();
        Set<String> seenIds = new HashSet<String>();
        checkIdsRecursive(root, seenIds, problems);

        if (problems.isEmpty()) {
            return "All user and group IDs are valid.\n\nNo duplicate IDs were found and no IDs contain spaces.";
        }

        StringBuilder message = new StringBuilder();
        message.append("Some IDs are invalid:\n\n");
        for (String problem : problems) {
            message.append("- ").append(problem).append("\n");
        }
        return message.toString();
    }

    private void checkIdsRecursive(TreeComponent component, Set<String> seenIds, List<String> problems) {
        String id = component.getId();

        if (id.contains(" ")) {
            problems.add("ID '" + id + "' contains a space.");
        }

        if (seenIds.contains(id)) {
            problems.add("Duplicate ID found: '" + id + "'.");
        } else {
            seenIds.add(id);
        }

        if (component instanceof UserGroup) {
            UserGroup group = (UserGroup) component;
            for (TreeComponent child : group.getChildren()) {
                checkIdsRecursive(child, seenIds, problems);
            }
        }
    }

    // Find the user with the newest lastUpdateTime value.
    public User findLastUpdatedUser() {
        User latestUser = null;
        long latestTime = 0L;

        for (User user : usersById.values()) {
            if (user.getLastUpdateTime() > latestTime) {
                latestTime = user.getLastUpdateTime();
                latestUser = user;
            }
        }

        return latestUser;
    }

    // Removes extra spaces.
    private String cleanId(String id) {
        return id == null ? "" : id.trim();
    }

    // Keeps the program from adding blank IDs or duplicate IDs.
    private void validateNewId(String id) {
        if (id.isEmpty()) {
            throw new IllegalArgumentException("ID cannot be empty.");
        }
        if (idExists(id)) {
            throw new IllegalArgumentException("The ID '" + id + "' already exists.");
        }
    }
}
