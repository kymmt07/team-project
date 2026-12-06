package interfaceadapter.signup;

import interfaceadapter.loginsignup.LoginSignupState;
import interfaceadapter.loginsignup.LoginSignupViewModel;
import usecase.signup.SignupOutputBoundary;
import usecase.signup.SignupOutputData;

public class SignupPresenter implements SignupOutputBoundary {

  private final LoginSignupViewModel loginSignupViewModel;

  public SignupPresenter(LoginSignupViewModel loginSignupViewModel) {
    this.loginSignupViewModel = loginSignupViewModel;
  }

  @Override
  public void prepareSuccessView(SignupOutputData response) {
    // On success, switch to the login view.
    final LoginSignupState state = loginSignupViewModel.getState();
    state.setUsername("");
    state.setPassword("");
    loginSignupViewModel.notifyStateChanged();
  }

  @Override
  public void prepareFailView(String error) {
    final LoginSignupState state = loginSignupViewModel.getState();
    state.setSignupError(error);
    loginSignupViewModel.notifyStateChanged();
  }
}
