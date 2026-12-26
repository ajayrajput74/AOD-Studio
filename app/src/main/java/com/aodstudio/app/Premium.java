package com.aodstudio.app;
import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.service.notification.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class Premium {
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("premium",0);}
 static int dp(Context c,float n){return Math.round(n*c.getResources().getDisplayMetrics().density);}
 static GradientDrawable bg(Context c,int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(c,radius));return d;}
 static int battery(Context c){return c.getSystemService(BatteryManager.class).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);}
 static boolean charging(Context c){Intent i=c.registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));return i!=null&&i.getIntExtra(BatteryManager.EXTRA_PLUGGED,0)!=0;}
 static String batteryText(Context c){int b=battery(c);return b>=0&&b<=100?b+"%":"--";}
 static boolean unlocked(Context c){return c.getSystemService(PowerManager.class).isInteractive()&&!c.getSystemService(KeyguardManager.class).isKeyguardLocked();}
 static MediaController media(Context c){
  try{List<MediaController> list=c.getSystemService(MediaSessionManager.class).getActiveSessions(new ComponentName(c,Listener.class));MediaController paused=null;
   for(MediaController m:list){PlaybackState s=m.getPlaybackState();if(s==null)continue;if(s.getState()==PlaybackState.STATE_PLAYING)return m;if(s.getState()==PlaybackState.STATE_PAUSED&&paused==null)paused=m;}return paused;
  }catch(RuntimeException e){return null;}
 }
 static boolean playing(MediaController m){return m!=null&&m.getPlaybackState()!=null&&m.getPlaybackState().getState()==PlaybackState.STATE_PLAYING;}
 static String track(MediaController m){MediaMetadata md=m==null?null:m.getMetadata();String t=md==null?null:md.getString(MediaMetadata.METADATA_KEY_TITLE);return t==null||t.trim().isEmpty()?"Music":t;}
 static String aodLabel(Context c){if(!prefs(c).getBoolean("now",false))return "";if(charging(c))return "Charging  •  "+batteryText(c);return playing(media(c))?"Music playing":"";}
 static List<ResolveInfo> apps(Context c){Intent i=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);List<ResolveInfo> l=c.getPackageManager().queryIntentActivities(i,0);Collections.sort(l,new ResolveInfo.DisplayNameComparator(c.getPackageManager()));return l;}
 static TextView text(Context c,String s,int size){TextView t=new TextView(c);t.setText(s);t.setTextSize(size);t.setTextColor(0xfff1f4fa);t.setGravity(Gravity.CENTER);return t;}
 public static class Listener extends NotificationListenerService {
  public void onListenerConnected(){super.onListenerConnected(); }
 }
 public static class Screen extends Activity {
  LinearLayout root; SharedPreferences p;
  void label(String s,int size){TextView t=text(this,s,size);t.setGravity(Gravity.START);t.setPadding(0,dp(this,10),0,dp(this,8));root.addView(t);}
  void button(String s,Runnable r){Button b=new Button(this);b.setText(s);b.setAllCaps(false);root.addView(b);b.setOnClickListener(v->r.run());}
  void toggle(String key,String label){Switch sw=new Switch(this);sw.setText(label);sw.setChecked(p.getBoolean(key,false));root.addView(sw);sw.setOnCheckedChangeListener((v,on)->p.edit().putBoolean(key,on).apply());}
  public void onCreate(Bundle state){super.onCreate(state);p=prefs(this);ScrollView scroll=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(this,24),dp(this,20),dp(this,24),dp(this,32));root.setBackgroundColor(0xff111318);scroll.addView(root);setContentView(scroll);
   scroll.setOnApplyWindowInsetsListener((v,i)->{if(Build.VERSION.SDK_INT>=30){android.graphics.Insets in=i.getInsets(WindowInsets.Type.systemBars());v.setPadding(in.left,in.top,in.right,in.bottom);}return i;});scroll.requestApplyInsets();
   label("Galaxy tools",30);label("V8 • Independent premium controls",16);
   toggle("now","Now Bar • music and charging");toggle("edge","Edge Panel • swipe shortcut");toggle("charge","Charging animation");
   button("Choose Edge Panel apps",()->choose());button("Allow appear on top",()->startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName()))));
   button("Allow music access (notification access)",()->startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));
   label("Music metadata stays on your device. No notification messages are collected.",14);
   button("Start / apply premium tools",()->{if(!Settings.canDrawOverlays(this)){Toast.makeText(this,"Allow appear on top first",Toast.LENGTH_LONG).show();return;}if(Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},8);startForegroundService(new Intent(this,Overlay.class));Toast.makeText(this,"Premium tools started",Toast.LENGTH_SHORT).show();});
   button("Stop premium tools",()->stopService(new Intent(this,Overlay.class)));
   button("Preview charging animation",()->{if(Settings.canDrawOverlays(this)){startForegroundService(new Intent(this,Overlay.class).setAction("PREVIEW"));}else Toast.makeText(this,"Allow appear on top first",Toast.LENGTH_SHORT).show();});
   label("Home widget",22);button("Add clock + battery widget",()->{AppWidgetManager m=AppWidgetManager.getInstance(this);if(Build.VERSION.SDK_INT>=26&&m.isRequestPinAppWidgetSupported())m.requestPinAppWidget(new ComponentName(this,Widget.class),null,null);else Toast.makeText(this,"Long press home screen > Widgets > AOD Studio",Toast.LENGTH_LONG).show();});
   label("Now Bar is a custom overlay, not Samsung System UI. Edge Panel and charging animation run on the unlocked screen. AOD displays only a private music/charging status.",14);
  }
  void choose(){List<ResolveInfo> list=apps(this);String[] names=new String[list.size()];boolean[] checks=new boolean[list.size()];Set<String> old=p.getStringSet("apps",Collections.emptySet());for(int j=0;j<list.size();j++){ResolveInfo a=list.get(j);names[j]=a.loadLabel(getPackageManager()).toString();checks[j]=old.contains(a.activityInfo.packageName+"/"+a.activityInfo.name);}
   new AlertDialog.Builder(this).setTitle("Favorite apps").setMultiChoiceItems(names,checks,(d,i,on)->checks[i]=on).setPositiveButton("Save",(d,w)->{Set<String> set=new HashSet<>();for(int j=0;j<list.size();j++)if(checks[j]){ResolveInfo a=list.get(j);set.add(a.activityInfo.packageName+"/"+a.activityInfo.name);}p.edit().putStringSet("apps",set).apply();}).setNegativeButton("Cancel",null).show();}
 }
 public static class Overlay extends Service {
  WindowManager wm; Handler h=new Handler(Looper.getMainLooper());View handle,panel,bar,animation;boolean registered;boolean lastPlug;int lastBattery=-1;String lastBar="";SharedPreferences p;
  BroadcastReceiver receiver=new BroadcastReceiver(){public void onReceive(Context c,Intent i){String a=i.getAction();if(Intent.ACTION_SCREEN_OFF.equals(a)){clear();return;}if(Intent.ACTION_POWER_CONNECTED.equals(a)){lastPlug=true;if(p.getBoolean("charge",false)&&unlocked(Overlay.this))animate();}if(Intent.ACTION_POWER_DISCONNECTED.equals(a)){lastPlug=false;removeAnimation();}refresh();}};
  Runnable tick=new Runnable(){public void run(){try{refresh();}catch(RuntimeException e){android.util.Log.w("Premium","Refresh",e);}h.postDelayed(this,2500);}};
  public void onCreate(){super.onCreate();p=prefs(this);wm=getSystemService(WindowManager.class);lastPlug=charging(this);IntentFilter f=new IntentFilter();f.addAction(Intent.ACTION_SCREEN_OFF);f.addAction(Intent.ACTION_SCREEN_ON);f.addAction(Intent.ACTION_USER_PRESENT);f.addAction(Intent.ACTION_POWER_CONNECTED);f.addAction(Intent.ACTION_POWER_DISCONNECTED);f.addAction(Intent.ACTION_BATTERY_CHANGED);if(Build.VERSION.SDK_INT>=33)registerReceiver(receiver,f,Context.RECEIVER_NOT_EXPORTED);else registerReceiver(receiver,f);registered=true;}
  public int onStartCommand(Intent i,int flags,int id){if(i!=null&&"STOP".equals(i.getAction())){stopSelf();return START_NOT_STICKY;}if(!Settings.canDrawOverlays(this)){stopSelf();return START_NOT_STICKY;}
   NotificationManager nm=getSystemService(NotificationManager.class);nm.createNotificationChannel(new NotificationChannel("premium","Premium tools",NotificationManager.IMPORTANCE_LOW));
   PendingIntent open=PendingIntent.getActivity(this,31,new Intent(this,Screen.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);PendingIntent stop=PendingIntent.getService(this,32,new Intent(this,Overlay.class).setAction("STOP"),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
   startForeground(31,new Notification.Builder(this,"premium").setSmallIcon(android.R.drawable.ic_menu_preferences).setContentTitle("Galaxy tools").setContentText("Premium overlays enabled").setContentIntent(open).addAction(android.R.drawable.ic_menu_close_clear_cancel,"Stop",stop).setOngoing(true).build());
   h.removeCallbacks(tick);h.post(tick);if(i!=null&&"PREVIEW".equals(i.getAction())&&unlocked(this))animate();return START_STICKY;
  }
  WindowManager.LayoutParams params(int width,int height,int gravity,int extra){WindowManager.LayoutParams w=new WindowManager.LayoutParams(width,height,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL|extra,PixelFormat.TRANSLUCENT);w.gravity=gravity;return w;}
  boolean add(View v,WindowManager.LayoutParams w){try{wm.addView(v,w);return true;}catch(RuntimeException e){return false;}}
  void remove(View v){if(v!=null)try{wm.removeView(v);}catch(RuntimeException ignored){}}
  void closePanel(){remove(panel);panel=null;}
  void removeAnimation(){remove(animation);animation=null;}
  void clear(){remove(handle);handle=null;closePanel();remove(bar);bar=null;lastBar="";removeAnimation();}
  void refresh(){int b=battery(this);if(b!=lastBattery){lastBattery=b;Widget.refresh(this);}if(!Settings.canDrawOverlays(this)||!unlocked(this)){clear();return;}
   if(p.getBoolean("edge",false)){if(handle==null)showHandle();}else{remove(handle);handle=null;closePanel();}
   MediaController m=p.getBoolean("now",false)?media(this):null;String value="";if(p.getBoolean("now",false)){if(m!=null)value=(playing(m)?"▶  ":"Ⅱ  ")+track(m);else if(charging(this))value="⚡  Charging · "+batteryText(this);}
   if(!value.equals(lastBar)||(!value.isEmpty()&&bar==null)){remove(bar);bar=null;lastBar=value;if(!value.isEmpty())showBar(value,m);}
  }
  void showHandle(){View v=new View(this);v.setBackground(bg(this,0xaa9ab7df,8));v.setContentDescription("Open Edge Panel");final float[] x={0};v.setOnTouchListener((w,e)->{if(e.getAction()==MotionEvent.ACTION_DOWN){x[0]=e.getRawX();return true;}if(e.getAction()==MotionEvent.ACTION_UP){if(panel!=null)closePanel();else showPanel();return true;}return true;});WindowManager.LayoutParams lp=params(dp(this,13),dp(this,92),Gravity.RIGHT|Gravity.CENTER_VERTICAL,0);lp.x=dp(this,2);if(add(v,lp))handle=v;}
  void showPanel(){if(!unlocked(this))return;closePanel();LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(dp(this,12),dp(this,12),dp(this,12),dp(this,12));box.setBackground(bg(this,0xff20252e,24));TextView heading=text(this,"EDGE PANEL   ×",15);heading.setPadding(0,dp(this,8),0,dp(this,14));box.addView(heading);heading.setOnClickListener(v->closePanel());
   ScrollView sc=new ScrollView(this);LinearLayout list=new LinearLayout(this);list.setOrientation(1);sc.addView(list);box.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
   Set<String> chosen=p.getStringSet("apps",Collections.emptySet());int count=0;for(ResolveInfo a:apps(this)){String key=a.activityInfo.packageName+"/"+a.activityInfo.name;if(!chosen.contains(key))continue;count++;TextView t=text(this,a.loadLabel(getPackageManager()).toString(),14);t.setPadding(0,dp(this,10),0,dp(this,10));android.graphics.drawable.Drawable icon=a.loadIcon(getPackageManager());icon.setBounds(0,0,dp(this,36),dp(this,36));t.setCompoundDrawables(null,icon,null,null);list.addView(t,new LinearLayout.LayoutParams(-1,-2));t.setOnClickListener(v->{closePanel();try{startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setComponent(new ComponentName(a.activityInfo.packageName,a.activityInfo.name)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));}catch(RuntimeException e){Toast.makeText(this,"Unable to launch app",Toast.LENGTH_SHORT).show();}});}
   if(count==0){TextView t=text(this,"Choose apps",15);list.addView(t);t.setOnClickListener(v->{closePanel();openSettings();});}WindowManager.LayoutParams lp=params(dp(this,132),dp(this,350),Gravity.RIGHT|Gravity.CENTER_VERTICAL,0);lp.x=dp(this,18);if(add(box,lp))panel=box;
  }
  void openSettings(){try{startActivity(new Intent(this,Screen.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));}catch(RuntimeException ignored){}}
  void showBar(String value,MediaController m){TextView t=text(this,value,14);t.setSingleLine(true);t.setEllipsize(android.text.TextUtils.TruncateAt.END);t.setPadding(dp(this,18),0,dp(this,18),0);t.setBackground(bg(this,0xf0222933,30));t.setOnClickListener(v->{if(!unlocked(this))return;MediaController now=media(this);if(now==null){openSettings();return;}try{if(playing(now))now.getTransportControls().pause();else now.getTransportControls().play();}catch(RuntimeException ignored){}h.postDelayed(()->refresh(),300);});WindowManager.LayoutParams lp=params(Math.min(dp(this,300),getResources().getDisplayMetrics().widthPixels-dp(this,40)),dp(this,46),Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL,0);lp.y=dp(this,38);if(add(t,lp))bar=t;}
  void animate(){removeAnimation();ChargeView v=new ChargeView(this);WindowManager.LayoutParams lp=params(dp(this,220),dp(this,220),Gravity.CENTER,WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);if(add(v,lp)){animation=v;h.postDelayed(()->{if(animation==v)removeAnimation();},2200);}}
  public void onDestroy(){h.removeCallbacksAndMessages(null);clear();if(registered)unregisterReceiver(receiver);super.onDestroy();}
  public IBinder onBind(Intent i){return null;}
 }
 static class ChargeView extends View {
  Paint p=new Paint(3);long start=SystemClock.uptimeMillis();ChargeView(Context c){super(c);}
  protected void onDraw(Canvas c){float x=getWidth()/2f,y=getHeight()/2f,r=x*.76f;float f=Math.min(1,(SystemClock.uptimeMillis()-start)/700f);p.setStyle(Paint.Style.FILL);p.setColor(0xee101820);c.drawCircle(x,y,r*1.22f,p);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(getContext(),7));p.setColor(0xff334b48);c.drawCircle(x,y,r,p);p.setColor(0xff77f1bf);p.setStrokeCap(Paint.Cap.ROUND);int level=battery(getContext());c.drawArc(x-r,y-r,x+r,y+r,-90,Math.max(0,Math.min(100,level))*3.6f*f,false,p);p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.create("sans-serif-medium",0));p.setTextSize(dp(getContext(),38));c.drawText(batteryText(getContext()),x,y+dp(getContext(),5),p);p.setTextSize(dp(getContext(),13));p.setColor(0xffc7ddd8);c.drawText("CHARGING",x,y+dp(getContext(),31),p);if(f<1)postInvalidateOnAnimation();}
 }
 public static class Widget extends AppWidgetProvider {
  static void refresh(Context c){AppWidgetManager m=AppWidgetManager.getInstance(c);for(int id:m.getAppWidgetIds(new ComponentName(c,Widget.class)))update(c,m,id);}
  static void update(Context c,AppWidgetManager m,int id){RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.premium_widget);v.setTextViewText(R.id.widget_battery,"Battery "+batteryText(c));v.setOnClickPendingIntent(R.id.widget_root,PendingIntent.getActivity(c,41,new Intent(c,Screen.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));m.updateAppWidget(id,v);}
  public void onUpdate(Context c,AppWidgetManager m,int[] ids){for(int id:ids)update(c,m,id);}
 }
}
