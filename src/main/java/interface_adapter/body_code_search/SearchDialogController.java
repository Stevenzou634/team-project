package interface_adapter.body_code_search;

import java.util.Objects;

/** Coordinates search-dialog state changes and body-selection confirmation. */
public class SearchDialogController {
    /** The search view model. */
    private final SearchViewModel searchViewModel;
    /** The body selection controller. */
    private final BodySelectionController bodySelectionController;

    /**
     * Creates a search dialog controller instance.
     * @param providedSearchViewModel the search view model
     * @param providedBodySelectionController the body selection controller
     */
    public SearchDialogController(final SearchViewModel providedSearchViewModel,
                                  final BodySelectionController
                                          providedBodySelectionController) {
        this.searchViewModel = Objects.requireNonNull(providedSearchViewModel,
                "searchViewModel must not be null");
        this.bodySelectionController = Objects.requireNonNull(
                providedBodySelectionController,
                "bodySelectionController must not be null");
    }

    /** Selects a search mode while preserving whether the dialog is displayed.
     * @param searchMode the search mode
     */
    public void selectMode(final SearchState.SearchModes searchMode) {
        Objects.requireNonNull(searchMode, "searchMode must not be null");
        SearchState currentState = searchViewModel.getState();
        if (!currentState.getIsDisplayed()) {
            searchViewModel.setState(new SearchState(searchMode,
                    SearchState.Lifecycle.HIDDEN));
        } else {
            searchViewModel.setState(currentState.selectMode(searchMode));
        }
        searchViewModel.notifyStateChanged();
    }

    /**
     * Updates the lifecycle to reflect whether the current result can be
     * confirmed.
     * @param canConfirm the can confirm
     */
    public void updateSelectionState(final boolean canConfirm) {
        SearchState currentState = searchViewModel.getState();
        SearchState nextState = canConfirm
                ? currentState.confirming()
                : currentState.resultsReady();
        if (nextState.getLifecycle() != currentState.getLifecycle()) {
            searchViewModel.setState(nextState);
            searchViewModel.notifyStateChanged();
        }
    }

    /** Commits the selected body and closes the search dialog.
     * @param id the id
     * @param nameOrDesignation the name or designation
     */
    public void confirmSelection(final String id,
            final String nameOrDesignation) {
        bodySelectionController.confirmSelection(id, nameOrDesignation);
        closeDialog();
    }

    /** Hides the dialog without changing the committed body selection. */
    public void closeDialog() {
        SearchState currentState = searchViewModel.getState();
        searchViewModel.setState(currentState.hide());
        searchViewModel.notifyStateChanged();
    }
}
