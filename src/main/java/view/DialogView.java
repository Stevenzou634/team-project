package view;

import interface_adapter.DialogViewModel;
import interface_adapter.DialogViewModelListener;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Component;
import java.awt.Window;

/** Renders dialog requests using the application's Swing presentation layer. */
public class DialogView implements DialogViewModelListener {

    /** The owner component. */
    private final Component ownerComponent;

    /**
     * Creates a dialog view instance.
     * @param providedOwnerComponent the owner component
     * @param dialogViewModel the dialog view model
     */
    public DialogView(final Component providedOwnerComponent,
            final DialogViewModel dialogViewModel) {
        this.ownerComponent = providedOwnerComponent;
        dialogViewModel.addListener(this);
    }

    /**
     * Dialog requested.
     * @param request the request
     */
    @Override
    public void dialogRequested(final DialogViewModel.Request request) {
        if (SwingUtilities.isEventDispatchThread()) {
            render(request);
        } else {
            SwingUtilities.invokeLater(() -> render(request));
        }
    }

    private void render(final DialogViewModel.Request request) {
        if (request.getType() == DialogViewModel.RequestType.MESSAGE) {
            final int messageType = request.getMessageType() == DialogViewModel
                    .MessageType.ERROR
                    ? JOptionPane.ERROR_MESSAGE : JOptionPane
                            .INFORMATION_MESSAGE;
            JOptionPane.showMessageDialog(ownerComponent, request.getMessage(),
                    request.getTitle(), messageType);
        } else if (request.getType() == DialogViewModel.RequestType
                .PHOTO_DETAILS) {
            final Window owner = SwingUtilities.getWindowAncestor(
                    ownerComponent);
            new PhotoDetailDialog(owner, request.getPhoto()).setVisible(true);
        } else if (request.getType() == DialogViewModel.RequestType
                .IMAGE_SELECTION) {
            final JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new FileNameExtensionFilter(
                    "Images (JPG, PNG)", "jpg", "jpeg", "png"));
            if (chooser.showOpenDialog(ownerComponent) == JFileChooser
                    .APPROVE_OPTION) {
                request.getImageSelectionCallback().accept(chooser
                        .getSelectedFile().getAbsolutePath());
            }
        }
    }
}
