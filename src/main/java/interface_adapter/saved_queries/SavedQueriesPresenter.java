package interface_adapter.saved_queries;

import interface_adapter.ViewManagerModel;
import use_case.saved_queries.SavedQueriesOutputBoundary;
import use_case.saved_queries.SavedQueriesOutputData;
import use_case.saved_queries.SavedQueriesOutputData.ObservationData;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Converts saved observations into information that can be displayed
 * in the saved queries view.
 */
public class SavedQueriesPresenter implements SavedQueriesOutputBoundary {
    /** The view model. */
    private final SavedQueriesViewModel viewModel;
    /** The view manager model. */
    private final ViewManagerModel viewManagerModel;

    /**
     * Creates a SavedQueriesPresenter with the given view models.
     * @param providedViewModel The view model of the saved queries view.
     * @param providedViewManagerModel The model used to switch between views.
     */
    public SavedQueriesPresenter(final SavedQueriesViewModel providedViewModel,
                                 final ViewManagerModel
                                         providedViewManagerModel) {
        this.viewModel = providedViewModel;
        this.viewManagerModel = providedViewManagerModel;
    }

    /**
     * Presents the list of saved observations and opens the saved queries view.
     * @param data The output data containing the saved observations.
     */
    @Override
    public void presentList(final SavedQueriesOutputData data) {
        updateState(data);
        viewManagerModel.setState(SavedQueriesViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    /**
     * Presents the details of the selected observation.
     * @param data The output data containing the selected observation index.
     */
    @Override
    public void presentSelection(final SavedQueriesOutputData data) {
        updateState(data);
    }

    /**
     * Displays an error when saved observations cannot be retrieved.
     * @param message The error message to be displayed.
     */
    @Override
    public void presentError(final String message) {
        viewModel.setState(new SavedQueriesState(
                Collections.emptyList(), -1, "", message));

        viewManagerModel.setState(SavedQueriesViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    /**
     * Updates the state with the summaries, selected observation,
     * and message to be displayed.
     * @param data The output data of the saved queries use case.
     */
    private void updateState(final SavedQueriesOutputData data) {
        List<String> summaries = new ArrayList<>();

        for (ObservationData result : data.getResults()) {
            summaries.add(result.getName() + " | "
                    + Instant.ofEpochSecond(result.getTime()));
        }

        int index = data.getSelectedIndex();

        String details = index < 0
                ? "" : createDetails(data.getResults().get(index));

        String message = summaries.isEmpty()
                ? "You have no saved queries."
                : "Select a saved query to view its details.";

        viewModel.setState(new SavedQueriesState(
                summaries, index, details, message));
    }

    /**
     * Creates a formatted description of a saved observation.
     * @param data The observation to be displayed.
     * @return The name, time, observation location, azimuth and altitude.
     */
    private String createDetails(final ObservationData data) {
        return "Object: " + data.getName()
                + "\nTime (UTC): " + Instant.ofEpochSecond(data.getTime())
                + "\nLongitude: " + data.getLongitude()
                + "\nLatitude: " + data.getLatitude()
                + "\nAzimuth: " + data.getAzimuth() + "°"
                + "\nAltitude: " + data.getAltitude() + "°";
    }
}
