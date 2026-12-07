package view;

import interface_adapter.ViewSwitchController;
import interface_adapter.DialogController;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.upload.UploadController;
import interface_adapter.upload.UploadState;
import interface_adapter.upload.UploadViewModel;
import interface_adapter.upload.UploadViewModelListener;

import javax.imageio.ImageIO;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.Component;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.function.Consumer;

/**
 * The View for the Upload Use Case.
 */
public class UploadView extends JPanel implements UploadViewModelListener {

    /** The field width. */
    private static final int FIELD_WIDTH = 15;

    /** The upload view model. */
    private final UploadViewModel uploadViewModel;
    /** The logged in view model. */
    private final LoggedInViewModel loggedInViewModel;

    /** The selected image label. */
    private final JLabel selectedImageLabel = new JLabel(UploadViewModel
            .NO_IMAGE_LABEL);
    /** The preview. */
    private final ImagePreview preview = new ImagePreview();
    /** The title input field. */
    private final JTextField titleInputField = new JTextField(FIELD_WIDTH);
    /** The celestial object input field. */
    private final JTextField celestialObjectInputField = new JTextField(
            FIELD_WIDTH);
    /** The date taken input field. */
    private final JTextField dateTakenInputField = new JTextField(FIELD_WIDTH);

    /** The upload controller. */
    private UploadController uploadController;
    /** The dialog controller. */
    private DialogController dialogController;
    /** The view switch controller. */
    private ViewSwitchController viewSwitchController;

    /**
     * Creates an UploadView with given view models.
     * @param providedUploadViewModel The view model for this view.
     * @param providedLoggedInViewModel The view model holding the logged-in
     * user's username.
     */
    public UploadView(final UploadViewModel providedUploadViewModel,
            final LoggedInViewModel providedLoggedInViewModel) {
        this.uploadViewModel = providedUploadViewModel;
        this.loggedInViewModel = providedLoggedInViewModel;
        providedUploadViewModel.addListener(this);

        final JLabel title = new JLabel(UploadViewModel.TITLE_LABEL);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        final JButton chooseImage = new JButton(UploadViewModel
                .CHOOSE_IMAGE_BUTTON_LABEL);
        final JPanel imagePanel = new JPanel();
        imagePanel.add(chooseImage);
        imagePanel.add(selectedImageLabel);

        // The preview always takes the same space, so the form doesn't jump
        // when an image is chosen.
        final JPanel previewPanel = new JPanel();
        previewPanel.add(preview);

        final LabelTextPanel titleInfo = new LabelTextPanel(
                new JLabel(UploadViewModel.PHOTO_TITLE_LABEL), titleInputField);
        final LabelTextPanel celestialObjectInfo = new LabelTextPanel(
                new JLabel(UploadViewModel.CELESTIAL_OBJECT_LABEL),
                        celestialObjectInputField);
        final LabelTextPanel dateTakenInfo = new LabelTextPanel(
                new JLabel(UploadViewModel.DATE_TAKEN_LABEL),
                        dateTakenInputField);
        dateTakenInputField.setText(providedUploadViewModel.getState()
                .getDateTaken());

        final JButton back = new JButton(UploadViewModel.BACK_BUTTON_LABEL);
        final JButton submit = new JButton(UploadViewModel.SUBMIT_BUTTON_LABEL);
        final JPanel buttons = new JPanel();
        buttons.add(back);
        buttons.add(submit);

        chooseImage.addActionListener(evt -> chooseImage());

        submit.addActionListener(evt -> {
            final UploadState state = providedUploadViewModel.getState();
            uploadController.execute(
                    providedLoggedInViewModel.getState().getUsername(),
                    state.getImagePath(),
                    state.getTitle(),
                    state.getCelestialObject(),
                    state.getDateTaken());
        });

        back.addActionListener(evt -> viewSwitchController.switchTo(
                LoggedInViewModel.VIEW_NAME));

        addTextListener(titleInputField, text -> providedUploadViewModel
                .getState().setTitle(text));
        addTextListener(celestialObjectInputField,
                text -> providedUploadViewModel.getState().setCelestialObject(
                text));
        addTextListener(dateTakenInputField, text -> providedUploadViewModel
                .getState().setDateTaken(text));

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.add(title);
        this.add(imagePanel);
        this.add(previewPanel);
        this.add(titleInfo);
        this.add(celestialObjectInfo);
        this.add(dateTakenInfo);
        this.add(buttons);
    }

    /**
     * Opens a file chooser that only shows JPG and PNG images, and stores the
     * chosen file in the state.
     */
    private void chooseImage() {
        dialogController.requestImageSelection(imagePath -> {
            final File file = new File(imagePath);
            uploadViewModel.getState().setImagePath(file.getAbsolutePath());
            selectedImageLabel.setText(file.getName());
            showPreview(file);
        });
    }

    /**
     * Shows a preview of the chosen image. If the file cannot be read as an
     * image, shows a message instead.
     * @param file The image file the user chose.
     */
    private void showPreview(final File file) {
        BufferedImage image = null;
        try {
            image = ImageIO.read(file);
        } catch (IOException ex) {
            // Handled below: image stays null.
        }
        if (image == null) {
            preview.setMessage(UploadViewModel.PREVIEW_ERROR_LABEL);
        } else {
            preview.setImage(image);
        }
    }

    /**
     * Copies the text of the field into the state every time the user types.
     * @param field The text field to listen to.
     * @param updateState The action that stores the new text in the state.
     */
    private static void addTextListener(final JTextField field,
            final Consumer<String> updateState) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(final DocumentEvent e) {
                updateState.accept(field.getText());
            }

            @Override
            public void removeUpdate(final DocumentEvent e) {
                updateState.accept(field.getText());
            }

            @Override
            public void changedUpdate(final DocumentEvent e) {
                updateState.accept(field.getText());
            }
        });
    }

    /**
     * Shows the error or success message from the presenter, then clears it.
     * After a successful upload, also clears the form.
     */
    @Override
    public void stateChanged() {
        final UploadState state = uploadViewModel.getState();
        if (state.getError() != null) {
            dialogController.showErrorMessage("Upload", state.getError());
            // Clear the error so it isn't shown again on the next update.
            state.setError(null);
        }
        if (state.getSuccessMessage() != null) {
            dialogController.showInformationMessage("Upload",
                    state.getSuccessMessage());
            state.setSuccessMessage(null);
            // The presenter replaced the state with an empty one; show it in
            // the fields.
            selectedImageLabel.setText(UploadViewModel.NO_IMAGE_LABEL);
            preview.clear();
            titleInputField.setText(state.getTitle());
            celestialObjectInputField.setText(state.getCelestialObject());
            dateTakenInputField.setText(state.getDateTaken());
        }
    }

    /**
     * Sets the controller used when the user clicks Upload.
     * @param providedUploadController The controller for the Upload Use Case.
     */
    public void setUploadController(final UploadController
            providedUploadController) {
        this.uploadController = providedUploadController;
    }

    /**
     * Updates the dialog controller.
     * @param providedDialogController the dialog controller
     */
    public void setDialogController(final DialogController
            providedDialogController) {
        this.dialogController = providedDialogController;
    }

    /**
     * Sets the controller used when the user clicks Back.
     * @param providedViewSwitchController The controller for switching views.
     */
    public void setViewSwitchController(final ViewSwitchController
            providedViewSwitchController) {
        this.viewSwitchController = providedViewSwitchController;
    }
}
