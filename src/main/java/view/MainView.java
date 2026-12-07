package view;

import interface_adapter.DialogController;
import interface_adapter.ViewSwitchController;
import interface_adapter.get_ephemeris.GetEphemerisController;
import interface_adapter.get_ephemeris.GetEphemerisState;
import interface_adapter.get_ephemeris.GetEphemerisViewModel;
import interface_adapter.explore.ExploreController;
import interface_adapter.logged_in.LoggedInState;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.logged_in.LoggedInViewModelListener;
import interface_adapter.upload.UploadViewModel;
import interface_adapter.saved_queries.SavedQueriesController;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.YearMonth;
import java.time.ZonedDateTime;
import java.time.format.DateTimeParseException;
import java.util.Objects;
import java.util.concurrent.ExecutionException;

/**
 * The main view of the app, shown after the user logs in.
 * The top bar holds the title and the button to the user view;
 * the content panel in the middle holds the search features.
 */
public class MainView extends JPanel implements LoggedInViewModelListener {
    /** Start time row. */
    private static final int START_TIME_ROW = 3;

    /** End time row. */
    private static final int END_TIME_ROW = 4;

    /** Input row count. */
    private static final int INPUT_ROW_COUNT = 5;

    /** Label right padding. */
    private static final int LABEL_RIGHT_PADDING = 16;

    /** Degrees field columns. */
    private static final int DEGREES_FIELD_COLUMNS = 3;

    /** Coordinate gap. */
    private static final int COORDINATE_GAP = 10;

    /** Zone max visible rows. */
    private static final int ZONE_MAX_VISIBLE_ROWS = 12;

    /** Year choice width. */
    private static final int YEAR_CHOICE_WIDTH = 76;

    /** Month choice width. */
    private static final int MONTH_CHOICE_WIDTH = 58;

    /** Day choice width. */
    private static final int DAY_CHOICE_WIDTH = 52;

    /** Hour choice width. */
    private static final int HOUR_CHOICE_WIDTH = 52;

    /** Minute choice width. */
    private static final int MINUTE_CHOICE_WIDTH = 58;

    /** Second choice width. */
    private static final int SECOND_CHOICE_WIDTH = 58;

    /** Zone choice width. */
    private static final int ZONE_CHOICE_WIDTH = 260;

    /** Choice label font size. */
    private static final float CHOICE_LABEL_FONT_SIZE = 10f;

    /** Choice gap. */
    private static final int CHOICE_GAP = 8;


    /** The title font scale. */
    private static final float TITLE_FONT_SCALE = 1.5f;
    /** The padding. */
    private static final int PADDING = 16;

    /** The logged in view model. */
    private final LoggedInViewModel loggedInViewModel;
    /** The username. */
    private final JLabel username = new JLabel();
    /** The explore button. */
    private final JButton exploreButton = new JButton("Explore");
    /** The upload button. */
    private final JButton uploadButton = new JButton("Upload");
    /** The body code search button. */
    private final JButton bodyCodeSearchButton = new JButton(
            "Body Code Search");
    /** The user button. */
    private final JButton userButton = new JButton("User");
    /** The content panel. */
    private final JPanel contentPanel = new JPanel();

    /** The view switch controller. */
    private ViewSwitchController viewSwitchController;
    /** The dialog controller. */
    private DialogController dialogController;
    /** The explore controller. */
    private ExploreController exploreController;

    /** The ephemeris view model. */
    private final GetEphemerisViewModel ephemerisViewModel;

    /** The system time zone. */
    private final ZoneId systemTimeZone = ZoneId.systemDefault();

    /** The selected object label. */
    private final JLabel selectedObjectLabel =
            new JLabel("No object selected");

    /** The longitude input. */
    private final CoordinateInput longitudeInput = new CoordinateInput(180,
            "E", "W");
    /** The latitude input. */
    private final CoordinateInput latitudeInput = new CoordinateInput(90, "N",
            "S");
    /** The start time input. */
    private final DateTimeSelector startTimeInput =
            new DateTimeSelector(ZonedDateTime.now(systemTimeZone));
    /** The end time input. */
    private final DateTimeSelector endTimeInput =
            new DateTimeSelector(ZonedDateTime.now(systemTimeZone).plusDays(1));

    /** The ephemeris results panel. */
    private final EphemerisResultsPanel ephemerisResultsPanel;
    /** The search button. */
    private final JButton searchButton = new JButton("Get Ephemeris");

    /** The ephemeris controller. */
    private GetEphemerisController ephemerisController;
    /** The previous selected object id. */
    private String previousSelectedObjectId;

    /**
     * Creates a main view instance.
     * @param providedLoggedInViewModel the logged in view model
     * @param providedEphemerisViewModel the ephemeris view model
     */
    public MainView(final LoggedInViewModel providedLoggedInViewModel,
                    final GetEphemerisViewModel providedEphemerisViewModel) {
        this.loggedInViewModel = providedLoggedInViewModel;
        ephemerisResultsPanel = new EphemerisResultsPanel(
                providedLoggedInViewModel);
        this.loggedInViewModel.addListener(this);

        // Subscribe to ephemeris result updates.
        this.ephemerisViewModel = providedEphemerisViewModel;
        this.ephemerisViewModel.addViewModelListener(() -> SwingUtilities
                .invokeLater(this::updateResults));

        final JLabel title = new JLabel("Azimuth");
        title.setFont(title.getFont().deriveFont(Font.BOLD,
                title.getFont().getSize() * TITLE_FONT_SCALE));

        final JPanel userArea = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        userArea.add(exploreButton);
        userArea.add(uploadButton);
        userArea.add(username);
        userArea.add(userButton);

        final JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING,
                PADDING, PADDING));
        topBar.add(title, BorderLayout.WEST);
        topBar.add(userArea, BorderLayout.EAST);

        // Search features (Use Cases 4 and 5) are added to this panel.
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(PADDING,
                PADDING, PADDING, PADDING));

        // Get Ephemeris input fields.
        final JPanel inputPanel = new JPanel(new GridBagLayout());
        final JPanel selectedBodyPanel = new JPanel(new BorderLayout(13, 0));
        selectedBodyPanel.add(selectedObjectLabel, BorderLayout.CENTER);
        selectedBodyPanel.add(bodyCodeSearchButton, BorderLayout.EAST);
        addInputRow(inputPanel, 0, new JLabel("Selected Body:"),
                selectedBodyPanel);
        addInputRow(inputPanel, 1, new JLabel("Latitude:"), latitudeInput);
        addInputRow(inputPanel, 2, new JLabel("Longitude:"), longitudeInput);
        addInputRow(inputPanel, START_TIME_ROW, new JLabel("Start Time:"),
                startTimeInput);
        addInputRow(inputPanel, END_TIME_ROW, new JLabel("End Time:"),
                endTimeInput);
        final GridBagConstraints rightSideSpace = new GridBagConstraints();
        rightSideSpace.gridx = 2;
        rightSideSpace.gridy = 0;
        rightSideSpace.gridheight = INPUT_ROW_COUNT;
        rightSideSpace.weightx = 1;
        rightSideSpace.fill = GridBagConstraints.HORIZONTAL;
        inputPanel.add(Box.createHorizontalGlue(), rightSideSpace);

        final JPanel ephemerisInputPanel = new JPanel(new BorderLayout(5, 5));

        ephemerisInputPanel.add(inputPanel, BorderLayout.CENTER);
        ephemerisInputPanel.add(searchButton, BorderLayout.SOUTH);

        final JPanel ephemerisPanel = new JPanel(new BorderLayout(10, 10));

        ephemerisPanel.add(ephemerisInputPanel, BorderLayout.NORTH);
        ephemerisPanel.add(ephemerisResultsPanel, BorderLayout.CENTER);

        ephemerisPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(ephemerisPanel);

        // Explore goes through its use case, so the latest photos are loaded
        // every time.
        exploreButton.addActionListener(evt -> exploreController.execute());
        uploadButton.addActionListener(evt -> viewSwitchController.switchTo(
                UploadViewModel.VIEW_NAME));
        userButton.addActionListener(evt -> viewSwitchController.switchTo(
                LoggedInViewModel.USER_VIEW_NAME));
        bodyCodeSearchButton.addActionListener(evt -> dialogController
                .activateDialog());

        // Get Ephemeris search action.
        searchButton.addActionListener(evt -> executeSearch());

        this.setLayout(new BorderLayout());
        this.add(topBar, BorderLayout.NORTH);
        this.add(contentPanel, BorderLayout.CENTER);

        updateSelectedObject();
    }

    private static void addInputRow(final JPanel inputPanel, final int row,
            final Component label, final Component input) {
        final GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.anchor = GridBagConstraints.LINE_START;
        labelConstraints.insets = new Insets(2, 0, 2, LABEL_RIGHT_PADDING);
        inputPanel.add(label, labelConstraints);

        final GridBagConstraints inputConstraints = new GridBagConstraints();
        inputConstraints.gridx = 1;
        inputConstraints.gridy = row;
        inputConstraints.anchor = GridBagConstraints.LINE_START;
        inputConstraints.insets = new Insets(2, 0, 2, 0);
        inputPanel.add(input, inputConstraints);
    }

    /**
    * Connects the saved queries controller to the results table.
     * @param controller The controller used to save observations.
     */
    public void setSavedQueriesController(final SavedQueriesController
            controller) {
                ephemerisResultsPanel.setSavedQueriesController(controller);
    }

    /**
     * Updates the get ephemeris controller.
     * @param controller the controller
     */
    public void setGetEphemerisController(final GetEphemerisController
            controller) {
        this.ephemerisController = controller;
    }

    /**
     * Sets the controller used when the user clicks Explore.
     * @param providedExploreController The controller for the Explore Use Case.
     */
    public void setExploreController(final ExploreController
            providedExploreController) {
        this.exploreController = providedExploreController;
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
     * Updates the dialog controller.
     * @param providedDialogController the dialog controller
     */
    public void setDialogController(final DialogController
            providedDialogController) {
        this.dialogController = providedDialogController;
    }

    /**
     * The logged-in state was updated.
     */
    @Override
    public void stateChanged() {
        final LoggedInState state = loggedInViewModel.getState();
        username.setText(state.getUsername());

        // Also refresh the selected celestial object.
        if (SwingUtilities.isEventDispatchThread()) {
            updateSelectedObject();
        } else {
            SwingUtilities.invokeLater(this::updateSelectedObject);
        }
    }

    /**
     * Updates the selected celestial object.
     */
    private void updateSelectedObject() {
        final String objectId =
                loggedInViewModel.getState().getSelectedObjectId();

        final String objectName =
                loggedInViewModel.getState().getSelectedObjectName();

        ephemerisResultsPanel.clearIfSearchChanged();

        // Clear previous results only when a different object is selected.
        if (!Objects.equals(previousSelectedObjectId, objectId)) {
            ephemerisResultsPanel.clear();
            previousSelectedObjectId = objectId;
        }

        if (objectId == null || objectId.isBlank()) {
            selectedObjectLabel.setText("No object selected");
        } else {
            selectedObjectLabel.setText(objectName + " (" + objectId + ")");
        }
    }

    /**
     * Executes the Get Ephemeris use case.
     */
    private void executeSearch() {
        try {
            final String objectId =
                    loggedInViewModel.getState().getSelectedObjectId();

            if (objectId == null || objectId.isBlank()) {
                dialogController.showErrorMessage("Ephemeris",
                        "Please select a celestial object first.");
                return;
            }

            final double longitude = longitudeInput.getDecimalDegrees();
            final double latitude = latitudeInput.getDecimalDegrees();
            final ZonedDateTime startTime = startTimeInput.getDateTime();
            final ZonedDateTime endTime = endTimeInput.getDateTime();

            ephemerisResultsPanel.beginSearch(objectId);
            searchButton.setEnabled(false);
            ephemerisResultsPanel.setStatus("Retrieving ephemeris data...");

            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() {
                    ephemerisController.execute(
                            objectId, longitude, latitude, startTime, endTime);
                    return null;
                }

                @Override
                protected void done() {
                    searchButton.setEnabled(true);

                    try {
                        get();
                        ephemerisResultsPanel.finishSearch();
                    } catch (InterruptedException ex) {
                        ephemerisResultsPanel.clear();
                        Thread.currentThread().interrupt();
                        ephemerisResultsPanel.setStatus("Search interrupted.");
                    } catch (ExecutionException ex) {
                        ephemerisResultsPanel.clear();
                        ephemerisResultsPanel.setStatus(
                                "Error retrieving ephemeris data: "
                                        + ex.getCause().getMessage());
                    }
                }
            }.execute();
        } catch (NumberFormatException | DateTimeParseException ex) {
            dialogController.showErrorMessage(
                "Ephemeris",
                        "Enter valid coordinates and times (yyyy-MM-dd "
                                + "HH:mm, UTC).");
        }
    }

    /**
     * Updates the displayed ephemeris results.
     */
    private void updateResults() {
        final GetEphemerisState state = ephemerisViewModel.getState();

        if (state.getEphemerisError() != null) {
            ephemerisResultsPanel.clear();
            ephemerisResultsPanel.setStatus(state.getEphemerisError());
            return;
        }

        ephemerisResultsPanel.setObservations(state.getEphemerisData());
    }

    private static final class CoordinateInput extends JPanel {
        /** The maximum degrees. */
        private final int maximumDegrees;
        /** The degrees. */
        private final ClampedNumberField degrees;
        /** The minutes. */
        private final ClampedNumberField minutes = new ClampedNumberField(0, 0,
                59, 2);
        /** The seconds. */
        private final ClampedNumberField seconds = new ClampedNumberField(0, 0,
                59, 2);
        /** The hemisphere. */
        private final JComboBox<String> hemisphere;

        private CoordinateInput(final int providedMaximumDegrees,
                final String positiveHemisphere,
                                final String negativeHemisphere) {
            this.maximumDegrees = providedMaximumDegrees;
            this.degrees = new ClampedNumberField(0, 0, providedMaximumDegrees,
                    DEGREES_FIELD_COLUMNS);
            this.hemisphere = new JComboBox<>(new String[]{positiveHemisphere,
                    negativeHemisphere});

            setLayout(new FlowLayout(FlowLayout.LEFT, COORDINATE_GAP, 0));
            add(degrees);
            add(new JLabel("deg"));
            add(minutes);
            add(new JLabel("min"));
            add(seconds);
            add(new JLabel("sec"));
            add(hemisphere);

            degrees.addActionListener(event -> clampSubdegreesAtLimit());
            degrees.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusLost(final java.awt.event.FocusEvent event) {
                    clampSubdegreesAtLimit();
                }
            });
        }

        private double getDecimalDegrees() {
            final int degreeValue = degrees.getValue();
            clampSubdegreesAtLimit();
            final int minuteValue = minutes.getValue();
            final int secondValue = seconds.getValue();

            final double magnitude = degreeValue + minuteValue / 60.0
                    + secondValue / 3600.0;
            return hemisphere.getSelectedIndex() == 0 ? magnitude : -magnitude;
        }

        private void clampSubdegreesAtLimit() {
            if (degrees.getValue() == maximumDegrees) {
                minutes.setValue(0);
                seconds.setValue(0);
            }
        }
    }

    private static final class DateTimeSelector extends JPanel {
        /** The first year. */
        private static final int FIRST_YEAR = 1900;
        /** The last year. */
        private static final int LAST_YEAR = 2100;

        /** The year. */
        private final ClampedNumberField year =
                new ClampedNumberField(ZonedDateTime.now(ZoneId.systemDefault())
                        .getYear(), FIRST_YEAR, LAST_YEAR, 4);
        /** The month. */
        private final ClampedNumberField month = new ClampedNumberField(1, 1,
                12, 2);
        /** The day. */
        private final ClampedNumberField day = new ClampedNumberField(1, 1, 31,
                2);
        /** The hour. */
        private final ClampedNumberField hour = new ClampedNumberField(0, 0,
                23, 2);
        /** The minute. */
        private final ClampedNumberField minute = new ClampedNumberField(0, 0,
                59, 2);
        /** The second. */
        private final ClampedNumberField second = new ClampedNumberField(0, 0,
                59, 2);
        /** The zone. */
        private final JComboBox<ZoneId> zone = new JComboBox<>();

        private DateTimeSelector(final ZonedDateTime initialValue) {
            setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
            year.setValue(initialValue.getYear());
            month.setValue(initialValue.getMonthValue());
            day.setValue(initialValue.getDayOfMonth());
            hour.setValue(initialValue.getHour());
            minute.setValue(initialValue.getMinute());
            second.setValue(initialValue.getSecond());

            zone.addItem(initialValue.getZone());
            ZoneId.getAvailableZoneIds().stream()
                    .filter(id -> !initialValue.getZone().getId().equals(id))
                    .sorted()
                    .map(ZoneId::of)
                    .forEach(zone::addItem);
            zone.setSelectedItem(initialValue.getZone());
            zone.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(
                        final JList<?> list, final Object value,
                                final int index,
                        final boolean isSelected, final boolean cellHasFocus) {
                    final JLabel label = (JLabel) super
                            .getListCellRendererComponent(
                            list, value, index, isSelected, cellHasFocus);
                    if (value instanceof ZoneId zoneId) {
                        label.setText(formatZoneWithOffset(zoneId));
                    }
                    return label;
                }
            });
            zone.setMaximumRowCount(ZONE_MAX_VISIBLE_ROWS);

            year.addActionListener(event -> updateDayRange());
            month.addActionListener(event -> updateDayRange());
            year.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusLost(final java.awt.event.FocusEvent event) {
                    updateDayRange();
                }
            });
            month.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusLost(final java.awt.event.FocusEvent event) {
                    updateDayRange();
                }
            });
            updateDayRange();

            addChoice("Year", year, YEAR_CHOICE_WIDTH);
            addChoice("Month", month, MONTH_CHOICE_WIDTH);
            addChoice("Day", day, DAY_CHOICE_WIDTH);
            addChoice("Hour", hour, HOUR_CHOICE_WIDTH);
            addChoice("Minute", minute, MINUTE_CHOICE_WIDTH);
            addChoice("Second", second, SECOND_CHOICE_WIDTH);
            addChoice("Zone", zone, ZONE_CHOICE_WIDTH);
        }

        private void updateDayRange() {
            final int selectedYear = year.getValue();
            final int selectedMonth = month.getValue();
            final int lastDay = YearMonth.of(selectedYear,
                    selectedMonth).lengthOfMonth();
            day.setRange(1, lastDay);
        }

        private void addChoice(final String label, final JComponent selector,
                final int width) {
            final JPanel choice = new JPanel(new BorderLayout(0, 2));
            final JLabel title = new JLabel(label);
            title.setFont(title.getFont().deriveFont(CHOICE_LABEL_FONT_SIZE));
            choice.add(title, BorderLayout.NORTH);
            if (selector instanceof ClampedNumberField) {
                JPanel numberField = new JPanel(new FlowLayout(FlowLayout.LEFT,
                        0, 0));
                numberField.add(selector);
                choice.add(numberField, BorderLayout.CENTER);
            } else {
                selector.setPreferredSize(new Dimension(width,
                        selector.getPreferredSize().height));
                choice.add(selector, BorderLayout.CENTER);
            }
            if (getComponentCount() > 0) {
                add(Box.createRigidArea(new Dimension(CHOICE_GAP, 0)));
            }
            add(choice);
        }

        private ZonedDateTime getDateTime() {
            updateDayRange();
            final LocalDate date = LocalDate.of(
                    year.getValue(), month.getValue(), day.getValue());
            final LocalDateTime dateTime = date.atTime(
                    hour.getValue(), minute.getValue(), second.getValue());
            return dateTime.atZone((ZoneId) zone.getSelectedItem());
        }
    }

    private static final class ClampedNumberField extends JTextField {
        /** The minimum. */
        private int minimum;
        /** The maximum. */
        private int maximum;

        private ClampedNumberField(final int initialValue,
                final int providedMinimum, final int providedMaximum,
                final int columns) {
            super(columns);
            this.minimum = providedMinimum;
            this.maximum = providedMaximum;
            setHorizontalAlignment(JTextField.RIGHT);
            setText(Integer.toString(initialValue));
            ((AbstractDocument) getDocument()).setDocumentFilter(
                    new DigitsOnlyFilter());
            addActionListener(event -> clampValue());
            addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusGained(final java.awt.event.FocusEvent event) {
                    final java.awt.event.FocusEvent.Cause cause = event
                            .getCause();
                    if (cause == java.awt.event.FocusEvent.Cause
                            .TRAVERSAL_FORWARD
                            || cause == java.awt.event.FocusEvent.Cause
                                    .TRAVERSAL_BACKWARD) {
                        selectAll();
                    }
                }

                @Override
                public void focusLost(final java.awt.event.FocusEvent event) {
                    clampValue();
                }
            });
        }

        private int getValue() {
            return clampValue();
        }
        private void setValue(final int value) {
            setText(Integer.toString(Math.max(minimum, Math.min(maximum,
                    value))));
        }

        private void setRange(final int inputProvidedMinimum,
                final int inputProvidedMaximum) {
            this.minimum = inputProvidedMinimum;
            this.maximum = inputProvidedMaximum;
            clampValue();
        }

        private int clampValue() {
            final String entered = getText().trim();
            final int value;
            if (entered.isEmpty()) {
                value = minimum;
            } else {
                try {
                    value = (int) Math.max(minimum, Math.min(maximum,
                            Long.parseLong(entered)));
                } catch (NumberFormatException exception) {
                    return setClampedText(maximum);
                }
            }
            return setClampedText(value);
        }

        private int setClampedText(final int value) {
            setText(Integer.toString(value));
            return value;
        }
    }

    private static final class DigitsOnlyFilter extends DocumentFilter {
        @Override
        public void insertString(final FilterBypass bypass, final int offset,
                final String text, final AttributeSet attributes)
                throws BadLocationException {
            if (text == null || text.matches("\\d*")) {
                super.insertString(bypass, offset, text, attributes);
            }
        }

        @Override
        public void replace(final FilterBypass bypass, final int offset,
                final int length, final String text,
                final AttributeSet attributes)
                throws BadLocationException {
            if (text == null || text.matches("\\d*")) {
                super.replace(bypass, offset, length, text, attributes);
            }
        }
    }

    private static String formatZoneWithOffset(final ZoneId zoneId) {
            final String offsetId = zoneId.getRules().getOffset(Instant.now())
                    .getId();
            final String utcOffset = "Z".equals(offsetId)
                    ? "UTC+00:00"
                    : "UTC" + offsetId;
            return zoneId.getId() + " (" + utcOffset + ")";
        }
}
