package interface_adapter;

import interface_adapter.body_code_search.BodySelectionController;
import interface_adapter.body_code_search.SearchDialogController;
import interface_adapter.body_code_search.SearchState;
import interface_adapter.body_code_search.SearchViewModel;
import interface_adapter.logged_in.LoggedInViewModel;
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

    @Test
    void searchDialogLifecycleIsExplicit() {
        SearchState initial = new SearchState();
        assertEquals(SearchState.Lifecycle.HIDDEN, initial.getLifecycle());

        SearchState selecting = initial.selectMode(SearchState.SearchModes.SMALL_BODY);
        assertEquals(SearchState.Lifecycle.SELECTING_SMALL_BODY, selecting.getLifecycle());
        assertTrue(selecting.getIsDisplayed());

        SearchState searching = selecting.startSearching();
        assertEquals(SearchState.Lifecycle.SEARCHING, searching.getLifecycle());

        SearchState ready = searching.resultsReady();
        assertEquals(SearchState.Lifecycle.RESULTS_READY, ready.getLifecycle());

        SearchState confirming = ready.confirming();
        assertEquals(SearchState.Lifecycle.CONFIRMING, confirming.getLifecycle());

        SearchState failed = searching.searchFailed();
        assertEquals(SearchState.Lifecycle.SEARCH_FAILED, failed.getLifecycle());

        assertEquals(SearchState.Lifecycle.HIDDEN, confirming.hide().getLifecycle());
    }

    @Test
    void searchDialogControllerUpdatesSelectingLifecycle() {
        SearchViewModel viewModel = new SearchViewModel();
        viewModel.setState(new SearchState(SearchState.SearchModes.MAJOR_BODY, true));

        new SearchDialogController(viewModel,
                new BodySelectionController(new LoggedInViewModel()))
                .selectMode(SearchState.SearchModes.SMALL_BODY);

        assertEquals(SearchState.SearchModes.SMALL_BODY, viewModel.getState().getSearchMode());
        assertEquals(SearchState.Lifecycle.SELECTING_SMALL_BODY,
                viewModel.getState().getLifecycle());
        assertTrue(viewModel.getState().getIsDisplayed());
    }

    @Test
    void searchDialogControllerCoordinatesSelectionAndClose() {
        SearchViewModel searchViewModel = new SearchViewModel();
        searchViewModel.setState(new SearchState(SearchState.SearchModes.MAJOR_BODY, true));
        LoggedInViewModel loggedInViewModel = new LoggedInViewModel();
        SearchDialogController controller = new SearchDialogController(searchViewModel,
                new BodySelectionController(loggedInViewModel));

        controller.updateSelectionState(true);
        assertEquals(SearchState.Lifecycle.CONFIRMING, searchViewModel.getState().getLifecycle());

        controller.confirmSelection("123", "Test Body");

        assertFalse(searchViewModel.getState().getIsDisplayed());
        assertEquals("123", loggedInViewModel.getState().getSelectedObjectId());
        assertEquals("Test Body", loggedInViewModel.getState().getSelectedObjectName());
    }
}