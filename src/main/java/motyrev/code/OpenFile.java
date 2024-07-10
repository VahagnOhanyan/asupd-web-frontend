package motyrev.code;

import lombok.extern.slf4j.Slf4j;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

@Slf4j
public class OpenFile {
    static String helpPath = "src/main/resources/help/Руководство по_АСУ_ПД_Сотрудник.pdf";
    static String whatsNewPath = "src/main/resources/help/whatsnew.txt";
    static File whatsNew = new File(whatsNewPath);
    static File help = new File(helpPath);

    public static void openFile(String file) {
        Desktop desktop = null;
        try {
            if (file.equals("whatsNew")) {
                if (Desktop.isDesktopSupported()) {
                    desktop = Desktop.getDesktop();
                }
                if (desktop != null) {
                    desktop.open(whatsNew);
                } else {
                    String absolutePath = whatsNew.getAbsolutePath().replaceAll("\\\\([^\\\\]+)", "\\\\\"$1\"");
                    Runtime.getRuntime().exec("cmd /c start " + absolutePath);
                }
            } else {
                if (Desktop.isDesktopSupported()) {
                    desktop = Desktop.getDesktop();
                }
                if (desktop != null) {
                    desktop.open(help);
                } else {
                    String absolutePath = help.getAbsolutePath().replaceAll("\\\\([^\\\\]+)", "\\\\\"$1\"");
                    Runtime.getRuntime().exec("cmd /c start " + absolutePath);
                }
            }
        } catch (IOException e) {
            log.error(e.getMessage());
            e.printStackTrace();
        }
    }
}
