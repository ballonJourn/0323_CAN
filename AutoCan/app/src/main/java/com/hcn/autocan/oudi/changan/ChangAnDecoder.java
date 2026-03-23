/**
 * 
 */
package com.hcn.autocan.oudi.changan;

import java.io.UnsupportedEncodingException;
import java.text.DecimalFormat;
import java.util.ArrayList;

import com.hcn.common.*;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnTouch;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.IMenuItem;
import com.hcn.autocan.hiworld.gm.setting.ISettingItem;
import com.hcn.autocan.hiworld.gm.setting.MenuItem;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.gm.setting.SettingItem;
import com.hcn.autocan.hiworld.gm.tpms.ITpms;
import com.hcn.autocan.hiworld.gm.tpms.TPMS;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.Util;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.DialogInterface.OnClickListener;
import android.os.Handler;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;

/**
 * @author lhr 2018-08-24
 */
public class ChangAnDecoder extends CanDataBaseDecorder {

	String TAG = MyContants.TAG + "ChangAnDecoder->";
	int[][] Menu = { { R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_air, R.string.main_carAir },
	// { R.drawable.can_power_n, R.string. main_power },
	};
	int[][] Menu_cs75 = { { R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_air, R.string.main_carAir },
			{ R.drawable.can_panorama, R.string.raz_chAn_cam },
	// { R.drawable.can_power_n, R.string. main_power },
	};
	int[][] Menu_CX70 = { { R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_air, R.string.main_carAir }, };
	int[] AIR_INVISIBLE_ID = { R.id.air_set_right_heat, R.id.air_set_left_heat,
			// R.id.air_set_air_off_on,
			R.id.air_set_dual,
	// R.id.air_set_right_heat
	};
	private ITpms front_left_tpms;
	private ITpms front_right_tpms;
	private ITpms rear_left_tpms;
	private ITpms rear_right_tpms;
	private ITpms bk_tpms;
	private ArrayList<ITpms> tpmsList = new ArrayList<ITpms>();
	private FrontRadarWindow mFrontRadarView = null;
	protected CanAirWindowDisp mAirView = null;
	private ChangAnData mCanbusData;
	private IAir air_obj;
	private RadarOnClick mRadarOnClick = null;
	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();

	/**
	 * @param mContext
	 */
	public ChangAnDecoder(Context mContext) {
		super(mContext);
		// TODO Auto-generated constructor stub
		mCanbusData = (ChangAnData) getCanbusData();

		air_obj = new AIR();
		air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		mDoorView = new CanDoorWindow(R.layout.door_layout);
		front_left_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
		front_right_tpms = new TPMS(CanApp.GetInstance()
				.getApplicationContext());
		rear_left_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
		rear_right_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
		bk_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());

		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,
				this);

		// 带全景车型 不显示雷达。
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_CS75) {
			mRadarVedioView.SetRadarDisplay(2, true);
			mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
			mRadarOnClick = new ChangAnRadarOnClick();
			mRadarVedioView.setRadarOnClick(mRadarOnClick);

			mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {

				@Override
				public void OnTouch(View v, MotionEvent event) {
					Log.i(TAG, "touch");
					switch (event.getAction()) {
					case MotionEvent.ACTION_DOWN:
						layout_360_ctrl = (LinearLayout) mRadarVedioView
								.getLayout().findViewById(R.id.layout_360_ctrl);
						layout_360_ctrl.setVisibility(View.VISIBLE);
						layout_360_ctrl = null;
						imgv = (ImageButton) mRadarVedioView.getLayout()
								.findViewById(R.id.camera_change);
						imgv.setVisibility(View.VISIBLE);
						ImageButton camera_close = (ImageButton) mRadarVedioView
								.getLayout().findViewById(R.id.camera_close);
						camera_close.setVisibility(View.VISIBLE);
						camera_close = null;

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

		} else {
			mRadarVedioView.SetRadarDisplay(0, true);
			mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
		}
		initSetting();
		initLight();
	}

	@Override
	public void RequestData() {
		// TODO Auto-generated method stub
		//2020 欧尚EV 只请求版本号
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_OD_CHANGAN_OSEV_low){
			sendStringCmd("9002FF00");
			return;
		}
		byte cmdByte[] = new byte[4];
		cmdByte[0] = (byte) 0x90;
		cmdByte[1] = 0x02;
		cmdByte[2] = 0x21;
		cmdByte[3] = 0x00;
		sendCmdToCan(cmdByte, cmdByte.length);

		cmdByte[2] = 0x38;
		sendCmdToCan(cmdByte, cmdByte.length);

		cmdByte[2] = 0x3A;
		sendCmdToCan(cmdByte, cmdByte.length);

		cmdByte[2] = 0x3C;
		sendCmdToCan(cmdByte, cmdByte.length);

		cmdByte[2] = 0x52;
		sendCmdToCan(cmdByte, cmdByte.length);

		cmdByte[2] = (byte) 0xff;
		sendCmdToCan(cmdByte, cmdByte.length);
	}

	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if (mCanbusData == null) {
			mCanbusData = new ChangAnData();
			return mCanbusData;
		}
		return mCanbusData;
	}

	private byte[] airArr = null;

	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub
		switch (pData[0]) {
		case 0x20:
			if (pData[2] == 0x21 || pData[2] == 0x22) {
				if (pData[2] == 0x21) {
					goToOffset(pData[3] & 0xff, OpandoraKeyIndex.KEY_VOL_ADD);
				}

				if (pData[2] == 0x22) {
					goToOffset(pData[3] & 0xff, OpandoraKeyIndex.KEY_VOL_DEC);
				}

				return false;
			}
			ReadKeyInfo(pData, size);
			break;
		case 0x21:
			if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
				return false;
			}
			ReadAirInfo(pData, size);
			airArr = pData;
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, pData[1]);
			break;
		case 0x22:
			ReadRearRadar(pData, size);
			break;
		case 0x23:
			ReadFrontRadar(pData, size);
			break;
		case 0x29:
			// 如果是右视。则不显示 轨迹。

			if (mCanbusData.getRightVideo() == 1) {
				CanRadarVedioWindow.getInst().UpdateBackCarView(1, (char) 0);
				return false;
			}
			readAngleInfo(pData);
			break;
		case 0x30:
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_CS75) {
				return false;
			}
			ReadRightVideo(pData, size);
			break;
		case 0x31:
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_CS75) {
				Read360Info(pData, size);
			}

			break;
		case 0x38:
			ReadTpmsInfo(pData, size);
			break;
		case 0x39:
			ReadTpmsWarnInfo(pData, size);
			break;
		case 0x3A:
			ReadDoorInfo(pData, size);
			break;
		case 0x3B:
			ReadBackLight(pData, size);
			break;
		case 0x3C:
			ReadLightInfo(pData, size);
			break;
		case 0x52:
			ReadSettingInfo(pData, size);
			break;
		case (byte) 0xFF:
			updateVersionInfo(mCanbusData,pData, size);
			break;
		}
		return false;
	}

	/**
	 * 倒车时 不处理。非倒车时 主动进入倒车。
	 * 
	 * @param pData
	 * @param size
	 */
	private void Read360Info(byte[] pData, int size) {
		// TODO Auto-generated method stub
		mCanbusData.setCam_360(Util.getData(pData[2], 7, 7));
		Log.i(TAG, "cam 360 " + mCanbusData.getCam_360());
		if (mbackCarStatus == START) {
			return;
		}

		if (mCanbusData.getCam_360() == 1) {
			handle360Video(true);
		} else {
			handle360Video(false);
		}
	}

	/**
	 * 打开右视：不显示雷达，不显示轨迹。 倒车状态下 则把信号切到AUX。 非倒车状态下，先打开倒车APP，然后切AUX。
	 * 
	 * 退出右视：有雷达的则显示雷达，有轨迹的则显示轨迹。 倒车状态下，将信号切到 倒车信号。
	 * 非倒车情况下。如果进入过右视，则退出倒车APP。如果没进入过，则不操作。
	 * 
	 * @param pData
	 * @param size
	 */

	private void ReadRightVideo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		mCanbusData.setRightVideo(Util.getData(pData[2], 7, 7));
		Log.i(TAG, "right video " + mCanbusData.getRightVideo());

		if (mCanbusData.getRightVideo() == 1) // 打开右视
		{
			handleRightVideo(true);
		}

		if (mCanbusData.getRightVideo() == 0) {
			handleRightVideo(false);
		}

	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadSettingInfo(byte[] pData, int size) {

		if (pData[2] == 0x01) {
			if (pData[3] == 1) {
				hw_rear_mirror.setItemIndex(1);
			} else if (pData[3] == 2) {
				hw_rear_mirror.setItemIndex(0);
			}
		}
		if (pData[2] == 0x02) {
			if (pData[3] == 1) {
				hw_wiper_help.setItemIndex(1);
			} else if (pData[3] == 2) {
				hw_wiper_help.setItemIndex(0);
			}
		}

		if (pData[2] == 0x03) {
			if (pData[3] == 1) {
				hw_elec_unlock.setItemIndex(1);
			} else if (pData[3] == 2) {
				hw_elec_unlock.setItemIndex(0);
			}
		}

		if (pData[2] == 0x04) {
			if (pData[3] == 1) {
				hw_run_auto_lock.setItemIndex(1);
			} else if (pData[3] == 2) {
				hw_run_auto_lock.setItemIndex(0);
			}
		}

		if (pData[2] == 0x05) {
			if (pData[3] == 1) {
				hw_off_auto_lock.setItemIndex(1);
			} else if (pData[3] == 2) {
				hw_off_auto_lock.setItemIndex(0);
			}
		}

		if (pData[2] == 0x06) {
			if (pData[3] == 1) {
				hw_rain_win_set.setItemIndex(1);
			} else if (pData[3] == 2) {
				hw_rain_win_set.setItemIndex(0);
			}
		}
		if (pData[2] == 0x07) {
			if (pData[3] == 1) {
				hw_unlock_auto_gas.setItemIndex(1);
			} else if (pData[3] == 2) {
				hw_unlock_auto_gas.setItemIndex(0);
			}
		}

		if (pData[2] == 0x08) {
			if (pData[3] == 1) {
				hw_unlock_fall_win.setItemIndex(1);
			} else if (pData[3] == 2) {
				hw_unlock_fall_win.setItemIndex(0);
			}
		}
		if (pData[2] == 0x09) {
			if (pData[3] == 1) {
				hw_air_auto_dry.setItemIndex(1);
			} else if (pData[3] == 2) {
				hw_air_auto_dry.setItemIndex(0);
			}
		}
		if (pData[2] == 0x0a) {
			if (pData[3] >= 0 & pData[3] < 5)
				hw_front_light_delay.setItemIndex(pData[3]);
		}
		if (pData[2] == 0x0B) {
			hw_light_turn.setItemIndex(pData[3]);
		}

		if (pData[2] == 0x0D) {
			if (pData[3] == 1) {
				hw_voice_welcome.setItemIndex(0);
			} else if (pData[3] == 2) {
				hw_voice_welcome.setItemIndex(1);
			} else if (pData[3] == 3) {
				hw_voice_welcome.setItemIndex(2);
			}
		}

		if (pData[2] == 0x0E) {
			if (pData[3] == 1) {
				hw_voice_tips.setItemIndex(0);
			} else if (pData[3] == 2) {
				hw_voice_tips.setItemIndex(1);
			} else if (pData[3] == 3) {
				hw_voice_tips.setItemIndex(2);
			}
		}
		if (pData[2] == 0x0F) {
			if (pData[3] == 1) {
				hw_voice_warn.setItemIndex(0);
			} else if (pData[3] == 2) {
				hw_voice_warn.setItemIndex(1);
			} else if (pData[3] == 3) {
				hw_voice_warn.setItemIndex(2);
			}
		}
		if (pData[2] == 0x010) {
			if (pData[3] == 1) {
				hw_stop_auto_unlock.setItemIndex(1);
			} else if (pData[3] == 2) {
				hw_stop_auto_unlock.setItemIndex(0);
			}
		}
		if (pData[2] == 0x011) {
			if (pData[3] == 1) {
				hw_air_auto_clean.setItemIndex(1);
			} else if (pData[3] == 2) {
				hw_air_auto_clean.setItemIndex(0);
			}
		}
		if (pData[2] == 0x012) {
			if (pData[3] >= 0 && pData[3] < 5) {
				hw_win_delay.setItemIndex(pData[3]);
			}
		}
		if (pData[2] == 0x013) {
			if (pData[3] == 1) {
				hw_side_win_light.setItemIndex(1);
			} else if (pData[3] == 2) {
				hw_side_win_light.setItemIndex(0);
			}
		}
		if (pData[2] == 0x014) {
			if (pData[3] == 1) {
				hw_win_elec.setItemIndex(1);
			} else if (pData[3] == 2) {
				hw_win_elec.setItemIndex(0);
			}
		}
		if (pData[2] == 0x015) {
			if (pData[3] == 1) {
				hw_speaker_voice.setItemIndex(0);
			} else if (pData[3] == 2) {
				hw_speaker_voice.setItemIndex(1);
			} else if (pData[3] == 3) {
				hw_speaker_voice.setItemIndex(2);
			}
		}
		if (pData[2] == 0x016) {
			if (pData[3] == 1) {
				hw_lock_unlock_mode.setItemIndex(0);
			} else if (pData[3] == 2) {
				hw_lock_unlock_mode.setItemIndex(1);
			} else if (pData[3] == 3) {
				hw_lock_unlock_mode.setItemIndex(2);
			}
		}

		if (pData[2] == 0x017) {
			if (pData[3] == 1) {
				hw_bt_low_wind.setItemIndex(1);
			} else if (pData[3] == 2) {
				hw_bt_low_wind.setItemIndex(0);
			}
		}

		if (pData[2] == 0x018) {
			if (pData[3] == 1) {
				hw_day_drive_light.setItemIndex(1);
			} else if (pData[3] == 2) {
				hw_day_drive_light.setItemIndex(0);
			}
		}
		if (pData[2] == 0x019) {
			if (pData[3] == 1) {
				hw_atmos_light.setItemIndex(1);
			} else if (pData[3] == 2) {
				hw_atmos_light.setItemIndex(0);
			}
		}

		if (pData[2] == 0x0c) {
			// dialog
			Log.i(TAG, "lhr tire " + pData[3]);
			if (pData[3] == 1) {
				Message msg = new Message();
				msg.what = DIALOG_SHOW;
				msg.arg1 = R.string.hw_chAn_tire_run_reset;
				mHandler.sendMessage(msg);
			} else if (pData[3] == 2) {
				Message msg = new Message();
				msg.what = DIALOG_SHOW;
				msg.arg1 = R.string.hw_chAn_tire_reset_fail;
				mHandler.sendMessage(msg);
			} else if (pData[3] == 3) {
				Message msg = new Message();
				msg.what = DIALOG_SHOW;
				msg.arg1 = R.string.hw_chAn_tire_reset_success;
				mHandler.sendMessage(msg);
			}
		}
		// ISettingItem hw_tire_reset=new SettingItem();

		initSetting();
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	ISettingItem hw_reset = new SettingItem();
	ISettingItem hw_rear_mirror = new SettingItem();
	ISettingItem hw_wiper_help = new SettingItem();
	ISettingItem hw_elec_unlock = new SettingItem();
	ISettingItem hw_run_auto_lock = new SettingItem();
	ISettingItem hw_off_auto_lock = new SettingItem();
	ISettingItem hw_rain_win_set = new SettingItem();
	ISettingItem hw_unlock_auto_gas = new SettingItem();
	ISettingItem hw_unlock_fall_win = new SettingItem();
	ISettingItem hw_air_auto_dry = new SettingItem();
	ISettingItem hw_front_light_delay = new SettingItem();
	ISettingItem hw_light_turn = new SettingItem();
	ISettingItem hw_tire_reset = new SettingItem();
	ISettingItem hw_voice_welcome = new SettingItem();
	ISettingItem hw_voice_tips = new SettingItem();
	ISettingItem hw_voice_warn = new SettingItem();
	ISettingItem hw_stop_auto_unlock = new SettingItem();
	ISettingItem hw_side_win_light = new SettingItem();
	ISettingItem hw_win_elec = new SettingItem();
	ISettingItem hw_air_auto_clean = new SettingItem();
	ISettingItem hw_win_delay = new SettingItem();
	ISettingItem hw_speaker_voice = new SettingItem();
	ISettingItem hw_lock_unlock_mode = new SettingItem();
	ISettingItem hw_bt_low_wind = new SettingItem();
	ISettingItem hw_day_drive_light = new SettingItem();
	ISettingItem hw_atmos_light = new SettingItem();

	ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
	IMenuItem menuSetting = new MenuItem();

	String private_reset[][] = { { "" }, { "83020001" } };
	String rear_miroor[][] = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83020102", "83020101" } };

	String wiper_help[][] = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83020202", "83020201" } };

	String lec_unlock[][] = {
			{ getStr(R.string.hw_gm_all_door),
					getStr(R.string.hw_gm_driver_door) },
			{ "83020302", "83020301" } };

	String un_auto_lock[][] = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83020402", "83020401" } };
	String off_auto_lock[][] = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83020502", "83020501" } };

	String rain_win_set[][] = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83020602", "83020601" } };
	String unlock_auto_gas[][] = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83020702", "83020701" } };

	String unlock_fall_win[][] = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83020802", "83020801" } };

	String air_auto_dry[][] = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83020902", "83020901" } };

	String front_light_delay[][] = {
			{ getStr(R.string.hw_gm_close),
					"10" + getStr(R.string.hw_time_unit_sec),
					"30" + getStr(R.string.hw_time_unit_sec),
					"60" + getStr(R.string.hw_time_unit_sec),
					"120" + getStr(R.string.hw_time_unit_sec) },
			{ "83020A00", "83020A01", "83020A02", "83020A03", "83020A04" } };

	String light_turn[][] = {
			{ getStr(R.string.hw_gm_close),
					"3" + getStr(R.string.hw_unit_times),
					"5" + getStr(R.string.hw_unit_times),
					"7" + getStr(R.string.hw_unit_times) },
			{ "83020B00", "83020B01", "83020B02", "83020B03" } };

	String tire_reset[][] = { { "" }, { "83020C01" } };

	String voice_welcome[][] = {
			{ getStr(R.string.hw_chAn_voice_one),
					getStr(R.string.hw_chAn_voice_two),
					getStr(R.string.hw_chAn_voice_three) },
			{ "83020D01", "83020D02", "83020D03" } };
	String voice_tips[][] = {
			{ getStr(R.string.hw_chAn_voice_one),
					getStr(R.string.hw_chAn_voice_two),
					getStr(R.string.hw_chAn_voice_three) },
			{ "83020E01", "83020E02", "83020E03" } };

	String voice_warn[][] = {
			{ getStr(R.string.hw_chAn_voice_one),
					getStr(R.string.hw_chAn_voice_two),
					getStr(R.string.hw_chAn_voice_three) },
			{ "83020F01", "83020F02", "83020F03" } };

	String stop_auto_unlock[][] = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83021002", "83021001" } };

	String air_auto_clean[][] = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83021102", "83021101" } };

	String win_delay[][] = {
			{ getStr(R.string.hw_gm_close),
					"30" + getStr(R.string.hw_time_unit_sec),
					"60" + getStr(R.string.hw_time_unit_sec),
					"90" + getStr(R.string.hw_time_unit_sec),
					"120" + getStr(R.string.hw_time_unit_sec) },
			{ "83021200", "83021201", "83021202", "83021203", "83021204" } };

	String side_win_light[][] = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83021302", "83021301" } };

	String win_elec[][] = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83021402", "83021401" } };

	String speaker_voice[][] = {
			{ getStr(R.string.hw_chAn_find_unlock),
					getStr(R.string.hw_chAn_find_car),
					getStr(R.string.hw_chAn_unlock_door) },
			{ "83021501", "83021502", "83021503" } };

	String lock_unlock_mode[][] = {
			{ getStr(R.string.hw_chAn_light_voice),
					getStr(R.string.hw_chAn_only_light),
					getStr(R.string.hw_chAn_only_voice) },
			{ "83021601", "83021602", "83021603" } };

	String bt_low_wind[][] = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83021702", "83021701" } };

	String day_drive_light[][] = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83021802", "83021801" } };

	String atmos_light[][] = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83021902", "83021901" } };

	private void initSetting() {

		hw_reset.setItemTitle(getStr(R.string.hw_chAn_reset));
		hw_reset.setItemDialogStr(private_reset);
		hw_reset.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);

		hw_rear_mirror.setItemTitle(getStr(R.string.hw_chAn_rear_mirror));
		hw_rear_mirror.setItemDialogStr(rear_miroor);

		hw_wiper_help.setItemTitle(getStr(R.string.hw_chAn_bkc_wriper_help));
		hw_wiper_help.setItemDialogStr(wiper_help);

		hw_elec_unlock.setItemTitle(getStr(R.string.hw_chAn_elec_unlock));
		hw_elec_unlock.setItemDialogStr(lec_unlock);

		hw_run_auto_lock.setItemTitle(getStr(R.string.hw_chAn_run_auto_lock));
		hw_run_auto_lock.setItemDialogStr(un_auto_lock);

		hw_off_auto_lock.setItemTitle(getStr(R.string.hw_chAn_off_auto_lock));
		hw_off_auto_lock.setItemDialogStr(off_auto_lock);

		hw_rain_win_set.setItemTitle(getStr(R.string.hw_chAn_rain_close_win));
		hw_rain_win_set.setItemDialogStr(rain_win_set);

		hw_unlock_auto_gas
				.setItemTitle(getStr(R.string.hw_chAn_unlock_auto_gas));
		hw_unlock_auto_gas.setItemDialogStr(unlock_auto_gas);

		hw_unlock_fall_win
				.setItemTitle(getStr(R.string.hw_chAn_unlock_fall_win));
		hw_unlock_fall_win.setItemDialogStr(unlock_fall_win);

		hw_air_auto_dry.setItemTitle(getStr(R.string.hw_chAn_auto_dry));
		hw_air_auto_dry.setItemDialogStr(air_auto_dry);

		hw_front_light_delay
				.setItemTitle(getStr(R.string.hw_chAn_front_light_delay));
		hw_front_light_delay.setItemDialogStr(front_light_delay);

		hw_light_turn.setItemTitle(getStr(R.string.hw_chAn_turn));
		hw_light_turn.setItemDialogStr(light_turn);

		hw_tire_reset.setItemTitle(getStr(R.string.hw_chAn_tire_reset));
		hw_tire_reset.setItemDialogStr(tire_reset);
		hw_tire_reset.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);

		hw_voice_welcome.setItemTitle(getStr(R.string.hw_chAn_voice_welcome));
		hw_voice_welcome.setItemDialogStr(voice_welcome);

		hw_voice_warn.setItemTitle(getStr(R.string.hw_chAn_voice_warn));
		hw_voice_warn.setItemDialogStr(voice_warn);

		hw_voice_tips.setItemTitle(getStr(R.string.hw_chAn_voice_tips));
		hw_voice_tips.setItemDialogStr(voice_tips);

		hw_stop_auto_unlock
				.setItemTitle(getStr(R.string.hw_chAn_stop_auto_unlock));
		hw_stop_auto_unlock.setItemDialogStr(stop_auto_unlock);

		hw_air_auto_clean.setItemTitle(getStr(R.string.hw_chAn_air_clean_sys));
		hw_air_auto_clean.setItemDialogStr(air_auto_clean);

		hw_win_delay.setItemTitle(getStr(R.string.hw_chAn_win_delay));
		hw_win_delay.setItemDialogStr(win_delay);

		hw_side_win_light.setItemTitle(getStr(R.string.hw_chAn_side_win_light));
		hw_side_win_light.setItemDialogStr(side_win_light);

		hw_win_elec.setItemTitle(getStr(R.string.hw_chAn_win_elec));
		hw_win_elec.setItemDialogStr(win_elec);

		hw_speaker_voice.setItemTitle(getStr(R.string.hw_chAn_speaker_tips));
		hw_speaker_voice.setItemDialogStr(speaker_voice);

		hw_lock_unlock_mode
				.setItemTitle(getStr(R.string.hw_chAn_lock_unlock_mode));
		hw_lock_unlock_mode.setItemDialogStr(lock_unlock_mode);

		hw_bt_low_wind.setItemTitle(getStr(R.string.hw_chAn_bt_slow_winspeed));
		hw_bt_low_wind.setItemDialogStr(bt_low_wind);

		hw_day_drive_light.setItemTitle(getStr(R.string.hw_chAn_day_light));
		hw_day_drive_light.setItemDialogStr(day_drive_light);

		hw_atmos_light.setItemTitle(getStr(R.string.hw_chAn_atmos_light));
		hw_atmos_light.setItemDialogStr(atmos_light);

		settingList.clear();
		settingList = addToSettingItem(settingList, hw_reset);
		settingList = addToSettingItem(settingList, hw_rear_mirror);
		settingList = addToSettingItem(settingList, hw_wiper_help);
		settingList = addToSettingItem(settingList, hw_elec_unlock);
		settingList = addToSettingItem(settingList, hw_run_auto_lock);
		settingList = addToSettingItem(settingList, hw_off_auto_lock);
		settingList = addToSettingItem(settingList, hw_rain_win_set);
		settingList = addToSettingItem(settingList, hw_unlock_auto_gas);
		settingList = addToSettingItem(settingList, hw_unlock_fall_win);
		settingList = addToSettingItem(settingList, hw_air_auto_dry);
		settingList = addToSettingItem(settingList, hw_front_light_delay);
		settingList = addToSettingItem(settingList, hw_light_turn);
		settingList = addToSettingItem(settingList, hw_tire_reset);
		settingList = addToSettingItem(settingList, hw_voice_welcome);
		settingList = addToSettingItem(settingList, hw_voice_tips);
		settingList = addToSettingItem(settingList, hw_voice_warn);
		settingList = addToSettingItem(settingList, hw_stop_auto_unlock);
		settingList = addToSettingItem(settingList, hw_side_win_light);
		settingList = addToSettingItem(settingList, hw_win_elec);
		settingList = addToSettingItem(settingList, hw_air_auto_clean);
		settingList = addToSettingItem(settingList, hw_win_delay);
		settingList = addToSettingItem(settingList, hw_speaker_voice);
		settingList = addToSettingItem(settingList, hw_lock_unlock_mode);
		settingList = addToSettingItem(settingList, hw_bt_low_wind);
		settingList = addToSettingItem(settingList, hw_day_drive_light);
		settingList = addToSettingItem(settingList, hw_atmos_light);

		menuSetting.setMenuTitle(getStr(R.string.hw_chAn_menu_setting));
		menuSetting.setSettingItem(settingList);

		allMenu = addToMenu(allMenu, menuSetting);
	}

	ISettingItem right_light = new SettingItem();
	ISettingItem left_light = new SettingItem();
	ISettingItem rear_fog_light = new SettingItem();
	ISettingItem front_fog_light = new SettingItem();
	ISettingItem far_light = new SettingItem();
	ISettingItem near_light = new SettingItem();
	ISettingItem show_light = new SettingItem();

	ArrayList<ISettingItem> lightList = new ArrayList<ISettingItem>();
	IMenuItem menu_light_info = new MenuItem();
	String str_open_close[][] = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "", "" } };

	private void initLight() {
		right_light.setItemTitle(getStr(R.string.hw_chAn_right_light));
		right_light.setItemDialogStr(str_open_close);
		right_light.setItemType(MyContants.SETTING_NO_DIALOG);

		left_light.setItemTitle(getStr(R.string.hw_chAn_left_light));
		left_light.setItemDialogStr(str_open_close);
		left_light.setItemType(MyContants.SETTING_NO_DIALOG);

		rear_fog_light.setItemTitle(getStr(R.string.hw_chAn_rear_fog_light));
		rear_fog_light.setItemDialogStr(str_open_close);
		rear_fog_light.setItemType(MyContants.SETTING_NO_DIALOG);

		front_fog_light.setItemTitle(getStr(R.string.hw_chAn_front_fog_light));
		front_fog_light.setItemDialogStr(str_open_close);
		front_fog_light.setItemType(MyContants.SETTING_NO_DIALOG);

		far_light.setItemTitle(getStr(R.string.hw_chAn_far_light));
		far_light.setItemDialogStr(str_open_close);
		far_light.setItemType(MyContants.SETTING_NO_DIALOG);

		near_light.setItemTitle(getStr(R.string.hw_chAn_near_light));
		near_light.setItemDialogStr(str_open_close);
		near_light.setItemType(MyContants.SETTING_NO_DIALOG);

		show_light.setItemTitle(getStr(R.string.hw_chAn_show_light));
		show_light.setItemDialogStr(str_open_close);
		show_light.setItemType(MyContants.SETTING_NO_DIALOG);

		lightList.clear();
		lightList = addToSettingItem(lightList, right_light);
		lightList = addToSettingItem(lightList, left_light);
		lightList = addToSettingItem(lightList, rear_fog_light);
		lightList = addToSettingItem(lightList, front_fog_light);
		lightList = addToSettingItem(lightList, far_light);
		lightList = addToSettingItem(lightList, near_light);
		lightList = addToSettingItem(lightList, show_light);

		menu_light_info.setMenuTitle(getStr(R.string.hw_chAn_menu_light));
		menu_light_info.setSettingItem(lightList);

		allMenu = addToMenu(allMenu, menu_light_info);
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadLightInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		right_light.setItemIndex(Util.getData(pData[2], 6, 6));
		left_light.setItemIndex(Util.getData(pData[2], 5, 5));
		rear_fog_light.setItemIndex(Util.getData(pData[2], 4, 4));
		front_fog_light.setItemIndex(Util.getData(pData[2], 3, 3));
		far_light.setItemIndex(Util.getData(pData[2], 2, 2));
		near_light.setItemIndex(Util.getData(pData[2], 1, 1));
		show_light.setItemIndex(Util.getData(pData[2], 0, 0));

		initLight();
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadBackLight(byte[] pData, int size) {
		// TODO Auto-generated method stub
		float light = ((float) 100 / (float) 21)
				* Util.get1byteToShort(pData[2]);

		if (light >= 0 && light <= 100) {
			Log.i(TAG, "light " + light);
			handleCanIlluminPWM((int) light);
		}
		// 方向盘转角
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadTpmsWarnInfo(byte[] pData, int size) {
		mCanbusData.flTempAbnomal = Util.getData(pData[2], 3);
		mCanbusData.flPressAbnomal = Util.getData(pData[2], 2);
		mCanbusData.flLowPressAlarm = Util.getData(pData[2], 1);
		mCanbusData.flHighPressAlarm = Util.getData(pData[2], 0);
		
		mCanbusData.frTempAbnomal = Util.getData(pData[3], 3);
		mCanbusData.frPressAbnomal = Util.getData(pData[3], 2);
		mCanbusData.frLowPressAlarm = Util.getData(pData[3], 1);
		mCanbusData.frHighPressAlarm = Util.getData(pData[3], 0);
		
		mCanbusData.rlTempAbnomal = Util.getData(pData[4], 3);
		mCanbusData.rlPressAbnomal = Util.getData(pData[4], 2);
		mCanbusData.rlLowPressAlarm = Util.getData(pData[4], 1);
		mCanbusData.rlHighPressAlarm = Util.getData(pData[4], 0);
		
		mCanbusData.rrTempAbnomal = Util.getData(pData[5], 3);
		mCanbusData.rrPressAbnomal = Util.getData(pData[5], 2);
		mCanbusData.rrLowPressAlarm = Util.getData(pData[5], 1);
		mCanbusData.rrHighPressAlarm = Util.getData(pData[5], 0);
		
		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		NotifyUI(mCanbusData, MyContants.TYRE_BK);

	}

	/**
	 * @param pData
	 * @param size
	 */
	float barTemp;
	int tempTemp;

	private void ReadTpmsInfo(byte[] pData, int size) {
		mCanbusData.m_bFLtemp = (pData[2] & 0xff) - 40;
		mCanbusData.m_bFRtemp = (pData[3] & 0xff) - 40;
		mCanbusData.m_bRLtemp = (pData[4] & 0xff) - 40;
		mCanbusData.m_bRRtemp = (pData[5] & 0xff) - 40;
		
		DecimalFormat df = new DecimalFormat("#0.0");
		if((pData[6] & 0xFF) == 0){
			mCanbusData.m_bFLpres = 0.0f;
		}else{
		    mCanbusData.m_bFLpres = Float.parseFloat(df.format(Util.byteToInt(pData[6])/70f - 0.1f));
		}
		if((pData[7] & 0xFF) == 0){
			mCanbusData.m_bFRpres = 0.0f;
		}else{
		    mCanbusData.m_bFRpres = Float.parseFloat(df.format(Util.byteToInt(pData[7])/70f - 0.1f));
		}
		if((pData[8] & 0xFF) == 0){
			mCanbusData.m_bRLpres = 0.0f;
		}else{
		    mCanbusData.m_bRLpres = Float.parseFloat(df.format(Util.byteToInt(pData[8])/70f - 0.1f));
	    }
		
		if((pData[9] & 0xFF) == 0){
			mCanbusData.m_bRRpres = 0.0f;
		}else{
		    mCanbusData.m_bRRpres = Float.parseFloat(df.format(Util.byteToInt(pData[9])/70f - 0.1f));
		}
		
		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		NotifyUI(mCanbusData, MyContants.TYRE_BK);

	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadFrontRadar(byte[] pData, int size) {

		mRadarVedioView.mFrontLeft = getRadarLevel(pData[2]);
		mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3]);
		mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4]);
		mRadarVedioView.mFrontRight = getRadarLevel(pData[5]);
		mFrontRadarView.mFrontLeft = getRadarLevel(pData[2]);
		mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[3]);
		mFrontRadarView.mFrontMidRight = getRadarLevel(pData[4]);
		mFrontRadarView.mFrontRight = getRadarLevel(pData[5]);

		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshUpdata();
		} else {
			if (mFrontRadarView.getShow()) {
				mFrontRadarView.RefreshUpdata();
			}
		}

	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadRearRadar(byte[] pData, int size) {

		mRadarVedioView.mRearLeft = getRadarLevel(pData[2]);
		mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3]);
		mRadarVedioView.mRearMidRight = getRadarLevel(pData[4]);
		mRadarVedioView.mRearRight = getRadarLevel(pData[5]);
		mFrontRadarView.mRearLeft = getRadarLevel(pData[2]);
		mFrontRadarView.mRearMidLeft = getRadarLevel(pData[3]);
		mFrontRadarView.mRearMidRight = getRadarLevel(pData[4]);
		mFrontRadarView.mRearRight = getRadarLevel(pData[5]);

		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshUpdata();
		} else {
			if (mFrontRadarView.getShow()) {
				mFrontRadarView.RefreshUpdata();
			}
		}

	}

	int old_outdoor_data = 0;

	private void ReadAirInfo(byte[] pData, int size) {
		air_obj.ACMax(Util.getData(pData[2], 5, 5));
		air_obj.autoMode(Util.getData(pData[2], 4, 4));
		air_obj.AC(Util.getData(pData[2], 3, 3));
		if (Util.getData(pData[2], 2, 2) == 1) {
			air_obj.cycleMode(1);
		} else {
			air_obj.cycleMode(2);
		}

		air_obj.frontDisFog(Util.getData(pData[2], 1, 1));
		air_obj.rearDisFog(Util.getData(pData[2], 0, 0));

		air_obj.windLevelMax(8);
		air_obj.windLevel(pData[3]);
		air_obj.windMode(dealWindMode(pData[4]));
		if (air_obj.getWind_level() > 0) {
			air_obj.airPower(1);
		} else {
			air_obj.airPower(0);
		}
		if ((pData[5] & 0xFF) == 0x00) {
			air_obj.setLeftTemp("LOW");
		} else if ((pData[5] & 0xFF) == 0x1E) {
			air_obj.setLeftTemp("HI");
		} else {
			float temp = (float) (18 + (pData[5] - 1) * 0.5);
			air_obj.setLeftTemp("" + temp + "℃");
		}
		air_obj.setRightTemp("ONE");

		if (CanApp.air_show) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
	}

	/**
	 * 0到54 范围 -1 右 1 左
	 * 
	 * @param pData
	 */
	private void readAngleInfo(byte[] pData) {

		int eps = Util.get2byteToInt(pData[2], pData[3]);

		int direction = 0;

		if (Util.getData(pData[2], 7, 7) == 1) {
			direction = -1;
			// Log.i(TAG, "eps in right "+eps);
			eps = (eps - 60000) / 100;
			eps = 54 - eps;
		} else {
			eps = Util.get2byteToInt(pData[2], pData[3]);
			// Log.i(TAG, "eps in left "+eps);
			direction = 1;
			eps = eps / 100;
		}

		// Log.i(TAG, "direction "+direction);
		// Log.i(TAG, "angle "+eps);
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
	}

	// 车门数据有变化才刷新
	int old_door_data;
	int old_backcar;

	private void ReadDoorInfo(byte[] pData, int size) {
		mCanbusData.setBackCar(Util.getData(pData[2], 6, 6));

		Log.i(TAG, "back car " + mCanbusData.getBackCar());
		if (mCanbusData.getBackCar() == 1) {
			byte[] cmd = new byte[1];
			cmd[0] = 0x01;
			//OpandoraManager.getInstance().SndCmd4(0x6C, cmd, 0x01);//LBW
			cmd = null;
		} else {
			if (mbackCarStatus == START) {
				byte[] cmd = new byte[1];
				cmd[0] = 0x00;
				//OpandoraManager.getInstance().SndCmd4(0x6C, cmd, 0x01);//LBW
				cmd = null;
				Log.i(TAG, "finish backcar");
			}
		}

		mDoorView.mFront = Util.getData(pData[2], 0, 0);
		mDoorView.mRear = Util.getData(pData[2], 1, 1);
		mDoorView.mRearLeft = Util.getData(pData[2], 3, 3);
		mDoorView.mRearRight = Util.getData(pData[2], 2, 2);
		mDoorView.mFrontLeft = Util.getData(pData[2], 5, 5);
		mDoorView.mFrontRight = Util.getData(pData[2], 4, 4);

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		} else {
			if (old_door_data != Util.getData(pData[2], 0, 5))
				mDoorView.RefreshWithoutTimeout();
		}
		old_door_data = Util.getData(pData[2], 0, 5);

		mCanbusData.setRemindMile(Util.get2byteToInt(pData[3], pData[4]));
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadKeyInfo(byte[] pData, int size) {
		release_type = 1;
		if ((pData[3] & 0xff) == 1) {
			press_type = 1;
			handleSWCPress(pData);
		} else if ((pData[3] & 0xff) == 0) {
			handleSWCRelease(mCurrentSWCKeyCode);
		}

	}

	private int dealWindMode(int data) {
		switch (data) {
		case 0x00:
			return MyContants.WM_PARALLEL;
		case 0x01:
			return MyContants.WM_PARALLEL_DOWN;

		case 0x2:
			return MyContants.WM_DOWN;
		case 0x03:
			return MyContants.WM_UP;
		case 0x04:
			return MyContants.WM_UP_DOWN;

			// case 0x05:
			// return MyContants.WM_UP;
			// case 0x06:
			// return MyContants.WM_UP;
			// case 0x07:
			// return MyContants.WM_UP_PARALLEL_DOWN;

		}
		return 0;
	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
			int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
			String mTitle, String mAlbum, String mArtist, String mDisplayname,
			int mHour, int mMinute, int mSecond) {
		// TODO Auto-generated method stub

	}

	@Override
	public boolean RadioInfo() {
		// TODO Auto-generated method stub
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

	@Override
	public int[][] getMainMenuItemData() {
		// TODO Auto-generated method stub
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_CS75) {
			return Menu_cs75;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_CX70) {
			return Menu_CX70;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_18LX ||
				CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_18YDDT){
			int[][] items = { { R.drawable.can_setting, R.string.main_canset }};
			return items;
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_OD_CHANGAN_OSEV_low){
			return null;
		}
		return Menu;
	}

	@Override
	public void TimeChangCallBack() {
		super.TimeChangCallBack();
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_OD_CHANGAN_OSEV_low){
			return;
		}
		Time t=new Time();
		if (t.second%3==0x00){
			byte cmdByte[] = new byte[4];
			cmdByte[0] = (byte) 0xEE;
			cmdByte[1] = 0x02;
			cmdByte[2] = 0x03; // 请求基本信息
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_18X70A) {
				cmdByte[3] = 0x01;
			} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_18LX) {
				cmdByte[3] = 0x02;
			} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_18YDDT) {
				cmdByte[3] = 0x03;
			} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_18A600) {
				cmdByte[3] = 0x04;
			} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_CX70) {
				cmdByte[3] = 0x05;
			}
			sendCmdToCan(cmdByte, cmdByte.length);
		}
	}

	public void goToOffset(int counter, int keyCode) {
		Log.i(TAG, "offset " + counter + "  keycode " + keyCode);
		for (int i = 0; i < counter; i++) {
			PerformSWCKey(keyCode);
		}
	}

	public void handleSWCPress(byte[] pData) {
		if (mCurrentSWCKeyCode != 0 || mbSWCLongPress == true) {
			return;
		}
		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);

		switch (pData[2]) {
		case 0x01:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x02:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x03:
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_CS55) {
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				} else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
					mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				}
			} else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			}
			break;
		case 0x04:
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_CS55) {
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				} else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
					mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				}
			} else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			}
			break;
		case 0x05:
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_18X70A
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_18A600
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_OD_CHANGAN_OSEV_low) {
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				} else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				}
			} else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			}
			break;
		case 0x06:
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_18X70A
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_OD_CHANGAN_OSEV_low
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_18A600) {
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				} else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				}
			} else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
			}
			break;
		case 0x07:
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_A800) { // 与pickup
																					// &语音键复用
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				} else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				}
			} else {
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
						|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
			}
			break;
		case 0x08:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			break;
		case (byte) 0x88:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
			break;
		case 0x09:
			mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_BAND;
			break;
		case 0x0A:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x11:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x12:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x13:
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_YDDT_LO){//逸动DT低配
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
			} else{
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
			}
			
			break;
		case 0x14:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
			break;

		case 0x23:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
			break;
		case 0x24:
			goToOffset(pData[3], OpandoraKeyIndex.KEY_SEEK_DOWN);
			break;
		case 0x25:
			goToOffset(pData[3], OpandoraKeyIndex.KEY_SEEK_UP);
			break;
		case 0x26:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x27:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x28:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
			break;
		case 0x29:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
			break;
		case 0x2A:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
			PerformSWCKey(mCurrentSWCKeyCode);
			mCurrentSWCKeyCode = 0;
			break;
		case 0x2B:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SCAN;
			break;
		case 0x2C:
			Util.startFileManager(mServiceContext);
			break;
		case 0x2D:
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
					|| BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			} else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x2E:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			break;
		case 0x2F:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
			break;
		case 0x30:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
			break;
		case 0x31:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
			break;
		default:
			mCurrentSWCKeyCode = 0;
			break;
		}

	}

	/**
	 * 按下的方控和释放的方控类型 不一致 则return。 1:为 方控。 2:为 面板。
	 */
	private int press_type = -1;
	private int release_type = -1;

	@Override
	public void handleSWCRelease(int keycode) {
		if (mCurrentSWCKeyCode == 0 || this.press_type != release_type) {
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
		press_type = -1;
		release_type = -1;

	}

	public void handleSWCLongPress() {
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mbSWCLongPress = true;
		switch (mCurrentSWCKeyCode) {
		case OpandoraKeyIndex.KEY_VOL_ADD:
			PerformSWCKey(OpandoraKeyIndex.KEY_VOL_ADD);
			break;
		case OpandoraKeyIndex.KEY_VOL_DEC:
			PerformSWCKey(OpandoraKeyIndex.KEY_VOL_DEC);
			break;
		case OpandoraKeyIndex.KEY_SEEK_UP:
			PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_UP,
					CallbackConstant.KeyStatus.KeyLongPress);
			break;
		case OpandoraKeyIndex.KEY_SEEK_DOWN:
			PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_DOWN,
					CallbackConstant.KeyStatus.KeyLongPress);
			break;
		case OpandoraKeyIndex.KEY_SEEK_STEP_UP:
			PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_UP,
					CallbackConstant.KeyStatus.KeyLongPress);
			break;
		case OpandoraKeyIndex.KEY_SEEK_STEP_DOWN:
			PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_DOWN,
					CallbackConstant.KeyStatus.KeyLongPress);
			break;
		case OpandoraKeyIndex.KEY_POWER:// Power键
			PerformSWCKey(OpandoraKeyIndex.KEY_POWER,
					CallbackConstant.KeyStatus.KeyLongPress);
			break;
		case OpandoraKeyIndex.KEY_CALL_ON:// 长按为挂电话
			PerformSWCKey(OpandoraKeyIndex.KEY_CALL_OFF);
			break;
		case OpandoraKeyIndex.KEY_MODE://
			PerformSWCKey(OpandoraKeyIndex.KEY_MENU,
					CallbackConstant.KeyStatus.KeyLongPress);
			break;
		default:
			break;
		}
	}

	private ImageButton imgv = null;
	private LinearLayout layout_360_ctrl = null;

	class ChangAnRadarOnClick implements RadarOnClick {

		@Override
		public void OnClick(View v, int value, boolean fromUser) {
			// TODO Auto-generated method stub

			switch (v.getId()) {
			case R.id.camera_change: {
				byte[] cmdChange = new byte[4];
				cmdChange[0] = (byte) 0x85;
				cmdChange[1] = 0x02;
				cmdChange[2] = 0x01;
				cmdChange[3] = 0x00;
				if (mRadarVedioView.getLayout() != null) {
					if (mCanbusData.getCamDirection() == 2) {
						imgv.setImageResource(R.drawable.cam_horiz);
						mCanbusData.setCamDirection(0);
						cmdChange[2] = 0x02;
					} else if (mCanbusData.getCamDirection() == 0) {
						imgv.setImageResource(R.drawable.cam_vertical);
						mCanbusData.setCamDirection(1);
						cmdChange[2] = 0x01;
					} else if (mCanbusData.getCamDirection() == 1) {
						imgv.setImageResource(R.drawable.cam_no_line);
						mCanbusData.setCamDirection(2);
						CanRadarVedioWindow.getInst().UpdateBackCarView(1,
								(char) 0);
						cmdChange[2] = 0x03;
					}
				}
				sendCmdToCan(cmdChange, cmdChange.length);
				cmdChange = null;
			}
				break;
			case R.id.crtl_360_front: {
				byte[] cmdChange = new byte[3];
				cmdChange[0] = (byte) 0xA7;
				cmdChange[1] = 0x01;
				cmdChange[2] = 0x01;
				sendCmdToCan(cmdChange, cmdChange.length);
				cmdChange = null;
			}
				break;
			case R.id.crtl_360_rear: {
				byte[] cmdChange = new byte[3];
				cmdChange[0] = (byte) 0xA7;
				cmdChange[1] = 0x01;
				cmdChange[2] = 0x02;
				sendCmdToCan(cmdChange, cmdChange.length);
				cmdChange = null;
			}
				break;
			case R.id.crtl_360_left: {
				byte[] cmdChange = new byte[3];
				cmdChange[0] = (byte) 0xA7;
				cmdChange[1] = 0x01;
				cmdChange[2] = 0x03;
				sendCmdToCan(cmdChange, cmdChange.length);
				cmdChange = null;
			}
				break;
			case R.id.crtl_360_right: {
				byte[] cmdChange = new byte[3];
				cmdChange[0] = (byte) 0xA7;
				cmdChange[1] = 0x01;
				cmdChange[2] = 0x04;
				sendCmdToCan(cmdChange, cmdChange.length);
				cmdChange = null;
			}
				break;
			case R.id.crtl_360_left_right: {
				byte[] cmdChange = new byte[3];
				cmdChange[0] = (byte) 0xA7;
				cmdChange[1] = 0x01;
				cmdChange[2] = 0x05;
				sendCmdToCan(cmdChange, cmdChange.length);
				cmdChange = null;
			}
				break;
			case R.id.crtl_360_vision_set: {
				byte[] cmdChange = new byte[3];
				cmdChange[0] = (byte) 0xA7;
				cmdChange[1] = 0x01;
				cmdChange[2] = 0x10;
				sendCmdToCan(cmdChange, cmdChange.length);
				cmdChange = null;
			}
				break;
			case R.id.camera_close:
				handle360Video(false);

				break;
			default:
				break;
			}
			mHandler.removeMessages(DISMISS_ICON);
			mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
		}
	}

	@Override
	public void AccOffOnStatus(int AccOn) {
		// TODO Auto-generated method stub
		super.AccOffOnStatus(AccOn);
		if (AccOn == 1) {
			byte cmdByte[] = new byte[4];
			cmdByte[0] = (byte) 0xEE;
			cmdByte[1] = 0x02;
			cmdByte[2] = 0x03;
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_18X70A) {
				cmdByte[3] = 0x01;
				sendCmdToCan(cmdByte, cmdByte.length);
			} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_18LX) {
				cmdByte[3] = 0x02;
				sendCmdToCan(cmdByte, cmdByte.length);
			} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_18YDDT) {
				cmdByte[3] = 0x03;
				sendCmdToCan(cmdByte, cmdByte.length);
			} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_18A600) {
				cmdByte[3] = 0x04;
				sendCmdToCan(cmdByte, cmdByte.length);
			}
			cmdByte = null;
		}
	}

	@Override
	public void handleSWCPress(int keycode) {
		// TODO Auto-generated method stub

	}

	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}

	// 1: 紅2 黃3 。藍2。
	// 2: 紅2 黃3 。藍1。
	// 3 :紅2 黃3 。
	// 4: 紅2 黃2 。
	// 5: 紅2 黃1 。
	// 6: 紅2
	// 7: 紅1
	// 8: 無
	private int getRadarLevel(int data) {
		int radarData = 0;
		radarData = data & 0xff;
		int level = 0;
		if (radarData == 1) {
			level = 1;
		} else if (radarData == 2) {
			level = 4;
		} else if (radarData == 3) {
			level = 7;
		} else {
			level = 8;
		}
		return level;
	}

	public ArrayList<ITpms> getTpms() {
		return tpmsList;
	}

	public String getStr(int str_id) {
		return CanApp.GetInstance().getApplicationContext().getResources()
				.getString(str_id);
	}

	public IAir getAirBean() {
		if (air_obj == null) {
			air_obj = new AIR();
		}
		return air_obj;
	}

	public CanAirWindowDisp getAirWindow() {
		if (mAirView == null) {
			mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		}
		return mAirView;
	}

	@Override
	public void callBackOnClick(View v) {
		// TODO Auto-generated method stub

		super.callBackOnClick(v);

	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub
		byte cmdByte[] = new byte[8];
		cmdByte[0] = (byte) 0x86;
		cmdByte[1] = 0x06;
		cmdByte[2] = 0x00;
		cmdByte[3] = 0x00;
		cmdByte[4] = 0x00;
		cmdByte[5] = 0x00;
		cmdByte[6] = 0x00;
		cmdByte[7] = 0x00;
		switch (v.getId()) {
		case R.id.air_set_air_off_on:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = (byte) (0x01 << 7);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x00;
			}
			break;
		case R.id.air_set_wind_mode:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x01 << 6;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x00;
			}
			break;
		case R.id.air_set_auto:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x01 << 5;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x00;
			}
			break;
		case R.id.air_set_fornt_heat:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x01 << 4;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x00;
			}
			break;
		case R.id.air_set_cycle_btn:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x01 << 2;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x00;
			}
			break;
		case R.id.air_set_ac:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x01 << 1;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x00;
			}
			break;
		case R.id.air_set_back_heat:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01 << 2;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			}
			break;
		case R.id.air_set_fan_add:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01 << 1;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			}
			break;
		case R.id.air_set_fan_dec:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			}
			break;
		case R.id.air_set_left_t_add:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[5] = 0x01 << 1;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[5] = 0x00;
			}
			break;
		case R.id.air_set_left_t_dec:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[5] = 0x01;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[5] = 0x00;
			}
			break;

		}
		if (event.getAction() != MotionEvent.ACTION_MOVE) {
			sendCmdToCan(cmdByte, cmdByte.length);
			cmdByte = null;
		}

		return super.callBackOnTouch(v, event);
	}

	private void dialog(int textId) {
		AlertDialog.Builder builder = new AlertDialog.Builder(CanApp
				.GetInstance().getActivity());

		builder.setPositiveButton(R.string.hw_gm_sure, new OnClickListener() {

			@Override
			public void onClick(DialogInterface dialog, int which) {
				// TODO Auto-generated method stub

				dialog.dismiss();

			}
		});
		builder.setTitle(textId);
		builder.show();
	}

	private static final int DIALOG_SHOW = 1;
	private static final int DISMISS_ICON = 2;
	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub
		switch (msg.what) {
			case DIALOG_SHOW:
				dialog(msg.arg1);
				break;
			case DISMISS_ICON:
				Log.i(TAG, "dismiss ctrl icon");
				layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout()
						.findViewById(R.id.layout_360_ctrl);
				layout_360_ctrl.setVisibility(View.GONE);
				layout_360_ctrl = null;

				imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(
						R.id.camera_change);
				imgv.setVisibility(View.GONE);
				ImageButton camera_close = (ImageButton) mRadarVedioView
						.getLayout().findViewById(R.id.camera_close);
				camera_close.setVisibility(View.GONE);
				camera_close = null;
				break;
		}
	}
}
