/**
 * 
 */
package com.hcn.autocan.xfy.Toyota;

import android.content.Context;
import android.os.Message;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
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
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;


/**
 * @author longwenling
 *20200410
 * 馨飞扬--丰田串口协议V1.7
 * 适用于：丰田，本田-8代思域右胎版（协议相同）
 */
public class XFY_Toyota_Decoder extends CanDataBaseDecorder{

	String TAG = "XFY_Toyota_Decoder";
	
	int[][] Menu = {
	        { R.drawable.can_air, R.string.main_carAir },
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_eq, R.string.main_caneq},
            { R.drawable.can_oil, R.string.main_canoil },
            { R.drawable.can_power_n, R.string.main_power },
            {R.drawable.can_info, R.string.main_carinfo},
			};
	
	private XFY_Toyota_Data mCanbusData;
	private IAir air_obj;
    private IAir air_obj_rear;
	protected CanAirWindowDisp mAirView = null;
    protected CanAirWindowDisp mAirView_rear = null;
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    private FrontRadarWindow mFrontRadarView = null;
    private UIEQDataInfo mEqDataInfo = null;
	
    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_wind_up,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_left_chair_wind,
            R.id.air_set_right_chair_wind,
            R.id.air_set_ac_max,
    };
    int[] VISIBLE_ID = {
            R.id.air_set_follower,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_max_front,
            R.id.air_set_auto,
            R.id.air_set_dual,
            R.id.air_set_ac,
            R.id.air_set_wind_mode,
            R.id.air_set_rear_lock,
            R.id.air_set_rear,
            R.id.air_set_wind_mode_right,
            R.id.air_set_air_off_on_rear,
            R.id.air_set_wind_mode_rear,
    };

    int[] VISIBLE_ID_REAR = {
            R.id.air_set_air_off_on_rear,R.id.air_set_wind_mode_rear,
    };

    int[] INVISIBLE_ID_REAR = {
            R.id.air_set_air_lock_rear,R.id.air_set_auto_rear,
            R.id.air_set_dual_rear,R.id.air_set_ac_rear,
            R.id.air_set_wind_up_rear, R.id.air_set_wind_down_rear,
            R.id.air_set_wind_up_down_rear,R.id.air_set_wind_palle_rear,
            R.id.air_set_fornt_heat_rear,R.id.air_set_back_heat_rear,
            R.id.air_set_left_heat_rear, R.id.air_set_left_chair_wind_rear,
            R.id.air_set_cycle_btn_rear, R.id.air_set_right_chair_wind_rear,
            R.id.air_set_right_heat_rear,R.id.air_set_wind_pall_down_rear,};
	/**
	 * @param mContext
	 */
	public XFY_Toyota_Decoder(Context mContext) {
		super(mContext);
		air_obj = new AIR();
        air_obj_rear = new AIR();
		air_obj.setVisibleID(VISIBLE_ID);
		air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        air_obj.setInvisibleID_REAR(INVISIBLE_ID_REAR);
        air_obj_rear.setVisibleID_REAR(VISIBLE_ID_REAR);
        air_obj_rear.setInvisibleID_REAR(INVISIBLE_ID_REAR);

        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj_rear);
        if (mCanbusData == null) {
            mCanbusData = new XFY_Toyota_Data();
        }
		mDoorView = new CanDoorWindow(R.layout.door_layout);
        mRadarView = new CanRadarWindow(R.layout.radar_layout);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
        mRadarVedioView.SetRadarDisplay(0, true);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        initSetting();
        if (mEqDataInfo == null) {
            mEqDataInfo = new UIEQDataInfo();
            mEqDataInfo.m_bHaveReset = false;
            mEqDataInfo.m_bHaveMute = true;
            mEqDataInfo.m_bMaxBalance = 15;
            mEqDataInfo.m_bMaxCurrVol = 63;
            mEqDataInfo.m_bMaxTre = 10;
            mEqDataInfo.m_bMaxMid = 10;
            mEqDataInfo.m_bMaxBass = 10;
            mEqDataInfo.m_bHaveSpeedOfLinkage = false;   //车速联动
            mEqDataInfo.m_bHaveSurroundSound = true;    //环绕音开关

            mEqDataInfo.m_bHaveOnOffTemp = true;    //功放开关
            mEqDataInfo.title_onOffTemp =  getStr(R.string.ASL);
            mEqDataInfo.setOnClickInterface(new EqPageOnClick());
        }
	}

	@Override
	public void RequestData() {
        byte[] pData = new byte[4];
        pData[0] = (byte) 0x90;
        pData[1] = 0x02;
        pData[3] = 0x00;
        pData[2] = 0x21;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x22;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x23;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x24;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x26;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x30;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x27;
        sendCmdToCan(pData, pData.length);
    }
	
	@Override
	public int[][] getMainMenuItemData() {
		return Menu;
	}
	
		@Override
		public CanBaseData getCanbusData() {
			if (mCanbusData == null) {
				mCanbusData = new XFY_Toyota_Data();
			}
			return mCanbusData;
		}

    private byte[] eqArr = null;
    private byte [] airArr = null;
    private byte [] airArr_rear = null;
    private byte[] carinfoswc = null;
	@Override
	public boolean ParseData(byte[] pData, int size) {
		switch(pData[0]) {
            case 0x20:
                if (!Util.checkDiff(pData, carinfoswc, pData[1], 2)) {
                    return false;
                }
                ReadSWCInfo(pData, size);
                carinfoswc = pData;
                break;
            case 0x21:
            case 0x22:
            case 0x23:
                ReadOilInfo(pData, size);
                break;
            case 0x24:
	            ReadDoorInfo(pData, size);
	            break;
            case 0x1F:
                ReadPowerInfo(pData, size);
                break;
            case 0x26:
            case 0x37:
                ReadSettingInfo(pData, size);
                break;
            case 0x27:
                ReadOilInfo(pData, size);
                break;
            case 0x34:
                ReadCarMsg(pData, size);
                break;
	        case 0x30:
	            ReadVersionInfo(pData, size);
	            mCanbusData.setRefreshType(CanBaseData.CanVersionType);
	            NotifyUI(mCanbusData, pData[1]);
	            break;   
	        case 0x55:
	            if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
	               return false;
	            }
	            ReadAirInfo(pData, size);
	            airArr = pData;
	            mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
	            NotifyUI(mCanbusData, pData[1]);
	            break;
            case 0x56:
                if (!Util.checkDiff(pData, airArr_rear, pData[1], 2)) {
                    return false;
                }
                ReadAirInfo_Rear(pData, size);
                airArr_rear = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[0]);
                break;
			case 0x29:
				readAngleInfo(pData[3],pData[2]);
				break;
            case 0x1E:
                readRearRadarInfo(pData, size);
                break;
            case 0x1D:
                ReadFrontRadarInfo(pData, size);
                break;
            case 0x31:
            case 0x32:
                if (!Util.checkDiff(pData, eqArr, pData[1], 2)) {
                    return false;
                }
                ReadEqInfo(pData, size);
                eqArr = pData;
                break;
		}
		return false;
	}

    ISettingItem item_daytime_lights = null;
    ISettingItem item_headlamps_on = null;
    ISettingItem item_inner_lights = null;
    ISettingItem item_headlamps_auto = null;

    ISettingItem item_auto_lock_speed = null;
    ISettingItem item_auto_lock_shift = null;
    ISettingItem item_auto_unlock_shift = null;
    ISettingItem item_remote = null;
    ISettingItem item_lock_feedback = null;

    ISettingItem item_key_unlock = null;
    ISettingItem item_driver_seat_link = null;
    ISettingItem item_smart_unlock = null;
    ISettingItem item_smart_lock = null;
    ISettingItem item_lock = null;

    ISettingItem item_air_link = null;
    ISettingItem item_air_auto = null;
    ISettingItem item_air_auto_relock = null;

    ISettingItem item_360_line = null;
//    ISettingItem item_ScreenOilUnit = null;

    ISettingItem item_screen_onoff = null;
    ISettingItem item_screen_lock = null;

    String str_daytime_lights[][] =
            {{getStr(R.string.OFF), getStr(R.string.ON)}
                    , {"83020400", "83020401"}};
    String str_headlamps_on[][] =
            {{getStr(R.string.Peugeot_data_0), getStr(R.string.Peugeot_data_1)
                    ,getStr(R.string.Peugeot_data_2), getStr(R.string.Peugeot_data_3), getStr(R.string.Peugeot_data_4)}
                    , {"83020600", "83020601","83020602", "83020603", "83020604"}};
    String str_inner_lights[][] = {
            { getStr(R.string.OFF), getStr(R.string.Peugeot_7seconds),
                    getStr(R.string.Peugeot_15seconds),
                    getStr(R.string.Peugeot_30seconds) },
            { "83020C00", "83020C01", "83020C02", "83020C03", } };
    String str_headlamps_auto[][] =
            {{getStr(R.string.OFF), getStr(R.string.hw_mzd_conset_thity)
                    ,getStr(R.string.hw_mzd_conset_sixty), getStr(R.string.hw_mzd_conset_ninety)}
                    , {"83020700", "83020701","83020702", "83020703"}};
    String str_auto_lock_speed[][] =
            {{getStr(R.string.OFF), getStr(R.string.ON)}
                    , {"83020000", "83020001"}};
    String str_auto_lock_shift[][] =
            {{getStr(R.string.OFF), getStr(R.string.ON)}
                    , {"83020100", "83020101"}};
    String str_auto_unlock_shift[][] =
            {{getStr(R.string.OFF), getStr(R.string.ON)}
                    , {"83020200", "83020201"}};
    String str_remote[][] =
            {{getStr(R.string.OFF), getStr(R.string.ON)}
                    , {"83020300", "83020301"}};
    String str_lock_feedback[][] =
            {{getStr(R.string.Peugeot_data_0), getStr(R.string.Peugeot_data_1) ,getStr(R.string.Peugeot_data_2),
                    getStr(R.string.Peugeot_data_3), getStr(R.string.Peugeot_data_4),getStr(R.string.Peugeot_data_5), getStr(R.string.Peugeot_data_6)}
                    , {"83020500", "83020501","83020502", "83020503", "83020504", "83020505", "83020506"}};
    String str_key_unlock[][] =
            {{getStr(R.string.OFF), getStr(R.string.ON)}
                    , {"83020D00", "83020D01"}};
    String str_driver_seat_link[][] =
            {{getStr(R.string.OFF), getStr(R.string.ON)}
                    , {"83020E00", "83020E01"}};
    String str_smart_unlock[][] =
            {{getStr(R.string.toyota_all_seats), getStr(R.string.toyota_driving_seats)}
                    , {"83020F00", "83020F01"}};
    String str_smart_lock[][] =
            {{getStr(R.string.OFF), getStr(R.string.ON)}
                    , {"83021000", "83021001"}};
    String str_lock[][] =
            {{getStr(R.string.OFF), getStr(R.string.ON)}
                    , {"83021100", "83021101"}};
    String str_air_link[][] =
            {{getStr(R.string.OFF), getStr(R.string.ON)}
                    , {"83021200", "83021201"}};
    String str_air_auto[][] =
            {{getStr(R.string.OFF), getStr(R.string.ON)}
                    , {"83021300", "83021301"}};
    String str_air_auto_relock[][] =
            {{getStr(R.string.OFF), getStr(R.string.hw_mzd_conset_thity)
                    ,getStr(R.string.hw_mzd_conset_sixty), getStr(R.string.zotye6)}
                    , {"83021400", "83021401","83021402", "83021403"}};
    String str_360_line[][] =
            {{getStr(R.string.rear_camera_line_unit)+"1", getStr(R.string.rear_camera_line_unit)+"2"
                    , getStr(R.string.rear_camera_line_unit)+"3"}
                    , {"83022200", "83022201","83022202"}};
    String screenOilUnit[][] = {
            { getStr(R.string.honda_mpg),getStr(R.string.kmL),
                    getStr(R.string.L100km) },
            { "", "",""} };
    String str_screen_onoff[][] =
            {{getStr(R.string.ON), getStr(R.string.OFF)}
                    , {"85020000", "85020001"}};
    String str_screen_lock[][] =
            {{getStr(R.string.ON), getStr(R.string.OFF)}
                    , {"85020100", "85020101"}};

    ArrayList<ISettingItem> settingList_light = null;
    ArrayList<ISettingItem> settingList_lock = null;
    ArrayList<ISettingItem> settingList_lock2 = null;
    ArrayList<ISettingItem> settingList_air = null;
    ArrayList<ISettingItem> settingList_other = null;
    ArrayList<ISettingItem> settingList_screen = null;
    IMenuItem menuSetting_light = null;
    IMenuItem menuSetting_lock = null;
    IMenuItem menuSetting_lock2 = null;
    IMenuItem menuSetting_air = null;
    IMenuItem menuSetting_other = null;
    IMenuItem menuSetting_screen = null;
    private void initSetting() {
        if (settingList_light == null) {
            settingList_light = new ArrayList<ISettingItem>();
            menuSetting_light = new MenuItem();
            item_daytime_lights = new SettingItem();
            item_headlamps_on = new SettingItem();
            item_inner_lights = new SettingItem();
            item_headlamps_auto = new SettingItem();
        }
        item_daytime_lights.setItemTitle(getStr(R.string.E_Auto_Daytime_Lights));
        item_daytime_lights.setItemDialogStr(str_daytime_lights);
        item_headlamps_on.setItemTitle(getStr(R.string.E_HeadLamps_on));
        item_headlamps_on.setItemDialogStr(str_headlamps_on);
        item_inner_lights.setItemTitle(getStr(R.string.E_Light_Open_Close_Time));
        item_inner_lights.setItemDialogStr(str_inner_lights);
        item_headlamps_auto.setItemTitle(getStr(R.string.E_HeadLamps_Auto_off));
        item_headlamps_auto.setItemDialogStr(str_headlamps_auto);
        settingList_light.clear();
        settingList_light = addToSettingItem(settingList_light, item_daytime_lights);
        settingList_light = addToSettingItem(settingList_light, item_headlamps_on);
        settingList_light = addToSettingItem(settingList_light, item_inner_lights);
        settingList_light = addToSettingItem(settingList_light, item_headlamps_auto);
        if (settingList_lock == null) {
            settingList_lock = new ArrayList<ISettingItem>();
            menuSetting_lock = new MenuItem();
            item_auto_lock_speed = new SettingItem();
            item_auto_lock_shift = new SettingItem();
            item_auto_unlock_shift = new SettingItem();
            item_remote = new SettingItem();
            item_lock_feedback = new SettingItem();
        }
        item_auto_lock_speed.setItemTitle(getStr(R.string.E_Auto_Speed));
        item_auto_lock_speed.setItemDialogStr(str_auto_lock_speed);
        item_auto_lock_shift.setItemTitle(getStr(R.string.E_Auto_From_P));
        item_auto_lock_shift.setItemDialogStr(str_auto_lock_shift);
        item_auto_unlock_shift.setItemTitle(getStr(R.string.E_Auto_To_P));
        item_auto_unlock_shift.setItemDialogStr(str_auto_unlock_shift);
        item_remote.setItemTitle(getStr(R.string.E_Remote_2_Press_Unlock));
        item_remote.setItemDialogStr(str_remote);
        item_lock_feedback.setItemTitle(getStr(R.string.E_Lock_Unlock_Tone));
        item_lock_feedback.setItemDialogStr(str_lock_feedback);
        settingList_lock.clear();
        settingList_lock = addToSettingItem(settingList_lock, item_auto_lock_speed);
        settingList_lock = addToSettingItem(settingList_lock, item_auto_lock_shift);
        settingList_lock = addToSettingItem(settingList_lock, item_auto_unlock_shift);
        settingList_lock = addToSettingItem(settingList_lock, item_remote);
        settingList_lock = addToSettingItem(settingList_lock, item_lock_feedback);
        if (settingList_lock2 == null) {
            settingList_lock2 = new ArrayList<ISettingItem>();
            menuSetting_lock2 = new MenuItem();
            item_key_unlock = new SettingItem();
            item_driver_seat_link = new SettingItem();
            item_smart_unlock = new SettingItem();
            item_smart_lock = new SettingItem();
            item_lock = new SettingItem();
        }
        item_key_unlock.setItemTitle(getStr(R.string.E_Key_2_Press_Unlock));
        item_key_unlock.setItemDialogStr(str_key_unlock);
        item_driver_seat_link.setItemTitle(getStr(R.string.E_Open_Door_main));
        item_driver_seat_link.setItemDialogStr(str_driver_seat_link);
        item_smart_unlock.setItemTitle(getStr(R.string.E_Open_Door_Auto));
        item_smart_unlock.setItemDialogStr(str_smart_unlock);
        item_smart_lock.setItemTitle(getStr(R.string.E_Lock_And_One_Start));
        item_smart_lock.setItemDialogStr(str_smart_lock);
        item_lock.setItemTitle(getStr(R.string.flash_resp));
        item_lock.setItemDialogStr(str_lock);
        settingList_lock2.clear();
        settingList_lock2 = addToSettingItem(settingList_lock2, item_key_unlock);
        settingList_lock2 = addToSettingItem(settingList_lock2, item_driver_seat_link);
        settingList_lock2 = addToSettingItem(settingList_lock2, item_smart_unlock);
        settingList_lock2 = addToSettingItem(settingList_lock2, item_smart_lock);
        settingList_lock2 = addToSettingItem(settingList_lock2, item_lock);
        if (settingList_air == null) {
            settingList_air = new ArrayList<ISettingItem>();
            menuSetting_air = new MenuItem();
            item_air_link = new SettingItem();
            item_air_auto = new SettingItem();
            item_air_auto_relock = new SettingItem();
        }
        item_air_link.setItemTitle(getStr(R.string.air_auto_link));
        item_air_link.setItemDialogStr(str_air_link);
        item_air_auto.setItemTitle(getStr(R.string.cycle_link));
        item_air_auto.setItemDialogStr(str_air_auto);
        item_air_auto_relock.setItemTitle(getStr(R.string.auto_relock_timer));
        item_air_auto_relock.setItemDialogStr(str_air_auto_relock);
        settingList_air.clear();
        settingList_air = addToSettingItem(settingList_air, item_air_link);
        settingList_air = addToSettingItem(settingList_air, item_air_auto);
        settingList_air = addToSettingItem(settingList_air, item_air_auto_relock);
        if (settingList_other == null) {
            settingList_other = new ArrayList<ISettingItem>();
            menuSetting_other = new MenuItem();
            item_360_line = new SettingItem();
//            item_ScreenOilUnit = new SettingItem();
        }
        item_360_line.setItemTitle(getStr(R.string.rear_camera_line));
        item_360_line.setItemDialogStr(str_360_line);
//        item_ScreenOilUnit.setItemTitle(getStr(R.string.yocto_testunit));
//        item_ScreenOilUnit.setItemDialogStr(screenOilUnit);
//        item_ScreenOilUnit.setOnlyCallBack(true);
        settingList_other.clear();
        settingList_other = addToSettingItem(settingList_other, item_360_line);
//        settingList_other = addToSettingItem(settingList_other, item_ScreenOilUnit);
        if (settingList_screen == null) {
            settingList_screen = new ArrayList<ISettingItem>();
            menuSetting_screen = new MenuItem();
            item_screen_onoff = new SettingItem();
            item_screen_lock = new SettingItem();
        }
        item_screen_onoff.setItemTitle(getStr(R.string.screen_onoff));
        item_screen_onoff.setItemDialogStr(str_screen_onoff);
        item_screen_lock.setItemTitle(getStr(R.string.screen_lock));
        item_screen_lock.setItemDialogStr(str_screen_lock);
        settingList_screen.clear();
        settingList_screen = addToSettingItem(settingList_screen, item_screen_onoff);
        settingList_screen = addToSettingItem(settingList_screen, item_screen_lock);

        menuSetting_light.setMenuTitle(getStr(R.string.Chery_Light));
        menuSetting_lock.setMenuTitle(getStr(R.string.Carlock));
        menuSetting_lock2.setMenuTitle(getStr(R.string.Carlock)+"2");
        menuSetting_air.setMenuTitle(getStr(R.string.AirCondition));
        menuSetting_screen.setMenuTitle(getStr(R.string.can_screen));
        menuSetting_other.setMenuTitle(getStr(R.string.other));
        menuSetting_light.setSettingItem(settingList_light);
        menuSetting_lock.setSettingItem(settingList_lock);
        menuSetting_lock2.setSettingItem(settingList_lock2);
        menuSetting_air.setSettingItem(settingList_air);
        menuSetting_screen.setSettingItem(settingList_screen);
        menuSetting_other.setSettingItem(settingList_other);
        allMenu = addToMenu(allMenu, menuSetting_light);
        allMenu = addToMenu(allMenu, menuSetting_lock);
        allMenu = addToMenu(allMenu, menuSetting_lock2);
        allMenu = addToMenu(allMenu, menuSetting_air);
        allMenu = addToMenu(allMenu, menuSetting_screen);
        allMenu = addToMenu(allMenu, menuSetting_other);
    }

    private void ReadSettingInfo(byte[] pData, int size) {
        if(pData[0] == 0x37) {
            item_screen_onoff.setItemIndex(Util.getData(pData[2],0,0));
            item_screen_lock.setItemIndex(Util.getData(pData[2],1,1));
        }else {
            item_daytime_lights.setItemIndex(Util.getData(pData[2], 7, 7));
            item_headlamps_on.setItemIndex(Util.getData(pData[2], 4, 6));
            item_inner_lights.setItemIndex(Util.getData(pData[2], 2, 3));
            item_headlamps_auto.setItemIndex(Util.getData(pData[2], 0, 1));
            item_auto_lock_speed.setItemIndex(Util.getData(pData[3], 7, 7));
            item_auto_lock_shift.setItemIndex(Util.getData(pData[3], 6, 6));
            item_auto_unlock_shift.setItemIndex(Util.getData(pData[3], 5, 5));
            item_remote.setItemIndex(Util.getData(pData[3], 4, 4));
            item_lock_feedback.setItemIndex(Util.getData(pData[3], 0, 2));
            item_key_unlock.setItemIndex(Util.getData(pData[4], 7, 7));
            item_driver_seat_link.setItemIndex(Util.getData(pData[4], 6, 6));
            item_smart_unlock.setItemIndex(Util.getData(pData[4], 5, 5));
            item_smart_lock.setItemIndex(Util.getData(pData[4], 4, 4));
            item_lock.setItemIndex(Util.getData(pData[4], 3, 3));
            item_air_link.setItemIndex(Util.getData(pData[5], 7, 7));
            item_air_auto.setItemIndex(Util.getData(pData[5], 6, 6));
            item_air_auto_relock.setItemIndex(Util.getData(pData[5], 0, 1));
            item_360_line.setItemIndex(Util.getData(pData[6], 6, 7));
        }
        initSetting();
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        super.callBackSetClick(iSettingItem, which);
        if (iSettingItem.getItemTitle().equals(getStr(R.string.screen_onoff))) {
            item_screen_onoff.setItemIndex(which);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.screen_lock))) {
            item_screen_lock.setItemIndex(which);
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    ArrayList<ICarInfoItem> myCarInfoList = null;
    ICarInfoItem item_odo = new CarInfoItem();
    public ArrayList<ICarInfoItem> getCarInfoList(){
        return myCarInfoList;
    }

    private void ReadCarMsg(byte[] pData, int size) {
        if (myCarInfoList == null) {
            myCarInfoList = new ArrayList<ICarInfoItem>();
        }

        item_odo.setTitle("ODO"+getStr(R.string.bnr_jp_trip));
        int index = Util.get3byteToInt(pData[2],pData[3],pData[4]);
        item_odo.setValue(index + "");

        if(!myCarInfoList.contains(item_odo)){
            myCarInfoList.add(item_odo);
        }
        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, pData[1]);
    }


    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    private void readRearRadarInfo(byte[] pData, int size) {
        mRadarView.mRearLeft = getRadarLevel(pData[2]);
        mRadarView.mRearMidLeft = getRadarLevel(pData[3]);
        mRadarView.mRearMidRight = getRadarLevel(pData[4]);
        mRadarView.mRearRight = getRadarLevel(pData[5]);
        mRadarVedioView.mRearLeft = getRadarLevel(pData[2]);
        mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3]);
        mRadarVedioView.mRearMidRight = getRadarLevel(pData[4]);
        mRadarVedioView.mRearRight = getRadarLevel(pData[5]);

        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        } else {
            if (mFrontRadarView.getShow()) {
                mFrontRadarView.RefreshUpdata();
            }
        }
    }

    private void ReadFrontRadarInfo(byte[] pData, int size) {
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

    private int getRadarLevel(int data) {
        int radarData = 8;
        switch (data) {
            case 0:
                radarData=8;
                break;
            case 1:
                radarData=7;
                break;
            case 2:
                radarData=5;
                break;
            case 3:
                radarData=3;
                break;
            case 4:
                radarData=1;
                break;
            default:
                break;
        }
        return radarData;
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
        int eps = 0;
        int direction = 0;
        eps = (int) ((dataH & 0x0f) * 256 + Util.get1byteToShort(dataL));

        if (Util.getData(dataH, 7, 7) == 1) {
            direction = 1;
            eps = (int) (eps*54)/360;
        } else {
            direction = -1;
            if(eps == 0) {
                eps = 0;
            }else{
                eps = (0x1000 - eps)*54/360;
            }
        }
//		Log.i(TAG, "readAngleInfo end esp "+eps);
//		Log.i(TAG, "readAngleInfo direction "+direction);
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
    }

	int clickArray[] = new int[12];
	public boolean callBackOnTouch(View v, MotionEvent event) {
        switch (v.getId()) {
        case R.id.air_set_left_t_add:
            if(event.getAction() == MotionEvent.ACTION_DOWN) {
                if(clickArray[0] == 0) {
                    sendStringCmd("330409220000"); 
                }else if(clickArray[0] == 1){
                    sendStringCmd("330409CC0000"); 
                }
                clickArray[0]++;
            }
            break;
        case R.id.air_set_left_t_dec:
            if(event.getAction() == MotionEvent.ACTION_DOWN) {
                if(clickArray[1] == 0) {
                    sendStringCmd("33040A220000"); 
                }else if(clickArray[1] == 1){
                    sendStringCmd("33040ACC0000"); 
                }
                clickArray[1]++;
            }
            break;
        case R.id.air_set_fan_add:
            if(event.getAction() == MotionEvent.ACTION_DOWN) {
                if(clickArray[2] == 0) {
                    sendStringCmd("330414220000"); 
                }else if(clickArray[2] == 1){
                    sendStringCmd("330414CC0000"); 
                }
                clickArray[2]++;
            }
            break;
        case R.id.air_set_fan_dec:
            if(event.getAction() == MotionEvent.ACTION_DOWN) {
                if(clickArray[3] == 0) {
                    sendStringCmd("330415220000"); 
                }else if(clickArray[3] == 1){
                    sendStringCmd("330415CC0000"); 
                }
                clickArray[3]++;
            }
            break;           
        case R.id.air_set_ac:
            if(event.getAction() == MotionEvent.ACTION_DOWN) {
                if(clickArray[4] == 0) {
                    sendStringCmd("330410220000"); 
                }else if(clickArray[4] == 1){
                    sendStringCmd("330410CC0000"); 
                }
                clickArray[4]++;
            }
            break;           
        case R.id.air_set_cycle_btn:
            if(event.getAction() == MotionEvent.ACTION_DOWN) {
                if(clickArray[5] == 0) {
                    sendStringCmd("330423220000");
                }else if(clickArray[5] == 1){
                    sendStringCmd("330423CC0000");
                }
                clickArray[5]++;
            }
            break;
        case R.id.air_set_wind_up:      //预留
            if(event.getAction() == MotionEvent.ACTION_DOWN) {
                if(clickArray[6] == 0) {
                    sendStringCmd("330403220000"); 
                }else if(clickArray[6] == 1){
                    sendStringCmd("330403CC0000"); 
                }
                clickArray[6]++;
            }
            break;           
        case R.id.air_set_back_heat:
            if(event.getAction() == MotionEvent.ACTION_DOWN) {
                if(clickArray[7] == 0) {
                    sendStringCmd("330404220000"); 
                }else if(clickArray[7] == 1){
                    sendStringCmd("330404CC0000"); 
                }
                clickArray[7]++;
            }
            break;           
        case R.id.air_set_wind_palle:   //预留
            if(event.getAction() == MotionEvent.ACTION_DOWN) {
                if(clickArray[8] == 0) {
                    sendStringCmd("33041D220000"); 
                }else if(clickArray[8] == 1){
                    sendStringCmd("33041DCC0000"); 
                }
                clickArray[8]++;
            }
            break;
        case R.id.air_set_wind_down:    //预留
            if(event.getAction() == MotionEvent.ACTION_DOWN) {
                if(clickArray[9] == 0) {
                    sendStringCmd("33041F220000"); 
                }else if(clickArray[9] == 1){
                    sendStringCmd("33041FCC0000"); 
                }
                clickArray[9]++;
            }
            break;           
        case R.id.air_set_wind_pall_down:   //预留
            if(event.getAction() == MotionEvent.ACTION_DOWN) {
                if(clickArray[10] == 0) {
                    sendStringCmd("33041E220000"); 
                }else if(clickArray[10] == 1){
                    sendStringCmd("33041ECC0000"); 
                }
                clickArray[10]++;
            }
            break; 
        case R.id.air_set_wind_up_down: //预留
            if(event.getAction() == MotionEvent.ACTION_DOWN) {
                if(clickArray[11] == 0) {
                    sendStringCmd("330420220000"); 
                }else if(clickArray[11] == 1){
                    sendStringCmd("330420CC0000"); 
                }
                clickArray[11]++;
            }
            break;
        case R.id.air_set_air_off_on:
            if(event.getAction() == MotionEvent.ACTION_DOWN) {
                if(mCanbusData.getAirOnoff()) {
                    sendStringCmd("330401220000");
                }else {
                    sendStringCmd("330401CC0000");
                }
                mCanbusData.setAirOnoff(!mCanbusData.getAirOnoff());
            }
            break;
        case R.id.air_set_wind_mode:
            if(event.getAction() == MotionEvent.ACTION_DOWN) {
                if(mCanbusData.getAirWindMode()) {
                    sendStringCmd("330411220000");
                }else {
                    sendStringCmd("330411CC0000");
                }
                mCanbusData.setAirWindMode(!mCanbusData.getAirWindMode());
            }
            break;
        case R.id.air_set_dual:
            if(event.getAction() == MotionEvent.ACTION_DOWN) {
                if(mCanbusData.getAirDual()) {
                    sendStringCmd("330408220000");
                }else {
                    sendStringCmd("330408CC0000");
                }
                mCanbusData.setAirDual(!mCanbusData.getAirDual());
            }
            break;
        case R.id.air_set_auto:
            if(event.getAction() == MotionEvent.ACTION_DOWN) {
                if(mCanbusData.getAirAuto()) {
                    sendStringCmd("330402220000");
                }else {
                    sendStringCmd("330402CC0000");
                }
                mCanbusData.setAirAuto(!mCanbusData.getAirAuto());
            }
            break;
        case R.id.air_set_max_front:
                if(event.getAction() == MotionEvent.ACTION_DOWN) {
                    if(mCanbusData.getAirMaxfront()) {
                        sendStringCmd("330426220000");
                    }else {
                        sendStringCmd("330426CC0000");
                    }
                    mCanbusData.setAirMaxfront(!mCanbusData.getAirMaxfront());
                }
                break;
        case R.id.air_set_right_t_add:
            if(event.getAction() == MotionEvent.ACTION_DOWN) {
                if(mCanbusData.getAirRTAdd()) {
                    sendStringCmd("33040B220000");
                }else {
                    sendStringCmd("33040BCC0000");
                }
                mCanbusData.setAirRTAdd(!mCanbusData.getAirRTAdd());
            }
            break;
        case R.id.air_set_right_t_dec:
            if(event.getAction() == MotionEvent.ACTION_DOWN) {
                if(mCanbusData.getAirRTDec()) {
                    sendStringCmd("33040C220000");
                }else {
                    sendStringCmd("33040CCC0000");
                }
                mCanbusData.setAirRTDec(!mCanbusData.getAirRTDec());
            }
            break;
        case R.id.air_set_left_heat:
                if(event.getAction() == MotionEvent.ACTION_DOWN) {
                    if(mCanbusData.getAirChairHeatL()) {
                        sendStringCmd("33040D220000");
                    }else {
                        sendStringCmd("33040DCC0000");
                    }
                    mCanbusData.setAirChairHeatL(!mCanbusData.getAirChairHeatL());
                }
                break;
        case R.id.air_set_right_heat:
                if(event.getAction() == MotionEvent.ACTION_DOWN) {
                    if(mCanbusData.getAirChairHeatR()) {
                        sendStringCmd("33040E220000");
                    }else {
                        sendStringCmd("33040ECC0000");
                    }
                    mCanbusData.setAirChairHeatR(!mCanbusData.getAirChairHeatR());
                }
                break;
            case R.id.air_set_ac_max:
                if(event.getAction() == MotionEvent.ACTION_DOWN) {
                    if(mCanbusData.getAirAcmax()) {
                        sendStringCmd("330427220000");
                    }else {
                        sendStringCmd("330427CC0000");
                    }
                    mCanbusData.setAirAcmax(!mCanbusData.getAirAcmax());
                }
                break;

            case R.id.air_set_rear_lock:
                if(event.getAction() == MotionEvent.ACTION_DOWN) {
                    if(mCanbusData.getAirRearLock()) {
                        sendStringCmd("330425220000");
                    }else {
                        sendStringCmd("330425CC0000");
                    }
                    mCanbusData.setAirRearLock(!mCanbusData.getAirRearLock());
                }
                break;
            case R.id.air_set_wind_mode_right:
                if(event.getAction() == MotionEvent.ACTION_DOWN) {
                    if(mCanbusData.getAirModeRight()) {
                        sendStringCmd("33042A220000");
                    }else {
                        sendStringCmd("33042ACC0000");
                    }
                    mCanbusData.setAirModeRight(!mCanbusData.getAirModeRight());
                }
                break;
            case R.id.air_set_left_t_add_rear:
                if(event.getAction() == MotionEvent.ACTION_DOWN) {
                    if(mCanbusData.getAirLTaddR()) {
                        sendStringCmd("33042B220000");
                    }else {
                        sendStringCmd("33042BCC0000");
                    }
                    mCanbusData.setAirLTaddR(!mCanbusData.getAirLTaddR());
                }
                break;
            case R.id.air_set_left_t_dec_rear:
                if(event.getAction() == MotionEvent.ACTION_DOWN) {
                    if(mCanbusData.getAirLTDecR()) {
                        sendStringCmd("33042C220000");
                    }else {
                        sendStringCmd("33042CCC0000");
                    }
                    mCanbusData.setAirLTDecR(!mCanbusData.getAirLTDecR());
                }
                break;
            case R.id.air_set_fan_add_rear:
                if(event.getAction() == MotionEvent.ACTION_DOWN) {
                    if(mCanbusData.getAirFanAddR()) {
                        sendStringCmd("33042D220000");
                    }else {
                        sendStringCmd("33042DCC0000");
                    }
                    mCanbusData.setAirFanAddR(!mCanbusData.getAirFanAddR());
                }
                break;
            case R.id.air_set_fan_dec_rear:
                if(event.getAction() == MotionEvent.ACTION_DOWN) {
                    if(mCanbusData.getAirFanDecR()) {
                        sendStringCmd("33042E220000");
                    }else {
                        sendStringCmd("33042ECC0000");
                    }
                    mCanbusData.setAirFanDecR(!mCanbusData.getAirFanDecR());
                }
                break;
            case R.id.air_set_wind_mode_rear:
                if(event.getAction() == MotionEvent.ACTION_DOWN) {
                    if(mCanbusData.getAirFanModeR()) {
                        sendStringCmd("33042F220000");
                    }else {
                        sendStringCmd("33042FCC0000");
                    }
                    mCanbusData.setAirFanModeR(!mCanbusData.getAirFanModeR());
                }
                break;
            case R.id.air_set_air_off_on_rear:
                if(event.getAction() == MotionEvent.ACTION_DOWN) {
                    if(mCanbusData.getAirOnR()) {
                        sendStringCmd("330430220000");
                    }else {
                        sendStringCmd("330430CC0000");
                    }
                    mCanbusData.setAirOnR(!mCanbusData.getAirOnR());
                }
                break;
            case R.id.air_set_fornt_heat:
                if(event.getAction() == MotionEvent.ACTION_DOWN) {
                    if(mCanbusData.getAirFH()) {
                        sendStringCmd("330431220000");
                    }else {
                        sendStringCmd("330431CC0000");
                    }
                    mCanbusData.setAirFH(!mCanbusData.getAirFH());
                }
                break;
            case R.id.air_set_follower:
                if(event.getAction() == MotionEvent.ACTION_DOWN) {
                    if(mCanbusData.getAirFollower()) {
                        sendStringCmd("33040F220000");
                    }else {
                        sendStringCmd("33040FCC0000");
                    }
                    mCanbusData.setAirFollower(!mCanbusData.getAirFollower());
                }
                break;
            default:
                break;
        }  
        for(int i=0;i<12;i++) {
            if(clickArray[i] > 1) {
                clickArray[i] = 0; 
            }
        }
            return super.callBackOnTouch(v, event);
   }
	
	public void sendStringCmd(String str) {
		byte [] cmdArr=null;
		cmdArr=ConvertHelper.hexString2ByteArray(str);
		sendCmdToCan(cmdArr,cmdArr.length);
		cmdArr=null;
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

    @Override
    public void HandleCanbusMessage(Message msg) {

    }

    private void ReadSWCInfo(byte[] pData, int size) {
        // 方控
        release_type = 1;
        if ((pData[3] & 0xff) == 1) {
            press_type = 1;
            handleSWCPress(pData[2] & 0xFF);
        } else if ((pData[3] & 0xff) == 0) {
            handleSWCRelease(mCurrentSWCKeyCode);
        }
    }

    private void ReadOilInfo(byte[] pData, int size) {
        int i = 0;
        double dIndex;
        switch (pData[0]) {
            case 0x21: {
                dIndex = (Util.get1byteToShort(pData[2]) * 256 + Util
                        .get1byteToShort(pData[3])) * 0.1;
                if (mCanbusData.m_fAveSpeed != dIndex) {
                    i++;
                    mCanbusData.m_fAveSpeed = dIndex;
                }
                dIndex = Util.get1byteToShort(pData[4]) * 256
                        + Util.get1byteToShort(pData[5]);
                if (mCanbusData.m_fElapsedTime != dIndex) {
                    i++;
                    mCanbusData.m_fElapsedTime = dIndex;
                }
                dIndex = Util.get1byteToShort(pData[6]) * 256
                        + Util.get1byteToShort(pData[7]);
                if (mCanbusData.m_fCruisingRange != dIndex) {
                    i++;
                    mCanbusData.m_fCruisingRange = dIndex;
                }
                dIndex = pData[8];
                if (mCanbusData.m_unitType != dIndex) {
                    i++;
                    mCanbusData.m_unitType = (byte) dIndex;
                }
            }
            break;
            case 0x22: {
                dIndex = pData[2];
                if (mCanbusData.m_n15Unit != dIndex) {
                    i++;
                    mCanbusData.m_n15Unit = (byte) dIndex;
                }

                dIndex = (Util.get1byteToShort(pData[3]) * 256 + Util
                        .get1byteToShort(pData[4])) * 0.1;
                if (mCanbusData.m_CurrentCousum != dIndex) {
                    i++;
                    mCanbusData.m_CurrentCousum = dIndex;
                }
            }
            break;
            case 0x23: {
                dIndex = pData[2];
                if (mCanbusData.m_unit != dIndex) {
                    i++;
                    mCanbusData.m_unit = (byte) dIndex;
//                    item_ScreenOilUnit.setItemIndex(pData[2]);
                    mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
                    NotifyUI(mCanbusData, pData[0]);
                }
                if (mCanbusData.m_fCurOil != GetTheOil2(
                        Util.get1byteToShort(pData[3]),
                        Util.get1byteToShort(pData[4]), (byte) 5)) {
                    i++;
                    mCanbusData.m_fCurOil = GetTheOil2(
                            Util.get1byteToShort(pData[3]),
                            Util.get1byteToShort(pData[4]), (byte) 5);
                }

                if (mCanbusData.m_fTrip1Oil != GetTheOil2(
                        Util.get1byteToShort(pData[5]),
                        Util.get1byteToShort(pData[6]), (byte) 0)) {
                    i++;
                    mCanbusData.m_fTrip1Oil = GetTheOil2(
                            Util.get1byteToShort(pData[5]),
                            Util.get1byteToShort(pData[6]), (byte) 0);
                }

                if (mCanbusData.m_fTrip2Oil != GetTheOil2(
                        Util.get1byteToShort(pData[7]),
                        Util.get1byteToShort(pData[8]), (byte) 1)) {
                    i++;
                    mCanbusData.m_fTrip2Oil = GetTheOil2(
                            Util.get1byteToShort(pData[7]),
                            Util.get1byteToShort(pData[8]), (byte) 1);
                }
                if (mCanbusData.m_fTrip3Oil != GetTheOil2(
                        Util.get1byteToShort(pData[9]),
                        Util.get1byteToShort(pData[10]), (byte) 2)) {
                    i++;
                    mCanbusData.m_fTrip3Oil = GetTheOil2(
                            Util.get1byteToShort(pData[9]),
                            Util.get1byteToShort(pData[10]), (byte) 2);
                }

                if (mCanbusData.m_fTrip4Oil != GetTheOil2(
                        Util.get1byteToShort(pData[11]),
                        Util.get1byteToShort(pData[12]), (byte) 3)) {
                    i++;
                    mCanbusData.m_fTrip4Oil = GetTheOil2(
                            Util.get1byteToShort(pData[11]),
                            Util.get1byteToShort(pData[12]), (byte) 3);
                }

                if (mCanbusData.m_fTrip5Oil != GetTheOil2(
                        Util.get1byteToShort(pData[13]),
                        Util.get1byteToShort(pData[14]), (byte) 4)) {
                    i++;
                    mCanbusData.m_fTrip5Oil = GetTheOil2(
                            Util.get1byteToShort(pData[13]),
                            Util.get1byteToShort(pData[14]), (byte) 4);
                }
            }
            break;
            case 0x27: {
                dIndex = pData[2];
                if (mCanbusData.m_n15Unit != dIndex) {
                    i++;
                    mCanbusData.m_n15Unit = (byte) dIndex;
                }

                if (mCanbusData.m_fOilMinute15 != GetTheOil(
                        Util.get1byteToShort(pData[3]),
                        Util.get1byteToShort(pData[4]))) {
                    i++;
                    mCanbusData.m_fOilMinute15 = GetTheOil(
                            Util.get1byteToShort(pData[3]),
                            Util.get1byteToShort(pData[4]));
                }
                if (mCanbusData.m_fOilMinute14 != GetTheOil(
                        Util.get1byteToShort(pData[5]),
                        Util.get1byteToShort(pData[6]))) {
                    i++;
                    mCanbusData.m_fOilMinute14 = GetTheOil(
                            Util.get1byteToShort(pData[5]),
                            Util.get1byteToShort(pData[6]));
                }

                if (mCanbusData.m_fOilMinute13 != GetTheOil(
                        Util.get1byteToShort(pData[7]),
                        Util.get1byteToShort(pData[8]))) {
                    i++;
                    mCanbusData.m_fOilMinute13 = GetTheOil(
                            Util.get1byteToShort(pData[7]),
                            Util.get1byteToShort(pData[8]));
                }

                if (mCanbusData.m_fOilMinute12 != GetTheOil(
                        Util.get1byteToShort(pData[9]),
                        Util.get1byteToShort(pData[10]))) {
                    i++;
                    mCanbusData.m_fOilMinute12 = GetTheOil(
                            Util.get1byteToShort(pData[9]),
                            Util.get1byteToShort(pData[10]));
                }
                if (mCanbusData.m_fOilMinute11 != GetTheOil(
                        Util.get1byteToShort(pData[11]),
                        Util.get1byteToShort(pData[12]))) {
                    i++;
                    mCanbusData.m_fOilMinute11 = GetTheOil(
                            Util.get1byteToShort(pData[11]),
                            Util.get1byteToShort(pData[12]));
                }
                if (mCanbusData.m_fOilMinute10 != GetTheOil(
                        Util.get1byteToShort(pData[13]),
                        Util.get1byteToShort(pData[14]))) {
                    i++;
                    mCanbusData.m_fOilMinute10 = GetTheOil(
                            Util.get1byteToShort(pData[13]),
                            Util.get1byteToShort(pData[14]));
                }
                if (mCanbusData.m_fOilMinute9 != GetTheOil(
                        Util.get1byteToShort(pData[15]),
                        Util.get1byteToShort(pData[16]))) {
                    i++;
                    mCanbusData.m_fOilMinute9 = GetTheOil(
                            Util.get1byteToShort(pData[15]),
                            Util.get1byteToShort(pData[16]));
                }
                if (mCanbusData.m_fOilMinute8 != GetTheOil(
                        Util.get1byteToShort(pData[17]),
                        Util.get1byteToShort(pData[18]))) {
                    i++;
                    mCanbusData.m_fOilMinute8 = GetTheOil(
                            Util.get1byteToShort(pData[17]),
                            Util.get1byteToShort(pData[18]));
                }
                if (mCanbusData.m_fOilMinute7 != GetTheOil(
                        Util.get1byteToShort(pData[19]),
                        Util.get1byteToShort(pData[20]))) {
                    i++;
                    mCanbusData.m_fOilMinute7 = GetTheOil(
                            Util.get1byteToShort(pData[19]),
                            Util.get1byteToShort(pData[20]));
                }
                if (mCanbusData.m_fOilMinute6 != GetTheOil(
                        Util.get1byteToShort(pData[21]),
                        Util.get1byteToShort(pData[22]))) {
                    i++;
                    mCanbusData.m_fOilMinute6 = GetTheOil(
                            Util.get1byteToShort(pData[21]),
                            Util.get1byteToShort(pData[22]));
                }
                if (mCanbusData.m_fOilMinute5 != GetTheOil(
                        Util.get1byteToShort(pData[23]),
                        Util.get1byteToShort(pData[24]))) {
                    i++;
                    mCanbusData.m_fOilMinute5 = GetTheOil(
                            Util.get1byteToShort(pData[23]),
                            Util.get1byteToShort(pData[24]));
                }
                if (mCanbusData.m_fOilMinute4 != GetTheOil(
                        Util.get1byteToShort(pData[25]),
                        Util.get1byteToShort(pData[26]))) {
                    i++;
                    mCanbusData.m_fOilMinute4 = GetTheOil(
                            Util.get1byteToShort(pData[25]),
                            Util.get1byteToShort(pData[26]));
                }

                if (mCanbusData.m_fOilMinute3 != GetTheOil(
                        Util.get1byteToShort(pData[27]),
                        Util.get1byteToShort(pData[28]))) {
                    i++;
                    mCanbusData.m_fOilMinute3 = GetTheOil(
                            Util.get1byteToShort(pData[27]),
                            Util.get1byteToShort(pData[28]));
                }

                if (mCanbusData.m_fOilMinute2 != GetTheOil(
                        Util.get1byteToShort(pData[29]),
                        Util.get1byteToShort(pData[30]))) {
                    i++;
                    mCanbusData.m_fOilMinute2 = GetTheOil(
                            Util.get1byteToShort(pData[29]),
                            Util.get1byteToShort(pData[30]));
                }

                if (mCanbusData.m_fOilMinute1 != GetTheOil(
                        Util.get1byteToShort(pData[31]),
                        Util.get1byteToShort(pData[32]))) {
                    i++;
                    mCanbusData.m_fOilMinute1 = GetTheOil(
                            Util.get1byteToShort(pData[31]),
                            Util.get1byteToShort(pData[32]));
                }
            }
            break;
        }
        if (i > 0) {
            mCanbusData.setRefreshType(CanBaseData.CanOilType);
            NotifyUI(mCanbusData, pData[0]);
        }
    }

    public float GetTheOil2(short data, short data2, short oilindex) {
        mCanbusData.isHave[oilindex] = 1;
        if (data2 == 0xff && data == 0xff) {
            mCanbusData.isHave[oilindex] = 0;
            return 0;
        }
        return (data * 256 + data2) * 0.1f;
    }

    public float GetTheOil(short data, short data2) {
        if (data2 == 0xff && data == 0xff) {
            return 0xffff * 0.1f;
        }
        return (data * 256 + data2) * 0.1f;
    }

    private void ReadPowerInfo(byte[] pData, int size) {
        if (Util.getData(pData[2], 7) == 0x01) {// 是否为油电混合
            Menu[4][0] = R.drawable.can_power_n;
        } else {
            Menu[4][0] = 0;
        }
        mCanbusData.mBattery = Util.getData(pData[2], 0, 3);
        mCanbusData.mMotorToBattery = Util.getData(pData[3], 0);
        mCanbusData.mMotorToWheel = Util.getData(pData[3], 1);
        mCanbusData.mEngineToMotor = Util.getData(pData[3], 2);
        mCanbusData.mEngineToWheel = Util.getData(pData[3], 3);
        mCanbusData.mBatteryToMotor = Util.getData(pData[3], 4);
        mCanbusData.mWheelToMotor = Util.getData(pData[3], 5);
        NotifyUI(mCanbusData, pData[0]);
    }

    int old_door_data;
	private void ReadDoorInfo(byte[] pData, int size) {
        mCanbusData.m_bIG = (byte) Util.getData(pData[3], 1, 1);
		mDoorView.mRear=Util.getData(pData[2],3,3);
		mDoorView.mRearLeft=Util.getData(pData[2],4,4);
		mDoorView.mRearRight=Util.getData(pData[2],5,5);
		mDoorView.mFrontLeft=Util.getData(pData[2],6,6);
		mDoorView.mFrontRight=Util.getData(pData[2],7,7);
			
		int nIsHasOneOpen = mDoorView.mRear
			+ mDoorView.mFrontLeft + mDoorView.mFrontRight
			+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0 ) {
		    mDoorView.HideMsg();
			} else { 
				if(old_door_data!=Util.getData(pData[2], 3, 7))
					mDoorView.RefreshWithoutTimeout();
			}
			old_door_data = Util.getData(pData[2], 3, 7);
		}
		
		String version="";
		private void ReadVersionInfo(byte[] pData, int size) {
			  byte[] data  = new byte[size];
				for(int i = 0;i < size - 2;i++)
				{
					data[i] = pData[i+2];
				}
				 version = "";
				try {
					version = new String(data,"ISO-8859-1");
				} catch (UnsupportedEncodingException e) {
					e.printStackTrace();
				}
				mCanbusData.CanVersion = version;
		}

    private void ReadAirInfo_Rear(byte[] pData, int size) {
        air_obj_rear.setLeftTemp(getTemp(pData[2]&0xFF));
        air_obj_rear.setRightTemp(getTemp(pData[3]&0xFF));
        air_obj_rear.windLevelMax(7);
        air_obj_rear.windLevel(Util.getData(pData[4], 0, 3));
        air_obj_rear.windMode(dealWindMode(Util.getData(pData[4], 4, 7)));
        air_obj_rear.autoMode(Util.getData(pData[6],0,0));
        air_obj_rear.dual(Util.getData(pData[6],2,2));

        if ((air_obj_rear.getPowerFlag() == 1 || air_obj_rear.getWind_level() >= 0)
                && CanApp.air_show) {
            mAirView_rear.Refresh();
        } else {
            if (mAirView_rear.getShow()) {
                mAirView_rear.HideMsg();
            }
        }
    }
	
	    int old_outdoor_data = 0;
	    private void ReadAirInfo(byte[] pData, int size) {
            air_obj.setLeftTemp(getTemp(pData[2] & 0xFF));
            air_obj.setRightTemp(getTemp(pData[3] & 0xFF));
            air_obj.windLevelMax(7);
            air_obj.windLevel(Util.getData(pData[4], 0, 3));
            air_obj.windMode(dealWindMode(Util.getData(pData[4], 4, 7)));
            air_obj.leftChairHeat(Util.getData(pData[5], 0, 1));
            air_obj.rightChairHeat(Util.getData(pData[5], 4, 5));
            air_obj.frontDisFog(Util.getData(pData[5], 3, 3));   //前窗雨刷-前除霜
            air_obj.setRearLock(Util.getData(pData[5], 2, 2)); //后空调控制
            air_obj.autoMode(Util.getData(pData[6], 0, 0));
            air_obj.AC(Util.getData(pData[6], 1, 1));
            air_obj.dual(Util.getData(pData[6], 2, 2));
            if (Util.getData(pData[6], 3, 3) == 0) {
                air_obj.cycleMode(2);
            } else {
                air_obj.cycleMode(1);
            }
            air_obj.setFollower(Util.getData(pData[6], 4, 4));
            air_obj.rearDisFog(Util.getData(pData[6], 6, 6));
            air_obj.maxFront(Util.getData(pData[6], 7, 7)); //前窗除雾

            air_obj.setWindModeRight(dealWindMode(Util.getData(pData[8], 4, 7)));

            int outdoorTemp = Util.get1byteToShort(pData[7]);
            int outdoorData = Util.get1byteToShort(pData[7]);
            if (outdoorData != old_outdoor_data) {
                mCanbusData.outdoortemp = String.format("%d", outdoorTemp - 40)
                        + mServiceContext.getString(R.string.Centigrade);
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

	    private String getTemp(int data) {
	        String tDataStr = "";
	        if(data == 0x10) {
	            tDataStr = "LO";
	        }else if(data == 0x50) {
	            tDataStr = "HI";
	        }else {
	            tDataStr = data*0.5f +"";
	        }
	        return tDataStr;
	    }
	
	    private int dealWindMode(int data) {
	        switch (data) {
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
	            return MyContants.WM_UP_PARALLEL;
	        case 0x06:
	            return MyContants.WM_UP;
	        case 0x07:
	            return MyContants.WM_UP_PARALLEL_DOWN;
	        }
	        return 0;
	    }
	    
	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex,
			int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname,
			int mHour, int mMinute, int mSecond) {
        // TODO Auto-generated method stub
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
            length_title = mTitle.getBytes("UTF-16LE").length;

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
        title_arr[2] = 0x11;
        sendSrcCmdByCharSet(title_arr, mTitle, 3, "UTF-16LE");
        title_arr = null;

        int len_alblum = 0;
        if (mAlbum != null) {
            if (mAlbum.length() > 20) {
                mAlbum = mAlbum.substring(0, 19) + "...";
            }
        }
        try {
            len_alblum = mAlbum.getBytes("UTF-16LE").length;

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
        mAlbumArr[2] = 0x11;
        sendSrcCmdByCharSet(mAlbumArr, mAlbum, 3, "UTF-16LE");
        mAlbumArr = null;

        int len_atist = 0;
        if (mArtist != null) {
            if (mArtist.length() > 20) {
                mArtist = mArtist.substring(0, 19) + "...";
            }
        }
        try {
            len_atist = mArtist.getBytes("UTF-16LE").length;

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
        mArtistArr[2] = 0x11;
        sendSrcCmdByCharSet(mArtistArr, mArtist, 3, "UTF-16LE");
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
//            Log.d(TAG,"sendSrcCmdByCharSet srcCmd="+ConvertHelper.byte2HexString(srcCmd));
        } catch (Exception e) {
            // TODO: handle exception
//            Log.i(TAG, e.getMessage());
        }

    }

    @Override
	public synchronized void ModeChangCallBack(int curMode, String arg1) {
        super.ModeChangCallBack(curMode, arg1);
        byte[] data = new byte[10];
        data[0] = (byte) 0xC0;
        data[1] = 0x08;
        switch (curMode) {
            case AppMode.TUNER:
                sendStringCmd("C0020101");
                break;
            case AppMode.MUSIC:
            case AppMode.VIDEO:
                sendStringCmd("C0020813");
                sendStringCmd("C10108");
                break;
            case AppMode.AUX:
                sendStringCmd("C0080730000000000000");
                sendStringCmd("C10120");
                break;
            case AppMode.BTA2DP:
                sendStringCmd("C0020B22");
                sendStringCmd("C10110");
                break;
            case AppMode.BTHFP:
                sendStringCmd("C0020540");
                break;
            case CanDataBaseDecorder.POWER_OFF:
                data[2] = 0x00;
                data[3] = 0x00;
                break;
            case AppMode.TV:
                sendStringCmd("C0020330");
                sendStringCmd("C10140");
                break;
            case AppMode.NAVI:
                sendStringCmd("C0020430");
                break;
            case AppMode.IPOD:
                sendStringCmd("C0020612");
                break;
            default:
                return;
        }
    }

    @Override
	public void BtInfo(int type) {
//        Log.d(TAG,"BtInfo type="+type);
        sendStringCmd("C0020540");
	}

	@Override
	public boolean RadioInfo() {
        byte radioArr[] = new byte[0x0A];
        radioArr[0] = (byte) 0xC0;
        radioArr[1] = 0x08;
        radioArr[2] = 0x01;
        radioArr[3] = 0x01;
        radioArr[4] = 0x00;
        //RadioInfoData.RadioInfo_Freq=RadioInfoData.RadioInfo_Freq/10;
//        Log.i(TAG, "RadioInfoData.RadioInfo_Freq " + RadioInfoData.RadioInfo_Freq);

        if (RadioInfoData.RadioInfo_band < 3) //fm
        {
            radioArr[4] = 0x00;
            radioArr[5] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
            radioArr[6] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);
            sendStringCmd("C10102");
        } else { //am
            radioArr[4] = 0x10;
            radioArr[5] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
            radioArr[6] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);
            sendStringCmd("C10101");
        }

        radioArr[7] = (byte) RadioInfoData.RadioInfo_FreqNum;
        radioArr[8] = 0x00;
        radioArr[9] = 0x00;
//        Log.i(TAG, ConvertHelper.byte2HexString(radioArr));

        sendCmdToCan(radioArr, radioArr.length);
        radioArr = null;
        return false;
    }

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
	}

	@Override
	public void eqBalanceInfoChang() {
	} 
	
	public String getStr(int str_id) {
		return CanApp.GetInstance().getApplicationContext().getResources().getString(str_id);
	}
	
	@Override
	public void AccOffOnStatus(int AccOn) {
		super.AccOffOnStatus(AccOn);
		//acc 上电时，发送时间信息。
		if(AccOn==1) {
		    RequestData();
		}
	}

	@Override
	public void TimeChangCallBack() {
        super.TimeChangCallBack();
    }
	/**=========================================================*/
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

    public IAir getAirBean_rear() {
        if (air_obj_rear == null) {
            air_obj_rear = new AIR();
        }
        return air_obj_rear;
    }

    public CanAirWindowDisp getAirWindow_rear() {
        if (mAirView_rear == null) {
            mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all,
                    air_obj_rear);
        }
        return mAirView_rear;
    }

	    @Override
	    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
	        super.OnItemClickCanMenuFragment(canActivity, imageID);
	        if (canActivity == null) {
	            return;
	        }
	        if (imageID == R.drawable.can_air){
	            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
	        }else if(imageID == R.drawable.can_setting) {
				canActivity.switchFragment(HW_SettingFragmet.class.getName());
            }else if (imageID == R.drawable.can_eq) {
                canActivity.switchFragment(UIEQFragment.class.getName());
            } else if(imageID == R.drawable.can_oil) {
                canActivity.switchFragment(XFY_ToyotaOilFragment.class.getName());
            } else if(imageID==R.drawable.can_power_n){
                canActivity .switchFragment(XFY_ToyotaPowerFragment.class.getName());
            } else if (imageID == R.drawable.can_info){
                canActivity.switchFragment(CarInfoUIFragment.class.getName());
            }
	    }
	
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
    public void handleSWCPress(int keycode) {
        if (mCurrentSWCKeyCode != 0 || mbSWCLongPress == true) {
            return;
        }
        mbSWCLongPress = false;
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mHandler.removeMessages(SWC_LONG_PRESS);

        switch (keycode) {
            case 0x01:
            case 0x81:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x02:
            case 0x82:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x03:
            case 0x84:
            case 0x14:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x04:
            case 0x83:
            case 0x13:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x07:
            case 0x88:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x09:
                if(BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                        BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                }else{
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x0A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
//		case 0x0B:
//			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
//			break;
            case 0x86:// 上
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CCW;
                break;
            case 0x85:// 下
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CW;
                break;
            case 0x15:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
                break;
            case 0x16:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x87: // power 短按是静音 长按是power。
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            default:
                mCurrentSWCKeyCode = 0;
                break;
        }

    }

    private void ReadEqInfo(byte[] pData, int size) {
	   if(pData[0] == 0x31) {
           mEqDataInfo.m_bCurrVol = (byte) pData[5];
           mEqDataInfo.m_bTre = (byte) (Util.getData(pData[3], 0, 3) - 2);
           mEqDataInfo.m_bBass = (byte) (Util.getData(pData[3], 4, 7) - 2);
           mEqDataInfo.m_bMid = (byte) (Util.getData(pData[4], 4, 7) - 2);
           if(Util.getData(pData[4], 0, 3) == 1) {
               mEqDataInfo.m_bOnOffTemp = 1;
           }else {
               mEqDataInfo.m_bOnOffTemp = 0;
           }
           mEqDataInfo.m_bFad = (byte) (Util.getData(pData[2], 4, 7));
           mEqDataInfo.m_bBal = (byte) (Util.getData(pData[2], 0, 3));
           if(Util.getData(pData[6], 0, 0) == 0) {
               mEqDataInfo.m_bSurroundSound = 1;
           }else if(Util.getData(pData[6], 0, 0) == 1) {
               mEqDataInfo.m_bSurroundSound = 0;
           }

       } else if(pData[0] == 0x32){
           mCanbusData.m_bPAPower = (byte) Util.getData(pData[2], 6);
           if (Util.getData(pData[2], 6) == 0x01) {
               Menu[2][0] = R.drawable.can_eq;
           } else {
               Menu[2][0] = 0;
           }
           if(Util.getData(pData[2], 7, 7) == 0) {
               mEqDataInfo.m_bMute = 1;
           }else if(Util.getData(pData[2], 7, 7) == 1) {
               mEqDataInfo.m_bMute = 0;
           }
       }

//	   Log.d(TAG,"ReadEqInfo pData[0]="+pData[0]+"mCanbusData.m_bPAPower="+mCanbusData.m_bPAPower);
//	   Log.d(TAG,"ReadEqInfo pData[0]="+pData[0]+"mEqDataInfo.m_bBass="+mEqDataInfo.m_bBass);
//	   Log.d(TAG,"ReadEqInfo pData[0]="+pData[0]+"mEqDataInfo.m_bMid="+mEqDataInfo.m_bMid);
//	   Log.d(TAG,"ReadEqInfo pData[0]="+pData[0]+"mEqDataInfo.m_bFad="+mEqDataInfo.m_bFad);
//	   Log.d(TAG,"ReadEqInfo pData[0]="+pData[0]+"mEqDataInfo.m_bBal="+mEqDataInfo.m_bBal);
//	   Log.d(TAG,"ReadEqInfo pData[0]="+pData[0]+"mEqDataInfo.m_bSurroundSound="+mEqDataInfo.m_bSurroundSound);
//	   Log.d(TAG,"ReadEqInfo pData[0]="+pData[0]+"mEqDataInfo.m_bOnOffTemp="+mEqDataInfo.m_bOnOffTemp);
//	   Log.d(TAG,"ReadEqInfo pData[0]="+pData[0]+"mEqDataInfo.m_bMute="+mEqDataInfo.m_bMute);
        mCanbusData.setRefreshType(CanBaseData.CanEQType);
        NotifyUI(mCanbusData, pData[1]);

    }

    public Object getPageDataInfo() {
        return mEqDataInfo;
    }

    class EqPageOnClick implements UIEQDataInfo.OnClickInterface {
        @Override
        public void onClick(View v) {
            byte[] data = new byte[0x04];
            data[0] = (byte) 0x84;
            data[1] = (byte) 0x02;
            switch (v.getId()) {
                case R.id.btn_treb_add:
                    if (mEqDataInfo.m_bTre < 0x0A && mEqDataInfo.m_bTre >= 0) {
                        data[2] = 0x05;
                        data[3] = (byte)(mEqDataInfo.m_bTre+2+1);
                        sendCmdToCan(data, data.length);
                    }
                    break;
                case R.id.btn_treb_sub:
                    if (mEqDataInfo.m_bTre <= 0x0A && mEqDataInfo.m_bTre > 0) {
                        data[2] = 0x05;
                        data[3] = (byte)(mEqDataInfo.m_bTre+2-1);
                        sendCmdToCan(data, data.length);
                    }
                    break;
                case R.id.btn_mid_add:
                    if (mEqDataInfo.m_bMid < 0x0A && mEqDataInfo.m_bMid >= 0) {
                        data[2] = 0x06;
                        data[3] = (byte)(mEqDataInfo.m_bMid+2+1);
                        sendCmdToCan(data, data.length);
                    }
                    break;
                case R.id.btn_mid_sub:
                    if (mEqDataInfo.m_bMid <= 0x0A && mEqDataInfo.m_bMid > 0) {
                        data[2] = 0x06;
                        data[3] = (byte)(mEqDataInfo.m_bMid+2-1);
                        sendCmdToCan(data, data.length);
                    }
                    break;
                case R.id.btn_bass_add:
                    if (mEqDataInfo.m_bBass < 0x0A && mEqDataInfo.m_bBass >= 0) {
                        data[2] = 0x04;
                        data[3] = (byte)(mEqDataInfo.m_bBass+2+1);
                        sendCmdToCan(data, data.length);
                    }
                    break;
                case R.id.btn_bass_sub:
                    if (mEqDataInfo.m_bBass <= 0x0A && mEqDataInfo.m_bBass > 0) {
                        data[2] = 0x04;
                        data[3] = (byte)(mEqDataInfo.m_bBass+2-1);
                        sendCmdToCan(data, data.length);
                    }
                    break;
                case R.id.btn_balance_left:
                    if (mEqDataInfo.m_bBal <= 0x0E && mEqDataInfo.m_bBal > 0) {
                        data[2] = 0x02;
                        data[3] = (byte)(mEqDataInfo.m_bBal-1);
                        sendCmdToCan(data, data.length);
                    }
                    break;
                case R.id.btn_balance_right:
                    if (mEqDataInfo.m_bBal < 0x0E && mEqDataInfo.m_bBal >= 0) {
                        data[2] = 0x02;
                        data[3] = (byte)(mEqDataInfo.m_bBal+1);
                        sendCmdToCan(data, data.length);
                    }
                    break;
                case R.id.btn_balance_down:
                    if (mEqDataInfo.m_bFad < 0x0E && mEqDataInfo.m_bFad >= 0) {
                        data[2] = 0x01;
                        data[3] = (byte)(mEqDataInfo.m_bFad+1);
                        sendCmdToCan(data, data.length);
                    }
                    break;
                case R.id.btn_balance_up:
                    if (mEqDataInfo.m_bFad <= 0x0E && mEqDataInfo.m_bFad > 0) {
                        data[2] = 0x01;
                        data[3] = (byte)(mEqDataInfo.m_bFad-1);
                        sendCmdToCan(data, data.length);
                    }
                    break;
                case R.id.btn_vol_add:
                    if (mEqDataInfo.m_bCurrVol < 63 && mEqDataInfo.m_bCurrVol >= 0) {
                        data[2] = 0x07;
                        data[3] = (byte)(mEqDataInfo.m_bCurrVol+1);
                        sendCmdToCan(data, data.length);
                    }
                    break;
                case R.id.btn_vol_sub:
                    if (mEqDataInfo.m_bCurrVol <= 63 && mEqDataInfo.m_bCurrVol > 0) {
                        data[2] = 0x07;
                        data[3] = (byte)(mEqDataInfo.m_bCurrVol-1);
                        sendCmdToCan(data, data.length);
                    }
                    break;
                case R.id.tv_mute:
                    data[2] = 0x0A;
                    data[3] = mEqDataInfo.m_bMute;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.tv_SurroundSound:
                    data[2] = 0x09;
                    data[3] = mEqDataInfo.m_bSurroundSound;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.tv_on_off_temp:
                    data[2] = 0x03;
                    if(mEqDataInfo.m_bOnOffTemp == 1) {
                        data[3] = 0x08;
                    }else {
                        data[3] = 0x01;
                    }
                    sendCmdToCan(data, data.length);
                    break;
                default:
                    break;
            }
        }
    }


}
