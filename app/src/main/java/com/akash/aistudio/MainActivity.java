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
    String currentPrompt = "";
    String selectedSize = "9:16 Portrait";
    String selectedDuration = "1 minute";
    String selectedAgent = "None";

    final int VOICE_REQUEST = 101;
    int blue = Color.rgb(40,110,230);
    int dark = Color.rgb(25,35,55);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showHome();
    }

    void showHome() {
        ScrollView scroll = new ScrollView(this);

        root = new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(20,25,20,30);
        root.setBackgroundColor(Color.rgb(246,248,252));

        scroll.addView(root);
        setContentView(scroll);

        header();
        agents();
        commandPanel();
        workflow();
        settings();
    }

    void header() {
        root.addView(text(
            "AKASH AI STUDIO",
            28, blue, true
        ));

        root.addView(text(
            "PERSONAL AI VIDEO AUTOMATION",
            12, Color.GRAY, true
        ));

        root.addView(space(20));

        LinearLayout welcome = card();

        welcome.addView(text(
            "Welcome, Boss!",
            23, dark, true
        ));

        welcome.addView(text(
            "আপনার নির্দেশের অপেক্ষায় আছি।",
            15, Color.DKGRAY, false
        ));

        root.addView(welcome);
        root.addView(space(15));
    }

    void agents() {
        root.addView(section("YOUR THREE AI AGENTS"));

        agentCard(
            "1. RESEARCH AI",
            "YouTube ও Facebook-এর জনপ্রিয় ভিডিও গবেষণা, "
            + "ভিডিও আইডিয়া এবং বিস্তারিত Prompt তৈরি।",
            "RESEARCH"
        );

        agentCard(
            "2. FLOW AI CREATOR",
            "ভিডিওর সাইজ, দৈর্ঘ্য ও Character Consistency "
            + "অনুযায়ী ভিডিও তৈরির Workflow।",
            "FLOW"
        );

        agentCard(
            "3. EDITOR AI",
            "ভিডিও এডিটর নির্বাচন, ভিডিও পাঠানো, "
            + "এবং Gallery-তে সেভ করার ব্যবস্থা।",
            "EDITOR"
        );
    }

    void agentCard(
        String name,
        String description,
        String agent
    ) {
        LinearLayout c = card();

        c.addView(text(name,18,blue,true));
        c.addView(space(7));
        c.addView(text(description,14,dark,false));
        c.addView(space(8));

        Button b = button(agent + " OPEN");

        b.setOnClickListener(v -> openAgent(agent));

        c.addView(b);
        root.addView(c);
        root.addView(space(10));
    }

    void commandPanel() {
        root.addView(section("GIVE YOUR COMMAND"));

        commandInput = new EditText(this);
        commandInput.setHint(
            "বাংলায় যেকোনো কমান্ড লিখুন..."
        );
        commandInput.setTextSize(15);
        commandInput.setMinLines(3);
        commandInput.setGravity(Gravity.TOP);
        commandInput.setPadding(15,15,15,15);
        commandInput.setBackgroundColor(Color.WHITE);

        root.addView(commandInput);
        root.addView(space(8));

        Button send = button("SEND COMMAND");
        send.setOnClickListener(v -> runCommand());
        root.addView(send);

        Button voice = button("🎙 VOICE COMMAND");
        voice.setOnClickListener(v -> startVoice());
        root.addView(voice);

        root.addView(space(10));

        status = text(
            "● System Ready",
            14,
            Color.rgb(20,140,70),
            true
        );

        root.addView(status);
    }

    void workflow() {
        root.addView(space(15));
        root.addView(section("VIDEO WORKFLOW"));

        LinearLayout c = card();

        c.addView(text(
            "RESEARCH → FLOW → EDITOR",
            16, blue, true
        ));

        c.addView(space(8));

        c.addView(text(
            "১. Research AI ভিডিও খুঁজবে।\n"
            + "২. তোমার পছন্দ অনুযায়ী Prompt লিখবে।\n"
            + "৩. তোমার অনুমতিতে Flow-তে পাঠাবে।\n"
            + "৪. Flow ভিডিওর সাইজ ও সময় জানতে চাইবে।\n"
            + "৫. ভিডিও তৈরি হলে Editor-এ পাঠানোর ব্যবস্থা হবে।",
            14,dark,false
        ));

        root.addView(c);
    }

    void settings() {
        root.addView(space(15));
        root.addView(section("APP SETTINGS"));

        Button editor = button("SELECT VIDEO EDITOR");
        editor.setOnClickListener(v -> selectEditor());
        root.addView(editor);

        Button character = button("CHARACTER CONSISTENCY");
        character.setOnClickListener(v -> characterSettings());
        root.addView(character);

        Button storage = button("CHECK DEVICE STORAGE");
        storage.setOnClickListener(v -> checkStorage());
        root.addView(storage);

        root.addView(space(20));

        root.addView(text(
            "AKASH AI STUDIO • VERSION 1.0",
            12,Color.GRAY,true
        ));
    }

    void runCommand() {
        String command =
            commandInput.getText().toString().trim();

        if(command.isEmpty()) {
            toast("আগে একটি কমান্ড লিখুন।");
            return;
        }

        String lower = command.toLowerCase(Locale.ROOT);

        if(lower.contains("research")
            || command.contains("রিসার্চ")
            || command.contains("জনপ্রিয় ভিডিও")
            || command.contains("ট্রেন্ডিং")) {

            openAgent("RESEARCH");

        } else if(lower.contains("flow")
            || command.contains("ভিডিও তৈরি")
            || command.contains("ভিডিও বানাও")) {

            openAgent("FLOW");

        } else if(lower.contains("editor")
            || command.contains("এডিট")
            || command.contains("গ্যালারি")) {

            openAgent("EDITOR");

        } else if(command.contains("স্টোরেজ")
            || lower.contains("storage")) {

            checkStorage();

        } else {
            new AlertDialog.Builder(this)
                .setTitle("Command received")
                .setMessage(
                    "আপনার কমান্ড গ্রহণ করেছি।\n\n"
                    + "এই কমান্ডের জন্য উপযুক্ত কাজ "
                    + "পরবর্তী AI Command Engine-এ "
                    + "যুক্ত করা হবে।"
                )
                .setPositiveButton("OK",null)
                .show();
        }

        hideKeyboard();
    }

    void openAgent(String agent) {
        selectedAgent = agent;

        if(agent.equals("RESEARCH")) {
            researchScreen();
        } else if(agent.equals("FLOW")) {
            flowScreen();
        } else if(agent.equals("EDITOR")) {
            editorScreen();
        }
    }

    void researchScreen() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(1);
        layout.setPadding(22,25,22,25);
        layout.setBackgroundColor(Color.WHITE);

        TextView title = text(
            "RESEARCH AI",
            25,blue,true
        );
        layout.addView(title);

        layout.addView(space(12));

        layout.addView(text(
            "বস, আপনি কোন ধরনের জনপ্রিয় ভিডিও খুঁজতে চান?",
            16,dark,true
        ));

        EditText topic = new EditText(this);
        topic.setHint(
            "যেমন: Christian Story, Comedy, Football..."
        );
        layout.addView(topic);

        Button search = button("START RESEARCH");
        layout.addView(search);

        Button back = button("BACK TO HOME");
        layout.addView(back);

        setContentView(layout);

        search.setOnClickListener(v -> {
            String value = topic.getText().toString().trim();

            if(value.isEmpty()) {
                toast("ভিডিওর বিষয় লিখুন।");
                return;
            }

            new AlertDialog.Builder(this)
                .setTitle("Research Request")
                .setMessage(
                    "বস, আপনার গবেষণার বিষয়: "
                    + value
                    + "\n\nলাইভ YouTube ও Facebook "
                    + "Research API এখনো সংযুক্ত হয়নি। "
                    + "API যুক্ত হলে এখানে প্রকৃত "
                    + "জনপ্রিয় ভিডিওর ফলাফল আসবে।"
                )
                .setPositiveButton("OK",null)
                .show();
        });

        back.setOnClickListener(v -> showHome());
    }

    void flowScreen() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(1);
        layout.setPadding(22,25,22,25);
        layout.setBackgroundColor(Color.WHITE);

        layout.addView(text(
            "FLOW AI CREATOR",
            24,blue,true
        ));

        layout.addView(space(12));

        layout.addView(text(
            "বস, আপনার ভিডিওর সেটিংস নির্বাচন করুন।",
            15,dark,true
        ));

        Button size = button("VIDEO SIZE: " + selectedSize);
        layout.addView(size);

        size.setOnClickListener(v -> {
            String[] sizes = {
                "9:16 Portrait",
                "16:9 Landscape",
                "1:1 Square"
            };

            new AlertDialog.Builder(this)
                .setTitle("Select Video Size")
                .setItems(sizes,(d,n) -> {
                    selectedSize = sizes[n];
                    size.setText("VIDEO SIZE: " + selectedSize);
                })
                .show();
        });

        Button duration = button(
            "DURATION: " + selectedDuration
        );

        layout.addView(duration);

        duration.setOnClickListener(v -> {
            String[] times = {
                "10 seconds",
                "30 seconds",
                "1 minute",
                "3 minutes",
                "5 minutes",
                "10 minutes"
            };

            new AlertDialog.Builder(this)
                .setTitle("Select Duration")
                .setItems(times,(d,n) -> {
                    selectedDuration = times[n];
                    duration.setText(
                        "DURATION: " + selectedDuration
                    );
                })
                .show();
        });

        EditText prompt = new EditText(this);
        prompt.setHint("আপনার ভিডিও Prompt এখানে দিন");
        prompt.setMinLines(4);
        layout.addView(prompt);

        Button create = button("SEND VIDEO REQUEST");
        layout.addView(create);

        create.setOnClickListener(v -> {
            currentPrompt =
                prompt.getText().toString().trim();

            if(currentPrompt.isEmpty()) {
                toast("আগে Prompt দিন।");
                return;
            }

            new AlertDialog.Builder(this)
                .setTitle("Flow AI")
                .setMessage(
                    "বস, আপনার Prompt গ্রহণ করা হয়েছে।\n\n"
                    + "Size: " + selectedSize
                    + "\nDuration: " + selectedDuration
                    + "\n\nFlow ভিডিও তৈরির সংযোগ "
                    + "এখনো যুক্ত করা হয়নি।"
                )
                .setPositiveButton("OK",null)
                .show();
        });

        Button back = button("BACK TO HOME");
        layout.addView(back);
        back.setOnClickListener(v -> showHome());

        setContentView(layout);
    }


    String getSelectedEditor() {
        return getSharedPreferences(
            "AkashAISettings", MODE_PRIVATE
        ).getString("editor_package", "");
    }

    String getSelectedEditorName() {
        return getSharedPreferences(
            "AkashAISettings", MODE_PRIVATE
        ).getString("editor_name", "No Editor Selected");
    }

    void editorScreen() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(1);
        layout.setPadding(22,25,22,25);
        layout.setBackgroundColor(Color.WHITE);

        layout.addView(text("MY SELECTED EDITOR",24,blue,true));
        layout.addView(space(15));

        String pkg = getSelectedEditor();

        if(!pkg.isEmpty()) {
            try {
                ImageView icon = new ImageView(this);
                icon.setImageDrawable(
                    getPackageManager().getApplicationIcon(pkg)
                );

                LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(110,110);
                params.gravity = Gravity.CENTER;
                layout.addView(icon,params);

                TextView name = text(
                    getSelectedEditorName(),20,dark,true
                );
                name.setGravity(Gravity.CENTER);
                layout.addView(name);

                TextView status = text(
                    "✓ SELECTED EDITOR",
                    13,Color.rgb(20,140,70),true
                );
                status.setGravity(Gravity.CENTER);
                layout.addView(status);

            } catch(Exception e) {
                layout.addView(text(getSelectedEditorName(),18,dark,true));
            }
        } else {
            layout.addView(text(
                "এখনো কোনো Editor App নির্বাচন করা হয়নি।",
                15,dark,false
            ));
        }

        layout.addView(space(15));

        Button choose = button(
            pkg.isEmpty() ? "SELECT EDITOR APP" : "CHANGE EDITOR APP"
        );
        layout.addView(choose);
        choose.setOnClickListener(v -> selectEditor());

        Button open = button("OPEN SELECTED EDITOR");
        layout.addView(open);
        open.setEnabled(!pkg.isEmpty());
        open.setOnClickListener(v -> openSelectedEditor());

        Button back = button("BACK TO HOME");
        layout.addView(back);
        back.setOnClickListener(v -> showHome());

        setContentView(layout);
    }

    void selectEditor() {
        try {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("video/*");

            java.util.List<android.content.pm.ResolveInfo> apps =
                getPackageManager().queryIntentActivities(intent,0);

            java.util.Map<String,android.content.pm.ResolveInfo> unique =
                new java.util.TreeMap<>(String.CASE_INSENSITIVE_ORDER);

            for(android.content.pm.ResolveInfo info : apps) {
                String pkg = info.activityInfo.packageName;
                if(!pkg.equals(getPackageName())) {
                    unique.put(pkg,info);
                }
            }

            java.util.ArrayList<android.content.pm.ResolveInfo> choices =
                new java.util.ArrayList<>(unique.values());

            if(choices.isEmpty()) {
                toast("ভিডিও গ্রহণ করতে পারে এমন অ্যাপ পাওয়া যায়নি।");
                return;
            }

            String[] names = new String[choices.size()];

            for(int i=0;i<choices.size();i++) {
                names[i] = choices.get(i).loadLabel(
                    getPackageManager()
                ).toString();
            }

            new AlertDialog.Builder(this)
                .setTitle("SELECT YOUR EDITOR APP")
                .setItems(names,(dialog,which) -> {
                    android.content.pm.ResolveInfo selected =
                        choices.get(which);

                    String selectedPackage =
                        selected.activityInfo.packageName;

                    getSharedPreferences(
                        "AkashAISettings",MODE_PRIVATE
                    ).edit()
                        .putString("editor_package",selectedPackage)
                        .putString("editor_name",names[which])
                        .apply();

                    toast(names[which] + " selected!");
                    editorScreen();
                })
                .setNegativeButton("CANCEL",null)
                .show();

        } catch(Exception e) {
            toast("Editor App তালিকা খুলতে সমস্যা হয়েছে।");
        }
    }

    void openSelectedEditor() {
        String pkg = getSelectedEditor();

        if(pkg.isEmpty()) {
            selectEditor();
            return;
        }

        try {
            Intent launch =
                getPackageManager().getLaunchIntentForPackage(pkg);

            if(launch != null) {
                startActivity(launch);
            } else {
                toast("নির্বাচিত অ্যাপটি সরাসরি খোলা যাচ্ছে না।");
            }
        } catch(Exception e) {
            toast("Editor App খোলা যায়নি।");
        }
    }

    void characterSettings() {
        EditText rules = new EditText(this);
        rules.setMinLines(5);
        rules.setText(
            "Keep the same face, clothes, hairstyle, "
            + "age and character identity in every scene."
        );

        new AlertDialog.Builder(this)
            .setTitle("Character Consistency Rules")
            .setMessage(
                "প্রতিটি দৃশ্যে চরিত্রের চেহারা ও পোশাক "
                + "একই রাখার নির্দেশনা।"
            )
            .setView(rules)
            .setPositiveButton("SAVE",(d,w) -> {
                toast("Character rules saved for this session.");
            })
            .setNegativeButton("CANCEL",null)
            .show();
    }

    void checkStorage() {
        android.os.StatFs fs = new android.os.StatFs(
            android.os.Environment.getDataDirectory().getPath()
        );

        long free = fs.getAvailableBytes()
            / (1024 * 1024);

        String message;

        if(free < 500) {
            message =
                "বস, আপনার Storage প্রায় পূর্ণ। "
                + "ভিডিও সেভ করতে সমস্যা হতে পারে।";
        } else {
            message =
                "বস, আপনার ডিভাইসে "
                + free + " MB জায়গা খালি আছে।";
        }

        new AlertDialog.Builder(this)
            .setTitle("Storage Monitor")
            .setMessage(message)
            .setPositiveButton("OK",null)
            .show();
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

            startActivityForResult(intent,VOICE_REQUEST);

        } catch(Exception e) {
            toast("Voice recognition পাওয়া যাচ্ছে না।");
        }
    }

    @Override
    protected void onActivityResult(
        int requestCode,
        int resultCode,
        Intent data
    ) {
        super.onActivityResult(
            requestCode,resultCode,data
        );

        if(requestCode == VOICE_REQUEST
            && resultCode == RESULT_OK
            && data != null) {

            ArrayList<String> results =
                data.getStringArrayListExtra(
                    RecognizerIntent.EXTRA_RESULTS
                );

            if(results != null && !results.isEmpty()) {
                commandInput.setText(results.get(0));
                runCommand();
            }
        }
    }

    LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(1);
        c.setPadding(17,17,17,17);
        c.setBackgroundColor(Color.WHITE);
        c.setElevation(3);
        return c;
    }

    TextView section(String value) {
        return text(value,17,dark,true);
    }

    TextView text(
        String value,
        int size,
        int color,
        boolean bold
    ) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);

        if(bold) {
            t.setTypeface(null,Typeface.BOLD);
        }

        return t;
    }

    Button button(String value) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(blue)
        );
        return b;
    }

    View space(int height) {
        View v = new View(this);
        v.setLayoutParams(
            new LinearLayout.LayoutParams(1,height)
        );
        return v;
    }

    void hideKeyboard() {
        try {
            ((InputMethodManager)getSystemService(
                INPUT_METHOD_SERVICE
            )).hideSoftInputFromWindow(
                commandInput.getWindowToken(),0
            );
        } catch(Exception ignored) {}
    }

    void toast(String message) {
        Toast.makeText(
            this,message,Toast.LENGTH_SHORT
        ).show();
    }
}
