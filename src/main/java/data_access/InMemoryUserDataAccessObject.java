package data_access;

import java.util.HashMap;
import java.util.Map;

import entity.User;
import use_case.login.LoginUserDataAccessInterface;
import use_case.logout.LogoutUserDataAccessInterface;
import use_case.signup.SignupUserDataAccessInterface;

/**
 * In-memory implementation of the user DAO, used for testing.
 * Nothing is saved to a file, so every test starts with an empty store.
 */
public class InMemoryUserDataAccessObject implements
        SignupUserDataAccessInterface,
        LoginUserDataAccessInterface,
        LogoutUserDataAccessInterface {

    /** The users. */
    private final Map<String, User> users = new HashMap<>();
    /** The current username. */
    private String currentUsername;

    /**
     * Exists by name.
     * @param username the username
     * @return whether the condition is satisfied
     */
    @Override
    public boolean existsByName(final String username) {
        return users.containsKey(username);
    }
    /**
     * Save.
     * @param user the user
     */
    @Override
    public void save(final User user) {
        users.put(user.getUsername(), user);
    }

    /**
     * Get.
     * @param username the username
     * @return the
     */
    @Override
    public User get(final String username) {
        return users.get(username);
    }
    /**
     * Updates the current username.
     * @param username the username
     */
    @Override
    public void setCurrentUsername(final String username) {
        this.currentUsername = username;
    }

    /**
     * Returns the current username.
     * @return the current username
     */
    @Override
    public String getCurrentUsername() {
        return currentUsername;
    }
}
