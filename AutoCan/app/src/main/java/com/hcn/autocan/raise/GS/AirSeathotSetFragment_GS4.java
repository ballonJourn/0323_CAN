package com.hcn.autocan.raise.GS;


import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.support.v4.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnTouchListener;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;

public class AirSeathotSetFragment_GS4 extends BaseFragment{

	private ImageButton btnLeftSeat = null;
	private ImageButton btnRightSeat = null;
	CanDataBaseDecorder mCanDataBaseDecorder = null;


	@Override
	public void onStart() {
		// TODO Auto-generated method stub
		super.onStart();
	}
	
	@Override
	public void onResume() {
		// TODO Auto-generated method stub
		CanAirWindow proData = CanApp.GetInstance().getAirWindow();
		if (proData != null) {
			proData.mCanShowAirWindow = false;
			proData.HideMsg();
			updateUI();
		}
		super.onResume();
	}
	
	public void onPause(){
		super.onPause();
		CanAirWindow proData = CanApp.GetInstance().getAirWindow();
		if (proData != null) {
			proData.mCanShowAirWindow = true;
		}
	}
	
	private byte dataAir[]=new byte[4]; 
	
	private void sendAirData(int subType,int status)
	{
		dataAir[0]=(byte) 0x83;
		dataAir[1]=0x02;
		dataAir[2]=(byte) subType;
		dataAir[3]=(byte) status;
		mActivity.getCanService().getBaseDecorder().sendCmdToCan(dataAir, dataAir.length);
	}
	//获取左座椅加热
	private int getheatleftSrcId(int index){
		int id = R.drawable.raise_vvv_heat_left0;
		switch (index) {
		case 0:
			id = R.drawable.raise_vvv_heat_left0;
			break;
		case 1:
			id = R.drawable.raise_vvv_heat_left1;
			break;
		case 2:
			id = R.drawable.raise_vvv_heat_left2;
			break;
		case 3:
			id = R.drawable.raise_vvv_heat_left3;
			break;
		default:
			break;
		}
		return id;
	}
	//获取右座椅加热
		private int getheatRightSrcId(int index){
			int id = R.drawable.raise_vvv_heat_right0;
			switch (index) {
			case 0:
				id = R.drawable.raise_vvv_heat_right0;
				break;
			case 1:
				id = R.drawable.raise_vvv_heat_right1;
				break;
			case 2:
				id = R.drawable.raise_vvv_heat_right2;
				break;
			case 3:
				id = R.drawable.raise_vvv_heat_right3;
				break;
			default:
				break;
			}
			return id;
		}
	  
		private String TAG="GS4_air_set ";
		Handler handler = new Handler() {  
	        public void handleMessage(Message msg) {  
	        switch (msg.what) {
			case 1:{
				updateUI(); 
			}
			break;
			default:
				break;
			}
	         super.handleMessage(msg);  
	       }
	    };
	    

		
	    
		void updateUI(){
			Log.i(TAG, "lhr update UI");
			CanAirWindow proData = (CanApp.GetInstance().getAirWindow());
			if(proData == null)
				return;
			Log.i(TAG, "lhr left "+proData.mLeftSeat);
			Drawable bgL=getActivity().getResources().getDrawable(getheatleftSrcId(proData.mLeftSeat));
			Drawable bgR=getActivity().getResources().getDrawable(getheatRightSrcId(proData.mRightSeat));
			btnLeftSeat.setBackground(bgL);
			btnRightSeat.setBackground(bgR);
		}

		@Override
		protected int setLayoutResouceId() {
			// TODO Auto-generated method stub
			if (CanApp.GetInstance() != null && CanApp.GetInstance().getCanService() != null) {
				mCanDataBaseDecorder = CanApp.GetInstance().getCanService().getBaseDecorder();
			}
			
			return R.layout.air_seatset_gs4;
		}

		@Override
		protected void initView() {
			// TODO Auto-generated method stub
			btnLeftSeat = (ImageButton) findViewById(R.id.btnLeftSeat);
			btnRightSeat = (ImageButton) findViewById(R.id.btnRightSeat);	
			btnRightSeat.setOnTouchListener(new OnTouchListener() {
				
				@Override
				public boolean onTouch(View v, MotionEvent event) {
					// TODO Auto-generated method stub
					switch(event.getAction())
					{
					case MotionEvent.ACTION_DOWN:
						sendAirData(0x17,0x02);
						break;
					case MotionEvent.ACTION_UP:
						sendAirData(0x17,0x01);
						break;
					}
					return false;
				}
			});
			btnLeftSeat.setOnTouchListener(new OnTouchListener() {
				
				@Override
				public boolean onTouch(View v, MotionEvent event) {
					// TODO Auto-generated method stub
					switch(event.getAction())
					{
					case MotionEvent.ACTION_DOWN:
						sendAirData(0x16,0x02);
						break;
					case MotionEvent.ACTION_UP:
						sendAirData(0x16,0x01);
						break;
					}
					return false;
				}
			});

		}

		@Override
		protected void initData(Bundle arguments) {
			// TODO Auto-generated method stub
			
		}

		@Override
		public void Refresh(int type, int canID) {
			// TODO Auto-generated method stub
			if (CanBaseData.CanAirType == type) {
				handler.sendEmptyMessage(1);
	        }
		}
		
		@Override
		public void onHiddenChanged(boolean hidden) {
			// TODO Auto-generated method stub
			super.onHiddenChanged(hidden);
			if (mCanDataBaseDecorder != null) {
				mCanDataBaseDecorder.fragmentHidden(AirSeathotSetFragment_GS4.class.getName(),hidden);
			}
			CanAirWindow proData = CanApp.GetInstance().getAirWindow();
			if (!hidden) {
				if (proData != null) {
					proData.mCanShowAirWindow = false;
					proData.HideMsg();
					updateUI();
				}
			} else {
				if (proData != null) {
					proData.mCanShowAirWindow = true;
					
				}
			}
		}
}
