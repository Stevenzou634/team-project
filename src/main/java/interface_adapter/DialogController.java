package interface_adapter;

import interface_adapter.body_code_search.SearchState;
import interface_adapter.body_code_search.SearchViewModel;
import interface_adapter.explore.ExploreState;

import java.util.function.Consumer;

/**
 * Coordinates dialog requests without depending on the Swing presentation
 * layer.
 */
public class DialogController {

    /** The search view model. */
    private final SearchViewModel searchViewModel;
    /** The dialog view model. */
    private final DialogViewModel dialogViewModel;

    /**
     * Creates a dialog controller instance.
     * @param providedSearchViewModel the search view model
     * @param providedDialogViewModel the dialog view model
     */
    public DialogController(final SearchViewModel providedSearchViewModel,
            final DialogViewModel providedDialogViewModel) {
        this.searchViewModel = providedSearchViewModel;
        this.dialogViewModel = providedDialogViewModel;
    }

    /**
     * Activate dialog.
     */
    public void activateDialog() {
        SearchState currentSearchState = searchViewModel.getState();
        searchViewModel.setState(currentSearchState.selectMode(
                currentSearchState.getSearchMode()));
        searchViewModel.notifyStateChanged();
    }

    /**
     * Deactivate dialog.
     */
    public void deactivateDialog() {
        SearchState currentSearchState = searchViewModel.getState();
        searchViewModel.setState(currentSearchState.hide());
        searchViewModel.notifyStateChanged();
    }

    /**
     * Show error message.
     * @param title the title
     * @param message the message
     */
    public void showErrorMessage(final String title, final String message) {
        dialogViewModel.requestMessage(title, message,
                DialogViewModel.MessageType.ERROR);
    }

    /**
     * Show information message.
     * @param title the title
     * @param message the message
     */
    public void showInformationMessage(final String title,
            final String message) {
        dialogViewModel.requestMessage(title, message,
                DialogViewModel.MessageType.INFORMATION);
    }

    /**
     * Show photo details.
     * @param photo the photo
     */
    public void showPhotoDetails(final ExploreState.Photo photo) {
        dialogViewModel.requestPhotoDetails(photo);
    }

    /**
     * Request image selection.
     * @param onImageSelected the on image selected
     */
    public void requestImageSelection(final Consumer<String> onImageSelected) {
        dialogViewModel.requestImageSelection(onImageSelected);
    }
}
