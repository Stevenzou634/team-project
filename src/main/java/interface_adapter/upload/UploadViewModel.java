package interface_adapter.upload;

import java.util.ArrayList;
import java.util.List;

/**
 * The ViewModel for the Upload View.
 */
public class UploadViewModel {

    /** The view name. */
    public static final String VIEW_NAME = "upload";

    /** The title label. */
    public static final String TITLE_LABEL = "Upload a Photo";
    /** The choose image button label. */
    public static final String CHOOSE_IMAGE_BUTTON_LABEL = "Choose image...";
    /** The no image label. */
    public static final String NO_IMAGE_LABEL = "No image selected";
    /** The preview error label. */
    public static final String PREVIEW_ERROR_LABEL = "Preview not available";
    /** The photo title label. */
    public static final String PHOTO_TITLE_LABEL = "Title";
    /** The celestial object label. */
    public static final String CELESTIAL_OBJECT_LABEL = "Celestial object";
    /** The date taken label. */
    public static final String DATE_TAKEN_LABEL = "Date taken (YYYY-MM-DD)";
    /** The submit button label. */
    public static final String SUBMIT_BUTTON_LABEL = "Upload";
    /** The back button label. */
    public static final String BACK_BUTTON_LABEL = "Back";

    /** The listeners. */
    private final List<UploadViewModelListener> listeners = new ArrayList<>();

    /** The state. */
    private UploadState state = new UploadState();

    /**
     * Gets the current upload state.
     * @return The current upload state.
     */
    public UploadState getState() {
        return this.state;
    }
    /**
     * Replaces the current upload state.
     * @param providedState The new upload state.
     */
    public void setState(final UploadState providedState) {
        this.state = providedState;
    }

    /**
     * Adds a listener to be notified when the state changes.
     * @param listener The listener to add.
     */
    public void addListener(final UploadViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies all listeners that the state has changed.
     */
    public void notifyStateChanged() {
        for (UploadViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
