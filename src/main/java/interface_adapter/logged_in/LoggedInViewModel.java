package interface_adapter.logged_in;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model shared by the views shown while a user is logged in (MainView
 * and UserView).
 */
public class LoggedInViewModel {

    /** The listeners. */
    private final List<LoggedInViewModelListener> listeners = new ArrayList<>();

    /** The main view, shown right after logging in. */
    public static final String VIEW_NAME = "main";

    /**
     * The user view, with account actions such as changing the password and
     * logging out.
     */
    public static final String USER_VIEW_NAME = "user";

    /** The state. */
    private LoggedInState state = new LoggedInState();

    /**
     * Returns the state.
     * @return the state
     */
    public LoggedInState getState() {
        return this.state;
    }
    /**
     * Updates the state.
     * @param providedState the state
     */
    public void setState(final LoggedInState providedState) {
        this.state = providedState;
    }

    /**
     * Adds the listener.
     * @param listener the listener
     */
    public void addListener(final LoggedInViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notify state changed.
     */
    public void notifyStateChanged() {
        for (LoggedInViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
