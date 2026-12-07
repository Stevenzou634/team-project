package use_case.logout;

/**
 * Output Data for the Logout Use Case.
 */
public class LogoutOutputData {

    /** The username. */
    private final String username;

    /**
     * Creates a logout output data instance.
     * @param providedUsername the username
     */
    public LogoutOutputData(final String providedUsername) {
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
