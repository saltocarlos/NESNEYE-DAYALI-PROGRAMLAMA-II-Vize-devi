import java.util.List;
import java.util.Scanner;

public class SmartLibraryApp {

    public static void main(String[] args) {

        Database database = new Database("jdbc:sqlite:smartlibrary.db");
        database.initialize();

        BookRepository bookRepo = new BookRepository(database);
        StudentRepository studentRepo = new StudentRepository(database);
        LoanRepository loanRepo = new LoanRepository(database);

        Scanner scanner = new Scanner(System.in);
        int choice = -1;

        while (choice != 0) {
            printMenu();
            System.out.print("Seçiminiz: ");
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                choice = -1;
            }

            switch (choice) {
                case 1:
                    System.out.print("Kitap adı: ");
                    String title = scanner.nextLine();
                    System.out.print("Yazar: ");
                    String author = scanner.nextLine();
                    System.out.print("Yıl: ");
                    int year = Integer.parseInt(scanner.nextLine());

                    Book newBook = new Book(title, author, year);
                    bookRepo.add(newBook);
                    break;

                case 2:
                    List<Book> books = bookRepo.getAll();
                    System.out.println("=== Kitaplar ===");
                    for (Book b : books) {
                        System.out.println(b);
                    }
                    if (books.isEmpty()) {
                        System.out.println("Kayıtlı kitap yok.");
                    }
                    break;

                case 3:
                    System.out.print("Öğrenci adı: ");
                    String name = scanner.nextLine();
                    System.out.print("Bölüm: ");
                    String department = scanner.nextLine();

                    Student newStudent = new Student(name, department);
                    studentRepo.add(newStudent);
                    break;

                case 4:
                    List<Student> students = studentRepo.getAll();
                    System.out.println("=== Öğrenciler ===");
                    for (Student s : students) {
                        System.out.println(s);
                    }
                    if (students.isEmpty()) {
                        System.out.println("Kayıtlı öğrenci yok.");
                    }
                    break;

                case 5:
                    System.out.print("Öğrenci ID: ");
                    int studentId = Integer.parseInt(scanner.nextLine());
                    System.out.print("Kitap ID: ");
                    int bookId = Integer.parseInt(scanner.nextLine());
                    System.out.print("Ödünç alınan tarih (örn: 2025-12-03): ");
                    String dateBorrowed = scanner.nextLine();

                    Student existingStudent = studentRepo.getById(studentId);
                    if (existingStudent == null) {
                        System.out.println("Geçersiz öğrenci ID.");
                        break;
                    }

                    Book existingBook = bookRepo.getById(bookId);
                    if (existingBook == null) {
                        System.out.println("Geçersiz kitap ID.");
                        break;
                    }

                    if (loanRepo.isBookOnLoan(bookId)) {
                        System.out.println("Bu kitap zaten ödünçte!");
                        break;
                    }

                    Loan newLoan = new Loan(bookId, studentId, dateBorrowed);
                    newLoan.setDateReturned(null);
                    loanRepo.add(newLoan);
                    break;

                case 6:
                    List<Loan> loans = loanRepo.getAll();
                    System.out.println("=== Ödünç Listesi ===");
                    for (Loan l : loans) {
                        System.out.println(l);
                    }
                    if (loans.isEmpty()) {
                        System.out.println("Hiç ödünç kaydı yok.");
                    }
                    break;

                case 7:
                    System.out.print("Ödünç ID: ");
                    int loanId = Integer.parseInt(scanner.nextLine());
                    System.out.print("İade tarihi (örn: 2025-12-10): ");
                    String dateReturned = scanner.nextLine();

                    loanRepo.updateReturnDate(loanId, dateReturned);
                    break;

                case 0:
                    System.out.println("Çıkış yapılıyor...");
                    break;

                default:
                    System.out.println("Geçersiz seçim. Tekrar deneyin.");
                    break;
            }

            System.out.println();
        }

        scanner.close();
    }

    private static void printMenu() {
        System.out.println("=== SmartLibrary - Akıllı Kütüphane Yönetim Sistemi ===");
        System.out.println("1. Kitap Ekle");
        System.out.println("2. Kitapları Listele");
        System.out.println("3. Öğrenci Ekle");
        System.out.println("4. Öğrencileri Listele");
        System.out.println("5. Kitap Ödünç Ver");
        System.out.println("6. Ödünç Listesini Görüntüle");
        System.out.println("7. Kitap Geri Teslim Al");
        System.out.println("0. Çıkış");
    }
}
