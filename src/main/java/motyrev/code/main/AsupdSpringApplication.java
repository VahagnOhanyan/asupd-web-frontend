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

@SpringBootApplication
@ComponentScan(basePackages = "motyrev")
@EnableJpaRepositories(basePackages = "motyrev.repo")
@EntityScan(basePackages = "motyrev.domain")
public class AsupdSpringApplication {
    static String os = System.getProperty("os.name").toLowerCase();
    static String userprofile = System.getenv("USERPROFILE");
    static String userProfileMac = System.getenv("HOME");

    public static void main(String[] args) {
        if (os.contains("mac")) {
            System.out.println("userProfileMac");
            System.out.println(userProfileMac);
            System.setProperty("logging.file.name", userProfileMac + "/logs/app.log");
        } else if (os.contains("win")) {
            System.out.println("userprofile");
            System.out.println(userprofile);
            System.setProperty("logging.file.name", userprofile + "/logs/app.log");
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
