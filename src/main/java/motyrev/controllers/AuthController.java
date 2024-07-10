package motyrev.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.Slf4j;
import motyrev.code.main.Main;
import motyrev.code.custom.ToggleSwitchCustom;
import motyrev.code.auth.UserAuthDetails;
import motyrev.code.auth.UserAuthDetailsService;
import motyrev.domain.UserEntity;
import motyrev.domain.UserInfoEntity;
import motyrev.repo.*;
import net.rgielen.fxweaver.core.FxControllerAndView;
import net.rgielen.fxweaver.core.FxWeaver;
import net.rgielen.fxweaver.core.FxmlView;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

import static motyrev.controllers.AlertController.AlertType.ERROR;
import static motyrev.controllers.AlertController.AlertType.INFO;

@Slf4j
@RequiredArgsConstructor
@Component
@FxmlView("auth.fxml")
public class AuthController {
    private final SystemBuildService systemBuildService;
    private final UserRepository userRepository;
    private final UserInfoRepository userInfoRepository;
    private final AlertController alertController;

    @FXML
    private TextField fldLogin;
    @FXML
    private PasswordField fldPass;
    @FXML
    private ImageView logoView;
    private final UserDetailsService userDetailsService;
    String userprofile = System.getenv("USERPROFILE");
    @Value("${version}")
    String version;
    private static String host;
    private static String port;
    private static String dbName;

    private Stage stage;
    @FXML
    public AnchorPane anchorPane;
    @FXML
    public ToggleSwitchCustom toggleSwitch;

    @FXML
    private void initialize() {
        fldPass.setOnKeyReleased(e -> {
            if (e.getCode().equals(KeyCode.ENTER)) {

                saveLogin();
                authentication();
            }
        });
        InputStream is = null;
        try {
            is = this.getClass().getResource("/images/logo.png").openStream();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        Image logo = new Image(is);
        logoView.setImage(logo);

        InputStream inp;
        Properties props = new Properties();

        try {
            inp = Files.newInputStream(Paths.get(userprofile + "\\ASUPD\\config\\userLogin.ini"));
            props.load(inp);
            if (props.getProperty("user_login") != null) {
                fldLogin.setText(props.getProperty("user_login"));
            }
        } catch (IOException e) {
            log.error(e.getMessage());
        }
    }

    public void actionButtonPressed(ActionEvent actionEvent) {
        Object source = actionEvent.getSource();

        if (!(source instanceof Button)) {
            return;
        }

        Button clickedButton = (Button) source;

        switch (clickedButton.getId()) {
            case "btnLogin":
                saveLogin();
                authentication();
                break;

            case "btnExit":
                System.exit(0);
                break;
        }
    }

    private void saveLogin() {

        File propDir = new File(userprofile + "\\ASUPD\\config");

        if (!propDir.exists()) {
            try {
                propDir.mkdirs();
            } catch (SecurityException se) {
                log.error(se.getMessage());
                se.printStackTrace();
            }
        }

        try {
            Properties properties = new Properties();
            properties.setProperty("user_login", fldLogin.getText());

            File file = new File(userprofile + "\\ASUPD\\config\\userLogin.ini");
            FileOutputStream fileOut = new FileOutputStream(file);
            properties.store(fileOut, "Autologin");
            fileOut.close();
        } catch (FileNotFoundException e) {
            log.error(e.getMessage());
            e.printStackTrace();
        } catch (IOException e) {
            log.error(e.getMessage());
            e.printStackTrace();
        }
    }

    private void authentication() {

        if (!systemBuildService.getSystemBuildVersion().equals("") || !systemBuildService.getSystemBuildVersion().equals(version.substring(2))) {
            if (!fldLogin.getText().equals("") && !fldPass.getText().equals("")) {
                Optional<UserInfoEntity> userInfoEntity = userInfoRepository.findByUserLoginAndUserPass(fldLogin.getText(), fldPass.getText());
                if (userInfoEntity.isPresent()) {
                    Optional<UserEntity> userEntity = userRepository.findByUserInfoId(userInfoEntity.get());
                    if (userEntity.isPresent()) {
                        initRoles(fldLogin.getText());
                        MainController.role = userInfoEntity.get().getUserRoleId().getUserRoleName();
                        MainController.authorities = ContextController.authorities;
                        MainController.who = ContextController.who;
                        Main.authStage.close();
                    } else {
                        setAlertStage("Ошибка аутентификации", null, "Проверьте правильность ввода данных для аутентификации", ERROR, null);
                    }
                } else {
                    setAlertStage("Ошибка аутентификации", null, "Проверьте правильность ввода данных для аутентификации", ERROR, null);

                }
            } else {
                setAlertStage("Ошибка аутентификации", null, "Введите данные для аутентификации", ERROR, null);
            }
        } else {
            setAlertStage("Ошибка аутентификации", null,
                    "Версия клиента не совпадает с версией базы данных. Обратитесь к системному администратору для обновления ПО.", ERROR, null);
        }
    }

    public void initRoles(String login) {
        UserDetails userDetails = userDetailsService.loadUserByUsername(login);
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);
        Map<String, Integer> authorities;
        authorities = SecurityContextHolder.getContext().getAuthentication().getAuthorities()
                .stream()
                .filter(e -> !e.getAuthority().startsWith("role_"))
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toMap(k -> k.substring(0, k.length() - 2), k -> {
                    int i = k.indexOf(":");
                    if (i > 0) {
                        return Integer.parseInt(k.substring(i + 1));
                    }
                    return 0;

                }));
        Map<String, Integer> roleAuthorities;
        roleAuthorities = SecurityContextHolder.getContext().getAuthentication().getAuthorities()
                .stream()
                .filter(e -> e.getAuthority().startsWith("role_"))
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toMap(k -> k.substring(5, k.length() - 2), k -> {
                    int i = k.indexOf(":");
                    if (i > 0) {
                        return Integer.parseInt(k.substring(i + 1));
                    }
                    return 0;

                }));
        Map<String, Integer> copyRoleAuthorities = new HashMap<>(roleAuthorities);
        for (Map.Entry<String, Integer> entry : authorities.entrySet()) {
            for (Map.Entry<String, Integer> role_entry : roleAuthorities.entrySet()) {
                if (cutPostFix(entry.getKey()).equals(cutPostFix(role_entry.getKey()))) {
                    copyRoleAuthorities.remove(role_entry.getKey());
                }
            }
        }

        ContextController.authorities = new HashMap<>();
        ContextController.authorities.putAll(authorities);
        ContextController.authorities.putAll(copyRoleAuthorities);

        UserAuthDetails userAuthDetails = (UserAuthDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Optional<UserInfoEntity> userInfo = userInfoRepository.findByUserLogin(userAuthDetails.getUsername());
        ////System.out.println("--0---"+userAuthDetails.getUsername()); 
        if (userInfo.isPresent()) {
            Optional<UserEntity> user = userRepository.findByUserInfoId(userInfo.get());
            user.ifPresent(userEntity -> {
                ContextController.who = userEntity.getUserFullname();
                ContextController.who_id = userEntity.getUserId();
                ContextController.who_id_number = userEntity.getUserIdNumber();
            });
            user.ifPresent(userEntity -> ContextController.userIdNumber = userEntity.getUserIdNumber());

            ////   System.out.println("--1---"+ContextController.who_id);
        }
    }


    private String cutPostFix(String privilegeName) {
        if (privilegeName.endsWith("Super_user")) {
            return privilegeName.replace("Super_user", "");
        }
        if (privilegeName.endsWith("AUP")) {
            return privilegeName.replace("AUP", "");
        }
        if (privilegeName.endsWith("PM")) {
            return privilegeName.replace("PM", "");
        }
        if (privilegeName.endsWith("DH")) {
            return privilegeName.replace("DH", "");
        }
        if (privilegeName.endsWith("LE")) {
            return privilegeName.replace("LE", "");
        }
        return privilegeName;
    }

    private void setAlertStage(String title, String header, String content, AlertController.AlertType type, GridPane expContent) {
        log.error(content);
        alertController.show(title, header, content, type, expContent);
    }

}