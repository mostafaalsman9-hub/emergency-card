package com.mano.sos;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#150808"), CARD = Color.parseColor("#2B1212"), ACC = Color.parseColor("#F87171"),
            TXT = Color.parseColor("#FFF1F1"), SUB = Color.parseColor("#BF9A9A"), GRN = Color.parseColor("#4ADE80"), DEEP = Color.parseColor("#5A1414");
    static final String[] KEYS = {"name", "blood", "allergy", "cond", "meds", "c1n", "c1p", "c2n", "c2p", "notes"};
    static final String[] LBL = {"الاسم", "فصيلة الدم", "الحساسية (أدوية/أكل)", "الأمراض المزمنة", "الأدوية المستمرة", "جهة الطوارئ ١ (الاسم والصلة)", "رقم جهة الطوارئ ١", "جهة الطوارئ ٢ (الاسم والصلة)", "رقم جهة الطوارئ ٢", "ملاحظات مهمة"};
    SharedPreferences sp; LinearLayout body;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    String g(String k) { return sp.getString(k, ""); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("🆘 بطاقة الطوارئ", 28, ACC, true));
        c.addView(tv("بياناتك الطبية وأرقام الطوارئ في شاشة واحدة", 14, SUB, false));
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); c.addView(body, lp(14));
        setContentView(sv); render();
    }

    void row(String label, String val, boolean big) { if (val.isEmpty()) return; LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(14), dp(11), dp(14), dp(11)); c.setBackground(bg(CARD, 12)); c.addView(tv(label, 12, SUB, false)); c.addView(tv(val, big ? 22 : 16, TXT, true), lp(2)); body.addView(c, lp(7)); }

    void call(final String name, final String phone) {
        if (phone.isEmpty()) return;
        LinearLayout c = new LinearLayout(this); c.setGravity(Gravity.CENTER_VERTICAL); c.setPadding(dp(14), dp(13), dp(14), dp(13)); c.setBackground(bg(DEEP, 14));
        TextView l = tv("📞 " + (name.isEmpty() ? "جهة طوارئ" : name) + "\n" + phone, 16, TXT, true); l.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1)); c.addView(l);
        TextView b = tv("اتصل", 15, Color.BLACK, true); b.setPadding(dp(18), dp(10), dp(18), dp(10)); b.setBackground(bg(GRN, 12)); c.addView(b);
        c.setOnClickListener(v -> { try { startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone.replaceAll("[^0-9+]", "")))); } catch (Exception e) { Toast.makeText(this, "تعذر فتح الاتصال", Toast.LENGTH_SHORT).show(); } });
        body.addView(c, lp(7));
    }

    void render() {
        body.removeAllViews();
        boolean any = false; for (String k : KEYS) if (!g(k).isEmpty()) any = true;
        TextView ed = tv("✏️ " + (any ? "تعديل البيانات" : "أضف بياناتك"), 16, Color.BLACK, true); ed.setGravity(Gravity.CENTER); ed.setPadding(dp(14), dp(14), dp(14), dp(14)); ed.setBackground(bg(ACC, 16)); ed.setOnClickListener(v -> edit()); body.addView(ed);
        if (!any) { body.addView(tv("اكتب فصيلة دمك وحساسيتك وأمراضك وأرقام أقرب الناس. لو حصل طارئ، أي حد يفتح التطبيق ويشوف المعلومات ويتصل بأهلك.", 14, SUB, false), lp(14)); return; }
        body.addView(tv("", 6, TXT, false));
        row("الاسم", g("name"), true); row("فصيلة الدم", g("blood"), true); row("⚠️ الحساسية", g("allergy"), false); row("الأمراض المزمنة", g("cond"), false); row("الأدوية المستمرة", g("meds"), false); row("ملاحظات", g("notes"), false);
        call(g("c1n"), g("c1p")); call(g("c2n"), g("c2p"));
        body.addView(tv("البيانات على جهازك فقط ولا تُرسل لأي مكان. لا يظهر التطبيق على شاشة القفل، فلازم الجهاز يكون مفتوح. اكتب بدقة وحدّثها، وده ليس بديلاً عن بطاقة طبية رسمية أو إسعاف.", 12, SUB, false), lp(14));
    }

    void edit() {
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL); f.setPadding(dp(20), dp(10), dp(20), 0); f.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        final EditText[] es = new EditText[KEYS.length];
        for (int i = 0; i < KEYS.length; i++) { es[i] = new EditText(this); es[i].setHint(LBL[i]); es[i].setText(g(KEYS[i])); if (KEYS[i].endsWith("p")) es[i].setInputType(InputType.TYPE_CLASS_PHONE); else es[i].setSingleLine(false); f.addView(es[i]); }
        ScrollView sv = new ScrollView(this); sv.addView(f);
        new AlertDialog.Builder(this).setTitle("بياناتي").setView(sv).setPositiveButton("حفظ", (x, w) -> { SharedPreferences.Editor ed = sp.edit(); for (int i = 0; i < KEYS.length; i++) ed.putString(KEYS[i], es[i].getText().toString().trim()); ed.apply(); render(); }).setNegativeButton("إلغاء", null).show();
    }
}
