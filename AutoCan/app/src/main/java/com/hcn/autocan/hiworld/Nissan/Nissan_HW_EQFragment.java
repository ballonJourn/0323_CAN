package com.hcn.autocan.hiworld.Nissan;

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

public class Nissan_HW_EQFragment extends BaseFragment implements View.OnClickListener{
    Nissan_HW_CanData mCanbusData = null;
    private EqBalanceView mBalanceView=null;
    private VerticalSeekBar mTreSeekBar=null;
    private VerticalSeekBar mMidSeekBar=null;
    private VerticalSeekBar mBassSeekBar=null;

    private VerticalSeekBar mSurroundSeekBar = null;
    
    private VerticalSeekBar VolSeekBar =null;
    private VerticalSeekBar SpeedVolSeekBar =null;
    
    private TextView DriverSound=null;
    private TextView BoseCenterPoint=null;

    private Button btn_treb_add, btn_treb_sub, btn_mid_add, btn_mid_sub, btn_bass_add, btn_bass_sub, 
    				btn_balance_left, btn_balance_right, btn_balance_up, btn_balance_down, btn_surround_add,btn_surround_sub;
    
    private Button btn_vol_add, btn_vol_sub;
    private Button btn_speed_vol_add, btn_speed_vol_sub;
    @Override
    protected int setLayoutResouceId() {
        return R.layout.nissan_eq_fragment;
    }

    @Override
    protected void initView() {
        mBalanceView=findViewById(R.id.ToyotaBalance);
        mBalanceView.setmBalanceDepth(11);

        mTreSeekBar=findViewById(R.id.TreSeekBar);
        mTreSeekBar.setMax(10);
        mTreSeekBar.setEnabled(false);
        mMidSeekBar=findViewById(R.id.MidSeekBar);
        mMidSeekBar.setMax(10);
        mMidSeekBar.setEnabled(false);
        mBassSeekBar=findViewById(R.id.BassSeekBar);
        mBassSeekBar.setMax(10);
        mBassSeekBar.setEnabled(false);
        mSurroundSeekBar = findViewById(R.id.SurroundSeekBar);
        mSurroundSeekBar.setMax(10);
        mSurroundSeekBar.setEnabled(false);

        VolSeekBar = findViewById(R.id.VolSeekBar);
        VolSeekBar.setMax(40);
        VolSeekBar.setEnabled(false);
        
        SpeedVolSeekBar = findViewById(R.id.SpeedVolSeekBar);
        SpeedVolSeekBar.setMax(5);
        SpeedVolSeekBar.setEnabled(false);
        
        DriverSound=findViewById(R.id.DriverSound);
        BoseCenterPoint=findViewById(R.id.BoseCenterPoint);
        DriverSound.setOnClickListener(this);
        BoseCenterPoint.setOnClickListener(this);
        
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
		
		btn_speed_vol_add = findViewById(R.id.btn_speed_vol_add);
		btn_speed_vol_add.setOnClickListener(this);
		btn_speed_vol_sub = findViewById(R.id.btn_speed_vol_sub);
		btn_speed_vol_sub.setOnClickListener(this);
        ((TextView)findViewById(R.id.eq_scale5)).setText("5");
        ((TextView)findViewById(R.id.eq_scale0)).setText("0");
        ((TextView)findViewById(R.id.eq_scale_negative5)).setText("-5");
        
        ((TextView)findViewById(R.id.vol_scale0)).setText("0");
        ((TextView)findViewById(R.id.vol_scale20)).setText("20");
        ((TextView)findViewById(R.id.vol_scale40)).setText("40");
        
        ((TextView)findViewById(R.id.speed_vol_scale0)).setText("0");
        ((TextView)findViewById(R.id.speed_vol_scale5)).setText("5");

        if (mActivity.getCanService()!=null) {
            mCanbusData = (Nissan_HW_CanData) mActivity.getCanService().getBaseDecorder().getCanbusData();
//            mBalanceView.setBalanceLevelStatic(mCanbusData.m_bBal, mCanbusData.m_bFad);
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
            mSurroundSeekBar.setProgress(mCanbusData.m_bSurround);
            VolSeekBar.setProgress(mCanbusData.m_bCurrVol);
            SpeedVolSeekBar.setProgress(mCanbusData.m_bCarSpeedVol);
            Drawable tmpDrawable = null;
            if (mCanbusData.m_bDriverSound == 0x01){
                tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_on);
            }else{
                tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_off);
            }
            DriverSound.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpDrawable, null);
            if (mCanbusData.m_bBoseCenterPoint == 0x01){
                tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_on);
            }else{
                tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_off);
            }
            BoseCenterPoint.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpDrawable, null);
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
            mBalanceView.setBalanceLevelStatic( mCanbusData.m_bBal,  mCanbusData.m_bFad);
            updateEQ();
        }
    }

    @Override
    public void onClick(View v) {
    	
        if (mActivity.getCanService()!=null) {
        	switch (v.getId()) {
			case R.id.DriverSound:
			{
				byte[] data = new byte[0x04];
                data[0] = (byte) 0x02;
                data[1] = (byte) 0xAD;
                data[2] = 0x0A;
                if (mCanbusData.m_bDriverSound==0x00) {
                    data[3] = 0x01;
                }else if (mCanbusData.m_bDriverSound==0x01){
                    data[3] = 0x00;
                }
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}
				break;
			case R.id.BoseCenterPoint:
			{

                byte[] data = new byte[0x04];
                data[0] = (byte) 0x02;
                data[1] = (byte) 0xAD;
                data[2] = 0x09;
                if (mCanbusData.m_bBoseCenterPoint==0x00) {
                    data[3] = 0x01;
                }else if (mCanbusData.m_bBoseCenterPoint==0x01){
                    data[3] = 0x00;
                }
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            
			}
				break;
			case R.id.btn_treb_add:
			{
				if(mCanbusData.m_bTre >=10){
					return;
				}
				
				byte[] data = new byte[0x04];
	            data[0] = (byte) 0x02;
	            data[1] = (byte) 0xAD;
	            data[2] = 0x06;
	            data[3] = (byte) (0x01);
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
	            data[3] = (byte) (0xff);
	            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}
				break;
			case R.id.btn_mid_add:
			{
				if(mCanbusData.m_bMid >=10){
					return;
				}
				
				byte[] data = new byte[0x04];
	            data[0] = (byte) 0x02;
	            data[1] = (byte) 0xAD;
	            data[2] = 0x05;
	            data[3] = (byte) (0x01);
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
	            data[3] = (byte) (0xff);
	            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}
			break;
			case R.id.btn_bass_add:
			{
				if(mCanbusData.m_bBass >=10){
					return;
				}
				
				byte[] data = new byte[0x04];
	            data[0] = (byte) 0x02;
	            data[1] = (byte) 0xAD;
	            data[2] = 0x04;
	            data[3] = (byte) (0x01);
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
	            data[3] = (byte) (0xff);
	            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}
			break;
			case R.id.btn_surround_add:
			{
				if(mCanbusData.m_bSurround >= 10){
					return;
				}
				byte[] data = new byte[0x04];
	            data[0] = (byte) 0x02;
	            data[1] = (byte) 0xAD;
	            data[2] = 0x08;
	            data[3] = (byte) (0x01);
	            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}
			break;
			case R.id.btn_surround_sub:
			{
				if(mCanbusData.m_bSurround <= 0){
					return;
				}
				byte[] data = new byte[0x04];
	            data[0] = (byte) 0x02;
	            data[1] = (byte) 0xAD;
	            data[2] = 0x08;
	            data[3] = (byte) (0xff);
	            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}
			break;
			case R.id.btn_balance_left:
			{
				byte[] data = new byte[0x04];
	            data[0] = (byte) 0x02;
	            data[1] = (byte) 0xAD;
	            data[2] = 0x02;
	            data[3] = (byte) (0xff);
	            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}
			break;
			case R.id.btn_balance_up:
			{
				
				byte[] data = new byte[0x04];
	            data[0] = (byte) 0x02;
	            data[1] = (byte) 0xAD;
	            data[2] = 0x03;
	            data[3] = (byte) 0xff;
	            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}
			break;
			case R.id.btn_balance_right:
			{
				
				byte[] data = new byte[0x04];
	            data[0] = (byte) 0x02;
	            data[1] = (byte) 0xAD;
	            data[2] = 0x02;
	            data[3] = (byte) (0x01);
	            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}
			break;
			case R.id.btn_balance_down:
			{
				
				byte[] data = new byte[0x04];
	            data[0] = (byte) 0x02;
	            data[1] = (byte) 0xAD;
	            data[2] = 0x03;
	            data[3] = (byte) (0x01);
	            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}
			break;
			
			case R.id.btn_vol_add:
			{
				byte[] data = new byte[0x04];
				data[0] = (byte) 0x02;
				data[1] = (byte) 0xAD;
				data[2] = 0x01;
				data[3] = (byte) (0x01);
				mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}
			break;
			case R.id.btn_vol_sub:
			{
				byte[] data = new byte[0x04];
				data[0] = (byte) 0x02;
				data[1] = (byte) 0xAD;
				data[2] = 0x01;
				data[3] = (byte) (0xff);
				mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}
			break;
			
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
			default:
				break;
			}
        }
    }
}
