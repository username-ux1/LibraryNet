package librarynet.entity;

import java.time.*;
import java.time.temporal.ChronoUnit;

public class BorrowRecord {
    public static final int FINE_PER_DAY = 5;

    private int id, bookId, memberId;
    private LocalDate issue, due, returned;
    private String status;

    public BorrowRecord(int id, int b, int m, LocalDate i, LocalDate d, LocalDate r, String s) {
        this.id = id;
        bookId = b;
        memberId = m;
        issue = i;
        due = d;
        returned = r;
        status = s;
    }

    public static BorrowRecord fromCsv(String s) {
        String[] p = s.split(",", -1);
        return new BorrowRecord(
            Integer.parseInt(p[0]),
            Integer.parseInt(p[1]),
            Integer.parseInt(p[2]),
            LocalDate.parse(p[3]),
            LocalDate.parse(p[4]),
            p[5].isEmpty() ? null : LocalDate.parse(p[5]),
            p[6]
        );
    }

    public static BorrowRecord issue(int id, int b, int m) {
        LocalDate n = LocalDate.now();
        return new BorrowRecord(id, b, m, n, n.plusDays(14), null, "ISSUED");
    }

    public int returnBook() {
        returned = LocalDate.now();
        status = "RETURNED";
        return fineAtReturn();
    }

    public void renew() {
        due = due.plusDays(7);
    }

    public boolean isIssued() {
        return "ISSUED".equalsIgnoreCase(status);
    }

    public int daysLate(LocalDate date) {
        long late = ChronoUnit.DAYS.between(due, date);
        return late > 0 ? (int) late : 0;
    }

    public int currentFine(LocalDate date) {
        return isIssued() ? daysLate(date) * FINE_PER_DAY : fineAtReturn();
    }

    public int fineAtReturn() {
        if (returned == null) {
            return 0;
        }
        return daysLate(returned) * FINE_PER_DAY;
    }

    public int daysUntilDue(LocalDate date) {
        return (int) ChronoUnit.DAYS.between(date, due);
    }

    public String reminder(LocalDate date) {
        if (!isIssued()) {
            return "Record " + id + " is already returned.";
        }
        int remaining = daysUntilDue(date);
        if (remaining < 0) {
            return "OVERDUE: Record " + id + " | book=" + bookId + " | member=" + memberId
                + " | due=" + due + " | late by " + (-remaining) + " days | current fine=Rs. " + currentFine(date);
        }
        if (remaining == 0) {
            return "DUE TODAY: Record " + id + " | book=" + bookId + " | member=" + memberId + " | fine=Rs. 0";
        }
        return "DUE SOON: Record " + id + " | book=" + bookId + " | member=" + memberId
            + " | due in " + remaining + " days | due=" + due;
    }

    public String csv() {
        return id + "," + bookId + "," + memberId + "," + issue + "," + due + ","
            + (returned == null ? "" : returned.toString()) + "," + status;
    }

    public int getId() {
        return id;
    }

    public int getBookId() {
        return bookId;
    }

    public int getMemberId() {
        return memberId;
    }

    public LocalDate getIssue() {
        return issue;
    }

    public LocalDate getDue() {
        return due;
    }

    public LocalDate getReturned() {
        return returned;
    }

    public String getStatus() {
        return status;
    }

    public String details() {
        return "Record " + id + " | book=" + bookId + " | member=" + memberId + " | issue=" + issue
            + " | due=" + due + " | return=" + returned + " | " + status;
    }
}
