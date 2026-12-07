package use_case.logout;

/**
 * The Logout Interactor.
 */
public class LogoutInteractor implements LogoutInputBoundary {
    /** The user data access object. */
    private final LogoutUserDataAccessInterface userDataAccessObject;
    /** The logout presenter. */
    private final LogoutOutputBoundary logoutPresenter;

    /**
     * Creates a logout interactor instance.
     * @param userDataAccessInterface the user data access interface
     * @param logoutOutputBoundary the logout output boundary
     */
    public LogoutInteractor(final LogoutUserDataAccessInterface
            userDataAccessInterface,
                            final LogoutOutputBoundary logoutOutputBoundary) {
        this.userDataAccessObject = userDataAccessInterface;
        this.logoutPresenter = logoutOutputBoundary;
    }

    /**
     * Execute.
     */
    @Override
    public void execute() {
        final String username = userDataAccessObject.getCurrentUsername();
        userDataAccessObject.setCurrentUsername(null);

        final LogoutOutputData logoutOutputData = new LogoutOutputData(
                username);
        logoutPresenter.prepareSuccessView(logoutOutputData);
    }
}
