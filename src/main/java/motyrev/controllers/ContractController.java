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
import motyrev.repo.ContractRepository;
import net.rgielen.fxweaver.core.FxmlView;
import org.springframework.stereotype.Component;

import java.sql.SQLException;
import java.util.ArrayList;

@Slf4j
@RequiredArgsConstructor
@Component
@FxmlView("contract.fxml")
public class ContractController implements Controller {

    private final ContractRepository contractRepository;
    @FXML
    private Button btnSave;
    @FXML
    private ComboBox customerBox;
    @FXML
    private TextField txtNumber;
    @FXML
    private TextArea txtName;
    private String exemp = null;
    private ObservableList<ObservableList> dataSelect = FXCollections.observableArrayList();
    private ObservableList<ObservableList> data = FXCollections.observableArrayList();
    private final DialogController dialogController;
    private final AlertController alertController;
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
        customerBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (!customerBox.getSelectionModel().isEmpty()) {
                txtNumber.setDisable(false);
                txtName.setDisable(false);
            } else {
                txtNumber.setDisable(true);
                txtName.setDisable(true);
            }
        });

        txtNumber.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.equals("")) {
                btnSave.setDisable(true);
            } else {
                btnSave.setDisable(false);
            }
        });

        txtName.setWrapText(true);
    }

    public void show(ArrayList<Object> history, int backCount, String title, String exemp) {
        addData();
        if (title.equals("Изменить")) {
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

    public void addData() {
        formClear();
        customerBox.getItems().addAll(data("SELECT customer_id, customer_name FROM public.customer"));
    }

    public void setData(String exemp) {
        formClear();
        this.exemp = exemp;

        data("SELECT contract_number, contract_name FROM public.contract WHERE contract_id = '" + exemp + "'");

        customerBox.setDisable(true);
        txtNumber.setDisable(false);
        txtName.setDisable(false);
        btnSave.setText("Изменить");

        txtNumber.setText(dataSelect.get(0).get(0).toString());
        if (dataSelect.get(0).get(1) != null) {
            txtName.setText(dataSelect.get(0).get(1).toString());
        } else {
            txtName.setText("");
        }
    }

    public void saveData(ActionEvent actionEvent) {
        Thread.setDefaultUncaughtExceptionHandler(new UncaughtExceptionController());
        boolean exists = contractRepository.existsByContractNumber(txtNumber.getText());
        if (exists) {
            setAlertStage("Ошибка ввода", null, "Контракт уже существует в базе", AlertController.AlertType.ERROR, null);
            return;
        }
        dBconnection.openDB();
        try {
            if (btnSave.getText().equals("Добавить")) {
                if (!customerBox.getSelectionModel().isEmpty() & !txtNumber.getText().equals("")) {
                    if (txtName.getText().equals("")) {
                        txtName.setText("нет");
                    }
                    dBconnection.getStmt().executeUpdate("INSERT INTO public.contract (contract_number, contract_name, customer_id) VALUES " +
                            "('" + txtNumber.getText() + "', '" + txtName.getText() + "', '" + customerBox.getSelectionModel().getSelectedItem().toString().substring(1, customerBox.getSelectionModel().getSelectedItem().toString().indexOf(",")) + "')");
                    dBconnection.getC().commit();
                } else {
                    setAlertStage("Ошибка ввода", null, "Выберите заказчика и внесите номер контракта", AlertController.AlertType.INFO, null);
                }
            } else {
                if (!txtNumber.getText().equals("")) {
                    setDialogStage("Подтвердите выбор", null, "Вы действительно хотите изменить параметры контракта? Это приведет к изменениям во всех связанных структурах системы.", DialogController.DialogType.QUESTION);
                    if (DialogController.result.equals("confirm")) {
                        dBconnection.getStmt().executeUpdate("UPDATE public.contract SET contract_number = '" + txtNumber.getText() + "' " +
                                "WHERE contract_id = '" + exemp + "'");
                        dBconnection.getStmt().executeUpdate("UPDATE public.contract SET contract_name = '" + txtName.getText() + "' " +
                                "WHERE contract_id = '" + exemp + "'");
                        dBconnection.getC().commit();
                    }
                }
            }
        } catch (SQLException e) {
            setAlertStage("Ошибка базы данных", "", "База данных недоступна или произошла ошибка SQL", AlertController.AlertType.ERROR, null);
            dBconnection.closeDB();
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

    private void setDialogStage(String title, String header, String content, DialogController.DialogType dialogType) {

        dialogController.show(title, header, content, dialogType);


    }

    private void setAlertStage(String title, String header, String content, AlertController.AlertType type, GridPane expContent) {
        alertController.show(title, header, content, type, expContent);
    }

    private void formClear() {
        btnSave.setText("Добавить");
        data.clear();
        dataSelect.clear();
        txtNumber.clear();
        txtNumber.setDisable(true);
        txtName.clear();
        txtName.setDisable(true);
        btnSave.setDisable(true);
        customerBox.setDisable(false);
        customerBox.getSelectionModel().clearSelection();
        customerBox.getItems().clear();
        exemp = null;

    }

    public void actionClose(ActionEvent actionEvent) {
        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        formClear();
        stage.hide();
    }

}
