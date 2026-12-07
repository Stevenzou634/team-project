package use_case.body_code_search;

import java.util.Optional;

/** Inner search-policy contract for constructing a body-search request. */
public interface BodySearchStrategy {
    /**
     * Builds validated use-case input, or an empty value if the search form is
     * invalid.
     * @return the resulting optional
     */
    Optional<SearchInputData> buildInputData();
}
