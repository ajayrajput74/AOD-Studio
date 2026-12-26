package com.aodstudio.app;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.os.*;
import android.service.wallpaper.WallpaperService;
import android.view.*;
import android.widget.*;

public class GalaxyWallpaper extends WallpaperService {
 static final String[] NAMES={"Titanium Flow","Galaxy Flow","Cosmic Orbit","Liquid Aurora"};
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("galaxy_wallpaper",0);}
 static int theme(SharedPreferences p){return Math.max(0,Math.min(3,p.getInt("theme",0)));}
 static float speed(SharedPreferences p){return new float[]{.35f,.65f,1f}[Math.max(0,Math.min(2,p.getInt("speed",1)))];}
 static long interval(SharedPreferences p){return p.getBoolean("smooth",false)?34:67;}
 public Engine onCreateEngine(){return new LiveEngine();}
 class LiveEngine extends Engine {
  final Handler handler=new Handler(Looper.getMainLooper()); final Renderer renderer=new Renderer();
  SharedPreferences p;boolean visible,ready;float phase,offset,touchX=.5f,touchY=.5f,impulse;long last;
  final Runnable frame=()->render(true);
  public void onCreate(SurfaceHolder holder){super.onCreate(holder);p=prefs(GalaxyWallpaper.this);setTouchEventsEnabled(true);setOffsetNotificationsEnabled(true);}
  public void onVisibilityChanged(boolean v){visible=v;handler.removeCallbacks(frame);last=0;if(v&&ready)render(true);}
  public void onSurfaceCreated(SurfaceHolder holder){super.onSurfaceCreated(holder);ready=true;last=0;}
  public void onSurfaceChanged(SurfaceHolder holder,int format,int width,int height){super.onSurfaceChanged(holder,format,width,height);ready=true;render(visible);}
  public void onSurfaceRedrawNeeded(SurfaceHolder holder){super.onSurfaceRedrawNeeded(holder);if(ready)render(visible);}
  public void onSurfaceDestroyed(SurfaceHolder holder){ready=false;handler.removeCallbacks(frame);super.onSurfaceDestroyed(holder);}
  public void onDestroy(){ready=false;visible=false;handler.removeCallbacksAndMessages(null);super.onDestroy();}
  public void onOffsetsChanged(float x,float y,float xs,float ys,int xp,int yp){offset=(x-.5f)*.15f;}
  public void onTouchEvent(MotionEvent e){if(p!=null&&p.getBoolean("touch",true)&&e.getActionMasked()==MotionEvent.ACTION_DOWN){Rect bounds=getSurfaceHolder().getSurfaceFrame();touchX=Math.max(0,Math.min(1,e.getX()/Math.max(1,bounds.width())));touchY=Math.max(0,Math.min(1,e.getY()/Math.max(1,bounds.height())));impulse=1;}super.onTouchEvent(e);}
  void render(boolean repeat){handler.removeCallbacks(frame);if(!ready||p==null)return;long now=SystemClock.uptimeMillis();if(last!=0&&visible)phase+=Math.min(100,now-last)*.001f*speed(p);last=now;Canvas c=null;SurfaceHolder holder=getSurfaceHolder();
   try{if(holder.getSurface().isValid()){try{c=holder.lockHardwareCanvas();}catch(RuntimeException e){c=holder.lockCanvas();}if(c!=null)renderer.draw(c,c.getWidth(),c.getHeight(),theme(p),phase,offset,touchX,touchY,impulse,p.getBoolean("dark",true));}}
   catch(RuntimeException e){android.util.Log.w("GalaxyWallpaper","Frame unavailable",e);}finally{if(c!=null)try{holder.unlockCanvasAndPost(c);}catch(RuntimeException ignored){}}
   impulse*=.90f;if(repeat&&visible&&ready)handler.postDelayed(frame,interval(p));
  }
 }
 static class Renderer {
  final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.DITHER_FLAG);final Path path=new Path();
  final int[][] tones={{0xff121820,0xff6c8295,0xffd3dce2,0xff293a4e},{0xff07152c,0xff1456aa,0xff8bd6ff,0xff373680},{0xff080e19,0xff185e63,0xffb0f6db,0xff143842},{0xff100b28,0xff5836a0,0xff9cd8f5,0xffb74790}};
  void fill(Canvas c,Shader s,float l,float t,float r,float b){p.setShader(s);p.setStyle(Paint.Style.FILL);c.drawRect(l,t,r,b,p);p.setShader(null);}
  void draw(Canvas c,int width,int height,int style,float phase,float offset,float tx,float ty,float pulse,boolean dark){
   if(width<1||height<1)return;float w=width,h=height;int[] a=tones[style];float drift=(float)Math.sin(phase*.48)*.10f+offset;
   c.save();c.clipRect(0,0,w,h);c.drawColor(dark?0xff060910:0xff18283f);
   fill(c,new LinearGradient(0,0,w,h,new int[]{dark?0xff05070e:0xff34445b,a[0],a[3]},null,Shader.TileMode.CLAMP),0,0,w,h);
   if(style==2){float x=w*(.52f+drift),y=h*(.47f+.035f*(float)Math.cos(phase*.65)),rad=Math.min(w,h)*.51f;
    p.setShader(new RadialGradient(x,y,rad*1.58f,new int[]{0x6062e6bd,0x2024a7a0,0x00111111},null,Shader.TileMode.CLAMP));c.drawCircle(x,y,rad*1.58f,p);
    p.setShader(new RadialGradient(x-rad*.3f,y-rad*.52f,rad*1.65f,new int[]{a[2],a[1],a[3],0xff060c13},new float[]{0,.23f,.53f,1},Shader.TileMode.CLAMP));c.drawCircle(x,y,rad,p);p.setShader(null);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,w*.005f));p.setColor(0x809bf8db);c.drawArc(x-rad,y-rad,x+rad,y+rad,198+8*(float)Math.sin(phase),118,false,p);p.setStyle(Paint.Style.FILL);
    c.save();c.rotate(-26+5*(float)Math.sin(phase*.25),x,y);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(w*.009f);p.setShader(new LinearGradient(x-rad,y,x+rad,y,new int[]{0x0033aaaa,a[2],0x0044aaaa},null,Shader.TileMode.CLAMP));c.drawOval(x-rad*1.47f,y-rad*.29f,x+rad*1.47f,y+rad*.29f,p);p.setShader(null);p.setStyle(Paint.Style.FILL);c.restore();
   }else{
    int layers=style==0?5:4;
    for(int j=0;j<layers;j++){float t=phase*.45f+j*.72f;float x=w*(.12f+j*.13f+drift),y=h*(.05f+j*.16f+.035f*(float)Math.sin(t));float k=(float)Math.sin(t)*w*.15f;
     path.reset();path.moveTo(-w*.35f,y-h*.18f);path.cubicTo(x+w*.36f+k,y-h*.14f,x+w*.55f,y+h*.16f,w*1.18f,y+h*.24f);path.cubicTo(x+w*.32f-k,y+h*.37f,x-w*.08f,y+h*.55f,-w*.4f,y+h*.64f);path.close();
     p.setShader(new LinearGradient(x-w*.3f,y,x+w*.55f,y+h*.42f,new int[]{a[0],a[1],a[2],a[3]},new float[]{0,.38f,.52f,1},Shader.TileMode.CLAMP));p.setAlpha(style==0?245:210);c.drawPath(path,p);p.setAlpha(255);p.setShader(null);
     p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,w*.002f));p.setColor(0x55ffffff);c.drawPath(path,p);p.setStyle(Paint.Style.FILL);
    }
   }
   fill(c,new RadialGradient(w*.5f,h*.43f,Math.max(w,h)*.74f,new int[]{0x00000000,dark?0x99000000:0x44000000},null,Shader.TileMode.CLAMP),0,0,w,h);
   if(pulse>.015f){p.setShader(new RadialGradient(tx*w,ty*h,w*(.24f+.20f*(1-pulse)),new int[]{(Math.min(90,(int)(pulse*90))<<24)|0x99ddff,0x0099ddff},null,Shader.TileMode.CLAMP));c.drawRect(0,0,w,h,p);p.setShader(null);}
   c.restore();
  }
 }
 public static class Studio extends Activity {
  SharedPreferences p;Preview preview;TextView status;boolean resumed;
  int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
  void title(LinearLayout l,String s,int size){TextView t=Premium.text(this,s,size);t.setGravity(Gravity.START);t.setPadding(0,dp(10),0,dp(8));l.addView(t);}
  void button(LinearLayout l,String s,Runnable action){Button b=new Button(this);b.setAllCaps(false);b.setText(s);b.setTextColor(0xfff1f4fa);b.setBackground(Premium.bg(this,0xff29313d,18));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(52));lp.setMargins(0,dp(5),0,dp(5));l.addView(b,lp);b.setOnClickListener(v->action.run());}
  void choice(LinearLayout l,String label,String key,String[] names,int def){title(l,label,14);Spinner sp=new Spinner(this);sp.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,names));sp.setSelection(Math.max(0,Math.min(names.length-1,p.getInt(key,def))));l.addView(sp);sp.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(android.widget.AdapterView<?> a){}public void onItemSelected(android.widget.AdapterView<?> a,View v,int pos,long id){p.edit().putInt(key,pos).apply();preview.invalidate();}});}
  void toggle(LinearLayout l,String key,String label,boolean def){Switch sw=new Switch(this);sw.setText(label);sw.setChecked(p.getBoolean(key,def));l.addView(sw);sw.setOnCheckedChangeListener((v,on)->p.edit().putBoolean(key,on).apply());}
  public void onCreate(Bundle state){super.onCreate(state);p=prefs(this);ScrollView sc=new ScrollView(this);sc.setFillViewport(true);sc.setBackgroundColor(0xff111318);LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(20),dp(16),dp(20),dp(26));sc.addView(root);setContentView(sc);
   sc.setOnApplyWindowInsetsListener((v,i)->{if(Build.VERSION.SDK_INT>=30){android.graphics.Insets in=i.getInsets(WindowInsets.Type.systemBars());v.setPadding(in.left,in.top,in.right,in.bottom);}return i;});sc.requestApplyInsets();
   title(root,"Galaxy Wallpaper",30);title(root,"Original animated collection · V9.0",15);
   preview=new Preview();LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(320));root.addView(preview,lp);
   choice(root,"Wallpaper design","theme",NAMES,0);choice(root,"Animation speed","speed",new String[]{"Slow","Balanced","Fast"},1);toggle(root,"dark","Deep dark finish",true);toggle(root,"touch","Touch light effect",true);toggle(root,"smooth","Smooth 30 FPS (more power)",false);
   status=Premium.text(this,"",13);status.setGravity(Gravity.START);root.addView(status);button(root,"Check M07 compatibility",()->check());button(root,"Set live wallpaper",()->applyLive());button(root,"Use still wallpaper instead",()->new AlertDialog.Builder(this).setTitle("Apply still wallpaper?").setMessage("This replaces your current home screen wallpaper with a non-animated image.").setPositiveButton("Apply",(d,w)->applyStill()).setNegativeButton("Cancel",null).show());check();
  }
  void check(){WallpaperManager m=WallpaperManager.getInstance(this);boolean feature=getPackageManager().hasSystemFeature(PackageManager.FEATURE_LIVE_WALLPAPER);status.setText("Live wallpaper feature: "+(feature?"reported available":"not reported")+"\nWallpaper allowed: "+(m.isWallpaperSupported()&&m.isSetWallpaperAllowed()?"yes":"no")+"\nUse Set live wallpaper to test Samsung's system picker.");}
  void applyLive(){WallpaperManager m=WallpaperManager.getInstance(this);if(!m.isWallpaperSupported()||!m.isSetWallpaperAllowed()){status.setText("System does not allow wallpaper changes.");return;}Intent i=new Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,new ComponentName(this,GalaxyWallpaper.class));try{startActivity(i);}catch(RuntimeException e){status.setText("Native live wallpaper picker unavailable on this phone. Preview and still wallpaper remain available.");}}
  void applyStill(){WallpaperManager m=WallpaperManager.getInstance(this);if(!m.isWallpaperSupported()||!m.isSetWallpaperAllowed()){status.setText("Wallpaper changes blocked by system.");return;}int w=Math.min(1080,getResources().getDisplayMetrics().widthPixels),h=Math.max(1,Math.round(w*(float)getResources().getDisplayMetrics().heightPixels/Math.max(1,getResources().getDisplayMetrics().widthPixels)));int selected=theme(p);boolean dark=p.getBoolean("dark",true);status.setText("Applying still wallpaper…");new Thread(()->{Bitmap b=null;try{b=Bitmap.createBitmap(w,Math.min(h,2400),Bitmap.Config.ARGB_8888);new Renderer().draw(new Canvas(b),b.getWidth(),b.getHeight(),selected,1.2f,0,.5f,.5f,0,dark);m.setBitmap(b,null,true,WallpaperManager.FLAG_SYSTEM);runOnUiThread(()->status.setText("Still home wallpaper applied."));}catch(Exception e){runOnUiThread(()->status.setText("Could not set wallpaper: "+e.getClass().getSimpleName()));}finally{if(b!=null)b.recycle();}}).start();}
  protected void onResume(){super.onResume();resumed=true;if(preview!=null)preview.invalidate();}
  protected void onPause(){resumed=false;super.onPause();}
  class Preview extends View{final Renderer renderer=new Renderer();float phase,tx=.5f,ty=.5f,pulse;long last;Preview(){super(Studio.this);setBackgroundColor(Color.BLACK);}protected void onDraw(Canvas c){long now=SystemClock.uptimeMillis();if(last!=0&&resumed)phase+=Math.min(100,now-last)*.001f*speed(p);last=now;renderer.draw(c,getWidth(),getHeight(),theme(p),phase,0,tx,ty,pulse,p.getBoolean("dark",true));pulse*=.90f;if(resumed)postInvalidateDelayed(interval(p));}public boolean onTouchEvent(MotionEvent e){if(e.getActionMasked()==MotionEvent.ACTION_DOWN&&p.getBoolean("touch",true)){tx=e.getX()/Math.max(1,getWidth());ty=e.getY()/Math.max(1,getHeight());pulse=1;invalidate();}return true;}}
 }
}
