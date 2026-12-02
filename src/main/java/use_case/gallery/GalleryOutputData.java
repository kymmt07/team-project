package use_case.gallery;

import java.util.List;

public class GalleryOutputData {

    private final List<Integer> flowers;

    public GalleryOutputData(List<Integer> flowers) {
        this.flowers = List.copyOf(flowers);
    }

    public List<Integer> getFlowers() {
        return flowers;
    }
}
