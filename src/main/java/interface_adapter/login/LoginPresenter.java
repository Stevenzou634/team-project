package interface_adapter.login;

import interface_adapter.ViewManagerModel;
import interface_adapter.logged_in.LoggedInState;
import interface_adapter.logged_in.LoggedInViewModel;
import use_case.login.LoginOutputBoundary;
import use_case.login.LoginOutputData;

/**
 * The Presenter for the Login Use Case.
 */
public class LoginPresenter implements LoginOutputBoundary {

    /** The login view model. */
    private final LoginViewModel loginViewModel;
    /** The logged in view model. */
    private final LoggedInViewModel loggedInViewModel;
    /** The view manager model. */
    private final ViewManagerModel viewManagerModel;

    /**
     * Creates a login presenter instance.
     * @param providedViewManagerModel the view manager model
     * @param providedLoggedInViewModel the logged in view model
     * @param providedLoginViewModel the login view model
     */
    public LoginPresenter(final ViewManagerModel providedViewManagerModel,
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
    public void prepareSuccessView(final LoginOutputData response) {
        // On success, update the loggedInViewModel's state
        final LoggedInState loggedInState = loggedInViewModel.getState();
        loggedInState.setUsername(response.getUsername());
        this.loggedInViewModel.notifyStateChanged();

        // and clear everything from the LoginViewModel's state
        this.loginViewModel.setState(new LoginState());
        this.loginViewModel.notifyStateChanged();

        // switch to the logged in view
        this.viewManagerModel.setState(LoggedInViewModel.VIEW_NAME);
        this.viewManagerModel.notifyViewChanged();
    }

    /**
     * Prepare fail view.
     * @param error the error
     */
    @Override
    public void prepareFailView(final String error) {
        final LoginState loginState = loginViewModel.getState();
        loginState.setLoginError(error);
        loginViewModel.notifyStateChanged();
    }
}
