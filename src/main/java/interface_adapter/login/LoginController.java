package interface_adapter.login;

import use_case.login.LoginInputBoundary;
import use_case.login.LoginInputData;

/**
 * The controller for the Login Use Case.
 */
public class LoginController {

    /** The login use case interactor. */
    private final LoginInputBoundary loginUseCaseInteractor;

    /**
     * Creates a login controller instance.
     * @param providedLoginUseCaseInteractor the login use case interactor
     */
    public LoginController(final LoginInputBoundary
            providedLoginUseCaseInteractor) {
        this.loginUseCaseInteractor = providedLoginUseCaseInteractor;
    }

    /**
     * Executes the Login Use Case.
     * @param username the username of the user logging in
     * @param password the password of the user logging in
     */
    public void execute(final String username, final String password) {
        final LoginInputData loginInputData = new LoginInputData(
                username, password);

        loginUseCaseInteractor.execute(loginInputData);
    }
}
