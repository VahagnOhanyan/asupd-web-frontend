package motyrev.code.custom;

import javafx.scene.control.Hyperlink;
import javafx.scene.control.ListCell;
import motyrev.controllers.TechActLinkController;
import net.rgielen.fxweaver.core.FxWeaver;

public class ListButtonCell extends ListCell<String> {
    private final FxWeaver fxWeaver;

    public ListButtonCell(FxWeaver fxWeaver) {
        this.fxWeaver = fxWeaver;
    }

    protected void updateItem(String item, boolean empty) {
        super.updateItem(item, empty);
        if (empty || item == null) {
            setText(null);
            setGraphic(null);
        } else {
            String techActNumber = item.substring(0, item.indexOf(","));
            Hyperlink link = new Hyperlink(item.substring(0, item.indexOf(", ")));
            link.setOnMouseClicked(ev -> {
                if (ev.getClickCount() == 1) {
                    setTechActLinkStage(techActNumber);

                }
            });
            setGraphic(link);
            setText(item.substring(item.indexOf(", ") + 1));

        }
    }

    private void setTechActLinkStage(String techActNumber) {
        fxWeaver.loadController(TechActLinkController.class).show("Привязка задач", techActNumber, "");
    }


}
