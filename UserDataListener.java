/*
 * This listener is used by the GUI.
 * When a user's data changes, the open UserView windows refresh automatically.
 */
public interface UserDataListener {
    void userDataChanged(User user);
}
