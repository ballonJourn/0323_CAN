package com.hcn.autocan.hiworld.baic.zhixing;

import android.content.Context;
import android.content.Intent;
import android.graphics.Path;
import android.os.Message;
import android.support.v4.view.PagerAdapter;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.ford.Fragment_AirSetMondeo;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.HW_SettingFragmet;
import com.hcn.autocan.hiworld.gm.setting.IMenuItem;
import com.hcn.autocan.hiworld.gm.setting.ISettingItem;
import com.hcn.autocan.hiworld.gm.setting.MenuItem;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.gm.setting.SettingItem;
import com.hcn.autocan.hiworld.gm.tpms.ITpms;
import com.hcn.autocan.hiworld.gm.tpms.TPMS;
import com.hcn.autocan.hiworld.gm.tpms.TpmsFragment;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.GuideInfoExtraKey;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;

/**
 * Created by xieyuguang
 * Date: 2020/6/1
 * Description:
 * BAP007_19款北汽智行_V1.1_2019.11.29
 */
public class HW_BaicZhixingDecoder extends CanDataBaseDecorder {

	CanBaseData mCanbusData = null;

	int[][] menu = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_info, R.string.main_carinfo },
			{ R.drawable.can_air, R.string.main_carAir },
			{ R.drawable.can_tpms, R.string.TPMS },
	};

	protected CanAirWindowDisp mAirView = null;
	private IAir air_obj;
	int[] AIR_INVISIBLE_ID = {
			R.id.air_set_ion,
			R.id.air_set_wind_up,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down,
			R.id.air_set_max_front,
			R.id.air_set_ac_max,
			R.id.air_set_dual,
	};
	int[] VISIBLE_ID = {
			R.id.air_set_wind_mode,
			R.id.air_set_fornt_heat,
			R.id.air_set_back_heat,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
	};

	//胎压相关
	private ITpms front_left_tpms;
	private ITpms front_right_tpms;
	private ITpms rear_left_tpms;
	private ITpms rear_right_tpms;
	private ITpms bk_tpms;
	private ArrayList<ITpms> tpmsList=new ArrayList<ITpms>();
	public ArrayList<ITpms> getTpms()
	{
		return tpmsList;
	}

	public HW_BaicZhixingDecoder(Context mContext) {
		super(mContext);
		mCanbusData = getCanbusData();
		//
		air_obj = new AIR();
		air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		air_obj.setVisibleID(VISIBLE_ID);
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		//
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
		mRadarVedioView.SetRadarDisplay(0, true);
		mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
			@Override
			public void OnTouch(View v, MotionEvent  event) {
				if(event.getAction()==MotionEvent.ACTION_UP){
//                        Log.e("XYG", "x="+event.getX()+" y="+event.getY());
					char mX = (char)(event.getX()/1024.0*160.0);
					char mY = (char)(event.getY()/600.0*90.0);
						byte[] data = new byte[8];
						data[0]=0x06;
						data[1]=0x2C;
						data[2]=0x01;
						data[3]=Util.HiByte((char)mX);
						data[4]=Util.LoByte((char)mX);
						data[5]=Util.HiByte((char)mY);
						data[6]=Util.LoByte((char)mY);
						data[7]=0x00;//保留
						sendCmdToCan(data, data.length);

				}
			}
		});
		//
		mDoorView = new CanDoorWindow(R.layout.door_layout);
		//
		front_left_tpms=new TPMS(mContext);
		front_right_tpms=new TPMS(mContext);
		rear_left_tpms=new TPMS(mContext);
		rear_right_tpms=new TPMS(mContext);
		bk_tpms=new TPMS(mContext);
		//
		initSetting();
	}

	@Override
	public void RequestData() {

	}

	@Override
	public CanBaseData getCanbusData() {
		if(mCanbusData == null){
			mCanbusData = new CanBaseData() {
			};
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
		if(canActivity == null){
			return ;
		}
		if (imageID == R.drawable.can_setting) {
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		}
		if (imageID == R.drawable.can_tpms) {
			TpmsFragment.hasBK = false;
			canActivity.switchFragment(TpmsFragment.class.getName());
		}
		if (imageID == R.drawable.can_air) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		}
		if(imageID == R.drawable.can_info) {
			canActivity.switchFragment(CarInfoUIFragment.class.getName());
		}
	}

	@Override
	public boolean ParseData(byte[] pData, int size) {
		switch (pData[1]&0xFF){
			case 0x11:
				readBasicInfo(pData);
				break;
			case 0x12:
				readDoorInfo(pData);
				break;
			case 0x21:
				readPanelInfo(pData);
				break;
			case 0x31:
				readAirInfo(pData);
				break;
			case 0x32:
				readCarInfo(pData);
				break;
			case 0x41:
				readRadarInfo(pData);
				break;
			case 0x48:
				readTpmsInfo(pData);
				break;
			case 0x61:
				readSettingInfo(pData);
				break;
			case 0xF0:
				updateVersionInfo(mCanbusData, pData, size);
				break;
		}
		return false;
	}

	@Override
	public void handleSWCPress(int keycode) {
		if(mCurrentSWCKeyCode != 0) {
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
			case 0x04:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				break;
			case 0x05:
				if(BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
					|| BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				}else{
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x06:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				break;
			case 0x08:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x09:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x0B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
		}
	}

	@Override
	public void handleSWCRelease(int keycode) {
		if (mbSWCLongPress) {
			mbSWCLongPress = false;
			mHandler.removeMessages(SWC_LONG_PRESS);
			mCurrentSWCKeyCode = 0;
			mSWCKeyIntervalTime = 0;
			return;
		}
		mHandler.removeMessages(SWC_LONG_PRESS);
		if(keycode == OpandoraKeyIndex.KEY_POWER){
			keycode = OpandoraKeyIndex.KEY_MUTE;
		}
		if (keycode != 0x00 ) {
			PerformSWCKey(keycode);
		}
		mCurrentSWCKeyCode = 0;
		mSWCKeyIntervalTime = 0;
	}

	@Override
	public void handleSWCLongPress() {
		// TODO Auto-generated method stub
		mSWCKeyIntervalTime = System.currentTimeMillis();
		super.handleSWCLongPress();
	}

	@Override
	public void HandleCanbusMessage(Message msg) {

	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {

	}

	@Override
	public void eqBalanceInfoChang() {

	}

	private void readBasicInfo(byte[] pData){
		//方控
		if(pData[5] == 0x01){
			handleSWCPress(pData[4]&0xFF);
		}else if(pData[5] == 0x00){
			handleSWCRelease(mCurrentSWCKeyCode);
		}
		//转角
		int eps;
		int direction;
		eps = Util.get2byteToInt(pData[8], pData[9]);
		if (Util.getData(pData[8], 7) == 0) {//正数右转
			direction = -1;
			eps = eps/10;
		} else {//负数左转
			direction = 1;
			eps = (65536 - eps)/10;
		}
		if(eps > 54) {//防止错误数据过大
			eps = 54;
		}
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
	}
	//车门
	private int preDoorData = -1;
	private void readDoorInfo(byte[] pData){
		mDoorView.mRear = Util.getData(pData[4], 3);
		mDoorView.mRearLeft = Util.getData(pData[4], 5);
		mDoorView.mRearRight = Util.getData(pData[4], 4);
		mDoorView.mFrontLeft = Util.getData(pData[4], 7);
		mDoorView.mFrontRight = Util.getData(pData[4], 6);

		int nIsHasOneOpen =
				mDoorView.mRear
						+ mDoorView.mFrontLeft + mDoorView.mFrontRight
						+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		}else{
			if(preDoorData != Util.getData(pData[4],3,7)) {
				mDoorView.RefreshWithoutTimeout();
			}
		}
		preDoorData = Util.getData(pData[4],3,7);
	}

	//面板按键
	private void readPanelInfo(byte[] pData){
		if(pData[3] == 0x01){
			handlePanelPress(pData[2]&0xFF);
		}else if(pData[3] == 0x00){
			handleSWCRelease(mCurrentSWCKeyCode);
		}
	}

	private void handlePanelPress(int keycode){
		if(mCurrentSWCKeyCode != 0) {
			return;
		}

		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);
		switch (keycode) {
			case 0x01:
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
			case 0x09:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x20:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;
			case 0x2B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
				break;
			case 0x33:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
				break;
			case 0x3E://BT
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				break;
			case 0x45:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x46:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
		}
	}

	@Override
	public IAir getAirBean() {
		if (air_obj == null) {
			air_obj = new AIR();
		}
		return air_obj;
	}

	@Override
	public CanAirWindowDisp getAirWindow() {
		if (mAirView == null) {
			mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		}
		return mAirView;
	}

	private void readAirInfo(byte[] pData){
		air_obj.airPower(Util.getData(pData[2],6));
		air_obj.autoMode(Util.getData(pData[2],3));
		air_obj.AC(Util.getData(pData[3],6));
		if(Util.getData(pData[3],4) == 1) {
			air_obj.cycleMode(2);
		}else{
			air_obj.cycleMode(1);
		}
		air_obj.rearDisFog(Util.getData(pData[4],5));
		air_obj.frontDisFog(Util.getData(pData[4],4));
		air_obj.leftChairHeat(Util.getData(pData[4],0,1));
		air_obj.rightChairHeat(Util.getData(pData[4],2,3));
		air_obj.windMode(getWindMode(pData[6]));
		air_obj.windLevelMax(8);
		air_obj.windLevel(pData[7]&0xFF);

		if(pData[8] == (byte)0xFE){
			air_obj.setLeftTemp("LO");
			air_obj.setRightTemp("LO");
		}else if(pData[8] == (byte)0xFF){
			air_obj.setLeftTemp("HI");
			air_obj.setRightTemp("HI");
		}else{
			String s = ((pData[8]&0xFF)*0.5f) +"℃";
			air_obj.setLeftTemp(s);
			air_obj.setRightTemp(s);
		}

		if (CanApp.air_show && (air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)) {
			mAirView.Refresh();
		}
		mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mCanbusData, pData[1]);
	}

	private int getWindMode(int data){
		switch (data){
			case 0x03:
				return MyContants.WM_DOWN;
			case 0x05:
				return MyContants.WM_PARALLEL_DOWN;
			case 0x06:
				return MyContants.WM_PARALLEL;
			case 0x0C:
				return MyContants.WM_UP_DOWN;
			default:
				return MyContants.WM_NULL;
		}
	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		byte[] data = new byte[4];
		data[0] = 0x02;
		data[1] = 0x3D;
		switch (v.getId()) {
			case R.id.air_set_ac:
				data[2] = 0x02;
				break;
			case R.id.air_set_auto:
				data[2] = 0x04;
				break;
			case R.id.air_set_fornt_heat:
				data[2] = 0x05;
				break;
			case R.id.air_set_back_heat:
				data[2] = 0x06;
				break;
			case R.id.air_set_cycle_btn:
				data[2] = 0x07;
				break;
			case R.id.air_set_fan_add:
				data[2] = 0x0B;
				break;
			case R.id.air_set_fan_dec:
				data[2] = 0x0C;
				break;
			case R.id.air_set_right_t_add:
			case R.id.air_set_left_t_add:
				data[2] = 0x0D;
				break;
			case R.id.air_set_right_t_dec:
			case R.id.air_set_left_t_dec:
				data[2] = 0x0E;
				break;
			case R.id.air_set_left_heat:
				data[2] = 0x11;
				break;
			case R.id.air_set_right_heat:
				data[2] = 0x12;
				break;
			case R.id.air_set_wind_mode:
				data[2] = 0x15;
				break;
		}
		if (event.getAction() == MotionEvent.ACTION_DOWN) {
			data[3] = 0x01;
			sendCmdToCan(data, data.length);
		}
		if (event.getAction() == MotionEvent.ACTION_UP) {
			data[3] = 0x00;
			sendCmdToCan(data, data.length);
		}
		return super.callBackOnTouch(v, event);
	}

	//车身信息
	ArrayList<ICarInfoItem> myCarInfoList =null;
	@Override
	public ArrayList<ICarInfoItem> getCarInfoList() {
		return myCarInfoList;
	}
	private ICarInfoItem itemBatteryVoume = new CarInfoItem();
	private ICarInfoItem itemRotation = new CarInfoItem();
	private ICarInfoItem itemInstantSpeed = new CarInfoItem();
	private ICarInfoItem itemAvailableTrip = new CarInfoItem();
	private ICarInfoItem itemAvgFuelConsumption = new CarInfoItem();
	private ICarInfoItem itemTotalTrip = new CarInfoItem();
	private ICarInfoItem itemAvailableFuel = new CarInfoItem();

	private void readCarInfo(byte[] pData) {
		if (myCarInfoList == null) {
			myCarInfoList = new ArrayList<ICarInfoItem>();
		}

		itemBatteryVoume.setTitle(getStr(R.string.battery_volume));
		if(pData[3] == 0x00) {
			itemBatteryVoume.setValue(getStr(R.string.battery_volume_full));
		}else{
			itemBatteryVoume.setValue(getStr(R.string.battery_volume_lack));
		}
		if (!myCarInfoList.contains(itemBatteryVoume)) {
			myCarInfoList.add(itemBatteryVoume);
		}

		itemRotation.setTitle(getStr(R.string.hw_cq_rotation));
		if(Util.get2byteToInt(pData[4], pData[5]) == 0xFFFF){
			itemRotation.setValue("----");
		}else {
			itemRotation.setValue(Util.get2byteToInt(pData[4], pData[5]) + "rpm");
		}
		if (!myCarInfoList.contains(itemRotation)) {
			myCarInfoList.add(itemRotation);
		}

		itemInstantSpeed.setTitle(getStr(R.string.hw_cq_speed));
		if(Util.get2byteToInt(pData[6], pData[7]) == 0xFFFF){
			itemInstantSpeed.setValue("----");
		}else {
			itemInstantSpeed.setValue(Util.get2byteToInt(pData[6], pData[7]) + "km/h");
		}
		if (!myCarInfoList.contains(itemInstantSpeed)) {
			myCarInfoList.add(itemInstantSpeed);
		}

		itemAvailableTrip.setTitle(getStr(R.string.lefttrip));
		if(Util.get2byteToInt(pData[8], pData[9]) == 0xFFFF){
			itemAvailableTrip.setValue("----");
		}else {
			itemAvailableTrip.setValue(Util.get2byteToInt(pData[8], pData[9]) + " km");
		}
		if (!myCarInfoList.contains(itemAvailableTrip)) {
			myCarInfoList.add(itemAvailableTrip);
		}

		itemAvgFuelConsumption.setTitle(getStr(R.string.raise_average_oil));
		itemAvgFuelConsumption.setValue(Util.get2byteToInt(pData[10], pData[11])/10.0f + " L/100km");
		if (!myCarInfoList.contains(itemAvgFuelConsumption)) {
			myCarInfoList.add(itemAvgFuelConsumption);
		}

		itemTotalTrip.setTitle(getStr(R.string.hw_jac_sum_mile));
		if(Util.get3byteToInt(pData[12], pData[13],pData[14]) == 0xFFFFFF){
			itemTotalTrip.setValue("----");
		}else {
			itemTotalTrip.setValue(Util.get3byteToInt(pData[12], pData[13],pData[14])/10.0f + " km");
		}
		if (!myCarInfoList.contains(itemTotalTrip)) {
			myCarInfoList.add(itemTotalTrip);
		}

		itemAvailableFuel.setTitle(getStr(R.string.residualoil));
		itemAvailableFuel.setValue((pData[15]&0xff) + " %");
		if (!myCarInfoList.contains(itemAvailableFuel)) {
			myCarInfoList.add(itemAvailableFuel);
		}

		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, pData[1]);
	}

	private void readRadarInfo(byte[] pData){
		mRadarVedioView.mRearLeft = getRadarLevel(pData[2],0);
		mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3],0);
		mRadarVedioView.mRearMidRight = getRadarLevel(pData[4], 0);
		mRadarVedioView.mRearRight = getRadarLevel(pData[5], 0);
		mRadarVedioView.mFrontLeft = getRadarLevel(pData[6], 1);
		mRadarVedioView.mFrontRight = getRadarLevel(pData[9], 1);

		if (mRadarVedioView.getShow() && pData[12] == 0x01) {
			mRadarVedioView.RefreshUpdata();
		}
	}

	private int getRadarLevel(byte data, int type){
		int result = 8;
		if(type == 0){
			switch (data){
				case 1:
					result = 7;
					break;
				case 2:
					result = 5;
					break;
				case 3:
					result = 4;
					break;
				case 4:
					result = 3;
					break;
				case 5:
					result = 1;
					break;
			}
		}
		if(type == 1){
			if(data == 1){
				result = 6;
			}
			if(data == 2){
				result = 1;
			}
		}
		return result;
	}

	private void readTpmsInfo(byte[] pData){
		//前左
		front_left_tpms.setTempStr(getTpmsTemp(pData[2]&0xFF));
		front_left_tpms.setPressureStr(getTpmsPressure(pData[6]&0xFF));
		front_left_tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
		if(!tpmsList.contains(front_left_tpms)){
			tpmsList.add(front_left_tpms);
		}
		//
		front_right_tpms.setTempStr(getTpmsTemp(pData[3]&0xFF));
		front_right_tpms.setPressureStr(getTpmsPressure(pData[7]&0xFF));
		front_right_tpms.setTpmsIndex(MyContants.TYRE_FRONT_RIGHT);
		if(!tpmsList.contains(front_right_tpms)){
			tpmsList.add(front_right_tpms);
		}
		//
		rear_left_tpms.setTempStr(getTpmsTemp(pData[4]&0xFF));
		rear_left_tpms.setPressureStr(getTpmsPressure(pData[8]&0xFF));
		rear_left_tpms.setTpmsIndex(MyContants.TYRE_REAR_LEFT);
		if(!tpmsList.contains(rear_left_tpms)){
			tpmsList.add(rear_left_tpms);
		}
		//
		rear_right_tpms.setTempStr(getTpmsTemp(pData[5]&0xFF));
		rear_right_tpms.setPressureStr(getTpmsPressure(pData[9]&0xFF));
		rear_right_tpms.setTpmsIndex(MyContants.TYRE_REAR_RIGHT);
		if(!tpmsList.contains(rear_right_tpms)){
			tpmsList.add(rear_right_tpms);
		}
		//刷新
		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		NotifyUI(mCanbusData, 0);

	}

	private String getTpmsTemp(int data){
		if(data == 0xFF){
			return "--";
		}else{
			return data+" ℃";
		}
	}

	private String getTpmsPressure(int data){
		if(data == 0xFF){
			return  "--";
		}else{
			return String.format("%.1f",data*0.1f)+" Bar";
		}
	}

	//车辆设置
	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}
	ArrayList<ISettingItem> settingList_one=new ArrayList<ISettingItem>();
	IMenuItem menuSetting_one =new MenuItem();

	ISettingItem itemBlindDetect = new SettingItem();
	ISettingItem itemLaneDepart = new SettingItem();
	ISettingItem itemLD_AlarmType = new SettingItem();
	ISettingItem itemLD_Sensitivity = new SettingItem();
	ISettingItem itemDayLamp = new SettingItem();
	ISettingItem itemDefenceSound = new SettingItem();
	ISettingItem itemAccompanyHome = new SettingItem();
	ISettingItem itemAutoLock = new SettingItem();
	ISettingItem itemOffUnlock = new SettingItem();

	private void initSetting(){
		itemBlindDetect.setItemTitle(getStr(R.string.raise_kia_blind));
		String[][] str1 = {
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"046F0100FFFF","046F0101FFFF"}
		};
		itemBlindDetect.setItemDialogStr(str1);
		//
		itemLaneDepart.setItemTitle(getStr(R.string.lane_departure_warning));
		String[][] str2 = {
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"046F0200FFFF","046F0201FFFF"}
		};
		itemLaneDepart.setItemDialogStr(str2);
		//
		itemLD_AlarmType.setItemTitle(getStr(R.string.lane_departure_warning_alarm_type));
		String[][] str3 = {
				{getStr(R.string.window_alarm),getStr(R.string.window_sound_alarm)},
				{"046F0300FFFF","046F0301FFFF"}
		};
		itemLD_AlarmType.setItemDialogStr(str3);
		//
		itemLD_Sensitivity.setItemTitle(getStr(R.string.lane_departure_warning_sensitivity));
		String[][] str4 ={
				{getStr(R.string.Low),getStr(R.string.High)},
				{"046F0400FFFF","046F0401FFFF"}
		};
		itemLD_Sensitivity.setItemDialogStr(str4);
		//
		itemDayLamp.setItemTitle(getStr(R.string.daytime_driving_light));
		String[][] str5 = {
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"046F0500FFFF","046F0501FFFF"}
		};
		itemDayLamp.setItemDialogStr(str5);
		//
		itemDefenceSound.setItemTitle(getStr(R.string.JAC_defencevoice));
		String[][] str6 = {
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"046F0600FFFF","046F0601FFFF"}
		};
		itemDefenceSound.setItemDialogStr(str6);
		//
		itemAccompanyHome.setItemTitle(getStr(R.string.Welcome));
		String[][] str7 = {
				{getStr(R.string.hw_gm_close),"10s", "20s", "30s", "60s","120s"},
				{"046F0700FFFF","046F0701FFFF","046F0702FFFF","046F0703FFFF","046F0704FFFF","046F0705FFFF"}
		};
		itemAccompanyHome.setItemDialogStr(str7);
		//
		itemAutoLock.setItemTitle(getStr(R.string.RCheryAutoLock));
		String[][] str8 = {
				{getStr(R.string.hw_gm_close), "5KM/H", "10KM/H", "15KM/H", "20KM/H"},
				{"046F0800FFFF","046F0801FFFF","046F0802FFFF","046F0803FFFF","046F0804FFFF"}
		};
		itemAutoLock.setItemDialogStr(str8);
		//
		itemOffUnlock.setItemTitle(getStr(R.string.off_unlock));
		String[][] str9 = {
				{getStr(R.string.hw_cq_only_left_door),getStr(R.string.four_door)},
				{"046F0900FFFF","046F0901FFFF"}
		};
		itemOffUnlock.setItemDialogStr(str9);

		//
		settingList_one.clear();
		settingList_one=addToSettingItem(settingList_one, itemBlindDetect);
		settingList_one=addToSettingItem(settingList_one, itemLaneDepart);
		settingList_one=addToSettingItem(settingList_one, itemLD_AlarmType);
		settingList_one=addToSettingItem(settingList_one, itemLD_Sensitivity);
		settingList_one=addToSettingItem(settingList_one, itemDayLamp);
		settingList_one=addToSettingItem(settingList_one, itemDefenceSound);
		settingList_one=addToSettingItem(settingList_one, itemAccompanyHome);
		settingList_one=addToSettingItem(settingList_one, itemAutoLock);
		settingList_one=addToSettingItem(settingList_one, itemOffUnlock);

		menuSetting_one.setMenuTitle(getStr(R.string.show));
		menuSetting_one.setSettingItem(settingList_one);
		allMenu=addToMenu(allMenu, menuSetting_one);
	}

	private void readSettingInfo(byte[] pData){
		itemBlindDetect.setItemIndex(Util.getData(pData[2],7));
		itemLaneDepart.setItemIndex(Util.getData(pData[2],6));
		itemLD_AlarmType.setItemIndex(Util.getData(pData[2],5));
		itemLD_Sensitivity.setItemIndex(Util.getData(pData[2],4));
		itemDayLamp.setItemIndex(Util.getData(pData[3],7));
		itemDefenceSound.setItemIndex(Util.getData(pData[3],6));
		itemAccompanyHome.setItemIndex(Util.getData(pData[3],3,5));
		itemAutoLock.setItemIndex(Util.getData(pData[4],5,7));
		itemOffUnlock.setItemIndex(Util.getData(pData[4],4));

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData,0);
	}

	@Override
	public void TimeChangCallBack() {
		super.TimeChangCallBack();
		Calendar mCalendar = Calendar.getInstance();
		byte[] data = new byte[12];
		data[0] = 0x0A;
		data[1] = (byte) 0xCB;
		data[3] = (byte) mCalendar.get(Calendar.HOUR_OF_DAY);
		data[4] = (byte) mCalendar.get(Calendar.MINUTE);
		if(mCalendar.get(Calendar.SECOND) % 59 == 0) {
			sendCmdToCan(data, data.length);
		}
	}

	@Override
	public void ModeChangCallBack(int curMode, String packageName) {
		super.ModeChangCallBack(curMode, packageName);
		byte[] data = new byte[15];
		data[0] = 0x0D;
		data[1] = (byte) 0x91;
		switch (curMode){
			case AppMode.AUX:
				data[2] = (byte) 0x0C;
				break;
			case AppMode.BTA2DP:
				data[2] = (byte) 0x17;
				break;
			case CanDataBaseDecorder.POWER_OFF:
				data[2] = 0x00;
				break;
			case AppMode.BTHFP:
				data[2] = 0x0A;
				break;
			default:
				return;
		}
		sendCmdToCan(data, data.length);
	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode,
			int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum,
			String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {
		if(mSecond % 5 == 0) {
			String className = "UTF-16LE";
			byte[] ID3data = new byte[34];
			ID3data[0] = (byte) 0x20;//length
			ID3data[1] = (byte) 0x92;//comId 歌曲名
			if (MediaInfo.MediaInfo_mTitle.length() > 0) {
				try {
					int len = MediaInfo.MediaInfo_mTitle.getBytes(className).length;
					byte[] TitleArray = new byte[len];
					if (TitleArray != null) {
						TitleArray = MediaInfo.MediaInfo_mTitle.getBytes(className);
						if (TitleArray.length > 31) {
							System.arraycopy(TitleArray, 0, ID3data, 2, 31);
						} else {
							System.arraycopy(TitleArray, 0, ID3data, 2, TitleArray.length);
						}
					}
				} catch (UnsupportedEncodingException e) {
					// // TODO Auto-generated catch block
					e.printStackTrace();
				}
			} else {
				for (int j = 2; j < ID3data.length; j++) {
					ID3data[j] = 0x00;
				}
			}
			if (mCurMode == AppMode.MUSIC || mCurMode == AppMode.VIDEO) {
				sendCmdToCan(ID3data, ID3data.length);
			}
		}
	}

	@Override
	public boolean RadioInfo() {
		byte[] pData = new byte[15];
		String sendData = null;
		if(RadioInfoData.RadioInfo_band == 0){
			pData[2] = 0x01;
			if(RadioInfoData.RadioInfo_Freq >= 10000){
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" ";
			}else{
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+"  ";
			}
			BigDecimal bd = new BigDecimal(100);
			BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
			float freq = bdFreq.divide(bd).floatValue();
			sendData = sendData + freq;
		}else if(RadioInfoData.RadioInfo_band == 1){
			pData[2] = 0x02;
			if(RadioInfoData.RadioInfo_Freq >= 10000){
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" ";
			}else{
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+"  ";
			}
			BigDecimal bd = new BigDecimal(100);
			BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
			float freq = bdFreq.divide(bd).floatValue();
			sendData = sendData + freq;
		}else if(RadioInfoData.RadioInfo_band == 2){
			pData[2] = 0x03;
			if(RadioInfoData.RadioInfo_Freq >= 10000){
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" ";
			}else{
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+"  ";
			}
			BigDecimal bd = new BigDecimal(100);
			BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
			float freq = bdFreq.divide(bd).floatValue();
			sendData = sendData + freq;
		}else if(RadioInfoData.RadioInfo_band == 3){
			pData[2] = 0x04;
			sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" " + RadioInfoData.RadioInfo_Freq;
		}else if(RadioInfoData.RadioInfo_band == 4){
			pData[2] = 0x05;
			sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" " + RadioInfoData.RadioInfo_Freq;
		}
		pData[0] = 0x0d;
		pData[1] = (byte) 0x91;
		for(int i=0; i<sendData.length(); i++){
			pData[i+3] = (byte) sendData.charAt(i);
		}
		sendCmdToCan(pData, pData.length);

		return false;
	}

	//开始导航
	private static final int BEGIN_NAVIGATION = 8;
	private static final int END_NAVIGATION = 9;
	//开始模拟导航
	public static final int BEGIN_SIMULATE_NAVIGATION = 10;
	private static final int PAUSE_SIMULATE_NAVIGATION = 11;
	private static final int END_SIMULATE_NAVIGATION = 12;
	private boolean isNavi = false;

	@Override
	public void NaviInfoChange(Intent intent) {
		super.NaviInfoChange(intent);
		int type = intent.getIntExtra("KEY_TYPE", 0);
		if(type == 10019){
			int state = intent.getIntExtra("EXTRA_STATE", 0); // 获取导航状态
			if(state == BEGIN_NAVIGATION || state == BEGIN_SIMULATE_NAVIGATION){
				isNavi = true;
			}else if(state == END_NAVIGATION || state == PAUSE_SIMULATE_NAVIGATION || state == END_SIMULATE_NAVIGATION){
				isNavi = false;
			}
		}
		if(type != 10001){//引导信息
			return;
		}
		//当前导航路段剩余距离（到一个点的距离）
		int nextPotDistance = intent.getIntExtra(GuideInfoExtraKey.SEG_REMAIN_DIS,0);
		//转向图标编号
		int naviIcon = intent.getIntExtra(GuideInfoExtraKey.ICON, 0);

		byte[] data = new byte[21];
		data[0] = 19;
		data[1] = (byte) 0xE4;
		if(isNavi){
			data[2] = (byte) 0x80;
		}else{
			data[2] = 0x00;
		}
		data[3] = (byte) 0x80;
		data[4] = (byte) ((nextPotDistance*10) >> 24);
		data[5] = (byte) ((nextPotDistance*10) >> 16);
		data[6] = (byte) ((nextPotDistance*10) >> 8);
		data[7] = (byte) (nextPotDistance*10);
		data[8] = 0x00;
		data[18] = getIcon(naviIcon);
		sendCmdToCan(data, data.length);

		//导航路径显示
		String strRoad = intent.getStringExtra(GuideInfoExtraKey.CUR_ROAD_NAME);
		try{
			byte[] strData = strRoad.getBytes("UTF-16LE");
			byte[] sendData = new byte[34];
			sendData[0] = 0x20;
			sendData[1] = (byte) 0xE5;
			if (strData.length > 31) {
				System.arraycopy(strData, 0, sendData, 2, 31);
			} else {
				System.arraycopy(strData, 0, sendData, 2, strData.length);
			}
			sendCmdToCan(sendData, sendData.length);
		}catch (Exception e){
			e.printStackTrace();
		}
	}

	private byte getIcon(int icon){
		byte rIcon = 0;
		if (icon == 9) {//直行图标
			rIcon = 1;
		}
		else if (icon == 5) {//右前方图标
			rIcon = 2;
		}
		else if (icon == 3) {//右转图标
			rIcon = 3;
		}
		else if (icon == 7) {//右后方图标
			rIcon = 4;
		}
		//后转？,找不到该图标
		else if (icon == 8) {//左转掉头图标
		}
		else if (icon == 6) {//左后方图标
			rIcon = 6;
		}
		else if (icon == 2) {//左转图标
			rIcon = 7;
		}
		else if (icon == 7) {//左前方图标
			rIcon = 8;
		}else if (icon == 11) {//进入环岛图标，右侧通行地区的逆时针环岛
		}
		else if (icon == 17) {//+进入环岛图标，左侧通行地区的顺时针环岛
		}
		else if (icon == 15) {//目的
			rIcon = 0x0E;
		}
		return rIcon;
	}



}
