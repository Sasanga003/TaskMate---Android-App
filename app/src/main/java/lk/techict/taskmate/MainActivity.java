package lk.techict.taskmate;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    ListView lvTasks;
    LinearLayout fabAdd;
    ArrayList<String> tasks = new ArrayList<>();
    ArrayList<Boolean> checked = new ArrayList<>();
    ArrayList<String> taskIds = new ArrayList<>();
    TaskAdapter adapter;
    FirebaseFirestore db;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        lvTasks = findViewById(R.id.lvTasks);
        fabAdd = findViewById(R.id.fabAdd);

        adapter = new TaskAdapter(this, tasks, checked, taskIds, db, auth);
        lvTasks.setAdapter(adapter);

        loadTasksFromFirebase();

        fabAdd.setOnClickListener(v -> showAddDialog());

        findViewById(R.id.navAbout).setOnClickListener(v ->
                startActivity(new Intent(this, AboutActivity.class)));
        findViewById(R.id.navProfile).setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));
        findViewById(R.id.navTasks).setOnClickListener(v -> {});
    }

    void loadTasksFromFirebase() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return;

        db.collection("users").document(user.getUid())
                .collection("tasks")
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null) {
                        Toast.makeText(this, "Error: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (snapshots != null) {
                        tasks.clear();
                        checked.clear();
                        taskIds.clear();
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            String title = doc.getString("title");
                            if (title != null) {
                                tasks.add(title);
                                Boolean done = doc.getBoolean("done");
                                checked.add(done != null ? done : false);
                                taskIds.add(doc.getId());
                            }
                        }
                        runOnUiThread(() -> adapter.notifyDataSetChanged());
                    }
                });
    }

    void showAddDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundResource(R.drawable.card_white);
        layout.setPadding(48, 48, 48, 48);

        TextView title = new TextView(this);
        title.setText("Add new task");
        title.setTextSize(20);
        title.setTextColor(0xFF1A56DB);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        titleParams.setMargins(0, 0, 0, 24);
        title.setLayoutParams(titleParams);
        layout.addView(title);

        final EditText input = new EditText(this);
        input.setHint("Enter the to-do item here");
        input.setHintTextColor(0xFF9CA3AF);
        input.setTextSize(14);
        input.setBackground(getResources().getDrawable(R.drawable.input_border_top_bottom, null));
        input.setPadding(24, 0, 24, 0);
        input.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 130);
        inputParams.setMargins(0, 24, 0, 32);
        input.setLayoutParams(inputParams);
        layout.addView(input);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.END);
        btnRow.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView btnCancel = new TextView(this);
        btnCancel.setText("Cancel");
        btnCancel.setTextColor(0xFF1A56DB);
        btnCancel.setTextSize(14);
        btnCancel.setPadding(24, 20, 24, 20);

        TextView btnAdd = new TextView(this);
        btnAdd.setText("Add");
        btnAdd.setTextColor(0xFFFFFFFF);
        btnAdd.setTextSize(14);
        btnAdd.setTypeface(null, android.graphics.Typeface.BOLD);
        btnAdd.setBackgroundResource(R.drawable.btn_blue_rounded);
        btnAdd.setPadding(50, 20, 50, 20);
        LinearLayout.LayoutParams addParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        addParams.setMargins(16, 0, 0, 24);
        btnAdd.setLayoutParams(addParams);

        btnRow.addView(btnCancel);
        btnRow.addView(btnAdd);
        layout.addView(btnRow);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(layout)
                .create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(
                    android.R.color.transparent);
        }

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnAdd.setOnClickListener(v -> {
            String task = input.getText().toString().trim();
            FirebaseUser user = auth.getCurrentUser();

            if (!task.isEmpty() && user != null) {
                Map<String, Object> taskMap = new HashMap<>();
                taskMap.put("title", task);
                taskMap.put("done", false);

                dialog.dismiss();

                db.collection("users").document(user.getUid())
                        .collection("tasks").add(taskMap)
                        .addOnFailureListener(e ->
                                Toast.makeText(this, "Failed to add task",
                                        Toast.LENGTH_SHORT).show());

            } else if (task.isEmpty()) {
                input.setError("Please enter a task");
            } else {
                Toast.makeText(this, "User session expired.",
                        Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();

        if (dialog.getWindow() != null) {
            android.view.WindowManager.LayoutParams params =
                    dialog.getWindow().getAttributes();
            float density = getResources().getDisplayMetrics().density;
            params.width = (int)(312 * density);
            dialog.getWindow().setAttributes(params);
        }
    }
}