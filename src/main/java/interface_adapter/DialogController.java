package interface_adapter;

import interface_adapter.body_code_search.SearchState;
import interface_adapter.body_code_search.SearchViewModel;
import interface_adapter.explore.ExploreState;

import java.util.function.Consumer;

/** Coordinates dialog requests without depending on the Swing presentation layer. */
public class DialogController {

    private final SearchViewModel searchViewModel;
    private final DialogViewModel dialogViewModel;

    public DialogController(SearchViewModel searchViewModel, DialogViewModel dialogViewModel) {
        this.searchViewModel = searchViewModel;
        this.dialogViewModel = dialogViewModel;
    }

    public void activateDialog() {
        SearchState currentSearchState = searchViewModel.getState();
        searchViewModel.setState(new SearchState(currentSearchState.getSearchMode(), true));
        searchViewModel.notifyStateChanged();
    }

    public void deactivateDialog() {
        SearchState currentSearchState = searchViewModel.getState();
        searchViewModel.setState(new SearchState(currentSearchState.getSearchMode(), false));
        searchViewModel.notifyStateChanged();
    }

    public void showErrorMessage(String title, String message) {
        dialogViewModel.requestMessage(title, message, DialogViewModel.MessageType.ERROR);
    }

    public void showInformationMessage(String title, String message) {
        dialogViewModel.requestMessage(title, message, DialogViewModel.MessageType.INFORMATION);
    }

    public void showPhotoDetails(ExploreState.Photo photo) {
        dialogViewModel.requestPhotoDetails(photo);
    }

    public void requestImageSelection(Consumer<String> onImageSelected) {
        dialogViewModel.requestImageSelection(onImageSelected);
    }
}