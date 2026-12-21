package com.aodstudio.app;
import android.content.*;import android.provider.Settings;
public class BootReceiver extends BroadcastReceiver {
 public void onReceive(Context c,Intent i){if(!Intent.ACTION_BOOT_COMPLETED.equals(i.getAction()))return;if(!c.getSharedPreferences("aod",0).getBoolean("enabled",false)||!Settings.canDrawOverlays(c))return;try{c.startForegroundService(new Intent(c,AodService.class));}catch(RuntimeException e){android.util.Log.w("AOD Studio","Boot restore restricted",e);}}
}