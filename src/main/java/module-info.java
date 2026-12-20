module com.mycompany.smartaccessgym {
    requires javafx.controls;
    requires java.sql;
    requires bcrypt;
    requires org.xerial.sqlitejdbc;
    exports com.mycompany.smartaccessgym;
    exports com.mycompany.smartaccessgym.View;
}
