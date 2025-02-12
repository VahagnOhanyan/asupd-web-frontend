package motyrev.code.main;


import javafx.application.Application;
import motyrev.code.main.Main;
import net.rgielen.fxweaver.core.FxWeaver;
import net.rgielen.fxweaver.spring.SpringFxWeaver;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@SpringBootApplication
@ComponentScan(basePackages = "motyrev")
@EnableJpaRepositories(basePackages = "motyrev.repo")
@EntityScan(basePackages = "motyrev.domain")
@EnableScheduling
public class AsupdSpringApplication {
    static String os = System.getProperty("os.name").toLowerCase();
    static String userprofile = System.getenv("USERPROFILE");
    static String userProfileMac = System.getenv("HOME");

    public static void main(String[] args) {
        if (os.contains("mac")) {
            System.setProperty("logging.file.name", userProfileMac + "/logs/" + LocalDateTime.now() + ".log");
        } else if (os.contains("win")) {
            System.out.println("userprofile : " + userprofile);
            String formattedDateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
            System.setProperty("logging.file.name", userprofile + "/logs/" + formattedDateTime + ".log");
        }

        Application.launch(Main.class, args);
    }

    @Bean
    public FxWeaver fxWeaver(ConfigurableApplicationContext applicationContext) {
        // Would also work with javafx-weaver-core only:
        // return new FxWeaver(applicationContext::getBean, applicationContext::close);
        return new SpringFxWeaver(applicationContext);
    }

}
