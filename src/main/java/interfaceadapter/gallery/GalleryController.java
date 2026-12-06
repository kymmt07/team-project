package interfaceadapter.gallery;

import usecase.gallery.GalleryInputBoundary;
import usecase.gallery.GalleryInputData;

public class GalleryController {

  private final GalleryInputBoundary galleryUseCase;

  public GalleryController(GalleryInputBoundary galleryUseCase) {
    this.galleryUseCase = galleryUseCase;
  }

  public void execute(String username) {
    final GalleryInputData galleryRequest = new GalleryInputData(username);

    galleryUseCase.execute(galleryRequest);
  }
}
