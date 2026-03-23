package com.hcn.autocan.oudi.mitsubishi;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.Spinner;
import android.widget.TextView;

import com.hcn.autocan.View.EqBalanceView;
import com.hcn.autocan.View.EqBalanceView.EqBalanceListener;
import com.hcn.autocan.View.VerticalSeekBar;
import com.hcn.autocan.View.VerticalSeekBar.OnSeekBarChangeListener;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class MitsubishiEQFragment extends BaseFragment implements View.OnClickListener, 
    OnItemSelectedListener, OnSeekBarChangeListener, EqBalanceListener{
    CanbusData_Mitsubishi mCanbusData = null;
    private EqBalanceView mBalanceView=null;
    private VerticalSeekBar mTreSeekBar=null;
    private VerticalSeekBar mBassSeekBar=null;
    private VerticalSeekBar mMidSeekBar = null;
    private VerticalSeekBar mPunchSeekBar = null;

    private VerticalSeekBar VolSeekBar =null;
    private TextView mEqSwitch = null;
    private Spinner spEqualizer, spSurroundType,spListenPosition,spPremidiaHD,spSCV,spDolbyVolume;
    
    private int mProgress = 0;
    @Override
    protected int setLayoutResouceId() {
        return R.layout.oudi_mitsubishi_eq_fragment;
    }

    @Override
    protected void initView() {
        mBalanceView=findViewById(R.id.ToyotaBalance);
        mBalanceView.setmBalanceDepth(23);
//        mBalanceView.setEqBalanceListener(this);
//        mBalanceView.monitorThreadStart();
        mBalanceView.setEnabled(false);

        mTreSeekBar=findViewById(R.id.TreSeekBar);
        mTreSeekBar.setMax(10);
        mTreSeekBar.setOnSeekBarChangeListener(this);
        mMidSeekBar = findViewById(R.id.MidSeekBar);
        mMidSeekBar.setMax(10);
        mMidSeekBar.setOnSeekBarChangeListener(this);
        mBassSeekBar=findViewById(R.id.BassSeekBar);
        mBassSeekBar.setMax(10);
        mBassSeekBar.setOnSeekBarChangeListener(this);
        mPunchSeekBar = findViewById(R.id.PunchSeekBar);
        mPunchSeekBar.setMax(6);
        mPunchSeekBar.setOnSeekBarChangeListener(this);
        VolSeekBar = findViewById(R.id.VolSeekBar);
        VolSeekBar.setMax(45);
        VolSeekBar.setOnSeekBarChangeListener(this);
        
        mEqSwitch=findViewById(R.id.EqSwitch);
        mEqSwitch.setOnClickListener(this);
        spEqualizer = findViewById(R.id.spEqualizer);
        spEqualizer.setOnItemSelectedListener(this);
        spSurroundType = findViewById(R.id.spSurroundType);
        spSurroundType.setOnItemSelectedListener(this);
        spListenPosition = findViewById(R.id.spListenPosition);
        spListenPosition.setOnItemSelectedListener(this);
        spPremidiaHD = findViewById(R.id.spPremidiaHD);
        spPremidiaHD.setOnItemSelectedListener(this);
        spSCV = findViewById(R.id.spSCV);
        spSCV.setOnItemSelectedListener(this);
        spDolbyVolume = findViewById(R.id.spDolbyVolume);
        spDolbyVolume.setOnItemSelectedListener(this);
        
        findViewById(R.id.btn_balance_left).setOnClickListener(this);
        findViewById(R.id.btn_balance_right).setOnClickListener(this);
        findViewById(R.id.btn_balance_up).setOnClickListener(this);
        findViewById(R.id.btn_balance_down).setOnClickListener(this);
       
        ((TextView)findViewById(R.id.eq_scale5)).setText("5");
        ((TextView)findViewById(R.id.eq_scale0)).setText("0");
        ((TextView)findViewById(R.id.eq_scale_negative5)).setText("-5");
        
        ((TextView)findViewById(R.id.scale3)).setText("3");
        ((TextView)findViewById(R.id.scale0)).setText("0");
        ((TextView)findViewById(R.id.scale_negative3)).setText("-3");
        
        ((TextView)findViewById(R.id.vol_scale0)).setText("0");
        ((TextView)findViewById(R.id.vol_scale20)).setText("27");
        ((TextView)findViewById(R.id.vol_scale40)).setText("45");

        if (mActivity.getCanService()!=null) {
            mCanbusData = (CanbusData_Mitsubishi) mActivity.getCanService().getBaseDecorder().getCanbusData();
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
            mBassSeekBar.setProgress(mCanbusData.m_bBass);
            VolSeekBar.setProgress(mCanbusData.m_bCurrVol);
            
            spEqualizer.setSelection(mCanbusData.m_bEqualizer, true);
            spSurroundType.setSelection(mCanbusData.mSurroundType, true);
            spListenPosition.setSelection(mCanbusData.mListenPosition, true);
            spPremidiaHD.setSelection(mCanbusData.mPremidiaHd, true);
            spSCV.setSelection(mCanbusData.mSCV);
            spDolbyVolume.setSelection(mCanbusData.mDolbyVolume, true);
            
            Drawable tmpDrawable = null;
            if (mCanbusData.mEqSwitch == 0x01){
                tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_on);
            }else{
                tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_off);
            }
            mEqSwitch.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpDrawable, null);
            mBalanceView.setBalanceLevelStatic( mCanbusData.m_bBal,   mCanbusData.m_bFad);
            Log.e("Mitsubishi_XY", "X :"+mCanbusData.m_bBal+" Y :"+mCanbusData.m_bFad);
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
        	mBalanceView.monitorThreadStart();
            mBalanceView.setBalanceLevelStatic( mCanbusData.m_bBal, mCanbusData.m_bFad);
            updateEQ();
        }
    }

    @Override
    public void onClick(View v) {
    	switch (v.getId()) {
		case R.id.btn_balance_left:
			if(mCanbusData.m_bBal > 0){
				byte[] data = new byte[0x04];
				data[0] = (byte) 0x84;
				data[1] = 0x02;
				data[2] = 0x02;
				data[3] = (byte) (mCanbusData.m_bBal - 1);
				mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}
			break;
		case R.id.btn_balance_right:
			if(mCanbusData.m_bBal < 0x16){
				byte[] data = new byte[0x04];
				data[0] = (byte) 0x84;
				data[1] = 0x02;
				data[2] = 0x02;
				data[3] = (byte) (mCanbusData.m_bBal + 1);
				mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}
			break;
		case R.id.btn_balance_up:
			if(mCanbusData.m_bFad > 0){
				byte[] data = new byte[0x04];
				data[0] = (byte) 0x84;
				data[1] = 0x02;
				data[2] = 0x01;
				data[3] = (byte) (mCanbusData.m_bFad - 1);
				mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}
			break;
		case R.id.btn_balance_down:
			if(mCanbusData.m_bFad < 0x16){
				byte[] data = new byte[0x04];
				data[0] = (byte) 0x84;
				data[1] = 0x02;
				data[2] = 0x01;
				data[3] = (byte) (mCanbusData.m_bFad + 1);
				mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}
			break;
		case R.id.EqSwitch:
			byte[] data = new byte[4];
			data[0] = (byte) 0x84;
			data[1] = 0x02;
			data[2] = 0x09;
			if(mCanbusData.mEqSwitch == 0){
				data[3] = 1;
			}else{
				data[3] = 0;
			}
			mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			break;

		default:
			break;
		}
    }

	@Override
	public void onItemSelected(AdapterView<?> adapterView, View view, int position,
			long arg3) {
		// TODO Auto-generated method stub
		byte[] pData = new byte[4];
		pData[0] = (byte) 0x84;
		pData[1] = 0x02;
		pData[3] = (byte) position;
		switch (adapterView.getId()) {
		case R.id.spEqualizer:
			pData[2] = 0x03;
			break;
		case R.id.spSurroundType:
			pData[2] = 0x0A;
			break;
		case R.id.spListenPosition:
			pData[2] = 0x0B;
			break;
		case R.id.spPremidiaHD:
			pData[2] = 0x0C;
			break;
		case R.id.spSCV:
			pData[2] = 0x0D;
			break;
		case R.id.spDolbyVolume:
			pData[2] = 0x0E;
			break;
		}
		mActivity.getCanService().getBaseDecorder().sendCmdToCan(pData, pData.length);
	}

	@Override
	public void onNothingSelected(AdapterView<?> arg0) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void onProgressChanged(VerticalSeekBar VerticalBar, int progress,
			boolean fromUser) {
		// TODO Auto-generated method stub
		if(fromUser){
			mProgress = progress;
		}
	}

	@Override
	public void onStartTrackingTouch(VerticalSeekBar VerticalBar) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void onStopTrackingTouch(VerticalSeekBar VerticalBar) {
		// TODO Auto-generated method stub
		byte[] data = new byte[4];
		data[0] = (byte) 0x84;
		data[1] = 0x02;
		data[3] = (byte) (mProgress + 2);
		switch (VerticalBar.getId()) {
		case R.id.TreSeekBar:
			data[2] = 0x05;
			break;
		case R.id.MidSeekBar:
			data[2] = 0x06;
			break;
		case R.id.BassSeekBar:
			data[2] = 0x04;
			break;
		case R.id.PunchSeekBar:
			data[2] = 0x07;
			break;
		case R.id.VolSeekBar:
			data[2] = 0x08;
			data[3] = (byte) mProgress;
			break;
		}
		
		if (mActivity.getCanService()!=null) {
            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
        }
	}

	@Override
	public void onMotionBegin() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void onMotionChanged(int x, int y, boolean bUpdate) {
		Log.e("Mitsubishi_XY", "X Touch:"+x+" Y Touch:"+y);
		if(this.x == x && this.y == y){
			this.bUpdate = false;
			return;
		}
		
		if (this.bUpdate && mActivity.getCanService() != null) {
			byte[] data = new byte[0x04];
			data[0] = (byte) 0x84;
			data[1] = 0x02;
			data[2] = 0x02;
			data[3] = (byte) (x);
			mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			data[0] = (byte) 0x84;
			data[1] = 0x02;
			data[2] = 0x01;
			data[3] = (byte) (y);
			mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
		}
		
		this.x = x;
		this.y = y;
		this.bUpdate = bUpdate;

	}

	private int x = 0, y = 0;
	private boolean bUpdate = false;;
	@Override
	public void onMotionFinished() {
		// TODO Auto-generated method stub
		Log.e("Mitsubishi_XY", "finish");
		
	}

	@Override
	public void onSetBalanceValue(Object object, boolean bUpdate) {
		// TODO Auto-generated method stub
		
	}
}
