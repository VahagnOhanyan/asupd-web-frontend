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
import motyrev.domain.*;
import motyrev.repo.SiteRepository;
import motyrev.repo.UserInfoRepository;
import motyrev.repo.UserRepository;
import motyrev.repo.UserRoleRepository;
import net.rgielen.fxweaver.core.FxWeaver;
import net.rgielen.fxweaver.core.FxmlView;
import org.springframework.stereotype.Component;

import java.sql.SQLException;
import java.sql.SQLOutput;
import java.util.ArrayList;
import java.util.Optional;

@Slf4j
@RequiredArgsConstructor
@Component
@FxmlView("user.fxml")
public class UserController implements Controller {

    @FXML
    private Button btnSave;
    @FXML
    private Button btnCancel;
    @FXML
    public ComboBox roleBox;
    @FXML
    public Label role;
    @FXML
    private ComboBox siteBox;
    @FXML
    private ComboBox statusBox;
    @FXML
    private TextField txtTabel;
    @FXML
    private TextField txtSurname;
    @FXML
    private TextField txtName;
    @FXML
    private TextField txtMidname;
    @FXML
    private TextField txtTel;
    @FXML
    private TextField txtAdress;
    @FXML
    private TextField txtEmail;
    @FXML
    private TextField txtLogin;
    @FXML
    private TextField txtPassword;

    private final FxWeaver fxWeaver;
    private String sql = null;


    private String idNumber = "";
    String id = null;

    private final DialogController dialogController;
    private final AlertController alertController;
    private final AccessController accessController;

    private ObservableList<ObservableList> dataSelect = FXCollections.observableArrayList();
    private ObservableList<ObservableList> dataSelect2 = FXCollections.observableArrayList();

    private final DBconnection dBconnection;
    private Stage stage;
    @FXML
    public AnchorPane anchorPane;
    ArrayList<Object> history;
    private int backCount;
    private String type = "";
    private final UserInfoRepository userInfoRepository;
    private final UserRoleRepository userRoleRepository;
    private final SiteRepository siteRepository;
    private final UserRepository userRepository;

    @FXML
    private void initialize() {
        stage = new Stage();
        stage.setScene(new Scene(anchorPane));
        stage.setMinHeight(100);
        stage.setMinWidth(200);
        stage.setResizable(false);
        stage.initModality(Modality.WINDOW_MODAL);
        accessController.savedInMemory = false;
        siteBox.getItems().addAll(data("SELECT site_name FROM public.site ORDER BY site_id"));
        statusBox.getItems().addAll(data("SELECT user_activity_name FROM public.user_activity ORDER BY user_activity_id"));
        roleBox.getItems().addAll(data("SELECT user_role_name FROM public.user_role WHERE user_role_name != 'Super_user' AND user_role_name != 'Admin' ORDER BY user_role_name"));

    }

    public void show(ArrayList<Object> history, int backCount, String title, String idNumber, String type) {
        formClear();
        this.idNumber = idNumber;
        this.type = type;
        if (type.equals("create")) {
            addData();
        } else {
            setData(idNumber);
        }
        stage.setTitle(title);
        this.backCount = backCount;
        if (history != null) {
            history.add(history.size() - backCount + 1, this);
        }
        stage.showAndWait();
    }

    @Override
    public void showThis() {
        stage.showAndWait();
    }

    public void addData() {
        siteBox.getSelectionModel().select(0);
        statusBox.getSelectionModel().select(0);
        roleBox.getSelectionModel().select(4);
        role.setText(roleBox.getValue().toString().replace("[", "").replace("]", ""));

    }

    public void setData(String idNumber) {
        btnSave.setText("Изменить");

        data("SELECT u.user_id_number, u.user_surname, u.user_name, u.user_midname, u.user_tel, u.user_adress, u.user_email, ui.user_login, ui.user_pass, ur.user_role_name, s.site_name, ua.user_activity_name FROM public.user u " +
                "left join public.user_info ui on ui.user_info_id = u.user_info_id " +
                "left join public.user_role ur on ur.user_role_id = ui.user_role_id " +
                "left join public.site s on s.site_id = u.site_id " +
                "left join public.user_activity ua on u.user_activity_id = ua.user_activity_id " +
                "WHERE u.user_id_number = '" + idNumber + "'");

        txtTabel.setText(dataSelect.get(0).get(0).toString());
        txtSurname.setText(dataSelect.get(0).get(1).toString());

        if (dataSelect.get(0).get(2) != null) {
            txtName.setText(dataSelect.get(0).get(2).toString());
        } else {
            txtName.setText("");
        }

        if (dataSelect.get(0).get(3) != null) {
            txtMidname.setText(dataSelect.get(0).get(3).toString());
        } else {
            txtMidname.setText("");
        }

        txtTel.setText(dataSelect.get(0).get(4).toString());
        txtAdress.setText(dataSelect.get(0).get(5).toString());
        txtEmail.setText(dataSelect.get(0).get(6).toString());

        if (dataSelect.get(0).get(7) != null) {
            txtLogin.setText(dataSelect.get(0).get(7).toString());
        } else {
            txtLogin.setText("");
        }

        if (dataSelect.get(0).get(8) != null) {
            txtPassword.setText(dataSelect.get(0).get(8).toString());
        } else {
            txtPassword.setText("");
        }

        if (dataSelect.get(0).get(9) != null) {
            roleBox.getSelectionModel().select("[" + dataSelect.get(0).get(9).toString() + "]");
        } else {
            roleBox.getSelectionModel().clearSelection();
        }

        if (dataSelect.get(0).get(10) != null) {
            siteBox.getSelectionModel().select("[" + dataSelect.get(0).get(10).toString() + "]");
        } else {
            siteBox.getSelectionModel().clearSelection();
        }

        if (dataSelect.get(0).get(11) != null) {
            statusBox.getSelectionModel().select("[" + dataSelect.get(0).get(11).toString() + "]");
        } else {
            statusBox.getSelectionModel().clearSelection();
        }
        role.setText(roleBox.getValue().toString().replace("[", "").replace("]", ""));
    }

    public void saveData(ActionEvent actionEvent) {
        Thread.setDefaultUncaughtExceptionHandler(new UncaughtExceptionController());

        if (txtAdress.getText().isEmpty()) {
            txtAdress.setText("нет");
        }

        if (txtEmail.getText().isEmpty()) {
            txtEmail.setText("нет");
        }

        if (txtTel.getText().isEmpty()) {
            txtTel.setText("нет");
        }
        System.out.println("type1: " + type);
        if (type.equalsIgnoreCase("create")) {
            System.out.println("type2: " + type);
            System.out.println(!txtTabel.getText().isEmpty());
            System.out.println(!txtSurname.getText().isEmpty());
            System.out.println(!txtLogin.getText().isEmpty());
            System.out.println(!txtPassword.getText().isEmpty());
            System.out.println(!siteBox.getSelectionModel().isEmpty());
            System.out.println(!statusBox.getSelectionModel().isEmpty());
            System.out.println(!roleBox.getSelectionModel().isEmpty());
            System.out.println(!role.getText().isEmpty());
            if (!txtTabel.getText().isEmpty() & !txtSurname.getText().isEmpty() & !txtLogin.getText().isEmpty()
                    & !txtPassword.getText().isEmpty() & !siteBox.getSelectionModel().isEmpty() &
                    !role.getText().isEmpty() & !statusBox.getSelectionModel().isEmpty()) {
                System.out.println("no empty");
                dBconnection.openDB();
                try {
                    System.out.println(roleBox.getSelectionModel().getSelectedItem().toString().replace("[", "").replace("]", ""));
                    System.out.println(roleBox.getSelectionModel().getSelectedItem().toString());
                    Optional<UserRoleEntity> role = userRoleRepository.findByUserRoleNameIgnoreCase(roleBox.getSelectionModel().getSelectedItem().toString().replace("[", "").replace("]", ""));

                    if (role.isPresent()) {
                        System.out.println(role.get());
                        System.out.println("CREATING");
                        UserInfoEntity userInfoEntity = new UserInfoEntity();
                        userInfoEntity.setUserLogin(txtLogin.getText());
                        userInfoEntity.setUserPass(txtPassword.getText());
                        userInfoEntity.setUserRoleId(role.get());
                        userInfoEntity.setHasIndPrvlg(true);
                        userInfoRepository.save(userInfoEntity);
                        UserEntity userEntity = new UserEntity();
                        userEntity.setUserIdNumber(txtTabel.getText());
                        userEntity.setUserFullname(txtSurname.getText() + " " +
                                txtName.getText() + " " +
                                txtMidname.getText());
                        System.out.println(txtName.getText() + " " +
                                txtMidname.getText() + " " +
                                txtSurname.getText());
                        userEntity.setUserName(txtName.getText());
                        userEntity.setUserMidname(txtMidname.getText());
                        userEntity.setUserSurname(txtSurname.getText());
                        userEntity.setUserEmail(txtEmail.getText());
                        userEntity.setUserAdress(txtAdress.getText());
                        SiteEntity site = siteRepository.findBySiteName(siteBox.getSelectionModel().getSelectedItem().toString().replace("[", "").replace("]", ""));
                        userEntity.setUserActivityId(1);
                        userEntity.setUserTel(txtTel.getText());
                        userEntity.setUserInfoId(userInfoEntity);
                        userEntity.setSiteId(site);
                        userRepository.save(userEntity);
                        System.out.println("CREATED");

                    }
                    dBconnection.getC().commit();
                } catch (SQLException e) {
                    log.error(e.getMessage());
                    e.printStackTrace();
                  /*  infoAlert.setTitle("Ошибка");
                    infoAlert.setContentText("Табельный номер или логин уже существует");
                    infoAlert.showAndWait();*/
                    dBconnection.closeDB();
                    return;
                }
                dBconnection.closeDB();
                accessController.setIdNumber(txtTabel.getText());
                accessController.setUserLogin(txtLogin.getText());
                accessController.clearAccessLists();
                accessController.updatePrivileges();
                // accessController.savedInMemory = false;
                actionClose(actionEvent);
                accessController.savedInMemory = false;
            } else {
         /*       infoAlert.setTitle("Недостаточно данных");
                infoAlert.setHeaderText(null);
                infoAlert.setContentText("Заполните все обязательные поля");
                infoAlert.showAndWait();*/
                return;
            }

        } else {
            dataSelect.clear();
            data("SELECT user_info_id FROM public.user WHERE user_id_number = '" + idNumber + "'");

            dBconnection.openDB();

            if (!dataSelect.isEmpty() & (dataSelect.get(0).get(0) != null)) {

                if (!txtTabel.getText().equals("") & !txtSurname.getText().equals("") & !txtLogin.getText().equals("") & !txtPassword.getText().equals("")) {

                    try {
                        dBconnection.getStmt().executeUpdate("UPDATE public.user SET (user_id_number, user_surname, user_name, user_midname, user_fullname, user_tel, user_adress, user_email, site_id, user_activity_id) = " +
                                "('" + txtTabel.getText() + "', '" + txtSurname.getText() + "', '" + txtName.getText() + "', '" + txtMidname.getText() + "', " +
                                "'" + txtSurname.getText() + " " + txtName.getText() + " " + txtMidname.getText() + "', '" + txtTel.getText() + "', " +
                                "'" + txtAdress.getText() + "', '" + txtEmail.getText() + "', " +
                                "(SELECT site_id FROM public.site WHERE site_name = '" + siteBox.getSelectionModel().getSelectedItem().toString().replace("[", "").replace("]", "") + "'), " +
                                "(SELECT user_activity_id FROM public.user_activity WHERE user_activity_name = '" + statusBox.getSelectionModel().getSelectedItem().toString().replace("[", "").replace("]", "") + "')) " +
                                "WHERE user_id = (SELECT user_id FROM public.user WHERE user_id_number = '" + idNumber + "')");

                        dBconnection.getStmt().executeUpdate("UPDATE public.user_info SET (user_login, user_pass, user_role_id) = " +
                                "('" + txtLogin.getText() + "', '" + txtPassword.getText() + "', " +
                                "(SELECT user_role_id FROM public.user_role WHERE user_role_name = " +
                                "'" + roleBox.getSelectionModel().getSelectedItem().toString().replace("[", "").replace("]", "") + "')) " +
                                "WHERE user_info_id = '" + dataSelect.get(0).get(0) + "'");

                        dBconnection.getC().commit();
                    } catch (SQLException e) {
                        log.error(e.getMessage());
                        e.printStackTrace();
                    /*    infoAlert.setTitle("Ошибка");
                        infoAlert.setHeaderText(null);
                        infoAlert.setContentText("Табельный номер или логин уже существует");
                        infoAlert.showAndWait();*/
                        dBconnection.closeDB();
                        return;
                    } catch (NullPointerException e) {
                        log.error(e.getMessage());
                        e.printStackTrace();
                    /*    infoAlert.setTitle("Ошибка");
                        infoAlert.setHeaderText(null);
                        infoAlert.setContentText("Заполните все обязательные поля");
                        infoAlert.showAndWait();*/
                        dBconnection.closeDB();
                        return;
                    }

                } else {
                 /*   infoAlert.setTitle("Недостаточно данных");
                    infoAlert.setHeaderText(null);
                    infoAlert.setContentText("Заполните все обязательные поля");
                    infoAlert.showAndWait();*/
                    dBconnection.closeDB();
                    return;
                }
            } else {
                try {
                    if (!txtTabel.getText().isEmpty() & !txtSurname.getText().isEmpty() & !txtLogin.getText().isEmpty() & !txtPassword.getText().isEmpty()) {
                        dBconnection.getStmt().executeUpdate("WITH t2 AS (INSERT INTO public.user_info " +
                                "(user_login, user_pass, user_role_id) " +
                                "SELECT '" + txtLogin.getText() + "', '" + txtPassword.getText() + "', user_role_id " +
                                "FROM public.user_role WHERE user_role_name = '" + roleBox.getSelectionModel().getSelectedItem().toString().replace("[", "").replace("]", "") + "' " +
                                "RETURNING user_info_id) " +
                                "UPDATE public.user SET (user_id_number, user_surname, user_name, user_midname, user_fullname, user_tel, user_adress, user_email, user_info_id) = " +
                                "(SELECT '" + txtTabel.getText() + "', '" + txtSurname.getText() + "', '" + txtName.getText() + "', '" + txtMidname.getText() + "', " +
                                "'" + txtSurname.getText() + " " + txtName.getText() + " " + txtMidname.getText() + "', '" + txtTel.getText() + "', " +
                                "'" + txtAdress.getText() + "', '" + txtEmail.getText() + "', t2.user_info_id " +
                                "FROM t2) WHERE user_id_number = '" + idNumber + "'");
                        dBconnection.getC().commit();

                    } else if (!txtTabel.getText().isEmpty() & !txtSurname.getText().isEmpty() & (txtLogin.getText().isEmpty() | txtPassword.getText().isEmpty())) {
                        dBconnection.getStmt().executeUpdate("UPDATE public.user SET (user_id_number, user_surname, user_name, user_midname, user_fullname, user_tel, user_adress, user_email) = " +
                                "('" + txtTabel.getText() + "', '" + txtSurname.getText() + "', '" + txtName.getText() + "', '" + txtMidname.getText() + "', " +
                                "'" + txtSurname.getText() + " " + txtName.getText() + " " + txtMidname.getText() + "', '" + txtTel.getText() + "', " +
                                "'" + txtAdress.getText() + "', '" + txtEmail.getText() + "') WHERE user_id = (SELECT user_id FROM public.user WHERE user_id_number = '" + idNumber + "')");
                        dBconnection.getC().commit();
                    }
                } catch (SQLException e) {
                    log.error(e.getMessage());
                    e.printStackTrace();
              /*      infoAlert.setTitle("Ошибка");
                    infoAlert.setHeaderText(null);
                    infoAlert.setContentText("Табельный номер или логин уже существует");
                    infoAlert.owAndWait();*/
                    dBconnection.closeDB();
                    return;
                } catch (NullPointerException e) {
                    log.error(e.getMessage());
                    e.printStackTrace();
                  /*  infoAlert.setTitle("Ошибка");
                    infoAlert.setHeaderText(null);
                    infoAlert.setContentText("Заполните все обязательные поля");
                    infoAlert.showAndWait();*/
                    dBconnection.closeDB();
                    return;
                }
            }
            dBconnection.closeDB();
            actionClose(actionEvent);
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
            setAlertStage("Ошибка data", "", e.getMessage(), AlertController.AlertType.ERROR, null);
            log.error(e.getMessage());
            e.printStackTrace();
        }
        return dataSelect;

    }

    private void formClear() {
        btnSave.setText("Добавить");
        dataSelect.clear();
        dataSelect2.clear();
        siteBox.getSelectionModel().select(0);
        statusBox.getSelectionModel().select(0);
        roleBox.getSelectionModel().select(4);
        siteBox.getSelectionModel().clearSelection();
        roleBox.getSelectionModel().clearSelection();
        statusBox.getSelectionModel().clearSelection();
        txtTabel.clear();
        txtSurname.clear();
        txtName.clear();
        txtMidname.clear();
        txtTel.clear();
        txtAdress.clear();
        txtEmail.clear();
        txtLogin.clear();
        txtPassword.clear();
        sql = null;
        id = null;
        idNumber = null;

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
        formClear();
        stage.hide();
    }

    public void actionEditAccess(ActionEvent actionEvent) {
        setAccessStage();

    }

    private void setAccessStage() {
        System.out.println("idNumber: " + idNumber);
        //   fxWeaver.loadController(AccessController.class).show(history, backCount, idNumber, type);
        if (accessController != null && accessController.savedInMemory) {
            System.out.println("savedInMemory");
            fxWeaver.loadController(AccessController.class).showThis();
        }
        if (accessController == null || !accessController.savedInMemory) {
            fxWeaver.loadController(AccessController.class).show(history, backCount, idNumber, type);
            System.out.println("accessController.roleBox.getValue(): " + accessController.roleBox.getValue());
            role.setText(accessController.roleBox.getValue());
           /* roleBox.setValue("[" + role.getText() + "]");
            roleBox.getSelectionModel().select("[" + role.getText() + "]");*/
        }


    }


}
