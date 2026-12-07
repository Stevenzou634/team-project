package interface_adapter.saved_queries;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

/**
 * Stores the state of the saved queries view and notifies
 * its listeners when the state changes.
 */
public class SavedQueriesViewModel {
    /** The view name. */
    public static final String VIEW_NAME = "saved queries";

    /** The listeners. */
    private final List<Runnable> listeners = new ArrayList<>();

    /** The state. */
    private SavedQueriesState state = new SavedQueriesState(
            Collections.emptyList(), -1, "", "");

    /**
     * Gets the current state of the saved queries view.
     * @return The current SavedQueriesState.
     */
    public SavedQueriesState getState() {
        return state;
    }
    /**
     * Updates the current state and notifies all registered listeners.
     * @param providedState The new state of the saved queries view.
     */
    public void setState(final SavedQueriesState providedState) {
        this.state = providedState;

        for (Runnable listener : listeners) {
            listener.run();
        }
    }

    /**
     * Registers a listener to be notified when the state changes.
     * @param listener The listener to be registered.
     */
    public void addListener(final Runnable listener) {
        listeners.add(listener);
    }

    /**
     * Resets the saved queries view to its initial empty state.
     */
    public void clear() {
        setState(new SavedQueriesState(
                Collections.emptyList(), -1, "", ""));
    }
}
