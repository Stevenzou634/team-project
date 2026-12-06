package interface_adapter.body_code_search;

import java.util.Objects;

/** Coordinates search-dialog state changes and body-selection confirmation. */
public class SearchDialogController {
    private final SearchViewModel searchViewModel;
    private final BodySelectionController bodySelectionController;

    public SearchDialogController(SearchViewModel searchViewModel,
                                  BodySelectionController bodySelectionController) {
        this.searchViewModel = Objects.requireNonNull(searchViewModel,
                "searchViewModel must not be null");
        this.bodySelectionController = Objects.requireNonNull(bodySelectionController,
                "bodySelectionController must not be null");
    }

    /** Selects a search mode while preserving whether the dialog is displayed. */
    public void selectMode(SearchState.SearchModes searchMode) {
        Objects.requireNonNull(searchMode, "searchMode must not be null");
        SearchState currentState = searchViewModel.getState();
        if (!currentState.getIsDisplayed()) {
            searchViewModel.setState(new SearchState(searchMode, SearchState.Lifecycle.HIDDEN));
        }
        else {
            searchViewModel.setState(currentState.selectMode(searchMode));
        }
        searchViewModel.notifyStateChanged();
    }

    /** Updates the lifecycle to reflect whether the current result can be confirmed. */
    public void updateSelectionState(boolean canConfirm) {
        SearchState currentState = searchViewModel.getState();
        SearchState nextState = canConfirm
                ? currentState.confirming()
                : currentState.resultsReady();
        if (nextState.getLifecycle() != currentState.getLifecycle()) {
            searchViewModel.setState(nextState);
            searchViewModel.notifyStateChanged();
        }
    }

    /** Commits the selected body and closes the search dialog. */
    public void confirmSelection(String id, String nameOrDesignation) {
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