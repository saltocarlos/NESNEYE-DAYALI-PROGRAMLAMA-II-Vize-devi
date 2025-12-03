import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LoanRepository extends BaseRepository {

    public LoanRepository(Database database) {
        super(database);
    }

    public void add(Loan loan) {
        String sql = "INSERT INTO loans(bookId, studentId, dateBorrowed, dateReturned) VALUES(?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, loan.getBookId());
            pstmt.setInt(2, loan.getStudentId());
            pstmt.setString(3, loan.getDateBorrowed());
            pstmt.setString(4, loan.getDateReturned());

            pstmt.executeUpdate();

            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                loan.setId(rs.getInt(1));
            }

            System.out.println("Ödünç kaydı eklendi: " + loan);
        } catch (SQLException e) {
            System.out.println("Ödünç eklerken hata: " + e.getMessage());
        }
    }

    public void update(Loan loan) {
        String sql = "UPDATE loans SET bookId = ?, studentId = ?, dateBorrowed = ?, dateReturned = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, loan.getBookId());
            pstmt.setInt(2, loan.getStudentId());
            pstmt.setString(3, loan.getDateBorrowed());
            pstmt.setString(4, loan.getDateReturned());
            pstmt.setInt(5, loan.getId());

            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                System.out.println("Ödünç kaydı güncellendi.");
            } else {
                System.out.println("Ödünç kaydı bulunamadı.");
            }

        } catch (SQLException e) {
            System.out.println("Ödünç güncellerken hata: " + e.getMessage());
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM loans WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                System.out.println("Ödünç kaydı silindi.");
            } else {
                System.out.println("Ödünç kaydı bulunamadı.");
            }
        } catch (SQLException e) {
            System.out.println("Ödünç silerken hata: " + e.getMessage());
        }
    }

    public Loan getById(int id) {
        String sql = "SELECT * FROM loans WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new Loan(
                        rs.getInt("id"),
                        rs.getInt("bookId"),
                        rs.getInt("studentId"),
                        rs.getString("dateBorrowed"),
                        rs.getString("dateReturned")
                );
            }
        } catch (SQLException e) {
            System.out.println("Ödünç getirirken hata: " + e.getMessage());
        }
        return null;
    }

    public List<Loan> getAll() {
        List<Loan> loans = new ArrayList<>();
        String sql = "SELECT * FROM loans";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Loan loan = new Loan(
                        rs.getInt("id"),
                        rs.getInt("bookId"),
                        rs.getInt("studentId"),
                        rs.getString("dateBorrowed"),
                        rs.getString("dateReturned")
                );
                loans.add(loan);
            }
        } catch (SQLException e) {
            System.out.println("Ödünçleri listelerken hata: " + e.getMessage());
        }
        return loans;
    }

    public boolean isBookOnLoan(int bookId) {
        String sql = "SELECT COUNT(*) AS cnt FROM loans " +
                     "WHERE bookId = ? AND (dateReturned IS NULL OR dateReturned = '')";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                int count = rs.getInt("cnt");
                return count > 0;
            }
        } catch (SQLException e) {
            System.out.println("Kitap ödünçte mi kontrol edilirken hata: " + e.getMessage());
        }
        return false;
    }

    public void updateReturnDate(int loanId, String dateReturned) {
        String sql = "UPDATE loans SET dateReturned = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, dateReturned);
            pstmt.setInt(2, loanId);

            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                System.out.println("Kitap iade edildi, tarih güncellendi.");
            } else {
                System.out.println("Ödünç kaydı bulunamadı.");
            }
        } catch (SQLException e) {
            System.out.println("İade tarihi güncellenirken hata: " + e.getMessage());
        }
    }
}
