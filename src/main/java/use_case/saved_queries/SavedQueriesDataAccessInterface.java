package use_case.saved_queries;

import entity.EphemerisData;
import java.util.List;

/**
 * Provides access to saved observations for the authenticated account.
 */
public interface SavedQueriesDataAccessInterface {

    /**
     * Gets the currently logged-in username.
     * @return The current username.
     */
    String getCurrentUsername();

    /**
     * Gets the saved observations of the current account.
     * @param username The username of the logged-in account.
     * @return The list of saved observations.
     */
    List<EphemerisData> getSavedQueries(String username);

    /**
     * Saves an observation for the current account.
     * @param result The observation to save.
     */
    void saveQueryForCurrentUser(EphemerisData result);

    /**
     * Removes an observation from the current account and updates storage.
     * @param index The index of the saved observation to remove.
     * @throws IndexOutOfBoundsException If the index is invalid.
     * @throws IllegalStateException If no matching account is logged in.
     * @throws java.io.UncheckedIOException If reading or writing fails.
     */
    void removeQueryForCurrentUser(int index);
}
