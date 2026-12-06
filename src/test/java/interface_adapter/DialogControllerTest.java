package interface_adapter;

import interface_adapter.body_code_search.SearchState;
import interface_adapter.body_code_search.SearchViewModel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DialogControllerTest {

    @Test
    void searchDialogActivationPreservesSearchMode() {
        SearchViewModel searchViewModel = new SearchViewModel();
        searchViewModel.setState(new SearchState(SearchState.SearchModes.SMALL_BODY, true));
        DialogController controller = new DialogController(searchViewModel, new DialogViewModel());

        controller.deactivateDialog();
        assertFalse(searchViewModel.getState().getIsDisplayed());
        assertEquals(SearchState.SearchModes.SMALL_BODY, searchViewModel.getState().getSearchMode());

        controller.activateDialog();
        assertTrue(searchViewModel.getState().getIsDisplayed());
        assertEquals(SearchState.SearchModes.SMALL_BODY, searchViewModel.getState().getSearchMode());
    }

    @Test
    void messageRequestsArePublishedToPresentationListeners() {
        DialogViewModel dialogViewModel = new DialogViewModel();
        final DialogViewModel.Request[] received = new DialogViewModel.Request[1];
        dialogViewModel.addListener(request -> received[0] = request);
        DialogController controller = new DialogController(new SearchViewModel(), dialogViewModel);

        controller.showErrorMessage("Upload", "Upload failed");

        assertEquals(DialogViewModel.RequestType.MESSAGE, received[0].getType());
        assertEquals(DialogViewModel.MessageType.ERROR, received[0].getMessageType());
        assertEquals("Upload", received[0].getTitle());
        assertEquals("Upload failed", received[0].getMessage());
    }

    @Test
    void imageSelectionRequestsArePublishedToPresentationListeners() {
        DialogViewModel dialogViewModel = new DialogViewModel();
        final DialogViewModel.Request[] received = new DialogViewModel.Request[1];
        dialogViewModel.addListener(request -> received[0] = request);
        DialogController controller = new DialogController(new SearchViewModel(), dialogViewModel);

        controller.requestImageSelection(path -> { });

        assertEquals(DialogViewModel.RequestType.IMAGE_SELECTION, received[0].getType());
        assertTrue(received[0].getImageSelectionCallback() != null);
    }
}