package use_case.saved_queries;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import entity.EphemerisData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;

class SavedQueriesInteractorTest {

    private InMemorySavedQueriesDataAccessObject userRepository;
    private EphemerisData sirius;
    private EphemerisData jupiter;

    @BeforeEach
    void setUp() {
        userRepository = new InMemorySavedQueriesDataAccessObject();
        sirius = new EphemerisData("Sirius", 1796158800,
                -79.38f, 43.65f, 145f, 25f);
        jupiter = new EphemerisData("Jupiter", 1796158800,
                -79.38f, 43.65f, 180f, 40f);
    }

    @Test
    void emptyListTest() {
        runListTest(false, -1);
    }

    @Test
    void nonEmptyListTest() {
        userRepository.results.add(sirius);
        userRepository.results.add(jupiter);
        runListTest(false, -1);
    }

    @Test
    void validIndexTest() {
        userRepository.results.add(sirius);
        userRepository.results.add(jupiter);
        final boolean[] selectionCalled = {false};

        SavedQueriesOutputBoundary presenter = new FailOnUnexpectedPresenter() {
            @Override
            public void presentSelection(SavedQueriesOutputData data) {
                assertObservations(data);
                assertEquals(1, data.getSelectedIndex());
                assertEquals("Jupiter", data.getResults().get(1).getName());
                selectionCalled[0] = true;
            }
        };

        new SavedQueriesInteractor(userRepository, presenter).select(1);
        assertTrue(selectionCalled[0], "presentSelection was not called.");
    }

    @Test
    void invalidIndexTest() {
        userRepository.results.add(sirius);
        runListTest(true, 99);
        runListTest(true, -2);
    }

    @Test
    void readFailureTest() {
        userRepository.readFailure = true;
        runFailureTest(false);
    }

    @Test
    void selectionReadFailureTest() {
        userRepository.readFailure = true;
        runFailureTest(true);
    }

    @Test
    void noLoggedInUserTest() {
        userRepository.username = null;
        runFailureTest(false);
    }

    @Test
    void saveObservationTest() {
        final boolean[] listCalled = {false};

        SavedQueriesOutputBoundary presenter = new FailOnUnexpectedPresenter() {
            @Override
            public void presentList(SavedQueriesOutputData data) {
                assertEquals(1, data.getResults().size());
                assertObservations(data);
                assertEquals(-1, data.getSelectedIndex());
                listCalled[0] = true;
            }
        };

        SavedQueriesInteractor interactor =
                new SavedQueriesInteractor(userRepository, presenter);

        interactor.save("Sirius", 1796158800,
                -79.38f, 43.65f, 145f, 25f);

        assertTrue(listCalled[0], "presentList was not called.");
        assertEquals(1, userRepository.results.size());

        EphemerisData saved = userRepository.results.get(0);

        assertEquals(sirius.getName(), saved.getName());
        assertEquals(sirius.getTime(), saved.getTime());
        assertEquals(sirius.getObservationLocation(),
                saved.getObservationLocation());
        assertEquals(sirius.getObservedObjectLocation(),
                saved.getObservedObjectLocation());
    }

    @Test
    void saveFailureTest() {
        userRepository.writeFailure = true;
        runSaveFailureTest();
    }

    @Test
    void saveWithoutLoginTest() {
        userRepository.username = null;
        runSaveFailureTest();
    }

    @Test
    void removeObservationTest() {
        userRepository.results.add(sirius);
        userRepository.results.add(jupiter);
        final boolean[] listCalled = {false};
        SavedQueriesOutputBoundary presenter = new FailOnUnexpectedPresenter() {
            @Override
            public void presentList(final SavedQueriesOutputData data) {
                assertEquals(1, data.getResults().size());
                assertEquals("Jupiter", data.getResults().get(0).getName());
                assertObservations(data);
                assertEquals(-1, data.getSelectedIndex());
                listCalled[0] = true;
            }
        };

        new SavedQueriesInteractor(userRepository, presenter).remove(0);
        assertTrue(listCalled[0]);
        assertEquals(List.of(jupiter), userRepository.results);
    }

    @Test
    void removeLastObservationTest() {
        userRepository.results.add(sirius);
        final boolean[] listCalled = {false};
        SavedQueriesOutputBoundary presenter = new FailOnUnexpectedPresenter() {
            @Override
            public void presentList(final SavedQueriesOutputData data) {
                assertTrue(data.getResults().isEmpty());
                assertEquals(-1, data.getSelectedIndex());
                listCalled[0] = true;
            }
        };

        new SavedQueriesInteractor(userRepository, presenter).remove(0);
        assertTrue(listCalled[0]);
        assertTrue(userRepository.results.isEmpty());
    }

    @Test
    void removeInvalidIndexTest() {
        userRepository.results.add(sirius);
        runRemoveFailureTest(-1, "Select a saved observation to remove.");
        runRemoveFailureTest(1, "Select a saved observation to remove.");
    }

    @Test
    void removeFailureTest() {
        userRepository.results.add(sirius);
        userRepository.writeFailure = true;
        runRemoveFailureTest(0, "Could not remove observation.");
    }

    @Test
    void removeWithoutLoginTest() {
        userRepository.results.add(sirius);
        userRepository.username = null;
        runRemoveFailureTest(0, "Could not remove observation.");
    }

    /**
     * Checks that a failed removal preserves the original observations.
     * @param index The index to remove.
     * @param expectedMessage The expected error message.
     */
    private void runRemoveFailureTest(final int index,
                                      final String expectedMessage) {
        final List<EphemerisData> before =
                new ArrayList<>(userRepository.results);
        final boolean[] errorCalled = {false};
        SavedQueriesOutputBoundary presenter = new FailOnUnexpectedPresenter() {
            @Override
            public void presentError(final String message) {
                assertEquals(expectedMessage, message);
                errorCalled[0] = true;
            }
        };

        new SavedQueriesInteractor(userRepository, presenter).remove(index);
        assertTrue(errorCalled[0]);
        assertEquals(before, userRepository.results);
    }

    /**
     * Checks that a failed saving operation presents an error.
     */
    private void runSaveFailureTest() {
        final boolean[] errorCalled = {false};

        SavedQueriesOutputBoundary presenter = new FailOnUnexpectedPresenter() {
            @Override
            public void presentError(String message) {
                assertEquals("Could not save observation.", message);
                errorCalled[0] = true;
            }
        };

        SavedQueriesInteractor interactor =
                new SavedQueriesInteractor(userRepository, presenter);

        interactor.save("Sirius", 1796158800,
                -79.38f, 43.65f, 145f, 25f);

        assertTrue(errorCalled[0], "presentError was not called.");
        assertTrue(userRepository.results.isEmpty());
    }

    /**
     * Checks that the list is presented without a selection.
     */
    private void runListTest(boolean selecting, int index) {
        final boolean[] listCalled = {false};

        SavedQueriesOutputBoundary presenter = new FailOnUnexpectedPresenter() {
            @Override
            public void presentList(SavedQueriesOutputData data) {
                assertObservations(data);
                assertEquals(-1, data.getSelectedIndex());
                listCalled[0] = true;
            }
        };

        SavedQueriesInteractor interactor =
                new SavedQueriesInteractor(userRepository, presenter);

        if (selecting) {
            interactor.select(index);
        }
        else {
            interactor.execute();
        }

        assertTrue(listCalled[0], "presentList was not called.");
    }

    /**
     * Checks that the interactor passes all six values without passing entities.
     * @param data The output data sent to the presenter.
     */
    private void assertObservations(SavedQueriesOutputData data) {
        assertEquals(userRepository.results.size(), data.getResults().size());

        for (int i = 0; i < userRepository.results.size(); i++) {
            EphemerisData expected = userRepository.results.get(i);
            SavedQueriesOutputData.ObservationData actual =
                    data.getResults().get(i);

            assertEquals(expected.getName(), actual.getName());
            assertEquals(expected.getTime(), actual.getTime());
            assertEquals(expected.getObservationLocation().get(0).floatValue(),
                    actual.getLongitude());
            assertEquals(expected.getObservationLocation().get(1).floatValue(),
                    actual.getLatitude());
            assertEquals(expected.getObservedObjectLocation().get(0).floatValue(),
                    actual.getAzimuth());
            assertEquals(expected.getObservedObjectLocation().get(1).floatValue(),
                    actual.getAltitude());
        }
    }

    /**
     * Checks that the interactor presents an error if retrieval fails.
     */
    private void runFailureTest(boolean selecting) {
        final boolean[] errorCalled = {false};

        SavedQueriesOutputBoundary presenter = new FailOnUnexpectedPresenter() {
            @Override
            public void presentError(String message) {
                assertEquals("Could not load saved queries.", message);
                errorCalled[0] = true;
            }
        };

        SavedQueriesInteractor interactor =
                new SavedQueriesInteractor(userRepository, presenter);

        if (selecting) {
            interactor.select(0);
        }
        else {
            interactor.execute();
        }

        assertTrue(errorCalled[0], "presentError was not called.");
    }

    /**
     * Provides saved observations in memory without reading CSV files.
     */
    private static class InMemorySavedQueriesDataAccessObject
            implements SavedQueriesDataAccessInterface {

        private String username = "demo";
        private final List<EphemerisData> results = new ArrayList<>();
        private boolean readFailure;
        private boolean writeFailure;

        @Override
        public String getCurrentUsername() {
            return username;
        }

        @Override
        public List<EphemerisData> getSavedQueries(String username) {
            assertEquals(this.username, username);

            if (username == null) {
                throw new IllegalStateException("No logged-in account.");
            }

            if (readFailure) {
                throw new UncheckedIOException(new IOException("Read failed."));
            }

            return results;
        }

        @Override
        public void saveQueryForCurrentUser(EphemerisData result) {
            if (username == null) {
                throw new IllegalStateException("No logged-in account.");
            }

            if (writeFailure) {
                throw new UncheckedIOException(new IOException("Write failed."));
            }

            results.add(result);
        }

        @Override
        public void removeQueryForCurrentUser(final int index) {
            if (username == null) {
                throw new IllegalStateException("No logged-in account.");
            }
            if (writeFailure) {
                throw new UncheckedIOException(new IOException("Write failed."));
            }
            results.remove(index);
        }
    }

    /**
     * A presenter that fails on any unexpected call.
     */
    private static class FailOnUnexpectedPresenter
            implements SavedQueriesOutputBoundary {

        @Override
        public void presentList(SavedQueriesOutputData data) {
            fail("presentList is unexpected.");
        }

        @Override
        public void presentSelection(SavedQueriesOutputData data) {
            fail("presentSelection is unexpected.");
        }

        @Override
        public void presentError(String message) {
            fail("Unexpected error: " + message);
        }
    }
}
