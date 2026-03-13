import java.util.*;

public class MultiLevelCacheSystem {

    static class VideoData {
        String videoId;
        String content;

        VideoData(String videoId, String content) {
            this.videoId = videoId;
            this.content = content;
        }
    }

    static final int L1_CAPACITY = 10000;
    static final int L2_CAPACITY = 100000;

    static LinkedHashMap<String, VideoData> L1Cache =
            new LinkedHashMap<String, VideoData>(L1_CAPACITY, 0.75f, true) {
                protected boolean removeEldestEntry(Map.Entry<String, VideoData> eldest) {
                    return size() > L1_CAPACITY;
                }
            };

    static LinkedHashMap<String, VideoData> L2Cache =
            new LinkedHashMap<String, VideoData>(L2_CAPACITY, 0.75f, true) {
                protected boolean removeEldestEntry(Map.Entry<String, VideoData> eldest) {
                    return size() > L2_CAPACITY;
                }
            };

    static HashMap<String, VideoData> database = new HashMap<>();
    static HashMap<String, Integer> accessCount = new HashMap<>();

    static int l1Hits = 0;
    static int l2Hits = 0;
    static int l3Hits = 0;

    public static VideoData getVideo(String videoId) {

        if (L1Cache.containsKey(videoId)) {
            l1Hits++;
            accessCount.put(videoId, accessCount.getOrDefault(videoId, 0) + 1);
            return L1Cache.get(videoId);
        }

        if (L2Cache.containsKey(videoId)) {
            l2Hits++;
            VideoData video = L2Cache.get(videoId);

            accessCount.put(videoId, accessCount.getOrDefault(videoId, 0) + 1);

            if (accessCount.get(videoId) > 3) {
                L1Cache.put(videoId, video);
            }

            return video;
        }

        if (database.containsKey(videoId)) {
            l3Hits++;
            VideoData video = database.get(videoId);

            accessCount.put(videoId, 1);
            L2Cache.put(videoId, video);

            return video;
        }

        return null;
    }

    public static void invalidateVideo(String videoId) {
        L1Cache.remove(videoId);
        L2Cache.remove(videoId);
        database.remove(videoId);
        accessCount.remove(videoId);
    }

    public static void getStatistics() {

        int total = l1Hits + l2Hits + l3Hits;

        double l1Rate = total == 0 ? 0 : (l1Hits * 100.0) / total;
        double l2Rate = total == 0 ? 0 : (l2Hits * 100.0) / total;
        double l3Rate = total == 0 ? 0 : (l3Hits * 100.0) / total;

        System.out.println("L1 Hit Rate: " + String.format("%.2f", l1Rate) + "%");
        System.out.println("L2 Hit Rate: " + String.format("%.2f", l2Rate) + "%");
        System.out.println("L3 Hit Rate: " + String.format("%.2f", l3Rate) + "%");
    }

    public static void main(String[] args) {

        database.put("video_123", new VideoData("video_123", "Movie Data 123"));
        database.put("video_999", new VideoData("video_999", "Movie Data 999"));

        getVideo("video_123");
        getVideo("video_123");
        getVideo("video_999");

        getStatistics();
    }
}