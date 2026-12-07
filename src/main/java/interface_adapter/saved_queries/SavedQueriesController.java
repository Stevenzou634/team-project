package interface_adapter.saved_queries;

import use_case.saved_queries.SavedQueriesInputBoundary;

/**
 * Handles user actions in the saved queries use case.
 */
public class SavedQueriesController {
    /** The interactor. */
    private final SavedQueriesInputBoundary interactor;

    /**
     * Creates a SavedQueriesController with the given interactor.
     * @param providedInteractor The input boundary of the saved queries use
     * case.
     */
    public SavedQueriesController(
            final SavedQueriesInputBoundary providedInteractor) {
        this.interactor = providedInteractor;
    }

    /**
     * Executes the use case to retrieve the user's saved observations.
     */
    public void execute() {
        interactor.execute();
    }

    /**
     * Selects a saved observation at the given index.
     * @param index The index of the selected observation.
     */
    public void select(final int index) {
        interactor.select(index);
    }

    /**
     * Passes the selected observation to the saved queries use case.
     * @param name the name
     * @param time the time
     * @param longitude the longitude
     * @param latitude the latitude
     * @param azimuth the azimuth
     * @param altitude the altitude
     */
    public void save(final String name, final int time, final float longitude,
                     final float latitude, final float azimuth,
                             final float altitude) {
        interactor.save(name, time, longitude,
                latitude, azimuth, altitude);
    }

    /**
     * Passes a removal request to the saved queries use case.
     * @param index The index of the observation to remove.
     */
    public void remove(final int index) {
        interactor.remove(index);
    }
}
