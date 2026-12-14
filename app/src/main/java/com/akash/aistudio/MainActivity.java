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
        screen.setPadding(28,35,28,35);

        GradientDrawable background = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[] {
                Color.rgb(5,12,28),
                Color.rgb(12,25,48),
                Color.rgb(5,12,28)
            }
        );
        screen.setBackground(background);

        TextView crown = text("♛",64,cyan,true);
        crown.setGravity(Gravity.CENTER);
        crown.setBackground(neonBackground(
            Color.rgb(13,30,55),blue,35
        ));

        LinearLayout.LayoutParams logoParams =
            new LinearLayout.LayoutParams(125,125);
        logoParams.gravity = Gravity.CENTER;
        screen.addView(crown,logoParams);

        screen.addView(space(20));

        TextView title = text(
            "AKASH",36,white,true
        );
        title.setGravity(Gravity.CENTER);
        screen.addView(title);

        TextView studio = text(
            "AI STUDIO",25,cyan,true
        );
        studio.setGravity(Gravity.CENTER);
        screen.addView(studio);

        screen.addView(space(12));

        TextView tagline = text(
            "CREATE  •  EDIT  •  SHARE",
            12,muted,true
        );
        tagline.setGravity(Gravity.CENTER);
        screen.addView(tagline);

        screen.addView(space(42));

        TextView loading = text(
            "INITIALIZING YOUR AI WORKSPACE",
            12,white,true
        );
        loading.setGravity(Gravity.CENTER);
        screen.addView(loading);

        screen.addView(space(14));

        ProgressBar progress = new ProgressBar(
            this,null,
            android.R.attr.progressBarStyleHorizontal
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
            new LinearLayout.LayoutParams(-1,10));

        screen.addView(space(12));

        TextView percent = text("0%",16,cyan,true);
        percent.setGravity(Gravity.CENTER);
        screen.addView(percent);

        screen.addView(space(35));

        TextView footer = text(
            "POWERING YOUR CREATIVITY",
            10,muted,true
        );
        footer.setGravity(Gravity.CENTER);
        screen.addView(footer);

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
                    handler.postDelayed(this,35);
                } else {
                    loading.setText("WELCOME TO AKASH AI STUDIO");
                    handler.postDelayed(
                        () -> showHome(),500
                    );
                }
            }
        };

        handler.postDelayed(task,100);
    }


    // ---------- HOME DASHBOARD ----------


    void showHome() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(bg);

        root = new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(16,18,16,25);
        root.setBackgroundColor(bg);

        scroll.addView(root);
        setContentView(scroll);

        header();
        agents();

        root.addView(space(12));
        root.addView(section("AI COMMAND CENTER"));
        commandPanel();

        workflow();
        settings();
        dashboardNavigation();
    }



    void header() {
        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView logo = text("♛",34,cyan,true);
        logo.setGravity(Gravity.CENTER);
        logo.setBackground(neonBackground(
            Color.rgb(18,38,65),cyan,18
        ));
        top.addView(logo,new LinearLayout.LayoutParams(55,55));

        top.addView(space(10));

        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(1);

        brand.addView(text(
            "AKASH AI STUDIO",21,white,true
        ));
        brand.addView(text(
            "Create • Edit • Share",12,cyan,true
        ));

        top.addView(brand,
            new LinearLayout.LayoutParams(0,-2,1));

        Button setting = button("⚙");
        setting.setTextSize(21);
        setting.setMinWidth(48);
        setting.setOnClickListener(v ->
            toast("Studio Settings নিচে রয়েছে।")
        );
        top.addView(setting);

        root.addView(top);
        root.addView(space(17));

        LinearLayout welcome = dashboardCard(
            Color.rgb(17,35,62),blue
        );
        welcome.setOrientation(0);
        welcome.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout words = new LinearLayout(this);
        words.setOrientation(1);

        words.addView(text(
            "Welcome Back!",23,white,true
        ));
        words.addView(space(5));
        words.addView(text(
            "Your creativity starts here.",
            12,muted,false
        ));
        words.addView(space(12));

        TextView ready = text(
            "● SYSTEM READY",11,cyan,true
        );
        words.addView(ready);

        welcome.addView(words,
            new LinearLayout.LayoutParams(0,-2,1));

        TextView robot = text("🤖",57,white,true);
        robot.setGravity(Gravity.CENTER);
        welcome.addView(robot);

        root.addView(welcome);
        root.addView(space(20));
    }



    void agents() {
        root.addView(section("YOUR AI AGENTS"));
        root.addView(text(
            "Choose your creative workspace",
            12,muted,false
        ));
        root.addView(space(12));

        LinearLayout row1 = dashboardRow();
        row1.addView(agentTile(
            "01","RESEARCH AI",
            "Trending video research",
            Color.rgb(255,75,85),
            "⌕",() -> openAgent("RESEARCH")
        ),new LinearLayout.LayoutParams(0,-2,1));

        row1.addView(space(10));
        row1.addView(appTile(
            "02","FLOW AI CREATOR",
            "Video creation workspace",
            Color.rgb(165,105,255),
            true
        ),new LinearLayout.LayoutParams(0,-2,1));

        root.addView(row1);
        root.addView(space(10));

        LinearLayout row2 = dashboardRow();
        row2.addView(appTile(
            "03","EDITOR AI",
            "Video editing workspace",
            Color.rgb(55,205,135),
            false
        ),new LinearLayout.LayoutParams(0,-2,1));

        row2.addView(space(10));
        row2.addView(agentTile(
            "04","SEO AI",
            "Titles, descriptions & tags",
            Color.rgb(255,165,65),
            "✦",() -> toast(
                "SEO AI এখনো যুক্ত করা হয়নি।"
            )
        ),new LinearLayout.LayoutParams(0,-2,1));

        root.addView(row2);
        root.addView(space(12));

        LinearLayout publish = dashboardCard(
            Color.rgb(17,42,76),blue
        );
        publish.setOrientation(0);
        publish.setGravity(Gravity.CENTER_VERTICAL);

        TextView play = text("▶",32,cyan,true);
        publish.addView(play);
        publish.addView(space(14));

        LinearLayout details = new LinearLayout(this);
        details.setOrientation(1);
        details.addView(text(
            "YOUTUBE PUBLISHING",16,white,true
        ));
        details.addView(text(
            "Manage your YouTube publishing workflow",
            11,muted,false
        ));
        publish.addView(details,
            new LinearLayout.LayoutParams(0,-2,1));

        Button open = button("OPEN");
        open.setOnClickListener(v -> openAgent("PUBLISH"));
        publish.addView(open);

        root.addView(publish);
        root.addView(space(18));

        root.addView(section("QUICK STATS"));

        LinearLayout stats = dashboardRow();
        stats.addView(statTile("0","Videos Created",cyan),
            new LinearLayout.LayoutParams(0,-2,1));
        stats.addView(space(9));
        stats.addView(statTile("0","Videos Published",blue),
            new LinearLayout.LayoutParams(0,-2,1));
        stats.addView(space(9));
        stats.addView(statTile("0","Saved Projects",
            Color.rgb(170,125,255)),
            new LinearLayout.LayoutParams(0,-2,1));
        root.addView(stats);

        root.addView(space(18));
        root.addView(section("RECENT ACTIVITY"));

        LinearLayout recent = dashboardCard(panel,cyan);
        recent.addView(text(
            "◷  No recent activity yet",
            14,white,true
        ));
        recent.addView(space(5));
        recent.addView(text(
            "Your completed projects will appear here.",
            12,muted,false
        ));
        root.addView(recent);
    }

    LinearLayout dashboardRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(0);
        row.setGravity(Gravity.TOP);
        return row;
    }

    LinearLayout dashboardCard(int color,int accent) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(1);
        c.setPadding(13,14,13,14);
        c.setBackground(neonBackground(color,accent,17));
        c.setElevation(5);
        return c;
    }

    GradientDrawable neonBackground(
        int color,int accent,int radius
    ) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        d.setStroke(2,accent);
        return d;
    }

    LinearLayout agentTile(
        String number,String title,String description,
        int accent,String symbol,Runnable action
    ) {
        LinearLayout c = dashboardCard(panel,accent);
        c.setMinimumHeight(145);

        TextView icon = text(symbol,27,accent,true);
        icon.setGravity(Gravity.CENTER);
        c.addView(icon);

        c.addView(space(5));
        c.addView(text(number,10,accent,true));
        c.addView(text(title,13,white,true));
        c.addView(space(5));
        c.addView(text(description,10,muted,false));
        c.addView(space(10));

        Button open = button("OPEN");
        open.setTextSize(11);
        open.setOnClickListener(v -> action.run());
        c.addView(open);

        return c;
    }

    LinearLayout appTile(
        String number,String title,String description,
        int accent,boolean generator
    ) {
        LinearLayout c = dashboardCard(panel,accent);
        c.setMinimumHeight(145);

        TextView icon = text(
            generator ? "▶" : "✎",27,accent,true
        );
        icon.setGravity(Gravity.CENTER);
        c.addView(icon);

        c.addView(space(5));
        c.addView(text(number,10,accent,true));
        c.addView(text(title,13,white,true));
        c.addView(space(4));
        c.addView(text(description,10,muted,false));
        c.addView(space(8));

        String pkg = generator
            ? getSelectedGenerator()
            : getSelectedEditor();

        String appName = generator
            ? getSelectedGeneratorName()
            : getSelectedEditorName();

        if(pkg.isEmpty()) {
            c.addView(text(
                generator
                    ? "Select Video Creator App"
                    : "Select Video Editor App",
                10,accent,true
            ));
        } else {
            LinearLayout selected = new LinearLayout(this);
            selected.setGravity(Gravity.CENTER_VERTICAL);

            try {
                ImageView appIcon = new ImageView(this);
                appIcon.setImageDrawable(
                    getPackageManager().getApplicationIcon(pkg)
                );
                selected.addView(appIcon,
                    new LinearLayout.LayoutParams(30,30));
            } catch(Exception ignored) {}

            TextView name = text(appName,10,white,true);
            name.setMaxLines(2);
            selected.addView(name);
            c.addView(selected);
        }

        Button change = button(
            pkg.isEmpty() ? "SELECT APP" : "CHANGE APP"
        );
        change.setTextSize(10);
        change.setOnClickListener(v -> {
            if(generator) generatorScreen();
            else editorScreen();
        });
        c.addView(change);

        return c;
    }

    LinearLayout statTile(
        String number,String label,int accent
    ) {
        LinearLayout c = dashboardCard(panel,accent);
        c.setGravity(Gravity.CENTER);
        c.addView(text(number,23,white,true));

        TextView caption = text(label,10,muted,true);
        caption.setGravity(Gravity.CENTER);
        c.addView(caption);
        return c;
    }

    void dashboardNavigation() {
        root.addView(space(20));

        LinearLayout nav = dashboardCard(
            Color.rgb(10,22,42),cyan
        );
        nav.setOrientation(0);
        nav.setGravity(Gravity.CENTER);

        String[] labels = {
            "⌂\nHome","⌕\nResearch",
            "▶\nCreator","✎\nEditor","⚙\nSettings"
        };

        String[] agents = {
            "HOME","RESEARCH","FLOW","EDITOR","SETTINGS"
        };

        for(int i=0;i<labels.length;i++) {
            final String target = agents[i];
            Button item = button(labels[i]);
            item.setTextSize(10);
            item.setPadding(2,8,2,8);
            item.setBackgroundColor(Color.TRANSPARENT);
            item.setOnClickListener(v -> {
                if(target.equals("HOME")) showHome();
                else if(target.equals("SETTINGS"))
                    toast("Studio Settings নিচে রয়েছে।");
                else openAgent(target);
            });

            nav.addView(item,
                new LinearLayout.LayoutParams(0,-2,1));
        }

        root.addView(nav);
        root.addView(space(10));

        TextView footer = text(
            "♛  AKASH AI STUDIO\nPowering Your Creativity",
            11,cyan,true
        );
        footer.setGravity(Gravity.CENTER);
        root.addView(footer);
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
        send.setOnClickListener(v -> runCommand(false));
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

    void runCommand(boolean fromVoice) {
        if(commandInput == null) return;

        String command =
            commandInput.getText().toString().trim();

        if(command.isEmpty()) {
            toast("আগে একটি কমান্ড দিন।");
            return;
        }

        currentPrompt = command;

        if(fromVoice) {
            status.setText("● Voice command received");
            openAgent("RESEARCH");
        } else {
            status.setText("● Text command received");
            openAgent("FLOW");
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
        topic.setText(currentPrompt);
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
        prompt.setText(currentPrompt);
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
                runCommand(true);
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
