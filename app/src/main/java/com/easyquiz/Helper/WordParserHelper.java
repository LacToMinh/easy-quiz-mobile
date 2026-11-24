package com.easyquiz.Helper;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.util.Xml;

import com.easyquiz.Domain.QuestionModel;

import org.xmlpull.v1.XmlPullParser;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class WordParserHelper {

    public static String getFileName(Context context, Uri uri) {
        String name = "Tai_lieu.docx";
        try (Cursor cursor = context.getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (idx >= 0) {
                    String display = cursor.getString(idx);
                    if (display != null && !display.trim().isEmpty()) {
                        name = display.trim();
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return name;
    }

    public static String extractTextFromUri(Context context, Uri uri, String fileName) throws Exception {
        String lower = fileName != null ? fileName.toLowerCase() : "";
        if (lower.endsWith(".docx")) {
            return extractTextFromDocx(context, uri);
        }
        // Fallback: thử đọc như .docx nếu là file zip, nếu không thì đọc text thuần
        // (.txt)
        try {
            String docxText = extractTextFromDocx(context, uri);
            if (!docxText.trim().isEmpty()) {
                return docxText;
            }
        } catch (Exception ignored) {
        }
        return extractTextFromPlain(context, uri);
    }

    private static String extractTextFromDocx(Context context, Uri uri) throws Exception {
        StringBuilder result = new StringBuilder();
        try (InputStream is = context.getContentResolver().openInputStream(uri);
                ZipInputStream zis = new ZipInputStream(is)) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if ("word/document.xml".equals(entry.getName())) {
                    XmlPullParser parser = Xml.newPullParser();
                    parser.setInput(zis, "UTF-8");
                    int eventType = parser.getEventType();
                    StringBuilder paragraph = new StringBuilder();

                    while (eventType != XmlPullParser.END_DOCUMENT) {
                        if (eventType == XmlPullParser.START_TAG) {
                            String tag = parser.getName();
                            if ("t".equals(tag)) {
                                String text = parser.nextText();
                                if (text != null) {
                                    paragraph.append(text);
                                }
                            } else if ("br".equals(tag)) {
                                paragraph.append("\n");
                            }
                        } else if (eventType == XmlPullParser.END_TAG && "p".equals(parser.getName())) {
                            String line = paragraph.toString().trim();
                            if (!line.isEmpty()) {
                                result.append(line).append("\n");
                            }
                            paragraph.setLength(0);
                        }
                        eventType = parser.next();
                    }
                    break;
                }
            }
        }
        return result.toString();
    }

    private static String extractTextFromPlain(Context context, Uri uri) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (InputStream is = context.getContentResolver().openInputStream(uri);
                BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }
        return sb.toString();
    }

    /**
     * Phân tích văn bản theo mẫu chuẩn:
     * Câu 1: Nội dung câu hỏi...
     * A. Đáp án A (hoặc *A. Đáp án đúng)
     * B. Đáp án B
     * C. Đáp án C
     * D. Đáp án D
     * Đáp án: A
     * Giải thích: ...
     */
    public static List<QuestionModel> parseQuestionsFromText(String rawText) {
        List<QuestionModel> questions = new ArrayList<>();
        if (rawText == null || rawText.trim().isEmpty()) {
            return questions;
        }

        Pattern questionPattern = Pattern.compile(
                "^(?:Câu|Cau|Question|Q)\\s*\\d+\\s*[:.)\\-]\\s*(.+)$|^\\d+\\s*[.)]\\s*(.+)$",
                Pattern.CASE_INSENSITIVE);
        Pattern optionPattern = Pattern.compile("^(\\*?)\\s*([A-Da-d])\\s*[.)\\-:]\\s*(.+)$");
        Pattern answerPattern = Pattern.compile("^(?:Đáp án|Dap an|Answer|Ans)\\s*[:.\\-]?\\s*([A-Da-d]).*$",
                Pattern.CASE_INSENSITIVE);
        Pattern explainPattern = Pattern.compile("^(?:Giải thích|Giai thich|Explanation)\\s*[:.\\-]?\\s*(.+)$",
                Pattern.CASE_INSENSITIVE);

        QuestionModel current = null;
        String[] lines = rawText.split("\\r?\\n");

        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty())
                continue;

            Matcher qMatcher = questionPattern.matcher(line);
            if (qMatcher.matches()) {
                if (isValidQuestion(current)) {
                    questions.add(current);
                }
                current = new QuestionModel();
                String content = qMatcher.group(1) != null ? qMatcher.group(1) : qMatcher.group(2);
                current.setContent(content != null ? content.trim() : "");
                current.setCorrectOption(0);
                continue;
            }

            if (current == null)
                continue;

            Matcher ansMatcher = answerPattern.matcher(line);
            if (ansMatcher.matches()) {
                char letter = Character.toUpperCase(ansMatcher.group(1).charAt(0));
                current.setCorrectOption(letter - 'A');
                continue;
            }

            Matcher expMatcher = explainPattern.matcher(line);
            if (expMatcher.matches()) {
                current.setExplanation(expMatcher.group(1).trim());
                continue;
            }

            Matcher optMatcher = optionPattern.matcher(line);
            if (optMatcher.matches()) {
                boolean isStarred = "*".equals(optMatcher.group(1));
                char letter = Character.toUpperCase(optMatcher.group(2).charAt(0));
                String optText = optMatcher.group(3).trim();
                int idx = letter - 'A';
                if (idx == 0)
                    current.setOptionA(optText);
                else if (idx == 1)
                    current.setOptionB(optText);
                else if (idx == 2)
                    current.setOptionC(optText);
                else if (idx == 3)
                    current.setOptionD(optText);
                if (isStarred) {
                    current.setCorrectOption(idx);
                }
            }
        }

        if (isValidQuestion(current)) {
            questions.add(current);
        }

        // Bổ sung giải thích & phương án mặc định nếu thiếu nhẹ
        for (QuestionModel q : questions) {
            if (q.getOptionC() == null || q.getOptionC().isEmpty())
                q.setOptionC("Phương án C");
            if (q.getOptionD() == null || q.getOptionD().isEmpty())
                q.setOptionD("Phương án D");
            if (q.getExplanation() == null || q.getExplanation().isEmpty()) {
                q.setExplanation("Đáp án đúng là " + (char) ('A' + q.getCorrectOption()) + ".");
            }
        }

        return questions;
    }

    private static boolean isValidQuestion(QuestionModel q) {
        return q != null
                && q.getContent() != null && !q.getContent().isEmpty()
                && q.getOptionA() != null && !q.getOptionA().isEmpty()
                && q.getOptionB() != null && !q.getOptionB().isEmpty();
    }
}
