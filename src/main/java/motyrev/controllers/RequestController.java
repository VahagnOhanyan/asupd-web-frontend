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
import lombok.extern.slf4j.Slf4j;
import motyrev.code.DBconnection;
import motyrev.domain.ContractEntity;
import motyrev.repo.ContractRepository;
import motyrev.repo.RequestRepository;
import net.rgielen.fxweaver.core.FxmlView;
import org.springframework.stereotype.Component;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Optional;

@Slf4j
@RequiredArgsConstructor
@Component
@FxmlView("request.fxml")
public class RequestController implements Controller {

    private final RequestRepository requestRepository;
    private final ContractRepository contractRepository;
    @FXML
    private Button btnSave;
    @FXML
    private ComboBox customerBox;
    @FXML
    private ComboBox contractBox;
    @FXML
    private TextField txtRequest;
    @FXML
    private TextArea txtRequestDesc;

    String id = null;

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
        stage.setOnCloseRequest(arg0 -> formClear());


        customerBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (!customerBox.getSelectionModel().isEmpty()) {
                contractBox.getItems().clear();
                if (ContextController.role.equalsIgnoreCase("Super_user") || ContextController.role.equalsIgnoreCase("Admin") || ContextController.role.equalsIgnoreCase("АУП")) {
                    contractBox.getItems().addAll(data("SELECT ct.contract_id, ct.contract_number FROM public.contract ct " +
                            "join public.customer cr on cr.customer_id = ct.customer_id AND cr.customer_id = " +
                            "'" + customerBox.getSelectionModel().getSelectedItem().toString().substring(1, customerBox.getSelectionModel().getSelectedItem().toString().indexOf(",")) + "' " +
                            "ORDER BY ct.contract_id"));
                } else {
                    contractBox.getItems().addAll(data("SELECT ct.contract_id, ct.contract_number FROM public.contract ct " +
                            "join public.customer cr on cr.customer_id = ct.customer_id AND cr.customer_id = " +
                            "'" + customerBox.getSelectionModel().getSelectedItem().toString().substring(1, customerBox.getSelectionModel().getSelectedItem().toString().indexOf(",")) + "' " +
                            "join public.contract_project cp on cp.contract_id = ct.contract_id " +
                            "join public.project p on p.project_id = cp.project_id " +
                            "join public.project_manager pm on pm.project_id = p.project_id " +
                            "join public.user u on u.user_id = pm.user_id " +
                            "WHERE u.user_fullname = '" + ContextController.who + "' " +
                            "GROUP BY ct.contract_id, ct.contract_number " +
                            "ORDER BY ct.contract_id"));
                }
                contractBox.setDisable(false);
            } else {
                contractBox.getSelectionModel().clearSelection();
                contractBox.getItems().clear();
                contractBox.setDisable(true);
            }
        });

        contractBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (!contractBox.getSelectionModel().isEmpty()) {
                txtRequest.setDisable(false);
            } else {
                txtRequest.setDisable(true);
            }
        });

        txtRequest.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.equals("")) {
                txtRequestDesc.setDisable(true);
                btnSave.setDisable(true);
            } else {
                txtRequestDesc.setDisable(false);
                btnSave.setDisable(false);
            }
        });

        txtRequestDesc.setWrapText(true);
    }

    public void show(ArrayList<Object> history, int backCount, String title, String exemp) {
        if (title.contains("Добавить")) {
            addData();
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

    public void addData() {
        formClear();
        btnSave.setText("Добавить");
        customerBox.getItems().addAll(data("SELECT customer_id, customer_name FROM public.customer"));
    }

    public void saveData(ActionEvent actionEvent) {
        Thread.setDefaultUncaughtExceptionHandler(new UncaughtExceptionController());
        dBconnection.openDB();
        System.out.println("contractBox");
        System.out.println(contractBox.getSelectionModel().getSelectedItem().toString().substring(1, contractBox.getSelectionModel().getSelectedItem().toString().indexOf(",")));
        Optional<ContractEntity> contractOpt = contractRepository.findById(Integer.valueOf(contractBox.getSelectionModel().getSelectedItem().toString().substring(1, contractBox.getSelectionModel().getSelectedItem().toString().indexOf(","))));
        boolean exists = false;
        if (contractOpt.isPresent()) {
            System.out.println("exists");
            System.out.println("contractOpt.get().getContractId()");
            System.out.println(contractOpt.get().getContractId());
            System.out.println("txtRequest.getText()");
            System.out.println(txtRequest.getText());
            exists = requestRepository.existsByRequestNumberIgnoreCaseAndContractId(txtRequest.getText(), contractOpt.get());
        }
        if (exists) {
            setAlertStage("Ошибка ввода", null, "Заявка с таким номером и контрактом уже существует", AlertController.AlertType.ERROR, null);
            return;
        }
        try {

            if (btnSave.getText().equalsIgnoreCase("Добавить")) {
                if (!customerBox.getSelectionModel().isEmpty() && !txtRequest.getText().isEmpty()) {
                    dBconnection.getStmt().executeUpdate("INSERT INTO public.request (request_number, request_description, contract_id) VALUES " +
                            "('" + txtRequest.getText() + "', '" + txtRequestDesc.getText() + "', " +
                            "'" + contractBox.getSelectionModel().getSelectedItem().toString().substring(1, contractBox.getSelectionModel().getSelectedItem().toString().indexOf(",")) + "')");

                } else {
                    setAlertStage("Ошибка ввода", null, "Выберите заказчика и номер контракта", AlertController.AlertType.ERROR, null);

                }
            } else {
                if (!contractBox.getSelectionModel().isEmpty()) {
                    dBconnection.getStmt().executeUpdate("UPDATE public.request SET contract_id = '" + contractBox.getSelectionModel().getSelectedItem().toString().substring(1, contractBox.getSelectionModel().getSelectedItem().toString().indexOf(",")) + "' " +
                            "WHERE request_id = '" + id + "'");
                }

                if (!txtRequest.getText().equals("")) {
                    dBconnection.getStmt().executeUpdate("UPDATE public.request SET request_number = '" + txtRequest.getText() + "' " +
                            "WHERE request_id = '" + id + "'");
                    dBconnection.getStmt().executeUpdate("UPDATE public.request SET request_description = '" + txtRequestDesc.getText() + "' " +
                            "WHERE request_id = '" + id + "'");
                } else {
                    setAlertStage("Ошибка ввода", null, "Введите номер заявки", AlertController.AlertType.ERROR, null);

                }
            }
            dBconnection.getC().commit();
        } catch (SQLException e) {
            log.error(e.getMessage());
            e.printStackTrace();
            dBconnection.closeDB();
            return;
        }

        dBconnection.closeDB();
        actionClose(actionEvent);
    }

    public void setData(String id) {
        formClear();
        this.id = id;
        btnSave.setText("Изменить");
        txtRequest.setDisable(false);
        txtRequestDesc.setDisable(false);
        customerBox.getItems().addAll(data("SELECT customer_id, customer_name FROM public.customer"));

        dataRequest("SELECT r.request_number, r.request_description, c.contract_id FROM public.request r " +
                "join public.contract c on c.contract_id = r.contract_id " +
                "WHERE r.request_id = '" + id + "'");

        txtRequest.setText(data.get(0).get(0).toString());

        if (!data.get(0).get(1).toString().equalsIgnoreCase("")) {
            txtRequestDesc.setText(data.get(0).get(1).toString());
        } else {
            txtRequestDesc.setText("");
        }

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

    private ObservableList dataRequest(String k) {
        try {
            dBconnection.openDB();
            data.clear();
            dBconnection.query(k);
            while (dBconnection.getRs().next()) {
                ObservableList<String> row = FXCollections.observableArrayList();
                for (int i = 1; i <= dBconnection.getRs().getMetaData().getColumnCount(); i++) {
                    //Перебор колонок
                    row.add(dBconnection.getRs().getString(i));
                }
                data.add(row);
            }
            dBconnection.queryClose();
            dBconnection.closeDB();
        } catch (Exception e) {
            setAlertStage("Ошибка базы данных", "", "База данных недоступна или произошла ошибка SQL", AlertController.AlertType.ERROR, null);
            log.error(e.getMessage());
            e.printStackTrace();
        }
        return data;
    }

    private void setDialogStage(String title, String header, String content, DialogController.DialogType dialogType) {

        dialogController.show(title, header, content, dialogType);


    }

    private void setAlertStage(String title, String header, String content, AlertController.AlertType type, GridPane expContent) {
        alertController.show(title, header, content, type, expContent);
    }

    private void formClear() {
        data.clear();
        dataSelect.clear();
        txtRequest.clear();
        txtRequest.setDisable(true);
        txtRequestDesc.clear();
        txtRequestDesc.setDisable(true);
        btnSave.setDisable(true);
        customerBox.getSelectionModel().clearSelection();
        customerBox.getItems().clear();
        contractBox.getItems().clear();
        contractBox.setDisable(true);
        id = null;

    }

    public void actionClose(ActionEvent actionEvent) {
        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        formClear();
        stage.hide();
    }

}
