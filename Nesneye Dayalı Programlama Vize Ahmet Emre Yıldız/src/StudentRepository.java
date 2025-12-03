import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentRepository extends BaseRepository {

    public StudentRepository(Database database) {
        super(database);
    }

    public void add(Student student) {
        String sql = "INSERT INTO students(name, department) VALUES(?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, student.getName());
            pstmt.setString(2, student.getDepartment());
            pstmt.executeUpdate();

            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                student.setId(rs.getInt(1));
            }

            System.out.println("Öğrenci eklendi: " + student);
        } catch (SQLException e) {
            System.out.println("Öğrenci eklerken hata: " + e.getMessage());
        }
    }

    public void update(Student student) {
        String sql = "UPDATE students SET name = ?, department = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, student.getName());
            pstmt.setString(2, student.getDepartment());
            pstmt.setInt(3, student.getId());
            int affected = pstmt.executeUpdate();

            if (affected > 0) {
                System.out.println("Öğrenci güncellendi.");
            } else {
                System.out.println("Öğrenci bulunamadı.");
            }
        } catch (SQLException e) {
            System.out.println("Öğrenci güncellerken hata: " + e.getMessage());
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM students WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                System.out.println("Öğrenci silindi.");
            } else {
                System.out.println("Öğrenci bulunamadı.");
            }
        } catch (SQLException e) {
            System.out.println("Öğrenci silerken hata: " + e.getMessage());
        }
    }

    public Student getById(int id) {
        String sql = "SELECT * FROM students WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new Student(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("department")
                );
            }
        } catch (SQLException e) {
            System.out.println("Öğrenci getirirken hata: " + e.getMessage());
        }
        return null;
    }

    public List<Student> getAll() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Student student = new Student(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("department")
                );
                students.add(student);
            }
        } catch (SQLException e) {
            System.out.println("Öğrencileri listelerken hata: " + e.getMessage());
        }
        return students;
    }
}
