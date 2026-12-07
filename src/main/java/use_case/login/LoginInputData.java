package use_case.login;

/**
 * The Input Data for the Login Use Case.
 */
public class LoginInputData {

    /** The username. */
    private final String username;
    /** The password. */
    private final String password;

    /**
     * Creates a login input data instance.
     * @param providedUsername the username
     * @param providedPassword the password
     */
    public LoginInputData(final String providedUsername,
            final String providedPassword) {
        this.username = providedUsername;
        this.password = providedPassword;
    }

    /**
     * Returns the username.
     * @return the username
     */
    String getUsername() {
        return username;
    }
    /**
     * Returns the password.
     * @return the password
     */
    String getPassword() {
        return password;
    }
}
