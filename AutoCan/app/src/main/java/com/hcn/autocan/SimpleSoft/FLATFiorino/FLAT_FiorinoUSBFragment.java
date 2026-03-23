package com.hcn.autocan.SimpleSoft.FLATFiorino;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.Util;

public class FLAT_FiorinoUSBFragment extends BaseFragment{
	
	CanbusData_Fiorino mCanbusData =null;
 
	private View viewUsbNomal = null;
	private View viewUsbError = null;
	private Button btnUsbPrev = null;
	private Button btnUsbNext = null;
	private Button btnUsbPlay= null;
	private Button btnEQ= null;
	private TextView textErrorInfo = null;
	private TextView textCurrTime = null;
	private TextView textUsbSongName = null;
	
	private AudioManager mAudioManager = null;
	
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.usb_layout_flat;
	}
	
	@Override
	protected void initView() {
		// TODO Auto-generated method stub 
		//xcj
		btnUsbPrev =findViewById(R.id.bt_prev);
		btnUsbNext = findViewById(R.id.bt_next);
		btnUsbPlay =  findViewById(R.id.bt_play);
		btnEQ =  findViewById(R.id.bt_eq);
		textCurrTime= findViewById(R.id.tv_pos); 
		textErrorInfo =  findViewById(R.id.UsbErrorInfo); 
		textUsbSongName =  findViewById(R.id.UsbSongNameText);
		textUsbSongName.setText("Media Player");
		
		btnUsbPrev.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				Prev();
			}
		});
		
		btnUsbNext.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				Next();
			}
		});
		
		btnUsbPlay.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				if(mCanbusData.mUsbState == 0x02 ){
					StopUSBAudio();
				}else{
					PlayUSBAudio();
				}
			}
		}); 
		
		btnEQ.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				Util.startEQ(mActivity);
			}
		});
		viewUsbNomal =  findViewById(R.id.CanUsbNomalPage);
		viewUsbError =  findViewById(R.id.CanUsbErrorPage);
		if(mCanbusData==null) {
			mCanbusData = (CanbusData_Fiorino) CanApp.GetInstance()
					.getCanService().getBaseDecorder().getCanbusData();
			mAudioManager = (AudioManager) CanApp.GetInstance().getApplicationContext().getSystemService(Context.AUDIO_SERVICE);
		}
		UpdateUsbState(); 
		
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if (!hidden) {
			PlayUSBAudio();
			UpdateUsbState();
		}else{
			
		}
	}
	 
	public void UpdateUsbState(){
		if( viewUsbError != null && viewUsbNomal != null && textErrorInfo != null ){
			if( mCanbusData.mUsbState != 0 ){ 
				
				viewUsbError.setVisibility(View.GONE);
				viewUsbNomal.setVisibility(View.VISIBLE);
				
				textCurrTime.setText(String.format("%02d:%02d", mCanbusData.mUsbtimeM,mCanbusData.mUsbtimeS));
				
			}else if( mCanbusData.mUsbState == 0 ){
				viewUsbError.setVisibility(View.VISIBLE);
				viewUsbNomal.setVisibility(View.GONE);
				textErrorInfo.setText("NO DEVICES!");
			}
		}
		
	}
	
	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		mCanbusData=(CanbusData_Fiorino) CanApp.GetInstance()
				.getCanService().getBaseDecorder().getCanbusData();
		mAudioManager = (AudioManager)CanApp.GetInstance().getApplicationContext().getSystemService(Context.AUDIO_SERVICE);
		UpdateUsbState();
		PlayUSBAudio();
	}

	@Override
	public void Refresh(int type, int canID) {
		if (CanBaseData.CanUsbType==type) {
			UpdateUsbState();
		}
	}
     
	private void PlayUSBAudio(){
		if (mCanbusData.mUsbState==0x00) {//无USB设备
			return;
		}

    	if (null != mAudioManager) {
			mAudioManager.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN);
		}
//    	if (CanDataBaseDecorder.mCurMode!=AppMode.AUX) {//LBW
//    		mICBManager.request(AppMode.AUX);
//		}
    	if (mCanbusData.mUsbState!=0x02) {
    		if (mActivity.getCanService()!=null) {
    			mActivity.getCanService().getBaseDecorder().SendData(CanDataBaseDecorder.canBusUSBCTRL, 0x81,1);
			}
		}
    }
	
	private void StopUSBAudio(){
    	if (mCanbusData.mUsbState==0x02) {//播放状态
    		if (mActivity.getCanService()!=null) {
    			mActivity.getCanService().getBaseDecorder().SendData(CanDataBaseDecorder.canBusUSBCTRL, 0x80,0);
			}
		}
    }
	
	private void Next(){
		if (mActivity.getCanService()!=null) {
			mActivity.getCanService().getBaseDecorder().SendData(CanDataBaseDecorder.canBusUSBCTRL, 0x03,0);
		}
    }
	
	private void Prev(){
		if (mActivity.getCanService()!=null) {
			mActivity.getCanService().getBaseDecorder().SendData(CanDataBaseDecorder.canBusUSBCTRL, 0x04,0);
		}
    }
	
}
