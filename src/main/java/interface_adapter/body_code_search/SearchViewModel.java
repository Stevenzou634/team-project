package interface_adapter.body_code_search;

import use_case.body_code_search.SearchOutputData;

import java.util.ArrayList;
import java.util.List;

/** Holds presentation state and normalized results for the search dialog. */
public class SearchViewModel {
    /** The state. */
    private SearchState state = new SearchState();
    /** The search output data. */
    private SearchOutputData searchOutputData;


    /** The listeners. */
    private final List<SearchViewModelListener> listeners = new ArrayList<>();

    /** Returns the current dialog display and mode state.
     * @return the state
     */
    public SearchState getState() {
        return this.state;
    }
    /** Replaces the dialog state.
     * @param providedState the state
     */
    public void setState(final SearchState providedState) {
        this.state = providedState;
    }

    /**
     * Returns the latest result table, or {@code null} before a search
     * completes.
     * @return the search output data
     */
    public SearchOutputData getSearchOutputData() {
        return searchOutputData;
    }
    /** Stores the latest normalized result table.
     * @param providedSearchOutputData the search output data
     */
    public void setSearchOutputData(final SearchOutputData
            providedSearchOutputData) {
        this.searchOutputData = providedSearchOutputData;
    }

    /**
     * Registers a view that should be notified when presentation state changes.
     * @param listener the listener
     */
    public void addListener(final SearchViewModelListener listener) {
        listeners.add(listener);
    }

    /** Notifies all registered search views that state or results changed. */
    public void notifyStateChanged() {
        for (SearchViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
