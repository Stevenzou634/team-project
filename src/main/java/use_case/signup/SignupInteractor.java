package use_case.signup;

import entity.User;
import entity.UserFactory;

/**
 * The Signup Interactor.
 */
public class SignupInteractor implements SignupInputBoundary {
    /** The user data access object. */
    private final SignupUserDataAccessInterface userDataAccessObject;
    /** The user presenter. */
    private final SignupOutputBoundary userPresenter;
    /** The user factory. */
    private final UserFactory userFactory;

    /**
     * Creates a signup interactor instance.
     * @param signupDataAccessInterface the signup data access interface
     * @param signupOutputBoundary the signup output boundary
     * @param providedUserFactory the user factory
     */
    public SignupInteractor(final SignupUserDataAccessInterface
            signupDataAccessInterface,
                            final SignupOutputBoundary signupOutputBoundary,
                            final UserFactory providedUserFactory) {
        this.userDataAccessObject = signupDataAccessInterface;
        this.userPresenter = signupOutputBoundary;
        this.userFactory = providedUserFactory;
    }

    /**
     * Execute.
     * @param signupInputData the signup input data
     */
    @Override
    public void execute(final SignupInputData signupInputData) {
        if (userDataAccessObject.existsByName(signupInputData.getUsername())) {
            userPresenter.prepareFailView("User already exists.");
        } else if (!signupInputData.getPassword().equals(signupInputData
                .getRepeatPassword())) {
            userPresenter.prepareFailView("Passwords don't match.");
        } else if ("".equals(signupInputData.getPassword())) {
            userPresenter.prepareFailView("New password cannot be empty");
        } else if ("".equals(signupInputData.getUsername())) {
            userPresenter.prepareFailView("Username cannot be empty");
        } else {
            final User user = userFactory.create(signupInputData.getUsername(),
                                                 signupInputData.getPassword());
            userDataAccessObject.save(user);

            final SignupOutputData signupOutputData = new SignupOutputData(user
                    .getUsername());
            userPresenter.prepareSuccessView(signupOutputData);
        }
    }

    /**
     * Switch to login view.
     */
    @Override
    public void switchToLoginView() {
        userPresenter.switchToLoginView();
    }
}
