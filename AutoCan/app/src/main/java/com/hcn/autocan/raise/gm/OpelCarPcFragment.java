package com.hcn.autocan.raise.gm;

import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.util.ConvertHelper;

/**
 * Created by xieyuguang
 * Date: 2020/3/6
 * Description:
 * 睿志诚欧宝模拟原车面板按键指令
 */
public class OpelCarPcFragment extends BaseFragment implements View.OnTouchListener {

    Button btnNone, btnOk, btnSetti, btnBC, btnLeft, btnRight, btnFMAM, btnCDMP3;

    Decoder_Raise_GM myDecoder;

    @Override
    protected int setLayoutResouceId() {
        myDecoder = (Decoder_Raise_GM) CanApp.GetInstance().getCanService().getBaseDecorder();
        return R.layout.layout_raise_opel_carpc;
    }

    @Override
    protected void initView() {
        btnNone = (Button)findViewById(R.id.opel_none);
        btnNone.setText("NONE");
        btnNone.setOnTouchListener(this);
        btnOk = (Button)findViewById(R.id.opel_ok);
        btnOk.setText("OK");
        btnOk.setOnTouchListener(this);
        btnSetti = (Button)findViewById(R.id.opel_setti);
        btnSetti.setText("SETTI.");
        btnSetti.setOnTouchListener(this);
        btnBC = (Button)findViewById(R.id.opel_bc);
        btnBC.setText("BC");
        btnBC.setOnTouchListener(this);
        btnLeft = (Button)findViewById(R.id.opel_left);
        btnLeft.setText("LEFT");
        btnLeft.setOnTouchListener(this);
        btnRight = (Button)findViewById(R.id.opel_right);
        btnRight.setText("RIGHT");
        btnRight.setOnTouchListener(this);
        btnFMAM = (Button)findViewById(R.id.opel_fmam);
        btnFMAM.setText("FM/AM");
        btnFMAM.setOnTouchListener(this);
        btnCDMP3 =(Button) findViewById(R.id.opel_cdmp3);
        btnCDMP3.setText("CD/MP3");
        btnCDMP3.setOnTouchListener(this);

        findViewById(R.id.opel_1).setOnTouchListener(this);
        findViewById(R.id.opel_2).setOnTouchListener(this);
        findViewById(R.id.opel_3).setOnTouchListener(this);
        findViewById(R.id.opel_4).setOnTouchListener(this);
        findViewById(R.id.opel_5).setOnTouchListener(this);
        findViewById(R.id.opel_6).setOnTouchListener(this);
        findViewById(R.id.opel_7).setOnTouchListener(this);
        findViewById(R.id.opel_8).setOnTouchListener(this);
        findViewById(R.id.opel_9).setOnTouchListener(this);


    }

    @Override
    protected void initData(Bundle arguments) {

    }

    @Override
    public void Refresh(int type, int canID) {

    }

    @Override
    public boolean onTouch(View v, MotionEvent event) {
        switch(v.getId()){
            case R.id.opel_none:
                default:
                data = "C60100";
                break;
            case R.id.opel_ok:
                data = "C60101";
                break;
            case R.id.opel_setti:
                data = "C60102";
                break;
            case R.id.opel_bc:
                data = "C60103";
                break;
            case R.id.opel_left:
                data = "C60104";
                break;
            case R.id.opel_right:
                data = "C60105";
                break;
            case R.id.opel_fmam:
                data = "C60106";
                break;
            case R.id.opel_cdmp3:
                data = "C60107";
                break;
            case R.id.opel_1:
                data = "C60108";
                break;
            case R.id.opel_2:
                data = "C60109";
                break;
            case R.id.opel_3:
                data = "C6010A";
                break;
            case R.id.opel_4:
                data = "C6010B";
                break;
            case R.id.opel_5:
                data = "C6010C";
                break;
            case R.id.opel_6:
                data = "C6010D";
                break;
            case R.id.opel_7:
                data = "C6010E";
                break;
            case R.id.opel_8:
                data = "C6010F";
                break;
            case R.id.opel_9:
                data = "C60110";
                break;
        }
        if (event.getAction() == MotionEvent.ACTION_UP) {
            isRun = false;
        } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
            if(aThread == null) {
                aThread = new MyThread();
                isRun = true;
                aThread.start();
            }
        }
        return false;
    }

    Thread aThread = null;
    String data = "C60100";
    private boolean isRun = false;
    private class MyThread extends Thread{
        @Override
        public void run() {
            super.run();
            while(isRun){
                //按键按下发送指令
                sendStringCmd(data);
                //200ms后再次发送
                try{
                    Thread.sleep(200);
                }catch (Exception e){

                }
            }
            //按键抬起，结束循环，发送一次0x00
            data = "C60100";
            sendStringCmd(data);
            aThread = null;
        }
    }

    public void sendStringCmd(String str) {
        byte [] cmdArr;
        cmdArr= ConvertHelper.hexString2ByteArray(str);
        if(myDecoder!=null) {
            myDecoder.sendCmdToCan(cmdArr,cmdArr.length);
        }
    }

}
