package entity;

/**
 * Factory for creating User objects.
 */
public class UserFactory {

    /**
     * Create.
     * @param username the username
     * @param password the password
     * @return the created value
     */
    public User create(final String username, final String password) {
        return new User(username, password);
    }
}
