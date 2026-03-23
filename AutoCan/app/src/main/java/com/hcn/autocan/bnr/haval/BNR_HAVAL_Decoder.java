package com.hcn.autocan.bnr.haval;

import android.content.ContentResolver;
import android.content.Context;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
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
import com.hcn.autocan.hiworld.gm.setting.HW_SettingFragmet;
import com.hcn.autocan.hiworld.gm.setting.IMenuItem;
import com.hcn.autocan.hiworld.gm.setting.ISettingItem;
import com.hcn.autocan.hiworld.gm.setting.MenuItem;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.gm.setting.SettingItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.raise.haval.Decoder_Raise_M6;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.Util;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;

/**
 * @author 比纳瑞科技_哈弗车系_串口通信协议_V103
 */
public class BNR_HAVAL_Decoder extends CanDataBaseDecorder {
    private String TAG = MyContants.TAG + "BNR_HAVAL_";
    protected CanAirWindowDisp mAirView = null;
    protected CanAirWindowDisp mAirViewRear = null;
    private IAir air_obj;
    private IAir air_rear;
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    Context mContext = null;
    private BNR_HAVAL_Data mCanbusData;
    private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;

    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_ac_max,
            R.id.air_set_ion,
            R.id.air_set_dual,
            R.id.air_set_wind_up,
            R.id.air_set_back_heat,
            R.id.air_set_fornt_heat,
    };

    int[] VISIBLE_ID = {
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_left_massage,
            R.id.air_set_right_massage,
            R.id.air_set_left_waist,
            R.id.air_set_right_waist,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_rear,
            R.id.air_set_right_chair_wind,
            R.id.air_set_left_chair_wind,
    };
    int[] AIR_INVISIBLE_ID_REAR = {
            R.id.air_set_dual_rear,
            R.id.air_set_ac_rear,
            R.id.air_set_fornt_heat_rear,
            R.id.air_set_back_heat_rear,
            R.id.air_set_wind_up_rear,
            R.id.air_set_wind_up_down_rear,
    };
    int[][] Menu = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_info, R.string.main_carinfo},
            {R.drawable.can_eq, R.string.main_careq},
            {R.drawable.can_air, R.string.main_carAir},
    };
    int[][] Menu_H6 = {
            {R.drawable.can_setting, R.string.main_canset},
    };
    public int[][] getMainMenuItemData() {
        if(CanApp.getCanBusType()==AutoCanBusType.eCBT_BNR_HAVAL_H6){
            return Menu_H6;
        }
        return Menu;
    }

    @Override
    public String getTopActivityPackageName() {
        return super.getTopActivityPackageName();
    }

    public BNR_HAVAL_Decoder(Context mContext) {
        super(mContext);
        this.mContext = mContext;
        air_obj = new AIR();

        air_obj.setVisibleID(VISIBLE_ID);
        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        air_obj.setInvisibleID_REAR(AIR_INVISIBLE_ID_REAR);

        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        air_rear = new AIR();
        mAirViewRear = new CanAirWindowDisp(R.layout.ac_layout_all, air_rear);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);
        mDoorView = new CanDoorWindow(R.layout.door_layout);

        if (mCanbusData == null) {
            mCanbusData = new BNR_HAVAL_Data();
        }
        mRadarOnClick = new  ChangAnRadarOnClick();
        mRadarVedioView.setRadarOnClick(mRadarOnClick);
        mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
            //
            @Override
            public void OnTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_MOVE) {
                    return;
                }
                byte[] data = new byte[7];
                data[0] = (byte) 0xE3;
                data[1] = 0x05;
                data[3] = Util.HiByte((char) (event.getX() * 0.78));
                data[4] = Util.LoByte((char) (event.getX() * 0.78));
                data[5] = Util.HiByte((char) (event.getY() * 0.8));
                data[6] = Util.LoByte((char) (event.getY() * 0.8));
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    data[2] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    data[2] = 0x01;
                }
                sendCmdToCan(data, data.length);

                layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                layout_360_ctrl.setVisibility(View.VISIBLE);
                layout_360_ctrl = null;
                ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                camera_close.setVisibility(View.GONE);
                imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                imgv.setVisibility(View.GONE);
                Button btn_temp;
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    //上
                    btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
                    btn_temp.setVisibility(View.VISIBLE);
                    btn_temp.setText(R.string.raise_haval_front_v);

                    //下
                    btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
                    btn_temp.setVisibility(View.VISIBLE);
                    btn_temp.setText(R.string.raise_haval_rear_v);

//                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(150, 60);
//                    lp.topMargin = 100;
//                    btn_temp.setLayoutParams(lp);
                    //普通模式
                    btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
                    btn_temp.setVisibility(View.VISIBLE);
                    btn_temp.setText(R.string.ordinary_mode);

                    //侧方位
                    btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
                    btn_temp.setText(R.string.side_mode);
                    btn_temp.setVisibility(View.VISIBLE);

                    btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
                    btn_temp.setText(R.string.raise_haval_left_v);
                    btn_temp.setVisibility(View.VISIBLE);

                    btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
                    btn_temp.setText(R.string.raise_haval_right_v);
                    btn_temp.setVisibility(View.VISIBLE);

                    //垂直入库
                    btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.ctrl_360_serven);
                    btn_temp.setText(R.string.verticle_mode);
                    btn_temp.setVisibility(View.VISIBLE);

                    mHandler.removeMessages(DISMISS_ICON);
                    mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
                }
            }
        });

        initSetting();
        initEQ();
    }

    private void initEQ() {
        if (mEqDataInfo == null) {
            mEqDataInfo = new UIEQDataInfo();
            mEqDataInfo.m_bMaxCurrVol = 40;
            mEqDataInfo.m_bMaxBalance = 21;
            mEqDataInfo.m_bMaxTre = 20;
            mEqDataInfo.m_bMaxBass = 20;
            mEqDataInfo.m_bMaxMid = 20;
            mEqDataInfo.m_bHaveMute = false;
            mEqDataInfo.m_bHaveReset = false;
            mEqDataInfo.m_bHaveBoom = false;

            mEqDataInfo.m_bHaveSpeedOfLinkage = true;
            mEqDataInfo.m_bHaveSurroundSound = true;
            mEqDataInfo.title_sourround = getStr(R.string.RH_surround_sound);

            mEqDataInfo.setOnClickInterface(new EqPageOnClick());
        }
    }

    @Override
    public void RequestData() {
        sendStringCmd("810101");
        sendStringCmd("FF017F");
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if (canActivity == null) {
            return;
        }
        if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        }else  if (imageID == R.drawable.can_air) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
        }else if (imageID == R.drawable.can_info) {
            canActivity.switchFragment(CarInfoUIFragment.class.getName());
        }else if (imageID == R.drawable.can_eq) {
            canActivity.switchFragment( UIEQFragment.class.getName());
        }
    }

    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if (mCanbusData == null) {
            mCanbusData = new BNR_HAVAL_Data();
        }
        return mCanbusData;
    }

    private byte[] carinfoArr = null;
    private byte[] airArr = null;
    private byte[] airArr_chair = null;

    @Override
    public boolean ParseData(byte[] pData, int size) {
        switch (pData[0]) {
            case 0x01: //0X21
                if (!Util.checkDiff(pData, carinfoArr, pData[1], 2)) {
                    return false;
                }
                ReadCarInfo(pData, size);
                carinfoArr = pData;
                break;
            case 0x02: //空调
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                ReadAirInfo(pData, size);
                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x13:
                if (!Util.checkDiff(pData, airArr_chair, pData[1], 2)) {
                    return false;
                }
                ReadAirInfoOfChair(pData, size);

                airArr_chair=pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x03: //车门
                ReadDoorInfo(pData, size);
                break;
            case (byte) 0x04://原车车辆设置信息 & EQ
                ReadSettingInfo(pData, size);
                break;
            case 0x06: //
                if(AutoCanBusType.eCBT_BNR_HAVAL_H6== CanApp.getCanBusType()) {
                    readAngleInfo(pData, size);
                }
                break;
            case 0x09: //雷达
                ReadRadarInfo(pData, size);
                break;
            case 0x10:
            case 0x12:
                ReadCarMsg(pData, size);
                break;
            case 0x11:
                if(CanApp.getCanBusType()==AutoCanBusType.eCBT_BNR_HAVAL_H9
                        ||CanApp.getCanBusType()==AutoCanBusType.eCBT_BNR_HAVAL_H8){
                    readAngleInfo_0x11(pData, size);
                }
                break;
            case 0x31:
                ReadEqInfo(pData, size);
                break;
            case (byte) 0x7F:
                updateVersionInfo(mCanbusData, pData, size);
                break;
        }
        return false;
    }

    private void ReadAirInfoOfChair(byte[] pData, int size) {
        air_obj.leftChairHeat(Util.getData(pData[2],0,3));
        air_obj.rightChairHeat(Util.getData(pData[4],0,3));

        air_obj.leftChairWind(Util.getData(pData[2],4,7));
        air_obj.rightChairWind(Util.getData(pData[4],4,7));

        air_obj.leftWaist(Util.getData(pData[3],4,7));
        air_obj.rightWaist(Util.getData(pData[5],4,7));

        air_obj.leftMassage(Util.getData(pData[3],0,3));
        air_obj.rightMassage(Util.getData(pData[5],0,3));

        if ((air_obj.getPowerFlag() == 1
                || air_obj.getWind_level() > 0)
                && CanApp.air_show) {
            if (mAirViewRear.getShow()) {
                mAirViewRear.HideMsg();
            }
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadSettingInfo(byte[] pData, int size) {
        if (Util.getData(pData[3], 0, 7) < 4 & Util.getData(pData[3], 0, 7) >= 0) {
            item_follow_home.setItemIndex(Util.getData(pData[3], 0, 7));
        }

        if (Util.getData(pData[2], 0, 7) < 4 & Util.getData(pData[2], 0, 7) >= 0) {
            item_top_light_time.setItemIndex(Util.getData(pData[2], 0, 7));
        }

        if (Util.getData(pData[4], 0, 7) < 3 & Util.getData(pData[4], 0, 7) >= 0) {
            item_save_time.setItemIndex(Util.getData(pData[4], 0, 7));
        }

        item_rain_light.setItemIndex(Util.getData(pData[5],0));
        itemFrontLightMode.setItemIndex(Util.getData(pData[5],1));

        itemAviodThef.setItemIndex(Util.getData(pData[6],0,1));
        itemParkSetting.setItemIndex(Util.getData(pData[6],2));
        item_mirror.setItemIndex(Util.getData(pData[6],3));
        itemDoorControl.setItemIndex(Util.getData(pData[6],4));
        itemSeatMemory.setItemIndex(Util.getData(pData[6],5));
        itemLanguage.setItemIndex(Util.getData(pData[6],6));

        itemEletricSidestepSystem.setItemIndex(Util.getData(pData[7],0));
        itemCarTopMode.setItemIndex(Util.getData(pData[7],1));
        itemAllTerrain.setItemIndex(Util.getData(pData[7],2));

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
        mDoorView.mRear = Util.getData(pData[2], 3, 3);
        mDoorView.mRearRight = Util.getData(pData[2], 5, 5);
        mDoorView.mRearLeft = Util.getData(pData[2], 4, 4);
        mDoorView.mFrontRight = Util.getData(pData[2], 7, 7);
        mDoorView.mFrontLeft = Util.getData(pData[2], 6, 6);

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

    private void ReadRadarInfo(byte[] pData, int size) {
        mRadarVedioView.mFrontLeft = getRadarLevel(pData[3], 14);
        mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[4], 14);
        mRadarVedioView.mFrontMidRight = getRadarLevel(pData[5], 14);
        mRadarVedioView.mFrontRight = getRadarLevel(pData[6], 14);
        mRadarVedioView.mRearLeft = getRadarLevel(pData[7], 14);
        mRadarVedioView.mRearMidLeft = getRadarLevel(pData[8], 14);
        mRadarVedioView.mRearMidRight = getRadarLevel(pData[9], 14);
        mRadarVedioView.mRearRight = getRadarLevel(pData[10], 14);

        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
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
            case 14:
                radarData = radarData / 2;
                if (radarData < 8) {
                    level_temp = 8 - radarData;
                }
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
    int old_rear_air;

    private void ReadAirInfo(byte[] pData, int size) {

        air_obj.airPower(Util.getData(pData[2], 7, 7));
        //		air_obj.ACMax(Util.getData(pData[2],5,5));
        air_obj.AC(Util.getData(pData[2], 6, 6));
        if (Util.getData(pData[2], 5, 5) == 0) {
            air_obj.cycleMode(2);
        } else {
            air_obj.cycleMode(1);
        }
        air_obj.autoMode(Util.getData(pData[2], 3, 3));
        air_obj.dual(Util.getData(pData[2], 2, 2));
        air_obj.frontDisFog(Util.getData(pData[2], 1, 1));
        air_obj.rearDisFog(Util.getData(pData[2], 0, 0));

        air_obj.windMode(dealWindMode(Util.getData(pData[3], 5, 7)));

        air_obj.windLevelMax(8);
        air_obj.windLevel(Util.getData(pData[3], 0, 4));
        temp_unit = Util.getData(pData[6], 0);

        air_obj.setLeftTemp(dealTemp(pData[4] & 0xff));
        air_obj.setRightTemp(dealTemp(pData[5] & 0xff));

        //所有车型都显示环境温度
        String flag_outdoor = "";
        float outdoorTemp = Util.getData(pData[7], 0, 6);
        if (Util.getData(pData[7], 7) == 1) {
            //+
            flag_outdoor = "";
        } else {
            //-
            flag_outdoor = "-";
        }

        int outdoorData = Util.get1byteToShort(pData[7]);
        if (outdoorData != old_outdoor_data) {
            mCanbusData.outdoortemp = flag_outdoor + String.format("%.1f", outdoorTemp)
                    + mServiceContext.getString(R.string.Centigrade);
            mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
            NotifyUI(mCanbusData, pData[1]);
            old_outdoor_data = outdoorData;
            return;
        }
        int rear_info=0;
        if(pData[1]>0x07) {
             rear_info = Util.get2byteToInt(pData[8], pData[9]);
            if (old_rear_air != rear_info) {
                air_rear.setRightTemp("REAR");
                air_rear.setLeftTemp(dealTemp(pData[9] & 0xff));
                air_rear.windLevelMax(5);
                air_rear.windLevel(Util.getData(pData[8], 0, 3));

                air_rear.autoMode(Util.getData(pData[8], 6));
                air_rear.windMode(dealWindModeRear(Util.getData(pData[8], 4, 5)));
            }

        }
        if (old_rear_air != rear_info) {
            old_rear_air = rear_info;
            if (((air_rear.getPowerFlag() == 1
                    || air_rear.getWind_level() > 0)
                    && CanApp.air_show)) {
                if (mAirView.getShow()) {
                    mAirView.HideMsg();
                }
                mAirViewRear.Refresh();
            } else {
                if (mAirViewRear.getShow()) {
                    mAirViewRear.HideMsg();
                }
            }
        } else {
            if ((air_obj.getPowerFlag() == 1
                    || air_obj.getWind_level() > 0)
                    && CanApp.air_show) {
                if (mAirViewRear.getShow()) {
                    mAirViewRear.HideMsg();
                }
                mAirView.Refresh();
            } else {
                if (mAirView.getShow()) {
                    mAirView.HideMsg();
                }
            }
        }
    }

    private int dealWindModeRear(int data) {
        switch (data) {
            case 0x01:
                return MyContants.WM_PARALLEL;
            case 0x02:
                return MyContants.WM_DOWN;
            case 0x03:
                return MyContants.WM_PARALLEL_DOWN;
            default:
                return 0;
        }
    }

    private String dealTemp(int pData) {
        String str_temp = "";
        if (pData == 0x00) {
            str_temp = "LOW";
        } else if (pData == 0x20) {
            str_temp = "HI";
        } else {
            float temp = 16.0f + pData * 0.5f;
            if (temp_unit == 0) {
                str_temp = temp + "°C";
            } else {
                str_temp = temp + "℉";
            }
        }
        return str_temp;
    }

    @Override
    public void handleSWCPress(int keycode) {
        if (mCurrentSWCKeyCode != 0
                || mbSWCLongPress == true) {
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
            case 0x05:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x09:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                        BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x0A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0B:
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

        if (mCurrentSWCKeyCode == 0
                || this.press_type != release_type) {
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
        switch ((data)) {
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
            default:
                return 0;
        }

    }


    public String getStr(int str_id) {
        return CanApp.GetInstance().getApplicationContext().getResources().getString(str_id);
    }

    /**
     * 0到54 范围 -1 右 1 左 右视不显示轨迹
     */
    private void readAngleInfo(byte[] pData, int size) {
        int eps = 0;
        int direction;
        short data = (short) (((pData[3] & 0xFF) << 8) + (pData[2] & 0xFF));
        if (data > 0) {
            direction = 1;
            eps = (int) ((data * 54.0) / 0x1500);
        } else {
            direction = -1;
            eps = (int) ((-data * 54.0) / 0x1500);
        }
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
    }

    private void readAngleInfo_0x11(byte[] pData, int size) {
        int eps = 0;
        int direction;

        if (Util.getData(pData[3],7) == 0) {
            direction = 1;
            eps = pData[3]&0x7F;
        } else {
            direction = -1;
            eps = pData[3]&0x7F;
        }

        if(eps>54){
            eps=54;
        }
        Log.i(TAG,"eps 0x11 "+eps);
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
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
            timeFormat = 0x01;
        }
        if (time == null) {
            time = new Time();
            ca = new GregorianCalendar();
        }
        time.setToNow();
        byte[] srcCmd = new byte[4];
        calendar = Calendar.getInstance();
        srcCmd[0] = (byte) 0xE1;
        srcCmd[1] = (byte) 0x02;
        srcCmd[2] = (byte) (time.hour | timeFormat << 7);
        srcCmd[3] = (byte) (time.minute);
        if (old_minute == time.minute) {
            return;
        }
        old_minute = time.minute;
        sendCmdToCan(srcCmd, srcCmd.length);
        srcCmd = null;
        time = null;
    }

    ISettingItem item_follow_home = new SettingItem();
    ISettingItem item_top_light_time = new SettingItem();
    ISettingItem item_save_time = new SettingItem();

    //后视镜折叠
    ISettingItem item_mirror= new SettingItem();
    //雨量光线传感器
    ISettingItem item_rain_light= new SettingItem();
    //H9 前灯模式设置
    ISettingItem itemFrontLightMode= new SettingItem();
    //座椅记忆设置
    ISettingItem itemSeatMemory= new SettingItem();
    //泊车设置
    ISettingItem itemParkSetting= new SettingItem();
    //防盗预防设置
    ISettingItem itemAviodThef= new SettingItem();
    //门控设置
    ISettingItem itemDoorControl= new SettingItem();
    //电动侧踏系统
    ISettingItem itemEletricSidestepSystem= new SettingItem();
    //车顶模式
    ISettingItem itemCarTopMode= new SettingItem();
    //全地形
    ISettingItem itemAllTerrain= new SettingItem();
    //指南针信息
    ISettingItem itemCompassInfo = new SettingItem();
    //语言
    ISettingItem itemLanguage= new SettingItem();
    //恢复设置
    ISettingItem item_reset= new SettingItem();

    ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
    IMenuItem menuSetting = new MenuItem();

    String top_light_time[][] =
            {{"3 " + getStr(R.string.hw_time_unit_sec), "10 " + getStr(R.string.hw_time_unit_sec)
                    , "20 " + getStr(R.string.hw_time_unit_sec), "60 " + getStr(R.string.hw_time_unit_sec)}
                    , {"82020000", "82020001", "82020002", "82020003"}};

    String top_light_time_H8_H9[][] =
            {{"10 " + getStr(R.string.hw_time_unit_sec), "30 " + getStr(R.string.hw_time_unit_sec)
                    , "1 " + getStr(R.string.hw_time_unit_min), "3 " + getStr(R.string.hw_time_unit_min)}
                    , {"82020000", "82020001", "82020002", "82020003"}};

    String follow_home[][] =
            {{"30 " + getStr(R.string.hw_time_unit_sec), "1 " + getStr(R.string.hw_time_unit_min)
                    , "2 " + getStr(R.string.hw_time_unit_min), "3 " + getStr(R.string.hw_time_unit_min)}
                    , {"82020100", "82020101", "82020102", "82020103"}};

    String save_time[][] =
            {{"10" + getStr(R.string.hw_time_unit_min), "20" + getStr(R.string.hw_time_unit_min)
                    , "30" + getStr(R.string.hw_time_unit_min)}
                    , {"82020200", "82020201", "82020202"}};

    String mirror[][] =
            {{getStr(R.string.Manual), getStr(R.string.Auto)}
                    , {"82020700", "82020701"}};

    String smart_start[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"82020B00", "82020B01"}};

    String rain_light[][] =
            {{getStr(R.string.hw_haval_rain_asia), getStr(R.string.hw_haval_rain_europ)}
                    , {"82020300", "82020301"}};

    String als[][] =
            {{getStr(R.string.hw_haval_als_left), getStr(R.string.hw_haval_als_right)}
                    , {"82020801", "82020802"}};

    //H9
    String mFrontLightMode[][] =
            {{getStr(R.string.RH_Temperary), getStr(R.string.RH_Nomarl)}
                    , {"82020400", "82020401"}};
    String mSeatMemory[][] =
            {{getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)}
                    , {"82020900", "82020901"}};

    String mParkSetting[][] = {
            {getStr(R.string.hw_gm_mannual), getStr(R.string.hw_gm_auto)},
            {"82020600", "82020601"}
    };
    String mAviodThef[][] = {
            {getStr(R.string.HDF1_OFF), "10min", "20min", "30min"},
            {"82020500", "82020501", "82020502", "82020503"}
    };

    String mDoorControl[][] = {
            {getStr(R.string.RH_Unlock4Door), getStr(R.string.RH_UnlockDriverDoor)},
            {"82020800", "82020801"}
    };
    String mEletricSidestepSystem[][] = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"82020B00", "82020B01"}
    };
    String mCarTopMode[][] = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"82020C00", "82020C01"}
    };
    String mAllTerrain[][] = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"82020D00", "82020D01"}
    };

    String mCompassInfo[][] = {
            {getStr(R.string.bnr_jp_cpm_east),
                    getStr(R.string.bnr_jp_cpm_south),
                    getStr(R.string.bnr_jp_cpm_west),
                    getStr(R.string.bnr_jp_cpm_north),
                    getStr(R.string.bnr_jp_cpm_east_south),
                    getStr(R.string.bnr_jp_cpm_west_south),
                    getStr(R.string.bnr_jp_cpm_east_north),
                    getStr(R.string.bnr_jp_cpm_west_north),
            },
            {"C903000000", "C903100000", "C903200000", "C903300000",
                    "C903400000", "C903500000", "C903600000", "C903700000"}
    };
    String mLanguage[][] = {
            {getStr(R.string.hw_gm_private_lang_ch), getStr(R.string.hw_gm_private_lang_eng)},
            {"82020A00", "82020A01"}
    };

    String str_reset[][] = {
            {getStr(R.string.hw_gm_private_reset)},
            {"8202FF00"}
    };

    private void initSetting() {
        item_follow_home.setItemTitle(getStr(R.string.hw_haval_follow_home));
        item_follow_home.setItemDialogStr(follow_home);

        if(CanApp.getCanBusType()==AutoCanBusType.eCBT_BNR_HAVAL_H6){
            item_top_light_time.setItemTitle(getStr(R.string.hw_haval_top_light_time));
            item_top_light_time.setItemDialogStr(top_light_time);
        }else {
            item_top_light_time.setItemTitle(getStr(R.string.hw_haval_top_light_time));
            item_top_light_time.setItemDialogStr(top_light_time_H8_H9);
        }

        item_save_time.setItemTitle(getStr(R.string.hw_haval_save_time));
        item_save_time.setItemDialogStr(save_time);

        item_mirror.setItemTitle(getStr(R.string.hw_haval_mirror));
        item_mirror.setItemDialogStr(mirror);

        item_rain_light.setItemTitle(getStr(R.string.hw_haval_rain_light));
        item_rain_light.setItemDialogStr(rain_light);

        itemFrontLightMode.setItemTitle(getStr(R.string.RH_FrontLightMode));
        itemFrontLightMode.setItemDialogStr(mFrontLightMode);

        itemSeatMemory.setItemTitle(getStr(R.string.RH_SeatMemory));
        itemSeatMemory.setItemDialogStr(mSeatMemory);

        itemParkSetting.setItemTitle(getStr(R.string.RH_ParkSetting));
        itemParkSetting.setItemDialogStr(mParkSetting);

        itemAviodThef.setItemTitle(getStr(R.string.RH_AviodThef));
        itemAviodThef.setItemDialogStr(mAviodThef);

        itemDoorControl.setItemTitle(getStr(R.string.RH_DoorControl));
        itemDoorControl.setItemDialogStr(mDoorControl);

        itemEletricSidestepSystem.setItemTitle(getStr(R.string.RH_EletricSidestepSystem));
        itemEletricSidestepSystem.setItemDialogStr(mEletricSidestepSystem);

        itemCarTopMode.setItemTitle(getStr(R.string.RH_CarTopMode));
        itemCarTopMode.setItemDialogStr(mCarTopMode);

        itemAllTerrain.setItemTitle(getStr(R.string.RH_AllTerrain));
        itemAllTerrain.setItemDialogStr(mAllTerrain);

        itemCompassInfo.setItemTitle(getStr(R.string.bnr_jp_cmp_status));
        itemCompassInfo.setItemDialogStr(mCompassInfo);

        itemLanguage.setItemTitle(getStr(R.string.hw_gm_private_language));
        itemLanguage.setItemDialogStr(mLanguage);

        item_reset.setItemTitle(getStr(R.string.hw_gm_private_reset));
        item_reset.setItemDialogStr(str_reset);

        if(CanApp.getCanBusType()==AutoCanBusType.eCBT_BNR_HAVAL_H6) {
            settingList.clear();
            settingList = addToSettingItem(settingList, item_follow_home);
            settingList = addToSettingItem(settingList, item_top_light_time);
            settingList = addToSettingItem(settingList, item_save_time);
        }else{
            settingList.clear();
            settingList = addToSettingItem(settingList, item_follow_home);
            settingList = addToSettingItem(settingList, item_top_light_time);
            settingList = addToSettingItem(settingList, item_save_time);
            settingList = addToSettingItem(settingList, item_mirror);
            settingList = addToSettingItem(settingList, item_rain_light);
            settingList = addToSettingItem(settingList, itemFrontLightMode);
            settingList = addToSettingItem(settingList, itemSeatMemory);
            settingList = addToSettingItem(settingList, itemParkSetting);
            settingList = addToSettingItem(settingList, itemAviodThef);
            settingList = addToSettingItem(settingList, itemDoorControl);
            settingList = addToSettingItem(settingList, itemEletricSidestepSystem);
            settingList = addToSettingItem(settingList, itemCarTopMode);
            settingList = addToSettingItem(settingList, itemAllTerrain);
            settingList = addToSettingItem(settingList, itemCompassInfo);
            settingList = addToSettingItem(settingList, itemLanguage);
            settingList = addToSettingItem(settingList, item_reset);
        }
        menuSetting.setMenuTitle("setting");
        menuSetting.setSettingItem(settingList);
        allMenu = addToMenu(allMenu, menuSetting);
    }


    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        // TODO Auto-generated method stub
        super.callBackSetClick(iSettingItem, which);
        //发指令后无状态返回
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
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

    private void ReadEqInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        mEqDataInfo.m_bCurrVol = (byte) (pData[2]);

        mEqDataInfo.m_bFad = (byte) (pData[8]);
        mEqDataInfo.m_bBal = (byte) (pData[9]);

        mEqDataInfo.m_bBass = (byte) (pData[3]);
        mEqDataInfo.m_bMid = (byte) (pData[4]);
        mEqDataInfo.m_bTre = (byte) (pData[5]);

        mEqDataInfo.m_bSurroundSound = (byte) (Util.get1byteToShort(pData[7]));
        mEqDataInfo.m_bSpeedOfLinkage = (byte) pData[6];
        mEqDataInfo.m_bSpeedOfLinkageRid = getEQSting(mEqDataInfo.m_bSpeedOfLinkage);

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
                Rid = R.string.hw_gm_low;
                break;
            case 2:
                Rid = R.string.hw_gm_mid;
                break;
            case 3:
                Rid = R.string.hw_gm_high;
                break;
            default:
                break;
        }
        return Rid;
    }
    private UIEQDataInfo mEqDataInfo = null;

    public Object getPageDataInfo() {
        return mEqDataInfo;
    }

    class EqPageOnClick implements UIEQDataInfo.OnClickInterface {

        @Override
        public void onClick(View v) {
            // TODO Auto-generated method stub
            byte[] data = new byte[0x04];
            data[0] = (byte) 0x84;
            data[1] = (byte) 0x02;

            switch (v.getId()) {
                case R.id.btn_reset_eq:
                    break;
                case R.id.btn_treb_add:
                    data[2] = 0x03;
                    if (mEqDataInfo.m_bTre >= 20) {
                        data[3] = (byte) 20;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bTre + 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_treb_sub:
                    data[2] = 0x03;
                    if (mEqDataInfo.m_bTre <= 0) {
                        data[3] = 0;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bTre - 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_mid_add:
                    if (mEqDataInfo.m_bMid >= 20) {
                        data[3] = (byte) 20;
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
                    if (mEqDataInfo.m_bBass >= 20) {
                        data[3] = (byte) 20;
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
                    break;
                case R.id.btn_boom_sub:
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
                    if (mEqDataInfo.m_bBal >= 20) {
                        data[3] = (byte) 20;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBal + 1);
                    }
                    data[2] = 0x02;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_down:
                    if (mEqDataInfo.m_bFad >= 20) {
                        data[3] = (byte) 20;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bFad + 1);
                    }
                    data[2] = 0x01;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_vol_add:
                    data[2] = 0x08;
                    if (mEqDataInfo.m_bCurrVol >= 40) {
                        data[3] = 40;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bCurrVol + 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_vol_sub:
                    data[2] = 0x08;
                    if (mEqDataInfo.m_bCurrVol <= 0) {
                        data[3] = 0;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bCurrVol - 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.tv_SurroundSound:
                    data[2] = 0x07;
                    if (mEqDataInfo.m_bSurroundSound == 0){
                        data[3] = (byte) 1;
                    } else {
                        data[3] = (byte) 0;
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_speed_add:
                    data[2] = 0x06;
                    if (mEqDataInfo.m_bSpeedOfLinkage >= 3) {
                        data[3] = 3;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bSpeedOfLinkage + 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_speed_sub:
                    data[2] = 0x06;
                    if (mEqDataInfo.m_bSpeedOfLinkage <= 0) {
                        data[3] = 0;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bSpeedOfLinkage - 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.tv_on_off_temp://压缩音源修复
                    data[2] = 0x0A;
                    if (mEqDataInfo.m_bOnOffTemp == 0)
                        data[3] = (byte) 1;
                    else
                        data[3] = (byte) 0;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.other_button://音效设置

                    break;
                default:
                    break;
            }
        }
    }

    ArrayList<ICarInfoItem> myCarInfoList = null;

    public ArrayList<ICarInfoItem> getCarInfoList() {
        return myCarInfoList;
    }

    ICarInfoItem item_air_pressure=new CarInfoItem();
    ICarInfoItem item_haval_liquid = new CarInfoItem();
    ICarInfoItem item_haval_gear_temp = new CarInfoItem();
    ICarInfoItem item_haval_volt = new CarInfoItem();
    ICarInfoItem item_haval_front_perc=new CarInfoItem();
    ICarInfoItem item_drag_car=new CarInfoItem();
    ICarInfoItem item_amp_soft_version = new CarInfoItem();
    ICarInfoItem item_amp_hardware_version = new CarInfoItem();
    ICarInfoItem item_amp_temp = new CarInfoItem();
    ICarInfoItem item_amp_volt = new CarInfoItem();
    ICarInfoItem item_amp_err_code = new CarInfoItem();

    private void ReadCarMsg(byte[] pData, int size) {
        if (myCarInfoList == null) {
            myCarInfoList = new ArrayList<ICarInfoItem>();
        }
        if(pData[0]==0x10) {
            item_air_pressure.setTitle(getStr(R.string.atmosphere_pressure));
            item_air_pressure.setValue(Util.get2byteToInt(pData[2], pData[3]) + " hPA");
            checkAndAddItem(item_air_pressure);

            item_haval_liquid.setTitle(getStr(R.string.hw_haval_liquid_temp));
            item_haval_liquid.setValue(Util.get1byteToShort(pData[4]) + "  ℃ ");
            checkAndAddItem(item_haval_liquid);

            item_haval_gear_temp.setTitle(getStr(R.string.hw_haval_gear_temp));
            item_haval_gear_temp.setValue(Util.get1byteToShort(pData[5]) + " ℃ ");
            checkAndAddItem(item_haval_gear_temp);

            float volt = (pData[6] & 0xFF) * 0.1f;
            item_haval_volt.setTitle(getStr(R.string.hw_haval_volt));
            item_haval_volt.setValue(calHalfUp(volt) + " V");
            checkAndAddItem(item_haval_volt);

            item_haval_front_perc.setTitle(getStr(R.string.hw_haval_front_perc));
            item_haval_front_perc.setValue(Util.get1byteToShort(pData[7]) + "%");
            checkAndAddItem(item_haval_front_perc);

            item_drag_car.setTitle(getStr(R.string.RH_DragCar));
            String str_drag_car = "";
            if (Util.get1byteToShort(pData[8]) == 0) {
                str_drag_car = getStr(R.string.RH_UnHang);
            } else if (Util.get1byteToShort(pData[8]) == 1) {
                str_drag_car = getStr(R.string.RH_Hanging);
            }
            item_drag_car.setValue(str_drag_car);
            checkAndAddItem(item_drag_car);
        }else if(pData[0]==0x12){
            String amp_status=getStr(R.string.str_amp_status)+"-";

            item_amp_soft_version.setTitle(amp_status+getStr(R.string.str_soft_version));
            item_amp_soft_version.setValue(""+Util.get1byteToShort(pData[2])*0.1f);
            checkAndAddItem(item_amp_soft_version);

            item_amp_hardware_version.setTitle(amp_status+getStr(R.string.str_hardware_version));
            item_amp_hardware_version.setValue(""+Util.get1byteToShort(pData[3])*0.1f);
            checkAndAddItem(item_amp_hardware_version);

            item_amp_temp.setTitle(amp_status+getStr(R.string.Doblo_Temperature)+" ℃");
            item_amp_temp.setValue(""+Util.get1byteToShort(pData[4]));
            checkAndAddItem(item_amp_temp);

            item_amp_volt.setTitle(amp_status+getStr(R.string.hw_jac_volt));
            item_amp_volt.setValue(""+Util.get1byteToShort(pData[5])*0.1f+" v");
            checkAndAddItem(item_amp_volt);

            item_amp_err_code.setTitle(amp_status+getStr(R.string.str_err_code));
            item_amp_err_code.setValue(""+Util.get1byteToShort(pData[6]));
            checkAndAddItem(item_amp_err_code);

        }
        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, pData[1]);
    }
    private void checkAndAddItem(ICarInfoItem item){
        if (!myCarInfoList.contains(item)) {
            myCarInfoList.add(item);
        }
    }
    private float calHalfUp(float origin) {
        BigDecimal b = new BigDecimal(origin);
        float result = 0.0f;
        result = b.setScale(1, BigDecimal.ROUND_HALF_UP).floatValue();
        return result;
    }


    public boolean callBackOnTouch(View v, MotionEvent event) {

        byte cmdByte[] = new byte[4];
        cmdByte[0] = (byte) 0xE0;
        cmdByte[1] = (byte) 0x02;
        cmdByte[2] = 0x00;
        cmdByte[3] = 0x00;
        switch (v.getId()) {
            case R.id.air_set_air_off_on:

                break;
            case R.id.air_set_ac:
                cmdByte[2]=0x17;
                break;
            case R.id.air_set_auto:
                cmdByte[2]=0x15;
                break;
            case R.id.air_set_dual:

                break;
            case R.id.air_set_cycle_btn:
                cmdByte[2]=0x19;
                break;

            case R.id.air_set_fan_add:
                cmdByte[2]=0x0A;
                break;
            case R.id.air_set_fan_dec:
                cmdByte[2]=0x09;
                break;
            case R.id.air_set_left_t_add:
                cmdByte[2]=0x03;
                break;
            case R.id.air_set_left_t_dec:
                cmdByte[2]=0x02;
                break;
            case R.id.air_set_right_t_add:
                cmdByte[2]=0x05;
                break;
            case R.id.air_set_right_t_dec:
                cmdByte[2]=0x04;
                break;
            case R.id.air_set_wind_pall_down:
                cmdByte[2]=0x06;
                break;
            case R.id.air_set_wind_up:

                break;
            case R.id.air_set_wind_palle:
                cmdByte[2]=0x07;
                break;
            case R.id.air_set_wind_down:
                cmdByte[2]=0x08;
                break;
            case R.id.air_set_wind_up_down:
                cmdByte[2]=0x1A;
                break;
            case R.id.air_set_left_heat:
                cmdByte[2]=0x0B;
                break;
            case R.id.air_set_right_heat:
                cmdByte[2]=0x0D;
                break;
            case R.id.air_set_left_chair_wind:
                cmdByte[2]=0x0C;
                break;
            case R.id.air_set_right_chair_wind:
                cmdByte[2]=0x0E;
                break;
            case R.id.air_set_air_off_on_rear:
                cmdByte[2]=0x20;
                break;
            case R.id.air_set_auto_rear:
                cmdByte[2]=0x25;
                break;
            case R.id.air_set_fan_add_rear:
                cmdByte[2]=0x24;
                break;
            case R.id.air_set_fan_dec_rear:
                cmdByte[2]=0x23;
                break;
            case R.id.air_set_left_t_add_rear:
            case R.id.air_set_right_t_add_rear:
                cmdByte[2]=0x22;
                break;
            case R.id.air_set_left_t_dec_rear:
            case R.id.air_set_right_t_dec_rear:
                cmdByte[2]=0x21;
                break;
            case R.id.air_set_wind_palle_rear:
                cmdByte[2]=0x26;
                break;
            case R.id.air_set_wind_pall_down_rear:
                cmdByte[2]=0x28;
                break;
            case R.id.air_set_wind_down_rear:
                cmdByte[2]=0x27;
                break;
            case R.id.air_set_left_massage:
                cmdByte[2]=0x11;
                break;
            case R.id.air_set_right_massage:
                cmdByte[2]=0x13;
                break;
            case R.id.air_set_left_waist:
                cmdByte[2]=0x12;
                break;
            case R.id.air_set_right_waist:
                cmdByte[2]=0x14;
                break;
            default:
                break;
        }
        if (event.getAction() == MotionEvent.ACTION_UP) {
            cmdByte[3] = 0x00;
        } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
            cmdByte[3] = 0x01;
        }
        if (event.getAction() != MotionEvent.ACTION_MOVE) {
            sendCmdToCan(cmdByte, cmdByte.length);
            cmdByte = null;
        }

        return super.callBackOnTouch(v, event);
    }


    private ImageButton imgv = null;
    private LinearLayout layout_360_ctrl = null;

    class ChangAnRadarOnClick implements CanRadarVedioWindow.RadarOnClick {
        @Override

        public void OnClick(View v, int value, boolean fromUser) {
            switch (v.getId()) {
                case R.id.camera_change:

                    break;
                    //普通模式
                case R.id.crtl_360_left_right:
                    sendStringCmd("850100");
                    break;
                    //侧方位模式
                case R.id.crtl_360_vision_set:
                    sendStringCmd("850101");
                    break;
                    //垂直入库
                case R.id.ctrl_360_serven:
                    sendStringCmd("850102");
                    break;
                    //上
                case R.id.crtl_360_front:
                    sendStringCmd("850110");
                    break;
                    //下
                case R.id.crtl_360_rear:
                    sendStringCmd("850111");
                    break;
                case R.id.crtl_360_left:
                    sendStringCmd("850112");
                    break;
                case R.id.crtl_360_right:
                    sendStringCmd("850113");
                    break;
                case R.id.btn_hide_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.btn_show_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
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


}
