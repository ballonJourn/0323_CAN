
package com.hcn.log;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.util.HCNConstants;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.text.method.ScrollingMovementMethod;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ScrollView;
import android.widget.TextView;

public class CanInfoActivity extends Activity implements OnClickListener {

    private Button openBtn, closeBtn, cleanBtn,logFloatBtn;
    private TextView mInfo; 
    private int mLine = 0;
    private ScrollView srv_log=null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_can_info);
        mInfo = (TextView) findViewById(R.id.caninfotext);
       mInfo.setMovementMethod(ScrollingMovementMethod.getInstance());
        openBtn = (Button) findViewById(R.id.log_open);
        openBtn.setOnClickListener(this);
        closeBtn = (Button) findViewById(R.id.log_close);
        closeBtn.setOnClickListener(this);
        cleanBtn = (Button) findViewById(R.id.log_clean);
        cleanBtn.setOnClickListener(this);
        logFloatBtn=(Button)findViewById(R.id.log_float);
        logFloatBtn.setOnClickListener(this);
        srv_log=(ScrollView)findViewById(R.id.srv_log);
        CanApp.GetInstance().setHanlder(msgHandler);
        srv_log.fullScroll(ScrollView.FOCUS_DOWN);
    }

 
    /**
     * @author C.Wong
     * @date 18-9-21 下午2:38
     * @param mData
     * @return java.lang.String Description:
     **/
    public String logByteToString(byte[] mData, int mlength, String mDirection) {
        if (mData == null)
            return null;
        String mlog = "";
        for (int i = 0; i < mlength; i++) {
            if (i > mData.length - 1)
                break;
            String str2 = Integer.toHexString(0xFF & mData[i]);
            if (str2.length() == 1) {
                str2 = "0" + str2;
            }
            mlog = mlog + "0x" + str2 + " ";
        }
        mlog = mDirection + ":" + mlog;
        return mlog;
    }

    @Override
    protected void onPause() {
    	// TODO Auto-generated method stub
    	super.onPause();
    	Log.i("lhr", "pause");
    }
    String showTest;
   String log_direction;

     Handler  msgHandler = new Handler() {

        @SuppressWarnings("unused")
        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case HCNConstants.UPDATE_CAN_DATA_LOG:
                        if(msg.arg2==HCNConstants.LOG_TYPE_REV){
                            log_direction=" REV ";  //接收
                        }else if(msg.arg2== HCNConstants.LOG_TYPE_SEND){
                            log_direction=" SEND "; //发送
                        }
                	  if (mLine > HCNConstants.MAX_LOG_DATA_LINE) {
                          mLine = 0;
                          showTest = "\n" + mLine++ +log_direction+ logByteToString((byte[])msg.obj, msg.arg1, "");
                      } else {
                          showTest = mInfo.getText().toString();
                          showTest += "\n" + mLine++ +log_direction+ logByteToString((byte[])msg.obj, msg.arg1, "");
                      }
                    mInfo.setText(showTest);
              	  srv_log.fullScroll(ScrollView.FOCUS_DOWN);
                    break;
            }
        }
    };

 @Override
protected void onStop() {
	// TODO Auto-generated method stub
	super.onStop();
	CanApp.log_flag=false;
}
 private CanDataFloatWindowManager mFloatWindowManager = null;  
    @Override
    public void onClick(View mbtn) {
        // TODO Auto-generated method stub
        switch (mbtn.getId()) {
            case R.id.log_open:
            	CanApp.log_flag=true;
                break;
            case R.id.log_close:
            	CanApp.log_flag=false;
                break;
            case R.id.log_clean:
                mInfo.setText("");
                break;
            case R.id.log_float:
            	
            	if (mFloatWindowManager == null) { 
					mFloatWindowManager = CanDataFloatWindowManager.getInstance();
					mFloatWindowManager.init(getApplicationContext()); 
					}   
            		mFloatWindowManager.createFloatScreen(getApplicationContext());
            		finish();
            	break;
            default:
                break;
        }
    }
 
    
    
}
