package interface_adapter.upload;

import java.time.LocalDate;

/**
 * The state for the Upload View Model.
 */
public class UploadState {
    /** The image path. */
    private String imagePath = "";
    /** The title. */
    private String title = "";
    /** The celestial object. */
    private String celestialObject = "";
    /** The date taken. */
    private String dateTaken = LocalDate.now().toString();
    /** The error. */
    private String error;
    /** The success message. */
    private String successMessage;

    /**
     * Gets the path of the image file the user selected.
     * @return The path of the selected image file, or an empty string if none
     * is selected.
     */
    public String getImagePath() {
        return this.imagePath;
    }
    /**
     * Sets the path of the image file the user selected.
     * @param providedImagePath The path of the selected image file.
     */
    public void setImagePath(final String providedImagePath) {
        this.imagePath = providedImagePath;
    }

    /**
     * Gets the title entered by the user.
     * @return The title of the photo.
     */
    public String getTitle() {
        return this.title;
    }
    /**
     * Sets the title entered by the user.
     * @param providedTitle The title of the photo.
     */
    public void setTitle(final String providedTitle) {
        this.title = providedTitle;
    }

    /**
     * Gets the celestial object entered by the user.
     * @return The name of the celestial object shown in the photo.
     */
    public String getCelestialObject() {
        return this.celestialObject;
    }
    /**
     * Sets the celestial object entered by the user.
     * @param providedCelestialObject The name of the celestial object shown in
     * the photo.
     */
    public void setCelestialObject(final String providedCelestialObject) {
        this.celestialObject = providedCelestialObject;
    }

    /**
     * Gets the date taken entered by the user. Defaults to today's date.
     * @return The date the photo was taken, in the format YYYY-MM-DD.
     */
    public String getDateTaken() {
        return this.dateTaken;
    }
    /**
     * Sets the date taken entered by the user.
     * @param providedDateTaken The date the photo was taken, in the format
     * YYYY-MM-DD.
     */
    public void setDateTaken(final String providedDateTaken) {
        this.dateTaken = providedDateTaken;
    }

    /**
     * Gets the error message to show to the user.
     * @return The error message, or null if there is no error.
     */
    public String getError() {
        return this.error;
    }
    /**
     * Sets the error message to show to the user.
     * @param providedError The error message, or null to clear it.
     */
    public void setError(final String providedError) {
        this.error = providedError;
    }

    /**
     * Gets the message to show after a successful upload.
     * @return The success message, or null if there is none.
     */
    public String getSuccessMessage() {
        return this.successMessage;
    }
    /**
     * Sets the message to show after a successful upload.
     * @param providedSuccessMessage The success message, or null to clear it.
     */
    public void setSuccessMessage(final String providedSuccessMessage) {
        this.successMessage = providedSuccessMessage;
    }
}
