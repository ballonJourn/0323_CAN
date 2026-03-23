package com.hcn.autocan.oudi.haima;

import android.content.Context;
import android.os.Message;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.ford.Fragment_AirSetMondeo;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.raise.HaiMaM8.CanbusData_M8;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.Util;

/**
 * Created by xieyuguang
 * Date: 2020/11/2
 * Description:
 * 竖屏
 * 文档：17款福美来，海马S7，S5young串口通信协议V1.02.003.pdf
 */
public class OD_HaimaDecoder extends CanDataBaseDecorder {

	private CanbusData_M8 mCanbusData;

	int [] AIR_INVISIBLE_ID= {
			R.id.air_set_ac_max,
			R.id.air_set_ion,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_wind_up,
			R.id.air_set_dual,
	};
	int [] VISIBLE_ID= {
			R.id.air_set_wind_up_down,
			R.id.air_set_wind_down,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_mode,
	};
	int[][] menu = {
			{ R.drawable.can_air, R.string.main_carAir },
			{ R.drawable.can_panorama, R.string.panoram },
	};
	protected CanAirWindowDisp mAirView;
	private IAir air_obj;
	private CanRadarVedioWindow.RadarOnClick mRadarOnClick;

	public OD_HaimaDecoder(Context mContext) {
		super(mContext);
		mCanbusData = (CanbusData_M8) getCanbusData();

		air_obj=new AIR();
		air_obj.setVisibleID(VISIBLE_ID);
		air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);

		mDoorView = new CanDoorWindow(R.layout.door_layout);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
		mRadarVedioView.SetRadarDisplay(2, false);

		mRadarOnClick = new MyRadarOnClick();
		mRadarVedioView.setRadarOnClick(mRadarOnClick);
		mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
			@Override
			public void OnTouch(View v, MotionEvent  event) {
				switch(event.getAction()) {
					case MotionEvent.ACTION_DOWN:
						layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
						layout_360_ctrl.setVisibility(View.VISIBLE);
						layout_360_ctrl=null;
						ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
						camera_close.setVisibility(View.VISIBLE );
						camera_close=null;
						imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
						imgv.setVisibility(View.GONE);
						Button btn_temp;
						btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
						btn_temp.setVisibility(View.VISIBLE );
						btn_temp.setText(R.string.raz_chAn_cam_front);
						LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(150,60);
						if(Util.getProp("persist.sys.hcnport", "0").equals("1")) {
							lp.topMargin=350;
						}else {
							lp.topMargin=30;
						}
						btn_temp.setLayoutParams(lp);

						btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
						btn_temp.setVisibility(View.VISIBLE );
						btn_temp.setText(R.string.raz_chAn_cam_rear);

						btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
						btn_temp.setVisibility(View.VISIBLE );
						btn_temp.setText(R.string.raz_chAn_cam_left);

						btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
						btn_temp.setVisibility(View.GONE );

						btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
						btn_temp.setVisibility(View.VISIBLE );
						btn_temp.setText(R.string.raz_chAn_cam_right);

						btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);

						btn_temp.setText(R.string.rs_hm_assist_line_close);
						if(mCanbusData.getAssist_line()==1) {
							btn_temp.setText(R.string.rs_hm_assist_line_open);
						}else {
							btn_temp.setText(R.string.rs_hm_assist_line_close);
						}
						btn_temp.setVisibility(View.VISIBLE );

						mHandler.removeMessages(DISMISS_ICON);
						mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
						break;
					case MotionEvent.ACTION_MOVE:
						break;
					case MotionEvent.ACTION_UP:
						break;
				}
			}
		});
	}

	@Override
	public void RequestData() {

	}

	@Override
	public CanBaseData getCanbusData() {
		if(mCanbusData == null){
			mCanbusData = new CanbusData_M8();
		}
		return mCanbusData;
	}

	@Override
	public int[][] getMainMenuItemData() {
		return menu;
	}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if (canActivity == null) {
			return;
		}
		if(imageID == R.drawable.can_air) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		}
		if( imageID == R.drawable.can_panorama) {
			sendStringCmd("8B0101");
			handle360Video(true);
		}
	}

	private byte [] airArr = null;
	@Override
	public boolean ParseData(byte[] pData, int size) {
		switch(pData[0]){
			case 0x21:
				if(pData[3] == 0x01){
					handleSWCPress(pData[2]&0xFF);
				}else if(pData[3] == 0x00){
					handleSWCRelease(mCurrentSWCKeyCode);
				}
				break;
			case 0x22://面板按键灰掉
				break;
			case 0x23:
				if(!Util.checkDiff(pData,airArr,pData[1],2)){
					return false;
				}
				ReadAirInfo(pData, size);
				airArr=pData;
				mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
				NotifyUI(mCanbusData, pData[1]);
				break;
			case 0x28:
				ReadDoorInfo(pData, size);
				break;
			case 0x29:
				readAngleInfo(pData);
				break;
			case 0x50:
				Read360Info(pData, size);
				break;
			case 0x7F:
				updateVersionInfo(mCanbusData, pData, size);
				break;
		}
		return false;
	}

	@Override
	public void handleSWCPress(int keycode) {
		if(mCurrentSWCKeyCode != 0x00)
			return;//还没有释放按键

		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);
		switch (keycode) {
			case 0x01:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x02:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x03:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x04:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x06:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x07:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x09:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				break;
			case 0x0A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				break;
		}
	}

	@Override
	public void handleSWCRelease(int keycode) {
		if (!mbSWCLongPress) {
			if (mCurrentSWCKeyCode == OpandoraKeyIndex.KEY_POWER) {
				PerformSWCKey(OpandoraKeyIndex.KEY_MUTE);
			} else {
				PerformSWCKey(mCurrentSWCKeyCode);
			}
		}
		mbSWCLongPress = false;
		mHandler.removeMessages(SWC_LONG_PRESS);
		mCurrentSWCKeyCode = 0;
		mSWCKeyIntervalTime = 0;
	}

	@Override
	public void handleSWCLongPress() {
		super.handleSWCLongPress();
		mSWCKeyIntervalTime = System.currentTimeMillis();
	}

	private static final int DISMISS_ICON=2;
	@Override
	public void HandleCanbusMessage(Message msg) {
		switch (msg.what) {
			case DISMISS_ICON:
				layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
				layout_360_ctrl.setVisibility(View.GONE);
				layout_360_ctrl = null;
				imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
				imgv.setVisibility(View.GONE);
				ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
				camera_close.setVisibility(View.GONE);
				break;
		}
	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode,
			int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum,
			String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {

	}

	@Override
	public boolean RadioInfo() {
		return false;
	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {

	}

	@Override
	public void eqBalanceInfoChang() {

	}

	//空调相关
	public IAir getAirBean() {
		if(air_obj==null)
		{
			air_obj=new AIR();
		}
		return air_obj;
	}
	public CanAirWindowDisp getAirWindow() {
		if(mAirView==null)
		{
			mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
		}
		return  mAirView;
	}
	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub
		byte [] cmd=new byte[4];
		cmd[0]=(byte) 0x8A;
		cmd[1]=0x02;
		cmd[2]=(byte) 0x00;
		cmd[3]=0x01;
		switch(v.getId()) {
			case R.id.air_set_air_off_on:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmd[2]=(byte) 0x00;
					cmd[3]=0x01;
					sendCmdToCan(cmd,cmd.length);
				}
				break;
			case R.id.air_set_wind_mode:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmd[2]=(byte) 0x03;
					cmd[3]=0x01;
					sendCmdToCan(cmd,cmd.length);
				}
				break;
			case R.id.air_set_auto:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					if(air_obj.getAutoMode()==1) {
						cmd[2]=(byte) 0x09;
						cmd[3]=0x02;
						sendCmdToCan(cmd,cmd.length);
					}else {
						cmd[2]=(byte) 0x09;
						cmd[3]=0x01;
						sendCmdToCan(cmd,cmd.length);
					}
				}
				break;
			case R.id.air_set_fornt_heat:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					if(air_obj.getFrontDisFog()==1) {
						cmd[2]=(byte) 0x07;
						cmd[3]=0x02;
						sendCmdToCan(cmd,cmd.length);
					}else {
						cmd[2]=(byte) 0x07;
						cmd[3]=0x01;
						sendCmdToCan(cmd,cmd.length);
					}
				}
				break;
			case R.id.air_set_back_heat:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					if(air_obj.getRearDisFog()==1) {
						cmd[2]=(byte) 0x06;
						cmd[3]=0x02;
						sendCmdToCan(cmd,cmd.length);
					}else {
						cmd[2]=(byte) 0x06;
						cmd[3]=0x01;
						sendCmdToCan(cmd,cmd.length);
					}
				}
				break;
			case R.id.air_set_cycle_btn:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					if(air_obj.getCycleMode()==1) { //if in ,then to out
						cmd[2]=(byte) 0x05;
						cmd[3]=0x01;
						sendCmdToCan(cmd,cmd.length);
					}else {
						cmd[2]=(byte) 0x05;
						cmd[3]=0x02;
						sendCmdToCan(cmd,cmd.length);
					}
				}
				break;
			case R.id.air_set_ac:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					if(air_obj.getACFlag()==1) {
						cmd[2]=(byte) 0x04;
						cmd[3]=0x02;
						sendCmdToCan(cmd,cmd.length);
					}else {
						cmd[2]=(byte) 0x04;
						cmd[3]=0x01;
						sendCmdToCan(cmd,cmd.length);
					}
				}
				break;
			case R.id.air_set_wind_palle:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmd[2]=(byte) 0x08;
					cmd[3]=0x01;
					sendCmdToCan(cmd,cmd.length);
				}
				break;
			case R.id.air_set_wind_down:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmd[2]=(byte) 0x08;
					cmd[3]=0x03;
					sendCmdToCan(cmd,cmd.length);
				}
				break;
			case R.id.air_set_wind_up_down:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmd[2]=(byte) 0x08;
					cmd[3]=0x04;
					sendCmdToCan(cmd,cmd.length);
				}
				break;
			case R.id.air_set_wind_pall_down:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmd[2]=(byte) 0x08;
					cmd[3]=0x02;
					sendCmdToCan(cmd,cmd.length);
				}
				break;
			case R.id.air_set_fan_add:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmd[2]=(byte) 0x01;
					cmd[3]=0x01;
					sendCmdToCan(cmd,cmd.length);
				}
				break;
			case R.id.air_set_fan_dec:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmd[2]=(byte) 0x01;
					cmd[3]=0x02;
					sendCmdToCan(cmd,cmd.length);
				}
				break;
			case R.id.air_set_left_t_add:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmd[2]=(byte) 0x02;
					cmd[3]=0x01;
					sendCmdToCan(cmd,cmd.length);
				}
				break;
			case R.id.air_set_left_t_dec:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmd[2]=(byte) 0x02;
					cmd[3]=0x02;
					sendCmdToCan(cmd,cmd.length);
				}
				break;
		}
		if(event.getAction()==MotionEvent.ACTION_UP) {
			cmd[3]=0x00;
			sendCmdToCan(cmd,cmd.length);
		}
		return super.callBackOnTouch(v, event);
	}

	private void ReadAirInfo(byte[] pData, int size) {
		air_obj.airPower(Util.getData(pData[2], 7, 7));
		air_obj.AC(Util.getData(pData[2], 6, 6));
		if(Util.getData(pData[2],5,5)==1) {
			air_obj.cycleMode(1);
		}else {
			air_obj.cycleMode(2);
		}

		air_obj.autoMode(Util.getData(pData[2], 3, 3));
		air_obj.rearDisFog(Util.getData(pData[2],1,1));
		air_obj.frontDisFog(Util.getData(pData[2],0,0));

		air_obj.windMode(dealWindMode(Util.get1byteToShort(pData[3])));
		air_obj.windLevelMax(7);
		air_obj.windLevel(Util.get1byteToShort(pData[4]));

		int temp_left ;
		//数值
		temp_left=Util.get1byteToShort(pData[6]);
		if(temp_left==0x00) {
			air_obj.setLeftTemp( "LO");
		}else if(temp_left==0x1E) {
			air_obj.setLeftTemp( "HI");
		}else {
			float temp  = (17.5f+0.5f*temp_left);
			air_obj.setLeftTemp(temp+"℃");
		}
		air_obj.setRightTemp( "ONE");
		//隔条 不用
//		temp_left=Util.get1byteToShort(pData[5]);
//		air_obj.setLeftTemp(""+temp_left+getStr(R.string.hw_haval_air_level));
//		air_obj.setRightTemp("ONE");

		if ( CanApp.air_show&&air_obj.getWind_level()>0) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
	}
	private int dealWindMode(int data) {
		switch(data) {
			case 0x01:
				return MyContants.WM_PARALLEL;
			case 0x02:
				return MyContants.WM_PARALLEL_DOWN;
			case 0x3:
				return MyContants.WM_DOWN;
			case 0x04:
				return MyContants.WM_UP_DOWN;
			case 0x05:
				return MyContants.WM_UP;
		}
		return 0;
	}

	int old_door_data;
	private void ReadDoorInfo(byte[] pData, int size) {
		//mDoorView.mFront=Util.getData(pData[2],2,2);
		mDoorView.mRear=Util.getData(pData[2],3);
		mDoorView.mRearLeft=Util.getData(pData[2],4);
		mDoorView.mRearRight=Util.getData(pData[2],5);
		mDoorView.mFrontLeft=Util.getData(pData[2],6);
		mDoorView.mFrontRight=Util.getData(pData[2],7);

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0 ) {
			mDoorView.HideMsg();
		} else {
			if(old_door_data!=Util.getData(pData[2], 3, 7))
				mDoorView.RefreshWithoutTimeout();
		}
		old_door_data=Util.getData(pData[2], 3, 7);
	}

	private void readAngleInfo(byte[] pData) {
		int eps =Util.get2byteToInt(pData[2], pData[3]);
		eps=eps-0x1E40;
		eps=eps/100;
		int direction =1;
		if(eps>0) {
			direction=1;
		}else {
			direction=-1;
			eps=-eps;
		}
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
	}

	private void Read360Info(byte[] pData, int size) {
		// TODO Auto-generated method stub
		mCanbusData.setAssist_line(Util.getData(pData[3], 6, 6));
		updateRadarViewStatus();
		if(Util.getData(pData[2], 7, 7)==1) {
			handle360Video(true);
		}else {
			handle360Video(false);
		}
	}

	private  ImageButton imgv=null;
	private LinearLayout layout_360_ctrl=null;
	class MyRadarOnClick implements CanRadarVedioWindow.RadarOnClick {
		@Override

		public void OnClick(View v, int value, boolean fromUser) {

			switch (v.getId()) {
				case R.id.camera_change:

					break;
				case R.id.crtl_360_front:
					sendStringCmd("8B0103");
					break;
				case R.id.crtl_360_rear:
					sendStringCmd("8B0104");
					break;
				case R.id.crtl_360_left:
					sendStringCmd("8B0105");
					break;
				case R.id.crtl_360_right:
					sendStringCmd("8B0106");
					break;
				case R.id.crtl_360_left_right:
					break;
				case R.id.btn_hide_right_radar:
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
					break;
				case R.id.btn_show_right_radar:
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
					break;
				case R.id.crtl_360_vision_set:
					if(mCanbusData.getAssist_line()==1) {
						sendStringCmd("8B0108");
					}else {
						sendStringCmd("8B0107");
					}
					updateRadarViewStatus();
					break;
				case R.id.camera_close:
					sendStringCmd("8B0102");
					handle360Video(false);
					break;
				default:
					break;
			}
			mHandler.removeMessages(DISMISS_ICON);
			mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
		}
	}

	private void updateRadarViewStatus(){
		mHandler.post(new Runnable() {
			@Override
			public void run() {
				Button  btn_temp=(Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
				if(mCanbusData.getAssist_line()==1) {
					btn_temp.setText(R.string.rs_hm_assist_line_open);
				}else {
					btn_temp.setText(R.string.rs_hm_assist_line_close);
				}
			}
		});
	}

	@Override
	public void dealAirSet() {
		if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
			CanApp.GetInstance().getActivity().finish();
		} else {
			Util.goToFragment(mServiceContext,
					Fragment_AirSetMondeo.class.getName());
		}

	}
}
