import java.util.List;

public class DatasetReader {
    private DataSource dataSource;

    public DatasetReader(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<Book> getAllBooks() {
        return dataSource.getBooks();
    }
}
