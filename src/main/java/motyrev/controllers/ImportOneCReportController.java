package motyrev.controllers;

import au.com.bytecode.opencsv.CSVReader;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import lombok.val;
import motyrev.domain.OnecEntity;
import motyrev.domain.OnecImportedEntity;
import motyrev.repo.OnecImportedRepository;
import motyrev.repo.OnecRepository;
import net.rgielen.fxweaver.core.FxmlView;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static motyrev.controllers.AlertController.AlertType.ERROR;
import static motyrev.controllers.AlertController.AlertType.INFO;

@RequiredArgsConstructor
@Component
@FxmlView("importOneCReport.fxml")
public class ImportOneCReportController implements Controller {
    @FXML
    public AnchorPane anchorPane;
    @FXML
    public Label alreadyImported;

    @FXML
    public Label pgBarLabel;
    @FXML
    public ProgressBar pgBar;
    @FXML
    public ComboBox<String> monthYearBox;
    @FXML
    public Button rollBack;
    @FXML
    public Label fileOpened;
    @FXML
    public Label noReportImported;
    @FXML
    private Button import1C;
    private Stage stage;

    private String monthYear;
    File csvFile = null;
    private final OnecRepository onecRepository;
    private final OnecImportedRepository onecImportedRepository;
    private final AlertController alertController;
    private final DialogController dialogController;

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

        } else {
            noReportImported.setVisible(false);
        }

        monthYearBox.getItems().addAll(onecImportedEntities.stream().map(OnecImportedEntity::getMonthyear).collect(Collectors.toList()));
        monthYearBox.getSelectionModel().selectLast();
        monthYearBox.setDisable(onecImportedEntities.isEmpty());
        if (onecImportedEntities.isEmpty()) {
            monthYearBox.setValue("Нет загруженных отчётов");
        }
        rollBack.setDisable(onecImportedEntities.isEmpty());

    }

    public void show(ArrayList<Object> history, int backCount, String title) {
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

    public void browse() throws FileNotFoundException {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open Resource File");
        csvFile = fileChooser.showOpenDialog(new Stage());
        if (csvFile == null) {
            return;
        } else {
            fileOpened.setVisible(true);
            fileOpened.setText(csvFile.getName());
        }
        String[] headerRow;
        char seprator = ';';
        try (CSVReader csvReader = new CSVReader(new InputStreamReader(Files.newInputStream(csvFile.toPath()), StandardCharsets.UTF_8), seprator)) {
            headerRow = csvReader.readNext();

            if (null == headerRow) {
                throw new FileNotFoundException(
                        "No columns defined in given CSV file." +
                                "Please check the CSV file format.");
            }
            System.out.println(Arrays.toString(headerRow));
            String[] tableHeaderRow = new String[7];
            for (int i = 0; i < tableHeaderRow.length; i++) {
                tableHeaderRow[i] = returnRowName(headerRow[i]);
            }
            String[] nextLine;
            while ((nextLine = csvReader.readNext()) != null) {
                for (int i = 1; i <= tableHeaderRow.length; i++) {
                    if (tableHeaderRow[i - 1].equals("monthYear")) {
                        if (nextLine[i - 1] == null || nextLine[i - 1].equals("")) {
                            break;
                        }
                        monthYear = nextLine[i - 1];
                        break;
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        if (!monthYear.equals("")) {
            Optional<OnecImportedEntity> onecImportedEntity = onecImportedRepository.findByMonthyear(monthYear);
            if (onecImportedEntity.isPresent()) {
                csvFile = null;
                alreadyImported.setText("Отчёт за данный период уже загружен");
                alreadyImported.setVisible(true);
            } else {
                setAlertStage("Файл не валиден", null, "Проверьте корректность значений для поля \"Месяц, год\"", ERROR, null);
            }
            import1C.setDisable(csvFile == null);
        } else {
            setAlertStage("Файл не валиден", null, "Проверьте корректность значений для поля \"Месяц, год\"", ERROR, null);

        }


    }

    public void import1C() {

        try {
            parseAndSaveCSV(csvFile);
            setAlertStage(null, null, "Файл успешно загружен", INFO, null);

        } catch (Exception e) {
            setAlertStage("Ошибка: Файл не валиден", null, "Проверьте корректность значений", ERROR, null);
            e.printStackTrace();
        }
        import1C.setDisable(true);

    }

    public void parseAndSaveCSV(File csvFile) throws Exception {
        val taskResourceCalculate = new Task<Integer>() {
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
                                case "monthYear":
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

    public void rollBack(ActionEvent actionEvent) {
        setDialogStage("Подтвердите выбор", null, "Вы действительно хотите удалить 1C отчёт за " + monthYearBox.getValue(), DialogController.DialogType.QUESTION);
        if (DialogController.result.equals("confirm")) {
            List<OnecEntity> monthYearList = onecRepository.findByMonthyear(monthYearBox.getValue());
            Optional<OnecImportedEntity> monthYearImported = onecImportedRepository.findById(monthYearBox.getValue());
            for (OnecEntity onecEntity : monthYearList) {
                onecRepository.delete(onecEntity);
            }
            monthYearImported.ifPresent(onecImportedRepository::delete);
            monthYearBox.getItems().clear();
            List<OnecImportedEntity> onecImportedEntities = onecImportedRepository.findAll();
            monthYearBox.getItems().addAll(onecImportedEntities.stream().map(OnecImportedEntity::getMonthyear).collect(Collectors.toList()));
            monthYearBox.getSelectionModel().selectLast();
            monthYearBox.setDisable(onecImportedEntities.isEmpty());
            if (onecImportedEntities.isEmpty()) {
                monthYearBox.setValue("Нет загруженных отчётов");
                monthYearBox.setPrefWidth(180);
            }
            rollBack.setDisable(onecImportedEntities.isEmpty());
        }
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
                r = "monthYear";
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

    private void setAlertStage(String title, String header, String content, AlertController.AlertType type, GridPane expContent) {
        alertController.show(title, header, content, type, expContent);
    }

    private void setDialogStage(String title, String header, String content, DialogController.DialogType dialogType) {

        dialogController.show(title, header, content, dialogType);


    }

}
