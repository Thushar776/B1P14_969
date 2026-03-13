import java.util.*;

public class FinancialTransactionAnalyzer {

    static class Transaction {
        int id;
        int amount;
        String merchant;
        long time;
        String account;

        Transaction(int id, int amount, String merchant, long time, String account) {
            this.id = id;
            this.amount = amount;
            this.merchant = merchant;
            this.time = time;
            this.account = account;
        }
    }

    static List<int[]> findTwoSum(List<Transaction> transactions, int target) {
        HashMap<Integer, Transaction> map = new HashMap<>();
        List<int[]> result = new ArrayList<>();

        for (Transaction t : transactions) {
            int complement = target - t.amount;

            if (map.containsKey(complement)) {
                result.add(new int[]{map.get(complement).id, t.id});
            }

            map.put(t.amount, t);
        }

        return result;
    }

    static List<int[]> findTwoSumWithTimeWindow(List<Transaction> transactions, int target, long windowMillis) {
        HashMap<Integer, Transaction> map = new HashMap<>();
        List<int[]> result = new ArrayList<>();

        for (Transaction t : transactions) {
            int complement = target - t.amount;

            if (map.containsKey(complement)) {
                Transaction other = map.get(complement);

                if (Math.abs(t.time - other.time) <= windowMillis) {
                    result.add(new int[]{other.id, t.id});
                }
            }

            map.put(t.amount, t);
        }

        return result;
    }

    static void kSum(List<Transaction> transactions, int k, int target, int start,
                     List<Integer> current, List<List<Integer>> result) {

        if (k == 0 && target == 0) {
            result.add(new ArrayList<>(current));
            return;
        }

        if (k == 0 || start >= transactions.size()) {
            return;
        }

        for (int i = start; i < transactions.size(); i++) {
            current.add(transactions.get(i).id);
            kSum(transactions, k - 1, target - transactions.get(i).amount, i + 1, current, result);
            current.remove(current.size() - 1);
        }
    }

    static Map<String, List<String>> detectDuplicates(List<Transaction> transactions) {

        HashMap<String, List<String>> map = new HashMap<>();

        for (Transaction t : transactions) {
            String key = t.amount + "-" + t.merchant;

            map.putIfAbsent(key, new ArrayList<>());
            map.get(key).add(t.account);
        }

        Map<String, List<String>> duplicates = new HashMap<>();

        for (Map.Entry<String, List<String>> entry : map.entrySet()) {
            if (entry.getValue().size() > 1) {
                duplicates.put(entry.getKey(), entry.getValue());
            }
        }

        return duplicates;
    }

    public static void main(String[] args) {

        List<Transaction> transactions = new ArrayList<>();

        long now = System.currentTimeMillis();

        transactions.add(new Transaction(1, 500, "Store A", now, "acc1"));
        transactions.add(new Transaction(2, 300, "Store B", now + 1000, "acc2"));
        transactions.add(new Transaction(3, 200, "Store C", now + 2000, "acc3"));
        transactions.add(new Transaction(4, 500, "Store A", now + 3000, "acc4"));

        List<int[]> twoSum = findTwoSum(transactions, 500);

        for (int[] pair : twoSum) {
            System.out.println("Two-Sum Pair: " + pair[0] + ", " + pair[1]);
        }

        List<int[]> twoSumWindow = findTwoSumWithTimeWindow(transactions, 500, 3600000);

        for (int[] pair : twoSumWindow) {
            System.out.println("Two-Sum (1h window): " + pair[0] + ", " + pair[1]);
        }

        List<List<Integer>> ksumResult = new ArrayList<>();
        kSum(transactions, 3, 1000, 0, new ArrayList<>(), ksumResult);

        for (List<Integer> ids : ksumResult) {
            System.out.println("K-Sum Result: " + ids);
        }

        Map<String, List<String>> duplicates = detectDuplicates(transactions);

        for (Map.Entry<String, List<String>> entry : duplicates.entrySet()) {
            System.out.println("Duplicate: " + entry.getKey() + " Accounts: " + entry.getValue());
        }
    }
}