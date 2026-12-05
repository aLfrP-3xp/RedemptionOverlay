package com.example.redemptionoverlay;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.provider.Settings;
import org.json.JSONArray;

public class OverlayService extends Service {
    public static final String ACTION_REFRESH="com.example.redemptionoverlay.REFRESH";
    private WindowManager wm; private View panel; private WindowManager.LayoutParams params; private BroadcastReceiver receiver;
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
    @Override public void onCreate(){super.onCreate(); wm=(WindowManager)getSystemService(WINDOW_SERVICE); receiver=new BroadcastReceiver(){@Override public void onReceive(Context c,Intent i){render();}}; IntentFilter f=new IntentFilter(ACTION_REFRESH); if(Build.VERSION.SDK_INT>=33) registerReceiver(receiver,f,Context.RECEIVER_NOT_EXPORTED); else registerReceiver(receiver,f); render();}
    private GradientDrawable bg(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private TextView label(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
    private void render(){
        if(!Settings.canDrawOverlays(this)){stopSelf();return;}
        if(panel!=null){try{wm.removeView(panel);}catch(Exception ignored){} panel=null;}
        LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);card.setPadding(dp(14),dp(12),dp(14),dp(12));card.setBackground(bg(0xFF101D20,24));
        LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);TextView title=label("Redemption Guide",17,Color.WHITE);title.setTypeface(null,Typeface.BOLD);header.addView(title,new LinearLayout.LayoutParams(0,-2,1));TextView close=label("×",28,0xFF9EADAF);close.setGravity(Gravity.CENTER);header.addView(close,new LinearLayout.LayoutParams(dp(36),dp(36)));card.addView(header);
        close.setOnClickListener(v->stopSelf());
        TextView hint=label("Tap COPY to copy a code",12,0xFFB7C4C5);LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,-2);hp.topMargin=dp(4);hp.bottomMargin=dp(10);card.addView(hint,hp);
        ScrollView scroll=new ScrollView(this);LinearLayout list=new LinearLayout(this);list.setOrientation(LinearLayout.VERTICAL);scroll.addView(list);card.addView(scroll,new LinearLayout.LayoutParams(-1,dp(260)));
        JSONArray codes;try{codes=new JSONArray(getSharedPreferences("codes",MODE_PRIVATE).getString("items","[]"));}catch(Exception e){codes=new JSONArray();}
        if(codes.length()==0){TextView empty=label("No codes added yet",14,0xFF9EADAF);empty.setPadding(dp(8),dp(16),dp(8),dp(16));list.addView(empty);}
        for(int i=0;i<codes.length();i++){
            String code=codes.optString(i);LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(10),dp(7),dp(8),dp(7));row.setBackground(bg(0xFF202D30,12));LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2);rp.bottomMargin=dp(7);list.addView(row,rp);
            TextView value=label(code,15,Color.WHITE);value.setTypeface(null,Typeface.BOLD);row.addView(value,new LinearLayout.LayoutParams(0,dp(42),1));Button copy=new Button(this);copy.setText("Copy");copy.setAllCaps(false);copy.setTextColor(0xFF35D6B5);copy.setBackgroundColor(Color.TRANSPARENT);row.addView(copy);copy.setOnClickListener(v->{ClipboardManager cm=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);cm.setPrimaryClip(ClipData.newPlainText("Redemption code",code));Toast.makeText(this,"Copied: "+code,Toast.LENGTH_SHORT).show();});
        }
        TextView footer=label("Manage codes in the app",11,0xFF829194);footer.setGravity(Gravity.CENTER);LinearLayout.LayoutParams fp=new LinearLayout.LayoutParams(-1,-2);fp.topMargin=dp(8);card.addView(footer,fp);
        int type=Build.VERSION.SDK_INT>=26?WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY:WindowManager.LayoutParams.TYPE_PHONE;
        params=new WindowManager.LayoutParams(dp(300),WindowManager.LayoutParams.WRAP_CONTENT,type,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);params.gravity=Gravity.TOP|Gravity.CENTER_HORIZONTAL;params.y=dp(110);
        panel=card;wm.addView(panel,params);
        header.setOnTouchListener(new View.OnTouchListener(){int startX,startY;float downX,downY;public boolean onTouch(View v,MotionEvent e){if(e.getAction()==MotionEvent.ACTION_DOWN){startX=params.x;startY=params.y;downX=e.getRawX();downY=e.getRawY();return true;}if(e.getAction()==MotionEvent.ACTION_MOVE){params.x=startX+(int)(e.getRawX()-downX);params.y=startY+(int)(e.getRawY()-downY);wm.updateViewLayout(panel,params);return true;}return e.getAction()==MotionEvent.ACTION_UP;}});
    }
    @Override public int onStartCommand(Intent intent,int flags,int id){if(panel==null)render();return START_STICKY;}
    @Override public void onDestroy(){if(receiver!=null)try{unregisterReceiver(receiver);}catch(Exception ignored){}if(panel!=null)try{wm.removeView(panel);}catch(Exception ignored){}panel=null;super.onDestroy();}
    @Override public IBinder onBind(Intent i){return null;}
}