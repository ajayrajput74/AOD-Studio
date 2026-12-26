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
 static final String[] NAMES={"Titanium Flow","Galaxy Flow","Cosmic Orbit","Liquid Aurora","S25 Titanium S (inspired)","Imported S-Series image"};
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("galaxy_wallpaper",0);}
 static int theme(SharedPreferences p){return Math.max(0,Math.min(5,p.getInt("theme",0)));}
 static float speed(SharedPreferences p){return new float[]{.35f,.65f,1f}[Math.max(0,Math.min(2,p.getInt("speed",1)))];}
 static java.io.File imported(Context c){return new java.io.File(c.getFilesDir(),"wallpaper_import.jpg");}
 static long interval(SharedPreferences p){return p.getBoolean("smooth",false)?34:67;}
 public Engine onCreateEngine(){return new LiveEngine();}
 class LiveEngine extends Engine {
  final Handler handler=new Handler(Looper.getMainLooper()); final Renderer renderer=new Renderer();
  SharedPreferences p;boolean visible,ready;float phase,offset,touchX=.5f,touchY=.5f,impulse;long last,lastTap;
  final Runnable frame=()->render(true);
  public void onCreate(SurfaceHolder holder){super.onCreate(holder);p=prefs(GalaxyWallpaper.this);setTouchEventsEnabled(true);setOffsetNotificationsEnabled(true);}
  public void onVisibilityChanged(boolean v){visible=v;handler.removeCallbacks(frame);last=0;if(v&&ready)render(true);}
  public void onSurfaceCreated(SurfaceHolder holder){super.onSurfaceCreated(holder);ready=true;last=0;}
  public void onSurfaceChanged(SurfaceHolder holder,int format,int width,int height){super.onSurfaceChanged(holder,format,width,height);ready=true;render(visible);}
  public void onSurfaceRedrawNeeded(SurfaceHolder holder){super.onSurfaceRedrawNeeded(holder);if(ready)render(visible);}
  public void onSurfaceDestroyed(SurfaceHolder holder){ready=false;handler.removeCallbacks(frame);super.onSurfaceDestroyed(holder);}
  public void onDestroy(){ready=false;visible=false;handler.removeCallbacksAndMessages(null);renderer.release();super.onDestroy();}
  public void onOffsetsChanged(float x,float y,float xs,float ys,int xp,int yp){offset=(x-.5f)*.15f;}
  void tap(float x,float y,String source){if(p==null||!p.getBoolean("touch",true)||!ready)return;Rect bounds=getSurfaceHolder().getSurfaceFrame();touchX=Math.max(0,Math.min(1,x/Math.max(1,bounds.width())));touchY=Math.max(0,Math.min(1,y/Math.max(1,bounds.height())));impulse=1;long now=SystemClock.uptimeMillis();if(now-lastTap>140){lastTap=now;if(!isPreview())p.edit().putLong("lastLiveTouch",System.currentTimeMillis()).putString("touchSource",source).apply();}if(visible)render(true);}
  public void onTouchEvent(MotionEvent e){int a=e.getActionMasked();if(a==MotionEvent.ACTION_DOWN||a==MotionEvent.ACTION_UP)tap(e.getX(),e.getY(),"Raw touch");super.onTouchEvent(e);}
  public Bundle onCommand(String action,int x,int y,int z,Bundle extras,boolean resultRequested){if(WallpaperManager.COMMAND_TAP.equals(action)||WallpaperManager.COMMAND_SECONDARY_TAP.equals(action))tap(x,y,"Launcher tap");return super.onCommand(action,x,y,z,extras,resultRequested);}
  void render(boolean repeat){handler.removeCallbacks(frame);if(!ready||p==null)return;long now=SystemClock.uptimeMillis();if(last!=0&&visible)phase+=Math.min(100,now-last)*.001f*speed(p);last=now;Canvas c=null;SurfaceHolder holder=getSurfaceHolder();
   try{if(holder.getSurface().isValid()){try{c=holder.lockHardwareCanvas();}catch(RuntimeException e){c=holder.lockCanvas();}if(c!=null){renderer.loadImport(GalaxyWallpaper.this,p);renderer.draw(c,c.getWidth(),c.getHeight(),theme(p),phase,offset,touchX,touchY,impulse,p.getBoolean("dark",true));}}}
   catch(RuntimeException e){android.util.Log.w("GalaxyWallpaper","Frame unavailable",e);}finally{if(c!=null)try{holder.unlockCanvasAndPost(c);}catch(RuntimeException ignored){}}
   impulse*=p.getBoolean("smooth",false)?.976f:.953f;if(repeat&&visible&&ready)handler.postDelayed(frame,interval(p));
  }
 }
 static class Renderer {
  final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.DITHER_FLAG|Paint.FILTER_BITMAP_FLAG);final Path path=new Path();Bitmap photo;long revision=Long.MIN_VALUE;
  void release(){if(photo!=null){photo.recycle();photo=null;}revision=Long.MIN_VALUE;}
  void loadImport(Context c,SharedPreferences prefs){if(theme(prefs)!=5){if(photo!=null)release();return;}long next=prefs.getLong("importRevision",0);if(revision==next)return;release();revision=next;photo=BitmapFactory.decodeFile(imported(c).getAbsolutePath());}
  final int[][] tones={{0xff121820,0xff6c8295,0xffd3dce2,0xff293a4e},{0xff07152c,0xff1456aa,0xff8bd6ff,0xff373680},{0xff080e19,0xff185e63,0xffb0f6db,0xff143842},{0xff100b28,0xff5836a0,0xff9cd8f5,0xffb74790}};
  void fill(Canvas c,Shader s,float l,float t,float r,float b){p.setShader(s);p.setStyle(Paint.Style.FILL);c.drawRect(l,t,r,b,p);p.setShader(null);}
  void draw(Canvas c,int width,int height,int style,float phase,float offset,float tx,float ty,float pulse,boolean dark){
   if(width<1||height<1)return;float w=width,h=height;int[] a=tones[Math.min(style,3)];float drift=(float)Math.sin(phase*.48)*.10f+offset;
   c.save();c.clipRect(0,0,w,h);c.drawColor(dark?0xff060910:0xff18283f);
   fill(c,new LinearGradient(0,0,w,h,new int[]{dark?0xff05070e:0xff34445b,a[0],a[3]},null,Shader.TileMode.CLAMP),0,0,w,h);
   if(style==5&&photo!=null){
    float scale=Math.max(w/photo.getWidth(),h/photo.getHeight())*(1.045f+.022f*(float)Math.sin(phase*.45f)+.035f*pulse);float bw=photo.getWidth()*scale,bh=photo.getHeight()*scale;float x=(w-bw)*.5f+Math.max(-.015f,Math.min(.015f,offset))*w,y=(h-bh)*.5f;
    p.setColor(Color.WHITE);p.setAlpha(255);p.setShader(null);p.setStyle(Paint.Style.FILL);c.drawBitmap(photo,null,new RectF(x,y,x+bw,y+bh),p);
   }else if(style>=4){
    float x=w*.5f+drift*w*.20f;float k=w*.035f*(float)Math.sin(phase*.5f);
    fill(c,new LinearGradient(0,0,w,h,new int[]{dark?0xff080e1b:0xffb9dbec,0xff284a69,dark?0xff0c1427:0xffe5e9d9},null,Shader.TileMode.CLAMP),0,0,w,h);
    path.reset();path.moveTo(x+w*.72f,-h*.07f);path.cubicTo(x-w*.86f+k,-h*.12f,x-w*.94f,h*.35f,x-w*.10f,h*.47f);path.cubicTo(x+w*.92f+k,h*.60f,x+w*.76f,h*.89f,x-w*.63f,h*1.07f);
    p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeWidth(w*.64f);p.setShader(new LinearGradient(0,0,w,h,new int[]{0xff111d36,0xff6b9bbb,0xffc1deea,0xff42688a,0xff12253e},new float[]{0,.24f,.43f,.66f,1},Shader.TileMode.CLAMP));c.drawPath(path,p);
    p.setStrokeWidth(w*.43f);p.setShader(new LinearGradient(w,0,0,h,new int[]{0xffb2d4e9,0xff446d97,0xff122947,0xff8ebcd8},null,Shader.TileMode.CLAMP));c.drawPath(path,p);p.setShader(null);p.setStyle(Paint.Style.FILL);
   }else if(style==2){float x=w*(.52f+drift),y=h*(.47f+.035f*(float)Math.cos(phase*.65)),rad=Math.min(w,h)*.51f;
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
   if(style!=5||photo==null)fill(c,new RadialGradient(w*.5f,h*.43f,Math.max(w,h)*.74f,new int[]{0x00000000,dark?0x99000000:0x44000000},null,Shader.TileMode.CLAMP),0,0,w,h);
   if(pulse>.025f){float x=tx*w,y=ty*h,rad=w*(.10f+.72f*(1-pulse));p.setStyle(Paint.Style.FILL);p.setShader(new RadialGradient(x,y,Math.max(1,rad),new int[]{(Math.min(170,(int)(pulse*170))<<24)|0xb3e8ff,0x0099ddff},null,Shader.TileMode.CLAMP));c.drawRect(0,0,w,h,p);p.setShader(null);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(2,w*.009f));p.setColor((Math.min(220,(int)(pulse*220))<<24)|0xc4edff);c.drawCircle(x,y,rad,p);p.setStyle(Paint.Style.FILL);}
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
   title(root,"Galaxy Wallpaper",30);title(root,"S-Series live collection · V9.1",15);
   preview=new Preview();LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(320));root.addView(preview,lp);
   choice(root,"Wallpaper design","theme",NAMES,0);choice(root,"Animation speed","speed",new String[]{"Slow","Balanced","Fast"},1);toggle(root,"dark","Deep dark finish",true);toggle(root,"touch","Touch ripple + depth response",true);button(root,"Import original S-Series wallpaper image",()->pickImage());toggle(root,"smooth","Smooth 30 FPS (more power)",false);
   status=Premium.text(this,"",13);status.setGravity(Gravity.START);root.addView(status);button(root,"Check M07 compatibility / touch diagnostics",()->check());button(root,"Reset touch diagnostic",()->{p.edit().remove("lastLiveTouch").remove("touchSource").apply();check();});button(root,"Set live wallpaper",()->applyLive());button(root,"Use still wallpaper instead",()->new AlertDialog.Builder(this).setTitle("Apply still wallpaper?").setMessage("This replaces your current home screen wallpaper with a non-animated image.").setPositiveButton("Apply",(d,w)->applyStill()).setNegativeButton("Cancel",null).show());check();
  }
  void pickImage(){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*");try{startActivityForResult(i,81);}catch(RuntimeException e){status.setText("Image picker unavailable.");}}
  protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request!=81||result!=RESULT_OK||data==null||data.getData()==null)return;android.net.Uri uri=data.getData();status.setText("Importing image…");new Thread(()->{Bitmap b=null;android.util.AtomicFile file=new android.util.AtomicFile(imported(this));java.io.FileOutputStream out=null;try{BitmapFactory.Options options=new BitmapFactory.Options();options.inJustDecodeBounds=true;try(java.io.InputStream in=getContentResolver().openInputStream(uri)){BitmapFactory.decodeStream(in,null,options);}if(options.outWidth<1||options.outHeight<1)throw new java.io.IOException("Invalid image");options.inSampleSize=1;while(Math.max(options.outWidth,options.outHeight)/options.inSampleSize>2560)options.inSampleSize*=2;options.inJustDecodeBounds=false;try(java.io.InputStream in=getContentResolver().openInputStream(uri)){b=BitmapFactory.decodeStream(in,null,options);}if(b==null)throw new java.io.IOException("Cannot decode");out=file.startWrite();if(!b.compress(Bitmap.CompressFormat.JPEG,94,out))throw new java.io.IOException("Cannot save");file.finishWrite(out);out=null;p.edit().putLong("importRevision",System.currentTimeMillis()).putInt("theme",5).apply();runOnUiThread(()->{if(!isFinishing())recreate();});}catch(Exception e){if(out!=null)file.failWrite(out);runOnUiThread(()->status.setText("Import failed: "+e.getClass().getSimpleName()));}finally{if(b!=null)b.recycle();}}).start();}
  void check(){WallpaperManager m=WallpaperManager.getInstance(this);boolean feature=getPackageManager().hasSystemFeature(PackageManager.FEATURE_LIVE_WALLPAPER);status.setText("Live wallpaper feature: "+(feature?"reported available":"not reported")+"\nWallpaper allowed: "+(m.isWallpaperSupported()&&m.isSetWallpaperAllowed()?"yes":"no")+"\nLast wallpaper touch: "+(p.getLong("lastLiveTouch",0)==0?"None received":p.getString("touchSource","")+" at "+android.text.format.DateFormat.getTimeFormat(this).format(new java.util.Date(p.getLong("lastLiveTouch",0))))+"\nTap an empty home-screen area, then return and check.");}
  void applyLive(){WallpaperManager m=WallpaperManager.getInstance(this);if(!m.isWallpaperSupported()||!m.isSetWallpaperAllowed()){status.setText("System does not allow wallpaper changes.");return;}Intent i=new Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,new ComponentName(this,GalaxyWallpaper.class));try{startActivity(i);}catch(RuntimeException e){status.setText("Native live wallpaper picker unavailable on this phone. Preview and still wallpaper remain available.");}}
  void applyStill(){WallpaperManager m=WallpaperManager.getInstance(this);if(!m.isWallpaperSupported()||!m.isSetWallpaperAllowed()){status.setText("Wallpaper changes blocked by system.");return;}int w=Math.min(1080,getResources().getDisplayMetrics().widthPixels),h=Math.max(1,Math.round(w*(float)getResources().getDisplayMetrics().heightPixels/Math.max(1,getResources().getDisplayMetrics().widthPixels)));int selected=theme(p);boolean dark=p.getBoolean("dark",true);status.setText("Applying still wallpaper…");new Thread(()->{Bitmap b=null;try{b=Bitmap.createBitmap(w,Math.min(h,2400),Bitmap.Config.ARGB_8888);Renderer renderer=new Renderer();renderer.loadImport(this,p);try{renderer.draw(new Canvas(b),b.getWidth(),b.getHeight(),selected,1.2f,0,.5f,.5f,0,dark);}finally{renderer.release();}m.setBitmap(b,null,true,WallpaperManager.FLAG_SYSTEM);runOnUiThread(()->status.setText("Still home wallpaper applied."));}catch(Exception e){runOnUiThread(()->status.setText("Could not set wallpaper: "+e.getClass().getSimpleName()));}finally{if(b!=null)b.recycle();}}).start();}
  protected void onResume(){super.onResume();resumed=true;if(preview!=null)preview.invalidate();}
  protected void onPause(){resumed=false;super.onPause();}
  protected void onDestroy(){if(preview!=null)preview.renderer.release();super.onDestroy();}
  class Preview extends View{final Renderer renderer=new Renderer();float phase,tx=.5f,ty=.5f,pulse;long last;Preview(){super(Studio.this);setBackgroundColor(Color.BLACK);}protected void onDraw(Canvas c){long now=SystemClock.uptimeMillis();if(last!=0&&resumed)phase+=Math.min(100,now-last)*.001f*speed(p);last=now;renderer.loadImport(Studio.this,p);renderer.draw(c,getWidth(),getHeight(),theme(p),phase,0,tx,ty,pulse,p.getBoolean("dark",true));pulse*=p.getBoolean("smooth",false)?.976f:.953f;if(resumed)postInvalidateDelayed(interval(p));}public boolean onTouchEvent(MotionEvent e){if(e.getActionMasked()==MotionEvent.ACTION_DOWN&&p.getBoolean("touch",true)){tx=e.getX()/Math.max(1,getWidth());ty=e.getY()/Math.max(1,getHeight());pulse=1;invalidate();}return true;}}
 }
}
