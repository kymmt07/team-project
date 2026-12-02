package view;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;

public final class FlowerImageManager {

    private static final int SQUARE_SIZE = 80;

    private static final FlowerImageManager INSTANCE = new FlowerImageManager();

    private final ImageIcon emptyPlot = loadScaledIcon("/display_images/empty_plot.png");

    private final ImageIcon[] smallFlowers = {
            loadScaledIcon("/display_images/small_red_flower.png"),
            loadScaledIcon("/display_images/small_blue_flower.png"),
            loadScaledIcon("/display_images/small_yellow_flower.png"),
            loadScaledIcon("/display_images/small_purple_flower.png")
    };

    private final ImageIcon[] bigFlowers = {
            loadScaledIcon("/display_images/big_red_flower.png"),
            loadScaledIcon("/display_images/big_blue_flower.png"),
            loadScaledIcon("/display_images/big_yellow_flower.png"),
            loadScaledIcon("/display_images/big_purple_flower.png")
    };

    private FlowerImageManager() {
    }

    public static FlowerImageManager getInstance() {
        return INSTANCE;
    }

    public ImageIcon getEmptyPlot() {
        return emptyPlot;
    }

    public ImageIcon getSmallFlower(int variant) {
        return smallFlowers[variant];
    }

    public ImageIcon getBigFlower(int variant) {
        return bigFlowers[variant];
    }

    // used loadScaledIcon helper method bc setting the variable to a new ImageIcon resulted in image being too small
    private ImageIcon loadScaledIcon(String path) {
        return new ImageIcon(Objects.requireNonNull(getClass().getResource(path))) {
            @Override
            public int getIconWidth() {
                return SQUARE_SIZE;
            }

            @Override
            public int getIconHeight() {
                return SQUARE_SIZE;
            }

            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                int size = Math.min(c.getWidth(), c.getHeight()) - 8;

                if (size <= 0) {
                    return;
                }

                int drawX = (c.getWidth() - size) / 2;
                int drawY = (c.getHeight() - size) / 2;

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

                g2.drawImage(getImage(), drawX, drawY, size, size, c);
                g2.dispose();
            }
        };
    }
}
