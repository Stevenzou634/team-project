package view.search_dialog;

import interface_adapter.body_code_search.SearchState;
import use_case.body_code_search.SearchInputData;

import java.util.Optional;

/** Defines a major- or small-body search form used by the search dialog. */
public interface BodySearchStrategy {
    /** Returns the mode handled by this strategy. */
    SearchState.SearchModes getSearchMode();

    /** Returns the Swing card name used to display this strategy. */
    String getViewName();

    /** Builds validated input data, or an empty value if the form is incomplete. */
    Optional<SearchInputData> buildInputData();
}
