package entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A registered user and the results they have saved.
 */
public class User {
    /** The username. */
    private final String username;
    /** The password. */
    private final String password;
    /** The saved queries. */
    private final List<EphemerisData> savedQueries;

    /**
     * Creates a user instance.
     * @param providedUsername the username
     * @param providedPassword the password
     */
    public User(final String providedUsername, final String providedPassword) {
        this.username = providedUsername;
        this.password = providedPassword;
        this.savedQueries = new ArrayList<>();
    }

    /**
     * Returns the username.
     * @return the username
     */
    public String getUsername() {
        return username;
    }
    /**
     * Returns the password.
     * @return the password
     */
    public String getPassword() {
        return password;
    }
    /**
     * Gets the user's saved observations.
     * @return An unmodifiable list of saved observations.
     */
    public List<EphemerisData> getSavedQueries() {
        return Collections.unmodifiableList(savedQueries);
    }
    /**
     * Adds an observation to the user's saved observations.
     * @param result The observation to be saved.
     */
    public void saveQuery(final EphemerisData result) {
        savedQueries.add(result);
    }

    /**
     * Removes an observation from the user's saved observations.
     * @param result The observation to be removed.
     */
    public void removeQuery(final EphemerisData result) {
        savedQueries.remove(result);
    }

    /**
     * Removes the saved observation at the specified index.
     * @param index The index of the observation to remove.
     * @throws IndexOutOfBoundsException If the index is invalid.
     */
    public void removeQuery(final int index) {
        savedQueries.remove(index);
    }
}
