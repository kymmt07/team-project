package interface_adapter.gallery;

import use_case.gallery.GalleryInputBoundary;
import use_case.gallery.GalleryInputData;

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
