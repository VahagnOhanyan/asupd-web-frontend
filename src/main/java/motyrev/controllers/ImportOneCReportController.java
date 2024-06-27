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
import motyrev.domain.OnecIdEntity;
import motyrev.domain.OnecImportedEntity;
import motyrev.repo.OnecImportedRepository;
import motyrev.repo.OnecRepository;
import net.rgielen.fxweaver.core.FxmlView;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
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
    private boolean wasOpened = false;
    private String monthYear;
    File csvFile = null;
    private final OnecRepository onecRepository;
    private final OnecImportedRepository onecImportedRepository;
    private final AlertController alertController;
    private final DialogController dialogController;
    SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");

    @FXML
    private void initialize() {

        stage = new Stage();
        stage.setScene(new Scene(anchorPane));
        stage.setMinHeight(100);
        stage.setMinWidth(200);
        stage.setResizable(false);
        stage.initModality(Modality.WINDOW_MODAL);

        List<OnecImportedEntity> onecImportedEntities = onecImportedRepository.findAll();
        if (onecImportedEntities.isEmpty()) {
            noReportImported.setText("Нет загруженных отчётов");
            noReportImported.setVisible(true);
        } else {
            noReportImported.setVisible(false);
        }
        monthYearBox.getItems().clear();
        monthYearBox.getItems().addAll(onecImportedEntities.stream().map(OnecImportedEntity::getMonthyear).sorted(monthComparator).collect(Collectors.toList()));
        monthYearBox.getSelectionModel().selectLast();
        monthYearBox.setDisable(onecImportedEntities.isEmpty());
        rollBack.setDisable(onecImportedEntities.isEmpty());

    }

    public void show(ArrayList<Object> history, int backCount, String title) {
        stage.setTitle(title);
        if (history != null) {
            history.add(history.size() - backCount + 1, this);
        }
        stage.showAndWait();


    }

    @Override
    public void showThis() {
        stage.showAndWait();
    }

    public void browse() throws FileNotFoundException {
        wasOpened = false;
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open Resource File");
        csvFile = fileChooser.showOpenDialog(new Stage());
        if (csvFile == null) {
            return;
        }
        fileOpened.setVisible(true);
        fileOpened.setText(csvFile.getName().substring(0, csvFile.getName().lastIndexOf('.')));
        String[] headerRow;
        char seprator = ';';
        try (CSVReader csvReader = new CSVReader(new InputStreamReader(Files.newInputStream(csvFile.toPath()), StandardCharsets.UTF_8), seprator)) {
            headerRow = csvReader.readNext();

            if (null == headerRow) {
                setAlertStage("Ошибка", null, "В файле не определены колонки. Проверьте формат файла", ERROR, null);
                csvFile = null;
            } else {
                String[] tableHeaderRow = new String[7];
                Set<String> expectedHeaders = new HashSet<>();

                expectedHeaders.add("Табельный номер");
                expectedHeaders.add("ФИО");
                expectedHeaders.add("Месяц, Год");
                expectedHeaders.add("Отработано");
                expectedHeaders.add("Больничный");
                expectedHeaders.add("Отпуск");
                expectedHeaders.add("Итого");
                Set<String> fileHeaders = new HashSet<>(Arrays.asList(headerRow));
                boolean e = expectedHeaders.equals(fileHeaders);
                if (!e) {
                    setAlertStage("Ошибка", null, "Некорректный формат файла", ERROR, null);
                    csvFile = null;
                    throw new IOException();
                } else {
                    for (int i = 0; i < tableHeaderRow.length; i++) {
                        String r = returnRowName(headerRow[i]);
                        tableHeaderRow[i] = r;

                    }
                    String[] nextLine;
                    while ((nextLine = csvReader.readNext()) != null) {
                        for (int i = 1; i <= tableHeaderRow.length; i++) {
                            if (tableHeaderRow[i - 1].equals("monthYear")) {
                                if (nextLine[i - 1] == null || nextLine[i - 1].isEmpty()) {
                                    break;
                                }
                                monthYear = nextLine[i - 1];
                                break;
                            }
                        }
                    }
                }
            }
        } catch (IOException e) {
            if (!wasOpened) {
                setAlertStage("Ошибка", null, "Файл не валиден", ERROR, null);
            }
            csvFile = null;

        }
        if (!monthYear.isEmpty()) {
            Optional<OnecImportedEntity> onecImportedEntity = onecImportedRepository.findByMonthyear(monthYear);
            if (onecImportedEntity.isPresent()) {
                csvFile = null;
                alreadyImported.setText("Отчёт за данный период уже загружен");
                alreadyImported.setVisible(true);
            }

            import1C.setDisable(csvFile == null);

        }

    }

    public void import1C() {

        try {
            parseAndSaveCSV(csvFile);
            setAlertStage(null, null, "Файл успешно загружен", INFO, null);
            alreadyImported.setVisible(false);

        } catch (Exception e) {
            setAlertStage("Ошибка", null, "Проверьте корректность значений в файле", ERROR, null);
            e.printStackTrace();
        }
        import1C.setDisable(true);
        monthYearBox.getItems().clear();
        monthYearBox.getItems().addAll(onecImportedRepository.findAll().stream().map(OnecImportedEntity::getMonthyear).sorted(monthComparator).collect(Collectors.toList()));
        monthYearBox.getSelectionModel().selectLast();
        monthYearBox.setDisable(monthYearBox.getItems().isEmpty());
        rollBack.setDisable(monthYearBox.getItems().isEmpty());
        noReportImported.setVisible(monthYearBox.getItems().isEmpty());


    }

    private static int countRows(Path csvFile, char separator) throws IOException {
        int rowCount = 0;
        try (CSVReader csvReader = new CSVReader(new InputStreamReader(Files.newInputStream(csvFile), StandardCharsets.UTF_8), separator)) {
            while (csvReader.readNext() != null) {
                rowCount++;
            }
        }
        return rowCount;
    }

    public void parseAndSaveCSV(File csvFile) throws Exception {
        val taskResourceCalculate = new Task<Integer>() {
            @Override
            protected Integer call() throws Exception {
                char separator = ';';
                int count = countRows(csvFile.toPath(), separator);
                double step = (double) 1 / count;
                double progress = 0;
                String[] headerRow;

                try (CSVReader csvReader = new CSVReader(new InputStreamReader(Files.newInputStream(csvFile.toPath()), StandardCharsets.UTF_8), separator)) {
                    headerRow = csvReader.readNext();

                    String[] tableHeaderRow = new String[7];
                    for (int i = 0; i < tableHeaderRow.length; i++) {
                        String r = returnRowName(headerRow[i]);
                        tableHeaderRow[i] = r;

                    }

                    String[] nextLine;
                    pgBar.setVisible(true);
                    pgBarLabel.setVisible(true);
                    while ((nextLine = csvReader.readNext()) != null) {

                        OnecEntity onec = new OnecEntity();
                        OnecIdEntity onecId = new OnecIdEntity();
                        if (nextLine[0] == null || nextLine[0].isEmpty() || nextLine[0].equals("Итого")) {
                            continue;
                        }
                        System.out.println("label: " + nextLine[0]);
                        label:
                        for (int i = 1; i <= tableHeaderRow.length; i++) {

                            switch (tableHeaderRow[i - 1]) {
                                case "num":
                                    System.out.println("num: " + nextLine[i - 1]);
                                    if (nextLine[i - 1] == null || nextLine[i - 1].isEmpty()) {
                                        break label;
                                    }
                                    onecId.setNum(nextLine[i - 1]);
                                    break;
                                case "fullname":
                                    System.out.println("fullname: " + nextLine[i - 1]);
                                    if (nextLine[i - 1] == null || nextLine[i - 1].isEmpty()) {
                                        break label;
                                    }
                                    onec.setFullname(nextLine[i - 1]);
                                    break;
                                case "monthYear":

                                    System.out.println("monthYear: " + nextLine[i - 1]);
                                    if (nextLine[i - 1] == null || nextLine[i - 1].isEmpty()) {
                                        break label;
                                    }
                                    monthYear = nextLine[i - 1];
                                    onecId.setMonthyear(monthYear);
                                    break;
                                case "worked":
                                    System.out.println("worked: " + nextLine[i - 1]);
                                    if (nextLine[i - 1] == null || nextLine[i - 1].isEmpty()) {
                                        nextLine[i - 1] = "0.0";
                                    }
                                    onec.setWorked(Double.parseDouble(nextLine[i - 1].replace(",", ".")));
                                    break;
                                case "vacation":
                                    System.out.println("vacation: " + nextLine[i - 1]);
                                    if (nextLine[i - 1] == null || nextLine[i - 1].isEmpty()) {
                                        nextLine[i - 1] = "0.0";
                                    }
                                    onec.setVacation(Double.parseDouble(nextLine[i - 1].replace(",", ".")));
                                    break;
                                case "hospital":
                                    System.out.println("hospital: " + nextLine[i - 1]);
                                    if (nextLine[i - 1] == null || nextLine[i - 1].isEmpty()) {
                                        nextLine[i - 1] = "0.0";
                                    }
                                    onec.setHospital(Double.parseDouble(nextLine[i - 1].replace(",", ".")));
                                    break;
                                case "total":
                                    System.out.println("total: " + nextLine[i - 1]);
                                    if (nextLine[i - 1] == null || nextLine[i - 1].isEmpty()) {
                                        nextLine[i - 1] = "0.0";
                                    }
                                    onec.setTotal(Double.parseDouble(nextLine[i - 1].replace(",", ".")));
                            }
                            System.out.println(i);
                        }
                        System.out.println("save 1");
                        onec.setId(onecId);
                        System.out.println(onec);
                        onecRepository.save(onec);
                        System.out.println("save");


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

    public void rollBack() {
        setDialogStage("Подтвердите выбор", null, "Вы действительно хотите удалить 1C отчёт за " + monthYearBox.getValue(), DialogController.DialogType.QUESTION);
        if (DialogController.result.equals("confirm")) {
            List<OnecEntity> monthYearList = onecRepository.findByMonthyear(monthYearBox.getValue());
            Optional<OnecImportedEntity> monthYearImported = onecImportedRepository.findById(monthYearBox.getValue());
            onecRepository.deleteAll(monthYearList);
            monthYearImported.ifPresent(onecImportedRepository::delete);
            monthYearBox.getItems().clear();
            List<OnecImportedEntity> onecImportedEntities = onecImportedRepository.findAll();
            monthYearBox.getItems().addAll(onecImportedEntities.stream().map(OnecImportedEntity::getMonthyear).sorted(monthComparator).collect(Collectors.toList()));
            monthYearBox.getSelectionModel().selectLast();
            monthYearBox.setDisable(onecImportedEntities.isEmpty());
            if (onecImportedEntities.isEmpty()) {
                noReportImported.setText("Нет загруженных отчётов");
                noReportImported.setVisible(true);
            } else {
                noReportImported.setVisible(false);
            }
            rollBack.setDisable(onecImportedEntities.isEmpty());
        }
    }

    public String returnRowName(String row) {
        String r = "";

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
        }
        return r;
    }

    Comparator<String> monthComparator = (m1, m2) -> {
        /*String m1Reversed = new StringBuilder(m1).reverse().toString();
        String m2Reversed = new StringBuilder(m2).reverse().toString();
        return m1Reversed.compareTo(m2Reversed);*/
        try {
            return sdf.parse(m1).compareTo(sdf.parse(m2));
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    };

    public void actionClose(ActionEvent actionEvent) {
        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.hide();
    }

    private void setAlertStage(String title, String header, String content, AlertController.AlertType type, GridPane expContent) {
        alertController.show(title, header, content, type, expContent);
        wasOpened = true;
    }

    private void setDialogStage(String title, String header, String content, DialogController.DialogType dialogType) {

        dialogController.show(title, header, content, dialogType);


    }

}
