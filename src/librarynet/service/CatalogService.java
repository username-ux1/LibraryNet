package librarynet.service;

import java.util.*;
import librarynet.entity.*;
import librarynet.dsa.LibraryAlgorithms;
import librarynet.dsa.LibraryAlgorithms.*;

public class CatalogService {
    private List<Book> books;
    private BTreeIndex ids = new BTreeIndex();
    private RangeIndex ranges = new RangeIndex();
    private Map<String, List<Book>> titles = new HashMap<String, List<Book>>();
    private Map<String, List<Book>> authors = new HashMap<String, List<Book>>();
    private Map<String, List<Book>> titleTokens = new HashMap<String, List<Book>>();

    public CatalogService(List<Book> b) {
        books = b;
        for (Book x : b) {
            ids.put(x);
            ranges.add(x);
            add(titles, normalize(x.getTitle()), x);
            add(authors, normalize(x.getAuthor()), x);
            indexTitleWords(x);
        }
    }

    private void add(Map<String, List<Book>> m, String k, Book b) {
        if (!m.containsKey(k)) {
            m.put(k, new ArrayList<Book>());
        }
        m.get(k).add(b);
    }

    private List<Book> get(Map<String, List<Book>> m, String k) {
        List<Book> x = m.get(normalize(k));
        return x == null ? new ArrayList<Book>() : new ArrayList<Book>(x);
    }

    private String normalize(String value) {
        return value.toLowerCase().replaceAll("[^a-z0-9]+", " ").trim();
    }

    private void indexTitleWords(Book book) {
        String title = normalize(book.getTitle());
        for (String word : title.split(" ")) {
            if (word.length() >= 3) {
                add(titleTokens, word, book);
            }
        }
    }

    public Book id(int i) {
        return ids.get(i);
    }

    public List<Book> title(String query) {
        String q = normalize(query);
        LinkedHashSet<Book> result = new LinkedHashSet<Book>();

        result.addAll(get(titles, q));
        for (Book book : books) {
            if (normalize(book.getTitle()).contains(q)) {
                result.add(book);
            }
        }

        if (result.isEmpty()) {
            result.addAll(rankedWordMatches(q));
        }

        return new ArrayList<Book>(result);
    }

    public List<Book> author(String s) {
        return get(authors, s);
    }

    private List<Book> rankedWordMatches(String query) {
        Map<Book, Integer> scores = new HashMap<Book, Integer>();
        for (String word : query.split(" ")) {
            if (word.length() < 3) {
                continue;
            }

            List<Book> exact = titleTokens.get(word);
            if (exact != null) {
                for (Book book : exact) {
                    scores.put(book, scores.containsKey(book) ? scores.get(book) + 5 : 5);
                }
            }

            for (String storedWord : titleTokens.keySet()) {
                int distance = editDistance(word, storedWord);
                if (distance > 0 && distance <= 2) {
                    for (Book book : titleTokens.get(storedWord)) {
                        int points = distance == 1 ? 3 : 1;
                        scores.put(book, scores.containsKey(book) ? scores.get(book) + points : points);
                    }
                }
            }
        }

        List<Book> ranked = new ArrayList<Book>(scores.keySet());
        Collections.sort(ranked, new Comparator<Book>() {
            public int compare(Book a, Book b) {
                int score = Integer.compare(scores.get(b), scores.get(a));
                if (score != 0) {
                    return score;
                }
                return Integer.compare(b.getPopularity(), a.getPopularity());
            }
        });
        return ranked;
    }

    private int editDistance(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];
        for (int i = 0; i <= a.length(); i++) {
            dp[i][0] = i;
        }
        for (int j = 0; j <= b.length(); j++) {
            dp[0][j] = j;
        }
        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                dp[i][j] = Math.min(
                    Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                    dp[i - 1][j - 1] + cost
                );
            }
        }
        return dp[a.length()][b.length()];
    }

    public List<Book> category(String s) {
        return ranges.category(s);
    }

    public List<Book> years(int a, int b) {
        return ranges.years(a, b);
    }

    public List<Book> advanced(String c, int a, int b) {
        List<Book> o = new ArrayList<Book>();
        for (Book x : years(a, b)) {
            if (x.getCategory().equalsIgnoreCase(c)) {
                o.add(x);
            }
        }
        return o;
    }

    public List<Book> all() {
        return books;
    }

    public List<Book> sortTitle() {
        return LibraryAlgorithms.sortTitle(books);
    }

    public List<Book> sortPopularity() {
        return LibraryAlgorithms.sortPopularity(books);
    }
}
