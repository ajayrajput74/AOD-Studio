package com.aodstudio.app;
import android.service.notification.*;
import android.app.Notification;
import android.graphics.drawable.Drawable;
import java.util.*;
public class AodNotifications extends NotificationListenerService {
 private static volatile AodNotifications instance;
 public void onListenerConnected(){super.onListenerConnected();instance=this;}
 public void onListenerDisconnected(){instance=null;super.onListenerDisconnected();}
 public void onDestroy(){instance=null;super.onDestroy();}
 public static java.util.List<Drawable> icons(){
  java.util.List<Drawable> out=new ArrayList<>(); AodNotifications service=instance;if(service==null||!service.getSharedPreferences("aod",0).getBoolean("notifications",false))return out;
  try{StatusBarNotification[] active=service.getActiveNotifications();if(active==null)return out;Set<String> seen=new HashSet<>();
  for(StatusBarNotification n:active){if(out.size()>=5)break;if(n.getPackageName().equals(service.getPackageName())||n.isOngoing()||!seen.add(n.getPackageName()))continue;Notification notification=n.getNotification();if(notification.visibility==Notification.VISIBILITY_SECRET||notification.getSmallIcon()==null)continue;try{Drawable d=notification.getSmallIcon().loadDrawable(service);if(d!=null)out.add(d.mutate());}catch(RuntimeException ignored){}}
  }catch(RuntimeException ignored){}return out;
 }
}