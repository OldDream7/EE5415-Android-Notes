package com.example.bmiassignment02;

import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.view.Menu;
import android.view.MenuItem;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;


public class SupportActivity extends AppCompatActivity {
    private String attachedLanguage;
    @Override
    protected void attachBaseContext(Context context) {
        attachedLanguage = context.getSharedPreferences("electricity_language", 0).getString("language", "");
        if (!attachedLanguage.isEmpty()) {
            Configuration config = new Configuration(context.getResources().getConfiguration());
            config.setLocale(Locale.forLanguageTag(attachedLanguage));
            context = context.createConfigurationContext(config);
        }
        super.attachBaseContext(context);
    }
    @Override
    protected void onResume() {
        super.onResume();
        String selected = getSharedPreferences("electricity_language", 0).getString("language", "");
        if (!selected.equals(attachedLanguage)) recreate();
    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.options, menu);
        return true;
    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menu_history) {
            if (!(this instanceof HistoryActivity)) startActivity(new Intent(this, HistoryActivity.class));
            return true;
        }
        if (item.getItemId() == R.id.menu_about) {
            new AlertDialog.Builder(this).setTitle(R.string.about).setMessage(R.string.about_message)
                    .setPositiveButton(R.string.ok, null).show();
            return true;
        }
        if (item.getItemId() == R.id.menu_chinese || item.getItemId() == R.id.menu_english) {
            getSharedPreferences("electricity_language", 0).edit().putString("language",
                    item.getItemId() == R.id.menu_chinese ? "zh" : "en").apply();
            recreate();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
