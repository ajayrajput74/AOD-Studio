package com.aodstudio.app;
import android.content.*;
import android.provider.Settings;
public class BootReceiver extends BroadcastReceiver {
 public void onReceive(Context c,Intent i){
  if(!Intent.ACTION_BOOT_COMPLETED.equals(i.getAction())||!Settings.canDrawOverlays(c))return;
  if(c.getSharedPreferences("aod",0).getBoolean("enabled",false))try{c.startForegroundService(new Intent(c,AodService.class));}catch(RuntimeException e){android.util.Log.w("AOD Studio","AOD boot restore restricted",e);}
  android.content.SharedPreferences p=Premium.prefs(c);
  if(p.getBoolean("restore",false)&&p.getBoolean("running",false))try{c.startForegroundService(new Intent(c,Premium.Overlay.class));}catch(RuntimeException e){android.util.Log.w("AOD Studio","Premium boot restore restricted",e);}
 }
}
