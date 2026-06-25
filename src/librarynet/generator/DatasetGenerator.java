package librarynet.generator;

import java.io.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class DatasetGenerator {
    static Random r = new Random(160334);
    static String[] cat = {"Algorithms", "AI", "Databases", "Networks", "OperatingSystems", "Mathematics", "Physics", "Chemistry", "Literature", "Economics", "Security", "CloudComputing"};
    static String[] firstNames = {"Asha", "Rahul", "Meera", "Arjun", "Neha", "Vikram", "Priya", "Kiran", "Ananya", "Rohan", "Sara", "David", "Emma", "Noah", "Isha"};
    static String[] lastNames = {"Rao", "Sharma", "Kapoor", "Iyer", "Menon", "Patel", "Das", "Singh", "Verma", "Nair", "Brown", "Smith", "Johnson", "Wilson"};
    static String[] prefixes = {"Introduction to", "Advanced", "Practical", "Modern", "Essential", "Applied", "Foundations of", "Handbook of", "Guide to", "Mastering"};
    static String[] subjects = {"Algorithms", "Artificial Intelligence", "Database Systems", "Computer Networks", "Operating Systems", "Discrete Mathematics", "Digital Physics", "Organic Chemistry", "English Literature", "Microeconomics", "Cyber Security", "Cloud Computing", "Machine Learning", "Data Science", "Software Engineering"};
    static String[] endings = {"Concepts", "Methods", "Design", "Projects", "Research", "Practice", "Case Studies", "Applications", "Patterns", "Systems"};

    static String[][] featured = {
        {"Harry Potter and the Sorcerers Stone", "J K Rowling", "Literature", "1997", "Bloomsbury"},
        {"Harry Potter and the Chamber of Secrets", "J K Rowling", "Literature", "1998", "Bloomsbury"},
        {"Harry Potter and the Prisoner of Azkaban", "J K Rowling", "Literature", "1999", "Bloomsbury"},
        {"The Hobbit", "J R R Tolkien", "Literature", "1937", "Allen and Unwin"},
        {"The Lord of the Rings", "J R R Tolkien", "Literature", "1954", "Allen and Unwin"},
        {"Pride and Prejudice", "Jane Austen", "Literature", "1813", "Modern Library"},
        {"To Kill a Mockingbird", "Harper Lee", "Literature", "1960", "HarperCollins"},
        {"The Great Gatsby", "F Scott Fitzgerald", "Literature", "1925", "Scribner"},
        {"Introduction to Algorithms", "Thomas Cormen", "Algorithms", "2009", "MIT Press"},
        {"Data Structures and Algorithms in Java", "Robert Lafore", "Algorithms", "2017", "Pearson"},
        {"Clean Code", "Robert Martin", "Algorithms", "2008", "Prentice Hall"},
        {"Design Patterns", "Erich Gamma", "Algorithms", "1994", "Addison Wesley"},
        {"Database System Concepts", "Abraham Silberschatz", "Databases", "2019", "McGraw Hill"},
        {"Fundamentals of Database Systems", "Ramez Elmasri", "Databases", "2016", "Pearson"},
        {"Artificial Intelligence A Modern Approach", "Stuart Russell", "AI", "2021", "Pearson"},
        {"Machine Learning Basics", "Asha Rao", "AI", "2022", "LibraryNet Press"},
        {"Deep Learning Essentials", "Meera Iyer", "AI", "2023", "LibraryNet Press"},
        {"Computer Networks", "Andrew Tanenbaum", "Networks", "2010", "Pearson"},
        {"Operating System Concepts", "Abraham Silberschatz", "OperatingSystems", "2018", "Wiley"},
        {"Cloud Computing Principles", "Kiran Menon", "CloudComputing", "2021", "LibraryNet Press"},
        {"Cyber Security Fundamentals", "Rahul Sharma", "Security", "2020", "LibraryNet Press"},
        {"Linear Algebra for Engineers", "Priya Nair", "Mathematics", "2019", "LibraryNet Press"},
        {"Physics for Scientists", "Vikram Das", "Physics", "2018", "Academic House"},
        {"Chemistry Made Simple", "Neha Patel", "Chemistry", "2020", "Academic House"},
        {"Principles of Economics", "N Gregory Mankiw", "Economics", "2021", "Cengage"}
    };

    public static void main(String[] a) throws Exception {
        new File("data").mkdirs();
        int books = a.length > 0 ? Integer.parseInt(a[0]) : 25000;
        int members = a.length > 1 ? Integer.parseInt(a[1]) : 8000;
        int records = a.length > 2 ? Integer.parseInt(a[2]) : 120000;
        books(books);
        members(members);
        records(records, books, members);
        reservations(books, members);
        topics();
        resources();
        activities();
        items("data/storage_items.csv", 150, 3000, 9000);
        items("data/acquisition_items.csv", 120, 8000, 5000);
        trends();
        System.out.println("Generated " + books + " books, " + members + " members, " + records + " borrow records.");
    }

    static void books(int n) throws Exception {
        PrintWriter o = out("data/books.csv", "bookId,title,author,category,publicationYear,isbn,publisher,language,popularityScore,borrowCount");
        for (int i = 1; i <= n; i++) {
            String title;
            String author;
            String category;
            int year;
            String publisher;
            int popularity;
            int borrowCount;

            if (i <= featured.length) {
                String[] f = featured[i - 1];
                title = f[0];
                author = f[1];
                category = f[2];
                year = Integer.parseInt(f[3]);
                publisher = f[4];
                popularity = 100000 - i * 500;
                borrowCount = 5000 - i * 50;
            } else {
                int subjectIndex = r.nextInt(subjects.length);
                title = prefixes[r.nextInt(prefixes.length)] + " " + subjects[subjectIndex] + " " + endings[r.nextInt(endings.length)] + " Volume " + (1 + (i / 500));
                author = firstNames[r.nextInt(firstNames.length)] + " " + lastNames[r.nextInt(lastNames.length)];
                category = categoryForSubject(subjectIndex);
                year = 1980 + r.nextInt(47);
                publisher = "Publisher_" + (1 + r.nextInt(80));
                popularity = 1 + r.nextInt(100000);
                borrowCount = r.nextInt(2500);
            }

            o.println(i + "," + title + "," + author + "," + category + "," + year + ",ISBN" + (1000000000L + i) + "," + publisher + ",English," + popularity + "," + borrowCount);
        }
        o.close();
    }

    static String categoryForSubject(int subjectIndex) {
        String subject = subjects[subjectIndex];
        if (subject.contains("Artificial") || subject.contains("Machine") || subject.contains("Data Science")) return "AI";
        if (subject.contains("Database")) return "Databases";
        if (subject.contains("Network")) return "Networks";
        if (subject.contains("Operating")) return "OperatingSystems";
        if (subject.contains("Math")) return "Mathematics";
        if (subject.contains("Physics")) return "Physics";
        if (subject.contains("Chemistry")) return "Chemistry";
        if (subject.contains("Literature")) return "Literature";
        if (subject.contains("Economics")) return "Economics";
        if (subject.contains("Security")) return "Security";
        if (subject.contains("Cloud")) return "CloudComputing";
        return "Algorithms";
    }

    static void members(int n) throws Exception {
        PrintWriter o = out("data/members.csv", "memberId,name,email,phone,membershipType,joinDate");
        for (int i = 1; i <= n; i++) {
            o.println(i + ",Member_" + i + ",member" + i + "@librarynet.edu," + (7000000000L + i) + ",Student,2024-01-01");
        }
        o.close();
    }

    static void records(int n, int b, int m) throws Exception {
        PrintWriter o = out("data/borrow_records.csv", "recordId,bookId,memberId,issueDate,dueDate,returnDate,status");
        LocalDate today = LocalDate.now();
        LocalDate start = today.minusDays(220);
        int dayRange = (int) ChronoUnit.DAYS.between(start, today) + 1;
        Set<Integer> activeBooks = new HashSet<Integer>();
        int activeLimit = Math.max(1000, b / 3);

        for (int i = 1; i <= n; i++) {
            int bookId = 1 + r.nextInt(b);
            int memberId = 1 + r.nextInt(m);
            LocalDate issue = start.plusDays(r.nextInt(dayRange));
            LocalDate due = issue.plusDays(14);
            boolean shouldStayIssued = activeBooks.size() < activeLimit && !activeBooks.contains(bookId) && r.nextInt(100) < 20;
            boolean returned = !shouldStayIssued;
            LocalDate returnDate = null;

            if (returned) {
                int maxExtraDays = Math.max(0, (int) ChronoUnit.DAYS.between(due, today));
                returnDate = due.plusDays(maxExtraDays == 0 ? 0 : r.nextInt(maxExtraDays + 1));
                if (returnDate.isAfter(today)) {
                    returnDate = today;
                }
            } else {
                activeBooks.add(bookId);
            }

            o.println(i + "," + bookId + "," + memberId + "," + issue + "," + due + ","
                + (returnDate == null ? "" : returnDate) + "," + (returned ? "RETURNED" : "ISSUED"));
        }
        o.close();
    }

    static void reservations(int b, int m) throws Exception {
        PrintWriter o = out("data/reservations.csv", "reservationId,bookId,memberId,requestDate,status,expiryDate");
        for (int i = 1; i <= 3000; i++) {
            o.println(i + "," + (1 + r.nextInt(b)) + "," + (1 + r.nextInt(m)) + ",2026-01-01,ACTIVE,2026-01-04");
        }
        o.close();
    }

    static void topics() throws Exception {
        PrintWriter o = out("data/topics.csv", "topicId,topicName,description");
        for (int i = 1; i <= 30; i++) {
            o.println(i + ",Topic_" + i + ",Academic subject area " + i);
        }
        o.close();

        o = out("data/topic_edges.csv", "from,to,weight");
        for (int i = 1; i < 30; i++) {
            o.println(i + "," + (i + 1) + "," + (1 + r.nextInt(9)));
            if (i < 27) {
                o.println(i + "," + (i + 3) + "," + (1 + r.nextInt(9)));
            }
        }
        o.close();

        o = out("data/citations.csv", "from,to,weight");
        int[][] f = {{1, 2, 1}, {1, 3, 2}, {2, 4, 2}, {2, 5, 3}, {3, 6, 2}, {4, 7, 4}, {5, 8, 3}, {8, 1, 5}};
        for (int[] e : f) {
            o.println(e[0] + "," + e[1] + "," + e[2]);
        }
        for (int i = 8; i < 5000; i++) {
            int x = 1 + r.nextInt(25000);
            int y = 1 + r.nextInt(25000);
            if (x != y) {
                o.println(x + "," + y + "," + (1 + r.nextInt(20)));
            }
        }
        o.close();

        o = out("data/prerequisites.csv", "from,to,weight");
        for (int i = 1; i < 15; i++) {
            o.println(i + "," + (i + 1) + ",1");
        }
        o.close();
    }

    static void resources() throws Exception {
        PrintWriter o = out("data/digital_resources.csv", "resourceId,title,fileType,sizeMb,url,language,valueScore");
        for (int i = 1; i <= 2500; i++) {
            o.println(i + ",Resource_" + i + ",PDF," + (10 + r.nextInt(2500)) + ",https://librarynet.local/" + i + ",English," + (50 + r.nextInt(5000)));
        }
        o.close();
    }

    static void activities() throws Exception {
        PrintWriter o = out("data/activities.csv", "name,start,end");
        for (int i = 1; i <= 100; i++) {
            int s = 8 + r.nextInt(10);
            o.println("Slot_" + i + "," + s + "," + (s + 1 + r.nextInt(4)));
        }
        o.close();
    }

    static void items(String file, int n, int maxW, int maxV) throws Exception {
        PrintWriter o = out(file, "name,weight,value");
        for (int i = 1; i <= n; i++) {
            o.println("Item_" + i + "," + (50 + r.nextInt(maxW)) + "," + (100 + r.nextInt(maxV)));
        }
        o.close();
    }

    static void trends() throws Exception {
        PrintWriter o = out("data/reading_trends.csv", "month,booksRead");
        int x = 20;
        for (int i = 1; i <= 72; i++) {
            x = Math.max(1, x - 5 + r.nextInt(16));
            o.println(i + "," + x);
        }
        o.close();
    }

    static PrintWriter out(String f, String h) throws Exception {
        PrintWriter o = new PrintWriter(new FileWriter(f));
        o.println(h);
        return o;
    }
}
