package interface_adapter.upload;

import use_case.upload.UploadInputBoundary;
import use_case.upload.UploadInputData;

/**
 * Controller for the Upload Use Case.
 */
public class UploadController {

    /** The upload interactor. */
    private final UploadInputBoundary uploadInteractor;

    /**
     * Creates an UploadController with given interactor.
     * @param providedUploadInteractor The interactor for the Upload Use Case.
     */
    public UploadController(
            final UploadInputBoundary providedUploadInteractor) {
        this.uploadInteractor = providedUploadInteractor;
    }

    /**
     * Executes the Upload Use Case.
     * @param username The username of the logged-in user.
     * @param imagePath The path of the image file the user selected.
     * @param title The title of the photo.
     * @param celestialObject The name of the celestial object shown in the
     * photo.
     * @param dateTaken The date the photo was taken, in the format YYYY-MM-DD.
     */
    public void execute(final String username, final String imagePath,
            final String title,
                        final String celestialObject, final String dateTaken) {
        final UploadInputData inputData = new UploadInputData(
                username, imagePath, title, celestialObject, dateTaken);
        uploadInteractor.execute(inputData);
    }
}
