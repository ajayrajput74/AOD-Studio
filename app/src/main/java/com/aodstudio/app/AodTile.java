package com.aodstudio.app;
import android.service.quicksettings.*;import android.content.*;import android.app.*;import android.os.*;import android.provider.Settings;
public class AodTile extends TileService {
 public void onStartListening(){super.onStartListening();refresh();}
 void refresh(){Tile t=getQsTile();if(t!=null){t.setLabel("AOD Studio");t.setState(getSharedPreferences("aod",0).getBoolean("enabled",false)?Tile.STATE_ACTIVE:Tile.STATE_INACTIVE);t.updateTile();}}
 public void onClick(){super.onClick();android.content.SharedPreferences p=getSharedPreferences("aod",0);if(p.getBoolean("enabled",false)){p.edit().putBoolean("enabled",false).apply();stopService(new Intent(this,AodService.class));refresh();return;}Intent i=new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);if(Build.VERSION.SDK_INT>=34)startActivityAndCollapse(PendingIntent.getActivity(this,9,i,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));else startActivityAndCollapse(i);}
}