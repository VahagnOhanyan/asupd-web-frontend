package motyrev.code.custom;

import javafx.scene.control.TableCell;
import javafx.scene.control.Tooltip;

public class TreeCell<S, T> extends TableCell<S, T> {


    @Override
    protected void updateItem(T item, boolean empty) {
        super.updateItem(item, empty);
        setText((String) item);
        if (item != null && ((String) item).contains("*")) {
            Tooltip tooltip = new Tooltip();
            tooltip.setText("У данного пользователя индивидуальная настройка доступа");
            setTooltip(tooltip);
        }

    }

}