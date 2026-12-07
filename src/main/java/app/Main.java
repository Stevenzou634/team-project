package app;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import java.awt.Dimension;
import java.awt.Font;
import java.util.Locale;

public final class Main {
    /** Prevents instantiation of this utility class. */
    private Main() {
    }

    /** The font size. */
    private static final int FONT_SIZE = 18;
    /** The default window size. */
    private static final Dimension DEFAULT_WINDOW_SIZE = new Dimension(900,
            650);
    /** The min window size. */
    private static final Dimension MIN_WINDOW_SIZE = new Dimension(800, 450);

    /**
     * Main.
     * @param args the args
     */
    public static void main(final String[] args) {
        // Use English for built-in Swing text (e.g. dialog titles and "OK"
        // buttons),
        // so the app looks the same regardless of the computer's language.
        Locale.setDefault(Locale.ENGLISH);
        JComponent.setDefaultLocale(Locale.ENGLISH);

        setDefaultFont(new FontUIResource("SansSerif", Font.PLAIN, FONT_SIZE));

        final JFrame application = new AppBuilder()
                .addLoginView()
                .addSignupView()
                .addMainView()
                .addUserView()
                .addUploadView()
                .addExploreView()
                .addSavedQueriesView()
                .addMajorBodySearchView()
                .addSmallBodySearchView()
                .addSearchDialog()
                .addDialog()
                .addSearchUseCase()
                .addSignupUseCase()
                .addLoginUseCase()
                .addLogoutUseCase()
                .addUploadUseCase()
                .addExploreUseCase()
                .addSavedQueriesUseCase()
                .addGetEphemerisUseCase()
                .addNavigation()
                .build();

        application.setSize(DEFAULT_WINDOW_SIZE);
        application.setMinimumSize(MIN_WINDOW_SIZE);
        application.setLocationRelativeTo(null);
        application.setVisible(true);
    }

    /**
     * Sets the default font for all Swing components, so text is readable on
     * large screens.
     * Must be called before any component is created.
     * @param font the font
     */
    private static void setDefaultFont(final FontUIResource font) {
        final String[] keys = {
            "Label.font", "Button.font", "TextField.font", "PasswordField.font",
            "TextArea.font", "ComboBox.font", "List.font", "Table.font",
            "OptionPane.messageFont", "OptionPane.buttonFont",
        };
        for (String key : keys) {
            UIManager.put(key, font);
        }
    }
}
