package interface_adapter.login;

/**
 * The state for the Login View Model.
 */
public class LoginState {
    /** The username. */
    private String username = "";
    /** The login error. */
    private String loginError;
    /** The password. */
    private String password = "";

    /**
     * Returns the username.
     * @return the username
     */
    public String getUsername() {
        return username;
    }
    /**
     * Returns the login error.
     * @return the login error
     */
    public String getLoginError() {
        return loginError;
    }
    /**
     * Returns the password.
     * @return the password
     */
    public String getPassword() {
        return password;
    }
    /**
     * Updates the username.
     * @param providedUsername the username
     */
    public void setUsername(final String providedUsername) {
        this.username = providedUsername;
    }

    /**
     * Updates the login error.
     * @param usernameError the username error
     */
    public void setLoginError(final String usernameError) {
        this.loginError = usernameError;
    }

    /**
     * Updates the password.
     * @param providedPassword the password
     */
    public void setPassword(final String providedPassword) {
        this.password = providedPassword;
    }

}
