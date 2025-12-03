import java.sql.Connection;
import java.sql.SQLException;

public abstract class BaseRepository {

    protected Database database;  // kompozisyon

    public BaseRepository(Database database) {
        this.database = database;
    }

    protected Connection getConnection() throws SQLException {
        return database.getConnection();
    }
}
