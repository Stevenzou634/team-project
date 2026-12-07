package interface_adapter.get_ephemeris;

import java.util.ArrayList;
import java.util.List;

/**
 * View Model for the Get Ephemeris Use Case.
 */
public class GetEphemerisViewModel {

    /** The state. */
    private GetEphemerisState state = new GetEphemerisState();
    /** The listeners. */
    private final List<GetEphemerisViewModelListener> listeners =
            new ArrayList<>();

    /**
     * Returns the state.
     * @return the state
     */
    public GetEphemerisState getState() {
        return state;
    }
    /**
     * Updates the state.
     * @param providedState the state
     */
    public void setState(final GetEphemerisState providedState) {
        this.state = providedState;
    }

    /**
     * Notifies listeners when the state changes.
     */
    public void notifyStateChanged() {
        for (GetEphemerisViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }

    /**
     * Adds a listener to the View Model.
     * @param listener the listener to add
     */
    public void addViewModelListener(final GetEphemerisViewModelListener
            listener) {
        listeners.add(listener);
    }
}
