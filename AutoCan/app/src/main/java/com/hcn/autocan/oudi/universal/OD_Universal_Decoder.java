package com.hcn.autocan.oudi.universal;

import android.content.ContentResolver;
import android.content.Context;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
 

import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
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
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder; 
import com.hcn.util.ConvertHelper;
import com.hcn.util.Util;
import com.hcn.util.Utility;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;
import com.hcn.common.*;
import static android.carsource.McuConstant.*;

/**
 *lwl-2019-9-19
 */
public class OD_Universal_Decoder extends CanDataBaseDecorder {
    String TAG = "OD_Universal_Decoder->";

    private static final int DISMISS_ICON = 2;
    private IAir air_obj;
    private IAir air_obj_rear;
    protected CanAirWindowDisp mAirView = null;
    protected CanAirWindowDisp mAirView_rear = null;
    private OD_Universal_Data mCanbusData;
    private UIEQDataInfo mEqDataInfo = null;
    private FrontRadarWindow mFrontRadarView = null;
    private ITpms front_left_tpms;
    private ITpms front_right_tpms;
    private ITpms rear_left_tpms;
    private ITpms rear_right_tpms;
    private ITpms bk_tpms;

    private ArrayList<ITpms> tpmsList ;
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();

    int[][] Menu = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_tpms, R.string.TPMS},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_eq, R.string.main_careq},
            { R.drawable.can_info, R.string.main_carinfo },
    };

    int[] AIR_VISIBLE_ID = {
            R.id.air_set_air_off_on,
            R.id.air_set_ac,
            R.id.air_set_auto,
            R.id.air_set_fornt_heat,
            R.id.air_set_mode_add,
            R.id.air_set_mode_sub,
            R.id.air_set_dual,
            R.id.air_set_back_heat,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_left_chair_wind,
            R.id.air_set_right_chair_wind,
            R.id.air_set_wind_mode,
            R.id.air_set_rear,
            R.id.air_set_air_off_on_rear,
            R.id.air_set_auto_rear,
            R.id.air_set_wind_palle_rear,
            R.id.air_set_wind_pall_down_rear,
            R.id.air_set_wind_down_rear,
    };
    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_ac_max,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up,
            R.id.air_set_wind_down,
            R.id.air_set_wind_up_down,
    };
    int[] AIR_INVISIBLE_ID_REAR = {
            R.id.air_set_ac_rear,
            R.id.air_set_dual_rear,
            R.id.air_set_wind_up_rear,
            R.id.air_set_wind_up_down_rear,
            R.id.air_set_fornt_heat_rear,
            R.id.air_set_back_heat_rear,
    };

    public OD_Universal_Decoder(Context context) {
        super(context);
        mCanbusData = (OD_Universal_Data) getCanbusData();
        air_obj = new AIR();
        air_obj_rear = new AIR();
        air_obj.setVisibleID(AIR_VISIBLE_ID);
        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        air_obj.setInvisibleID_REAR(AIR_INVISIBLE_ID_REAR);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);

        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mDoorView = new CanDoorWindow(R.layout.door_layout);

        front_left_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
        front_right_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
        rear_left_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
        rear_right_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
        bk_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
        tpmsList = new ArrayList<ITpms>();

        if (mEqDataInfo == null) {
            mEqDataInfo = new UIEQDataInfo();
            mEqDataInfo.m_bMaxCurrVol = 40;
            mEqDataInfo.m_bMaxBalance = 21;
            mEqDataInfo.m_bMaxTre = 20;
            mEqDataInfo.m_bMaxBass = 20;
            mEqDataInfo.m_bMaxMid = 20;

            mEqDataInfo.m_bMinTre = 1;
            mEqDataInfo.m_bMinBass = 1;
            mEqDataInfo.m_bMinMid = 1;
            mEqDataInfo.m_bMinBalance = 1;
            mEqDataInfo.m_bHaveMute = false;
            mEqDataInfo.m_bHaveReset = false;
            mEqDataInfo.m_bHaveBoom = false;
            mEqDataInfo.m_bHaveSpeedOfLinkage = true;
            mEqDataInfo.m_bHaveSurroundSound = true;
            mEqDataInfo.m_bHaveOnOffTemp = false;
            mEqDataInfo.title_sourround = getStr(R.string.bnr_jp_hr_eq);
            mEqDataInfo.setOnClickInterface(new EqPageOnClick());
        }

        mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
            @Override
            public void OnTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    byte[] data = new byte[8];
                    data[0] = (byte) 0xCC;
                    data[1] = 0x06;
                    data[2] = 0x01;
                    data[3] = Util.HiByte((char) event.getX());
                    data[4] = Util.LoByte((char) event.getX());
                    data[5] = (byte) (Util.HiByte((char) event.getY())*600/768);
                    data[6] = (byte) (Util.LoByte((char) event.getY())*600/768);
                    data[7] = 0x00;// 保留
                    sendCmdToCan(data, data.length);
                }
                else if( event.getAction() == MotionEvent.ACTION_DOWN){
                    ImageButton camera_close = (ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                    camera_close.setVisibility(View.VISIBLE);
                    camera_close = null;

                    mHandler.removeMessages(DISMISS_ICON);
                    mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
                }
            }
        });
        initSetting();
    }

    @Override
    public int[][] getMainMenuItemData() {
        return Menu;
    }

    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    @Override
    public ArrayList<ITpms> getTpms() {
        return tpmsList;
    }

    public Object getPageDataInfo() {
        return mEqDataInfo;
    }

    public ArrayList<ICarInfoItem> getCarInfoList() {
        return myCarInfoList;
    }

    @Override
    public void RequestData() {
        sendStringCmd("900121");
        sendStringCmd("900128");
        sendStringCmd("900123");
        sendStringCmd("90017f");
    }

    public void sendStringCmd(String str) {
        byte[] cmdArr = null;
        cmdArr = ConvertHelper.hexString2ByteArray(str);
        sendCmdToCan(cmdArr, cmdArr.length);
        cmdArr = null;
    }

    @Override
    public CanBaseData getCanbusData() {
        if (mCanbusData == null) {
            mCanbusData = new OD_Universal_Data();
            return mCanbusData;
        }
        return mCanbusData;
    }

    private byte[] airArr = null;
    private byte[] airArr_rear = null;
    private byte[] eqArr = null;
    @Override
    public boolean ParseData(byte[] pData, int size) {
        Log.i(TAG,"ParseData pData[0]=="+pData[0]);
        switch (pData[0]) {
            case 0x19:   //读取配置信息(功能信息)
                break;
            case 0x20:
            case 0x46:
                if(pData[0] == 0x20) {
                    if (pData[2] == 0x57 || pData[2] == 0x58 || pData[2] == 0x59 || pData[2] == 0x5A) {
                        if (pData[2] == 0x57) {
                            goToOffset(pData[3] & 0xff, OpandoraKeyIndex.KEY_VOL_ADD);
                        } else if (pData[2] == 0x58) {
                            goToOffset(pData[3] & 0xff, OpandoraKeyIndex.KEY_VOL_DEC);
                        } else if (pData[2] == 0x59) {
                            goToOffset(pData[3] & 0xff, OpandoraKeyIndex.KEY_SMART_CW);
                        } else if (pData[2] == 0x5A) {
                            goToOffset(pData[3] & 0xff, OpandoraKeyIndex.KEY_SMART_CW);
                        }
                        return false;
                    }
                }else if(pData[0] == 0x46) {
                    if (pData[2] == 0x01 || pData[2] == 0x02 || pData[2] == 0x03 || pData[2] == 0x04) {
                        if (pData[2] == 0x01) {
                            goToOffset(pData[3] & 0xff, OpandoraKeyIndex.KEY_VOL_ADD);
                        } else if (pData[2] == 0x02) {
                            goToOffset(pData[3] & 0xff, OpandoraKeyIndex.KEY_VOL_DEC);
                        } else if (pData[2] == 0x03) {
                            goToOffset(pData[3] & 0xff, OpandoraKeyIndex.KEY_SMART_CW);
                        } else if (pData[2] == 0x04) {
                            goToOffset(pData[3] & 0xff, OpandoraKeyIndex.KEY_SMART_CCW);
                        }
                        return false;
                    }
                }
                readKeyInfo(pData, size);
                break;
            case 0x21:
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                readAirInfo(pData, size);
                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x22:
                readRearRadar(pData, size);
                break;
            case 0x23:
                readFrontRadar(pData, size);
                break;
            case 0x24:
                readDoorInfo(pData, size);
                break;
            case 0x25:
                if (!Util.checkDiff(pData, airArr_rear, pData[1], 2)) {
                    return false;
                }
                readAirInfo_Rear(pData, size);
                airArr_rear = pData;
                break;
            case 0x29:
                readAngleInfo(pData, size);
                break;
            case 0x38:          //凑数据验证，OK
                readTpmsInfo(pData, size);
                mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
                NotifyUI(mCanbusData, MyContants.TYRE_BK);
                break;
            case 0x39:
                readTpmsWarnInfo(pData, size);
                mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
                NotifyUI(mCanbusData, MyContants.TYRE_BK);
                break;
            case 0x40:
            case 0x41:  //编码解析
                readSettingInfo(pData, size);
                break;
            case 0x42:
                break;
            case 0x43:       //数据正确
                read360Info(pData, size);
                break;
            case 0x44:      //数据正确，验证OK,反控无数据回调
                if (!Util.checkDiff(pData, eqArr, pData[1], 2)) {
                    return false;
                }
                readEqInfo(pData, size);
                eqArr = pData;
                break;
            case 0x45:  //模拟器无
                readCarInfo(pData, size);
                mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x7f:
                updateVersionInfo(mCanbusData,pData, size);
                break;
        }
        return false;
    }

    /**
     * @param pData
     * @param size
     */
    private void readKeyInfo(byte[] pData, int size) {
        release_type = 1;
        if ((pData[3] & 0xff) != 0) {
            press_type = 1;
            handleSWCPress(pData);
        } else if ((pData[3] & 0xff) == 0) {
            handleSWCRelease(mCurrentSWCKeyCode);
        }
    }

    int old_outdoor_data = 0;
    private void readAirInfo(byte[] pData, int size) {
        air_obj.airPower(Util.getData(pData[2], 7, 7));
        air_obj.AC(Util.getData(pData[2], 6, 6));
        if (Util.getData(pData[2], 5, 5) == 0) {
            air_obj.cycleMode(2);
        } else if (Util.getData(pData[2], 5, 5) == 1) {
            air_obj.cycleMode(1);
        }
        air_obj.setZone(Util.getData(pData[2], 4, 4));
        air_obj.autoMode(Util.getData(pData[2], 3, 3));
        air_obj.dual(Util.getData(pData[2], 2, 2));
        air_obj.rearDisFog(Util.getData(pData[2], 1, 1));
        air_obj.frontDisFog(Util.getData(pData[2], 0, 0));
        air_obj.windMode(dealWindMode(pData[3]));
        air_obj.windLevelMax(7);
        air_obj.windLevel(pData[4]);
        if (pData[4] == 0) {
            air_obj.airPower(0);
        }
        air_obj.setLeftTemp(dealAirTemp(pData[5]));
        air_obj.setRightTemp(dealAirTemp(pData[6]));
        if (Util.getData(pData[7], 7, 7) == 1) {
            air_obj.leftChairHeat(Util.getData(pData[7], 4, 6));
            air_obj.rightChairHeat(Util.getData(pData[7], 0, 3));
        }

        float outdoorTemp = (Util.get1byteToShort(pData[8]) - 40);
        int outdoorData = Util.get1byteToShort(pData[8]);
        if (outdoorData != old_outdoor_data) {
            if ((pData[8] & 0xff) == 0xff) {
                mCanbusData.outdoortemp = "--"
                        + mServiceContext.getString(R.string.Centigrade);
            } else if ((pData[8] & 0xff) == 0xfe) {
                mCanbusData.outdoortemp = "";
            } else {
                mCanbusData.outdoortemp = String.format("%.1f", outdoorTemp)
                        + mServiceContext.getString(R.string.Centigrade);
            }
            mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
            NotifyUI(mCanbusData, pData[1]);
            old_outdoor_data = outdoorData;
            return;
        }

        if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() >= 0)
                && CanApp.air_show) {
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }
    }

    private void readAirInfo_Rear(byte[] pData, int size) {
        air_obj_rear.windMode(dealWindMode_Rear( Util.getData(pData[2], 7, 7),
                Util.getData(pData[2], 6, 6)));
        air_obj_rear.autoMode(Util.getData(pData[2], 5, 5));
        air_obj_rear.windLevelMax(7);
        air_obj_rear.windLevel(Util.getData(pData[2], 0, 3));
        if (Util.getData(pData[2], 0, 3) == 0) {
            air_obj_rear.airPower(0);
        } else {
            air_obj_rear.airPower(1);
        }
        air_obj_rear.setLeftTemp(dealAirTemp(pData[3]));
        air_obj_rear.setRightTemp("REAR");

        if ((air_obj_rear.getPowerFlag() == 1 || air_obj_rear.getWind_level() >= 0)
                && CanApp.air_show) {
            mAirView_rear.Refresh();
        } else {
            if (mAirView_rear.getShow()) {
                mAirView_rear.HideMsg();
            }
        }
    }

    /**
     * @param direction -1 表示右 1表示左
     */
    private void readAngleInfo(byte[] pData, int size) {
        int eps = 0;
        int direction = 0;
        short tmpdata = (short) (((Util.getData(pData[2], 0, 6)) << 8) + (pData[3] & 0xFF));
        int tag = Util.getData(pData[2], 7, 7);
        if (tag == 1) {
            direction = -1;
            eps = (int) ((tmpdata * 54.0) / 0x1518);
        } else {
            direction = 1;
            eps = (int) ((tmpdata * 54.0) / 0x1518);
        }
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
    }

    /**
     * @param pData
     * @param size
     */
    private void readTpmsInfo(byte[] pData, int size) {
        mCanbusData.m_bFLtemp = dealTemp(pData[3]);
        mCanbusData.m_bFRtemp = dealTemp(pData[4]);
        mCanbusData.m_bRLtemp = dealTemp(pData[5]);
        mCanbusData.m_bRRtemp = dealTemp(pData[6]);
        mCanbusData.m_bFLpres = dealPress(pData[7], pData[11]);
        mCanbusData.m_bFRpres = dealPress(pData[8], pData[11]);
        mCanbusData.m_bRLpres = dealPress(pData[9], pData[11]);
        mCanbusData.m_bRRpres = dealPress(pData[10], pData[11]);
    }

    private String dealTemp(int tempData) {
        String tempResult = "";
        if ((tempData & 0xFF) ==  0xFF) {
            tempResult = "--";
        } else {
            tempResult = (tempData & 0xff) - 40 + "℃";
        }
        return tempResult;
    }

    private String dealPress(int pressData,int unit) {
        String pressResult = "";
        if(pressData == 0xFF){
            pressResult = "";
        }else {
            if(unit == 0) {
                pressResult = String.format("%.1f", pressData *0.1f)
                        + mServiceContext.getString(R.string.bar);
            }else  if(unit == 1) {
                pressResult = String.format("%.1f", pressData *0.5f)
                        + mServiceContext.getString(R.string.psi);
            }else  if(unit == 2) {
                pressResult = String.format("%.1f", pressData *10.0f)
                        + mServiceContext.getString(R.string.kPa);
            }
        }
        return pressResult;
    }

    /**
     * @param pData
     * @param size
     */
    private void readTpmsWarnInfo(byte[] pData, int size) {
        mCanbusData.flTempAbnomal = Util.getData(pData[2], 7);
        mCanbusData.flLowPressAlarm = Util.getData(pData[2], 6);
        mCanbusData.flHighPressAlarm = Util.getData(pData[2], 5);
        mCanbusData.frTempAbnomal = Util.getData(pData[2], 4);
        mCanbusData.frLowPressAlarm = Util.getData(pData[2], 3);
        mCanbusData.frHighPressAlarm = Util.getData(pData[2], 2);

        mCanbusData.rrTempAbnomal = Util.getData(pData[3], 7);
        mCanbusData.rrLowPressAlarm = Util.getData(pData[3], 6);
        mCanbusData.rrHighPressAlarm = Util.getData(pData[3], 5);
        mCanbusData.rlTempAbnomal = Util.getData(pData[3], 4);
        mCanbusData.rlLowPressAlarm = Util.getData(pData[3], 3);
        mCanbusData.rlHighPressAlarm = Util.getData(pData[3], 2);
    }

    ISettingItem item_lang_setting = new SettingItem();
    ISettingItem item_wellcome_light = new SettingItem();
    ISettingItem item_atmosphere_light = new SettingItem();
    ISettingItem item_follow_light = new SettingItem();
    ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
    IMenuItem menuSetting = new MenuItem();

    String lang_setting[][]=
            {{getStr(R.string.HDF1_CN),getStr(R.string.HDF1_EN) }
                    ,{"81020100","81020101" }};
    String wellcome_light[][]=
            {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
                    ,{"C9020201","C9020202" }};
    String atmosphere_light[][]=
            {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
                    ,{"C9020401","C9020402" }};
    String follow_light[][]=
            {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
                    ,{"C9020501","C9020502" }};

    private void initSetting() {
        item_lang_setting.setItemTitle(getStr(R.string.HDF1_Language));
        item_lang_setting.setItemDialogStr(lang_setting);
        item_wellcome_light.setItemTitle(getStr(R.string.Peugeot_WelcomeLight));
        item_wellcome_light.setItemDialogStr(wellcome_light);
        item_atmosphere_light.setItemTitle(getStr(R.string.Peugeot_AtmosphereLight));
        item_atmosphere_light.setItemDialogStr(atmosphere_light);
        item_follow_light.setItemTitle(getStr(R.string.hw_cq_follow_home));
        item_follow_light.setItemDialogStr(follow_light);
        settingList.clear();
        settingList = addToSettingItem(settingList, item_lang_setting);
        settingList = addToSettingItem(settingList, item_wellcome_light);
        settingList = addToSettingItem(settingList, item_atmosphere_light);
        settingList = addToSettingItem(settingList, item_follow_light);

        menuSetting.setMenuTitle(getStr(R.string.hw_chAn_menu_setting));
        menuSetting.setSettingItem(settingList);
        allMenu = addToMenu(allMenu, menuSetting);
    }

    private void readSettingInfo(byte[] pData, int size) {
        initSetting();
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }


    /**
     * @param pData
     * @param size
     */
    private void read360Info(byte[] pData, int size) {
        if(pData[2] == 1) {
            mCanbusData.set360Status(true);
            handle360Video(true);
        }else if(pData[2] == 0) {
            mCanbusData.set360Status(false);
            handle360Video(false);
        }

        if(pData[3] == 1) {
            mCanbusData.setRightRadio(true);
            handleRightVideo(true);
        }else if(pData[3] == 0) {
            mCanbusData.setRightRadio(false);
            handleRightVideo(false);
        }
    }

    private int getEQSetting(byte index) {
        int Rid = R.string.space;
        switch (index) {
            case 0:
                Rid = R.string.close;
                break;
            case 1:
                Rid = R.string.open;
                break;
            case 2:
                Rid = R.string.bnr_jp_low;
                break;
            case 3:
                Rid = R.string.bnr_jp_mid;
                break;
            case 4:
                Rid = R.string.bnr_jp_high;
                break;
            default:
                break;
        }
        return Rid;
    }

    private void readEqInfo(byte[] pData, int size) {
        mEqDataInfo.m_bCurrVol = (byte) (pData[2]);
        mEqDataInfo.m_bTre = (byte) (pData[3]);
        mEqDataInfo.m_bMid = (byte) (pData[4]);
        mEqDataInfo.m_bBass = (byte) (pData[5]);
        mEqDataInfo.m_bBal = (byte) (pData[6]);
        mEqDataInfo.m_bFad = (byte) (pData[7]);
        mEqDataInfo.m_bSurroundSound = (byte) pData[8];
        mEqDataInfo.m_bSpeedOfLinkage = (byte) pData[9];
        mEqDataInfo.m_bSpeedOfLinkageRid = getEQSetting(mEqDataInfo.m_bSpeedOfLinkage);

        Log.i(TAG, "ReadEqInfo m_bBal " + mEqDataInfo.m_bBal);
        Log.i(TAG, "ReadEqInfo m_bFad " + mEqDataInfo.m_bFad);
        Log.i(TAG, "ReadEqInfo bass " + mEqDataInfo.m_bBass);
        Log.i(TAG, "ReadEqInfo m_bMid " + mEqDataInfo.m_bMid);
        Log.i(TAG, "ReadEqInfo m_bTre " + mEqDataInfo.m_bTre);
        Log.i(TAG, "ReadEqInfo m_bCurrVol " + mEqDataInfo.m_bCurrVol);
        mCanbusData.setRefreshType(CanBaseData.CanEQType);
        NotifyUI(mCanbusData, pData[1]);
    }

    int old_door_data;
    private void readDoorInfo(byte[] pData, int size){
        mDoorView.mFront = Util.getData(pData[2],2);
        mDoorView.mRear = Util.getData(pData[2],3);
        mDoorView.mRearLeft = Util.getData(pData[2],4);
        mDoorView.mRearRight = Util.getData(pData[2],5);
        mDoorView.mFrontLeft = Util.getData(pData[2],6);
        mDoorView.mFrontRight = Util.getData(pData[2],7);

        int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
                + mDoorView.mFrontLeft + mDoorView.mFrontRight
                + mDoorView.mRearLeft + mDoorView.mRearRight;

        if (nIsHasOneOpen == 0 ) {
            mDoorView.HideMsg();
        } else {
            if(old_door_data != Util.getData(pData[2], 2,7))
                mDoorView.RefreshWithoutTimeout();
        }
        old_door_data = Util.getData(pData[2], 2,7);
    }

    ICarInfoItem item_seat_belt = null;
    ICarInfoItem item_car_door = null;
    ICarInfoItem item_handbrake = null;
    ICarInfoItem item_gear_position = null;
    ICarInfoItem item_battery_voltage = null;
    ICarInfoItem item_total_mileage = null;
    ICarInfoItem item_current_mileage = null;
    ICarInfoItem item_turn_information = null;
    ICarInfoItem item_average_fuel = null;
    ICarInfoItem item_light_near = null;
    ICarInfoItem item_light_far = null;
    ArrayList<ICarInfoItem> myCarInfoList = null;
    private void readCarInfo(byte[] pData, int size) {
        if (myCarInfoList == null) {
            myCarInfoList = new ArrayList<ICarInfoItem>();
        }
        if(item_seat_belt==null){
             item_seat_belt = new CarInfoItem();
             item_car_door = new CarInfoItem();
             item_handbrake = new CarInfoItem();
             item_gear_position = new CarInfoItem();
             item_battery_voltage = new CarInfoItem();
             item_total_mileage = new CarInfoItem();
             item_current_mileage = new CarInfoItem();
             item_turn_information = new CarInfoItem();
             item_average_fuel = new CarInfoItem();
             item_light_near = new CarInfoItem();
             item_light_far = new CarInfoItem();
        }
        item_seat_belt.setTitle(getStr(R.string.ODB_Belts));
        if(Util.getData(pData[2],7,7) == 0) {
            item_seat_belt.setValue(getStr(R.string.belt_no));
        }else {
            item_seat_belt.setValue(getStr(R.string.belt_ok));
        }
        if (!myCarInfoList.contains(item_seat_belt)) {
            myCarInfoList.add(item_seat_belt);
        }

        item_car_door.setTitle(getStr(R.string.Peugeot_door));
        if(Util.getData(pData[2],6,6) == 0) {
            item_car_door.setValue(getStr(R.string.belt_no));
        }else {
            item_car_door.setValue(getStr(R.string.belt_ok));
        }
        if (!myCarInfoList.contains(item_car_door)) {
            myCarInfoList.add(item_car_door);
        }

        item_handbrake.setTitle(getStr(R.string.bnr_ford_hand_park));
        if(Util.getData(pData[2],5,5) == 0) {
            item_handbrake.setValue(getStr(R.string.bnr_ford_hand_park_0));
        }else {
            item_handbrake.setValue(getStr(R.string.bnr_ford_hand_park_1));
        }
        if (!myCarInfoList.contains(item_handbrake)) {
            myCarInfoList.add(item_handbrake);
        }

        item_gear_position.setTitle(getStr(R.string.jeep_gearinfo));
        if(Util.getData(pData[2],0,3) == 0) {
            item_gear_position.setValue(getStr(R.string.od_carinfo_p));
        }else if(Util.getData(pData[2],0,3) == 1) {
            item_gear_position.setValue(getStr(R.string.od_carinfo_r));
        }  else if(Util.getData(pData[2],0,3) == 2) {
            item_gear_position.setValue(getStr(R.string.od_carinfo_n));
        }else if(Util.getData(pData[2],0,3) == 3) {
            item_gear_position.setValue(getStr(R.string.od_carinfo_d));
        }else if(Util.getData(pData[2],0,3) == 4) {
            item_gear_position.setValue(getStr(R.string.od_carinfo_l));
        }
        if (!myCarInfoList.contains(item_gear_position)) {
            myCarInfoList.add(item_gear_position);
        }

        item_battery_voltage.setTitle(getStr(R.string.hw_haval_volt));
        item_battery_voltage.setValue(String.format("%.1f", (pData[3]&0xff)*0.1f) + "V");
        if (!myCarInfoList.contains(item_battery_voltage)) {
            myCarInfoList.add(item_battery_voltage);
        }

        item_total_mileage.setTitle(getStr(R.string.xbs_totalTrip));
        item_total_mileage.setValue((pData[4]&0xff)*65536
                + (pData[5]&0xff)*256 + (pData[6]&0xff) + "KM");
        if (!myCarInfoList.contains(item_total_mileage)) {
            myCarInfoList.add(item_total_mileage);
        }

        item_current_mileage.setTitle(getStr(R.string.endurance_mileage));
        item_current_mileage.setValue((pData[7]&0xff)*256 + (pData[8]&0xff) + "KM");
        if (!myCarInfoList.contains(item_current_mileage)) {
            myCarInfoList.add(item_current_mileage);
        }

        item_turn_information.setTitle(getStr(R.string.turn_signal_information));
        if(pData[9] == 0) {
            item_turn_information.setValue(getStr(R.string.close));
        }else if(pData[9] == 1) {
            item_turn_information.setValue(getStr(R.string.hw_chAn_left_light));
        }else if(pData[9] == 2) {
            item_turn_information.setValue(getStr(R.string.hw_chAn_right_light));
        }
        if (!myCarInfoList.contains(item_turn_information)) {
            myCarInfoList.add(item_turn_information);
        }

        item_average_fuel.setTitle(getStr(R.string.raise_average_oil));
        if((pData[9]&0xFFFF) == 0xFFFF) {
            item_average_fuel.setValue("--");
        }else {
            item_average_fuel.setValue((pData[10] & 0xff) * 256 +
                    (String.format("%.1f", (pData[11] & 0xff)*0.1f )) + "L/100KM");
        }
        if (!myCarInfoList.contains(item_average_fuel)) {
            myCarInfoList.add(item_average_fuel);
        }

        item_light_near.setTitle(getStr(R.string.raise_lightbub6));
        if(Util.getData(pData[12],7,7) == 0) {
            item_light_near.setValue(getStr(R.string.close));
        }else {
            item_light_near.setValue(getStr(R.string.open));
        }
        if (!myCarInfoList.contains(item_light_near)) {
            myCarInfoList.add(item_light_near);
        }

        item_light_far.setTitle(getStr(R.string.raise_lightbub5));
        if(Util.getData(pData[12],6,6) == 0) {
            item_light_far.setValue(getStr(R.string.close));
        }else {
            item_light_far.setValue(getStr(R.string.open));
        }
        if (!myCarInfoList.contains(item_light_far)) {
            myCarInfoList.add(item_light_far);
        }
    }



    /**
     * @param pData
     * @param size
     */
    private void readFrontRadar(byte[] pData, int size) {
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
    private void readRearRadar(byte[] pData, int size) {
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
        if (radarData == 0) {
            level = 8;
        } else if (radarData == 1) {
            level = 7;
        } else if (radarData == 2) {
            level = 5;
        } else if (radarData == 3) {
            level = 3;
        } else if (radarData == 4) {
            level = 1;
        }
        return level;
    }

    private int dealWindMode(int data) {
        switch(data) {
            case 0x00:
                return 0;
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
            case 0x06:
                return MyContants.WM_UP_PARALLEL;
            case 0x07:
                return MyContants.WM_UP_PARALLEL_DOWN;
            default:
                break;
        }
        return 0;
    }

    private int dealWindMode_Rear(int dataDown,int dataUp) {
        if(dataDown == 0 && dataUp == 0) {
            return 0;
        }else if(dataDown == 1 && dataUp == 0) {
            return MyContants.WM_DOWN;
        }else if(dataDown == 0 && dataUp == 1) {
            return MyContants.WM_PARALLEL;
        }else if(dataDown == 1 && dataUp == 1) {
            return MyContants.WM_PARALLEL_DOWN;
        }
        return 0;
    }

    private String dealAirTemp(int data) {
        String temp = "";
        if(data == 0x00) {
            temp = "LO";
        }else if(data == 0x23) {
            temp = "HI";
        }else {
            temp = 15 + data*0.5f + "";
        }
        return temp;
    }

    @Override
    public void handleSWCPress(int keycode) {

    }

    public void handleSWCPress(byte[] pData) {
        if(mCurrentSWCKeyCode != 0
                ||mbSWCLongPress==true){
            return;
        }
        mbSWCLongPress = false;
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mHandler.removeMessages(SWC_LONG_PRESS);

        if(pData[0] == 0x20) {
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
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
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
                    break;
                case 0x0B: 
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                     
                    break;
                case 0x0C:
                    if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                    } else {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                        mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                    }
                    break;
                case 0x0D:
                    if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
                            || BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL
                            || BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                    } else {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                        mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                    }
                    break;
                case 0x0E:
                    if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
                            || BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL
                            || BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                    } else {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                        mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                    }
                    break;
                case 0x0F:
                    if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                    } else {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                        mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                    }
                    break;
                case 0x10:
                    if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
                            || BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL
                            || BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                    } else {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                    }
                    break;
                case 0x11:
                    if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                    } else {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                        mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                    }
                    break;
                case 0x12:
                    if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                    } else {
                         mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                        
                    }
                    break;
                case 0x30:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_0;
                    break;
                case 0x31:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_1;
                    break;
                case 0x32:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_2;
                    break;
                case 0x33:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_3;
                    break;
                case 0x34:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_4;
                    break;
                case 0x35:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_5;
                    break;
                case 0x36:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_6;
                    break;
                case 0x37:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_7;
                    break;
                case 0x38:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_8;
                    break;
                case 0x39:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_9;
                    break;

                case 0x3C:
                    if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                            BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                    } else {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                    }
                    break;
                case 0x3D:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                    break;
                case 0x3E:  //BACK
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                    break;
                case 0x40:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                    break;
                case 0x41:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
                    break;
                case 0x42:  //SET
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                    break;
                case 0x43:  //MobileMapping
                    if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                            BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                    } else {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                    }
                    break;
                case 0x44:  //AST(收音收台)
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AS;
                    break;
                case 0x45:  //SCAN(收音预览电台)
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SCAN;
                    break;
                case 0x46:  //FM
                case 0x47:  //AM
                case 0x48:  //BAND(RADIO)
                    Util.goToBand(mServiceContext);
                    break;
                case 0x4A:
                case 0x4D:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                    break;
                case 0x49:
                case 0x4C:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                    break;
                case 0x4B:  //SEL
                     mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                    break;
                case 0x50:  //OK,DSP
//                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                    break;
                case 0x51:  //MEDIA,COLOCK
//                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_SETTINGS;
                    break;
                case 0x4E:  //AUX
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
                    break;
                case 0x4F:  //SOUND
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                    break;
                case 0x52:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                    break;
                case 0x53:  //SETUP
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                    break;
                case 0x54:  //USB
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                    break;
                case 0x55:  //SREEN OFF(关屏)
                case 0x56:  //POWER
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                case 0x60:  //360
                    if(!mCanbusData.get360Status()) {
                        mCanbusData.set360Status(true);
                        handle360Video(true);
                    }else {
                        mCanbusData.set360Status(false);
                        handle360Video(false);
                    }
                    break;
                case 0x61:  //右视
                    if(!mCanbusData.getRightRadio()) {
                        mCanbusData.setRightRadio(true);
                        handleRightVideo(true);
                    }else {
                        mCanbusData.setRightRadio(false);
                        handleRightVideo(false);
                    }
                    break;
                case 0x62:  //空调
                    dealAirSet();
                    break;

                default:
                    mCurrentSWCKeyCode = 0;
                    break;
            }
        }else if(pData[0] == 0x46) {
            switch (pData[2]) {
                case 0x05:  //SEL
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                    break;
                case 0x06:  //手机互联
                    if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                            BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                    } else {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                    }
                    break;
                case 0x07:  //power
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                    break;

                    default:
                        break;
            }
        }
    }

    /**
     * 按下的方控和释放的方控类型 不一致 则return。
     * 1:为 方控。
     * 2:为 面板。
     */
    private int press_type = -1;
    private int release_type = -1;
    @Override
    public void handleSWCRelease(int keycode) {
        if(mCurrentSWCKeyCode == 0 ||this.press_type != release_type){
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
        press_type = -1;
        release_type = -1;
    }

    @Override
    public void HandleCanbusMessage(Message msg) {

    }

    @Override
    public synchronized void ModeChangCallBack(int curMode, String arg1) {
        // TODO Auto-generated method stub
        byte[] pData = new byte[10];
        pData[0] = (byte) 0xC6;
        pData[1] = (byte)0x0E;
        switch (mCurMode) {
            case AppMode.TUNER:
                RadioInfo();
                return;
            case AppMode.MUSIC:
                pData[2] = 0x02;
                break;
            case AppMode.BTA2DP:
                 pData[2] = 0x04;
                break;
            case AppMode.IPOD:
                pData[2] = 0x05;
                break;
            case AppMode.AUX:
                pData[2] = 0x07;
                 break;
            case AppMode.BTHFP:
                pData[2] = 0x09;
                break;
            case AppMode.VIDEO:
                pData[2] = 0x1F;
                break;
            default:
                return;
        }
        for(int i=3; i<10; i++){
            pData[i] = 0;
        }
        sendCmdToCan(pData, pData.length);
    }

    private String preMediaTitle = null;
    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {
        // TODO Auto-generated method stub
        if(preMediaTitle != null){
            if(preMediaTitle.equals(MediaInfo.MediaInfo_mTitle)){
                return;
            }
        }
        preMediaTitle = MediaInfo.MediaInfo_mTitle;

        byte[] ID3data = new byte[34];
        ID3data[0] = (byte) 0x70;
        ID3data[1] = (byte) 0x1F;   //30+1
        ID3data[2] = (byte) 0x12;   //UTF-8
        if (MediaInfo.MediaInfo_mTitle.length() > 0) {
            try {
                int len = MediaInfo.MediaInfo_mTitle.getBytes("UTF-8").length;
                byte[] TitleArray = new byte[len];
                if (TitleArray != null) {
                    TitleArray = MediaInfo.MediaInfo_mTitle.getBytes("UTF-8");
                    if (TitleArray.length > 30) {
                        System.arraycopy(TitleArray, 0, ID3data, 3, 30);
                    } else {
                        System.arraycopy(TitleArray, 0, ID3data, 3,TitleArray.length);
                    }
                }
            } catch (UnsupportedEncodingException e) {
                // // TODO Auto-generated catch block
                e.printStackTrace();
            }
            ID3data[33] = 0;
            for (int j = 3; j < 33; j++) {
                ID3data[33] += ID3data[j];
            }
            ID3data[33] =(byte) (ID3data[33]^0xFF);

        } else {
            for (int j = 3; j < ID3data.length; j++) {
                ID3data[j] = 0x00;
            }
        }
        if (mCurMode == AppMode.MUSIC) {
            sendCmdToCan(ID3data, ID3data.length);
        }
        Arrays.fill(ID3data, (byte) 0x00);
        mHandler.postDelayed(new Runnable() {

            @Override
            public void run() {
                // TODO Auto-generated method stub
                byte[] data = new byte[34];
                data[0] = (byte) 0x71;
                data[1] = (byte) 0x1F;//30+1
                data[2] = (byte) 0x12;
                if (MediaInfo.MediaInfo_mAlbum.length() > 0) {
                    try {
                        int len = MediaInfo.MediaInfo_mAlbum.getBytes("UTF-8").length;
                        byte[] TitleArray = new byte[len];
                        if (TitleArray != null) {
                            TitleArray = MediaInfo.MediaInfo_mAlbum.getBytes("UTF-8");
                            if (TitleArray.length > 30) {
                                System.arraycopy(TitleArray, 0, data, 3, 30);
                            } else {
                                System.arraycopy(TitleArray, 0, data, 3,TitleArray.length);
                            }
                        }
                    } catch (UnsupportedEncodingException e) {
                        // // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                    data[33] = 0;
                    for (int j = 3; j < 33; j++) {
                        data[33] += data[j];
                    }
                    data[33] =(byte) (data[33]^0xFF);

                } else {
                    for (int j = 3; j < data.length; j++) {
                        data[j] = 0x00;
                    }
                }
                if (mCurMode == AppMode.MUSIC) {
                    sendCmdToCan(data, data.length);
                }
            }
        }, 350);

    }

    @Override
    public boolean RadioInfo() {
        return false;
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {

    }

    @Override
    public void eqBalanceInfoChang() {

    }

    public IAir getAirBean() {
        if(air_obj == null) {
            air_obj = new AIR();
        }
        return air_obj;
    }

    public IAir getAirBean_rear(){
        if (air_obj_rear == null) {
            air_obj_rear = new AIR();
        }
        return air_obj_rear;
    }

    public CanAirWindowDisp getAirWindow() {
        if(mAirView == null) {
            mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
        }
        return  mAirView;
    }
    public CanAirWindowDisp getAirWindow_rear() {
        if (mAirView_rear == null) {
            mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all,
                    air_obj_rear);
        }
        return mAirView_rear;
    }

    public boolean callBackOnTouch(View v, MotionEvent event) {
        switch (v.getId()) {
            case R.id.air_set_air_off_on:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("C7021000");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C7021001");
                }
                break;
            case R.id.air_set_ac:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("C7021100");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C7021101");
                }
                break;
            case R.id.air_set_auto:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("C7021200");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C7021201");
                }
                break;
            case R.id.air_set_cycle_btn:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("C7021300");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C7021301");
                }
                break;
            case R.id.zone:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("C7021400");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C7021401");
                }
                break;
            case R.id.air_set_fornt_heat:
                 if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("C7021500");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C7021501");
                }
                 break;
            case R.id.air_set_mode_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                        sendStringCmd("C7021600");
                    } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        sendStringCmd("C7021601");
                    }
                break;
            case R.id.air_set_mode_sub:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("C7021700");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C7021701");
                }
                break;
            case R.id.air_set_dual:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("C7021800");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C7021801");
                }
                break;
            case R.id.air_set_fan_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("C7021C00");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C7021C01");
                }
                break;
            case R.id.air_set_fan_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("C7021D00");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C7021D01");
                }
                break;
            case R.id.air_set_left_t_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("C7021E00");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C7021E01");
                }
                break;
            case R.id.air_set_left_t_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("C7021F00");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C7021F01");
                }
                break;
            case R.id.air_set_right_t_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("C7022000");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C7022001");
                }
                break;
            case R.id.air_set_right_t_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("C7022100");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C7022101");
                }
                break;
            case R.id.air_set_back_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("C7022200");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C7022201");
                }
                break;
            case R.id.air_set_left_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("C7022200");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C7022201");
                }
                break;
            case R.id.air_set_right_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("C7022300");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C7022301");
                }
                break;
            case R.id.air_set_left_chair_wind:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("C7022400");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C7022401");
                }
                break;
            case R.id.air_set_right_chair_wind:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("C7022500");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C7022501");
                }
                break;

            case R.id.air_set_air_off_on_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("C8021000");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C8021001");
                }
                break;
            case R.id.air_set_auto_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("C8021200");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C8021201");
                }
                break;
            case R.id.air_set_wind_palle_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("C8021800");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C8021801");
                }
                break;
            case R.id.air_set_wind_pall_down_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("C8021900");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C8021901");
                }
                break;
            case R.id.air_set_wind_down_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("C8021A00");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C8021A01");
                }
                break;
            case R.id.air_set_fan_add_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("C8021C00");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C8021C01");
                }
                break;
            case R.id.air_set_fan_dec_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("C8021D00");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C8021D01");
                }
                break;
            case R.id.air_set_left_t_add_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("C8021E00");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C8021E01");
                }
                break;
            case R.id.air_set_left_t_dec_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("C8021F00");
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C8021F01");
                }
                break;

            default:
                break;
        }
        return super.callBackOnTouch(v, event);
    }

    @Override
    public void AccOffOnStatus(int AccOn) {
        super.AccOffOnStatus(AccOn);
        // acc 上电时，发送时间信息。
        if (AccOn == 1) {
            sendTimeInfo();
        }
    }

    @Override
    public void TimeChangCallBack() {
        super.TimeChangCallBack();
        sendTimeInfo();
    }

    Time time = null;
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
            timeFormat = 0x00;      //24H
        } else {
            timeFormat = 1;         //12H
        }
        if (time == null) {
            time = new Time();
            ca = new GregorianCalendar();
        }

        time.setToNow();
        byte[] srcCmd = new byte[7];
        for (int index = 0; index < srcCmd.length; index++) {
            srcCmd[index] = 0x00;
        }

        srcCmd[0] = (byte) 0xCA;
        srcCmd[1] = (byte) 0x05;
        srcCmd[2] = (byte) (calendar.get(Calendar.YEAR) - 2000);
        srcCmd[3] = (byte) (calendar.get(Calendar.MONTH) + 1);
        srcCmd[4] = (byte) calendar.get(Calendar.DATE);
        srcCmd[5] = (byte) ((time.hour & 0x7F) | timeFormat << 7);
        srcCmd[6] = (byte) time.minute;
        sendCmdToCan(srcCmd, srcCmd.length);
        srcCmd = null;
        time = null;
    }

    class EqPageOnClick implements UIEQDataInfo.OnClickInterface {
        @Override
        public void onClick(View v) {
            byte[] data = new byte[0x04];
            data[0] = (byte) 0xCB;
            data[1] = (byte) 0x02;

            switch (v.getId()) {
                case R.id.btn_vol_add:
                    data[2] = 0x01;
                    if (mEqDataInfo.m_bCurrVol >= 0x28) {
                        data[3] = 0x28;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bCurrVol + 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_vol_sub:
                    data[2] = 0x01;
                    if (mEqDataInfo.m_bCurrVol <= 0) {
                        data[3] = 0;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bCurrVol - 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_treb_add:
                    data[2] = 0x02;
                    if (mEqDataInfo.m_bTre >= 0x14) {
                        data[3] = (byte) 0x14;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bTre + 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_treb_sub:
                    data[2] = 0x02;
                    if (mEqDataInfo.m_bTre <= 1) {
                        data[3] = mEqDataInfo.m_bMinTre;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bTre - 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_mid_add:
                    data[2] = 0x03;
                    if (mEqDataInfo.m_bMid >= 0x14) {
                        data[3] = 0x14;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bMid + 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_mid_sub:
                    data[2] = 0x03;
                    if (mEqDataInfo.m_bMid <= 1) {
                        data[3] = mEqDataInfo.m_bMinMid;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bMid - 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_bass_add:
                    data[2] = 0x04;
                    if (mEqDataInfo.m_bBass >= 0x14) {
                        data[3] = (byte) 0x14;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBass + 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_bass_sub:
                    data[2] = 0x04;
                    if (mEqDataInfo.m_bBass <= 1) {
                        data[3] = mEqDataInfo.m_bMinBass;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBass - 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_left:
                    data[2] = 0x05;
                    if (mEqDataInfo.m_bBal <= 1) {
                        data[3] = (byte) mEqDataInfo.m_bMinBalance;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBal - 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_right:
                    data[2] = 0x05;
                    if (mEqDataInfo.m_bBal >= 0x14) {
                        data[3] = (byte) 0x14;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBal + 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_up:
                    data[2] = 0x06;
                    if (mEqDataInfo.m_bFad <= 1) {
                        data[3] = (byte) mEqDataInfo.m_bMinBalance;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bFad - 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_down:
                    data[2] = 0x06;
                    if (mEqDataInfo.m_bFad >= 0x14) {
                        data[3] = (byte) 0x14;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bFad + 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.tv_SurroundSound:
                    data[2] = 0x07;
                    data[3] = (byte) ((mEqDataInfo.m_bSurroundSound + 1) % 2);
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_speed_add:
                    data[2] = 0x08;
                    if (mEqDataInfo.m_bSpeedOfLinkage < 4) {
                        data[3] = (byte) (mEqDataInfo.m_bSpeedOfLinkage + 1);
                        sendCmdToCan(data, data.length);
                    }
                    break;
                case R.id.btn_speed_sub:
                    data[2] = 0x08;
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
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        super.callBackSetClick(iSettingItem, which);
        if (iSettingItem.getItemTitle().equals(getStr(R.string.HDF1_Language))) {
            item_lang_setting.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if (canActivity == null) {
            return;
        }
        if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        }  else if (imageID == R.drawable.can_air) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class .getName());
        } else if (imageID == R.drawable.can_eq) {
            canActivity.switchFragment(UIEQFragment.class.getName());
        }else if (imageID == R.drawable.can_tpms) {
            canActivity.switchFragment(ODUniveralTPMSFragment.class.getName());
        }else if( imageID == R.drawable.can_info)  {
            canActivity.switchFragment(CarInfoUIFragment.class.getName());
        }
    }

    /**
     * 如果有差异，则需子类复写实现跳转
     */
    public void dealAirSet() {
        if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
            CanApp.GetInstance().getActivity().finish();
        } else {
            Util.goToFragment(mServiceContext,Fragment_AirSetMondeo.class.getName());
        }
    }
}
