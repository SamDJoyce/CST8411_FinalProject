
package lms.controller;

import java.io.IOException;
import java.util.Map;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import lms.checkout.CheckoutBasket;
import lms.config.AppSession;
import lms.config.HibernateUtil;
import lms.dao.BorrowableDAO;
import lms.dao.RecordDAO;
import lms.handler.BookHandler;
import lms.handler.BookImportHandler;
import lms.handler.CheckoutHandler;
import lms.importer.CsvBookReader;
import lms.repository.BorrowableRepository;
import lms.repository.RecordRepository;
import lms.search.AuthorSearchStrategy;
import lms.search.CategorySearchStrategy;
import lms.search.IsbnSearchStrategy;
import lms.search.KeywordSearchStrategy;
import lms.search.SearchEngine;
import lms.search.SearchStrategy;
import lms.search.TitleSearchStrategy;
import lms.services.BookImportService;
import lms.services.BookReaderService;
import lms.services.BookService;
import lms.services.CheckoutService;
import lms.services.SearchService;
import lms.viewmodel.BookManagementViewModel;
import lms.viewmodel.CheckoutViewModel;
import lms.viewmodel.MyBooksViewModel;
import lms.viewmodel.SearchViewModel;

public class MainController {

    @FXML
    private Button loginLogoutButton;

    @FXML
    private Label statusLabel;

    @FXML
    private Button bookInventoryButton;

    @FXML
    private Button myBooksButton;
    
    @FXML
    private Button basketButton;

    @FXML
    private Label basketCountLabel;

    // Shared basket for the current application session.
    private CheckoutBasket checkoutBasket;
    
    // Controller for the included catalogue search view.
    @FXML
    private SearchController searchViewController;

    @FXML
    public void initialize() {

        BorrowableDAO borrowableRepo =
                new BorrowableDAO(
                        HibernateUtil.getSessionFactory()
                );

        checkoutBasket = CheckoutBasket.create(borrowableRepo);
    	
        initializeSearch(borrowableRepo);

        updateNavigation();
    }

    /**
     * Construct and inject the search dependencies.
     */
    private void initializeSearch(BorrowableDAO borrowableRepo) {

        // Create the search engine.
        SearchService searchService = new SearchEngine();

        // Create the search ViewModel.
        SearchViewModel searchViewModel =
                new SearchViewModel(searchService);

        // Create the available search strategies.
        Map<String, SearchStrategy> searchStrategies =
                Map.of(
                        "Keyword",
                        new KeywordSearchStrategy(borrowableRepo),

                        "Title",
                        new TitleSearchStrategy(borrowableRepo),

                        "Author",
                        new AuthorSearchStrategy(borrowableRepo),

                        "ISBN",
                        new IsbnSearchStrategy(borrowableRepo),

                        "Category",
                        new CategorySearchStrategy(borrowableRepo)
                );

        // Inject the dependencies into SearchController.
        searchViewController.setViewModel(searchViewModel);

        searchViewController.setSearchStrategies(
                searchStrategies
        );

        searchViewController.setCheckoutBasket(checkoutBasket);
        searchViewController.setBasketChanged(this::updateBasketCount);
    }

    private void updateNavigation() {

        boolean loggedIn = AppSession.isLoggedIn();

        // Update the login/logout button.
        loginLogoutButton.setText(
                loggedIn ? "Logout" : "Login"
        );

        // Only employees and administrators can manage inventory.
        boolean canModify = loggedIn
                && AppSession.getCurrentUser().canModify();

        bookInventoryButton.setDisable(!canModify);

        // Basket is available to logged-in users.
        basketButton.setDisable(!loggedIn);
        myBooksButton.setDisable(!loggedIn);

        updateBasketCount();
    }

    @FXML
    private void handleLoginLogout() {

    	if (AppSession.isLoggedIn()) {

    	    // End the current user session.
    	    AppSession.logout();

    	    // Clear the previous user's basket.
    	    checkoutBasket.emptyBasket();

    	    updateNavigation();

    	    statusLabel.setText("You have been logged out.");

    	} else {
    	    openLoginView();
    	}
    }

    private void openLoginView() {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/lms/view/LoginView.fxml")
            );

            Parent root = loader.load();

            LoginController controller = loader.getController();

            controller.setViewModel(
                    new lms.viewmodel.LoginViewModel(
                            new lms.dao.UserDAO(
                                    HibernateUtil.getSessionFactory()
                            )
                    )
            );

            Stage stage = (Stage) loginLogoutButton
                    .getScene()
                    .getWindow();

            stage.setScene(new Scene(root));
            stage.setTitle("Login");

        } catch (IOException e) {

            statusLabel.setText("Unable to open the login screen.");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBookInventory() {

        // Verify permissions before opening the inventory.
        if (!AppSession.isLoggedIn()
        ||  !AppSession.getCurrentUser().canModify()) {

            statusLabel.setText(
                    "You do not have permission to manage inventory."
            );

            return;
        }

        try {

            // Load the inventory view.
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/lms/view/BookManagementView.fxml"
                    )
            );

            Parent root = loader.load();

            // Retrieve the controller.
            BookManagementController controller =
                    loader.getController();

            // Create the required database repositories.
            BorrowableRepository borrowableRepo =
                    new BorrowableDAO(
                            HibernateUtil.getSessionFactory()
                    );

            RecordRepository recordRepo =
                    new RecordDAO(
                            HibernateUtil.getSessionFactory()
                    );

            // Create the BookHandler.
            BookService bookHandler = new BookHandler(
                    HibernateUtil.getSessionFactory(),
                    borrowableRepo,
                    recordRepo
            );
            
            // Create the CSV reader.
            BookReaderService importService = new CsvBookReader();

            // Create the book import handler.
            BookImportService bookImportHandler =
                    new BookImportHandler(
                            HibernateUtil.getSessionFactory(),
                            borrowableRepo,
                            recordRepo,
                            importService
                    );

            // Create and inject the ViewModel.
            BookManagementViewModel viewModel =
                    new BookManagementViewModel(
                            bookHandler,
                            bookImportHandler
                    );

            controller.setViewModel(viewModel);

            // Open the inventory in a separate window.
            Stage stage = new Stage();

            stage.setTitle("Book Inventory");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {

            statusLabel.setText(
                    "Unable to open the book inventory."
            );

            e.printStackTrace();

        } catch (RuntimeException e) {

            statusLabel.setText(
                    "Unable to initialize the book inventory."
            );

            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleBasket() {

        if (!AppSession.isLoggedIn()) {

            statusLabel.setText(
                    "Please log in to view your basket."
            );

            return;
        }

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/lms/view/CheckoutView.fxml"
                    )
            );

            Parent root = loader.load();

            CheckoutController controller =
                    loader.getController();

            // Create the checkout backend dependencies.
            BorrowableDAO borrowableRepo =
                    new BorrowableDAO(
                            HibernateUtil.getSessionFactory()
                    );

            RecordDAO recordRepo =
                    new RecordDAO(
                            HibernateUtil.getSessionFactory()
                    );

            CheckoutService checkoutService =
                    new CheckoutHandler(
                            HibernateUtil.getSessionFactory(),
                            borrowableRepo,
                            recordRepo
                    );

            // Create and inject the ViewModel.
            CheckoutViewModel viewModel =
                    new CheckoutViewModel(
                            checkoutBasket,
                            checkoutService
                    );

            controller.setViewModel(viewModel);

            // Preserve the catalogue scene for the Back button.
            Stage stage = (Stage) basketButton
                    .getScene()
                    .getWindow();

            controller.setReturnScene(stage.getScene());

            // Keep the navigation count synchronized.
            controller.setBasketChanged(this::updateBasketCount);

            stage.setScene(new Scene(root));
            stage.setTitle("Checkout Basket");

        } catch (IOException e) {

            statusLabel.setText(
                    "Unable to open the checkout screen."
            );

            e.printStackTrace();

        } catch (RuntimeException e) {

            statusLabel.setText(
                    "Unable to initialize checkout."
            );

            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleMyBooks() {

        if (!AppSession.isLoggedIn()) {

            statusLabel.setText(
                    "Please log in to view your borrowed books."
            );

            return;
        }

        try {

            // Load the My Books view.
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/lms/view/MyBooksView.fxml"
                    )
            );

            Parent root = loader.load();

            // Retrieve the controller.
            MyBooksController controller =
                    loader.getController();

            // Create the required repositories.
            BorrowableDAO borrowableRepo =
                    new BorrowableDAO(
                            HibernateUtil.getSessionFactory()
                    );

            RecordDAO recordRepo =
                    new RecordDAO(
                            HibernateUtil.getSessionFactory()
                    );

            // Create the checkout service.
            CheckoutService checkoutService =
                    new CheckoutHandler(
                            HibernateUtil.getSessionFactory(),
                            borrowableRepo,
                            recordRepo
                    );

            // Create and inject the ViewModel.
            MyBooksViewModel viewModel =
                    new MyBooksViewModel(
                            recordRepo,
                            checkoutService
                    );

            controller.setViewModel(viewModel);

            // Preserve the catalogue scene.
            Stage stage = (Stage) myBooksButton
                    .getScene()
                    .getWindow();

            controller.setReturnScene(stage.getScene());

            // Display My Books.
            stage.setScene(new Scene(root));
            stage.setTitle("My Books");

        } catch (IOException e) {

            statusLabel.setText(
                    "Unable to open My Books."
            );

            e.printStackTrace();

        } catch (RuntimeException e) {

            statusLabel.setText(
                    "Unable to initialize My Books."
            );

            e.printStackTrace();
        }
    }
    
    private void updateBasketCount() {

        basketCountLabel.setText(
                String.valueOf(checkoutBasket.getCountInBasket())
        );
    }
}
