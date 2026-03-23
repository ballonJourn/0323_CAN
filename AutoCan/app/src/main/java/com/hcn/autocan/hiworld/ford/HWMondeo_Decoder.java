/**
 *
 */
package com.hcn.autocan.hiworld.ford;

import java.io.UnsupportedEncodingException;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Timer;

import static android.carsource.McuConstant.*;

import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.gm.setting.HW_SettingFragmet;
import com.hcn.autocan.hiworld.gm.tpms.ITpms;
import com.hcn.autocan.hiworld.gm.tpms.TPMS;
import com.hcn.autocan.hiworld.gm.tpms.TpmsFragment;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.common.*;

import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.IMenuItem;
import com.hcn.autocan.hiworld.gm.setting.ISettingItem;
import com.hcn.autocan.hiworld.gm.setting.MenuItem;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.gm.setting.SettingItem;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.base.CanDataBaseDecorder.BTinfo;
import com.hcn.base.CanDataBaseDecorder.BTinfo2;
import com.hcn.base.CanDataBaseDecorder.MediaInfo;
import com.hcn.base.CanDataBaseDecorder.RadioInfoData;
import com.hcn.util.Util;
import com.hcn.util.Utility;
import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.RelativeLayout;

/**
 * @author lhr
 *2018-09-03
 */
public class HWMondeo_Decoder extends   CanDataBaseDecorder{
	private String TAG=MyContants.TAG+"Mondeo->";
	protected CanAirWindowDisp mAirView = null;
	private IAir air_obj;
	private HWCanBusData_ford mCanbusData;
	private FrontRadarWindow mFrontRadarView = null;
	int[][] Menu = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_air, R.string. main_carAir },
	};
	int[][] Menu_21 = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_info,R.string.main_carinfo},
			{ R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_air, R.string. main_carAir },
			{ R.drawable.can_cabin_n, R.string.auxiliarySeat}
	};

	int [] AIR_INVISIBLE_ID= {
			R.id.air_set_cycle_auto
	};

	int [] VISIBLE_ID= {
			R.id.air_set_max_front,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_steer,
			R.id.air_set_front_glass
	};
	/**
	 * @param mContext
	 */
	public HWMondeo_Decoder(Context mContext) {
		super(mContext);
		// TODO Auto-generated constructor stub
		mCanbusData = new HWCanBusData_ford();
		air_obj=new AIR();
		air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		air_obj.setVisibleID(VISIBLE_ID);
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
		mRadarVedioView.SetRadarDisplay(0, true);
		mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
		mDoorView = new CanDoorWindow(R.layout.door_layout);

		InitSetting();
	}

	@Override
	public void RequestData() {
		// TODO Auto-generated method stub
		byte[]  cmdSend =new byte[4];
		cmdSend[0]=0x02;
		cmdSend[1]=0x24;
		cmdSend[2]=0x13;  //13蒙迪欧 与18 翼博 、21蒙迪欧
		cmdSend[3]=0x03;

		sendCmdToCan(cmdSend,4);

		cmdSend[1]=0x6A;
		cmdSend[2]=0x01;
		cmdSend[3]=(byte) 0xF0;
		sendCmdToCan(cmdSend,4);

		cmdSend[1]=0x6A;
		cmdSend[2]=0x01;
		cmdSend[3]=(byte) 0x68;
		sendCmdToCan(cmdSend,4);
	}

	private byte[] carInfo=null ;
	private byte[] airInfo=null;
	private byte[] panelInfo=null;
	private byte[] pannelArr=null;
	private byte[] knobArr=null;
	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub
		switch(pData[1])
		{
			case 0x11:
				if(!Util.checkDiff(pData,carInfo,pData[0],2)) {
					return false;
				}
				ReadCarInfo(pData, size);
				carInfo=pData;
				break;
			case 0x12:
				ReadDoorInfo(pData, size);
				break;
			case 0x21:
				if(!Util.checkDiff(pData,pannelArr,pData[0],2))
				{
					return false;
				}
				release_type=2;
				if((pData[3] & 0xff) == 1){
					press_type=2;
					panelClick(pData[2] & 0xFF);
				}else{
					handleSWCRelease(mCurrentSWCKeyCode);
				}
				pannelArr=pData;
				break;
			case 0x22:
				if(!Util.checkDiff(pData,knobArr,pData[0],2))
				{
					return false;
				}
				knobArr=pData;
				ReadKnob(pData, size);
				break;
			case 0x31:
				if(!Util.checkDiff(pData,airInfo,pData[0],2))
				{
					return false;
				}
				ReadAirInfo(pData, size);
				airInfo=pData;

				mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
				NotifyUI(mCanbusData, pData[1]);
				break;
			case 0x41:
				ReadRadarInfo(pData, size);
				break;
			case (byte) 0xF0:
				updateVersionInfo(mCanbusData,pData, size);
				break;
			case 0x68:
				ReadSettingInfo(pData, size);
				break;
			//18蒙迪欧
		/*case 0x21://面板
			if(!Util.checkDiff(pData,panelInfo,pData[0],2))
			{
				return false;
			}
			readPanelInfo(pData, size);

			panelInfo=pData;
			break;//旋钮
		case 0x22:
			readKnobInfo(pData, size);
			break;*/
			case 0x32://车速转速数据
			case 0x34://油耗
				readCarInfo(pData, size);
				break;
			case 0x3F:
				break;//车速转速使能位
			case 0x48://胎压
				ReadTpmsInfo(pData, size);
				break;
			case 0x61:
				readSettingInfo2(pData, size);
				break;
			case 0x23:
				readAirSetting(pData,size);
		}
		return false;
	}
	ISettingItem itemAirSetting=new SettingItem();

	private void readAirSetting(byte[] pData, int size){
		itemAirSetting.setItemIndex( 2* ((pData[2] & 0xff) - 1) + ((pData[3] & 0xff) - 1) );

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	private int currentPanelKey=0;
	private void panelClick(int keycode) {
		// TODO Auto-generated method stub
		if(mCurrentSWCKeyCode != 0
				||mbSWCLongPress==true){
			return;
		}

		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);

		switch(keycode){
			case 0x01:  //power 短按是静音 长按是power。
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x02:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x03:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
//             case 0x04:
//            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
//            	 break;
			case 0x05:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
				break;
			case 0x06:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
				break;

//             case 0x08:
//            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
//            	 break;
			case 0x09:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x0A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_1;
				break;
			case 0x0B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_2;
				break;
			case 0x0C:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_3;
				break;
			case 0x0D:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_4;
				break;
			case 0x0E:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_5;
				break;
			case 0x0F:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_6;
				break;
			case 0x10:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x11:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
				break;
			case 0x12:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x13:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_TIME_SET;
				break;
			case 0x15:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AS;
				break;
			case 0x16:
				//	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_SMART_ENTER;
				break;
			case 0x17:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x18:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x19:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x1A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
//             case 0x1B: //up left
//             mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
//            	 break;
//             case 0x1C: //up right
//            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
//            	 break;
//             case 0x1D: //down left
//            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
//            	 break;
//             case 0x1E://down right
//            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
//            	 break;
			case 0x1F:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
				break;
			case 0x20:
			case 0x21:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;
			case 0x24:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x28:
				//长安挂断。短按接听。
//            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				// currentPanelKey=0x28;
				if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
						BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
				{
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				}else
				{
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x29:
				//mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_ENTER;
				break;
			case 0x2A: //ok 映射为 play pause
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x2B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
				break;
			case 0x2C:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x2D:
				mCurrentSWCKeyCode = K_BAND;
				break;
			case 0x2E:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;
			case 0x30:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_7;
				break;
			case 0x31:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_8;
				break;
			case 0x32:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_9;
				break;
			case 0x33:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_0;
				break;
			case 0x3A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
				break;
			case 0x3B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x3C:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_STEP_DOWN;
				// mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x3D:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_STEP_UP;
				//mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x3E:
				mCurrentSWCKeyCode = K_SCAN;
				break;
			case 0x3F:
				//20250218 售后改为home
				mCurrentSWCKeyCode = K_HOME;
				break;
			case 0x40:
				mCurrentSWCKeyCode = K_BACKLIGHT;
				break;
			default:
				break;
		}
	}

	int old_knob=0;
	private void ReadKnob(byte[] pData, int size) {
		// TODO Auto-generated method stub
		switch(pData[2])
		{
			case 1:
				if(pData[3]-old_knob>0)
				{
					old_knob=Math.abs(pData[3]-old_knob);
					goToOffset(old_knob,  OpandoraKeyIndex.KEY_VOL_ADD);
				} else if(pData[3]-old_knob<0)
				{
					old_knob=Math.abs(pData[3]-old_knob);
					goToOffset(old_knob ,  OpandoraKeyIndex.KEY_VOL_DEC);
				}

				break;
			case 2:
			case 3:
			case 4:
			case 5:
				//正旋
				if (pData[3] - old_knob > 0) {
					old_knob = Math.abs(pData[3] - old_knob);
					goToOffset(old_knob, OpandoraKeyIndex.KEY_SEEK_DOWN);

				} else if (pData[3] - old_knob < 0) {
					old_knob = Math.abs(pData[3] - old_knob);
					goToOffset(old_knob, OpandoraKeyIndex.KEY_SEEK_UP);
				}
				break;
		}
		old_knob = pData[3];
	}

	private ArrayList<ITpms>mITpms = new ArrayList<ITpms>();
	private void ReadTpmsInfo(byte[] pDate,int size){
		TPMS.setCommontMsg(getTpmsWarnString(pDate[2]));
		if (mITpms.size() == 0) {
			TPMS tpms = new TPMS(mServiceContext);
			tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
			mITpms.add(tpms);
			tpms = new TPMS(mServiceContext);
			tpms.setTpmsIndex(MyContants.TYRE_FRONT_RIGHT);
			mITpms.add(tpms);
			tpms = new TPMS(mServiceContext);
			tpms.setTpmsIndex(MyContants.TYRE_REAR_LEFT);
			mITpms.add(tpms);
			tpms = new TPMS(mServiceContext);
			tpms.setTpmsIndex(MyContants.TYRE_REAR_RIGHT);
			mITpms.add(tpms);
		}

		mITpms.get(MyContants.TYRE_FRONT_LEFT).setPressureStr(getTpmsString(pDate[4],pDate[5]));
		mITpms.get(MyContants.TYRE_FRONT_RIGHT).setPressureStr(getTpmsString(pDate[6],pDate[7]));
		mITpms.get(MyContants.TYRE_REAR_LEFT).setPressureStr(getTpmsString(pDate[8],pDate[9]));
		mITpms.get(MyContants.TYRE_REAR_RIGHT).setPressureStr(getTpmsString(pDate[10],pDate[11]));
		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		NotifyUI(mCanbusData, 0);
	}

	@Override
	public ArrayList<ITpms> getTpms(){
		return mITpms;
	}

	private String getTpmsString(byte dataH,byte dataL){
		String string = "--.--";
		int value = Util.get2byteToInt(dataH,dataL);
		if (value == (byte)0xffff) {

		}
		else {
			string = String.format("%.1f", value * 0.1f)+ "KPa";
		}
		return string;
	}
	private String getTpmsWarnString(int data){
		String string = "";
		switch (data) {
			case 0x00:
				string = "";
				break;
			case 0x01:
				string = mServiceContext.getString(R.string.tpms_warm_commont1);
				break;
			case 0x02:
				string = mServiceContext.getString(R.string.tpms_warm_commont2);
				break;
			case 0x03:
				string = mServiceContext.getString(R.string.tpms_warm_commont3);
				break;
			case 0x04:
				string = mServiceContext.getString(R.string.tpms_warm_commont4);
				break;
			case 0x05:
				string = mServiceContext.getString(R.string.tpms_warm_commont5);
				break;
			case 0x06:
				string = mServiceContext.getString(R.string.tpms_warm_commont6);
				break;
			default:
				break;
		}
		return string;
	}

	//油耗里程信息
	ArrayList<ICarInfoItem> myCarInfoList = new ArrayList<ICarInfoItem>();
	@Override
	public ArrayList<ICarInfoItem> getCarInfoList(){
		return myCarInfoList;
	}
	//续航里程
	ICarInfoItem item_0x3402= new CarInfoItem();
	//总里程
	ICarInfoItem item_0x3404= new CarInfoItem();
	ICarInfoItem item_EngineSpeed= new CarInfoItem();
	ICarInfoItem item_InstenSpeed= new CarInfoItem();
	private void readCarInfo(byte[] pData, int size) {
		if(myCarInfoList==null) {
			myCarInfoList=new ArrayList<ICarInfoItem>();
		}
		myCarInfoList.clear();
		if (pData[1]==0x32){
			int mEngineSpeed = Util.get2byteToInt(pData[4],pData[5]);
			int mInstenSpeed = Util.get2byteToInt(pData[6],pData[7]);

			item_EngineSpeed.setTitle(getStr(R.string.HWN_Rotation));
			if((pData[4] & 0xff) == 0xff && (pData[5] & 0xff) == 0xff){
				item_EngineSpeed.setValue("--");
			}else {
				item_EngineSpeed.setValue(mEngineSpeed + " r/min");
			}
			if (!myCarInfoList.contains(item_EngineSpeed)) {
				myCarInfoList.add(item_EngineSpeed);
			}

			item_InstenSpeed.setTitle(getStr(R.string.raise_instant_speed));
			if((pData[6] & 0xff) == 0xff && (pData[7] & 0xff) == 0xff){
				item_InstenSpeed.setValue("--");
			}else {
				item_InstenSpeed.setValue(mInstenSpeed + " km/h");
			}
			if (!myCarInfoList.contains(item_InstenSpeed)) {
				myCarInfoList.add(item_InstenSpeed);
			}
		}else if(pData[1]==0x34){
			float lefttrip= (Util.get1byteToShort(pData[4])*256+Util.get1byteToShort(pData[5]));
			item_0x3402.setTitle(getStr(R.string.lefttrip));
			if(lefttrip==0xffff) {
				item_0x3402.setValue("_._");
			}else{
				item_0x3402.setValue(Util.floatCutOne(lefttrip)+"");
			}
			if (!myCarInfoList.contains(item_0x3402)) {
				myCarInfoList.add(item_0x3402);
			}

			float sum_mile= (Util.get3byteTofloat(pData[6],pData[7],pData[8])) /10;
			Log.i("hkh", "sum_mile :"+sum_mile);
			item_0x3404.setTitle(getStr(R.string.hw_jac_sum_mile));
			if(sum_mile==0xffff) {
				item_0x3404.setValue("_._");
			}else{
				item_0x3404.setValue(Util.floatCutOne(sum_mile)+"");
			}
			if (!myCarInfoList.contains(item_0x3404)) {
				myCarInfoList.add(item_0x3404);
			}
		}


		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 0);
	}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity,imageID);
		if (canActivity == null) {
			return;
		}
		if (imageID == R.drawable.can_setting) {
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		} else if (imageID == R.drawable.can_air) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		} else if (imageID == R.drawable.can_tpms) {
			canActivity.switchFragment(TpmsFragment.class.getName());
		}else if(imageID == R.drawable.can_info){
			canActivity.switchFragment(CarInfoUIFragment.class.getName());
		}else if(imageID == R.drawable.can_cabin_n){
			mCanbusData.backAndBottomVisible=1;
			canActivity.switchFragment(FordChairSettingFragment.class.getName());
		}
	}

	private void readSettingInfo2(byte[] pData, int size){

		item_upgradeMode.setItemIndex(Util.getData(pData[2],0));
		if(pData[4] <8 && pData[4]>=0) {
			item_envlight.setItemIndex(pData[4]);
		}

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);

		mCanbusData.driverBack = Util.getData(pData[6],4,7) + 1;
		mCanbusData.driverBottom = Util.getData(pData[6],0,3) + 1;
		mCanbusData.driverL = Util.getData(pData[7],4,7) + 1;
		mCanbusData.driverM = Util.getData(pData[7],0,3) + 1;
		mCanbusData.driverH = Util.getData(pData[8],4,7) + 1;
		mCanbusData.driverBackStatus = Util.getData(pData[8],2,3);
		mCanbusData.driverLowStatus = Util.getData(pData[8],0,1);

		mCanbusData.copilotL = Util.getData(pData[9],4,7) + 1;
		mCanbusData.copilotM = Util.getData(pData[9],0,3) + 1;
		mCanbusData.copilotH = Util.getData(pData[10],4,7) + 1;
		mCanbusData.copilotBack = Util.getData(pData[3],4,7) + 1;
		mCanbusData.copilotBottom = Util.getData(pData[3],0,3) + 1;
		mCanbusData.copilotBackStatus = Util.getData(pData[10],2,3);
		mCanbusData.copilotLowStatus = Util.getData(pData[10],0,1);

		mCanbusData.setRefreshType(CanBaseData.CanSeatMassage);
		NotifyUI(mCanbusData, 0);
	}

	private void readKnobInfo(byte[] pData, int size){
		if(pData[2] == 0x01){
			if(pData[3] == 0x01){
				PerformSWCKey(OpandoraKeyIndex.KEY_VOL_ADD);
			}else if(pData[3] == 0x03){
				PerformSWCKey(OpandoraKeyIndex.KEY_VOL_ADD);
				PerformSWCKey(OpandoraKeyIndex.KEY_VOL_ADD);
				PerformSWCKey(OpandoraKeyIndex.KEY_VOL_ADD);
			}else if(pData[3] == (byte)0xFF){
				PerformSWCKey(OpandoraKeyIndex.KEY_VOL_DEC);
			}else if(pData[3] == (byte)0xFD){
				PerformSWCKey(OpandoraKeyIndex.KEY_VOL_DEC);
				PerformSWCKey(OpandoraKeyIndex.KEY_VOL_DEC);
				PerformSWCKey(OpandoraKeyIndex.KEY_VOL_DEC);
			}
		}
		if(pData[2] == 0x02){
			if(pData[3] == 0x01){
				PerformSWCKey(OpandoraKeyIndex.KEY_SMART_CCW);
			}else if(pData[3] == 0x03){
				PerformSWCKey(OpandoraKeyIndex.KEY_SMART_CCW);
				PerformSWCKey(OpandoraKeyIndex.KEY_SMART_CCW);
				PerformSWCKey(OpandoraKeyIndex.KEY_SMART_CCW);
			}else if(pData[3] == (byte)0xFF){
				PerformSWCKey(OpandoraKeyIndex.KEY_SMART_CW);
			}else if(pData[3] == (byte)0xFD){
				PerformSWCKey(OpandoraKeyIndex.KEY_SMART_CW);
				PerformSWCKey(OpandoraKeyIndex.KEY_SMART_CW);
				PerformSWCKey(OpandoraKeyIndex.KEY_SMART_CW);
			}
		}
	}



	/**
	 * @param pData
	 * @param size
	 */
	private void ReadSettingInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		if(Util.getData(pData[3], 7, 7)==1)
		{
			item_mile_unit.setItemIndex(1);
		}else
		{
			item_mile_unit.setItemIndex(0);
		}

		if(Util.getData(pData[3], 3, 3)==1)
		{
			item_language.setItemIndex(1);
		}else
		{
			item_language.setItemIndex(0);
		}

		if(Util.getData(pData[3], 4, 4)==1)
		{
			tempUnit=0;
			item_temp.setItemIndex(1);
		}else
		{
			tempUnit=1;
			item_temp.setItemIndex(0);
		}

		InitSetting();
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	ISettingItem item_language ;
	ISettingItem item_temp;
	ISettingItem item_mile_unit;
	ISettingItem item_envlight;
	ISettingItem item_upgradeMode;

	ArrayList<ISettingItem> privateList ;
	IMenuItem menuPrivate ;
	ArrayList<IMenuItem> allMenu;

	private void InitSetting()
	{
		//init setting data
		if(allMenu==null)
		{
			allMenu=new ArrayList<IMenuItem>();
			item_language=new SettingItem();
			item_temp=new SettingItem();
			item_mile_unit=new SettingItem();
			item_envlight= new SettingItem();
			item_upgradeMode = new SettingItem();
			privateList=new ArrayList<ISettingItem>();
			menuPrivate=new MenuItem();
			item_language.setItemIndex(1);
		}

		itemAirSetting.setItemTitle(getStr(R.string.airset));
		String[][] airSet = {
				{getStr(R.string.str_mondeo_manual) + " " + getStr(R.string.str_left_air_conditioner),
						getStr(R.string.str_mondeo_manual) + " " + getStr(R.string.str_right_air_conditioner),
						getStr(R.string.str_mondeo_automatic) + " " + getStr(R.string.str_left_air_conditioner),
						getStr(R.string.str_mondeo_automatic) + " " + getStr(R.string.str_right_air_conditioner),
				},
				{ "022A0101","022A0102","022A0201","022A0202",
				}};
		itemAirSetting.setItemDialogStr(airSet);

		item_language.setItemTitle(getStr(R.string.hw_gm_private_language));
		String[][] str_language=
				{{getStr(R.string.hw_gm_private_lang_ch),getStr(R.string.hw_gm_private_lang_eng)}
						,{"026D0500","026D0501"}};
		item_language.setItemDialogStr(str_language);

		item_temp.setItemTitle(getStr(R.string.hw_ford_temp));
		String[][] str_temp=
				{{getStr(R.string.hw_ford_temp_c),getStr(R.string.hw_ford_temp_f)}
						,{"026D0400","026D0401"}};
		item_temp.setItemDialogStr(str_temp);

		item_mile_unit.setItemTitle(getStr(R.string.hw_ford_mile_unit));
		String[][] mile_unit=
				{{getStr(R.string.hw_ford_kmile),getStr(R.string.hw_ford_mile)}
						,{"026D0100","026D0101"}};
		item_mile_unit.setItemDialogStr(mile_unit);

		item_envlight.setItemTitle(getStr(R.string.AmbientLightColor));
		String[][] envlight=
				{	{getStr(R.string.HDF1_OFF)
						,getStr(R.string.raise_atmos_lamp_blue1)
						,getStr(R.string.raise_atmos_lamp_orange)
						,getStr(R.string.raise_atmos_lamp_blue2)
						,getStr(R.string.raise_atmos_lamp_red)
						,getStr(R.string.raise_atmos_lamp_green)
						,getStr(R.string.raise_atmos_lamp_blue3)
						,getStr(R.string.raise_atmos_lamp_purple)}
						,{"046F03000000","046F03010000","046F03020000","046F03030000","046F03040000","046F03050000","046F03060000","046F03070000"}};
		item_envlight.setItemDialogStr(envlight);

		item_upgradeMode.setItemTitle(getStr(R.string.str_iap_upgrade_mode));
		String[][] strUpgradeMode = {
				{getStr(R.string.str_protocol_box_upgrade),getStr(R.string.str_air_box_upgrade),},
				{"046F13000000","046F13010000",}
		};
		item_upgradeMode.setItemDialogStr(strUpgradeMode);

		privateList.clear();

		privateList=addToSettingItem(privateList, item_language);
		privateList=addToSettingItem(privateList, item_mile_unit);
		privateList=addToSettingItem(privateList, item_temp);
		privateList=addToSettingItem(privateList, item_envlight);
		privateList=addToSettingItem(privateList, item_upgradeMode);
		privateList = addToSettingItem(privateList, itemAirSetting);

		menuPrivate.setMenuTitle(getStr(R.string.hw_gm_private_set));
		menuPrivate.setSettingItem(privateList);
		allMenu=addToMenu(allMenu, menuPrivate);
	}

	@Override
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}

	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub

	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex,
	                         int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname,
	                         int mHour, int mMinute, int mSecond) {
		// TODO Auto-generated method stub
		byte[] songName = new byte[34];
		for(int i=0;i<songName.length;i++) {
			songName[i] = 0x00;
		}
		songName[0] = (byte) 0x20;
		songName[1] = (byte) 0x92;
		String title = mTitle;
		if(title != null && title.length()!=0){
			byte[] titleArray;
			try {
				titleArray = title.getBytes("UTF-16BE");
				if(titleArray.length<32) {
					System.arraycopy(titleArray, 0, songName, 2, titleArray.length);
				} else {
					System.arraycopy(titleArray, 0, songName, 2, 32);
				}
			} catch (UnsupportedEncodingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		if ((mCurMode == AppMode.MUSIC || mCurMode == AppMode.VIDEO)) {
			sendCmdToCan(songName, songName.length);
		}

		//
		byte[] albumName = new byte[34];
		for(int i=0;i<albumName.length;i++) {
			albumName[i] = 0x00;
		}
		albumName[0] = (byte) 0x20;
		albumName[1] = (byte) 0x93;
		String album = mAlbum;
		if(album != null && album.length()!=0){
			byte[] albumArray;
			try {
				albumArray = album.getBytes("UTF-16BE");
				if(albumArray.length<32) {
					System.arraycopy(albumArray, 0, albumName, 2, albumArray.length);
				} else {
					System.arraycopy(albumArray, 0, albumName, 2, 32);
				}
			} catch (UnsupportedEncodingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		if ((mCurMode == AppMode.MUSIC || mCurMode == AppMode.VIDEO)) {
			sendCmdToCan(albumName, albumName.length);
		}
		//
		byte[] artistName = new byte[34];
		for(int i=0;i<artistName.length;i++) {
			artistName[i] = 0x00;
		}
		artistName[0] = (byte) 0x20;
		artistName[1] = (byte) 0x94;
		String artist = mArtist;
		if(artist != null && artist.length()!=0){
			byte[] artistArray;
			try {
				artistArray = artist.getBytes("UTF-16BE");
				if(artistArray.length<32) {
					System.arraycopy(artistArray, 0, artistName, 2, artistArray.length);
				} else {
					System.arraycopy(artistArray, 0, artistName, 2, 32);
				}
			} catch (UnsupportedEncodingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		if ((mCurMode == AppMode.MUSIC || mCurMode == AppMode.VIDEO)) {
			sendCmdToCan(artistName, artistName.length);
		}
		SendMedioInfo();
	}

	private int SendMedioInfo() {
		byte[] pData = new byte[15];
		pData[0] = 0x0D;
		pData[1] = (byte) 0x91;
		pData[2] = 0x0D;// folder num
		pData[3] = (byte) (MediaInfo.mCurrentIndex / 100);
		pData[4] = (byte) (MediaInfo.mCurrentIndex % 100 / 10);
		pData[5] = (byte) (MediaInfo.mCurrentIndex % 10);
		pData[6] = (byte) (MediaInfo.mMinute / 10);
		pData[7] = (byte) (MediaInfo.mMinute % 10);
		pData[8] = (byte) (MediaInfo.mSecond / 10);
		pData[9] = (byte) (MediaInfo.mSecond % 10);
		pData[10] = (byte) (MediaInfo.mProgress / 10);
		pData[11] = (byte) (MediaInfo.mProgress % 10);
		pData[12] = (byte) (MediaInfo.MediaInfo_TotalNum / 100);
		pData[13] = (byte) (MediaInfo.MediaInfo_TotalNum % 100 / 10);
		pData[14] = (byte) (MediaInfo.MediaInfo_TotalNum % 10 );
		if ((mCurMode == AppMode.MUSIC || mCurMode == AppMode.VIDEO)) {
			sendCmdToCan(pData, pData.length);
		}
		return 0;
	}

	@Override
	public boolean RadioInfo() {
		// TODO Auto-generated method stub
		byte[] data = new byte[15];
		for(int i=0; i<data.length; i++) {
			data[i] = 0;
		}
		data[0] = 0x0D;
		data[1] = (byte) 0x91;
		if(RadioInfoData.RadioInfo_band == 0){//FM1
			data[2]=0x01;
			data[3]=(byte)(RadioInfoData.RadioInfo_FreqNum/10+48);
			data[4]=(byte)(RadioInfoData.RadioInfo_FreqNum%10+48);
			data[6]=(byte)(RadioInfoData.RadioInfo_Freq/10000+48);
			data[7]=(byte)(RadioInfoData.RadioInfo_Freq%10000/1000+48);
			data[8]=(byte)(RadioInfoData.RadioInfo_Freq%1000/100+48);
			data[9]=(byte)'.';
			data[10]=(byte)(RadioInfoData.RadioInfo_Freq%100/10+48);
		}else if(RadioInfoData.RadioInfo_band == 1){//FM2
			data[2]=0x02;
			data[3]=(byte)(RadioInfoData.RadioInfo_FreqNum/10+48);
			data[4]=(byte)(RadioInfoData.RadioInfo_FreqNum%10+48);
			data[6]=(byte)(RadioInfoData.RadioInfo_Freq/10000+48);
			data[7]=(byte)(RadioInfoData.RadioInfo_Freq%10000/1000+48);
			data[8]=(byte)(RadioInfoData.RadioInfo_Freq%1000/100+48);
			data[9]=(byte)'.';
			data[10]=(byte)(RadioInfoData.RadioInfo_Freq%100/10+48);
		}else if(RadioInfoData.RadioInfo_band == 2){//FM3
			data[2]=0x03;
		}else if(RadioInfoData.RadioInfo_band == 3){//AM1
			data[2]=0x04;
			data[3]=(byte)(RadioInfoData.RadioInfo_FreqNum/10+48);
			data[4]=(byte)(RadioInfoData.RadioInfo_FreqNum%10+48);
			data[6]=(byte)(RadioInfoData.RadioInfo_Freq/1000+48);
			data[7]=(byte)(RadioInfoData.RadioInfo_Freq%1000/100+48);
			data[8]=(byte)(RadioInfoData.RadioInfo_Freq%100/10+48);
			data[9]=(byte)(RadioInfoData.RadioInfo_Freq%10+48);
		}else if(RadioInfoData.RadioInfo_band == 4){//AM2
			data[2]=0x05;
			data[3]=(byte)(RadioInfoData.RadioInfo_FreqNum/10+48);
			data[4]=(byte)(RadioInfoData.RadioInfo_FreqNum%10+48);
			data[6]=(byte)(RadioInfoData.RadioInfo_Freq/1000+48);
			data[7]=(byte)(RadioInfoData.RadioInfo_Freq%1000/100+48);
			data[8]=(byte)(RadioInfoData.RadioInfo_Freq%100/10+48);
			data[9]=(byte)(RadioInfoData.RadioInfo_Freq%10+48);
		}
		sendCmdToCan(data, data.length);
		return false;
	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
		// TODO Auto-generated method stub

	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub

	}

	private void ReadRadarInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub

		mRadarVedioView.mRearLeft = GetRadarLevel(pData[2]);
		mRadarVedioView.mRearMidLeft = GetRadarLevel(pData[3]);
		mRadarVedioView.mRearMidRight =GetRadarLevel(pData[4]);
		mRadarVedioView.mRearRight =GetRadarLevel(pData[5]);
		mFrontRadarView.mRearLeft = GetRadarLevel(pData[2]);
		mFrontRadarView.mRearMidLeft = GetRadarLevel(pData[3]);
		mFrontRadarView.mRearMidRight =GetRadarLevel(pData[4]);
		mFrontRadarView.mRearRight =GetRadarLevel(pData[5]);

		mRadarVedioView.mFrontLeft = GetRadarLevel(pData[6]);
		mRadarVedioView.mFrontMidLeft = GetRadarLevel(pData[7]);
		mRadarVedioView.mFrontMidRight = GetRadarLevel(pData[8]);
		mRadarVedioView.mFrontRight = GetRadarLevel(pData[9]);
		mFrontRadarView.mFrontLeft = GetRadarLevel(pData[6]);
		mFrontRadarView.mFrontMidLeft = GetRadarLevel(pData[7]);
		mFrontRadarView.mFrontMidRight =GetRadarLevel(pData[8]);
		mFrontRadarView.mFrontRight = GetRadarLevel(pData[9]);

		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshUpdata();
		}
		else {
			if (mFrontRadarView.getShow()) {
				mFrontRadarView.RefreshUpdata();
			}
		}
	}
	//1:  紅2 黃3 。藍2。
	//2:  紅2 黃3 。藍1。
	//3  :紅2 黃3 。
	//4:  紅2 黃2 。
	//5:  紅2  黃1 。
	//6:  紅2
	//7:  紅1
	//8:  無
	private int GetRadarLevel(int data){
		int radarData = 0;
		if(data>0&data<=7)
		{
			radarData=8-data;
		} else if(data==0)
		{
			radarData=7;
		}
		else
		{
			radarData = 8;
		}
		return radarData;
	}


	/**
	 * @param pData
	 * @param size
	 */
	/**
	 * 默认 1：摄氏度。0：华摄氏度
	 */
	int tempUnit=1;
	int  old_outdoor_data=0;
	private void ReadAirInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		air_obj.airPower(Util.getData(pData[2],6,6));

		air_obj.dual(Util.getData(pData[2],2,2));

		if(Util.getData(pData[2], 0, 1)==3)
		{
			air_obj.ACMax(2);
		}else
		{
			air_obj.ACMax(0);
		}

		if(Util.getData(pData[2], 0, 1)==1)
		{
			air_obj.AC(1);
		}else
		{
			air_obj.AC(0);
		}
		air_obj.GlassFrontGlass(Util.getData(pData[3], 7));

		air_obj.maxFront(Util.getData(pData[3], 6, 6));
		if(Util.getData(pData[3], 4, 4)==1)
		{
			air_obj.cycleMode(1);
		}else
		{
			air_obj.cycleMode(2);
		}
		if(Util.getData(pData[3], 1, 1)==1
				||Util.getData(pData[3], 2, 2)==1)
		{
			air_obj.BigAuto(1);
		}else
		{
			air_obj.BigAuto(0);

		}
		air_obj.setHeatSteer(Util.getData(pData[3], 5));
		air_obj.setAutoLevel(Util.getData(pData[4], 6, 7));
		air_obj.autoMode(Util.getData(pData[3], 3, 3));
		air_obj.leftChairHeat(Util.getData(pData[4],0,1));
		air_obj.rightChairHeat(Util.getData(pData[4],2,3));
		air_obj.leftChairWind(Util.getData(pData[5], 0, 1));
		air_obj.rightChairWind(Util.getData(pData[5], 2, 3));

		air_obj.windMode(dealWindMode(pData[6]));

		air_obj.rearDisFog(Util.getData(pData[4],5,5));
		//	air_obj.autoDisFog(Util.getData(pData[4],6,6));
		air_obj.windMode(dealWindMode(pData[6]));
		air_obj.windLevelMax(7);
		if(pData[7]==0x13)
		{
			//  air_obj.BigAuto(1);
		}else
		{
			// air_obj.BigAuto(0);
			air_obj.windLevel(pData[7]);
		}

		if((pData[8]&0xFF) == 0xFE){
			air_obj.setLeftTemp( "LOW");
		}else if((pData[8]&0xFF) == 0xFF){
			air_obj.setLeftTemp( "HI");
		}else if((pData[8]&0xFF) == 0x00){
			air_obj.setLeftTemp( "--");
		}else{
			//手动空调
			if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_MONDEO_MANUAL)
			{
				if(tempUnit==1)
				{
					air_obj.setLeftTemp( ""+(90-pData[8] & 0xFF) * 0.5f+"℃");
				}else
				{
					air_obj.setLeftTemp( ""+(90-pData[8] & 0xFF) * 0.5f+"F");
				}
			}else
			{//自动空调
				if(tempUnit==1)
				{
					air_obj.setLeftTemp( ""+(pData[8] & 0xFF) * 0.5f+"℃");
				}else if(tempUnit==0)
				{
					air_obj.setLeftTemp( ""+(pData[8] & 0xFF) * 0.5f+"F");
				}

				if(pData[8]==0)
				{
					air_obj.setLeftTemp("_._");
				}
			}
		}

		if((pData[9]&0xFF) == 0xFE) {
			air_obj.setRightTemp( "LOW");
		}else if((pData[9]&0xFF) == 0xFF){
			air_obj.setRightTemp( "HI");
		}else if((pData[9]&0xFF) == 0x00){
			air_obj.setRightTemp( "--");
		}else{
			//手动空调
			if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_MONDEO_MANUAL)
			{
				if(tempUnit==1)
				{
					air_obj.setRightTemp( ""+(90-pData[9] & 0xFF) * 0.5f+"℃");
				}else
				{
					air_obj.setRightTemp( ""+(90-pData[9] & 0xFF) * 0.5f+"F");
				}
			}else
			{//自动空调
				if(tempUnit==1)
				{
					air_obj.setRightTemp( ""+(pData[9] & 0xFF) * 0.5f+"℃");
				}else if(tempUnit==0)
				{
					air_obj.setRightTemp( ""+(pData[9] & 0xFF) * 0.5f+"F");
				}

				if(pData[9]==0)
				{
					air_obj.setRightTemp("_._");
				}
			}
		}

		float outdoorTemp = (Util.get1byteToShort(pData[13])*0.5f-40);
		int outdoorData=Util.get1byteToShort(pData[13]);
		if(outdoorData!=old_outdoor_data)
		{
			if(tempUnit==1){
				mCanbusData.outdoortemp = String.format("%.1f", outdoorTemp)
						+ mServiceContext.getString(R.string.Centigrade);
			}else if(tempUnit==0)
			{
				mCanbusData.outdoortemp = String.format("%.1f", (outdoorTemp*9/5)+32)
						+ mServiceContext.getString(R.string.Fahrenheit);
			}

			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, pData[1]);
			old_outdoor_data=outdoorData;
			return;
		}

		if ( CanApp.air_show ) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
	}

	@Override
	public void handleSWCLongPress() {
		super.handleSWCLongPress();
		mSWCKeyIntervalTime = System.currentTimeMillis();
	}
	//车门数据有变化才刷新
	int old_door_data;
	private void ReadDoorInfo(byte[] pData, int size)
	{

		//mDoorView.mFront=Util.getData(pData[4],2,2);
		mDoorView.mFrontLeft=Util.getData(pData[4],7,7);
		mDoorView.mFrontRight=Util.getData(pData[4],6,6);
		mDoorView.mRear=Util.getData(pData[4],3,3);
		mDoorView.mRearLeft=Util.getData(pData[4],5,5);
		mDoorView.mRearRight=Util.getData(pData[4],4,4);

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0 ) {
			mDoorView.HideMsg();
		} else {
			if(old_door_data!=pData[4]) {
				mDoorView.RefreshWithoutTimeout();
			}
		}
		old_door_data=pData[4];
	}
	private void ReadCarInfo(byte[] pData, int size) {
		//方控
		release_type=1;
		if((pData[5] & 0xff) == 1){
			press_type=1;
			handleSWCPress(pData[4] & 0xFF);
		}else{
			handleSWCRelease(mCurrentSWCKeyCode);
		}
		//显示亮度
		int illuminPWM = pData[7]&0xff;
		if(illuminPWM >= 0 && illuminPWM <= 100) {
			handleCanIlluminPWM(illuminPWM);
		}
		//转角
		readAngleInfo(pData[8], pData[9]);

	}

	private void readAngleInfo(byte high, byte low) {
		char eps = (char) 0;
		int direction;
		int tmpdata=0;
		if(Util.getData(high, 7) == 0){
			direction = -1;//right
			tmpdata = Util.get2byteToInt(high, low);
		}
		else{
			direction = 1;//left
			tmpdata = 65536 - Util.get2byteToInt(high, low);
		}

		eps = (char) (tmpdata / 10);// 540
		if (eps > 54) {
			eps = 54;
		}
		if (CanRadarVedioWindow.getInst() != null) {
			CanRadarVedioWindow.getInst().UpdateBackCarView(direction, eps);
		}
	}

	private void readPanelInfo(byte[] pData, int size){
		if(pData[3] == 0x01){
			handlePanelPress(pData[2]&0xFF);
		} else if(pData[3] == 0x00){
			handleSWCRelease(mCurrentSWCKeyCode);
		}
	}

	private void handlePanelPress(int keycode){
		if(mCurrentSWCKeyCode != 0
				||mbSWCLongPress==true){
			return;
		}
		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);

		switch (keycode) {
			case 0x01:
			case 0x40:
				//售后20210529 处理售后 按了power 按键会交叉发送0x01 和0x40键值。不处理长按功能，处理为短按power 。
				//静音功能由方控处理。
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
//				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				PerformSWCKey(mCurrentSWCKeyCode,1);
				Log.i(TAG,"key_power "+mCurrentSWCKeyCode);
				mCurrentSWCKeyCode=-1;
				return;
			case 0x02:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x03:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x11:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
				break;
			case 0x20:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;
		}
	}

	@Override
	public void handleSWCPress(int keycode) {
		if(mCurrentSWCKeyCode != 0
				||mbSWCLongPress==true){
			return;
		}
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
				//remain
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x04:

				break;
			case 0x05:
				if(BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
				{
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				}else if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE)
				{
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
					mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				}
				break;
			case 0x06:
				if(BTinfo2.bt_status==BTinfo2.CALL_STATE_INCALL
						||BTinfo2.bt_status==BTinfo2.CALL_STATE_DIALING)
				{
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}else if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE)
				{
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
					mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				}
				break;
			case 0x07:
				//remain
				mCurrentSWCKeyCode = 0;
				break;
			case 0x08://上一曲，菜单左
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x09://下一曲，菜单右
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x0A://Menu,信息，静音
				if(BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
						BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				}else{
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x0B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				break;
			case 0x0C:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x0D:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x0E:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x0F:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x17:
				mCurrentSWCKeyCode= OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x28:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				break;
			case 0x30:
				mCurrentSWCKeyCode= OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x31:
				mCurrentSWCKeyCode= OpandoraKeyIndex.KEY_UICC_HOME;
				break;
			default:
				mCurrentSWCKeyCode = 0;
				break;
		}

	}

	/**
	 * 按下的方控和释放的方控类型 不一致 则return。
	 * 1:为 方控。
	 * 2:为 面板。
	 */
	private int press_type=-1;
	private int release_type=-1;

	@Override
	public void handleSWCRelease(int keycode) {

		if(mCurrentSWCKeyCode == 0
				||this.press_type!=release_type){
			return;
		}

		if(!mbSWCLongPress){
			if(mCurrentSWCKeyCode == OpandoraKeyIndex.KEY_POWER){
				PerformSWCKey(OpandoraKeyIndex.KEY_MUTE);
			}else{
				PerformSWCKey(mCurrentSWCKeyCode);
			}
		}
		mbSWCLongPress = false;
		mHandler.removeMessages(SWC_LONG_PRESS);
		mCurrentSWCKeyCode = 0;
		mSWCKeyIntervalTime = 0;
		press_type=-1;
		release_type=-1;
	}

	@Override
	public int[][] getMainMenuItemData() {
		// TODO Auto-generated method stub
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_MONDEO_21||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_MDO||
				CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_MONDEO_MANUAL){
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_MDO||
					CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_MONDEO_MANUAL){
				Menu_21[2][0]=0;
			}
			return Menu_21;
		}
		return Menu;
	}
	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if (mCanbusData == null) {
			mCanbusData = new HWCanBusData_ford();
		}
		return mCanbusData;
	}

	private int dealWindMode(int data)
	{
		switch(data)
		{
			case 0x00:
				return 0;
			case 0x2:
				return MyContants.WM_UP;
			case 0x03:
				return MyContants.WM_DOWN;
			case 0x04:
				return MyContants.WM_UP_DOWN;
			case 0x05:
				return MyContants.WM_PARALLEL_DOWN;
			case 0x06:
				return MyContants.WM_PARALLEL;
			case 0x07:
				return MyContants.WM_UP_PARALLEL;
			case 0x0A:
				return MyContants.WM_UP_PARALLEL_DOWN;
		}
		return 0;
	}

	@Override
	public String getStr(int str_id)
	{
		return CanApp.GetInstance().getApplicationContext().getResources().getString(str_id);
	}

	@Override
	public void AccOffOnStatus(int AccOn) {
		// TODO Auto-generated method stub
		super.AccOffOnStatus(AccOn);
		if(AccOn==0)
		{
			old_door_data=0;
		}
	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub
		byte cmdByte[] = new byte[4];
		cmdByte[0]=(byte) 0x02;
		cmdByte[1]=0x3D;
		cmdByte[2]=0x00;
		cmdByte[3]=0x00;
		switch(v.getId())
		{
			case R.id.air_set_air_off_on:
				cmdByte[2]=0x01;
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}else if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				}
				break;
			case R.id.air_set_ac:
				cmdByte[2]=0x02;
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}else if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				}
				break;
			case R.id.air_set_dual:
				cmdByte[2]=0x03;
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}else if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				}
				break;
			case R.id.air_set_auto:
				cmdByte[2]=0x04;
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}else if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				}
				break;
			case R.id.air_set_front_glass:
				cmdByte[2]=0x2C;
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}else if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				}
				break;
			case R.id.air_set_max_front:
				cmdByte[2]=0x05;
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}else if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				}
				break;
			case R.id.air_set_left_chair_wind:
				cmdByte[2]=0x17;
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}else if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				}
				break;
			case R.id.air_set_right_chair_wind:
				cmdByte[2]=0x18;
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}else if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				}
				break;
			case R.id.air_set_back_heat:
				cmdByte[2]=0x06;
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}else if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				}
				break;
			case R.id.air_set_cycle_btn:
				cmdByte[2]=0x07;
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}else if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				}
				break;
			case R.id.air_set_wind_up:
				cmdByte[2]=0x08;
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}else if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				}
				break;
			case R.id.air_set_wind_down:
				cmdByte[2]=0x0A;
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}else if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				}
				break;
			case R.id.air_set_wind_palle:
				cmdByte[2]=0x09;
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}else if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				}
				break;
			case R.id.air_set_ac_max:
				cmdByte[2]=0x1A;
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}else if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				}
				break;
			case R.id.air_set_fan_add:
				cmdByte[2]=0x0B;
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}else if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				}
				break;
			case R.id.air_set_fan_dec:
				cmdByte[2]=0x0C;
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}else if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				}
				break;
			case R.id.air_set_left_t_add:
				cmdByte[2]=0x0D;
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}else if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				}
				break;
			case R.id.air_set_left_t_dec:
				cmdByte[2]=0x0E;
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}else if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				}
				break;
			case R.id.air_set_right_t_add:
				cmdByte[2]=0x0F;
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}else if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				}
				break;
			case R.id.air_set_right_t_dec:
				cmdByte[2]=0x10;
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}else if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				}
				break;
			case R.id.air_set_left_heat:
				cmdByte[2]=0x11;
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}else if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				}
				break;
			case R.id.air_set_right_heat:
				cmdByte[2]=0x12;
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}else if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				}
				break;
			case R.id.air_set_steer:
				cmdByte[2]=0x2D;
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}else if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				}
				break;
		}
		if(event.getAction()!=MotionEvent.ACTION_MOVE)
		{
			sendCmdToCan(cmdByte,cmdByte.length);
			cmdByte=null;
		}

		return super.callBackOnTouch(v, event);
	}

	@Override
	public IAir getAirBean()
	{
		if(air_obj==null)
		{
			air_obj=new AIR();
		}
		return air_obj;
	}

	@Override
	public CanAirWindowDisp getAirWindow()
	{
		if(mAirView==null)
		{
			mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
		}
		return  mAirView;
	}

	/**
	 * 如果有差异，则需子类复写实现跳转
	 */
	@Override
	public void dealAirSet() {
		if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
			CanApp.GetInstance().getActivity().finish();
		} else {
			Util.goToFragment(mServiceContext,
					Fragment_AirSetMondeo.class.getName());
		}
	}

	int preMin = -1;
	//时间显示
	@Override
	public void TimeChangCallBack() {
		super.TimeChangCallBack();
		ContentResolver cv = mServiceContext.getContentResolver();
		String strTimeFormat = android.provider.Settings.System.getString(cv,android.provider.Settings.System.TIME_12_24);
		Calendar calendar = Calendar.getInstance();
		//
		if(preMin != calendar.get(Calendar.MINUTE)){
			preMin = calendar.get(Calendar.MINUTE);
			byte[] data = new byte[12];
			data[0] = (byte) 0x0A;
			data[1] = (byte) 0xCB;
			data[2] = 0x00;
			data[3] = (byte)calendar.get(Calendar.HOUR_OF_DAY);
			data[4] = (byte)calendar.get(Calendar.MINUTE);
			data[5] = 0x00;
			data[6] = 0x00;
			if(strTimeFormat != null && strTimeFormat.equals("12")){
				data[7] = 0x00;
			}else{
				data[7] = 0x01;
			}
			data[8] = (byte)(calendar.get(Calendar.YEAR) - 2000);
			data[9] = (byte)(calendar.get(Calendar.MONTH) +1);
			data[10]= (byte)calendar.get(Calendar.DATE);
			data[11] =0x00;
			sendCmdToCan(data, data.length);
		}
	}


	@Override
	public synchronized void ModeChangCallBack(int curMode, String arg1) {
		// TODO Auto-generated method stub
		super.ModeChangCallBack(curMode, arg1);
		byte[] pData = new byte[15];
		for(int i=0; i<pData.length; i++) {
			pData[i] = 0;
		}
		pData[0] = (byte) 0x0D;//length
		pData[1] = (byte)0x91;//comId
		switch(curMode){
			case AppMode.TUNER:
				RadioInfo();
				break;
			case AppMode.MUSIC:
			case AppMode.VIDEO://usb
				pData[2] = 0x0D;

				break;
			case AppMode.DVD:
				pData[2] = 0x06;
				break;
			case AppMode.NAVI:
				pData[2] = 0x09;
				break;
			case AppMode.AUX:
				break;
			case AppMode.FRONT_AUX:
				break;
			case AppMode.TV:
				break;
			case AppMode.BTA2DP:
				pData[2]=(byte) 0x85;
				break;
			case AppMode.BTHFP:
				pData[2] = 0x0A;
				break;
			case AppMode.IPOD:
				break;
			case CanDataBaseDecorder.POWER_OFF:
				pData[2] = 0x00;
				break;
			default:
				return;
		}
		sendCmdToCan(pData, pData.length);
	}


	@Override
	public void BtInfo(int type) {
		// TODO Auto-generated method stub
		super.BtInfo(type);
		byte[] data = new byte[29];
		for(int i=0;i<data.length;i++) {
			data[i] = 0;
		}
		data[0]=0x1B;
		data[1]=(byte) 0xCD;
		if(BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING) {
			data[2] = 1;
		} else if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE) {
			data[2] = 0;
		} else if(BTinfo2.bt_status==BTinfo2.CALL_STATE_DIALING) {
			data[2] = 2;
		} else if(BTinfo2.bt_status==BTinfo2.CALL_STATE_INCALL) {
			data[2] = 4;
		}
		//
		String bt_phone_user = BTinfo.mBTCALLUser;
		if(BTinfo.mBTCALLUser == null) {
			if(BTinfo.mBTCALLNumber == null){
				bt_phone_user=" ";
			}else{
				bt_phone_user=BTinfo.mBTCALLNumber;
			}
		}
		if(bt_phone_user.length()>0) {
			if(bt_phone_user!=null) {
				if(bt_phone_user.length()>14) {
					bt_phone_user=bt_phone_user.substring(0, 13)+"...";
				}
			}
			try {
				byte[] user = bt_phone_user.getBytes("UTF-16BE");
				if(user.length <=20) {
					System.arraycopy(user, 0, data, 5, user.length);
				} else {
					System.arraycopy(user, 0, data, 5, 20);
				}
			} catch (UnsupportedEncodingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		//
		sendCmdToCan(data, data.length);

	}

}
