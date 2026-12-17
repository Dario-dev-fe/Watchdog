import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.prefs.Preferences;

final class RecentUrls {
    private static final int LIMIT = 10;
    private static final String KEY = "recentUrls";
    private final Preferences preferences;
    private final List<String> urls = new ArrayList<>();

    RecentUrls(Preferences preferences) {
        this.preferences = preferences;
        for (int i = 0; i < LIMIT; i++) {
            String url = preferences.get(KEY + i, null);
            if (url != null) urls.add(url);
        }
    }

    List<String> entries() {
        return List.copyOf(urls);
    }

    void remember(String url) {
        URI key = key(url);
        urls.removeIf(previous -> key(previous).equals(key));
        urls.addFirst(url);
        if (urls.size() > LIMIT) urls.removeLast();
        save();
    }

    private static URI key(String url) {
        // Treat an empty root path and "/" as the same page.
        return URI.create(url.replaceFirst("(?i)^(https?://[^/?#]+)/(?=[?#]|$)", "$1"));
    }

    void clear() {
        urls.clear();
        save();
    }

    private void save() {
        for (int i = 0; i < LIMIT; i++) {
            if (i < urls.size() && urls.get(i).length() <= Preferences.MAX_VALUE_LENGTH)
                preferences.put(KEY + i, urls.get(i));
            else
                preferences.remove(KEY + i);
        }
    }
}
