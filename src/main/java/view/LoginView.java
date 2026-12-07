package view;

import interface_adapter.ViewSwitchController;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;

import interface_adapter.login.LoginViewModelListener;
import interface_adapter.signup.SignupViewModel;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * The View for when the user is logging into the program.
 */
public class LoginView extends JPanel implements LoginViewModelListener {

    /** The login view model. */
    private final LoginViewModel loginViewModel;

    /** The username input field. */
    private final JTextField usernameInputField = new JTextField(15);
    /** The login error field. */
    private final JLabel loginErrorField = new JLabel();

    /** The password input field. */
    private final JPasswordField passwordInputField = new JPasswordField(15);

    /** The log in. */
    private final JButton logIn;
    /** The sign up. */
    private final JButton signUp;
    /** The login controller. */
    private LoginController loginController = null;
    /** The view switch controller. */
    private ViewSwitchController viewSwitchController;

    /**
     * Creates a login view instance.
     * @param providedLoginViewModel the login view model
     */
    public LoginView(final LoginViewModel providedLoginViewModel) {

        this.loginViewModel = providedLoginViewModel;
        this.loginViewModel.addListener(this);

        final JLabel title = new JLabel("Login Screen");
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        final LabelTextPanel usernameInfo = new LabelTextPanel(
                new JLabel("Username"), usernameInputField);
        final LabelTextPanel passwordInfo = new LabelTextPanel(
                new JLabel("Password"), passwordInputField);

        final JPanel buttons = new JPanel();
        logIn = new JButton("log in");
        buttons.add(logIn);
        signUp = new JButton("sign up");
        buttons.add(signUp);

        logIn.addActionListener(
                new ActionListener() {
                    public void actionPerformed(final ActionEvent evt) {
                        if (evt.getSource().equals(logIn)) {
                            final LoginState currentState =
                                    providedLoginViewModel.getState();

                            loginController.execute(
                                    currentState.getUsername(),
                                    currentState.getPassword()
                            );
                        }
                    }
                }
        );

        signUp.addActionListener(evt -> viewSwitchController.switchTo(
                SignupViewModel.VIEW_NAME));

        usernameInputField.getDocument().addDocumentListener(
                new DocumentListener() {

            private void documentListenerHelper() {
                final LoginState currentState = providedLoginViewModel.getState(
                        );
                currentState.setUsername(usernameInputField.getText());
                providedLoginViewModel.setState(currentState);
            }

            @Override
            public void insertUpdate(final DocumentEvent e) {
                documentListenerHelper();
            }

            @Override
            public void removeUpdate(final DocumentEvent e) {
                documentListenerHelper();
            }

            @Override
            public void changedUpdate(final DocumentEvent e) {
                documentListenerHelper();
            }
        });

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        passwordInputField.getDocument().addDocumentListener(
                new DocumentListener() {

            private void documentListenerHelper() {
                final LoginState currentState = providedLoginViewModel.getState(
                        );
                currentState.setPassword(new String(passwordInputField
                        .getPassword()));
                providedLoginViewModel.setState(currentState);
            }

            @Override
            public void insertUpdate(final DocumentEvent e) {
                documentListenerHelper();
            }

            @Override
            public void removeUpdate(final DocumentEvent e) {
                documentListenerHelper();
            }

            @Override
            public void changedUpdate(final DocumentEvent e) {
                documentListenerHelper();
            }
        });

        this.add(title);
        this.add(usernameInfo);
        this.add(loginErrorField);
        this.add(passwordInfo);
        this.add(buttons);
    }

    /**
     * State changed.
     */
    @Override
    public void stateChanged() {
        setFields(loginViewModel.getState());
        loginErrorField.setText(loginViewModel.getState().getLoginError());
    }

    private void setFields(final LoginState state) {
        usernameInputField.setText(state.getUsername());
        // Keep the password field in sync with the state; otherwise the field
        // can still
        // show an old password (e.g. after logging out) while the state holds
        // "".
        passwordInputField.setText(state.getPassword());
    }

    /**
     * Updates the login controller.
     * @param providedLoginController the login controller
     */
    public void setLoginController(final LoginController
            providedLoginController) {
        this.loginController = providedLoginController;
    }

    /**
     * Updates the view switch controller.
     * @param providedViewSwitchController the view switch controller
     */
    public void setViewSwitchController(final ViewSwitchController
            providedViewSwitchController) {
        this.viewSwitchController = providedViewSwitchController;
    }
}
