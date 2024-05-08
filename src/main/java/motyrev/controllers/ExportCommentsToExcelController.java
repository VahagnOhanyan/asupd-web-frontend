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
import javafx.scene.control.Label;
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
        List<String> tasks = timesheetlist.stream().map(TimeSheet::getWork_num).filter(workNum -> !workNum.isEmpty()).collect(Collectors.toList());
        addData(tasks);
        stage.show();
    }

    private void addData(List<String> tasks) {
        List<Item> taskItems = tasks.stream().map(Item::new).collect(Collectors.toList());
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
        TableColumn<Item, String> col = new TableColumn<>("");
        col.setPrefWidth(400);
        TableColumn<Item, Boolean> col2 = new TableColumn<>("");
        col2.setPrefWidth(60);
        CheckBox checkBox = new CheckBox("");
        checkBox.setOnAction(event -> {
            for (Item item : source) {
                item.selected.set(checkBox.isSelected());
            }
            exportComments.setDisable(!checkBox.isSelected());
        });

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
                List<DailyWorkEntity> dailyWorkEntityList = new ArrayList<>();
                Optional<TaskEntity> task = taskRepository.findByTaskNumber(item.getName());
                if (task.isPresent()) {
                    List<StageEntity> stageEntityList = stageRepository.findByTaskId(task.get());
                    for (StageEntity se :
                            stageEntityList) {
                        List<StageDailyEntity> stageDailyEntityList = stageDailyRepository.findByStageId(se);
                        for (StageDailyEntity sde :
                                stageDailyEntityList) {
                            Optional<DailyWorkEntity> dailyWorkEntity = dailyWorkRepository.findByDailyWorkId(sde.getDailyWorkId().getDailyWorkId()).filter(v -> v.getUserId().getUserIdNumber().equals(userEntity.getUserIdNumber()));
                            dailyWorkEntity.ifPresent(dailyWorkEntityList::add);

                        }
                        Map<String, Double> taskStageAndIntensityOfUser = dailyWorkEntityList.stream().collect(groupingBy(v -> se.getStageNote(), summingDouble(DailyWorkEntity::getDailyIntensity)));
                        List<StageNoteEntity> stageNoteList = stageNoteRepository.findByUserIdAndStageId(userEntity, se);
                        for (StageNoteEntity stageNoteEntity : stageNoteList) {
                            for (Map.Entry<String, Double> e : taskStageAndIntensityOfUser.entrySet()) {
                                row = sheet.createRow(rowCounter);
                                rowCounter++;
                                fillExcellByComments(stageNoteEntity.getStageNoteDate(), task.get().getTaskNumber(), task.get().getTaskName(), e.getKey(), e.getValue(), stageNoteEntity.getStageNoteText(), userEntity.getUserFullname());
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

        public Item(String name) {
            this.selected = new SimpleBooleanProperty(false);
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

    }
}
