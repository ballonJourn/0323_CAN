package com.hcn.autocan.SimpleSoft.Mazda14;

import android.content.Context;
import android.media.AudioManager;
import android.os.Bundle;
import android.util.Log;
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

public class Mazda14CDFragment extends BaseFragment{

	CanbusData_Mazda14 mCanbusData =null;

	private Button btnCDPrev = null;
	private Button btnCDNext = null;
	private Button btnCDPlay = null;
	private Button btnCDRepeat = null;
	private Button btnCDShuffle = null;

	private TextView textCurrTime = null;
	private TextView textDuration = null;
	private TextView textCDSongName = null;
	private TextView textCDSongArtist = null;
	private TextView textCurrentTrack = null;
	private ProgressBar mpProgressBar=null;
	private ImageView mIconRepeat=null;
	private ImageView mIconShuffle=null;
	private Button btnDiskOut = null;
	private TextView textCdState = null;

	private AudioManager mAudioManager = null;

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.mazda14_cd_layout;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		btnCDPrev =findViewById(R.id.btnPrev);
		btnCDNext = findViewById(R.id.btnNext);
		btnCDPlay =  findViewById(R.id.btnPlay);
		btnCDRepeat = findViewById(R.id.btnRepeat);
		btnCDShuffle = findViewById(R.id.btnShuffle);
		mIconRepeat=findViewById(R.id.IconRepeat);
		mIconShuffle=findViewById(R.id.IconShuffle);

		textCurrTime= findViewById(R.id.tvCurrentTime);
		textDuration = findViewById(R.id.tvTotalTime);
		textCurrentTrack = findViewById(R.id.currentTrack);
		textCDSongName= findViewById(R.id.CDSongMusicText);
		textCDSongArtist= findViewById(R.id.CDSongArtistText);
		mpProgressBar =  findViewById(R.id.progressBar_music);

		btnDiskOut =findViewById(R.id.btnDiskOut);

		textCdState = findViewById(R.id.tv_cdState);

		btnCDPrev.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				Prev();
			}
		});
		btnCDPrev.setOnLongClickListener(new View.OnLongClickListener() {
			@Override
			public boolean onLongClick(View view) {
				if (mActivity.getCanService()!=null) {
					mActivity.getCanService().getBaseDecorder().SendData(CanDataBaseDecorder.canBusUSBCTRL, 0x06,0);
				}
				return true;
			}
		});

		btnCDNext.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				Next();
			}
		});

		btnCDNext.setOnLongClickListener(new View.OnLongClickListener() {
			@Override
			public boolean onLongClick(View view) {
				if (mActivity.getCanService()!=null) {
					mActivity.getCanService().getBaseDecorder().SendData(CanDataBaseDecorder.canBusUSBCTRL, 0x05,0);
				}
				return true;
			}
		});

		btnCDPlay.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				if(mCanbusData.mCDStatus == mCanbusData.PLAY ){
					if (mActivity.getCanService()!=null) {
						mActivity.getCanService().getBaseDecorder().SendData(CanDataBaseDecorder.canBusUSBCTRL, 0x01,0);
					}
				}else if(mCanbusData.mCDStatus == mCanbusData.PAUSE
						||mCanbusData.mCDStatus == mCanbusData.READING
						||mCanbusData.mCDStatus == mCanbusData.FastBack
						||mCanbusData.mCDStatus == mCanbusData.FastForward
						||mCanbusData.mCDStatus == mCanbusData.SCAN
						||mCanbusData.mCDStatus == mCanbusData.CDNOTPLAY){
					PlayCDAudio();
				}
			}
		});

		btnCDRepeat.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				Repeat();
			}
		});

		btnCDShuffle.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				Shuffle();
			}
		});

		btnDiskOut.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				DiskOut();
			}
		});

	}
	
	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		mAudioManager = (AudioManager)mActivity.getSystemService(Context.AUDIO_SERVICE);
		if (mActivity.getCanService()!=null) {
			mCanbusData=(CanbusData_Mazda14) mActivity.getCanService().getBaseDecorder().getCanbusData();
		}
	}

	@Override
	public void onResume() {
		// TODO Auto-generated method stub
		super.onResume();
		if (mCanbusData!=null) {
			UpdateUsbState();
			PlayCDAudio();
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
				PlayCDAudio();
			}
		}
	}
	 
	public void UpdateUsbState(){
		if (mCanbusData.mCDStatus == mCanbusData.PLAY) {
			btnCDPlay.setBackgroundResource(R.drawable.button_pause);
			textCurrentTrack.setText("Track"+mCanbusData.mCurrentIndex);
		}else if (mCanbusData.mCDStatus == mCanbusData.PAUSE) {
			btnCDPlay.setBackgroundResource(R.drawable.button_play);
			textCurrentTrack.setText("Track"+mCanbusData.mCurrentIndex);
		}else if (mCanbusData.mCDStatus == mCanbusData.READING
				||mCanbusData.mCDStatus == mCanbusData.LOADING) {
			btnCDPlay.setBackgroundResource(R.drawable.button_play);
			textCurrentTrack.setText(R.string.loading);
		}else if (mCanbusData.mCDStatus == mCanbusData.NODISK
				||mCanbusData.mCDStatus == mCanbusData.DISKOUT) {
			btnCDPlay.setBackgroundResource(R.drawable.button_play);
			textCurrentTrack.setText("NO DISK");
		}else if (mCanbusData.mCDStatus == mCanbusData.SCAN){
			textCurrentTrack.setText("SCAN");
		}else if (mCanbusData.mCDStatus == mCanbusData.CDNOTPLAY){
			textCurrentTrack.setText("CDNOTPLAY");
		}


		if (mCanbusData.mShuffle==0x01){
			mIconShuffle.setVisibility(View.VISIBLE);
		}else{
			mIconShuffle.setVisibility(View.INVISIBLE);
		}
		if (mCanbusData.mRepeat==0x01){
			mIconRepeat.setVisibility(View.VISIBLE);
		}else{
			mIconRepeat.setVisibility(View.INVISIBLE);
		}
		textCurrTime.setText(mCanbusData.m_strPlayTime);
		textDuration.setText(mCanbusData.m_strDuration);
		mpProgressBar.setProgress(mCanbusData.mProgress);
		if (mCanbusData.m_strSongTitle!=null){
			textCDSongName.setText(mCanbusData.m_strSongTitle);
		}else{
			textCDSongName.setText("Unknow");
		}
		if (mCanbusData.m_strArtist!=null){
			textCDSongArtist.setText(mCanbusData.m_strArtist);
		}else{
			textCDSongArtist.setText("Unknow");
		}

		String state = "";
		if (mCanbusData.mIsAuxin==0x01){
			state = "AUX In";
		}else{
			state = "AUX Out";
		}

		if (mCanbusData.mCDAudio==0x01){
			textCdState.setText("AUX Audio"+"  "+state);
		}else{
			textCdState.setText("CD Audio"+"  "+state);
		}

	}

	@Override
	public void Refresh(int type, int canID) {

		if (CanBaseData.CanCDType==type) {
            Log.d("LBW","Refresh=CanCDType");
			UpdateUsbState();
		}else if (CanBaseData.ServiceConnected==type){
            Log.d("LBW","Refresh=ServiceConnected");
			if (mActivity.getCanService()!=null) {
				mCanbusData=(CanbusData_Mazda14) mActivity.getCanService().getBaseDecorder().getCanbusData();
			}
			UpdateUsbState();
		}
	}
     
	private void PlayCDAudio(){

    	if (null != mAudioManager) {
			mAudioManager.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN);
		}
		if (mCanbusData!=null && mCanbusData.mCDStatus==mCanbusData.NODISK){
    		return;
		}

//    	if (CanDataBaseDecorder.mCurMode!=AppMode.AUX || mCanbusData.mCDAudio==0x01) {//LBW
//			if (mActivity.getCanService()!=null) {
//				mActivity.getCanService().getBaseDecorder().SendData(CanDataBaseDecorder.canBusUSBCTRL, 0xF0, 0);
//			}
//			mICBManager.request(AppMode.AUX);
//    	}
    	if (mCanbusData!=null && mCanbusData.mCDStatus != mCanbusData.PLAY) {
    		if (mActivity.getCanService()!=null) {
    			mActivity.getCanService().getBaseDecorder().SendData(CanDataBaseDecorder.canBusUSBCTRL, 0x02,0);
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

	private void Repeat(){
		if (mActivity.getCanService()!=null) {
			if (mCanbusData.mRepeat==0x01) {
				mActivity.getCanService().getBaseDecorder().SendData(CanDataBaseDecorder.canBusUSBCTRL, 0x08, 0);
			}else{
				mActivity.getCanService().getBaseDecorder().SendData(CanDataBaseDecorder.canBusUSBCTRL, 0x07, 0);
			}
		}
	}

	private void Shuffle(){
		if (mActivity.getCanService()!=null) {
			if (mCanbusData.mShuffle==0x01) {
				mActivity.getCanService().getBaseDecorder().SendData(CanDataBaseDecorder.canBusUSBCTRL, 0x0A, 0);
			}else{
				mActivity.getCanService().getBaseDecorder().SendData(CanDataBaseDecorder.canBusUSBCTRL, 0x09, 0);
			}
		}
	}

	private void DiskOut(){
		if (mActivity.getCanService()!=null) {
			mActivity.getCanService().getBaseDecorder().SendData(CanDataBaseDecorder.canBusUSBCTRL, 0x0B,0);
		}
	}

}
