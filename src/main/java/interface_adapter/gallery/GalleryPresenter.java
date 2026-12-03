package interface_adapter.gallery;

import interface_adapter.ViewManagerModel;
import use_case.gallery.GalleryOutputBoundary;
import use_case.gallery.GalleryOutputData;

import java.util.Collections;

public class GalleryPresenter implements GalleryOutputBoundary {

    private final GalleryViewModel galleryViewModel;
    private final ViewManagerModel viewManagerModel;

    public GalleryPresenter(
            GalleryViewModel galleryViewModel,
            ViewManagerModel viewManagerModel) {

        this.galleryViewModel = galleryViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(GalleryOutputData galleryResult) {
        final GalleryState galleryState = galleryViewModel.getGalleryState();

        galleryState.setFlowers(galleryResult.getFlowers());
        galleryState.setErrorMessage("");

        galleryViewModel.notifyGalleryStateChanged();

        showGalleryView();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final GalleryState galleryState = galleryViewModel.getGalleryState();

        galleryState.setFlowers(Collections.emptyList());
        galleryState.setErrorMessage(errorMessage);

        galleryViewModel.notifyGalleryStateChanged();

        showGalleryView();
    }

    private void showGalleryView() {
        viewManagerModel.setState(GalleryViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}
