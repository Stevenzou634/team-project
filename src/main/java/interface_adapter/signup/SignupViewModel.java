package interface_adapter.signup;

import java.util.ArrayList;
import java.util.List;

/**
 * The ViewModel for the Signup View.
 */
public class SignupViewModel {

    /** The title label. */
    public static final String TITLE_LABEL = "Sign Up View";
    /** The username label. */
    public static final String USERNAME_LABEL = "Choose username";
    /** The password label. */
    public static final String PASSWORD_LABEL = "Choose password";
    /** The repeat password label. */
    public static final String REPEAT_PASSWORD_LABEL = "Enter password again";

    /** The signup button label. */
    public static final String SIGNUP_BUTTON_LABEL = "Sign up";
    /** The clear button label. */
    public static final String CLEAR_BUTTON_LABEL = "Clear";

    /** The to login button label. */
    public static final String TO_LOGIN_BUTTON_LABEL = "Go to Login";

    /** The listeners. */
    private final List<SignupViewModelListener> listeners = new ArrayList<>();

    /** The view name. */
    public static final String VIEW_NAME = "sign up";

    /** The state. */
    private SignupState state = new SignupState();

    /**
     * Returns the state.
     * @return the state
     */
    public SignupState getState() {
        return this.state;
    }
    /**
     * Updates the state.
     * @param providedState the state
     */
    public void setState(final SignupState providedState) {
        this.state = providedState;
    }

    /**
     * Adds the listener.
     * @param listener the listener
     */
    public void addListener(final SignupViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notify state changed.
     */
    public void notifyStateChanged() {
        for (SignupViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
