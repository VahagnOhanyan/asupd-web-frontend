package motyrev.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import motyrev.code.DBconnection;
import net.rgielen.fxweaver.core.FxmlView;
import org.springframework.stereotype.Component;

import java.sql.SQLException;

@RequiredArgsConstructor
@Component
@FxmlView("site.fxml")
public class SiteController {

    @FXML
    private TextField siteName;
    @FXML
    private TextField shortSiteName;
    @FXML
    private Button addBtn;

    private String exemp;

    private ObservableList<ObservableList> dataSelect = FXCollections.observableArrayList();

/*    private Alert errorAlert = new Alert(Alert.AlertType.ERROR);
    private Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);*/

    DBconnection dBconnection = new DBconnection();

    private Stage stage;
    @FXML
    public AnchorPane anchorPane;

    @FXML
    private void initialize() {
        stage = new Stage();
        stage.setScene(new Scene(anchorPane));
        stage.setMinHeight(100);
        stage.setMinWidth(200);
        stage.setResizable(false);
        stage.initModality(Modality.WINDOW_MODAL);

        siteName.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.equals("")) {
                addBtn.setDisable(true);
                shortSiteName.clear();
                shortSiteName.setDisable(true);
            } else {
                shortSiteName.setDisable(false);
            }
        });

        shortSiteName.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.equals("")) {
                addBtn.setDisable(true);
            } else {
                addBtn.setDisable(false);
            }
        });
    }
    public void show(String title, String exemp) {
        if (title.contains("Добавить")) {
            createData();
        }else{
            setData(exemp);
        }
        stage.setTitle(title);
        stage.showAndWait();
    }
    public void createData() {
        formClear();
    }

    public void setData (String exemp) {
        this.exemp = exemp;

        data("SELECT site_name, site_code FROM public.site WHERE site_id = '" + exemp + "'");

        addBtn.setText("Изменить");
        siteName.setText(dataSelect.get(0).get(0).toString());
        if (dataSelect.get(0).get(1) != null) {
            shortSiteName.setText(dataSelect.get(0).get(1).toString());
        } else {
            shortSiteName.setText("");
        }
    }

    public void saveData(ActionEvent actionEvent) {
        dBconnection.openDB();
        try {
            if (addBtn.getText().equals("Добавить")) {
                    dBconnection.getStmt().executeUpdate("INSERT INTO public.site (site_name, site_code) VALUES ('" + siteName.getText() + "', '" + shortSiteName.getText() + "')");
            } else {
/*

                confirmAlert.setTitle("Подтвердите выбор");
                confirmAlert.setHeaderText(null);
                confirmAlert.setContentText("Вы действительно хотите изменить наименование площадки? Это приведет к изменениям во всех связанных структурах системы.");
*/

    /*            Optional<ButtonType> result = confirmAlert.showAndWait();

                if (result.get() == ButtonType.OK){
                    dBconnection.getStmt().executeUpdate("UPDATE public.site SET site_name = '" + siteName.getText() + "' " +
                            "WHERE site_id = '" + exemp + "'");
                    dBconnection.getStmt().executeUpdate("UPDATE public.site SET site_code = '" + shortSiteName.getText() + "' " +
                            "WHERE site_id = '" + exemp + "'");
                    addBtn.setText("Добавить");
                } else {
                    dBconnection.closeDB();
                    return;
                }*/

            }
            dBconnection.getC().commit();
        } catch (SQLException e) {
            e.printStackTrace();
         /*   errorAlert.setTitle("Ошибка");
            errorAlert.setHeaderText(null);
            errorAlert.setContentText("При внесении данных о площадке произошла ошибка, данные уже есть в базе");
            errorAlert.showAndWait();*/
            return;
        }
        dBconnection.closeDB();
        actionClose(actionEvent);
    }

    private ObservableList data(String k) {
        try {
            dBconnection.openDB();
            dataSelect.clear();
            dBconnection.query(k);
            while (dBconnection.getRs().next()) {
                ObservableList<String> row = FXCollections.observableArrayList();
                for(int i=1 ; i<=dBconnection.getRs().getMetaData().getColumnCount(); i++){
                    //Перебор колонок
                    row.add(dBconnection.getRs().getString(i));
                }
                dataSelect.add(row);
            }
            dBconnection.queryClose();
            dBconnection.closeDB();
        } catch ( Exception e ) {
     /*       errorAlert.setTitle("Ошибка data");
            errorAlert.setContentText(e.getMessage());
            errorAlert.showAndWait();*/
            e.printStackTrace();
        }
        return dataSelect;
    }

    private void formClear() {
        siteName.clear();
        addBtn.setDisable(true);
        shortSiteName.clear();
        shortSiteName.setDisable(true);
        addBtn.setText("Добавить");
        exemp = "";

    }

    public void actionClose(ActionEvent actionEvent) {
        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.hide();
    }
}
