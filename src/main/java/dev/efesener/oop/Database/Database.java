package dev.efesener.oop.Database;

import io.github.cdimascio.dotenv.Dotenv;
import java.sql.*;


public class Database{
    String DB_URL;
    String DB_USER_NAME;
    String DB_PASSWORD;
    public Database(String dotEnvName){
        Dotenv dotenv = Dotenv.configure().directory("config").filename(dotEnvName).load();
        DB_URL = dotenv.get("DB_URL");
        DB_USER_NAME = dotenv.get("DB_USER");
        DB_PASSWORD = dotenv.get("DB_PASSWORD");
    }
    public Connection connect(){
        Connection connection;
        try{
        Class.forName("org.postgresql.Driver");
        connection = DriverManager.getConnection(DB_URL, DB_USER_NAME, DB_PASSWORD);
        }catch(SQLException e){
            e.printStackTrace();
            connection = null;

        }
        catch (ClassNotFoundException e){
            e.printStackTrace();
            connection = null;
        }
        return connection;
    }
}
