module jdbcfirstclass.gpanne {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires com.microsoft.sqlserver.jdbc;   // driver JDBC SQL Server

    opens jdbcfirstclass.gpanne to javafx.fxml;
    opens jdbcfirstclass.gpanne.controller to javafx.fxml;
    exports jdbcfirstclass.gpanne;
    exports jdbcfirstclass.gpanne.model;
    exports jdbcfirstclass.gpanne.dao;
    exports jdbcfirstclass.gpanne.dao.impl;
    exports jdbcfirstclass.gpanne.util;
}
