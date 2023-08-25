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

import java.util.List;

public class TreeCell<S> extends TableCell<S, String> {
    String prevNode;
    TableColumn<TableColumnController, String> tableCol;
    private final Text newText = new Text();

    public TreeCell(TableColumn<TableColumnController, String> tableCol, String prevNode) {
        this.tableCol = tableCol;
        this.prevNode = prevNode;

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
        } else {
            if (tableCol.getText().equals("ФИО") || tableCol.getText().equals("Номер контракта") || tableCol.getText().equals("Проект") ||
                    tableCol.getText().equals("Название контракта")
                    || tableCol.getText().equals("Полное наименование") || tableCol.getText().equals("Номер заявки") ||
                    tableCol.getText().equals("Описание заявки")) {

            } else {
                setStyle("-fx-alignment: CENTER;");
            }
        }
    }

}