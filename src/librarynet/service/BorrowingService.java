package librarynet.service;

import java.io.*;
import java.time.LocalDate;
import java.util.*;
import librarynet.entity.*;

public class BorrowingService {
    public static class IssueResult {
        private BorrowRecord record;
        private boolean success;
        private String message;

        IssueResult(BorrowRecord record, boolean success, String message) {
            this.record = record;
            this.success = success;
            this.message = message;
        }

        public BorrowRecord getRecord() {
            return record;
        }

        public boolean isSuccess() {
            return success;
        }

        public String message() {
            return message;
        }
    }

    public static class ReturnResult {
        private BorrowRecord record;
        private boolean success;
        private String message;
        private int fine;

        ReturnResult(BorrowRecord record, boolean success, String message, int fine) {
            this.record = record;
            this.success = success;
            this.message = message;
            this.fine = fine;
        }

        public BorrowRecord getRecord() {
            return record;
        }

        public int getFine() {
            return fine;
        }

        public boolean isSuccess() {
            return success;
        }

        public String message() {
            return message;
        }
    }

    private List<BorrowRecord> records;
    private int next;
    private String file = "data/borrow_records.csv";

    public BorrowingService(List<BorrowRecord> r) {
        records = r;
        next = r.size() + 1;
    }

    public BorrowRecord issue(int bookId, int memberId) {
        IssueResult result = issueDetailed(bookId, memberId);
        return result.isSuccess() ? result.getRecord() : null;
    }

    public IssueResult issueDetailed(int bookId, int memberId) {
        BorrowRecord active = activeRecordForBook(bookId);
        if (active != null) {
            return new IssueResult(active, false, "Book is already issued. Active Record ID="
                + active.getId() + ", Member ID=" + active.getMemberId() + ", Due Date=" + active.getDue());
        }

        BorrowRecord record = BorrowRecord.issue(next++, bookId, memberId);
        records.add(record);
        save();
        return new IssueResult(record, true, "Issued successfully and saved. Record ID="
            + record.getId() + ", Due Date=" + record.getDue());
    }

    public int returned(int id) {
        ReturnResult result = returnedDetailed(id);
        return result.isSuccess() ? result.getFine() : -1;
    }

    public ReturnResult returnedDetailed(int id) {
        BorrowRecord record = find(id);
        if (record == null) {
            return new ReturnResult(null, false, "Record not found.", 0);
        }
        return returnRecord(record);
    }

    public ReturnResult returnByBookAndMember(int bookId, int memberId) {
        BorrowRecord record = activeRecordForBookAndMember(bookId, memberId);
        if (record == null) {
            return new ReturnResult(null, false, "No active issued record found for this Book ID and Member ID.", 0);
        }
        return returnRecord(record);
    }

    private ReturnResult returnRecord(BorrowRecord record) {
        if (!record.isIssued()) {
            return new ReturnResult(record, false, "This book was already returned on "
                + record.getReturned() + ". Fine paid/recorded=Rs. " + record.fineAtReturn(), record.fineAtReturn());
        }

        int daysLate = record.daysLate(LocalDate.now());
        int fine = record.returnBook();
        save();
        return new ReturnResult(record, true, "Returned successfully and saved. Record ID="
            + record.getId() + ", Days late=" + daysLate + ", Fine=Rs. " + fine, fine);
    }

    public boolean renew(int id) {
        BorrowRecord record = find(id);
        if (record == null || !record.isIssued()) {
            return false;
        }
        record.renew();
        save();
        return true;
    }

    public List<BorrowRecord> history(int member) {
        List<BorrowRecord> output = new ArrayList<BorrowRecord>();
        for (BorrowRecord record : records) {
            if (record.getMemberId() == member) {
                output.add(record);
            }
        }
        return output;
    }

    public List<BorrowRecord> activeRecords(int limit) {
        List<BorrowRecord> output = new ArrayList<BorrowRecord>();
        for (BorrowRecord record : records) {
            if (record.isIssued()) {
                output.add(record);
                if (output.size() == limit) {
                    break;
                }
            }
        }
        return output;
    }

    public List<BorrowRecord> reminders(int member) {
        List<BorrowRecord> output = new ArrayList<BorrowRecord>();
        LocalDate today = LocalDate.now();
        for (BorrowRecord record : records) {
            if (record.getMemberId() == member && record.isIssued() && record.daysUntilDue(today) <= 3) {
                output.add(record);
            }
        }
        Collections.sort(output, new Comparator<BorrowRecord>() {
            public int compare(BorrowRecord a, BorrowRecord b) {
                return a.getDue().compareTo(b.getDue());
            }
        });
        return output;
    }

    public int count() {
        return records.size();
    }

    public List<BorrowRecord> all() {
        return records;
    }

    private BorrowRecord activeRecordForBook(int bookId) {
        for (BorrowRecord record : records) {
            if (record.getBookId() == bookId && record.isIssued()) {
                return record;
            }
        }
        return null;
    }

    private BorrowRecord activeRecordForBookAndMember(int bookId, int memberId) {
        for (BorrowRecord record : records) {
            if (record.getBookId() == bookId && record.getMemberId() == memberId && record.isIssued()) {
                return record;
            }
        }
        return null;
    }

    private BorrowRecord find(int id) {
        for (BorrowRecord record : records) {
            if (record.getId() == id) {
                return record;
            }
        }
        return null;
    }

    private void save() {
        try {
            PrintWriter out = new PrintWriter(new FileWriter(file));
            out.println("recordId,bookId,memberId,issueDate,dueDate,returnDate,status");
            for (BorrowRecord record : records) {
                out.println(record.csv());
            }
            out.close();
        } catch (IOException e) {
            throw new RuntimeException("Unable to save borrow records to " + file, e);
        }
    }
}
