package entity;

import java.util.ArrayList;
import java.util.List;

/**
 * Stores a player's 12 most recently harvested flowers.
 */
public class GalleryRecord {

    public static final int MAX_CAPACITY = 12;

    private final String username;
    private final List<Integer> flowers = new ArrayList<>();

    public GalleryRecord(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }

    public List<Integer> getFlowers() {
        return new ArrayList<>(flowers);
    }

    public void addFlower(int flowerVariant) {
        if (flowerVariant < 0 || flowerVariant > 3) {
            throw new IllegalArgumentException("Invalid flower variant.");
        }

        flowers.add(flowerVariant);

        if (flowers.size() > MAX_CAPACITY) {
            flowers.remove(0);
        }
    }
}
