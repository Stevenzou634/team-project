package use_case.body_code_search;

import interface_adapter.body_code_search.SearchState;
import org.junit.jupiter.api.Test;
import view.search_dialog.MajorBodySearchView;
import view.search_dialog.SmallBodySearchView;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BodySearchStrategyTest {

    @Test
    void majorBodyStrategyProvidesMajorModeAndInput() {
        MajorBodySearchView strategy = new MajorBodySearchView();

        assertEquals(SearchState.SearchModes.MAJOR_BODY, strategy.getSearchMode());
        assertEquals("major body", strategy.getViewName());
        assertTrue(strategy.buildInputData().isPresent());
        assertTrue(strategy.buildInputData().get().isMajorBody());
    }

    @Test
    void smallBodyStrategyProvidesSmallModeAndValidatesEmptyInput() {
        SmallBodySearchView strategy = new SmallBodySearchView();

        assertEquals(SearchState.SearchModes.SMALL_BODY, strategy.getSearchMode());
        assertEquals("small body", strategy.getViewName());
        assertFalse(strategy.buildInputData().isPresent());
    }
}
