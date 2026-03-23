package com.hcn.autocan.hiworld.jeep;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;


import android.app.AlertDialog;

import android.content.DialogInterface;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;

import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnLongClickListener;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

public class JeepCDFragment extends BaseFragment implements OnClickListener, OnLongClickListener{
	private TextView mSongNameTextView = null;
	private TextView mSongAlbumTextView = null;
	private TextView mSongMusicTextView = null;
	private TextView mFileNumTextView = null;
	private TextView mCurrTimeTextView = null;
	private TextView mTotalNumTextView=null;
	private ProgressBar mCD_Remind_Pro = null;
	private ProgressBar mCD_Time_Pro = null;
	private Button mMusicNext = null;
	private Button mMusicPlay = null;
	private Button mMusicPrev = null;
	private Button mMusicPlayMode = null;
	private Button mMusicShowList = null;
	
	private View mLoadingView = null;
	private View mNomalView = null;
	
	private TextView mRemindTextView = null;
	
	private CDDateInfo proData = null;
	
	@Override
	protected int setLayoutResouceId() {
	    // TODO Auto-generated method stub
	    return R.layout.hiword_jeep_cd;
	}
	@Override
	protected void initView() {
	    // TODO Auto-generated method stub
	    
	    	mCD_Time_Pro = (ProgressBar)findViewById(R.id.cd_TimeProgressBar);
		if (mCD_Remind_Pro != null) {
			mCD_Remind_Pro.setVisibility(View.VISIBLE);
			
		}
		mSongNameTextView = (TextView) findViewById(R.id.CD_SongNameText);
		if (mSongNameTextView != null) {
			mSongNameTextView.setText("Unkown");
		}
		mSongAlbumTextView = (TextView) findViewById(R.id.CD_SongAlbumText);
		if (mSongAlbumTextView != null) {
			mSongAlbumTextView.setText("Unkown");
		}
		mSongMusicTextView = (TextView) findViewById(R.id.CD_SongMusicText);
		if (mSongMusicTextView != null) {
			mSongMusicTextView.setText("Unkown");
		}
		mFileNumTextView = (TextView) findViewById(R.id.CD_FileNum);
		if (mFileNumTextView != null) {
			mFileNumTextView.setText("00");
		}
		mCurrTimeTextView = (TextView) findViewById(R.id.CD_CurrTime);
		if (mCurrTimeTextView != null) {
			mCurrTimeTextView.setText("00:00:00");
		}
		mTotalNumTextView=findViewById(R.id.CD_TotalCDNum);
		if (mTotalNumTextView != null) {
			mTotalNumTextView.setText("00");
		}
		mMusicNext = (Button) findViewById(R.id.CD_MusicNext);
		if (mMusicNext != null) {
			mMusicNext.setOnClickListener(this);
			mMusicNext.setLongClickable(true);
			mMusicNext.setOnLongClickListener(this);
		}
		mMusicPlay = (Button) findViewById(R.id.CD_MusicPlay);
		if (mMusicPlay != null) {
			mMusicPlay.setOnClickListener(this);
		}
		mMusicPrev = (Button) findViewById(R.id.CD_MusicPrev);
		if (mMusicPrev != null) {
			mMusicPrev.setOnClickListener(this);
			mMusicPrev.setLongClickable(true);
			mMusicPrev.setOnLongClickListener(this);
		}
		mMusicPlayMode = (Button) findViewById(R.id.CD_MusicPlayMode);
		if (mMusicPlayMode != null) {
			mMusicPlayMode.setOnClickListener(this);
		}
		mMusicShowList = (Button) findViewById(R.id.CD_MusicShowList);
		if (mMusicShowList != null) {
			mMusicShowList.setOnClickListener(this);
		}
		mRemindTextView = (TextView) findViewById(R.id.CD_Remind);
		mLoadingView = findViewById(R.id.CanCDLoadingPage);
		if (mLoadingView != null) {
			mLoadingView.setVisibility(View.VISIBLE);
			if (mRemindTextView != null){
				mRemindTextView.setText(R.string.Jeep_loading);
			}
		}
		mNomalView = findViewById(R.id.CanCDNomalPage);
		if (mNomalView != null) {
			mNomalView.setVisibility(View.INVISIBLE);
		}
		mCD_Remind_Pro = (ProgressBar)findViewById(R.id.CD_Remind_Pro);
		if (mCD_Remind_Pro != null) {
			mCD_Remind_Pro.setVisibility(View.INVISIBLE);
		}
				
		
		
	}
	@Override
	protected void initData(Bundle arguments) {
	    // TODO Auto-generated method stub
	    
	}
	@Override
	public void Refresh(int type, int canID) {
	    // TODO Auto-generated method stub
	    if (type == CanBaseData.CanCDType) {
		 handler.sendEmptyMessage(canID);
	    }
	}
	
	
	@Override
	public void onStart() {
		super.onStart();
	
	}

	public void onResume(){
		super.onResume();
		//CanApp.GetInstance().getInterfaceManager().RequestModeAux();//LBW
		initView();
		updataUI(0);

	}
	
	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if (!hidden) {
		    if ( CanApp.GetInstance().getCanService() != null) {
			    //mICBMManager.request(AppMode.AUX);//LBW
		    }
		}
	}
	
	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub
		switch (v.getId()) {
		case R.id.CD_MusicNext:
		case R.id.CD_MusicPlay:
		case R.id.CD_MusicPrev:
		case R.id.CD_MusicPlayMode:
			if (!mIsLongClick) {
				proData.getICDUIUpdate().OnClick(v, 0);
			}
			else {
				mIsLongClick = false;
			}
			break;
		case R.id.CD_MusicShowList:
			onCreateDialog(0);
			break;
		
		default:
			break;
		}
	}
	private boolean mIsLongClick = false;
	@Override
	public boolean onLongClick(View v) {
		// TODO Auto-generated method stub
		switch (v.getId()) {
		case R.id.CD_MusicNext:
		    	proData.getICDUIUpdate().OnLongClick(v, 0);
			mIsLongClick = true;
			break;
		case R.id.CD_MusicPrev:
		    	proData.getICDUIUpdate().OnLongClick(v, 0);
			mIsLongClick = true;
			break;
		}
		return false;
	}
	private void InitPage(){
		if (proData == null || mRemindTextView == null 
				|| mLoadingView == null || mNomalView == null) {
			return;
		}
		switch (proData.m_WorkState) {
		case 0://无碟
			mLoadingView.setVisibility(View.VISIBLE);
			mRemindTextView.setText(R.string.Jeep_Diskless);
			mNomalView.setVisibility(View.INVISIBLE);
			if (mCD_Remind_Pro != null) {
				mCD_Remind_Pro.setVisibility(View.INVISIBLE);
			}
			break;
		case 1://播放
			mLoadingView.setVisibility(View.INVISIBLE);
			//mRemindTextView.setText(R.string.Jeep_Diskless);
			mMusicPlay.setBackgroundResource(R.drawable.usb_pause);
			mNomalView.setVisibility(View.VISIBLE);
			break;
		case 2://入碟
			mLoadingView.setVisibility(View.VISIBLE);
			mRemindTextView.setText(R.string.Jeep_IntoDish);
			mNomalView.setVisibility(View.INVISIBLE);
			if (mCD_Remind_Pro != null) {
				mCD_Remind_Pro.setVisibility(View.VISIBLE);
			}
			break;
		case 3://读取
			mLoadingView.setVisibility(View.VISIBLE);
			mRemindTextView.setText(R.string.Jeep_readDish);
			mNomalView.setVisibility(View.INVISIBLE);
			if (mCD_Remind_Pro != null) {
				mCD_Remind_Pro.setVisibility(View.VISIBLE);
			}
			break;
		case 4://出碟
			mLoadingView.setVisibility(View.VISIBLE);
			mRemindTextView.setText(R.string.Jeep_DishOut);
			mNomalView.setVisibility(View.INVISIBLE);
			if (mCD_Remind_Pro != null) {
				mCD_Remind_Pro.setVisibility(View.VISIBLE);
			}
			break;
		case 5://暂停
			mLoadingView.setVisibility(View.INVISIBLE);
			//mRemindTextView.setText(R.string.Jeep_DishOut);
			mMusicPlay.setBackgroundResource(R.drawable.usb_play);
			mNomalView.setVisibility(View.VISIBLE);
			
			break;
		case 6://停止
		    	mLoadingView.setVisibility(View.INVISIBLE);
			//mRemindTextView.setText(R.string.Jeep_DishOut);
			mMusicPlay.setBackgroundResource(R.drawable.usb_play);
			mNomalView.setVisibility(View.VISIBLE);
			break;
		case 8://换曲
			//mLoadingView.setVisibility(View.INVISIBLE);
			//mRemindTextView.setText(R.string.Jeep_readDish);
			//mNomalView.setVisibility(View.VISIBLE);
			break;
		case 9://错误
			mLoadingView.setVisibility(View.VISIBLE);
			mRemindTextView.setText(R.string.Jeep_error);
			mNomalView.setVisibility(View.INVISIBLE);
			if (mCD_Remind_Pro != null) {
				mCD_Remind_Pro.setVisibility(View.INVISIBLE);
			}
			break;
		default:
			break;
		}
		
	
		
	}
	
	
	private void updataUI(int siganl)
	{
	    //mICBMManager.request(AppMode.AUX);
		if (CanApp.GetInstance().getCanService()!= null) {
			proData =(CanApp.GetInstance().getCanService().getBaseDecorder().getCanbusData().mCDDateInfo);
		}
		if (proData == null) {
			return;
		}
	
		if (mMusicPlayMode != null) {
		    if (proData.m_PlayModeHave) {
		    	mMusicPlayMode.setEnabled(true);
				if (proData.m_PlayMode == 2) {
					mMusicPlayMode.setBackgroundResource(R.drawable.usb_cycle);
				}else if (proData.m_PlayMode == 1) {
					mMusicPlayMode.setBackgroundResource(R.drawable.usb_random);
				}
				else {
					mMusicPlayMode.setBackgroundResource(R.drawable.usb_order);
				}
		    }
		    else {
		    	mMusicPlayMode.setBackgroundResource(R.drawable.usb_space);
		    	mMusicPlayMode.setEnabled(false);
		    }
		
		}
		
		InitPage();
		if (proData.m_NumInfoHave) {
			mTotalNumTextView.setVisibility(View.VISIBLE);
		    mFileNumTextView.setVisibility(View.VISIBLE);
		    mCurrTimeTextView.setVisibility(View.VISIBLE);
		    mCD_Time_Pro.setVisibility(View.VISIBLE);
		}
		else {
			mTotalNumTextView.setVisibility(View.INVISIBLE);
		    mFileNumTextView.setVisibility(View.INVISIBLE);
		    mCurrTimeTextView.setVisibility(View.INVISIBLE);
		    mCD_Time_Pro.setVisibility(View.INVISIBLE);
		}
		mTotalNumTextView.setText(String.valueOf(proData.m_TotalCDNum));
		mFileNumTextView.setText(String.valueOf(proData.m_CurCDNum));
		mCurrTimeTextView.setText(String.valueOf(proData.m_CurCDCurTime/60)+":"+
				String.valueOf(proData.m_CurCDCurTime%60)+"/"+String.valueOf(proData.m_CurCDTotalTime/60)+":"+
				String.valueOf(proData.m_CurCDTotalTime%60));
		if (mSongNameTextView != null) {
			mSongNameTextView.setText(proData.m_SongNameStr);
		}

		if (mSongAlbumTextView != null) {
			mSongAlbumTextView.setText(proData.m_AlbumStr);
		}
		if (mSongMusicTextView != null) {
			mSongMusicTextView.setText(proData.m_AuthorStr);
		}
		UpdateProgressBar();
	}
	
	Handler handler = new Handler() {  
        public void handleMessage(Message msg) {  
        updataUI(msg.what);

         super.handleMessage(msg);  
       }
        
    };

    protected AlertDialog onCreateDialog(int id) {
	AlertDialog dialog = null;

	AlertDialog.Builder mBuilder = null;

	mBuilder = new AlertDialog.Builder(getActivity());
	mBuilder.setTitle(R.string.jeep_cd_list);
	if (proData.mInfos.size() > 0) {
	    String[] strings = new String[proData.mInfos.size()];
	    for (int i = 0; i < strings.length; i++) {
		if (proData.mInfos.containsKey(i+1)) {
		    strings[i] = proData.mInfos.get(i + 1);
		}
	    }
	    mBuilder.setItems(strings, new DialogInterface.OnClickListener() {

		@Override
		public void onClick(DialogInterface arg0, int arg1) {
		    // TODO Auto-generated method stub
		    proData.getICDUIUpdate().OnDialogOnClick(
			    CDDateInfo.TYPE_LIST, arg1+1);
		    arg0.cancel();
		}
	    });
	} else {
	    mBuilder.setMessage(getResources().getString(R.string.jeep_no_list));
	}

	mBuilder.setNegativeButton(R.string.Cancel,
		new DialogInterface.OnClickListener() {
		    @Override
		    public void onClick(DialogInterface dialog, int which) {

		    }
		});

	mBuilder.show();

	return dialog;

    }
    public void UpdateProgressBar(){
	if( mCD_Time_Pro != null ){
		byte bProgressBar = 0;
		if( proData.m_CurCDTotalTime != 0 ){
			bProgressBar = (byte) ((proData.m_CurCDCurTime*100)/proData.m_CurCDTotalTime);
			mCD_Time_Pro.setProgress(bProgressBar);
		}else{
		    mCD_Time_Pro.setProgress(0);
		}
		
	}
}
}
