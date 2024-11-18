package motyrev.controllers;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Callback;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import motyrev.code.DBconnection;
import net.rgielen.fxweaver.core.FxmlView;
import org.springframework.stereotype.Component;


import java.util.ArrayList;

import static javafx.scene.control.TableView.CONSTRAINED_RESIZE_POLICY;
import static javafx.scene.control.TableView.UNCONSTRAINED_RESIZE_POLICY;

@Component
@Slf4j
@RequiredArgsConstructor
@FxmlView("comments.fxml")
public class CommentsController implements Controller {

    @FXML
    private Label lblTask;
    @FXML
    private Label lblStage;
    @FXML
    private Button copyButton;
    @FXML
    private TableView commentsView;

    private String tableColName;
    private String sql;
    private final AlertController alertController;
    private ObservableList<ObservableList> data = FXCollections.observableArrayList();


    //  final Clipboard clipboard = Clipboard.getSystemClipboard();
    final ClipboardContent content = new ClipboardContent();

    private final DBconnection dBconnection;

    String exemp = "";

    private Stage stage;
    @FXML
    public AnchorPane anchorPane;

    @FXML
    private void initialize() {

        stage = new Stage();
        stage.setScene(new Scene(anchorPane));
        stage.setMinHeight(200);
        stage.setMinWidth(630);
        stage.setResizable(false);
        stage.initModality(Modality.WINDOW_MODAL);
    }

    public void show(ArrayList<Object> history, int backCount, String title, String workNum, String workStage, String user) {

        addData(workNum, workStage, user);
        stage.setTitle(title);
        if (history != null) {
            history.add(history.size() - backCount + 1, this);
        }
        System.out.println("-------------");
        System.out.println("history: " + history);
        System.out.println("backCount: " + backCount);
        System.out.println("-------------");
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

    public void copyToClip() {

        if (!commentsView.getSelectionModel().isEmpty()) {
            for (int i = 0; i <= data.size() - 1; i++) {
                if (data.get(i) == commentsView.getSelectionModel().getSelectedItem()) {
                    exemp = (String) data.get(i).get(1);
                }
            }

            content.putString(exemp);
            //  clipboard.setContent(content);
        } else {
            setAlertStage("Не выбран комментарий", "", "Выберите комментарий и повторите попытку", AlertController.AlertType.INFO, null);
        }
    }

    public void addData(String task, String stage, String user) {

        formClear();

        lblTask.setTextFill(Color.BLUE);
        lblTask.setText("Задача: " + task);
        lblStage.setTextFill(Color.BLUE);
        lblStage.setText("Этап: " + stage);

        if(stage.isEmpty() && user.isEmpty()) {
            lblStage.setVisible(false);
            sql = "SELECT to_char(sn.stage_note_date, 'DD-MM-YYYY HH24:MI:SS'), sn.stage_note_text, u.user_fullname FROM public.stage_note sn " +
                    "left join public.user u on u.user_id = sn.user_id " +
                    "left join public.stage st on st.stage_id = sn.stage_id " +
                    "left join public.task t on t.task_id = st.task_id " +
                    "WHERE t.task_number = '" + task + "' " +
                    "ORDER BY sn.stage_note_date DESC";
        }else {
            if (!task.equals("Не проектная")) {
                sql = "SELECT to_char(sn.stage_note_date, 'DD-MM-YYYY HH24:MI:SS'), sn.stage_note_text, u.user_fullname FROM public.stage_note sn " +
                        "left join public.user u on u.user_id = sn.user_id " +
                        "WHERE stage_id = (SELECT stage_id FROM public.stage s " +
                        "join public.task t on t.task_id = s.task_id " +
                        "join public.stage_type st on st.stage_type_id = s.stage_type_id " +
                        "WHERE t.task_number = '" + task + "' AND st.stage_type_name = '" + stage + "') AND u.user_id_number = '" + user.substring(0, user.indexOf(",")) + "'";
            } else {
                sql = "SELECT to_char(sn.user_stage_note_date, 'DD-MM-YYYY HH24:MI:SS'), sn.user_stage_note_text, u.user_fullname FROM public.user_stage_note sn " +
                        "left join public.user u on u.user_id = sn.user_id " +
                        "WHERE user_stage_id = (SELECT user_stage_id FROM public.user_stage s " +
                        "join public.user ur on ur.user_id = s.user_id " +
                        "join public.user_stage_type st on st.user_stage_type_id = s.user_stage_type_id " +
                        "WHERE ur.user_id_number = '" + user.substring(0, user.indexOf(",")) + "' AND st.user_stage_type_name = '" + stage + "')";
            }
        }
        tableGenerator(sql);
    }

    private void tableGenerator(String sql) {
        commentsView.getSelectionModel().clearSelection();
        commentsView.getColumns().clear();
        commentsView.setColumnResizePolicy(UNCONSTRAINED_RESIZE_POLICY);
        data.clear();
        dBconnection.openDB();
        dBconnection.query(sql);

        try {
            for (int i = 0; i < dBconnection.getRs().getMetaData().getColumnCount(); i++) {
                final int j = i;
                tableColName = dBconnection.getRs().getMetaData().getColumnName(i + 1);
                generateColName(dBconnection.getRs().getMetaData().getColumnName(i + 1));
                TableColumn tableColumn = new TableColumn(tableColName);

                tableColumn.setCellValueFactory((Callback<TableColumn.CellDataFeatures<ObservableList, String>, ObservableValue<String>>) param -> new SimpleStringProperty((String) param.getValue().get(j)));

                tableColumn.setCellFactory(new Callback<TableColumn, TableCell>() {

                    public TableCell call(TableColumn param) {

                        return new TableCell<ObservableList, String>() {

                            private final Text newText;

                            {
                                newText = new Text();
                                newText.wrappingWidthProperty().bind(tableColumn.widthProperty());
                            }

                            @Override
                            public void updateItem(String item, boolean empty) {
                                super.updateItem(item, empty);

                                setPrefHeight(Control.USE_COMPUTED_SIZE);

                                if (empty || item == null) {
                                    newText.setText("");
                                    setGraphic(newText);
                                    setStyle("");
                                } else {
                                    newText.setText(item);
                                    setGraphic(newText);
                                }
                            }
                        };
                    }
                });

                commentsView.getColumns().addAll(tableColumn);


            }
            //наполнение observableList данными из базы
            while (dBconnection.getRs().next()) {
                ObservableList<String> row = FXCollections.observableArrayList();
                for (int i = 1; i <= dBconnection.getRs().getMetaData().getColumnCount(); i++) {
                    row.add(dBconnection.getRs().getString(i));
                }
                data.add(row);
            }
            dBconnection.queryClose();
            dBconnection.closeDB();
            //Добавление данных в TableView

            commentsView.setItems(data);

            commentsView.setColumnResizePolicy(CONSTRAINED_RESIZE_POLICY);
        } catch (Exception e) {
            log.error(e.getMessage());
            e.printStackTrace();
        }
    }

    private void generateColName(String bdColName) {
        switch (bdColName) {
            case "to_char":
                tableColName = "Дата";
                break;
            case "stage_note_text":
                tableColName = "Комментарий";
                break;
            case "user_fullname":
                tableColName = "Пользователь";
                break;
            case "user_stage_note_text":
                tableColName = "Комментарий";
                break;
        }
    }

    private void setAlertStage(String title, String header, String content, AlertController.AlertType type, GridPane expContent) {
        alertController.show(title, header, content, type, expContent);
    }

    private void formClear() {
        commentsView.getColumns().clear();
        data.clear();
        sql = "";
    }

    public void actionClose(ActionEvent actionEvent) {
        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.hide();
    }
}