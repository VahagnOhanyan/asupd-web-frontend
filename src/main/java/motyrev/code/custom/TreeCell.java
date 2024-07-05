package motyrev.code.custom;

import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.text.Text;
import motyrev.controllers.TableColumnController;
import motyrev.domain.TaskExecutorEntity;
import motyrev.domain.TaskPlanEntity;
import motyrev.repo.TaskExecutorRepository;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;

public class TreeCell<S> extends TableCell<S, String> {
    private GregorianCalendar date = new GregorianCalendar();
    GregorianCalendar currentDate = new GregorianCalendar();
    String prevNode;
    TableColumn<TableColumnController, String> tableCol;
    private final Text newText = new Text();

    public TreeCell(TableColumn<TableColumnController, String> tableCol, String prevNode) {
        this.tableCol = tableCol;
        this.prevNode = prevNode;

    }

    public TreeCell(TableColumn<TableColumnController, String> tableCol, String prevNode, GregorianCalendar date) {
        this.tableCol = tableCol;
        this.prevNode = prevNode;
        this.date = date;
    }

    @Override
    protected void updateItem(String item, boolean empty) {
        super.updateItem(item, empty);
        setText(item);
        if (item != null && item.contains("*")) {
            Tooltip tooltip = new Tooltip();
            tooltip.setText("У данного пользователя индивидуальная настройка доступа");
            setTooltip(tooltip);
        }
        if (prevNode.equals("Табель")) {

            if (item != null) {
                if ((tableCol.getText().equals("МП") || tableCol.getText().equals("НО") || tableCol.getText().equals("В")) && item.equals("Нет") && date.before(currentDate)) {
                    setStyle("-fx-background-color: #f3bf63;");
                }else{
                    setStyle("");
                }
                if(tableCol.getText().startsWith("%") ){
                    if(item.startsWith("100")){
                        setStyle("-fx-background-color: #B4C6E7;");
                    }else{
                        setStyle("-fx-background-color: #F7CAAC;");
                    }
                }
            } else {
                setStyle("");
            }
        }
        if (prevNode.equals("Мои задачи") || prevNode.equals("В работе") || prevNode.equals("Выполнено") || prevNode.equals("Проверено") ||
                prevNode.equals("Утверждено") || prevNode.equals("В ожидании")) {
            if (tableCol.getText().equals("Наименование задачи")) {
                setPrefHeight(Control.USE_COMPUTED_SIZE);
                setPrefWidth(550);
                newText.wrappingWidthProperty().bind(widthProperty());
                if (empty || item == null) {
                    newText.setText("");
                    setGraphic(newText);
                    setStyle("");
                } else {
                    newText.setText(item);
                    setGraphic(newText);
                }

            }
            System.out.println("TreeCell: " + tableCol.getText());
            if (tableCol.getText().contains("ID")) {
                System.out.println("right");
                setStyle("-fx-alignment: CENTER-RIGHT;");
            }
        }
    }

}