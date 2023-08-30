package motyrev.code.custom;

import com.sun.javafx.collections.ObservableListWrapper;
import javafx.scene.control.ListCell;
import motyrev.controllers.TechActLinkController;
import net.rgielen.fxweaver.core.FxWeaver;

public class ListButtonCell extends ListCell<String> {
    private final FxWeaver fxWeaver;
    String requestNum;

    public ListButtonCell(FxWeaver fxWeaver) {
        this.fxWeaver = fxWeaver;
    }

    protected void updateItem(String item, boolean empty) {
        super.updateItem(item, empty);
        if (empty || item == null) {
            setText(null);
        } else {

            setText(item);
            String techActNumber = item.substring(0, item.indexOf(","));
            setOnMouseClicked(event -> {
                if (event.getClickCount() == 1) {
                    setTechActLinkStage(techActNumber);
                }
            });
        }
    }

    private void setTechActLinkStage(String techActNumber) {
        fxWeaver.loadController(TechActLinkController.class).show("Привязка задач", techActNumber, "");
    }
}
