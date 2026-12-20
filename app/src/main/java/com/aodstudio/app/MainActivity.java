package com.aodstudio.app;
import android.app.*;import android.os.*;import android.content.*;import android.widget.*;
public class MainActivity extends Activity {
 public void onCreate(Bundle b){super.onCreate(b); LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(32,48,32,32);l.setBackgroundColor(0xff111318);setContentView(l);
 TextView title=new TextView(this);title.setText("AOD Studio");title.setTextSize(34);title.setTextColor(-1);l.addView(title);
 TextView note=new TextView(this);note.setText("Always On Display • Manual preview\n\nLCD backlight consumes power. This preview does not lock your phone.");note.setTextSize(16);l.addView(note);
 Switch analog=new Switch(this);analog.setText("Analog clock");l.addView(analog); Switch saver=new Switch(this);saver.setText("Battery saver (exit below 20%)");saver.setChecked(true);l.addView(saver);
 TextView label=new TextView(this);label.setText("Brightness");l.addView(label);SeekBar bar=new SeekBar(this);bar.setMax(45);bar.setProgress(3);l.addView(bar);
 Button start=new Button(this);start.setText("Start AOD");l.addView(start);start.setOnClickListener(v->{Intent i=new Intent(this,DisplayActivity.class);i.putExtra("analog",analog.isChecked());i.putExtra("saver",saver.isChecked());i.putExtra("brightness",(bar.getProgress()+5)/100f);startActivity(i);}); }
}