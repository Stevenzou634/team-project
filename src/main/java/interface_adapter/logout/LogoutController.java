package interface_adapter.logout;

import use_case.logout.LogoutInputBoundary;

/**
 * The controller for the Logout Use Case.
 */
public class LogoutController {

    /** The logout use case interactor. */
    private final LogoutInputBoundary logoutUseCaseInteractor;

    /**
     * Creates a logout controller instance.
     * @param providedLogoutUseCaseInteractor the logout use case interactor
     */
    public LogoutController(final LogoutInputBoundary
            providedLogoutUseCaseInteractor) {
        this.logoutUseCaseInteractor = providedLogoutUseCaseInteractor;
    }

    /**
     * Executes the Logout Use Case.
     */
    public void execute() {
        logoutUseCaseInteractor.execute();
    }
}
