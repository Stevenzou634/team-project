package interface_adapter.signup;

import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import use_case.signup.SignupOutputBoundary;
import use_case.signup.SignupOutputData;

/**
 * The Presenter for the Signup Use Case.
 */
public class SignupPresenter implements SignupOutputBoundary {

    /** The signup view model. */
    private final SignupViewModel signupViewModel;
    /** The login view model. */
    private final LoginViewModel loginViewModel;
    /** The view manager model. */
    private final ViewManagerModel viewManagerModel;

    /**
     * Creates a signup presenter instance.
     * @param providedViewManagerModel the view manager model
     * @param providedSignupViewModel the signup view model
     * @param providedLoginViewModel the login view model
     */
    public SignupPresenter(final ViewManagerModel providedViewManagerModel,
                           final SignupViewModel providedSignupViewModel,
                           final LoginViewModel providedLoginViewModel) {
        this.viewManagerModel = providedViewManagerModel;
        this.signupViewModel = providedSignupViewModel;
        this.loginViewModel = providedLoginViewModel;
    }

    /**
     * Prepare success view.
     * @param response the response
     */
    @Override
    public void prepareSuccessView(final SignupOutputData response) {
        // On success, switch to the login view.
        final LoginState loginState = loginViewModel.getState();
        loginState.setUsername(response.getUsername());
        loginViewModel.notifyStateChanged();

        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    /**
     * Prepare fail view.
     * @param error the error
     */
    @Override
    public void prepareFailView(final String error) {
        final SignupState signupState = signupViewModel.getState();
        signupState.setUsernameError(error);
        signupViewModel.notifyStateChanged();
    }

    /**
     * Switch to login view.
     */
    @Override
    public void switchToLoginView() {
        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}
