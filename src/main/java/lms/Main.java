
package lms;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import lms.config.AdminSeed;
import lms.config.HibernateUtil;
import lms.repository.UserRepository;

public class Main extends Application {



	@Override
	public void start(Stage primaryStage) throws Exception {
	
	    UserRepository userRepository =
	            new UserRepository(HibernateUtil.getSessionFactory());
	
	    // Seed the administrator account.
	    AdminSeed adminSeed = new AdminSeed(userRepository);
	    adminSeed.seedAdmin();
	
	    // Launch the main search page.
	    FXMLLoader loader = new FXMLLoader(
	            getClass().getResource("/lms/view/MainView.fxml")
	    );
	
	    Parent root = loader.load();
	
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
