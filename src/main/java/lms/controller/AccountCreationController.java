package lms.controller;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import lms.ViewModel.AccountCreationViewModel;
import lms.model.Role;

public class AccountCreationController {
	
	@FXML
	private TextField firstNameField;
	
	@FXML
	private TextField lastNameField;
	
	@FXML
	private TextField emailField;
	
	@FXML
	private TextField passwordField;
	
	@FXML
	private TextField confirmPasswordField;
	
	@FXML
	private ComboBox<Role> userRoleComboBox;
	
	AccountCreationViewModel viewModel;
	
	public void setViewModel(AccountCreationViewModel viewModel) {
		this.viewModel = viewModel;
		
		// Populate User Roles
		userRoleComboBox.getItems().setAll(Role.values());
		
		// Connect ViewModel to controls
		firstNameField.textProperty()
					  .bindBidirectional(
							  viewModel.firstNameProperty()
					  );
		lastNameField.textProperty()
					 .bindBidirectional(
							 viewModel.lastNameProperty()
					 );
		emailField.textProperty()
		 		  .bindBidirectional(
		 				  viewModel.emailProperty()
		 		  );
		passwordField.textProperty()
					 .bindBidirectional(
							 viewModel.passwordProperty()
					 );
		confirmPasswordField.textProperty()
							.bindBidirectional(
									viewModel
									.confirmPasswordProperty()
							);
		userRoleComboBox.valueProperty()
						.bindBidirectional(
								viewModel.roleProperty()
						);
	}
	
	@FXML
	private void handNew() {
		viewModel.newUser();
	}
	
}
