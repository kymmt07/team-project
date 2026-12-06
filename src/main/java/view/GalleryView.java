package view;

import entity.GalleryRecord;
import interfaceadapter.ViewManagerModel;
import interfaceadapter.gallery.GalleryState;
import interfaceadapter.gallery.GalleryViewModel;
import interfaceadapter.gallery.GalleryViewModelListener;
import interfaceadapter.loggedin.LoggedInViewModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class GalleryView extends JPanel implements GalleryViewModelListener {

  private static final int ROWS = 3;
  private static final int COLS = 4;
  private static final int SQUARE_SIZE = 80;

  private final GalleryViewModel galleryViewModel;
  private final ViewManagerModel viewManagerModel;

  private final FlowerImageManager imageManager = FlowerImageManager.getInstance();

  private final JLabel[] squares = new JLabel[GalleryRecord.MAX_CAPACITY];

  private final JLabel errorLabel = new JLabel("", SwingConstants.CENTER);

  public GalleryView(GalleryViewModel galleryViewModel, ViewManagerModel viewManagerModel) {
    this.galleryViewModel = galleryViewModel;
    this.viewManagerModel = viewManagerModel;

    // Title and description
    final JLabel title = new JLabel(GalleryViewModel.TITLE_LABEL, SwingConstants.CENTER);
    title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));

    final JLabel description =
        new JLabel(GalleryViewModel.DESCRIPTION_LABEL, SwingUtilities.CENTER);

    final JPanel header = new JPanel(new GridLayout(2, 1));
    header.add(title);
    header.add(description);

    // Gallery grid
    final JPanel grid = new JPanel(new GridLayout(ROWS, COLS));

    for (int i = 0; i < squares.length; i++) {
      final JLabel square = new JLabel(imageManager.getEmptyPlot(), SwingConstants.CENTER);

      square.setPreferredSize(new Dimension(SQUARE_SIZE, SQUARE_SIZE));

      squares[i] = square;
      grid.add(square);
    }

    // Back button
    final JButton backButton = new JButton(GalleryViewModel.BACK_BUTTON_LABEL);

    backButton.addActionListener(
        evt -> {
          viewManagerModel.setState(LoggedInViewModel.VIEW_NAME);
          viewManagerModel.notifyViewChanged();
        });

    final JPanel footer = new JPanel(new BorderLayout());
    footer.add(errorLabel, BorderLayout.CENTER);
    footer.add(backButton, BorderLayout.SOUTH);

    // Overall layout
    setLayout((new BorderLayout()));
    add(header, BorderLayout.NORTH);
    add(grid, BorderLayout.CENTER);
    add(footer, BorderLayout.SOUTH);

    this.galleryViewModel.addListener(this);
    galleryStateChanged();
  }

  @Override
  public void galleryStateChanged() {
    final GalleryState galleryState = galleryViewModel.getGalleryState();

    final List<Integer> flowers = galleryState.getFlowers();

    for (int i = 0; i < squares.length; i++) {
      if (i < flowers.size()) {
        squares[i].setIcon(imageManager.getBigFlower(flowers.get(i)));
      } else {
        squares[i].setIcon(imageManager.getEmptyPlot());
      }
    }

    errorLabel.setText(galleryState.getErrorMessage());

    revalidate();
    repaint();
  }
}
