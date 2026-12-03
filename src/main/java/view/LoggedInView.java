package view;

import interface_adapter.logged_in.LoggedInState;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.logged_in.LoggedInViewModelListener;

import interface_adapter.grow_flower.GrowController;
import interface_adapter.harvest.HarvestController;
import interface_adapter.leaderboard.LeaderboardController;
import interface_adapter.plant_flower.PlantController;
import interface_adapter.gallery.GalleryController;

import javax.swing.*;
import java.awt.*;


public class LoggedInView extends JPanel implements LoggedInViewModelListener {

    private final FlowerImageManager imageManager = FlowerImageManager.getInstance();

    private final ImageIcon redFlower = imageManager.getSmallFlower(0);

    private final ImageIcon blueFlower = imageManager.getSmallFlower(1);

    private final ImageIcon yellowFlower = imageManager.getSmallFlower(2);

    private final ImageIcon purpleFlower = imageManager.getSmallFlower(3);

    private final ImageIcon emptyPlot = imageManager.getEmptyPlot();

    private final ImageIcon bigRedFlower = imageManager.getBigFlower(0);

    private final ImageIcon bigBlueFlower = imageManager.getBigFlower(1);

    private final ImageIcon bigYellowFlower = imageManager.getBigFlower(2);

    private final ImageIcon bigPurpleFlower = imageManager.getBigFlower(3);

    private static final int GRID_SIZE = 3;
    private static final int SQUARE_SIZE = 80;

    private final LoggedInViewModel loggedInViewModel;
    private final JButton[][] squares = new JButton[GRID_SIZE][GRID_SIZE];
    private final JButton galleryButton = new JButton("Gallery");
    private final JButton leaderboardButton = new JButton("Leaderboard");
    private final JLabel harvestCountLabel = new JLabel("Harvested: 0", SwingConstants.CENTER);

    private GrowController growController;
    private PlantController plantController;
    private HarvestController harvestController;
    private LeaderboardController leaderboardController;
    private GalleryController galleryController;

    public LoggedInView(LoggedInViewModel loggedInViewModel) {
        this.loggedInViewModel = loggedInViewModel;
        this.loggedInViewModel.addListener(this);

        final JPanel grid = new JPanel(new GridLayout(GRID_SIZE, GRID_SIZE));
        for (int row = 0; row < GRID_SIZE; row++){
            for (int col = 0; col < GRID_SIZE; col++) {
                final int r = row;
                final int c = col;
                final JButton square = new JButton();
                square.setIcon(emptyPlot);
                square.setPressedIcon(emptyPlot);
                square.setPreferredSize(new Dimension(SQUARE_SIZE, SQUARE_SIZE));
                square.addActionListener(evt -> squareClicked(r,c));
                squares[row][col] = square;
                grid.add(square);
            }
        }

        final JPanel galleryInfo = new JPanel(new GridLayout(3, 1));
        galleryButton.addActionListener(evt -> galleryButtonClicked());
        galleryInfo.add(galleryButton);
        leaderboardButton.addActionListener(evt -> leaderboardButtonClicked());
        galleryInfo.add(leaderboardButton);
        galleryInfo.add(harvestCountLabel);

        setLayout(new BorderLayout());
        add(grid, BorderLayout.CENTER);
        add(galleryInfo, BorderLayout.EAST);
    }

    public void setGrowController(GrowController growController) {
        this.growController = growController;
    }

    public void setPlantController(PlantController plantController) {this.plantController = plantController;}

    public void setHarvestController(HarvestController harvestController) {
        this.harvestController = harvestController;
    }

    public void setLeaderboardController(LeaderboardController leaderboardController) {
        this.leaderboardController = leaderboardController;
    }

    public void setGalleryController(GalleryController galleryController) {
        this.galleryController = galleryController;
    }

    // Just for convenience and that plotID can be only int, setting the plotID from 1-9.
    private int getPlotID(int row, int col) {
        return row * GRID_SIZE + (col + 1);
    }

    /**
     * Called when a square is clicked.
     * @param row the row of the clicked square
     * @param col the column of the clicked square
     */
    private void squareClicked(int row, int col) {
        final int plotID = getPlotID(row, col);
        final LoggedInState state = loggedInViewModel.getState();
        final String plotState = state.getPlotState(plotID);

        // Plant Actions
        if ("EMPTY".equals(plotState)) {
            final JPopupMenu menu = new JPopupMenu();
            final JMenuItem redFlowerOption = new JMenuItem("plant red flowers");
            final JMenuItem blueFlowerOption = new JMenuItem("plant blue flowers");
            final JMenuItem yellowFlowerOption = new JMenuItem("plant yellow flowers");
            final JMenuItem purpleFlowerOption = new JMenuItem("plant purple flowers");

            redFlowerOption.addActionListener(evt -> plantController.execute(plotID, 0));
            blueFlowerOption.addActionListener(evt -> plantController.execute(plotID, 1));
            yellowFlowerOption.addActionListener(evt -> plantController.execute(plotID, 2));
            purpleFlowerOption.addActionListener(evt -> plantController.execute(plotID, 3));

            menu.add(redFlowerOption);
            menu.add(blueFlowerOption);
            menu.add(yellowFlowerOption);
            menu.add(purpleFlowerOption);

            final JButton clickedSquare = squares[row][col];
            final int x = (clickedSquare.getWidth() - menu.getPreferredSize().width) / 2;
            final int y = (clickedSquare.getHeight() - menu.getPreferredSize().height) / 2;

            menu.show(clickedSquare, x, y);
        }

        // Grow Actions
        if ("SMALL".equals(plotState)) {
            final JPopupMenu menu = new JPopupMenu();
            final JMenuItem growItem = new JMenuItem("Grow");

            growItem.addActionListener(evt -> growController.execute(plotID));

            menu.add(growItem);

            final JButton clickedSquare = squares[row][col];
            final int x = (clickedSquare.getWidth() - menu.getPreferredSize().width) / 2;
            final int y = (clickedSquare.getHeight() - menu.getPreferredSize().height) / 2;

            menu.show(clickedSquare, x, y);
        }

        // Harvest Actions
        if ("BIG".equals(plotState)) {
            final JPopupMenu menu = new JPopupMenu();
            final JMenuItem harvestItem = new JMenuItem("Harvest flower at plot " + plotID);

            harvestItem.addActionListener(evt -> harvestController.execute(
                    plotID, loggedInViewModel.getState().getUsername()));

            menu.add(harvestItem);

            final JButton clickedSquare = squares[row][col];
            final int x = (clickedSquare.getWidth() - menu.getPreferredSize().width) / 2;
            final int y = (clickedSquare.getHeight() - menu.getPreferredSize().height) / 2;

            menu.show(clickedSquare, x, y);
        }
    }

    private void galleryButtonClicked(){
        galleryController.execute(loggedInViewModel.getState().getUsername());
    }

    private void leaderboardButtonClicked() {
        leaderboardController.viewLeaderboard(loggedInViewModel.getState().getUsername());
    }

    @Override
    public void stateChanged() {
        final LoggedInState state = loggedInViewModel.getState();

        final Window window = SwingUtilities.getWindowAncestor(this);
        if (window instanceof JFrame) {
            ((JFrame) window).setTitle("Logged in as: " + state.getUsername());
        }

        for (int row = 0; row < GRID_SIZE; row++) {
            for (int col = 0; col < GRID_SIZE; col++) {
                final int plotID = getPlotID(row, col);
                final String plotState = state.getPlotState(plotID);

                updatePlotDisplay(row, col, plotID, state);
            }
        }
        harvestCountLabel.setText("Harvested: " + state.getHarvestCount());
        if (state.getPlotError() != null) {
            final String errorMessage = state.getPlotError();
            state.setPlotError(null);

            JOptionPane.showMessageDialog(this, errorMessage);
        }
    }

    private void updatePlotDisplay(
            int row,
            int col,
            int plotID,
            LoggedInState state) {

        final String plotState =
                state.getPlotState(plotID);

        if ("EMPTY".equals(plotState)) {
            squares[row][col].setText("");
            squares[row][col].setIcon(emptyPlot);
        }

        else if ("SMALL".equals(plotState)) {

            final int variant =
                    state.getFlowerVariant(plotID);

            squares[row][col].setText("");

            switch (variant) {
                case 0:
                    squares[row][col].setIcon(redFlower);
                    break;
                case 1:
                    squares[row][col].setIcon(blueFlower);
                    break;
                case 2:
                    squares[row][col].setIcon(yellowFlower);
                    break;
                case 3:
                    squares[row][col].setIcon(purpleFlower);
                    break;
                default:
                    squares[row][col].setIcon(redFlower);
            }
        }

        else if ("BIG".equals(plotState)) {

            final int variant = state.getFlowerVariant(plotID);

            squares[row][col].setText("");

            switch (variant) {
                case 0:
                    squares[row][col].setIcon(bigRedFlower);
                    break;
                case 1:
                    squares[row][col].setIcon(bigBlueFlower);
                    break;
                case 2:
                    squares[row][col].setIcon(bigYellowFlower);
                    break;
                case 3:
                    squares[row][col].setIcon(bigPurpleFlower);
                    break;
                default:
                    squares[row][col].setIcon(bigRedFlower);
            }
        }

        squares[row][col].setPressedIcon(squares[row][col].getIcon());
    }
}
