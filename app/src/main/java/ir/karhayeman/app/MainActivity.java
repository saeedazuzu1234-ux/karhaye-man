package ir.karhayeman.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Iterator;
import java.util.List;

public class MainActivity extends Activity {

    private TaskStore store;
    private List<Task> tasks;
    private TaskAdapter adapter;

    private EditText edtTask;
    private TextView txtStats;
    private TextView txtEmpty;
    private ProgressBar progress;
    private Button btnClear;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        store = new TaskStore(this);
        tasks = store.load();

        edtTask = findViewById(R.id.edtTask);
        txtStats = findViewById(R.id.txtStats);
        txtEmpty = findViewById(R.id.txtEmpty);
        progress = findViewById(R.id.progress);
        btnClear = findViewById(R.id.btnClear);
        ListView list = findViewById(R.id.list);
        ((TextView) findViewById(R.id.txtDate)).setText(PersianDate.today());

        adapter = new TaskAdapter();
        list.setAdapter(adapter);

        findViewById(R.id.btnAdd).setOnClickListener(v -> addTask());
        edtTask.setOnEditorActionListener((TextView v, int actionId, KeyEvent e) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                addTask();
                return true;
            }
            return false;
        });

        // زدن روی کار: انجام شد / انجام نشد
        list.setOnItemClickListener((parent, view, position, id) -> {
            Task t = tasks.get(position);
            t.done = !t.done;
            changed();
        });

        // نگه داشتن: حذف
        list.setOnItemLongClickListener((parent, view, position, id) -> {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.delete_title)
                    .setMessage(R.string.delete_msg)
                    .setPositiveButton(R.string.yes, (d, w) -> {
                        tasks.remove(position);
                        changed();
                    })
                    .setNegativeButton(R.string.no, null)
                    .show();
            return true;
        });

        btnClear.setOnClickListener(v -> {
            Iterator<Task> it = tasks.iterator();
            while (it.hasNext()) {
                if (it.next().done) it.remove();
            }
            changed();
        });

        refreshHeader();
    }

    private void addTask() {
        String title = edtTask.getText().toString().trim();
        if (title.isEmpty()) {
            Toast.makeText(this, R.string.toast_empty, Toast.LENGTH_SHORT).show();
            return;
        }
        tasks.add(0, new Task(title, false));
        edtTask.setText("");
        changed();
    }

    private void changed() {
        store.save(tasks);
        adapter.notifyDataSetChanged();
        refreshHeader();
    }

    private void refreshHeader() {
        int total = tasks.size();
        int done = 0;
        for (Task t : tasks) if (t.done) done++;

        txtStats.setText(PersianDate.toPersianDigits(done + " از " + total + " کار انجام شده"));
        progress.setProgress(total == 0 ? 0 : (done * 100 / total));
        txtEmpty.setVisibility(total == 0 ? View.VISIBLE : View.GONE);
        btnClear.setVisibility(done > 0 ? View.VISIBLE : View.GONE);
    }

    private class TaskAdapter extends ArrayAdapter<Task> {
        TaskAdapter() {
            super(MainActivity.this, 0, tasks);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View v = convertView != null ? convertView
                    : LayoutInflater.from(getContext()).inflate(R.layout.item_task, parent, false);
            Task t = getItem(position);
            TextView title = v.findViewById(R.id.txtTitle);
            TextView check = v.findViewById(R.id.txtCheck);

            title.setText(t.title);
            if (t.done) {
                title.setPaintFlags(title.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                title.setAlpha(0.5f);
                check.setText("✓");
                check.setTextColor(0xFFFFFFFF);
                check.setBackgroundColor(getResources().getColor(R.color.primary));
            } else {
                title.setPaintFlags(title.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
                title.setAlpha(1f);
                check.setText("");
                check.setBackgroundColor(0xFFE4E7EB);
            }
            return v;
        }
    }
}
