package lk.techict.taskmate;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class TaskAdapter extends BaseAdapter {

    private Context context;
    private ArrayList<String> tasks;
    private ArrayList<Boolean> checked;
    private ArrayList<String> taskIds;
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    public TaskAdapter(Context context, ArrayList<String> tasks,
                       ArrayList<Boolean> checked, ArrayList<String> taskIds,
                       FirebaseFirestore db, FirebaseAuth auth) {
        this.context = context;
        this.tasks = tasks;
        this.checked = checked;
        this.taskIds = taskIds;
        this.db = db;
        this.auth = auth;
    }

    @Override
    public int getCount() { return tasks.size(); }

    @Override
    public Object getItem(int i) { return tasks.get(i); }

    @Override
    public long getItemId(int i) { return i; }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {

        convertView = LayoutInflater.from(context)
                .inflate(R.layout.item_task, parent, false);

        CheckBox cb = convertView.findViewById(R.id.cbTask);
        TextView tv = convertView.findViewById(R.id.tvTaskName);
        ImageButton btnEdit = convertView.findViewById(R.id.btnEdit);
        ImageButton btnDelete = convertView.findViewById(R.id.btnDelete);

        tv.setText(tasks.get(position));
        tv.setPaintFlags(0);

        cb.setOnCheckedChangeListener(null);
        boolean isChecked = checked.get(position);
        cb.setChecked(isChecked);
        updateTaskAppearance(tv, isChecked);

        cb.setOnClickListener(v -> {
            boolean nowChecked = cb.isChecked();
            checked.set(position, nowChecked);
            updateTaskAppearance(tv, nowChecked);
            FirebaseUser user = auth.getCurrentUser();
            if (user != null && db != null) {
                db.collection("users").document(user.getUid())
                        .collection("tasks").document(taskIds.get(position))
                        .update("done", nowChecked);
            }
        });

        btnEdit.setOnClickListener(v -> showEditDialog(position));

        btnDelete.setOnClickListener(v -> showDeleteDialog(position));

        return convertView;
    }

    private void updateTaskAppearance(TextView tv, boolean isChecked) {
        if (isChecked) {
            tv.setPaintFlags(tv.getPaintFlags() |
                    Paint.STRIKE_THRU_TEXT_FLAG | Paint.ANTI_ALIAS_FLAG);
            tv.setTextColor(0xFF9CA3AF);
        } else {
            tv.setPaintFlags(Paint.ANTI_ALIAS_FLAG);
            tv.setTextColor(0xFF1A1A2E);
        }
    }

    private void showDeleteDialog(int position) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundResource(R.drawable.card_white);
        layout.setPadding(48, 48, 48, 48);

        TextView titleText = new TextView(context);
        titleText.setText("Delete Task");
        titleText.setTextSize(24);
        titleText.setTextColor(0xFF003D82);
        titleText.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        titleParams.setMargins(0, 0, 0, 8);
        titleText.setLayoutParams(titleParams);
        layout.addView(titleText);

        TextView message = new TextView(context);
        message.setText("Are you sure you want to delete this task?");
        message.setTextSize(14);
        message.setTextColor(0xFF6B7280);
        LinearLayout.LayoutParams msgParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        msgParams.setMargins(0, 0, 0, 32);
        message.setLayoutParams(msgParams);
        layout.addView(message);

        LinearLayout btnRow = new LinearLayout(context);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(android.view.Gravity.END);
        btnRow.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView btnCancel = new TextView(context);
        btnCancel.setText("Cancel");
        btnCancel.setTextColor(0xFF1A56DB);
        btnCancel.setTextSize(14);
        btnCancel.setTypeface(null, android.graphics.Typeface.BOLD);
        btnCancel.setPadding(24, 20, 24, 20);

        TextView btnDel = new TextView(context);
        btnDel.setText("Delete");
        btnDel.setTextColor(0xFFC30000);
        btnDel.setTextSize(14);
        btnDel.setTypeface(null, android.graphics.Typeface.BOLD);
        btnDel.setPadding(24, 20, 24, 20);
        LinearLayout.LayoutParams delParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        delParams.setMargins(8, 0, 0, 0);
        btnDel.setLayoutParams(delParams);

        btnRow.addView(btnCancel);
        btnRow.addView(btnDel);
        layout.addView(btnRow);

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setView(layout)
                .create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(
                    android.R.color.transparent);
        }

        btnCancel.setOnClickListener(cv -> dialog.dismiss());

        btnDel.setOnClickListener(dv -> {

            FirebaseUser user = auth.getCurrentUser();

            if (user != null && db != null) {

                String taskId = taskIds.get(position);

                tasks.remove(position);
                checked.remove(position);
                taskIds.remove(position);

                notifyDataSetChanged();

                dialog.dismiss();

                db.collection("users").document(user.getUid())
                        .collection("tasks").document(taskId)
                        .delete()
                        .addOnFailureListener(e ->
                                Toast.makeText(context, "Error deleting task",
                                        Toast.LENGTH_SHORT).show());
            }
        });

        dialog.show();

        if (dialog.getWindow() != null) {
            android.view.WindowManager.LayoutParams params =
                    dialog.getWindow().getAttributes();
            float density = context.getResources().getDisplayMetrics().density;
            params.width = (int)(312 * density);
            dialog.getWindow().setAttributes(params);
        }
    }

    private void showEditDialog(int position) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundResource(R.drawable.card_white);
        layout.setPadding(48, 48, 48, 48);

        TextView title = new TextView(context);
        title.setText("Edit task");
        title.setTextSize(20);
        title.setTextColor(0xFF003D82);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setGravity(android.view.Gravity.CENTER);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        titleParams.setMargins(0, 0, 0, 24);
        title.setLayoutParams(titleParams);
        layout.addView(title);

        final EditText input = new EditText(context);
        input.setText(tasks.get(position));
        input.setTextSize(14);
        input.setTextColor(0xFF1A1A2E);
        input.setBackground(context.getResources().getDrawable(
                R.drawable.input_border_top_bottom, null));
        input.setPadding(24, 0, 24, 0);
        input.setGravity(android.view.Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 130);
        inputParams.setMargins(0, 0, 0, 16);
        input.setLayoutParams(inputParams);
        layout.addView(input);

        LinearLayout btnRow = new LinearLayout(context);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(android.view.Gravity.END);
        btnRow.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView btnCancel = new TextView(context);
        btnCancel.setText("Cancel");
        btnCancel.setTextColor(0xFF1A56DB);
        btnCancel.setTextSize(14);
        btnCancel.setPadding(24, 20, 24, 20);

        TextView btnSave = new TextView(context);
        btnSave.setText("Save");
        btnSave.setTextColor(0xFFFFFFFF);
        btnSave.setTextSize(14);
        btnSave.setTypeface(null, android.graphics.Typeface.BOLD);
        btnSave.setBackgroundResource(R.drawable.btn_blue_rounded);
        btnSave.setPadding(50, 20, 50, 20);
        LinearLayout.LayoutParams saveParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        saveParams.setMargins(16, 0, 0, 0);
        btnSave.setLayoutParams(saveParams);

        btnRow.addView(btnCancel);
        btnRow.addView(btnSave);
        layout.addView(btnRow);

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setView(layout)
                .create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(
                    android.R.color.transparent);
        }

        btnCancel.setOnClickListener(cv -> dialog.dismiss());

        btnSave.setOnClickListener(sv -> {
            String newTask = input.getText().toString().trim();
            FirebaseUser user = auth.getCurrentUser();

            if (!newTask.isEmpty() && user != null && db != null) {

                tasks.set(position, newTask);
                notifyDataSetChanged();

                dialog.dismiss();

                db.collection("users").document(user.getUid())
                        .collection("tasks").document(taskIds.get(position))
                        .update("title", newTask)
                        .addOnFailureListener(e ->
                                Toast.makeText(context, "Error updating task",
                                        Toast.LENGTH_SHORT).show());

            } else if (newTask.isEmpty()) {
                input.setError("Please enter a task");
            }
        });

        dialog.show();

        if (dialog.getWindow() != null) {
            android.view.WindowManager.LayoutParams params =
                    dialog.getWindow().getAttributes();
            float density = context.getResources().getDisplayMetrics().density;
            params.width = (int)(312 * density);
            dialog.getWindow().setAttributes(params);
        }
    }
}