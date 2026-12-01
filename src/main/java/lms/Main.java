
package lms;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import lms.config.HibernateUtil;
import lms.controller.LoginController;
import lms.repository.UserRepository;
import lms.services.UserService;
import lms.viewmodel.LoginViewModel;

public class Main extends Application {


	@Override
	public void start(Stage primaryStage) throws Exception {

	    UserService userService =
	            new UserRepository(HibernateUtil.getSessionFactory());
	
	    FXMLLoader loader = new FXMLLoader(
	            getClass().getResource("/lms/view/LoginView.fxml")
	    );
	
	    Parent root = loader.load();
	
	    LoginController controller = loader.getController();
	
	    controller.setViewModel(new LoginViewModel(userService));
	
	    primaryStage.setTitle("Library Management System");
	    primaryStage.setScene(new Scene(root));
	    primaryStage.show();
	}

    @Override
    public void stop() {
        // Close Hibernate when the application exits
        HibernateUtil.shutdown();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
