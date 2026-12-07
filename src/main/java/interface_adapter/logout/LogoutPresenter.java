package interface_adapter.logout;

import interface_adapter.ViewManagerModel;
import interface_adapter.logged_in.LoggedInState;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import use_case.logout.LogoutOutputBoundary;
import use_case.logout.LogoutOutputData;

/**
 * The Presenter for the Logout Use Case.
 */
public class LogoutPresenter implements LogoutOutputBoundary {

    /** The logged in view model. */
    private final LoggedInViewModel loggedInViewModel;
    /** The view manager model. */
    private final ViewManagerModel viewManagerModel;
    /** The login view model. */
    private final LoginViewModel loginViewModel;

    /**
     * Creates a logout presenter instance.
     * @param providedViewManagerModel the view manager model
     * @param providedLoggedInViewModel the logged in view model
     * @param providedLoginViewModel the login view model
     */
    public LogoutPresenter(final ViewManagerModel providedViewManagerModel,
                           final LoggedInViewModel providedLoggedInViewModel,
                           final LoginViewModel providedLoginViewModel) {
        this.viewManagerModel = providedViewManagerModel;
        this.loggedInViewModel = providedLoggedInViewModel;
        this.loginViewModel = providedLoginViewModel;
    }

    /**
     * Prepare success view.
     * @param response the response
     */
    @Override
    public void prepareSuccessView(final LogoutOutputData response) {
        // Clear the logged-in user from the main view.
        final LoggedInState loggedInState = loggedInViewModel.getState();
        loggedInState.setUsername("");
        loggedInViewModel.setState(loggedInState);
        loggedInViewModel.notifyStateChanged();

        // Pre-fill the login view with the user who just logged out.
        final LoginState loginState = loginViewModel.getState();
        loginState.setUsername(response.getUsername());
        loginState.setPassword("");
        loginState.setLoginError(null);
        loginViewModel.setState(loginState);
        loginViewModel.notifyStateChanged();

        // Switch to the login view.
        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}
