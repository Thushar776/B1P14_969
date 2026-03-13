
import java.util.*;

public class AutocompleteSystem {

    static HashMap<String, Integer> queryFrequency = new HashMap<>();

    public static void addQuery(String query) {
        queryFrequency.put(query, queryFrequency.getOrDefault(query, 0) + 1);
    }

    public static List<Map.Entry<String, Integer>> search(String prefix) {

        PriorityQueue<Map.Entry<String, Integer>> pq =
                new PriorityQueue<>((a, b) -> a.getValue() - b.getValue());

        for (Map.Entry<String, Integer> entry : queryFrequency.entrySet()) {

            if (entry.getKey().startsWith(prefix)) {
                pq.offer(entry);

                if (pq.size() > 10) {
                    pq.poll();
                }
            }
        }

        List<Map.Entry<String, Integer>> result = new ArrayList<>();

        while (!pq.isEmpty()) {
            result.add(pq.poll());
        }

        Collections.reverse(result);
        return result;
    }

    public static void updateFrequency(String query) {
        queryFrequency.put(query, queryFrequency.getOrDefault(query, 0) + 1);
    }

    public static void main(String[] args) {

        addQuery("java tutorial");
        addQuery("javascript");
        addQuery("java download");
        addQuery("java tutorial");
        addQuery("java 21 features");

        List<Map.Entry<String, Integer>> suggestions = search("jav");

        int rank = 1;
        for (Map.Entry<String, Integer> entry : suggestions) {
            System.out.println(rank + ". \"" + entry.getKey() + "\" (" + entry.getValue() + " searches)");
            rank++;
        }

        updateFrequency("java 21 features");
        updateFrequency("java 21 features");

        System.out.println("Updated frequency: " + queryFrequency.get("java 21 features"));
    }
}