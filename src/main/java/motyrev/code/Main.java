package motyrev.code;


import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import motyrev.controllers.AuthController;
import motyrev.controllers.CalendarController;
import motyrev.controllers.FxmlViewAccessController;
import motyrev.controllers.MainController;
import net.rgielen.fxweaver.core.FxWeaver;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

public class Main extends Application {
    private ConfigurableApplicationContext applicationContext;
    @FXML
    public static Stage authStage;

    @Override
    public void init() {
        String[] args = getParameters().getRaw().toArray(new String[0]);

        this.applicationContext = new SpringApplicationBuilder()
                .sources(AsupdSpringApplication.class)
                .run(args);

        initSecurity();
    }

    @Override
    public void start(Stage stage) throws Exception {
        authStage = new Stage();
        FxWeaver fxWeaver0 = applicationContext.getBean(FxWeaver.class);
        Parent auth = fxWeaver0.loadView(AuthController.class);
        authStage.setTitle("Вход в систему");
        authStage.setScene(new Scene(auth));
        authStage.setResizable(false);
        authStage.setOnCloseRequest(arg0 -> System.exit(0));
        authStage.showAndWait();
        fxWeaver0.loadController(MainController.class).show();
    }

    @Override
    public void stop() {
        this.applicationContext.close();
        Platform.exit();
    }

    public static void initSecurity() {
        SecurityContextHolder.setStrategyName("MODE_GLOBAL");
    }


}
