package com.akash.aistudio;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.*;
import android.speech.RecognizerIntent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {

    LinearLayout root;
    EditText commandInput;
    TextView status;
    Handler handler = new Handler();

    String currentPrompt = "";
    String selectedSize = "9:16 Portrait";
    String selectedDuration = "1 minute";
    String selectedAgent = "None";

    final int VOICE_REQUEST = 101;

    int bg = Color.rgb(12,17,32);
    int panel = Color.rgb(25,34,55);
    int blue = Color.rgb(65,130,255);
    int cyan = Color.rgb(45,205,220);
    int white = Color.WHITE;
    int muted = Color.rgb(170,185,210);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showSplash();
    }

    // ---------- SPLASH / LOADING ----------

    void showSplash() {
        LinearLayout screen = new LinearLayout(this);
        screen.setOrientation(1);
        screen.setGravity(Gravity.CENTER);
        screen.setPadding(30,30,30,30);
        screen.setBackgroundColor(bg);

        TextView logo = text("AKASH",38,white,true);
        logo.setGravity(Gravity.CENTER);
        screen.addView(logo);

        TextView sub = text("AI STUDIO",24,cyan,true);
        sub.setGravity(Gravity.CENTER);
        screen.addView(sub);

        screen.addView(space(25));

        TextView message = text(
            "YOUR PERSONAL AI WORKSPACE",
            12,muted,true
        );
        message.setGravity(Gravity.CENTER);
        screen.addView(message);

        screen.addView(space(35));

        ProgressBar progress = new ProgressBar(
            this,null,android.R.attr.progressBarStyleHorizontal
        );
        progress.setMax(100);
        progress.setProgress(0);
        progress.setProgressTintList(
            android.content.res.ColorStateList.valueOf(cyan)
        );
        progress.setProgressBackgroundTintList(
            android.content.res.ColorStateList.valueOf(panel)
        );

        screen.addView(progress,
            new LinearLayout.LayoutParams(-1,12));

        screen.addView(space(12));

        TextView percent = text("0%",18,white,true);
        percent.setGravity(Gravity.CENTER);
        screen.addView(percent);

        TextView loading = text(
            "Initializing AI Studio...",
            13,muted,false
        );
        loading.setGravity(Gravity.CENTER);
        screen.addView(loading);

        setContentView(screen);

        final int[] value = {0};

        Runnable task = new Runnable() {
            @Override
            public void run() {
                value[0] += 2;
                if(value[0] > 100) value[0] = 100;

                progress.setProgress(value[0]);
                percent.setText(value[0] + "%");

                if(value[0] < 100) {
                    handler.postDelayed(this,25);
                } else {
                    loading.setText("Welcome to Akash AI Studio");
                    handler.postDelayed(() -> showHome(),350);
                }
            }
        };

        handler.postDelayed(task,100);
    }

    // ---------- HOME DASHBOARD ----------

    void showHome() {
        ScrollView scroll = new ScrollView(this);

        root = new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(18,25,18,30);
        root.setBackgroundColor(bg);

        scroll.addView(root);
        setContentView(scroll);

        header();
        agents();
        commandPanel();
        workflow();
        settings();
    }

    void header() {
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(0);
        top.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(1);

        brand.addView(text(
            "AKASH AI STUDIO",25,white,true
        ));

        brand.addView(text(
            "PERSONAL AI WORKSPACE",11,cyan,true
        ));

        top.addView(brand,
            new LinearLayout.LayoutParams(0,-2,1));

        TextView version = text("V 2.0",11,cyan,true);
        version.setPadding(12,8,12,8);
        version.setBackground(round(cyan,25));
        version.setTextColor(bg);
        top.addView(version);

        root.addView(top);
        root.addView(space(20));

        LinearLayout welcome = card();

        welcome.addView(text(
            "Welcome Back!",24,white,true
        ));

        welcome.addView(space(5));

        welcome.addView(text(
            "তোমার AI Studio প্রস্তুত। কী কাজ করতে চাও?",
            14,muted,false
        ));

        welcome.addView(space(15));

        rowText(welcome,"SYSTEM STATUS","● READY",cyan);

        root.addView(welcome);
        root.addView(space(22));
    }

    void agents() {
        root.addView(section("YOUR AI AGENTS"));

        agentCard(
            "01  RESEARCH AI",
            "Trending video research ও নতুন ভিডিও আইডিয়া।",
            "RESEARCH","search",blue
        );

        agentCard(
            "02  FLOW AI CREATOR",
            "Video Generator নির্বাচন ও ভিডিও তৈরির Workflow।",
            "FLOW","video",cyan
        );

        agentCard(
            "03  EDITOR AI",
            "Editor App নির্বাচন ও ভিডিও পাঠানোর ব্যবস্থা।",
            "EDITOR","edit",Color.rgb(170,125,255)
        );

        agentCard(
            "04  AUTO PUBLISH",
            "YouTube ও Facebook প্রকাশনার সেটিংস।",
            "PUBLISH","upload",Color.rgb(255,170,80)
        );
    }

    void agentCard(
        String name,String description,
        String agent,String icon,int color
    ) {
        LinearLayout c = card();

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(0);
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView symbol = text(
            icon.equals("search") ? "⌕" :
            icon.equals("video") ? "▶" :
            icon.equals("edit") ? "✎" : "↑",
            28,color,true
        );

        symbol.setGravity(Gravity.CENTER);
        symbol.setBackground(round(panel,16));
        symbol.setPadding(13,7,13,7);

        top.addView(symbol);
        top.addView(space(12));

        TextView title = text(name,17,white,true);
        top.addView(title);

        c.addView(top);
        c.addView(space(10));
        c.addView(text(description,13,muted,false));
        c.addView(space(12));

        Button open = button("OPEN " + agent);
        open.setOnClickListener(v -> openAgent(agent));
        c.addView(open);

        root.addView(c);
        root.addView(space(11));
    }

    // ---------- COMMAND CENTER ----------

    void commandPanel() {
        root.addView(space(10));
        root.addView(section("AI COMMAND CENTER"));

        LinearLayout c = card();

        c.addView(text(
            "Give Your Command",
            19,white,true
        ));

        commandInput = new EditText(this);
        commandInput.setHint(
            "বাংলায় যেকোনো কমান্ড লিখুন..."
        );
        commandInput.setHintTextColor(muted);
        commandInput.setTextColor(white);
        commandInput.setTextSize(15);
        commandInput.setMinLines(3);
        commandInput.setGravity(Gravity.TOP);
        commandInput.setPadding(14,14,14,14);
        commandInput.setBackground(round(bg,14));

        c.addView(space(10));
        c.addView(commandInput);
        c.addView(space(10));

        Button send = button("SEND COMMAND");
        send.setOnClickListener(v -> runCommand());
        c.addView(send);

        Button voice = button("🎙  VOICE COMMAND");
        voice.setOnClickListener(v -> startVoice());
        c.addView(voice);

        status = text(
            "● System Ready",
            13,cyan,true
        );

        c.addView(space(10));
        c.addView(status);

        root.addView(c);
    }

    void workflow() {
        root.addView(space(20));
        root.addView(section("VIDEO WORKFLOW"));

        LinearLayout c = card();

        c.addView(text(
            "RESEARCH  →  FLOW  →  EDITOR",
            16,cyan,true
        ));

        c.addView(space(10));

        c.addView(text(
            "1. Research AI ভিডিওর বিষয় খুঁজবে।\n\n"
            + "2. তোমার পছন্দ অনুযায়ী Prompt তৈরি হবে।\n\n"
            + "3. তোমার অনুমতিতে Video Generator-এ যাবে।\n\n"
            + "4. ভিডিও তৈরি হলে Editor-এ পাঠানো হবে।\n\n"
            + "5. অনুমোদনের পর প্রকাশনার ব্যবস্থা হবে।",
            14,muted,false
        ));

        root.addView(c);
    }

    void settings() {
        root.addView(space(20));
        root.addView(section("STUDIO SETTINGS"));

        Button generator = button("SELECT VIDEO GENERATOR");
        generator.setOnClickListener(v -> generatorScreen());
        root.addView(generator);

        Button editor = button("SELECT VIDEO EDITOR");
        editor.setOnClickListener(v -> selectEditor());
        root.addView(editor);

        Button character = button("CHARACTER CONSISTENCY");
        character.setOnClickListener(v -> characterSettings());
        root.addView(character);

        Button storage = button("CHECK DEVICE STORAGE");
        storage.setOnClickListener(v -> checkStorage());
        root.addView(storage);

        root.addView(space(18));

        TextView footer = text(
            "AKASH AI STUDIO • VERSION 2.0",
            11,muted,true
        );
        footer.setGravity(Gravity.CENTER);
        root.addView(footer);
    }

    // ---------- COMMAND ROUTING ----------

    void runCommand() {
        if(commandInput == null) return;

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

        } else if(command.contains("আপলোড")
            || lower.contains("publish")) {

            openAgent("PUBLISH");

        } else if(command.contains("স্টোরেজ")
            || lower.contains("storage")) {

            checkStorage();

        } else {
            new AlertDialog.Builder(this)
                .setTitle("Command Received")
                .setMessage(
                    "কমান্ড গ্রহণ করা হয়েছে। "
                    + "এই কাজের AI Command Engine "
                    + "সংযোগ এখনো সম্পূর্ণ হয়নি।"
                )
                .setPositiveButton("OK",null)
                .show();
        }

        hideKeyboard();
    }

    void openAgent(String agent) {
        selectedAgent = agent;

        if(agent.equals("RESEARCH")) researchScreen();
        else if(agent.equals("FLOW")) flowScreen();
        else if(agent.equals("EDITOR")) editorScreen();
        else if(agent.equals("PUBLISH")) publishScreen();
    }

    // ---------- RESEARCH ----------

    void researchScreen() {
        LinearLayout layout = page("RESEARCH AI");

        layout.addView(text(
            "কোন ধরনের জনপ্রিয় ভিডিও খুঁজতে চাও?",
            15,white,true
        ));

        EditText topic = edit("যেমন: Christian Story, Comedy, Football");
        layout.addView(topic);

        Button search = button("START RESEARCH");
        layout.addView(search);

        search.setOnClickListener(v -> {
            String value = topic.getText().toString().trim();

            if(value.isEmpty()) {
                toast("ভিডিওর বিষয় লিখুন।");
                return;
            }

            new AlertDialog.Builder(this)
                .setTitle("Research Request")
                .setMessage(
                    "বিষয়: " + value
                    + "\n\nলাইভ YouTube ও Facebook "
                    + "Research API এখনো যুক্ত হয়নি।"
                )
                .setPositiveButton("OK",null)
                .show();
        });

        backButton(layout);
    }

    // ---------- VIDEO GENERATOR ----------

    String getSelectedGenerator() {
        return getSharedPreferences(
            "AkashAISettings",MODE_PRIVATE
        ).getString("generator_package","");
    }

    String getSelectedGeneratorName() {
        return getSharedPreferences(
            "AkashAISettings",MODE_PRIVATE
        ).getString("generator_name","No Generator Selected");
    }

    void generatorScreen() {
        LinearLayout layout = page("MY VIDEO GENERATOR");

        String pkg = getSelectedGenerator();

        if(!pkg.isEmpty()) {
            try {
                ImageView icon = new ImageView(this);
                icon.setImageDrawable(
                    getPackageManager().getApplicationIcon(pkg)
                );

                LinearLayout.LayoutParams ip =
                    new LinearLayout.LayoutParams(100,100);
                ip.gravity = Gravity.CENTER;
                layout.addView(icon,ip);

            } catch(Exception ignored) {}
        }

        TextView name = text(
            getSelectedGeneratorName(),20,white,true
        );
        name.setGravity(Gravity.CENTER);
        layout.addView(name);
        layout.addView(space(10));

        layout.addView(text(
            "তোমার ফোনে থাকা ভিডিও জেনারেটর অ্যাপ নির্বাচন করো।",
            14,muted,false
        ));

        Button choose = button(
            pkg.isEmpty() ? "SELECT GENERATOR APP" : "CHANGE GENERATOR APP"
        );
        layout.addView(choose);
        choose.setOnClickListener(v -> selectGenerator());

        Button open = button("OPEN SELECTED GENERATOR");
        open.setEnabled(!pkg.isEmpty());
        layout.addView(open);
        open.setOnClickListener(v -> openSelectedGenerator());

        layout.addView(space(10));

        layout.addView(text(
            "নোট: এখানে অ্যাপ নির্বাচন ও খোলা যাবে। "
            + "সরাসরি AI ভিডিও তৈরি করতে সংশ্লিষ্ট "
            + "সার্ভিসের API বা অনুমোদিত Integration লাগবে।",
            13,muted,false
        ));

        backButton(layout);
    }

    void selectGenerator() {
        try {
            Intent intent = new Intent(
                Intent.ACTION_MAIN,null
            );
            intent.addCategory(Intent.CATEGORY_LAUNCHER);

            List<ResolveInfo> apps =
                getPackageManager().queryIntentActivities(intent,0);

            Map<String,ResolveInfo> unique =
                new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

            for(ResolveInfo info : apps) {
                String pkg = info.activityInfo.packageName;

                if(!pkg.equals(getPackageName())) {
                    unique.put(pkg,info);
                }
            }

            ArrayList<ResolveInfo> choices =
                new ArrayList<>(unique.values());

            if(choices.isEmpty()) {
                toast("কোনো Generator App পাওয়া যায়নি।");
                return;
            }

            String[] names = new String[choices.size()];

            for(int i=0;i<choices.size();i++) {
                names[i] = choices.get(i)
                    .loadLabel(getPackageManager()).toString();
            }

            new AlertDialog.Builder(this)
                .setTitle("SELECT VIDEO GENERATOR")
                .setItems(names,(dialog,which) -> {
                    ResolveInfo selected = choices.get(which);
                    String packageName =
                        selected.activityInfo.packageName;

                    getSharedPreferences(
                        "AkashAISettings",MODE_PRIVATE
                    ).edit()
                        .putString("generator_package",packageName)
                        .putString("generator_name",names[which])
                        .apply();

                    toast(names[which] + " selected!");
                    generatorScreen();
                })
                .setNegativeButton("CANCEL",null)
                .show();

        } catch(Exception e) {
            toast("Generator তালিকা খুলতে সমস্যা হয়েছে।");
        }
    }

    void openSelectedGenerator() {
        String pkg = getSelectedGenerator();

        if(pkg.isEmpty()) {
            selectGenerator();
            return;
        }

        try {
            Intent launch =
                getPackageManager().getLaunchIntentForPackage(pkg);

            if(launch != null) startActivity(launch);
            else toast("Generator App খোলা যাচ্ছে না।");

        } catch(Exception e) {
            toast("Generator App খোলা যায়নি।");
        }
    }

    // ---------- FLOW CREATOR ----------

    void flowScreen() {
        LinearLayout layout = page("FLOW AI CREATOR");

        Button generator = button(
            "VIDEO GENERATOR: " + getSelectedGeneratorName()
        );
        layout.addView(generator);
        generator.setOnClickListener(v -> generatorScreen());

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
                }).show();
        });

        Button duration = button(
            "DURATION: " + selectedDuration
        );
        layout.addView(duration);

        duration.setOnClickListener(v -> {
            String[] times = {
                "10 seconds","30 seconds","1 minute",
                "3 minutes","5 minutes","10 minutes"
            };

            new AlertDialog.Builder(this)
                .setTitle("Select Duration")
                .setItems(times,(d,n) -> {
                    selectedDuration = times[n];
                    duration.setText("DURATION: " + selectedDuration);
                }).show();
        });

        EditText prompt = edit("তোমার ভিডিও Prompt এখানে লিখো");
        prompt.setMinLines(4);
        layout.addView(prompt);

        Button create = button("SEND VIDEO REQUEST");
        layout.addView(create);

        create.setOnClickListener(v -> {
            currentPrompt = prompt.getText().toString().trim();

            if(currentPrompt.isEmpty()) {
                toast("আগে Prompt দিন।");
                return;
            }

            String pkg = getSelectedGenerator();

            if(pkg.isEmpty()) {
                toast("আগে Video Generator নির্বাচন করুন।");
                generatorScreen();
                return;
            }

            new AlertDialog.Builder(this)
                .setTitle("Video Request")
                .setMessage(
                    "Generator: " + getSelectedGeneratorName()
                    + "\nSize: " + selectedSize
                    + "\nDuration: " + selectedDuration
                    + "\n\nPrompt গ্রহণ করা হয়েছে। "
                    + "সরাসরি ভিডিও তৈরির API এখনো যুক্ত হয়নি।"
                )
                .setPositiveButton("OPEN GENERATOR",(d,w) ->
                    openSelectedGenerator())
                .setNegativeButton("CANCEL",null)
                .show();
        });

        backButton(layout);
    }

    // ---------- EDITOR ----------

    String getSelectedEditor() {
        return getSharedPreferences(
            "AkashAISettings",MODE_PRIVATE
        ).getString("editor_package","");
    }

    String getSelectedEditorName() {
        return getSharedPreferences(
            "AkashAISettings",MODE_PRIVATE
        ).getString("editor_name","No Editor Selected");
    }

    void editorScreen() {
        LinearLayout layout = page("MY SELECTED EDITOR");

        String pkg = getSelectedEditor();

        if(!pkg.isEmpty()) {
            try {
                ImageView icon = new ImageView(this);
                icon.setImageDrawable(
                    getPackageManager().getApplicationIcon(pkg)
                );

                LinearLayout.LayoutParams ip =
                    new LinearLayout.LayoutParams(100,100);
                ip.gravity = Gravity.CENTER;
                layout.addView(icon,ip);
            } catch(Exception ignored) {}
        }

        TextView name = text(
            getSelectedEditorName(),20,white,true
        );
        name.setGravity(Gravity.CENTER);
        layout.addView(name);

        Button choose = button(
            pkg.isEmpty() ? "SELECT EDITOR APP" : "CHANGE EDITOR APP"
        );
        layout.addView(choose);
        choose.setOnClickListener(v -> selectEditor());

        Button open = button("OPEN SELECTED EDITOR");
        open.setEnabled(!pkg.isEmpty());
        layout.addView(open);
        open.setOnClickListener(v -> openSelectedEditor());

        backButton(layout);
    }

    void selectEditor() {
        try {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("video/*");

            List<ResolveInfo> apps =
                getPackageManager().queryIntentActivities(intent,0);

            Map<String,ResolveInfo> unique =
                new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

            for(ResolveInfo info : apps) {
                String pkg = info.activityInfo.packageName;
                if(!pkg.equals(getPackageName())) unique.put(pkg,info);
            }

            ArrayList<ResolveInfo> choices =
                new ArrayList<>(unique.values());

            if(choices.isEmpty()) {
                toast("ভিডিও গ্রহণ করতে পারে এমন অ্যাপ পাওয়া যায়নি।");
                return;
            }

            String[] names = new String[choices.size()];

            for(int i=0;i<choices.size();i++) {
                names[i] = choices.get(i)
                    .loadLabel(getPackageManager()).toString();
            }

            new AlertDialog.Builder(this)
                .setTitle("SELECT YOUR EDITOR")
                .setItems(names,(dialog,which) -> {
                    String pkg =
                        choices.get(which).activityInfo.packageName;

                    getSharedPreferences(
                        "AkashAISettings",MODE_PRIVATE
                    ).edit()
                        .putString("editor_package",pkg)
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

            if(launch != null) startActivity(launch);
            else toast("Editor App খোলা যাচ্ছে না।");

        } catch(Exception e) {
            toast("Editor App খোলা যায়নি।");
        }
    }

    // ---------- PUBLISH ----------

    void publishScreen() {
        LinearLayout layout = page("AUTO PUBLISH");

        layout.addView(text(
            "AI Title, Description ও Hashtag তৈরি "
            + "এবং YouTube ও Facebook-এ প্রকাশনার "
            + "ব্যবস্থা এখানে যুক্ত হবে।",
            15,muted,false
        ));

        layout.addView(space(12));

        layout.addView(text(
            "প্রয়োজনীয় সংযোগ:\n"
            + "• AI API\n"
            + "• YouTube Data API + OAuth\n"
            + "• Meta Graph API + Page Permission",
            14,white,false
        ));

        layout.addView(space(10));

        layout.addView(text(
            "এই সংস্করণে স্বয়ংক্রিয় আপলোড চালু নয়। "
            + "API ও অ্যাকাউন্ট অনুমতি যুক্ত হওয়ার "
            + "পর আপলোড ব্যবস্থা তৈরি করা যাবে।",
            13,muted,false
        ));

        backButton(layout);
    }

    // ---------- CHARACTER / STORAGE ----------

    void characterSettings() {
        EditText rules = edit(
            "Keep the same face, clothes, hairstyle, age and identity in every scene."
        );
        rules.setMinLines(5);

        new AlertDialog.Builder(this)
            .setTitle("Character Consistency")
            .setView(rules)
            .setPositiveButton("SAVE",(d,w) ->
                getSharedPreferences(
                    "AkashAISettings",MODE_PRIVATE
                ).edit()
                    .putString("character_rules",
                        rules.getText().toString())
                    .apply())
            .setNegativeButton("CANCEL",null)
            .show();
    }

    void checkStorage() {
        android.os.StatFs fs = new android.os.StatFs(
            android.os.Environment.getDataDirectory().getPath()
        );

        long free = fs.getAvailableBytes() / (1024*1024);

        new AlertDialog.Builder(this)
            .setTitle("Storage Monitor")
            .setMessage(
                "Available device storage: " + free + " MB"
            )
            .setPositiveButton("OK",null)
            .show();
    }

    // ---------- VOICE ----------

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
                RecognizerIntent.EXTRA_LANGUAGE,"bn-BD"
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
        int requestCode,int resultCode,Intent data
    ) {
        super.onActivityResult(requestCode,resultCode,data);

        if(requestCode == VOICE_REQUEST
            && resultCode == RESULT_OK
            && data != null) {

            ArrayList<String> results =
                data.getStringArrayListExtra(
                    RecognizerIntent.EXTRA_RESULTS
                );

            if(results != null && !results.isEmpty()) {
                showHome();
                commandInput.setText(results.get(0));
                runCommand();
            }
        }
    }

    // ---------- UI HELPERS ----------

    LinearLayout page(String title) {
        ScrollView scroll = new ScrollView(this);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(1);
        layout.setPadding(20,25,20,30);
        layout.setBackgroundColor(bg);

        scroll.addView(layout);
        setContentView(scroll);

        layout.addView(text(title,25,cyan,true));
        layout.addView(space(20));

        return layout;
    }

    void backButton(LinearLayout layout) {
        Button back = button("← BACK TO HOME");
        layout.addView(space(20));
        layout.addView(back);
        back.setOnClickListener(v -> showHome());
    }

    LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(1);
        c.setPadding(17,17,17,17);
        c.setBackground(round(panel,18));
        c.setElevation(4);
        return c;
    }

    TextView section(String value) {
        TextView t = text(value,16,cyan,true);
        t.setPadding(0,0,0,12);
        return t;
    }

    TextView text(
        String value,int size,int color,boolean bold
    ) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);

        if(bold) t.setTypeface(null,Typeface.BOLD);

        return t;
    }

    EditText edit(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setHintTextColor(muted);
        e.setTextColor(white);
        e.setTextSize(14);
        e.setPadding(14,12,14,12);
        e.setBackground(round(bg,12));
        return e;
    }

    Button button(String value) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextColor(white);
        b.setTextSize(13);
        b.setAllCaps(false);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(blue)
        );
        return b;
    }

    GradientDrawable round(int color,int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    View space(int height) {
        View v = new View(this);
        v.setLayoutParams(
            new LinearLayout.LayoutParams(1,height)
        );
        return v;
    }

    void rowText(
        LinearLayout parent,String left,String right,int color
    ) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(0);

        TextView a = text(left,12,muted,true);
        TextView b = text(right,12,color,true);

        row.addView(a,new LinearLayout.LayoutParams(0,-2,1));
        row.addView(b);

        parent.addView(row);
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

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
