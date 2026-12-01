
package lms;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import lms.config.HibernateUtil;
import lms.controller.AccountCreationController;
import lms.repository.UserRepository;
import lms.services.UserService;
import lms.viewmodel.AccountCreationViewModel;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {

        // Initialize the database service
        UserService userService = new UserRepository(
                HibernateUtil.getSessionFactory()
        );

        // Load the account creation view
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource(
                        "/lms/view/AccountCreationView.fxml"
                )
        );

        Parent root = loader.load();

        // Connect the controller to its ViewModel
        AccountCreationController controller = loader.getController();

        controller.setViewModel(
                new AccountCreationViewModel(userService)
        );

        // Configure the application window
        Scene scene = new Scene(root);

        primaryStage.setTitle("Library Management System");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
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
