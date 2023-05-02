package motyrev.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import motyrev.domain.*;
import motyrev.repo.*;
import net.rgielen.fxweaver.core.FxmlView;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

import static javafx.scene.control.TableView.CONSTRAINED_RESIZE_POLICY;

@RequiredArgsConstructor
@Component
@FxmlView("access.fxml")
public class AccessController {
    private final PrivilegeRepository privilegeRepository;
    private final ModuleRepository moduleRepository;
    private final UserInfoRepository userInfoRepository;
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final AccessTypeRepository accessTypeRepository;
    private final AccessSectionRepository accessSectionRepository;
    private final RolePrivilegeRepository rolePrivilegeRepository;

    private final UserPrivilegeRepository userPrivilegeRepository;

    public TableView<AccessControls> referencesAccessView;
    public TableView<AccessControls> managementAccessView;
    public TableView<AccessControls> tasksAccessView;

    public TableView<AccessControls> timeSheetAccessView;
    public TableView<AccessControls> reportsAccessView;


    private final TableColumn<AccessControls, ComboBox<String>>[] refAccessControls = new TableColumn[7];
    private final TableColumn<AccessControls, ComboBox<String>>[] managementAccessControls = new TableColumn[7];
    private final TableColumn<AccessControls, ComboBox<String>>[] taskAccessControls = new TableColumn[7];
    private final TableColumn<AccessControls, ComboBox<String>>[] timeSheetAccessControls = new TableColumn[7];
    private final TableColumn<AccessControls, RadioButton>[] reportAccessControls = new TableColumn[2];
    private final ObservableList<AccessControls> refAccesslist = FXCollections.observableArrayList();
    private final ObservableList<AccessControls> managementAccesslist = FXCollections.observableArrayList();
    private final ObservableList<AccessControls> taskAccesslist = FXCollections.observableArrayList();

    private final ObservableList<AccessControls> timeSheetAccesslist = FXCollections.observableArrayList();
    private final ObservableList<AccessControls> reportAccesslist = FXCollections.observableArrayList();
    private final ObservableList<String> availableValues = FXCollections.observableArrayList("Да", "Нет");
    private final ObservableList<String> availableValuesForConfirm =
            FXCollections.observableArrayList("Ведущий специалист", "Начальник отдела", "Менеджер проекта", "Super_user", "Нет");
    private final ObservableList<String> availableValuesForRequestConfirm =
            FXCollections.observableArrayList("АУП", "Менеджер проекта", "Super_user", "Нет");


    private ObservableList<String> availableRoles = null;

    @FXML
    public TitledPane refLabel;
    @FXML
    public TitledPane managementLabel;
    @FXML
    public TitledPane taskLabel;
    @FXML
    private TitledPane timeSheetLabel;
    @FXML
    public TitledPane reportLabel;
    @FXML
    AnchorPane accessControlPane;
    @FXML
    public Button apply;
    @FXML
    public Button cancel;
    @FXML
    public Button close;
    @FXML
    public Button reset;
    @FXML
    public ComboBox<String> roleBox;

    List<UserRoleEntity> roleList;
    // List<UserRoleEntity> userRoleList;
    private Stage stage;
    private String idNumber = "";

    private String role = "";

    Map<Integer, AccessTypeEntity> accessTypeList;

    private static int counter = 0;
    private String userFullName;
    private String userLogin;
    private List<PrivilegeEntity> rPrivilegeList;

    @FXML
    private void initialize() {

        accessTypeList = new ArrayList<>(accessTypeRepository.findAll()).stream().collect(Collectors.toMap(AccessTypeEntity::getAccessTypeId, k -> k));
        roleList = userRoleRepository.findAll().stream().sorted().collect(Collectors.toList());
        availableRoles = FXCollections.observableArrayList();
        for (UserRoleEntity r :
                roleList) {
            availableRoles.add(r.getUserRoleName());
        }
        roleBox.getItems().addAll(availableRoles);
        if (!role.equals("")) {
            roleBox.setValue(role);
        }
        refAccesslist.clear();
        managementAccesslist.clear();
        taskAccesslist.clear();
        reportAccesslist.clear();
        stage = new Stage();
        stage.setScene(new Scene(accessControlPane));
        stage.setMinHeight(100);
        stage.setMinWidth(100);
        stage.setResizable(false);
        stage.initModality(Modality.WINDOW_MODAL);
        roleBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> fillAccessControls(newValue));
    }

    public void show(String idNumber) {
        this.idNumber = idNumber;

        if (idNumber.equals("")) {
            stage.setTitle("Настройка доступа");
        } else {
            Optional<UserEntity> user = userRepository.findByUserIdNumber(idNumber);
            if (user.isPresent()) {
                userFullName = user.get().getUserFullname();
                userLogin = user.get().getUserInfoId().getUserLogin();
                role = user.get().getUserInfoId().getUserRoleId().getUserRoleName();
            }

            stage.setTitle("Настройка доступа >>> " + role + " >>> " + userFullName);
        }
        if (!role.equals("")) {
            roleBox.setValue(role);
            fillAccessControls(roleBox.getValue());
        }

        reset.setVisible(!idNumber.equals(""));
        stage.show();
    }

    private void fillAccessControls(String newValue) {
        if (newValue != null && !newValue.equals("Выберите роль")) {
            if (newValue.equals("apply")) {
                role = roleBox.getValue();
            }
            if (!role.equals("") && (newValue.equals("reset") || newValue.equals("cancel")) && !idNumber.equals("")) {
                roleBox.setValue(role);
            }
            roleList = userRoleRepository.findAll();
            rPrivilegeList = roleList.stream().filter(r -> r.getUserRoleName().equals(role))
                    .flatMap(k -> k.getPrivileges().stream())
                    .collect(Collectors.toList());
            referencesAccessView.setVisible(true);
            managementAccessView.setVisible(true);
            tasksAccessView.setVisible(true);
            timeSheetAccessView.setVisible(true);
            referencesAccessView.setVisible(true);

            refLabel.setVisible(true);
            managementLabel.setVisible(true);
            taskLabel.setVisible(true);
            timeSheetLabel.setVisible(true);
            reportLabel.setVisible(true);

            apply.setVisible(true);


            if (idNumber.equals("")) {
                stage.setTitle("Настройка доступа  >>>  " + roleBox.getValue());
            } else {
                stage.setTitle("Настройка доступа >>> " + roleBox.getValue() + " >>> " + userFullName);
            }
            initAccessRights("Справочники", referencesAccessView, refAccessControls, null, refAccesslist);
            initAccessRights("Менеджмент", managementAccessView, managementAccessControls, null, managementAccesslist);
            initAccessRights("Задачи", tasksAccessView, taskAccessControls, null, taskAccesslist);
            initAccessRights("Табель", timeSheetAccessView, timeSheetAccessControls, null, timeSheetAccesslist);
            initAccessRights("Отчёты", reportsAccessView, null, reportAccessControls, reportAccesslist);
        } else {
            referencesAccessView.setVisible(false);
            managementAccessView.setVisible(false);
            tasksAccessView.setVisible(false);
            timeSheetAccessView.setVisible(false);
            referencesAccessView.setVisible(false);
            refLabel.setVisible(false);
            managementLabel.setVisible(false);
            taskLabel.setVisible(false);
            timeSheetLabel.setVisible(false);
            reportLabel.setVisible(false);
            apply.setVisible(false);
        }
    }


    private void initAccessRights(String subject, TableView<AccessControls> accessView, TableColumn<AccessControls, ComboBox<String>>[] accessControls, TableColumn<AccessControls, RadioButton>[] accessRadioButtons, ObservableList<AccessControls> accessList) {
        accessView.getColumns().clear();
        accessList.clear();
        accessView.setColumnResizePolicy(CONSTRAINED_RESIZE_POLICY);
        ObservableList<TableColumn<AccessControls, ?>> columns = accessView.getColumns();
        TableColumn<AccessControls, String> tableColumn = new TableColumn<>(subject);
        tableColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        tableColumn.setStyle("-fx-alignment: CENTER;");
        tableColumn.setSortable(false);
        columns.add(tableColumn);
        Optional<AccessSectionEntity> accessSection = accessSectionRepository.findByAccessSectionName(subject);
        if (accessSection.isPresent()) {
            AccessSectionEntity accessSectionEntity = accessSection.get();

            if (accessSectionEntity.getAccessSectionName().equals("Справочники") ||
                    accessSectionEntity.getAccessSectionName().equals("Менеджмент") ||
                    accessSectionEntity.getAccessSectionName().equals("Задачи") ||
                    accessSectionEntity.getAccessSectionName().equals("Табель")) {
                accessView.setItems(accessList);
                fillAccessRightsForm1(accessControls);
                Collections.addAll(columns, accessControls);
                setAccessRights(accessList, accessSectionEntity);
            }

            if (accessSectionEntity.getAccessSectionName().equals("Отчёты")) {
                accessView.setItems(accessList);
                fillAccessRightsForm2(accessRadioButtons);
                Collections.addAll(columns, accessRadioButtons);
                setAccessRights(accessList, accessSectionEntity);
            }
        }
    }

    private void fillAccessRightsForm1(TableColumn<AccessControls, ComboBox<String>>[] accessControls) {
        accessControls[0] = new TableColumn<>("Видимость папки");
        accessControls[0].setCellValueFactory(new PropertyValueFactory<>("folderVisibility"));
        accessControls[1] = new TableColumn<>("Видимость перспективы");
        accessControls[1].setCellValueFactory(new PropertyValueFactory<>("prospectVisibility"));
        accessControls[2] = new TableColumn<>("Создание");
        accessControls[2].setCellValueFactory(new PropertyValueFactory<>("create"));
        accessControls[3] = new TableColumn<>("Редакирование");
        accessControls[3].setCellValueFactory(new PropertyValueFactory<>("edit"));
        accessControls[4] = new TableColumn<>("Удаление");
        accessControls[4].setCellValueFactory(new PropertyValueFactory<>("delete"));
        accessControls[5] = new TableColumn<>("Назначение");
        accessControls[5].setCellValueFactory(new PropertyValueFactory<>("assign"));
        accessControls[6] = new TableColumn<>("Согласование");
        accessControls[6].setCellValueFactory(new PropertyValueFactory<>("confirm"));

    }

    private void fillAccessRightsForm2(TableColumn<AccessControls, RadioButton>[] accessControls) {
        accessControls[0] = new TableColumn<>("Да");
        accessControls[0].setCellValueFactory(new PropertyValueFactory<>("yes"));
        accessControls[1] = new TableColumn<>("Нет");
        accessControls[1].setCellValueFactory(new PropertyValueFactory<>("no"));

    }

    private void setAccessRights(ObservableList<AccessControls> accessList, AccessSectionEntity accessSection) {
        List<ModuleEntity> moduleList = moduleRepository.findByAccessSectionId(accessSection);
        List<PrivilegeEntity> privilegeListPerModule;
        for (ModuleEntity module : moduleList) {
            Optional<UserRoleEntity> userRole = userRoleRepository.findByUserRoleNameIgnoreCase(roleBox.getValue());
            if (userRole.isPresent()) {
                Set<PrivilegeEntity> rolePrivilegeList = userRole.get().getPrivileges();
                if (!idNumber.equals("") && role.equals(roleBox.getValue())) {
                    Optional<UserInfoEntity> userInfoEntity = userInfoRepository.findByUserLogin(userLogin);
                    if (userInfoEntity.isPresent()) {
                        Set<PrivilegeEntity> userPrivilegeList = userInfoEntity.get().getPrivileges();
                        privilegeListPerModule = new ArrayList<>();
                        for (PrivilegeEntity userPrivilege : userPrivilegeList) {

                            if (module.getModuleId() == userPrivilege.getModuleID().getModuleId()) {
                                System.out.println("1 userPrivilege.getPrivilegeName(): " + userPrivilege.getPrivilegeName());
                                privilegeListPerModule.add(userPrivilege);
                            }
                        }

                        for (PrivilegeEntity rolePrivilege :
                                rolePrivilegeList) {
                            boolean existsInUserRoles = false;
                            for (PrivilegeEntity userPrivilege : userPrivilegeList) {
                                System.out.println("2 rolePrivilege.getPrivilegeName(): " + rolePrivilege.getPrivilegeName());
                                System.out.println("2 userPrivilege.getPrivilegeName(): " + userPrivilege.getPrivilegeName());
                                if (userPrivilege.getPrivilegeName().startsWith(cutPostFix(rolePrivilege.getPrivilegeName()))) {
                                    System.out.println("3 userPrivilege.getPrivilegeName(): " + userPrivilege.getPrivilegeName());
                                    existsInUserRoles = true;
                                    break;
                                }
                            }
                            if (!existsInUserRoles) {
                                if (module.getModuleId() == rolePrivilege.getModuleID().getModuleId()) {
                                    System.out.println("4 rolePrivilege.getPrivilegeName(): " + rolePrivilege.getPrivilegeName());
                                    privilegeListPerModule.add(rolePrivilege);
                                }
                            }
                        }
                        System.out.println("privilegeListPerModule: " + privilegeListPerModule);
                        accessList.add(new AccessControls(privilegeListPerModule, module));
                    }
                } else {
                    for (UserRoleEntity r : roleList) {
                        if (r.getUserRoleName().equalsIgnoreCase(roleBox.getValue())) {
                            privilegeListPerModule = new ArrayList<>();
                            for (PrivilegeEntity rolePrivilege :
                                    r.getPrivileges()) {
                                if (module.getModuleId() == rolePrivilege.getModuleID().getModuleId()) {
                                    privilegeListPerModule.add(rolePrivilege);
                                }
                            }
                            accessList.add(new AccessControls(privilegeListPerModule, module));
                        }
                    }

                }
            }
        }
    }

    private String cutPostFix(String privilegeName) {
        if (privilegeName.endsWith("Super_user")) {
            return privilegeName.replace("Super_user", "");
        }
        if (privilegeName.endsWith("AUP")) {
            return privilegeName.replace("AUP", "");
        }
        if (privilegeName.endsWith("PM")) {
            return privilegeName.replace("PM", "");
        }
        if (privilegeName.endsWith("DH")) {
            return privilegeName.replace("DH", "");
        }
        if (privilegeName.endsWith("LE")) {
            return privilegeName.replace("LE", "");
        }
        return privilegeName;
    }

    public void actionButtonPressed(ActionEvent actionEvent) {
        Object source = actionEvent.getSource();
        if (!(source instanceof Button)) {
            return;
        }
        Button clickedButton = (Button) source;
        switch (clickedButton.getId()) {
            case "apply":
                counter = 0;
                for (AccessControls access :
                        refAccesslist) {
                    updatePrivilege(access);

                }
                for (AccessControls access :
                        managementAccesslist) {
                    updatePrivilege(access);

                }
                for (AccessControls access :
                        taskAccesslist) {
                    updatePrivilege(access);

                }
                for (AccessControls access :
                        timeSheetAccesslist) {
                    updatePrivilege(access);
                }
                for (AccessControls access :
                        reportAccesslist) {
                    updatePrivilege(access);
                }
                fillAccessControls("apply");
                break;
            case "cancel":
                fillAccessControls("cancel");
                break;
            case "close":
                stage.close();
                break;
            case "reset":
                Optional<UserInfoEntity> user = userInfoRepository.findByUserLogin(userLogin);
                if (user.isPresent()) {
                    List<UserPrivilegeEntity> userPrivileges = userPrivilegeRepository.findByUserInfoId(user.get());
                    userPrivilegeRepository.deleteAll(userPrivileges);
                    fillAccessControls("reset");
                }
                break;
        }
    }

    public void updatePrivilege(AccessControls access) {
        if (!idNumber.equals("")) {
            Optional<UserInfoEntity> user = userInfoRepository.findByUserLogin(userLogin);
            if (user.isPresent()) {
                if (counter == 0) {
                    List<UserPrivilegeEntity> userPrivileges = userPrivilegeRepository.findByUserInfoId(user.get());
                    userPrivilegeRepository.deleteAll(userPrivileges);
                    ++counter;
                }
                for (PrivilegeEntity p :
                        access.getPrivilegeList()) {
                    boolean newPrivilege = true;
                    for (PrivilegeEntity pe :
                            rPrivilegeList) {
                        if (p.getPrivilegeName().contains(pe.getPrivilegeName())) {
                            newPrivilege = false;
                            if (p.getAccessTypeId().getAccessTypeId() != pe.getAccessTypeId().getAccessTypeId()) {
                                userPrivilegeRepository.save(new UserPrivilegeEntity(p, user.get()));
                                break;
                            }
                        }
                    }
                    if (newPrivilege) {
                        Optional<PrivilegeEntity> newPrivilegeEntity = privilegeRepository.findByPrivilegeNameAndAccessTypeId(p.getPrivilegeName(), p.getAccessTypeId());
                        if (newPrivilegeEntity.isPresent()) {
                            userPrivilegeRepository.save(new UserPrivilegeEntity(newPrivilegeEntity.get(), user.get()));
                        }

                    }

                }
            }
            Optional<UserRoleEntity> userRole = userRoleRepository.findByUserRoleNameIgnoreCase(roleBox.getValue());
            userRole.ifPresent(userRoleEntity -> userInfoRepository.updateUserRole(userRoleEntity, userLogin));
        } else {
            Optional<UserRoleEntity> userRole = userRoleRepository.findByUserRoleNameIgnoreCase(roleBox.getValue());
            if (userRole.isPresent()) {
                if (counter == 0) {
                    List<RolePrivilegeEntity> rolePrivileges = rolePrivilegeRepository.findByUserRoleId(userRole.get());
                    rolePrivilegeRepository.deleteAll(rolePrivileges);
                    ++counter;
                }

                for (PrivilegeEntity p :
                        access.getPrivilegeList()) {
                    rolePrivilegeRepository.save(new RolePrivilegeEntity(p, userRole.get()));
                }

            }
        }
    }


    private int getAccessTypeId(String accessType) {
        if (accessType.equals("Да")) {
            return 1;
        }
        if (accessType.equals("Ведущий специалист")) {
            return 1;
        }
        if (accessType.equals("Начальник отдела")) {
            return 1;
        }
        if (accessType.equals("Менеджер проекта")) {
            return 1;
        }
        if (accessType.equals("АУП")) {
            return 1;
        }
        if (accessType.equals("Super_user")) {
            return 1;
        }
        if (accessType.equals("Нет")) {
            return 4;
        }
        return 0;
    }

    private int getAccessTypeIdByBoolean(boolean accessType) {
        if (accessType) {
            return 1;
        }
        return 4;
    }

    public class AccessControls {
        private List<PrivilegeEntity> privilegeList;
        private final String name;

        private final ComboBox<String> folderVisibility;
        private final ComboBox<String> prospectVisibility;
        private String defaultProspectValue = "";
        private final ComboBox<String> create;
        private String defaultCreateValue = "";
        private final ComboBox<String> edit;
        private String defaultEditValue = "";
        private final ComboBox<String> delete;
        private String defaultDeleteValue = "";
        private String defaultConfirmValue = "";
        private final ComboBox<String> assign;
        private String defaultAssignValue;
        private final RadioButton yes;
        private final RadioButton no;
        private final ComboBox<String> confirm;

        public AccessControls(List<PrivilegeEntity> pList, ModuleEntity module) {
            privilegeList = pList;
            name = module.getModuleName();
            ToggleGroup group = new ToggleGroup();
            yes = new RadioButton();
            no = new RadioButton();
            yes.setToggleGroup(group);
            no.setToggleGroup(group);
            folderVisibility = new ComboBox<>(availableValues);
            prospectVisibility = new ComboBox<>(availableValues);
            create = new ComboBox<>(availableValues);
            edit = new ComboBox<>(availableValues);
            delete = new ComboBox<>(availableValues);
            assign = new ComboBox<>(availableValues);
            // confirm = new ComboBox<>(availableValues);
            if (idNumber.equals("")) {
                confirm = new ComboBox<>(availableValues);
            } else {
                if (module.getModuleName().equals("Табель")) {
                    confirm = new ComboBox<>(availableValuesForConfirm);
                } else if (module.getModuleName().equals("Заявки")) {
                    confirm = new ComboBox<>(availableValuesForRequestConfirm);
                } else {
                    confirm = new ComboBox<>(availableValues);
                }
            }
            for (PrivilegeEntity privilege :
                    pList) {
                if (privilege.getPrivilegeName().startsWith("report")) {
                    yes.setSelected(getAccessTypeBooleanValue(privilege.getAccessTypeId().getAccessTypeId()));
                    no.setSelected(!getAccessTypeBooleanValue(privilege.getAccessTypeId().getAccessTypeId()));
                }
                if (privilege.getPrivilegeName().startsWith("confirm")) {
                    if (idNumber.equals("")) {
                        System.out.println("5 privilege.getPrivilegeName(): " + privilege.getPrivilegeName());
                        confirm.setValue(getAccessTypeValue(privilege.getAccessTypeId().getAccessTypeId()));
                    } else {
                        System.out.println("6 privilege.getPrivilegeName(): " + privilege.getPrivilegeName());
                        confirm.setValue(getAccessTypeValueByRole(privilege));
                    }
                    defaultConfirmValue = confirm.getValue();
                    System.out.println("defaultConfirmValue: " + defaultConfirmValue);

                }
                if (privilege.getPrivilegeName().startsWith("read")) {
                    folderVisibility.setValue(getAccessTypeValue(privilege.getAccessTypeId().getAccessTypeId()));
                    if (folderVisibility.getValue().equals("Нет")) {
                        prospectVisibility.setValue(folderVisibility.getValue());
                        prospectVisibility.setDisable(true);
                        edit.setValue(folderVisibility.getValue());
                        edit.setDisable(true);
                        delete.setValue(folderVisibility.getValue());
                        delete.setDisable(true);
                        assign.setValue(folderVisibility.getValue());
                        assign.setDisable(true);
                        confirm.setValue(folderVisibility.getValue());
                        confirm.setDisable(true);

                    }
                }
                if (privilege.getPrivilegeName().startsWith("view")) {
                    prospectVisibility.setValue(getAccessTypeValue(privilege.getAccessTypeId().getAccessTypeId()));
                    defaultProspectValue = prospectVisibility.getValue();
                    if (privilege.getPrivilegeName().contains("Request")) {
                        if (prospectVisibility.getValue().equals("Нет")) {
                            confirm.setDisable(true);
                        } else {
                            confirm.setDisable(false);
                        }
                    }
                }
                if (privilege.getPrivilegeName().startsWith("create")) {
                    create.setValue(getAccessTypeValue(privilege.getAccessTypeId().getAccessTypeId()));
                    defaultCreateValue = create.getValue();
                }
                if (privilege.getPrivilegeName().startsWith("edit")) {
                    edit.setValue(getAccessTypeValue(privilege.getAccessTypeId().getAccessTypeId()));
                    defaultEditValue = edit.getValue();
                }
                if (privilege.getPrivilegeName().startsWith("delete")) {
                    delete.setValue(getAccessTypeValue(privilege.getAccessTypeId().getAccessTypeId()));
                    defaultDeleteValue = delete.getValue();
                }

                if (privilege.getPrivilegeName().startsWith("assign")) {
                    assign.setValue(getAccessTypeValue(privilege.getAccessTypeId().getAccessTypeId()));
                    defaultAssignValue = assign.getValue();
                }
            }

            if (!yes.isSelected() && !no.isSelected() && module.getAccessSectionId().getAccessSectionId() == 4) {
                no.setSelected(true);
                saveAbsentPrivilege("report", module, 4);
            }
            if (folderVisibility.getValue() == null && (module.getAccessSectionId().getAccessSectionId() != 4)) {
                folderVisibility.setValue("Нет");
                saveAbsentPrivilege("read", module, 4);

                prospectVisibility.setValue(folderVisibility.getValue());
                prospectVisibility.setDisable(true);
                defaultProspectValue = prospectVisibility.getValue();
                saveAbsentPrivilege("view", module, 4);

                edit.setValue(folderVisibility.getValue());
                edit.setDisable(true);
                defaultEditValue = edit.getValue();
                saveAbsentPrivilege("edit", module, 4);

                delete.setValue(folderVisibility.getValue());
                delete.setDisable(true);
                defaultDeleteValue = delete.getValue();
                saveAbsentPrivilege("delete", module, 4);

                assign.setValue(folderVisibility.getValue());
                assign.setDisable(true);
                defaultAssignValue = assign.getValue();
                saveAbsentPrivilege("assign", module, 4);

                confirm.setValue(folderVisibility.getValue());
                confirm.setDisable(true);
                defaultAssignValue = assign.getValue();
                saveAbsentPrivilege("confirm", module, 4);
            }

            if (prospectVisibility.getValue() == null && (module.getAccessSectionId().getAccessSectionId() != 4)) {
                prospectVisibility.setValue("Нет");
                defaultProspectValue = prospectVisibility.getValue();
                saveAbsentPrivilege("view", module, 4);
            }
            if (create.getValue() == null && (module.getAccessSectionId().getAccessSectionId() != 4)) {
                create.setValue("Нет");
                defaultCreateValue = create.getValue();
                saveAbsentPrivilege("create", module, 4);
            }
            if (edit.getValue() == null && (module.getAccessSectionId().getAccessSectionId() != 4)) {
                edit.setValue("Нет");
                defaultEditValue = edit.getValue();
                saveAbsentPrivilege("edit", module, 4);
            }
            if (delete.getValue() == null && (module.getAccessSectionId().getAccessSectionId() != 4)) {
                delete.setValue("Нет");
                defaultDeleteValue = delete.getValue();
                saveAbsentPrivilege("delete", module, 4);
            }
            if (assign.getValue() == null && (module.getAccessSectionId().getAccessSectionId() != 4)) {
                assign.setValue("Нет");
                defaultAssignValue = assign.getValue();
                saveAbsentPrivilege("assign", module, 4);
            }
            if (confirm.getValue() == null && (module.getAccessSectionId().getAccessSectionId() != 4)) {
                confirm.setValue("Нет");
                defaultConfirmValue = confirm.getValue();
                saveAbsentPrivilege("confirm", module, 4);

            }
            confirm.setVisible(false);
            assign.setVisible(false);
            if (FxmlViewAccessController.getTranslatedValue(module.getModuleName()).equals("TimeSheet")) {
                create.setVisible(false);
                delete.setVisible(false);
            }
            if (FxmlViewAccessController.getTranslatedValue(module.getModuleName()).equals("Customer")) {
                prospectVisibility.setVisible(false);
            }
            if (FxmlViewAccessController.getTranslatedValue(module.getModuleName()).equals("TimeSheet") &&
                    (roleBox.getValue().equals("Ведущий специалист") ||
                            roleBox.getValue().equals("Менеджер проекта") ||
                            roleBox.getValue().equals("Начальник отдела") ||
                            roleBox.getValue().equals("Super_user") || !idNumber.equals(""))) {
                confirm.setVisible(true);
            }
            if (FxmlViewAccessController.getTranslatedValue(module.getModuleName()).equals("Request") &&
                    (roleBox.getValue().equals("АУП") ||
                            roleBox.getValue().equals("Менеджер проекта") ||
                            roleBox.getValue().equals("Super_user") || !idNumber.equals(""))) {
                confirm.setVisible(true);
            }
            if (FxmlViewAccessController.getTranslatedValue(module.getModuleName()).equals("Project") ||
                    FxmlViewAccessController.getTranslatedValue(module.getModuleName()).equals("Request") ||
                    FxmlViewAccessController.getTranslatedValue(module.getModuleName()).equals("Employee") ||
                    FxmlViewAccessController.getTranslatedValue(module.getModuleName()).equals("Task")) {
                assign.setVisible(true);
            }
            if (FxmlViewAccessController.getTranslatedValue(module.getModuleName()).equals("Project") ||
                    FxmlViewAccessController.getTranslatedValue(module.getModuleName()).equals("Site")) {
                prospectVisibility.setVisible(false);
            }
            folderVisibility.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
                if (!newValue.equals(oldValue)) {
                    folderVisibility.setValue(newValue);
                    if (newValue.equals("Нет")) {
                        prospectVisibility.setValue(newValue);
                        prospectVisibility.setDisable(true);
                        edit.setValue(newValue);
                        edit.setDisable(true);
                        delete.setValue(newValue);
                        delete.setDisable(true);
                        assign.setValue(newValue);
                        assign.setDisable(true);
                        if (FxmlViewAccessController.getTranslatedValue(module.getModuleName()).equals("TimeSheet")) {
                            confirm.setValue(newValue);
                            confirm.setDisable(true);
                        }

                    } else {
                        prospectVisibility.setValue(defaultProspectValue);
                        prospectVisibility.setDisable(false);
                        edit.setValue(defaultEditValue);
                        edit.setDisable(false);
                        delete.setValue(defaultDeleteValue);
                        delete.setDisable(false);
                        assign.setValue(defaultAssignValue);
                        assign.setDisable(false);
                        if (FxmlViewAccessController.getTranslatedValue(module.getModuleName()).equals("TimeSheet")) {
                            confirm.setValue(defaultAssignValue);
                            confirm.setDisable(false);
                        }
                    }

                    getPrivilege("read", module, getAccessTypeId(newValue));
                    System.out.println(oldValue + " " + newValue);
                }
            });
            prospectVisibility.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
                if (!newValue.equals(oldValue)) {
                    if (FxmlViewAccessController.getTranslatedValue(module.getModuleName()).equals("Request")) {
                        if (prospectVisibility.getValue().equals("Нет")) {
                            confirm.setDisable(true);
                        } else {
                            confirm.setDisable(false);
                        }
                    }
                    prospectVisibility.setValue(newValue);
                    getPrivilege("view", module, getAccessTypeId(newValue));
                    System.out.println(oldValue + " " + newValue);
                }
            });

            create.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
                if (!newValue.equals(oldValue)) {
                    create.setValue(newValue);
                    getPrivilege("create", module, getAccessTypeId(newValue));
                    System.out.println(oldValue + " " + newValue);
                }
            });
            edit.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
                if (!newValue.equals(oldValue)) {
                    edit.setValue(newValue);
                    getPrivilege("edit", module, getAccessTypeId(newValue));
                    System.out.println(oldValue + " " + newValue);
                }
            });
            delete.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
                if (!newValue.equals(oldValue)) {
                    delete.setValue(newValue);
                    getPrivilege("delete", module, getAccessTypeId(newValue));
                    System.out.println(oldValue + " " + newValue);
                }
            });
            assign.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
                if (!newValue.equals(oldValue)) {
                    assign.setValue(newValue);
                    getPrivilege("assign", module, getAccessTypeId(newValue));
                    System.out.println(oldValue + " " + newValue);
                }
            });
            confirm.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
                if (!newValue.equals(oldValue)) {
                    confirm.setValue(newValue);
                    getPrivilege("confirm", module, getAccessTypeId(newValue));
                    System.out.println(oldValue + " " + newValue);
                }
            });

            yes.selectedProperty().addListener(observable -> {
                if (yes.isSelected()) {
                    getPrivilege("report", module, getAccessTypeIdByBoolean(true));
                    System.out.println("Да");
                } else {
                    System.out.println("Нет");
                }
            });
            no.selectedProperty().addListener(observable -> {
                if (no.isSelected()) {
                    getPrivilege("report", module, getAccessTypeIdByBoolean(false));
                    System.out.println("Нет");
                } else {
                    System.out.println("Да");
                }
            });
        }


        private void getPrivilege(String prefix, ModuleEntity module, int at) {
            String privilegeNameWithOutPostFix = prefix + FxmlViewAccessController.getTranslatedValue(module.getModuleName());
            String privilegeName = prefix + FxmlViewAccessController.getTranslatedValue(module.getModuleName()) + getPostFix(prefix, FxmlViewAccessController.getTranslatedValue(module.getModuleName()));
            AccessTypeEntity accessType = accessTypeList.get(at);
            Optional<PrivilegeEntity> privilegeEntity = privilegeRepository.findByPrivilegeNameAndAccessTypeId(privilegeName, accessType);

            if (!privilegeEntity.isPresent()) {
                privilegeRepository.save(new PrivilegeEntity(privilegeName, accessType, module));
                privilegeEntity = privilegeRepository.findByPrivilegeNameAndAccessTypeId(privilegeName, accessType);

            }
            if (privilegeEntity.isPresent()) {
                privilegeList = privilegeList.stream().filter(v -> !v.getPrivilegeName().contains(privilegeNameWithOutPostFix)).collect(Collectors.toList());
                privilegeList.add(privilegeEntity.get());
            }
        }

        private void saveAbsentPrivilege(String prefix, ModuleEntity module, int at) {
            String privilegeNameWithOutPostFix = prefix + FxmlViewAccessController.getTranslatedValue(module.getModuleName());
            String privilegeName = prefix + FxmlViewAccessController.getTranslatedValue(module.getModuleName()) + getPostFix(prefix, FxmlViewAccessController.getTranslatedValue(module.getModuleName()));

            Optional<PrivilegeEntity> privilegeEntity = privilegeRepository.findByPrivilegeNameAndAccessTypeId(privilegeName, accessTypeList.get(4));
            if (!privilegeEntity.isPresent()) {
                privilegeRepository.save(new PrivilegeEntity(privilegeName, accessTypeList.get(4), module));
                privilegeEntity = privilegeRepository.findByPrivilegeNameAndAccessTypeId(privilegeName, accessTypeList.get(4));

            }
            if (privilegeEntity.isPresent()) {
                privilegeList = privilegeList.stream().filter(v -> !v.getPrivilegeName().equals(privilegeNameWithOutPostFix)).collect(Collectors.toList());
                privilegeList.add(privilegeEntity.get());
            }
            privilegeEntity = privilegeRepository.findByPrivilegeNameAndAccessTypeId(privilegeName, accessTypeList.get(1));
            if (!privilegeEntity.isPresent()) {
                privilegeRepository.save(new PrivilegeEntity(privilegeName, accessTypeList.get(1), module));
            }

        }

        private String getPostFix(String prefix, CharSequence module) {
            if (prefix.equals("confirm") && module.equals("TimeSheet")) {
                if (idNumber.equals("")) {
                    if (roleBox.getValue().equals("Ведущий специалист")) {
                        return "LE";
                    }
                    if (roleBox.getValue().equals("Начальник отдела")) {
                        return "DH";
                    }
                    if (roleBox.getValue().equals("Менеджер проекта")) {
                        return "PM";
                    }
                    if (roleBox.getValue().equals("Super_user")) {
                        return "Super_user";
                    }
                }
                if (!idNumber.equals("") && !confirm.getValue().equals("Нет")) {
                    if (confirm.getValue().equals("Ведущий специалист")) {
                        return "LE";
                    }
                    if (confirm.getValue().equals("Начальник отдела")) {
                        return "DH";
                    }
                    if (confirm.getValue().equals("Менеджер проекта")) {
                        return "PM";
                    }
                    if (confirm.getValue().equals("Super_user")) {
                        return "Super_user";
                    }
                    return "";
                }
            }
            if (prefix.equals("confirm") && module.equals("Request")) {
                if (idNumber.equals("")) {
                    if (roleBox.getValue().equals("АУП")) {
                        return "AUP";
                    }
                    if (roleBox.getValue().equals("Менеджер проекта")) {
                        return "PM";
                    }
                    if (roleBox.getValue().equals("Super_user")) {
                        return "Super_user";
                    }
                }
                if (!idNumber.equals("") && !confirm.getValue().equals("Нет")) {
                    if (confirm.getValue().equals("АУП")) {
                        return "AUP";
                    }
                    if (confirm.getValue().equals("Менеджер проекта")) {
                        return "PM";
                    }
                    if (confirm.getValue().equals("Super_user")) {
                        return "Super_user";
                    }
                    return "";
                }
            }
            return "";
        }


        private String getAccessTypeValue(int accessTypeId) {
            if (accessTypeId == 1) {
                return "Да";
            }
            if (accessTypeId == 4) {
                return "Нет";

            }
            return "Undefined";
        }

        private String getAccessTypeValueByRole(PrivilegeEntity privilege) {
            if (privilege.getAccessTypeId().getAccessTypeId() == 1) {
                if (privilege.getPrivilegeName().endsWith("LE")) {
                    return "Ведущий специалист";
                }
                if (privilege.getPrivilegeName().endsWith("DH")) {
                    return "Начальник отдела";
                }
                if (privilege.getPrivilegeName().endsWith("PM")) {
                    return "Менеджер проекта";
                }
                if (privilege.getPrivilegeName().endsWith("Super_user")) {
                    return "Super_user";
                }
                if (privilege.getPrivilegeName().endsWith("AUP")) {
                    return "АУП";
                }
            }
            if (privilege.getAccessTypeId().getAccessTypeId() == 4) {
                return "Нет";
            }
            return "Undefined";
        }

        private boolean getAccessTypeBooleanValue(int accessTypeId) {
            return accessTypeId == 1;
        }

        public String getName() {
            return name;
        }

        public ComboBox<String> getFolderVisibility() {
            return folderVisibility;
        }

        public ComboBox<String> getProspectVisibility() {
            return prospectVisibility;
        }

        public ComboBox<String> getCreate() {
            return create;
        }

        public ComboBox<String> getEdit() {
            return edit;
        }

        public ComboBox<String> getDelete() {
            return delete;
        }

        public ComboBox<String> getAssign() {
            return assign;
        }

        public List<PrivilegeEntity> getPrivilegeList() {
            return privilegeList;
        }


        public RadioButton getYes() {
            return yes;
        }

        public RadioButton getNo() {
            return no;
        }

        public ComboBox<String> getConfirm() {
            return confirm;
        }

    }

}