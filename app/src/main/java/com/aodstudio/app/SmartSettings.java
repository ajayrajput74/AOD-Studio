package com.aodstudio.app;
import android.content.*;import android.os.*;import java.util.Calendar;
final class SmartSettings {
 static boolean charging(Context c){Intent i=c.registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));return i!=null&&i.getIntExtra(BatteryManager.EXTRA_PLUGGED,0)!=0;}
 static boolean allowed(Context c){SharedPreferences p=c.getSharedPreferences("aod",0);if(p.getBoolean("thermal",true)){Intent battery=c.registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));if(battery!=null&&battery.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,0)>=450)return false;}if(p.getBoolean("chargeOnly",false)&&!charging(c))return false;if(!p.getBoolean("schedule",false))return true;int hour=Calendar.getInstance().get(Calendar.HOUR_OF_DAY),start=p.getInt("startHour",22),end=p.getInt("endHour",7);return start==end||(start<end?hour>=start&&hour<end:hour>=start||hour<end);}
}