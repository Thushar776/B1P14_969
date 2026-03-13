import java.util.*;

public class PlagiarismDetector {

    static HashMap<String, Set<String>> ngramIndex = new HashMap<>();
    static HashMap<String, List<String>> documentNgrams = new HashMap<>();
    static int N = 5;

    public static List<String> generateNgrams(String text) {
        String[] words = text.toLowerCase().split("\\s+");
        List<String> ngrams = new ArrayList<>();

        for (int i = 0; i <= words.length - N; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < N; j++) {
                sb.append(words[i + j]).append(" ");
            }
            ngrams.add(sb.toString().trim());
        }

        return ngrams;
    }

    public static void addDocument(String docId, String text) {
        List<String> ngrams = generateNgrams(text);
        documentNgrams.put(docId, ngrams);

        for (String gram : ngrams) {
            ngramIndex.putIfAbsent(gram, new HashSet<>());
            ngramIndex.get(gram).add(docId);
        }
    }

    public static void analyzeDocument(String docId) {

        List<String> ngrams = documentNgrams.get(docId);
        HashMap<String, Integer> matchCount = new HashMap<>();

        for (String gram : ngrams) {
            Set<String> docs = ngramIndex.getOrDefault(gram, new HashSet<>());

            for (String otherDoc : docs) {
                if (!otherDoc.equals(docId)) {
                    matchCount.put(otherDoc, matchCount.getOrDefault(otherDoc, 0) + 1);
                }
            }
        }

        for (Map.Entry<String, Integer> entry : matchCount.entrySet()) {
            String otherDoc = entry.getKey();
            int matches = entry.getValue();

            double similarity = (matches * 100.0) / ngrams.size();

            System.out.println("Found " + matches + " matching n-grams with \"" + otherDoc + "\"");
            System.out.println("Similarity: " + String.format("%.2f", similarity) + "%");

            if (similarity > 60) {
                System.out.println("PLAGIARISM DETECTED");
            } else if (similarity > 10) {
                System.out.println("Suspicious similarity");
            }
        }
    }

    public static void main(String[] args) {

        addDocument("essay_089.txt", "data structures and algorithms are important for computer science students learning programming concepts");

        addDocument("essay_092.txt", "data structures and algorithms are important for computer science students learning programming concepts deeply");

        addDocument("essay_123.txt", "data structures and algorithms are important for computer science students learning programming concepts");

        System.out.println("Analyzing essay_123.txt");

        analyzeDocument("essay_123.txt");
    }
}