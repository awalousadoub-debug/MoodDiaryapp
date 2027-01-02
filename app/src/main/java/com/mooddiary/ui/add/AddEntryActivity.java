package com.mooddiary.ui.add;

import android.os.Bundle;
import android.widget.EditText;
import com.mooddiary.R;
import com.mooddiary.analysis.SentimentAnalyzer;
import com.mooddiary.data.*;
import com.mooddiary.security.BaseActivity;

public class AddEntryActivity extends BaseActivity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.md_add);
        EditText field = findViewById(R.id.md_text);
        JournalDb db = JournalDb.get(this);
        Entry found = db.find(getIntent().getLongExtra("id", -1));
        if (found != null && b == null) field.setText(found.text);
        findViewById(R.id.md_save).setOnClickListener(v -> {
            String text = field.getText().toString().trim();
            if (text.isEmpty()) { field.setError("Texte vide"); return; }
            Entry e = found != null ? found : new Entry();
            e.text = text;
            e.emotion = "Non analysé";
            e.score = 0;
            if (found == null) { e.date = System.currentTimeMillis(); db.insert(e); } else db.update(e);
            SentimentAnalyzer.analyze(this, e.id, text);
            finish();
        });
    }
}
