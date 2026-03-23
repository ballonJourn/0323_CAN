package com.hcn.autocan.dogen.gm;

import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class DogenGMOnStarFrag extends BaseFragment implements OnClickListener{

    DogenGMCanData mCanbusData = null;
    
    TextView textCallNum, textOnStarState = null;
    Button btn0, btn1, btn2, btn3, btn4, btn5, btn6, btn7, btn8, btn9, btnJing, btnMi, btnDial, btnHang, btnDel;
    
    int[] text = new int[20];
    
    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.dogen_gm_onstar;
    }

    @Override
    public void onResume() {
        // TODO Auto-generated method stub
        super.onResume();
      //发送开启安吉星给Can
        byte[] data = new byte[3];
        data[0] = (byte) 0x85;
        data[1] = (byte) 0x01;
        data[2] = (byte) 0x01;
        mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
    }
    
    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        if(mActivity.getCanService() != null){
            mCanbusData = (DogenGMCanData) mActivity.getCanService().getBaseDecorder().getCanbusData();
        }

        textCallNum = findViewById(R.id.text_CallNum);
        textOnStarState = findViewById(R.id.text_OnstarState);
        
        btnDial = findViewById(R.id.btn_keyDial);
        btnDial.setOnClickListener(this);
        btnHang = findViewById(R.id.btn_keyHang);
        btnHang.setOnClickListener(this);
        btn0 = findViewById(R.id.btn_key0);
        btn0.setOnClickListener(this);
        btn1 = findViewById(R.id.btn_key1);
        btn1.setOnClickListener(this);
        btn2 = findViewById(R.id.btn_key2);
        btn2.setOnClickListener(this);
        btn3 = findViewById(R.id.btn_key3);
        btn3.setOnClickListener(this);
        btn4 = findViewById(R.id.btn_key4);
        btn4.setOnClickListener(this);
        btn5 = findViewById(R.id.btn_key5);
        btn5.setOnClickListener(this);
        btn6 = findViewById(R.id.btn_key6);
        btn6.setOnClickListener(this);
        btn7 = findViewById(R.id.btn_key7);
        btn7.setOnClickListener(this);
        btn8 = findViewById(R.id.btn_key8);
        btn8.setOnClickListener(this);
        btn9 = findViewById(R.id.btn_key9);
        btn9.setOnClickListener(this);
        btnJing = findViewById(R.id.btn_keya);
        btnJing.setOnClickListener(this);
        btnMi = findViewById(R.id.btn_keyb);
        btnMi.setOnClickListener(this);
        btnDel = findViewById(R.id.btn_keyDel);
        btnDel.setOnClickListener(this);
        
        for(int i = 0; i<20; i++){
            text[i] = 15;
        }
        
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub
        
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        if(type == CanBaseData.CanOnStar){
            textOnStarState.setText("");
            textOnStarState.setText(getOnStarState(mCanbusData.mOnStarState));
            textCallNum.setText("");
            textCallNum.setText(mCanbusData.mOnStarTelNum);
        }
    }
    
    @Override
    public void onStop() {
        // TODO Auto-generated method stub
        super.onStop();
        //发送关闭安吉星给Can
        byte[] data = new byte[3];
        data[0] = (byte) 0x85;
        data[1] = (byte) 0x01;
        data[2] = (byte) 0x00;
        mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
    }

    private String getOnStarState(int data){
        String result = "";
        if(data == 0) result = getString(R.string.djgm_onstar_off);
        else if(data == 1) result = getString(R.string.djgm_onstar_on);
        else if(data == 2) result = getString(R.string.djgm_onstar_ringing);
        else if(data == 3) result = getString(R.string.djgm_onstar_dialing);
        else if(data == 4) result = getString(R.string.djgm_onstar_incall);
        return result;
    }

    private boolean isNeedSend = false;
    @Override
    public void onClick(View view) {
        // TODO Auto-generated method stub
      
            byte[] data = new byte[3];
            data[0] = (byte) 0x85;
            data[1] = (byte) 0x01;
            switch(view.getId()){
                case R.id.btn_key0:
                    data[2] = (byte) 0xF0;
                    addText(0);
                    break;
                case R.id.btn_key1:
                    data[2] = (byte) 0xF1;
                    addText(1);
                    break;
                case R.id.btn_key2:
                    data[2] = (byte) 0xF2;
                    addText(2);
                    break;
                case R.id.btn_key3:
                    data[2] = (byte) 0xF3;
                    addText(3);
                    break;
                case R.id.btn_key4:
                    data[2] = (byte) 0xF4;
                    addText(4);
                    break;
                case R.id.btn_key5:
                    data[2] = (byte) 0xF5;
                    addText(5);
                    break;
                case R.id.btn_key6:
                    data[2] = (byte) 0xF6;
                    addText(6);
                    break;
                case R.id.btn_key7:
                    data[2] = (byte) 0xF7;
                    addText(7);
                    break;
                case R.id.btn_key8:
                    data[2] = (byte) 0xF8;
                    addText(8);
                    break;
                case R.id.btn_key9:
                    data[2] = (byte) 0xF9;
                    addText(9);
                    break;
                case R.id.btn_keya://#
                    data[2] = (byte) 0xFA;
                    addText(10);
                    break;
                case R.id.btn_keyb://*
                    data[2] = (byte) 0xFB;
                    addText(11);
                    break;
                case R.id.btn_keyDial:
                    if(mCanbusData.mOnStarState == 2)
                        data[2] = (byte) 0x02;
                    else {
                        data[2] = (byte) 0xFF;
                        isNeedSend = true;
                    }
                    break;
                case R.id.btn_keyHang:
                    data[2] = (byte) 0x03;
                    clearText();
                    break;
                case R.id.btn_keyDel:
                    backText();
                    data[2] = (byte) 0xFF;
                    break;
            }
            if(isNeedSend)
                sendNum();
            else
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            showText();
    }

    private void addText( int data){
        if(data < 0 || data >11) return;
        
        int i = 19;
        for( ; i >=0; i--){
            if(text[i] != 15)
                break;
        }
        if( i == 19) return;
         text[i+1]  = data;
    }
    
    private void clearText(){
        for(int i = 0; i<20; i++){
            text[i] = 15;
        }
    }
    
    private void backText(){
        int i = 19;
        for(; i>=0; i--){
            if(text[i] != 15)
                break;
        }
        if(i >= 0 )
            text[i] = 15;
    }
    
    private void showText(){
        String s = "";
        for(int i = 0; i<20; i++){
            if( text[i] == 15) ;
            else if( text[i] == 10 )
                s+="*";
            else if( text[i] == 11 )
                s+="#";
            else
                s+=text[i];
        }
        textCallNum.setText(s);
    }
    
    private void sendNum(){
        byte[] data = new byte[12];
        data[0] = (byte) 0x86;
        data[1] = (byte) 0x0A;
        data[2] = (byte) (text[0]*16 + text[1]);
        data[3] = (byte) (text[2]*16 + text[3]);
        data[4] = (byte) (text[4]*16 + text[5]);
        data[5] = (byte) (text[6]*16 + text[7]);
        data[6] = (byte) (text[8]*16 + text[9]);
        data[7] = (byte) (text[10]*16 + text[11]);
        data[8] = (byte) (text[12]*16 + text[13]);
        data[9] = (byte) (text[14]*16 + text[15]);
        data[10] = (byte) (text[16]*16 + text[17]);
        data[11] = (byte) (text[18]*16 + text[19]);
        mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
        isNeedSend = false;
    }

    
}
