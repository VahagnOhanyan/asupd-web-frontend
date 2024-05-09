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
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import motyrev.domain.*;
import motyrev.objects.TimeSheet;
import motyrev.repo.*;
import net.rgielen.fxweaver.core.FxmlView;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.*;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.summingDouble;

/**
 * todo Document type ExportToExcelController
 */
@RequiredArgsConstructor
@Component
@FxmlView("exportCommentsToExcel.fxml")
public class ExportCommentsToExcelController implements Controller {

    private final StageRepository stageRepository;
    private final DailyWorkRepository dailyWorkRepository;
    private final StageDailyRepository stageDailyRepository;
    @FXML
    public TableView<Item> tableView;
    @FXML
    public Button exportComments;
    FileOutputStream fileOut = null;
    private String filePath;
    String path = System.getProperty("user.home") + File.separator + "Documents" + File.separator;
    SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");
    SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM");
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy.MM.dd HH:mm:ss");
    SimpleDateFormat sdf3 = new SimpleDateFormat("dd");
    private int rowCounter = 3;
    private Stage stage;
    @FXML
    public AnchorPane anchorPane;
    InputStream inp = null;
    Workbook wb = null;
    private String idNumber;
    private ObservableList<Item> source;
    private GregorianCalendar date;
    private String user;
    private final TaskRepository taskRepository;
    private final StageNoteRepository stageNoteRepository;
    private final UserRepository userRepository;
    UserEntity userEntity;
    private Row row;
    private Sheet sheet;
    private final UserStageDailyRepository userStageDailyRepository;
    private final UserStageRepository userStageRepository;
    private final UserStageNoteRepository userStageNoteRepository;
    private final UserStageTypeRepository userStageTypeRepository;

    @FXML
    private void initialize() {

        stage = new Stage();
        stage.setTitle("Выгрузка комментариев");
        stage.setScene(new Scene(anchorPane));
        stage.setMinHeight(100);
        stage.setMinWidth(100);
        stage.setResizable(true);
        stage.initModality(Modality.WINDOW_MODAL);

    }

    public void show(ArrayList<Object> history, int backCount, String user, GregorianCalendar date, ObservableList<TimeSheet> timesheetlist) {
        this.date = date;
        System.out.println("date: " + date);
        this.user = user.substring(0, user.indexOf(","));
        Optional<UserEntity> userEntityOpt = userRepository.findByUserIdNumber(this.user);
        userEntityOpt.ifPresent(entity -> userEntity = entity);
        System.out.println("user: " + this.user);
        if (history != null) {
            history.add(history.size() - backCount + 1, this);
        }
        List<String> tasks = timesheetlist.stream().map(TimeSheet::getWork_num).filter(workNum -> !workNum.equals("Не проектная")).filter(workNum -> !workNum.isEmpty()).collect(Collectors.toList());
        List<String> tasksNonProject = timesheetlist.stream().filter(v -> v.getWork_num().equals("Не проектная")).map(v -> v.getWork_num() + ":" + v.getWork_stage()).filter(workNum -> !workNum.isEmpty()).collect(Collectors.toList());
        addData(tasks, tasksNonProject);
        stage.show();
    }

    private void addData(List<String> tasks, List<String> tasksNonProject) {
        List<Item> taskItems = new ArrayList<>();
        for (String task : tasks) {
            String taskName = "";
            Optional<TaskEntity> taskEntity = taskRepository.findByTaskNumber(task);
            if (taskEntity.isPresent()) {
                taskName = taskEntity.get().getTaskName();
                taskItems.add(new Item(task, taskName));
            }
        }
        for (String task : tasksNonProject) {

            taskItems.add(new Item(task.substring(0, task.indexOf(":")), task.substring(task.indexOf(":") + 1)));

        }
        fillTable(FXCollections.observableArrayList(taskItems));
    }

    @Override
    public void showThis() {
        stage.showAndWait();
    }

    private void fillTable(ObservableList<Item> source) {
        this.source = source;
        formClear();
        for (Item item : source) {
            item.selectedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
                System.out.println(item.getName() + " selected: " + newValue);
                exportComments.setDisable(!item.isSelected());
            });

        }
        TableColumn<Item, String> col = new TableColumn<>("Задача");
        col.setPrefWidth(250);
        TableColumn<Item, String> col2 = new TableColumn<>("Детали");
        col2.setPrefWidth(150);
        TableColumn<Item, Boolean> col3 = new TableColumn<>("");
        col3.setPrefWidth(60);
        CheckBox checkBox = new CheckBox("");
        checkBox.setOnAction(event -> {
            for (Item item : source) {
                item.selected.set(checkBox.isSelected());
            }
            exportComments.setDisable(!checkBox.isSelected());
        });

        col3.setGraphic(checkBox);
        tableView.getColumns().addAll(col, col2, col3);
        col.setCellValueFactory(v -> new SimpleStringProperty(v.getValue().getName()));
        col2.setCellValueFactory(v -> new SimpleStringProperty(v.getValue().getDetails()));
        col3.setCellValueFactory(v -> v.getValue().selectedProperty());
        col3.setEditable(true);
        tableView.setEditable(true);
        col3.setCellFactory(CheckBoxTableCell.forTableColumn(col3));
        col2.setCellFactory(TextFieldTableCell.forTableColumn());
        col.setCellFactory(TextFieldTableCell.forTableColumn());
        tableView.setItems(FXCollections.observableArrayList(source));


    }

    public void exportCommentsToExcel() {

        try {
            inp = Objects.requireNonNull(this.getClass().getResource("/templates/comments.xls")).openStream();
            wb = WorkbookFactory.create(inp);
        } catch (IOException e) {
            e.printStackTrace();
        }
        sheet = wb.getSheetAt(0);
        wb.setSheetName(0, "Комментарии");
        Row userRow = sheet.createRow(0);
        if (userEntity != null) {
            userRow.createCell(0).setCellValue(userEntity.getUserFullname());
            Row rowHead = sheet.createRow(1);
            fillHeadRow(rowHead);
            for (Item item : source) {
                System.out.println("item: " + item.name);
                if (item.isSelected()) {
                    System.out.println("selected item: " + item.name);
                    if (item.getName().equals("Не проектная")) {

                        List<UserStageNoteEntity> userStageNoteList = userStageNoteRepository.findByUserId(userEntity)
                                .stream()
                                .filter(v -> sdf1.format(v.getUserStageNoteDate()).equals(sdf1.format(date.getTime())))
                                .sorted(Comparator.comparing(UserStageNoteEntity::getUserStageNoteDate))
                                .collect(Collectors.toList());
                        Map<Integer, List<UserStageNoteEntity>> userStageEntityMap = userStageNoteList.stream().collect(groupingBy(k -> k.getUserStageId().getUserStageId()));
                        System.out.println("userStageEntityMap: " + userStageEntityMap.keySet() + "-----" + userStageEntityMap.values());
                        for (Map.Entry<Integer, List<UserStageNoteEntity>> use : userStageEntityMap.entrySet()) {
                            Optional<UserStageEntity> userStageOpt = userStageRepository.findById(use.getKey());
                            if (userStageOpt.isPresent()) {
                                List<UserStageDailyEntity> userStageDailyList = userStageDailyRepository.findByUserStageId(userStageOpt.get())
                                        .stream()
                                        .filter(v -> sdf1.format(v.getDailyWorkId().getDailyWorkDate()).equals(sdf1.format(date.getTime())))
                                        .collect(Collectors.toList());
                                Map<Integer, Double> userStageDailyMap = userStageDailyList.stream().collect(groupingBy(v -> v.getDailyWorkId().getDayNum(), summingDouble(v -> v.getDailyWorkId().getDailyIntensity())));
                                System.out.println("userStageDailyMap: " + userStageDailyMap.keySet() + "-----" + userStageDailyMap.values());
                                for (UserStageNoteEntity usn : use.getValue()) {
                                    String num = sdf3.format(usn.getUserStageNoteDate());
                                    Double sum = userStageDailyMap.get(Integer.parseInt(num));
                                    if (sum == null) {
                                        sum = 0.0;
                                    }
                                    System.out.println("num: " + num);
                                    row = sheet.createRow(rowCounter);
                                    rowCounter++;
                                    fillExcellByComments(usn.getUserStageNoteDate(), item.getName(), item.getDetails(),
                                            usn.getUserStageId().getUserStageTypeId().getUserStageTypeName(), sum,
                                            usn.getUserStageNoteText(),
                                            userEntity.getUserFullname());
                                }
                            }
                        }

                    } else {

                        List<StageNoteEntity> stageNoteList = stageNoteRepository.findByUserId(userEntity)
                                .stream()
                                .filter(v -> sdf1.format(v.getStageNoteDate()).equals(sdf1.format(date.getTime())))
                                .sorted(Comparator.comparing(StageNoteEntity::getStageNoteDate))
                                .collect(Collectors.toList());
                        Map<Integer, List<StageNoteEntity>> stageEntityMap = stageNoteList.stream().collect(groupingBy(k -> k.getStageId().getStageId()));
                        System.out.println("stageEntityMap: " + stageEntityMap.keySet() + "-----" + stageEntityMap.values());
                        for (Map.Entry<Integer, List<StageNoteEntity>> use : stageEntityMap.entrySet()) {
                            Optional<StageEntity> stageOpt = stageRepository.findById(use.getKey());
                            if (stageOpt.isPresent()) {
                                List<StageDailyEntity> stageDailyList = stageDailyRepository.findByStageId(stageOpt.get())
                                        .stream()
                                        .filter(v -> sdf1.format(v.getDailyWorkId().getDailyWorkDate()).equals(sdf1.format(date.getTime())))
                                        .collect(Collectors.toList());
                                Map<Integer, Double> stageDailyMap = stageDailyList.stream().collect(groupingBy(v -> v.getDailyWorkId().getDayNum(), summingDouble(v -> v.getDailyWorkId().getDailyIntensity())));
                                System.out.println("stageDailyMap: " + stageDailyMap.keySet() + "-----" + stageDailyMap.values());
                                for (StageNoteEntity usn : use.getValue()) {
                                    String num = sdf3.format(usn.getStageNoteDate());
                                    Double sum = stageDailyMap.get(Integer.parseInt(num));
                                    if (sum == null) {
                                        sum = 0.0;
                                    }
                                    System.out.println("num: " + num);
                                    row = sheet.createRow(rowCounter);
                                    rowCounter++;
                                    fillExcellByComments(usn.getStageNoteDate(), item.getName(), item.getDetails(),
                                            usn.getStageId().getStageTypeId().getStageTypeName(), sum,
                                            usn.getStageNoteText(),
                                            userEntity.getUserFullname());
                                }
                            }
                        }
                    }
                }
            }

        }


        try {
            filePath = path + "Комментарии_" + userEntity.getUserFullname() + "_" + sdf1.format(date.getTime()) + "_" + sdf2.format(new Date()) + ".xls";
            fileOut = new FileOutputStream(filePath);
            wb.write(fileOut);
            Desktop desktop = null;
            if (Desktop.isDesktopSupported()) {
                desktop = Desktop.getDesktop();
            }

            if (desktop != null) {
                desktop.open(new File(filePath));
            } else {
                Runtime.getRuntime().exec("cmd /c start " + filePath);
            }
            wb.close();
            inp.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        }

    }


    private void fillExcellByComments(Timestamp stageNoteDate, String taskNumber, String taskName, String key, Double value, String stageNoteText, String userFullname) {
        row.createCell(0).setCellValue(sdf.format(stageNoteDate));
        row.createCell(1).setCellValue(taskNumber);
        row.createCell(2).setCellValue(taskName);
        row.createCell(3).setCellValue(key);
        row.createCell(4).setCellValue(value);
        row.createCell(5).setCellValue(stageNoteText);
        row.createCell(6).setCellValue(userFullname);
        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
        sheet.autoSizeColumn(2);
        sheet.autoSizeColumn(3);
        sheet.autoSizeColumn(4);
        sheet.autoSizeColumn(5);
        sheet.autoSizeColumn(6);
    }


    private void fillHeadRow(Row rowHead) {

        rowHead.createCell(0).setCellValue("Дата, Время");
        rowHead.createCell(1).setCellValue("Задача");
        rowHead.createCell(2).setCellValue("Наименование задачи");
        rowHead.createCell(3).setCellValue("Этап");
        rowHead.createCell(4).setCellValue("Часы");
        rowHead.createCell(5).setCellValue("Комментарий");
        rowHead.createCell(6).setCellValue("Пользователь");
        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
        sheet.autoSizeColumn(2);
        sheet.autoSizeColumn(3);
        sheet.autoSizeColumn(4);
        sheet.autoSizeColumn(5);
        sheet.autoSizeColumn(6);


    }

    public void actionClose(ActionEvent actionEvent) {
        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.hide();
        formClear();
    }

    private void formClear() {
        tableView.getColumns().clear();
        tableView.getItems().clear();
    }

    public class Item {
        private final SimpleBooleanProperty selected;


        private final String name;


        private final String details;

        public Item(String name, String details) {
            this.selected = new SimpleBooleanProperty(false);
            this.name = name;
            this.details = details;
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

        public String getDetails() {
            return details;
        }

    }
}
