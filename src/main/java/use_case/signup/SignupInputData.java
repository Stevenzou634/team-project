package use_case.signup;

/**
 * The Input Data for the Signup Use Case.
 */
public class SignupInputData {

    /** The username. */
    private final String username;
    /** The password. */
    private final String password;
    /** The repeat password. */
    private final String repeatPassword;

    /**
     * Creates a signup input data instance.
     * @param providedUsername the username
     * @param providedPassword the password
     * @param providedRepeatPassword the repeat password
     */
    public SignupInputData(final String providedUsername,
            final String providedPassword,
            final String providedRepeatPassword) {
        this.username = providedUsername;
        this.password = providedPassword;
        this.repeatPassword = providedRepeatPassword;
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
    /**
     * Returns the repeat password.
     * @return the repeat password
     */
    public String getRepeatPassword() {
        return repeatPassword;
    }
}
