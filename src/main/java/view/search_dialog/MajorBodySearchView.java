package view.search_dialog;

import interface_adapter.body_code_search.MajorBodySearchViewModel;
import interface_adapter.body_code_search.SearchController;
import interface_adapter.body_code_search.SearchState;
import use_case.body_code_search.BodySearchStrategy;
import use_case.body_code_search.SearchInputData;

import javax.swing.*;
import java.awt.*;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

/** View for initiating a major-body search. */
public class MajorBodySearchView extends JPanel implements BodySearchStrategy {

    private final JButton searchButton = new JButton("Search");
    private final JLabel status = new JLabel(" ");
    private SearchController searchController;

    /** Creates the major-body search card. */
    public MajorBodySearchView() {
        this.setLayout(new BorderLayout(8, 8));

        JLabel title = new JLabel("Search Major Bodies");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        this.add(title, BorderLayout.NORTH);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(status);
        actions.add(searchButton);
        this.add(actions, BorderLayout.SOUTH);
        searchButton.addActionListener(event -> submitSearch());
    }

    /** Supplies the controller used to submit the major-body request. */
    public void setSearchController(SearchController searchController) {
        this.searchController = searchController;
    }

    public SearchState.SearchModes getSearchMode() {
        return SearchState.SearchModes.MAJOR_BODY;
    }

    public String getViewName() {
        return MajorBodySearchViewModel.VIEW_NAME;
    }

    @Override
    public Optional<SearchInputData> buildInputData() {
        return Optional.of(new SearchInputData());
    }

    private void submitSearch() {
        if (searchController == null) {
            throw new IllegalStateException("SearchController has not been set");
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