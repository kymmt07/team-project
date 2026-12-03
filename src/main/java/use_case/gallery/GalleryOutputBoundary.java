package use_case.gallery;

public interface GalleryOutputBoundary {

    void prepareSuccessView(GalleryOutputData outputData);

    void prepareFailView(String errorMessage);
}
