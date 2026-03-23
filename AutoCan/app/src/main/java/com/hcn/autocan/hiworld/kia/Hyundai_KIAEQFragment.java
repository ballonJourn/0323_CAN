package com.hcn.autocan.hiworld.kia;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.hcn.autocan.View.EqBalanceView;
import com.hcn.autocan.View.VerticalSeekBar;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class Hyundai_KIAEQFragment extends BaseFragment implements View.OnClickListener{
    CanbusData_Hyundai_Kia mCanbusData = null;
    private EqBalanceView mBalanceView=null;
    private VerticalSeekBar mTreSeekBar=null;
    private VerticalSeekBar mMidSeekBar=null;
    private VerticalSeekBar mBassSeekBar=null;

    private VerticalSeekBar VolSeekBar =null;
    
    private static final String TAG = Hyundai_KIAEQFragment.class.getSimpleName();
    private TextView tv_mute;

    private Button btn_treb_add, btn_treb_sub, btn_mid_add, btn_mid_sub, btn_bass_add, btn_bass_sub, 
    				btn_balance_left, btn_balance_right, btn_balance_up, btn_balance_down;
    
    private Button btn_vol_add, btn_vol_sub;
    @Override
    protected int setLayoutResouceId() {
        return R.layout.hyun_kia_eq_fragment;
    }

    @Override
    protected void initView() {
    	
    	tv_mute = findViewById(R.id.tv_mute);
    	tv_mute.setOnClickListener(this);
    	
        mBalanceView=findViewById(R.id.ToyotaBalance);
        mBalanceView.setmBalanceDepth(21);

        mTreSeekBar=findViewById(R.id.TreSeekBar);
        mTreSeekBar.setMax(20);
        mTreSeekBar.setEnabled(false);
        mMidSeekBar=findViewById(R.id.MidSeekBar);
        mMidSeekBar.setMax(20);
        mMidSeekBar.setEnabled(false);
        mBassSeekBar=findViewById(R.id.BassSeekBar);
        mBassSeekBar.setMax(20);
        mBassSeekBar.setEnabled(false);

        VolSeekBar = findViewById(R.id.VolSeekBar);
        VolSeekBar.setEnabled(false);
        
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
		
		btn_vol_add = findViewById(R.id.btn_vol_add);
		btn_vol_add.setOnClickListener(this);
		btn_vol_sub = findViewById(R.id.btn_vol_sub);
		btn_vol_sub.setOnClickListener(this);

        ((TextView)findViewById(R.id.eq_scale5)).setText("26");
        ((TextView)findViewById(R.id.eq_scale0)).setText("16");
        ((TextView)findViewById(R.id.eq_scale_negative5)).setText("6");
        
        ((TextView)findViewById(R.id.vol_scale0)).setText("0");

        if (mActivity.getCanService()!=null) {
            mCanbusData = (CanbusData_Hyundai_Kia) mActivity.getCanService().getBaseDecorder().getCanbusData();
            if(CanApp.GetInstance().getCanBusType() == AutoCanBusType.eCBT_KIA_HYUNDAI_IX35 ||
            		CanApp.GetInstance().getCanBusType() == AutoCanBusType.eCBT_KIA_HYUNDAI_STN8){
            	tv_mute.setVisibility(View.GONE);
            	VolSeekBar.setMax(30);
            	((TextView)findViewById(R.id.vol_scale20)).setText("15");
            	((TextView)findViewById(R.id.vol_scale40)).setText("30");
            }else if(CanApp.GetInstance().getCanBusType() == AutoCanBusType.eCBT_KIA_HYUNDAI_STN9 ||
            		CanApp.GetInstance().getCanBusType() == AutoCanBusType.eCBT_KIA_HYUNDAI_MT){
            	VolSeekBar.setMax(45);
            	((TextView)findViewById(R.id.vol_scale20)).setText("23");
            	((TextView)findViewById(R.id.vol_scale40)).setText("45");
            }else if(CanApp.GetInstance().getCanBusType() == AutoCanBusType.eCBT_KIA_HYUNDAI_15IX45GP){
            	VolSeekBar.setMax(35);
            	((TextView)findViewById(R.id.vol_scale20)).setText("18");
            	((TextView)findViewById(R.id.vol_scale40)).setText("35");
            	tv_mute.setVisibility(View.GONE);
            }
            updateEQ();
        }
    }

    @Override
    protected void initData(Bundle arguments) {

    }

    public void updateEQ(){
        if (mActivity.getCanService()!=null) {
            mTreSeekBar.setProgress(mCanbusData.m_bTre - 6);
            mMidSeekBar.setProgress(mCanbusData.m_bMid - 6);
            mBassSeekBar.setProgress(mCanbusData.m_bBass - 6 );
            VolSeekBar.setProgress(mCanbusData.m_bCurrVol);
            Drawable tmpDrawable = null;
            if (mCanbusData.m_bMute == 0x01){
                tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_on);
            }else{
                tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_off);
            }
            tv_mute.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpDrawable, null);
            mBalanceView.setBalanceLevelStatic(mCanbusData.m_bBal - 6,  mCanbusData.m_bFad - 6);
            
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
            updateEQ();
        }
    }

    @Override
    public void onClick(View v) {
    	
    	Log.e(TAG, "v.id:"+v);
        if (mActivity.getCanService()!=null) {
        	Log.e(TAG, "v::"+v);
        	switch (v.getId()) {
			case R.id.tv_mute:
			{
				byte[] data = new byte[0x04];
                data[0] = (byte) 0x02;
                data[1] = (byte) 0xAD;
                data[2] = 0x07;
                if (mCanbusData.m_bMute==0x00) {
                    data[3] = 0x01;
                }else if (mCanbusData.m_bMute==0x01){
                    data[3] = 0x00;
                }
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}
				break;
			
			case R.id.btn_treb_add:
			{
				if(mCanbusData.m_bTre >= 26){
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
				if(mCanbusData.m_bTre <= 6){
					return;
				}
				byte[] data = new byte[0x04];
	            data[0] = (byte) 0x02;
	            data[1] = (byte) 0xAD;
	            data[2] = 0x06;
	            data[3] = (byte) (mCanbusData.m_bTre -1);
	            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}
				break;
			case R.id.btn_mid_add:
			{
				if(mCanbusData.m_bMid >=26){
					return;
				}
				
				byte[] data = new byte[0x04];
	            data[0] = (byte) 0x02;
	            data[1] = (byte) 0xAD;
	            data[2] = 0x05;
	            data[3] = (byte) (mCanbusData.m_bMid + 1);
	            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}
			break;
			case R.id.btn_mid_sub:
			{
				if(mCanbusData.m_bMid <= 6){
					return;
				}
				byte[] data = new byte[0x04];
	            data[0] = (byte) 0x02;
	            data[1] = (byte) 0xAD;
	            data[2] = 0x05;
	            data[3] = (byte) (mCanbusData.m_bMid - 1);
	            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}
			break;
			case R.id.btn_bass_add:
			{
				if(mCanbusData.m_bBass >= 26){
					return;
				}
				
				byte[] data = new byte[0x04];
	            data[0] = (byte) 0x02;
	            data[1] = (byte) 0xAD;
	            data[2] = 0x04;
	            data[3] = (byte) (mCanbusData.m_bBass + 1);
	            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}
			break;
			case R.id.btn_bass_sub:
			{
				if(mCanbusData.m_bBass <= 6){
					return;
				}
				byte[] data = new byte[0x04];
	            data[0] = (byte) 0x02;
	            data[1] = (byte) 0xAD;
	            data[2] = 0x04;
	            data[3] = (byte) (mCanbusData.m_bBass - 1 );
	            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}
			break;
			
			case R.id.btn_balance_left:
			{
				
				if(mCanbusData.m_bBal <= 6){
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
			case R.id.btn_balance_up:
			{
				if(mCanbusData.m_bFad <= 6){
					return;
				}
				byte[] data = new byte[0x04];
	            data[0] = (byte) 0x02;
	            data[1] = (byte) 0xAD;
	            data[2] = 0x03;
	            data[3] = (byte) (mCanbusData.m_bFad - 1 );
	            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}
			break;
			case R.id.btn_balance_right:
			{
				if(mCanbusData.m_bBal >= 26){
					return;
				}
				byte[] data = new byte[0x04];
	            data[0] = (byte) 0x02;
	            data[1] = (byte) 0xAD;
	            data[2] = 0x02;
	            data[3] = (byte) (mCanbusData.m_bBal + 1);
	            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}
			break;
			case R.id.btn_balance_down:
			{
				if(mCanbusData.m_bFad >= 26){
					return;
				}
				byte[] data = new byte[0x04];
	            data[0] = (byte) 0x02;
	            data[1] = (byte) 0xAD;
	            data[2] = 0x03;
	            data[3] = (byte) (mCanbusData.m_bFad + 1);
	            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}
			break;
			
			case R.id.btn_vol_add:
			{
				byte[] data = new byte[0x04];
				data[0] = (byte) 0x02;
				data[1] = (byte) 0xAD;
				data[2] = 0x01;
				data[3] = (byte) (mCanbusData.m_bCurrVol + 1);
				mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}
			break;
			case R.id.btn_vol_sub:
			{
				byte[] data = new byte[0x04];
				data[0] = (byte) 0x02;
				data[1] = (byte) 0xAD;
				data[2] = 0x01;
				data[3] = (byte) (mCanbusData.m_bCurrVol - 1);
				mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}
			break;
			
			default:
				break;
			}
        }
    }
}
