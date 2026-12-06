package interface_adapter.body_code_search;

import java.util.Objects;

/** Immutable lifecycle and presentation state for the search dialog. */
public class SearchState {

    /** The available search cards inside the dialog. */
    public enum SearchModes { MAJOR_BODY, SMALL_BODY }

    /** Explicit lifecycle phases of the search dialog. */
    public enum Lifecycle {
        HIDDEN,
        SELECTING_MAJOR_BODY,
        SELECTING_SMALL_BODY,
        SEARCHING,
        RESULTS_READY,
        CONFIRMING,
        SEARCH_FAILED
    }

    private final SearchModes searchMode;
    private final Lifecycle lifecycle;

    /** Creates the default hidden dialog state with major-body mode selected. */
    public SearchState() {
        this(SearchModes.MAJOR_BODY, Lifecycle.HIDDEN);
    }

    /** Creates a visible state with the supplied search card active. */
    public SearchState(SearchModes searchMode) {
        this(searchMode, LifecycleForMode.of(searchMode));
    }

    /** Creates a state with an explicit active card and visibility. */
    public SearchState(SearchModes searchMode, boolean isDisplayed) {
        this(searchMode, isDisplayed
                ? LifecycleForMode.of(searchMode)
                : Lifecycle.HIDDEN);
    }

    /** Creates a state with an explicit mode and lifecycle phase. */
    public SearchState(SearchModes searchMode, Lifecycle lifecycle) {
        this.searchMode = Objects.requireNonNull(searchMode, "searchMode must not be null");
        this.lifecycle = Objects.requireNonNull(lifecycle, "lifecycle must not be null");
    }

    /** Returns the active search card. */
    public SearchModes getSearchMode() { return searchMode; }

    /** Returns the current lifecycle phase. */
    public Lifecycle getLifecycle() { return lifecycle; }

    /** Returns whether the search dialog is displayed. */
    public boolean getIsDisplayed() { return lifecycle != Lifecycle.HIDDEN; }

    /** Returns whether the dialog is currently searching. */
    public boolean isSearching() { return lifecycle == Lifecycle.SEARCHING; }

    /** Returns whether results are ready for selection. */
    public boolean hasResultsReady() { return lifecycle == Lifecycle.RESULTS_READY; }

    /** Creates a hidden state while preserving the selected mode. */
    public SearchState hide() {
        return new SearchState(searchMode, Lifecycle.HIDDEN);
    }

    /** Creates a selecting state for the supplied mode. */
    public SearchState selectMode(SearchModes mode) {
        Objects.requireNonNull(mode, "mode must not be null");
        return new SearchState(mode, LifecycleForMode.of(mode));
    }

    /** Creates the searching state while preserving the selected mode. */
    public SearchState startSearching() {
        return getIsDisplayed()
                ? new SearchState(searchMode, Lifecycle.SEARCHING)
                : this;
    }

    /** Creates the results-ready state. */
    public SearchState resultsReady() {
        return new SearchState(searchMode, Lifecycle.RESULTS_READY);
    }

    /** Creates the confirmation state. */
    public SearchState confirming() {
        return new SearchState(searchMode, Lifecycle.CONFIRMING);
    }

    /** Creates the search-failed state. */
    public SearchState searchFailed() {
        return new SearchState(searchMode, Lifecycle.SEARCH_FAILED);
    }

    /** Returns the selecting lifecycle associated with a search mode. */
    private static final class LifecycleForMode {
        private LifecycleForMode() { }

        private static Lifecycle of(SearchModes mode) {
            return mode == SearchModes.MAJOR_BODY
                    ? Lifecycle.SELECTING_MAJOR_BODY
                    : Lifecycle.SELECTING_SMALL_BODY;
        }
    }
}
