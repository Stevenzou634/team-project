package view;

import entity.EphemerisData;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.saved_queries.SavedQueriesController;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Displays returned ephemeris observations and their save actions in one table. */
public class EphemerisResultsPanel extends JPanel {
    private final LoggedInViewModel loggedInViewModel;
    private final JLabel statusLabel = new JLabel("No ephemeris data.");
    private final EphemerisTableModel tableModel = new EphemerisTableModel();
    private final JTable table = new JTable(tableModel);
    private SavedQueriesController controller;
    private String searchUsername;
    private String searchObjectId;
    private String searchObjectName;
    private boolean searching;

    /** Creates the results table for the current logged-in account. */
    public EphemerisResultsPanel(LoggedInViewModel loggedInViewModel) {
        this.loggedInViewModel = loggedInViewModel;
        setLayout(new BorderLayout(5, 5));
        table.setFillsViewportHeight(true);
        table.setRowHeight(26);
        table.getColumnModel().getColumn(3).setCellRenderer(new ButtonRenderer());
        table.getColumnModel().getColumn(3).setCellEditor(new SaveButtonEditor());
        table.getColumnModel().getColumn(3).setMaxWidth(90);
        add(statusLabel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    /** Sets the controller used by the Save column. */
    public void setSavedQueriesController(SavedQueriesController controller) {
        this.controller = controller;
        table.repaint();
    }

    /** Records the context of a newly started search and empties old rows. */
    public void beginSearch(String objectId) {
        clear();
        searchUsername = loggedInViewModel.getState().getUsername();
        searchObjectId = objectId;
        searchObjectName = loggedInViewModel.getState().getSelectedObjectName();
        searching = true;
    }

    /** Replaces the table rows with the observations available for saving. */
    public void setObservations(List<EphemerisData> results) {
        if (!isCurrentSearch()) {
            clear();
            return;
        }

        tableModel.setObservations(results);
        statusLabel.setText(results.isEmpty() ? "No ephemeris data." : " ");
        table.repaint();
    }

    /** Displays a status message above the results table. */
    public void setStatus(String status) {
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

    private void saveObservation(EphemerisData observation) {
        final String name = searchObjectName == null || searchObjectName.isBlank()
                ? observation.getName() : searchObjectName;
        final List<Float> location = observation.getObservationLocation();
        final List<Float> position = observation.getObservedObjectLocation();
        controller.save(name, observation.getTime(),
                location.get(0), location.get(1), position.get(0), position.get(1));
    }

    private final class SaveButtonEditor extends AbstractCellEditor implements TableCellEditor {
        private final JButton button = new JButton("Save");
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
        public Component getTableCellEditorComponent(JTable source, Object value,
                                                     boolean selected, int row, int column) {
            observation = tableModel.getObservation(source.convertRowIndexToModel(row));
            button.setEnabled(canSave());
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            return "Save";
        }
    }

    private final class ButtonRenderer extends JButton implements TableCellRenderer {
        private ButtonRenderer() {
            setText("Save");
        }

        @Override
        public Component getTableCellRendererComponent(JTable source, Object value,
                                                       boolean selected, boolean focused,
                                                       int row, int column) {
            setEnabled(canSave());
            return this;
        }
    }

    private static final class EphemerisTableModel extends AbstractTableModel {
        private static final String[] COLUMNS = {"UTC Time", "Azimuth", "Altitude", "Save"};
        private final List<EphemerisData> observations = new ArrayList<>();

        private void setObservations(List<EphemerisData> results) {
            observations.clear();
            observations.addAll(results);
            fireTableDataChanged();
        }

        private EphemerisData getObservation(int row) {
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
        public String getColumnName(int column) {
            return COLUMNS[column];
        }

        @Override
        public Object getValueAt(int row, int column) {
            final EphemerisData observation = observations.get(row);
            return switch (column) {
                case 0 -> Instant.ofEpochSecond(observation.getTime()).toString();
                case 1 -> String.format(java.util.Locale.US, "%.2f",
                        observation.getObservedObjectLocation().get(0));
                case 2 -> String.format(java.util.Locale.US, "%.2f",
                        observation.getObservedObjectLocation().get(1));
                case 3 -> "Save";
                default -> throw new IndexOutOfBoundsException("Unknown column: " + column);
            };
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            return column == 3;
        }
    }
}