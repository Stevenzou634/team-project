package data_access;

import entity.User;
import entity.UserFactory;
import use_case.login.LoginUserDataAccessInterface;
import use_case.logout.LogoutUserDataAccessInterface;
import use_case.signup.SignupUserDataAccessInterface;

import entity.EphemerisData;
import use_case.saved_queries.SavedQueriesDataAccessInterface;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * DAO for user data implemented using a File to persist the data.
 */
public class FileUserDataAccessObject implements SignupUserDataAccessInterface,
        LoginUserDataAccessInterface,
        LogoutUserDataAccessInterface,
        SavedQueriesDataAccessInterface {

    /** The header. */
    private static final String HEADER = "username,password";

    /** The csv file. */
    private final File csvFile;
    /** The headers. */
    private final Map<String, Integer> headers = new LinkedHashMap<>();
    /** The accounts. */
    private final Map<String, User> accounts = new HashMap<>();

    /** The saved query dao. */
    private final FileSavedQueryDataAccessObject savedQueryDAO;
    /** The loaded saved queries. */
    private final Set<String> loadedSavedQueries = new HashSet<>();

    /** The current username. */
    private String currentUsername;

    /**
     * Construct this DAO for saving to and reading from a local file.
     * @param csvPath the path of the file to save to
     * @param userFactory factory for creating user objects
     * @throws RuntimeException if there is an IOException when accessing the
     * file
     */
    public FileUserDataAccessObject(final String csvPath,
            final UserFactory userFactory) {

        csvFile = new File(csvPath);
        savedQueryDAO = new FileSavedQueryDataAccessObject(
                csvFile.toPath().toAbsolutePath()
                        .resolveSibling(csvFile.getName()
                                + ".saved-ephemeris"));

        headers.put("username", 0);
        headers.put("password", 1);

        if (csvFile.length() == 0) {
            save();
        } else {

            try (BufferedReader reader = new BufferedReader(new FileReader(
                    csvFile))) {
                final String header = reader.readLine();

                if (!header.equals(HEADER)) {
                    throw new RuntimeException(String.format(
                            "header should be%n: %s%n but was:%n%s", HEADER,
                            header));
                }

                String row;
                while ((row = reader.readLine()) != null) {
                    final String[] col = row.split(",");
                    final String username = String.valueOf(col[headers.get(
                            "username")]);
                    final String password = String.valueOf(col[headers.get(
                            "password")]);
                    final User user = userFactory.create(username, password);
                    accounts.put(username, user);
                }
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    private void save() {
        final BufferedWriter writer;
        try {
            writer = new BufferedWriter(new FileWriter(csvFile));
            writer.write(String.join(",", headers.keySet()));
            writer.newLine();

            for (User user : accounts.values()) {
                final String line = String.format("%s,%s",
                        user.getUsername(), user.getPassword());
                writer.write(line);
                writer.newLine();
            }

            writer.close();

        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    /**
     * Save.
     * @param user the user
     */
    @Override
    public void save(final User user) {
        accounts.put(user.getUsername(), user);
        this.save();
    }

    /**
     * Get.
     * @param username the username
     * @return the
     */
    @Override
    public User get(final String username) {
        return accounts.get(username);
    }
    /**
     * Updates the current username.
     * @param name the name
     */
    @Override
    public void setCurrentUsername(final String name) {
        currentUsername = name;
    }

    /**
     * Returns the current username.
     * @return the current username
     */
    @Override
    public String getCurrentUsername() {
        return currentUsername;
    }
    /**
     * Exists by name.
     * @param identifier the identifier
     * @return whether the condition is satisfied
     */
    @Override
    public boolean existsByName(final String identifier) {
        return accounts.containsKey(identifier);
    }
    /**
     * Gets the saved observations belonging to the current user.
     * @param username The username of the logged-in account.
     * @return An unmodifiable list of saved observations.
     */
    @Override
    public List<EphemerisData> getSavedQueries(final String username) {
        return Collections.unmodifiableList(
                new ArrayList<>(loadSavedUser(username).getSavedQueries()));
    }

    /**
     * Loads the saved observations of the current account if
     * they have not already been loaded.
     * @param username The username of the logged-in account.
     * @return The user with their saved observations loaded.
     * @throws IllegalStateException If there is no matching logged-in account.
     * @throws UncheckedIOException If the observations cannot be read.
     */
    private User loadSavedUser(final String username) {
        if (username == null
                || !username.equals(currentUsername)
                || !accounts.containsKey(username)) {
            throw new IllegalStateException("No matching logged-in account.");
        }

        final User user = accounts.get(username);

        if (!loadedSavedQueries.contains(username)) {
            try {
                for (EphemerisData result : savedQueryDAO.read(username)) {
                    user.saveQuery(result);
                }

                loadedSavedQueries.add(username);
            } catch (IOException ex) {
                throw new UncheckedIOException(
                        "Unable to load saved queries.", ex);
            }
        }

        return user;
    }

    /**
     * Saves an observation to the current account and updates its CSV file.
     * @param result The observation to save.
     * @throws IllegalStateException If no matching account is logged in.
     * @throws UncheckedIOException If reading or writing observations fails.
     */
    @Override
    public void saveQueryForCurrentUser(final EphemerisData result) {
        Objects.requireNonNull(result, "result");

        final User user = loadSavedUser(currentUsername);

        final List<EphemerisData> updated =
                new ArrayList<>(user.getSavedQueries());

        updated.add(result);

        try {
            savedQueryDAO.write(currentUsername, updated);
        } catch (IOException ex) {
            throw new UncheckedIOException(
                    "Unable to save query.", ex);
        }

        user.saveQuery(result);
    }

    /**
     * Removes the selected observation from the current account and its CSV.
     * @param index The index of the observation to remove.
     * @throws IndexOutOfBoundsException If the index is invalid.
     * @throws IllegalStateException If no matching account is logged in.
     * @throws UncheckedIOException If reading or writing observations fails.
     */
    @Override
    public void removeQueryForCurrentUser(final int index) {
        final User user = loadSavedUser(currentUsername);

        final List<EphemerisData> updated =
                new ArrayList<>(user.getSavedQueries());

        updated.remove(index);

        try {
            savedQueryDAO.write(currentUsername, updated);
        } catch (IOException ex) {
            throw new UncheckedIOException("Unable to remove query.", ex);
        }

        user.removeQuery(index);
    }
}
