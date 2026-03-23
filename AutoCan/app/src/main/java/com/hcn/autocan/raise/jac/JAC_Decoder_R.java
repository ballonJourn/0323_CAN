/**
 *
 */
package com.hcn.autocan.raise.jac;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Calendar;

import static android.carsource.McuConstant.*;

import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnTouch;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.dogen.dodge.DJ_KuweiDecoder;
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
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.base.CanDataBaseDecorder.BTinfo2;
import com.hcn.base.CanDataBaseDecorder.RadioInfoData;
import com.hcn.util.ConvertHelper;
import com.hcn.util.Util;
import com.hcn.util.Utility;

import android.content.ContentResolver;
import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import com.hcn.common.*;
import com.hcn.util.VoiceCtrlContants;

/**
 * @author lhr
 * 2018-08-18
 */
public class JAC_Decoder_R extends CanDataBaseDecorder {

    String TAG = MyContants.TAG + "jac_decoder";
    int[][] JAC_Menu = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_tpms, R.string.TPMS},
			{R.drawable.can_air, R.string.main_carAir}
            //{ R.drawable.can_power_n, R.string. main_power },
    };

	int[][] JAC_Menu_S7 = {
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_tpms, R.string.TPMS},
			{ R.drawable.can_eq, R.string.main_caneq }
	};

	int[][] JAC_Menu_360 = {
			{ R.drawable.can_setting, R.string.main_canset }, 
			{ R.drawable.can_tpms, R.string.TPMS }, 
			{ R.drawable.can_panorama, R.string.raz_chAn_cam }, 
			};

	//for JAC IEV7S
	int[][] JAC_Menu_TPMS_360_Power_Setting = {
			{R.drawable.can_setting, R.string.main_canset},
			{ R.drawable.can_tpms, R.string.TPMS },
			{R.drawable.can_info, R.string.main_carinfo},
			{R.drawable.can_battery_n, R.string.hw_jh_str_charge_set},
			{ R.drawable.can_panorama, R.string.raz_chAn_cam },
	};

    int[][] JAC_Menu_power = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_tpms, R.string.TPMS},
            {R.drawable.can_info, R.string.main_carinfo},
            {R.drawable.can_battery_n, R.string.hw_jh_str_charge_set},
    };
    int[][] JAC_Menu_x6={
			{R.drawable.can_air, R.string.main_carAir},
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_tpms, R.string.TPMS},
			{R.drawable.can_panorama, R.string.raz_chAn_cam},
	};


	int [] VISIBLE_ID_AIR= {
			R.id.air_set_air_off_on,
			R.id.air_set_ac,
			R.id.air_set_cycle_btn,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_down,
			R.id.air_set_wind_up,
			R.id.air_set_wind_up_down,
			R.id.air_set_fan_add,
			R.id.air_set_fan_dec,
			R.id.air_set_left_t_add,
			R.id.air_set_left_t_dec,
			R.id.air_set_right_t_add,
			R.id.air_set_right_t_dec,
			R.id.air_set_ac_max,
			R.id.air_set_fornt_heat,
			R.id.air_set_back_heat,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
	};


	private CanBusData_R_JAC mCanbusData;
    private ITpms front_left_tpms;
    private ITpms front_right_tpms;
    private ITpms rear_left_tpms;
    private ITpms rear_right_tpms;
    private ITpms bk_tpms;
    private ArrayList<ITpms> tpmsList = new ArrayList<ITpms>();
    private FrontRadarWindow mFrontRadarView = null;
    protected CanAirWindowDisp mAirView = null;
    private IAir air_obj;
    private ArrayList<IMenuItem> allMenu=new ArrayList<IMenuItem>();
    private RadarOnClick mRadarOnClick = null;
    /**
     * @param mContext
     */
    public JAC_Decoder_R(Context mContext) {
        super(mContext);
        mCanbusData = (CanBusData_R_JAC) getCanbusData();

        air_obj = new AIR();
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
		initEQ();
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_JAC_R05 ||
			CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_JAC_IEV7S||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_JAC_SiHaoX6){
        	mRadarOnClick = new ChangAnRadarOnClick();
   			mRadarVedioView.setRadarOnClick(mRadarOnClick);
   			mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {
   	            
   	            @Override
   	            public void OnTouch(View v, MotionEvent  event) { 
   	            	switch(event.getAction())
   	            	{
   	            	case MotionEvent.ACTION_DOWN:
   	            		layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
   	            		layout_360_ctrl.setVisibility(View.VISIBLE);
   	 					layout_360_ctrl=null;
   	 					imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
   	 					imgv.setVisibility(View.GONE);
   	 					ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
   	 					camera_close.setVisibility(View.VISIBLE);
   	 					camera_close=null;
   	 					
   	 					Button temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
   	 					temp.setText(getStr(R.string.JAC_2D_3D));
   	 					temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
   	 					temp.setText(getStr(R.string.JAC_fullscreen));
   	 					temp = null;
   	            		myHandler.removeMessages(DISMISS_ICON);
   	            		myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
   	            		break;
   	            	case MotionEvent.ACTION_MOVE:
   	            		
   	            		break;
   	         	case MotionEvent.ACTION_UP:
	            		
	            		break;
   	            	}
   	            
   	            }
   	        });
        }
        mDoorView = new CanDoorWindow(R.layout.door_layout);

        front_left_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
        front_right_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
        rear_left_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
        rear_right_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
        bk_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());

        initSetting();
		air_obj.setVisibleID(VISIBLE_ID_AIR);
    }

    @Override
    public void RequestData() {
        // TODO Auto-generated method stub
        byte[] cmdByte = new byte[4];
        cmdByte[0] = (byte) 0x90;
        cmdByte[1] = 0x02;
        cmdByte[2] = 0x28;  //请求基本信息
        cmdByte[3] = 0x00;
        sendCmdToCan(cmdByte, 4);

        cmdByte[2] = 0x7f;  //请求版本号
        sendCmdToCan(cmdByte, 4);

        cmdByte[2] = 0x3A;
        sendCmdToCan(cmdByte, 4);
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BASE_JAC_IEV6E) {
            cmdByte[2] = 0x3C;
            sendCmdToCan(cmdByte, 4);

            cmdByte[2] = 0x3D;
            sendCmdToCan(cmdByte, 4);

            cmdByte[2] = 0x3E;
            sendCmdToCan(cmdByte, 4);
        }

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_JAC_IEV7S) {
			cmdByte[2] = 0x40;
			sendCmdToCan(cmdByte, 4);
		}
    }

    @Override
    public int[][] getMainMenuItemData() {
        // TODO Auto-generated method stub
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_BASE_JAC_IEV6E)
		{
			return JAC_Menu_power;
		}
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_JAC_R05)
		{
			return JAC_Menu_360;
		}
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_JAC_IEV7S) {
			return JAC_Menu_TPMS_360_Power_Setting;
		}
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_JAC_RUIS7 ){
			return JAC_Menu_S7;
		}if (CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_JAC_SiHaoX6){
			return JAC_Menu_x6;
		}
        return JAC_Menu;
    }

    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if (mCanbusData == null) {
            mCanbusData = new CanBusData_R_JAC();
        }
        return mCanbusData;
    }

    private byte[] airArr = null;
    private byte[] KeyArr = null;
    private byte[] tpmsArr = null;
    private byte[] tpmsWarnArr = null;
    private byte[] pannelArr = null;

    @Override
    public boolean ParseData(byte[] pData, int size) {
        // TODO Auto-generated method stub
        switch (pData[0]) {
		case 0x02:
			if(CanApp.getCanBusType()!=AutoCanBusType.eCBT_RAISE_BASE_JAC_IEV6E) {
				return false;
			} 
			   if(pData[2]==2)
			   {
				   goToOffset(pData[3], OpandoraKeyIndex.KEY_VOL_ADD);
				   return false;
			   }else if(pData[2]==3)
			   {  
				   goToOffset(pData[3], OpandoraKeyIndex.KEY_VOL_DEC);
				   return false;
			   }
			   
			if(!Util.checkDiff(pData,pannelArr,pData[1],2))
			{
				return false;
			}
                pannelArr = pData;
                release_type = 2;
                if ((pData[3] & 0xff) == 1) {
                    panelClick(pData[2] & 0xFF);
                    press_type = 2;
                } else if ((pData[3] & 0xff) == 0) {
                    handleSWCRelease(mCurrentSWCKeyCode);
                }
                break;
            case 0x11:
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                airArr = pData;
                ReadAirInfo(pData, size);
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
				NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x7f:
				updateVersionInfo(mCanbusData,pData, size);
                break;
            case 0x38:
                if (!Util.checkDiff(pData, tpmsArr, pData[1], 2)) {
                    return false;
                }
                tpmsArr = pData;
                ReadTpmsInfo(pData, size);
                break;
            case 0x39:
                if (!Util.checkDiff(pData, tpmsWarnArr, pData[1], 2)) {
                    return false;
                }
                tpmsWarnArr = pData;
                ReadTpmsWarnInfo(pData, size);
                break;
            case 0x22:
            case 0x23:
                ReadRadarInfo(pData, size);
                break;
            case 0x21:
                ReadKeyInfo(pData, size);
                break;
            case 0x28:
                ReadDoorInfo(pData, size);
                break;
            case 0x30:
                readAngleInfo(pData);
                break;
            case 0x3A:
                ReadSettingInfo(pData, size);
                break;
            case 0x3C:
            case 0x3D:
            case 0x3E:
                ReadEnergyInfo(pData, size);
                break;
			case 0x3B:
				read360State(pData, size);
			case 0x40:
				readCharge_set(pData, size);
				break;
	        case 0x60:
				readEQInfo(pData);
				break;
			case 0x64:
				readAtmLightsInfo(pData,size);
				break;
        }
        return false;
    }

	ISettingItem item_atmos_bright = new SettingItem();//亮度
	ISettingItem item_atmos_mode = new SettingItem();//模式
	ISettingItem item_atmos_color = new SettingItem();//颜色
	ISettingItem item_atmos_colour = new SettingItem();//色彩
	ISettingItem item_atmos_two_colour = new SettingItem();//色彩2
	ISettingItem item_atmos_three_colour = new SettingItem();//色彩3
	ISettingItem item_atmos_four_colour = new SettingItem();//色彩4
	ISettingItem item_atmos_five_colour = new SettingItem();//色彩5
	//mode
	private int mode_value=0;
	//color
	private int color_value=0;
	//colour
	private int colour_value=0;
	private int colour_value2=0;
	private int colour_value3=0;
	private int colour_value4=0;
	private int colour_value5=0;
	//brightness
	private int bright_value=0;
	//氛围灯信息
    private void readAtmLightsInfo(byte[] pData, int size){
		//bright
//		bright_value=(byte)pData[2];
//		item_atmos_bright.setShowValue(getStr(bright_value));

		//mode
		switch (pData[3]){
			case 0x00:
				item_atmos_mode.setShowValue(getStr(R.string.static_mode));
				mode_value=0x00;
				break;
			case 0x01:
				item_atmos_mode.setShowValue(getStr(R.string.breathe_mode));
				mode_value=0x01;
				break;
			case 0x02:
				item_atmos_mode.setShowValue(getStr(R.string.flow_mode));
				mode_value=0x02;
				break;
		}
		//color
		switch (pData[4]){
			case 0x00:
				item_atmos_color.setShowValue(getStr(R.string.spring_color));
				color_value=0x00;
				break;
			case 0x01:
				item_atmos_color.setShowValue(getStr(R.string.fire_color));
				color_value=0x01;
				break;
			case 0x02:
				item_atmos_color.setShowValue(getStr(R.string.autunm_color));
				color_value=0x02;
				break;
			case 0x03:
				item_atmos_color.setShowValue(getStr(R.string.snow_color));
				color_value=0x03;
				break;
			case 0x04:
				item_atmos_color.setShowValue(getStr(R.string.greens_color));
				color_value=0x04;
				break;
			case 0x05:
				item_atmos_color.setShowValue(getStr(R.string.purples_reds_color));
				color_value=0x05;
				break;
			case 0x06:
				item_atmos_color.setShowValue(getStr(R.string.gold_color));
				color_value=0x06;
				break;
			case 0x07:
				item_atmos_color.setShowValue(getStr(R.string.blue_color));
				color_value=0x07;
				break;
			case 0x08:
				item_atmos_color.setShowValue(getStr(R.string.purple_color));
				color_value=0x08;
				break;
			case 0x09:
				item_atmos_color.setShowValue(getStr(R.string.custom_color));
				color_value=0x09;
				break;

		}
		//colour
//		colour_value=(byte)pData[5];
//		item_atmos_colour.setShowValue(getStr(colour_value));
//		colour_value2=(byte)pData[6];
//		item_atmos_two_colour.setShowValue(getStr(colour_value));
//		colour_value3=(byte)pData[7];
//		item_atmos_three_colour.setShowValue(getStr(colour_value3));
//		colour_value4=(byte)pData[8];
//		item_atmos_four_colour.setShowValue(getStr(colour_value4));
//		colour_value5=(byte)pData[9];
//		item_atmos_five_colour.setShowValue(getStr(colour_value5));
//		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
//		NotifyUI(mCanbusData, CanBaseData.CanSetUIType1);
	}

    private void readCharge_set(byte[] pData, int size) {
		mCanbusData.setCharge_set((Util.getData(pData[2], 6, 7)) - 1);
	}

	@Override
    public void goToOffset(int counter, int keyCode) {
        for (int i = 0; i < counter; i++) {
            PerformSWCKey(keyCode);
        }
    }

    private void panelClick(int keyCode) {
        // TODO Auto-generated method stu
        if (mCurrentSWCKeyCode != 0
                || mbSWCLongPress == true) {
            return;
        }
        mbSWCLongPress = false;
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mHandler.removeMessages(SWC_LONG_PRESS);

        switch (keyCode) {
            	case 0x01:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
	            	 mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
	            	 break;
	             case 0x04:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
	            	 break;
	             case 0x05:
	             case 0x0A:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
	            	 break;
	             case 0x06:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
	            	 break;
	             case 0x07:
                mCurrentSWCKeyCode = K_AS;
                break;
	             case 0x08://下一曲，菜单右
	                   mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
	                  mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
	                  break;
	             case 0x09:
	            	    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
		                  mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
	            	 break;
	             case 0x0B:
			Util.startFileManager(mServiceContext);
	            	 break;

            default:
                break;
        }
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadEnergyInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        if (pData[0] == 0x3C) {
            mCanbusData.setDriveMode(pData[2]);
            mCanbusData.setGearInfo(pData[3]);
        }

        if (pData[0] == 0x3D) {
            float current = (float) (pData[2] & 0xff) / 10;
            mCanbusData.setCurrentValue(Util.floatCutOne(current));
            float voltage = (float) Util.get2byteToInt(pData[3], pData[4]) / 10;
            mCanbusData.setVoltageValue(Util.floatCutOne(voltage));
        }

        if (pData[0] == 0x3E) {
            float mile = (float) Util.get3byteToInt(pData[2], pData[3], pData[4]) / 10;
            mCanbusData.setSumMile(Util.floatCutOne(mile));

            float reMile = (float) Util.get2byteToInt(pData[5], pData[6]);
            mCanbusData.setRemainMile(Util.floatCutOne(reMile));

            mCanbusData.setBatteryPercent(pData[7] & 0xff);
            mCanbusData.setPowerStream(pData[8]);

            float avgEnergy = (float) Util.get1byteToShort(pData[9]) / 10;
            mCanbusData.setAvgEnergy(Util.floatCutOne(avgEnergy));

            float instantEngy = (float) Util.get1byteToShort(pData[10]) / 10;
            mCanbusData.setInstantEnergy(Util.floatCutOne(instantEngy));

            float engyAir = (float) Util.get1byteToShort(pData[11]) / 10;
            mCanbusData.setEnergyAir(Util.floatCutOne(engyAir));

            float engyRec = (float) Util.get1byteToShort(pData[12]) / 10;
            mCanbusData.setEnergyRecover(Util.floatCutOne(engyRec));

            float engyDri = (float) (Util.get1byteToShort(pData[13]) * 0.75);
            mCanbusData.setEnergyDrive(Util.floatCutOne(engyDri));
        }
        Log.i(TAG, "refresh in decoder");
        mCanbusData.setRefreshType(CanBaseData.OdbInfoType);
        NotifyUI(mCanbusData, pData[1]);
    }

	ISettingItem hw_jh_auto_win =new SettingItem();
//	ISettingItem hw_jh_mirror =new SettingItem(); 
	
	//19S4
	ISettingItem hw_jh_touchboard_sense=new SettingItem();
	ISettingItem hw_jh_outside_light_delay=new SettingItem();
	ISettingItem hw_jh_inside_light_delay=new SettingItem();
	ISettingItem hw_jh_auto_speed_lock=new SettingItem();
	ISettingItem hw_jh_defence_voice=new SettingItem();
	ISettingItem hw_jh_poslight=new SettingItem();
	ISettingItem hw_jh_dirlight=new SettingItem();
	ISettingItem hw_jh_backlight=new SettingItem();

	ArrayList<ISettingItem> settingList=new ArrayList<ISettingItem>();
	IMenuItem menuSetting =new MenuItem();
	
	String[][] auto_win =
		{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
	 ,{"83020100","83020101" }};
	String[][] miroor =
		{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
	 ,{"830100","080101" }};
	//
	String[][] touchboard =
		{{getStr(R.string.raise_hd_low),getStr(R.string.raise_hd_mid),getStr(R.string.raise_hd_high)}
	 ,{"83020300","83020301","83020302" }};
	String[][] outLight =
		{{getStr(R.string.honda_0seconds),getStr(R.string.Peugeot_30seconds),getStr(R.string.Peugeot_60seconds),getStr(R.string.honda_90seconds),getStr(R.string.zotye6) }
	 ,{"83020400","83020401","83020402","83020403","83020404"}};
	String[][] inLight =
		{{"0s","15s","30s","45s","60s"}
	 ,{"83020500","83020501","83020502","83020503","83020504"}};
	String[][] speedlock =
		{{getStr(R.string.hw_gm_close),"15km/h","40km/h" }
	 ,{"83020600","83020601","83020602" }};
	String[][] defenceVoice =
		{{getStr(R.string.hw_gm_close),getStr(R.string.raise_hd_low),getStr(R.string.raise_safety_belt0),getStr(R.string.raise_hd_high)}
	 ,{"83020700","83020701","83020702","83020703" }};
	String[][] poslight =
		{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
	 ,{"83020800","83020801" }};
	String[][] dirlight =
		{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
	 ,{"83020900","83020901" }};
	String[][] backlight =
		{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
	 ,{"83020A00","83020A01","83020A02","83020A03","83020A04",
		 "83020A05","83020A06","83020A07","83020A08","83020A09",
		 "83020A0A","83020A0B","83020A0C","83020A0D","83020A0F"}};
	
	ISettingItem item_0x0C = new SettingItem();
	String[][] str830C =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"83020C00","83020C01" }};

	ISettingItem item_0x0D = new SettingItem();
	String[][] str830D =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"83020D00","83020D01" }};

	ISettingItem item_0x0E = new SettingItem();
	String[][] str830E =
			{{ "1", "2", "3", "4", "5" }
					,{"83020E01","83020E02","83020E03","83020E04","83020E05",}};

	ISettingItem item_0x0F = new SettingItem();
	String[][] str830F =
			{{ "1", "2", "3", "4", "5" }
					,{"83020F01","83020F02","83020F03","83020F04","83020F05",}};

	ISettingItem item_0x10 = new SettingItem();
	String[][] str8310 =
			{{ "70°", "75°", "80°", "85°", "90°", "95°", "100°",}
					,{"83021000","83021001","83021002","83021003","83021004","83021005",}};

	ISettingItem item_0x11 = new SettingItem();
	String[][] str8311 =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"83021100","83021101" }};

	ISettingItem item_0x12 = new SettingItem();
	String[][] str8312 =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"83021200","83021201" }};

	private void initSetting() { 
		 
		hw_jh_auto_win.setItemTitle(getStr(R.string.hw_jh_auto_win));
		hw_jh_auto_win.setItemDialogStr(auto_win);
		
		hw_jh_touchboard_sense.setItemTitle(getStr(R.string.JAC_touchboard));
		hw_jh_touchboard_sense.setItemDialogStr(touchboard);
		
		hw_jh_outside_light_delay.setItemTitle(getStr(R.string.JAC_outlight));
		hw_jh_outside_light_delay.setItemDialogStr(outLight);
		
		hw_jh_inside_light_delay.setItemTitle(getStr(R.string.JAC_inlight));
		hw_jh_inside_light_delay.setItemDialogStr(inLight);
		
		hw_jh_auto_speed_lock.setItemTitle(getStr(R.string.JAC_speedlock));
		hw_jh_auto_speed_lock.setItemDialogStr(speedlock);
		
		hw_jh_defence_voice.setItemTitle(getStr(R.string.JAC_defencevoice));
		hw_jh_defence_voice.setItemDialogStr(defenceVoice);
		//
		hw_jh_poslight.setItemTitle(getStr(R.string.JAC_poslight));
		hw_jh_poslight.setItemDialogStr(poslight);
		
		hw_jh_dirlight.setItemTitle(getStr(R.string.JAC_dirlight));
		hw_jh_dirlight.setItemDialogStr(dirlight);
		
		hw_jh_backlight.setItemTitleRid(R.string.JAC_backlight);
		hw_jh_backlight.setItemTitle(getStr(R.string.JAC_backlight));
		hw_jh_backlight.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		hw_jh_backlight.setShowValue("0");

		//亮度
		item_atmos_bright.setItemTitleRid(R.string.hw_chAn_atmos_light);
		item_atmos_bright.setItemTitle(getStr(R.string.hw_chAn_atmos_light));
		item_atmos_bright.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_atmos_bright.setShowValue("0");

		//颜色
		item_atmos_color.setItemTitle(getStr(R.string.AmbientLightColor));
		String[][] atmos_color = {
				{ 	getStr(R.string.hw_gm_close),
						getStr(R.string.spring_color),
						getStr(R.string.fire_color),
						getStr(R.string.autunm_color),
						getStr(R.string.snow_color),
						getStr(R.string.greens_color),
						getStr(R.string.purples_reds_color),
						getStr(R.string.gold_color),
						getStr(R.string.blue_color),
						getStr(R.string.purple_color),
						getStr(R.string.custom_color),

				},
				{   "","","","","","","","","","","" } };
		item_atmos_color.setItemDialogStr(atmos_color);
		//颜色模式
		item_atmos_mode.setItemTitle(getStr(R.string.str_atmosphere_model));
		String[][] atmos_mode={
				{
						getStr(R.string.hw_gm_close),
						getStr(R.string.static_mode),
						getStr(R.string.breathe_mode),
						getStr(R.string.flow_mode),
				},
				{   "","","","" }};
		item_atmos_mode.setItemDialogStr(atmos_mode);
		//色彩
		item_atmos_colour.setItemTitleRid(R.string.atmos_colour);
		item_atmos_colour.setItemTitle(getStr(R.string.atmos_colour));
		item_atmos_colour.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_atmos_colour.setShowValue("0");
		//色彩2
		item_atmos_two_colour.setItemTitleRid(R.string.atmos_two_colour);
		item_atmos_two_colour.setItemTitle(getStr(R.string.atmos_two_colour));
		item_atmos_two_colour.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_atmos_two_colour.setShowValue("0");
		//色彩3
		item_atmos_three_colour.setItemTitleRid(R.string.atmos_three_colour);
		item_atmos_three_colour.setItemTitle(getStr(R.string.atmos_three_colour));
		item_atmos_three_colour.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_atmos_three_colour.setShowValue("0");
		//色彩4
		item_atmos_four_colour.setItemTitleRid(R.string.atmos_four_colour);
		item_atmos_four_colour.setItemTitle(getStr(R.string.atmos_four_colour));
		item_atmos_four_colour.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_atmos_four_colour.setShowValue("0");
		//色彩5
		item_atmos_five_colour.setItemTitleRid(R.string.atmos_five_colour);
		item_atmos_five_colour.setItemTitle(getStr(R.string.atmos_five_colour));
		item_atmos_five_colour.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_atmos_five_colour.setShowValue("0");

		item_0x0C.setItemTitle(getStr(R.string.jac_0x0D));
		item_0x0C.setItemDialogStr(str830C);

		item_0x0D.setItemTitle(getStr(R.string.hw_cq_chair_welcome));
		item_0x0D.setItemDialogStr(str830D);

		item_0x0E.setItemTitle(getStr(R.string.jac_0x0F));
		item_0x0E.setItemDialogStr(str830E);

		item_0x0F.setItemTitle(getStr(R.string.jac_0x10));
		item_0x0F.setItemDialogStr(str830F);

		item_0x10.setItemTitle(getStr(R.string.max_open_angle));
		item_0x10.setItemDialogStr(str8310);

		item_0x11.setItemTitle(getStr(R.string.RH_AutoParkingSystem));
		item_0x11.setItemDialogStr(str8311);

		item_0x12.setItemTitle(getStr(R.string.RH_AutoParkingSystem));
		item_0x12.setItemDialogStr(str8312);

		settingList.clear();
		settingList=addToSettingItem(settingList, hw_jh_auto_win);
		settingList=addToSettingItem(settingList, hw_jh_touchboard_sense);
		
		settingList=addToSettingItem(settingList, hw_jh_inside_light_delay);
		settingList=addToSettingItem(settingList, hw_jh_outside_light_delay);
		settingList=addToSettingItem(settingList, hw_jh_auto_speed_lock);
		settingList=addToSettingItem(settingList, hw_jh_defence_voice);
		settingList=addToSettingItem(settingList, hw_jh_poslight);
		settingList=addToSettingItem(settingList, hw_jh_dirlight);
		settingList=addToSettingItem(settingList, hw_jh_backlight);

		settingList = addToSettingItem(settingList, item_0x0C);
		settingList = addToSettingItem(settingList, item_0x0D);
		settingList = addToSettingItem(settingList, item_0x0E);
		settingList = addToSettingItem(settingList, item_0x0F);
		settingList = addToSettingItem(settingList, item_0x10);
		settingList = addToSettingItem(settingList, item_0x11);
		settingList = addToSettingItem(settingList, item_0x12);

		settingList = addToSettingItem(settingList, item_atmos_bright);
		settingList = addToSettingItem(settingList, item_atmos_mode);
		settingList = addToSettingItem(settingList, item_atmos_color);
		settingList = addToSettingItem(settingList, item_atmos_colour);
		settingList = addToSettingItem(settingList, item_atmos_two_colour);
		settingList = addToSettingItem(settingList, item_atmos_three_colour);
		settingList = addToSettingItem(settingList, item_atmos_four_colour);
		settingList = addToSettingItem(settingList, item_atmos_five_colour);


        menuSetting.setMenuTitle("setting");
        menuSetting.setSettingItem(settingList);

        allMenu = addToMenu(allMenu, menuSetting);
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadSettingInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		if(pData[2] == 0x01) {
			hw_jh_auto_win.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x03) {
			hw_jh_touchboard_sense.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x04) {
			hw_jh_outside_light_delay.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x05) {
			hw_jh_inside_light_delay.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x06) {
			hw_jh_auto_speed_lock.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x07) {
			hw_jh_defence_voice.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x08) {
			hw_jh_poslight.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x09) {
			hw_jh_dirlight.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x0C) {
			item_0x0C.setItemIndex(pData[3]);
		}
	    if(pData[2] == 0x0D) {
		    item_0x0D.setItemIndex(pData[3]);
	    }
	    if(pData[2] == 0x0E) {
		    item_0x0E.setItemIndex(pData[3]);
	    }
	    if(pData[2] == 0x0F) {
		    item_0x0F.setItemIndex(pData[3]);
	    }
	    if(pData[2] == 0x10) {
		    item_0x10.setItemIndex(pData[3]);
	    }
	    if(pData[2] == 0x11) {
		    item_0x11.setItemIndex(pData[3]);
	    }
	    if(pData[2] == 0x12) {
		    item_0x12.setItemIndex(pData[3]);
	    }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

	
	@Override
	public void callBackSetClickLeft(ISettingItem iSettingItem) {
		// TODO Auto-generated method stub
		super.callBackSetClickLeft(iSettingItem);
		//色彩
		if(iSettingItem.getItemTitle().equals(getStr(R.string.atmos_colour))) {
			colour_value = Integer.parseInt(item_atmos_colour.getShowValue());
			if (colour_value>0){
				colour_value=colour_value-1;
			}
			item_atmos_colour.setShowValue("" + colour_value);
		}
		//色彩2
		if(iSettingItem.getItemTitle().equals(getStr(R.string.atmos_two_colour))) {
			colour_value2 = Integer.parseInt(item_atmos_two_colour.getShowValue());
			if (colour_value2>0){
				colour_value2=colour_value2-1;
			}
			item_atmos_two_colour.setShowValue("" + colour_value2);
		}
		//色彩3
		if(iSettingItem.getItemTitle().equals(getStr(R.string.atmos_three_colour))) {
			colour_value3 = Integer.parseInt(item_atmos_three_colour.getShowValue());
			if (colour_value3>0){
				colour_value3=colour_value3-1;
			}
			item_atmos_three_colour.setShowValue("" + colour_value3);
		}
		//色彩4
		if(iSettingItem.getItemTitle().equals(getStr(R.string.atmos_four_colour))) {
			colour_value4 = Integer.parseInt(item_atmos_four_colour.getShowValue());
			if (colour_value4>0){
				colour_value4=colour_value4-1;
			}
			item_atmos_four_colour.setShowValue("" + colour_value4);
		}
		//色彩5
		if(iSettingItem.getItemTitle().equals(getStr(R.string.atmos_five_colour))) {
			colour_value5 = Integer.parseInt(item_atmos_five_colour.getShowValue());
			if (colour_value5>0){
				colour_value5=colour_value5-1;
			}
			item_atmos_five_colour.setShowValue("" + colour_value5);
		}


		//亮度
		if(iSettingItem.getItemTitle().equals(getStr(R.string.hw_chAn_atmos_light))) {
			bright_value = Integer.parseInt(item_atmos_bright.getShowValue());
			if (bright_value>0){
				bright_value=bright_value-1;
			}
			item_atmos_bright.setShowValue("" + bright_value);
		}
		if (iSettingItem.getItemTitle().equals(
				getStr(R.string.JAC_backlight))) {

			int showValue = 0;
			byte[] cmdArr = new byte[4];
			cmdArr[0] = (byte) 0x83;
			cmdArr[1] = 0x02;
			cmdArr[2] = 0x0A;
			
			showValue = Integer.parseInt(hw_jh_backlight.getShowValue());
			showValue = showValue - 1;
			if (showValue < 0) {
				showValue = 0;
			}
			cmdArr[3] = (byte) showValue;
			hw_jh_backlight.setShowValue("" + showValue);
			
			sendCmdToCan(cmdArr, cmdArr.length);
			cmdArr = null;
		}
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, CanBaseData.CanSetUIType1);
	}


	@Override
	public void callBackSetClickRight(ISettingItem iSettingItem) {
		// TODO Auto-generated method stub
		super.callBackSetClickRight(iSettingItem);

		//色彩
		if(iSettingItem.getItemTitle().equals(getStr(R.string.atmos_colour))) {
			colour_value = Integer.parseInt(item_atmos_colour.getShowValue());
			if (colour_value<128){
				colour_value=colour_value+1;
			}
			item_atmos_colour.setShowValue("" + colour_value);
		}

		//色彩2
		if(iSettingItem.getItemTitle().equals(getStr(R.string.atmos_two_colour))) {
			colour_value2 = Integer.parseInt(item_atmos_two_colour.getShowValue());
			if (colour_value2<64){
				colour_value2=colour_value2+1;
			}
			item_atmos_two_colour.setShowValue("" + colour_value2);
		}
		//色彩3
		if(iSettingItem.getItemTitle().equals(getStr(R.string.atmos_three_colour))) {
			colour_value3 = Integer.parseInt(item_atmos_three_colour.getShowValue());
			if (colour_value3<64){
				colour_value3=colour_value3+1;
			}
			item_atmos_three_colour.setShowValue("" + colour_value3);
		}
		//色彩4
		if(iSettingItem.getItemTitle().equals(getStr(R.string.atmos_four_colour))) {
			colour_value4 = Integer.parseInt(item_atmos_four_colour.getShowValue());
			if (colour_value4<64){
				colour_value4=colour_value4+1;
			}
			item_atmos_four_colour.setShowValue("" + colour_value4);
		}
		//色彩5
		if(iSettingItem.getItemTitle().equals(getStr(R.string.atmos_five_colour))) {
			colour_value5 = Integer.parseInt(item_atmos_five_colour.getShowValue());
			if (colour_value5<64){
				colour_value5=colour_value5+1;
			}
			item_atmos_five_colour.setShowValue("" + colour_value5);
		}

		//亮度
		if(iSettingItem.getItemTitle().equals(getStr(R.string.hw_chAn_atmos_light))) {
			bright_value = Integer.parseInt(item_atmos_bright.getShowValue());
			if (bright_value<10){
				bright_value=bright_value+1;
			}
			item_atmos_bright.setShowValue("" + bright_value);
		}
		if (iSettingItem.getItemTitle().equals(
				getStr(R.string.JAC_backlight))) {

			int showValue = 0;
			byte[] cmdArr = new byte[4];
			cmdArr[0] = (byte) 0x83;
			cmdArr[1] = 0x02;
			cmdArr[2] = 0x0A;
			
			showValue = Integer.parseInt(hw_jh_backlight.getShowValue());
			showValue = showValue + 1;
			if (showValue > 21) {
				showValue = 21;
			}
			cmdArr[3] = (byte) showValue;
			hw_jh_backlight.setShowValue("" + showValue);
			
			sendCmdToCan(cmdArr, cmdArr.length);
			cmdArr = null;
		}
		sendAtmosCMD();
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, CanBaseData.CanSetUIType1);
	}
	
    /**
     * 0到54 范围
     * -1 右
     * 1 左
     *
     * @param pData
     */
    private void readAngleInfo(byte[] pData) {
        int eps = 0;
        int direction = Util.getData(pData[2], 7, 7);
        if (direction == 1) {
            direction = -1;
        } else {
            direction = 1;
        }
        int msb = Util.getData(pData[2], 0, 6) * 256;
        int lsb = Util.get1byteToShort(pData[3]);

        eps = (lsb + msb) / 222;
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadKeyInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        release_type = 1;
        if ((pData[3] & 0xff) == 1) {
            press_type = 1;
            handleSWCPress(pData[2] & 0xFF);
        } else if ((pData[3] & 0xff) == 0) {
            handleSWCRelease(mCurrentSWCKeyCode);
        }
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
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x07:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BASE_JAC_HIGH_S2) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
            	}else
            	{
            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
            	}
                break;
            case 0x09://普通模式是语音。其他模式是接听挂断。
                //remain
		    		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_BASE_JAC_HIGH_S2)
		    		{
		    			 if(BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
		   		    	 {
		   		    		  mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;  
		   		    	 } 
		    			 return;
		    		}

              	 if(BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
   		    	 {
   		    		  mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;  
   		    	 } else if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE)
   		    	 { 
		   	            		mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;	
		   	            	 
   		    	 } 
                break;
            case 0x0a:
            	if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_BASE_JAC_HIGH_S2)
            	{
            		mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
            		return;
            	}
            	
            	 if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE)
   		    	 { 
					  mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE; 
   		    	 } else 
   		    	 {
   		    		mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
   		    	 }
            	break;
            case 0x0b:
            		mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
	                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	break;
            case 0x0c:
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
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BASE_JAC_MINI
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BASE_JAC_IEV6E) {
                    mCurrentSWCKeyCode = K_SETUP;
                } else {
                    mCurrentSWCKeyCode = K_BAND;
                }
                break;
            case 0x82:
            	if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_BASE_JAC_MINI
            	||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_BASE_JAC_IEV6E)
            	{
            		mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
            	}else
            	{
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
            	 mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	}
            	break;
            case 0x83:
            	if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_BASE_JAC_MINI
            	||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_BASE_JAC_IEV6E)
            	{
            		mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
            	}else
            	{
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
            	 mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	}
            	break;
            case 0x84:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BASE_JAC_MINI
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BASE_JAC_IEV6E) {
                    mCurrentSWCKeyCode = K_BAND;
                } else {
                    mCurrentSWCKeyCode = K_BACK;
                }
                break;
            case 0x85:
            	if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_BASE_JAC_MINI
            	||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_BASE_JAC_IEV6E)
            	{
            		mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
            	}else
            	{
	            	 if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
	    			 BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
				    	 {
				    		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;  
				    	 }else
				    	 {
				    		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;  
				    	 }
	            	}
            	break;
            case 0x86:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
            	break;
            case 0x87:
            	if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_BASE_JAC_MINI
            	||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_BASE_JAC_IEV6E)
            	{
            		mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
            	}else
            	{
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
            	}
            	break;
            case 0x88:
            	if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_BASE_JAC_MINI
            	||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_BASE_JAC_IEV6E)
            	{
            		PerformSWCKey(OpandoraKeyIndex.KEY_POWER);
            		mCurrentSWCKeyCode=0;
            	}else
            	{
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
            	}
            	break;
            case 0x89:
            	 if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
    			 BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
			    	 {
			    		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;  
			    	 }else
			    	 {
			    		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;  
			    	 }
            	break;
            case 0x8a:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
            	 mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            break;
            //
            case 0x8b:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD; 
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	break;
            case 0x8c:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC; 
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	break;
            case 0x8d://CAR
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
            	break;
            case 0x8e://J_LINK
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
            	break;
            default:
                mCurrentSWCKeyCode = 0;
                break;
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
        // TODO Auto-generated method stub


        if (mCurrentSWCKeyCode == 0
                || this.press_type != release_type) {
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

    @Override
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub

    }

    /**
     * @param pData
     * @param size
     */
    private void ReadRadarInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        //	Log.i(TAG, "radar mRadarView ");
        if (pData[0] == 0x22) {
            mRadarVedioView.mRearLeft = getRadarLevel(pData[2]);
            mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3]);
            mRadarVedioView.mRearMidRight = getRadarLevel(pData[4]);
            mRadarVedioView.mRearRight = getRadarLevel(pData[5]);
            mFrontRadarView.mRearLeft = getRadarLevel(pData[2]);
            mFrontRadarView.mRearMidLeft = getRadarLevel(pData[3]);
            mFrontRadarView.mRearMidRight = getRadarLevel(pData[4]);
            mFrontRadarView.mRearRight = getRadarLevel(pData[5]);
        }
        if (pData[0] == 0x23) {
            mRadarVedioView.mFrontLeft = getRadarLevel(pData[2]);
            mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3]);
            mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4]);
            mRadarVedioView.mFrontRight = getRadarLevel(pData[5]);
            mFrontRadarView.mFrontLeft = getRadarLevel(pData[2]);
            mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[3]);
            mFrontRadarView.mFrontMidRight = getRadarLevel(pData[4]);
            mFrontRadarView.mFrontRight = getRadarLevel(pData[5]);
        }

        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        } else {
            if (mFrontRadarView.getShow()) {
                mFrontRadarView.RefreshUpdata();
            }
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
            if (old_door_data != pData[2]) {
	            mDoorView.RefreshWithoutTimeout();
            }
        }
        old_door_data = pData[2];
    }



    /**
     * @param pData
     * @param size
     */
    float barTemp;
    int tempTemp;

    private void ReadTpmsInfo(byte[] pData, int size) {
        //左前胎压处理
        tpmsList.clear();
        //String pressMsg = "";
        barTemp = (float) ((float) Util.get1byteToShort(pData[6]) * 0.02745);
        front_left_tpms.setPressureStr(Util.floatCutOne(barTemp) + " bar");
        tempTemp = Util.get1byteToShort(pData[2]) - 40;
	    if(tempTemp >= -40 && tempTemp <= 120) {
		    front_left_tpms.setTempStr(tempTemp + getStr(R.string.Centigrade) );
	    }else {
		    front_left_tpms.setTempStr("--");
	    }


        front_left_tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
        //front_left_tpms.setTyrePressMsg(pressMsg);
        tpmsList.add(front_left_tpms);

        //pressMsg = "";
        barTemp = (float) ((float) Util.get1byteToShort(pData[7]) * 0.02745);
        front_right_tpms.setPressureStr(Util.floatCutOne(barTemp) + " bar");
        tempTemp = Util.get1byteToShort(pData[3]) - 40;
		if(tempTemp >= -40 && tempTemp <= 120) {
			front_right_tpms.setTempStr(tempTemp + getStr(R.string.Centigrade));
		}else {
			front_right_tpms.setTempStr("--");
		}

        front_right_tpms.setTpmsIndex(MyContants.TYRE_FRONT_RIGHT);
        //front_right_tpms.setTyrePressMsg(pressMsg);
        tpmsList.add(front_right_tpms);

        //pressMsg = "";
        barTemp = (float) ((float) Util.get1byteToShort(pData[8]) * 0.02745);
        rear_left_tpms.setPressureStr(Util.floatCutOne(barTemp) + " bar");
        tempTemp = Util.get1byteToShort(pData[4]) - 40;
	    if(tempTemp >= -40 && tempTemp <= 125) {
		    rear_left_tpms.setTempStr(tempTemp + getStr(R.string.Centigrade));
	    }else {
		    rear_left_tpms.setTempStr("--");
	    }

        rear_left_tpms.setTpmsIndex(MyContants.TYRE_REAR_LEFT);
        //rear_left_tpms.setTyrePressMsg(pressMsg);
        tpmsList.add(rear_left_tpms);

        //pressMsg = "";
        barTemp = (float) ((float) Util.get1byteToShort(pData[9]) * 0.02745);
        rear_right_tpms.setPressureStr(Util.floatCutOne(barTemp) + " bar");
        tempTemp = Util.get1byteToShort(pData[5]) - 40;
	    if(tempTemp >= -40 && tempTemp <= 125) {
		    rear_right_tpms.setTempStr(tempTemp + getStr(R.string.Centigrade));
	    }else {
		    rear_right_tpms.setTempStr("--");
	    }
	    rear_right_tpms.setTpmsIndex(MyContants.TYRE_REAR_RIGHT);
        //rear_right_tpms.setTyrePressMsg(pressMsg);
        tpmsList.add(rear_right_tpms);

        //pressMsg = "";
        //	barTemp=(float) ((float)Util.get1byteToShort(pData[6])*0.02745);
        bk_tpms.setPressureStr("_._");
        //tempTemp=Util.get1byteToShort(pData[2])-40;
        //bk_tpms.setTempStr(tempTemp+"℃");

        bk_tpms.setTpmsIndex(MyContants.TYRE_BK);
        //bk_tpms.setTyrePressMsg(pressMsg);
        tpmsList.add(bk_tpms);

        mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
        NotifyUI(mCanbusData, MyContants.TYRE_BK);

    }

    /**
     * @param pData
     * @param size
     */
    private void ReadTpmsWarnInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        if (tpmsList.size() < 5) {
	        return;
        }
        try {
			if( CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_JAC_RUIS7){
				dealTpmsWarnS7(pData[6], MyContants.TYRE_FRONT_LEFT);
				dealTpmsWarnS7(pData[7], MyContants.TYRE_FRONT_RIGHT);
				dealTpmsWarnS7(pData[8], MyContants.TYRE_REAR_LEFT);
				dealTpmsWarnS7(pData[9], MyContants.TYRE_REAR_RIGHT);
			}else {
				dealTpmsWarn(pData[2], MyContants.TYRE_FRONT_LEFT);
				dealTpmsWarn(pData[3], MyContants.TYRE_FRONT_RIGHT);
				dealTpmsWarn(pData[4], MyContants.TYRE_REAR_LEFT);
				dealTpmsWarn(pData[5], MyContants.TYRE_REAR_RIGHT);
			}

            mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
            NotifyUI(mCanbusData, MyContants.TYRE_BK);
        } catch (Exception e) {
            // TODO: handle exception
            Log.i(TAG, "tpms err " + e.getMessage());
        }

    }

    private void dealTpmsWarn(byte warn, int index) {
        if (warn == 0x00) {
            tpmsList.get(index).setTyrePressMsg("");
        } else if (warn == 0x01) {
            tpmsList.get(index).setTyrePressMsg(getStr(R.string.hw_jh_tpms_red));
        } else if (warn == 0x02) {
            tpmsList.get(index).setTyrePressMsg(getStr(R.string.hw_jh_tpms_red_twk));
        } else if (warn == 0x03) {
            tpmsList.get(index).setTyrePressMsg(getStr(R.string.hw_jh_tpms_red_yellow));
        }
    }

	private void dealTpmsWarnS7(byte warn, int index) {
		if (warn == 0x00) {
			tpmsList.get(index).setTyrePressMsg("");
		} else if (warn == 0x01) {
			tpmsList.get(index).setTyrePressMsg(getStr(R.string.str_jac_tip1));
		} else if (warn == 0x02) {
			tpmsList.get(index).setTyrePressMsg(getStr(R.string.str_jac_tip2));
		} else if (warn == 0x03) {
			tpmsList.get(index).setTyrePressMsg(getStr(R.string.str_jac_tip3));
		} else if (warn == 0x04) {
			tpmsList.get(index).setTyrePressMsg(getStr(R.string.str_jac_tip4));
		} else if (warn == 0x05) {
			tpmsList.get(index).setTyrePressMsg(getStr(R.string.str_jac_tip5));
		} else if (warn == 0x06) {
			tpmsList.get(index).setTyrePressMsg(getStr(R.string.str_jac_tip6));
		} else if (warn == 0x07) {
			tpmsList.get(index).setTyrePressMsg(getStr(R.string.str_jac_tip7));
		} else if (warn == 0x08) {
			tpmsList.get(index).setTyrePressMsg(getStr(R.string.str_jac_tip8));
		} else if (warn == 0x09) {
			tpmsList.get(index).setTyrePressMsg(getStr(R.string.str_jac_tip9));
		} else if (warn == 0x0A) {
			tpmsList.get(index).setTyrePressMsg(getStr(R.string.str_jac_tip10));
		} else if (warn == 0x0B) {
			tpmsList.get(index).setTyrePressMsg(getStr(R.string.str_jac_tip11));
		}
	}

    int old_outdoor_data = 0;

    private void ReadAirInfo(byte[] pData, int size) {
        air_obj.AC(Util.getData(pData[2], 6, 6));
        if (Util.getData(pData[2], 4, 5) == 0) {
            air_obj.cycleMode(2);
        } else if (Util.getData(pData[2], 4, 5) == 1) {
            air_obj.cycleMode(1);
        }
        if (Util.getData(pData[2],7,7)==1){
			air_obj.ACMax(2);
		}else {
			air_obj.ACMax(0);
		}
//		air_obj.ACMax(Util.getData(pData[2],7,7));
        air_obj.BigAuto(Util.getData(pData[2], 3, 3));
        air_obj.dual(Util.getData(pData[2], 2, 2));
        air_obj.rearDisFog(Util.getData(pData[2], 1, 1));
        air_obj.frontDisFog(Util.getData(pData[2], 0, 0));

        air_obj.windMode(dealWindMode(pData[3]));
        air_obj.windLevelMax(8);
        air_obj.windLevel(pData[4]);
        air_obj.setLeftTemp(dealTemp(pData[5]));
        air_obj.setRightTemp(dealTemp(pData[6]));

        int outdoorTemp = (int) (Util.get1byteToShort(pData[7]) - 40);
        int outdoorData = Util.get1byteToShort(pData[7]);
        if (outdoorData != old_outdoor_data) {
            mCanbusData.outdoortemp = String.format("%d", outdoorTemp)
                    + mServiceContext.getString(R.string.Centigrade);
            if (pData[7] == 0xff) {
                mCanbusData.outdoortemp = "_._℃";
            }
            if (pData[7] != 0xfe) //有外温时才刷新
            {
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
            }
            old_outdoor_data = outdoorData;
            return;
        }

		if( (pData[1] & 0xff) >= 7 ){
			air_obj.leftChairWind(Util.getData(pData[8],4,5));
			air_obj.leftChairHeat(Util.getData(pData[8],6,7));
			air_obj.rightChairWind(Util.getData(pData[8],1,2));
			air_obj.rightChairHeat(Util.getData(pData[8],3,4));
		}

        if (CanApp.air_show && air_obj.getWind_level() > 0) {
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }
    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex,
                             int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname,
                             int mHour, int mMinute, int mSecond) {
        // TODO Auto-generated method stub
        if (CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_BASE_JAC_IEV6E) {
            return;
        }

        byte[] radioArr = new byte[0x0A];
        radioArr[0] = 0x75;
        radioArr[1] = 0x08;
        radioArr[2] = 0x02;

        radioArr[3] = 0x00;
        radioArr[4] = 0x00;
        radioArr[5] = 0x00;
        radioArr[6] = 0x00;

        radioArr[7] = (byte) mMinute;
        radioArr[8] = (byte) mSecond;
        radioArr[9] = (byte) mute_flag;

        //	Log.i(TAG, ConvertHelper.byte2HexString(radioArr));

        sendCmdToCan(radioArr, radioArr.length);
        radioArr = null;


    }


    @Override
    public synchronized void ModeChangCallBack(int curMode, String arg1) {
        // TODO Auto-generated method stub
        super.ModeChangCallBack(curMode, arg1);
        if (CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_BASE_JAC_IEV6E) {
            return;
        }
        switch (curMode) {
            case 3:
            case 4:
            case 5:
            case 6:
            case 7:
            case 8:
            case 9:
            case 10:
            case 11:
            case 12:
            case 13:
                Log.i(TAG, "mode " + curMode);
                byte[] radioArr = new byte[0x03];
                radioArr[0] = 0x75;
                radioArr[1] = 0x01;
                radioArr[2] = 0x00;
                Log.i(TAG, ConvertHelper.byte2HexString(radioArr));
                sendCmdToCan(radioArr, radioArr.length);
                radioArr = null;
                break;
        }

    }


    @Override
    public boolean RadioInfo() {
        // TODO Auto-generated method stub
        if (CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_BASE_JAC_IEV6E) {
            return false;
        }

        byte[] radioArr = new byte[0x0A];
        radioArr[0] = 0x75;
        radioArr[1] = 0x08;
        radioArr[2] = 0x01;

        RadioInfoData.RadioInfo_Freq = RadioInfoData.RadioInfo_Freq / 10;
        Log.i(TAG, "RadioInfoData.RadioInfo_Freq " + RadioInfoData.RadioInfo_Freq);


        if (RadioInfoData.RadioInfo_band < 3) //fm
        {
            radioArr[3] = 0x01;
            radioArr[4] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);
            radioArr[5] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
        } else { //am
            radioArr[3] = 0x03;
            radioArr[4] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);
            radioArr[5] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
        }

        radioArr[6] = 0x00;
        radioArr[7] = 0x00;
        radioArr[8] = 0x00;
        radioArr[9] = (byte) mute_flag;

        Log.i(TAG, ConvertHelper.byte2HexString(radioArr));

        sendCmdToCan(radioArr, radioArr.length);
        radioArr = null;

        return false;
    }

    private int mute_flag = 2;

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
        // TODO Auto-generated method stub
        if (isMute) {
            mute_flag = 2;
        } else {
            mute_flag = 1;
        }
    }

    @Override
    public void eqBalanceInfoChang() {
        // TODO Auto-generated method stub

    }

    @Override
    public void AccOffOnStatus(int AccOn) {
        // TODO Auto-generated method stub
        super.AccOffOnStatus(AccOn);
        if (AccOn == 0) {
            old_door_data = 0;
        }

        if (AccOn == 1) {
            time.setToNow();
            sendTime();
        }
    }

    Calendar calendar = Calendar.getInstance();
    Time time = new Time();
    private int old_minute = 0;
    byte[] time_data = new byte[8];

    @Override
    public void TimeChangCallBack() {
        // TODO Auto-generated method stub
        super.TimeChangCallBack();
        time.setToNow();
        if (old_minute != time.minute) //一分钟发一次。分钟发生变化时才发。acc上电发一次。
        {
            sendTime();
        }
        old_minute = time.minute;
    }

    public void sendTime() {
        time_data[0] = (byte) 0x82;
        time_data[1] = (byte) 0x06;
        time_data[2] = (byte) (calendar.get(Calendar.YEAR) & 0xff); // 低八位
        //0到3bit 为年份高四位。4到7bit 为月份。
        time_data[3] = (byte) (((calendar.get(Calendar.YEAR) >> 8)) | (calendar.get(Calendar.MONTH + 1) << 4));
        //Log.i(TAG, "year "+calendar.get(Calendar.YEAR));
        time_data[4] = (byte) (calendar.get(Calendar.DATE) & 0xff);
        time_data[5] = (byte) time.hour;
        time_data[6] = (byte) time.minute;
        time_data[7] = 0x00;
        //Log.i(TAG, "time "+ConvertHelper.byte2HexString(time_data));
        sendCmdToCan(time_data, time_data.length);
    }

    //1:  紅2 黃3 。藍2。
    //2:  紅2 黃3 。藍1。
    //3  :紅2 黃3 。
    //4:  紅2 黃2 。
    //5:  紅2  黃1 。
    //6:  紅2
    //7:  紅1
    //8:  無
    private int getRadarLevel(int data) {
        int radarData = 0;
        radarData = data & 0xff;
        int level = 0;
        if (radarData == 1) {
            level = 1;
        } else if (radarData == 2) {
            level = 3;
        } else if (radarData == 3) {
            level = 5;
        } else if (radarData == 4) {
            level = 7;
        } else {
            level = 8;
        }
        return level;
    }

    private int dealWindMode(int data) {
        switch (data) {
            case 0x01:
                return MyContants.WM_PARALLEL;

            case 0x02:
                return MyContants.WM_PARALLEL_DOWN;

            case 0x3:
                return MyContants.WM_DOWN;

            case 0x04:
                return MyContants.WM_UP_DOWN;

            case 0x05:
                return MyContants.WM_UP;
        }
        return 0;
    }

	@Override
    public ArrayList<ITpms> getTpms() {
        return tpmsList;
    }

	@Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

	@Override
    public String getStr(int str_id) {
        return CanApp.GetInstance().getApplicationContext().getResources().getString(str_id);
    }

    public String dealTemp(byte temp) {

        float tempf = 0.0f;
        if ((temp & 0xFF) == 0x00) {
            return "LOW";
        } else if ((temp & 0xFF) == 0x1E) {
            return "HI";
        } else if ((temp & 0xFF) > 0 && (temp & 0xFF) < 0x1E) {
            tempf = (float) (17 + (float) temp * 0.5);
            return tempf + "";
        } else {
            return "_._";
        }
    }

    String cmd;
    byte[] cmdByte = new byte[3];

    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {

		iSettingItem.setItemIndex(which);
		if(iSettingItem.getItemTitle().equals(getStr(R.string.str_atmosphere_model))){
			mode_value=which;
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.AmbientLightColor))){
			color_value=which;
		}

		sendAtmosCMD();
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, CanBaseData.CanSetUIType1);
			/*
			cmdByte[0]=(byte) 0x83;
			cmdByte[1]=0x01; 
			if(iSettingItem.getItemTitle().equals(getStr(R.string.hw_jh_auto_win)))
			{
//					cmdByte[2]= (byte) (which<<1|hw_jh_mirror.getItemIndex());
			}
			if(iSettingItem.getItemTitle().equals(getStr(R.string.hw_jh_elec_mirror)))
			{
				cmdByte[2]= (byte) (which|hw_jh_auto_win.getItemIndex()<<1);
			}
			  sendCmdToCan(cmdByte, cmdByte.length);
			  */
		}

		//atmos_cmd
	public void sendAtmosCMD(){
		byte[] data=new byte[10];
		data[0]=(byte) 0x87;
		data[1]=(byte) 0x08;
		data[2]=(byte) bright_value;//atmos brightness
		data[3]=(byte) mode_value;//atmos mode
		data[4]=(byte) color_value;//atmos color
		data[5]=(byte) colour_value ;
		data[6]=(byte) colour_value2 ;
		data[7]=(byte) colour_value3 ;
		data[8]=(byte) colour_value4 ;
		data[9]=(byte) colour_value5 ;
		sendCmdToCan(data,data.length);
		data=null;

	}
		
	//360
		private void read360State(byte[] pData, int size){
			if(mbackCarStatus == STOP && Util.getData(pData[2], 6)==1){
				handle360Video(true);  
			}
			if(mbackCarStatus == START && Util.getData(pData[2], 6)==0){
			handle360Video(false);  
			}
		}
		
		private  ImageButton imgv=null;
		private LinearLayout layout_360_ctrl=null;
		private int _2d3d = 0;
		private int fullscreen = 0;
		class ChangAnRadarOnClick implements RadarOnClick{

			@Override
			public void OnClick(View v, int value, boolean fromUser) {
				// TODO Auto-generated method stub
				byte[] data = new byte[3];
				data[0]=(byte)0x84;
	            data[1]=0x01;
	            
				switch (v.getId()) {
				case R.id.camera_change:
					
					break;
				case R.id.crtl_360_front:
					data[2]=0x05;
		            sendCmdToCan(data, data.length);
					break;
				case R.id.crtl_360_rear:
					data[2]=0x06;
		            sendCmdToCan(data, data.length);
					break;
				case R.id.crtl_360_left:
					data[2]=0x07;
		            sendCmdToCan(data, data.length);
					break;
				case R.id.crtl_360_right:
					data[2]=0x08;
		            sendCmdToCan(data, data.length);
					break;
				case R.id.crtl_360_left_right:// 2D/3D
					
					if(_2d3d == 0){
						data[2]=0x02;//切到3D
						_2d3d=1;
					}else{
						data[2]=0x01;//切到2D
						_2d3d=0;
					}
		            sendCmdToCan(data, data.length);
					break;
				case R.id.crtl_360_vision_set:// fullscreen
					
					if(fullscreen == 0){
						data[2]=0x03;//切换全屏
						fullscreen=3;
					}else{
						data[2]=0x04;//退出全屏
						fullscreen=0;
					}
		            sendCmdToCan(data, data.length);
					break;
				case R.id.camera_close:
					  handle360Video(false);  
		               data[2]=0x00;
		               sendCmdToCan(data, data.length);
					break;
				case R.id.btn_hide_right_radar:
	                mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
	                break;
	            case R.id.btn_show_right_radar:
	                mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
	                break;   
				default:
					break;
				}
				myHandler.removeMessages(DISMISS_ICON);
	       		myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
			}
		}

	private void readEQInfo(byte[] pData){
		if(pData[2] >=0 && pData[2] <= 39){
			mEqDataInfo.m_bCurrVol = pData[3] ;
		}
		mEqDataInfo.m_bTre = pData[8];
		mEqDataInfo.m_bMid = pData[7];
		mEqDataInfo.m_bBass = pData[6];
		mEqDataInfo.m_bFad = pData[5] ;
		mEqDataInfo.m_bBal = pData[4];
		mEqDataInfo.m_bMute = (byte)Util.getData(pData[2],4);
		mEqDataInfo.m_bSurroundSound = (byte)Util.getData(pData[2],6);
		mCanbusData.setRefreshType(CanBaseData.CanEQType);
		NotifyUI(mCanbusData, 1);
	}

	//功放
	private UIEQDataInfo mEqDataInfo = null;
	private void initEQ(){
		if (mEqDataInfo == null) {
			mEqDataInfo = new UIEQDataInfo();
			mEqDataInfo.m_bMaxCurrVol = 39;

			mEqDataInfo.m_bMaxBalance = 21;
			mEqDataInfo.m_bMaxTre = 20;
			mEqDataInfo.m_bMinTre = 0;
			mEqDataInfo.m_bMaxBass = 20;
			mEqDataInfo.m_bMinBass = 0;
			mEqDataInfo.m_bMaxMid = 20;
			mEqDataInfo.m_bMinMid = 0;
			//
			mEqDataInfo.m_bHaveMute = true;
			mEqDataInfo.m_bHaveSurroundSound = true;
			mEqDataInfo.m_bHaveReset=false;
			mEqDataInfo.m_bHaveResetAll=false;
			mEqDataInfo.m_bHaveSpeedOfLinkage = false;
			mEqDataInfo.m_bHaveBoom=false;
			mEqDataInfo.m_bHaveOnOffTemp= false;
			mEqDataInfo.title_Mute = getStr(R.string.auto_adjust_by_speed);
			mEqDataInfo.title_SpeedOfLinkgae = R.string.bnr_jp_auto_speed_volumn;
			mEqDataInfo.title_sourround = getStr(R.string.RH_surround_sound);

			mEqDataInfo.setOnClickInterface(new EqPageOnClick());
		}
	}

	@Override
	public Object getPageDataInfo() {
		return mEqDataInfo;
	}
	class EqPageOnClick implements UIEQDataInfo.OnClickInterface {
		@Override
		public void onClick(View v) {
			switch(v.getId()){
				case R.id.tv_mute:
					if(mEqDataInfo.m_bMute == 0){
						mEqDataInfo.m_bMute = 1;
					}else{
						mEqDataInfo.m_bMute = 0;
					}
					break;
				case R.id.btn_vol_add:
					if(mEqDataInfo.m_bCurrVol < 39) {
						mEqDataInfo.m_bCurrVol=(byte) (mEqDataInfo.m_bCurrVol+1);
					}
					break;
				case R.id.btn_vol_sub:
					if(mEqDataInfo.m_bCurrVol > 0) {
						mEqDataInfo.m_bCurrVol=(byte) (mEqDataInfo.m_bCurrVol-1);
					}
					break;
				case R.id.btn_balance_left:
					if(mEqDataInfo.m_bBal > 0) {
						mEqDataInfo.m_bBal--;
					}
					break;
				case R.id.btn_balance_right:
					if(mEqDataInfo.m_bBal < 20) {
						mEqDataInfo.m_bBal++;
					}
					break;
				case R.id.btn_balance_down:
					if(mEqDataInfo.m_bFad < 20) {
						mEqDataInfo.m_bFad++;
					}
					break;
				case R.id.btn_balance_up:
					if(mEqDataInfo.m_bFad > 0) {
						mEqDataInfo.m_bFad--;
					}
					break;
				case R.id.btn_bass_add:
					if(mEqDataInfo.m_bBass < 20) {
						mEqDataInfo.m_bBass++;
					}
					break;
				case R.id.btn_bass_sub:
					if(mEqDataInfo.m_bBass > 0) {
						mEqDataInfo.m_bBass--;
					}
					break;
				case R.id.btn_mid_add:
					if(mEqDataInfo.m_bMid < 20) {
						mEqDataInfo.m_bMid++;
					}
					break;
				case R.id.btn_mid_sub:
					if(mEqDataInfo.m_bMid > 0) {
						mEqDataInfo.m_bMid--;
					}
					break;
				case R.id.btn_treb_add:
					if(mEqDataInfo.m_bTre < 20) {
						mEqDataInfo.m_bTre++;
					}
					break;
				case R.id.btn_treb_sub:
					if(mEqDataInfo.m_bTre > 0) {
						mEqDataInfo.m_bTre--;
					}
					break;
				case R.id.tv_SurroundSound:
					if(mEqDataInfo.m_bSurroundSound==1) {
						mEqDataInfo.m_bSurroundSound=0;//自己刷新UI
					}else {
						mEqDataInfo.m_bSurroundSound=1;//自己刷新UI
					}
					break;
			}

			byte[] data = new byte[9];
			data[0] = (byte) 0xA2;
			data[1] = (byte) 0x07;
			data[2] = (byte)((mEqDataInfo.m_bSurroundSound << 6) | (mEqDataInfo.m_bMute << 4));
			data[3] = (byte) (mEqDataInfo.m_bCurrVol);
			data[4] = (byte) (mEqDataInfo.m_bBal);
			data[5] = (byte) (mEqDataInfo.m_bFad);
			data[6] = (byte) (mEqDataInfo.m_bBass);
			data[7] = (byte) (mEqDataInfo.m_bMid);
			data[8] = (byte) (mEqDataInfo.m_bTre);

			sendCmdToCan(data, data.length);
		}
	}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);

		if (imageID == R.drawable.can_setting) {
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		}
		if (imageID == R.drawable.can_tpms) {
			canActivity.switchFragment(TpmsFragment.class.getName());
		}
		if (imageID == R.drawable.can_info) {
			canActivity.switchFragment(EnergyInfoFragment.class.getName());
		}
		if (imageID == R.drawable.can_eq) {
			canActivity.switchFragment(UIEQFragment.class.getName());
		}
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BASE_JAC_IEV6E ||
				CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_JAC_IEV7S) {
			if (imageID == R.drawable.can_battery_n) {
				canActivity.switchFragment(JACChargeFragment.class.getName());
			}
		}else if (CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_JAC_SiHaoX6){
			if (imageID==R.drawable.can_air){
				canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
			}
		}
		if (imageID == R.drawable.can_panorama) {
			byte[] data360 = new byte[3];
			data360[0] = (byte) 0x84;
			data360[1] = (byte) 0x01;
			data360[2] = 0x0A;
			sendCmdToCan(data360,data360.length);
			handle360Video(true);
		}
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




	//语音控制
	@Override
	public void voiceCtrl(int voice_key) {
		super.voiceCtrl(voice_key);
		switch (voice_key){
			case VoiceCtrlContants.AIR_OPEN_SKY_WINDOW:
				sendStringCmd("EE020101");
				break;
			case VoiceCtrlContants.AIR_CLOSE_SKY_WINDOW:
				sendStringCmd("EE020100");
				break;
			case VoiceCtrlContants.AIR_CLOSE_FRONT_LEFT_WINDOW:
				sendStringCmd("EE03020201");
				break;
			case VoiceCtrlContants.AIR_OPEN_FRONT_LEFT_WINDOW:
				sendStringCmd("EE0302020B");
				break;
			case VoiceCtrlContants.AIR_CLOSE_FRONT_RIGHT_WINDOW:
				sendStringCmd("EE03020001");
				break;
			case VoiceCtrlContants.AIR_OPEN_FRONT_RIGHT_WINDOW:
				sendStringCmd("EE0302000B");
				break;
			case VoiceCtrlContants.AIR_CLOSE_REAR_RIGHT_WINDOW:
				sendStringCmd("EE03020101");
				break;
			case VoiceCtrlContants.AIR_OPEN_REAR_RIGHT_WINDOW:
				sendStringCmd("EE0302010B");
				break;
			case VoiceCtrlContants.AIR_CLOSE_REAR_LEFT_WINDOW:
				sendStringCmd("EE03020101");
				break;
			case VoiceCtrlContants.AIR_OPEN_REAR_LEFT_WINDOW:
				sendStringCmd("EE0302010B");
				break;


			case VoiceCtrlContants.AIR_OPEN_AIR: //打开空调
				sendStringCmd("8F020101");
				break;
			case VoiceCtrlContants.AIR_CLOSE_AIR: //关闭空调
				sendStringCmd("8F020100");
				break;
			case VoiceCtrlContants.AIR_FAN_ADD: //风量加
				sendStringCmd("8F0202AA");
				break;
			case VoiceCtrlContants.AIR_FAN_DEC: //风量减
				sendStringCmd("8F0202BB");
				break;
			case VoiceCtrlContants.AIR_FAN_DEC_REAR:
				sendStringCmd("8F0202BB");
				break;
			case VoiceCtrlContants.AIR_PALL_WIND_MODE:
				sendStringCmd("8F020400");
				break;
			case VoiceCtrlContants.AIR_PALL_DOWN_WIND_MODE:
				sendStringCmd("8F020401");
				break;
			case VoiceCtrlContants.AIR_DOWN_WIND_MODE:
				sendStringCmd("8F020403");
				break;
			case VoiceCtrlContants.AIR_UP_DOWN_WIND_MODE:
				sendStringCmd("8F020404");
				break;
			case VoiceCtrlContants.AIR_OPEN_AC:
				sendStringCmd("8F020500");
				break;
			case VoiceCtrlContants.AIR_CLOSE_AC:
				sendStringCmd("8F020501");
				break;
			case VoiceCtrlContants.AIR_HEAT_MODE:
				sendStringCmd("8F020601");
				break;
			case VoiceCtrlContants.AIR_CLOSE_AUTO:
				sendStringCmd("8F020800");
				break;
			case VoiceCtrlContants.AIR_OPEN_AUTO:
				sendStringCmd("8F020801");
				break;
			case VoiceCtrlContants.AIR_OPEN_FRONT_DEFOGER:
				sendStringCmd("8F020901");
				break;
			case VoiceCtrlContants.AIR_CLOSE_FRONT_DEFOGER:
				sendStringCmd("8F020900");
				break;
			case VoiceCtrlContants.AIR_OPEN_REAR_DEFOGER:
				sendStringCmd("8F020A01");
				break;
			case VoiceCtrlContants.AIR_CLOSE_REAR_DEFOGER:
				sendStringCmd("8F020A00");
				break;
		}
	}

	private static final  int DIALOG_SHOW=1;
	private static final int DISMISS_ICON=2;
	Handler myHandler =new Handler() {
		@Override
		public void handleMessage(Message msg) {
			switch(msg.what)
			{
			case DIALOG_SHOW:
				break;
			case DISMISS_ICON:
				Log.i(TAG, "dismiss ctrl icon");
				layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
				layout_360_ctrl.setVisibility(View.GONE);
				layout_360_ctrl=null;

				 imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
	                imgv.setVisibility(View.GONE);
	                ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
	                camera_close.setVisibility(View.GONE);
	                camera_close=null;
				break;
			default:
				break;
			}
		};
	};


	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {

		byte[] cmdByte = new byte[5];
		cmdByte[0]=(byte) 0x8A;
		cmdByte[1]=(byte) 0x04;
		cmdByte[2]=0x00;
		cmdByte[3]=0x00;
		cmdByte[4]=0x00;
		switch(v.getId()) {
			case R.id.air_set_air_off_on:
				cmdByte[2]=0x01;
				if (event.getAction()==MotionEvent.ACTION_UP){
					cmdByte[2]=0x00;
				}else
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					if (air_obj.getPowerFlag()==0){
						cmdByte[3]=0x01;
					}else {
						cmdByte[3]=0x00;
					}

				}
				break;
			case R.id.air_set_ac:
				cmdByte[2]=0x02;
				if (event.getAction()==MotionEvent.ACTION_UP){
					cmdByte[2]=0x00;
				}else if (event.getAction()==MotionEvent.ACTION_DOWN){
					if (air_obj.getACFlag()==1){
						cmdByte[3]=0x00;
					}else {
						cmdByte[3]=0x01;
					}
				}
				break;
			case R.id.air_set_cycle_btn:
				cmdByte[2]=0x03;
				if (event.getAction()==MotionEvent.ACTION_UP){
					cmdByte[2]=0x00;
				}else
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					if (air_obj.getCycleMode()==1){
						cmdByte[3]=0x01;
					}else if (air_obj.getCycleMode()==2){
						cmdByte[3]=0x00;
					}
				}
				break;
			case R.id.air_set_wind_palle:
				cmdByte[2]=0x04;
				if (event.getAction()==MotionEvent.ACTION_UP){
					cmdByte[2]=0x00;
				}else
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_wind_pall_down:
				cmdByte[2]=0x04;
				if (event.getAction()==MotionEvent.ACTION_UP){
					cmdByte[2]=0x00;
				}else
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					cmdByte[3]=0x02;
				}
				break;
			case R.id.air_set_wind_down:
				cmdByte[2]=0x04;
				if (event.getAction()==MotionEvent.ACTION_UP){
					cmdByte[2]=0x00;
				}else
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					cmdByte[3]=0x03;
				}
				break;
			case R.id.air_set_wind_up_down :
				cmdByte[2]=0x04;
				if (event.getAction()==MotionEvent.ACTION_UP){
					cmdByte[2]=0x00;
				}else
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					cmdByte[3]=0x04;
				}
				break;
			case R.id.air_set_wind_up :
				cmdByte[2]=0x04;
				if (event.getAction()==MotionEvent.ACTION_UP){
					cmdByte[2]=0x00;
				}else
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					cmdByte[3]=0x05;
				}
				break;

			case R.id.air_set_fan_add:
				cmdByte[2]=0x05;
				if (event.getAction()==MotionEvent.ACTION_UP){
					cmdByte[2]=0x00;
				}else
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					cmdByte[3]= (byte) 0x80;
				}
				break;
			case R.id.air_set_fan_dec:
				cmdByte[2]=0x05;
				if (event.getAction()==MotionEvent.ACTION_UP){
					cmdByte[2]=0x00;
				}else
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					cmdByte[3]= (byte) 0x81;
				}
				break;
			case R.id.air_set_left_t_add:
				cmdByte[2]=0x06;
				cmdByte[3]=0x00;
				if (event.getAction()==MotionEvent.ACTION_UP){
					cmdByte[2]=0x00;
				}else
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					cmdByte[4]= (byte) 0x80;
				}
				break;
			case R.id.air_set_left_t_dec:

				cmdByte[2]=0x06;
				cmdByte[3]=0x00;
				if (event.getAction()==MotionEvent.ACTION_UP){
					cmdByte[2]=0x00;
				}else
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					cmdByte[4]= (byte) 0x81;
				}
				break;
			case R.id.air_set_right_t_add:
				cmdByte[2]=0x06;
				cmdByte[3]=0x01;
				if (event.getAction()==MotionEvent.ACTION_UP){
					cmdByte[2]=0x00;
					cmdByte[3]=0x00;
				}else
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					cmdByte[4]= (byte) 0x80;
				}
				break;
			case R.id.air_set_right_t_dec:
				cmdByte[2]=0x06;
				cmdByte[3]=0x01;
				if (event.getAction()==MotionEvent.ACTION_UP){
					cmdByte[2]=0x00;
					cmdByte[3]=0x00;
				}else
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					cmdByte[4]= (byte) 0x81;
				}
				break;
			case R.id.air_set_ac_max:
				cmdByte[2]=0x07;
				if (event.getAction()==MotionEvent.ACTION_UP){
					cmdByte[2]=0x00;
				}else
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					if (air_obj.getACMax()==2){
						cmdByte[3]=0x00;
					}else {
						cmdByte[3]=0x01;
					}
				}
				break;
			case R.id.air_set_fornt_heat:
				cmdByte[2]=0x08;
				if (event.getAction()==MotionEvent.ACTION_UP){
					cmdByte[2]=0x00;
				}else
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					if (air_obj.getFrontDisFog()==0){
						air_obj.frontDisFog(1);
						cmdByte[3]=0x01;
					}else {
						cmdByte[3]=0x00;
					}

				}
				break;
			case R.id.air_set_back_heat:
				cmdByte[2]=0x09;
				if (event.getAction()==MotionEvent.ACTION_UP){
					cmdByte[2]=0x00;
				}else if (event.getAction()==MotionEvent.ACTION_DOWN){
					if (air_obj.getRearDisFog()==0){
						cmdByte[3]=0x01;
					}else {
						cmdByte[3]=0x00;
					}
				}
				break;
			case R.id.air_set_left_heat:
				cmdByte[2]=0x10;
				cmdByte[3]=0x00;
				if (event.getAction()==MotionEvent.ACTION_UP){
					cmdByte[2]=0x00;
					cmdByte[3]=0x00;
				}else if (event.getAction()==MotionEvent.ACTION_DOWN){
					cmdByte[4]= (byte) 0x80;
				}
				break;
			case R.id.air_set_right_heat:
				cmdByte[2]=0x10;
				cmdByte[3]=0x01;
				if (event.getAction()==MotionEvent.ACTION_UP){
					cmdByte[2]=0x00;
					cmdByte[3]=0x00;
				}else if (event.getAction()==MotionEvent.ACTION_DOWN){
					cmdByte[4]= (byte) 0x80;
				}
				break;
		}
		if (event.getAction() != MotionEvent.ACTION_MOVE) {
			sendCmdToCan(cmdByte, cmdByte.length);
			cmdByte = null;
		}
		return super.callBackOnTouch(v, event);
	}

}
