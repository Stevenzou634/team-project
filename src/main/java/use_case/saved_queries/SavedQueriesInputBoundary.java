package use_case.saved_queries;

/**
 * Defines the actions available in the saved queries use case.
 */
public interface SavedQueriesInputBoundary {

    /**
     * Retrieves and presents the current user's saved observations.
     */
    void execute();

    /**
     * Selects a saved observation.
     * @param index The index of the selected observation.
     */
    void select(int index);

    /**
     * Saves the selected observation and presents the saved list.
     * @param name the name
     * @param time the time
     * @param longitude the longitude
     * @param latitude the latitude
     * @param azimuth the azimuth
     * @param altitude the altitude
     */
    void save(String name, int time, float longitude,
              float latitude, float azimuth, float altitude);

    /**
     * Removes the selected saved observation and presents the updated list.
     * @param index The index of the saved observation to remove.
     */
    void remove(int index);
}
