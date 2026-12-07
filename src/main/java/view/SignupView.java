package view;

import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupState;
import interface_adapter.signup.SignupViewModel;
import interface_adapter.DialogController;

import interface_adapter.signup.SignupViewModelListener;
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
 * The View for the Signup Use Case.
 */
public class SignupView extends JPanel implements ActionListener,
        SignupViewModelListener {

    /** The signup view model. */
    private final SignupViewModel signupViewModel;
    /** The username input field. */
    private final JTextField usernameInputField = new JTextField(15);
    /** The password input field. */
    private final JPasswordField passwordInputField = new JPasswordField(15);
    /** The repeat password input field. */
    private final JPasswordField repeatPasswordInputField = new JPasswordField(
            15);
    /** The signup controller. */
    private SignupController signupController = null;
    /** The dialog controller. */
    private DialogController dialogController;

    /** The sign up. */
    private final JButton signUp;
    /** The clear. */
    private final JButton clear;
    /** The to login. */
    private final JButton toLogin;

    /**
     * Creates a signup view instance.
     * @param providedSignupViewModel the signup view model
     */
    public SignupView(final SignupViewModel providedSignupViewModel) {
        this.signupViewModel = providedSignupViewModel;
        providedSignupViewModel.addListener(this);

        final JLabel title = new JLabel(SignupViewModel.TITLE_LABEL);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        final LabelTextPanel usernameInfo = new LabelTextPanel(
                new JLabel(SignupViewModel.USERNAME_LABEL), usernameInputField);
        final LabelTextPanel passwordInfo = new LabelTextPanel(
                new JLabel(SignupViewModel.PASSWORD_LABEL), passwordInputField);
        final LabelTextPanel repeatPasswordInfo = new LabelTextPanel(
                new JLabel(SignupViewModel.REPEAT_PASSWORD_LABEL),
                        repeatPasswordInputField);

        final JPanel buttons = new JPanel();
        toLogin = new JButton(SignupViewModel.TO_LOGIN_BUTTON_LABEL);
        buttons.add(toLogin);
        signUp = new JButton(SignupViewModel.SIGNUP_BUTTON_LABEL);
        buttons.add(signUp);
        clear = new JButton(SignupViewModel.CLEAR_BUTTON_LABEL);
        buttons.add(clear);

        signUp.addActionListener(
                // This creates an anonymous subclass of ActionListener and
                // instantiates it.
                new ActionListener() {
                    public void actionPerformed(final ActionEvent evt) {
                        if (evt.getSource().equals(signUp)) {
                            final SignupState currentState =
                                    providedSignupViewModel.getState();

                            signupController.execute(
                                    currentState.getUsername(),
                                    currentState.getPassword(),
                                    currentState.getRepeatPassword()
                            );
                        }
                    }
                }
        );

        toLogin.addActionListener(
                new ActionListener() {
                    public void actionPerformed(final ActionEvent evt) {
                        signupController.switchToLoginView();
                    }
                }
        );

        clear.addActionListener(this);

        addUsernameListener();
        addPasswordListener();
        addRepeatPasswordListener();

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        this.add(title);
        this.add(usernameInfo);
        this.add(passwordInfo);
        this.add(repeatPasswordInfo);
        this.add(buttons);
    }

    private void addUsernameListener() {
        usernameInputField.getDocument().addDocumentListener(
                new DocumentListener() {

            private void documentListenerHelper() {
                final SignupState currentState = signupViewModel.getState();
                currentState.setUsername(usernameInputField.getText());
                signupViewModel.setState(currentState);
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
    }

    private void addPasswordListener() {
        passwordInputField.getDocument().addDocumentListener(
                new DocumentListener() {

            private void documentListenerHelper() {
                final SignupState currentState = signupViewModel.getState();
                currentState.setPassword(new String(passwordInputField
                        .getPassword()));
                signupViewModel.setState(currentState);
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
    }

    private void addRepeatPasswordListener() {
        repeatPasswordInputField.getDocument().addDocumentListener(
                new DocumentListener() {

            private void documentListenerHelper() {
                final SignupState currentState = signupViewModel.getState();
                currentState.setRepeatPassword(new String(
                        repeatPasswordInputField.getPassword()));
                signupViewModel.setState(currentState);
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
    }

    /**
     * Clear button: clears the form. The document listeners update the state.
     * @param evt the button click
     */
    @Override
    public void actionPerformed(final ActionEvent evt) {
        usernameInputField.setText("");
        passwordInputField.setText("");
        repeatPasswordInputField.setText("");
    }

    /**
     * State changed.
     */
    @Override
    public void stateChanged() {
        if (signupViewModel.getState().getUsernameError() != null) {
            dialogController.showErrorMessage("Sign up",
                    signupViewModel.getState().getUsernameError());
        }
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
     * Updates the signup controller.
     * @param controller the controller
     */
    public void setSignupController(final SignupController controller) {
        this.signupController = controller;
    }
}
