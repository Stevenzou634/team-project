package view;

import interface_adapter.ViewSwitchController;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.saved_queries.SavedQueriesController;
import interface_adapter.saved_queries.SavedQueriesState;
import interface_adapter.saved_queries.SavedQueriesViewModel;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;

/**
 * Displays the user's saved observations and allows the user
 * to select an observation to view its details.
 */
public class SavedQueriesView extends JPanel {
    /** List resize weight. */
    private static final double LIST_RESIZE_WEIGHT = 0.4;


    /** The view model. */
    private final SavedQueriesViewModel viewModel;
    /** The saved queries controller. */
    private SavedQueriesController savedQueriesController;
    /** The view switch controller. */
    private ViewSwitchController viewSwitchController;

    /** The list model. */
    private final DefaultListModel<String> listModel =
            new DefaultListModel<>();

    /** The results. */
    private final JList<String> results = new JList<>(listModel);
    /** The details. */
    private final JTextArea details = new JTextArea();
    /** The message. */
    private final JLabel message = new JLabel();

    /** Removes the currently selected observation. */
    private final JButton removeButton = new JButton("Remove Selected");

    /** The updating. */
    private boolean updating;

    /**
     * Creates a SavedQueriesView with the given view model.
     * @param providedViewModel The view model containing the display
     * information.
     */
    public SavedQueriesView(final SavedQueriesViewModel providedViewModel) {
        this.viewModel = providedViewModel;

        setLayout(new BorderLayout());

        JLabel title = new JLabel("Saved Queries");
        JButton back = new JButton("Back");

        JPanel top = new JPanel(new BorderLayout());
        top.add(title, BorderLayout.WEST);
        top.add(back, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);

        results.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);

        JSplitPane split = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(results),
                new JScrollPane(details));

        split.setResizeWeight(LIST_RESIZE_WEIGHT);

        add(split, BorderLayout.CENTER);

        // NEW: Bottom panel containing the message and Remove button.
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(message, BorderLayout.CENTER);
        bottom.add(removeButton, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        // NEW: Remove the selected observation.
        removeButton.addActionListener(event -> {
            if (removeButton.isEnabled() && !updating) {
                savedQueriesController.remove(results.getSelectedIndex());
            }
        });

        back.addActionListener(event -> {
            providedViewModel.clear();
            viewSwitchController.switchTo(LoggedInViewModel.USER_VIEW_NAME);
        });

        results.addListSelectionListener(event -> {
            updateRemoveButton();

            if (!updating && !event.getValueIsAdjusting()
                    && results.getSelectedIndex() >= 0) {
                savedQueriesController.select(results.getSelectedIndex());
            }
        });

        providedViewModel.addListener(this::stateChanged);
        stateChanged();
    }

    /**
     * Sets the controller for the saved queries use case.
     * @param providedSavedQueriesController The controller of the saved queries
     * use case.
     */
    public void setSavedQueriesController(
            final SavedQueriesController providedSavedQueriesController) {
        this.savedQueriesController = providedSavedQueriesController;
        updateRemoveButton();
    }

    /**
     * Sets the controller used to switch between views.
     * @param providedViewSwitchController The navigation controller.
     */
    public void setViewSwitchController(
            final ViewSwitchController providedViewSwitchController) {
        this.viewSwitchController = providedViewSwitchController;
    }

    /**
     * Updates the displayed list, selected observation and message
     * when the state of the view model changes.
     * Prevents selection events from executing the use case again
     * while the view is being updated.
     */
    private void stateChanged() {
        SavedQueriesState state = viewModel.getState();

        updating = true;

        try {
            listModel.clear();

            for (String summary : state.getSummaries()) {
                listModel.addElement(summary);
            }

            results.setSelectedIndex(state.getSelectedIndex());
            details.setText(state.getDetails());
            details.setCaretPosition(0);
            message.setText(state.getMessage());
        } finally {
            updating = false;
        }

        updateRemoveButton();
    }

    /**
     * Enables removal only when a saved observation is selected.
     */
    private void updateRemoveButton() {
        removeButton.setEnabled(!updating && savedQueriesController != null
                && results.getSelectedIndex() >= 0);
    }
}
