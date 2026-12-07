package view;

import interface_adapter.ViewSwitchController;
import interface_adapter.logged_in.LoggedInState;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.logged_in.LoggedInViewModelListener;
import interface_adapter.logout.LogoutController;

import interface_adapter.saved_queries.SavedQueriesController;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Component;
import java.awt.Font;

/**
 * The user view: account actions for the logged-in user, such as logging out.
 */
public class UserView extends JPanel implements LoggedInViewModelListener {

    /** The title font scale. */
    private static final float TITLE_FONT_SCALE = 1.5f;

    /** The logged in view model. */
    private final LoggedInViewModel loggedInViewModel;
    /** The username. */
    private final JLabel username = new JLabel();
    /** The log out. */
    private final JButton logOut = new JButton("Log Out");
    /** The back. */
    private final JButton back = new JButton("Back");
    /** The saved queries. */
    private final JButton savedQueries = new JButton("Saved Queries");

    /** The logout controller. */
    private LogoutController logoutController;
    /** The view switch controller. */
    private ViewSwitchController viewSwitchController;
    /** The saved queries controller. */
    private SavedQueriesController savedQueriesController;

    /**
     * Creates a user view instance.
     * @param providedLoggedInViewModel the logged in view model
     */
    public UserView(final LoggedInViewModel providedLoggedInViewModel) {
        this.loggedInViewModel = providedLoggedInViewModel;
        this.loggedInViewModel.addListener(this);

        final JLabel title = new JLabel("User");
        title.setFont(title.getFont().deriveFont(Font.BOLD,
                title.getFont().getSize() * TITLE_FONT_SCALE));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        final JPanel userInfo = new JPanel();
        userInfo.add(new JLabel("Logged in as: "));
        userInfo.add(username);

        final JPanel buttons = new JPanel();
        buttons.add(back);
        buttons.add(savedQueries);
        buttons.add(logOut);

        logOut.addActionListener(evt -> logoutController.execute());
        back.addActionListener(evt -> viewSwitchController.switchTo(
                LoggedInViewModel.VIEW_NAME));
        savedQueries.addActionListener(evt -> savedQueriesController.execute());

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.add(title);
        this.add(userInfo);
        this.add(buttons);
    }

    /**
     * Updates the logout controller.
     * @param providedLogoutController the logout controller
     */
    public void setLogoutController(final LogoutController
            providedLogoutController) {
        this.logoutController = providedLogoutController;
    }

    /**
     * Sets the controller for the saved queries use case.
     * @param providedSavedQueriesController The controller of the saved queries
     * use case.
     */
    public void setSavedQueriesController(final SavedQueriesController
            providedSavedQueriesController) {
        this.savedQueriesController = providedSavedQueriesController;
    }

    /**
     * Updates the view switch controller.
     * @param providedViewSwitchController the view switch controller
     */
    public void setViewSwitchController(final ViewSwitchController
            providedViewSwitchController) {
        this.viewSwitchController = providedViewSwitchController;
    }

    /**
     * The logged-in state was updated.
     */
    @Override
    public void stateChanged() {
        final LoggedInState state = loggedInViewModel.getState();
        username.setText(state.getUsername());
    }
}
