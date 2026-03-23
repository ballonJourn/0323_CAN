package com.hcn.autocan.luzheng.bmw;

import android.media.session.PlaybackState;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.util.ConvertHelper;

/**
 * Created by xieyuguang
 * Date: 2020/1/16
 * Description:
 */
public class LuzhengBmwCDFragment extends BaseFragment implements View.OnClickListener{

    Luzheng_Bmw_Data mCanbusData;
    Button bFM,bAM,bMODE,bPOWER,bBT,bEJECT,bL,bR,bNUM1,bNUM2,bNUM3,bNUM4,bNUM5,bNUM6;
    Button cPLAY,cSTOP,cFF,cFR,cSCAN,cRANDOM,cL,cR,cDISC1,cDISC2,cDISC3,cDISC4,cDISC5,cDISC6;
    TextView playState, currDisc, curSong;

    int mFF=0;
    int mFR=0;

    @Override
    protected int setLayoutResouceId() {
        return R.layout.luzheng_media_fragment;
    }

    @Override
    protected void initView() {

        if(mActivity.getCanService() != null){
            mCanbusData =  (Luzheng_Bmw_Data) mActivity.getCanService().getBaseDecorder().getCanbusData();
        }

        bFM = (Button)findViewById(R.id.luzhengFM);
        bFM.setOnClickListener(this);
        bAM = (Button)findViewById(R.id.luzhengAM);
        bAM.setOnClickListener(this);
        bMODE = (Button)findViewById(R.id.luzhengMODE);
        bMODE.setOnClickListener(this);
        bPOWER = (Button)findViewById(R.id.luzhengPOWER);
        bPOWER.setOnClickListener(this);
        bBT = (Button)findViewById(R.id.luzhengBT);
        bBT.setOnClickListener(this);
        bEJECT = (Button)findViewById(R.id.luzhengEJECT);
        bEJECT.setOnClickListener(this);
        bL = (Button)findViewById(R.id.luzhengL);
        bL.setOnClickListener(this);
        bR = (Button)findViewById(R.id.luzhengR);
        bR.setOnClickListener(this);
        bNUM1 = (Button)findViewById(R.id.luzhengNUM1);
        bNUM1.setOnClickListener(this);
        bNUM2 = (Button)findViewById(R.id.luzhengNUM2);
        bNUM2.setOnClickListener(this);
        bNUM3 = (Button)findViewById(R.id.luzhengNUM3);
        bNUM3.setOnClickListener(this);
        bNUM4 = (Button)findViewById(R.id.luzhengNUM4);
        bNUM4.setOnClickListener(this);
        bNUM5 = (Button)findViewById(R.id.luzhengNUM5);
        bNUM5.setOnClickListener(this);
        bNUM6 =(Button) findViewById(R.id.luzhengNUM6);
        bNUM6.setOnClickListener(this);
        cPLAY = (Button)findViewById(R.id.luzhengPLAY);
        cPLAY.setOnClickListener(this);
        cSTOP = (Button)findViewById(R.id.luzhengSTOP);
        cSTOP.setOnClickListener(this);
        cFF = (Button)findViewById(R.id.luzhengFF);
        cFF.setOnClickListener(this);
        cFR = (Button)findViewById(R.id.luzhengFR);
        cFR.setOnClickListener(this);
        cSCAN = (Button)findViewById(R.id.luzhengSCAN);
        cSCAN.setOnClickListener(this);
        cRANDOM = (Button)findViewById(R.id.luzhengRANDOM);
        cRANDOM.setOnClickListener(this);
        cL = (Button)findViewById(R.id.luzhengCDL);
        cL.setOnClickListener(this);
        cR = (Button)findViewById(R.id.luzhengCDR);
        cR.setOnClickListener(this);
        cDISC1 = (Button)findViewById(R.id.luzhengDISC1);
        cDISC1.setOnClickListener(this);
        cDISC2 =(Button) findViewById(R.id.luzhengDISC2);
        cDISC2.setOnClickListener(this);
        cDISC3 =(Button) findViewById(R.id.luzhengDISC3);
        cDISC3.setOnClickListener(this);
        cDISC4 = (Button)findViewById(R.id.luzhengDISC4);
        cDISC4.setOnClickListener(this);
        cDISC5 = (Button)findViewById(R.id.luzhengDISC5);
        cDISC5.setOnClickListener(this);
        cDISC6 = (Button)findViewById(R.id.luzhengDISC6);
        cDISC6.setOnClickListener(this);

        playState =(TextView) findViewById(R.id.play_state);
        currDisc = (TextView) findViewById(R.id.curr_disc);
        curSong = (TextView) findViewById(R.id.curr_song);
    }

    @Override
    protected void initData(Bundle arguments) {

    }

    @Override
    public void Refresh(int type, int canID) {
        if(type == CanBaseData.CanCDType){
            updateUI();
        }
    }

    private void updateUI(){
        switch(mCanbusData.playState) {
            case 0:
                playState.setText(getString(R.string.stop));
                break;
            case 1:
                playState.setText(getString(R.string.play));
                break;
            case 2:
                playState.setText(getString(R.string.pause));
                break;
            case 3:
                playState.setText(getString(R.string.hw_mzd_conset_loading));
                break;
            case 4:
                playState.setText(getString(R.string.hw_mzd_conset_readdisk));
                break;
        }
        if(mCanbusData.curDisc == 0xFF){
            currDisc.setText("--");
        }else {
            currDisc.setText("" + mCanbusData.curDisc);
        }
        if(mCanbusData.curSong == 0xFF){
            curSong.setText("--");
        }else {
            curSong.setText("" + mCanbusData.curSong);
        }

        if(mCanbusData.mScan == 1){
            cSCAN.setBackgroundResource(R.drawable.air_btn_bg_1);
        }else{
            cSCAN.setBackgroundResource(R.drawable.air_btn_bg);
        }

        if(mCanbusData.mRandom == 1){
            cRANDOM.setBackgroundResource(R.drawable.air_btn_bg_1);
        }else{
            cRANDOM.setBackgroundResource(R.drawable.air_btn_bg);
        }
    }


    @Override
    public void onClick(View v) {
        switch(v.getId()){
            case R.id.luzhengFM:
                sendStringCmd("C9020000");
                break;
            case R.id.luzhengAM:
                sendStringCmd("C9020100");
                break;
            case R.id.luzhengMODE:
                sendStringCmd("C9020300");
                break;
            case R.id.luzhengPOWER:
                sendStringCmd("C9020400");
                break;
            case R.id.luzhengBT:
                sendStringCmd("C9020500");
                break;
            case R.id.luzhengEJECT:
                sendStringCmd("C9020600");
                break;
            case R.id.luzhengL:
                sendStringCmd("C9020700");
                break;
            case R.id.luzhengR:
                sendStringCmd("C9020800");
                break;
            case R.id.luzhengNUM1:
                sendStringCmd("C9020201");
                break;
            case R.id.luzhengNUM2:
                sendStringCmd("C9020202");
                break;
            case R.id.luzhengNUM3:
                sendStringCmd("C9020203");
                break;
            case R.id.luzhengNUM4:
                sendStringCmd("C9020204");
                break;
            case R.id.luzhengNUM5:
                sendStringCmd("C9020205");
                break;
            case R.id.luzhengNUM6:
                sendStringCmd("C9020206");
                break;
            case R.id.luzhengPLAY:
                sendStringCmd("CA020000");
                break;
            case R.id.luzhengSTOP:
                sendStringCmd("CA020100");
                break;
            case R.id.luzhengFF:
                if(mFF == 1) {
                    mFF = 0;
                    sendStringCmd("CA020300");
                    cFF.setBackgroundResource(R.drawable.air_btn_bg);
                }else{
                    mFF = 1;
                    sendStringCmd("CA020301");
                    cFF.setBackgroundResource(R.drawable.air_btn_bg_1);
                }
                break;
            case R.id.luzhengFR:
                if(mFR == 1) {
                    mFR = 0;
                    sendStringCmd("CA020400");
                    cFR.setBackgroundResource(R.drawable.air_btn_bg);
                }else{
                    mFR = 1;
                    sendStringCmd("CA020401");
                    cFR.setBackgroundResource(R.drawable.air_btn_bg_1);
                }
                break;
            case R.id.luzhengSCAN:
                if(mCanbusData.mScan == 1){
                    sendStringCmd("CA020500");
                    cSCAN.setBackgroundResource(R.drawable.air_btn_bg);
                }else{
                    sendStringCmd("CA020501");
                    cSCAN.setBackgroundResource(R.drawable.air_btn_bg_1);
                }
                break;
            case R.id.luzhengRANDOM:
                if(mCanbusData.mRandom == 1){
                    sendStringCmd("CA020600");
                    cRANDOM.setBackgroundResource(R.drawable.air_btn_bg);
                }else{
                    sendStringCmd("CA020601");
                    cRANDOM.setBackgroundResource(R.drawable.air_btn_bg_1);
                }
                break;
            case R.id.luzhengCDL:
                sendStringCmd("CA020700");
                break;
            case R.id.luzhengCDR:
                sendStringCmd("CA020800");
                break;
            case R.id.luzhengDISC1:
                sendStringCmd("CA020201");
                break;
            case R.id.luzhengDISC2:
                sendStringCmd("CA020202");
                break;
            case R.id.luzhengDISC3:
                sendStringCmd("CA020203");
                break;
            case R.id.luzhengDISC4:
                sendStringCmd("CA020204");
                break;
            case R.id.luzhengDISC5:
                sendStringCmd("CA020205");
                break;
            case R.id.luzhengDISC6:
                sendStringCmd("CA020206");
                break;
        }
    }

    public void sendStringCmd(String str){
        byte [] cmdArr=null;
        cmdArr= ConvertHelper.hexString2ByteArray(str);
        if (mActivity.getCanService()!=null) {
            mActivity.getCanService().getBaseDecorder().sendCmdToCan(cmdArr, cmdArr.length);
        }
    }

}
