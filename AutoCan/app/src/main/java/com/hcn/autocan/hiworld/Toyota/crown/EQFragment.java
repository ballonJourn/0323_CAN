package com.hcn.autocan.hiworld.Toyota.crown;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import com.hcn.autocan.View.EqBalanceView;
import com.hcn.autocan.View.VerticalSeekBar;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class EQFragment extends BaseFragment implements EqBalanceView.EqBalanceListener, View.OnClickListener{
    
	public static  final String TAG= "ToyotaEQFragment";
	Canbus_Crown  mCanbusData= null;
    private EqBalanceView mBalanceView=null;
    private VerticalSeekBar mTreSeekBar=null;
    private VerticalSeekBar mMidSeekBar=null;
    private VerticalSeekBar mBassSeekBar=null;
    private VerticalSeekBar mVolSeekBar=null;
    
    private Button buttonPlus;
    private Button buttonMin;
    private Button btn_vol_add;
    private Button btn_vol_sub;

    private TextView tv_show_vol;

    private Button buttonUp;
    private Button buttonDown;
    private Button buttonLeft;
    private Button buttonRight;

    private TextView mASLText=null;
    private TextView mSurroundText=null;
    private int volProgress=0;
    
    private TextView ds1,ds2,ds3,ds4;

    private VerticalSeekBar.OnSeekBarChangeListener mSeekBarChangeListener= new VerticalSeekBar.OnSeekBarChangeListener(){
        int mprogress=0;
        @Override
        public void onProgressChanged(VerticalSeekBar seekBar, int progress, boolean fromUser) {
            if (fromUser) {
                mprogress = progress;
            }
        }

        @Override
        public void onStartTrackingTouch(VerticalSeekBar seekBar) {
        }

        private int preVol = -1;
        @Override
        public void onStopTrackingTouch(VerticalSeekBar seekBar) {
            byte[] data = new byte[0x04];
            data[0] = 0x02;
            data[1] = (byte) 0xF0;
            if (seekBar==mTreSeekBar){
                data[2] = 0x06;
                Log.d(TAG, "progress"+mprogress);
                data[3] = (byte)(mprogress);
            }else if (seekBar==mMidSeekBar){
                data[2] = 0x05;
                Log.d(TAG, "progress"+mprogress);
                data[3] = (byte)(mprogress);
            }else if (seekBar==mBassSeekBar){
                data[2] = 0x04;
                Log.d(TAG, "progress"+mprogress);
                data[3] = (byte)(mprogress);
            }else if(seekBar==mVolSeekBar){
            	data[2] = 0x01;
            	if(preVol == -1 ){
                    preVol = mprogress;
                    return;
                }
                int offset = mprogress - preVol;
            	if(offset <0){
            	    data[3] = (byte) (0x100 - (-offset));
                }else{
                    data[3] = (byte) offset;
                }
                preVol = mprogress;
            }
            if (mActivity.getCanService()!=null) {
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            }
        }
    };
    @Override
    protected int setLayoutResouceId() {
        return R.layout.hiword_crown_eq_layout;
    }

    @Override
    protected void initView() {
    	
    	buttonPlus=findViewById(R.id.vol_plus);
    	buttonPlus.setOnClickListener(this);
    	buttonMin=findViewById(R.id.vol_min);
    	buttonMin.setOnClickListener(this);

        tv_show_vol=findViewById(R.id.tv_show_vol);

        btn_vol_add=findViewById(R.id.btn_vol_add);
        if(btn_vol_add!=null){
            btn_vol_add.setOnClickListener(this);
        }

        btn_vol_sub=findViewById(R.id.btn_vol_sub);
        if(btn_vol_sub!=null){
            btn_vol_sub.setOnClickListener(this);
        }
    	buttonLeft=findViewById(R.id.balance_left);
    	buttonLeft.setOnClickListener(this);
    	buttonRight=findViewById(R.id.balance_right);
    	buttonRight.setOnClickListener(this);
    	buttonUp=findViewById(R.id.balance_up);
    	buttonUp.setOnClickListener(this);
    	buttonDown=findViewById(R.id.balance_down);
    	buttonDown.setOnClickListener(this);
    	
    	ds1=findViewById(R.id.vol_ds_one);
    	ds2=findViewById(R.id.vol_ds_two);
    	ds3=findViewById(R.id.vol_ds_three);
    	ds4=findViewById(R.id.vol_ds_four);
    	
    	
        mBalanceView=findViewById(R.id.ToyotaBalance);
        mBalanceView.setEqBalanceListener(this);
        mBalanceView.monitorThreadStart();
        mBalanceView.setmBalanceDepth(32);
        

        mTreSeekBar=findViewById(R.id.TreSeekBar);
        mTreSeekBar.setMax(30);
        mMidSeekBar=findViewById(R.id.MidSeekBar);
        mMidSeekBar.setMax(30);
        mBassSeekBar=findViewById(R.id.BassSeekBar);
        mBassSeekBar.setMax(30);
        mVolSeekBar = findViewById(R.id.VolSeekBar);
        mVolSeekBar.setMax(40);

        mTreSeekBar.setOnSeekBarChangeListener(mSeekBarChangeListener);
        mMidSeekBar.setOnSeekBarChangeListener(mSeekBarChangeListener);
        mBassSeekBar.setOnSeekBarChangeListener(mSeekBarChangeListener);
        mVolSeekBar.setOnSeekBarChangeListener(mSeekBarChangeListener);

        mSurroundText=findViewById(R.id.Surround);
        mSurroundText.setOnClickListener(this);

        ((TextView)findViewById(R.id.eq_scale5)).setText("31");
        ((TextView)findViewById(R.id.eq_scale0)).setText("16");
        ((TextView)findViewById(R.id.eq_scale_negative5)).setText("1");
        ((TextView)findViewById(R.id.vol_scale_0)).setText("0");
        ((TextView)findViewById(R.id.vol_scale_32)).setText("20");
        ((TextView)findViewById(R.id.vol_scale63)).setText("40");

        if (mActivity.getCanService()!=null) {
            mCanbusData = (Canbus_Crown) mActivity.getCanService().getBaseDecorder().getCanbusData();
            mBalanceView.setBalanceLevel(mCanbusData.m_bBal, mCanbusData.m_bFad);
            updateEQ();
        }
    }

    @Override
    protected void initData(Bundle arguments) {

    }

    public void updateEQ(){
        if (mActivity.getCanService()!=null) {
        	
        	Drawable tmpDrawable = null;  
      	    if (preSurroundState == 1){
             	tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_on);
             }else{
             	tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_off);
             }
      	     mSurroundText.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpDrawable, null);
      	    
        	ds1.setText(String.valueOf(mCanbusData.m_bTre));
        	ds2.setText(String.valueOf(mCanbusData.m_bMid));
        	ds3.setText(String.valueOf(mCanbusData.m_bBass));
        	 
//        	if(mCanbusData.m_bCurrVol>40){
//        		mCanbusData.m_bCurrVol=40;
//        	}
            tv_show_vol.setText(mCanbusData.m_bCurrVol+"");
        	ds4.setText(String.valueOf(mCanbusData.m_bCurrVol));
        	
            mTreSeekBar.setProgress(mCanbusData.m_bTre);
            mMidSeekBar.setProgress(mCanbusData.m_bMid);
            mBassSeekBar.setProgress(mCanbusData.m_bBass);
            mVolSeekBar.setProgress(mCanbusData.m_bCurrVol);
            mVolSeekBar.setVisibility(View.VISIBLE);
            volProgress=mCanbusData.m_bCurrVol;
            
          
            Log.d("CrownDecorder", ""+mCanbusData.m_bCurrVol);
         
         
            
            mBalanceView.setBalanceLevelStatic( mCanbusData.m_bBal,  mCanbusData.m_bFad);
        }
    }

    @Override
    public void Refresh(int type, int canID) {
        if(CanBaseData.CanEQType == type) {
            updateEQ();
        }
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (hidden){
            mBalanceView.monitorThreadStop();
        }else{
            mBalanceView.monitorThreadStart();
            mBalanceView.setBalanceLevel(mCanbusData.m_bBal, mCanbusData.m_bFad);
            updateEQ();
        }
    }

    @Override
    public void onMotionBegin() {

    }

    @Override
    public void onMotionChanged(int x, int y, boolean bUpdate) {
        if (bUpdate && mActivity.getCanService()!=null) {
            byte[] data = new byte[0x04];
            data[0] = 0x02;
            data[1] = (byte) 0xF0;
            data[2] = 0x02;
            data[3] = (byte)x;
            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            data[0] = 0x02;
            data[1] = (byte) 0xF0;
            data[2] = 0x03;
            data[3] = (byte)y;
            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
        }
    }

    @Override
    public void onMotionFinished() {
    }

    @Override
    public void onSetBalanceValue(Object object, boolean bUpdate) {
    }

    private int preSurroundState = 0;
    @Override
    public void onClick(View v) {
	    byte[] data = new byte[0x04];
	    data[0] = 0x02;
	    data[1] = (byte) 0xF0;
        if (mActivity.getCanService()!=null) {
        	if (v==mSurroundText){
                data[2] = 0x07;
                if (preSurroundState == 1) {
                    data[3] = 0x00;
                    preSurroundState = 0;
                	Log.d("CrownDecorder", "onclick mute off");
                }else {
                    data[3] = 0x01;
                    preSurroundState = 1;
                	Log.d("CrownDecorder", "onclick mute on");
                }
                updateEQ();
            }else if(v==buttonMin){
                   data[2] = 0x01;
                   data[3] = (byte)(-1);
                   Log.d(TAG, "");
            }else if(v==buttonPlus){
                 data[2] = 0x01;
                 data[3] = (byte)(1);
            }else if(v==buttonUp){
            	 if(mCanbusData.m_bFad==0){
						return;
				 }
                 data[2] = 0x03;
                 data[3] = (byte) (mCanbusData.m_bFad - 1);
                 Log.d(TAG,"buttonUp"+( mCanbusData.m_bFad - 1));
            }else if(v==buttonRight){
            	 if(mCanbusData.m_bBal==14){
						return;
				 }
                 data[2] = 0x04;
                 data[3] = (byte) (mCanbusData.m_bBal +1);
                 Log.d(TAG,"buttonRight"+(mCanbusData.m_bBal+1));
			}else if(v==buttonLeft){
				 if(mCanbusData.m_bBal==0){
						return;
				 }
                 data[2] = 0x04;
                 data[3] = (byte) (mCanbusData.m_bBal -1);
                 Log.d(TAG,"buttonLeft"+( mCanbusData.m_bBal- 1));
			}else if(v==buttonDown){
				 if(mCanbusData.m_bFad==14){
					return;
				 }
                 data[2] = 0x03;
                 data[3] = (byte)  (mCanbusData.m_bFad + 1);
                 Log.d(TAG,"buttonDown"+( mCanbusData.m_bFad + 1));
               
			}else if(v==btn_vol_add){
                data[2] = 0x01;
                data[3] = (byte)(1);
            }else if(v==btn_vol_sub){
                data[2] = 0x01;
                data[3] = (byte)(-1);
            }
        	mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
        }
    }
}
