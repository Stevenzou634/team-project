package view;

import interface_adapter.DialogViewModel;
import interface_adapter.DialogViewModelListener;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;

/** Renders dialog requests using the application's Swing presentation layer. */
public class DialogView implements DialogViewModelListener {

    private final Component ownerComponent;

    public DialogView(Component ownerComponent, DialogViewModel dialogViewModel) {
        this.ownerComponent = ownerComponent;
        dialogViewModel.addListener(this);
    }

    @Override
    public void dialogRequested(DialogViewModel.Request request) {
        if (SwingUtilities.isEventDispatchThread()) {
            render(request);
        }
        else {
            SwingUtilities.invokeLater(() -> render(request));
        }
    }

    private void render(DialogViewModel.Request request) {
        if (request.getType() == DialogViewModel.RequestType.MESSAGE) {
            final int messageType = request.getMessageType() == DialogViewModel.MessageType.ERROR
                    ? JOptionPane.ERROR_MESSAGE : JOptionPane.INFORMATION_MESSAGE;
            JOptionPane.showMessageDialog(ownerComponent, request.getMessage(), request.getTitle(), messageType);
        }
        else if (request.getType() == DialogViewModel.RequestType.PHOTO_DETAILS) {
            final Window owner = SwingUtilities.getWindowAncestor(ownerComponent);
            new PhotoDetailDialog(owner, request.getPhoto()).setVisible(true);
        }
        else if (request.getType() == DialogViewModel.RequestType.IMAGE_SELECTION) {
            final JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new FileNameExtensionFilter("Images (JPG, PNG)", "jpg", "jpeg", "png"));
            if (chooser.showOpenDialog(ownerComponent) == JFileChooser.APPROVE_OPTION) {
                request.getImageSelectionCallback().accept(chooser.getSelectedFile().getAbsolutePath());
            }
        }
    }
}