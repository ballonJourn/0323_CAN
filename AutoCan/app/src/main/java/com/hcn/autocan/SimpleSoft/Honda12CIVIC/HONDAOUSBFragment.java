package com.hcn.autocan.SimpleSoft.Honda12CIVIC;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.Util;

public class HONDAOUSBFragment extends BaseFragment{
	
	CanbusData_12CIVIC mCanbusData =null;
 
	private Button btnUsbPrev = null;
	private Button btnUsbNext = null;
	private Button btnUsbPlay= null;
	private Button btnEQ= null;
	private ImageView mUsbImageView=null;

	private TextView textCurrTime = null;
	private TextView textDuration = null;
	private TextView textUsbSongName = null;
	private TextView textCurrentIndex = null;
	private TextView textUsbFolderNum = null;
	private ProgressBar mpProgressBar=null;
	
	private AudioManager mAudioManager = null;
	
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.usb_layout_12civic;
	}
	
	@Override
	protected void initView() {
		// TODO Auto-generated method stub 
		btnUsbPrev =findViewById(R.id.bt_prev);
		btnUsbNext = findViewById(R.id.bt_next);
		btnUsbPlay =  findViewById(R.id.bt_play);
		btnEQ =  findViewById(R.id.bt_eq);
		mUsbImageView=findViewById(R.id.UsbImage);
		textCurrTime= findViewById(R.id.tv_pos); 
		textDuration = findViewById(R.id.tv_duration); 
		textUsbSongName = findViewById(R.id.UsbSongNameText);
		textCurrentIndex = findViewById(R.id.UsbSongAlbumText);
		textUsbFolderNum = findViewById(R.id.UsbFolderNum);
		mpProgressBar =  findViewById(R.id.progressBar_music);
		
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
				if(mCanbusData.mUsbState == CanbusData_12CIVIC.PLAY ){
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
	}
	
	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		mAudioManager = (AudioManager)mActivity.getSystemService(Context.AUDIO_SERVICE);
		if (mActivity.getCanService()!=null) {
			mCanbusData=(CanbusData_12CIVIC)mActivity.getCanService().getBaseDecorder().getCanbusData();
		}
	}

	@Override
	public void onResume() {
		// TODO Auto-generated method stub
		super.onResume();
		if (mCanbusData!=null) {
			UpdateUsbState();
			PlayUSBAudio();
		}
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if (hidden) {
			
		}else{
			if (mCanbusData!=null) {
				UpdateUsbState();
				PlayUSBAudio();
			}
		}
	}
	 
	public void UpdateUsbState(){
		btnUsbPlay.setBackgroundResource(R.drawable.button_play);
		textUsbFolderNum.setText("");
		
		if (mCanbusData.mUsbState==CanbusData_12CIVIC.STOP) {
			textUsbSongName.setText("");
			textCurrTime.setText("00:00");
			mpProgressBar.setProgress(0);
			textCurrentIndex.setText("0/0");
		}else if (mCanbusData.mUsbState==CanbusData_12CIVIC.LOADING) {
			textUsbSongName.setText(R.string.loading);
			textCurrTime.setText("00:00");
			mpProgressBar.setProgress(0);
			textCurrentIndex.setText("0/0");
		}else if (mCanbusData.mUsbState==CanbusData_12CIVIC.NODEVICE) {
			textUsbSongName.setText(R.string.no_device);
			textCurrTime.setText("00:00");
			mpProgressBar.setProgress(0);
			textCurrentIndex.setText("0/0");
		}else if (mCanbusData.mUsbState==CanbusData_12CIVIC.CONNECTED) {
			textUsbSongName.setText(R.string.connected);
			textCurrTime.setText("00:00");
			mpProgressBar.setProgress(0);
			textCurrentIndex.setText(String.format("%d/%d", mCanbusData.mCurrentIndex,mCanbusData.mTotalNum));
		}else if (mCanbusData.mUsbState==CanbusData_12CIVIC.PLAY) {
			btnUsbPlay.setBackgroundResource(R.drawable.button_pause);
			textCurrTime.setText(String.format("%02d:%02d", mCanbusData.mUsbtimeM,mCanbusData.mUsbtimeS));
			mpProgressBar.setProgress(mCanbusData.mProgress);
			textCurrentIndex.setText(String.format("%d/%d", mCanbusData.mCurrentIndex,mCanbusData.mTotalNum));
		
			if (mCanbusData.mUsbDeviceInfo==CanbusData_12CIVIC.IPOD) {
				textUsbSongName.setText("IPOD");
			}else if(mCanbusData.mUsbDeviceInfo==CanbusData_12CIVIC.USB){
				textUsbSongName.setText("USB");
				textUsbFolderNum.setText(String.format("F%03d", mCanbusData.mFolderNum));
			}
		}else if (mCanbusData.mUsbState==CanbusData_12CIVIC.PAUSE) {
			textCurrTime.setText(String.format("%02d:%02d", mCanbusData.mUsbtimeM,mCanbusData.mUsbtimeS));
			mpProgressBar.setProgress(mCanbusData.mProgress);
			textCurrentIndex.setText(String.format("%d/%d", mCanbusData.mCurrentIndex,mCanbusData.mTotalNum));
		
			if (mCanbusData.mUsbDeviceInfo==CanbusData_12CIVIC.IPOD) {
				textUsbSongName.setText("IPOD");
			}else if(mCanbusData.mUsbDeviceInfo==CanbusData_12CIVIC.USB){
				textUsbSongName.setText("USB");
				textUsbFolderNum.setText(String.format("F%03d", mCanbusData.mFolderNum));
			}
		}else if (mCanbusData.mUsbState==CanbusData_12CIVIC.OTHER) {
			textCurrTime.setText("00:00");
			mpProgressBar.setProgress(0);
			textCurrentIndex.setText("0/0");
		}
		
		if (mCanbusData.mUsbDeviceInfo==CanbusData_12CIVIC.IPOD) {
			mUsbImageView.setImageResource(R.drawable.ipod);
		}else{
			mUsbImageView.setImageResource(R.drawable.usb);
		}
	}

	@Override
	public void Refresh(int type, int canID) {
		if (CanBaseData.CanUsbType==type) {
			UpdateUsbState();
		}
	}
     
	private void PlayUSBAudio(){
		if (mCanbusData.mUsbState==CanbusData_12CIVIC.NODEVICE) {//无USB设备
			return;
		}
    	if (null != mAudioManager) {
			mAudioManager.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN);
		}
//    	if (CanDataBaseDecorder.mCurMode!=AppMode.AUX) {//LBW
//    		mICBManager.request(AppMode.AUX);
//		}
    	if (mCanbusData.mUsbState!=CanbusData_12CIVIC.PLAY) {
    		if (mActivity.getCanService()!=null) {
    			mActivity.getCanService().getBaseDecorder().SendData(CanDataBaseDecorder.canBusUSBCTRL, 0x01,0);
    		}
		}
    }
	
	private void StopUSBAudio(){
    	if (mCanbusData.mUsbState==CanbusData_12CIVIC.PLAY) {//播放状态
    		if (mActivity.getCanService()!=null) {
    			mActivity.getCanService().getBaseDecorder().SendData(CanDataBaseDecorder.canBusUSBCTRL, 0x02,0);
    		}
		}
    }
	
	private void Next(){
		if (mActivity.getCanService()!=null) {
			mActivity.getCanService().getBaseDecorder().SendData(CanDataBaseDecorder.canBusUSBCTRL, 0x04,0);
		}
    }
	
	private void Prev(){
		if (mActivity.getCanService()!=null) {
			mActivity.getCanService().getBaseDecorder().SendData(CanDataBaseDecorder.canBusUSBCTRL, 0x03,0);
		}
    }
	
}
