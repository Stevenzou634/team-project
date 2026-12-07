package interface_adapter.saved_queries;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Represents the information displayed in the saved queries view.
 */
public class SavedQueriesState {
    /** The summaries. */
    private final List<String> summaries;
    /** The selected index. */
    private final int selectedIndex;
    /** The details. */
    private final String details;
    /** The message. */
    private final String message;

    /**
     * Creates a SavedQueriesState with the given display information.
     * @param providedSummaries The summaries of the saved observations.
     * @param providedSelectedIndex The selected index, or -1 if nothing is
     * selected.
     * @param providedDetails The details of the selected observation.
     * @param providedMessage The message displayed to the user.
     */
    public SavedQueriesState(final List<String> providedSummaries,
                             final int providedSelectedIndex,
                             final String providedDetails,
                             final String providedMessage) {
        this.summaries = Collections.unmodifiableList(
                new ArrayList<>(providedSummaries));
        this.selectedIndex = providedSelectedIndex;
        this.details = providedDetails;
        this.message = providedMessage;
    }

    /**
     * Gets the summaries of the saved observations.
     * @return The list of observation summaries.
     */
    public List<String> getSummaries() {
        return summaries;
    }
    /**
     * Gets the index of the selected observation.
     * @return The selected index, or -1 if nothing is selected.
     */
    public int getSelectedIndex() {
        return selectedIndex;
    }
    /**
     * Gets the details of the selected observation.
     * @return The details displayed in the view.
     */
    public String getDetails() {
        return details;
    }
    /**
     * Gets the message displayed to the user.
     * @return The current display message.
     */
    public String getMessage() {
        return message;
    }
}
