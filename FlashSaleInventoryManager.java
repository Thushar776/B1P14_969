import java.util.*;

public class FlashSaleInventoryManager {

    static HashMap<String, Integer> stock = new HashMap<>();
    static HashMap<String, LinkedHashMap<Integer, Integer>> waitingList = new HashMap<>();

    public static synchronized String checkStock(String productId) {
        int count = stock.getOrDefault(productId, 0);
        return count + " units available";
    }

    public static synchronized String purchaseItem(String productId, int userId) {

        int currentStock = stock.getOrDefault(productId, 0);

        if (currentStock > 0) {
            stock.put(productId, currentStock - 1);
            return "Success, " + (currentStock - 1) + " units remaining";
        } else {

            waitingList.putIfAbsent(productId, new LinkedHashMap<>());
            LinkedHashMap<Integer, Integer> queue = waitingList.get(productId);

            int position = queue.size() + 1;
            queue.put(userId, position);

            return "Added to waiting list, position #" + position;
        }
    }

    public static void main(String[] args) {

        stock.put("IPHONE15_256GB", 100);

        System.out.println(checkStock("IPHONE15_256GB"));

        System.out.println(purchaseItem("IPHONE15_256GB", 12345));
        System.out.println(purchaseItem("IPHONE15_256GB", 67890));

        stock.put("IPHONE15_256GB", 0);

        System.out.println(purchaseItem("IPHONE15_256GB", 99999));
    }
}