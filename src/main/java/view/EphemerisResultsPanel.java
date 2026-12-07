package view;

import entity.EphemerisData;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.saved_queries.SavedQueriesController;

import javax.swing.AbstractCellEditor;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Component;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Displays returned ephemeris observations and their save actions in one table.
 */
public class EphemerisResultsPanel extends JPanel {
    /** Panel gap. */
    private static final int PANEL_GAP = 5;

    /** Table row height. */
    private static final int TABLE_ROW_HEIGHT = 26;

    /** Save column. */
    private static final int SAVE_COLUMN = 3;

    /** Save column width. */
    private static final int SAVE_COLUMN_WIDTH = 90;

    /** The logged in view model. */
    private final LoggedInViewModel loggedInViewModel;
    /** The status label. */
    private final JLabel statusLabel = new JLabel("No ephemeris data.");
    /** The table model. */
    private final EphemerisTableModel tableModel = new EphemerisTableModel();
    /** The table. */
    private final JTable table = new JTable(tableModel);
    /** The controller. */
    private SavedQueriesController controller;
    /** The search username. */
    private String searchUsername;
    /** The search object id. */
    private String searchObjectId;
    /** The search object name. */
    private String searchObjectName;
    /** The searching. */
    private boolean searching;

    /** Creates the results table for the current logged-in account.
     * @param providedLoggedInViewModel the logged in view model
     */
    public EphemerisResultsPanel(final LoggedInViewModel
            providedLoggedInViewModel) {
        this.loggedInViewModel = providedLoggedInViewModel;
        setLayout(new BorderLayout(PANEL_GAP, PANEL_GAP));
        table.setFillsViewportHeight(true);
        table.setRowHeight(TABLE_ROW_HEIGHT);
        table.getColumnModel().getColumn(SAVE_COLUMN).setCellRenderer(
                new ButtonRenderer());
        table.getColumnModel().getColumn(SAVE_COLUMN).setCellEditor(
                new SaveButtonEditor());
        table.getColumnModel().getColumn(SAVE_COLUMN).setMaxWidth(
                SAVE_COLUMN_WIDTH);
        add(statusLabel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    /** Sets the controller used by the Save column.
     * @param providedController the controller
     */
    public void setSavedQueriesController(final SavedQueriesController
            providedController) {
        this.controller = providedController;
        table.repaint();
    }

    /** Records the context of a newly started search and empties old rows.
     * @param objectId the object id
     */
    public void beginSearch(final String objectId) {
        clear();
        searchUsername = loggedInViewModel.getState().getUsername();
        searchObjectId = objectId;
        searchObjectName = loggedInViewModel.getState().getSelectedObjectName();
        searching = true;
    }

    /** Replaces the table rows with the observations available for saving.
     * @param results the results
     */
    public void setObservations(final List<EphemerisData> results) {
        if (!isCurrentSearch()) {
            clear();
            return;
        }

        tableModel.setObservations(results);
        statusLabel.setText(results.isEmpty() ? "No ephemeris data." : " ");
        table.repaint();
    }

    /** Displays a status message above the results table.
     * @param status the status
     */
    public void setStatus(final String status) {
        statusLabel.setText(status);
    }

    /** Enables the Save column after the search has completed. */
    public void finishSearch() {
        searching = false;
        table.repaint();
    }

    /** Clears the table if the user or selected object has changed. */
    public void clearIfSearchChanged() {
        if (!isCurrentSearch()) {
            clear();
        }
    }

    /** Clears available observations and the search context. */
    public void clear() {
        searchUsername = null;
        searchObjectId = null;
        searchObjectName = null;
        searching = false;
        tableModel.setObservations(List.of());
        statusLabel.setText("No ephemeris data.");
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
    private void saveObservation(final EphemerisData observation) {
        final String name = searchObjectName == null || searchObjectName
                .isBlank()
                ? observation.getName() : searchObjectName;
        final List<Float> location = observation.getObservationLocation();
        final List<Float> position = observation.getObservedObjectLocation();
        controller.save(name, observation.getTime(),
                location.get(0), location.get(1), position.get(0),
                        position.get(1));
    }

    private final class SaveButtonEditor extends AbstractCellEditor implements
            TableCellEditor {
        /** The button. */
        private final JButton button = new JButton("Save");
        /** The observation. */
        private EphemerisData observation;

        private SaveButtonEditor() {
            button.addActionListener(event -> {
                if (canSave() && observation != null) {
                    saveObservation(observation);
                }
                fireEditingStopped();
            });
        }

        @Override
        public Component getTableCellEditorComponent(final JTable source,
                final Object value,
                                                     final boolean selected,
                                                             final int row,
                                                             final int column) {
            observation = tableModel.getObservation(source
                    .convertRowIndexToModel(row));
            button.setEnabled(canSave());
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            return "Save";
        }
    }

    private final class ButtonRenderer extends JButton implements
            TableCellRenderer {
        private ButtonRenderer() {
            setText("Save");
        }

        @Override
        public Component getTableCellRendererComponent(final JTable source,
                final Object value,
                                                       final boolean selected,
                                                               final boolean
                                                               focused,
                                                       final int row,
                                                               final int
                                                               column) {
            setEnabled(canSave());
            return this;
        }
    }

    private static final class EphemerisTableModel extends AbstractTableModel {
        /** The columns. */
        private static final String[] COLUMNS = {"UTC Time", "Azimuth",
                "Altitude", "Save"};
        /** The observations. */
        private final List<EphemerisData> observations = new ArrayList<>();

        private void setObservations(final List<EphemerisData> results) {
            observations.clear();
            observations.addAll(results);
            fireTableDataChanged();
        }

        private EphemerisData getObservation(final int row) {
            return observations.get(row);
        }
        @Override
        public int getRowCount() {
            return observations.size();
        }
        @Override
        public int getColumnCount() {
            return COLUMNS.length;
        }
        @Override
        public String getColumnName(final int column) {
            return COLUMNS[column];
        }
        @Override
        public Object getValueAt(final int row, final int column) {
            final EphemerisData observation = observations.get(row);
            return switch (column) {
                case 0 -> Instant.ofEpochSecond(observation.getTime()).toString(
                        );
                case 1 -> String.format(java.util.Locale.US, "%.2f",
                        observation.getObservedObjectLocation().get(0));
                case 2 -> String.format(java.util.Locale.US, "%.2f",
                        observation.getObservedObjectLocation().get(1));
                case SAVE_COLUMN -> "Save";
                default -> throw new IndexOutOfBoundsException(
                        "Unknown column: " + column);
            };
        }

        @Override
        public boolean isCellEditable(final int row, final int column) {
            return column == SAVE_COLUMN;
        }
    }
}
