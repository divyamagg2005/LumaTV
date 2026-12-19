package org.cosinus.launchertv.remote;
public class InputFixture extends android.app.Activity {
 android.widget.EditText edit;
 public void onCreate(android.os.Bundle b){
  super.onCreate(b);
  edit=new android.widget.EditText(this);setContentView(edit);edit.requestFocus();
 }
 public boolean dispatchTouchEvent(android.view.MotionEvent e){
  if(e.getAction()==1)android.util.Log.i("LumaFixture","up "+e.getX()+" "+e.getY()+" match="+edit.getText().toString().equals("Luma 42 https://tv.test/a?b=1&x=2"));
  return true;
 }
}