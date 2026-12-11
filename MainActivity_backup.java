package com.akash.aistudio;

import android.app.*;
import android.os.*;
import android.content.*;
import android.speech.RecognizerIntent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {

    LinearLayout root;
    EditText commandInput;
    TextView status;
    final int VOICE_REQUEST = 101;

    int blue = Color.rgb(40, 110, 230);
    int dark = Color.rgb(25, 35, 55);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(20, 28, 20, 30);
        root.setBackgroundColor(Color.rgb(246,248,252));
        scroll.addView(root);
        setContentView(scroll);

        header();
        agents();
        commandPanel();
        settings();
    }

    void header() {
        TextView title = text("AKASH AI STUDIO", 27, blue, true);
        root.addView(title);

        root.addView(text(
            "Your Personal AI Video Automation Center",
            13, Color.DKGRAY, false
        ));

        root.addView(space(20));

        TextView welcome = text(
            "Welcome, Boss!",
            22, dark, true
        );
        root.addView(welcome);

        root.addView(text(
            "আপনার নির্দেশের অপেক্ষায় আছি।",
            15, Color.DKGRAY, false
        ));

        root.addView(space(18));
    }

    void agents() {
        root.addView(section("YOUR AI AGENTS"));

        agentCard(
            "1. Research AI",
            "YouTube ও Facebook-এর জনপ্রিয় ভিডিও গবেষণা এবং ভিডিও প্রম্পট তৈরি।",
            "RESEARCH"
        );

        agentCard(
            "2. Flow AI Creator",
            "ভিডিওর সাইজ, দৈর্ঘ্য ও Character Consistency অনুযায়ী ভিডিও তৈরির ব্যবস্থা।",
            "FLOW"
        );

        agentCard(
            "3. Editor AI",
            "ভিডিও এডিটিং, মিউজিক এবং Gallery-তে সেভ করার ব্যবস্থা।",
            "EDITOR"
        );
    }

    void agentCard(String name, String description, String action) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(18, 17, 18, 17);
        card.setBackgroundColor(Color.WHITE);

        LinearLayout.LayoutParams cp =
            new LinearLayout.LayoutParams(-1, -2);
        cp.setMargins(0, 0, 0, 14);
        card.setElevation(3);
        root.addView(card, cp);

        card.addView(text(name, 19, blue, true));
        card.addView(space(6));
        card.addView(text(description, 14, dark, false));
        card.addView(space(10));

        Button button = new Button(this);
        button.setText(action + " AGENT");
        button.setTextColor(Color.WHITE);
        button.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(blue)
        );

        button.setOnClickListener(v -> {
            commandInput.setText(action + " ");
            commandInput.requestFocus();
            Toast.makeText(
                this,
                name + " selected",
                Toast.LENGTH_SHORT
            ).show();
        });

        card.addView(button);
    }

    void commandPanel() {
        root.addView(section("GIVE YOUR COMMAND"));

        commandInput = new EditText(this);
        commandInput.setHint(
            "এখানে বাংলায় তোমার কমান্ড লেখো..."
        );
        commandInput.setTextSize(15);
        commandInput.setMinLines(3);
        commandInput.setGravity(Gravity.TOP);
        commandInput.setPadding(15, 15, 15, 15);
        commandInput.setBackgroundColor(Color.WHITE);
        root.addView(commandInput);

        root.addView(space(10));

        Button send = new Button(this);
        send.setText("SEND COMMAND");
        send.setTextColor(Color.WHITE);
        send.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(blue)
        );
        root.addView(send);

        send.setOnClickListener(v -> runCommand());

        Button voice = new Button(this);
        voice.setText("🎙 VOICE COMMAND");
        root.addView(voice);

        voice.setOnClickListener(v -> startVoice());

        root.addView(space(10));

        status = text(
            "Status: Ready for commands",
            14, Color.rgb(20,140,70), true
        );
        root.addView(status);
    }

    void runCommand() {
        String command = commandInput.getText().toString().trim();

        if (command.isEmpty()) {
            Toast.makeText(
                this,
                "আগে একটি কমান্ড লিখুন",
                Toast.LENGTH_SHORT
            ).show();
            return;
        }

        String result;

        String lower = command.toLowerCase(Locale.ROOT);

        if (lower.contains("research") ||
            command.contains("রিসার্চ") ||
            command.contains("জনপ্রিয় ভিডিও")) {

            result = "Research AI নির্বাচিত হয়েছে। "
                + "পরবর্তী সংস্করণে অনলাইন গবেষণা সংযোগ যুক্ত হবে।";

        } else if (lower.contains("flow") ||
                   command.contains("ভিডিও তৈরি")) {

            result = "Flow AI Creator নির্বাচিত হয়েছে। "
                + "ভিডিও তৈরির সংযোগ এখনো সেটআপ করা হয়নি।";

        } else if (lower.contains("editor") ||
                   command.contains("এডিট")) {

            result = "Editor AI নির্বাচিত হয়েছে। "
                + "এডিটর অ্যাপ সংযোগ পরবর্তী ধাপে যুক্ত হবে।";

        } else {
            result = "আপনার কমান্ড গ্রহণ করা হয়েছে। "
                + "কোন AI Agent কাজ করবে তা আরও উন্নতভাবে বুঝতে "
                + "পরবর্তী ধাপে AI Command Engine যুক্ত হবে।";
        }

        status.setText("Status: Command received");
        new AlertDialog.Builder(this)
            .setTitle("Akash AI Studio")
            .setMessage(result)
            .setPositiveButton("OK", null)
            .show();

        ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE))
            .hideSoftInputFromWindow(commandInput.getWindowToken(), 0);
    }

    void startVoice() {
        try {
            Intent intent = new Intent(
                RecognizerIntent.ACTION_RECOGNIZE_SPEECH
            );

            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            );

            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                "bn-BD"
            );

            intent.putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "আপনার কমান্ড বলুন"
            );

            startActivityForResult(intent, VOICE_REQUEST);

        } catch (Exception e) {
            Toast.makeText(
                this,
                "Voice recognition পাওয়া যাচ্ছে না।",
                Toast.LENGTH_LONG
            ).show();
        }
    }

    @Override
    protected void onActivityResult(
        int requestCode, int resultCode, Intent data
    ) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == VOICE_REQUEST &&
            resultCode == RESULT_OK &&
            data != null) {

            ArrayList<String> results = data.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            );

            if (results != null && !results.isEmpty()) {
                commandInput.setText(results.get(0));
            }
        }
    }

    void settings() {
        root.addView(space(20));
        root.addView(section("APP SETTINGS"));

        Button apps = new Button(this);
        apps.setText("SELECT VIDEO EDITOR APP");
        root.addView(apps);

        apps.setOnClickListener(v -> {
            Intent intent = new Intent(
                Intent.ACTION_VIEW,
                android.net.Uri.parse("https://play.google.com/store/apps")
            );
            startActivity(intent);
        });

        Button storage = new Button(this);
        storage.setText("STORAGE INFORMATION");
        root.addView(storage);

        storage.setOnClickListener(v -> {
            android.os.StatFs fs = new android.os.StatFs(
                android.os.Environment.getDataDirectory().getPath()
            );
            long free = fs.getAvailableBytes() / (1024 * 1024);

            new AlertDialog.Builder(this)
                .setTitle("Storage")
                .setMessage("Available device storage: "
                    + free + " MB")
                .setPositiveButton("OK", null)
                .show();
        });

        root.addView(space(20));
        root.addView(text(
            "AKASH AI STUDIO • VERSION 1.0",
            12, Color.GRAY, true
        ));
    }

    TextView section(String value) {
        TextView t = text(value, 17, dark, true);
        t.setPadding(0, 12, 0, 12);
        return t;
    }

    TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);

        if (bold) {
            t.setTypeface(null, Typeface.BOLD);
        }

        return t;
    }

    View space(int height) {
        View v = new View(this);
        v.setLayoutParams(
            new LinearLayout.LayoutParams(1, height)
        );
        return v;
    }
}
