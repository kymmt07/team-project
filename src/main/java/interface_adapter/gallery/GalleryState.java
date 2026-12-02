package interface_adapter.gallery;

import java.util.ArrayList;
import java.util.List;

public class GalleryState {

    private List<Integer> flowers = new ArrayList<>();
    private String errorMessage = "";

    public List<Integer> getFlowers() {
        return new ArrayList<>(flowers);
    }

    public void setFlowers(List<Integer> flowers) {
        this.flowers = new ArrayList<>(flowers);
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
