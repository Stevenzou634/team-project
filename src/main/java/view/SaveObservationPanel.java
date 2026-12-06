package view;

import entity.EphemerisData;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.saved_queries.SavedQueriesController;

import javax.swing.*;
import java.awt.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Displays a Save button for each observation returned by the current search.
 * The original search results remain in MainView.
 */
public class SaveObservationPanel extends JPanel {
    private final LoggedInViewModel loggedInViewModel;
    private final JPanel rows = new JPanel();
    private final List<JButton> saveButtons = new ArrayList<>();
    private SavedQueriesController controller;
    private String searchUsername;
    private String searchObjectId;
    private String searchObjectName;
    private boolean searching;

    /**
     * Creates the panel for the current logged-in account.
     * @param loggedInViewModel The model containing the current user and object.
     */
    public SaveObservationPanel(LoggedInViewModel loggedInViewModel) {
        this.loggedInViewModel = loggedInViewModel;
        setLayout(new BorderLayout(5, 5));
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));

        JScrollPane scrollPane = new JScrollPane(rows);
        scrollPane.setPreferredSize(new Dimension(500, 140));
        add(new JLabel("Save observations:"), BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        setVisible(false);
    }

    /**
     * Sets the controller for saving observations.
     * @param controller The saved queries controller.
     */
    public void setSavedQueriesController(SavedQueriesController controller) {
        this.controller = controller;
        updateSaveButtons();
    }

    /**
     * Clears previous results and records the context of a new search.
     * @param objectId The selected celestial object ID.
     */
    public void beginSearch(String objectId) {
        clear();
        searchUsername = loggedInViewModel.getState().getUsername();
        searchObjectId = objectId;
        searchObjectName = loggedInViewModel.getState().getSelectedObjectName();
        searching = true;
    }

    /**
     * Displays one Save button for each returned observation.
     * @param results The observations available for saving.
     */
    public void setObservations(List<EphemerisData> results) {
        if (!isCurrentSearch() || results.isEmpty()) {
            clear();
            return;
        }

        removeRows();
        for (EphemerisData observation : results) {
            addObservation(observation);
        }

        updateSaveButtons();
        setVisible(true);
        revalidate();
        repaint();
    }

    private void addObservation(EphemerisData observation) {
        final String name = searchObjectName == null || searchObjectName.isBlank()
                ? observation.getName() : searchObjectName;
        JLabel label = new JLabel(name + " | "
                + Instant.ofEpochSecond(observation.getTime()));
        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(evt -> {
            if (canSave() && saveButtons.contains(saveButton)) {
                saveObservation(observation, name);
            }
        });
        saveButtons.add(saveButton);

        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));
        row.add(label, BorderLayout.CENTER);
        row.add(saveButton, BorderLayout.EAST);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                row.getPreferredSize().height));
        rows.add(row);
    }

    /**
     * Enables the buttons after the search finishes.
     */
    public void finishSearch() {
        searching = false;
        updateSaveButtons();
    }

    /**
     * Clears saving controls only if the user or selected object has changed.
     */
    public void clearIfSearchChanged() {
        if (!isCurrentSearch()) {
            clear();
        }
    }

    /**
     * Clears the available observations and search context.
     */
    public void clear() {
        searchUsername = null;
        searchObjectId = null;
        searchObjectName = null;
        searching = false;
        removeRows();
        setVisible(false);
        revalidate();
        repaint();
    }

    private void removeRows() {
        for (JButton button : saveButtons) {
            button.setEnabled(false);
        }
        saveButtons.clear();
        rows.removeAll();
    }

    private boolean isCurrentSearch() {
        return searchUsername != null && !searchUsername.isBlank()
                && searchObjectId != null && !searchObjectId.isBlank()
                && Objects.equals(searchUsername,
                loggedInViewModel.getState().getUsername())
                && Objects.equals(searchObjectId,
                loggedInViewModel.getState().getSelectedObjectId());
    }

    private boolean canSave() {
        return controller != null && !searching && isCurrentSearch();
    }

    private void updateSaveButtons() {
        for (JButton button : saveButtons) {
            button.setEnabled(canSave());
        }
    }

    private void saveObservation(EphemerisData observation, String name) {
        List<Float> location = observation.getObservationLocation();
        List<Float> position = observation.getObservedObjectLocation();
        controller.save(name, observation.getTime(),
                location.get(0), location.get(1),
                position.get(0), position.get(1));
    }
}
