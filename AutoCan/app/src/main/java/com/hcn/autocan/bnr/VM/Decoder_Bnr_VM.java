package com.hcn.autocan.bnr.VM;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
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
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQDataInfo.OnClickInterface;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.ConvertHelper;
import com.hcn.util.LogUtil;
import com.hcn.util.Util;
import com.hcn.common.*;
import static android.carsource.McuConstant.*;

import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.RelativeLayout;

/**
 * 
 * 2018-09-30
 */
public class Decoder_Bnr_VM extends CanDataBaseDecorder {
	private String TAG = MyContants.TAG + "raise Ford-->";
	protected CanAirWindowDisp mAirView = null;
	protected CanAirWindowDisp mAirView_rear = null;
	private IAir air_obj;
	private IAir air_obj_rear;
	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
	private RadarOnClick mRadarOnClick = null;
	int mHaveRightVedio = 0;
	private CanData_Bnr_VM mCanbusData;
	protected CanActivity mActivity;

	int[] AIR_INVISIBLE_ID = {};
	int[] AIR_INVISIBLE_ID_MT = { R.id.air_set_dual, R.id.air_set_auto };

	int[] VISIBLE_ID = { R.id.air_set_right_heat, R.id.air_set_left_heat,
			R.id.air_set_air_off_on, R.id.air_set_dual, R.id.air_set_auto,
			R.id.air_set_ac, R.id.air_set_fornt_heat, R.id.air_set_back_heat,
			R.id.air_set_rear, R.id.air_set_wind_up, R.id.air_set_wind_palle,
			R.id.air_set_wind_down, R.id.air_set_wind_mode, };

	int[] VISIBLE_ID_MT = { R.id.air_set_right_heat, R.id.air_set_left_heat,
			R.id.air_set_air_off_on, R.id.air_set_ac, R.id.air_set_fornt_heat,
			R.id.air_set_back_heat, R.id.air_set_wind_up,
			R.id.air_set_wind_palle, R.id.air_set_wind_down,
			R.id.air_set_wind_mode, };

	int[] AIR_REAR_INVISIBLE_ID = { R.id.air_set_dual_rear,
			R.id.air_set_auto_rear, R.id.air_set_ac_rear,
			R.id.air_set_wind_palle_rear, R.id.air_set_wind_up_rear,
			R.id.air_set_wind_down_rear, R.id.air_set_wind_pall_down_rear,
			R.id.air_set_wind_up_down_rear, R.id.air_set_fornt_heat_rear,
			R.id.air_set_back_heat_rear, R.id.air_set_left_heat_rear,
			R.id.air_set_left_chair_wind_rear, R.id.air_set_cycle_btn_rear,
			R.id.air_set_right_chair_wind_rear, R.id.air_set_right_heat_rear,
			R.id.air_set_wind_mode_rear, R.id.air_set_air_off_on_rear,
			R.id.air_set_right_t_add_rear, R.id.air_set_right_t_dec_rear };

	int[] REAR_VISIBLE_ID = { R.id.air_set_front, R.id.air_set_air_lock_rear

	};

	int[][] Menu = { { R.drawable.can_info, R.string.main_carinfo },
			{ R.drawable.can_eq, R.string.main_caneq },
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_air_set, R.string.main_carAir } };

	private UIEQDataInfo mEqDataInfo = null;

	public int[][] getMainMenuItemData() {
		return Menu;
	}

	public Decoder_Bnr_VM(Context mContext) {
		super(mContext);
		air_obj = new AIR();
		air_obj_rear = new AIR();

		if (AutoCanBusType.eCBT_BNR_VM_MT == CanApp.getCanBusType()) {
			air_obj.setVisibleID(VISIBLE_ID_MT);
			air_obj.setInvisibleID(AIR_INVISIBLE_ID_MT);
		} else {
			air_obj.setVisibleID(VISIBLE_ID);
			air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		}
		air_obj.setVisibleID_REAR(REAR_VISIBLE_ID);
		air_obj.setInvisibleID_REAR(AIR_REAR_INVISIBLE_ID);
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all,
				air_obj_rear);
		mRadarView = new CanRadarWindow(R.layout.radar_layout);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,
				this);
		mRadarVedioView.SetRadarDisplay(0, true);

		mDoorView = new CanDoorWindow(R.layout.door_layout);
		initSetting();

		if (mCanbusData == null) {
			mCanbusData = new CanData_Bnr_VM();
		}

		if (mEqDataInfo == null) {
			mEqDataInfo = new UIEQDataInfo();
			mEqDataInfo.m_bMaxCurrVol = 30;
			mEqDataInfo.m_bMedCurrVol = 15;
			mEqDataInfo.m_bMaxBalance = 18;
			mEqDataInfo.m_bMaxTre = 18;
			mEqDataInfo.m_bMaxBass = 18;
			mEqDataInfo.m_bMaxMid = 18;

			mEqDataInfo.m_bMinTre = -9;
			mEqDataInfo.m_bMinBass = -9;
			mEqDataInfo.m_bMinMid = -9;
			mEqDataInfo.m_bMinBalance = -9;
			mEqDataInfo.m_bHaveMute = false;
			mEqDataInfo.m_bHaveReset = false;
			mEqDataInfo.m_bHaveBoom = false;
			mEqDataInfo.m_bHaveSpeedOfLinkage = true;
			mEqDataInfo.m_bHaveSurroundSound = false;
			mEqDataInfo.m_bHaveOnOffTemp = false;

			mEqDataInfo.setOnClickInterface(new EqPageOnClick());
		} 

	}

	@Override
	public void RequestData() {
		sendStringCmd("810101"); // connect cmd
	}

	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if (mCanbusData == null) {
			mCanbusData = new CanData_Bnr_VM();
		}
		return mCanbusData;
	}

	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		if (canActivity == null) {
			return;
		}
		if (imageID == R.drawable.can_setting) {
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		} else if (imageID == R.drawable.can_air_set) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		} else if (imageID == R.drawable.can_eq) {
			canActivity.switchFragment(UIEQFragment.class.getName());
		} else if (imageID == R.drawable.can_info) {
			canActivity.switchFragment(Bnr_ODBInfoFragment.class.getName());
		}
	}

	private byte[] carinfoArr = null;
	private byte[] airArr = null;
	private byte[] eqArr = null;

	public byte[] CutArrayHead(byte[] pData, int size) {
		byte tempData[] = new byte[size - 1];
		for (int i = 1; i < size - 1; i++) {
			tempData[i - 1] = pData[i];
		}
		return tempData;

	}

	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub 
		switch (pData[0] & 0xFF) {
		case 0x14:// 0时背光最亮，255时最暗
			int brightness = (pData[2] & 0xFF);
			if (brightness >= 0 && brightness < 0x0F) {
				return false;// 有些车0是关闭大灯，过滤无用数据
			}
			handleCanIlluminPWM(100 - (brightness) * 100 / 255);
			break;
		case 0x20:
			if (!Util.checkDiff(pData, carinfoArr, pData[1], 2)) {
				return false;
			}
			ReadCarInfo(pData, size);
			carinfoArr = pData;
			break;
		case 0x21:
			if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
				return false;
			}
			ReadAirInfo(pData, size);
			airArr = pData;
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, 0);
			break;
		case 0x22:
		case 0x23:
			ReadRadarInfo(pData, size);
			break;
		case 0x24:
			ReadDoorInfo(pData, size);
			break;
		case 0x25:
			CarRadarMuteInfo(pData, size);
			break;
		case 0x26:
			readAngleInfo(pData[3], pData[2]);
			break;
		case 0x27:
			ReadEqInfo(pData, size);
			break;
		case (byte) 0x30:
			ReadVersionInfo(pData, size);
			break;
		case (byte) 0x41:
			BaseCarInfo(pData, size);
			break;
		case (byte) 0x7F:
			ReadSettingInfo(pData, size);
			break;
		}
		return false;
	}

	/**
	 * @param pData
	 * @param size
	 */

	private void ReadSettingInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		item_screen.setItemIndex(pData[2]);
		// item_screen_format.setItemIndex(Util.getData(pData[2], 0));

		initSetting();
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	private void ReadEqInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		mEqDataInfo.m_bSpeedOfLinkage = (byte) (pData[9]);
		mEqDataInfo.m_bSpeedOfLinkageRid = getEQSting(mEqDataInfo.m_bSpeedOfLinkage);
		mEqDataInfo.m_bTre = (byte) (pData[8] + 9);
		mEqDataInfo.m_bMid = (byte) (pData[7] + 9);
		mEqDataInfo.m_bBass = (byte) (pData[6] + 9);
		mEqDataInfo.m_bFad = (byte) (pData[5] + 9);
		mEqDataInfo.m_bBal = (byte) (pData[4] + 9);
		mEqDataInfo.m_bCurrVol = pData[3];

		mCanbusData.setRefreshType(CanBaseData.CanEQType);
		NotifyUI(mCanbusData, pData[1]);

	}

	private int getEQSting(byte index) {
		int Rid = R.string.space;
		switch (index) {
		case 0:
			Rid = R.string.close;
			break;
		case 1:
			Rid = R.string.baic_1l;
			break;
		case 2:
			Rid = R.string.baic_2l;
			break;
		case 3:
			Rid = R.string.baic_3l;
			break;
		case 4:
			Rid = R.string.baic_4l;
			break;
		case 5:
			Rid = R.string.baic_5l;
			break;
		case 6:
			Rid = R.string.baic_6l;
			break;
		case 7:
			Rid = R.string.baic_7l;
			break;
		default:
			break;
		}
		return Rid;
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void Read360Info(byte[] pData, int size) {
	}

	public void goToOffset(int counter, int keyCode) {
		for (int i = 0; i < counter; i++) {
			PerformSWCKey(keyCode);
		}
	}

	private void ReadCarInfo(byte[] pData, int size) {
		// 方控
		release_type = 1;
		if ((pData[3] & 0xff) == 1) {
			press_type = 1;
			handleSWCPress(pData[2] & 0xFF);
		} else if ((pData[3] & 0xff) == 0) {
			handleSWCRelease(mCurrentSWCKeyCode);
		}
	}

	public void beforeBack() {
		SendData(CanDataBaseDecorder.canBusSomeDataRequest, 0x25, 0);

		mRadarVedioView.mParkModeHave = true;
		mRadarVedioView.mParkMode = 0;// 倒车前恢复驻车模式为标准
		SendData(CanDataBaseDecorder.canBusSendSetData, 0x02, 0x00);
	}

	public void afterBack() {
		LogUtil.i("whj", "afterBack mHaveRadar" + mCanbusData.mHaveRadar);
		LogUtil.i("whj", "afterBack getShow" + mRadarView.getShow());
		// if (mCanbusData.mHaveRadar) {
		// if (mRadarView.getShow()) {
		// mRadarView.RefreshUpdata();
		// }
		// else if (!mRadarView.isManualClosed) {
		// mRadarView.RefreshWithoutTimeout();
		// }
		// }
	}

	private void CarRadarMuteInfo(byte[] pData, int size) {
		mRadarVedioView.mRadarMuteHave = true;
		mRadarVedioView.mParkModeHave = true;
		if (Util.getData(pData[2], 0) == 1) {
			mRadarVedioView.mRadarMute = 0;
		} else {
			mRadarVedioView.mRadarMute = 1;
		}

		mRadarVedioView.mRadarParkSwitch = Util.getData(pData[2], 1);
		mRadarView.mRadarPark = Util.getData(pData[2], 1);
		if (mRadarView.mRadarPark != Util.getData(pData[2], 1)) {
			mRadarView.mRadarPark = Util.getData(pData[2], 1);
			mRadarView.isManualClosed = false;
		}

		if (mbackCarStatus == START) {
			return;
			//mRadarVedioView.RefreshUpdata();
		}

		if (mbackCarStatus == STOP) {
			if (mRadarView.mRadarPark == 1
					&& mRadarView.isManualClosed == false) {
				if (mRadarView.getShow() == false) {
					mRadarView.RefreshWithoutTimeoutEx();
				}

			} else {
				// mRadarView.isExitCloseBtn = false;
				if (mRadarView.getShow() == true) {
					mRadarView.HideMsg();
				}

			}
		} else {
			mRadarView.isManualClosed = false;
			if (mRadarView.mRadarPark == 0) {
				if (mRadarView.getShow() == true) {
					mRadarView.HideMsg();
				}
			} else {
				mRadarView.RefreshWithoutTimeoutEx();
			}

		}

	}

	private void ReadRadarInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub

		if (pData[0] == 0x22) {
			mRadarVedioView.mRearLeft = getRadarLevel(pData[2], 7);
			mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3], 7);
			mRadarVedioView.mRearMidRight = getRadarLevel(pData[4], 7);
			mRadarVedioView.mRearRight = getRadarLevel(pData[5], 7);
			mRadarView.mRearLeft = getRadarLevel(pData[2], 7);
			mRadarView.mRearMidLeft = getRadarLevel(pData[3], 7);
			mRadarView.mRearMidRight = getRadarLevel(pData[4], 7);
			mRadarView.mRearRight = getRadarLevel(pData[5], 7);
		}
		if (pData[0] == 0x23) {
			mRadarVedioView.mFrontLeft = getRadarLevel(pData[2], 7);
			mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3], 7);
			mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4], 7);
			mRadarVedioView.mFrontRight = getRadarLevel(pData[5], 7);
			mRadarView.mFrontLeft = getRadarLevel(pData[2], 7);
			mRadarView.mFrontMidLeft = getRadarLevel(pData[3], 7);
			mRadarView.mFrontMidRight = getRadarLevel(pData[4], 7);
			mRadarView.mFrontRight = getRadarLevel(pData[5], 7);
		}

		if (mbackCarStatus == START) {
			if (mRadarVedioView.getShow()) {
				mRadarVedioView.RefreshUpdata();
				mRadarView.RefreshUpdata();
			}
		} else {
			if (mRadarView.getShow()) {
				mRadarView.RefreshUpdata();
			}
		}
	}

	// 车门数据有变化才刷新
	int old_door_data;

	private void ReadDoorInfo(byte[] pData, int size) {

		mDoorView.mFront = Util.getData(pData[3], 5);
		mDoorView.mFrontLeft = Util.getData(pData[3], 0);
		mDoorView.mFrontRight = Util.getData(pData[3], 1);
		mDoorView.mRear = Util.getData(pData[3], 4);
		mDoorView.mRearLeft = Util.getData(pData[3], 2);
		mDoorView.mRearRight = Util.getData(pData[3], 3);

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		} else {
			if (old_door_data != pData[3])
				mDoorView.RefreshWithoutTimeout();
		}
		old_door_data = pData[3];
	}

	// 1: 紅2 黃3 。藍2。
	// 2: 紅2 黃3 。藍1。
	// 3 :紅2 黃3 。
	// 4: 紅2 黃2 。
	// 5: 紅2 黃1 。
	// 6: 紅2
	// 7: 紅1
	// 8: 無

	private int getRadarLevel(int data, int level) {
		int radarData = 0;
		radarData = data & 0xff;
		int level_temp = 0;

		if (radarData == 0) {
			level_temp = 8;
		}
		switch (level) {
		case 4:
			if (radarData == 1) {
				level_temp = 7;
			} else if (radarData == 2) {
				level_temp = 5;
			} else if (radarData == 3) {
				level_temp = 3;
			} else if (radarData == 4) {
				level_temp = 1;
			}

			break;
		case 5:
			if (radarData == 1) {
				level_temp = 7;
			} else if (radarData == 2) {
				level_temp = 5;
			} else if (radarData == 3) {
				level_temp = 3;
			} else if (radarData == 4) {
				level_temp = 2;
			} else if (radarData == 5) {
				level_temp = 1;
			}
			break;
		case 3:
			if (radarData == 1) {
				level_temp = 7;
			} else if (radarData == 2) {
				level_temp = 4;
			} else if (radarData == 3) {
				level_temp = 1;
			}
			break;
		case 7:
			Log.i(TAG, "radar data" + radarData);
			if (radarData == 1) {
				level_temp = 7;
			} else if (radarData == 2 || radarData == 3) {
				level_temp = 6;
			} else if (radarData == 4) {
				level_temp = 5;
			} else if (radarData == 5) {
				level_temp = 4;
			} else if (radarData == 6) {
				level_temp = 3;
			} else if (radarData == 7 || radarData == 8) {
				level_temp = 2;
			} else if (radarData == 9 || radarData == 10) {
				level_temp = 1;
			}
			break;
		}

		return level_temp;
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadVersionInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		int length = pData[1];
		byte[] data = new byte[length];
		for (int i = 0; i < length; i++) {
			data[i] = pData[i + 2];
		}
		String isoString = "";
		try {
			isoString = new String(data, "ISO-8859-1");
		} catch (UnsupportedEncodingException e) {
			// // TODO Auto-generated catch block
			e.printStackTrace();
		}
		Log.i(TAG, "version " + isoString);
		mCanbusData.CanVersion = isoString;
		mCanbusData.setRefreshType(CanBaseData.CanVersionType);
		NotifyUI(mCanbusData, pData[1]);
	}

	/**
	 * @param pData
	 * @param size
	 */
	int old_outdoor_data = 0;
	float step = 0.5f;
	int temp_rear = 0;

	private void ReadAirInfo(byte[] pData, int size) {

		air_obj.airPower(Util.getData(pData[2], 7, 7));
		// air_obj.ACMax(Util.getData(pData[2],5,5));
		air_obj.AC(Util.getData(pData[2], 6, 6));
		if (Util.getData(pData[6], 2, 2) == 1) {
			air_obj.ACMax(2);
		} else {
			air_obj.ACMax(0);
		}
		// air_obj.Sync(Util.getData(pData[2], 4, 4));
		if (Util.getData(pData[2], 5, 5) == 0) {
			air_obj.cycleMode(2);
		} else if (Util.getData(pData[2], 5, 5) == 1) {
			air_obj.cycleMode(1);
		}
		if (Util.getData(pData[6], 7) == 1) {
			air_obj.cycleMode(3);
		}
		// air_obj.autoMode(Util.getData(pData[2], 4, 4));
		air_obj.BigAuto(Util.getData(pData[2], 4, 4));
		air_obj.SmallAuto(Util.getData(pData[2], 3, 3));
		air_obj.dual(Util.getData(pData[2], 2, 2));
		air_obj.maxFront(Util.getData(pData[2], 1, 1));
		air_obj.LockRear(Util.getData(pData[2], 0, 0));
		air_obj.setRearLock(Util.getData(pData[2], 0, 0));
		air_obj.rearDisFog(Util.getData(pData[6], 6, 6));

		air_obj.windMode(dealWindMode(Util.getData(pData[3], 5, 7)));

		// air_obj.windLevelMax(Util.getData(pData[7], 0, 3));
		air_obj.windLevelMax(7);
		air_obj.windLevel(Util.getData(pData[3], 0, 3));
		step = 0.5f;

		if (0x00 == Util.getData(pData[7], 7)) {
			if ((pData[4] & 0xFF) == 0x00) {
				air_obj.setLeftTemp("LO");
			} else if ((pData[4] & 0xFF) == 0x1F) {
				air_obj.setLeftTemp("HI");
			} else if (pData[4] >= 0x01 && pData[4] <= 0x11) {
				float temp = (Util.get1byteToShort(pData[4]) - 1) * step + 18;
				air_obj.setLeftTemp("" + temp + "℃");
			}

			if ((pData[5] & 0xFF) == 0x00) {
				air_obj.setRightTemp("LO");
			} else if ((pData[5] & 0xFF) == 0x1F) {
				air_obj.setRightTemp("HI");
			} else if (pData[5] >= 0x01 && pData[5] <= 0x11) {
				float temp = (Util.get1byteToShort(pData[5]) - 1) * step + 18;
				air_obj.setRightTemp("" + temp + "℃");
			}
		} else {
			air_obj.setLeftTemp((pData[4] & 0xFF) + "");
			air_obj.setRightTemp((pData[5] & 0xFF) + "");
		}

		int leftChairHeat = Util.getData(pData[6], 4, 5);
		if (0 <= leftChairHeat && 3 >= leftChairHeat) {
			air_obj.leftChairHeat(leftChairHeat);
		}

		int rightChairHeat = Util.getData(pData[6], 0, 1);
		if (0 <= rightChairHeat && 3 >= rightChairHeat) {
			air_obj.rightChairHeat(rightChairHeat);
		}

		if (0x01 == Util.getData(pData[7], 5) && temp_rear != (pData[8] & 0xFF)
				&& 0x00 == Util.getData(pData[7], 7)) {
			if ((pData[8] & 0xFF) == 0x00) {
				air_obj_rear.setLeftTemp("LO");
			} else if ((pData[8] & 0xFF) == 0x1F) {
				air_obj_rear.setLeftTemp("HI");
			} else if (pData[8] >= 0x01 && pData[8] <= 0x11) {
				float temp = (Util.get1byteToShort(pData[8]) - 1) * step + 18;
				air_obj_rear.setLeftTemp("" + temp + "℃");
			}
			temp_rear = pData[8] & 0xFF;
			if (CanApp.air_show) {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
				mAirView_rear.Refresh();
			} else {
				if (mAirView_rear.getShow()) {
					mAirView_rear.HideMsg();
				}
			}
		} else {
			if(Util.isPort()){
				if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() >= 0)
						&& CanApp.air_show
				// && Util.getData(pData[3], 4, 4) == 1
				) {
					mAirView.Refresh();
				} else {
					if (mAirView.getShow()) {
						mAirView.HideMsg();
					}
				}
			}else{
				if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)
						&& CanApp.air_show
				// && Util.getData(pData[3], 4, 4) == 1
				) {
					mAirView.Refresh();
				} else {
					if (mAirView.getShow()) {
						mAirView.HideMsg();
					}
				}
			}
		}
	}

	@Override
	public void handleSWCPress(int keycode) {
		if (mCurrentSWCKeyCode != 0 || mbSWCLongPress == true) {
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
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x04:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x07:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
			break;
		case 0x06:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			break;
		case 0x05:
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
					|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			} else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x08:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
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

	@Override
	public void handleSWCLongPress() {
		super.handleSWCLongPress();
		mSWCKeyIntervalTime = System.currentTimeMillis();
	}

	private int dealWindMode(int data) {
		switch (data) {
		case 0x00:
			return 0;
		case 0x01:
			return MyContants.WM_DOWN;
		case 0x02:
			return MyContants.WM_PARALLEL;
		case 0x03:
			return MyContants.WM_PARALLEL_DOWN;
		case 0x04:
			return MyContants.WM_UP;
		case 0x05:
			return MyContants.WM_UP_DOWN;
		case 0x06:
			return MyContants.WM_UP_PARALLEL;
		case 0x07:
			return MyContants.WM_UP_PARALLEL_DOWN;
		}
		return 0;
	}

	public String getStr(int str_id) {
		return CanApp.GetInstance().getApplicationContext().getResources()
				.getString(str_id);
	}

	/**
	 * 0到54 范围 -1 右 1 左 右视不显示轨迹
	 * 
	 * @param
	 */
	private void readAngleInfo(byte dataH, byte dataL) {
		int eps = 0;
		int direction = 0;
		eps = dataL + dataH * 256;
		if (eps >= 0) {
			direction = 1;
			eps = eps / 204;
		} else {
			direction = -1;
			eps = -eps;
			eps = eps / 204;
		}
		// Log.i(TAG, "esp "+eps);
		// Log.i(TAG, "direction "+direction);
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
	}

	public IAir getAirBean() {
		if (air_obj == null) {
			air_obj = new AIR();
		}
		return air_obj;
	}

	ISettingItem item_screen = new SettingItem();
	ISettingItem item_screen_format = new SettingItem();
	ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
	IMenuItem menuSetting = new MenuItem();

	private void initSetting() {
		item_screen.setItemTitle(getStr(R.string.bnr_vm_screen));
		String str_screen[][] = {
				{ getStr(R.string.bnr_vm_screen_white),
						getStr(R.string.bnr_vm_screen_red) },
				{ "C6020201", "C6020202" } };
		item_screen.setItemDialogStr(str_screen);
		item_screen.setItemType(MyContants.SETTING_NO_DIALOG);

		item_screen_format.setItemTitle(getStr(R.string.bnr_vm_screen_format));
		String str_screen_format[][] = {
				{ getStr(R.string.bnr_vm_screen_format_1),
						getStr(R.string.bnr_vm_screen_format_2) },
				{ "E10000", "C6020001" } };
		item_screen_format.setItemDialogStr(str_screen_format);

		settingList.clear();

		settingList = addToSettingItem(settingList, item_screen);
		// settingList = addToSettingItem(settingList, item_screen_format);

		menuSetting.setMenuTitle("setting");
		menuSetting.setSettingItem(settingList);

		allMenu = addToMenu(allMenu, menuSetting);
	}

	public CanAirWindowDisp getAirWindow() {
		if (mAirView == null) {
			mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		}
		return mAirView;
	}

	public CanAirWindowDisp getAirWindow_rear() {
		if (mAirView_rear == null) {
			mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all,
					air_obj_rear);
		}
		return mAirView_rear;
	}

	public IAir getAirBean_rear() {
		if (air_obj_rear == null) {
			air_obj_rear = new AIR();
		}
		return air_obj_rear;
	}

	private void BaseCarInfo(byte[] pData, int size) {
		if (pData[1] == 2 && pData[2] == 0x01) {
			mCanbusData.mFrontLeft = Util.getData(pData[3], 0);
			mCanbusData.mFrontRight = Util.getData(pData[3], 1);
			mCanbusData.mRearLeft = Util.getData(pData[3], 2);
			mCanbusData.mRearRight = Util.getData(pData[3], 3);
			mCanbusData.mRear = Util.getData(pData[3], 4);
			// //
			if (Util.getData(pData[3], 5) == 1) {
				mCanbusData.mbBankbrake = R.string.ODB_not_pulldown;
				mCanbusData.mBreakFlag = false;
			} else {
				mCanbusData.mbBankbrake = R.string.ODB_Normal;
				mCanbusData.mBreakFlag = true;
			}
			// //
			if (Util.getData(pData[3], 6) == 1) {
				mCanbusData.mbIsCleanFluid = R.string.ODB_CleaningfluidLow;
				mCanbusData.mbCleanFluidNormal = false;
			} else {
				mCanbusData.mbIsCleanFluid = R.string.ODB_Normal;
				mCanbusData.mbCleanFluidNormal = true;
			}
			// //
			if (Util.getData(pData[3], 7) == 1) {
				mCanbusData.mbIsBelts = R.string.ODB_Notfasten;
				mCanbusData.mBealtFlag = false;
			} else {
				mCanbusData.mbIsBelts = R.string.ODB_Normal;
				mCanbusData.mBealtFlag = true;
			}
		} else if (pData[1] == 13 && pData[2] == 0x02) {
			int temp = Util.get2byteToInt(pData[3], pData[4]);
			mCanbusData.mRotationRate = String.valueOf(temp);
			mCanbusData.mCurSpeed = String.format("%.1f",
					((Util.get2byteToInt(pData[5], pData[6])) * 0.01));
			mCanbusData.mfBatteryV = String.format("%.1f",
					(Util.get2byteToInt(pData[7], pData[8])) * 0.01)
					+ "V";
			short s = (short) (Util.get2byteToInt(pData[9], pData[10]));
			float sum = s * 0.1f;
			if (sum > 77.5 || sum < -50) {
				mCanbusData.mfOutsideT = "--";
			} else {
				mCanbusData.mfOutsideT = String.format("%.1f", sum) + "℃";
			}

			mCanbusData.mMile = String.valueOf(Util.get3byteToInt(pData[11],
					pData[12], pData[13]));

			mCanbusData.mResidualOil = String.valueOf(Util
					.get1byteToShort(pData[14])) + "L";

		} else if (pData[2] == 0x03) {
			if (Util.getData(pData[3], 6) == 1) {
				mCanbusData.mbBatteryVNormal = false;
			} else {
				mCanbusData.mbBatteryVNormal = true;
			}

			if (Util.getData(pData[3], 7) == 1) {
				mCanbusData.mbResidualOilNormal = false;
			} else {
				mCanbusData.mbResidualOilNormal = true;
			}

			// //
		}
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, pData[2]);
	}

	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub
	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
			int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
			String mTitle, String mAlbum, String mArtist, String mDisplayname,
			int mHour, int mMinute, int mSecond) {
		// TODO Auto-generated method stub

		byte[] title_arr = new byte[8];
		title_arr[0] = (byte) 0xc3;
		title_arr[1] = 0x06;
		title_arr[2] = (byte) (MediaInfo.mCurrentIndex & 0xff);
		title_arr[3] = (byte) (MediaInfo.MediaInfo_TotalNum & 0xff);
		title_arr[4] = 0;
		title_arr[5] = 0;

		title_arr[6] = (byte) (mMinute);

		title_arr[7] = (byte) (mSecond);

		sendCmdToCan(title_arr, title_arr.length);
		title_arr = null;
	}

	@Override
	public void BtInfo(int type) {
		// TODO Auto-generated method stub
		super.BtInfo(type);

	}

	 
	/**
	 * 
	 * @param srcCmd
	 *            所有数据
	 * @param cmd
	 *            真实数据字符串
	 * @param offset
	 */
	public synchronized void sendSrcCmdByCharSet(byte[] srcCmd, String cmd,
			int offset, String charSet) {
		try {
			if (cmd.length() == 0 || cmd == null || srcCmd == null) {
				return;
			}
			byte[] tem = null;
			int temp = 0;
			int i = 0; 
			try {
				tem = new byte[cmd.getBytes(charSet).length];
			} catch (UnsupportedEncodingException e) {
				// // TODO Auto-generated catch block
				e.printStackTrace();
			}
			try {
				tem = cmd.getBytes(charSet);
			} catch (UnsupportedEncodingException e) {
				// // TODO Auto-generated catch block
				e.printStackTrace();
			}
			if (tem.length > srcCmd.length - offset)
				temp = srcCmd.length - offset;
			else
				temp = tem.length;

			for (i = 0; i < temp; i++) {
				srcCmd[i + offset] = tem[i];

			}
			sendCmdToCan(srcCmd, srcCmd.length);
		} catch (Exception e) {
			// TODO: handle exception
			Log.i(TAG, e.getMessage());
		}

	}

	public void sendSrcCmd(byte[] srcCmd, String cmd, int offset) {

		byte[] tem = null;
		int temp = 0;
		int i = 0; 

		try {
			tem = new byte[cmd.getBytes("ISO-8859-1").length];
		} catch (UnsupportedEncodingException e) {
			// // TODO Auto-generated catch block
			e.printStackTrace();
		}
		try {
			tem = cmd.getBytes("ISO-8859-1");
		} catch (UnsupportedEncodingException e) {
			// // TODO Auto-generated catch block
			e.printStackTrace();
		}
		if (tem.length > srcCmd.length - offset)
			temp = srcCmd.length - offset;
		else
			temp = tem.length;

		for (i = 0; i < temp; i++) {
			srcCmd[i + offset] = tem[i];

		}

		sendCmdToCan(srcCmd, srcCmd.length);
	}

	/**
	 * 
	 * @param srcCmd
	 *            所有数据
	 * @param cmd
	 *            真实数据字符串
	 * @param offset
	 */
	public void sendSrcCmdUTF8(byte[] srcCmd, String cmd, int offset) {

		byte[] tem = null;
		int temp = 0;
		int i = 0; 

		try {
			tem = new byte[cmd.getBytes("UTF-8").length];
		} catch (UnsupportedEncodingException e) {
			// // TODO Auto-generated catch block
			e.printStackTrace();
		}
		try {
			tem = cmd.getBytes("UTF-8");
		} catch (UnsupportedEncodingException e) {
			// // TODO Auto-generated catch block
			e.printStackTrace();
		}
		if (tem.length > srcCmd.length - offset)
			temp = srcCmd.length - offset;
		else
			temp = tem.length;

		for (i = 0; i < temp; i++) {
			srcCmd[i + offset] = tem[i];

		}

		sendCmdToCan(srcCmd, srcCmd.length);
	}

	@Override
	public synchronized void ModeChangCallBack(int curMode, String arg1) {
		// TODO Auto-generated method stub
		super.ModeChangCallBack(curMode, arg1);
		byte[] pData = new byte[16];
		switch (curMode) {
		case AppMode.TUNER:
			// sendStringCmd("820101");
			sendStringCmd("C0020101");
			RadioInfo();
			break;
		case AppMode.MUSIC:
		case AppMode.VIDEO:
			// sendStringCmd("820104");
			sendStringCmd("C0020810");
			break;
		case AppMode.AUX:
			// sendStringCmd("820103");
			sendStringCmd("C0020730");
			SendOther_Raise();
			break;
		case AppMode.BTA2DP:
			// sendStringCmd("820106");
			sendStringCmd("C0020B40");
			SendOther_Raise();
			break;
		}

	}

	private int SendOther_Raise() {
		byte[] pData = new byte[30];
		pData[0] = (byte) 0xc3;
		pData[1] = 0x06;
		pData[2] = 0;

		pData[4] = 0;
		pData[3] = 0;
		pData[6] = 0;
		pData[5] = 0;
		pData[7] = 0;
		sendCmdToCan(pData, 8);

		return 0;

	}

	@Override
	public boolean RadioInfo() {
		byte radioArr[] = new byte[0x06];
		radioArr[0] = (byte) 0xC2;
		radioArr[1] = 0x04;
		if (RadioInfoData.RadioInfo_band < 3) {
			radioArr[2] = (byte) (RadioInfoData.RadioInfo_band + 1);
		} else {
			radioArr[2] = (byte) (RadioInfoData.RadioInfo_band + 13);
		}

		radioArr[4] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);
		radioArr[3] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
		int nfreqNum = 0;
		if (((RadioInfoData.RadioInfo_FreqNum) % 6) != 0) {
			nfreqNum = (byte) ((RadioInfoData.RadioInfo_FreqNum) % 6);
		} else {
			if (RadioInfoData.RadioInfo_FreqNum > 0) {
				nfreqNum = (byte) 6;
			} else {
				nfreqNum = (byte) 0;
			}

		}
		radioArr[5] = (byte) nfreqNum;

		sendCmdToCan(radioArr, radioArr.length);
		radioArr = null;
		//
		return false;
	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
		// TODO Auto-generated method stub
		byte volumeArr[] = new byte[3];
		volumeArr[0] = (byte) 0xC4;
		volumeArr[1] = 0x01;
		if (vol == 0) {
			volumeArr[2] = (byte) (0x80 + vol);
		} else {
			volumeArr[2] = (byte) vol;
		}
		sendCmdToCan(volumeArr, volumeArr.length);
		volumeArr = null;
	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub

	}

	@Override
	public void AccOffOnStatus(int AccOn) {
		// TODO Auto-generated method stub
		super.AccOffOnStatus(AccOn);
		// acc 上电时，发送时间信息。
		if (AccOn == 1) {
			sendTimeInfo();

			// if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_HAVAL_M6)
			// {
			// sendStringCmd("850105");
			// } else
			// if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_HAVAL_HDH6
			// ||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_HAVAL_HDH6_H)
			// {
			// sendStringCmd("850104");
			// }
		}
	}

	@Override
	public void TimeChangCallBack() {
		// TODO Auto-generated method stub
		super.TimeChangCallBack();
		sendTimeInfo();
	}

	Time time = null;
	int old_minute = -1;

	private void sendTimeInfo() {
		// time = new Time();
		// time.setToNow();
		// // if(old_minute==time.minute)
		// // {
		// // time=null;
		// // return;
		// // }
		//
		// byte[] srcCmd = new byte[8];
		// for (int index = 0; index < srcCmd.length; index++) {
		// srcCmd[index] = 0x00;
		// }
		// srcCmd[0] = (byte) 0x82;
		// srcCmd[1] = (byte) 0x06;
		// srcCmd[2] = (byte) time.year;
		// srcCmd[3] = (byte) (time.month + 1);
		// srcCmd[4] = (byte) time.monthDay;
		// srcCmd[5] = (byte) time.hour;
		// srcCmd[6] = (byte) time.minute;
		// srcCmd[7] = (byte) time.second;
		// // old_minute=time.minute;
		// sendCmdToCan(srcCmd, srcCmd.length);
		// srcCmd = null;
		// time = null;
	}

	private final static int SHOW_RADAR = 1;
	RelativeLayout relLayout = null;

	Handler radar_Handler = new Handler() {
		@Override
		public void handleMessage(Message msg) {
			// TODO Auto-generated method stub
			super.handleMessage(msg);
			switch (msg.what) {
			case SHOW_RADAR:
				// relLayout=(RelativeLayout)mRadarVedioView.getLayout().findViewById(R.id.radar_right_show_layout);
				// if(mCanbusData.getShow_radar()==1)
				// {
				// relLayout.setVisibility(View.VISIBLE);
				// }else
				// {
				// relLayout.setVisibility(View.GONE);
				// }
				// relLayout=null;
				break;
			}
		}
	};

	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		// TODO Auto-generated method stub
		super.callBackSetClick(iSettingItem, which);

	}

	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}
 

	public void sendStringCmd(String str) {
		byte[] cmdArr = null;
		cmdArr = ConvertHelper.hexString2ByteArray(str);
		sendCmdToCan(cmdArr, cmdArr.length);
		cmdArr = null;
	}

	ArrayList<ICarInfoItem> myCarInfoList = null;

	public ArrayList<ICarInfoItem> getCarInfoList() {
		return myCarInfoList;
	}

	ICarInfoItem item_temp = null;;

	public Object getPageDataInfo() {
		return mEqDataInfo;
	}

	class EqPageOnClick implements OnClickInterface {

		@Override
		public void onClick(View v) {
			// TODO Auto-generated method stub
			byte[] data = new byte[0x04];
			data[0] = (byte) 0xA0;
			data[1] = (byte) 0x02;

			switch (v.getId()) {
			case R.id.btn_treb_add:
				if (mEqDataInfo.m_bTre >= 17) {
					data[3] = 9;
				} else {
					data[3] = (byte) (mEqDataInfo.m_bTre - 8);
				}
				data[2] = 0x05;
				sendCmdToCan(data, data.length);
				break;
			case R.id.btn_treb_sub:
				if (mEqDataInfo.m_bTre <= 1) {
					data[3] = mEqDataInfo.m_bMinTre;
				} else {
					data[3] = (byte) (mEqDataInfo.m_bTre - 10);
				}
				data[2] = 0x05;
				sendCmdToCan(data, data.length);
				break;
			case R.id.btn_mid_add:
				if (mEqDataInfo.m_bMid >= 17) {
					data[3] = 9;
				} else {
					data[3] = (byte) (mEqDataInfo.m_bMid - 8);
				}
				data[2] = 0x04;

				sendCmdToCan(data, data.length);
				break;
			case R.id.btn_mid_sub:
				if (mEqDataInfo.m_bMid <= 1) {
					data[3] = mEqDataInfo.m_bMinMid;
				} else {
					data[3] = (byte) (mEqDataInfo.m_bMid - 10);
				}
				data[2] = 0x04;

				sendCmdToCan(data, data.length);
				break;
			case R.id.btn_bass_add:
				if (mEqDataInfo.m_bBass >= 17) {
					data[3] = 9;
				} else {
					data[3] = (byte) (mEqDataInfo.m_bBass - 8);
				}
				data[2] = 0x03;

				sendCmdToCan(data, data.length);
				break;
			case R.id.btn_bass_sub:
				if (mEqDataInfo.m_bBass <= 1) {
					data[3] = mEqDataInfo.m_bMinBass;
				} else {
					data[3] = (byte) (mEqDataInfo.m_bBass - 10);
				}
				data[2] = 0x03;

				sendCmdToCan(data, data.length);
				break;
			case R.id.btn_balance_up:
				if (mEqDataInfo.m_bFad <= 1) {
					data[3] = mEqDataInfo.m_bMinBalance;
				} else {
					data[3] = (byte) (mEqDataInfo.m_bFad - 10);
				}
				data[2] = 0x02;

				sendCmdToCan(data, data.length);
				break;
			case R.id.btn_balance_down:
				if (mEqDataInfo.m_bFad >= 17) {
					data[3] = 9;
				} else {
					data[3] = (byte) (mEqDataInfo.m_bFad - 8);
				}
				data[2] = 0x02;

				sendCmdToCan(data, data.length);
				break;

			case R.id.btn_balance_right:
				if (mEqDataInfo.m_bBal >= 17) {
					data[3] = 9;
				} else {
					data[3] = (byte) (mEqDataInfo.m_bBal - 8);
				}
				data[2] = 0x01;

				sendCmdToCan(data, data.length);
				break;
			case R.id.btn_balance_left:
				if (mEqDataInfo.m_bBal <= 1) {
					data[3] = mEqDataInfo.m_bMinBalance;
				} else {
					data[3] = (byte) (mEqDataInfo.m_bBal - 10);
				}
				data[2] = 0x01;

				sendCmdToCan(data, data.length);
				break;
			case R.id.btn_vol_add:
				if (mEqDataInfo.m_bCurrVol >= 29) {
					data[3] = 30;
				} else {
					data[3] = (byte) (mEqDataInfo.m_bCurrVol + 1);
				}
				data[2] = 0x00;

				sendCmdToCan(data, data.length);
				break;
			case R.id.btn_vol_sub:
				if (mEqDataInfo.m_bCurrVol <= 1) {
					data[3] = 0;
				} else {
					data[3] = (byte) (mEqDataInfo.m_bCurrVol - 1);
				}
				data[2] = 0x00;

				sendCmdToCan(data, data.length);
				break;

			case R.id.btn_speed_add:
				data[2] = (byte) 0x06;
				if (mEqDataInfo.m_bSpeedOfLinkage < 7) {
					data[3] = (byte) (mEqDataInfo.m_bSpeedOfLinkage + 1);
					sendCmdToCan(data, data.length);
				}
				break;

			case R.id.btn_speed_sub:
				data[2] = (byte) 0x06;
				if (mEqDataInfo.m_bSpeedOfLinkage > 0) {
					data[3] = (byte) (mEqDataInfo.m_bSpeedOfLinkage - 1);
					sendCmdToCan(data, data.length);
				}
				break;

			default:
				break;
			}
		}
	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub
		byte cmdByte[] = new byte[4];
		cmdByte[0] = (byte) 0xE0;
		cmdByte[1] = (byte) 0x02;
		cmdByte[2] = (byte) 0x00;
		cmdByte[3] = (byte) 0x00;

		switch (v.getId()) {
		case R.id.air_set_air_off_on:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x01;
				cmdByte[3] = 0x01;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x01;
				cmdByte[3] = 0x00;
			}
			break;
		case R.id.air_set_wind_mode:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x08;
				cmdByte[3] = 0x01;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x08;
				cmdByte[3] = 0x00;
			}
			break;
		case R.id.air_set_auto:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x15;
				cmdByte[3] = 0x01;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x15;
				cmdByte[3] = 0x00;
			}
			break;
		case R.id.air_set_fornt_heat:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x13;
				cmdByte[3] = 0x01;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x13;
				cmdByte[3] = 0x00;
			}
			break;
		case R.id.air_set_cycle_btn:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x19;
				cmdByte[3] = 0x01;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x19;
				cmdByte[3] = 0x00;
			}
			break;
		case R.id.air_set_ac:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x17;
				cmdByte[3] = 0x01;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x17;
				cmdByte[3] = 0x00;
			}
			break;
		case R.id.air_set_ac_max:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x18;
				cmdByte[3] = 0x01;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x18;
				cmdByte[3] = 0x00;
			}
			break;
		case R.id.air_set_dual:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x10;
				cmdByte[3] = 0x01;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x10;
				cmdByte[3] = 0x00;
			}
			break;
		case R.id.air_set_back_heat:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x14;
				cmdByte[3] = 0x01;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x14;
				cmdByte[3] = 0x00;
			}
			break;
		case R.id.air_set_fan_add:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x0A;
				cmdByte[3] = 0x01;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x0A;
				cmdByte[3] = 0x00;
			}
			break;
		case R.id.air_set_fan_dec:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x09;
				cmdByte[3] = 0x01;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x09;
				cmdByte[3] = 0x00;
			}
			break;
		case R.id.air_set_wind_up:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x37;
				cmdByte[3] = 0x01;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x37;
				cmdByte[3] = 0x00;
			}
			break;
		case R.id.air_set_wind_palle:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x38;
				cmdByte[3] = 0x01;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x38;
				cmdByte[3] = 0x00;
			}
			break;
		case R.id.air_set_wind_down:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x39;
				cmdByte[3] = 0x01;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x39;
				cmdByte[3] = 0x00;
			}
			break;
		case R.id.air_set_air_lock_rear:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x2A;
				cmdByte[3] = 0x01;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x2A;
				cmdByte[3] = 0x00;
			}
			break;
		case R.id.air_set_left_t_add:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x03;
				cmdByte[3] = 0x01;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x03;
				cmdByte[3] = 0x00;
			}
			break;
		case R.id.air_set_left_t_dec:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x02;
				cmdByte[3] = 0x01;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x02;
				cmdByte[3] = 0x00;
			}
			break;
		case R.id.air_set_right_t_add:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x05;
				cmdByte[3] = 0x01;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x05;
				cmdByte[3] = 0x00;
			}
			break;
		case R.id.air_set_right_t_dec:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x04;
				cmdByte[3] = 0x01;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x04;
				cmdByte[3] = 0x00;
			}
			break;
		case R.id.air_set_ion:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x25;
				cmdByte[3] = 0x01;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x25;
				cmdByte[3] = 0x00;
			}
			break;
		case R.id.air_set_left_heat:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x0B;
				cmdByte[3] = 0x01;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x0B;
				cmdByte[3] = 0x00;
			}
			break;
		case R.id.air_set_right_heat:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x0D;
				cmdByte[3] = 0x01;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x0D;
				cmdByte[3] = 0x00;
			}
			break;

		case R.id.air_set_left_t_add_rear:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x27;
				cmdByte[3] = 0x01;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x27;
				cmdByte[3] = 0x00;
			}
			break;
		case R.id.air_set_left_t_dec_rear:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x26;
				cmdByte[3] = 0x01;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x26;
				cmdByte[3] = 0x00;
			}
			break;

		case R.id.air_set_fan_add_rear:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x29;
				cmdByte[3] = 0x01;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x29;
				cmdByte[3] = 0x00;
			}
			break;
		case R.id.air_set_fan_dec_rear:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x28;
				cmdByte[3] = 0x01;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x28;
				cmdByte[3] = 0x00;
			}
			break;
		default:
			break;

		}
		if (event.getAction() != MotionEvent.ACTION_MOVE) {
			sendCmdToCan(cmdByte, cmdByte.length);
			cmdByte = null;
		}

		return super.callBackOnTouch(v, event);
	}

	@Override
	public synchronized boolean SendData(int wParam, int lParamH, int lParamL) {
		// TODO Auto-generated method stub
		byte[] pData = new byte[30];
		int len = 0;
		switch (wParam) {
		case canBusSendSetData:
			pData[0] = (byte) 0xC6;
			pData[1] = 0x02;
			pData[2] = (byte) lParamH;
			pData[3] = (byte) lParamL;
			len = 4;
			break;
		case canBusSomeDataRequest:
			pData[0] = (byte) 0x90;
			pData[1] = 0x02;
			pData[2] = (byte) lParamH;
			pData[3] = (byte) lParamL;
			len = 4;
			break;
		}

		if (len == 0) {
			return false;
		}
		sendCmdToCan(pData, len);
		return true;
	}
	/**
	 * 如果有差异，则需子类复写实现跳转
	 */
	public void dealAirSet() {
		if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
			CanApp.GetInstance().getActivity().finish();
		} else {
			Util.goToFragment(mServiceContext,
					Fragment_AirSetMondeo.class.getName());
		}
	}
}
