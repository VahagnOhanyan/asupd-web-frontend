/*
 * Copyright (c) 2008-2022
 * LANIT
 * All rights reserved.
 *
 * This product and related documentation are protected by copyright and
 * distributed under licenses restricting its use, copying, distribution, and
 * decompilation. No part of this product or related documentation may be
 * reproduced in any form by any means without prior written authorization of
 * LANIT and its licensors, if any.
 *
 * $
 */
package motyrev.controllers;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import motyrev.code.DBconnection;
import motyrev.code.custom.CheckBoxCell;
import motyrev.domain.*;
import motyrev.repo.*;
import net.rgielen.fxweaver.core.FxmlView;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.*;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static motyrev.controllers.AlertController.AlertType.INFO;

/**
 * todo Document type ExportToExcelController
 */
@Slf4j
@RequiredArgsConstructor
@Component
@FxmlView("exportRightsToExcel.fxml")
public class ExportRightsToExcelController implements Controller {

    private final PrivilegeRepository privilegeRepository;
    private final ModuleRepository moduleRepository;
    private final UserInfoRepository userInfoRepository;
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final AccessTypeRepository accessTypeRepository;
    private final AccessSectionRepository accessSectionRepository;
    private final RolePrivilegeRepository rolePrivilegeRepository;
    private final AlertController alertController;
    private final UserPrivilegeRepository userPrivilegeRepository;

    @FXML
    public ComboBox<String> monthYear;
    @FXML
    public Label pgBarLabel;
    @FXML
    public ProgressBar pgBar;

    @FXML
    public Button exportRightsToExcelButton;
    @FXML
    public RadioButton byRoles;
    @FXML
    public RadioButton byUser;
    @FXML
    public TableView<Item> tableView;
    @FXML
    public Button exportRights;
    FileOutputStream fileOut = null;
    private String filePath;
    String path = System.getProperty("user.home") + File.separator + "Documents" + File.separator;
    SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");
    private int rowCounter = 0;
    private Stage stage;
    @FXML
    public AnchorPane anchorPane;
    InputStream inp = null;
    Workbook wb = null;
    private String idNumber;
    private ObservableList<Item> source;

    @FXML
    private void initialize() {

        stage = new Stage();
        stage.setTitle("Выгрузка прав доступа");
        stage.setScene(new Scene(anchorPane));
        stage.setMinHeight(100);
        stage.setMinWidth(100);
        stage.setResizable(true);
        stage.initModality(Modality.WINDOW_MODAL);
        List<UserRoleEntity> allRoles = userRoleRepository.findAll();
        List<UserEntity> allUsers = userRepository.findAll();
        byRoles.selectedProperty().addListener(observable -> {
            if (byRoles.isSelected()) {
                List<Item> roles = allRoles.stream().map(v -> new Item(v.getUserRoleName())).sorted().collect(Collectors.toList());
                fillTable(FXCollections.observableArrayList(roles));
            }
        });

        byUser.selectedProperty().addListener(observable -> {
            if (byUser.isSelected()) {
                List<Item> users = allUsers.stream().map(v -> new Item(v.getUserFullname())).sorted().collect(Collectors.toList());
                fillTable(FXCollections.observableArrayList(users));
            }
        });
    }

    private void fillTable(ObservableList<Item> source) {
        this.source = source;
        formClear();
        for (Item item : source) {
            item.selectedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
                System.out.println(item.getName() + " selected: " + newValue);
                exportRights.setDisable(!item.isSelected());
            });
        }
        TableColumn<Item, String> col = new TableColumn<>("");
        col.setPrefWidth(400);
        TableColumn<Item, Boolean> col2 = new TableColumn<>("");
        col2.setPrefWidth(60);
        CheckBox checkBox = new CheckBox("");
        checkBox.setOnAction(event -> {
            for (Item item : source) {
                item.selected.set(checkBox.isSelected());
            }
        });
        exportRights.setDisable(!checkBox.isSelected());
        col2.setGraphic(checkBox);
        tableView.getColumns().addAll(col, col2);
        col.setCellValueFactory(v -> new SimpleStringProperty(v.getValue().getName()));
        col2.setCellValueFactory(v -> v.getValue().selectedProperty());
        col2.setEditable(true);
        tableView.setEditable(true);
        col2.setCellFactory(CheckBoxTableCell.forTableColumn(col2));
        col.setCellFactory(TextFieldTableCell.forTableColumn());
        tableView.setItems(FXCollections.observableArrayList(source));


    }

    public void show(ArrayList<Object> history, int backCount, String title, String idNumber) {
        this.idNumber = idNumber;
        if (history != null) {
            history.add(history.size() - backCount + 1, this);
        }
        addData();
        //stage.setTitle(title);
        stage.show();
    }

    @Override
    public void showThis() {
        stage.showAndWait();
    }

    public void exportRightsToExcel() {
        Thread.setDefaultUncaughtExceptionHandler(new UncaughtExceptionController());
        rowCounter = 0;
        try {
            inp = Objects.requireNonNull(this.getClass().getResource("/templates/employeesRights.xls")).openStream();
            wb = WorkbookFactory.create(inp);
        } catch (IOException e) {
            log.error(e.getMessage());
            e.printStackTrace();
        }
        Sheet sheet = wb.getSheetAt(0);
        wb.setSheetName(0, "Права доступа");

        List<UserRoleEntity> roleEntities = userRoleRepository.findAll();
        if (byRoles.isSelected()) {
            List<String> selectedRolesName = source.stream().filter(Item::isSelected).map(Item::getName).collect(Collectors.toList());
            roleEntities = roleEntities.stream().filter(v -> selectedRolesName.contains(v.getUserRoleName())).collect(Collectors.toList());
        }
        List<RolePrivilegeEntity> rolePrivilegeEntities = rolePrivilegeRepository.findAll();

        for (UserRoleEntity roleEntity : roleEntities) {

            String role = roleEntity.getUserRoleName();
            if (byUser.isSelected()) {
                List<UserEntity> all = userRepository.findAll();
                List<String> selectedUsersName = source.stream().filter(Item::isSelected).map(Item::getName).collect(Collectors.toList());
                List<UserEntity> selectedUsers = all.stream().filter(v -> selectedUsersName.contains(v.getUserFullname())).collect(Collectors.toList());
                List<UserEntity> roleUsers = selectedUsers.stream().filter(u -> u.getUserInfoId().getUserRoleId().getUserRoleName().equals(role)).collect(Collectors.toList());
                if (!roleUsers.isEmpty()) {
                    Row roleRow = sheet.createRow(rowCounter);
                    roleRow.createCell(0).setCellValue(role);
                    sheet.autoSizeColumn(0);

                } else {
                    continue;
                }
                for (UserEntity userEntity : roleUsers) {
                    rowCounter++;
                    rowCounter++;
                    Row userRow = sheet.createRow(rowCounter);
                    userRow.createCell(0).setCellValue(userEntity.getUserFullname());
                    sheet.autoSizeColumn(0);
                    List<UserPrivilegeEntity> userPrvlg = userPrivilegeRepository.findByUserInfoId(userEntity.getUserInfoId());
                    List<RolePrivilegeEntity> rolePrvlg = rolePrivilegeRepository.findByUserRoleId(userEntity.getUserInfoId().getUserRoleId());
                    List<PrivilegeEntity> privileges = userPrvlg.stream().map(UserPrivilegeEntity::getPrivilegeId).collect(Collectors.toList());
                    final List<PrivilegeEntity> userPrivileges = privileges;
                    List<PrivilegeEntity> rolePrivileges = rolePrvlg.stream().map(RolePrivilegeEntity::getPrivilegeId).collect(Collectors.toList());
                    if (!privileges.isEmpty()) {
                        List<PrivilegeEntity> rP = rolePrivileges.stream().filter(v -> userPrivileges.stream().map(PrivilegeEntity::getPrivilegeName).collect(Collectors.toList()).contains(v.getPrivilegeName())).collect(Collectors.toList());
                        privileges.addAll(rP);
                    } else {
                        privileges = rolePrivileges;
                    }

                    fillExcellByRights("Справочники", privileges, sheet);
                    fillExcellByRights("Менеджмент", privileges, sheet);
                    fillExcellByRights("Задачи", privileges, sheet);
                    fillExcellByRights("Табель", privileges, sheet);
                    fillExcellByRights("Отчёты", privileges, sheet);
                }
            } else if (byRoles.isSelected()) {
                List<RolePrivilegeEntity> rolePrvlg = rolePrivilegeEntities.stream().filter(u -> u.getUserRoleId().getUserRoleId() == roleEntity.getUserRoleId()).collect(Collectors.toList());
                List<PrivilegeEntity> privileges = rolePrvlg.stream().map(RolePrivilegeEntity::getPrivilegeId).collect(Collectors.toList());
                Row roleRow = sheet.createRow(rowCounter);
                roleRow.createCell(0).setCellValue(role);
                sheet.autoSizeColumn(0);
                fillExcellByRights("Справочники", privileges, sheet);
                fillExcellByRights("Менеджмент", privileges, sheet);
                fillExcellByRights("Задачи", privileges, sheet);
                fillExcellByRights("Табель", privileges, sheet);
                fillExcellByRights("Отчёты", privileges, sheet);
            }
            rowCounter++;
            rowCounter++;
        }
        try {
            if (byUser.isSelected()) {
                filePath = path + "Права_доступа_по_сотрудникам_" + sdf2.format(new Date()) + ".xls";
            } else if (byRoles.isSelected()) {
                filePath = path + "Права_доступа_по_ролям_" + sdf2.format(new Date()) + ".xls";
            }
            fileOut = new FileOutputStream(filePath);
            wb.write(fileOut);
            setAlertStage(null, null, "Файл успешно выгружен", INFO, null);

            Desktop desktop = null;
            if (Desktop.isDesktopSupported()) {
                desktop = Desktop.getDesktop();
            }

            if (desktop != null) {
                desktop.open(new File(filePath));
            } else {
                String os = System.getProperty("os.name").toLowerCase();
                if (os.contains("mac")) {
                    System.setProperty("java.awt.headless", "false");
                    Runtime.getRuntime().exec("open " + filePath);
                } else if (os.contains("win")) {
                    Runtime.getRuntime().exec("cmd /c start " + filePath);
                } else {
                    // For Unix or Linux, you can use the 'xdg-open' command
                    Runtime.getRuntime().exec("xdg-open " + filePath);
                }
            }


        } catch (Exception ex) {
            ex.printStackTrace();
        } finally {
            try {
                fileOut.close();
                wb.close();
                inp.close();
                fileOut.close();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }


    }

    private void fillExcellByRights(String subject, List<PrivilegeEntity> privilegeEntities, Sheet sheet) {
        int type = 0;
        if (subject.equals("Справочники") ||
                subject.equals("Менеджмент") ||
                subject.equals("Задачи") ||
                subject.equals("Табель")) {
            type = 1;
        } else if (subject.equals("Отчёты")) {
            type = 2;
        }
        rowCounter++;
        rowCounter++;


        Row rowHead = sheet.createRow(rowCounter);
        rowHead.createCell(1).setCellValue(subject);
        sheet.autoSizeColumn(1);
        fillHeadRow(type, rowHead, sheet);

        Optional<AccessSectionEntity> sectionName = accessSectionRepository.findByAccessSectionName(subject);

        if (sectionName.isPresent()) {
            List<ModuleEntity> moduleList = moduleRepository.findByAccessSectionId(sectionName.get());
            for (int i = 0; i < moduleList.size(); i++) {
                rowCounter++;
                Row row = sheet.createRow(rowCounter);
                String module = moduleList.get(i).getModuleName();
                row.createCell(1).setCellValue(module);
                sheet.autoSizeColumn(1);
                List<PrivilegeEntity> modulePrivilegeEntities = privilegeEntities.stream().filter(v -> v.getPrivilegeName().contains(FxmlViewAccessController.getTranslatedValue(module))).collect(Collectors.toList());
                for (PrivilegeEntity modulePrivilegeEntity : modulePrivilegeEntities) {
                    String res = modulePrivilegeEntity.getAccessTypeId().getAccessTypeId() == 1 ? "Да" : "Нет";
                    if (type == 1) {
                        if (modulePrivilegeEntity.getPrivilegeName().startsWith("read")) {
                            row.createCell(2).setCellValue(res);
                            sheet.autoSizeColumn(2);
                        }
                        if (modulePrivilegeEntity.getPrivilegeName().startsWith("view")) {
                            row.createCell(3).setCellValue(res);
                            sheet.autoSizeColumn(3);
                        }
                        if (modulePrivilegeEntity.getPrivilegeName().startsWith("create")) {
                            row.createCell(4).setCellValue(res);
                            sheet.autoSizeColumn(4);
                        }
                        if (modulePrivilegeEntity.getPrivilegeName().startsWith("edit")) {
                            row.createCell(5).setCellValue(res);
                            sheet.autoSizeColumn(5);
                        }
                        if (modulePrivilegeEntity.getPrivilegeName().startsWith("delete")) {
                            row.createCell(6).setCellValue(res);
                            sheet.autoSizeColumn(6);
                        }
                        if (modulePrivilegeEntity.getPrivilegeName().startsWith("assign")) {
                            row.createCell(7).setCellValue(res);
                            sheet.autoSizeColumn(7);
                        }
                        if (modulePrivilegeEntity.getPrivilegeName().startsWith("confirm")) {
                            row.createCell(8).setCellValue(res);
                            sheet.autoSizeColumn(8);
                        }
                    } else {
                        if (modulePrivilegeEntity.getPrivilegeName().startsWith("report")) {
                            row.createCell(2).setCellValue(res);
                            sheet.autoSizeColumn(2);
                        }
                    }
                }

            }

        }

    }

    private void fillHeadRow(int type, Row rowHead, Sheet sheet) {
        if (type == 1) {
            rowHead.createCell(2).setCellValue("Видимость папки");
            rowHead.createCell(3).setCellValue("Видимость перспективы");
            rowHead.createCell(4).setCellValue("Создание");
            rowHead.createCell(5).setCellValue("Редакирование");
            rowHead.createCell(6).setCellValue("Удаление");
            rowHead.createCell(7).setCellValue("Назначение");
            rowHead.createCell(8).setCellValue("Согласование");
            sheet.autoSizeColumn(2);
            sheet.autoSizeColumn(3);
            sheet.autoSizeColumn(4);
            sheet.autoSizeColumn(5);
            sheet.autoSizeColumn(6);
            sheet.autoSizeColumn(7);
            sheet.autoSizeColumn(8);


        }
    }

    private void setAlertStage(String title, String header, String content, AlertController.AlertType type, GridPane expContent) {
        alertController.show(title, header, content, type, expContent);
    }

    public void actionClose(ActionEvent actionEvent) {
        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.hide();
        formClear();
    }

    public void addData() {

    }

    private void formClear() {
        tableView.getColumns().clear();
        tableView.getItems().clear();
    }

    public class Item implements Comparable<Item> {
        private final javafx.beans.property.SimpleBooleanProperty selected;


        private final String name;

        public Item(String name) {
            this.selected = new javafx.beans.property.SimpleBooleanProperty(false);
            this.name = name;
        }

        public javafx.beans.property.BooleanProperty selectedProperty() {
            return selected;
        }

        public boolean isSelected() {
            return selected.get();
        }

        public String getName() {
            return name;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Item)) return false;
            Item item = (Item) o;
            return Objects.equals(name, item.name);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(name);
        }


        @Override
        public int compareTo(Item o) {
            return this.name.compareTo(o.name);
        }
    }
}
