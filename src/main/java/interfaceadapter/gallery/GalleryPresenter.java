package interfaceadapter.gallery;

import interfaceadapter.ViewManagerModel;
import java.util.Collections;
import usecase.gallery.GalleryOutputBoundary;
import usecase.gallery.GalleryOutputData;

public class GalleryPresenter implements GalleryOutputBoundary {

  private final GalleryViewModel galleryViewModel;
  private final ViewManagerModel viewManagerModel;

  public GalleryPresenter(GalleryViewModel galleryViewModel, ViewManagerModel viewManagerModel) {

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
