package view;

import interface_adapter.ViewSwitchController;
import interface_adapter.DialogController;
import interface_adapter.explore.ExploreState;
import interface_adapter.explore.ExploreViewModel;
import interface_adapter.explore.ExploreViewModelListener;
import interface_adapter.logged_in.LoggedInViewModel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

/**
 * The View for the Explore Use Case: each user's photos, grouped by user.
 * Clicking a photo opens it in full size with its details.
 */
public class ExploreView extends JPanel implements ExploreViewModelListener {

    /** The title font scale. */
    private static final float TITLE_FONT_SCALE = 1.5f;
    /** The small font scale. */
    private static final float SMALL_FONT_SCALE = 0.8f;
    /** The padding. */
    private static final int PADDING = 16;
    /** The gap. */
    private static final int GAP = 12;
    /** The photos per row. */
    private static final int PHOTOS_PER_ROW = 4;
    /** The thumbnail width. */
    private static final int THUMBNAIL_WIDTH = 180;
    /** The thumbnail height. */
    private static final int THUMBNAIL_HEIGHT = 135;
    /** The scroll speed. */
    private static final int SCROLL_SPEED = 16;

    /** The explore view model. */
    private final ExploreViewModel exploreViewModel;
    /** The content panel. */
    private final JPanel contentPanel = new JPanel();

    /** The view switch controller. */
    private ViewSwitchController viewSwitchController;
    /** The dialog controller. */
    private DialogController dialogController;

    /**
     * Creates an ExploreView with given view model.
     * @param providedExploreViewModel The view model for this view.
     */
    public ExploreView(final ExploreViewModel providedExploreViewModel) {
        this.exploreViewModel = providedExploreViewModel;
        providedExploreViewModel.addListener(this);

        final JLabel title = new JLabel(ExploreViewModel.TITLE_LABEL);
        title.setFont(title.getFont().deriveFont(Font.BOLD,
                title.getFont().getSize() * TITLE_FONT_SCALE));

        final JButton back = new JButton(ExploreViewModel.BACK_BUTTON_LABEL);
        back.addActionListener(evt -> viewSwitchController.switchTo(
                LoggedInViewModel.VIEW_NAME));

        final JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING,
                PADDING, PADDING));
        topBar.add(title, BorderLayout.WEST);
        topBar.add(back, BorderLayout.EAST);

        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(0, PADDING,
                PADDING, PADDING));

        // Keep the content at the top of the scroll area instead of stretching
        // it.
        final JPanel contentWrapper = new JPanel(new BorderLayout());
        contentWrapper.add(contentPanel, BorderLayout.NORTH);
        final JScrollPane scrollPane = new JScrollPane(contentWrapper);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(SCROLL_SPEED);

        this.setLayout(new BorderLayout());
        this.add(topBar, BorderLayout.NORTH);
        this.add(scrollPane, BorderLayout.CENTER);
    }

    /**
     * Rebuilds the page from the latest explore state.
     */
    @Override
    public void stateChanged() {
        final ExploreState state = exploreViewModel.getState();
        contentPanel.removeAll();

        if (state.getMessage() != null) {
            final JLabel message = new JLabel(state.getMessage());
            message.setAlignmentX(Component.LEFT_ALIGNMENT);
            contentPanel.add(message);
        } else {
            for (ExploreState.UserSection section : state.getSections()) {
                contentPanel.add(createUserSection(section));
                contentPanel.add(Box.createVerticalStrut(GAP * 2));
            }
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    /**
     * Creates the section for one user: their username followed by their
     * photos.
     * @param section The user and their photos.
     * @return The panel for the section.
     */
    private JPanel createUserSection(final ExploreState.UserSection section) {
        final JLabel username = new JLabel(section.getUsername());
        username.setFont(username.getFont().deriveFont(Font.BOLD));

        final JPanel photos = new JPanel(new GridLayout(0, PHOTOS_PER_ROW, GAP,
                GAP));
        for (ExploreState.Photo photo : section.getPhotos()) {
            photos.add(createPhotoCard(photo));
        }
        // Fill the last row so the cards keep the same size.
        final int remainder = section.getPhotos().size() % PHOTOS_PER_ROW;
        if (remainder != 0) {
            for (int i = remainder; i < PHOTOS_PER_ROW; i++) {
                photos.add(new JPanel());
            }
        }

        final JPanel panel = new JPanel(new BorderLayout(0, GAP / 2));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(username, BorderLayout.NORTH);
        panel.add(photos, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Creates the card for one photo: a thumbnail with its title, celestial
     * object and date.
     * Clicking the card opens the photo in full size.
     * @param photo The photo to show.
     * @return The panel for the card.
     */
    private JPanel createPhotoCard(final ExploreState.Photo photo) {
        final ImagePreview thumbnail = new ImagePreview(THUMBNAIL_WIDTH,
                THUMBNAIL_HEIGHT);
        thumbnail.setAlignmentX(Component.LEFT_ALIGNMENT);
        thumbnail.setOpaque(true);
        thumbnail.setBackground(Color.BLACK);
        final BufferedImage image = ImageLoader.load(photo.getImagePath());
        if (image != null) {
            thumbnail.setImage(image);
        } else {
            thumbnail.setImage(ImageLoader.placeholder());
        }

        final JLabel title = new JLabel(photo.getTitle());
        final JLabel details = new JLabel(photo.getCelestialObject() + " - "
                + photo.getDateTaken());
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        details.setAlignmentX(Component.LEFT_ALIGNMENT);
        details.setFont(details.getFont().deriveFont(details.getFont().getSize(
                ) * SMALL_FONT_SCALE));

        final JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.add(thumbnail);
        card.add(title);
        card.add(details);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(final MouseEvent evt) {
                dialogController.showPhotoDetails(photo);
            }
        });
        return card;
    }

    /**
     * Sets the controller used when the user clicks Back.
     * @param providedViewSwitchController The controller for switching views.
     */
    public void setViewSwitchController(final ViewSwitchController
            providedViewSwitchController) {
        this.viewSwitchController = providedViewSwitchController;
    }

    /**
     * Updates the dialog controller.
     * @param providedDialogController the dialog controller
     */
    public void setDialogController(final DialogController
            providedDialogController) {
        this.dialogController = providedDialogController;
    }
}
