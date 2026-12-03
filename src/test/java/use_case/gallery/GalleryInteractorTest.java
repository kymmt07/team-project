package use_case.gallery;

import entity.GalleryRecord;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class GalleryInteractorTest {
    private static class FakeGalleryRecords
            implements GalleryRecordDataAccessInterface {

        private final Map<String, GalleryRecord> map =
                new HashMap<>();

        private boolean fail = false;

        @Override
        public GalleryRecord get(String username) {
            if (fail) {
                throw new RuntimeException("Could not read records.");
            }
            return map.get(username);
        }

        @Override
        public void save(GalleryRecord record) {
            map.put(record.getUsername(), record);
        }
    }

    private static class FakePresenter
            implements GalleryOutputBoundary {

        private GalleryOutputData success;
        private String error;

        @Override
        public void prepareSuccessView(GalleryOutputData galleryResult) {
            success = galleryResult;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }

    private final FakeGalleryRecords records =
            new FakeGalleryRecords();

    private final FakePresenter presenter =
            new FakePresenter();

    private final GalleryInteractor interactor =
            new GalleryInteractor(records, presenter);

    @Test
    void playerCanViewSavedFlowers() {
        final GalleryRecord record = new GalleryRecord("player1");

        record.addFlower(1);
        record.addFlower(2);
        record.addFlower(2);

        records.save(record);

        interactor.execute(new GalleryInputData("player1"));

        assertNotNull(presenter.success);
        assertEquals(List.of(1, 2, 2), presenter.success.getFlowers());
        assertNull(presenter.error);
    }

    @Test
    void newPlayerSeesEmptyGallery() {
        interactor.execute(new GalleryInputData("player1"));

        assertNotNull(presenter.success);
        assertTrue(presenter.success.getFlowers().isEmpty());
        assertNull(presenter.error);
    }

    @Test
    void differentPlayersHaveSeparateGalleries() {
        final GalleryRecord first = new GalleryRecord("player1");
        first.addFlower(1);
        first.addFlower(2);
        records.save(first);

        final GalleryRecord second = new GalleryRecord("player2");
        second.addFlower(3);
        records.save(second);

        interactor.execute(new GalleryInputData("player2"));

        assertNotNull(presenter.success);
        assertEquals(List.of(3), presenter.success.getFlowers());
        assertNull(presenter.error);
    }

    @Test
    void galleryOnlyDisplaysMostRecentTwelveFlowers() {
        final GalleryRecord record = new GalleryRecord("player1");

        record.addFlower(0);

        for (int i = 0; i < 11; i++) {
            record.addFlower(1);
        }

        record.addFlower(2);
        records.save(record);

        interactor.execute(new GalleryInputData("player1"));

        assertNotNull(presenter.success);

        assertEquals(
                List.of(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2),
                presenter.success.getFlowers());

        assertNull(presenter.error);
    }

    @Test
    void emptyUsernameFails() {
        interactor.execute(new GalleryInputData(""));

        assertNull(presenter.success);
        assertEquals(
                "You must be logged in to view the gallery.",
                presenter.error);
    }

    @Test
    void nullUsernameFails() {
        interactor.execute(new GalleryInputData(null));

        assertNull(presenter.success);
        assertEquals(
                "You must be logged in to view the gallery.",
                presenter.error);
    }

    @Test
    void dataAccessFailureCallsFailView() {
        records.fail = true;

        interactor.execute(new GalleryInputData("player1"));

        assertNull(presenter.success);
        assertEquals(
                "Could not retrieve gallery records.",
                presenter.error);
    }
}
