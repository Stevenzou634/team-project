package use_case.login;

/**
 * Output Data for the Login Use Case.
 */
public class LoginOutputData {

    /** The username. */
    private final String username;

    /**
     * Creates a login output data instance.
     * @param providedUsername the username
     */
    public LoginOutputData(final String providedUsername) {
        this.username = providedUsername;
    }

    /**
     * Returns the username.
     * @return the username
     */
    public String getUsername() {
        return username;
    }
}
