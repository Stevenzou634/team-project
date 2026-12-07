package interface_adapter.explore;

import java.util.ArrayList;
import java.util.List;

/**
 * The ViewModel for the Explore View.
 */
public class ExploreViewModel {

    /** The view name. */
    public static final String VIEW_NAME = "explore";

    /** The title label. */
    public static final String TITLE_LABEL = "Explore";
    /** The back button label. */
    public static final String BACK_BUTTON_LABEL = "Back";
    /** The image error message. */
    public static final String IMAGE_ERROR_MESSAGE =
            "This photo could not be loaded.";

    /** The listeners. */
    private final List<ExploreViewModelListener> listeners = new ArrayList<>();

    /** The state. */
    private ExploreState state = new ExploreState();

    /**
     * Gets the current explore state.
     * @return The current explore state.
     */
    public ExploreState getState() {
        return this.state;
    }
    /**
     * Replaces the current explore state.
     * @param providedState The new explore state.
     */
    public void setState(final ExploreState providedState) {
        this.state = providedState;
    }

    /**
     * Adds a listener to be notified when the state changes.
     * @param listener The listener to add.
     */
    public void addListener(final ExploreViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies all listeners that the state has changed.
     */
    public void notifyStateChanged() {
        for (ExploreViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
