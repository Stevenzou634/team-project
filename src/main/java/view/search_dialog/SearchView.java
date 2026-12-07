package view.search_dialog;

import interface_adapter.body_code_search.SearchState;
import interface_adapter.body_code_search.SearchDialogController;
import interface_adapter.body_code_search.SearchViewModel;
import interface_adapter.body_code_search.SearchViewModelListener;
import use_case.body_code_search.BodySearchStrategy;
import use_case.body_code_search.SearchOutputData;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JToggleButton;
import javax.swing.ListSelectionModel;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.EnumMap;
import java.util.Map;

/**
 * Modal dialog that coordinates body-search cards, results, and body
 * confirmation.
 */
public class SearchView extends JDialog implements SearchViewModelListener {
    /** Mode bar padding. */
    private static final int MODE_BAR_PADDING = 8;

    /** Status vertical padding. */
    private static final int STATUS_VERTICAL_PADDING = 6;

    /** Status horizontal padding. */
    private static final int STATUS_HORIZONTAL_PADDING = 8;

    /** Results split ratio. */
    private static final double RESULTS_SPLIT_RATIO = 0.4;

    /** Column padding. */
    private static final int COLUMN_PADDING = 24;

    /** Max column width. */
    private static final int MAX_COLUMN_WIDTH = 420;


    /** The minimum width. */
    private static final int MINIMUM_WIDTH = 600;
    /** The minimum height. */
    private static final int MINIMUM_HEIGHT = 400;

    /** The search view model. */
    private final SearchViewModel searchViewModel;
    /** The search dialog controller. */
    private final SearchDialogController searchDialogController;
    /** The search strategies. */
    private final Map<SearchState.SearchModes,
            BodySearchStrategy> searchStrategies =
            new EnumMap<>(SearchState.SearchModes.class);
    /** The search view names. */
    private final Map<SearchState.SearchModes, String> searchViewNames =
            new EnumMap<>(SearchState.SearchModes.class);

    /** The search settings card layout. */
    private final CardLayout searchSettingsCardLayout = new CardLayout();
    /** The search settings card. */
    private final JPanel searchSettingsCard = new JPanel(
            searchSettingsCardLayout);
    /** The results table model. */
    private final DefaultTableModel resultsTableModel = new DefaultTableModel(
            ) {
        @Override
        public boolean isCellEditable(final int row, final int column) {
            return false;
        }
    };
    /** The results table. */
    private final JTable resultsTable = new JTable(resultsTableModel);
    /** The results status. */
    private final JLabel resultsStatus = new JLabel(" ");
    /** The cancel button. */
    private final JButton cancelButton = new JButton("Cancel");
    /** The confirm button. */
    private final JButton confirmButton = new JButton("Confirm");

    /** The major toggle. */
    private final JToggleButton majorToggle = new JToggleButton("Major Body");
    /** The small toggle. */
    private final JToggleButton smallToggle = new JToggleButton("Small Body");
    /** The rendered output data. */
    private SearchOutputData renderedOutputData;

    /**
     * Creates the dialog with its view model, mode controller, and search
     * cards.
     * @param providedSearchViewModel the search view model
     * @param providedSearchDialogController the search dialog controller
     * @param majorBodySearchView the major body search view
     * @param smallBodySearchView the small body search view
     */
    public SearchView(final SearchViewModel providedSearchViewModel,
                      final SearchDialogController
                              providedSearchDialogController,
                      final MajorBodySearchView majorBodySearchView,
                      final SmallBodySearchView smallBodySearchView) {
        this.searchViewModel = providedSearchViewModel;
        this.searchDialogController = providedSearchDialogController;
        this.searchViewModel.addListener(this);

        searchStrategies.put(majorBodySearchView.getSearchMode(),
                majorBodySearchView);
        searchStrategies.put(smallBodySearchView.getSearchMode(),
                smallBodySearchView);
        searchViewNames.put(majorBodySearchView.getSearchMode(),
                majorBodySearchView.getViewName());
        searchViewNames.put(smallBodySearchView.getSearchMode(),
                smallBodySearchView.getViewName());

        this.setTitle("Celestial Body Search");
        this.setMinimumSize(new Dimension(MINIMUM_WIDTH, MINIMUM_HEIGHT));
        this.setModal(true);
        this.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);

        this.setLayout(new BorderLayout());
        resultsTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        resultsTable.setFillsViewportHeight(true);
        resultsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        confirmButton.setEnabled(false);
        resultsTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                boolean canConfirm = hasConfirmableSelection();
                confirmButton.setEnabled(canConfirm);
                providedSearchDialogController.updateSelectionState(canConfirm);
            }
        });

        ButtonGroup searchModeGroup = new ButtonGroup();
        searchModeGroup.add(majorToggle);
        searchModeGroup.add(smallToggle);

        majorToggle.addActionListener(evt -> providedSearchDialogController
                .selectMode(SearchState.SearchModes.MAJOR_BODY));
        smallToggle.addActionListener(evt -> providedSearchDialogController
                .selectMode(SearchState.SearchModes.SMALL_BODY));

        JPanel searchModeBar = new JPanel(new GridLayout(1, 2));
        searchModeBar.setBorder(BorderFactory.createEmptyBorder(
                MODE_BAR_PADDING, MODE_BAR_PADDING, 0, MODE_BAR_PADDING));
        searchModeBar.add(majorToggle);
        searchModeBar.add(smallToggle);

        searchSettingsCard.add(majorBodySearchView,
                majorBodySearchView.getViewName());
        searchSettingsCard.add(smallBodySearchView,
                smallBodySearchView.getViewName());
        JPanel searchPanel = new JPanel(new BorderLayout());
        searchPanel.add(searchModeBar, BorderLayout.NORTH);
        searchPanel.add(searchSettingsCard, BorderLayout.CENTER);
        JPanel resultsPanel = new JPanel(new BorderLayout());
        resultsStatus.setBorder(BorderFactory.createEmptyBorder(
                STATUS_VERTICAL_PADDING, STATUS_HORIZONTAL_PADDING,
                STATUS_VERTICAL_PADDING, STATUS_HORIZONTAL_PADDING));
        resultsPanel.add(resultsStatus, BorderLayout.NORTH);
        resultsPanel.add(new JScrollPane(resultsTable), BorderLayout.CENTER);
        JSplitPane searchResultsSplit = new JSplitPane(JSplitPane
                .VERTICAL_SPLIT, searchPanel, resultsPanel);
        searchResultsSplit.setResizeWeight(RESULTS_SPLIT_RATIO);
        searchResultsSplit.setContinuousLayout(true);
        this.add(searchResultsSplit, BorderLayout.CENTER);

        JPanel dialogActions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        dialogActions.add(cancelButton);
        dialogActions.add(confirmButton);
        this.add(dialogActions, BorderLayout.SOUTH);
        cancelButton.addActionListener(event -> providedSearchDialogController
                .closeDialog());
        confirmButton.addActionListener(event -> confirmSelectedBody());
        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(final WindowEvent event) {
                providedSearchDialogController.closeDialog();
            }
        });
        stateChanged();
        this.pack();
        searchResultsSplit.setDividerLocation(RESULTS_SPLIT_RATIO);
        this.setLocationRelativeTo(null);
    }

    /**
     * Updates the active card, result table, dialog visibility, and confirm
     * availability.
     */
    @Override
    public void stateChanged() {
        SearchState currentState = searchViewModel.getState();
        BodySearchStrategy activeStrategy = searchStrategies.get(currentState
                .getSearchMode());
        if (activeStrategy == null) {
            throw new IllegalStateException(
                    "No search strategy registered for " + currentState
                    .getSearchMode());
        }

        searchSettingsCardLayout.show(searchSettingsCard,
                searchViewNames.get(currentState.getSearchMode()));
        majorToggle.setSelected(currentState.getSearchMode() == SearchState
                .SearchModes.MAJOR_BODY);
        smallToggle.setSelected(currentState.getSearchMode() == SearchState
                .SearchModes.SMALL_BODY);
        renderSearchResults(searchViewModel.getSearchOutputData());
        if (this.isVisible() != currentState.getIsDisplayed()) {
            this.setVisible(currentState.getIsDisplayed());
        }
    }

    private void renderSearchResults(final SearchOutputData outputData) {
        if (outputData == renderedOutputData) {
            return;
        }
        renderedOutputData = outputData;
        resultsTable.clearSelection();
        confirmButton.setEnabled(false);
        resultsTableModel.setRowCount(0);
        resultsTableModel.setColumnCount(0);
        if (outputData == null) {
            resultsStatus.setText(" ");
            return;
        }

        for (String columnLabel : outputData.getColumnLabels()) {
            resultsTableModel.addColumn(columnLabel);
        }
        for (java.util.List<String> row : outputData.getRows()) {
            resultsTableModel.addRow(row.toArray());
        }
        resizeResultColumns(outputData);
        resultsStatus.setText(outputData.hasResults()
                ? outputData.getRows().size() + " bodies found."
                : "No bodies found.");
    }

    private void resizeResultColumns(final SearchOutputData outputData) {
        for (int columnIndex = 0; columnIndex < outputData.getColumnLabels()
                .size(); columnIndex++) {
            int width = getFontMetrics(resultsTable.getFont())
                    .stringWidth(outputData.getColumnLabels().get(columnIndex))
                            + COLUMN_PADDING;
            for (java.util.List<String> row : outputData.getRows()) {
                width = Math.max(width, getFontMetrics(resultsTable.getFont())
                        .stringWidth(row.get(columnIndex)) + COLUMN_PADDING);
            }
            resultsTable.getColumnModel().getColumn(columnIndex)
                    .setPreferredWidth(Math.min(width, MAX_COLUMN_WIDTH));
        }
    }

    /**
     * Returns whether the selected row contains the required body identity
     * fields.
     * @return whether the condition is satisfied
     */
    private boolean hasConfirmableSelection() {
        int selectedRow = resultsTable.getSelectedRow();
        if (selectedRow < 0) {
            return false;
        }
        int modelRow = resultsTable.convertRowIndexToModel(selectedRow);
        String id = getCell(modelRow, "ID");
        String name = getCell(modelRow, "Name");
        String designation = getCell(modelRow, "Primary Designation");
        return !id.isBlank() && !(name.isBlank() && designation.isBlank());
    }

    /** Commits the selected row and closes the dialog. */
    private void confirmSelectedBody() {
        if (!hasConfirmableSelection()) {
            return;
        }
        int modelRow = resultsTable.convertRowIndexToModel(resultsTable
                .getSelectedRow());
        String id = getCell(modelRow, "ID");
        String name = getCell(modelRow, "Name");
        String nameOrDesignation = name.isBlank() ? getCell(modelRow,
                "Primary Designation") : name;
        searchDialogController.confirmSelection(id, nameOrDesignation);
    }

    /**
     * Returns a trimmed table cell value, or an empty string when the column is
     * absent.
     * @param modelRow the model row
     * @param columnName the column name
     * @return the cell
     */
    private String getCell(final int modelRow, final String columnName) {
        int columnIndex = resultsTableModel.findColumn(columnName);
        if (columnIndex < 0) {
            return "";
        }
        Object value = resultsTableModel.getValueAt(modelRow, columnIndex);
        return value == null ? "" : value.toString().trim();
    }

}
