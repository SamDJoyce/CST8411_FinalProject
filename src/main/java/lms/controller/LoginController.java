package lms.controller;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import lms.ViewModel.LoginViewModel;
import lms.model.User;

public class LoginController {

	@FXML
	private TextField emailField;
	
	@FXML
	private TextField passwordField;
	
	// TODO will need a login button
	
	// Login ViewModel
	LoginViewModel viewModel;
	
	public void setViewModel(LoginViewModel viewModel) {
		this.viewModel = viewModel;
		
		// Connect ViewModel to controls
		
		emailField.textProperty()
				  .bindBidirectional(
					  viewModel
					  .emailProperty()
				  );
		passwordField.textProperty()
					 .bindBidirectional(
							 viewModel
							 .passwordProperty()
					 );
	}
	
	@FXML
	private User handleLogin() {
		return viewModel.login();
		
		// TODO pass to rest of app
	}
}
