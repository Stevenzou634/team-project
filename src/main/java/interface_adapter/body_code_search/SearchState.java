package interface_adapter.body_code_search;

import java.util.Objects;

/** Immutable lifecycle and presentation state for the search dialog. */
public class SearchState {

    /** The available search cards inside the dialog. */
    public enum SearchModes { MAJOR_BODY, SMALL_BODY }

    /** Explicit lifecycle phases of the search dialog. */
    public enum Lifecycle {
        /** The hidden. */
        HIDDEN,
        /** The selecting major body. */
        SELECTING_MAJOR_BODY,
        /** The selecting small body. */
        SELECTING_SMALL_BODY,
        /** The searching. */
        SEARCHING,
        /** The results ready. */
        RESULTS_READY,
        /** The confirming. */
        CONFIRMING,
        /** The search failed. */
        SEARCH_FAILED
    }

    /** The search mode. */
    private final SearchModes searchMode;
    /** The lifecycle. */
    private final Lifecycle lifecycle;

    /**
     * Creates the default hidden dialog state with major-body mode selected.
     */
    public SearchState() {
        this(SearchModes.MAJOR_BODY, Lifecycle.HIDDEN);
    }

    /** Creates a visible state with the supplied search card active.
     * @param providedSearchMode the search mode
     */
    public SearchState(final SearchModes providedSearchMode) {
        this(providedSearchMode, LifecycleForMode.of(providedSearchMode));
    }

    /** Creates a state with an explicit active card and visibility.
     * @param inputProvidedSearchMode the search mode
     * @param isDisplayed the is displayed
     */
    public SearchState(final SearchModes inputProvidedSearchMode,
            final boolean isDisplayed) {
        this(inputProvidedSearchMode, isDisplayed
                ? LifecycleForMode.of(inputProvidedSearchMode)
                : Lifecycle.HIDDEN);
    }

    /** Creates a state with an explicit mode and lifecycle phase.
     * @param inputInputProvidedSearchMode the search mode
     * @param providedLifecycle the lifecycle
     */
    public SearchState(final SearchModes inputInputProvidedSearchMode,
            final Lifecycle providedLifecycle) {
        this.searchMode = Objects.requireNonNull(inputInputProvidedSearchMode,
                "searchMode must not be null");
        this.lifecycle = Objects.requireNonNull(providedLifecycle,
                "lifecycle must not be null");
    }

    /** Returns the active search card.
     * @return the search mode
     */
    public SearchModes getSearchMode() {
        return searchMode;
    }
    /** Returns the current lifecycle phase.
     * @return the lifecycle
     */
    public Lifecycle getLifecycle() {
        return lifecycle;
    }
    /** Returns whether the search dialog is displayed.
     * @return whether the condition is satisfied
     */
    public boolean getIsDisplayed() {
        return lifecycle != Lifecycle.HIDDEN;
    }
    /** Returns whether the dialog is currently searching.
     * @return whether the condition is satisfied
     */
    public boolean isSearching() {
        return lifecycle == Lifecycle.SEARCHING;
    }
    /** Returns whether results are ready for selection.
     * @return whether the condition is satisfied
     */
    public boolean hasResultsReady() {
        return lifecycle == Lifecycle.RESULTS_READY;
    }
    /** Creates a hidden state while preserving the selected mode.
     * @return this search state instance
     */
    public SearchState hide() {
        return new SearchState(searchMode, Lifecycle.HIDDEN);
    }
    /** Creates a selecting state for the supplied mode.
     * @param mode the mode
     * @return this search state instance
     */
    public SearchState selectMode(final SearchModes mode) {
        Objects.requireNonNull(mode, "mode must not be null");
        return new SearchState(mode, LifecycleForMode.of(mode));
    }

    /** Creates the searching state while preserving the selected mode.
     * @return this search state instance
     */
    public SearchState startSearching() {
        return getIsDisplayed()
                ? new SearchState(searchMode, Lifecycle.SEARCHING)
                : this;
    }

    /** Creates the results-ready state.
     * @return this search state instance
     */
    public SearchState resultsReady() {
        return new SearchState(searchMode, Lifecycle.RESULTS_READY);
    }
    /** Creates the confirmation state.
     * @return this search state instance
     */
    public SearchState confirming() {
        return new SearchState(searchMode, Lifecycle.CONFIRMING);
    }
    /** Creates the search-failed state.
     * @return this search state instance
     */
    public SearchState searchFailed() {
        return new SearchState(searchMode, Lifecycle.SEARCH_FAILED);
    }
    /** Returns the selecting lifecycle associated with a search mode. */
    private static final class LifecycleForMode {
        private LifecycleForMode() { }

        private static Lifecycle of(final SearchModes mode) {
            return mode == SearchModes.MAJOR_BODY
                    ? Lifecycle.SELECTING_MAJOR_BODY
                    : Lifecycle.SELECTING_SMALL_BODY;
        }
    }
}
