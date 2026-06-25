package librarynet.service;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class PdfExportService {
    private static final int PAGE_WIDTH = 595;
    private static final int PAGE_HEIGHT = 842;
    private static final int LEFT_MARGIN = 45;
    private static final int TOP_MARGIN = 805;
    private static final int BODY_FONT_SIZE = 10;
    private static final int TITLE_FONT_SIZE = 16;
    private static final int LINE_HEIGHT = 15;
    private static final int MAX_LINE_LENGTH = 95;
    private static final int LINES_PER_PAGE = 46;

    public File export(String title, List<String> contentLines, String fileBaseName) throws IOException {
        File directory = new File("exports");
        if (!directory.exists()) {
            directory.mkdirs();
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        File outputFile = new File(directory, cleanFileName(fileBaseName) + "_" + timestamp + ".pdf");

        List<String> allLines = new ArrayList<String>();
        allLines.add("Generated on: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")));
        allLines.add("");
        for (String line : contentLines) {
            allLines.addAll(wrap(line));
        }

        writePdf(outputFile, title, paginate(allLines));
        return outputFile;
    }

    private List<List<String>> paginate(List<String> lines) {
        List<List<String>> pages = new ArrayList<List<String>>();
        List<String> current = new ArrayList<String>();

        for (String line : lines) {
            if (current.size() == LINES_PER_PAGE) {
                pages.add(current);
                current = new ArrayList<String>();
            }
            current.add(line);
        }

        if (!current.isEmpty()) {
            pages.add(current);
        }

        if (pages.isEmpty()) {
            pages.add(new ArrayList<String>());
        }

        return pages;
    }

    private void writePdf(File outputFile, String title, List<List<String>> pages) throws IOException {
        int pageCount = pages.size();
        int fontObjectNumber = 3 + pageCount * 2;
        List<String> objects = new ArrayList<String>();

        objects.add("<< /Type /Catalog /Pages 2 0 R >>");
        objects.add(pagesObject(pageCount));

        for (int i = 0; i < pageCount; i++) {
            int pageObjectNumber = 3 + i * 2;
            int contentObjectNumber = pageObjectNumber + 1;
            objects.add(pageObject(contentObjectNumber, fontObjectNumber));
            objects.add(streamObject(pageContent(title, pages.get(i), i + 1, pageCount)));
        }

        objects.add("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>");

        ByteArrayOutputStream pdf = new ByteArrayOutputStream();
        write(pdf, "%PDF-1.4\n");

        List<Integer> offsets = new ArrayList<Integer>();
        offsets.add(0);

        for (int i = 0; i < objects.size(); i++) {
            offsets.add(pdf.size());
            write(pdf, (i + 1) + " 0 obj\n");
            write(pdf, objects.get(i));
            write(pdf, "\nendobj\n");
        }

        int xrefStart = pdf.size();
        write(pdf, "xref\n");
        write(pdf, "0 " + (objects.size() + 1) + "\n");
        write(pdf, "0000000000 65535 f \n");

        for (int i = 1; i < offsets.size(); i++) {
            write(pdf, String.format("%010d 00000 n \n", offsets.get(i)));
        }

        write(pdf, "trailer\n");
        write(pdf, "<< /Size " + (objects.size() + 1) + " /Root 1 0 R >>\n");
        write(pdf, "startxref\n");
        write(pdf, String.valueOf(xrefStart));
        write(pdf, "\n%%EOF");

        FileOutputStream output = new FileOutputStream(outputFile);
        output.write(pdf.toByteArray());
        output.close();
    }

    private String pagesObject(int pageCount) {
        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < pageCount; i++) {
            kids.append(3 + i * 2).append(" 0 R ");
        }
        return "<< /Type /Pages /Kids [" + kids + "] /Count " + pageCount + " >>";
    }

    private String pageObject(int contentObjectNumber, int fontObjectNumber) {
        return "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + PAGE_WIDTH + " " + PAGE_HEIGHT + "] "
            + "/Resources << /Font << /F1 " + fontObjectNumber + " 0 R >> >> "
            + "/Contents " + contentObjectNumber + " 0 R >>";
    }

    private String streamObject(String content) {
        int length = content.getBytes(StandardCharsets.ISO_8859_1).length;
        return "<< /Length " + length + " >>\nstream\n" + content + "\nendstream";
    }

    private String pageContent(String title, List<String> lines, int pageNumber, int pageCount) {
        StringBuilder content = new StringBuilder();
        content.append("BT\n");
        content.append("/F1 ").append(TITLE_FONT_SIZE).append(" Tf\n");
        content.append("1 0 0 1 ").append(LEFT_MARGIN).append(" ").append(TOP_MARGIN).append(" Tm\n");
        content.append("(").append(escape(title)).append(") Tj\n");

        content.append("/F1 ").append(BODY_FONT_SIZE).append(" Tf\n");
        int y = TOP_MARGIN - 35;
        for (String line : lines) {
            content.append("1 0 0 1 ").append(LEFT_MARGIN).append(" ").append(y).append(" Tm\n");
            content.append("(").append(escape(line)).append(") Tj\n");
            y -= LINE_HEIGHT;
        }

        content.append("/F1 9 Tf\n");
        content.append("1 0 0 1 ").append(LEFT_MARGIN).append(" 28 Tm\n");
        content.append("(Page ").append(pageNumber).append(" of ").append(pageCount).append(") Tj\n");
        content.append("ET");
        return content.toString();
    }

    private List<String> wrap(String value) {
        List<String> lines = new ArrayList<String>();
        String text = cleanText(value);

        while (text.length() > MAX_LINE_LENGTH) {
            int breakPoint = text.lastIndexOf(' ', MAX_LINE_LENGTH);
            if (breakPoint < 20) {
                breakPoint = MAX_LINE_LENGTH;
            }
            lines.add(text.substring(0, breakPoint).trim());
            text = text.substring(breakPoint).trim();
        }

        lines.add(text);
        return lines;
    }

    private String escape(String value) {
        return cleanText(value)
            .replace("\\", "\\\\")
            .replace("(", "\\(")
            .replace(")", "\\)");
    }

    private String cleanText(String value) {
        if (value == null) {
            return "";
        }
        return value.replaceAll("[^\\x20-\\x7E]", " ");
    }

    private String cleanFileName(String value) {
        return value.toLowerCase().replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
    }

    private void write(ByteArrayOutputStream output, String value) throws IOException {
        output.write(value.getBytes(StandardCharsets.ISO_8859_1));
    }
}
