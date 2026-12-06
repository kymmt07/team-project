package app;

import dataaccess.FileGalleryRecordDataAccessObject;
import dataaccess.FileHarvestRecordDataAccessObject;
import dataaccess.FileUserDataAccessObject;
import dataaccess.FirebaseLeaderboardGateway;
import dataaccess.OpenMeteoWeatherGateway;
import dataaccess.PlotDataAccess;
import entity.FlowerPlot;
import entity.UserFactory;
import interfaceadapter.ViewManagerModel;
import interfaceadapter.gallery.GalleryController;
import interfaceadapter.gallery.GalleryPresenter;
import interfaceadapter.gallery.GalleryViewModel;
import interfaceadapter.growflower.GrowController;
import interfaceadapter.growflower.GrowPresenter;
import interfaceadapter.harvest.HarvestController;
import interfaceadapter.harvest.HarvestCountSynchronizer;
import interfaceadapter.harvest.HarvestPresenter;
import interfaceadapter.leaderboard.LeaderboardController;
import interfaceadapter.leaderboard.LeaderboardPresenter;
import interfaceadapter.leaderboard.LeaderboardViewModel;
import interfaceadapter.loggedin.LoggedInState;
import interfaceadapter.loggedin.LoggedInViewModel;
import interfaceadapter.login.LoginController;
import interfaceadapter.login.LoginPresenter;
import interfaceadapter.loginsignup.LoginSignupViewModel;
import interfaceadapter.plantflower.PlantController;
import interfaceadapter.plantflower.PlantPresenter;
import interfaceadapter.signup.SignupController;
import interfaceadapter.signup.SignupPresenter;
import interfaceadapter.weather.WeatherController;
import interfaceadapter.weather.WeatherPresenter;
import java.awt.CardLayout;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import usecase.gallery.GalleryInputBoundary;
import usecase.gallery.GalleryInteractor;
import usecase.gallery.GalleryOutputBoundary;
import usecase.growflower.GrowFlowerInputBoundary;
import usecase.growflower.GrowFlowerInteractor;
import usecase.growflower.GrowFlowerOutputBoundary;
import usecase.harvest.HarvestFlowerInputBoundary;
import usecase.harvest.HarvestFlowerInteractor;
import usecase.harvest.HarvestFlowerOutputBoundary;
import usecase.leaderboard.LeaderboardInteractor;
import usecase.login.LoginInputBoundary;
import usecase.login.LoginInteractor;
import usecase.login.LoginOutputBoundary;
import usecase.plantflower.PlantFlowerInputBoundary;
import usecase.plantflower.PlantFlowerInteractor;
import usecase.plantflower.PlantFlowerOutputBoundary;
import usecase.signup.SignupInputBoundary;
import usecase.signup.SignupInteractor;
import usecase.signup.SignupOutputBoundary;
import usecase.weather.GetWeatherInputBoundary;
import usecase.weather.GetWeatherInteractor;
import usecase.weather.GetWeatherOutputBoundary;
import view.GalleryView;
import view.LeaderboardView;
import view.LoggedInView;
import view.LoginSignupView;
import view.ViewManager;

public class AppBuilder {
  final UserFactory userFactory = new UserFactory();
  private final JPanel cardPanel = new JPanel();
  private final CardLayout cardLayout = new CardLayout();
  private final ViewManagerModel viewManagerModel = new ViewManagerModel();
  private final ViewManager viewManager = new ViewManager(cardLayout, cardPanel, viewManagerModel);

  // set which data access implementation to use, can be any
  // of the classes from the data_access package

  // DAO version using local file storage
  final FileUserDataAccessObject userDataAccessObject =
      new FileUserDataAccessObject("users.csv", userFactory);

  private LoginSignupView loginSignupView;
  private LoginSignupViewModel loginSignupViewModel;
  private LoggedInView loggedInView;
  private LoggedInViewModel loggedInViewModel;

  private final PlotDataAccess plotDataAccess = new PlotDataAccess();

  private GrowController growController;

  private static final String FIREBASE_URL = "https://csc207game-default-rtdb.firebaseio.com";

  private static final int WEATHER_REFRESH_MINUTES = 10;

  private final FileHarvestRecordDataAccessObject harvestRecordDataAccess =
      new FileHarvestRecordDataAccessObject("harvest_records.csv");

  private LeaderboardView leaderboardView;
  private LeaderboardViewModel leaderboardViewModel;

  private GalleryView galleryView;
  private GalleryViewModel galleryViewModel;

  private final FileGalleryRecordDataAccessObject galleryRecordDataAccess =
      new FileGalleryRecordDataAccessObject("gallery_records.csv");

  public AppBuilder() {
    cardPanel.setLayout(cardLayout);
  }

  public AppBuilder addLoginSignupView() {
    loginSignupViewModel = new LoginSignupViewModel();
    loginSignupView = new LoginSignupView(loginSignupViewModel);
    cardPanel.add(loginSignupView, LoginSignupViewModel.VIEW_NAME);
    return this;
  }

  public AppBuilder addLoggedInView() {
    loggedInViewModel = new LoggedInViewModel();
    loggedInView = new LoggedInView(loggedInViewModel);
    cardPanel.add(loggedInView, LoggedInViewModel.VIEW_NAME);
    return this;
  }

  public AppBuilder addSignupUseCase() {
    final SignupOutputBoundary signupOutputBoundary = new SignupPresenter(loginSignupViewModel);
    final SignupInputBoundary userSignupInteractor =
        new SignupInteractor(userDataAccessObject, signupOutputBoundary, userFactory);

    final SignupController controller = new SignupController(userSignupInteractor);
    loginSignupView.setSignupController(controller);
    return this;
  }

  public AppBuilder addLoginUseCase() {
    final LoginOutputBoundary loginOutputBoundary =
        new LoginPresenter(loginSignupViewModel, loggedInViewModel, viewManagerModel);
    final LoginInputBoundary loginInteractor =
        new LoginInteractor(userDataAccessObject, loginOutputBoundary);
    final LoginController loginController = new LoginController(loginInteractor);
    loginSignupView.setLoginController(loginController);
    return this;
  }

  public AppBuilder addPlantUseCase() {
    final PlantFlowerOutputBoundary plantOutputBoundary = new PlantPresenter(loggedInViewModel);
    final PlantFlowerInputBoundary plantInteractor =
        new PlantFlowerInteractor(plotDataAccess, plantOutputBoundary);
    final PlantController plantController = new PlantController(plantInteractor);
    loggedInView.setPlantController(plantController);
    return this;
  }

  public AppBuilder addGrowUseCase() {
    final GrowFlowerOutputBoundary growFlowerOutputBoundary = new GrowPresenter(loggedInViewModel);
    final GrowFlowerInputBoundary growInteractor =
        new GrowFlowerInteractor(plotDataAccess, growFlowerOutputBoundary);
    growController = new GrowController(growInteractor);
    loggedInView.setGrowController(growController);
    return this;
  }

  private void growFlowersInCurrentWeather() {
    final LoggedInState state = loggedInViewModel.getState();

    if (state.getUsername() != null && !state.getUsername().isEmpty()) {
      growController.growInRain(state.getWeather(), state.getPlotIds());
    }
  }

  public AppBuilder addHarvestUseCase() {
    final HarvestFlowerOutputBoundary harvestOutputBoundary =
        new HarvestPresenter(loggedInViewModel);
    final HarvestFlowerInputBoundary harvestInteractor =
        new HarvestFlowerInteractor(
            plotDataAccess,
            harvestRecordDataAccess,
            harvestOutputBoundary,
            galleryRecordDataAccess);
    final HarvestController harvestController = new HarvestController(harvestInteractor);
    loggedInView.setHarvestController(harvestController);
    loggedInViewModel.addListener(
        new HarvestCountSynchronizer(loggedInViewModel, harvestRecordDataAccess, plotDataAccess));
    return this;
  }

  public AppBuilder addLeaderboardView() {
    leaderboardViewModel = new LeaderboardViewModel();
    leaderboardView =
        new LeaderboardView(leaderboardViewModel, loggedInViewModel, viewManagerModel);
    cardPanel.add(leaderboardView, LeaderboardViewModel.VIEW_NAME);
    return this;
  }

  public AppBuilder addLeaderboardUseCase() {
    final LeaderboardPresenter leaderboardPresenter =
        new LeaderboardPresenter(leaderboardViewModel, viewManagerModel);
    final LeaderboardInteractor leaderboardInteractor =
        new LeaderboardInteractor(
            harvestRecordDataAccess,
            new FirebaseLeaderboardGateway(FIREBASE_URL),
            leaderboardPresenter);
    final LeaderboardController leaderboardController =
        new LeaderboardController(leaderboardInteractor);
    leaderboardView.setLeaderboardController(leaderboardController);
    loggedInView.setLeaderboardController(leaderboardController);
    return this;
  }

  public AppBuilder addGalleryView() {
    galleryViewModel = new GalleryViewModel();
    galleryView = new GalleryView(galleryViewModel, viewManagerModel);
    cardPanel.add(galleryView, GalleryViewModel.VIEW_NAME);
    return this;
  }

  public AppBuilder addGalleryUseCase() {
    final GalleryOutputBoundary galleryOutputBoundary =
        new GalleryPresenter(galleryViewModel, viewManagerModel);
    final GalleryInputBoundary galleryInteractor =
        new GalleryInteractor(galleryRecordDataAccess, galleryOutputBoundary);
    final GalleryController galleryController = new GalleryController(galleryInteractor);
    loggedInView.setGalleryController(galleryController);
    return this;
  }

  public AppBuilder addWeatherUseCase() {
    final WeatherPresenter weatherPresenter = new WeatherPresenter(loggedInViewModel);
    // The weather is fetched on a background thread, so the presenter runs on the Swing thread.
    final GetWeatherOutputBoundary onSwingThread =
        condition -> SwingUtilities.invokeLater(() -> {
          weatherPresenter.prepareWeather(condition);
          growFlowersInCurrentWeather();
        });
    final GetWeatherInputBoundary weatherInteractor =
        new GetWeatherInteractor(new OpenMeteoWeatherGateway(), onSwingThread);
    final WeatherController weatherController = new WeatherController(weatherInteractor);

    viewManagerModel.addListener(() -> {
      if (LoggedInViewModel.VIEW_NAME.equals(viewManagerModel.getState())) {
        growFlowersInCurrentWeather();
      }
    });

    final ScheduledExecutorService scheduler =
        Executors.newSingleThreadScheduledExecutor(
            runnable -> {
              final Thread thread = new Thread(runnable);
              thread.setDaemon(true);
              return thread;
            });
    scheduler.scheduleAtFixedRate(
        () -> {
          try {
            weatherController.execute();
          } catch (RuntimeException ex) {
            // Keep refreshing: one failed look-up must not stop the schedule.
          }
        },
        0,
        WEATHER_REFRESH_MINUTES,
        TimeUnit.MINUTES);
    return this;
  }

  public JFrame build() {
    final JFrame application = new JFrame("Login / Sign Up");
    application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

    application.add(cardPanel);

    viewManagerModel.setState(LoginSignupViewModel.VIEW_NAME);
    viewManagerModel.notifyViewChanged();

    return application;
  }

  public AppBuilder initializePlots() {
    for (int plotID = 1; plotID <= 9; plotID++) {
      final FlowerPlot plot = new FlowerPlot(plotID, FlowerPlot.EMPTY);

      plotDataAccess.savePlot(plot);
      loggedInViewModel.getState().setPlotState(plotID, plot.getState());
    }
    return this;
  }
}
