package use_case.upload;

import java.io.IOException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;

import entity.Post;

/**
 * The Upload Interactor.
 * Validates the photo and its details, then saves it under the user's account.
 */
public class UploadInteractor implements UploadInputBoundary {
    /** The post data access object. */
    private final UploadDataAccessInterface postDataAccessObject;
    /** The upload presenter. */
    private final UploadOutputBoundary uploadPresenter;
    /** The clock. */
    private final Clock clock;

    /**
     * Creates an UploadInteractor with given DAO and presenter, using the
     * system clock to get today's date.
     * @param providedPostDataAccessObject The DAO for saving posts.
     * @param providedUploadPresenter The presenter for the Upload Use Case.
     */
    public UploadInteractor(
            final UploadDataAccessInterface providedPostDataAccessObject,
            final UploadOutputBoundary providedUploadPresenter) {
        this(providedPostDataAccessObject, providedUploadPresenter,
                Clock.systemDefaultZone());
    }

    /**
     * Creates an UploadInteractor with given DAO, presenter, and clock, so
     * tests can control today's date.
     * @param inputProvidedPostDataAccessObject The DAO for saving posts.
     * @param inputProvidedUploadPresenter The presenter for the Upload Use
     * Case.
     * @param providedClock The clock used to get today's date.
     */
    public UploadInteractor(final UploadDataAccessInterface
            inputProvidedPostDataAccessObject,
                            final UploadOutputBoundary
                                    inputProvidedUploadPresenter,
                            final Clock providedClock) {
        this.postDataAccessObject = inputProvidedPostDataAccessObject;
        this.uploadPresenter = inputProvidedUploadPresenter;
        this.clock = providedClock;
    }

    /**
     * Validates the photo and its details, then saves it under the user's
     * account.
     * @param inputData The input data.
     */
    @Override
    public void execute(final UploadInputData inputData) {
        final String imagePath = inputData.getImagePath();
        final String title = trim(inputData.getTitle());
        final String celestialObject = trim(inputData.getCelestialObject());

        if (imagePath == null || imagePath.isBlank()) {
            uploadPresenter.prepareFailView("Please select an image.");
            return;
        }
        if (!isSupportedImage(imagePath)) {
            uploadPresenter.prepareFailView(
                    "Only JPG and PNG images are supported.");
            return;
        }
        if (title.isEmpty()) {
            uploadPresenter.prepareFailView("Title cannot be empty.");
            return;
        }
        if (celestialObject.isEmpty()) {
            uploadPresenter.prepareFailView(
                    "Celestial object cannot be empty.");
            return;
        }

        final LocalDate dateTaken;
        try {
            dateTaken = LocalDate.parse(trim(inputData.getDateTaken()));
        } catch (DateTimeParseException ex) {
            uploadPresenter.prepareFailView(
                    "Date must be in the format YYYY-MM-DD.");
            return;
        }
        if (dateTaken.isAfter(LocalDate.now(clock))) {
            uploadPresenter.prepareFailView(
                    "Date taken cannot be in the future.");
            return;
        }

        final Post post = new Post(title, inputData.getUsername(),
                celestialObject, dateTaken, imagePath);
        try {
            postDataAccessObject.save(post);
        } catch (IOException ex) {
            uploadPresenter.prepareFailView(
                    "Could not save the photo. Please check that the file "
                            + "exists.");
            return;
        }
        uploadPresenter.prepareSuccessView(new UploadOutputData(title));
    }

    /**
     * Checks whether the file is a supported image (JPG or PNG), based on its
     * extension.
     * @param path The path of the file.
     * @return True if the file is a JPG or PNG image; false otherwise.
     */
    private static boolean isSupportedImage(final String path) {
        final String lower = path.toLowerCase(Locale.ROOT);
        return lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower
                .endsWith(".png");
    }

    /**
     * Removes leading and trailing whitespace, treating null as an empty
     * string.
     * @param text The text to trim.
     * @return The trimmed text, or an empty string if the text is null.
     */
    private static String trim(final String text) {
        if (text == null) {
            return "";
        }
        return text.trim();
    }
}
