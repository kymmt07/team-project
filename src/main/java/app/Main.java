package app;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Main {
  public static void main(String[] args) {
    final AppBuilder appBuilder = new AppBuilder();
    final JFrame application =
        appBuilder
            .addLoginSignupView()
            .addLoggedInView()
            .initializePlots()
            .addSignupUseCase()
            .addLoginUseCase()
            .addPlantUseCase()
            .addGrowUseCase()
            .addHarvestUseCase()
            .addLeaderboardView()
            .addLeaderboardUseCase()
            .addGalleryView()
            .addGalleryUseCase()
            .addWeatherUseCase()
            .build();

    SwingUtilities.invokeLater(
        () -> {
          application.pack();
          application.setVisible(true);
        });
  }
}
