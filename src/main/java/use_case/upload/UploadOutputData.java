package use_case.upload;

/**
 * Output Data for the Upload Use Case.
 */
public class UploadOutputData {
    /** The title. */
    private final String title;

    /**
     * Creates an UploadOutputData with given title.
     * @param providedTitle The title of the uploaded photo.
     */
    public UploadOutputData(final String providedTitle) {
        this.title = providedTitle;
    }

    /**
     * Gets the title of the uploaded photo.
     * @return The title of the uploaded photo.
     */
    public String getTitle() {
        return this.title;
    }
}
