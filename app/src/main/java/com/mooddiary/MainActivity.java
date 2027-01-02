package com.mooddiary;

import android.content.Intent;
import android.os.Bundle;
import com.mooddiary.security.BaseActivity;
import com.mooddiary.ui.add.AddEntryActivity;
import com.mooddiary.ui.history.HistoryActivity;
import com.mooddiary.ui.reminder.ReminderActivity;
import com.mooddiary.ui.stats.StatisticsActivity;

public class MainActivity extends BaseActivity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.md_main);
        link(R.id.md_add, AddEntryActivity.class);
        link(R.id.md_history, HistoryActivity.class);
        link(R.id.md_stats, StatisticsActivity.class);
        link(R.id.md_reminder, ReminderActivity.class);
    }

    private void link(int id, Class<?> screen) {
        findViewById(id).setOnClickListener(v -> {
            startActivity(new Intent(this, screen));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }
}
