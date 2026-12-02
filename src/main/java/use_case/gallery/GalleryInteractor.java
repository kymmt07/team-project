package use_case.gallery;

import entity.GalleryRecord;

import java.util.Collections;
import java.util.List;

public class GalleryInteractor implements GalleryInputBoundary{

    private final GalleryRecordDataAccessInterface galleryDataAccess;
    private final GalleryOutputBoundary galleryPresenter;

    public GalleryInteractor(
            GalleryRecordDataAccessInterface galleryDataAccess,
            GalleryOutputBoundary galleryPresenter) {

        this.galleryDataAccess = galleryDataAccess;
        this.galleryPresenter = galleryPresenter;
    }

    @Override
    public void execute(GalleryInputData inputData) {

        final String username = inputData.getUsername();

        if (username == null || username.isEmpty()) {
            galleryPresenter.prepareFailView("You must be logged in to view the gallery.");
            return;
        }

        final GalleryRecord record;

        try {
            record = galleryDataAccess.get(username);
        } catch (RuntimeException ex) {
            galleryPresenter.prepareFailView("Could not retrieve gallery records.");
            return;
        }

        final List<Integer> flowers;

        if (record == null) {
            flowers = Collections.emptyList();
        } else {
            flowers = record.getFlowers();
        }

        galleryPresenter.prepareSuccessView(new GalleryOutputData(flowers));
    }
}
