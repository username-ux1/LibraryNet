package librarynet.app;

import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import librarynet.dsa.LibraryAlgorithms;
import librarynet.entity.ActivitySlot;
import librarynet.entity.Book;
import librarynet.entity.BorrowRecord;
import librarynet.entity.DigitalResource;
import librarynet.entity.Member;
import librarynet.entity.Reservation;
import librarynet.generator.DatasetGenerator;
import librarynet.service.AnalyticsService;
import librarynet.service.BorrowingService;
import librarynet.service.CatalogService;
import librarynet.service.MemberService;
import librarynet.service.PdfExportService;
import librarynet.service.RecommendationService;
import librarynet.service.ReportService;
import librarynet.service.ReservationService;
import librarynet.util.DataStore;

public class LibraryNetApp {
    private DataStore data;
    private CatalogService catalogService;
    private MemberService memberService;
    private BorrowingService borrowingService;
    private ReservationService reservationService;
    private RecommendationService recommendationService;
    private AnalyticsService analyticsService;
    private ReportService reportService;
    private PdfExportService pdfExportService;

    public static void main(String[] args) throws Exception {
        LibraryNetApp app = new LibraryNetApp();
        app.start();
        app.showMainMenu();
    }

    private void start() throws Exception {
        if (!new File("data/books.csv").exists()) {
            DatasetGenerator.main(new String[0]);
        }

        data = DataStore.load();
        catalogService = new CatalogService(data.books);
        memberService = new MemberService(data.members);
        borrowingService = new BorrowingService(data.records);
        reservationService = new ReservationService(data.reservations);
        recommendationService = new RecommendationService();
        analyticsService = new AnalyticsService(data.books, data.records);
        reportService = new ReportService(catalogService, analyticsService);
        pdfExportService = new PdfExportService();
    }

    private void showMainMenu() {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n==================================================");
            System.out.println("LibraryNet Main Menu");
            System.out.println("==================================================");
            System.out.println("Type one option number and press Enter.");
            System.out.println();
            System.out.println("1  View Catalog Sample");
            System.out.println("2  Search Books");
            System.out.println("3  Member Management");
            System.out.println("4  Borrowing Records");
            System.out.println("5  Reservations and Scheduling");
            System.out.println("6  Topics and Recommendations");
            System.out.println("7  Analytics and Sorting");
            System.out.println("8  Reports");
            System.out.println("9  Digital Resources");
            System.out.println("10 Export Data as PDF");
            System.out.println("0  Exit");

            int choice = readNumber(scanner, "Enter your choice (0-10): ", 0, 10);

            if (choice == 0) {
                System.out.println("Thank you for using LibraryNet.");
                break;
            }

            if (choice == 1) {
                viewCatalog(scanner);
            } else if (choice == 2) {
                searchMenu(scanner);
            } else if (choice == 3) {
                memberMenu(scanner);
            } else if (choice == 4) {
                borrowMenu(scanner);
            } else if (choice == 5) {
                reservationMenu(scanner);
            } else if (choice == 6) {
                topicMenu(scanner);
            } else if (choice == 7) {
                analyticsMenu(scanner);
            } else if (choice == 8) {
                reportMenu(scanner);
            } else if (choice == 9) {
                resourceMenu(scanner);
            } else {
                pdfExportMenu(scanner);
            }

            pause(scanner);
        }
    }

    private void viewCatalog(Scanner scanner) {
        System.out.println("You selected: View Catalog Sample");
        int count = readNumber(scanner, "How many books should be displayed? Enter 1-20: ", 1, 20);
        printBooks(data.books, count);
    }

    private void searchMenu(Scanner scanner) {
        while (true) {
            System.out.println("\nSearch Books Menu");
            System.out.println("1  Search by Book ID");
            System.out.println("2  Search by Title keyword or phrase");
            System.out.println("3  Search by exact Author");
            System.out.println("4  Search by Topic/Category");
            System.out.println("5  Search by Publication Year Range");
            System.out.println("6  Advanced Search: Category + Year Range");
            System.out.println("7  Sort by Title");
            System.out.println("8  Sort by Popularity");
            System.out.println("0  Back");

            int choice = readNumber(scanner, "Enter search choice (0-8): ", 0, 8);

            if (choice == 0) {
                return;
            }

            if (choice == 1) {
                int id = readNumber(scanner, "Enter Book ID from 1-" + data.books.size() + ": ", 1, data.books.size());
                Book book = catalogService.id(id);
                System.out.println(book == null ? "Book not found." : book.details());
            } else if (choice == 2) {
                String title = readText(scanner, "Enter title keyword or phrase (example Harry Potter): ");
                printBooks(catalogService.title(title), 10);
            } else if (choice == 3) {
                String author = readText(scanner, "Enter exact author (example J K Rowling): ");
                printBooks(catalogService.author(author), 10);
            } else if (choice == 4) {
                printCategories();
                String category = readText(scanner, "Enter category exactly as shown: ");
                printBooks(catalogService.category(category), 10);
            } else if (choice == 5) {
                int startYear = readNumber(scanner, "Enter start year 1980-2026: ", 1980, 2026);
                int endYear = readNumber(scanner, "Enter end year " + startYear + "-2026: ", startYear, 2026);
                printBooks(catalogService.years(startYear, endYear), 10);
            } else if (choice == 6) {
                printCategories();
                String category = readText(scanner, "Enter category: ");
                int startYear = readNumber(scanner, "Enter start year 1980-2026: ", 1980, 2026);
                int endYear = readNumber(scanner, "Enter end year " + startYear + "-2026: ", startYear, 2026);
                printBooks(catalogService.advanced(category, startYear, endYear), 10);
            } else if (choice == 7) {
                printBooks(catalogService.sortTitle(), 10);
            } else {
                printBooks(catalogService.sortPopularity(), 10);
            }
        }
    }

    private void memberMenu(Scanner scanner) {
        while (true) {
            System.out.println("\nMember Management");
            System.out.println("Existing IDs: 1-" + memberService.count());
            System.out.println("1  Register Member");
            System.out.println("2  View Member");
            System.out.println("3  View Total Members");
            System.out.println("4  Delete Member");
            System.out.println("0  Back");

            int choice = readNumber(scanner, "Enter member choice (0-4): ", 0, 4);

            if (choice == 0) {
                return;
            }

            if (choice == 1) {
                String name = readText(scanner, "Enter name: ");
                String email = readText(scanner, "Enter email: ");
                String phone = readText(scanner, "Enter 10-digit phone: ");
                String type = readText(scanner, "Enter type Student/Faculty/Researcher/Guest: ");
                int id = 100000 + memberService.count();

                memberService.add(new Member(id, name, email, phone, type, LocalDate.now().toString()));
                System.out.println("Member registered. New Member ID: " + id);
            } else if (choice == 2) {
                int id = readNumber(scanner, "Enter Member ID: ", 1, 999999);
                Member member = memberService.get(id);
                System.out.println(member == null ? "Member not found." : member.details());
            } else if (choice == 3) {
                System.out.println("Total members: " + memberService.count());
            } else {
                int id = readNumber(scanner, "Enter Member ID to delete: ", 1, 999999);
                System.out.println(memberService.delete(id) ? "Member deleted." : "Member not found.");
            }
        }
    }

    private void borrowMenu(Scanner scanner) {
        while (true) {
            System.out.println("\nBorrowing Records");
            System.out.println("Book IDs: 1-" + data.books.size()
                    + " | Member IDs: 1-" + memberService.count()
                    + " | Record IDs: 1-" + borrowingService.count());
            System.out.println("1  Issue Book");
            System.out.println("2  Return Book by Record ID");
            System.out.println("3  Return Book by Book ID + Member ID");
            System.out.println("4  Renew Book");
            System.out.println("5  View Member Borrow History");
            System.out.println("6  View Active Borrow Records");
            System.out.println("7  View Due Reminders and Current Fines");
            System.out.println("8  View Total Records");
            System.out.println("0  Back");

            int choice = readNumber(scanner, "Enter borrowing choice (0-8): ", 0, 8);

            if (choice == 0) {
                return;
            }

            if (choice == 1) {
                int bookId = readNumber(scanner, "Enter Book ID to issue: ", 1, data.books.size());
                int memberId = readNumber(scanner, "Enter Member ID: ", 1, 999999);
                BorrowingService.IssueResult result = borrowingService.issueDetailed(bookId, memberId);
                System.out.println(result.message());
            } else if (choice == 2) {
                int recordId = readNumber(scanner,
                        "Enter active Borrow Record ID. Choose option 6 if you need examples: ",
                        1,
                        borrowingService.count());
                BorrowingService.ReturnResult result = borrowingService.returnedDetailed(recordId);
                System.out.println(result.message());
            } else if (choice == 3) {
                int bookId = readNumber(scanner, "Enter Book ID to return: ", 1, data.books.size());
                int memberId = readNumber(scanner, "Enter Member ID who borrowed it: ", 1, 999999);
                BorrowingService.ReturnResult result = borrowingService.returnByBookAndMember(bookId, memberId);
                System.out.println(result.message());
            } else if (choice == 4) {
                int recordId = readNumber(scanner,
                        "Enter active Borrow Record ID. Choose option 6 if you need examples: ",
                        1,
                        borrowingService.count());
                System.out.println(borrowingService.renew(recordId)
                        ? "Renewed for 7 days and saved."
                        : "Record not found or already returned.");
            } else if (choice == 5) {
                int memberId = readNumber(scanner, "Enter Member ID to view history: ", 1, 999999);
                List<BorrowRecord> records = borrowingService.history(memberId);
                System.out.println("Records found: " + records.size());
                for (int i = 0; i < records.size() && i < 15; i++) {
                    System.out.println("  " + records.get(i).details());
                }
            } else if (choice == 6) {
                List<BorrowRecord> records = borrowingService.activeRecords(15);
                System.out.println("Active issued records you can return/renew: " + records.size());
                for (BorrowRecord record : records) {
                    System.out.println("  " + record.details());
                }
            } else if (choice == 7) {
                int memberId = readNumber(scanner, "Enter Member ID for reminders/fines: ", 1, 999999);
                List<BorrowRecord> records = borrowingService.reminders(memberId);
                System.out.println("Reminder records found: " + records.size());
                for (int i = 0; i < records.size() && i < 15; i++) {
                    System.out.println("  " + records.get(i).reminder(LocalDate.now()));
                }
            } else {
                System.out.println("Total borrow records: " + borrowingService.count());
            }
        }
    }

    private void reservationMenu(Scanner scanner) {
        while (true) {
            System.out.println("\nReservations and Scheduling");
            System.out.println("1  Reserve Book");
            System.out.println("2  Cancel Reservation");
            System.out.println("3  View Member Reservations");
            System.out.println("4  Schedule Resource Slots");
            System.out.println("0  Back");

            int choice = readNumber(scanner, "Enter reservation choice (0-4): ", 0, 4);

            if (choice == 0) {
                return;
            }

            if (choice == 1) {
                int bookId = readNumber(scanner, "Enter Book ID: ", 1, data.books.size());
                int memberId = readNumber(scanner, "Enter Member ID: ", 1, 999999);
                System.out.println(reservationService.reserve(bookId, memberId).details());
            } else if (choice == 2) {
                int id = readNumber(scanner, "Enter Reservation ID: ", 1, 999999);
                System.out.println(reservationService.cancel(id) ? "Cancelled." : "Not found.");
            } else if (choice == 3) {
                int memberId = readNumber(scanner, "Enter Member ID: ", 1, 999999);
                List<Reservation> reservations = reservationService.member(memberId);
                System.out.println("Found: " + reservations.size());
                for (Reservation reservation : reservations) {
                    System.out.println("  " + reservation.details());
                }
            } else {
                List<ActivitySlot> slots = reservationService.schedule(data.activities);
                System.out.println("Selected non-overlapping slots: " + slots.size());
                for (int i = 0; i < slots.size() && i < 10; i++) {
                    System.out.println("  " + slots.get(i).name + " " + slots.get(i).start + "-" + slots.get(i).end);
                }
            }
        }
    }

    private void topicMenu(Scanner scanner) {
        while (true) {
            System.out.println("\nTopics and Recommendations");
            System.out.println("Topic IDs: 1-30 | Book IDs: 1-" + data.books.size());
            System.out.println("1  List Topics");
            System.out.println("2  Recommend Related Topics");
            System.out.println("3  Recommend Related Books");
            System.out.println("4  Explore Citation Network");
            System.out.println("5  Check Citation Cycle");
            System.out.println("6  Shortest Topic Path");
            System.out.println("7  Reading Order");
            System.out.println("0  Back");

            int choice = readNumber(scanner, "Enter topic choice (0-7): ", 0, 7);

            if (choice == 0) {
                return;
            }

            if (choice == 1) {
                for (int i = 0; i < data.topics.size() && i < 15; i++) {
                    System.out.println("  " + data.topics.get(i).details());
                }
            } else if (choice == 2) {
                int topicId = readNumber(scanner, "Enter Topic ID 1-30: ", 1, 30);
                System.out.println("Related topic IDs: " + recommendationService.topics(topicId));
            } else if (choice == 3) {
                int bookId = readNumber(scanner, "Enter Book ID 1-" + data.books.size() + ": ", 1, data.books.size());
                System.out.println("Related book IDs: " + recommendationService.books(bookId));
            } else if (choice == 4) {
                int bookId = readNumber(scanner, "Enter Book ID: ", 1, data.books.size());
                System.out.println("DFS path: " + recommendationService.explore(bookId));
            } else if (choice == 5) {
                System.out.println("Citation cycle detected: " + recommendationService.cycle());
            } else if (choice == 6) {
                int source = readNumber(scanner, "Enter source Topic ID: ", 1, 30);
                int destination = readNumber(scanner, "Enter destination Topic ID: ", 1, 30);
                System.out.println("Shortest distance: " + recommendationService.shortest(source, destination));
            } else {
                System.out.println("Reading order: " + recommendationService.readingOrder());
            }
        }
    }

    private void analyticsMenu(Scanner scanner) {
        while (true) {
            System.out.println("\nAnalytics and Sorting");
            System.out.println("1  Borrowing Trend for Day Range");
            System.out.println("2  Cumulative Borrow Count");
            System.out.println("3  Top Borrowed Books");
            System.out.println("4  Category Statistics");
            System.out.println("5  Reading Trend Growth");
            System.out.println("6  Acquisition Budget");
            System.out.println("0  Back");

            int choice = readNumber(scanner, "Enter analytics choice (0-6): ", 0, 6);

            if (choice == 0) {
                return;
            }

            if (choice == 1) {
                int startDay = readNumber(scanner, "Enter start day 0-365: ", 0, 365);
                int endDay = readNumber(scanner, "Enter end day " + startDay + "-365: ", startDay, 365);
                System.out.println("Borrow count: " + analyticsService.trend(startDay, endDay));
            } else if (choice == 2) {
                int day = readNumber(scanner, "Enter day 1-365: ", 1, 365);
                System.out.println("Cumulative count: " + analyticsService.cumulative(day));
            } else if (choice == 3) {
                printBooks(analyticsService.top(10), 10);
            } else if (choice == 4) {
                System.out.println(analyticsService.categories());
            } else if (choice == 5) {
                System.out.println("LIS length: " + analyticsService.lis(data.trends));
            } else {
                int budget = readNumber(scanner, "Enter budget: ", 1, 1000000);
                System.out.println("Maximum acquisition value: " + LibraryAlgorithms.knapsack(data.acquisitions, budget));
            }
        }
    }

    private void reportMenu(Scanner scanner) {
        while (true) {
            System.out.println("\nReports");
            System.out.println("1  Usage Report");
            System.out.println("2  Inventory Report");
            System.out.println("3  Popular Books Report");
            System.out.println("0  Back");

            int choice = readNumber(scanner, "Enter report choice (0-3): ", 0, 3);

            if (choice == 0) {
                return;
            }

            if (choice == 1) {
                System.out.println(reportService.usage());
            } else if (choice == 2) {
                System.out.println(reportService.inventory());
            } else {
                System.out.println(reportService.popular());
            }
        }
    }

    private void pdfExportMenu(Scanner scanner) {
        while (true) {
            System.out.println("\nExport Data as PDF");
            System.out.println("PDF files will be saved inside the exports folder.");
            System.out.println("1  Export Usage Report");
            System.out.println("2  Export Inventory Report");
            System.out.println("3  Export Popular Books Report");
            System.out.println("4  Export Catalog Sample");
            System.out.println("5  Export Book Search Results");
            System.out.println("6  Export Member Borrow History");
            System.out.println("7  Export Active Borrow Records");
            System.out.println("8  Export Due Reminders and Current Fines");
            System.out.println("9  Export Digital Resources Sample");
            System.out.println("0  Back");

            int choice = readNumber(scanner, "Enter PDF export choice (0-9): ", 0, 9);

            if (choice == 0) {
                return;
            }

            if (choice == 1) {
                exportPdf("LibraryNet Usage Report", linesFromText(reportService.usage()), "usage_report");
            } else if (choice == 2) {
                exportPdf("LibraryNet Inventory Report", linesFromText(reportService.inventory()), "inventory_report");
            } else if (choice == 3) {
                exportPdf("LibraryNet Popular Books Report", linesFromText(reportService.popular()), "popular_books_report");
            } else if (choice == 4) {
                int count = readNumber(scanner, "How many catalog books should be exported? Enter 1-100: ", 1, 100);
                exportPdf("LibraryNet Catalog Sample", bookLines(data.books, count), "catalog_sample");
            } else if (choice == 5) {
                String title = readText(scanner, "Enter title keyword or phrase to export search results: ");
                exportPdf("Book Search Results for: " + title, bookLines(catalogService.title(title), 50), "book_search_results");
            } else if (choice == 6) {
                int memberId = readNumber(scanner, "Enter Member ID for borrow history: ", 1, 999999);
                exportPdf("Borrow History for Member " + memberId,
                        borrowRecordLines(borrowingService.history(memberId), 100),
                        "member_borrow_history");
            } else if (choice == 7) {
                exportPdf("Active Borrow Records", borrowRecordLines(borrowingService.activeRecords(100), 100), "active_borrow_records");
            } else if (choice == 8) {
                int memberId = readNumber(scanner, "Enter Member ID for reminders/fines: ", 1, 999999);
                exportPdf("Due Reminders for Member " + memberId,
                        reminderLines(borrowingService.reminders(memberId), 100),
                        "due_reminders");
            } else {
                int count = readNumber(scanner, "How many digital resources should be exported? Enter 1-100: ", 1, 100);
                exportPdf("Digital Resources Sample", resourceLines(count), "digital_resources_sample");
            }
        }
    }

    private void resourceMenu(Scanner scanner) {
        while (true) {
            System.out.println("\nDigital Resources");
            System.out.println("Resource IDs: 1-" + data.resources.size());
            System.out.println("1  View Resource");
            System.out.println("2  Download Resource");
            System.out.println("3  Optimize Storage");
            System.out.println("0  Back");

            int choice = readNumber(scanner, "Enter resource choice (0-3): ", 0, 3);

            if (choice == 0) {
                return;
            }

            if (choice == 1 || choice == 2) {
                int id = readNumber(scanner, "Enter Resource ID 1-" + data.resources.size() + ": ", 1, data.resources.size());
                DigitalResource resource = data.resources.get(id - 1);
                System.out.println(choice == 1 ? resource.view() : resource.download());
            } else {
                int capacity = readNumber(scanner, "Enter storage capacity MB: ", 1, 1000000);
                System.out.printf("Optimized value: %.2f%n", LibraryAlgorithms.fractional(data.storage, capacity));
            }
        }
    }

    private void printBooks(List<Book> books, int limit) {
        System.out.println("Results found: " + books.size());
        for (int i = 0; i < books.size() && i < limit; i++) {
            System.out.println("  " + books.get(i).details());
        }
    }

    private void exportPdf(String title, List<String> lines, String fileBaseName) {
        try {
            File file = pdfExportService.export(title, lines, fileBaseName);
            System.out.println("PDF exported successfully:");
            System.out.println(file.getAbsolutePath());
        } catch (Exception exception) {
            System.out.println("PDF export failed: " + exception.getMessage());
        }
    }

    private List<String> linesFromText(String text) {
        List<String> lines = new ArrayList<String>();
        String[] parts = text.split("\\R");

        for (String part : parts) {
            lines.add(part);
        }

        if (lines.isEmpty()) {
            lines.add("No data found.");
        }

        return lines;
    }

    private List<String> bookLines(List<Book> books, int limit) {
        List<String> lines = new ArrayList<String>();
        lines.add("Total results: " + books.size());
        lines.add("");

        for (int i = 0; i < books.size() && i < limit; i++) {
            lines.add(books.get(i).details());
        }

        if (books.isEmpty()) {
            lines.add("No books found.");
        }

        return lines;
    }

    private List<String> borrowRecordLines(List<BorrowRecord> records, int limit) {
        List<String> lines = new ArrayList<String>();
        lines.add("Total records: " + records.size());
        lines.add("");

        for (int i = 0; i < records.size() && i < limit; i++) {
            lines.add(records.get(i).details());
        }

        if (records.isEmpty()) {
            lines.add("No borrow records found.");
        }

        return lines;
    }

    private List<String> reminderLines(List<BorrowRecord> records, int limit) {
        List<String> lines = new ArrayList<String>();
        lines.add("Total reminder records: " + records.size());
        lines.add("");

        for (int i = 0; i < records.size() && i < limit; i++) {
            lines.add(records.get(i).reminder(LocalDate.now()));
        }

        if (records.isEmpty()) {
            lines.add("No overdue or due-soon records found.");
        }

        return lines;
    }

    private List<String> resourceLines(int limit) {
        List<String> lines = new ArrayList<String>();
        lines.add("Total digital resources: " + data.resources.size());
        lines.add("");

        for (int i = 0; i < data.resources.size() && i < limit; i++) {
            lines.add(data.resources.get(i).view());
        }

        return lines;
    }

    private void printCategories() {
        System.out.println("Valid categories: Algorithms, AI, Databases, Networks, OperatingSystems, Mathematics, Physics, Chemistry, Literature, Economics, Security, CloudComputing");
    }

    private int readNumber(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = Integer.parseInt(scanner.nextLine().trim());
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (Exception ignored) {
            }
            System.out.println("Invalid input. Enter a number from " + min + " to " + max + ".");
        }
    }

    private String readText(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("Input cannot be empty.");
        }
    }

    private void pause(Scanner scanner) {
        System.out.print("Press Enter to return to Main Menu...");
        scanner.nextLine();
    }
}
