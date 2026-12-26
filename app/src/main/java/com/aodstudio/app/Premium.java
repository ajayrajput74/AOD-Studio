package com.aodstudio.app;
import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.util.*;

public class Premium {
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("premium",0);}
 static int islandOffset(SharedPreferences p){int old=p.getInt("islandFine",0);return Math.max(0,Math.min(36,p.getInt("islandOffsetV86",old<0?4:old)));}
 static int dp(Context c,float n){return Math.round(n*c.getResources().getDisplayMetrics().density);}
 static GradientDrawable bg(Context c,int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(c,radius));return d;}
 static int battery(Context c){return c.getSystemService(BatteryManager.class).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);}
 static boolean charging(Context c){Intent i=c.registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));return i!=null&&i.getIntExtra(BatteryManager.EXTRA_PLUGGED,0)!=0;}
 static String batteryText(Context c){int b=battery(c);return b>=0&&b<=100?b+"%":"--";}
 static boolean unlocked(Context c){return c.getSystemService(PowerManager.class).isInteractive()&&!c.getSystemService(KeyguardManager.class).isKeyguardLocked();}
 static boolean musicActive(Context c){AudioManager a=c.getSystemService(AudioManager.class);return a!=null&&a.isMusicActive();}
 static String aodLabel(Context c){if(!prefs(c).getBoolean("now",false))return "";if(charging(c))return "Charging  •  "+batteryText(c);return musicActive(c)?"Music playing":"";}
 static List<ResolveInfo> apps(Context c){Intent i=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);List<ResolveInfo> l=c.getPackageManager().queryIntentActivities(i,0);Collections.sort(l,new ResolveInfo.DisplayNameComparator(c.getPackageManager()));return l;}
 static TextView text(Context c,String s,int size){TextView t=new TextView(c);t.setText(s);t.setTextSize(size);t.setTextColor(0xfff1f4fa);t.setGravity(Gravity.CENTER);return t;}
 public static class Screen extends Activity {
  LinearLayout root; SharedPreferences p;
  void choice(String key,String title,String[] values,int def){button(title+" · "+values[Math.max(0,Math.min(values.length-1,p.getInt(key,def)))],()->new AlertDialog.Builder(this).setTitle(title).setSingleChoiceItems(values,p.getInt(key,def),(d,n)->{p.edit().putInt(key,n).apply();d.dismiss();recreate();}).setNegativeButton("Cancel",null).show());}
  void section(String title){TextView t=text(this,title,15);t.setGravity(Gravity.START);t.setTextColor(0xffa9c5e8);t.setPadding(dp(this,4),dp(this,22),0,dp(this,8));root.addView(t);}
  void addCard(View v){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(this,4),0,dp(this,4));root.addView(v,lp);}

  void label(String s,int size){TextView t=text(this,s,size);t.setGravity(Gravity.START);t.setPadding(0,dp(this,10),0,dp(this,8));root.addView(t);}
  void button(String s,Runnable r){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(0xffe5eaf2);b.setTextSize(15);b.setMinHeight(dp(this,52));b.setBackground(bg(this,0xff252c37,18));addCard(b);b.setOnClickListener(v->r.run());}
  void toggle(String key,String label){Switch sw=new Switch(this);sw.setText(label);sw.setChecked(p.getBoolean(key,false));sw.setPadding(dp(this,16),dp(this,13),dp(this,16),dp(this,13));sw.setTextColor(0xfff0f2f6);sw.setBackground(bg(this,0xff1d232d,18));addCard(sw);sw.setOnCheckedChangeListener((v,on)->p.edit().putBoolean(key,on).apply());}
  public void onCreate(Bundle state){super.onCreate(state);p=prefs(this);ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(0xff111318);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(this,24),dp(this,20),dp(this,24),dp(this,32));root.setBackgroundColor(0xff111318);scroll.addView(root);setContentView(scroll);
   scroll.setOnApplyWindowInsetsListener((v,i)->{if(Build.VERSION.SDK_INT>=30){android.graphics.Insets in=i.getInsets(WindowInsets.Type.systemBars());v.setPadding(in.left,in.top,in.right,in.bottom);}return i;});scroll.requestApplyInsets();
   label("Galaxy tools",32);label("V8.6  •  Precise alignment",16);
   section("LIVE STATUS");toggle("now","Live status");choice("liveStyle","Live status style",new String[]{"Dynamic Island","Now Bar"},0);choice("barPos","Now Bar position",new String[]{"Top","Middle","Bottom"},0);choice("barSize","Live status size",new String[]{"Compact","Regular"},0);
   choice("islandAlign","Island alignment",new String[]{"Camera line (experimental)","Below status bar"},0);
   choice("islandProfile","Island size",new String[]{"Micro","Compact","Regular"},1);
   label("Vertical fine tuning • distance downward from camera baseline",14);TextView offset=text(this,"",14);addCard(offset);SeekBar adjust=new SeekBar(this);adjust.setMax(36);adjust.setProgress(islandOffset(p));offset.setText(islandOffset(p)+" dp");addCard(adjust);adjust.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int v,boolean user){offset.setText(v+" dp");if(user)p.edit().putInt("islandOffsetV86",v).apply();}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){if(p.getBoolean("running",false)&&Settings.canDrawOverlays(Screen.this))startForegroundService(new Intent(Screen.this,Overlay.class).setAction("ALIGN"));}});
   label("0 = highest allowed position; increase to move down. Changes apply on slider release while tools are running.",13);
   button("Apply alignment / restart tools",()->{if(!Settings.canDrawOverlays(this)){Toast.makeText(this,"Allow appear on top first",Toast.LENGTH_SHORT).show();return;}p.edit().putBoolean("running",true).apply();startForegroundService(new Intent(this,Overlay.class).setAction("APPLY"));});
   label("Camera alignment depends on the phone's system bar. If clipped or not tappable, choose Below status bar.",13);toggle("islandIdle","Show tiny Island when idle");label("Live events shrink after 3 seconds. Idle stays hidden unless tiny Island is enabled. Tap to expand; auto collapse after 5.5 seconds.",14);
   section("EDGE PANEL");toggle("edge","Edge Panel");choice("edgeSide","Handle side",new String[]{"Right","Left"},0);choice("edgeSize","Handle size",new String[]{"Small","Regular","Large"},0);choice("edgeOpacity","Panel appearance",new String[]{"Solid","Soft translucent"},0);button("Choose Edge Panel apps",()->choose());
   section("CHARGING");toggle("charge","Charging animation");choice("chargeStyle","Animation color",new String[]{"Mint","Glacier blue","Lavender"},0);
   section("SERVICE");toggle("restore","Restore tools after restart");button("Allow appear on top",()->startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName()))));
   label("No notification access is requested. Only generic audio activity and charging status are shown.",14);
   button("Start / apply premium tools",()->{if(!Settings.canDrawOverlays(this)){Toast.makeText(this,"Allow appear on top first",Toast.LENGTH_LONG).show();return;}if(Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},8);p.edit().putBoolean("running",true).apply();startForegroundService(new Intent(this,Overlay.class).setAction("APPLY"));Toast.makeText(this,"Premium tools started",Toast.LENGTH_SHORT).show();});
   button("Stop premium tools",()->{p.edit().putBoolean("running",false).apply();stopService(new Intent(this,Overlay.class));});
   button("Preview charging animation",()->{if(Settings.canDrawOverlays(this)){startForegroundService(new Intent(this,Overlay.class).setAction("PREVIEW"));}else Toast.makeText(this,"Allow appear on top first",Toast.LENGTH_SHORT).show();});
   section("HOME WIDGET");button("Add clock + battery widget",()->{AppWidgetManager m=AppWidgetManager.getInstance(this);if(Build.VERSION.SDK_INT>=26&&m.isRequestPinAppWidgetSupported())m.requestPinAppWidget(new ComponentName(this,Widget.class),null,null);else Toast.makeText(this,"Long press home screen > Widgets > AOD Studio",Toast.LENGTH_LONG).show();});
   label("Now Bar is a custom overlay, not Samsung System UI. Edge Panel and charging animation run on the unlocked screen. AOD displays only a private music/charging status.",14);
  }
  void choose(){List<ResolveInfo> list=apps(this);String[] names=new String[list.size()];boolean[] checks=new boolean[list.size()];Set<String> old=p.getStringSet("apps",Collections.emptySet());for(int j=0;j<list.size();j++){ResolveInfo a=list.get(j);names[j]=a.loadLabel(getPackageManager()).toString();checks[j]=old.contains(a.activityInfo.packageName+"/"+a.activityInfo.name);}
   new AlertDialog.Builder(this).setTitle("Favorite apps").setMultiChoiceItems(names,checks,(d,i,on)->checks[i]=on).setPositiveButton("Save",(d,w)->{Set<String> set=new HashSet<>();for(int j=0;j<list.size();j++)if(checks[j]){ResolveInfo a=list.get(j);set.add(a.activityInfo.packageName+"/"+a.activityInfo.name);}p.edit().putStringSet("apps",set).apply();}).setNegativeButton("Cancel",null).show();}
 }
 public static class Overlay extends Service {
  WindowManager wm; Handler h=new Handler(Looper.getMainLooper());View handle,panel,bar,animation;boolean registered;boolean lastPlug;int lastBattery=-1;String lastBar="";SharedPreferences p;boolean islandExpanded,islandMini;String islandEvent="";TextView islandMain,islandDetail,islandRight;LinearLayout islandHeader;View islandGap;boolean cameraAligned;int cameraGap,cameraX,cameraY;WindowManager.LayoutParams islandParams;Runnable collapseIsland=()->setIslandExpanded(false);
  BroadcastReceiver receiver=new BroadcastReceiver(){public void onReceive(Context c,Intent i){String a=i.getAction();if(Intent.ACTION_SCREEN_OFF.equals(a)){h.removeCallbacks(tick);clear();return;}if(Intent.ACTION_SCREEN_ON.equals(a)||Intent.ACTION_USER_PRESENT.equals(a)){h.removeCallbacks(tick);h.post(tick);}if(Intent.ACTION_POWER_CONNECTED.equals(a)){lastPlug=true;if(p.getBoolean("running",false)&&p.getBoolean("charge",false)&&unlocked(Overlay.this))animate();}if(Intent.ACTION_POWER_DISCONNECTED.equals(a)){lastPlug=false;removeAnimation();}refresh();}};
  Runnable tick=new Runnable(){public void run(){try{refresh();}catch(RuntimeException e){android.util.Log.w("Premium","Refresh",e);}if(unlocked(Overlay.this))h.postDelayed(this,3500);}};
  public void onCreate(){super.onCreate();p=prefs(this);wm=getSystemService(WindowManager.class);lastPlug=charging(this);IntentFilter f=new IntentFilter();f.addAction(Intent.ACTION_SCREEN_OFF);f.addAction(Intent.ACTION_SCREEN_ON);f.addAction(Intent.ACTION_USER_PRESENT);f.addAction(Intent.ACTION_POWER_CONNECTED);f.addAction(Intent.ACTION_POWER_DISCONNECTED);f.addAction(Intent.ACTION_BATTERY_CHANGED);if(Build.VERSION.SDK_INT>=33)registerReceiver(receiver,f,Context.RECEIVER_NOT_EXPORTED);else registerReceiver(receiver,f);registered=true;}
  public int onStartCommand(Intent i,int flags,int id){if(i!=null&&"STOP".equals(i.getAction())){p.edit().putBoolean("running",false).apply();stopSelf();return START_NOT_STICKY;}if(!Settings.canDrawOverlays(this)){stopSelf();return START_NOT_STICKY;}
   NotificationManager nm=getSystemService(NotificationManager.class);nm.createNotificationChannel(new NotificationChannel("premium","Premium tools",NotificationManager.IMPORTANCE_LOW));
   PendingIntent open=PendingIntent.getActivity(this,31,new Intent(this,Screen.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);PendingIntent stop=PendingIntent.getService(this,32,new Intent(this,Overlay.class).setAction("STOP"),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
   startForeground(31,new Notification.Builder(this,"premium").setSmallIcon(android.R.drawable.ic_menu_preferences).setContentTitle("Galaxy tools").setContentText("Premium overlays enabled").setContentIntent(open).addAction(android.R.drawable.ic_menu_close_clear_cancel,"Stop",stop).setOngoing(true).build());
   if(i!=null&&"ALIGN".equals(i.getAction())&&islandParams!=null&&bar!=null&&unlocked(this)){resizeIsland();return START_STICKY;}
   h.removeCallbacks(tick);clear();h.post(tick);if(i!=null&&"PREVIEW".equals(i.getAction())&&unlocked(this)){animate();if(!p.getBoolean("running",false))h.postDelayed(()->{if(!p.getBoolean("running",false))stopSelf();},2700);}return p.getBoolean("running",false)?START_STICKY:START_NOT_STICKY;
  }
  WindowManager.LayoutParams params(int width,int height,int gravity,int extra){WindowManager.LayoutParams w=new WindowManager.LayoutParams(width,height,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL|extra,PixelFormat.TRANSLUCENT);w.gravity=gravity;return w;}
  boolean add(View v,WindowManager.LayoutParams w){try{wm.addView(v,w);return true;}catch(RuntimeException e){return false;}}
  void remove(View v){if(v!=null)try{wm.removeView(v);}catch(RuntimeException ignored){}}
  void closePanel(){remove(panel);panel=null;}
  void removeAnimation(){remove(animation);animation=null;}
  void clear(){remove(handle);handle=null;closePanel();clearBar();removeAnimation();}
  void clearBar(){h.removeCallbacks(collapseIsland);remove(bar);bar=null;lastBar="";islandExpanded=false;islandMini=false;islandEvent="";islandMain=null;islandDetail=null;islandRight=null;islandHeader=null;islandGap=null;islandParams=null;}
  void refresh(){int b=battery(this);if(b!=lastBattery){lastBattery=b;Widget.refresh(this);}if(!Settings.canDrawOverlays(this)||!unlocked(this)){clear();return;}
   if(p.getBoolean("edge",false)&&p.getBoolean("running",false)){if(handle==null)showHandle();}else{remove(handle);handle=null;closePanel();}
   String value="",event="";boolean island=p.getInt("liveStyle",0)==0;
   if(p.getBoolean("now",false)&&p.getBoolean("running",false)){if(charging(this)){event="charge";value="⚡  Charging · "+batteryText(this);}else if(musicActive(this)){event="audio";value="♫  Music playing";}else if(island&&p.getBoolean("islandIdle",false)){event="idle";value="Battery · "+batteryText(this);}}
   if(value.isEmpty()){if(bar!=null)clearBar();}else if(bar==null||island!=(islandMain!=null)){clearBar();lastBar=value;if(island){islandEvent=event;showIsland(value);if(bar!=null){if("idle".equals(event))setIslandExpanded(false);else h.postDelayed(collapseIsland,3000);}}else showBar(value);}else if(island){boolean changed=!event.equals(islandEvent);islandEvent=event;lastBar=value;if(changed){if("idle".equals(event))setIslandExpanded(false);else showIslandBrief();}else{updateIslandLabel();if(islandExpanded&&islandDetail!=null)islandDetail.setText(islandDetails());}}else if(!value.equals(lastBar)){clearBar();lastBar=value;showBar(value);}
  }
  int side(){return p.getInt("edgeSide",0)==1?Gravity.LEFT:Gravity.RIGHT;}
  void showHandle(){View v=new View(this);v.setBackground(bg(this,0xaa9ab7df,8));v.setContentDescription("Open Edge Panel");final float[] x={0};v.setOnTouchListener((w,e)->{if(e.getAction()==MotionEvent.ACTION_DOWN){x[0]=e.getRawX();return true;}if(e.getAction()==MotionEvent.ACTION_UP){if(panel!=null)closePanel();else showPanel();return true;}return true;});WindowManager.LayoutParams lp=params(dp(this,new int[]{7,10,13}[Math.max(0,Math.min(2,p.getInt("edgeSize",0)))]),dp(this,new int[]{62,82,100}[Math.max(0,Math.min(2,p.getInt("edgeSize",0)))]),side()|Gravity.CENTER_VERTICAL,0);lp.x=dp(this,2);if(add(v,lp))handle=v;}
  void showPanel(){if(!unlocked(this))return;closePanel();LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(dp(this,12),dp(this,12),dp(this,12),dp(this,12));box.setBackground(bg(this,p.getInt("edgeOpacity",0)==1?0xe620252e:0xff20252e,24));box.setOnTouchListener((v,e)->{if(e.getAction()==MotionEvent.ACTION_OUTSIDE){closePanel();return true;}return false;});TextView heading=text(this,"EDGE PANEL   ×",15);heading.setPadding(0,dp(this,8),0,dp(this,14));box.addView(heading);heading.setOnClickListener(v->closePanel());
   ScrollView sc=new ScrollView(this);LinearLayout list=new LinearLayout(this);list.setOrientation(1);sc.addView(list);box.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
   Set<String> chosen=p.getStringSet("apps",Collections.emptySet());int count=0;for(ResolveInfo a:apps(this)){String key=a.activityInfo.packageName+"/"+a.activityInfo.name;if(!chosen.contains(key))continue;count++;TextView t=text(this,a.loadLabel(getPackageManager()).toString(),14);t.setPadding(0,dp(this,10),0,dp(this,10));android.graphics.drawable.Drawable icon=a.loadIcon(getPackageManager());icon.setBounds(0,0,dp(this,36),dp(this,36));t.setCompoundDrawables(null,icon,null,null);list.addView(t,new LinearLayout.LayoutParams(-1,-2));t.setOnClickListener(v->{closePanel();try{startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setComponent(new ComponentName(a.activityInfo.packageName,a.activityInfo.name)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));}catch(RuntimeException e){Toast.makeText(this,"Unable to launch app",Toast.LENGTH_SHORT).show();}});}
   if(count==0){TextView t=text(this,"Choose apps",15);list.addView(t);t.setOnClickListener(v->{closePanel();openSettings();});}WindowManager.LayoutParams lp=params(dp(this,144),dp(this,350),side()|Gravity.CENTER_VERTICAL,WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH);lp.x=dp(this,18);if(add(box,lp)){panel=box;box.setAlpha(0f);box.setTranslationX(dp(this,22)*(side()==Gravity.LEFT?-1:1));box.animate().alpha(1f).translationX(0).setDuration(180).start();}
  }
  void openSettings(){try{startActivity(new Intent(this,Screen.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));}catch(RuntimeException ignored){}}
  void showBar(String value){TextView t=text(this,value,14);t.setSingleLine(true);t.setEllipsize(android.text.TextUtils.TruncateAt.END);t.setPadding(dp(this,18),0,dp(this,18),0);t.setBackground(bg(this,0xf0222933,30));t.setOnClickListener(v->{if(unlocked(this))openSettings();});int pos=p.getInt("barPos",0),size=p.getInt("barSize",0);WindowManager.LayoutParams lp=params(Math.min(dp(this,size==0?170:224),getResources().getDisplayMetrics().widthPixels-dp(this,40)),dp(this,size==0?34:42),(pos==0?Gravity.TOP:pos==1?Gravity.CENTER_VERTICAL:Gravity.BOTTOM)|Gravity.CENTER_HORIZONTAL,0);lp.y=dp(this,pos==0?8:pos==1?0:96);if(add(t,lp))bar=t;}
  String islandDetails(){
   String info=(charging(this)?"Charging":"Battery")+"  ·  "+batteryText(this)+"\n"+(musicActive(this)?"Audio active":"No audio playing");
   try{AlarmManager.AlarmClockInfo a=getSystemService(AlarmManager.class).getNextAlarmClock();if(a!=null)info+="\nNext alarm  ·  "+android.text.format.DateFormat.getTimeFormat(this).format(new java.util.Date(a.getTriggerTime()));}catch(RuntimeException ignored){}
   return info;
  }
  void findCamera(){
   cameraAligned=false;cameraGap=0;cameraX=0;cameraY=0;
   if(p.getInt("islandAlign",0)!=0||Build.VERSION.SDK_INT<30||getResources().getConfiguration().orientation!=android.content.res.Configuration.ORIENTATION_PORTRAIT)return;
   try{
    WindowMetrics metrics=wm.getCurrentWindowMetrics();Rect screen=metrics.getBounds();DisplayCutout cut=metrics.getWindowInsets().getDisplayCutout();
    if(cut==null)cut=wm.getMaximumWindowMetrics().getWindowInsets().getDisplayCutout();
    if(cut==null)return;Rect top=cut.getBoundingRectTop();if(top.isEmpty()||Math.abs(top.centerX()-screen.width()/2)>screen.width()/4)return;
    cameraAligned=true;cameraGap=Math.max(dp(this,20),top.width()+dp(this,8));cameraX=top.centerX()-screen.width()/2;cameraY=top.centerY();
   }catch(RuntimeException ignored){}
  }
  int fine(){return islandOffset(p);}
  int profile(){return Math.max(0,Math.min(2,p.getInt("islandProfile",1)));}
  int headerHeight(){return new int[]{24,28,32}[profile()];}
  int headerWidth(){
   int base=islandMini?("charge".equals(islandEvent)?76:42):new int[]{110,144,174}[profile()];
   if(cameraAligned)base=Math.max(base,(int)Math.ceil(cameraGap/getResources().getDisplayMetrics().density)+(islandMini?("charge".equals(islandEvent)?54:26):86));
   return Math.min(dp(this,base),getResources().getDisplayMetrics().widthPixels-dp(this,24));
  }
  int islandWidth(boolean expanded){return expanded?Math.min(dp(this,270),getResources().getDisplayMetrics().widthPixels-dp(this,32)):headerWidth();}
  void placeIsland(WindowManager.LayoutParams lp){
   lp.x=cameraAligned?cameraX:0;
   if(cameraAligned&&Build.VERSION.SDK_INT>=30){lp.flags|=WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;lp.layoutInDisplayCutoutMode=WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;lp.setFitInsetsTypes(0);lp.y=Math.max(0,cameraY-dp(this,headerHeight())/2)+dp(this,fine());}
   else{lp.flags&=~WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;if(Build.VERSION.SDK_INT>=30){lp.layoutInDisplayCutoutMode=WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT;lp.setFitInsetsTypes(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());}lp.y=dp(this,4+fine());}
  }
  void updateIslandLabel(){
   if(islandMain==null)return;
   if(cameraAligned){islandGap.setVisibility(View.VISIBLE);islandRight.setVisibility(View.VISIBLE);islandMain.setText("charge".equals(islandEvent)?"⚡":"audio".equals(islandEvent)?"♫":"");islandRight.setText("charge".equals(islandEvent)?batteryText(this):"audio".equals(islandEvent)?(islandMini?"":"Audio"):"");}
   else{islandGap.setVisibility(View.GONE);islandRight.setVisibility(View.GONE);islandMain.setText(islandMini?miniLabel():lastBar);}
  }
  void showIsland(String value){
   findCamera();
   LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setGravity(Gravity.TOP|Gravity.CENTER_HORIZONTAL);
   islandHeader=new LinearLayout(this);islandHeader.setGravity(Gravity.CENTER);islandHeader.setPadding(dp(this,4),0,dp(this,4),0);
   GradientDrawable surface=bg(this,0xff000000,24);islandHeader.setBackground(surface);
   islandMain=text(this,value,12);islandMain.setSingleLine(true);islandMain.setEllipsize(android.text.TextUtils.TruncateAt.END);islandHeader.addView(islandMain,new LinearLayout.LayoutParams(0,-1,1));
   islandGap=new View(this);islandHeader.addView(islandGap,new LinearLayout.LayoutParams(cameraGap,1));
   islandRight=text(this,"",11);islandRight.setSingleLine(true);islandHeader.addView(islandRight,new LinearLayout.LayoutParams(0,-1,1));
   card.addView(islandHeader,new LinearLayout.LayoutParams(headerWidth(),dp(this,headerHeight())));
   islandDetail=text(this,islandDetails(),13);islandDetail.setTextColor(0xffb9cedf);islandDetail.setLineSpacing(dp(this,3),1f);islandDetail.setBackground(bg(this,0xff090b0f,22));islandDetail.setPadding(dp(this,12),dp(this,6),dp(this,12),dp(this,6));islandDetail.setVisibility(View.GONE);
   LinearLayout.LayoutParams detailLp=new LinearLayout.LayoutParams(-1,dp(this,90));detailLp.topMargin=dp(this,5);card.addView(islandDetail,detailLp);
   card.setContentDescription("Dynamic Island. Tap to expand or collapse.");card.setOnClickListener(v->setIslandExpanded(!islandExpanded));card.setOnLongClickListener(v->{openSettings();return true;});
   islandParams=params(islandWidth(false),dp(this,headerHeight()),Gravity.TOP|Gravity.CENTER_HORIZONTAL,0);placeIsland(islandParams);updateIslandLabel();
   if(!add(card,islandParams)&&cameraAligned){cameraAligned=false;islandParams=params(islandWidth(false),dp(this,headerHeight()),Gravity.TOP|Gravity.CENTER_HORIZONTAL,0);placeIsland(islandParams);updateIslandLabel();islandHeader.setLayoutParams(new LinearLayout.LayoutParams(headerWidth(),dp(this,headerHeight())));if(!add(card,islandParams)){clearBar();return;}}
   else if(card.getParent()==null){clearBar();return;}
   bar=card;card.setAlpha(0f);card.setScaleX(.88f);card.animate().alpha(1f).scaleX(1f).setDuration(180).start();
  }
  String miniLabel(){return "charge".equals(islandEvent)?"⚡ "+batteryText(this):"audio".equals(islandEvent)?"♫":"•";}
  void resizeIsland(){
   if(bar==null||islandParams==null)return;
   islandHeader.setLayoutParams(new LinearLayout.LayoutParams(headerWidth(),dp(this,headerHeight())));
   islandParams.width=islandWidth(islandExpanded);islandParams.height=dp(this,headerHeight()+(islandExpanded?95:0));placeIsland(islandParams);
   try{wm.updateViewLayout(bar,islandParams);}catch(RuntimeException e){clearBar();return;}
   bar.animate().cancel();bar.setAlpha(.75f);bar.animate().alpha(1f).setDuration(160).start();
  }
  void showIslandBrief(){
   h.removeCallbacks(collapseIsland);if(bar==null||islandParams==null)return;
   islandExpanded=false;islandMini=false;islandDetail.setVisibility(View.GONE);updateIslandLabel();resizeIsland();
   if(bar!=null)h.postDelayed(collapseIsland,3000);
  }
  void setIslandExpanded(boolean expanded){
   h.removeCallbacks(collapseIsland);if(bar==null||islandParams==null||islandDetail==null||!unlocked(this))return;
   islandExpanded=expanded;islandMini=!expanded;islandDetail.setVisibility(expanded?View.VISIBLE:View.GONE);updateIslandLabel();
   if(expanded)islandDetail.setText(islandDetails());resizeIsland();
   if(expanded&&bar!=null)h.postDelayed(collapseIsland,5500);
  }
  void animate(){removeAnimation();ChargeView v=new ChargeView(this);WindowManager.LayoutParams lp=params(dp(this,220),dp(this,220),Gravity.CENTER,WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);lp.alpha=.78f;if(add(v,lp)){animation=v;v.setAlpha(0f);v.animate().alpha(1f).setDuration(180).start();h.postDelayed(()->{if(animation==v)v.animate().alpha(0f).setDuration(350).withEndAction(()->{if(animation==v)removeAnimation();}).start();},1850);}}
  public void onDestroy(){h.removeCallbacksAndMessages(null);clear();if(registered)unregisterReceiver(receiver);super.onDestroy();}
  public IBinder onBind(Intent i){return null;}
 }
 static class ChargeView extends View {
  Paint p=new Paint(3);long start=SystemClock.uptimeMillis();ChargeView(Context c){super(c);}
  protected void onDraw(Canvas c){float x=getWidth()/2f,y=getHeight()/2f,r=x*.76f;float f=Math.min(1,(SystemClock.uptimeMillis()-start)/700f);p.setStyle(Paint.Style.FILL);p.setColor(0xee101820);c.drawCircle(x,y,r*1.22f,p);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(getContext(),7));p.setColor(0xff334b48);c.drawCircle(x,y,r,p);int[] colors={0xff77f1bf,0xffa0d8ff,0xffd2b3ff};int accent=colors[Math.max(0,Math.min(2,prefs(getContext()).getInt("chargeStyle",0)))];p.setColor(accent);p.setShader(new SweepGradient(x,y,new int[]{accent,0xff427caa,accent},null));p.setStrokeCap(Paint.Cap.ROUND);int level=battery(getContext());c.drawArc(x-r,y-r,x+r,y+r,-90,Math.max(0,Math.min(100,level))*3.6f*f,false,p);p.setShader(null);p.setColor(accent);p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.create("sans-serif-medium",0));p.setTextSize(dp(getContext(),38));c.drawText(batteryText(getContext()),x,y+dp(getContext(),5),p);p.setTextSize(dp(getContext(),13));p.setColor(0xffc7ddd8);c.drawText("CHARGING",x,y+dp(getContext(),31),p);if(f<1)postInvalidateOnAnimation();}
 }
 public static class Widget extends AppWidgetProvider {
  static void refresh(Context c){AppWidgetManager m=AppWidgetManager.getInstance(c);for(int id:m.getAppWidgetIds(new ComponentName(c,Widget.class)))update(c,m,id);}
  static void update(Context c,AppWidgetManager m,int id){RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.premium_widget);v.setTextViewText(R.id.widget_battery,"Battery "+batteryText(c));v.setOnClickPendingIntent(R.id.widget_root,PendingIntent.getActivity(c,41,new Intent(c,Screen.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));m.updateAppWidget(id,v);}
  public void onUpdate(Context c,AppWidgetManager m,int[] ids){for(int id:ids)update(c,m,id);}
 }
}
