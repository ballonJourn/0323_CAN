package com.hcn.autocan.oudi.jac;

import static android.carsource.McuConstant.K_BACKLIGHT;
import static android.carsource.McuConstant.K_SETUP;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.RelativeLayout;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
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
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.GuideInfoExtraKey;
import com.hcn.util.Util;
import com.hcn.util.VoiceCtrlContants;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * @author：yuhaifeng
 * @Date: 2023/01/31
 * @Description: 江淮嘉悦A5串口通讯
 */
public class Jac_A5_DataDecorder extends CanDataBaseDecorder {
	private String TAG = "jac";

	private int mCurMinute = -1;
	CanbusData_Jac mCanbusData = null;
	private int[] doorValue = new int[6];
	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
	private IAir air_obj;
	protected CanAirWindowDisp mAirView = null;

	int[][] Menu_A5 = {
			{R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_air, R.string.main_carAir },
			{R.drawable.can_tpms, R.string.TPMS},
	};

	int[] AIR_INVISIBLE_ID = {
			R.id.air_set_dual,
			R.id.air_set_right_heat,
			R.id.air_set_wind_up,
			R.id.air_set_wind_down,
			R.id.air_set_wind_palle,
	};
	int[] VISIBLE_ID = {
			R.id.air_set_auto,
			R.id.air_set_wind_mode,
	};

	public Jac_A5_DataDecorder(Context context) {
		// // TODO Auto-generated constructor stub
		super(context);
		mCanbusData = new CanbusData_Jac();
		air_obj = new AIR();
		air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		air_obj.setVisibleID(VISIBLE_ID);
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		mDoorView = new CanDoorWindow(R.layout.door_layout);
		mRadarView = new CanRadarWindow(R.layout.radar_layout);
		air_obj.windLevelMax(8);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,
				this);
		mRadarVedioView.SetRadarDisplay(0, true);
		mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
			@Override
			public void OnTouch(View v, MotionEvent event) {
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
		return Menu_A5;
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
			case 0x42:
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
	ISettingItem item_0x0d = new SettingItem();

	ISettingItem item_C801 = new SettingItem();
	ISettingItem item_C802 = new SettingItem();
	ISettingItem item_C803 = new SettingItem();
	ISettingItem item_C804 = new SettingItem();
	ISettingItem item_C805 = new SettingItem();
	ISettingItem item_C806 = new SettingItem();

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
				{ "1", "2", "3", "4", "5","6","7","8","9","10"},
				{ "A7020701", "A7020702", "A7020703", "A7020704", "A7020705",
						"A7020706","A7020707","A7020708","A7020709","A702070A"} };
		item_0x07.setItemTitle(getStr(R.string.honda_BACKLIGHT_BRIGHTNESS));
		item_0x07.setItemDialogStr(str_0x07);
		String[][] str_0x08 = {
				{ getStr(R.string.Close), getStr(R.string.Open)},
				{ "A7020800", "A7020801"} };
		item_0x08.setItemTitle(getStr(R.string.AutoWiping));
		item_0x08.setItemDialogStr(str_0x08);
		String[][] str_0x09 = {
				{ getStr(R.string.jp_Norm), getStr(R.string.jp_Comf), getStr(R.string.jp_Sport) },
				{ "A7020900", "A7020901", "A7020902" } };
		item_0x09.setItemTitle(getStr(R.string.TurnDirectionHelpingMode));
		item_0x09.setItemDialogStr(str_0x09);
		String[][] str_0x0A = {
				{ getStr(R.string.Close), getStr(R.string.Open)},
				{ "A7020A00", "A7020A01"} };
		item_0x0A.setItemTitle(getStr(R.string.hw_jh_auto_win));
		item_0x0A.setItemDialogStr(str_0x0A);
		String[][] str_0x0B = {
				{ getStr(R.string.Close), getStr(R.string.Open)},
				{ "A7020B00", "A7020B01"} };
		item_0x0B.setItemTitle(getStr(R.string.str_automatic_close_rain));
		item_0x0B.setItemDialogStr(str_0x0B);
		String[][] str_0x0C = {
				{ getStr(R.string.Close), getStr(R.string.Open)},
				{ "A7020C00", "A7020C01"} };
		item_0x0C.setItemTitle(getStr(R.string.hw_jh_elec_mirror));
		item_0x0C.setItemDialogStr(str_0x0C);
		String[][] str_0x0D = {
				{ getStr(R.string.Close), getStr(R.string.Open)},
				{ "A7020D00", "A7020D01"} };
		item_0x0d.setItemTitle(getStr(R.string.ECOMode));
		item_0x0d.setItemDialogStr(str_0x0D);

		String[][] str_0xC801 = {
				{ getStr(R.string.Close), getStr(R.string.Open)},
				{ "C8020100", "C8020101"} };
		item_C801.setItemTitle(getStr(R.string.jac_atmos_lamp_switch));
		item_C801.setItemDialogStr(str_0xC801);

		String[][] str_0xC802 = {
				{ "1", "2", "3", "4", "5", "6","7","8","9","10"},
				{ "C8020201", "C8020202", "C8020203", "C8020204", "C8020205", "C8020206", "C8020207", "C8020208", "C8020209", "C802020A"}};
		item_C802.setItemTitle(getStr(R.string.hw_chAn_atmos_light));
		item_C802.setItemDialogStr(str_0xC802);

		String[][] str_0xC803 = {
				{ getStr(R.string.CheryStaticState), getStr(R.string.str_atmosphere_model_breath), getStr(R.string.musical_rhythm)},
				{ "C8020300", "C8020301", "C8020302"} };
		item_C803.setItemTitle(getStr(R.string.str_atmosphere_model));
		item_C803.setItemDialogStr(str_0xC803);

		String[][] str_0xC804 = {
				{ "1", "2", "3", "4", "5", "6","7","8","9","10", "11","12"},
				{ "C8020401", "C8020402","C8020403","C8020404","C8020405","C8020406","C8020407","C8020408","C8020409","C802040A","C802040B","C802040C"} };
		item_C804.setItemTitle(getStr(R.string.AmbientLightColor));
		item_C804.setItemDialogStr(str_0xC804);

		String[][] str_0xC805 = {
				{ getStr(R.string.str_full_of_spring), getStr(R.string.str_sun_like_fire), getStr(R.string.str_pleasant_autumn), getStr(R.string.str_white_snow),
						getStr(R.string.str_green_water), getStr(R.string.str_colorful), getStr(R.string.str_resplendent_magnificent), getStr(R.string.str_blue_sea_sky),
						getStr(R.string.str_purple_air_from_east), getStr(R.string.str_colorful_and_colorful)},
				{ "C8020500", "C8020501", "C8020502", "C8020503", "C8020504", "C8020505", "C8020506","C8020507","C8020508","C8020509"} };
		item_C805.setItemTitle(getStr(R.string.hw_bk_theme_color));
		item_C805.setItemDialogStr(str_0xC805);

		String[][] str_0xC806 = {
				{ getStr(R.string.Close), getStr(R.string.Open)},
				{ "C8020600", "C8020601"} };
		item_C806.setItemTitle(getStr(R.string.str_safe_mode));
		item_C806.setItemDialogStr(str_0xC806);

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
		settingList = addToSettingItem(settingList, item_0x0B);
		settingList = addToSettingItem(settingList, item_0x0C);
		settingList = addToSettingItem(settingList, item_0x0d);
		settingList = addToSettingItem(settingList, item_C801);
		settingList = addToSettingItem(settingList, item_C802);
		settingList = addToSettingItem(settingList, item_C803);
		settingList = addToSettingItem(settingList, item_C804);
		settingList = addToSettingItem(settingList, item_C805);
		settingList = addToSettingItem(settingList, item_C806);

		menuSetting.setMenuTitle("setting");
		menuSetting.setSettingItem(settingList);
		allMenu = addToMenu(allMenu, menuSetting);
	}

	private void ReadSettingInfo(byte[] pData) {
		if( (pData[0] & 0xff) == 0x40 ){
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
			item_0x0B.setItemIndex(pData[12]&0xff);
			item_0x0C.setItemIndex(pData[13]&0xff);
			item_0x0d.setItemIndex(pData[14]&0xff);
		}else {
			item_C801.setItemIndex(pData[2] & 0xff);
			item_C802.setItemIndex((pData[3] & 0xff) - 1);
			item_C803.setItemIndex(pData[4] & 0xff);
			item_C804.setItemIndex((pData[5] & 0xff) - 1);
			item_C805.setItemIndex(pData[6] & 0xff);
			item_C806.setItemIndex(pData[7] & 0xff);
		}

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
		mCanbusData.mFLTemp = (pData[2] & 0xFF) - 50;
		mCanbusData.mFRTemp = (pData[3] & 0xFF) - 50;
		mCanbusData.mRLTemp = (pData[4] & 0xFF) - 50;
		mCanbusData.mRRTemp = (pData[5] & 0xFF) - 50;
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
		air_obj.AC(Util.getData(pData[2], 6, 6));
		if(Util.getData(pData[2],5) == 1){
			air_obj.ACMax(2);
		}else {
			air_obj.ACMax(0);
		}
		if(Util.getData(pData[2],4) == 1){
			air_obj.cycleMode(1);
		}else {
			air_obj.cycleMode(2);
		}
		air_obj.autoMode(Util.getData(pData[2], 3, 3));
		air_obj.dual(Util.getData(pData[2], 2, 2));
		air_obj.rearDisFog(Util.getData(pData[2], 1, 1));
		air_obj.frontDisFog(Util.getData(pData[2], 0, 0));

		air_obj.windMode(dealWindMode(pData[3]));
		air_obj.windLevelMax(8);
		air_obj.windLevel(pData[4]&0xFF);
		if(air_obj.getWind_level() > 0){
			air_obj.airPower(1);
		}else {
			air_obj.airPower(0);
		}
		air_obj.setLeftTemp(dealTemp(pData[5] & 0xff));
		air_obj.setRightTemp(dealTemp(pData[6] & 0xff));
		air_obj.leftChairHeat(Util.getData(pData[8], 0, 3));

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

		if ( CanApp.air_show ) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
	}

	private int tempData = 0;
	private String dealTemp(int data) {
		tempData = data + 1;
		String t_temp = "";
		if(data == 0) {
			t_temp = "LO";
		}else if(data == 15) {
			t_temp = "HI";
		}else if(data < 15 && data > 0) {
			t_temp = (17 + data) + getStr(R.string.Centigrade);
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
			case 0x0C:
			case 0x8A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x04:
			case 0x0b:
			case 0x85:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x06:
			case 0x87:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x07:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x08:
			case 0x12:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				break;
			case 0x09:
				if(BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				}else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				}
				break;
			case 0x0A:
				if(BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				}else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x80:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x81:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x82:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
				break;
			case 0x83:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x84:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
				break;
			case 0x86:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;
			case 0x88:
				mCurrentSWCKeyCode = K_BACKLIGHT;
			case 0x89:
			case 0x8C:
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
						|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x8B:
				mCurrentSWCKeyCode = K_SETUP;
				break;
			case 0x8D:	//车辆设置
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_SETTINGS;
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

		byte[] musicArr1=new byte[20];
		musicArr1[0]=0x70;
		musicArr1[1]=0x15;
		musicArr1[2]=0x12;
		byte[] temArray = null;
		try {
			if (MediaInfo.MediaInfo_mTitle.getBytes("UTF-8").length != 0) {
				temArray = new byte[MediaInfo.MediaInfo_mTitle
						.getBytes("UTF-8").length];
				if (temArray != null) {
					temArray = MediaInfo.MediaInfo_mTitle.getBytes("UTF-8");
				}

			} else {
				temArray = new byte[1];
			}

			for (int i = 0; i < temArray.length; i++) {
				if (i+2<=20){
					musicArr1[i + 2] = temArray[i];
				}
			}
			sendCmdToCan(musicArr1,musicArr1.length);
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}

		byte[] musicArr2=new byte[20];
		musicArr2[0]=0x71;
		musicArr2[1]=0x15;
		musicArr2[2]=0x12;
		byte[] artArray = null;
		try {
			if (MediaInfo.MediaInfo_mArts.getBytes("UTF-8").length != 0) {
				artArray = new byte[MediaInfo.MediaInfo_mArts
						.getBytes("UTF-8").length];
				if (artArray != null) {
					artArray = MediaInfo.MediaInfo_mArts.getBytes("UTF-8");
				}

			} else {
				artArray = new byte[1];
			}

			for (int i = 0; i < artArray.length; i++) {
				if (i+2<=20){
					musicArr2[i + 2] = artArray[i];
				}
			}
			sendCmdToCan(musicArr2,musicArr2.length);
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}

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
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_JAC_A5_360) {
			sendStringCmd("A7021101");
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_JAC_A5) {
			sendStringCmd("A7021100");
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_JAC_X7) {
			sendStringCmd("A7021102");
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
		}else if (imageID == R.drawable.can_air) {
			((CanActivity) canActivity).switchFragment(Fragment_AirSetMondeo.class.getName());
		}
	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		byte[] data = new byte[8];
		data[0] = (byte) 0xC7;
		data[1] = 0x06;
		switch(v.getId()) {
			case R.id.air_set_air_off_on:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = (byte) (1 << 7);
				}
				break;
			case R.id.air_set_back_heat:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = (byte) (1 << 6);
				}
				break;
			case R.id.air_set_auto:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = (byte) (1 << 5);
				}
				break;
			case R.id.air_set_fornt_heat:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = (byte) (1 << 4);
				}
				break;
			case R.id.air_set_cycle_btn:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					if (air_obj.getCycleMode() == 1) {
						data[2] = (byte) (1 << 3);
					} else {
						data[2] = (byte) (1 << 2);
					}
				}
				break;
			case R.id.air_set_ac:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = (byte) (1 << 1);
				}
				break;
			case R.id.air_set_ac_max:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = (byte) 0x01;
				}
				break;
			case R.id.air_set_fan_add:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					if (air_obj.getWind_level() < air_obj.getWindLevMax()) {
						data[3] = (byte) (air_obj.getWind_level() + 1);
					}
				}
				break;
			case R.id.air_set_fan_dec:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					if (air_obj.getWind_level() > 0 ) {
						data[3] = (byte) (air_obj.getWind_level() - 1);
					}
				}
				break;
			case R.id.air_set_wind_mode:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					if(air_obj.getWindMode() == MyContants.WM_PARALLEL){
						data[4] = (byte) 0x02;
					}else if(air_obj.getWindMode() == MyContants.WM_PARALLEL_DOWN){
						data[4] = (byte) 0x03;
					}else if(air_obj.getWindMode() == MyContants.WM_DOWN){
						data[4] = (byte) 0x04;
					}else if(air_obj.getWindMode() == MyContants.WM_UP_DOWN){
						data[4] = (byte) 0x05;
					}else if(air_obj.getWindMode() == MyContants.WM_UP){
						data[4] = (byte) 0x01;
					}
				}
				break;
			case R.id.air_set_left_t_add:
			case R.id.air_set_right_t_add:
				if(event.getAction() == MotionEvent.ACTION_DOWN ){
					if (tempData >= 0x01 && tempData < 0x10 ){
						data[5] = (byte) (tempData + 1);
					}else {
						data[5] = 0x01;
					}
				}
				break;
			case R.id.air_set_left_t_dec:
			case R.id.air_set_right_t_dec:
				if(event.getAction() == MotionEvent.ACTION_DOWN ){
					if (tempData > 0x01 && tempData <= 0x10 ){
						data[5] = (byte) (tempData - 1);
					}else {
						data[5] = 0x10;
					}
				}
				break;
			case R.id.air_set_left_heat:
				if(event.getAction() == MotionEvent.ACTION_DOWN ){
					if(air_obj.getLeftChairHeat() < 3){
						data[6] = (byte)(air_obj.getLeftChairHeat() + 1);
					}else {
						data[6] = (byte)0x01;
					}
				}
				break;
		}
		sendCmdToCan(data, data.length);
		return super.callBackOnTouch(v, event);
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


	@Override
	public void voiceCtrl(int voice_key) {
		super.voiceCtrl(voice_key);
		switch (voice_key){
			case VoiceCtrlContants.AIR_OPEN_ALL_WINDOWS:
				sendStringCmd("C5020101");
				break;
			case VoiceCtrlContants.AIR_CLOSE_ALL_WINDOWS:
				sendStringCmd("C5020100");
				break;
			case VoiceCtrlContants.AIR_OPEN_FRONT_RIGHT_WINDOW:
				sendStringCmd("C5020301");
				break;
			case VoiceCtrlContants.AIR_CLOSE_FRONT_RIGHT_WINDOW:
				sendStringCmd("C5020300");
				break;
			case VoiceCtrlContants.AIR_OPEN_FRONT_LEFT_WINDOW:
				sendStringCmd("C5020201");
				break;
			case VoiceCtrlContants.AIR_CLOSE_FRONT_LEFT_WINDOW:
				sendStringCmd("C5020200");
				break;
			case VoiceCtrlContants.AIR_OPEN_REAR_RIGHT_WINDOW:
				sendStringCmd("C5020501");
				break;
			case VoiceCtrlContants.AIR_CLOSE_REAR_RIGHT_WINDOW:
				sendStringCmd("C5020500");
				break;
			case VoiceCtrlContants.AIR_OPEN_REAR_LEFT_WINDOW:
				sendStringCmd("C5020401");
				break;
			case VoiceCtrlContants.AIR_CLOSE_REAR_LEFT_WINDOW:
				sendStringCmd("C5020400");
				break;
			case VoiceCtrlContants.AIR_OPEN_SKY_WINDOW:
				sendStringCmd("C5020601");
				break;
			case VoiceCtrlContants.AIR_CLOSE_SKY_WINDOW:
				sendStringCmd("C5020600");
				break;
			case VoiceCtrlContants.AIR_OPEN_AIR:
				sendStringCmd("");
				break;
			case VoiceCtrlContants.AIR_CLOSE_AIR:
				sendStringCmd("");
				break;
			case VoiceCtrlContants.AIR_OPEN_AC:
				sendStringCmd("");
				break;
			case VoiceCtrlContants.AIR_CLOSE_AC:
				sendStringCmd("");
				break;
			case VoiceCtrlContants.AIR_FAN_ADD:
				sendStringCmd("");
				break;
			case VoiceCtrlContants.AIR_FAN_DEC:
				sendStringCmd("");
				break;
			case VoiceCtrlContants.AIR_LEFT_TEMP_ADD:
				sendStringCmd("");
				break;
			case VoiceCtrlContants.AIR_LEFT_TEMP_DEC:
				sendStringCmd("");
				break;
			case VoiceCtrlContants.AIR_RIGHT_TEMP_ADD:
				sendStringCmd("");
				break;
			case VoiceCtrlContants.AIR_RIGHT_TEMP_DEC:
				sendStringCmd("");
				break;
			case VoiceCtrlContants.AIR_OPEN_AUTO:
				sendStringCmd("");
				break;
			case VoiceCtrlContants.AIR_CLOSE_AUTO:
				sendStringCmd("");
				break;
			case VoiceCtrlContants.AIR_INNER_CYCLE:
				sendStringCmd("");
				break;
			case VoiceCtrlContants.AIR_OUT_CYCLE:
				sendStringCmd("");
				break;
			case VoiceCtrlContants.AIR_OPEN_FRONT_DEFOGER:
				sendStringCmd("");
				break;
			case VoiceCtrlContants.AIR_CLOSE_FRONT_DEFOGER:
				sendStringCmd("");
				break;
			case VoiceCtrlContants.AIR_OPEN_REAR_DEFOGER:
				sendStringCmd("");
				break;
			case VoiceCtrlContants.AIR_CLOSE_REAR_DEFOGER:
				sendStringCmd("");
				break;
			case VoiceCtrlContants.AIR_OPEN_DUAL:
				sendStringCmd("");
				break;
			case VoiceCtrlContants.AIR_CLOSE_DUAL:
				sendStringCmd("");
				break;
			case VoiceCtrlContants.AIR_PALL_WIND_MODE:
				sendStringCmd("");
				break;
			case VoiceCtrlContants.AIR_PALL_DOWN_WIND_MODE:
				sendStringCmd("");
				break;
			case VoiceCtrlContants.AIR_DOWN_WIND_MODE:
				sendStringCmd("");
				break;
			case VoiceCtrlContants.AIR_UP_DOWN_WIND_MODE:
				sendStringCmd("");
				break;
			case VoiceCtrlContants.AIR_CLOSE_AIR_REAR:
				sendStringCmd("");
				break;
			case VoiceCtrlContants.AIR_OPEN_AIR_REAR:
				sendStringCmd("");
				break;
			case VoiceCtrlContants.AIR_FAN_DEC_REAR:
				sendStringCmd("");
				break;
			case VoiceCtrlContants.AIR_FAN_ADD_REAR:
				sendStringCmd("");
				break;
			case VoiceCtrlContants.AIR_TEMP_DEC_REAR:
				sendStringCmd("");
				break;
			case VoiceCtrlContants.AIR_TEMP_ADD_REAR:
				sendStringCmd("");
				break;

		}
	}
	@Override
	public void NaviInfoChange(Intent intent) {
		//路径剩余距离
		int remainDistance = intent.getIntExtra(GuideInfoExtraKey.ROUTE_REMAIN_DIS, 0);
		//车身方向
		int cardirection = intent.getIntExtra(GuideInfoExtraKey.CAR_DIRECTION, 0);

		//导航信息
		//转向图标编号
		int naviIcon = intent.getIntExtra(GuideInfoExtraKey.ICON, 0);
		byte[] data = new byte[8];
		data[0] = (byte) 0xC9;
		data[1] = 0x06;
		data[2] =0x01;
		data[3] = getDirection(cardirection);
		data[4] = (byte) (remainDistance & 0xff);
		data[5] = (byte) (remainDistance >> 8);
		data[6] = (byte) (remainDistance >> 16);
		data[7] = (byte) getNaviDirection(naviIcon);
		sendCmdToCan(data, data.length);

		//道路信息
		String roadName = intent.getStringExtra(GuideInfoExtraKey.CUR_ROAD_NAME);
		int length_title = 0;
		try {
			if (roadName == null) {
				length_title = 0;
			} else {
				length_title = roadName.getBytes("UTF-8").length;
			}

		} catch (UnsupportedEncodingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		byte[] title_arr = new byte[length_title + 4];
		for (int index = 0; index < title_arr.length; index++) {
			title_arr[index] = (byte) 0x00;
		}

		title_arr[0] = (byte) 0xca;
		title_arr[1] = (byte) (length_title + 3);
		title_arr[2] = (byte) 0x11;
		sendSrcCmdByCharSet(title_arr, roadName, 3, "UTF-8");
		title_arr = null;
	}


	private byte getDirection(int direction) {
		byte result = 0x00;
		//根据正北顺时针角度划分方位
		if ((direction >= 0 && direction < 30) || direction >= 300) {
			result = 0x01;//北
		} else if (direction >= 30 && direction < 60) {
			result = 0x02;//东北
		} else if (direction >= 60 && direction < 120) {
			result = 0x03;//东
		} else if (direction >= 120 && direction < 150) {
			result = 0x04;// 东南
		} else if (direction >= 150 && direction < 210) {
			result = 0x05;// 南
		} else if (direction >= 210 && direction < 240) {
			result = 0x06;// 西南
		} else if (direction >= 240 && direction < 300) {
			result = 0x07;// 西
		} else if (direction >= 300 && direction < 330) {
			result = 0x08;// 西北
		}
		return result;
	}

	private int getNaviDirection(int direction) {
		int ndirection = 0;
		if (direction == 1) {
			ndirection = 0;
		} else if (direction == 9) {//直行图标
			ndirection = 1;
		} else if (direction == 2) {//左转图标
			ndirection = 2;
		} else if (direction == 3) {//右转图标
			ndirection = 3;
		} else if (direction == 4) {//左前方图标
			ndirection = 4;
		} else if (direction == 5) {//右前方图标
			ndirection = 5;
		} else if (direction == 8) {//左转掉头图标？？
			ndirection = 6;
		} else if (direction == 19) {//右转掉头图标
			ndirection = 7;
		} else if (direction == 6) {//左后方图标
			ndirection = 8;
		} else if (direction == 7) {//右后方图标
			ndirection = 9;
		}
		return ndirection;
	}

}
