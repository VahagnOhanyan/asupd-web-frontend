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

import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import motyrev.code.DBconnection;
import motyrev.domain.OnecEntity;
import motyrev.domain.OnecImportedEntity;
import motyrev.repo.OnecImportedRepository;
import motyrev.repo.OnecRepository;
import net.rgielen.fxweaver.core.FxmlView;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 * todo Document type ExportToExcelController
 */
@Slf4j
@RequiredArgsConstructor
@Component
@FxmlView("exportToExcel.fxml")
public class ExportToExcelController implements Controller {
    @FXML
    public ComboBox<String> monthYear;
    @FXML
    public Label pgBarLabel;
    @FXML
    public ProgressBar pgBar;
    @FXML
    private Button exportToExcel;

    private final DBconnection dBconnection2;
    FileOutputStream fileOut = null;
    String path = System.getProperty("user.home") + File.separator + "Documents" + File.separator;
    SimpleDateFormat sdf = new SimpleDateFormat("MM-yyyy");
    SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd");
    SimpleDateFormat sdf3 = new SimpleDateFormat("dd.MM.yyyy");
    String[] stages = {"Работы по бэк-офису", "Отпуск", "Больничный", "Обучение", "IDLE", "", "Отпуск без сохранения з/п"};
    ArrayList<String> monthYearList = new ArrayList<>();
    private final AlertController alertController;
    private Stage stage;
    @FXML
    public AnchorPane anchorPane;
    private String filePath;
    private final OnecRepository onecRepository;
    private final OnecImportedRepository onecImportedRepository;
    InputStream inp = null;
    Workbook wb = null;

    @FXML
    private void initialize() {

        stage = new Stage();
        stage.setScene(new Scene(anchorPane));
        stage.setMinHeight(100);
        stage.setMinWidth(100);
        stage.setResizable(true);
        stage.initModality(Modality.WINDOW_MODAL);
    }

    public void show(ArrayList<Object> history, int backCount, String title) {
        if (history != null) {
            history.add(history.size() - backCount + 1, this);
        }
        System.out.println("-------------");
        System.out.println("history: " + history);
        System.out.println("backCount: " + backCount);
        System.out.println("-------------");
        addData();
        stage.setTitle(title);
        stage.show();
    }

    @Override
    public void showThis() {
        stage.showAndWait();
    }

    public void exportToExcel() {
        Thread.setDefaultUncaughtExceptionHandler(new UncaughtExceptionController());
        Task<Integer> taskResourceCalculate = new Task<Integer>() {
            @Override
            protected Integer call() {

                try {
                    inp = Objects.requireNonNull(this.getClass().getResource("/templates/asupdAnd1cReport.xls")).openStream();
                    wb = WorkbookFactory.create(inp);
                } catch (IOException e) {
                    log.error(e.getMessage());
                    e.printStackTrace();
                }

                HSSFCellStyle cellStyle = (HSSFCellStyle) Objects.requireNonNull(wb).createCellStyle();
                HSSFCellStyle cellStyleLess = (HSSFCellStyle) wb.createCellStyle();
                HSSFCellStyle cellStyleMore = (HSSFCellStyle) wb.createCellStyle();
                cellStyleMore.setFillForegroundColor(IndexedColors.CORAL.getIndex());
                cellStyleMore.setFillPattern(FillPatternType.SOLID_FOREGROUND);
                cellStyleLess.setFillForegroundColor(IndexedColors.PALE_BLUE.getIndex());
                cellStyleLess.setFillPattern(FillPatternType.SOLID_FOREGROUND);
                Sheet sheet;
                double worked1C;
                double vacation1C;
                double hospital1C;

                try {
                    Date dateFromQuery = new SimpleDateFormat("dd.MM.yyyy").parse(monthYear.getValue());
                    sheet = wb.getSheetAt(0);
                    List<OnecEntity> monthyearList = onecRepository.findByMonthyear(monthYear.getValue());
                    int i = 2;
                    int count = 7;
                    pgBar.setVisible(true);
                    pgBarLabel.setVisible(true);
                    double step = (double) 1 / monthyearList.size();
                    System.out.println("monthyearList.size(): " + monthyearList.size());
                    double progress = step + 0.1;
                    updateProgress(progress, 1);
                    for (OnecEntity Onec : monthyearList) {

                        boolean deltaExists = false;
                        Row row = sheet.createRow(i);
                        row.createCell(1).setCellValue(Onec.getId().getNum());
                        row.createCell(2).setCellValue(Onec.getFullname());
                        row.createCell(3).setCellValue(Onec.getId().getMonthyear());
                        row.createCell(4).setCellValue(Onec.getWorked());
                        worked1C = Onec.getWorked();
                        row.createCell(5).setCellValue(Onec.getHospital());
                        vacation1C = Onec.getVacation();
                        row.createCell(6).setCellValue(Onec.getVacation());
                        hospital1C = Onec.getHospital();
                        row.createCell(7).setCellValue(Onec.getTotal());
                        String user = row.getCell(1).getStringCellValue();
                        double worked = 0.0;
                        int workedCellIndex = 0;
                        int hospitalCellIndex = 0;
                        int vacationCellIndex = 0;
                        double vacation = 0.0;
                        double hospital = 0.0;

                        dBconnection2.openDB();
                        String userIdNumber = user.substring(user.length() - 4);
                        dBconnection2.query("select 'Явка', sum(dw.daily_intensity) from public.task t join public.stage s on s.task_id = t.task_id " +
                                " join public.stage_type st on st.stage_type_id = s.stage_type_id" +
                                " join public.stage_daily sd on sd.stage_id = s.stage_id" +
                                " join public.daily_work dw on dw.daily_work_id = sd.daily_work_id" +
                                " join public.user u on u.user_id = dw.user_id where u.user_id_number = '" + userIdNumber +
                                "' and to_char(dw.daily_work_date,'MM-yyyy')= '" + sdf.format(dateFromQuery) + "'");

                        while (dBconnection2.getRs().next()) {
                            worked = dBconnection2.getRs().getDouble(2);
                            row.createCell(count + 1).setCellValue(String.valueOf(worked));
                            workedCellIndex = count + 1;
                        }

                        dBconnection2.query("select st.user_stage_type_name, sum(dw.daily_intensity) from public.user_stage s\n" +
                                " join public.user_stage_type st on st.user_stage_type_id = s.user_stage_type_id\n" +
                                " join public.user_stage_daily sd on sd.user_stage_id = s.user_stage_id\n" +
                                " join public.daily_work dw on dw.daily_work_id = sd.daily_work_id\n" +
                                " join public.user u on u.user_id = dw.user_id where u.user_id_number = '" + userIdNumber +
                                "' and to_char(dw.daily_work_date,'MM-yyyy')= '" + sdf.format(dateFromQuery) + "'" + " group by st.user_stage_type_name");

                        while (dBconnection2.getRs().next()) {
                            if (dBconnection2.getRs().getString(1).equals(stages[2]) || dBconnection2.getRs().getString(1).equals(stages[5])) {
                                hospital = dBconnection2.getRs().getDouble(2) + hospital;
                                if (hospitalCellIndex == 0) {
                                    row.createCell(count + 2).setCellValue(String.valueOf(hospital));
                                    hospitalCellIndex = count + 2;
                                } else {
                                    row.getCell(hospitalCellIndex).setCellValue(String.valueOf(hospital));
                                }
                            } else if (dBconnection2.getRs().getString(1).equals(stages[1]) || dBconnection2.getRs().getString(1).equals(stages[6])) {
                                vacation = dBconnection2.getRs().getDouble(2) + vacation;
                                if (vacationCellIndex == 0) {
                                    row.createCell(count + 3).setCellValue(String.valueOf(vacation));
                                    vacationCellIndex = count + 3;
                                } else {
                                    row.getCell(vacationCellIndex).setCellValue(String.valueOf(vacation));
                                }
                            } else if (dBconnection2.getRs().getString(1).equals(stages[3]) || dBconnection2.getRs().getString(1).equals(stages[0]) ||
                                    dBconnection2.getRs().getString(1).equals(stages[4])) {
                                worked = dBconnection2.getRs().getDouble(2) + worked;
                                row.getCell(workedCellIndex).setCellValue(String.valueOf(worked));
                            }
                        }

                        String total = String.valueOf(worked + vacation + hospital);
                        row.createCell(count + 4).setCellValue(total);

                        double workedDelta = worked - worked1C;
                        double hospitalDelta = hospital - hospital1C;
                        double vacationDelta = vacation - vacation1C;
                        if (workedDelta != 0.0) {
                            deltaExists = true;
                        }
                        if (hospitalDelta != 0.0) {
                            deltaExists = true;
                        }
                        if (vacationDelta != 0.0) {
                            deltaExists = true;
                        }
                        double totalDelta = (worked + hospital + vacation) - (worked1C + hospital1C + vacation1C);
                        if (!deltaExists) {
                            sheet.removeRow(row);
                            dBconnection2.queryClose();
                            dBconnection2.closeDB();
                            if (progress >= 1) {
                                progress = 1;
                            }
                            System.out.println("progress: " + progress);
                            progress = step + progress;
                            updateProgress(progress, 1);
                            continue;
                        }
                        row.createCell(count + 5).setCellValue(workedDelta);
                        row.getCell(count + 5).setCellStyle(workedDelta < 0.0 ? cellStyleLess : workedDelta > 0.0 ? cellStyleMore : cellStyle);
                        row.createCell(count + 6).setCellValue(hospitalDelta);
                        row.getCell(count + 6).setCellStyle(hospitalDelta < 0.0 ? cellStyleLess : hospitalDelta > 0.0 ? cellStyleMore : cellStyle);
                        row.createCell(count + 7).setCellValue(vacationDelta);
                        row.getCell(count + 7).setCellStyle(vacationDelta < 0.0 ? cellStyleLess : vacationDelta > 0.0 ? cellStyleMore : cellStyle);
                        row.createCell(count + 8).setCellValue(totalDelta);
                        row.getCell(count + 8).setCellStyle(totalDelta < 0.0 ? cellStyleLess : totalDelta > 0.0 ? cellStyleMore : cellStyle);
                        dBconnection2.queryClose();
                        dBconnection2.closeDB();
                        i++;
                        if (progress >= 1) {
                            progress = 1;
                        }
                        System.out.println("progress: " + progress);
                        progress = step + progress;
                        updateProgress(progress, 1);

                    }
                    pgBar.setVisible(false);
                    pgBarLabel.setVisible(false);

                } catch (Exception e) {
                    log.error(e.getMessage());
                    e.printStackTrace();
                }
                return 0;
            }
        };
        taskResourceCalculate.setOnSucceeded(e -> {
                    alertController.show(null, null, "Отчёт сохранён в каталоге 'Документы'", AlertController.AlertType.INFO, null);
                    try {
                        Date dateFromQuery = new SimpleDateFormat("dd.MM.yyyy").parse(monthYear.getValue());
                        fileOut = new FileOutputStream(path + sdf2.format(dateFromQuery) + ".xls");
                        wb.write(fileOut);
                        Desktop desktop = null;
                        if (Desktop.isDesktopSupported()) {
                            desktop = Desktop.getDesktop();
                        }
                        filePath = path + sdf2.format(dateFromQuery) + ".xls";
                        if (desktop != null) {
                            desktop.open(new File(filePath));
                        } else {
                            Runtime.getRuntime().exec("cmd /c start " + filePath);
                        }
                        fileOut.close();
                        wb.close();
                        inp.close();
                        fileOut.close();
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
        );
        pgBar.progressProperty().bind(taskResourceCalculate.progressProperty());
        new Thread(taskResourceCalculate).start();
    }

    Comparator<String> monthComparator = (m1, m2) -> {
        try {
            return sdf3.parse(m1).compareTo(sdf3.parse(m2));
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    };

    public void actionClose(ActionEvent actionEvent) {
        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.hide();
        formClear();
    }

    public void addData() {
        formClear();
        List<OnecImportedEntity> onecImportedEntities = onecImportedRepository.findAll();
        for (OnecImportedEntity onecImportedEntity : onecImportedEntities) {
            monthYearList.add(onecImportedEntity.getMonthyear());
        }
        monthYear.getItems().addAll(monthYearList.stream().sorted(monthComparator).collect(Collectors.toList()));
        monthYear.getSelectionModel().selectLast();
        exportToExcel.setDisable(monthYearList.isEmpty());
    }

    private void formClear() {
        monthYearList.clear();
        monthYear.getItems().clear();
    }
}
