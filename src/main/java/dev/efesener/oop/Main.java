package dev.efesener.oop;

import dev.efesener.oop.Database.Database;

public class Main{
    void main() throws Exception{
        Database db = new Database(".env.dev");
        IO.println(db.connect());
    }

}
