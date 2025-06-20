package motyrev.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import motyrev.code.DBconnection;
import motyrev.repo.CustomerRepository;
import net.rgielen.fxweaver.core.FxmlView;
import org.springframework.stereotype.Component;

import java.sql.SQLException;
import java.util.ArrayList;

@Slf4j
@RequiredArgsConstructor
@Component
@FxmlView("customer.fxml")
public class CustomerController implements Controller {

    private final CustomerRepository customerRepository;
    @FXML
    private TextField txtCustomerName;
    @FXML
    private Button btnAdd;
    @FXML
    private TextArea txtFullArea;

    private String exemp;

    private ObservableList<ObservableList> dataSelect = FXCollections.observableArrayList();

    private final AlertController alertController;
    private final DialogController dialogController;

    private final DBconnection dBconnection;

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

        txtFullArea.setWrapText(true);

        txtCustomerName.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.isEmpty()) {
                btnAdd.setDisable(true);
                txtFullArea.clear();
                txtFullArea.setDisable(true);
            } else {
                btnAdd.setDisable(false);
                txtFullArea.setDisable(false);
            }
        });
    }

    public void show(ArrayList<Object> history, int backCount, String title, String exemp) {
        if (title.contains("Добавить")) {
            createData();
        } else {
            setData(exemp);
        }
        stage.setTitle(title);
        if (history != null) {
            history.add(history.size() - backCount + 1, this);
        }
        System.out.println("-------------");
        System.out.println("history: " + history);
        System.out.println("backCount: " + backCount);
        System.out.println("-------------");
        stage.showAndWait();


    }

    @Override
    public void showThis() {
        stage.showAndWait();
    }

    public void createData() {
        formClear();
    }

    public void setData(String exemp) {
        this.exemp = exemp;

        data("SELECT customer_name, customer_full_name FROM public.customer WHERE customer_id = '" + exemp + "'");

        btnAdd.setText("Изменить");
        txtCustomerName.setText(dataSelect.get(0).get(0).toString());
        if (dataSelect.get(0).get(1) != null) {
            txtFullArea.setText(dataSelect.get(0).get(1).toString());
        } else {
            txtFullArea.setText("");
        }
    }

    public void saveData(ActionEvent actionEvent) {
        Thread.setDefaultUncaughtExceptionHandler(new UncaughtExceptionController());
        boolean exists = customerRepository.existsByCustomerName(txtCustomerName.getText());
        if (exists) {
            setAlertStage("Ошибка ввода", null, "Заказчик с таким наименованием уже есть в базе", AlertController.AlertType.ERROR, null);
            return;
        }
        dBconnection.openDB();
        try {
            if (btnAdd.getText().equals("Добавить")) {
                if (txtFullArea.getText().isEmpty()) {
                    dBconnection.getStmt().executeUpdate("INSERT INTO public.customer (customer_name) VALUES ('" + txtCustomerName.getText() + "')");
                } else {
                    dBconnection.getStmt().executeUpdate("INSERT INTO public.customer (customer_name, customer_full_name) VALUES ('" + txtCustomerName.getText() + "', '" + txtFullArea.getText() + "')");
                }
            } else {
                setDialogStage("Подтвердите выбор", null, "Вы действительно хотите изменить наименование заказчика? Это приведет к изменениям во всех связанных структурах системы.", DialogController.DialogType.QUESTION);

                if (DialogController.result.equals("confirm")) {
                    dBconnection.getStmt().executeUpdate("UPDATE public.customer SET customer_name = '" + txtCustomerName.getText() + "' " +
                            "WHERE customer_id = '" + exemp + "'");
                    dBconnection.getStmt().executeUpdate("UPDATE public.customer SET customer_full_name = '" + txtFullArea.getText() + "' " +
                            "WHERE customer_id = '" + exemp + "'");
                    btnAdd.setText("Добавить");
                } else {
                    dBconnection.closeDB();
                    return;
                }

            }
            dBconnection.getC().commit();
        } catch (SQLException e) {
            log.error(e.getMessage());
            e.printStackTrace();
            setAlertStage("Ошибка базы данных", "", "База данных недоступна или произошла ошибка SQL", AlertController.AlertType.ERROR, null);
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
                for (int i = 1; i <= dBconnection.getRs().getMetaData().getColumnCount(); i++) {
                    //Перебор колонок
                    row.add(dBconnection.getRs().getString(i));
                }
                dataSelect.add(row);
            }
            dBconnection.queryClose();
            dBconnection.closeDB();
        } catch (Exception e) {
            setAlertStage("Ошибка базы данных", "", "База данных недоступна или произошла ошибка SQL", AlertController.AlertType.ERROR, null);
            log.error(e.getMessage());
            e.printStackTrace();
        }
        return dataSelect;
    }

    private void formClear() {
        txtCustomerName.clear();
        btnAdd.setDisable(true);
        txtFullArea.clear();
        txtFullArea.setDisable(true);
        btnAdd.setText("Добавить");
        exemp = "";

    }

    private void setDialogStage(String title, String header, String content, DialogController.DialogType dialogType) {

        dialogController.show(title, header, content, dialogType);


    }

    private void setAlertStage(String title, String header, String content, AlertController.AlertType type, GridPane expContent) {
        alertController.show(title, header, content, type, expContent);
    }

    public void actionClose(ActionEvent actionEvent) {
        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.hide();
    }
}
