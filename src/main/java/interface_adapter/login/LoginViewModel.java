package interface_adapter.login;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the Login View.
 */
public class LoginViewModel {

    /** The listeners. */
    private final List<LoginViewModelListener> listeners = new ArrayList<>();

    /** The view name. */
    public static final String VIEW_NAME = "log in";

    /** The state. */
    private LoginState state = new LoginState();

    /**
     * Returns the state.
     * @return the state
     */
    public LoginState getState() {
        return this.state;
    }
    /**
     * Updates the state.
     * @param providedState the state
     */
    public void setState(final LoginState providedState) {
        this.state = providedState;
    }

    /**
     * Adds the listener.
     * @param listener the listener
     */
    public void addListener(final LoginViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notify state changed.
     */
    public void notifyStateChanged() {
        for (LoginViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }

}
