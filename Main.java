/** Application entry point. */
public class Main {
    public static void main(String[] args){Database database=new Database();database.seed();new App(database).run();}
}
