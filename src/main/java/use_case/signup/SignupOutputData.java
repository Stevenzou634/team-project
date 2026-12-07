package use_case.signup;

/**
 * Output Data for the Signup Use Case.
 */
public class SignupOutputData {

    /** The username. */
    private final String username;

    /**
     * Creates a signup output data instance.
     * @param providedUsername the username
     */
    public SignupOutputData(final String providedUsername) {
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
