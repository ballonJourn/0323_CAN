/**
 * 
 */
package com.hcn.autocan.oudi.changan;

import static android.carsource.McuConstant.K_BACKLIGHT;

import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.DialogInterface.OnClickListener;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.SimpleSoft.VWGolfMQB.VWGolfInfoFragment;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnTouch;
import com.hcn.autocan.View.FrontRadarWindow;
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
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.CallbackConstant;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.Util;

import java.text.DecimalFormat;
import java.util.ArrayList;

/**
 * @author lhr 2018-08-24
 */
public class ChangAnAuchanDecoder extends CanDataBaseDecorder {

	String TAG = MyContants.TAG + "ChangAnAuchanDecoder->";
	ContentResolver mResolver = null;
	int[][] Menu = { { R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_air, R.string.main_carAir },
	};

	int[] AIR_INVISIBLE_ID = {
			R.id.air_set_dual,
	};

	int[] AIR_VISIBLE_ID = {
			R.id.air_set_right_heat,
			R.id.air_set_left_heat,
			R.id.air_set_rear_switch,
	};

	private FrontRadarWindow mFrontRadarView = null;
	protected CanAirWindowDisp mAirView = null;
	private ChangAnData mCanbusData;
	private IAir air_obj;
	private RadarOnClick mRadarOnClick = null;
	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
	Context mContext = null;
	/**
	 * @param mContext
	 */
	public ChangAnAuchanDecoder(Context mContext) {
		super(mContext);
		// TODO Auto-generated constructor stub
		this.mContext = mContext;
		mCanbusData = (ChangAnData) getCanbusData();
		mResolver = mContext.getContentResolver();

		air_obj = new AIR();
		air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		air_obj.setVisibleID(AIR_VISIBLE_ID);
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		mDoorView = new CanDoorWindow(R.layout.door_layout);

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
		initTpms(mContext);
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
			readAngleInfo(pData);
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

		if (pData[2] == 0x010) {
			if (pData[3] == 1) {
				hw_stop_auto_unlock.setItemIndex(1);
			} else if (pData[3] == 2) {
				hw_stop_auto_unlock.setItemIndex(0);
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

		if ((pData[2] & 0xff) == 0x21) {
			item0x21.setItemIndex( pData[3] & 0xff );
		}

		if ((pData[2] & 0xff) == 0x22) {
			if (pData[3] == 1) {
				item0x22.setItemIndex(1);
			} else if (pData[3] == 2) {
				item0x22.setItemIndex(0);
			}
		}

		if ((pData[2] & 0xff) == 0x23) {
			if (pData[3] == 1) {
				item0x23.setItemIndex(1);
			} else if (pData[3] == 2) {
				item0x23.setItemIndex(0);
			}
		}

		if ((pData[2] & 0xff) == 0x24) {
			if (pData[3] == 1) {
				item0x24.setItemIndex(1);
			} else if (pData[3] == 2) {
				item0x24.setItemIndex(0);
			}
		}

		if ((pData[2] & 0xff) == 0x25) {
			if (pData[3] == 1) {
				item0x25.setItemIndex(1);
			} else if (pData[3] == 2) {
				item0x25.setItemIndex(0);
			}
		}

		if ((pData[2] & 0xff) == 0x26) {
			if (pData[3] == 1) {
				item0x26.setItemIndex(1);
			} else if (pData[3] == 2) {
				item0x26.setItemIndex(0);
			}
		}

		if ((pData[2] & 0xff) == 0x27) {
			if (pData[3] == 1) {
				item0x27.setItemIndex(1);
			} else if (pData[3] == 2) {
				item0x27.setItemIndex(0);
			}
		}

		if ((pData[2] & 0xff) == 0x28) {
			if (pData[3] == 1) {
				item0x28.setItemIndex(1);
			} else if (pData[3] == 2) {
				item0x28.setItemIndex(0);
			}
		}

		if ((pData[2] & 0xff) == 0x3C) {
			if (pData[3] == 1) {
				item0x3C.setItemIndex(1);
			} else if (pData[3] == 2) {
				item0x3C.setItemIndex(0);
			}
		}

		if ((pData[2] & 0xff) == 0x3D) {
			if (pData[3] == 1) {
				item0x3D.setItemIndex(1);
			} else if (pData[3] == 2) {
				item0x3D.setItemIndex(0);
			}
		}

		if ((pData[2] & 0xff) == 0x3D) {
			if (pData[3] == 1) {
				item0x3E.setItemIndex(1);
			} else if (pData[3] == 2) {
				item0x3E.setItemIndex(0);
			}
		}

		if ((pData[2] & 0xff) == 0x3F) {
			item0x3F.setItemIndex( (pData[3] & 0xff) - 1);
		}

		if ((pData[2] & 0xff) == 0x40) {
			item0x40.setItemIndex( (pData[3] & 0xff) - 1);
		}

		if ((pData[2] & 0xff) == 0x41) {
			item0x41.setItemIndex( (pData[3] & 0xff) - 1);
		}

		if ((pData[2] & 0xff) == 0x42) {
			item0x42.setItemIndex( (pData[3] & 0xff) - 1);
		}

		initSetting();
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	ISettingItem hw_reset = new SettingItem();
	ISettingItem hw_rear_mirror = new SettingItem();
	ISettingItem hw_run_auto_lock = new SettingItem();
	ISettingItem hw_off_auto_lock = new SettingItem();
	ISettingItem hw_rain_win_set = new SettingItem();
	ISettingItem hw_unlock_auto_gas = new SettingItem();
	ISettingItem hw_unlock_fall_win = new SettingItem();
	ISettingItem hw_air_auto_dry = new SettingItem();
	ISettingItem hw_front_light_delay = new SettingItem();
	ISettingItem hw_light_turn = new SettingItem();
	ISettingItem hw_stop_auto_unlock = new SettingItem();
	ISettingItem hw_side_win_light = new SettingItem();
	ISettingItem hw_win_elec = new SettingItem();
	ISettingItem hw_win_delay = new SettingItem();
	ISettingItem hw_speaker_voice = new SettingItem();
	ISettingItem hw_lock_unlock_mode = new SettingItem();

	ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
	IMenuItem menuSetting = new MenuItem();

	String[][] private_reset = { { getStr(R.string.default_all) }, { "83020001" } };
	String[][] rear_miroor = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83020102", "83020101" } };

	String[][] un_auto_lock = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83020402", "83020401" } };

	String[][] off_auto_lock = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83020502", "83020501" } };

	String[][] rain_win_set = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83020602", "83020601" } };

	String[][] unlock_auto_gas = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83020702", "83020701" } };

	String[][] unlock_fall_win = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83020802", "83020801" } };

	String[][] air_auto_dry = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83020902", "83020901" } };

	String[][] front_light_delay = {
			{ getStr(R.string.hw_gm_close),
					"10" + getStr(R.string.hw_time_unit_sec),
					"30" + getStr(R.string.hw_time_unit_sec),
					"60" + getStr(R.string.hw_time_unit_sec),
					"120" + getStr(R.string.hw_time_unit_sec) },
			{ "83020A00", "83020A01", "83020A02", "83020A03", "83020A04" } };

	String[][] light_turn = {
			{ getStr(R.string.hw_gm_close),
					"3" + getStr(R.string.hw_unit_times),
					"5" + getStr(R.string.hw_unit_times),
					"7" + getStr(R.string.hw_unit_times) },
			{ "83020B00", "83020B01", "83020B02", "83020B03" } };

	String[][] stop_auto_unlock = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83021002", "83021001" } };


	String[][] win_delay = {
			{ getStr(R.string.hw_gm_close),
					"30" + getStr(R.string.hw_time_unit_sec),
					"60" + getStr(R.string.hw_time_unit_sec),
					"90" + getStr(R.string.hw_time_unit_sec),
					"120" + getStr(R.string.hw_time_unit_sec) },
			{ "83021200", "83021201", "83021202", "83021203", "83021204" } };

	String[][] side_win_light = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83021302", "83021301" } };

	String[][] win_elec = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83021402", "83021401" } };

	String[][] speaker_voice = {
			{ getStr(R.string.hw_chAn_find_unlock),
					getStr(R.string.hw_chAn_find_car),
					getStr(R.string.hw_chAn_unlock_door) },
			{ "83021501", "83021502", "83021503" } };

	String[][] lock_unlock_mode = {
			{ getStr(R.string.hw_chAn_light_voice),
					getStr(R.string.hw_chAn_only_light),
					getStr(R.string.hw_chAn_only_voice) },
			{ "83021601", "83021602", "83021603" } };

	ISettingItem item0x21 = new SettingItem();
	String[][] str21 = {
			{ getStr(R.string.only_early_warn), getStr(R.string.only_adjust),
			getStr(R.string.early_warn_adjust), getStr(R.string.hw_gm_close)},
			{ "83022101", "83022102","83022103", "83022104", } };

	ISettingItem item0x22 = new SettingItem();
	String[][] str22 = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83022202", "83022201" } };

	ISettingItem item0x23 = new SettingItem();
	String[][] str23 = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83022302", "83022301" } };

	ISettingItem item0x24 = new SettingItem();
	String[][] str24 = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83022402", "83022401" } };

	ISettingItem item0x25 = new SettingItem();
	String[][] str25 = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83022502", "83022501" } };

	ISettingItem item0x26 = new SettingItem();
	String[][] str26 = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83022602", "83022601" } };

	ISettingItem item0x27 = new SettingItem();
	String[][] str27 = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83022702", "83022701" } };

	ISettingItem item0x28 = new SettingItem();
	String[][] str28 = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83022802", "83022801" } };

	ISettingItem item0x29 = new SettingItem();
	String[][] str29 = {
			{ getStr(R.string.adjust),},
			{ "83022902",} };

	ISettingItem item0x3C = new SettingItem();
	String[][] str3C = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83023C02", "83023C01" } };

	ISettingItem item0x3D = new SettingItem();
	String[][] str3D = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83023D02", "83023D01" } };

	ISettingItem item0x3E = new SettingItem();
	String[][] str3E = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "83023E02", "83023E01" } };

	ISettingItem item0x3F = new SettingItem();
	String[][] str3F = {
			{ getStr(R.string.comfort), getStr(R.string.sports),getStr(R.string.economic) },
			{ "83023F01", "83023F02", "83023F03" } };

	ISettingItem item0x40 = new SettingItem();
	String[][] str40 = {
			{ getStr(R.string.comfort), getStr(R.string.sports),getStr(R.string.portable) },
			{ "83024001", "83024002", "83024003" } };

	ISettingItem item0x41 = new SettingItem();
	String[][] str41 = {
			{ getStr(R.string.close), getStr(R.string.ventilate),getStr(R.string.open) },
			{ "83024101", "83024102", "83024103" } };

	ISettingItem item0x42 = new SettingItem();
	String[][] str42 = {
			{ getStr(R.string.close), getStr(R.string.ventilate),getStr(R.string.economic),
			getStr(R.string.custom)},
			{ "83024201", "83024202", "83024203", "83024204" } };

	private void initSetting() {

		hw_reset.setItemTitle(getStr(R.string.hw_chAn_reset));
		hw_reset.setItemDialogStr(private_reset);
		hw_reset.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);

		hw_rear_mirror.setItemTitle(getStr(R.string.hw_chAn_rear_mirror));
		hw_rear_mirror.setItemDialogStr(rear_miroor);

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

		hw_stop_auto_unlock
				.setItemTitle(getStr(R.string.hw_chAn_stop_auto_unlock));
		hw_stop_auto_unlock.setItemDialogStr(stop_auto_unlock);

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

		item0x21.setItemTitle(getStr(R.string.lane_assist_fuction));
		item0x21.setItemDialogStr(str21);

		item0x22.setItemTitle(getStr(R.string.str_smart_key_lockout));
		item0x22.setItemDialogStr(str22);

		item0x23.setItemTitle(getStr(R.string.str_smart_key_unlock));
		item0x23.setItemDialogStr(str23);

		item0x24.setItemTitle(getStr(R.string.str_remote_control_windows));
		item0x24.setItemDialogStr(str24);

		item0x25.setItemTitle(getStr(R.string.hw_gm_remote_chair_auto_wind));
		item0x25.setItemDialogStr(str25);

		item0x26.setItemTitle(getStr(R.string.str_key_locking_ventilation));
		item0x26.setItemDialogStr(str26);

		item0x27.setItemTitle(getStr(R.string.BTAutoDecWind));
		item0x27.setItemDialogStr(str27);

		item0x28.setItemTitle(getStr(R.string.str_reverse_air_mode));
		item0x28.setItemDialogStr(str28);

		item0x29.setItemTitle(getStr(R.string.bnr_jp_tire_correct_mode));
		item0x29.setItemDialogStr(str29);

		item0x3C.setItemTitle(getStr(R.string.smart_wellcome));
		item0x3C.setItemDialogStr(str3C);

		item0x3D.setItemTitle(getStr(R.string.lock_auto_close_window2));
		item0x3D.setItemDialogStr(str3D);

		item0x3E.setItemTitle(getStr(R.string.only_driver_door_unlock));
		item0x3E.setItemDialogStr(str3E);

		item0x3F.setItemTitle(getStr(R.string.power_mode));
		item0x3F.setItemDialogStr(str3F);

		item0x40.setItemTitle(getStr(R.string.TurnMode));
		item0x40.setItemDialogStr(str40);

		item0x41.setItemTitle(getStr(R.string.str_hw_windows_ventilation_mode));
		item0x41.setItemDialogStr(str41);

		item0x42.setItemTitle(getStr(R.string.hw_bk_drive_mode));
		item0x42.setItemDialogStr(str42);

		settingList.clear();
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_AUCHAN_X7){
			settingList = addToSettingItem(settingList, hw_reset);
			settingList = addToSettingItem(settingList, hw_rear_mirror);
			settingList = addToSettingItem(settingList, hw_run_auto_lock);
			settingList = addToSettingItem(settingList, hw_off_auto_lock);
			settingList = addToSettingItem(settingList, hw_rain_win_set);
			settingList = addToSettingItem(settingList, hw_unlock_auto_gas);
			settingList = addToSettingItem(settingList, hw_unlock_fall_win);
			settingList = addToSettingItem(settingList, hw_air_auto_dry);
			settingList = addToSettingItem(settingList, hw_front_light_delay);
			settingList = addToSettingItem(settingList, hw_light_turn);
			settingList = addToSettingItem(settingList, hw_stop_auto_unlock);
			settingList = addToSettingItem(settingList, hw_side_win_light);
			settingList = addToSettingItem(settingList, hw_win_elec);
			settingList = addToSettingItem(settingList, hw_win_delay);
			settingList = addToSettingItem(settingList, item0x21);
			settingList = addToSettingItem(settingList, hw_speaker_voice);
			settingList = addToSettingItem(settingList, item0x3C);
			settingList = addToSettingItem(settingList, item0x3D);
			settingList = addToSettingItem(settingList, item0x3E);
			settingList = addToSettingItem(settingList, item0x3F);
			settingList = addToSettingItem(settingList, item0x40);
			settingList = addToSettingItem(settingList, item0x41);
			settingList = addToSettingItem(settingList, item0x42);
		}else {
			settingList = addToSettingItem(settingList, hw_run_auto_lock);
			settingList = addToSettingItem(settingList, hw_off_auto_lock);
			settingList = addToSettingItem(settingList, hw_unlock_fall_win);
			settingList = addToSettingItem(settingList, hw_front_light_delay);
			settingList = addToSettingItem(settingList, hw_light_turn);
			settingList = addToSettingItem(settingList, hw_lock_unlock_mode);
			settingList = addToSettingItem(settingList, item0x22);
			settingList = addToSettingItem(settingList, item0x23);
			settingList = addToSettingItem(settingList, item0x24);
			settingList = addToSettingItem(settingList, item0x25);
			settingList = addToSettingItem(settingList, item0x26);
			settingList = addToSettingItem(settingList, item0x27);
			settingList = addToSettingItem(settingList, item0x28);
			settingList = addToSettingItem(settingList, item0x29);
			settingList = addToSettingItem(settingList, item0x3C);
			settingList = addToSettingItem(settingList, item0x42);
		}

		menuSetting.setMenuTitle(getStr(R.string.hw_chAn_menu_setting));
		menuSetting.setSettingItem(settingList);

		allMenu = addToMenu(allMenu, menuSetting);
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

		front_left_tpms.setTyrePressMsg(getTpmsWarning(pData[2]));
		front_right_tpms.setTyrePressMsg(getTpmsWarning(pData[3]));
		rear_left_tpms.setTyrePressMsg(getTpmsWarning(pData[4]));
		rear_right_tpms.setTyrePressMsg(getTpmsWarning(pData[5]));

		if(!tpmsList.contains(front_left_tpms)) {
			tpmsList.add(front_left_tpms);
		}
		if(!tpmsList.contains(front_right_tpms)) {
			tpmsList.add(front_right_tpms);
		}
		if(!tpmsList.contains(rear_left_tpms)) {
			tpmsList.add(rear_left_tpms);
		}
		if(!tpmsList.contains(rear_right_tpms)) {
			tpmsList.add(rear_right_tpms);
		}
		
		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		NotifyUI(mCanbusData, MyContants.TYRE_BK);

	}

	private String getTpmsWarning(byte data){
		String strWarn = "";
		if(Util.getData(data,7) == 1){
			strWarn += getStr(R.string.str_sensor_fault) + " ";
		}
		if(Util.getData(data,6) == 1){
			strWarn += getStr(R.string.str_sensor_battery_low) + " ";
		}
		if(Util.getData(data,5) == 1){
			strWarn += getStr(R.string.ras_hanten_lost_sensor) + " ";
		}
		if(Util.getData(data,4) == 1){
			strWarn += getStr(R.string.leak_quickly) + " ";
		}
		if(Util.getData(data,3) == 1){
			strWarn += getStr(R.string.hw_tire_temp_err) + " ";
		}
		if(Util.getData(data,2) == 1){
			strWarn += getStr(R.string.bnr_ht_os_err) + " ";
		}
		if(Util.getData(data,1) == 1){
			strWarn += getStr(R.string.LOW_PRESSURE_WARNING) + " ";
		}
		if(Util.getData(data,0) == 1){
			strWarn += getStr(R.string.HIGH_PRESSURE_WARNING) + " ";
		}
		return strWarn;
	}

	/**
	 * @param pData
	 * @param size
	 */
	//胎压相关
	private ITpms front_left_tpms;
	private ITpms front_right_tpms;
	private ITpms rear_left_tpms;
	private ITpms rear_right_tpms;
	private ITpms bk_tpms;
	private ArrayList<ITpms> tpmsList=new ArrayList<ITpms>();

	private void initTpms(Context mContext) {
		front_left_tpms = new TPMS(mContext);
		front_right_tpms = new TPMS(mContext);
		rear_left_tpms = new TPMS(mContext);
		rear_right_tpms = new TPMS(mContext);
		bk_tpms = new TPMS(mContext);
	}

	public ArrayList<ITpms> getTpms() {
		return tpmsList;
	}
	private void ReadTpmsInfo(byte[] pData, int size) {

		front_left_tpms.setTempStr(((pData[2]&0xFF)-40) + getStr(R.string.Centigrade));
		front_right_tpms.setTempStr(((pData[3]&0xFF)-40) + getStr(R.string.Centigrade));
		rear_left_tpms.setTempStr(((pData[4]&0xFF)-40) + getStr(R.string.Centigrade));
		rear_right_tpms.setTempStr(((pData[5]&0xFF)-40) + getStr(R.string.Centigrade));
		
		DecimalFormat df = new DecimalFormat("#0.0");
		if((pData[6] & 0xFF) == 0xff){
			front_left_tpms.setPressureStr("_._");
		}else{
		    front_left_tpms.setPressureStr(Float.parseFloat(df.format(Util.byteToInt(pData[6])/70f - 0.1f)) + " Bar");
		}
		if((pData[7] & 0xFF) == 0xff){
			front_right_tpms.setPressureStr("_._");
		}else{
			front_right_tpms.setPressureStr(Float.parseFloat(df.format(Util.byteToInt(pData[7])/70f - 0.1f)) + " Bar");
		}
		if((pData[8] & 0xFF) == 0xff){
			rear_left_tpms.setPressureStr("_._");
		}else{
			rear_left_tpms.setPressureStr(Float.parseFloat(df.format(Util.byteToInt(pData[8])/70f - 0.1f)) + " Bar");
	    }
		
		if((pData[9] & 0xFF) == 0xff){
			rear_right_tpms.setPressureStr("_._");
		}else{
			rear_right_tpms.setPressureStr(Float.parseFloat(df.format(Util.byteToInt(pData[9])/70f - 0.1f)) + " Bar");
		}

		if(!tpmsList.contains(front_left_tpms)) {
			tpmsList.add(front_left_tpms);
		}
		if(!tpmsList.contains(front_right_tpms)) {
			tpmsList.add(front_right_tpms);
		}
		if(!tpmsList.contains(rear_left_tpms)) {
			tpmsList.add(rear_left_tpms);
		}
		if(!tpmsList.contains(rear_right_tpms)) {
			tpmsList.add(rear_right_tpms);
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
		air_obj.rear(Util.getData(pData[2],6));
		if(Util.getData(pData[2],5) == 1){
			air_obj.ACMax(2);
		}else {
			air_obj.ACMax(0);
		}
		air_obj.autoMode(Util.getData(pData[2], 4));
		air_obj.AC(Util.getData(pData[2], 3));

		if (Util.getData(pData[2], 2, 2) == 1) {
			air_obj.cycleMode(1);
		} else {
			air_obj.cycleMode(2);
		}

		air_obj.frontDisFog(Util.getData(pData[2], 1, 1));
		air_obj.rearDisFog(Util.getData(pData[2], 0, 0));

		air_obj.windLevelMax(8);
		air_obj.windLevel(pData[3] & 0xff);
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
			float temp = (float) (18 + ( (pData[5] & 0xff) - 1) * 0.5);
			air_obj.setLeftTemp("" + temp + getStr(R.string.Centigrade));
		}
		air_obj.setRightTemp("ONE");

		if ( (air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0) && CanApp.air_show) {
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
			eps = (eps - 60000) / 100;
			eps = 54 - eps;
		} else {
			eps = Util.get2byteToInt(pData[2], pData[3]);
			direction = 1;
			eps = eps / 100;
		}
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
		return Menu;
	}

	@Override
	public void TimeChangCallBack() {
		super.TimeChangCallBack();
		sendTimeInfo();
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
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			} else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			}
			break;
		case 0x04:
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			} else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			}
			break;
		case 0x05:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			break;
		case 0x06:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
			break;
		case 0x07:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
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
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
			break;
		case 0x14:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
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
			mCurrentSWCKeyCode =  K_BACKLIGHT;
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
			if(mContext != null) {
				Util.JumpToApp(mContext, "net.easyconn", "net.easyconn.ui.StandMainActivity"); //跳转到亿连
			}
			break;
		case 0x2F:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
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
		case R.id.air_set_right_t_add:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[6] = 0x01 << 1;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[6] = 0x00;
			}
			break;
		case R.id.air_set_right_t_dec:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[6] = 0x01;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[6] = 0x00;
			}
			break;
		case R.id.air_set_rear_switch:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[7] = 0x04;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[7] = 0x00;
			}
			break;
		case R.id.air_set_right_heat:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[7] = 0x02;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[7] = 0x00;
			}
			break;
		case R.id.air_set_left_heat:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[7] = 0x01;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[7] = 0x00;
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

	Time time = null;
	int old_minute = -1;

	private void sendTimeInfo() {
		time = new Time();
		time.setToNow();
		if (old_minute == time.minute) {
			time = null;
			return;
		}

		byte[] srcCmd = new byte[5];
		for (int index = 0; index < srcCmd.length; index++) {
			srcCmd[index] = 0x00;
		}
		srcCmd[0] = (byte) 0xC8;
		srcCmd[1] = (byte) 0x03;
		srcCmd[2] = (byte) time.hour;
		srcCmd[3] = (byte) time.minute;
		String timeFormat = android.provider.Settings.System.getString(
				mResolver, android.provider.Settings.System.TIME_12_24);
		if(timeFormat == null || timeFormat.equals("12")){
			srcCmd[4] = 0x00;
		} else {
			srcCmd[4] = 0x01;
		}
		old_minute = time.minute;
		sendCmdToCan(srcCmd, srcCmd.length);
		srcCmd = null;
		time = null;
	}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if( canActivity == null ){
			return;
		}
		if (imageID == R.drawable.can_setting) {
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		} else if(imageID == R.drawable.can_air) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		} else if (imageID == R.drawable.can_tpms) {
			canActivity.switchFragment(TpmsFragment.class.getName());
		}
	}
}
