package com.hcn.autocan.bnr.honda;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;

import com.hcn.common.*;
import static android.carsource.McuConstant.*;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnTouch;
import com.hcn.autocan.hiworld.ford.Fragment_AirSetMondeo;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.IMenuItem;
import com.hcn.autocan.hiworld.gm.setting.ISettingItem;
import com.hcn.autocan.hiworld.gm.setting.MenuItem;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.gm.setting.SettingItem;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQDataInfo.OnClickInterface;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.ConvertHelper;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;

import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

/**
 * 比纳瑞 本田协议
 *
 * @author lhr
 * 2018-09-30
 */
public class Decoder_BNR_Honda extends CanDataBaseDecorder {
    private String TAG = MyContants.TAG + "bnr honda 17CRV-->";
    protected CanAirWindowDisp mAirView = null;
    private IAir air_obj;
    private FrontRadarWindow mFrontRadarView = null;
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    private RadarOnClick mRadarOnClick = null;
    SharedPreferencesUtil mSharedPreferencesUtil = null;
    private CanData_BNR_Honda mCanbusData;
    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_ac_max,
            R.id.air_set_ion,
            R.id.air_set_wind_up,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat
    };
    int[] VISIBLE_ID = {
            R.id.air_set_wind_down,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down,
    };
    int[] AIR_INVISIBLE_ID_GD = {
            R.id.air_set_ac_max,
            R.id.air_set_ion,
//				R.id.air_set_left_heat,
//				R.id.air_set_right_heat,
            R.id.air_set_wind_up,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down,
//				R.id.air_set_back_heat,
//				R.id.air_set_fornt_heat
    }; 
	int[] VISIBLE_ID_GD = { R.id.air_set_right_chair_wind,
			R.id.air_set_left_chair_wind ,R.id.air_set_wind_mode_left
			,R.id.air_set_wind_mode_right};
    int[][] Menu = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_oil, R.string.main_canoil},
            {R.drawable.can_air, R.string.main_carAir},
    };

    int[][] Menu_GD = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_oil, R.string.main_canoil},
            {R.drawable.can_eq, R.string.main_caneq},
            {R.drawable.can_air, R.string.main_carAir},
    };
    int[][] Menu_360 = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_oil, R.string.main_canoil},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_panorama, R.string.panoram},
    };
    int[][] Menu_360_eq = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_oil, R.string.main_canoil},
            {R.drawable.can_eq, R.string.main_caneq},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_panorama, R.string.panoram},
    };
    int[][] Menu_temp = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_oil, R.string.main_canoil},
            {R.drawable.can_air, R.string.main_carAir},
    };

    public int[][] getMainMenuItemData() {

        return Menu_temp;
    }

    private UIEQDataInfo mEqDataInfo = null;

    public Decoder_BNR_Honda(Context mContext) {
        super(mContext);
        air_obj = new AIR();

        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        air_obj.setVisibleID(VISIBLE_ID);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);

        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mDoorView = new CanDoorWindow(R.layout.door_layout);

        if (mCanbusData == null) {
            mCanbusData = new CanData_BNR_Honda();
        }

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_HONDA_GD) {
            Menu_temp = Menu_GD;
            air_obj.setInvisibleID(AIR_INVISIBLE_ID_GD);
            air_obj.setVisibleID(VISIBLE_ID_GD);
        }
        mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
        initSetting();

        if (mEqDataInfo == null) {
            mEqDataInfo = new UIEQDataInfo();
            mEqDataInfo.m_bMaxCurrVol = 40;
            mEqDataInfo.m_bMaxBalance = 18;
            mEqDataInfo.m_bMaxTre = 12;
            mEqDataInfo.m_bMaxBass = 12;
            mEqDataInfo.m_bMaxMid = 12;
            mEqDataInfo.m_bMaxBoom = 12;
            mEqDataInfo.m_bHaveMute = false;
            mEqDataInfo.m_bHaveReset = true;
            mEqDataInfo.m_bHaveBoom = true;
            mEqDataInfo.m_bHaveSpeedOfLinkage = true;
            mEqDataInfo.m_bHaveSurroundSound = true;
            mEqDataInfo.title_sourround = getStr(R.string.raise_hd_dts);
            mEqDataInfo.setOnClickInterface(new EqPageOnClick());
        }

        mRadarOnClick = new ChangAnRadarOnClick();

        mRadarVedioView.setRadarOnClick(mRadarOnClick);
        mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {
            @Override
            public void OnTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                        layout_360_ctrl.setVisibility(View.VISIBLE);
                        layout_360_ctrl = null;
                        ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                        camera_close.setVisibility(View.INVISIBLE);
                        camera_close = null;
                        imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                        imgv.setVisibility(View.GONE);

                        Button btn_temp;
                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
                        btn_temp.setVisibility(View.VISIBLE);
                        btn_temp.setText(R.string.raise_haval_rear_v);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
                        btn_temp.setVisibility(View.VISIBLE);
                        btn_temp.setText(R.string.raise_hd_stand_mode);
                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(150, 60);
                        lp.topMargin = 100;
                        btn_temp.setLayoutParams(lp);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
                        btn_temp.setText(R.string.raise_hd_gj_mode);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
                        btn_temp.setText(R.string.raise_hd_fs_mode);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
                        btn_temp.setVisibility(View.GONE);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
                        btn_temp.setVisibility(View.GONE);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
                        btn_temp.setVisibility(View.GONE);

                        btn_temp = null;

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
        sendStringCmd("90022100");
        sendStringCmd("90023000");
        sendStringCmd("90023200");
        sendStringCmd("90023301");
        sendStringCmd("90023302");
    }

    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if (mCanbusData == null) {
            mCanbusData = new CanData_BNR_Honda();
        }
        return mCanbusData;
    }

    private byte[] carinfoArr = null;
    private byte[] pannelArr = null;
    private byte[] airArr = null;
    private byte[] air_rear_arr = null;
    private byte[] rightVArr = null;
    private int flag_rear = 0;

    private byte[] eqArr = null;

    @Override
    public boolean ParseData(byte[] pData, int size) {
        // TODO Auto-generated method stub
        switch (pData[0]) {
            case 0x20:
                if (!Util.checkDiff(pData, carinfoArr, pData[1], 2)) {
                    return false;
                }

			if (pData[2] == (byte) 0x96) {
				if (pData[3] == 0x11 || pData[3] == 0x41) {
					 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
				} else if (pData[3] == 0x23) {
					if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
							|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
					} else {
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
					}
					PerformSWCKey(mCurrentSWCKeyCode);
					mCurrentSWCKeyCode = 0;
				} else if (pData[3] == 0x22 || pData[3] == (byte) 0x4D) {
					PerformSWCKey(OpandoraKeyIndex.KEY_AUDIO);
					mCurrentSWCKeyCode = 0;
				} else if (pData[3] == 0x45) {
					PerformSWCKey(OpandoraKeyIndex.KEY_UICC_AUX);
					mCurrentSWCKeyCode = 0;
				}
				return false;
			}
                ReadCarInfo(pData, size);
                carinfoArr = pData;
                break;
            case 0x21:
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                //后座空调数据有变化时  显示后座空调信息 否则显示前座空调信息
//			if(Util.get3byteToInt(pData[8], pData[9], pData[10])!=flag_rear)
//			{
//				Log.i(TAG, "rear air");
//				ReadAirInfo_Rear(pData, size);
//			}else
//			{
                Log.i(TAG, "front air");
                ReadAirInfo(pData, size);
//			}

                //	flag_rear=Util.get3byteToInt(pData[8], pData[9], pData[10]);
                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x22:
            case 0x23:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_HONDA_GD) {
                    ReadRadarInfo_GD(pData, size);
                } else {
                    ReadRadarInfo(pData, size);
                }

                break;
            case 0x24:
                ReadDoorInfo(pData, size);
                break;
            case 0x29:
                readAngleInfo(pData[3], pData[2]);
                break;
            case 0x33:
                ReadOilInfo(pData, size);
                break;
            case (byte) 0x30:
                updateVersionInfo(mCanbusData,pData, size);
                break;
            case 0x32:
                ReadSettingInfo(pData, size);
                break;
            case (byte) 0xD1: // 低配不带右视
                //	if(CanApp.getCanBusType()==AutoCanBusType.eCBT_BNR_HONDA_17CRV) {
                if (mHaveRightVedio == 0) {
                    break;
                }
                if (right_v > 100000) {
                    right_v = 0;
                }
                if (Util.getData(pData[3], 6, 6) == 1) {
                    key_press = true;
                    return false;
                } else {
                    if (key_press) { //抬起动作
                        key_press = false;
                        right_v = right_v + 1;
                    }
                }

                if (Util.getData(pData[3], 7, 7) == 1 || right_v % 2 == 1) {
                    mCanbusData.setRightVideo(1);
                } else {
                    mCanbusData.setRightVideo(0);

                }
                ReadRightVideo(pData, size);
                break;

            case (byte) 0x31:
                if (!Util.checkDiff(pData, eqArr, pData[0], 2)) {
                    return false;
                }
                ReadEqInfo(pData, size);
                eqArr = pData;
                break;
            case 0x40:
                ReadSysInfo(pData, size);
                break;
        }

        return false;
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadSysInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        if (Util.getData(pData[2], 0, 0) == 1) {
            if (Util.getData(pData[2], 2, 2) == 1) {
                Menu_temp = Menu_360_eq;
            } else {
                Menu_temp = Menu_GD;
            }
        } else {
            if (Util.getData(pData[2], 2, 2) == 1) {
                Menu_temp = Menu_360;
            } else {
                Menu_temp = Menu;
            }
        }

        if (Util.getData(pData[2], 3, 3) == 1) {
            handle360Video(true);
        } else {
            handle360Video(false);
        }

        mCanbusData.setRefreshType(CanBaseData.CanRefreshMainIcon);
        NotifyUI(mCanbusData, pData[1]);
    }

    private void ReadEqInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        mEqDataInfo.m_bCurrVol = (byte) (pData[2]);
        mEqDataInfo.m_bFad = (byte) (pData[3]);
        mEqDataInfo.m_bBal = (byte) (pData[4]);

        mEqDataInfo.m_bTre = (byte) (pData[5]);
        mEqDataInfo.m_bMid = (byte) (pData[6]);
        mEqDataInfo.m_bBass = (byte) (pData[7]);
        mEqDataInfo.m_bBoom = (byte) (pData[8]);
        mEqDataInfo.m_bSpeedOfLinkage = (byte) pData[9];
        mEqDataInfo.m_bSurroundSound = (byte) pData[10];
        mEqDataInfo.m_bSpeedOfLinkageRid = getEQSting(mEqDataInfo.m_bSpeedOfLinkage);

//		if(mEqDataInfo.m_bSurroundSound==0)
//		{
//			mEqDataInfo.title_sourround=getStr(R.string.hw_haval_hr);
//		}else
//		{
//			mEqDataInfo.title_sourround=getStr(R.string.hw_haval_lt);
//		}
        Log.i(TAG, "m_bBal " + mEqDataInfo.m_bBal);
        Log.i(TAG, "m_bFad " + mEqDataInfo.m_bFad);
        Log.i(TAG, "bass " + mEqDataInfo.m_bBass);
        Log.i(TAG, "m_bMid " + mEqDataInfo.m_bMid);
        Log.i(TAG, "m_bTre " + mEqDataInfo.m_bTre);
        Log.i(TAG, "m_bCurrVol " + mEqDataInfo.m_bCurrVol);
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
                Rid = R.string.jeep_One;
                break;
            case 2:
                Rid = R.string.jeep_Two;
                break;
            case 3:
                Rid = R.string.jeep_Three;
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
    private void ReadOilInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        //索引1 车身各种油耗及里程信息
        if (pData[2] == 1) {
            mCanbusData.setInstant_oil(Util.get1byteToShort(pData[3]));
            if (Util.get2byteToInt(pData[4], pData[5]) == 0 ||
                    Util.get2byteToInt(pData[4], pData[5]) == 0xffff) {
                mCanbusData.setIntstant_avg_oil(0);
            } else {
                mCanbusData.setIntstant_avg_oil(Util.floatCutOne(Util.get2byteToInt(pData[4], pData[5]) * 0.1f));
            }

            if (Util.get2byteToInt(pData[6], pData[7]) == 0
                    || Util.get2byteToInt(pData[6], pData[7]) == 0xffff) {
                mCanbusData.setHistory_avg_oil(0);
            } else {
                mCanbusData.setHistory_avg_oil(Util.floatCutOne(Util.get2byteToInt(pData[6], pData[7]) * 0.1f));
            }
            if (Util.get2byteToInt(pData[8], pData[9]) == 0 ||
                    Util.get2byteToInt(pData[8], pData[9]) == 0xffff) {
                mCanbusData.setAvg_oil(0);
            } else {
                mCanbusData.setAvg_oil(Util.floatCutOne(Util.get2byteToInt(pData[8], pData[9]) * 0.1f));
            }

            if (Util.get3byteToInt(pData[10], pData[11], pData[12]) == 0 ||
                    Util.get3byteToInt(pData[10], pData[11], pData[12]) == 0xffffff) {
                mCanbusData.setTrip_A(0);
            } else {
                mCanbusData.setTrip_A(Util.floatCutOne(Util.get3byteToInt(pData[10], pData[11], pData[12]) * 0.1f));
            }

            if (Util.get2byteToInt(pData[13], pData[14]) == 0 ||
                    Util.get2byteToInt(pData[13], pData[14]) == 0xffff) {
                mCanbusData.setEndurance_dis(0);
            } else {
                mCanbusData.setEndurance_dis(Util.get2byteToInt(pData[13], pData[14]));
            }

            mCanbusData.setUnit_instant(Util.getData(pData[15], 0, 1));
            mCanbusData.setUnit_inst_avg_oil(Util.getData(pData[15], 2, 3));
            mCanbusData.setUnit_avg_oil(Util.getData(pData[15], 4, 5));
            mCanbusData.setUnit_tripA(Util.getData(pData[15], 6, 6));
            mCanbusData.setUnit_endu_dis(Util.getData(pData[15], 7, 7));
            mCanbusData.setRange(Util.get1byteToShort(pData[16]));

        }// 索引2 TRIPA的记录信息
        else if (pData[2] == 2) {
            if (Util.get3byteToInt(pData[3], pData[4], pData[5]) == 0x00 ||
                    Util.get3byteToInt(pData[3], pData[4], pData[5]) == 0xffffff) {
                mCanbusData.setOilA_one(0);
            } else {
                mCanbusData.setTripA_one(Util.floatCutOne(Util.get3byteToInt(pData[3], pData[4], pData[5]) * 0.1f));
            }

            if (Util.get2byteToInt(pData[6], pData[7]) == 0x00 ||
                    Util.get2byteToInt(pData[6], pData[7]) == 0xffff) {
                mCanbusData.setOilA_one(0);
            } else {
                mCanbusData.setOilA_one(Util.floatCutOne(Util.get2byteToInt(pData[6], pData[7]) * 0.1f));
            }

            if (Util.get3byteToInt(pData[8], pData[9], pData[10]) == 0x00
                    || Util.get3byteToInt(pData[8], pData[9], pData[10]) == 0xffffff) {
                mCanbusData.setTripA_two(0);
            } else {
                mCanbusData.setTripA_two(Util.floatCutOne(Util.get3byteToInt(pData[8], pData[9], pData[10]) * 0.1f));
            }
            if (Util.get2byteToInt(pData[11], pData[12]) == 0 ||
                    Util.get2byteToInt(pData[11], pData[12]) == 0xffff) {
                mCanbusData.setOilA_two(0);
            } else {
                mCanbusData.setOilA_two(Util.floatCutOne(Util.get2byteToInt(pData[11], pData[12]) * 0.1f));
            }

            if (Util.get3byteToInt(pData[13], pData[14], pData[15]) == 0 ||
                    Util.get3byteToInt(pData[13], pData[14], pData[15]) == 0xffffff) {
                mCanbusData.setTripA_three(0);
            } else {
                mCanbusData.setTripA_three(Util.floatCutOne(Util.get3byteToInt(pData[13], pData[14], pData[15]) * 0.1f));
            }

            if (Util.get2byteToInt(pData[16], pData[17]) == 0 ||
                    Util.get2byteToInt(pData[16], pData[17]) == 0xffff) {
                mCanbusData.setOilA_three(0);
            } else {
                mCanbusData.setOilA_three(Util.floatCutOne(Util.get2byteToInt(pData[16], pData[17]) * 0.1f));
            }


            mCanbusData.setUnit_instant(Util.getData(pData[18], 0, 1));
            mCanbusData.setUnit_inst_avg_oil(Util.getData(pData[18], 2, 3));
            mCanbusData.setUnit_avg_oil(Util.getData(pData[18], 4, 5));
            mCanbusData.setUnit_tripA(Util.getData(pData[18], 6, 6));
            mCanbusData.setUnit_endu_dis(Util.getData(pData[18], 7, 7));
            mCanbusData.setRange(Util.get1byteToShort(pData[19]));
        }
        mCanbusData.setRefreshType(CanBaseData.CanOilType);
        NotifyUI(mCanbusData, pData[1]);
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadSettingInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub

        if (Util.getData(pData[2], 0, 3) >= 0 & Util.getData(pData[2], 0, 3) <= 6) {
            item_Adjust_outside_temp.setItemIndex(Util.getData(pData[2], 0, 3));
        }
        item_tripA_reset_timing.setItemIndex(Util.getData(pData[2], 4, 5));
        item_tripB_reset_timing.setItemIndex(Util.getData(pData[2], 6, 7));
        item_interior_light_dim_time.setItemIndex(Util.getData(pData[3], 0, 1));
        item_headlight_auto_off_time.setItemIndex(Util.getData(pData[3], 2, 3));
        item_auto_light_sensitivity.setItemIndex(Util.getData(pData[3], 4, 6));
        if (Util.getData(pData[4], 0, 1) >= 0 & Util.getData(pData[4], 0, 1) <= 2) {
            item_door_auto_lock.setItemIndex(Util.getData(pData[4], 0, 1));
        }
        item_door_auto_unlock.setItemIndex(Util.getData(pData[4], 2, 3));
        item_security_relock_timer.setItemIndex(Util.getData(pData[4], 4, 5));
        item_key_remote_unlock.setItemIndex(Util.getData(pData[4], 6, 6));
        item_keyless_lock_answer_back.setItemIndex(Util.getData(pData[4], 7, 7));
        item_keyless_access_beep.setItemIndex(Util.getData(pData[5], 6, 6));
        item_keyless_access_beep_volume.setItemIndex(Util.getData(pData[5], 7, 7));

        if (Util.getData(pData[5], 0, 2) >= 0 && Util.getData(pData[5], 0, 2) <= 4) {
            item_auto_interior_sensitivity.setItemIndex(Util.getData(pData[5], 0, 2));
        }
        item_keyless_access_lightflash.setItemIndex(Util.getData(pData[5], 3, 3));
        item_door_unlock_mode.setItemIndex(Util.getData(pData[5], 4, 4));
        item_remote_reboot_start_stop.setItemIndex(Util.getData(pData[5], 5, 5));


        if (Util.getData(pData[6], 6, 7) >= 0 & Util.getData(pData[6], 6, 7) <= 2) {
            item_adjust_alarm_volume.setItemIndex(Util.getData(pData[6], 6, 7));
        }
        item_save_mode_bg_light.setItemIndex(Util.getData(pData[6], 5, 5));
        item_speed_unit.setItemIndex(Util.getData(pData[6], 3, 3));
        item_tachometer.setItemIndex(Util.getData(pData[6], 2, 2));
        item_walk_away_auto_lock.setItemIndex(Util.getData(pData[6], 1, 1));
        item_auto_headlight_wiper.setItemIndex(Util.getData(pData[6], 0, 0));


        item_voice_alarm_volume.setItemIndex(Util.getData(pData[7], 7, 7));
        item_power_save_mode_boot_stop.setItemIndex(Util.getData(pData[7], 6, 6));
        item_front_car_tips_sound.setItemIndex(Util.getData(pData[7], 5, 5));
        item_stop_lkas_sound.setItemIndex(Util.getData(pData[7], 4, 4));
        item_front_warning_distance.setItemIndex(Util.getData(pData[7], 2, 3));
        item_lane_departure_warning_sys.setItemIndex(Util.getData(pData[7], 0, 1));

        item_speed_meter.setItemIndex(Util.getData(pData[8], 7, 7));
        item_back_c_voice.setItemIndex(Util.getData(pData[8], 6, 6));
        item_elec_door_remote_open.setItemIndex(Util.getData(pData[8], 5, 5));
        item_elec_door_remote_manual.setItemIndex(Util.getData(pData[8], 4, 4));
        item_drive_poi.setItemIndex(Util.getData(pData[8], 3, 3));
        item_in_out_chair.setItemIndex(Util.getData(pData[8], 2, 2));

        if (Util.getData(pData[9], 6, 7) >= 0 && Util.getData(pData[9], 6, 7) <= 2) {
            item_driver_attention.setItemIndex(Util.getData(pData[9], 6, 7));
        }
        item_tired_drive_info.setItemIndex(Util.getData(pData[9], 5, 5));
        item_awd_info.setItemIndex(Util.getData(pData[9], 4, 4));
        initSetting();
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    public void goToOffset(int counter, int keyCode) {
        for (int i = 0; i < counter; i++) {
            PerformSWCKey(keyCode);
        }
    }

    //车门数据有变化才刷新
    int old_door_data;

    private void ReadDoorInfo(byte[] pData, int size) {
        mDoorView.mFront = Util.getData(pData[2], 2, 2);
        mDoorView.mRear = Util.getData(pData[2], 3, 3);
        mDoorView.mRearLeft = Util.getData(pData[2], 4, 4);
        mDoorView.mRearRight = Util.getData(pData[2], 5, 5);
        mDoorView.mFrontLeft = Util.getData(pData[2], 6, 6);
        mDoorView.mFrontRight = Util.getData(pData[2], 7, 7);

        int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
                + mDoorView.mFrontLeft + mDoorView.mFrontRight
                + mDoorView.mRearLeft + mDoorView.mRearRight;
        if (nIsHasOneOpen == 0) {
            mDoorView.HideMsg();
        } else {
            if (old_door_data != Util.getData(pData[2], 2, 7))
                mDoorView.RefreshWithoutTimeout();
        }
        old_door_data = Util.getData(pData[2], 2, 7);
    }

    private void ReadCarInfo(byte[] pData, int size) {
        //方控
        release_type = 1;
        if ((pData[3] & 0xff) == 1) {
            press_type = 1;
            handleSWCPress(pData[2] & 0xFF);
        } else if ((pData[3] & 0xff) == 0) {
            handleSWCRelease(mCurrentSWCKeyCode);
        }
    }

    private void ReadRadarInfo_GD(byte[] pData, int size) {
        // TODO Auto-generated method stub

        if (pData[0] == 0x22) {
            mRadarVedioView.mRearLeft = getRadarLevel(pData[2], 6);
            mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3], 6);
            mRadarVedioView.mRearMidRight = getRadarLevel(pData[4], 6);
            mRadarVedioView.mRearRight = getRadarLevel(pData[5], 6);
            mFrontRadarView.mRearLeft = getRadarLevel(pData[2], 6);
            mFrontRadarView.mRearMidLeft = getRadarLevel(pData[3], 6);
            mFrontRadarView.mRearMidRight = getRadarLevel(pData[4], 6);
            mFrontRadarView.mRearRight = getRadarLevel(pData[5], 6);
        }
        if (pData[0] == 0x23) {
            mRadarVedioView.mFrontLeft = getRadarLevel(pData[2], 6);
            mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3], 6);
            mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4], 6);
            mRadarVedioView.mFrontRight = getRadarLevel(pData[5], 6);
            mFrontRadarView.mFrontLeft = getRadarLevel(pData[2], 6);
            mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[3], 6);
            mFrontRadarView.mFrontMidRight = getRadarLevel(pData[4], 6);
            mFrontRadarView.mFrontRight = getRadarLevel(pData[5], 6);
        }
        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        } else {
            if (mFrontRadarView.getShow()) {
                mFrontRadarView.RefreshUpdata();
            }
        }
    }

    private void ReadRadarInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub

        if (pData[0] == 0x22) {
            mRadarVedioView.mRearLeft = getRadarLevel(pData[2], 4);
            mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3], 4);
            mRadarVedioView.mRearMidRight = getRadarLevel(pData[4], 4);
            mRadarVedioView.mRearRight = getRadarLevel(pData[5], 4);
            mFrontRadarView.mRearLeft = getRadarLevel(pData[2], 4);
            mFrontRadarView.mRearMidLeft = getRadarLevel(pData[3], 4);
            mFrontRadarView.mRearMidRight = getRadarLevel(pData[4], 4);
            mFrontRadarView.mRearRight = getRadarLevel(pData[5], 4);
        }
        if (pData[0] == 0x23) {
            mRadarVedioView.mFrontLeft = getRadarLevel(pData[2], 4);
            mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3], 4);
            mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4], 4);
            mRadarVedioView.mFrontRight = getRadarLevel(pData[5], 4);
            mFrontRadarView.mFrontLeft = getRadarLevel(pData[2], 4);
            mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[3], 4);
            mFrontRadarView.mFrontMidRight = getRadarLevel(pData[4], 4);
            mFrontRadarView.mFrontRight = getRadarLevel(pData[5], 4);
        }
        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        } else {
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
            case 6:
                if (radarData == 1) {
                    level_temp = 7;
                } else if (radarData == 2) {
                    level_temp = 5;
                } else if (radarData == 3) {
                    level_temp = 4;
                } else if (radarData == 4) {
                    level_temp = 3;
                } else if (radarData == 5) {
                    level_temp = 2;
                } else if (radarData == 6) {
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
                if (radarData < 8) {
                    level_temp = 8 - radarData;
                }
                Log.i(TAG, "level temp " + level_temp);
                break;
        }

        return level_temp;
    }

    /**
     * @param pData
     * @param size
     */
    int old_outdoor_data = 0;
    int temp_unit = 0;
    float step = 0.5f;

    private void ReadAirInfo(byte[] pData, int size) {

        air_obj.airPower(Util.getData(pData[2], 7, 7));
        //		air_obj.ACMax(Util.getData(pData[2],5,5));
        air_obj.AC(Util.getData(pData[2], 6, 6));
        air_obj.Sync(Util.getData(pData[2], 4, 4));
        if (Util.getData(pData[2], 5, 5) == 0) {
            air_obj.cycleMode(2);
        } else if (Util.getData(pData[2], 5, 5) == 1) {
            air_obj.cycleMode(1);
        }
        air_obj.autoMode(Util.getData(pData[2], 3, 3));
        air_obj.dual(Util.getData(pData[2], 2, 2));
        air_obj.rearDisFog(Util.getData(pData[2], 1, 1));
        air_obj.frontDisFog(Util.getData(pData[6], 7, 7));

        air_obj.windMode(dealWindMode(Util.getData(pData[3], 5, 7)));
        air_obj.setWindModeRight(dealWindModeR(Util.getData(pData[7], 0, 2)));
        air_obj.windLevelMax(7);
        air_obj.windLevel(Util.getData(pData[3], 0, 3));
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_HONDA_GD) {
            air_obj.leftChairHeat(Util.getData(pData[11], 4, 5));
            air_obj.rightChairHeat(Util.getData(pData[11], 0, 1));

            air_obj.leftChairWind(Util.getData(pData[11], 6, 7));
            air_obj.rightChairWind(Util.getData(pData[11], 2, 3));
        }

        if (Util.getData(pData[6], 6, 6) == 1) {
            goToAir();
        }
        temp_unit = Util.getData(pData[6], 0, 0); //0 摄氏度 1 华氏度
        if (Util.getData(pData[5], 7, 7) == 1) {
            step = 1.0f;
        } else {
            step = 0.5f;
        }

        if ((pData[4] & 0xFF) == 0x00) {
            air_obj.setLeftTemp("LOW");
        } else if ((pData[4] & 0xFF) == 0xFF) {
            air_obj.setLeftTemp("HI");
        } else {
            float temp = Util.get1byteToShort(pData[4]) * step;
            if (temp_unit == 1) {
                air_obj.setLeftTemp("" + temp + "℉");
            } else {
                air_obj.setLeftTemp("" + temp + "℃");
            }
        }

        if ((pData[5] & 0xFF) == 0x00) {
            air_obj.setRightTemp("LOW");
        } else if ((pData[5] & 0xFF) == 0xFF) {
            air_obj.setRightTemp("HI");
        } else {
            float temp = Util.get1byteToShort(pData[5]) * step;
            if (temp_unit == 1) {
                air_obj.setRightTemp("" + temp + "℉");
            } else {
                air_obj.setRightTemp("" + temp + "℃");
            }
        }

		if(Util.isPort()){
			if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() >= 0)
					&& CanApp.air_show && Util.getData(pData[3], 4, 4) == 1) {
				mAirView.Refresh();
			} else {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
			}
		}else{
			if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)
					&& CanApp.air_show && Util.getData(pData[3], 4, 4) == 1) {
				mAirView.Refresh();
			} else {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
			}
		}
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

    private void ReadAirInfo_Rear(byte[] pData, int size) {

        air_obj.airPower(Util.getData(pData[2], 7, 7));
        air_obj.autoMode(Util.getData(pData[10], 7, 7));
        air_obj.windMode(dealWindMode(Util.getData(pData[9], 5, 7)));
        air_obj.windLevelMax(7);
        air_obj.windLevel(Util.getData(pData[9], 0, 3));
        temp_unit = Util.getData(pData[6], 0, 0); //0 摄氏度 1 华氏度
        if (Util.getData(pData[5], 7, 7) == 1) {
            step = 1.0f;
        } else {
            step = 0.5f;
        }

        if ((pData[8] & 0xFF) == 0x00) {
            air_obj.setLeftTemp("LOW");
        } else if ((pData[8] & 0xFF) == 0xFF) {
            air_obj.setLeftTemp("HI");
        } else {
            float temp = Util.get1byteToShort(pData[8]) * step;
            if (temp_unit == 1) {
                air_obj.setLeftTemp("" + temp + "℉");
            } else {
                air_obj.setLeftTemp("" + temp + "℃");
            }
        }
        air_obj.setRightTemp("REAR");

        if ((air_obj.getPowerFlag() == 1
                || air_obj.getWind_level() > 0)
                && CanApp.air_show && Util.getData(pData[9], 4, 4) == 1) {
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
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
		case 0x08:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
			break;
		case 0x09:
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
					|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			} else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x0A:
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
			} else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x13:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x14:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x16:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
			break;
		case 0x17:
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_HONDA_15FF_16LP) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			} else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
			}
			break;
            case 0x18:
                mCurrentSWCKeyCode =K_BACKLIGHT;
                break;
		case 0x19:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
			break;
		case 0x30:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			break;
		case 0x81:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x82:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x86:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			break;
		// case 0x29:
		// goToAir();
		// break;
		case 0x91:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			break;
		case 0x92:
		case 0x94:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x93:
		case 0x95:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x96:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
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


    private int dealWindModeR(int data) {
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
     * 0到54 范围
     * -1 右
     * 1 左
     * 右视不显示轨迹
     *
     * @param dataH
     */
    private void readAngleInfo(byte dataH, byte dataL) {
        if (mCanbusData.getRightVideo() == 1) {
            CanRadarVedioWindow.getInst().UpdateBackCarView(1, (char) 0);
            return;
        }

        int eps = 0;
        int direction = 0;
        eps = (int) (((dataH & 0xff) * 256 + Util.get1byteToShort(dataL)));

        if (Util.getData(dataH, 7, 7) == 1) {
            direction = 1;
            eps = (65535 - eps);
            eps = eps / 100;
        } else {
            direction = -1;
            eps = eps / 100;
        }
        eps = (int) ((eps / 46f) * 54);
//		Log.i(TAG, "esp "+eps);
//		Log.i(TAG, "direction "+direction);
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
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
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex,
                             int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname,
                             int mHour, int mMinute, int mSecond) {
        // TODO Auto-generated method stub
        byte mediaArr[] = new byte[0x08];
        mediaArr[0] = (byte) 0xC3;
        mediaArr[1] = (byte) 0x06;

        if (mTotleIndex >= 99) {
            mTotleIndex = 99;
        }
        mediaArr[2] = (byte) mTotleIndex;
        mediaArr[3] = 0x00;
        mediaArr[4] = Util.LoByte((char) mCurrentIndex);
        mediaArr[5] = Util.HiByte((char) mCurrentIndex);
        mediaArr[6] = (byte) mMinute;
        mediaArr[7] = (byte) mSecond;
        sendCmdToCan(mediaArr, mediaArr.length);
        mediaArr = null;

        byte[] title_arr = new byte[0x23];
        for (int index = 0; index < title_arr.length; index++) {
            title_arr[index] = (byte) 0x00;
        }
        title_arr[0] = (byte) 0xCB;
        title_arr[1] = (byte) 0x21;
        title_arr[2] = 0x02;
        sendSrcCmdByCharSet(title_arr, mTitle, 3, "UTF-16LE");
        title_arr = null;

        byte[] mAlbumArr = new byte[0x23];
        for (int index = 0; index < mAlbumArr.length; index++) {
            mAlbumArr[index] = (byte) 0x00;
        }
        mAlbumArr[0] = (byte) 0xCB;
        mAlbumArr[1] = (byte) 0x21;
        mAlbumArr[2] = 0x03;
        sendSrcCmdByCharSet(mAlbumArr, mAlbum, 3, "UTF-16LE");
        mAlbumArr = null;

        byte[] mArtistArr = new byte[0x23];
        for (int index = 0; index < mArtistArr.length; index++) {
            mArtistArr[index] = (byte) 0x00;
        }
        mArtistArr[0] = (byte) 0xCB;
        mArtistArr[1] = (byte) 0x21;
        mArtistArr[2] = 0x04;
        sendSrcCmdByCharSet(mArtistArr, mArtist, 3, "UTF-16LE");
        mArtistArr = null;
    }

    @Override
    public void BtInfo(int type) {
        // TODO Auto-generated method stub
        super.BtInfo(type);
//		Log.i(TAG, "BTinfo2.bt_signal "+BTinfo2.bt_signal);
//		Log.i(TAG, "BTinfo2.bt_battery "+BTinfo2.bt_battery);
//		byte btStatusArr[]=new byte[4];
//		btStatusArr[0]=(byte) 0xC5;
//		btStatusArr[1]=0x02;
//		btStatusArr[2]=(byte) (BTinfo2.bt_signal<<4 |BTinfo2.bt_battery);
//		int btStatus=0;
//		if(BTinfo2.bt_status ==BTinfo2.CALL_STATE_DIALING) {
//			btStatus=2;
//		}else if(BTinfo2.bt_status ==BTinfo2.CALL_STATE_INCALL) {
//			btStatus=4;
//		}else if(BTinfo2.bt_status ==BTinfo2.CALL_STATE_RINGING) {
//			btStatus=1;
//		}
//
//		// 0 disconnect //1 connecting //2 disconnecting //3 connected
//		int btConn=0;
//		if(BTinfo.state ==0){
//			btConn=0;
//		}else if(BTinfo.state ==1)
//		{
//		}else if(BTinfo.state ==3)
//		{
//			btConn=1;
//		}
//
//		btStatusArr[3]= (byte) (btConn<<4|btStatus);
//		sendCmdToCan (btStatusArr,btStatusArr.length);

        String btNum = "" + BTinfo.mBTCALLNumber;
        byte[] btinfo_arr = new byte[0x23];
        for (int index = 0; index < btinfo_arr.length; index++) {
            btinfo_arr[index] = 0x46;  //ASSIIC F
        }
        btinfo_arr[0] = (byte) 0xCB;
        btinfo_arr[1] = (byte) 0x21;
        btinfo_arr[2] = (byte) 0x01;
        Log.i(TAG, "bt number " + BTinfo.mBTCALLNumber);
        if (btNum.length() > 1) {
            sendStringCmd("C0020B40");
        }
        btNum = btNum.replace(" ", "");
        sendSrcCmd(btinfo_arr, btNum, 3);
        btinfo_arr = null;
//
//		byte []  btName_arr=new byte[0x23];
//		String btName=BTinfo.mBTCALLUser;
//		for(int index=0;index<btName_arr.length;index++)
//		{
//			btName_arr[index]=0x00;  //ASSIIC F
//		}
//		btName_arr[0] = (byte) 0xCB;
//		btName_arr[1] = (byte) 0x21;
//		btName_arr[2] = (byte) 0x05;
//		Log.i(TAG, "bt mBTCALLUser "+BTinfo.mBTCALLUser);
//		sendSrcCmdByCharSet(btName_arr,btName,3,"UTF-16LE");
//		btName_arr=null;
    }

    public void sendSrcCmd(byte[] srcCmd, String cmd, int offset) {
        try {
            if (cmd.length() == 0 || cmd == null || srcCmd == null) {
                return;
            }
            byte[] tem = null;
            int temp = 0;
            int i = 0;
             

            try {
                tem = new byte[cmd.getBytes("ISO-8859-1").length];
            } catch (UnsupportedEncodingException e) {
                //// TODO Auto-generated catch block
                e.printStackTrace();
            }
            try {
                tem = cmd.getBytes("ISO-8859-1");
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
            Log.i(TAG, "send err " + e.getMessage());
        }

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
                sendStringCmd("C0020730");
                break;
            case AppMode.BTA2DP:


                //sendStringCmd("820106");
                sendStringCmd("C0020B40");
                break;
        }
        if (curMode != AppMode.TUNER
                && curMode != AppMode.MUSIC
                && curMode != AppMode.VIDEO
                && curMode != AppMode.AUX
                && curMode != AppMode.BTA2DP) {
            sendStringCmd("C0020000");
        }
    }

    @Override
    public boolean RadioInfo() {

        byte radioArr[] = new byte[0x06];
        radioArr[0] = (byte) 0xC2;
        radioArr[1] = 0x04;
        radioArr[2] = 0x00;
        //RadioInfoData.RadioInfo_Freq=RadioInfoData.RadioInfo_Freq/10;
        Log.i(TAG, "RadioInfoData.RadioInfo_Freq " + RadioInfoData.RadioInfo_Freq);


        if (RadioInfoData.RadioInfo_band < 3) //fm
        {
            radioArr[2] = 0x00;
            radioArr[3] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
            radioArr[4] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);

        } else { //am
            radioArr[2] = 0x10;
            radioArr[3] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
            radioArr[4] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);

        }

        radioArr[5] = (byte) RadioInfoData.RadioInfo_FreqNum;

        Log.i(TAG, ConvertHelper.byte2HexString(radioArr));

        sendCmdToCan(radioArr, radioArr.length);
        radioArr = null;
//
        return false;
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
        // TODO Auto-generated method stub
        int int_mute = 0;
        if (isMute) {
            int_mute = 1;
        } else {
            int_mute = 0;
        }
        byte volumeArr[] = new byte[3];
        volumeArr[0] = (byte) 0xC4;
        volumeArr[1] = 0x01;
        volumeArr[2] = (byte) (int_mute << 7 | vol);
        sendCmdToCan(volumeArr, volumeArr.length);
        volumeArr = null;
    }

    @Override
    public void eqBalanceInfoChang() {
        // TODO Auto-generated method stub

    }

    public boolean callBackOnTouch(View v, MotionEvent event) {
        // TODO Auto-generated method stub
        byte cmdByte[] = new byte[4];
        cmdByte[0] = (byte) 0xE0;
        cmdByte[1] = (byte) 0x02;
        cmdByte[2] = 0x00;
        cmdByte[3] = 0x00;
        switch (v.getId()) {
            case R.id.air_set_air_off_on:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x01;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x01;
                    cmdByte[3] = 0x01;
                }

                break;

            case R.id.air_set_ac:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x17;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x17;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_auto:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x15;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x15;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_dual:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x10;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x10;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_chair_wind:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x0C;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x0C;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_right_chair_wind:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x0E;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x0E;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x0B;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x0B;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_right_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x0D;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x0D;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fornt_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x13;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x13;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_back_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x14;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x14;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_cycle_btn:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_HONDA_GD) {
                    if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        if (air_obj.getCycleMode() == 1) {
                            cmdByte[2] = 0x23;  //in to out
                        } else {
                            cmdByte[2] = 0x22;
                        }
                        cmdByte[3] = 0x01;
                    }
                    //else if(event.getAction()==MotionEvent.ACTION_DOWN)
                    //	{
                    //					  cmdByte[2]=0x19;
                    //						cmdByte[3]=0x01;
                    //		}
                } else {
                    if (event.getAction() == MotionEvent.ACTION_UP) {
                        cmdByte[2] = 0x19;
                        cmdByte[3] = 0x00;
                    } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        cmdByte[2] = 0x19;
                        cmdByte[3] = 0x01;
                    }
                }
                break;
            case R.id.air_set_wind_down:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x08;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x08;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_palle:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x07;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x07;
                    cmdByte[3] = 0x01;
                }
                break;

            case R.id.air_set_fan_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x0A;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x0A;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fan_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x09;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x09;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_t_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x03;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x03;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_t_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x02;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x02;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_right_t_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x05;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x05;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_right_t_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x04;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x04;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_pall_down:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x21;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x21;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_up_down:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x20;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x20;
                    cmdByte[3] = 0x01;
                }
                break;
		case R.id.air_set_wind_mode_left:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x24;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x24;
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_wind_mode_right:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x25;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x25;
				cmdByte[3] = 0x01;
			}
			break;
        }
        if (event.getAction() != MotionEvent.ACTION_MOVE) {
            sendCmdToCan(cmdByte, cmdByte.length);
            cmdByte = null;
        }

        return super.callBackOnTouch(v, event);
    }

    @Override
    public void AccOffOnStatus(int AccOn) {
        // TODO Auto-generated method stub
        super.AccOffOnStatus(AccOn);
        //acc 上电时，发送时间信息。
        if (AccOn == 1) {
			sendStringCmd("90023301");
			try {
				Thread.sleep(50);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			sendStringCmd("90023302");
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

        time = new Time();
        time.setToNow();
//					if(old_minute==time.minute)
//					{
//						time=null;
//						return;
//					}

        byte[] srcCmd = new byte[6];
        for (int index = 0; index < srcCmd.length; index++) {
            srcCmd[index] = 0x00;
        }
        srcCmd[0] = (byte) 0xC6;
        srcCmd[1] = (byte) 0x04;
        srcCmd[2] = (byte) 0x50;
        srcCmd[3] = (byte) (timeFormat << 7 | time.hour);
        srcCmd[4] = (byte) time.minute;
        srcCmd[5] = (byte) time.second;
        //old_minute=time.minute;
        sendCmdToCan(srcCmd, srcCmd.length);
        srcCmd = null;
        time = null;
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
//							relLayout=(RelativeLayout)mRadarVedioView.getLayout().findViewById(R.id.radar_right_show_layout);
//							if(mCanbusData.getShow_radar()==1)
//							{
//								relLayout.setVisibility(View.VISIBLE);
//							}else
//							{
//								relLayout.setVisibility(View.GONE);
//							}
//							relLayout=null;
                    break;
            }
        }
    };
    int mHaveRightVedio = 0;
    //默认凌派
    ISettingItem item_Adjust_outside_temp = null;
    ISettingItem item_tripA_reset_timing = null;
    ISettingItem item_tripB_reset_timing = null;
    ISettingItem item_interior_light_dim_time = null;
    ISettingItem item_headlight_auto_off_time = null;
    ISettingItem item_auto_light_sensitivity = null;
    ISettingItem item_door_auto_lock = null;
    ISettingItem item_door_auto_unlock = null;
    ISettingItem item_key_remote_unlock = null;
    ISettingItem item_keyless_lock_answer_back = null;
    ISettingItem item_security_relock_timer = null;
    ISettingItem item_keyless_access_beep = null;
    ISettingItem item_keyless_access_beep_volume = null;
    ISettingItem item_reset_maintenan = null;
    ISettingItem item_default_all = null;
    ISettingItem item_deflation_warning_sys = null;
    ISettingItem item_adjust_alarm_volume = null;
    ISettingItem item_save_mode_bg_light = null;

    ISettingItem item_new_msg = null;
    ISettingItem item_speed_unit = null;
    ISettingItem item_tachometer = null;
    ISettingItem item_walk_away_auto_lock = null;
    ISettingItem item_remote_reboot_start_stop = null;
    ISettingItem item_power_save_mode_boot_stop = null;
    ISettingItem item_door_unlock_mode = null;
    ISettingItem item_keyless_access_lightflash = null;
    ISettingItem item_auto_interior_sensitivity = null;
    ISettingItem item_auto_headlight_wiper = null;

    ISettingItem item_voice_alarm_volume = null;
    ISettingItem item_front_warning_distance = null;
    ISettingItem item_front_car_tips_sound = null;
    ISettingItem item_stop_lkas_sound = null;
    ISettingItem item_lane_departure_warning_sys = null;
    ISettingItem item_speed_meter = null;
    ISettingItem item_traffic_icon = null;
    ISettingItem item_launguage_mode = null;
    ISettingItem item_back_c_voice = null;
    ISettingItem item_smart_tips = null;
    ISettingItem item_elec_door_remote_open = null;
    ISettingItem item_elec_door_remote_manual = null;
    ISettingItem item_drive_poi = null;

    ISettingItem item_in_out_chair = null;
    ISettingItem item_driver_attention = null;
    ISettingItem item_tired_drive_info = null;
    ISettingItem item_awd_info = null;

    ISettingItem item_right_vedio = new SettingItem();

    ArrayList<ISettingItem> settingList = null;
    ArrayList<ISettingItem> settingList_two = null;
    ArrayList<ISettingItem> settingList_three = null;

    IMenuItem menuSetting = null;
    IMenuItem menuSetting_two = null;
    IMenuItem menuSetting_three = null;
    String Adjust_outside_temp[][] =
            {{"-3", "-2", "-3", "0", "1", "2", "3"}
                    , {"C6020000", "C6020001", "C6020002", "C6020003"
                    , "C6020004", "C6020005", "C6020006"}};

    String tripA_reset_timing[][] =
            {{getStr(R.string.raise_hd_refuel), getStr(R.string.raise_hd_ignite_off)
                    , getStr(R.string.raise_hd_manually)}
                    , {"C6020200", "C6020201", "C6020202"}};

    String tripB_reset_timing[][] =
            {{getStr(R.string.raise_hd_refuel), getStr(R.string.raise_hd_ignite_off)
                    , getStr(R.string.raise_hd_manually)}
                    , {"C6020300", "C6020301", "C6020302"}};

    String interior_light_dim_time[][] =
            {{"15" + getStr(R.string.hw_time_unit_sec), "30" + getStr(R.string.hw_time_unit_sec)
                    , "60" + getStr(R.string.hw_time_unit_sec)}
                    , {"C6020400", "C6020401", "C6020402"}};

    String headlight_auto_off_time[][] = {{"0" + getStr(R.string.hw_time_unit_sec), "15" + getStr(R.string.hw_time_unit_sec), "30" + getStr(R.string.hw_time_unit_sec)
            , "60" + getStr(R.string.hw_time_unit_sec)}
            , {"C6020500", "C6020501", "C6020502", "C6020503"}};

    String auto_light_sensitivity[][] =
            {{getStr(R.string.raise_hd_min), getStr(R.string.raise_hd_low)
                    , getStr(R.string.raise_hd_mid), getStr(R.string.raise_hd_high)
                    , getStr(R.string.raise_hd_max)}
                    , {"C6020600", "C6020601", "C6020602", "C6020603", "C6020604"}};

    String door_auto_lock[][] =
            {{getStr(R.string.raise_hd_veh_speed), getStr(R.string.raise_hd_shit), getStr(R.string.hw_gm_close)}
                    , {"C6020700", "C6020701", "C6020702"}};

    String door_auto_unlock[][] =
            {{getStr(R.string.raise_hd_driver_door_open), getStr(R.string.raise_hd_all_door_to_p), getStr(R.string.raise_hd_ig_off), getStr(R.string.hw_gm_close)}
                    , {"C6020800", "C6020801", "C6020802", "C6020803"}};

    String key_remote_unlock[][] =
            {{getStr(R.string.hw_gm_driver_door), getStr(R.string.hw_gm_all_door)}
                    , {"C6020900", "C6020901"}};

    String keyless_lock_answer_back[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6020A00", "C6020A01"}};

    String security_relock_timer[][] = {{"30" + getStr(R.string.hw_time_unit_sec), "60" + getStr(R.string.hw_time_unit_sec)
            , "90" + getStr(R.string.hw_time_unit_sec)}
            , {"C6020B00", "C6020B01", "C6020B02"}};

    String keyless_access_beep_volume[][] =
            {{getStr(R.string.hw_gm_low), getStr(R.string.hw_gm_high)}
                    , {"C6020C00", "C6020C01"}};

    String keyless_access_beep[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6020D00", "C6020D01"}};

    String reset_maintenan[][] =
            {{""}
                    , {"C6020E00"}};

    String default_all[][] =
            {{""}
                    , {"C6020F00"}};

    String deflation_warning_sys[][] =
            {{""}
                    , {"C6021100"}};

    String adjust_alarm_volume[][] =
            {{getStr(R.string.hw_gm_high), getStr(R.string.hw_gm_mid), getStr(R.string.hw_gm_low)}
                    , {"C6021200", "C6021201", "C6021202"}};

    String save_mode_bg_light[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6021300", "C6021301"}};

    String speed_unit[][] =
            {{"km/h", "mph"}
                    , {"C6021500", "C6021501"}};

    String new_msg[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6021400", "C6021401"}};


    String tachometer[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6021600", "C6021601"}};

    String walk_away_auto_lock[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6021700", "C6021701"}};

    String remote_reboot_start_stop[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6021800", "C6021801"}};

    String door_unlock_mode[][] =
            {{getStr(R.string.hw_gm_all_door), getStr(R.string.hw_gm_driver_door)}
                    , {"C6021900", "C6021901"}};

    String keyless_access_lightflash[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6021A00", "C6021A01"}};

    String auto_interior_sensitivity[][] =
            {{getStr(R.string.raise_hd_min), getStr(R.string.raise_hd_low)
                    , getStr(R.string.raise_hd_mid), getStr(R.string.raise_hd_high)
                    , getStr(R.string.raise_hd_max)}
                    , {"C6021B00", "C6021B01", "C6021B02", "C6021B03", "C6021B04"}};

    String auto_headlight_wiper[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6021C00", "C6021C01"}};

    String power_save_mode_boot_stop[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6021D00", "C6021D01"}};

    String voice_alarm_volume[][] =
            {{getStr(R.string.hw_gm_low), getStr(R.string.hw_gm_high)}
                    , {"C6021E00", "C6021E01"}};

    String front_warning_distance[][] =
            {{getStr(R.string.raise_hd_far), getStr(R.string.raise_hd_mid), getStr(R.string.raise_hd_near)}
                    , {"C6021F00", "C6021F01", "C6021F02"}};

    String front_car_tips_sound[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6022000", "C6022001"}};

    String stop_lkas_sound[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6022100", "C6022101"}};

    String lane_departure_warning_sys[][] =
            {{getStr(R.string.hw_gm_mid), getStr(R.string.raise_hd_wide), getStr(R.string.raise_hd_warning)}
                    , {"C6022200", "C6022201", "C6022202"}};

    String speed_meter[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6022300", "C6022301"}};

    String traffic_icon[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C602E000", "C602E001"}};

    String smart_tips[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C602E100", "C602E101"}};

    String launguage_mode[][] =
            {{getStr(R.string.raise_hd_ch), getStr(R.string.raise_hd_eng)}
                    , {"C6025500", "C6025501"}};

    String back_c_voice[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6022400", "C6022401"}};

    String elec_door_remote_open[][] =
            {{getStr(R.string.raise_hd_elec_door_all), getStr(R.string.raise_hd_elec_door_unlock)}
                    , {"C6022500", "C6022501"}};
    String elec_door_remote_manual[][] =
            {{getStr(R.string.raise_hd_elec_manual), getStr(R.string.raise_hd_elec_open)}
                    , {"C6022600", "C6022601"}};
    String drive_poi[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6022700", "C6022701"}};
    String in_out_chair[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6022800", "C6022801"}};
    String driver_attention[][] =
            {{getStr(R.string.raise_hd_attention_close), getStr(R.string.raise_hd_attention_vision_warn)
                    , getStr(R.string.raise_hd_attention_touch_vision_warn)}
                    , {"C6022900", "C6022901", "C6022902"}};
    String tired_drive_info[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6022A00", "C6022A01"}};
    String awd_info[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6022B00", "C6022B01"}};
    String right_vedio[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"", ""}};

    private void initSetting() {
        if (item_Adjust_outside_temp == null) {
            item_Adjust_outside_temp = new SettingItem();
            item_tripA_reset_timing = new SettingItem();
            item_tripB_reset_timing = new SettingItem();
            item_interior_light_dim_time = new SettingItem();
            item_headlight_auto_off_time = new SettingItem();
            item_auto_light_sensitivity = new SettingItem();
            item_door_auto_lock = new SettingItem();
            item_door_auto_unlock = new SettingItem();
            item_key_remote_unlock = new SettingItem();
            item_keyless_lock_answer_back = new SettingItem();
            item_security_relock_timer = new SettingItem();
            item_keyless_access_beep = new SettingItem();
            item_keyless_access_beep_volume = new SettingItem();
            item_reset_maintenan = new SettingItem();
            item_default_all = new SettingItem();
            item_deflation_warning_sys = new SettingItem();
            item_adjust_alarm_volume = new SettingItem();
            item_save_mode_bg_light = new SettingItem();

            item_new_msg = new SettingItem();
            item_speed_unit = new SettingItem();
            item_tachometer = new SettingItem();
            item_walk_away_auto_lock = new SettingItem();
            item_remote_reboot_start_stop = new SettingItem();
            item_power_save_mode_boot_stop = new SettingItem();
            item_door_unlock_mode = new SettingItem();
            item_keyless_access_lightflash = new SettingItem();
            item_auto_interior_sensitivity = new SettingItem();
            item_auto_headlight_wiper = new SettingItem();

            item_voice_alarm_volume = new SettingItem();
            item_front_warning_distance = new SettingItem();
            item_front_car_tips_sound = new SettingItem();
            item_stop_lkas_sound = new SettingItem();
            item_lane_departure_warning_sys = new SettingItem();
            item_speed_meter = new SettingItem();
            item_traffic_icon = new SettingItem();
            item_launguage_mode = new SettingItem();
            item_back_c_voice = new SettingItem();
            item_smart_tips = new SettingItem();

            item_elec_door_remote_open = new SettingItem();
            item_elec_door_remote_manual = new SettingItem();
            item_drive_poi = new SettingItem();

            item_in_out_chair = new SettingItem();
            item_driver_attention = new SettingItem();
            item_tired_drive_info = new SettingItem();
            item_awd_info = new SettingItem();

            settingList = new ArrayList<ISettingItem>();
            menuSetting = new MenuItem();
            menuSetting_two = new MenuItem();
            settingList_two = new ArrayList<ISettingItem>();
            menuSetting_three = new MenuItem();
            settingList_three = new ArrayList<ISettingItem>();
        }
        item_Adjust_outside_temp.setItemTitle(getStr(R.string.raise_hd_Adjust_outside_temp));
        item_Adjust_outside_temp.setItemDialogStr(Adjust_outside_temp);

        item_tripA_reset_timing.setItemTitle(getStr(R.string.raise_hd_tripA_reset_timing));
        item_tripA_reset_timing.setItemDialogStr(tripA_reset_timing);

        item_tripB_reset_timing.setItemTitle(getStr(R.string.raise_hd_tripB_reset_timing));
        item_tripB_reset_timing.setItemDialogStr(tripB_reset_timing);

        item_auto_light_sensitivity.setItemTitle(getStr(R.string.raise_hd_auto_light_sensitivity));
        item_auto_light_sensitivity.setItemDialogStr(auto_light_sensitivity);

        item_interior_light_dim_time.setItemTitle(getStr(R.string.raise_hd_interior_light_dim_time));
        item_interior_light_dim_time.setItemDialogStr(interior_light_dim_time);

        item_headlight_auto_off_time.setItemTitle(getStr(R.string.raise_hd_headlight_auto_off_time));
        item_headlight_auto_off_time.setItemDialogStr(headlight_auto_off_time);

        item_door_auto_lock.setItemTitle(getStr(R.string.raise_hd_door_auto_lock));
        item_door_auto_lock.setItemDialogStr(door_auto_lock);

        item_door_auto_unlock.setItemTitle(getStr(R.string.raise_hd_auto_door_unlock));
        item_door_auto_unlock.setItemDialogStr(door_auto_unlock);

        item_key_remote_unlock.setItemTitle(getStr(R.string.raise_hd_key_remote_unlock));
        item_key_remote_unlock.setItemDialogStr(key_remote_unlock);

        item_keyless_lock_answer_back.setItemTitle(getStr(R.string.raise_hd_keyless_lock_answer_back));
        item_keyless_lock_answer_back.setItemDialogStr(keyless_lock_answer_back);

        item_security_relock_timer.setItemTitle(getStr(R.string.raise_hd_security_relock_timer));
        item_security_relock_timer.setItemDialogStr(security_relock_timer);

        item_keyless_access_beep.setItemTitle(getStr(R.string.raise_hd_keyless_access_beep));
        item_keyless_access_beep.setItemDialogStr(keyless_access_beep);

        item_keyless_access_beep_volume.setItemTitle(getStr(R.string.raise_hd_keyless_access_beep_volume));
        item_keyless_access_beep_volume.setItemDialogStr(keyless_access_beep_volume);

        item_reset_maintenan.setItemTitle(getStr(R.string.raise_hd_reset_maintenan));
        item_reset_maintenan.setItemDialogStr(reset_maintenan);
        item_reset_maintenan.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);

        item_default_all.setItemTitle(getStr(R.string.raise_hd_default_all));
        item_default_all.setItemDialogStr(default_all);
        item_default_all.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);

        item_deflation_warning_sys.setItemTitle(getStr(R.string.raise_hd_deflation_warning_sys));
        item_deflation_warning_sys.setItemDialogStr(deflation_warning_sys);
        item_deflation_warning_sys.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);

        item_adjust_alarm_volume.setItemTitle(getStr(R.string.raise_hd_adjust_alarm_volume));
        item_adjust_alarm_volume.setItemDialogStr(adjust_alarm_volume);

        item_save_mode_bg_light.setItemTitle(getStr(R.string.raise_hd_save_mode_bg_light));
        item_save_mode_bg_light.setItemDialogStr(save_mode_bg_light);

        item_new_msg.setItemTitle(getStr(R.string.raise_hd_new_msg));
        item_new_msg.setItemDialogStr(new_msg);

        item_speed_unit.setItemTitle(getStr(R.string.raise_hd_speed_unit));
        item_speed_unit.setItemDialogStr(speed_unit);

        item_tachometer.setItemTitle(getStr(R.string.raise_hd_tachometer));
        item_tachometer.setItemDialogStr(tachometer);

        item_walk_away_auto_lock.setItemTitle(getStr(R.string.raise_hd_walk_away_auto_lock));
        item_walk_away_auto_lock.setItemDialogStr(walk_away_auto_lock);

        item_power_save_mode_boot_stop.setItemTitle(getStr(R.string.raise_hd_power_save_mode_boot_stop));
        item_power_save_mode_boot_stop.setItemDialogStr(power_save_mode_boot_stop);

        item_remote_reboot_start_stop.setItemTitle(getStr(R.string.raise_hd_remote_reboot_start_stop));
        item_remote_reboot_start_stop.setItemDialogStr(remote_reboot_start_stop);

        item_door_unlock_mode.setItemTitle(getStr(R.string.raise_hd_door_unlock_mode));
        item_door_unlock_mode.setItemDialogStr(door_unlock_mode);

        item_keyless_access_lightflash.setItemTitle(getStr(R.string.raise_hd_keyless_access_lightflash));
        item_keyless_access_lightflash.setItemDialogStr(keyless_access_lightflash);

        item_auto_interior_sensitivity.setItemTitle(getStr(R.string.raise_hd_auto_interior_sensitivity));
        item_auto_interior_sensitivity.setItemDialogStr(auto_interior_sensitivity);

        item_auto_headlight_wiper.setItemTitle(getStr(R.string.raise_hd_auto_headlight_wiper));
        item_auto_headlight_wiper.setItemDialogStr(auto_headlight_wiper);

        item_voice_alarm_volume.setItemTitle(getStr(R.string.raise_hd_voice_alarm_volume));
        item_voice_alarm_volume.setItemDialogStr(voice_alarm_volume);

        item_front_warning_distance.setItemTitle(getStr(R.string.raise_hd_front_warning_distance));
        item_front_warning_distance.setItemDialogStr(front_warning_distance);

        item_front_car_tips_sound.setItemTitle(getStr(R.string.raise_hd_acc_front_car_tips_sound));
        item_front_car_tips_sound.setItemDialogStr(front_car_tips_sound);

        item_stop_lkas_sound.setItemTitle(getStr(R.string.raise_hd_stop_lkas_sound));
        item_stop_lkas_sound.setItemDialogStr(stop_lkas_sound);

        item_lane_departure_warning_sys.setItemTitle(getStr(R.string.raise_hd_lane_departure_warning_sys));
        item_lane_departure_warning_sys.setItemDialogStr(lane_departure_warning_sys);

        item_speed_meter.setItemTitle(getStr(R.string.raise_hd_speed_meter));
        item_speed_meter.setItemDialogStr(speed_meter);

        item_traffic_icon.setItemTitle(getStr(R.string.raise_hd_traffic_icon));
        item_traffic_icon.setItemDialogStr(traffic_icon);

        item_smart_tips.setItemTitle(getStr(R.string.raise_hd_smart_tips));
        item_smart_tips.setItemDialogStr(smart_tips);

        item_back_c_voice.setItemTitle(getStr(R.string.raise_hd_back_c_voice));
        item_back_c_voice.setItemDialogStr(back_c_voice);

        item_elec_door_remote_open.setItemTitle(getStr(R.string.raise_hd_elec_door_remote_open));
        item_elec_door_remote_open.setItemDialogStr(elec_door_remote_open);

        item_elec_door_remote_manual.setItemTitle(getStr(R.string.raise_hd_elec_door_remote_manual));
        item_elec_door_remote_manual.setItemDialogStr(elec_door_remote_manual);

        item_drive_poi.setItemTitle(getStr(R.string.raise_hd_drive_poi));
        item_drive_poi.setItemDialogStr(drive_poi);

        item_in_out_chair.setItemTitle(getStr(R.string.raise_hd_in_out_chair));
        item_in_out_chair.setItemDialogStr(in_out_chair);

        item_driver_attention.setItemTitle(getStr(R.string.raise_hd_driver_attention));
        item_driver_attention.setItemDialogStr(driver_attention);

        item_tired_drive_info.setItemTitle(getStr(R.string.raise_hd_tired_drive_info));
        item_tired_drive_info.setItemDialogStr(tired_drive_info);

        item_awd_info.setItemTitle(getStr(R.string.raise_hd_awd_info));
        item_awd_info.setItemDialogStr(awd_info);


        item_launguage_mode.setItemTitle(getStr(R.string.raise_hd_launguage_mode));
        item_launguage_mode.setItemDialogStr(launguage_mode);

        int value = (Integer) mSharedPreferencesUtil.get("honda_right_vedio", 0);
        item_right_vedio.setItemDialogStr(right_vedio);
        item_right_vedio.setItemIndex(value);
        mHaveRightVedio = value;
        item_right_vedio.setItemTitle(getStr(R.string.honda_right_video));
        item_right_vedio.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);

        settingList.clear();
        settingList_two.clear();
        settingList_three.clear();

        settingList = addToSettingItem(settingList, item_Adjust_outside_temp);
        settingList = addToSettingItem(settingList, item_tripA_reset_timing);
        settingList = addToSettingItem(settingList, item_tripB_reset_timing);
        settingList = addToSettingItem(settingList, item_interior_light_dim_time);
        settingList = addToSettingItem(settingList, item_headlight_auto_off_time);
        settingList = addToSettingItem(settingList, item_auto_light_sensitivity);
        settingList = addToSettingItem(settingList, item_door_auto_lock);
        settingList = addToSettingItem(settingList, item_door_auto_unlock);
        settingList = addToSettingItem(settingList, item_key_remote_unlock);
        settingList = addToSettingItem(settingList, item_keyless_lock_answer_back);
        settingList = addToSettingItem(settingList, item_security_relock_timer);
        settingList = addToSettingItem(settingList, item_keyless_access_beep_volume);
        settingList = addToSettingItem(settingList, item_keyless_access_beep);
        settingList = addToSettingItem(settingList, item_reset_maintenan);
        settingList = addToSettingItem(settingList, item_default_all);
        settingList = addToSettingItem(settingList, item_deflation_warning_sys);
        settingList = addToSettingItem(settingList, item_launguage_mode);
        settingList = addToSettingItem(settingList, item_speed_meter);

        settingList_two = addToSettingItem(settingList_two, item_adjust_alarm_volume);
        settingList_two = addToSettingItem(settingList_two, item_save_mode_bg_light);
        settingList_two = addToSettingItem(settingList_two, item_speed_unit);
        settingList_two = addToSettingItem(settingList_two, item_tachometer);
        settingList_two = addToSettingItem(settingList_two, item_walk_away_auto_lock);
        settingList_two = addToSettingItem(settingList_two, item_power_save_mode_boot_stop);
        settingList_two = addToSettingItem(settingList_two, item_remote_reboot_start_stop);
        settingList_two = addToSettingItem(settingList_two, item_door_unlock_mode);
        settingList_two = addToSettingItem(settingList_two, item_keyless_access_lightflash);
        settingList_two = addToSettingItem(settingList_two, item_auto_interior_sensitivity);
        settingList_two = addToSettingItem(settingList_two, item_auto_headlight_wiper);
        settingList_two = addToSettingItem(settingList_two, item_voice_alarm_volume);

        settingList_three = addToSettingItem(settingList_three, item_front_warning_distance);
        settingList_three = addToSettingItem(settingList_three, item_front_car_tips_sound);
        settingList_three = addToSettingItem(settingList_three, item_stop_lkas_sound);
        settingList_three = addToSettingItem(settingList_three, item_lane_departure_warning_sys);
        settingList_three = addToSettingItem(settingList_three, item_back_c_voice);
        settingList_three = addToSettingItem(settingList_three, item_elec_door_remote_open);
        settingList_three = addToSettingItem(settingList_three, item_elec_door_remote_manual);
        settingList_three = addToSettingItem(settingList_three, item_drive_poi);
        settingList_three = addToSettingItem(settingList_three, item_in_out_chair);
        settingList_three = addToSettingItem(settingList_three, item_driver_attention);
        settingList_three = addToSettingItem(settingList_three, item_tired_drive_info);
        settingList_three = addToSettingItem(settingList_three, item_awd_info);
        settingList = addToSettingItem(settingList, item_right_vedio);


        menuSetting.setMenuTitle(getStr(R.string.raise_hd_set_one));
        menuSetting.setSettingItem(settingList);

        menuSetting_two.setMenuTitle(getStr(R.string.raise_hd_set_two));
        menuSetting_two.setSettingItem(settingList_two);

        menuSetting_three.setMenuTitle(getStr(R.string.raise_hd_set_three));
        menuSetting_three.setSettingItem(settingList_three);

        allMenu = addToMenu(allMenu, menuSetting);
        allMenu = addToMenu(allMenu, menuSetting_two);
        allMenu = addToMenu(allMenu, menuSetting_three);
    }


    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        // TODO Auto-generated method stub
        super.callBackSetClick(iSettingItem, which);
        if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_hd_launguage_mode))) {
            item_launguage_mode.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.honda_right_video))) {
            item_right_vedio.setItemIndex(which);
            mSharedPreferencesUtil.put("honda_right_vedio", which);
            mHaveRightVedio = which;
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }

    }

    @Override
    public void callBackSetClickLeft(ISettingItem iSettingItem) {
        // TODO Auto-generated method stub
        super.callBackSetClickLeft(iSettingItem);

//			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
//			NotifyUI(mCanbusData, 0);
    }

    @Override
    public void callBackSetClickRight(ISettingItem iSettingItem) {
        // TODO Auto-generated method stub
        super.callBackSetClickRight(iSettingItem);

//			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
//			NotifyUI(mCanbusData, 0);
    }

    public ArrayList<IMenuItem> getMenuItemList() {

        return allMenu;
    }

    /**
     * 打开右视：不显示雷达，不显示轨迹。
     * 倒车状态下 则把信号切到AUX。
     * 非倒车状态下，先打开倒车APP，然后切AUX。
     * <p>
     * 退出右视：有雷达的则显示雷达，有轨迹的则显示轨迹。
     * 倒车状态下，将信号切到 倒车信号。
     * 非倒车情况下。如果进入过右视，则退出倒车APP。如果没进入过，则不操作。
     *
     * @param pData
     * @param size
     */
    boolean key_press = false;
    boolean key_release = false;
    int right_v = 0;

    private void ReadRightVideo(byte[] pData, int size) {
        // TODO Auto-generated method stub


        Log.i(TAG, "right video " + mCanbusData.getRightVideo());

        if (mCanbusData.getRightVideo() == 1) //打开右视
        {
            handleRightVideo(true);
        }

        if (mCanbusData.getRightVideo() == 0) {
            handleRightVideo(false);
        }

    }

    public void sendStringCmd(String str) {
        byte[] cmdArr = null;
        cmdArr = ConvertHelper.hexString2ByteArray(str);
        sendCmdToCan(cmdArr, cmdArr.length);
        cmdArr = null;
    }

    private ImageButton imgv = null;
    private LinearLayout layout_360_ctrl = null;

    class ChangAnRadarOnClick implements RadarOnClick {
        @Override

        public void OnClick(View v, int value, boolean fromUser) {
            byte cmdArr[] = new byte[0x05];
            for (int i = 0; i < cmdArr.length; i++) {
                cmdArr[i] = 0x00;
            }
            cmdArr[0] = (byte) 0xC6;
            cmdArr[1] = 0x03;
            cmdArr[2] = 0x40;
            cmdArr[3] = 0x00;
            cmdArr[4] = 0x00;
            switch (v.getId()) {
                case R.id.camera_change:

                    break;
                case R.id.crtl_360_front:    // 标准模式
                    cmdArr[3] = 0x00;
                    sendCmdToCan(cmdArr, cmdArr.length);
                    break;
                case R.id.crtl_360_rear://广角模式
                    cmdArr[3] = 0x01;
                    sendCmdToCan(cmdArr, cmdArr.length);
                    break;
                case R.id.crtl_360_left: //俯角模式
                    cmdArr[3] = 0x02;
                    sendCmdToCan(cmdArr, cmdArr.length);
                    break;
                case R.id.btn_hide_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.btn_show_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
//					case R.id.crtl_360_right:
//						sendStringCmd("83020A04");
//						break;
//					case R.id.crtl_360_vision_set:
//						sendStringCmd("83020A05");
//						break;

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
    public void RequestEvery200ms() {
        super.RequestEvery200ms();
        if (mbackCarStatus == START) {
            sendStringCmd("90022900");
        }
    }

    private static final int DISMISS_ICON = 2;
    @Override
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub
        switch (msg.what) {
            case DISMISS_ICON:
                 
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

    ArrayList<ICarInfoItem> myCarInfoList = null;

    public ArrayList<ICarInfoItem> getCarInfoList() {
        return myCarInfoList;
    }


    private void goToAir() {
        if (mServiceContext != null) {

            Intent it = null;
            ComponentName cn = null;
            it = new Intent(Intent.ACTION_MAIN);
            it.addCategory(Intent.CATEGORY_LAUNCHER);
            it.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            it.putExtra("ToFragment",
                    Fragment_AirSetMondeo.class.getName());
            cn = new ComponentName("com.hcn.autocan",
                    "com.hcn.autocan.activity.CanActivity");
            it.setComponent(cn);
            //startActivity(intent);

            mServiceContext.startActivity(it);
        }
    }

    public Object getPageDataInfo() {
        return mEqDataInfo;
    }

    class EqPageOnClick implements OnClickInterface {

        @Override
        public void onClick(View v) {
            // TODO Auto-generated method stub
            byte[] data = new byte[0x04];
            data[0] = (byte) 0x84;
            data[1] = (byte) 0x02;

            switch (v.getId()) {
                case R.id.btn_reset_eq:
                    data[2] = 0x0A;
                    data[3] = 0x00;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_treb_add:
                    if (mEqDataInfo.m_bTre >= 0x12) {
                        data[3] = (byte) 0x12;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bTre + 1);
                    }
                    data[2] = 0x03;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_treb_sub:
                    if (mEqDataInfo.m_bTre <= 0) {
                        data[3] = 0;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bTre - 1);
                    }
                    data[2] = 0x03;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_mid_add:
                    if (mEqDataInfo.m_bMid >= 0x12) {
                        data[3] = 0x12;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bMid + 1);
                    }
                    data[2] = 0x04;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_mid_sub:
                    if (mEqDataInfo.m_bMid <= 0) {
                        data[3] = (byte) 0;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bMid - 1);
                    }
                    data[2] = 0x04;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_bass_add:
                    if (mEqDataInfo.m_bBass >= 0x12) {
                        data[3] = (byte) 0x12;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBass + 1);
                    }
                    data[2] = 0x05;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_bass_sub:
                    if (mEqDataInfo.m_bBass <= 0) {
                        data[3] = (byte) 0;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBass - 1);
                    }
                    data[2] = 0x05;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_boom_add:
                    if (mEqDataInfo.m_bBoom >= 0x12) {
                        data[3] = (byte) 0x12;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBoom + 1);
                    }
                    data[2] = 0x06;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_boom_sub:
                    if (mEqDataInfo.m_bBoom <= 0) {
                        data[3] = (byte) 0;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBoom - 1);
                    }
                    data[2] = 0x06;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_left:
                    if (mEqDataInfo.m_bBal <= 0) {
                        data[3] = (byte) 0;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBal - 1);
                    }
                    data[2] = 0x02;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_up:
                    if (mEqDataInfo.m_bFad <= 0) {
                        data[3] = (byte) 0;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bFad - 1);
                    }
                    data[2] = 0x01;

                    sendCmdToCan(data, data.length);

                    break;
                case R.id.btn_balance_right:
                    if (mEqDataInfo.m_bBal >= 0x18) {
                        data[3] = (byte) 0x18;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBal + 1);
                    }
                    data[2] = 0x02;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_down:
                    if (mEqDataInfo.m_bFad >= 0x18) {
                        data[3] = (byte) 0x18;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bFad + 1);
                    }
                    data[2] = 0x01;

                    sendCmdToCan(data, data.length);
                    break;

                case R.id.btn_vol_add:
                    data[2] = 0x09;
                    if (mEqDataInfo.m_bCurrVol >= 39) {
                        data[3] = 39;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bCurrVol + 1);
//							    Log.i(TAG, "vol add "+data[3] );
                    }
//							Log.i(TAG, "vol "+mEqDataInfo.m_bCurrVol );
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_vol_sub:
                    data[2] = 0x09;
                    if (mEqDataInfo.m_bCurrVol <= 0) {
                        data[3] = 0;
                    } else {

                        data[3] = (byte) (mEqDataInfo.m_bCurrVol - 1);
//							    Log.i(TAG, "vol sub "+data[3] );
                    }
//							Log.i(TAG, "vol "+mEqDataInfo.m_bCurrVol );
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.tv_SurroundSound:
                    data[2] = 0x08;
                    data[3] = (byte) ((mEqDataInfo.m_bSurroundSound + 1) % 2);
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_speed_add:
                    data[2] = 0x07;
                    if (mEqDataInfo.m_bSpeedOfLinkage >= 3) {
                        data[3] = 3;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bSpeedOfLinkage + 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_speed_sub:
                    data[2] = 0x07;
                    if (mEqDataInfo.m_bSpeedOfLinkage <= 0) {
                        data[3] = 0;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bSpeedOfLinkage - 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;

                default:
                    break;
            }
        }
    }
}
