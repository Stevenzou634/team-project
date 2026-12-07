package interface_adapter.signup;

import use_case.signup.SignupInputBoundary;
import use_case.signup.SignupInputData;

/**
 * Controller for the Signup Use Case.
 */
public class SignupController {

    /** The user signup use case interactor. */
    private final SignupInputBoundary userSignupUseCaseInteractor;

    /**
     * Creates a signup controller instance.
     * @param providedUserSignupUseCaseInteractor the user signup use case
     * interactor
     */
    public SignupController(final SignupInputBoundary
            providedUserSignupUseCaseInteractor) {
        this.userSignupUseCaseInteractor = providedUserSignupUseCaseInteractor;
    }

    /**
     * Executes the Signup Use Case.
     * @param username the username to sign up
     * @param password1 the password
     * @param password2 the password repeated
     */
    public void execute(final String username, final String password1,
            final String password2) {
        final SignupInputData signupInputData = new SignupInputData(
                username, password1, password2);

        userSignupUseCaseInteractor.execute(signupInputData);
    }

    /**
     * Executes the "switch to LoginView" Use Case.
     */
    public void switchToLoginView() {
        userSignupUseCaseInteractor.switchToLoginView();
    }
}
