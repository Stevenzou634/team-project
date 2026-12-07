package interface_adapter.signup;

/**
 * The state for the Signup View Model.
 */
public class SignupState {
    /** The username. */
    private String username = "";
    /** The username error. */
    private String usernameError;
    /** The password. */
    private String password = "";
    /** The password error. */
    private String passwordError;
    /** The repeat password. */
    private String repeatPassword = "";
    /** The repeat password error. */
    private String repeatPasswordError;

    /**
     * Returns the username.
     * @return the username
     */
    public String getUsername() {
        return username;
    }
    /**
     * Returns the username error.
     * @return the username error
     */
    public String getUsernameError() {
        return usernameError;
    }
    /**
     * Returns the password.
     * @return the password
     */
    public String getPassword() {
        return password;
    }
    /**
     * Returns the password error.
     * @return the password error
     */
    public String getPasswordError() {
        return passwordError;
    }
    /**
     * Returns the repeat password.
     * @return the repeat password
     */
    public String getRepeatPassword() {
        return repeatPassword;
    }
    /**
     * Returns the repeat password error.
     * @return the repeat password error
     */
    public String getRepeatPasswordError() {
        return repeatPasswordError;
    }
    /**
     * Updates the username.
     * @param providedUsername the username
     */
    public void setUsername(final String providedUsername) {
        this.username = providedUsername;
    }

    /**
     * Updates the username error.
     * @param providedUsernameError the username error
     */
    public void setUsernameError(final String providedUsernameError) {
        this.usernameError = providedUsernameError;
    }

    /**
     * Updates the password.
     * @param providedPassword the password
     */
    public void setPassword(final String providedPassword) {
        this.password = providedPassword;
    }

    /**
     * Updates the password error.
     * @param providedPasswordError the password error
     */
    public void setPasswordError(final String providedPasswordError) {
        this.passwordError = providedPasswordError;
    }

    /**
     * Updates the repeat password.
     * @param providedRepeatPassword the repeat password
     */
    public void setRepeatPassword(final String providedRepeatPassword) {
        this.repeatPassword = providedRepeatPassword;
    }

    /**
     * Updates the repeat password error.
     * @param providedRepeatPasswordError the repeat password error
     */
    public void setRepeatPasswordError(final String
            providedRepeatPasswordError) {
        this.repeatPasswordError = providedRepeatPasswordError;
    }

    /**
     * To string.
     * @return the resulting string
     */
    @Override
    public String toString() {
        return "SignupState{"
                + "username='" + username + '\''
                + ", password='" + password + '\''
                + ", repeatPassword='" + repeatPassword + '\''
                + '}';
    }
}
