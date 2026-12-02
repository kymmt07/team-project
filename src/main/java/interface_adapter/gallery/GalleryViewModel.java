package interface_adapter.gallery;

import java.util.ArrayList;
import java.util.List;

public class GalleryViewModel {

    public static final String VIEW_NAME = "gallery";
    public static final String TITLE_LABEL = "My Flower Gallery";
    public static final String DESCRIPTION_LABEL = "Your most recent harvests (up to 12 flowers).";
    public static final String BACK_BUTTON_LABEL = "Back to Farm";

    private final List<GalleryViewModelListener> listeners = new ArrayList<>();

    private GalleryState galleryState = new GalleryState();

    public GalleryState getGalleryState() {
        return galleryState;
    }

    public void setGalleryState(GalleryState galleryState) {
        this.galleryState = galleryState;
    }

    public void addListener(GalleryViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyGalleryStateChanged() {
        for (GalleryViewModelListener listener : listeners) {
            listener.galleryStateChanged();
        }
    }
}
