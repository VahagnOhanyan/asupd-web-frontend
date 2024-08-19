package motyrev.code;


import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

import java.sql.*;

@Slf4j
@Service
@Scope("prototype")
public class DBconnection {
    Connection c = null;
    Statement stmt = null;
    Statement serviceStmt = null;
    ResultSet rs = null;
    ResultSet serviceRs = null;

    @Value("${spring.datasource.url}")
    private String url;
    @Value("${spring.datasource.username}")
    private String username;
    @Value("${spring.datasource.password}")
    private String password;

    public void openDB() {
        try {
            Class.forName("org.postgresql.Driver");
            c = DriverManager.getConnection(url, username, password);
            c.setAutoCommit(false);
            stmt = c.createStatement();
            serviceStmt = c.createStatement();
        } catch (Exception e) {
            log.error(e.getMessage());
            e.printStackTrace();
          /*  errorAlert.setTitle("Ошибка подключения");
            errorAlert.setHeaderText(null);
            errorAlert.setContentText("База данных не доступна, обратитесь к системному администратору.");
            errorAlert.showAndWait();*/
        }
    }

    public void query(String sql) {
        try {
            System.out.println(sql);
            rs = stmt.executeQuery(sql);
        } catch (SQLException e) {
            log.error(e.getMessage());
            e.printStackTrace();
        }
    }

    public void queryClose() {
        try {
            rs.close();
        } catch (SQLException e) {
            log.error(e.getMessage());
            e.printStackTrace();
        }
    }

    public void serviceQuery(String sql) {
        try {
            System.out.println(sql);
            serviceRs = serviceStmt.executeQuery(sql);
        } catch (SQLException e) {
            log.error(e.getMessage());
            e.printStackTrace();
        }
    }

    public void serviceQueryClose() {
        try {
            serviceRs.close();
        } catch (SQLException e) {
            log.error(e.getMessage());
            e.printStackTrace();
        }
    }

    public void closeDB() {
        try {
            stmt.close();
            serviceStmt.close();
            c.close();
        } catch (Exception e) {
            System.err.println(e.getClass().getName() + ": " + e.getMessage());
            System.exit(0);
        }
    }

    public Statement getServiceStmt() {
        return serviceStmt;
    }

    public void setServiceStmt(Statement serviceStmt) {
        this.serviceStmt = serviceStmt;
    }

    public ResultSet getServiceRs() {
        return serviceRs;
    }

    public void setServiceRs(ResultSet serviceRs) {
        this.serviceRs = serviceRs;
    }

    public Connection getC() {
        return c;
    }

    public void setC(Connection c) {
        this.c = c;
    }

    public Statement getStmt() {
        return stmt;
    }

    public void setStmt(Statement stmt) {
        this.stmt = stmt;
    }

    public ResultSet getRs() {
        return rs;
    }

    public void setRs(ResultSet rs) {
        this.rs = rs;
    }
}

