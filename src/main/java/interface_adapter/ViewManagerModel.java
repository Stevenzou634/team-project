package interface_adapter;

import java.util.ArrayList;
import java.util.List;

/**
 * Model for the View Manager. Its state is the name of the View which
 * is currently active. An initial state of "" is used.
 */
public class ViewManagerModel {

    /** The listeners. */
    private final List<ViewManagerModelListener> listeners = new ArrayList<>();

    /** The current view name. */
    private String currentViewName = "";

    /**
     * Returns the current view name.
     * @return the current view name
     */
    public String getCurrentViewName() {
        return this.currentViewName;
    }
    /**
     * Updates the state.
     * @param providedCurrentViewName the current view name
     */
    public void setState(final String providedCurrentViewName) {
        this.currentViewName = providedCurrentViewName;
    }

    /**
     * Adds the listener.
     * @param listener the listener
     */
    public void addListener(final ViewManagerModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notify view changed.
     */
    public void notifyViewChanged() {
        for (ViewManagerModelListener listener : listeners) {
            listener.viewChanged();
        }
    }

}
