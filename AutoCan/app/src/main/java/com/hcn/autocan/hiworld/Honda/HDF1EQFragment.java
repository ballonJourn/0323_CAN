package com.hcn.autocan.hiworld.Honda;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.hcn.autocan.View.EqBalanceView;
import com.hcn.autocan.View.VerticalSeekBar;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class HDF1EQFragment extends BaseFragment implements View.OnClickListener{
    CanbusData_HDF1 mCanbusData = null;
    private EqBalanceView mBalanceView=null;
    private VerticalSeekBar mTreSeekBar=null;
    private VerticalSeekBar mMidSeekBar=null;
    private VerticalSeekBar mBassSeekBar=null;

    private VerticalSeekBar mSurroundSeekBar = null;
    
    private VerticalSeekBar VolSeekBar =null;
//    private VerticalSeekBar SpeedVolSeekBar =null;
    
    private TextView Surround=null;
    private TextView SpeedVolumeValue = null;
//    private TextView BoseCenterPoint=null;

    private Button btn_treb_add, btn_treb_sub, btn_mid_add, btn_mid_sub, btn_bass_add, btn_bass_sub, 
                    btn_balance_left, btn_balance_right, btn_balance_up, btn_balance_down, btn_surround_add,btn_surround_sub;
    
    private Button btn_vol_add, btn_vol_sub;
    private Button btn_speed_vol_add, btn_speed_vol_sub;
    @Override
    protected int setLayoutResouceId() {
        return R.layout.hdf1_eq_layout;
    }

    @Override
    protected void initView() {
        mBalanceView=findViewById(R.id.ToyotaBalance);
        mBalanceView.setmBalanceDepth(19);
//        mBalanceView.monitorThreadStart();

        mTreSeekBar=findViewById(R.id.TreSeekBar);
        mTreSeekBar.setEnabled(false);
        mTreSeekBar.setMax(12);
        mMidSeekBar=findViewById(R.id.MidSeekBar);
        mMidSeekBar.setEnabled(false);
        mMidSeekBar.setMax(12);
        mBassSeekBar=findViewById(R.id.BassSeekBar);
        mBassSeekBar.setEnabled(false);
        mBassSeekBar.setMax(12);
        mSurroundSeekBar = findViewById(R.id.SurroundSeekBar);
        mSurroundSeekBar.setEnabled(false);
        mSurroundSeekBar.setMax(12);

        VolSeekBar = findViewById(R.id.VolSeekBar);
        VolSeekBar.setEnabled(false);
        VolSeekBar.setMax(40);
        
//        SpeedVolSeekBar = findViewById(R.id.SpeedVolSeekBar);
//        SpeedVolSeekBar.setMax(5);
        
        Surround=findViewById(R.id.Surround);
        SpeedVolumeValue = findViewById(R.id.SpeedVolumeValue);
//        BoseCenterPoint=findViewById(R.id.BoseCenterPoint);
        Surround.setOnClickListener(this);
        SpeedVolumeValue.setOnClickListener(this);
//        BoseCenterPoint.setOnClickListener(this);
        
        btn_treb_add = findViewById(R.id.btn_treb_add);
        btn_treb_add.setOnClickListener(this);
        btn_treb_sub = findViewById(R.id.btn_treb_sub);
        btn_treb_sub.setOnClickListener(this);
        btn_mid_add = findViewById(R.id.btn_mid_add);
        btn_mid_add.setOnClickListener(this);
        btn_mid_sub = findViewById(R.id.btn_mid_sub);
        btn_mid_sub.setOnClickListener(this);
        btn_bass_add = findViewById(R.id.btn_bass_add);
        btn_bass_add.setOnClickListener(this);
        btn_bass_sub = findViewById(R.id.btn_bass_sub); 
        btn_bass_sub.setOnClickListener(this);
        btn_balance_left = findViewById(R.id.btn_balance_left);
        btn_balance_left.setOnClickListener(this);
        btn_balance_right = findViewById(R.id.btn_balance_right);
        btn_balance_right.setOnClickListener(this);
        btn_balance_up = findViewById(R.id.btn_balance_up);
        btn_balance_up.setOnClickListener(this);
        btn_balance_down = findViewById(R.id.btn_balance_down);
        btn_balance_down.setOnClickListener(this);
        btn_surround_add = findViewById(R.id.btn_surround_add);
        btn_surround_add.setOnClickListener(this);
        btn_surround_sub = findViewById(R.id.btn_surround_sub);
        btn_surround_sub.setOnClickListener(this);
        
        btn_vol_add = findViewById(R.id.btn_vol_add);
        btn_vol_add.setOnClickListener(this);
        btn_vol_sub = findViewById(R.id.btn_vol_sub);
        btn_vol_sub.setOnClickListener(this);
        
//        btn_speed_vol_add = findViewById(R.id.btn_speed_vol_add);
//        btn_speed_vol_add.setOnClickListener(this);
//        btn_speed_vol_sub = findViewById(R.id.btn_speed_vol_sub);
//        btn_speed_vol_sub.setOnClickListener(this);
        ((TextView)findViewById(R.id.eq_scale5)).setText("12");
        ((TextView)findViewById(R.id.eq_scale0)).setText("6");
        ((TextView)findViewById(R.id.eq_scale_negative5)).setText("0");
        
        ((TextView)findViewById(R.id.vol_scale0)).setText("0");
        ((TextView)findViewById(R.id.vol_scale20)).setText("20");
        ((TextView)findViewById(R.id.vol_scale40)).setText("40");
        
//        ((TextView)findViewById(R.id.speed_vol_scale0)).setText("0");
//        ((TextView)findViewById(R.id.speed_vol_scale5)).setText("5");

        if (mActivity.getCanService()!=null) {
            mCanbusData = (CanbusData_HDF1) mActivity.getCanService().getBaseDecorder().getCanbusData();
            mBalanceView.setBalanceLevelStatic(mCanbusData.m_bBal, mCanbusData.m_bFad);
            updateEQ();
        }
    }

    @Override
    protected void initData(Bundle arguments) {

    }

    public void updateEQ(){
        if (mActivity.getCanService()!=null) {
            mTreSeekBar.setProgress(mCanbusData.m_bTre);
            mMidSeekBar.setProgress(mCanbusData.m_bMid);
            mBassSeekBar.setProgress(mCanbusData.m_bBass);
            mSurroundSeekBar.setProgress(mCanbusData.m_bmegabass);
            VolSeekBar.setProgress(mCanbusData.m_bCurrVol);
            switch(mCanbusData.m_bCarSpeedVol){
                case 0x00:
                    SpeedVolumeValue.setText(getResources().getString(R.string.HDF1_OFF));
                    break;
                case 0x01:
                    SpeedVolumeValue.setText(getResources().getString(R.string.HDF1_low));
                    break;
                case 0x02:
                    SpeedVolumeValue.setText(getResources().getString(R.string.HDF1_medium));
                    break;
                case 0x03:
                    SpeedVolumeValue.setText(getResources().getString(R.string.HDF1_high));
                    break;
            }
            
//            SpeedVolSeekBar.setProgress(mCanbusData.m_bCarSpeedVol);
            Drawable tmpDrawable = null;
            if (mCanbusData.m_bSoundSwitch == 0x01){
                tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_on);
            }else{
                tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_off);
            }
            Surround.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpDrawable, null);
            /*
            if (mCanbusData.m_bBoseCenterPoint == 0x01){
                tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_on);
            }else{
                tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_off);
            }
            BoseCenterPoint.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpDrawable, null);
            */
            mBalanceView.setBalanceLevelStatic( mCanbusData.m_bBal,  mCanbusData.m_bFad);
            
        }
    }

    @Override
    public void Refresh(int type, int canID) {
        if (CanBaseData.CanEQType==type){
            updateEQ();
        }
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (hidden){
            mBalanceView.monitorThreadStop();
        }else{
//            mBalanceView.monitorThreadStart();
            mBalanceView.setBalanceLevel( mCanbusData.m_bBal,  mCanbusData.m_bFad);
            updateEQ();
        }
    }

    @Override
    public void onClick(View v) {
        
        if (mActivity.getCanService()!=null) {
            switch (v.getId()) {
            case R.id.Surround:
            {
                byte[] data = new byte[0x04];
                data[0] = (byte) 0x02;
                data[1] = (byte) 0xAD;
                data[2] = 0x08;
                if(mCanbusData.m_bSoundSwitch ==0)
                     data[3] = 1;
                else data[3]=0;
                
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            }
                break;
                /*
            case R.id.BoseCenterPoint:
            {

                byte[] data = new byte[0x04];
                data[0] = (byte) 0x02;
                data[1] = (byte) 0xAD;
                data[2] = 0x09;
                if (mCanbusData.m_bSoundSwitch==0x00) {
                    data[3] = 0x01;
                }else if (mCanbusData.m_bAsl==0x01){
                    data[3] = 0x00;
                }
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            
            }
                break;
                */
            case R.id.btn_treb_add:
            {
                if(mCanbusData.m_bTre >=12){
                    return;
                }
                
                byte[] data = new byte[0x04];
                data[0] = (byte) 0x02;
                data[1] = (byte) 0xAD;
                data[2] = 0x06;
                data[3] = (byte) (mCanbusData.m_bTre+1);
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
              
            }
                break;
            case R.id.btn_treb_sub:
            {
                if(mCanbusData.m_bTre <= 0){
                    return;
                }
                byte[] data = new byte[0x04];
                data[0] = (byte) 0x02;
                data[1] = (byte) 0xAD;
                data[2] = 0x06;
                data[3] = (byte) (mCanbusData.m_bTre-1);
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            }
                break;
            case R.id.btn_mid_add:
            {
                if(mCanbusData.m_bMid >=12){
                    return;
                }
                
                byte[] data = new byte[0x04];
                data[0] = (byte) 0x02;
                data[1] = (byte) 0xAD;
                data[2] = 0x05;
                data[3] = (byte) (mCanbusData.m_bMid+1);
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            }
            break;
            case R.id.btn_mid_sub:
            {
                if(mCanbusData.m_bMid <= 0){
                    return;
                }
                byte[] data = new byte[0x04];
                data[0] = (byte) 0x02;
                data[1] = (byte) 0xAD;
                data[2] = 0x05;
                data[3] = (byte) (mCanbusData.m_bMid-1);
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            }
            break;
            case R.id.btn_bass_add:
            {
                if(mCanbusData.m_bBass >=12){
                    return;
                }
                
                byte[] data = new byte[0x04];
                data[0] = (byte) 0x02;
                data[1] = (byte) 0xAD;
                data[2] = 0x04;
                data[3] = (byte) (mCanbusData.m_bBass+1);
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            }
            break;
            case R.id.btn_bass_sub:
            {
                if(mCanbusData.m_bBass <= 0){
                    return;
                }
                byte[] data = new byte[0x04];
                data[0] = (byte) 0x02;
                data[1] = (byte) 0xAD;
                data[2] = 0x04;
                data[3] = (byte) (mCanbusData.m_bBass-1);
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            }
            break;
            case R.id.btn_surround_add://实际是MegaBass
            {
                if(mCanbusData.m_bmegabass >= 12){
                    return;
                }
                byte[] data = new byte[0x04];
                data[0] = (byte) 0x02;
                data[1] = (byte) 0xAD;
                data[2] = 0x0A;
                data[3] = (byte) (mCanbusData.m_bmegabass+1);
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            }
            break;
            case R.id.btn_surround_sub://实际是MegaBass
            {
                if(mCanbusData.m_bmegabass <= 0){
                    return;
                }
                byte[] data = new byte[0x04];
                data[0] = (byte) 0x02;
                data[1] = (byte) 0xAD;
                data[2] = 0x0A;
                data[3] = (byte) (mCanbusData.m_bmegabass-1);
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            }
            break;
            case R.id.btn_balance_left:
            {
                if(mCanbusData.m_bBal <=0x00){
                    return;
                }
                byte[] data = new byte[0x04];
                data[0] = (byte) 0x02;
                data[1] = (byte) 0xAD;
                data[2] = 0x02;
                data[3] = (byte) (mCanbusData.m_bBal - 1);
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            }
            break;
            case R.id.btn_balance_up://fade
            {
                if(mCanbusData.m_bFad <=0x00){
                    return;
                }
                byte[] data = new byte[0x04];
                data[0] = (byte) 0x02;
                data[1] = (byte) 0xAD;
                data[2] = 0x03;
                data[3] = (byte) (byte) (mCanbusData.m_bFad - 1);
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            }
            break;
            case R.id.btn_balance_right:
            {
                if(mCanbusData.m_bBal >= 0x12){
                    return;
                }
                byte[] data = new byte[0x04];
                data[0] = (byte) 0x02;
                data[1] = (byte) 0xAD;
                data[2] = 0x02;
                data[3] = (byte) (byte) (mCanbusData.m_bBal + 1);
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            }
            break;
            case R.id.btn_balance_down://fade
            {
                if(mCanbusData.m_bFad >= 0x12){
                    return;
                }
                byte[] data = new byte[0x04];
                data[0] = (byte) 0x02;
                data[1] = (byte) 0xAD;
                data[2] = 0x03;
                data[3] = (byte) (byte) (mCanbusData.m_bFad + 1);
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            }
            break;
            
            case R.id.btn_vol_add:
            {
                if(mCanbusData.m_bCurrVol >= 40){
                    return;
                }
                byte[] data = new byte[0x04];
                data[0] = (byte) 0x02;
                data[1] = (byte) 0xAD;
                data[2] = 0x01;
                data[3] = 0x01;
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            }
            break;
            case R.id.btn_vol_sub:
            {
                if(mCanbusData.m_bCurrVol<=0){
                    return;
                }
                byte[] data = new byte[0x04];
                data[0] = (byte) 0x02;
                data[1] = (byte) 0xAD;
                data[2] = 0x01;
                data[3] = (byte) 0xFF;
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            }
            break;
            case R.id.SpeedVolumeValue:
                byte[] data = new byte[0x04];
                data[0] = (byte) 0x02;
                data[1] = (byte) 0xAD;
                data[2] = 0x07;
                if(mCanbusData.m_bCarSpeedVol <= 2){
                    data[3] = (byte) (mCanbusData.m_bCarSpeedVol +1);
                }else{
                    data[3] = (byte) 0;
                }
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                break;
            /*
            case R.id.btn_speed_vol_add:
            {
                byte[] data = new byte[0x04];
                data[0] = (byte) 0x02;
                data[1] = (byte) 0xAD;
                data[2] = 0x07;
                data[3] = (byte) (0x01);
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            }
            break;
            case R.id.btn_speed_vol_sub:
            {
                byte[] data = new byte[0x04];
                data[0] = (byte) 0x02;
                data[1] = (byte) 0xAD;
                data[2] = 0x07;
                data[3] = (byte) (0xff);
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            }
            break;
            */
            default:
                break;
            }
        }
    }
}
