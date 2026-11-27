package com.example.bmiassignment02;

import android.content.*;
import android.content.res.Configuration;
import android.view.*;

import androidx.appcompat.app.*;

import java.util.Locale;

public class SupportActivity extends AppCompatActivity {
    @Override
    protected void attachBaseContext(Context context) {
        String language = context.getSharedPreferences("bmi_language", 0).getString("language", "");
        if (!language.isEmpty()) {
            Configuration config = new Configuration(context.getResources().getConfiguration());
            config.setLocale(Locale.forLanguageTag(language));
            context = context.createConfigurationContext(config);
        }
        super.attachBaseContext(context);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.options, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        if (item.getItemId() == R.id.menu_history) {
            startActivity(new Intent(this, HistoryActivity.class));
            return true;
        }
        if (item.getItemId() == R.id.menu_about) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.about)
                    .setMessage(R.string.about_message)
                    .setPositiveButton(R.string.ok, null)
                    .show();
            return true;
        }
        if (item.getItemId() == R.id.menu_chinese || item.getItemId() == R.id.menu_english) {

            getSharedPreferences("bmi_language", 0)
                    .edit()
                    .putString("language", item.getItemId() == R.id.menu_chinese ? "zh" : "en")
                    .apply();
            recreate();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
