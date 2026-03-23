package com.hcn.autocan.bnr.VM_MQB;

import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.View.RadarView;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.VWGolfMQB.VW_GOLF_TYPES;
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
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder; 

import com.hcn.common.*;
import static android.carsource.McuConstant.*;
import com.hcn.util.ConvertHelper;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;

/**
 * 
 * 2018-09-30
 */
public class Decoder_Bnr_MQB extends CanDataBaseDecorder {
	private String TAG = "Decoder_Bnr_MQB";

	private IAir air_obj;
	private IAir air_obj_rear;
	protected CanAirWindowDisp mAirView = null;
	protected CanAirWindowDisp mAirView_rear = null;
    private RadarOnClick mRadarOnClick = null;
    private FrontRadarWindow mFrontRadarView = null;

	protected CanActivity mActivity;
	private BNR_VW_MQB_Data mCanbusData;
	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
	Button btn_ver_mode,btn_side_mode,btn_look_mode,btn_nar_mode;

	int[] AIR_INVISIBLE_ID = {
	};

	int[] VISIBLE_ID = {
			R.id.air_set_right_heat,
			R.id.air_set_left_heat,
			R.id.air_set_air_off_on,
			R.id.air_set_ac,
			R.id.air_set_fornt_heat,
			R.id.air_set_back_heat,
			R.id.air_set_wind_up,
			R.id.air_set_WindIntensity,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down,
			R.id.air_aqs,
			R.id.air_set_wind_mode,
			R.id.air_set_dual,
			R.id.air_set_filter,
			R.id.air_set_auto ,
			R.id.air_set_rear,
	};

	int[] AIR_REAR_INVISIBLE_ID = {
			R.id.air_set_air_off_on_rear,
			R.id.air_set_dual_rear,
			R.id.air_set_auto_rear,
			R.id.air_set_ac_rear,
			R.id.air_set_wind_palle_rear,
			R.id.air_set_wind_up_rear,
			R.id.air_set_wind_down_rear,
			R.id.air_set_wind_pall_down_rear,
			R.id.air_set_wind_up_down_rear,
			R.id.air_set_fornt_heat_rear,
			R.id.air_set_back_heat_rear,
			R.id.air_set_left_heat_rear,
			R.id.air_set_left_chair_wind_rear,
			R.id.air_set_cycle_btn_rear,
			R.id.air_set_right_chair_wind_rear,
			R.id.air_set_right_heat_rear,
			R.id.air_set_wind_mode_rear,
			R.id.air_set_right_t_add_rear,
			R.id.air_set_right_t_dec_rear
	};

	int[][] Menu = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_air_set, R.string.main_carAir },
			{R.drawable.can_info, R.string.main_carinfo},
	};

	public int[][] getMainMenuItemData() {
		return Menu;
	}

	public Decoder_Bnr_MQB(Context mContext) {
		super(mContext);
		air_obj = new AIR();
		air_obj_rear = new AIR();
		air_obj.setVisibleID(VISIBLE_ID);
		air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		air_obj.setInvisibleID_REAR(AIR_REAR_INVISIBLE_ID);
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);

		mDoorView = new CanDoorWindow(R.layout.door_layout);
		initSetting();
        if (mCanbusData == null) {
            mCanbusData = new BNR_VW_MQB_Data();
        }

        RadarView.setIsRardar_16(true);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.setMisRardar_16(true);
        mRadarVedioView.SetRadarDisplay(0, true);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mRadarView = new CanRadarWindow(R.layout.radar_layout);
        mRadarOnClick = new ChangAnRadarOnClick();
        mRadarVedioView.setRadarOnClick(mRadarOnClick);

        mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {

            @Override
            public void OnTouch(View v, MotionEvent event) {
                Log.i(TAG, "touch");
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                        layout_360_ctrl.setVisibility(View.VISIBLE);
                        layout_360_ctrl = null;
                        ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                        camera_close.setVisibility(View.GONE);
                        camera_close = null;
                        imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                        imgv.setVisibility(View.GONE);

                        Button btn_temp;
                        btn_side_mode = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
						btn_side_mode.setVisibility(View.VISIBLE);
						btn_side_mode.setText(R.string.raise_vw_bc_side);

                        btn_ver_mode = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
						btn_ver_mode.setVisibility(View.VISIBLE);
						btn_ver_mode.setText(R.string.raise_vw_bc_vertical);
                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(150, 60);
                        lp.topMargin = 100;
						btn_ver_mode.setLayoutParams(lp);

                        btn_look_mode = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
						btn_look_mode.setText(R.string.raise_vw_bc_ov_look);

                        btn_nar_mode = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
						btn_nar_mode.setText(R.string.raise_vw_bc_narrow);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
                        btn_temp.setVisibility(View.GONE);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
                        btn_temp.setVisibility(View.VISIBLE);
                        btn_temp = null;
                        mHandler.sendEmptyMessage(UPDATE_RADAR_UI);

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

    private ImageButton imgv = null;
    private LinearLayout layout_360_ctrl = null;
    class ChangAnRadarOnClick implements RadarOnClick {
    	@Override
        public void OnClick(View v, int value, boolean fromUser) {
            // TODO Auto-generated method stub
            switch (v.getId()) {
                case R.id.camera_change: {
                }
                break;
                case R.id.crtl_360_front: //垂直模式
                {
                    sendStringCmd("C6024600");
                    setReverseBtn(0x00);
                }
                break;
                case R.id.crtl_360_rear:  //侧边模式
                {
                    sendStringCmd("C6024601");
					setReverseBtn(0x01);
                }
                break;
                case R.id.crtl_360_left: //俯视模式
                {
                    sendStringCmd("C6024602");
					setReverseBtn(0x02);
                }
                break;
                case R.id.crtl_360_right: //窄巷模式
                {
                    sendStringCmd("C6024603");
					setReverseBtn(0x03);
                }
                break;
                case R.id.crtl_360_left_right: {

                }
                break;
                case R.id.crtl_360_vision_set:   //雷达声音开关
                    if (mCanbusData.getRadar_mute() == 0) {
                        sendStringCmd("C602AB01");
                    } else if (mCanbusData.getRadar_mute() == 1) {
                        sendStringCmd("C602AB00");
                    }
                    mHandler.sendEmptyMessage(UPDATE_RADAR_UI);
                    break;
                case R.id.btn_hide_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.btn_show_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.camera_close:

                    break;
                case R.id.mute_switch:

                    break;
                default:
                    break;
            }
            mHandler.removeMessages(DISMISS_ICON);
            mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
        }
    }

    @Override
	public void RequestData() {
		sendStringCmd("810101");
		SendData(canBusSomeDataRequest,0x14,0x00);
		SendData(canBusSomeDataRequest,0x16,0x00);
		SendData(canBusSomeDataRequest,0x51,0x00);
		SendData(canBusSomeDataRequest,0x20,0x00);
		SendData(canBusSomeDataRequest,0x2F,0x00);
		SendData(canBusSomeDataRequest,0x21,0x00);
		SendData(canBusSomeDataRequest,0x22,0x00);
		SendData(canBusSomeDataRequest,0x23,0x00);
		SendData(canBusSomeDataRequest,0x24,0x00);
		SendData(canBusSomeDataRequest,0x25,0x00);
//		SendData(canBusSomeDataRequest,0x26,0x00);
		SendData(canBusSomeDataRequest,0x27,0x00);
		SendData(canBusSomeDataRequest,0x29,0x00);
		SendData(canBusSomeDataRequest,0x30,0x00);
		SendData(canBusSomeDataRequest,0x60,0x00);
		SendData(canBusSomeDataRequest,0x60,0x00);
		SendData(canBusSomeDataRequest,0x61,0x00);
		SendData(canBusSomeDataRequest,0x62,0x00);

		SendData(canBusSomeDataRequest,0x40,0x00);
		SendData(canBusSomeDataRequest,0x40,0x10);
		SendData(canBusSomeDataRequest,0x40,0x20);
		SendData(canBusSomeDataRequest,0x40,0x30);
		SendData(canBusSomeDataRequest,0x40,0x31);
		SendData(canBusSomeDataRequest,0x40,0x40);
		SendData(canBusSomeDataRequest,0x40,0x50);
		SendData(canBusSomeDataRequest,0x40,0x51);
		SendData(canBusSomeDataRequest,0x40,0x52);
		SendData(canBusSomeDataRequest,0x40,0x60);
		SendData(canBusSomeDataRequest,0x40,0x70);
		SendData(canBusSomeDataRequest,0x40,0x80);
		SendData(canBusSomeDataRequest,0x40,0x90);
		SendData(canBusSomeDataRequest,0x40,0xA0);
		SendData(canBusSomeDataRequest,0x40,0xB0);
		SendData(canBusSomeDataRequest,0x40,0xD0);

		SendData(canBusSomeDataRequest,0x50,0x10);
		SendData(canBusSomeDataRequest,0x50,0x20);
		SendData(canBusSomeDataRequest,0x50,0x21);
		SendData(canBusSomeDataRequest,0x50,0x22);
		SendData(canBusSomeDataRequest,0x50,0x30);
		SendData(canBusSomeDataRequest,0x50,0x31);
		SendData(canBusSomeDataRequest,0x50,0x32);
		SendData(canBusSomeDataRequest,0x50,0x40);
		SendData(canBusSomeDataRequest,0x50,0x41);
		SendData(canBusSomeDataRequest,0x50,0x42);
		SendData(canBusSomeDataRequest,0x50,0x50);
		SendData(canBusSomeDataRequest,0x50,0x51);
		SendData(canBusSomeDataRequest,0x50,0x52);
		SendData(canBusSomeDataRequest,0x50,0x60);
		SendData(canBusSomeDataRequest,0x50,0x61);

		SendData(canBusSomeDataRequest,0x63,0x00);
		SendData(canBusSomeDataRequest,0x63,0x10);
		SendData(canBusSomeDataRequest,0x63,0x11);
		SendData(canBusSomeDataRequest,0x63,0x20);
		SendData(canBusSomeDataRequest,0x63,0x21);
	}

	@Override
	public CanBaseData getCanbusData() {
		if (mCanbusData == null) {
			mCanbusData = new BNR_VW_MQB_Data();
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
		} else if (imageID == R.drawable.can_info) {
			canActivity.switchFragment(Bnr_VW_MQBGolf_InfoFragment.class.getName());

		}
	}

	private byte[] carinfoArr = null;
	private byte[] carinfoArr2 = null;
	private byte[] airArr = null;
	@Override
	public boolean ParseData(byte[] pData, int size) {
		Log.e(TAG,"ParseData pData[0] =="+pData[0] );
		switch (pData[0] & 0xFF) {
			case 0x20:
				if (!Util.checkDiff(pData, carinfoArr, pData[1], 2)) {
					return false;
				}
				ReadCarInfo(pData, size);
				carinfoArr = pData;
				break;
			case 0x2F:
				dealTheKey(pData);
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
			case 0x24:
				ReadDoorInfo(pData, size);
				break;
            case 0x25:
                ReadBackCarAssist(pData, size);
				mHandler.sendEmptyMessage(UPDATE_RADAR_UI);
                break;
            case 0x22:
            case 0x23:
                ReadRearFrontRadarInfo(pData, size);
                break;
            case 0x32:
            case 0x33:
                ReadLeftAndRightRadarInfo(pData, size);
                break;
			case 0x27:
				ReadOutDoorTemp(pData, size);
				break;
			case 0x29:
				readAngleInfo(pData[3], pData[2]);
				break;
			case (byte) 0x30:
				ReadVersionInfo(pData, size);
				break;
			case (byte) 0x40:
				ReadSettingInfo(pData, size);
				break;
			case 0x50:
				ReadCarDrivingInfo(pData, size);
				mCanbusData.setRefreshType(CanBaseData.CanDrivingData);
				NotifyUI(mCanbusData, 0x0c);
				break;
			case 0x60:
				mCanbusData.setRefreshType(CanBaseData.CanDrivingData);
				ReadTipInfo(pData, size);
				NotifyUI(mCanbusData, 0x0d);
				break;
			case 0x61:
				ReadReportInfo(pData, size);
				mCanbusData.setRefreshType(CanBaseData.CanDrivingData);
				NotifyUI(mCanbusData, 0x0e);
				break;
			case 0x62:
				ReadConunmInfo(pData, size);
				mCanbusData.setRefreshType(CanBaseData.CanDrivingData);
				NotifyUI(mCanbusData, 0x0f);
				break;
			case 0x63:
				ReadCarServiceInfo(pData, size);
				mCanbusData.setRefreshType(CanBaseData.CanDrivingData);
				NotifyUI(mCanbusData, VW_GOLF_TYPES.RefreshType_CarNumOther);
				break;
		}
		return false;
	}

	private void ReadCarDrivingInfo(byte[] pData, int size) {
		switch (pData[2]) {
			case 0x10: {
				if (mCanbusData.m_RangeUint != (byte) Util.getData(pData[3], 0, 0)
						|| mCanbusData.m_RangeXuHang != Util.MakeWord(pData[4],
						pData[5])) {
					mCanbusData.m_RangeUint = (byte) Util.getData(pData[3], 0, 0);
					mCanbusData.m_RangeXuHang = Util.MakeWord(pData[4], pData[5]);
				}
			}
			break;
			case 0x20: {
				if (mCanbusData.m_DistanceStartUint != (byte) Util.getData(
						pData[3], 0, 0)
						|| mCanbusData.m_DistanceStart != CALDRIVINGDistance(
						pData[4], pData[5], pData[6], pData[7])) {
					mCanbusData.m_DistanceStartUint = (byte) Util.getData(pData[3],
							0, 0);
					mCanbusData.m_DistanceStart = CALDRIVINGDistance(pData[4],
							pData[5], pData[6], pData[7]);
					if (AdjustNums(mCanbusData.m_DistanceStart) == 7) {
						mCanbusData.m_DistanceStart /= 10;
					} else if (AdjustNums(mCanbusData.m_DistanceStart) == 8) {
						mCanbusData.m_DistanceStart /= 100;
					} else if (AdjustNums(mCanbusData.m_DistanceStart) == 9) {
						mCanbusData.m_DistanceStart /= 1000;
					} else if (AdjustNums(mCanbusData.m_DistanceStart) == 10) {
						mCanbusData.m_DistanceStart /= 10000;
					}

				}

			}
			break;
			case 0x21: {
				if (mCanbusData.m_DistanceRefuelUnit != (byte) Util.getData(
						pData[3], 0, 0)
						|| mCanbusData.m_DistanceRefuel != CALDRIVINGDistance(
						pData[4], pData[5], pData[6], pData[7])) {
					mCanbusData.m_DistanceRefuelUnit = (byte) Util.getData(
							pData[3], 0, 0);
					mCanbusData.m_DistanceRefuel = CALDRIVINGDistance(pData[4],
							pData[5], pData[6], pData[7]);
					if (AdjustNums(mCanbusData.m_DistanceRefuel) == 7) {
						mCanbusData.m_DistanceRefuel /= 10;
					} else if (AdjustNums(mCanbusData.m_DistanceRefuel) == 8) {
						mCanbusData.m_DistanceRefuel /= 100;
					} else if (AdjustNums(mCanbusData.m_DistanceRefuel) == 9) {
						mCanbusData.m_DistanceRefuel /= 1000;
					} else if (AdjustNums(mCanbusData.m_DistanceRefuel) == 10) {
						mCanbusData.m_DistanceRefuel /= 10000;
					}
				}

			}
			break;
			case 0x22: {
				if (mCanbusData.m_DistanceLongTermUnit != (byte) Util.getData(
						pData[3], 0, 0)
						|| mCanbusData.m_DistanceLongTerm != CALDRIVINGDistance(
						pData[4], pData[5], pData[6], pData[7])) {
					mCanbusData.m_DistanceLongTermUnit = (byte) Util.getData(
							pData[3], 0, 0);
					mCanbusData.m_DistanceLongTerm = CALDRIVINGDistance(pData[4],
							pData[5], pData[6], pData[7]);
					if (AdjustNums(mCanbusData.m_DistanceLongTerm) == 7) {
						mCanbusData.m_DistanceLongTerm /= 10;
					} else if (AdjustNums(mCanbusData.m_DistanceLongTerm) == 8) {
						mCanbusData.m_DistanceLongTerm /= 100;
					} else if (AdjustNums(mCanbusData.m_DistanceLongTerm) == 9) {
						mCanbusData.m_DistanceLongTerm /= 1000;
					} else if (AdjustNums(mCanbusData.m_DistanceLongTerm) == 10) {
						mCanbusData.m_DistanceLongTerm /= 10000;
					}
				}
			}
			break;
			case 0x30: {
				if (mCanbusData.m_AvgConsumStartUnit != (byte) Util.getData(
						pData[3], 0, 1)
						|| mCanbusData.m_AvgConsumStart != CalDrivingSpeedAndConsum(
						pData[4], pData[5])) {
					mCanbusData.m_AvgConsumStartUnit = (byte) Util.getData(
							pData[3], 0, 1);
					mCanbusData.m_AvgConsumStart = CalDrivingSpeedAndConsum(
							pData[4], pData[5]);
				}
			}
			break;
			case 0x31: {
				if (mCanbusData.m_AvgConsumRefulUnit != (byte) Util.getData(
						pData[3], 0, 1)
						|| mCanbusData.m_AvgConsumReful != CalDrivingSpeedAndConsum(
						pData[4], pData[5])) {
					mCanbusData.m_AvgConsumRefulUnit = (byte) Util.getData(
							pData[3], 0, 1);
					mCanbusData.m_AvgConsumReful = CalDrivingSpeedAndConsum(
							pData[4], pData[5]);
				}
			}
			break;
			case 0x32: {
				if (mCanbusData.m_AvgConsumLongUnit != (byte) Util.getData(
						pData[3], 0, 1)
						|| mCanbusData.m_AvgConsumLong != CalDrivingSpeedAndConsum(
						pData[4], pData[5])) {
					mCanbusData.m_AvgConsumLongUnit = (byte) Util.getData(pData[3],
							0, 1);
					mCanbusData.m_AvgConsumLong = CalDrivingSpeedAndConsum(
							pData[4], pData[5]);
				}
			}
			break;
			case 0x40: {
				if (mCanbusData.m_AvgSpeedStartUnit != (byte) Util.getData(
						pData[3], 0, 0)
						|| mCanbusData.m_AvgSpeedStart != CalDrivingSpeedAndConsum(
						pData[4], pData[5])) {
					mCanbusData.m_AvgSpeedStartUnit = (byte) Util.getData(pData[3],
							0, 0);
					mCanbusData.m_AvgSpeedStart = CalDrivingSpeedAndConsum(
							pData[4], pData[5]);
				}
			}
			break;
			case 0x41: {
				if (mCanbusData.m_AvgSpeedRefulUnit != (byte) Util.getData(
						pData[3], 0, 0)
						|| mCanbusData.m_AvgSpeedReful != CalDrivingSpeedAndConsum(
						pData[4], pData[5])) {
					mCanbusData.m_AvgSpeedRefulUnit = (byte) Util.getData(pData[3],
							0, 0);
					mCanbusData.m_AvgSpeedReful = CalDrivingSpeedAndConsum(
							pData[4], pData[5]);
				}
			}
			break;
			case 0x42: {
				if (mCanbusData.m_AvgSpeedLongUnit != (byte) Util.getData(pData[3],
						0, 0)
						|| mCanbusData.m_AvgSpeedLong != CalDrivingSpeedAndConsum(
						pData[4], pData[5])) {
					mCanbusData.m_AvgSpeedLongUnit = (byte) Util.getData(pData[3],
							0, 0);
					mCanbusData.m_AvgSpeedLong = CalDrivingSpeedAndConsum(pData[4],
							pData[5]);
				}
			}
			break;
			case 0x50: {
				if (mCanbusData.m_TravelTimeStart != CalDrivingTimes(pData[3],
						pData[4], pData[5])) {
					mCanbusData.m_TravelTimeStart = CalDrivingTimes(pData[3],
							pData[4], pData[5]);
				}
			}
			break;
			case 0x51: {
				if (mCanbusData.m_TravelTimeReful != CalDrivingTimes(pData[3],
						pData[4], pData[5])) {
					mCanbusData.m_TravelTimeReful = CalDrivingTimes(pData[3],
							pData[4], pData[5]);
				}
			}
			break;
			case 0x52: {
				if (mCanbusData.m_TravelTimeLong != CalDrivingTimes(pData[3],
						pData[4], pData[5])) {
					mCanbusData.m_TravelTimeLong = CalDrivingTimes(pData[3],
							pData[4], pData[5]);
				}
			}
			break;
			case 0x60: {
				if (mCanbusData.m_ConvConsumerUnit != (byte) Util.getData(pData[3],
						0, 0)
						|| mCanbusData.m_ConvConsumer != CalConvConsumer(pData[4],
						pData[5])) {
					mCanbusData.m_ConvConsumerUnit = (byte) Util.getData(pData[3],
							0, 0);
					mCanbusData.m_ConvConsumer = CalConvConsumer(pData[4], pData[5]);
				}
			}
			break;
			case 0x61: {
				if (mCanbusData.m_InstantConsumUnit != (byte) Util.getData(
						pData[3], 0, 0)
						|| mCanbusData.m_InstantConsum != CalDrivingSpeedAndConsum(
						pData[4], pData[5])) {
					mCanbusData.m_InstantConsumUnit = (byte) Util.getData(pData[3],
							0, 0);
					mCanbusData.m_InstantConsum = CalDrivingSpeedAndConsum(
							pData[4], pData[5]);
				}
			}
			break;
			default:
				break;
		}
	}

	private void ReadTipInfo(byte[] pData, int size) {
		mCanbusData.m_TotalTips = pData[2];
		mCanbusData.m_Tip1 = Util.get1byteToShort(pData[3]);
		mCanbusData.m_Tip2 = Util.get1byteToShort(pData[4]);
		mCanbusData.m_Tip3 = Util.get1byteToShort(pData[5]);
		mCanbusData.m_Tip4 = Util.get1byteToShort(pData[6]);
		mCanbusData.m_Tip5 = Util.get1byteToShort(pData[7]);
		mCanbusData.m_Tip6 = Util.get1byteToShort(pData[8]);
		mCanbusData.m_Start_Stop = (short) (Util .get1byteToShort(pData[9]));// by bli
		Log.d(TAG,"mCanbusData.m_Start_Stop=="+mCanbusData.m_Start_Stop
				+"mCanbusData.m_TotalTips="+mCanbusData.m_TotalTips);
	}

	private void ReadReportInfo(byte[] pData, int size) {
		mCanbusData.m_TotalReports = (short) Util.get2byteToInt(pData[3],pData[2]);
		switch (mCanbusData.m_TotalReports) {
			case 1:
				mCanbusData.m_Report1 = (short)Util.get2byteToInt(pData[5],pData[4]);
				break;
			case 2:
				mCanbusData.m_Report1 = (short)Util.get2byteToInt(pData[5],pData[4]);
				mCanbusData.m_Report2 = (short)Util.get2byteToInt(pData[7],pData[6]);
				break;
			case 3:
				mCanbusData.m_Report1 = (short)Util.get2byteToInt(pData[5],pData[4]);
				mCanbusData.m_Report2 = (short)Util.get2byteToInt(pData[7],pData[6]);
				mCanbusData.m_Report3 = (short)Util.get2byteToInt(pData[9],pData[8]);
				break;
			case 4:
				mCanbusData.m_Report1 = (short)Util.get2byteToInt(pData[5],pData[4]);
				mCanbusData.m_Report2 = (short)Util.get2byteToInt(pData[7],pData[6]);
				mCanbusData.m_Report3 = (short)Util.get2byteToInt(pData[9],pData[8]);
				mCanbusData.m_Report4 = (short)Util.get2byteToInt(pData[11],pData[10]);
				break;
			case 5:
				mCanbusData.m_Report1 = (short)Util.get2byteToInt(pData[5],pData[4]);
				mCanbusData.m_Report2 = (short)Util.get2byteToInt(pData[7],pData[6]);
				mCanbusData.m_Report3 = (short)Util.get2byteToInt(pData[9],pData[8]);
				mCanbusData.m_Report4 = (short)Util.get2byteToInt(pData[11],pData[10]);
				mCanbusData.m_Report5 = (short)Util.get2byteToInt(pData[13],pData[12]);
				break;
			case 6:
				mCanbusData.m_Report1 = (short)Util.get2byteToInt(pData[5],pData[4]);
				mCanbusData.m_Report2 = (short)Util.get2byteToInt(pData[7],pData[6]);
				mCanbusData.m_Report3 = (short)Util.get2byteToInt(pData[9],pData[8]);
				mCanbusData.m_Report4 = (short)Util.get2byteToInt(pData[11],pData[10]);
				mCanbusData.m_Report5 = (short)Util.get2byteToInt(pData[13],pData[12]);
				mCanbusData.m_Report6 = (short)Util.get2byteToInt(pData[15],pData[14]);
				break;
			case 7:
				mCanbusData.m_Report1 = (short)Util.get2byteToInt(pData[5],pData[4]);
				mCanbusData.m_Report2 = (short)Util.get2byteToInt(pData[7],pData[6]);
				mCanbusData.m_Report3 = (short)Util.get2byteToInt(pData[9],pData[8]);
				mCanbusData.m_Report4 = (short)Util.get2byteToInt(pData[11],pData[10]);
				mCanbusData.m_Report5 = (short)Util.get2byteToInt(pData[13],pData[12]);
				mCanbusData.m_Report6 = (short)Util.get2byteToInt(pData[15],pData[14]);
				mCanbusData.m_Report7 = (short)Util.get2byteToInt(pData[17],pData[16]);
				break;
			default:
				break;
		}
	}

	private void ReadConunmInfo(byte[] pData, int size) {
		mCanbusData.m_TotalInfo = pData[2];
		mCanbusData.m_ConvInfo1 = Util.get1byteToShort(pData[3]);
		mCanbusData.m_ConvInfo2 = Util.get1byteToShort(pData[4]);
		mCanbusData.m_ConvInfo3 = Util.get1byteToShort(pData[5]);
	}

	private void ReadCarServiceInfo(byte[] pData, int size) {
		switch (pData[2]) {
			case 0x00: {
				String isoString = null;
				try {
					isoString = new String(pData, "ISO-8859-1");
					Log.d(TAG,"ReadCarServiceInfo isoString=="+isoString);
				} catch (UnsupportedEncodingException e) {
					e.printStackTrace();
				}
				mCanbusData.m_CarNoInfo = isoString.substring(2);
			}
			break;
			case 0x10: {
				if (mCanbusData.m_VolInspecTionDaysUnit != (byte) Util.getData(
						pData[3], 0, 3)
						|| mCanbusData.m_VolInspecTionDays != CalConvConsumer(
						pData[4], pData[5])) {
					mCanbusData.m_VolInspecTionDaysUnit = (byte) Util.getData(
							pData[3], 0, 3);
					mCanbusData.m_VolInspecTionDays = CalConvConsumer(pData[4],
							pData[5]);
				}
			}
			break;
			case 0x11: {
				if (mCanbusData.m_VolInspecTionDisUnit != (byte) Util.getData(
						pData[3], 0, 3)
						|| mCanbusData.m_VolDisUnit != (byte) Util.getData(
						pData[3], 4, 7)
						|| mCanbusData.m_VolInspecDistance != CalConvService(
						pData[4], pData[5])) {

					mCanbusData.m_VolInspecTionDisUnit = (byte) Util.getData(
							pData[3], 0, 3);
					mCanbusData.m_VolDisUnit = (byte) Util.getData(pData[3], 4, 7);
					Log.i(TAG, "unit check mile " + mCanbusData.m_VolDisUnit);
					mCanbusData.m_VolInspecDistance = CalConvService(pData[4],
							pData[5]);
				}
			}
			break;
			case 0x20: {
				if (mCanbusData.m_ChangeSerDayUnit != (byte) Util.getData(pData[3],
						0, 3)
						|| mCanbusData.m_ChangeSerDay != CalConvConsumer(pData[4],
						pData[5])) {
					mCanbusData.m_ChangeSerDayUnit = (byte) Util.getData(pData[3],
							0, 3);
					mCanbusData.m_ChangeSerDay = CalConvConsumer(pData[4], pData[5]);
				}
			}
			break;
			case 0x21: {
				if (mCanbusData.m_ChangeSerDisUnit != (byte) Util.getData(pData[3],
						0, 3)
						|| mCanbusData.m_ChangeDisUnit != (byte) Util.getData(
						pData[3], 4, 7)
						|| mCanbusData.m_ChangeSerDis != CalConvService(pData[4],
						pData[5])) {

					mCanbusData.m_ChangeSerDisUnit = (byte) Util.getData(pData[3],
							0, 3);
					mCanbusData.m_ChangeDisUnit = (byte) Util.getData(pData[3], 4,
							7);
					Log.i(TAG, "unit check m_ChangeDisUnit " + mCanbusData.m_ChangeDisUnit);
					mCanbusData.m_ChangeSerDis = CalConvService(pData[4], pData[5]);
				}
			}
			break;
			default:
				break;
		}
	}

	private long CALDRIVINGDistance(byte x, byte y, byte z, byte m) {
		return Util.get4byteToInt(m, z, y, x);
	}

	private int CalDrivingSpeedAndConsum(byte x, byte y) {
		return ((Util.byteToInt(x) + (Util.byteToInt(y) * 256)));
	}

	private long CalDrivingTimes(byte x, byte y, byte z) {
		return Util.get3byteToInt(z, y, x);
	}

	private int CalConvConsumer(byte x, byte y) {
		return (Util.byteToInt(x) + (Util.byteToInt(y) * 256));
	}

	private int CalConvService(byte x, byte y) {
		return ((Util.byteToInt(x) + (Util.byteToInt(y) * 256)) * 100);
	}

	private byte AdjustNums(double bt) {
		byte len = 1;
		if (bt / 1000000000 >= 1) {
			len = 10;
		} else if (bt / 100000000 >= 1) {
			len = 9;
		} else if (bt / 10000000 >= 1) {
			len = 8;
		} else if (bt / 1000000 >= 1) {
			len = 7;
		} else if (bt / 100000 >= 1) {
			len = 6;
		} else if (bt / 10000 >= 1) {
			len = 5;
		} else if (bt / 1000 >= 1) {
			len = 4;
		} else if (bt / 100 >= 1) {
			len = 3;
		} else if (bt / 10 >= 1) {
			len = 2;
		} else if (bt / 1 >= 1) {
			len = 1;
		}
		return len;
	}
	/**
	 * @param pData
	 * @param size
	 */
	private void ReadOutDoorTemp(byte[] pData, int size) {
		byte m_UnitTemp = (byte) Util.getData(pData[2], 0, 0);
		short m_EnvirmentTempeture = (short) Util.MakeWord(pData[3],
				pData[4]);
		if (m_EnvirmentTempeture >= -580
				&& m_EnvirmentTempeture <= 1710) {
			if (m_UnitTemp == 0) {
				float ftemp = (float) (m_EnvirmentTempeture / 10.0);
				mCanbusData.outdoortemp = String.valueOf(ftemp)
						+ mServiceContext.getString(R.string.Centigrade);
			} else {
				mCanbusData.outdoortemp = String
						.valueOf((int) (m_EnvirmentTempeture / 10))
						+ mServiceContext.getString(R.string.Fahrenheit);
			}
		}
		mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mCanbusData, 0);
	}
	/////////////语言设置/////////////////
	ISettingItem item_language = new SettingItem();
	/////////////ESC系统/////////////////
	ISettingItem item_alive_state = new SettingItem();
	/////////////轮胎/////////////////
	ISettingItem item_speed_warn = new SettingItem();
	ISettingItem item_speed_unit = new SettingItem();
	ISettingItem item_speed_index = new SettingItem();
	/////////////驾驶辅助系统/////////////////
	ISettingItem item_lane_assist_sys = new SettingItem();
	ISettingItem item_drive_alert_sys = new SettingItem();
	ISettingItem item_blind_area_monitor = new SettingItem();
	ISettingItem item_pretect_sys = new SettingItem();
	/////////////驾驶辅助系统2/////////////////
    ISettingItem item_last_distance_select = new SettingItem();
    ISettingItem item_front_assist_sys = new SettingItem();
    ISettingItem item_front_pre_warn = new SettingItem();
    ISettingItem item_front_distance_warn = new SettingItem();
    ISettingItem item_acc_driver_prog = new SettingItem();
    ISettingItem item_last_acc_distance = new SettingItem();
    /////////////驻车和调车/////////////////
	ISettingItem item_auto_alive = new SettingItem();
	ISettingItem item_front_volume = new SettingItem();
	ISettingItem item_front_tune = new SettingItem();
	ISettingItem item_rear_volume = new SettingItem();
	ISettingItem item_rear_tune = new SettingItem();
	/////////////车灯/////////////////
	ISettingItem item_link_time = new SettingItem();
	ISettingItem item_auto_light = new SettingItem();
	ISettingItem item_change_road_light = new SettingItem();
	ISettingItem item_switch_lighting = new SettingItem();
	ISettingItem item_go_home = new SettingItem();
	ISettingItem item_out_home = new SettingItem();
	ISettingItem item_daytime_driving = new SettingItem();
	ISettingItem item_parking_brake = new SettingItem();
	/////////////车灯2/////////////////
	ISettingItem item_travel_mode = new SettingItem();
	ISettingItem item_big_light_distance = new SettingItem();
	ISettingItem item_door_light = new SettingItem();
	ISettingItem item_foot_light = new SettingItem();
	ISettingItem item_dymic_light = new SettingItem();
	ISettingItem item_dymic_move = new SettingItem();
	/////////////后视镜和刮水器/////////////////
	ISettingItem item_rear_mirror_ad = new SettingItem();
	ISettingItem item_rear_mirror_low = new SettingItem();
	ISettingItem item_rain_auto = new SettingItem();
	ISettingItem item_rear_rain = new SettingItem();
	ISettingItem item_stop_car = new SettingItem();
    /////////////打开和关闭/////////////////
    ISettingItem item_conv_open = new SettingItem();
    ISettingItem item_door_unlock = new SettingItem();
    ISettingItem item_auto_lock = new SettingItem();
    ISettingItem item_rear_cover = new SettingItem();
    /////////////多功能显示/////////////////
    ISettingItem item_current_consumption = new SettingItem();
    ISettingItem item_average_consumption = new SettingItem();
    ISettingItem item_convenience_consumers = new SettingItem();
    ISettingItem item_eco_tips = new SettingItem();
    ISettingItem item_travelling_time = new SettingItem();
    ISettingItem item_distance_travelled = new SettingItem();
    ISettingItem item_average_speed = new SettingItem();
    ISettingItem item_digital_speed_display = new SettingItem();
    ISettingItem item_speed_warning = new SettingItem();
    ISettingItem item_oil_temperature = new SettingItem();
    /////////////单位/////////////////
    ISettingItem item_distance = new SettingItem();
    ISettingItem item_speed = new SettingItem();
    ISettingItem item_temp = new SettingItem();
    ISettingItem item_volume = new SettingItem();
    ISettingItem item_consumption = new SettingItem();
    ISettingItem item_pressure = new SettingItem();
	/////////////氛围灯/////////////////
	ISettingItem item_top_light = new SettingItem();
	ISettingItem item_front_light = new SettingItem();
	ISettingItem item_color_light = new SettingItem();
	ISettingItem item_total_light= new SettingItem();
	/////////////座椅/////////////////
	ISettingItem item_seat = new SettingItem();
	/////////////座椅驱动/////////////////
	ISettingItem item_driver_mode = new SettingItem();
	ISettingItem item_driver_profile = new SettingItem();
	ISettingItem item_profile_engine = new SettingItem();
	ISettingItem item_profile_stearing = new SettingItem();
	ISettingItem item_profile_front = new SettingItem();
	ISettingItem item_profile_climate = new SettingItem();
	ISettingItem item_profile_acc = new SettingItem();
	/////////////恢复出厂设置/////////////////
	ISettingItem item_reset_driver = new SettingItem();
	ISettingItem item_reset_park = new SettingItem();
	ISettingItem item_reset_light = new SettingItem();
	ISettingItem item_reset_mirrors = new SettingItem();
	ISettingItem item_reset_open = new SettingItem();
	ISettingItem item_reset_dis = new SettingItem();
	ISettingItem item_reset_all = new SettingItem();
	/////////////倒车视频设置/////////////////
	ISettingItem item_revers_brightness = new SettingItem();
	ISettingItem item_revers_contrast = new SettingItem();
	ISettingItem item_revers_saturation = new SettingItem();

	ArrayList<ISettingItem> langList = new ArrayList<ISettingItem>();
	IMenuItem menuLang = new MenuItem();
    ArrayList<ISettingItem> escList = new ArrayList<ISettingItem>();
    IMenuItem menuEsc = new MenuItem();
    ArrayList<ISettingItem> tireList = new ArrayList<ISettingItem>();
    IMenuItem menuTire = new MenuItem();
    ArrayList<ISettingItem> assistList1 = new ArrayList<ISettingItem>();
    IMenuItem menuAssist1 = new MenuItem();
    ArrayList<ISettingItem> assistList2 = new ArrayList<ISettingItem>();
    IMenuItem menuAssist2 = new MenuItem();
    ArrayList<ISettingItem> carList = new ArrayList<ISettingItem>();
    IMenuItem menuCar = new MenuItem();
    ArrayList<ISettingItem> lightList1 = new ArrayList<ISettingItem>();
    IMenuItem menuLight1 = new MenuItem();
    ArrayList<ISettingItem> lightList2 = new ArrayList<ISettingItem>();
    IMenuItem menuLight2 = new MenuItem();
    ArrayList<ISettingItem> mirrorsList = new ArrayList<ISettingItem>();
    IMenuItem menuMirrors = new MenuItem();
    ArrayList<ISettingItem> onoffList = new ArrayList<ISettingItem>();
    IMenuItem menuOnoff = new MenuItem();
    ArrayList<ISettingItem> functionList = new ArrayList<ISettingItem>();
    IMenuItem menuFunction = new MenuItem();
    ArrayList<ISettingItem> unitList = new ArrayList<ISettingItem>();
    IMenuItem menuUnit = new MenuItem();
	ArrayList<ISettingItem> lightList = new ArrayList<ISettingItem>();
	IMenuItem menuLight = new MenuItem();
	ArrayList<ISettingItem> seatList = new ArrayList<ISettingItem>();
	IMenuItem menuSeat = new MenuItem();
	ArrayList<ISettingItem> driverList = new ArrayList<ISettingItem>();
	IMenuItem menuDriver = new MenuItem();
	ArrayList<ISettingItem> resetList = new ArrayList<ISettingItem>();
	IMenuItem menuReset = new MenuItem();
	ArrayList<ISettingItem> reversList = new ArrayList<ISettingItem>();
	IMenuItem menuRevers = new MenuItem();
	private void initSetting() {
		String language[][] = {
				{ getStr(R.string.German), getStr(R.string.bnr_lang_english_uk)
						,getStr(R.string.bnr_lang_english_us), getStr(R.string.French)
						,getStr(R.string.Italian), getStr(R.string.Spanish)
						,getStr(R.string.Portuguese), getStr(R.string.Polish)
						,getStr(R.string.Czech), getStr(R.string.Swedish), getStr(R.string.Dutch)
						,getStr(R.string.Russian), getStr(R.string.Turkish)
						,getStr(R.string.HDF1_CN), getStr(R.string.Norwegian)},
				{ "C6020000", "C6020001","C6020002","C6020003","C6020004","C6020005", "C6020006" , "C6020007"
						,"C6020008" ,"C602000B","C602000D","C6020010", "C6020016", "C6020017", "C602001D"} };

		String alive_state[][] = {
				{ getStr(R.string.close), getStr(R.string.open),getStr(R.string.bnr_esc_sport)},
						{"C6021000", "C6021001","C6021002"}};
		String speed_warn[][] = {
				{ getStr(R.string.close), getStr(R.string.open)},
				{"C6022000", "C6022001"}};
		String speed_unit[][] = {
				{ getStr(R.string.raise_hd_unit_km), getStr(R.string.raise_hd_unit_mph)},
				{"C6029100", "C6029101",}};
		String speed_index_km[][] = {
				{ getStr(R.string.raise_hd_unit_km), getStr(R.string.raise_hd_unit_mph)},
				{"", "",}};
		String speed_index_mp[][] = {
				{ getStr(R.string.raise_hd_unit_km), getStr(R.string.raise_hd_unit_mph)},
				{"", "",}};

		String lane_assist_sys[][] = {
				{ getStr(R.string.close), getStr(R.string.open)},
				{"C6023000", "C6023001",}};
		String drive_alert_sys[][] = {
				{ getStr(R.string.close), getStr(R.string.open)},
				{"C6023100", "C6023101",}};
		String blind_area_monitor[][] = {
				{ getStr(R.string.close), getStr(R.string.open)},
				{"C6023900", "C6023901",}};
		String pretect_sys[][] = {
				{ getStr(R.string.close), getStr(R.string.open)},
				{"C6023A00", "C6023A01",}};

		String acc_driver_prog[][] = {
				{ getStr(R.string.Standard), getStr(R.string.sports),getStr(R.string.economic)},
				{"C6023701", "C6023702","C6023703"}};
		String last_distance_select[][] = {
				{ getStr(R.string.close), getStr(R.string.open)},
				{"C6023200", "C6023201",}};
		String last_acc_distance[][] = {
				{ getStr(R.string.Minimum), getStr(R.string.Small),getStr(R.string.Medium),
						getStr(R.string.Big),getStr(R.string.maximum)},
				{"C6023800", "C6023801","C6023802", "C6023803","C6023804"}};
		String front_assist_sys[][] = {
				{ getStr(R.string.close), getStr(R.string.open)},
				{"C6023300", "C6023301",}};
		String front_pre_warn[][] = {
				{ getStr(R.string.close), getStr(R.string.open)},
				{"C6023400", "C6023401",}};
		String front_distance_warn[][] = {
				{ getStr(R.string.close), getStr(R.string.open)},
				{"C6023500", "C6023501",}};

		String auto_alive[][] = {
				{ getStr(R.string.close), getStr(R.string.open)},
				{"C6024000", "C6024001",}};
		String front_volume[][] = {
				{ getStr(R.string.RChery01), getStr(R.string.RChery02),getStr(R.string.RChery03)
						, getStr(R.string.RChery04), getStr(R.string.RChery05),getStr(R.string.RChery06)
						, getStr(R.string.RChery07), getStr(R.string.RChery08),getStr(R.string.RChery09)},
				{"C6024101", "C6024102","C6024103", "C6024104","C6024105","C6024106"
						,"C6024107", "C6024108","C6024109"}};
		String front_tune[][] = {
				{ getStr(R.string.RChery01), getStr(R.string.RChery02),getStr(R.string.RChery03)
						, getStr(R.string.RChery04), getStr(R.string.RChery05),getStr(R.string.RChery06)
						, getStr(R.string.RChery07), getStr(R.string.RChery08),getStr(R.string.RChery09)},
				{"C6024201","C6024202", "C6024203","C6024204","C6024205"
						,"C6024206", "C6024207","C6024208", "C6024209"}};
		String rear_volume[][] = {
				{ getStr(R.string.RChery01), getStr(R.string.RChery02),getStr(R.string.RChery03)
						, getStr(R.string.RChery04), getStr(R.string.RChery05),getStr(R.string.RChery06)
						, getStr(R.string.RChery07), getStr(R.string.RChery08),getStr(R.string.RChery09)},
				{"C6024301","C6024302", "C6024303","C6024304","C6024305"
						,"C6024306", "C6024307","C6024308", "C6024309"}};
		String rear_tune[][] = {
				{ getStr(R.string.RChery01), getStr(R.string.RChery02),getStr(R.string.RChery03)
						, getStr(R.string.RChery04), getStr(R.string.RChery05),getStr(R.string.RChery06)
						, getStr(R.string.RChery07), getStr(R.string.RChery08),getStr(R.string.RChery09)},
				{"C6024401","C6024402", "C6024403","C6024404","C6024405"
						,"C6024406", "C6024407","C6024408", "C6024409"}};

        String link_time[][] = {
                { getStr(R.string.Advance), getStr(R.string.Timely),getStr(R.string.Delayed)},
                {"C6025000", "C6025001","C6025002"}};
        String auto_light[][] = {
                { getStr(R.string.close), getStr(R.string.open)},
                {"C6025100", "C6025101",}};
        String change_road_light[][] = {
                { getStr(R.string.close), getStr(R.string.open)},
                {"C6025200", "C6025201",}};
        String switch_lighting[][] = {
                { getStr(R.string.bnr_percent0),getStr(R.string.bnr_percent10), getStr(R.string.bnr_percent20),getStr(R.string.bnr_percent30)
                        , getStr(R.string.bnr_percent40), getStr(R.string.bnr_percent50),getStr(R.string.bnr_percent60)
                        , getStr(R.string.bnr_percent70), getStr(R.string.bnr_percent80),getStr(R.string.bnr_percent90),getStr(R.string.bnr_percent100)},
                {"C6025300", "C602530A","C6025314", "C602531E","C6025328","C6025332","C602533C"
                        ,"C6025346", "C6025350","C602535A", "C6025364"}};
        String go_home[][] = {
                { getStr(R.string.hm_0s), getStr(R.string.hm_5s),getStr(R.string.hm_10s), getStr(R.string.hm_15s),
                        getStr(R.string.hm_20s), getStr(R.string.hm_25s),getStr(R.string.hm_30s),},
                {"C6025400", "C6025405","C602540A", "C602540F","C6025414", "C6025419","C602541E"}};
        String out_home[][] = {
                { getStr(R.string.hm_0s), getStr(R.string.hm_5s),getStr(R.string.hm_10s), getStr(R.string.hm_15s),
                        getStr(R.string.hm_20s), getStr(R.string.hm_25s),getStr(R.string.hm_30s),},
                {"C6025500", "C6025505","C602550A", "C602550F","C6025514", "C6025519","C602551E"}};
        String daytime_driving[][] = {
                { getStr(R.string.close), getStr(R.string.open)},
                {"C602C800", "C602C801",}};
        String parking_brake[][] = {
                { getStr(R.string.close), getStr(R.string.open)},
                {"C6024500", "C6024501",}};

        String travel_mode[][] = {
                { getStr(R.string.DrivingOnTheRight), getStr(R.string.DrivingOnTheLeft)},
                {"C6025600", "C6025601",}};
        String big_light_distance[][] = {
                { getStr(R.string.Peugeot_data_0), getStr(R.string.Peugeot_data_1),getStr(R.string.Peugeot_data_2)
                , getStr(R.string.Peugeot_data_3),getStr(R.string.Peugeot_data_4), getStr(R.string.Peugeot_data_5), getStr(R.string.Peugeot_data_6)},
                {"C6025F00", "C6025F01","C6025F02", "C6025F03","C6025F04", "C6025F05","C6025F06","C6025F07"}};
        String door_light[][] = {
                { getStr(R.string.bnr_percent0),getStr(R.string.bnr_percent10), getStr(R.string.bnr_percent20),getStr(R.string.bnr_percent30)
                        , getStr(R.string.bnr_percent40), getStr(R.string.bnr_percent50),getStr(R.string.bnr_percent60)
                        , getStr(R.string.bnr_percent70), getStr(R.string.bnr_percent80),getStr(R.string.bnr_percent90),getStr(R.string.bnr_percent100)},
                {"C6025700", "C602570A","C6025714", "C602571E","C6025728","C6025732","C602573C"
                        ,"C6025746", "C6025750","C602575A", "C6025764"}};
        String foot_light[][] = {
                { getStr(R.string.bnr_percent0),getStr(R.string.bnr_percent10), getStr(R.string.bnr_percent20),getStr(R.string.bnr_percent30)
                        , getStr(R.string.bnr_percent40), getStr(R.string.bnr_percent50),getStr(R.string.bnr_percent60)
                        , getStr(R.string.bnr_percent70), getStr(R.string.bnr_percent80),getStr(R.string.bnr_percent90),getStr(R.string.bnr_percent100)},
                {"C6025800", "C602580A","C6025814", "C602581E","C6025828","C6025832","C602583C"
                        ,"C6025846", "C6025850","C602585A", "C6025864"}};
        String dymic_light[][] = {
                { getStr(R.string.close), getStr(R.string.open)},
                {"C6025A00", "C6025A01",}};
        String dymic_move[][] = {
                { getStr(R.string.close), getStr(R.string.open)},
                {"C6025900", "C6025901",}};

        String rear_mirror_ad[][] = {
                { getStr(R.string.close), getStr(R.string.open)},
                {"C6026000", "C6026001",}};
        String rear_mirror_low[][] = {
                { getStr(R.string.close), getStr(R.string.open)},
                {"C6026100", "C6026101",}};
        String rain_auto[][] = {
                { getStr(R.string.close), getStr(R.string.open)},
                {"C6026200", "C6026201",}};
        String rear_rain[][] = {
                { getStr(R.string.close), getStr(R.string.open)},
                {"C6026300", "C6026301",}};
        String stop_car[][] = {
                { getStr(R.string.close), getStr(R.string.open)},
                {"C6026400", "C6026401",}};

        String conv_open[][] = {
                { getStr(R.string.close), getStr(R.string.DriverSideWindow), getStr(R.string.AllWindows)},
                {"C6027000", "C6027001","C6027002"}};
        String door_unlock[][] = {
                { getStr(R.string.VehicleSide), getStr(R.string.OneDoor), getStr(R.string.AllDoor)},
                {"C6027100", "C6027101","C6027102"}};
        String auto_lock[][] = {
                { getStr(R.string.close), getStr(R.string.open)},
                {"C6027200", "C6027201",}};
        String rear_cover[][] = {
                { getStr(R.string.close), getStr(R.string.open)},
                {"C6027300", "C6027301",}};

        String current_consumption[][] = {
                { getStr(R.string.close), getStr(R.string.open)},
                {"C6028000", "C6028001",}};
        String average_consumption[][] = {
                { getStr(R.string.close), getStr(R.string.open)},
                {"C6028100", "C6028101",}};
        String convenience_consumers[][] = {
                { getStr(R.string.close), getStr(R.string.open)},
                {"C6028200", "C6028201",}};
        String eco_tips[][] = {
                { getStr(R.string.close), getStr(R.string.open)},
                {"C6028300", "C6028301",}};
        String travelling_time[][] = {
                { getStr(R.string.close), getStr(R.string.open)},
                {"C6028400", "C6028401",}};
        String distance_travelled[][] = {
                { getStr(R.string.close), getStr(R.string.open)},
                {"C6028500", "C6028501",}};
        String average_speed[][] = {
                { getStr(R.string.close), getStr(R.string.open)},
                {"C6028600", "C6028601",}};
        String digital_speed_display[][] = {
                { getStr(R.string.close), getStr(R.string.open)},
                {"C6028700", "C6028701",}};
        String speed_warning[][] = {
                { getStr(R.string.close), getStr(R.string.open)},
                {"C6028800", "C6028801",}};
        String oil_temperature[][] = {
                { getStr(R.string.close), getStr(R.string.open)},
                {"C6028900", "C6028901",}};

        String distance[][] = {
                { getStr(R.string.km), getStr(R.string.mile)},
                {"C6029000", "C6029001",}};
        String speed[][] = {
                { getStr(R.string.raise_hd_unit_km), getStr(R.string.raise_hd_unit_mph)},
                {"C6029100", "C6029101",}};
        String temperature[][] = {
                { getStr(R.string.Centigrade), getStr(R.string.Fahrenheit)},
                {"C6029200", "C6029201",}};
        String volume[][] = {
                { getStr(R.string.L), getStr(R.string.galUK), getStr(R.string.galUS)},
                {"C6029300", "C6029301","C6029302"}};
        String consumption[][] = {
                { getStr(R.string.mpgUK), getStr(R.string.L100km)
                ,getStr(R.string.mpgUS), getStr(R.string.kmL)},
                {"C6029400", "C6029401","C6029402", "C6029403"}};
        String pressure[][] = {
                { getStr(R.string.bar), getStr(R.string.psi), getStr(R.string.kPa)},
                {"C6029500", "C6029501","C6029502"}};

		String top_light[][] = {
				{ getStr(R.string.bnr_percent0),getStr(R.string.bnr_percent10), getStr(R.string.bnr_percent20),getStr(R.string.bnr_percent30)
						, getStr(R.string.bnr_percent40), getStr(R.string.bnr_percent50),getStr(R.string.bnr_percent60)
						, getStr(R.string.bnr_percent70), getStr(R.string.bnr_percent80),getStr(R.string.bnr_percent90),getStr(R.string.bnr_percent100)},
				{"C6025B00", "C6025B0A","C6025B14", "C6025B1E","C6025B28","C6025B32","C6025B3C"
						,"C6025B46", "C6025B50","C6025B5A", "C6025B64"}};
		String front_light[][] = {
				{ getStr(R.string.bnr_percent0),getStr(R.string.bnr_percent10), getStr(R.string.bnr_percent20),getStr(R.string.bnr_percent30)
						, getStr(R.string.bnr_percent40), getStr(R.string.bnr_percent50),getStr(R.string.bnr_percent60)
						, getStr(R.string.bnr_percent70), getStr(R.string.bnr_percent80),getStr(R.string.bnr_percent90),getStr(R.string.bnr_percent100)},
				{"C6025C00", "C6025C0A","C6025C14", "C6025C1E","C6025C28","C6025C32","C6025C3C"
						,"C6025C46", "C6025C50","C6025C5A", "C6025C64"}};
		String color_light[][] = {
				{ getStr(R.string.HDF1_OFF),getStr(R.string.golf_white),
						getStr(R.string.golf_orange), getStr(R.string.golf_blue)},
				{"C6025E00", "C6025E01","C6025E02", "C6025E03"}};
		String total_light[][] = {
				{ getStr(R.string.bnr_percent0),getStr(R.string.bnr_percent10), getStr(R.string.bnr_percent20),getStr(R.string.bnr_percent30)
						, getStr(R.string.bnr_percent40), getStr(R.string.bnr_percent50),getStr(R.string.bnr_percent60)
						, getStr(R.string.bnr_percent70), getStr(R.string.bnr_percent80),getStr(R.string.bnr_percent90),getStr(R.string.bnr_percent100)},
				{"C6025D00", "C6025D0A","C6025D14", "C6025D1E","C6025D28","C6025D32","C6025D3C"
						,"C6025D46", "C6025D50","C6025D5A", "C6025D64"}};

		String seat[][] = {
				{ getStr(R.string.close), getStr(R.string.open)},
				{"C602CA00", "C602CA01",}};

		String driver_mode[][] = {
				{ getStr(R.string.bnr_release), getStr(R.string.bnr_press)},
				{"", "",}};
		String driver_profile[][] = {
				{ getStr(R.string.NormalMode), getStr(R.string.SportMode),
						getStr(R.string.ECOMode), getStr(R.string.IndivdualMode)},
				{"C602D000", "C602D001","C602D002", "C602D003"}};
		String profile_engine[][] = {
				{ getStr(R.string.NormalMode), getStr(R.string.SportMode),
						getStr(R.string.ECOMode)},
				{"C602D200", "C602D201","C602D202"}};
		String profile_stearing[][] = {
				{ getStr(R.string.NormalMode), getStr(R.string.SportMode)},
				{"C602D100", "C602D101"}};
		String profile_front[][] = {
				{ getStr(R.string.NormalMode), getStr(R.string.SportMode),
						getStr(R.string.ECOMode)},
				{"C602D500", "C602D501","C602D502"}};
		String profile_climate[][] = {
				{ getStr(R.string.NormalMode), getStr(R.string.ECOMode)},
				{"C602D300", "C602D301"}};
		String profile_acc[][] = {
				{ getStr(R.string.NormalMode), getStr(R.string.SportMode),
						getStr(R.string.ECOMode)},
				{"C602D600", "C602D601","C602D602"}};

		String reset_driver[][] = {
				{""},{ "C602C101"}};
		String reset_park[][] = {
				{""},{ "C602C201"}};
		String reset_light[][] = {
				{""},{ "C602C301"}};
		String reset_mirrors[][] = {
				{""},{ "C602C401"}};
		String reset_open[][] = {
				{""},{ "C602C501"}};
		String reset_dis[][] = {
				{""},{ "C602C601"}};
		String reset_all[][] = {
				{""},{ "C602C701"}};

		item_language.setItemTitle(getStr(R.string.E_LAUNGE_SET));
        item_language.setItemDialogStr(language);
		langList.clear();
        langList = addToSettingItem(langList, item_language);
		menuLang.setMenuTitle(getStr(R.string.djgm_Language));
        menuLang.setSettingItem(langList);

        item_alive_state.setItemTitle(getStr(R.string.Activation));
        item_alive_state.setItemDialogStr(alive_state);
        escList.clear();
        escList = addToSettingItem(escList, item_alive_state);
        menuEsc.setMenuTitle(getStr(R.string.ESCSystem));
        menuEsc.setSettingItem(escList);

        item_speed_warn.setItemTitle(getStr(R.string.SpeedWarning));
        item_speed_warn.setItemDialogStr(speed_warn);
        item_speed_unit.setItemTitle(getStr(R.string.SpeedUnit));
        item_speed_unit.setItemDialogStr(speed_unit);
		item_speed_unit.setItemType(MyContants.SETTING_NO_DIALOG);
		Object speed_index[][] =
				{{R.string.space}
						, {"C60221"}};
		item_speed_index.setItemDialogObject(speed_index);
		item_speed_index.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
		item_speed_index.setItemTitleRid(R.string.UnitSpeed);
		if(item_speed_unit.getItemIndex() == 0) {
			item_speed_index.setItemIndexMax(240);
			item_speed_index.setItemIndexMin(30);
			item_speed_index.setItemIndexSetup(10);
		}else {
			item_speed_index.setItemIndexMax(150);
			item_speed_index.setItemIndexMin(20);
			item_speed_index.setItemIndexSetup(5);
		}
        tireList.clear();
        tireList = addToSettingItem(tireList, item_speed_warn);
        tireList = addToSettingItem(tireList, item_speed_unit);
		tireList = addToSettingItem(tireList, item_speed_index);
		menuTire.setMenuTitle(getStr(R.string.bnr_tire));
		menuTire.setSettingItem(tireList);

        item_lane_assist_sys.setItemTitle(getStr(R.string.hw_bk_road_keep_assist));
        item_lane_assist_sys.setItemDialogStr(lane_assist_sys);
        item_drive_alert_sys.setItemTitle(getStr(R.string.hw_bk_tired_check));
        item_drive_alert_sys.setItemDialogStr(drive_alert_sys);
        item_blind_area_monitor.setItemTitle(getStr(R.string.BlindAreaMonitoring));
        item_blind_area_monitor.setItemDialogStr(blind_area_monitor);
        item_pretect_sys.setItemTitle(getStr(R.string.ProactiveOccupationprotection));
        item_pretect_sys.setItemDialogStr(pretect_sys);
        assistList1.clear();
        assistList1 = addToSettingItem(assistList1, item_lane_assist_sys);
        assistList1 = addToSettingItem(assistList1, item_drive_alert_sys);
        assistList1 = addToSettingItem(assistList1, item_blind_area_monitor);
        assistList1 = addToSettingItem(assistList1, item_pretect_sys);
        menuAssist1.setMenuTitle(getStr(R.string.bnr_diver_assist_sys1));
        menuAssist1.setSettingItem(assistList1);

        item_last_distance_select.setItemTitle(getStr(R.string.AcConSysSelDis));
        item_last_distance_select.setItemDialogStr(last_distance_select);
        item_front_assist_sys.setItemTitle(getStr(R.string.FontAssSys));
        item_front_assist_sys.setItemDialogStr(front_assist_sys);
        item_front_pre_warn.setItemTitle(getStr(R.string.FrontAssWarn));
        item_front_pre_warn.setItemDialogStr(front_pre_warn);
        item_front_distance_warn.setItemTitle(getStr(R.string.DisplayDistanceAlarm));
        item_front_distance_warn.setItemDialogStr(front_distance_warn);
        item_acc_driver_prog.setItemTitle(getStr(R.string.AcConSysPro));
        item_acc_driver_prog.setItemDialogStr(acc_driver_prog);
        item_last_acc_distance.setItemTitle(getStr(R.string.AcConSysDis));
		item_last_acc_distance.setItemDialogStr(last_acc_distance);
		assistList2.clear();
		assistList2 = addToSettingItem(assistList2, item_acc_driver_prog);
		assistList2 = addToSettingItem(assistList2, item_last_distance_select);
		assistList2 = addToSettingItem(assistList2, item_last_acc_distance);
		assistList2 = addToSettingItem(assistList2, item_front_assist_sys);
		assistList2 = addToSettingItem(assistList2, item_front_pre_warn);
		assistList2 = addToSettingItem(assistList2, item_front_distance_warn);
        menuAssist2.setMenuTitle(getStr(R.string.bnr_diver_assist_sys2));
        menuAssist2.setSettingItem(assistList2);

        item_auto_alive.setItemTitle(getStr(R.string.hw_haval_auto));
        item_auto_alive.setItemDialogStr(auto_alive);
        item_front_volume.setItemTitle(getStr(R.string.FrontVol));
        item_front_volume.setItemDialogStr(front_volume);
        item_front_tune.setItemTitle(getStr(R.string.FrontToneSet));
        item_front_tune.setItemDialogStr(front_tune);
        item_rear_volume.setItemTitle(getStr(R.string.RearVol));
        item_rear_volume.setItemDialogStr(rear_volume);
        item_rear_tune.setItemTitle(getStr(R.string.RearToneSet));
        item_rear_tune.setItemDialogStr(rear_tune);
        carList.clear();
        carList = addToSettingItem(carList, item_auto_alive);
        carList = addToSettingItem(carList, item_front_volume);
        carList = addToSettingItem(carList, item_front_tune);
        carList = addToSettingItem(carList, item_rear_volume);
        carList = addToSettingItem(carList, item_rear_tune);
        menuCar.setMenuTitle(getStr(R.string.InTheCarAndShunting));
        menuCar.setSettingItem(carList);

        item_link_time.setItemTitle(getStr(R.string.bnr_link_time));
        item_link_time.setItemDialogStr(link_time);
        item_auto_light.setItemTitle(getStr(R.string.AutoHeadLight));
        item_auto_light.setItemDialogStr(auto_light);
        item_change_road_light.setItemTitle(getStr(R.string.LaneChangeLight));
        item_change_road_light.setItemDialogStr(change_road_light);
        item_switch_lighting.setItemTitle(getStr(R.string.InstrumentLight));
        item_switch_lighting.setItemDialogStr(switch_lighting);
        item_go_home.setItemTitle(getStr(R.string.ComeHomeFun));
        item_go_home.setItemDialogStr(go_home);
        item_out_home.setItemTitle(getStr(R.string.LeaveHomeFun));
        item_out_home.setItemDialogStr(out_home);
        item_daytime_driving.setItemTitle(getStr(R.string.daytime_driving_light));
        item_daytime_driving.setItemDialogStr(daytime_driving);
        item_parking_brake.setItemTitle(getStr(R.string.parkingBrake));
        item_parking_brake.setItemDialogStr(parking_brake);
        lightList1.clear();
        lightList1 = addToSettingItem(lightList1, item_link_time);
        lightList1 = addToSettingItem(lightList1, item_auto_light);
        lightList1 = addToSettingItem(lightList1, item_change_road_light);
        lightList1 = addToSettingItem(lightList1, item_switch_lighting);
        lightList1 = addToSettingItem(lightList1, item_go_home);
        lightList1 = addToSettingItem(lightList1, item_out_home);
        lightList1 = addToSettingItem(lightList1, item_daytime_driving);
        lightList1 = addToSettingItem(lightList1, item_parking_brake);
        menuLight1.setMenuTitle(getStr(R.string.bnr_car_light1));
        menuLight1.setSettingItem(lightList1);

        item_travel_mode.setItemTitle(getStr(R.string.TravelMode));
        item_travel_mode.setItemDialogStr(travel_mode);
        item_big_light_distance.setItemTitle(getStr(R.string.golf_HeadlampIlluminationDistance));
        item_big_light_distance.setItemDialogStr(big_light_distance);
        item_door_light.setItemTitle(getStr(R.string.DoorEnvLight));
        item_door_light.setItemDialogStr(door_light);
        item_foot_light.setItemTitle(getStr(R.string.FootEnvLight));
        item_foot_light.setItemDialogStr(foot_light);
        item_dymic_light.setItemTitle(getStr(R.string.Dynamiclightauxiliary));
        item_dymic_light.setItemDialogStr(dymic_light);
        item_dymic_move.setItemTitle(getStr(R.string.Dynamicheadlightfollowup));
        item_dymic_move.setItemDialogStr(dymic_move);
        lightList2.clear();
        lightList2 = addToSettingItem(lightList2, item_travel_mode);
        lightList2 = addToSettingItem(lightList2, item_big_light_distance);
        lightList2 = addToSettingItem(lightList2, item_door_light);
        lightList2 = addToSettingItem(lightList2, item_foot_light);
        lightList2 = addToSettingItem(lightList2, item_dymic_light);
        lightList2 = addToSettingItem(lightList2, item_dymic_move);
        menuLight2.setMenuTitle(getStr(R.string.bnr_car_light2));
        menuLight2.setSettingItem(lightList2);

        item_rear_mirror_ad.setItemTitle(getStr(R.string.SynAdjust));
        item_rear_mirror_ad.setItemDialogStr(rear_mirror_ad);
        item_rear_mirror_low.setItemTitle(getStr(R.string.Lowerrever));
        item_rear_mirror_low.setItemDialogStr(rear_mirror_low);
        item_rain_auto.setItemTitle(getStr(R.string.AutoWiping));
        item_rain_auto.setItemDialogStr(rain_auto);
        item_rear_rain.setItemTitle(getStr(R.string.RearWindowWip));
        item_rear_rain.setItemDialogStr(rear_rain);
        item_stop_car.setItemTitle(getStr(R.string.Incarrearviewmirrorinsidethefold));
        item_stop_car.setItemDialogStr(stop_car);
        mirrorsList.clear();
        mirrorsList = addToSettingItem(mirrorsList, item_rear_mirror_ad);
        mirrorsList = addToSettingItem(mirrorsList, item_rear_mirror_low);
        mirrorsList = addToSettingItem(mirrorsList, item_rain_auto);
        mirrorsList = addToSettingItem(mirrorsList, item_rear_rain);
        mirrorsList = addToSettingItem(mirrorsList, item_stop_car);
        menuMirrors.setMenuTitle(getStr(R.string.MirrWipReversed));
        menuMirrors.setSettingItem(mirrorsList);

        item_conv_open.setItemTitle(getStr(R.string.ConvOpen));
        item_conv_open.setItemDialogStr(conv_open);
        item_door_unlock.setItemTitle(getStr(R.string.DoorUnlock));
        item_door_unlock.setItemDialogStr(door_unlock);
        item_auto_lock.setItemTitle(getStr(R.string.AutoLock));
        item_auto_lock.setItemDialogStr(auto_lock);
        item_rear_cover.setItemTitle(getStr(R.string.InductiveTrunk));
        item_rear_cover.setItemDialogStr(rear_cover);
        onoffList.clear();
        onoffList = addToSettingItem(onoffList, item_conv_open);
        onoffList = addToSettingItem(onoffList, item_door_unlock);
        onoffList = addToSettingItem(onoffList, item_auto_lock);
        onoffList = addToSettingItem(onoffList, item_rear_cover);
        menuOnoff.setMenuTitle(getStr(R.string.bnr_onoff_switch));
        menuOnoff.setSettingItem(onoffList);

        item_current_consumption.setItemTitle(getStr(R.string.CurConsum));
        item_current_consumption.setItemDialogStr(current_consumption);
        item_average_consumption.setItemTitle(getStr(R.string.AverConsum));
        item_average_consumption.setItemDialogStr(average_consumption);
        item_convenience_consumers.setItemTitle(getStr(R.string.CovenienceConsum));
        item_convenience_consumers.setItemDialogStr(convenience_consumers);
        item_eco_tips.setItemTitle(getStr(R.string.EcoTips));
        item_eco_tips.setItemDialogStr(eco_tips);
        item_travelling_time.setItemTitle(getStr(R.string.TravelTime));
        item_travelling_time.setItemDialogStr(travelling_time);
        item_distance_travelled.setItemTitle(getStr(R.string.Distance));
        item_distance_travelled.setItemDialogStr(distance_travelled);
        item_average_speed.setItemTitle(getStr(R.string.AverSpeed));
        item_average_speed.setItemDialogStr(average_speed);
        item_digital_speed_display.setItemTitle(getStr(R.string.DigSpeedDisPlay));
        item_digital_speed_display.setItemDialogStr(digital_speed_display);
        item_speed_warning.setItemTitle(getStr(R.string.SpeedWarningDisplay));
        item_speed_warning.setItemDialogStr(speed_warning);
        item_oil_temperature.setItemTitle(getStr(R.string.OilTempeture));
        item_oil_temperature.setItemDialogStr(oil_temperature);
        functionList.clear();
        functionList = addToSettingItem(functionList, item_current_consumption);
        functionList = addToSettingItem(functionList, item_average_consumption);
        functionList = addToSettingItem(functionList, item_convenience_consumers);
        functionList = addToSettingItem(functionList, item_eco_tips);
        functionList = addToSettingItem(functionList, item_travelling_time);
        functionList = addToSettingItem(functionList, item_distance_travelled);
        functionList = addToSettingItem(functionList, item_average_speed);
        functionList = addToSettingItem(functionList, item_digital_speed_display);
        functionList = addToSettingItem(functionList, item_speed_warning);
        functionList = addToSettingItem(functionList, item_oil_temperature);
        menuFunction.setMenuTitle(getStr(R.string.MultifunctionalDisplay));
        menuFunction.setSettingItem(functionList);

        item_distance.setItemTitle(getStr(R.string.bnr_jp_trip));
        item_distance.setItemDialogStr(distance);
        item_speed.setItemTitle(getStr(R.string.bnr_ford_speed));
        item_speed.setItemDialogStr(speed);
        item_temp.setItemTitle(getStr(R.string.bnr_jp_temp));
        item_temp.setItemDialogStr(temperature);
        item_volume.setItemTitle(getStr(R.string.UnitVolm));
        item_volume.setItemDialogStr(volume);
        item_consumption.setItemTitle(getStr(R.string.UnitConsum));
        item_consumption.setItemDialogStr(consumption);
        item_pressure.setItemTitle(getStr(R.string.UnitPress));
        item_pressure.setItemDialogStr(pressure);
        unitList.clear();
        unitList = addToSettingItem(unitList, item_distance);
        unitList = addToSettingItem(unitList, item_speed);
        unitList = addToSettingItem(unitList, item_temp);
        unitList = addToSettingItem(unitList, item_volume);
        unitList = addToSettingItem(unitList, item_speed);
        unitList = addToSettingItem(unitList, item_consumption);
        unitList = addToSettingItem(unitList, item_pressure);
        menuUnit.setMenuTitle(getStr(R.string.bnr_jp_unit));
        menuUnit.setSettingItem(unitList);

		item_top_light.setItemTitle(getStr(R.string.bnr_roof_light));
		item_top_light.setItemDialogStr(top_light);
		item_front_light.setItemTitle(getStr(R.string.bnr_front_light));
		item_front_light.setItemDialogStr(front_light);
		item_color_light.setItemTitle(getStr(R.string.bnr_color_light));
		item_color_light.setItemDialogStr(color_light);
		item_total_light.setItemTitle(getStr(R.string.bnr_total_light));
		item_total_light.setItemDialogStr(total_light);
		lightList.clear();
		lightList = addToSettingItem(lightList, item_top_light);
		lightList = addToSettingItem(lightList, item_front_light);
		lightList = addToSettingItem(lightList, item_color_light);
		lightList = addToSettingItem(lightList, item_total_light);
		menuLight.setMenuTitle(getStr(R.string.Environment_lighting));
		menuLight.setSettingItem(lightList);

		item_seat.setItemTitle(getStr(R.string.SeatKeyMatching));
		item_seat.setItemDialogStr(seat);
		seatList.clear();
		seatList = addToSettingItem(seatList, item_seat);
		menuSeat.setMenuTitle(getStr(R.string.hw_gm_chair));
		menuSeat.setSettingItem(seatList);

		item_driver_mode.setItemTitle(getStr(R.string.bnr_btn_mode));
		item_driver_mode.setItemDialogStr(driver_mode);
		item_driver_mode.setItemType(MyContants.SETTING_NO_DIALOG);
		item_driver_profile.setItemTitle(getStr(R.string.bnr_profile_infor));
		item_driver_profile.setItemDialogStr(driver_profile);
		item_profile_engine.setItemTitle(getStr(R.string.bnr_profile_engine));
		item_profile_engine.setItemDialogStr(profile_engine);
		item_profile_stearing.setItemTitle(getStr(R.string.bnr_profile_stearing));
		item_profile_stearing.setItemDialogStr(profile_stearing);
		item_profile_front.setItemTitle(getStr(R.string.bnr_profile_front));
		item_profile_front.setItemDialogStr(profile_front);
		item_profile_climate.setItemTitle(getStr(R.string.bnr_profile_climate));
		item_profile_climate.setItemDialogStr(profile_climate);
		item_profile_acc.setItemTitle(getStr(R.string.bnr_profile_acc));
		item_profile_acc.setItemDialogStr(profile_acc);
		driverList.clear();
		driverList = addToSettingItem(driverList, item_driver_mode);
		driverList = addToSettingItem(driverList, item_driver_profile);
		driverList = addToSettingItem(driverList, item_profile_engine);
		driverList = addToSettingItem(driverList, item_profile_stearing);
		driverList = addToSettingItem(driverList, item_profile_front);
		driverList = addToSettingItem(driverList, item_profile_climate);
		driverList = addToSettingItem(driverList, item_profile_acc);
		menuDriver.setMenuTitle(getStr(R.string.bnr_seat_driver));
		menuDriver.setSettingItem(driverList);

		item_reset_driver.setItemTitle(getStr(R.string.DriverAssistance));
		item_reset_driver.setItemDialogStr(reset_driver);
		item_reset_driver.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		item_reset_park.setItemTitle(getStr(R.string.InTheCarAndShunting));
		item_reset_park.setItemDialogStr(reset_park);
		item_reset_park.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		item_reset_light.setItemTitle(getStr(R.string.AutomativeLighting));
		item_reset_light.setItemDialogStr(reset_light);
		item_reset_light.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		item_reset_mirrors.setItemTitle(getStr(R.string.MirrWipReversed));
		item_reset_mirrors.setItemDialogStr(reset_mirrors);
		item_reset_mirrors.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		item_reset_open.setItemTitle(getStr(R.string.bnr_onoff_switch));
		item_reset_open.setItemDialogStr(reset_open);
		item_reset_open.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		item_reset_dis.setItemTitle(getStr(R.string.MultifunctionalDisplay));
		item_reset_dis.setItemDialogStr(reset_dis);
		item_reset_dis.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		item_reset_all.setItemTitle(getStr(R.string.bnr_reset_all_set));
		item_reset_all.setItemDialogStr(reset_all);
		item_reset_all.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		resetList.clear();
		resetList = addToSettingItem(resetList, item_reset_driver);
		resetList = addToSettingItem(resetList, item_reset_park);
		resetList = addToSettingItem(resetList, item_reset_light);
		resetList = addToSettingItem(resetList, item_reset_mirrors);
		resetList = addToSettingItem(resetList, item_reset_open);
		resetList = addToSettingItem(resetList, item_reset_dis);
		resetList = addToSettingItem(resetList, item_reset_all);
		menuReset.setMenuTitle(getStr(R.string.factory_reset));
		menuReset.setSettingItem(resetList);

		Object revers_bri[][] = {
				{R.string.space}, {"C60247"}};
		item_revers_brightness.setItemDialogObject(revers_bri);
		item_revers_brightness.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
		item_revers_brightness.setItemTitleRid(R.string.raise_hd_backlight_brightness);
		item_revers_brightness.setItemIndexMax(70);
		item_revers_brightness.setItemIndexMin(30);
		item_revers_brightness.setItemIndexSetup(1);
		Object revers_contrast[][] = {
				{R.string.space}, {"C60248"}};
		item_revers_contrast.setItemDialogObject(revers_contrast);
		item_revers_contrast.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
		item_revers_contrast.setItemTitleRid(R.string.raise_hd_backlight_contrast);
		item_revers_contrast.setItemIndexMax(70);
		item_revers_contrast.setItemIndexMin(30);
		item_revers_contrast.setItemIndexSetup(1);
		Object revers_saturation[][] = {
				{R.string.space}, {"C60249"}};
		item_revers_saturation.setItemDialogObject(revers_saturation);
		item_revers_saturation.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
		item_revers_saturation.setItemTitleRid(R.string.raise_hd_backlight_saturation);
		item_revers_saturation.setItemIndexMax(70);
		item_revers_saturation.setItemIndexMin(30);
		item_revers_saturation.setItemIndexSetup(1);
		reversList.clear();
		reversList = addToSettingItem(reversList, item_revers_brightness);
		reversList = addToSettingItem(reversList, item_revers_contrast);
		reversList = addToSettingItem(reversList, item_revers_saturation);
		menuRevers.setMenuTitle(getStr(R.string.bnr_reverse_set));
		menuRevers.setSettingItem(reversList);

		allMenu = addToMenu(allMenu, menuLang);
        allMenu = addToMenu(allMenu, menuEsc);
        allMenu = addToMenu(allMenu, menuTire);
        allMenu = addToMenu(allMenu, menuAssist1);
        allMenu = addToMenu(allMenu, menuAssist2);
        allMenu = addToMenu(allMenu, menuCar);
        allMenu = addToMenu(allMenu, menuLight1);
        allMenu = addToMenu(allMenu, menuLight2);
        allMenu = addToMenu(allMenu, menuMirrors);
        allMenu = addToMenu(allMenu, menuOnoff);
        allMenu = addToMenu(allMenu, menuFunction);
        allMenu = addToMenu(allMenu, menuUnit);
		allMenu = addToMenu(allMenu, menuLight);
		allMenu = addToMenu(allMenu, menuSeat);
		allMenu = addToMenu(allMenu, menuDriver);
		allMenu = addToMenu(allMenu, menuReset);
		allMenu = addToMenu(allMenu, menuRevers);
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadSettingInfo(byte[] pData, int size) {
	    int data = Util.get1byteToShort(pData[2]);
	    switch (data) {
            case 0x00:
            	if(pData[3] <= 8) {
					item_language.setItemIndex(pData[3]);
				}else if(pData[3] == 0x0B) {
					item_language.setItemIndex(9);
				}else if(pData[3] == 0x0D) {
					item_language.setItemIndex(10);
				}else if(pData[3] == 0x10) {
					item_language.setItemIndex(11);
				}else if(pData[3] == 0x16) {
					item_language.setItemIndex(12);
				}else if(pData[3] == 0x17) {
					item_language.setItemIndex(13);
				}else if(pData[3] == 0x1D) {
					item_language.setItemIndex(14);
				}
                break;
            case 0x10:
                item_alive_state.setItemIndex(Util.getData(pData[3],0,1));
                break;
             case 0x20:
                item_speed_warn.setItemIndex(Util.getData(pData[3],0,0));
                item_speed_unit.setItemIndex(Util.getData(pData[3],1,1));
                item_speed_index.setItemIndex(Util.get1byteToShort(pData[4]));
                if(Util.getData(pData[3],1,1) == 1) {
					item_speed_index.setUnit("mph");
				}else {
					item_speed_index.setUnit("Km/h");
				}
                break;
            case 0x30:
                item_lane_assist_sys.setItemIndex(Util.getData(pData[3],0,0));
                item_drive_alert_sys.setItemIndex(Util.getData(pData[3],1,1));
                item_blind_area_monitor.setItemIndex(Util.getData(pData[3],2,2));
                item_pretect_sys.setItemIndex(Util.getData(pData[3],3,3));
                break;
            case 0x31:
                item_last_distance_select.setItemIndex(Util.getData(pData[3],0,0));
                if(Util.getData(pData[3],0,0) == 0) {
					item_last_acc_distance.setVisible(true);
				}else {
					item_last_acc_distance.setVisible(false);
				}
                item_front_assist_sys.setItemIndex(Util.getData(pData[3],1,1));
				if(Util.getData(pData[3],1,1) == 1) {
					item_front_pre_warn.setVisible(true);
					item_front_distance_warn.setVisible(true);
				}else {
					item_front_pre_warn.setVisible(false);
					item_front_distance_warn.setVisible(false);
				}
                item_front_pre_warn.setItemIndex(Util.getData(pData[3],2,2));
                item_front_distance_warn.setItemIndex(Util.getData(pData[3],3,3));
                item_acc_driver_prog.setItemIndex(Util.getData(pData[4],0,3)-1);
                item_last_acc_distance.setItemIndex(Util.getData(pData[4],4,7));
                break;
            case 0x40:
                item_auto_alive.setItemIndex(Util.getData(pData[3],0,0));
                item_parking_brake.setItemIndex(Util.getData(pData[3],1,1));
                item_front_volume.setItemIndex(Util.getData(pData[4],0,3)-1);
                item_front_tune.setItemIndex(Util.getData(pData[4],4,7)-1);
                item_rear_volume.setItemIndex(Util.getData(pData[5],0,3)-1);
                item_rear_tune.setItemIndex(Util.getData(pData[5],4,7)-1);
                break;
            case 0x50:
                item_link_time.setItemIndex(Util.getData(pData[3],0,3));
                item_auto_light.setItemIndex(Util.getData(pData[3],4,4));
                item_change_road_light.setItemIndex(Util.getData(pData[3],5,5));
                item_switch_lighting.setItemIndex(pData[4]/10);
                item_go_home.setItemIndex(pData[5]/5);
                item_out_home.setItemIndex(pData[6]/5);
                item_daytime_driving.setItemIndex(Util.getData(pData[3],6,6));
                break;
            case 0x51:
                item_travel_mode.setItemIndex(Util.getData(pData[3],0,0));
                item_door_light.setItemIndex(pData[4]);
				item_big_light_distance.setItemIndex(Util.getData(pData[3],1,3));
				item_door_light.setItemIndex(pData[4]/10);
				item_foot_light.setItemIndex(pData[5]/10);
				item_dymic_light.setItemIndex(Util.getData(pData[6],1,1));
                item_dymic_move.setItemIndex(Util.getData(pData[6],0,0));
                break;
            case 0x60:
                item_rear_mirror_ad.setItemIndex(Util.getData(pData[3],0,0));
                item_rear_mirror_low.setItemIndex(Util.getData(pData[3],1,1));
                item_rain_auto.setItemIndex(Util.getData(pData[3],2,2));
                item_rear_rain.setItemIndex(Util.getData(pData[3],3,3));
                item_stop_car.setItemIndex(Util.getData(pData[4],0,0));
                break;
            case 0x70:
                item_conv_open.setItemIndex(Util.getData(pData[3],0,3));
                item_door_unlock.setItemIndex(Util.getData(pData[3],4,7));
                item_auto_lock.setItemIndex(Util.getData(pData[4],0,0));
                item_rear_cover.setItemIndex(Util.getData(pData[4],1,1));
                break;
            case 0x80:
                item_current_consumption.setItemIndex(Util.getData(pData[3],0,0));
                item_average_consumption.setItemIndex(Util.getData(pData[3],1,1));
                item_convenience_consumers.setItemIndex(Util.getData(pData[3],2,2));
                item_eco_tips.setItemIndex(Util.getData(pData[3],3,3));
                item_travelling_time.setItemIndex(Util.getData(pData[3],4,4));
                item_distance_travelled.setItemIndex(Util.getData(pData[3],5,5));
                item_average_speed.setItemIndex(Util.getData(pData[3],6,6));
                item_digital_speed_display.setItemIndex(Util.getData(pData[3],7,7));
                item_speed_warning.setItemIndex(Util.getData(pData[4],0,0));
                item_oil_temperature.setItemIndex(Util.getData(pData[4],1,1));
                break;
            case  0x90:
                item_distance.setItemIndex(Util.getData(pData[3],0,0));
                item_speed.setItemIndex(Util.getData(pData[3],1,1));
                item_temp.setItemIndex(Util.getData(pData[3],2,2));
                item_volume.setItemIndex(Util.getData(pData[3],4,7));
                item_consumption.setItemIndex(Util.getData(pData[4],0,3));
                item_pressure.setItemIndex(Util.getData(pData[4],4,7));
                break;
			case  0x52:
				item_top_light.setItemIndex(pData[3]/10);
				item_front_light.setItemIndex(pData[4]/10);
				item_color_light.setItemIndex(Util.getData(pData[5],0,3));
				item_total_light.setItemIndex(pData[6]/10);
				break;
			case  0xB0:
				item_seat.setItemIndex(Util.getData(pData[3],0,0));
				break;
			case  0xA0:
				item_driver_mode.setItemIndex(Util.getData(pData[3],4,4));
				item_driver_profile.setItemIndex(Util.getData(pData[3],0,3));
				if(Util.getData(pData[3],0,3) == 3) {
					item_profile_engine.setVisible(true);
					item_profile_stearing.setVisible(true);
					item_profile_front.setVisible(true);
					item_profile_climate.setVisible(true);
					item_profile_acc.setVisible(true);
					item_profile_engine.setItemIndex(Util.getData(pData[4],4,7));
					item_profile_stearing.setItemIndex(Util.getData(pData[4],0,3));
					item_profile_front.setItemIndex(Util.getData(pData[5],4,7));
					if(Util.getData(pData[5],0,3) == 0) {
						item_profile_climate.setItemIndex(0);
					}else if(Util.getData(pData[5],0,3) == 2) {
						item_profile_climate.setItemIndex(1);
					}
					item_profile_acc.setItemIndex(Util.getData(pData[6],4,7));
				}else {
					item_profile_engine.setVisible(false);
					item_profile_stearing.setVisible(false);
					item_profile_front.setVisible(false);
					item_profile_climate.setVisible(false);
					item_profile_acc.setVisible(false);
				}
				break;
			case  0xD0:
				setReverseBtn(pData[3]);
				item_revers_brightness.setItemIndex(pData[4]);
				item_revers_contrast.setItemIndex(pData[5]);
				item_revers_saturation.setItemIndex(pData[6]);
				break;
            }
		initSetting();
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	private void setReverseBtn(int index) {		//控件初始化时间晚于设置项调用时机，需判空
		if(btn_ver_mode==null || btn_side_mode==null || btn_look_mode==null || btn_nar_mode==null ) return;
		switch (index) {
			case 0x00:
				btn_ver_mode.setTextColor(mServiceContext.getColor(R.color.eq_mode_text_color_p));
				btn_side_mode.setTextColor(mServiceContext.getColor(R.color.black));
				btn_look_mode.setTextColor(mServiceContext.getColor(R.color.black));
				btn_nar_mode.setTextColor(mServiceContext.getColor(R.color.black));
				break;
			case 0x01:
				btn_ver_mode.setTextColor(mServiceContext.getColor(R.color.black));
				btn_side_mode.setTextColor(mServiceContext.getColor(R.color.eq_mode_text_color_p));
				btn_look_mode.setTextColor(mServiceContext.getColor(R.color.black));
				btn_nar_mode.setTextColor(mServiceContext.getColor(R.color.black));
				break;
			case 0x02:
				btn_ver_mode.setTextColor(mServiceContext.getColor(R.color.black));
				btn_side_mode.setTextColor(mServiceContext.getColor(R.color.black));
				btn_look_mode.setTextColor(mServiceContext.getColor(R.color.eq_mode_text_color_p));
				btn_nar_mode.setTextColor(mServiceContext.getColor(R.color.black));
				break;
			case 0x03:
				btn_ver_mode.setTextColor(mServiceContext.getColor(R.color.black));
				btn_side_mode.setTextColor(mServiceContext.getColor(R.color.black));
				btn_look_mode.setTextColor(mServiceContext.getColor(R.color.black));
				btn_nar_mode.setTextColor(mServiceContext.getColor(R.color.eq_mode_text_color_p));
				break;
		}
	}

	private void ReadCarInfo(byte[] pData, int size) {
		release_type = 1;
		if ((pData[3] & 0xff) == 1) {
			press_type = 1;
			handleSWCPress(pData[2] & 0xFF);
		} else if ((pData[3] & 0xff) == 0) {
			handleSWCRelease(mCurrentSWCKeyCode);
		}
	}

	/**
	 * @param pData
	 */
	private void dealTheKey(byte[] pData) {
		// TODO Auto-generated method stub
		switch (pData[2]) {
			case 0x01:
			case 0x04:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				break;
			case 0x02:
			case 0x03:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				break;
			case 0x11:
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
						BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x12:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				break;
				default:
					mCurrentSWCKeyCode = 0;
					break;
		}
		PerformSWCKey(mCurrentSWCKeyCode);
	}

	// 车门数据有变化才刷新
	int old_door_data;
	private void ReadDoorInfo(byte[] pData, int size) {
		if(Util.getData(pData[2], 0,0) == 0) return;
		mDoorView.mFront = Util.getData(pData[2], 2,2);
		mDoorView.mFrontLeft = Util.getData(pData[2], 6,6);
		mDoorView.mFrontRight = Util.getData(pData[2], 7,7);
		mDoorView.mRear = Util.getData(pData[2], 3,3);
		mDoorView.mRearLeft = Util.getData(pData[2], 4,4);
		mDoorView.mRearRight = Util.getData(pData[2], 5,5);

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		} else {
			if (old_door_data != pData[2])
				mDoorView.RefreshWithoutTimeout();
		}
		old_door_data = pData[3];
	}

    /**
     * @param pData
     * @param size
     */
    int old_radar_mute = 0;
    private void ReadBackCarAssist(byte[] pData, int size) {
        // TODO Auto-generated method stub
        mCanbusData.setRadar_mute(Util.getData(pData[2], 0, 0));
        if (old_radar_mute != mCanbusData.getRadar_mute()) {
            old_radar_mute = mCanbusData.getRadar_mute();
            return;
        }
        mCanbusData.setHaveRadar(Util.getData(pData[2], 1, 1));

        if (mCanbusData.getHaveRadar() == 0) {
            if (mRadarVedioView.getShow()) {
                mRadarVedioView.HideMsg();
            }
            if (mRadarView.getShow()) {
                mRadarView.HideMsg();
            }
        } else {
            if (!mRadarView.getShow()) {
                mRadarView.RefreshWithoutTimeout();
            }
            if (mbackCarStatus == START) {
                if (!mRadarVedioView.getShow()) {
                    mRadarVedioView.RefreshWithoutTimeout();
                }
            }
        }
    }

    private void ReadLeftAndRightRadarInfo(byte[] pData, int size) {
        if (pData[0] == (byte) 0x32) {
            mRadarView.mFrontLeftWide = dealRadarDistance(Util.get1byteToShort(pData[2]), 0x60, 7);
            mRadarView.mFrontLeftMidWide = dealRadarDistance(Util.get1byteToShort(pData[3]), 0x60, 7);
            mRadarView.mRearLeftMidWide = dealRadarDistance(Util.get1byteToShort(pData[4]), 0x60, 7);
            mRadarView.mRearLeftWide = dealRadarDistance(Util.get1byteToShort(pData[5]), 0x60, 7);

            mRadarVedioView.mFrontLeftWide = dealRadarDistance(Util.get1byteToShort(pData[2]), 0x60, 7);
            mRadarVedioView.mFrontLeftMidWide = dealRadarDistance(Util.get1byteToShort(pData[3]), 0x60, 7);
            mRadarVedioView.mRearLeftMidWide = dealRadarDistance(Util.get1byteToShort(pData[4]), 0x60, 7);
            mRadarVedioView.mRearLeftWide = dealRadarDistance(Util.get1byteToShort(pData[5]), 0x60, 7);
        }

        if (pData[0] == 0x33) {
            mRadarView.mFrontRightWide = dealRadarDistance(Util.get1byteToShort(pData[2]), 0x60, 7);
            mRadarView.mFrontRightMidWide = dealRadarDistance(Util.get1byteToShort(pData[3]), 0x60, 7);
            mRadarView.mRearRightMidWide = dealRadarDistance(Util.get1byteToShort(pData[4]), 0x60, 7);
            mRadarView.mRearRightWide = dealRadarDistance(Util.get1byteToShort(pData[5]), 0x60, 7);

            mRadarVedioView.mFrontRightWide = dealRadarDistance(Util.get1byteToShort(pData[2]), 0x60, 7);
            mRadarVedioView.mFrontRightMidWide = dealRadarDistance(Util.get1byteToShort(pData[3]), 0x60, 7);
            mRadarVedioView.mRearRightMidWide = dealRadarDistance(Util.get1byteToShort(pData[4]), 0x60, 7);
            mRadarVedioView.mRearRightWide = dealRadarDistance(Util.get1byteToShort(pData[5]), 0x60, 7);
        }
        Log.i(TAG, "has assist " + mCanbusData.getHaveRadar());
        if (mbackCarStatus == START || mCanbusData.getHaveRadar() == 1) {
            if (mRadarVedioView.getShow()
                    || mRadarView.getShow()) {// //更新
                Log.i(TAG, "update radar");
                mRadarVedioView.RefreshUpdata();
                mRadarView.RefreshUpdata();
            }
        }
    }

    private void ReadRearFrontRadarInfo(byte[] pData, int size) {
        if (pData[0] == (byte) 0x22) {
            mRadarView.mRearLeft = dealRadarDistance(Util.get1byteToShort(pData[2]), 0x3c, 7);
            mRadarView.mRearMidLeft = dealRadarDistance(Util.get1byteToShort(pData[3]), 0xA5, 8);
            Log.i(TAG, "mRadarView.mRearMidLeft  " + mRadarView.mRearMidLeft);

            mRadarView.mRearMidRight = dealRadarDistance(Util.get1byteToShort(pData[4]), 0xA5, 8);
            mRadarView.mRearRight = dealRadarDistance(Util.get1byteToShort(pData[5]), 0x3c, 7);

            mRadarVedioView.mRearLeft = dealRadarDistance(Util.get1byteToShort(pData[2]), 0x3c, 7);
            mRadarVedioView.mRearMidLeft = dealRadarDistance(Util.get1byteToShort(pData[3]), 0xA5, 8);
            mRadarVedioView.mRearMidRight = dealRadarDistance(Util.get1byteToShort(pData[4]), 0xA5, 8);
            mRadarVedioView.mRearRight = dealRadarDistance(Util.get1byteToShort(pData[5]), 0x3c, 7);
        }

        if (pData[0] == 0x23) {
            mRadarView.mFrontLeft = dealRadarDistance(Util.get1byteToShort(pData[2]), 0x3c, 7);
            mRadarView.mFrontMidLeft = dealRadarDistance(Util.get1byteToShort(pData[3]), 0xA5, 8);
            mRadarView.mFrontMidRight = dealRadarDistance(Util.get1byteToShort(pData[4]), 0xA5, 8);
            mRadarView.mFrontRight = dealRadarDistance(Util.get1byteToShort(pData[5]), 0x3c, 7);

            mRadarVedioView.mFrontLeft = dealRadarDistance(Util.get1byteToShort(pData[2]), 0x3c, 7);
            mRadarVedioView.mFrontMidLeft = dealRadarDistance(Util.get1byteToShort(pData[3]), 0xA5, 8);
            mRadarVedioView.mFrontMidRight = dealRadarDistance(Util.get1byteToShort(pData[4]), 0xA5, 8);
            mRadarVedioView.mFrontRight = dealRadarDistance(Util.get1byteToShort(pData[5]), 0x3c, 7);
        }
        Log.i(TAG, "has assist " + mCanbusData.getHaveRadar());
        if (mbackCarStatus == START || mCanbusData.getHaveRadar() == 1) {
            if (mRadarVedioView.getShow()
                    || mRadarView.getShow()) {// //更新
                Log.i(TAG, "update radar");
                mRadarVedioView.RefreshUpdata();
                mRadarView.RefreshUpdata();
            }
        }
    }

    /**
     * '
     *
     * @param distance 实际距离
     * @param max      距离最大值
     * @param level    转换的级数
     * @return
     */
    private int dealRadarDistance(int distance, int max, int level) {
        Log.i(TAG, "radar " + distance);
        if (distance == -1
                || distance > max) {
            return 0;
        }
        Log.i(TAG, "radar " + distance);
        int base = max / level;
        //Log.i(TAG, "base "+base);
        int real = distance / base;
        if (real == 0) {  //0 为最近
            real = 1;
        } else if (real > max) {  //超出则不显示
            real = 0;
        }
        //	Log.i(TAG, "real radar "+real);
        return real;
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
			case 7:
				Log.i(TAG, "radar data" + radarData);
				if (radarData == 0) {
					level_temp = 7;
				} else if (radarData <= 10) {
					level_temp = 6;
				} else if (radarData <= 20) {
					level_temp = 5;
				} else if (radarData <= 30) {
					level_temp = 4;
				} else if (radarData <= 40) {
					level_temp = 3;
				} else if (radarData <= 50 ) {
					level_temp = 2;
				} else if (radarData <= 60) {
					level_temp = 1;
				}
				break;
		case 14:
			Log.i(TAG, "radar data" + radarData);
			if (radarData == 0) {
				level_temp = 7;
			} else if (radarData <= 27) {
				level_temp = 6;
			} else if (radarData <= 54) {
				level_temp = 5;
			} else if (radarData <= 81) {
				level_temp = 4;
			} else if (radarData <= 108) {
				level_temp = 3;
			} else if (radarData <= 135 ) {
				level_temp = 2;
			} else  {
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
		int length = pData[1];
		byte[] data = new byte[length];
		for (int i = 0; i < length; i++) {
			data[i] = pData[i + 2];
		}
		String isoString = "";
		try {
			isoString = new String(data, "ISO-8859-1");
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}
		Log.i(TAG, "lhr version " + isoString);
		mCanbusData.CanVersion = isoString;
		mCanbusData.setRefreshType(CanBaseData.CanVersionType);
		NotifyUI(mCanbusData, pData[1]);
	}

	/**
	 * @param pData
	 * @param size
	 */
	int temp_unit = 0;
	int old_rear_data = 0;
	private void ReadAirInfo(byte[] pData, int size) {
		air_obj.airPower(Util.getData(pData[2], 7, 7));
		air_obj.AC(Util.getData(pData[2], 6, 6));
		if (Util.getData(pData[2], 5, 5) == 0) {
			air_obj.cycleMode(2);
		} else if (Util.getData(pData[2], 5, 5) == 1) {
			air_obj.cycleMode(1);
		}
		air_obj.BigAuto(Util.getData(pData[2], 4, 4));
		air_obj.SmallAuto(Util.getData(pData[2], 3, 3));
		air_obj.dual(Util.getData(pData[2], 2, 2));
		air_obj.maxFront(Util.getData(pData[2], 1, 1));
		air_obj.LockRear(Util.getData(pData[2], 0, 0));
		air_obj.setRearLock(Util.getData(pData[2], 0, 0));
		air_obj.windMode(dealWindMode(Util.getData(pData[3], 5, 7)));
		air_obj.windLevelMax(7);
		air_obj.windLevel(Util.getData(pData[3], 0, 3));

		air_obj.rearDisFog(Util.getData(pData[6], 6, 6));
		if (Util.getData(pData[6], 5,5) == 1) {
			air_obj.cycleMode(3);
		}
		air_obj.setEcon(Util.getData(pData[6], 4,4));
		if (Util.getData(pData[6], 3, 3) == 1) {
			air_obj.ACMax(2);
		} else {
			air_obj.ACMax(0);
		}
		if (Util.getData(pData[6], 0, 0) == 1) {
			temp_unit = 1;
		} else {
			temp_unit = 0;
		}
		air_obj.setLeftTemp(dealTemp((pData[4]&0xff),temp_unit));
		air_obj.setRightTemp(dealTemp((pData[5]&0xff),temp_unit));

		int leftChairHeat = Util.getData(pData[7], 4, 6);
		if (0 <= leftChairHeat && 3 >= leftChairHeat) {
			air_obj.leftChairHeat(leftChairHeat);
		}
		int rightChairHeat = Util.getData(pData[7], 0, 2);
		if (0 <= rightChairHeat && 3 >= rightChairHeat) {
			air_obj.rightChairHeat(rightChairHeat);
		}
		air_obj.setWindIntensity(Util.getData(pData[8], 0, 1)+1);
		air_obj_rear.setLeftTemp(dealTemp((pData[9]&0xff),temp_unit));
		air_obj.setFilter(Util.getData(pData[11], 7, 7));	//CLEAN AIR

		int oldrearData = Util.get1byteToShort(pData[9]);
		if (oldrearData != old_rear_data && CanApp.air_show) {
			mAirView_rear.Refresh();
			mAirView.HideMsg();
			old_rear_data = oldrearData;
		}else if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0) && CanApp.air_show) {
			mAirView.Refresh();
			mAirView_rear.HideMsg();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
	}

	private String dealTemp(int data,int tUnit) {
		String t_temp = null;
		if(data == 0x00) {
			t_temp = "LO";
		}else if(data == 0x1F) {
			t_temp = "HI";
		}else  {
			if(tUnit == 0) {	//摄氏度
				t_temp = data*0.5f + 15.5 + "℃";
			}else {	//华氏度
				t_temp = data + 59 +"F";
			}
		}
		return t_temp;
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
			Log.e(TAG,"keycode =="+keycode);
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
		eps = Util.get2byteToInt(dataH,dataL);
		if (Util.getData(dataH,7,7) == 1) {
			direction = 1;
			eps = (65280 - eps)/360;
		} else {
			direction = -1;
			eps = eps / 365;
		}
		 Log.i(TAG, "readAngleInfo esp ="+eps);
		 Log.i(TAG, "readAngleInfo direction= "+direction);
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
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

	public IAir getAirBean() {
		if (air_obj == null) {
			air_obj = new AIR();
		}
		return air_obj;
	}

    private static final int DIALOG_SHOW = 1;
    private static final int DISMISS_ICON = 2;
    private static final int TOAST_MSG = 3;
    private static final int UPDATE_RADAR_UI = 4;
    private static final int START_BACK_CAR = 6;
    private static final int STOP_BACK_CAR = 7;
    @Override
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub
        switch (msg.what) {
            case START_BACK_CAR:
                if (mCanbusData.getHaveRadar() == 1) {
                    if (mRadarView.getShow()) {
                        mRadarView.HideMsg();
                    }
                }
                break;
            case STOP_BACK_CAR:
                if (mCanbusData.getHaveRadar() == 1) {
                    if (!mRadarView.getShow()) {
                        mRadarView.RefreshWithoutTimeout();
                    }
                }
                break;
            case UPDATE_RADAR_UI:
                Button btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
                if (mCanbusData.getRadar_mute() == 1) {
                    btn_temp.setText(R.string.raise_vw_radar_sound_open);
                } else {
                    btn_temp.setText(R.string.raise_vw_radar_sound_close);
                }
                btn_temp = null;
                break;
            case TOAST_MSG:
                Toast.makeText(CanApp.GetInstance().getActivity(), BTinfo.mBTCALLUser + "", Toast.LENGTH_SHORT).show();
                break;
            case DIALOG_SHOW:
                dialog(msg.arg1);
                break;
            case DISMISS_ICON:
                Log.i(TAG, "dismiss ctrl icon");
                layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                layout_360_ctrl.setVisibility(View.GONE);
                layout_360_ctrl = null;

                imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                imgv.setVisibility(View.GONE);
                ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                camera_close.setVisibility(View.GONE);
                camera_close = null;
                break;
        }
    }

    private void dialog(int textId) {
        AlertDialog.Builder builder = new AlertDialog.Builder(CanApp.GetInstance().getActivity());

        builder.setPositiveButton(R.string.hw_gm_sure, new DialogInterface.OnClickListener() {

            @Override
            public void onClick(DialogInterface dialog, int which) {
                // TODO Auto-generated method stub
                dialog.dismiss();
            }
        });
        builder.setTitle(textId);
        builder.show();
    }

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
			int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
			String mTitle, String mAlbum, String mArtist, String mDisplayname,
			int mHour, int mMinute, int mSecond) {
	    Log.d("LWL","USBMusicInfo mTitle="+mTitle+"mAlbum=="+mAlbum+"mArtist="+mArtist);
		byte mediaArr[] = new byte[0x0A];
		mediaArr[0] = (byte) 0xC0;
		mediaArr[1] = (byte) 0x08;
		mediaArr[2] = (byte) 0x08;
		mediaArr[3] = (byte) 0x11;

		mediaArr[4] = Util.LoByte((char) mTotleIndex);
		mediaArr[5] = Util.HiByte((char) mTotleIndex);
		mediaArr[6] = Util.LoByte((char) mCurrentIndex);
		mediaArr[7] = Util.HiByte((char) mCurrentIndex);
		mediaArr[8] = (byte) mMinute;
		mediaArr[9] = (byte) mSecond;
		sendCmdToCan(mediaArr, mediaArr.length);
		mediaArr = null;

		if (mTitle != null) {
			if (mTitle.length() > 20) {
				mTitle = mTitle.substring(0, 19) + "...";
			}
		}
		int length_title = 0;
		try {
			length_title = mTitle.getBytes("UTF-16BE").length;

		} catch (UnsupportedEncodingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		byte[] title_arr = new byte[length_title + 3];
		for (int index = 0; index < title_arr.length; index++) {
			title_arr[index] = (byte) 0x00;
		}
		title_arr[0] = (byte) 0x70;
		title_arr[1] = (byte) (length_title + 1);
		title_arr[2] = 0x10;
		sendSrcCmdByCharSet(title_arr, mTitle, 3, "UTF-16BE");
		title_arr = null;

		int len_alblum = 0;
		if (mAlbum != null) {
			if (mAlbum.length() > 20) {
				mAlbum = mAlbum.substring(0, 19) + "...";
			}
		}
		try {
			len_alblum = mAlbum.getBytes("UTF-16BE").length;

		} catch (UnsupportedEncodingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		byte[] mAlbumArr = new byte[len_alblum + 3];
		for (int index = 0; index < mAlbumArr.length; index++) {
			mAlbumArr[index] = (byte) 0x00;
		}
		mAlbumArr[0] = (byte) 0x71;
		mAlbumArr[1] = (byte) (len_alblum + 1);
		mAlbumArr[2] = 0x10;
		sendSrcCmdByCharSet(mAlbumArr, mAlbum, 3, "UTF-16BE");
		mAlbumArr = null;

		int len_atist = 0;
		if (mArtist != null) {
			if (mArtist.length() > 20) {
				mArtist = mArtist.substring(0, 19) + "...";
			}
		}
		try {
			len_atist = mArtist.getBytes("UTF-16BE").length;

		} catch (UnsupportedEncodingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		byte[] mArtistArr = new byte[len_atist + 3];
		for (int index = 0; index < mArtistArr.length; index++) {
			mArtistArr[index] = (byte) 0x00;
		}
		mArtistArr[0] = (byte) 0x72;
		mArtistArr[1] = (byte) (len_atist + 1);
		mArtistArr[2] = 0x10;
		sendSrcCmdByCharSet(mArtistArr, mArtist, 3, "UTF-16BE");
		mArtistArr = null;

	}

	/**
	 * @param srcCmd 所有数据
	 * @param cmd    真实数据字符串
	 * @param offset
	 */
	public synchronized void sendSrcCmdByCharSet(byte[] srcCmd, String cmd, int offset, String charSet) {
		try {
			if (cmd.length() == 0 || cmd == null || srcCmd == null) {
				return;
			}
			byte[] tem = null;
			int temp = 0;
			int i = 0;
			//Log.i(TAG, "cmd str "+cmd);
			try {
				tem = new byte[cmd.getBytes(charSet).length];
			} catch (UnsupportedEncodingException e) {
				//// TODO Auto-generated catch block
				e.printStackTrace();
			}
			try {
				tem = cmd.getBytes(charSet);
			} catch (UnsupportedEncodingException e) {
				//// TODO Auto-generated catch block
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

	private byte mSendBtNameNum[] = null;
	@Override
	public void BtInfo(int id) {
		super.BtInfo(id);
//		Log.e(TAG,"BtInfo BtInfo=="+type);
//		byte btStatusArr[]=new byte[8];
//		btStatusArr[0]=(byte) 0xC5;
//		btStatusArr[1]=0x02;
//		btStatusArr[2]=0x54;
//		int btStatus = 0;		//通话状态
//		if(BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING) {
//			btStatus = 2;
//		}else if(BTinfo2.bt_status ==BTinfo2.CALL_STATE_INCALL) {
//			btStatus = 4;
//		}else if(BTinfo2.bt_status ==BTinfo2.CALL_STATE_RINGING) {
//			btStatus = 1;
//		}else if(BTinfo2.bt_status ==BTinfo2.CALL_STATE_FREE) {
//			btStatus = 0;
//		}
//		btStatusArr[3]= (byte) (1<<6 | 1<<5 | 1<<4 | btStatus);
//		sendCmdToCan (btStatusArr,btStatusArr.length);		//电话状态
		Log.i("TAG", "BtInfo id =" + id);
		Log.i("TAG", "BtInfo state =" + BTinfo.state);
		Log.i("TAG", "BtInfo status =" + BTinfo2.bt_status);
		sendCallStatus(id);
		switch (id) {
			case 0x05:  // phone name
			{
				String bt_phone_name = BTinfo.mPhoneName;
				if (BTinfo.mPhoneName == null) {
					bt_phone_name = "";
				}
				if (bt_phone_name != null) {
					if (bt_phone_name.length() > 14) {
						bt_phone_name = bt_phone_name.substring(0, 13) + "...";
					}
				}
				int length_title = 0;
				try {
					if (bt_phone_name.length() > 0) {
						length_title = bt_phone_name.getBytes("ISO-8859-1").length;
						byte[] title_arr = new byte[length_title + 4];
						for (int index = 0; index < title_arr.length; index++) {
							title_arr[index] = (byte) 0x00;
						}
						title_arr[0] = (byte) 0xCA;
						title_arr[1] = (byte) (length_title + 2);
						title_arr[2] = 0x01;
						title_arr[3] = 0x01;
						sendSrcCmdByCharSet(title_arr, bt_phone_name, 4, "ISO-8859-1");
						title_arr = null;
					}
				} catch (UnsupportedEncodingException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}

			}
			break;
			case 0x06: {// number and name
				Log.i(TAG, "bt user " + BTinfo.mBTCALLUser);
				//  myHandler.sendEmptyMessage(TOAST_MSG);

				String bt_phone_user = BTinfo.mBTCALLUser;
				if (BTinfo.mBTCALLUser == null) {
					bt_phone_user = "     ";
				/*
				byte []  user=new byte[4];
				user[0] = (byte) 0xCA;
                user[1] =(byte) 2;
                user[2]=0x02;
                user[3]=0x10;
                sendSrcCmdByCharSet(user,bt_phone_user,4,"UTF-16BE");
                user = null;
                */
				}
				if (bt_phone_user.length() > 0) {
					if (bt_phone_user != null) {
						if (bt_phone_user.length() > 14) {
							bt_phone_user = bt_phone_user.substring(0, 13) + "...";
						}
					}
					int length_user = 0;
					try {
						length_user = bt_phone_user.getBytes("UTF-16BE").length;
						byte[] user_arr = new byte[length_user + 4];
						for (int index = 0; index < user_arr.length; index++) {
							user_arr[index] = (byte) 0x00;
						}
						user_arr[0] = (byte) 0xCA;
						user_arr[1] = (byte) (length_user + 2);
						user_arr[2] = 0x02;
						user_arr[3] = 0x10;
						sendSrcCmdByCharSet(user_arr, bt_phone_user, 4, "UTF-16BE");
						user_arr = null;

					} catch (UnsupportedEncodingException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}

			{
				Log.i(TAG, "bt user " + BTinfo.mBTCALLUser);
				String bt_phone_num = BTinfo.mBTCALLNumber;
				if (BTinfo.mBTCALLNumber == null) {
					bt_phone_num = "";
				}
				if (bt_phone_num.length() > 0) {
					if (bt_phone_num != null) {
						if (bt_phone_num.length() > 14) {
							bt_phone_num = bt_phone_num.substring(0, 13) + "...";
						}
					}
					int length_num = 0;
					try {
						length_num = bt_phone_num.getBytes("ISO-8859-1").length;
						byte[] num_arr = new byte[length_num + 4];
						for (int index = 0; index < num_arr.length; index++) {
							num_arr[index] = (byte) 0x00;
						}
						num_arr[0] = (byte) 0xCA;
						num_arr[1] = (byte) (length_num + 2);
						num_arr[2] = 0x03;
						num_arr[3] = 0x01;
						sendSrcCmdByCharSet(num_arr, bt_phone_num, 4, "ISO-8859-1");
						num_arr = null;
					} catch (UnsupportedEncodingException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			break;
			default:
				break;
		}
	}

	int isbtCall = BTinfo2.CALL_STATE_FREE;
	public void sendCallStatus(int id) {
		byte[] pData = new byte[4];
		pData[0] = (byte) 0xC5;
		pData[1] = 0x02;

//		if (BTinfo2.bt_signal != -1) {
//			pData[2] = (byte) (BTinfo2.bt_signal % 6 << 4);
//		} else {
//			pData[2] = 0;
//		}
//		if (BTinfo2.bt_battery != -1) {
//			pData[2] = (byte) ((byte) (BTinfo2.bt_battery % 5) | pData[2]);
//		}
		pData[2] = 0x54;	//bit4-7:信号；bit0-3:电池；82不支持，使用假定值

		if (BTinfo2.bt_mic == 0) {
			pData[3] = 1 << 5;
		}

		if (id == BTinfo2.BT_INFO) {
			isbtCall = BTinfo2.CALL_STATE_INCALL;
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
				pData[3] |= 0x04;
			} else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING) {
				pData[3] |= 0x02;
			} else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
				pData[3] = 0x00;
			} else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
				pData[3] |= 0x01;
			}

			sendCmdToCan(pData, 4);
		}
		if (id == BTinfo2.BT_CONNECT) {
			if (BTinfo.state == 2) { //disconnect
				pData[3] |= 0x06;
				sendCmdToCan(pData, 4);
			} else if (BTinfo.state == 1) { //connect
				pData[3] = 0x00;
				sendCmdToCan(pData, 4);
			}
		}
	}

	byte[] getStringByte(String string){
		byte[] b = null;
		try {
			b = string.getBytes("UTF-8");
		} catch (UnsupportedEncodingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return b;
	}

	@Override
	public synchronized void ModeChangCallBack(int curMode, String arg1) {
		// TODO Auto-generated method stub
		super.ModeChangCallBack(curMode, arg1);

		switch (curMode) {
			case AppMode.TUNER:
				//sendStringCmd("820101");
				sendStringCmd("C0020101");
				break;
			case AppMode.MUSIC:
			case AppMode.VIDEO:
				//	sendStringCmd("820104");
				sendStringCmd("C0020813");
				break;
			case AppMode.AUX:
				//sendStringCmd("820103");
				sendStringCmd("C0080730000000000000");
				break;
			case AppMode.BTA2DP:
				//sendStringCmd("820106");
				//sendStringCmd("C0020B40");
				break;
		}
		if (curMode != AppMode.TUNER
				&& curMode != AppMode.MUSIC
				&& curMode != AppMode.VIDEO
				&& curMode != AppMode.AUX
				&& curMode != AppMode.BTA2DP) {
			//sendStringCmd("C0080000000000000000");
		}
	}

	private byte[] preRadioArr = null;
	@Override
	public boolean RadioInfo() {
		byte radioArr[] = new byte[0x0A];
		radioArr[0] = (byte) 0xC0;
		radioArr[1] = 0x08;
		radioArr[2] = 0x01;
		radioArr[3] = 0x01;
		radioArr[4] = 0x00;
		//RadioInfoData.RadioInfo_Freq=RadioInfoData.RadioInfo_Freq/10;
		Log.i(TAG, "RadioInfoData.RadioInfo_Freq " + RadioInfoData.RadioInfo_Freq);

		if (RadioInfoData.RadioInfo_band < 3) //fm
		{
			radioArr[4] = 0x00;
			radioArr[5] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
			radioArr[6] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);

		} else { //am
			radioArr[4] = 0x10;
			radioArr[5] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
			radioArr[6] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);
		}

		radioArr[7] = (byte) RadioInfoData.RadioInfo_FreqNum;
		radioArr[8] = 0x00;
		radioArr[9] = 0x00;
		Log.i(TAG, ConvertHelper.byte2HexString(radioArr));

		if (preRadioArr == null || !Arrays.equals(preRadioArr, radioArr))
			sendCmdToCan(radioArr, radioArr.length);
		preRadioArr = radioArr;
		radioArr = null;
		return false;
	}


	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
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
	GregorianCalendar ca = null;
	Calendar calendar = Calendar.getInstance();
	private void sendTimeInfo() {
		ContentResolver cv = null;
		String strTimeFormat = null;
		cv = CanApp.GetInstance().getContentResolver();
		strTimeFormat = android.provider.Settings.System.getString(cv,
				android.provider.Settings.System.TIME_12_24);
		int timeFormat = 0;
		if (strTimeFormat != null && strTimeFormat.equals("24")) {
			timeFormat = 0x00;
		} else {
			timeFormat = 1;
		}
		if (time == null) {
			time = new Time();
			ca = new GregorianCalendar();
		}

		time.setToNow();
		byte[] srcCmd = new byte[9];
		for (int index = 0; index < srcCmd.length; index++) {
			srcCmd[index] = 0x00;
		}
		calendar = Calendar.getInstance();
		srcCmd[0] = (byte) 0xA6;
		srcCmd[1] = (byte) 0x07;
		srcCmd[2] = (byte) (calendar.get(Calendar.YEAR) - 2000);
		srcCmd[3] = (byte) (calendar.get(Calendar.MONTH) + 1);
		srcCmd[4] = (byte) calendar.get(Calendar.DATE);
		srcCmd[5] = (byte) ((time.hour & 0x7F) | timeFormat << 7);
		srcCmd[6] = (byte) time.minute;
		srcCmd[7] = (byte) time.second;
		srcCmd[8] = (byte) 0;
		sendCmdToCan(srcCmd, srcCmd.length);
		srcCmd = null;
		time = null;
	}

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
		case  R.id.air_aqs:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x31;
				cmdByte[3] = 0x01;
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x31;
				cmdByte[3] = 0x00;
			}
			break;
		case R.id.air_set_cycle_btn:
//			if(air_obj.getCycleMode() == 3) {    //AQS
//				if (event.getAction() == MotionEvent.ACTION_DOWN) {
//					cmdByte[2] = 0x31;
//					cmdByte[3] = 0x01;
//				} else if (event.getAction() == MotionEvent.ACTION_UP) {
//					cmdByte[2] = 0x31;
//					cmdByte[3] = 0x00;
//				}
//			}else {		//内外循环切换
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x19;
					cmdByte[3] = 0x01;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = 0x19;
					cmdByte[3] = 0x00;
				}
//			}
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
			case R.id.air_set_WindIntensity:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					if(air_obj.getWindIntensity() == 1) {
						cmdByte[2] = 0x33;
					}else if(air_obj.getWindIntensity() == 2) {
						cmdByte[2] = 0x34;
					}else {
						cmdByte[2] = 0x32;
					}
					cmdByte[3] = 0x01;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					if(air_obj.getWindIntensity() == 1) {
						cmdByte[2] = 0x33;
					}else if(air_obj.getWindIntensity() == 2) {
						cmdByte[2] = 0x34;
					}else {
						cmdByte[2] = 0x32;
					}
					cmdByte[3] = 0x00;
				}
				break;
			case R.id.air_set_filter:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x50;
					cmdByte[3] = 0x01;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = 0x50;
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
