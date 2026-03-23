package com.hcn.autocan.oudi.jac;

import java.io.UnsupportedEncodingException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;

import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.RelativeLayout;
import static android.carsource.McuConstant.*;

import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.HW_SettingFragmet;
import com.hcn.autocan.hiworld.gm.setting.IMenuItem;
import com.hcn.autocan.hiworld.gm.setting.ISettingItem;
import com.hcn.autocan.hiworld.gm.setting.MenuItem;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.gm.setting.SettingItem;
import com.hcn.common.*;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.ConvertHelper;
import com.hcn.util.Util;

public class Jac_DataDecorder extends CanDataBaseDecorder {
	private String TAG = "jac";

	private int mCurMinute = -1;
	CanbusData_Jac mCanbusData = null;
	private int[] doorValue = new int[6];
	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
	private IAir air_obj;
	protected CanAirWindowDisp mAirView = null;

	int[][] Menu_S7 = {
			{R.drawable.can_tpms, R.string.TPMS},
			{R.drawable.can_setting, R.string.main_canset}
	};

	public Jac_DataDecorder(Context context) {
		// // TODO Auto-generated constructor stub
		super(context);
		mCanbusData = new CanbusData_Jac();
		air_obj = new AIR();
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		mDoorView = new CanDoorWindow(R.layout.door_layout);
		mRadarView = new CanRadarWindow(R.layout.radar_layout);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,
				this);
		mRadarVedioView.SetRadarDisplay(0, true);
		mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
			@Override
			public void OnTouch(View v, MotionEvent event) {
				if (CanApp.getCanBusType() != AutoCanBusType.OD_JAC_S7_360) {
					return;
				}
				byte[] data = new byte[8];
				data[0] = (byte) 0xA8;
				data[1] = 0x06;
				data[3] = Util.HiByte((char) event.getX());
				data[4] = Util.LoByte((char) event.getX());
				data[5] = Util.HiByte((char) (event.getY()*(1000/600)));
				data[6] = Util.LoByte((char) (event.getY()*(1000/600)));
				data[7] = 0x00;// 保留
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = 0x01;
					sendCmdToCan(data, data.length);
				}else if (event.getAction() == MotionEvent.ACTION_UP) {
					data[2] = 0x00;
					sendCmdToCan(data, data.length);
				}
			}
		});
		initSetting();
	}

	@Override
	public int[][] getMainMenuItemData() {
		// TODO Auto-generated method stub

		if(CanApp.getCanBusType() == AutoCanBusType.OD_JAC_R3){
			int[][] menuItem = {{R.drawable.can_tpms, R.string.TPMS},
					{R.drawable.can_setting, R.string.main_canset}};
			return menuItem;
		}else if(CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S7_360
		|| CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S7){
			return Menu_S7;
		} else {
			int[][] menuItem = {{R.drawable.can_tpms, R.string.TPMS}};
			return menuItem;
		}
	}

	private byte[] airArr = null;
	@Override
	public boolean ParseData(byte[] pData, int size) {
		// // TODO Auto-generated method stub 
		switch (pData[0]) {

		case 0x11:
			if(!Util.checkDiff(pData,airArr,pData[1],2)) {
				return false;
			}
			ReadAirInfo(pData, size);
			airArr = pData;
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, pData[1]);
			break;
		case 0x21:

			if ((pData[3] & 0xff) == 1) {
				handleSWCPress(pData[2] & 0xFF);
			} else if ((pData[3] & 0xff) == 2) {
				handleSWCContinuePress();
			} else {
				handleSWCRelease(mCurrentSWCKeyCode);
			}
			break;

		case 0x22:
			ReadRearRadarInfo(pData, size);
			break;
		case 0x23:
			ReadFrontRadarInfo(pData, size);
			break;
		case 0x28:
			ReadDoorInfo(pData, size);
			break;
		case 0x30:
			ReadAngleInfo(pData, size);
			break;
		case 0x38:
			ReadTpmsInfo(pData);
			break;
		case 0x39:
			ReadTpmsAlarm(pData);//未处理完
			break;
		case 0x40:
			ReadSettingInfo(pData);
			break;
		case 0x7F:// version
			ReadVersionInfo(pData, size);
			break;

		}
		NotifyUI(mCanbusData, 0);

		return false;
	}

	@Override
	public void AccOffOnStatus(int AccOn) {
		super.AccOffOnStatus(AccOn);
		if (AccOn == 1) {
			byte[] pData = new byte[3];
			pData[0] = (byte) 0x90;
			pData[1] = 0x01;
			pData[2] = 0x22;
			sendCmdToCan(pData, pData.length);
		} else {
			for (int i = 0; i < doorValue.length; i++) {
				doorValue[i] = 0;
			}
		}
	}

	@Override
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}

	ISettingItem item_0x01 = new SettingItem();
	ISettingItem item_0x02 = new SettingItem();
	ISettingItem item_0x03 = new SettingItem();
	ISettingItem item_0x04 = new SettingItem();
	ISettingItem item_0x05 = new SettingItem();
	ISettingItem item_0x06 = new SettingItem();
	ISettingItem item_0x07 = new SettingItem();
	ISettingItem item_0x08 = new SettingItem();
	ISettingItem item_0x09 = new SettingItem();
	ISettingItem item_0x0A = new SettingItem();

	ISettingItem item_0x0B = new SettingItem();

	ISettingItem item_0x0C = new SettingItem();
	ISettingItem item_0x0D = new SettingItem();
	ISettingItem item_0x0E = new SettingItem();
	ISettingItem item_0x0F = new SettingItem();
	ISettingItem item_0x10 = new SettingItem();

	ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
	IMenuItem menuSetting = new MenuItem();

	private void initSetting() {
		String[][] str_0x01 = {
				{ getStr(R.string.Low), getStr(R.string.Middle), getStr(R.string.High) },
				{ "A7020100", "A7020101", "A7020102" } };
		item_0x01.setItemTitle(getStr(R.string.jac_setting_volume));
		item_0x01.setItemDialogStr(str_0x01);
		String[][]  str_0x02 = {
				{ getStr(R.string.jac_zero_second), getStr(R.string.thirty_second), getStr(R.string.SixtySecond)
						, getStr(R.string.time90s), getStr(R.string.OneTwenty)},
				{ "A7020200", "A7020201", "A7020202", "A7020203", "A7020204" } };
		item_0x02.setItemTitle(getStr(R.string.jac_light_outside_delay_time));
		item_0x02.setItemDialogStr(str_0x02);
		String[][]  str_0x03= {
				{ getStr(R.string.jac_zero_second), getStr(R.string.jac_fifteen_second), getStr(R.string.thirty_second)
						, getStr(R.string.jac_fortyfive_second), getStr(R.string.SixtySecond)},
				{ "A7020300", "A7020301", "A7020302", "A7020303", "A7020304" } };
		item_0x03.setItemTitle(getStr(R.string.jac_light_inside_delay_time));
		item_0x03.setItemDialogStr(str_0x03);
		String[][] str_0x04 = {
				{ getStr(R.string.Close), getStr(R.string.jac_15km_lock), getStr(R.string.jac_40km_lock) },
				{ "A7020400", "A7020401", "A7020402" } };
		item_0x04.setItemTitle(getStr(R.string.jac_autospeed_lock));
		item_0x04.setItemDialogStr(str_0x04);
		String[][] str_0x05 = {
				{ getStr(R.string.Close), getStr(R.string.Open)},
				{ "A7020500", "A7020501"} };
		item_0x05.setItemTitle(getStr(R.string.jac_fortify_voice));
		item_0x05.setItemDialogStr(str_0x05);
		String[][] str_0x06 = {
				{ getStr(R.string.Close), getStr(R.string.Open)},
				{ "A7020600", "A7020601"} };
		item_0x06.setItemTitle(getStr(R.string.jac_locate_light));
		item_0x06.setItemDialogStr(str_0x06);
		String[][] str_0x07 = {
				{ getStr(R.string.Close), getStr(R.string.Open)},
				{ "A7020700", "A7020701"} };
		item_0x07.setItemTitle(getStr(R.string.jac_turn_assitant_light));
		item_0x07.setItemDialogStr(str_0x07);
		String[][] str_0x08 = {
				{ "15km/h", "30km/h"},
				{ "A7020800", "A7020801"} };
		item_0x08.setItemTitle(getStr(R.string.jac_panorama_exit_speed));
		item_0x08.setItemDialogStr(str_0x08);
		String[][] str_0x09 = {
				{ getStr(R.string.Low), getStr(R.string.common), getStr(R.string.High) },
				{ "A7020900", "A7020901", "A7020902" } };
		item_0x09.setItemTitle(getStr(R.string.jac_0x09));
		item_0x09.setItemDialogStr(str_0x09);
		String[][] str_0x0A = {
				{ getStr(R.string.Close), getStr(R.string.Open)},
				{ "A7020A00", "A7020A01"} };
		item_0x0A.setItemTitle(getStr(R.string.hw_jh_auto_win));
		item_0x0A.setItemDialogStr(str_0x0A);
		String[][] str_0x0C = {
				{ getStr(R.string.Close), getStr(R.string.Open)},
				{ "A7020C00", "A7020C01"} };
		item_0x0C.setItemTitle(getStr(R.string.hw_jh_elec_mirror));
		item_0x0C.setItemDialogStr(str_0x0C);
		String[][] str_0x0D = {
				{ getStr(R.string.Close), getStr(R.string.Open)},
				{ "A7020D00", "A7020D01"} };
		item_0x0D.setItemTitle(getStr(R.string.jac_0x0D));
		item_0x0D.setItemDialogStr(str_0x0D);
		String[][] str_0x0E = {
				{ getStr(R.string.Close), getStr(R.string.Open)},
				{ "A7020E00", "A7020E01"} };
		item_0x0E.setItemTitle(getStr(R.string.jac_0x0E));
		item_0x0E.setItemDialogStr(str_0x0E);
		String[][] str_0x0F = {
				{"1", "2","3","4","5"},
				{ "A7020F01", "A7020F02","A7020F03", "A7020F04","A7020F05"} };
		item_0x0F.setItemTitle(getStr(R.string.jac_0x0F));
		item_0x0F.setItemDialogStr(str_0x0F);
		String[][]  str_0x10 = {
				{"1", "2","3","4","5"},
				{ "A7021001", "A7021002","A7021003", "A7021004","A7021005"} };
		item_0x10.setItemTitle(getStr(R.string.jac_0x10));
		item_0x10.setItemDialogStr(str_0x10);

		settingList.clear();
		settingList = addToSettingItem(settingList, item_0x01);
		settingList = addToSettingItem(settingList, item_0x02);
		settingList = addToSettingItem(settingList, item_0x03);
		settingList = addToSettingItem(settingList, item_0x04);
		settingList = addToSettingItem(settingList, item_0x05);
		settingList = addToSettingItem(settingList, item_0x06);
		settingList = addToSettingItem(settingList, item_0x07);
		settingList = addToSettingItem(settingList, item_0x08);
		settingList = addToSettingItem(settingList, item_0x09);
		settingList = addToSettingItem(settingList, item_0x0A);
		settingList = addToSettingItem(settingList, item_0x0C);
		settingList = addToSettingItem(settingList, item_0x0D);
		settingList = addToSettingItem(settingList, item_0x0E);
		settingList = addToSettingItem(settingList, item_0x0F);
		settingList = addToSettingItem(settingList, item_0x10);

		menuSetting.setMenuTitle("setting");
		menuSetting.setSettingItem(settingList);
		allMenu = addToMenu(allMenu, menuSetting);
	}

	private void ReadSettingInfo(byte[] pData) {
		item_0x01.setItemIndex(pData[2]&0xff);
		item_0x02.setItemIndex(pData[3]&0xff);
		item_0x03.setItemIndex(pData[4]&0xff);
		item_0x04.setItemIndex(pData[5]&0xff);
		item_0x05.setItemIndex(pData[6]&0xff);
		item_0x06.setItemIndex(pData[7]&0xff);
		item_0x07.setItemIndex(pData[8]&0xff);
		item_0x08.setItemIndex(pData[9]&0xff);
		item_0x09.setItemIndex(pData[10]&0xff);
		item_0x0A.setItemIndex(pData[11]&0xff);
		item_0x0C.setItemIndex(pData[13]&0xff);
		item_0x0D.setItemIndex(pData[14]&0xff);
		item_0x0E.setItemIndex(pData[15]&0xff);
		item_0x0F.setItemIndex((pData[16]&0xff)-1);
		item_0x10.setItemIndex((pData[17]&0xff)-1);
		initSetting();
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	private void ReadTpmsAlarm(byte[] pData) {
		mCanbusData.mFLException = pData[2] & 0xFF;
		mCanbusData.mFRException = pData[3] & 0xFF;
		mCanbusData.mRLException = pData[4] & 0xFF;
		mCanbusData.mRRException = pData[5] & 0xFF;
		
		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
	}

	private void ReadTpmsInfo(byte[] pData) {
		mCanbusData.mFLTemp = (pData[2] & 0xFF) - 40;
		mCanbusData.mFRTemp = (pData[3] & 0xFF) - 40;
		mCanbusData.mRLTemp = (pData[4] & 0xFF) - 40;
		mCanbusData.mRRTemp = (pData[5] & 0xFF) - 40;
		DecimalFormat df = new DecimalFormat("#.#");
		mCanbusData.mFLPress = Float.parseFloat(df
				.format(((pData[6] & 0xFF) * 0.02745)));
		mCanbusData.mFRPress = Float.parseFloat(df
				.format(((pData[7] & 0xFF) * 0.02745)));
		mCanbusData.mRLPress = Float.parseFloat(df
				.format(((pData[8] & 0xFF) * 0.02745)));
		mCanbusData.mRRPress = Float.parseFloat(df
				.format(((pData[9] & 0xFF) * 0.02745)));
		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
	}

	private void ReadFrontRadarInfo(byte[] pData, int size) {
		if (pData[2] == 0x00) {
			mRadarVedioView.mFrontLeft = 8;
			mRadarView.mFrontLeft = 8;
		} else {
			mRadarVedioView.mFrontLeft = GetRadarLevel(
					Util.byteToInt(pData[2]), 4);
			mRadarView.mFrontLeft = GetRadarLevel(Util.byteToInt(pData[2]), 4);
		}

		if (pData[3] == 0x00) {
			mRadarVedioView.mFrontMidLeft = 8;
			mRadarView.mFrontMidLeft = 8;
		} else {
			mRadarVedioView.mFrontMidLeft = GetRadarLevel(
					Util.byteToInt(pData[3]), 4);
			mRadarView.mFrontMidLeft = GetRadarLevel(Util.byteToInt(pData[3]),
					4);
		}

		if (pData[4] == 0x00) {
			mRadarVedioView.mFrontMidRight = 8;
			mRadarView.mFrontMidRight = 8;
		} else {
			mRadarVedioView.mFrontMidRight = GetRadarLevel(
					Util.byteToInt(pData[4]), 4);
			mRadarView.mFrontMidRight = GetRadarLevel(Util.byteToInt(pData[4]),
					4);
		}

		if (pData[5] == 0x00) {
			mRadarVedioView.mFrontRight = 8;
			mRadarView.mFrontRight = 8;
		} else {
			mRadarVedioView.mFrontRight = GetRadarLevel(
					Util.byteToInt(pData[5]), 4);
			mRadarView.mFrontRight = GetRadarLevel(Util.byteToInt(pData[5]), 4);
		}

		if (mbackCarStatus == START) {
			mRadarVedioView.RefreshUpdata();
		} else {
			if (mRadarView.getShow()) {
				mRadarView.RefreshUpdata();
			}
		}
	}

	private void ReadRearRadarInfo(byte[] pData, int size) {

		if (pData[2] == 0x00) {
			mRadarVedioView.mRearLeft = 8;
			mRadarView.mRearLeft = 8;
		} else {
			mRadarVedioView.mRearLeft = GetRadarLevel(Util.byteToInt(pData[2]),
					4);
			mRadarView.mRearLeft = GetRadarLevel(Util.byteToInt(pData[2]), 4);
		}
		if (pData[3] == 0x00) {
			mRadarVedioView.mRearMidLeft = 8;
			mRadarView.mRearMidLeft = 8;
		} else {
			mRadarVedioView.mRearMidLeft = GetRadarLevel(
					Util.byteToInt(pData[3]), 4);
			mRadarView.mRearMidLeft = GetRadarLevel(Util.byteToInt(pData[3]), 4);
		}
		if (pData[4] == 0x00) {
			mRadarVedioView.mRearMidRight = 8;
			mRadarView.mRearMidRight = 8;
		} else {
			mRadarVedioView.mRearMidRight = GetRadarLevel(
					Util.byteToInt(pData[4]), 4);
			mRadarView.mRearMidRight = GetRadarLevel(Util.byteToInt(pData[4]),
					4);
		}
		if (pData[5] == 0x00) {
			mRadarVedioView.mRearRight = 8;
			mRadarView.mRearRight = 8;
		} else {
			mRadarVedioView.mRearRight = GetRadarLevel(
					Util.byteToInt(pData[5]), 4);
			mRadarView.mRearRight = GetRadarLevel(Util.byteToInt(pData[5]), 4);
		}

		/*
		 * Message msg = new Message(); msg.arg1 = Util.getData(pData[6], 7);
		 * mRadarSwitchHandler.sendMessage(msg);
		 */

		if (mbackCarStatus == START) {

			mRadarVedioView.RefreshUpdata();
		} else {
			// mRadarView.Refresh();
			if (mRadarView.getShow()) {
				mRadarView.RefreshUpdata();
			}
		}

	}

	private Handler mRadarSwitchHandler = new Handler() {
		@Override
		public void handleMessage(Message msg) {
			RelativeLayout relLayout = (RelativeLayout) mRadarVedioView
					.getLayout().findViewById(R.id.radar_right_show_layout);
			if (msg.arg1 == 1) {
				relLayout.setVisibility(View.VISIBLE);
			} else {
				relLayout.setVisibility(View.GONE);
			}
			relLayout = null;
		};
	};

	private int GetRadarLevel(int data, int max) {

		int level = 0;

		if (max == 3) {
			if (data == 1) {
				level = 1;
			} else if (data == 2) {
				level = 4;
			} else if (data == 3) {
				level = 7;
			} else {
				level = 8;
			}
		} else if (max == 4) {
			if (data == 1) {
				level = 7;
			} else if (data == 2) {
				level = 5;
			} else if (data == 3) {
				level = 3;
			} else if (data == 4) {
				level = 1;
			} else {
				level = 8;
			}
		}

		return level;
	}

	/**
	 * @param pData
	 *            -1 表示右 1表示左
	 * */
	private void ReadAngleInfo(byte[] pData, int size) {

		int eps = 0;
		int direction = 0;
		short tmpdata = (short) (((Util.getData(pData[2], 0, 6)) << 8) + (pData[3] & 0xFF));
		// short tmpdata = 100;
		Log.e(TAG, "tmpdata:" + tmpdata);
		int tag = Util.getData(pData[2], 7);
		if (tag == 1) {
			direction = -1;
			eps = (int) ((tmpdata * 54.0) / 0x2ee0);
		} else {
			direction = 1;
			eps = (int) ((tmpdata * 54.0) / 0x2ee0);
		}

		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//

	}

	private void ReadDoorInfo(byte[] pData, int size) {
		int[] doorInfos = new int[6];

		mDoorView.mFrontLeft = doorInfos[0] = Util.getData(pData[2], 6, 6);
		mDoorView.mFrontRight = doorInfos[1] = Util.getData(pData[2], 7, 7);
		mDoorView.mRearLeft = doorInfos[2] = Util.getData(pData[2], 4, 4);
		mDoorView.mRearRight = doorInfos[3] = Util.getData(pData[2], 5, 5);
		mDoorView.mRear = doorInfos[4] = Util.getData(pData[2], 3, 3);
		mDoorView.mFront = doorInfos[5] = Util.getData(pData[2], 2);

		Log.e(TAG, "mFrontLeft:" + mDoorView.mFrontLeft);

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		Log.e(TAG, "nIsHasOneOpen:" + nIsHasOneOpen);
		if (!Arrays.equals(doorInfos, doorValue)) {
			if (nIsHasOneOpen == 0) {
				mDoorView.HideMsg();
			} else {
				mDoorView.RefreshWithoutTimeout();
			}
		}
		doorValue = doorInfos;
	}

	float old_outdoor_data = 0;
	private void ReadAirInfo(byte[] pData, int size) {
		air_obj.AC(Util.getData(pData[2], 6, 6));	//AC
		if(Util.getData(pData[2], 4, 5) == 1) {
			air_obj.cycleMode(1);
		}else if(Util.getData(pData[2], 4, 5) == 0) {
			air_obj.cycleMode(2);
		}else{
			air_obj.cycleMode(2);
		}
		air_obj.autoMode(Util.getData(pData[2], 3, 3));
		air_obj.dual(Util.getData(pData[2], 2, 2));
		air_obj.rearDisFog(Util.getData(pData[2], 1, 1));
		air_obj.windMode(dealWindMode(pData[3]));
		air_obj.windLevelMax(8);
		air_obj.windLevel(pData[4]&0xFF);
		air_obj.setLeftTemp(dealTemp(pData[5] & 0xff));
		air_obj.setRightTemp(dealTemp(pData[6] & 0xff));
		air_obj.leftChairHeat(Util.getData(pData[8], 4, 7));
		air_obj.rightChairHeat(Util.getData(pData[8], 0, 3));
		air_obj.leftChairWind(Util.getData(pData[9], 4, 7));
		air_obj.rightChairWind(Util.getData(pData[9], 0, 3));

		float outdoorTemp = Util.get1byteToShort(pData[7])- 40;
		float outdoorData = Util.get1byteToShort(pData[7]) - 40;
		if (outdoorData != old_outdoor_data) {
				mCanbusData.outdoortemp = outdoorTemp
						+ mServiceContext.getString(R.string.Centigrade);
			if (Util.get1byteToShort(pData[7]) == 0xFF) {
				mCanbusData.outdoortemp = "_._"
						+ mServiceContext.getString(R.string.Centigrade);
			}else if (Util.get1byteToShort(pData[7]) == 0xFE) {
				mCanbusData.outdoortemp = null;
			}
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, pData[0]);
			old_outdoor_data = outdoorData;
			return;
		}

		if (((air_obj.getPowerFlag() == 1) || (air_obj.getWind_level() > 0))
				&& CanApp.air_show) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
	}

	private String dealTemp(int data) {
		String t_temp = "";
		if(data == 0) {
			t_temp = "LO";
		}else if(data == 30) {
			t_temp = "HI";
		}else if(data < 30 && data > 0) {
			t_temp = 17 + data*0.5f +"";
		}else {
			t_temp = "_._";
		}
		return t_temp;
	}

	private int dealWindMode(int data) {
		switch (data) {
			case 0x01:
				return MyContants.WM_PARALLEL;
			case 0x02:
				return MyContants.WM_PARALLEL_DOWN;
			case 0x03:
				return MyContants.WM_DOWN;
			case 0x04:
				return MyContants.WM_UP_DOWN;
			case 0x05:
				return MyContants.WM_UP;
		}
		return 0;
	}

	@Override
	public void handleSWCLongPress() {
		super.handleSWCLongPress();
		mSWCKeyIntervalTime = System.currentTimeMillis();
	}

	@Override
	public void handleSWCPress(int keycode) {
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
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x04:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x06:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			break;
		case 0x07:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
			break;
		case 0x08:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
			break;
		case 0x09:
			if(CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S7_360
			|| CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S7_360) {
				if(BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				}else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				}
				break;
			}
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
					|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			} else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x0A:
			if(CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S7_360
					|| CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S7_360) {
				if(BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				}else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			}
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			break;
		case 0x0b:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x0C:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x12:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
			break;
		case 0x80:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x81:
			if(CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S7_360
					|| CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S7_360) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
			break;
			}
			if(CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S2MINI ||
					CanApp.getCanBusType() == AutoCanBusType.OD_JAC_R3){
				mCurrentSWCKeyCode = K_SETUP;
			}else{
			    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			}
			break;
		case 0x82:
			if(CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S2MINI ||
					CanApp.getCanBusType() == AutoCanBusType.OD_JAC_R3 ||
					CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S7 ||
					CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S7_360
			){
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
			}else{
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			}
			break;
		case 0x83:
			if(CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S2MINI ||
					CanApp.getCanBusType() == AutoCanBusType.OD_JAC_R3 ||
					CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S7 ||
					CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S7_360
			){
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
			}else{
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			}
			break;
		case 0x84:
			if(CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S2MINI ||
					CanApp.getCanBusType() == AutoCanBusType.OD_JAC_R3 ||
					CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S7 ||
					CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S7_360
			){
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
			}else{
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
			}
			break;
		case 0x85:
			if(CanApp.getCanBusType() == AutoCanBusType.OD_JAC_R3 ||
					CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S2MINI ||
					CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S7 ||
					CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S7_360
			){
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			}else{
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
						|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
			}
			break;
		case 0x86:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
			break;
		case 0x87:
			if(CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S2MINI
			|| CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S7
			||CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S7_360
			||CanApp.getCanBusType() == AutoCanBusType.OD_JAC_R3){
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			}else{
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
			}
			break;
		case 0x88:
			if(CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S7
					||CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S7_360
			) {
				mCurrentSWCKeyCode = K_BACKLIGHT;
				break;
			}
			mCurrentSWCKeyCode = K_SETUP;
			break;
		case 0x89:
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
					|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			} else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x8A:
			if(CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S2MINI ||
					CanApp.getCanBusType() == AutoCanBusType.OD_JAC_R3){
			}else{
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			}
			break;
		case 0x8B:
			if(CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S2MINI ||
					CanApp.getCanBusType() == AutoCanBusType.OD_JAC_R3){
			}else{
				mCurrentSWCKeyCode = K_SETUP;
			}
			break;
		case 0x8C:
			if(CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S2MINI ||
					CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S7 ||
					CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S7_360 ||
					CanApp.getCanBusType() == AutoCanBusType.OD_JAC_R3){
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
						|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			}
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x8D:	//车辆设置
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_SETTINGS;
			break;
		case 0x8E:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
			break;

		}

	}

	@Override
	public void handleSWCRelease(int keycode) {

		Log.e(TAG, "handleSWCRelease");
		if (mCurrentSWCKeyCode == 0) {
			return;
		}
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

	private void ReadVersionInfo(byte[] pData, int size) {

		String isoString = "";
		try {
			isoString = new String(pData, "ISO-8859-1");
		} catch (UnsupportedEncodingException e) {
			// // TODO Auto-generated catch block
			e.printStackTrace();
		}
		Log.e(TAG, "length:" + pData.length);
		isoString = isoString.substring(2, size);
		mCanbusData.CanVersion = isoString;
		mCanbusData.setRefreshType(CanBaseData.CanVersionType);

	}

	@Override
	public CanBaseData getCanbusData() {
		if (mCanbusData == null) {
			mCanbusData = new CanbusData_Jac();
		}
		return mCanbusData;
	}

	@Override
	public void TimeChangCallBack() {
		Time t = new Time();
		t.setToNow();
		if (mCurMinute != t.minute) {
			mCurMinute = t.minute;
			SendData(CanDataBaseDecorder.canBusSendTimeSetData, 0, 0);
		}
	}

	@Override
	public synchronized boolean SendData(int wParam, int lParamH, int lParamL) {
		switch (wParam) {
		case canBusSendTimeSetData:
			byte[] pData = new byte[7];
			pData[0] = (byte) 0x82;
			pData[1] = (byte) 0x06;
			Time t = new Time();
			t.setToNow();
			pData[2] = (byte) t.year;
			pData[3] = (byte) ((t.month + 1)<<4 + (t.year << 8));
			pData[4] = (byte) t.monthDay;
			pData[5] = (byte) t.hour; // 0-23
			pData[6] = (byte) t.minute;

			sendCmdToCan(pData, pData.length);

			break;
		}
		return super.SendData(wParam, lParamH, lParamL);

	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
			int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
			String mTitle, String mAlbum, String mArtist, String mDisplayname,
			int mHour, int mMinute, int mSecond) {
		// // TODO Auto-generated method stub
		// SendData(canBusMediaInfo, 0, 0);
		sendMediaInfo();
	}

	private int mCurSource = -1;

	private void sendMediaInfo() {

		byte[] sendData = new byte[17];

		sendData[0] = (byte) 0xC6;
		sendData[1] = 0x0e;
		sendData[2] = 0x02;
		sendData[3] = (byte) (MediaInfo.mCurrentIndex >> 8);
		sendData[4] = (byte) MediaInfo.mCurrentIndex;

		if ((mCurSource == AppMode.MUSIC || mCurSource == AppMode.VIDEO)) {
			sendCmdToCan(sendData, sendData.length);
		}
	}
	
	@Override
	public synchronized void ModeChangCallBack(int curMode, String arg1) {
		super.ModeChangCallBack(curMode, arg1);
		mCurSource = curMode;
		byte[] data = new byte[17];
		data[0] = (byte) 0xC6;
		data[1] = 0x0E;
		switch (curMode) {
		case AppMode.TUNER:
			RadioInfo();
			return;
		case AppMode.MUSIC:
		case AppMode.VIDEO:
			sendMediaInfo();
			return;
		case AppMode.NAVI:
			data[2] = 0x08;
			break;
		case AppMode.IPOD:
			break;
		case AppMode.AUX:
			data[2] = 0x07;
			break;
		
		case AppMode.BTA2DP: 
			data[2] = 0x04;
			break;
		}
		sendCmdToCan(data, data.length);
	}

	@Override
	public void sendStringCmd(String str) {
		byte[] cmdArr = null;
		cmdArr = ConvertHelper.hexString2ByteArray(str);
		sendCmdToCan(cmdArr, cmdArr.length);
		cmdArr = null;
	}

	@Override
	public void RequestData() {
		if(CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S7_360) {
			sendStringCmd("A7021101");
		}else if(CanApp.getCanBusType() == AutoCanBusType.OD_JAC_S7) {
			sendStringCmd("A7021100");

		}
		byte[] pData = new byte[3];
		pData[0] = (byte) 0x90;
		pData[1] = 0x01;
		pData[2] = 0x21;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x27;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x28;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x29;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x30;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x68;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x6A;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x06;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x07;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x08;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x09;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x0A;
		sendCmdToCan(pData, pData.length);
	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub

	}

	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub

	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
		// TODO Auto-generated method stub
		byte[] data = new byte[3];
		data[0] = (byte) 0xC4;
		data[1] = 0x01;
		data[2] = (byte) (vol % 30);
		sendCmdToCan(data, data.length);
	}

	@Override
	public boolean RadioInfo() {
		// TODO Auto-generated method stub
		byte[] data = new byte[17];
		data[0] = (byte) 0xC6;
		data[1] = 0x0E;
		Log.e(TAG, ""+RadioInfoData.RadioInfo_Freq);
		switch (RadioInfoData.RadioInfo_band) {
		case 0:
		case 1:
		case 2:
			data[2] = 0x00;
			data[3] = (byte) (RadioInfoData.RadioInfo_Freq >> 8);
			data[4] = (byte) RadioInfoData.RadioInfo_Freq;
			break;
		
		case 3:
		case 4:
			data[2] = 0x01;
			data[3] = (byte) (RadioInfoData.RadioInfo_Freq << 8);
			data[4] = (byte) RadioInfoData.RadioInfo_Freq;
			break;

		default:
			break;
		}
		sendCmdToCan(data, data.length);
		return false;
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

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if(canActivity == null) {
			return;
		}
		if(imageID == R.drawable.can_tpms){
			canActivity.switchFragment(JacTPMSFragment.class.getName());
		}else if(imageID == R.drawable.can_setting){
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		}
	}
}
