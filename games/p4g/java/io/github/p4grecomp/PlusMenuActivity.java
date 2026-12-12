package io.github.p4grecomp;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Offline reference hub opened above the paused game. No game memory or save data is modified. */
public final class PlusMenuActivity extends Activity {
    private static final String[] TABS = {"CLASSROOM", "SOCIAL LINKS", "WALKTHROUGH", "QUESTS", "PERSONAS"};
    private final List<Button> tabButtons = new ArrayList<>();
    private LinearLayout results;
    private EditText search;
    private TextView sourceLink;
    private String selectedTab = TABS[0];

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        Window window = getWindow();
        window.setBackgroundDrawableResource(android.R.color.transparent);
        window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN | WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        WindowManager.LayoutParams attributes = window.getAttributes();
        attributes.dimAmount = .78f;
        window.setAttributes(attributes);
        immersive();
        build();
    }

    private int dp(int value) { return P4gTheme.dp(this, value); }

    private void immersive() {
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }

    private void build() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0xC80A0907);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(20), dp(16), dp(20), dp(14));
        GradientDrawable background = new GradientDrawable();
        background.setColor(0xF2221D13);
        background.setCornerRadius(dp(12));
        background.setStroke(dp(2), P4gTheme.YELLOW);
        panel.setBackground(background);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setOrientation(LinearLayout.HORIZONTAL);
        TextView title = new TextView(this);
        title.setText("P4G PLUS MENU");
        title.setTextColor(P4gTheme.YELLOW);
        title.setTextSize(21);
        title.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));
        header.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        Button close = new Button(this);
        close.setText("CLOSE");
        P4gTheme.button(close, false);
        close.setOnClickListener(v -> finish());
        header.addView(close, new LinearLayout.LayoutParams(-2, dp(42)));
        panel.addView(header);

        TextView subtitle = new TextView(this);
        subtitle.setText("OFFLINE GAME REFERENCE  ·  NO SAVE OR GAME DATA CHANGES");
        subtitle.setTextColor(P4gTheme.MUTED);
        subtitle.setTextSize(10);
        subtitle.setLetterSpacing(.08f);
        subtitle.setPadding(0, dp(3), 0, dp(12));
        panel.addView(subtitle);

        HorizontalScrollView tabScroll = new HorizontalScrollView(this);
        tabScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout tabRow = new LinearLayout(this);
        tabRow.setOrientation(LinearLayout.HORIZONTAL);
        for (String tab : TABS) {
            Button button = new Button(this);
            button.setText(tab);
            button.setTextSize(11);
            P4gTheme.button(button, tab.equals(selectedTab));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp(42));
            lp.rightMargin = dp(7);
            tabRow.addView(button, lp);
            tabButtons.add(button);
            button.setOnClickListener(v -> selectTab(tab));
        }
        tabScroll.addView(tabRow);
        panel.addView(tabScroll);

        search = new EditText(this);
        search.setSingleLine(true);
        search.setTextSize(14);
        search.setTextColor(P4gTheme.TEXT);
        search.setHintTextColor(P4gTheme.MUTED);
        search.setHint("Search date, question cue or answer");
        search.setPadding(dp(12), 0, dp(12), 0);
        GradientDrawable searchBg = new GradientDrawable();
        searchBg.setColor(0xFF17140F);
        searchBg.setCornerRadius(dp(7));
        searchBg.setStroke(dp(1), 0x66555555);
        search.setBackground(searchBg);
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(-1, dp(44));
        searchLp.topMargin = dp(10);
        searchLp.bottomMargin = dp(8);
        panel.addView(search, searchLp);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        results = new LinearLayout(this);
        results.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(results);
        panel.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        sourceLink = new TextView(this);
        sourceLink.setTextColor(P4gTheme.MUTED);
        sourceLink.setTextSize(10);
        sourceLink.setGravity(Gravity.END);
        sourceLink.setPadding(0, dp(8), 0, 0);
        panel.addView(sourceLink);
        updateSourceLink();


        FrameLayout.LayoutParams panelLp = new FrameLayout.LayoutParams(
                Math.min(getResources().getDisplayMetrics().widthPixels - dp(36), dp(920)),
                Math.min(getResources().getDisplayMetrics().heightPixels - dp(30), dp(680)),
                Gravity.CENTER);
        root.addView(panel, panelLp);
        setContentView(root);

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { render(); }
            @Override public void afterTextChanged(Editable e) {}
        });
        render();
    }

    private void selectTab(String tab) {
        selectedTab = tab;
        for (int i = 0; i < tabButtons.size(); i++) P4gTheme.button(tabButtons.get(i), TABS[i].equals(tab));
        search.setText("");
        boolean searchable = "CLASSROOM".equals(tab) || "WALKTHROUGH".equals(tab);
        search.setVisibility(searchable ? View.VISIBLE : View.GONE);
        search.setHint("WALKTHROUGH".equals(tab)
                ? "Search date, dungeon, event or deadline"
                : "Search date, question cue or answer");
        updateSourceLink();
        render();
    }

    private void render() {
        results.removeAllViews();
        if ("WALKTHROUGH".equals(selectedTab)) {
            renderWalkthrough();
            return;
        }
        if (!"CLASSROOM".equals(selectedTab)) {
            String description;
            if ("SOCIAL LINKS".equals(selectedTab))
                description = "SOCIAL LINK ANSWERS\nRank-by-rank dialogue choices and point guidance are planned for this section. The answer dataset has not been added yet.";
            else if ("WALKTHROUGH".equals(selectedTab))
                description = "WALKTHROUGH\nCalendar route, daily activities, books, jobs and optional tasks are planned for this section. The route dataset has not been added yet.";
            else if ("QUESTS".equals(selectedTab))
                description = "QUEST REFERENCE\nQuest requirements, locations, deadlines and rewards are planned for this section. The quest dataset has not been added yet.";
            else
                description = "PERSONA COMPENDIUM\nPersona stats, skills, arcana and fusion reference are planned for this section. The compendium dataset has not been added yet.";
            addMessage(description);
            return;
        }

        String query = search == null ? "" : search.getText().toString().trim().toLowerCase(Locale.ROOT);
        List<PlusMenuData.Entry> all = PlusMenuData.schoolAnswers();
        int shown = 0;
        for (PlusMenuData.Entry entry : all) {
            String haystack = (entry.date + " " + entry.kind + " " + entry.cue + " " + entry.answer + " " + entry.choice)
                    .toLowerCase(Locale.ROOT);
            if (!query.isEmpty() && !haystack.contains(query)) continue;
            addEntry(entry);
            shown++;
        }
        if (shown == 0) addMessage("No matching school answers.");
        TextView count = new TextView(this);
        count.setText(shown + " reference entries  ·  Classroom and exam answers");
        count.setTextColor(P4gTheme.MUTED);
        count.setTextSize(11);
        count.setPadding(0, dp(10), 0, dp(4));
        results.addView(count, 0);
    }

    private void renderWalkthrough() {
        String query = search == null ? "" : search.getText().toString().trim().toLowerCase(Locale.ROOT);
        List<PlusMenuWalkthroughData.Entry> all = PlusMenuWalkthroughData.route();
        int shown = 0;
        for (PlusMenuWalkthroughData.Entry entry : all) {
            String haystack = (entry.date + " " + entry.category + " " + entry.title + " "
                    + entry.detail + " " + entry.note).toLowerCase(Locale.ROOT);
            if (!query.isEmpty() && !haystack.contains(query)) continue;
            addWalkthroughEntry(entry);
            shown++;
        }
        if (shown == 0) addMessage("No matching walkthrough checkpoints.");
        TextView count = new TextView(this);
        count.setText(shown + " walkthrough checkpoints  ·  Story, dungeons, missables and endings");
        count.setTextColor(P4gTheme.MUTED);
        count.setTextSize(11);
        count.setPadding(0, dp(10), 0, dp(6));
        results.addView(count, 0);
    }

    private void addWalkthroughEntry(PlusMenuWalkthroughData.Entry entry) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(12), dp(9), dp(12), dp(9));
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(0xFF19160F);
        shape.setCornerRadius(dp(6));
        shape.setStroke(dp(1), "ENDING".equals(entry.category) || "MISSABLE".equals(entry.category)
                ? 0x887A4E30 : 0x443F3A2B);
        card.setBackground(shape);

        TextView meta = new TextView(this);
        meta.setText(entry.date + "    ·    " + entry.category);
        meta.setTextColor("ENDING".equals(entry.category) ? 0xFFFFB36B : P4gTheme.YELLOW);
        meta.setTextSize(10);
        meta.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(meta);

        TextView title = new TextView(this);
        title.setText(entry.title);
        title.setTextColor(P4gTheme.TEXT);
        title.setTextSize(15);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        title.setPadding(0, dp(3), 0, dp(3));
        card.addView(title);

        TextView detail = new TextView(this);
        detail.setText(entry.detail);
        detail.setTextColor(P4gTheme.TEXT);
        detail.setTextSize(12);
        detail.setLineSpacing(dp(3), 1f);
        card.addView(detail);

        if (entry.note != null && !entry.note.isEmpty()) {
            TextView note = new TextView(this);
            note.setText("NOTE  ·  " + entry.note);
            note.setTextColor(P4gTheme.MUTED);
            note.setTextSize(11);
            note.setLineSpacing(dp(2), 1f);
            note.setPadding(0, dp(6), 0, 0);
            card.addView(note);
        }

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(6);
        results.addView(card, lp);
    }

    private void updateSourceLink() {
        if (sourceLink == null) return;
        final String url;
        if ("CLASSROOM".equals(selectedTab)) {
            sourceLink.setVisibility(View.VISIBLE);
            sourceLink.setText("SCHOOL ANSWER SOURCE: RPG SITE  ·  OPEN GUIDE");
            url = "https://www.rpgsite.net/feature/9825-persona-4-golden-answers-school-class-quiz-classroom-test-and-exam-questions-and-solutions";
        } else if ("WALKTHROUGH".equals(selectedTab)) {
            sourceLink.setVisibility(View.VISIBLE);
            sourceLink.setText("WALKTHROUGH SOURCES: CALENDAR & DUNGEONS  ·  OPEN");
            url = "https://persona4revival.mgn.gg/persona-4-calendar";
        } else {
            sourceLink.setVisibility(View.GONE);
            return;
        }
        sourceLink.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))));
    }

    private void addEntry(PlusMenuData.Entry entry) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(12), dp(8), dp(12), dp(8));
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(0xFF19160F);
        shape.setCornerRadius(dp(6));
        shape.setStroke(dp(1), 0x443F3A2B);
        card.setBackground(shape);

        TextView meta = new TextView(this);
        meta.setText(entry.date + "    ·    " + ("EXAM".equals(entry.kind) ? "EXAM" : "CLASSROOM")
                + "    ·    " + entry.choice + " choice");
        meta.setTextColor(P4gTheme.YELLOW);
        meta.setTextSize(10);
        meta.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(meta);

        TextView cue = new TextView(this);
        cue.setText(entry.cue);
        cue.setTextColor(P4gTheme.MUTED);
        cue.setTextSize(12);
        cue.setPadding(0, dp(3), 0, dp(2));
        card.addView(cue);

        TextView answer = new TextView(this);
        answer.setText(entry.answer);
        answer.setTextColor(P4gTheme.TEXT);
        answer.setTextSize(16);
        answer.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        card.addView(answer);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(6);
        results.addView(card, lp);
    }

    private void addMessage(String message) {
        TextView view = new TextView(this);
        view.setText(message);
        view.setTextColor(P4gTheme.TEXT);
        view.setTextSize(15);
        view.setLineSpacing(dp(5), 1f);
        view.setPadding(dp(16), dp(20), dp(16), dp(20));
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(0xFF19160F);
        shape.setCornerRadius(dp(8));
        shape.setStroke(dp(1), 0x443F3A2B);
        view.setBackground(shape);
        results.addView(view, new LinearLayout.LayoutParams(-1, -2));
    }

    @Override public void onBackPressed() { finish(); }

    @Override public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) immersive();
    }
}
