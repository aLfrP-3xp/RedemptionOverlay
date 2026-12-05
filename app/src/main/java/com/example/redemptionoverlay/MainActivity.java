package com.example.redemptionoverlay;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONArray;

public class MainActivity extends Activity {
    private LinearLayout codeList;
    private EditText codeInput;
    private static final int REQUEST_OVERLAY = 501;
    private int dp(float n) { return (int)(n * getResources().getDisplayMetrics().density + 0.5f); }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(16, 29, 32));
        getWindow().setNavigationBarColor(Color.rgb(16, 29, 32));
        buildScreen();
        renderCodes();
    }
    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color); return t;
    }
    private Button button(String label) {
        Button b = new Button(this); b.setText(label); b.setAllCaps(false); return b;
    }
    private void buildScreen() {
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(24), dp(20), dp(20)); root.setBackgroundColor(Color.rgb(16,29,32));
        TextView title = text("Redemption Overlay", 24, Color.WHITE); title.setTypeface(null, Typeface.BOLD); root.addView(title);
        TextView sub = text("Manage your codes and show them over your game.", 14, 0xFFB7C4C5);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2); sp.topMargin = dp(8); sp.bottomMargin = dp(18); root.addView(sub, sp);
        Button overlay = button("Show floating Redemption Guide"); overlay.setTextColor(Color.WHITE); overlay.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF087F70));
        root.addView(overlay, new LinearLayout.LayoutParams(-1, dp(52))); overlay.setOnClickListener(v -> showOverlay());
        TextView heading = text("YOUR REDEMPTION CODES", 13, 0xFF53D6BC); heading.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1,-2); hp.topMargin=dp(24); hp.bottomMargin=dp(10); root.addView(heading,hp);
        LinearLayout add = new LinearLayout(this); add.setOrientation(LinearLayout.HORIZONTAL); add.setGravity(Gravity.CENTER_VERTICAL);
        codeInput = new EditText(this); codeInput.setSingleLine(true); codeInput.setHint("Enter a redemption code"); codeInput.setTextColor(Color.WHITE); codeInput.setHintTextColor(0xFF90A0A2); codeInput.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF35BFA6));
        add.addView(codeInput, new LinearLayout.LayoutParams(0, dp(52), 1));
        Button addBtn = button("Add"); addBtn.setTextColor(0xFF53D6BC); add.addView(addBtn); addBtn.setOnClickListener(v -> addCode()); root.addView(add);
        ScrollView scroll = new ScrollView(this); codeList = new LinearLayout(this); codeList.setOrientation(LinearLayout.VERTICAL); scroll.addView(codeList);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, 0, 1); lp.topMargin=dp(12); root.addView(scroll, lp);
        TextView note = text("Codes are stored on this device. Allow Display over other apps when Android asks.", 12, 0xFF9EADAF);
        LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(-1,-2); np.topMargin=dp(12); root.addView(note,np); setContentView(root);
    }
    private JSONArray getCodes() {
        try { return new JSONArray(getSharedPreferences("codes", MODE_PRIVATE).getString("items", "[]")); }
        catch (Exception e) { return new JSONArray(); }
    }
    private void saveCodes(JSONArray a) { getSharedPreferences("codes", MODE_PRIVATE).edit().putString("items", a.toString()).apply(); }
    private void addCode() {
        String code = codeInput.getText().toString().trim();
        if (code.isEmpty()) { Toast.makeText(this, "Enter a code first", Toast.LENGTH_SHORT).show(); return; }
        JSONArray a = getCodes();
        for (int i=0;i<a.length();i++) if (code.equalsIgnoreCase(a.optString(i))) { Toast.makeText(this,"That code is already listed",Toast.LENGTH_SHORT).show(); return; }
        a.put(code); saveCodes(a); codeInput.setText(""); renderCodes(); refreshOverlay();
    }
    private void removeCode(int index) {
        JSONArray old = getCodes(), next = new JSONArray();
        for (int i=0;i<old.length();i++) if (i != index) next.put(old.optString(i));
        saveCodes(next); renderCodes(); refreshOverlay();
    }
    private void renderCodes() {
        codeList.removeAllViews(); JSONArray a = getCodes();
        if (a.length()==0) { TextView empty=text("No codes yet. Add one above.",14,0xFFB7C4C5); empty.setPadding(0,dp(18),0,dp(18)); codeList.addView(empty); }
        for (int i=0;i<a.length();i++) {
            final int index=i; LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL); row.setPadding(dp(12),dp(8),dp(6),dp(8)); row.setBackgroundColor(0xFF203034);
            LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2); rp.bottomMargin=dp(8); codeList.addView(row,rp);
            TextView code=text(a.optString(i),16,Color.WHITE); code.setTypeface(null,Typeface.BOLD); row.addView(code,new LinearLayout.LayoutParams(0,dp(42),1));
            Button del=button("Remove"); del.setTextColor(0xFFFF9A9A); row.addView(del); del.setOnClickListener(v->removeCode(index));
        }
    }
    private void showOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            Intent i=new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:"+getPackageName())); startActivityForResult(i,REQUEST_OVERLAY); return;
        }
        startService(new Intent(this,OverlayService.class)); Toast.makeText(this,"Floating guide is on",Toast.LENGTH_SHORT).show();
    }
    private void refreshOverlay() { sendBroadcast(new Intent(OverlayService.ACTION_REFRESH)); }
    @Override protected void onActivityResult(int request, int result, Intent data) { super.onActivityResult(request,result,data); if(request==REQUEST_OVERLAY && Settings.canDrawOverlays(this)) showOverlay(); }
}