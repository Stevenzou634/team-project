package view.search_dialog;

import interface_adapter.body_code_search.MajorBodySearchViewModel;
import interface_adapter.body_code_search.SearchController;
import interface_adapter.body_code_search.SearchState;
import use_case.body_code_search.BodySearchStrategy;
import use_case.body_code_search.SearchInputData;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

/** View for initiating a major-body search. */
public class MajorBodySearchView extends JPanel implements BodySearchStrategy {
    /** Panel gap. */
    private static final int PANEL_GAP = 8;

    /** Title font size. */
    private static final float TITLE_FONT_SIZE = 18f;


    /** The search button. */
    private final JButton searchButton = new JButton("Search");
    /** The status. */
    private final JLabel status = new JLabel(" ");
    /** The search controller. */
    private SearchController searchController;

    /** Creates the major-body search card. */
    public MajorBodySearchView() {
        this.setLayout(new BorderLayout(PANEL_GAP, PANEL_GAP));

        JLabel title = new JLabel("Search Major Bodies");
        title.setFont(title.getFont().deriveFont(Font.BOLD, TITLE_FONT_SIZE));
        this.add(title, BorderLayout.NORTH);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(status);
        actions.add(searchButton);
        this.add(actions, BorderLayout.SOUTH);
        searchButton.addActionListener(event -> submitSearch());
    }

    /** Supplies the controller used to submit the major-body request.
     * @param providedSearchController the search controller
     */
    public void setSearchController(final SearchController
            providedSearchController) {
        this.searchController = providedSearchController;
    }

    /**
     * Returns the search mode.
     * @return the search mode
     */
    public SearchState.SearchModes getSearchMode() {
        return SearchState.SearchModes.MAJOR_BODY;
    }
    /**
     * Returns the view name.
     * @return the view name
     */
    public String getViewName() {
        return MajorBodySearchViewModel.VIEW_NAME;
    }
    /**
     * Build input data.
     * @return the resulting optional
     */
    @Override
    public Optional<SearchInputData> buildInputData() {
        return Optional.of(new SearchInputData());
    }
    private void submitSearch() {
        if (searchController == null) {
            throw new IllegalStateException(
                    "SearchController has not been set");
        }

        Optional<SearchInputData> inputData = buildInputData();
        if (inputData.isEmpty()) {
            return;
        }

        searchButton.setEnabled(false);
        status.setText("Searching...");
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                searchController.execute(inputData.get());
                return null;
            }

            @Override
            protected void done() {
                searchButton.setEnabled(true);
                try {
                    get();
                    status.setText("Search request completed.");
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    status.setText("Search request failed.");
                } catch (ExecutionException exception) {
                    status.setText("Search request failed.");
                }
            }
        }.execute();
    }
}
