package interfaceadapter.bodycodesearch;

import interfaceadapter.loggedin.LoggedInState;
import interfaceadapter.loggedin.LoggedInViewModel;
import interfaceadapter.loggedin.SelectedBody;

import java.util.Objects;

/** Commits a selected search result to the main logged-in view model. */
public class BodySelectionController {
    /** The main view model. */
    private final LoggedInViewModel mainViewModel;

    /**
     * Creates a controller for the main view model that owns the committed
     * selection.
     * @param providedMainViewModel the main view model
     */
    public BodySelectionController(final LoggedInViewModel
            providedMainViewModel) {
        this.mainViewModel = Objects.requireNonNull(providedMainViewModel,
                "mainViewModel must not be null");
    }

    /**
     * Stores a body's ID and display name, preserving the rest of the main view
     * state.
     * @param id the id
     * @param nameOrDesignation the name or designation
     */
    public void confirmSelection(final String id,
            final String nameOrDesignation) {
        LoggedInState updatedState = new LoggedInState(mainViewModel.getState(
                ));
        updatedState.setSelectedBody(new SelectedBody(id, nameOrDesignation));
        mainViewModel.setState(updatedState);
        mainViewModel.notifyStateChanged();
    }
}
