package ir.karhayeman.app;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** ذخیره و بازیابی کارها در حافظهٔ گوشی (بدون نیاز به اینترنت) */
public class TaskStore {
    private static final String PREFS = "tasks";
    private static final String KEY = "list";
    private final SharedPreferences prefs;

    public TaskStore(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public List<Task> load() {
        List<Task> tasks = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(prefs.getString(KEY, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                tasks.add(new Task(o.getString("t"), o.optBoolean("d", false)));
            }
        } catch (JSONException ignored) {
            // اگر داده خراب بود، لیست خالی برمی‌گردد
        }
        return tasks;
    }

    public void save(List<Task> tasks) {
        JSONArray arr = new JSONArray();
        try {
            for (Task t : tasks) {
                JSONObject o = new JSONObject();
                o.put("t", t.title);
                o.put("d", t.done);
                arr.put(o);
            }
        } catch (JSONException ignored) {
        }
        prefs.edit().putString(KEY, arr.toString()).apply();
    }
}
