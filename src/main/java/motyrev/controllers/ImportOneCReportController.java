package motyrev.controllers;

import au.com.bytecode.opencsv.CSVReader;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.AnchorPane;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import motyrev.domain.OnecEntity;
import motyrev.domain.OnecImportedEntity;
import motyrev.repo.OnecImportedRepository;
import motyrev.repo.OnecRepository;
import net.rgielen.fxweaver.core.FxWeaver;
import net.rgielen.fxweaver.core.FxmlView;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Component
@FxmlView("importOneCReport.fxml")
public class ImportOneCReportController {
    @FXML
    public AnchorPane anchorPane;
    @FXML
    public Label alreadyImported;
    @FXML
    public Label noReportImported;
    @FXML
    public Label pgBarLabel;
    @FXML
    public ProgressBar pgBar;
    @FXML
    private Button import1C;
    @FXML
    private Button openExportToExcelWindow;
    private Stage stage;
    private final FxWeaver fxWeaver;
    private String monthYear;
    File csvFile = null;
    private final OnecRepository onecRepository;
    private final OnecImportedRepository onecImportedRepository;


    @FXML
    private void initialize() {

        stage = new Stage();
        stage.setScene(new Scene(anchorPane));
        stage.setMinHeight(100);
        stage.setMinWidth(200);
        stage.setResizable(false);
        stage.initModality(Modality.WINDOW_MODAL);

        List<OnecImportedEntity> onecImportedEntities = onecImportedRepository.findAll();


        boolean imported = onecImportedEntities.size() > 0;
        if (!imported) {
            noReportImported.setText("Нет загруженных отчётов");
            noReportImported.setVisible(true);
            openExportToExcelWindow.setDisable(true);
        } else {
            noReportImported.setVisible(false);
            openExportToExcelWindow.setDisable(false);
        }
    }

    public void show(String title) {
        addData();
        stage.setTitle(title);
        stage.showAndWait();
    }

    public void browse() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open Resource File");
        csvFile = fileChooser.showOpenDialog(new Stage());
        if (csvFile == null) {
            return;
        }
        String csvFileName = csvFile.getName();
        int dotIndex = csvFileName.lastIndexOf('.');
        csvFileName = (dotIndex == -1) ? csvFileName : csvFileName.substring(0, dotIndex);
        csvFileName = csvFileName.replace("-", ".");
        Optional<OnecImportedEntity> onecImportedEntity = onecImportedRepository.findByMonthyear(csvFileName);
        if (onecImportedEntity.isPresent()) {
            csvFile = null;
            alreadyImported.setText("Отчёт за данный период уже загружен");
            alreadyImported.setVisible(true);
        }

        import1C.setDisable(csvFile == null);
    }

    public void import1C() {

                try {
                    parseAndSaveCSV(csvFile);

                } catch (Exception e) {
                    e.printStackTrace();
                }



        import1C.setDisable(true);
        List<OnecImportedEntity> onecImportedEntities = onecImportedRepository.findAll();

        boolean imported = onecImportedEntities.size() > 0;
        if (!imported) {
            noReportImported.setText("Нет загруженных отчётов");
            noReportImported.setVisible(true);
            openExportToExcelWindow.setDisable(true);
        } else {
            noReportImported.setVisible(false);
            openExportToExcelWindow.setDisable(false);

        }
    }

    public void parseAndSaveCSV(File csvFile) throws Exception {
        Task<Integer> taskResourceCalculate = new Task<Integer>() {
            @Override
            protected Integer call() throws Exception {
                String[] headerRow;
                char seprator = ';';
                try (CSVReader csvReader = new CSVReader(new InputStreamReader(Files.newInputStream(csvFile.toPath()), StandardCharsets.UTF_8), seprator)) {
                    headerRow = csvReader.readNext();

                    if (null == headerRow) {
                        throw new FileNotFoundException(
                                "No columns defined in given CSV file." +
                                        "Please check the CSV file format.");
                    }
                    String[] tableHeaderRow = new String[7];
                    for (int i = 0; i < tableHeaderRow.length; i++) {
                        tableHeaderRow[i] = returnRowName(headerRow[i]);
                    }

                    String[] nextLine;
                    double step = (double) 1 / tableHeaderRow.length;
                    double progress = step + 0.1;
                    pgBar.setVisible(true);
                    pgBarLabel.setVisible(true);
                    updateProgress(progress, 1);
                    while ((nextLine = csvReader.readNext()) != null) {

                        OnecEntity onecEntity = new OnecEntity();
                        if (nextLine[0] == null || nextLine[0].equals("") || nextLine[0].equals("Итого")) {
                            continue;
                        }
                        label:
                        for (int i = 1; i <= tableHeaderRow.length; i++) {

                            switch (tableHeaderRow[i - 1]) {
                                case "num":
                                    if (nextLine[i - 1] == null || nextLine[i - 1].equals("")) {
                                        break label;
                                    }
                                    onecEntity.setNum(nextLine[i - 1]);
                                    break;
                                case "fullname":
                                    if (nextLine[i - 1] == null || nextLine[i - 1].equals("")) {
                                        break label;
                                    }
                                    onecEntity.setFullname(nextLine[i - 1]);
                                    break;
                                case "monthyear":
                                    if (nextLine[i - 1] == null || nextLine[i - 1].equals("")) {
                                        break label;
                                    }
                                    onecEntity.setMonthyear(nextLine[i - 1]);
                                    monthYear = nextLine[i - 1];
                                    break;
                                case "worked":
                                    if (nextLine[i - 1] == null || nextLine[i - 1].equals("")) {
                                        nextLine[i - 1] = "0.0";
                                    }
                                    onecEntity.setWorked(Double.parseDouble(nextLine[i - 1].replace(",", ".")));
                                    break;
                                case "vacation":
                                    if (nextLine[i - 1] == null || nextLine[i - 1].equals("")) {
                                        nextLine[i - 1] = "0.0";
                                    }
                                    onecEntity.setVacation(Double.parseDouble(nextLine[i - 1].replace(",", ".")));
                                    break;
                                case "hospital":
                                    if (nextLine[i - 1] == null || nextLine[i - 1].equals("")) {
                                        nextLine[i - 1] = "0.0";
                                    }
                                    onecEntity.setHospital(Double.parseDouble(nextLine[i - 1].replace(",", ".")));
                                    break;
                                case "total":
                                    if (nextLine[i - 1] == null || nextLine[i - 1].equals("")) {
                                        nextLine[i - 1] = "0.0";
                                    }
                                    onecEntity.setTotal(Double.parseDouble(nextLine[i - 1].replace(",", ".")));
                                    break;
                            }

                        }
                        onecRepository.save(onecEntity);
                        if (progress >= 1) {
                            progress = 1;
                        }

                        progress = progress + step;
                        updateProgress(progress, 1);
                    }
                    pgBar.setVisible(false);
                    pgBarLabel.setVisible(false);
                    OnecImportedEntity onecImportedEntity = new OnecImportedEntity();
                    onecImportedEntity.setMonthyear(monthYear);
                    onecImportedRepository.save(onecImportedEntity);
                }
                return 0;
            }
        };
        pgBar.progressProperty().bind(taskResourceCalculate.progressProperty());
        new Thread(taskResourceCalculate).start();
    }

    public void openExportToExcelWindow() {
        setExportToExcelStage();
    }

    private void setExportToExcelStage() {

        fxWeaver.loadController(ExportToExcelController.class).show("Выгрузить в Excel");

    }

    public String returnRowName(String row) {
        String r;
        switch (row.trim()) {
            case "Табельный номер":
                r = "num";
                break;
            case "ФИО":
                r = "fullname";
                break;
            case "Месяц, Год":
                r = "monthyear";
                break;
            case "Отработано":
                r = "worked";
                break;
            case "Больничный":
                r = "hospital";
                break;
            case "Отпуск":
                r = "vacation";
                break;
            case "Итого":
                r = "total";
                break;
            default:
                r = "";
        }
        return r;
    }

    public void actionClose(ActionEvent actionEvent) {
        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.hide();
    }

    public void addData() {
    }
}
