package com.hcn.autocan.raise.Toyota;

import static android.carsource.McuConstant.K_BACK;

import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.provider.Settings;
import android.sourceservice.ExtAudioMuxer;
import android.support.annotation.NonNull;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import com.hcn.autocan.activity.CanMenuFragment;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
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
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.ui.radio.CanRadioFragment;
import com.hcn.autocan.ui.radio.I_Radio_Item;
import com.hcn.autocan.ui.radio.RadioData;
import com.hcn.autocan.ui.radio.RadioItem;
import com.hcn.autocan.ui.usb.CanUSBFragment;
import com.hcn.autocan.ui.usb.USB_Data;
import com.hcn.autocan.ui.usb.USB_Item;
import com.hcn.autocan.ui.usb.USB_Item_Bar;
import com.hcn.autocan.ui.virtual_button.VirtualButtonData;
import com.hcn.autocan.ui.virtual_button.VirtualButtonFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.CallbackConstant;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.GuideInfoExtraKey;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.SystemInfo;
import com.hcn.util.Util;
import com.hcn.util.VoiceCtrlContants;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Arrays; 
/**
 * 
 * 2018-09-30
 *
 * 更新备注：睿志诚_丰田CAMRY & RAV4 串口通讯协议  V2.42.011.pdf (huangkanghua)
 * 1、左侧座椅加热++ 和左侧座椅加热-- 共用一个按键，++满级后就是--
 * 2、右侧座椅加热++ 和右侧座椅加热-- 共用一个按键，++满级后就是--
 * 3、左座椅制冷(丰田坦途) 和 右座椅制冷(丰田坦途) 功能暂时不做
 * 4、0x43：Mode(前左)、0x44：Mode(吹脚+窗) 、0x45：Mode(前右) 占时不做
 * 5、0x28 Data9 和 Data10 对应车型不支持，暂时不做进去
 * 6、0x58 Data1 副驾驶席空调 风量大小 暂时不做进去
 * 7、0x87 语音控制命令 空调-后排-风速值 和空调-后排-温度值 不做进去
 */
public class Decoder_Raise_Toyota extends CanDataBaseDecorder {
	private String TAG = MyContants.TAG + "raise Toyota-->";
	protected CanAirWindowDisp mAirView = null;
	protected CanAirWindowDisp mAirView_rear = null;
	private IAir air_obj;
	private IAir air_obj_rear;
	private FrontRadarWindow mFrontRadarView = null;
	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
	private RadarOnClick mRadarOnClick = null;
	SharedPreferencesUtil mSharedPreferencesUtil = null;
	int mHaveRightVedio = 0;
	private CanbusData_Raise_Toyota mCanbusData;
	private int flag_auto_eq = 0;//标记是否手动进入功放界面
	private int mCurrSource = 0;//记录当前的源
	private int mCurBand = 0;//记录当前的波段
	int[] AIR_INVISIBLE_ID = { R.id.air_set_wind_up_down,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_up, R.id.air_set_wind_down,
			R.id.air_set_wind_palle, R.id.air_set_steer,
			R.id.air_set_wind_down_rear,
			R.id.air_set_wind_up_rear,
			R.id.air_set_wind_palle_rear,
			R.id.air_set_wind_pall_down_rear,
			R.id.air_set_wind_up_down_rear,
			R.id.air_set_dual_rear,
			R.id.air_set_back_heat_rear,
			R.id.air_set_fornt_heat_rear,
			R.id.air_set_ac_rear,
			R.id.air_set_ac_max,};

	int[] AIR_INVISIBLE_ID_ABC = { R.id.air_set_wind_up_down,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_up, R.id.air_set_wind_down,
			R.id.air_set_wind_palle, R.id.air_set_steer,
			R.id.air_set_wind_down_rear,
			R.id.air_set_wind_up_rear,
			R.id.air_set_wind_palle_rear,
			R.id.air_set_wind_pall_down_rear,
			R.id.air_set_wind_up_down_rear,
			R.id.air_set_dual_rear,
			R.id.air_set_back_heat_rear,
			R.id.air_set_fornt_heat_rear,
			R.id.air_set_ac_rear,
			R.id.air_set_ac_max,};

	int[] VISIBLE_ID_R13 = {
			R.id.air_set_air_off_on,
			R.id.air_set_wind_mode,
			R.id.air_set_auto,
			R.id.air_set_back_heat,
			R.id.air_set_fornt_heat,
			R.id.air_set_ac,
			R.id.air_set_swing,
			R.id.air_set_dual,
			R.id.air_set_right_heat,
			R.id.air_set_left_heat,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_cycle_btn,
			R.id.air_set_eco,
			R.id.air_set_rear,
			R.id.air_set_right_heat_rear,
			R.id.air_set_left_heat_rear,
			R.id.air_set_right_chair_wind_rear,
			R.id.air_set_left_chair_wind_rear
	};

	int[] VISIBLE_ID_R13_REAR = {
			R.id.air_set_air_off_on_rear,
			R.id.air_set_wind_mode_rear,
			R.id.air_set_auto_rear,
			R.id.air_set_right_heat_rear,
			R.id.air_set_left_heat_rear,
			R.id.air_set_right_chair_wind_rear,
			R.id.air_set_left_chair_wind_rear
	};

	int[] VISIBLE_ID = {
			R.id.air_set_fornt_heat,
			R.id.air_set_back_heat,
			R.id.air_set_wind_mode,
			R.id.air_set_eco,
			R.id.air_set_right_heat,
			R.id.air_set_left_heat,
			R.id.air_manual,
            R.id.air_set_wind_mode_right,
			R.id.air_set_filter,
			R.id.air_set_rear_switch,
			R.id.air_set_rear,
			R.id.air_set_front_glass,
			R.id.air_set_auto_swing,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_right_heat_rear,
			R.id.air_set_left_heat_rear,
			R.id.air_set_right_chair_wind_rear,
			R.id.air_set_left_chair_wind_rear,
			R.id.air_set_steer_heat,
			R.id.air_set_front_sear_blower
	};

	int[] VISIBLE_ID_24_camry = {
			R.id.air_set_fornt_heat,
			R.id.air_set_back_heat,
			R.id.air_set_wind_mode,
			R.id.air_set_eco,
			R.id.air_set_max_front,
			R.id.air_set_ac_max,
			R.id.air_set_right_heat,
			R.id.air_set_left_heat,
			R.id.air_manual,
			R.id.air_set_ion,
			R.id.air_set_wind_mode_right,
			R.id.air_set_rear_switch,
			R.id.air_set_rear,
			R.id.air_set_front_glass,
			R.id.air_set_auto_swing,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_right_heat_rear,
			R.id.air_set_left_heat_rear,
			R.id.air_set_right_chair_wind_rear,
			R.id.air_set_left_chair_wind_rear,
			R.id.air_set_wind_pall_down_rear,
			R.id.air_set_wind_palle_rear,
			R.id.air_set_wind_down_rear,
			R.id.air_set_wind_mode_rear,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_down,
			R.id.air_set_filter,
			R.id.air_set_front_sear_blower
	};
	int[] VISIBLE_ID_LEXUS = {
			R.id.air_set_fornt_heat,
			R.id.air_set_back_heat,
			R.id.air_set_wind_mode,
			R.id.air_set_max_front,
			R.id.air_set_ac_max,
			R.id.air_set_eco,
			R.id.air_set_ion,
			R.id.air_set_filter,
			R.id.air_set_right_heat,
			R.id.air_set_left_heat,
			R.id.air_manual,
			R.id.air_set_rear,
			R.id.air_set_front_glass,
            R.id.air_set_wind_mode_right,
			R.id.air_set_rear_switch,
			R.id.air_set_auto_swing,
            R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_front_sear_blower
	};

	int[] INVISIBLE_ID_P= {
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_up, R.id.air_set_wind_down,R.id.air_set_wind_up_down,R.id.air_manual,
			R.id.air_set_wind_palle, R.id.air_set_steer, R.id.air_set_max_front,R.id.air_set_ac_max, R.id.air_set_wind_down_rear, R.id.air_set_wind_up_rear,
			R.id.air_set_wind_palle_rear,R.id.air_set_dual_rear,R.id.air_set_wind_up_down_rear,R.id.air_set_fornt_heat_rear,R.id.air_set_back_heat_rear,
			R.id.air_set_wind_pall_down_rear,R.id.air_set_ac_rear,
	};

	int[] VISIBLE_ID_P = {
			R.id.air_set_air_off_on, R.id.air_set_left_t_dec, R.id.air_set_left_t_add, R.id.air_set_right_t_dec,
			R.id.air_set_right_t_add, R.id.air_set_mode_sub, R.id.air_set_mode_add, R.id.air_set_fan_dec,
			R.id.air_set_fan_add, R.id.air_set_left_heat, R.id.air_set_right_heat,R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind, R.id.air_set_dual, R.id.air_set_fornt_heat, R.id.air_set_back_heat,
			R.id.air_set_auto, R.id.air_set_ac, R.id.air_set_cycle_btn, R.id.air_set_filter,
			R.id.air_set_nanoe,R.id.air_set_auto_swing, R.id.air_set_rear,
			R.id.air_set_front_glass,R.id.air_set_mode_rear,
			R.id.air_set_front_sear_blower,
	};

	int[] INVISIBLE_ID_AURIS = {
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_up, R.id.air_set_wind_down,R.id.air_set_wind_up_down,R.id.air_manual,
			R.id.air_set_wind_palle, R.id.air_set_steer, R.id.air_set_max_front,R.id.air_set_ac_max, };

	int[] VISIBLE_ID_P_AURIS = {
			R.id.air_set_air_off_on, R.id.air_set_left_t_dec, R.id.air_set_left_t_add, R.id.air_set_right_t_dec,
			R.id.air_set_right_t_add, R.id.air_set_mode_sub, R.id.air_set_mode_add, R.id.air_set_fan_dec,
			R.id.air_set_fan_add, R.id.air_set_left_heat, R.id.air_set_right_heat,R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind, R.id.air_set_dual, R.id.air_set_fornt_heat, R.id.air_set_back_heat,
			R.id.air_set_auto, R.id.air_set_ac, R.id.air_set_cycle_btn, R.id.air_set_filter,
			R.id.air_set_nanoe,R.id.air_set_auto_swing, R.id.air_set_rear,
			R.id.air_set_front_glass, R.id.air_set_soft,
	};

	int[] VISIBLE_ID_REAR_P ={
			R.id.air_set_left_t_dec_rear, R.id.air_set_left_t_add_rear, R.id.air_set_fan_dec_rear,
			R.id.air_set_fan_add_rear,  R.id.air_set_mode_rear, R.id.air_set_air_off_on_rear,
			R.id.air_set_auto_rear, R.id.air_set_right_t_dec_rear, R.id.air_set_right_t_add_rear,

	};

	int[] INVISIBLE_ID_REAR_P = {
			R.id.air_set_back_heat_rear, R.id.air_set_fornt_heat_rear, R.id.air_set_wind_up_down_rear,
			R.id.air_set_wind_pall_down_rear, R.id.air_set_wind_down_rear, R.id.air_set_wind_up_rear,
			R.id.air_set_wind_palle_rear, R.id.air_set_cycle_btn_rear, R.id.air_set_left_heat_rear,
			R.id.air_set_right_heat_rear, R.id.air_set_ac_rear, R.id.air_set_dual_rear
	};

	int[] VISIBLE_ID_13CROWN = {
			R.id.air_set_air_off_on, R.id.air_set_left_t_dec, R.id.air_set_left_t_add,
			R.id.air_set_right_t_dec, R.id.air_set_right_t_add, R.id.air_set_mode_sub,
			R.id.air_set_mode_add, R.id.air_set_fan_dec, R.id.air_set_fan_add,
			R.id.air_set_left_heat, R.id.air_set_right_heat, R.id.air_set_dual,
			R.id.air_set_fornt_heat, R.id.air_set_back_heat, R.id.air_set_auto,
			R.id.air_set_ac, R.id.air_set_cycle_btn, R.id.air_set_filter,
			R.id.air_set_rear,
			R.id.air_set_ion,R.id.air_manual,R.id.air_set_wind_mode_right,R.id.air_set_wind_mode,
            R.id.air_set_left_chair_wind, R.id.air_set_right_chair_wind,R.id.air_set_wind_mode_right,
			//nanoe
	};
	int[] VISIBLE_ID_13CROWN_P = {
			R.id.air_set_air_off_on, R.id.air_set_left_t_dec, R.id.air_set_left_t_add,
			R.id.air_set_right_t_dec, R.id.air_set_right_t_add, R.id.air_set_mode_sub,
			R.id.air_set_mode_add, R.id.air_set_fan_dec, R.id.air_set_fan_add,
			R.id.air_set_left_heat, R.id.air_set_right_heat, R.id.air_set_dual,
			R.id.air_set_fornt_heat, R.id.air_set_back_heat, R.id.air_set_auto,
			R.id.air_set_ac, R.id.air_set_cycle_btn, R.id.air_set_filter,
			R.id.air_set_rear, R.id.air_set_front_glass,
			R.id.air_set_ion,R.id.air_manual,R.id.air_set_wind_mode_right,R.id.air_set_wind_mode,
            R.id.air_set_left_chair_wind, R.id.air_set_right_chair_wind,
			R.id.air_set_wind_mode,R.id.air_set_wind_mode_right,
			//nanoe
	};
	int[] INVISIBLE_ID_REAR_13CROWN = {
	        R.id.air_set_back_heat_rear, R.id.air_set_fornt_heat_rear, R.id.air_set_wind_up_down_rear,
	        R.id.air_set_wind_pall_down_rear, R.id.air_set_wind_down_rear, R.id.air_set_wind_up_rear,
	        R.id.air_set_wind_palle_rear, R.id.air_set_cycle_btn_rear, R.id.air_set_left_heat_rear,
	        R.id.air_set_right_heat_rear, R.id.air_set_ac_rear, R.id.air_set_dual_rear
		};
	
	int[] VISIBLE_ID_REAR_13CROWN ={
			R.id.air_set_left_t_dec_rear,
			R.id.air_set_left_t_add_rear,
			R.id.air_set_fan_dec_rear,
			R.id.air_set_fan_add_rear,
			R.id.air_set_wind_mode_rear,
			R.id.air_set_air_off_on_rear,
			R.id.air_set_auto_rear,
			R.id.air_set_right_t_dec_rear,
			R.id.air_set_right_t_add_rear
	};

	int[] VISIBLE_ID_REAR_LS430 = {
			R.id.air_set_left_t_dec_rear,
			R.id.air_set_left_t_add_rear,
			R.id.air_set_fan_dec_rear,
			R.id.air_set_fan_add_rear,
			R.id.air_set_wind_mode_rear,
			R.id.air_set_air_off_on_rear,
			R.id.air_set_auto_rear,
			R.id.air_set_right_t_dec_rear,
			R.id.air_set_right_t_add_rear,
			R.id.air_set_manual_status_rear,
	};

	int[] VISIBLE_ID_LS430 = {
			R.id.air_set_air_off_on, R.id.air_set_left_t_dec, R.id.air_set_left_t_add,
			R.id.air_set_right_t_dec, R.id.air_set_right_t_add,R.id.air_set_wind_mode_left,
			R.id.air_set_fan_dec, R.id.air_set_fan_add,R.id.air_set_wind_mode_right,
			R.id.air_set_left_heat, R.id.air_set_right_heat, R.id.air_set_dual,
			R.id.air_set_fornt_heat, R.id.air_set_back_heat, R.id.air_set_auto,
			R.id.air_set_ac, R.id.air_set_cycle_btn, R.id.air_set_filter,
			R.id.air_set_rear,
			R.id.air_set_ion,R.id.air_set_wind_mode_right,
			R.id.air_set_left_chair_wind, R.id.air_set_right_chair_wind,R.id.air_set_wind_mode_right,
			R.id.air_set_quality,
			//nanoe
	};

	int[] VISIBLE_ID_LandCruiser_ABC= {
			R.id.air_set_fornt_heat,
			R.id.air_set_back_heat,
			R.id.air_set_wind_mode,
			R.id.air_set_eco,
			R.id.air_set_right_heat,
			R.id.air_set_left_heat,
			R.id.air_set_nanoe,
			R.id.air_set_wind_mode_right,
			R.id.air_set_rear,
			R.id.air_set_front_glass,
			R.id.air_set_auto_swing,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_right_heat_rear,
			R.id.air_set_left_heat_rear,
			R.id.air_set_right_chair_wind_rear,
			R.id.air_set_left_chair_wind_rear,
			R.id.air_set_wind_pall_down_rear,
			R.id.air_set_wind_palle_rear,
			R.id.air_set_wind_down_rear,
			R.id.air_set_wind_mode_rear,
	};


	int[][] Menu = { { R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_oil, R.string.main_canoil },
			{ R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_power_n, R.string.main_power },
			{ R.drawable.can_eq, R.string.main_careq },
			{ R.drawable.can_air, R.string.main_carAir },
			{ R.drawable.can_cd, R.string.main_carcd },
			{ R.drawable.can_screen, R.string.can_screen },
			{ R.drawable.can_usb, R.string.str_host_mode_usb },
			{ R.drawable.can_info, R.string.main_carinfo },
	};

	int[][] Menu_13CROWN = { { R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_oil, R.string.main_canoil },
			{ R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_power_n, R.string.main_power },
			{ R.drawable.can_eq, R.string.main_careq },
			{ R.drawable.can_air, R.string.main_carAir },
			{ R.drawable.can_cd, R.string.main_carcd },
			{ R.drawable.can_screen, R.string.can_screen },
			{ R.drawable.can_usb, R.string.str_host_mode_usb },
			{ R.drawable.can_radio, R.string.main_radio},
			{ R.drawable.can_info, R.string.main_carinfo },
	};

	int[][] Menu_PRADO = { { R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_oil, R.string.main_canoil },
			{ R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_eq, R.string.main_careq },
			{ R.drawable.can_air, R.string.main_carAir },
			{ R.drawable.can_info, R.string.main_carinfo },
	};

	int[][] Menu_PRADO_T = { { R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_oil, R.string.main_canoil },
			{ R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_eq, R.string.main_careq },
			{ R.drawable.can_air, R.string.main_carAir },
			{ R.drawable.can_screen, R.string.can_screen },
			{ R.drawable.can_info, R.string.main_carinfo },
			{R.drawable.can_car_pc, R.string.muti_media_buttons},
	};

	int[][] Menu_CHR_EV = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_oil, R.string.main_canoil },
			{ R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_power_n, R.string.main_power },
			{ R.drawable.can_air, R.string.main_carAir },
			{ R.drawable.can_info, R.string.main_carinfo },
	};

	@Override
	public int[][] getMainMenuItemData() {
		if(Util.isPort()) {		//竖屏按照车型数据划分车型，横屏按照标号划分(无车型数据)
			getMainMenuItemData_P();
			return Menu;
		}
		if ( isDomesticVersion() ) {
			//Menu[0][0] = 0;
//			Menu_13CROWN[1][0] = 0;
//			Menu_13CROWN[2][0] = 0;
			Menu_13CROWN[3][0] = 0;
			Menu_13CROWN[7][0] = 0;
			return Menu_13CROWN;
		} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_COROLLA == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_21ASIANLION_H == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_Prius_NOHOST == CanApp.getCanBusType()) {
			Menu[4][0] = 0;
			Menu[5][0] = 0;
			Menu[6][0] = 0;
			Menu[7][0] = 0;
			Menu[8][0] = 0;
		} else if(AutoCanBusType.eCBT_RAISE_TOYOTA_18CAMRY == CanApp.getCanBusType()
				||AutoCanBusType.eCBT_RAISE_TOYOTA_P_CORRLLA == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_P_RAV4 == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_P_RUIZHI == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_P_CAMRY == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_P_CRUISE == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_P_16CAMRY == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_20SIENTA == CanApp.getCanBusType()){
			Menu[4][0] = 0;
			Menu[6][0] = 0;
			Menu[7][0] = 0;
			Menu[8][0] = 0;
		}else if(AutoCanBusType.eCBT_RAISE_TOYOTA_20RAV4 == CanApp.getCanBusType()){
//			Menu[0][0] = 0;//20RAV4同去掉设置项的18凯美瑞,后面版本已经增加了设置项
			Menu[4][0] = 0;
			Menu[6][0] = 0;
			Menu[7][0] = 0;
			Menu[8][0] = 0;
		} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_PRADO == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_PRADO_360 == CanApp.getCanBusType()
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_21_SIENNA
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_P_PRADO == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_P_RAV4_RF == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_H == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_T == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_22LUFANG == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_ML == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_Veloz ==  CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_22_23_Voxy == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_23_Granvia == CanApp.getCanBusType()
		) {
			return Menu_PRADO;
		} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_19AVALON == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_23_YarisCross == CanApp.getCanBusType()) {
			//19亚洲龙没有特别标注，全部带
			Menu[8][0] = 0;
			return Menu;
		} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_CHR_EV == CanApp.getCanBusType()) {
			return Menu_CHR_EV;
		}else if (AutoCanBusType.eCBT_RAISE_LEXUS_17NX200 == CanApp.getCanBusType()) {
			//雷克萨斯14-16款NX200,13-17款ES200，兼容混动版
//			Menu[3][0] = 0;//油电混合信息
			Menu[7][0] = 0;//吸顶屏
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_24_Camry) {
			Menu[6][0] = 0;
			Menu[7][0] = 0;
			Menu[8][0] = 0;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_LandCruiser) {
			Menu_13CROWN[3][0] = 0;
			Menu_13CROWN[7][0] = 0;
			return Menu_13CROWN;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_24_Prado
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_23_VOXY == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_23_VOXY_Low == CanApp.getCanBusType()) {
			Menu[6][0] = 0;
			Menu[8][0] = 0;
		}else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_1_LEXUS
				) {
			return Menu_13CROWN;
		} else {
			if (AutoCanBusType.eCBT_RAISE_TOYOTA_Alpharo35!=CanApp.getCanBusType()){
				Menu_PRADO_T[7][0]=0;
			}
			return Menu_PRADO_T;
		}
		return Menu;
	}

	public void getMainMenuItemData_P() {
		if(AutoCanBusType.eCBT_RAISE_TOYOTA_P17 == CanApp.getCanBusType()) {
			Menu[0][0] = 0;
			Menu[1][0] = 0;
			Menu[2][0] = 0;
			Menu[3][0] = 0;
			Menu[7][0] = 0;
			Menu[8][0] = 0;
		}

		if(AutoCanBusType.eCBT_RAISE_TOYOTA_P00 != CanApp.getCanBusType()
				&& AutoCanBusType.eCBT_RAISE_TOYOTA_P01 != CanApp.getCanBusType()
				&& AutoCanBusType.eCBT_RAISE_TOYOTA_P05 != CanApp.getCanBusType()
				&& AutoCanBusType.eCBT_RAISE_TOYOTA_P0C != CanApp.getCanBusType()
				&& AutoCanBusType.eCBT_RAISE_TOYOTA_P0D != CanApp.getCanBusType()
				&& AutoCanBusType.eCBT_RAISE_TOYOTA_P15 != CanApp.getCanBusType()
		        && AutoCanBusType.eCBT_RAISE_TOYOTA_18CAMRY != CanApp.getCanBusType()) {
			Menu[3][0] = 0;
			Menu[8][0] = 0;
		}

		if(AutoCanBusType.eCBT_RAISE_TOYOTA_P06 != CanApp.getCanBusType()
				&& AutoCanBusType.eCBT_RAISE_TOYOTA_P08 != CanApp.getCanBusType()
				&& AutoCanBusType.eCBT_RAISE_TOYOTA_P09 != CanApp.getCanBusType()
				&& AutoCanBusType.eCBT_RAISE_TOYOTA_P0A != CanApp.getCanBusType()
				&& AutoCanBusType.eCBT_RAISE_TOYOTA_P0B != CanApp.getCanBusType()
				&& AutoCanBusType.eCBT_RAISE_TOYOTA_P12 != CanApp.getCanBusType()
				&& AutoCanBusType.eCBT_RAISE_TOYOTA_P13 != CanApp.getCanBusType()
				&& AutoCanBusType.eCBT_RAISE_TOYOTA_P16 != CanApp.getCanBusType()
				&& AutoCanBusType.eCBT_RAISE_TOYOTA_P18 != CanApp.getCanBusType()
				&& AutoCanBusType.eCBT_RAISE_TOYOTA_18CAMRY != CanApp.getCanBusType()) {
			Menu[4][0] = 0;
			Menu[8][0] = 0;
		}

		if(AutoCanBusType.eCBT_RAISE_TOYOTA_P17 != CanApp.getCanBusType()
		 && AutoCanBusType.eCBT_RAISE_TOYOTA_P16 != CanApp.getCanBusType()
		 && AutoCanBusType.eCBT_RAISE_TOYOTA_P18 != CanApp.getCanBusType()
		 && AutoCanBusType.eCBT_RAISE_TOYOTA_P19 != CanApp.getCanBusType()
		 && AutoCanBusType.eCBT_RAISE_TOYOTA_P20 != CanApp.getCanBusType()
		 && AutoCanBusType.eCBT_RAISE_TOYOTA_P21 != CanApp.getCanBusType()
		 && AutoCanBusType.eCBT_RAISE_TOYOTA_P22 != CanApp.getCanBusType()
		 && AutoCanBusType.eCBT_RAISE_TOYOTA_P23 != CanApp.getCanBusType()
		 && AutoCanBusType.eCBT_RAISE_TOYOTA_P24 != CanApp.getCanBusType()
		 && AutoCanBusType.eCBT_RAISE_TOYOTA_18CAMRY != CanApp.getCanBusType()) {
			Menu[6][0] = 0;
			Menu[8][0] = 0;
		}

		if(AutoCanBusType.eCBT_RAISE_TOYOTA_P15 != CanApp.getCanBusType()
				&& AutoCanBusType.eCBT_RAISE_TOYOTA_P00 != CanApp.getCanBusType()
				&& AutoCanBusType.eCBT_RAISE_TOYOTA_P06 != CanApp.getCanBusType()
				&& AutoCanBusType.eCBT_RAISE_TOYOTA_P12 != CanApp.getCanBusType()
				&& AutoCanBusType.eCBT_RAISE_TOYOTA_P13 != CanApp.getCanBusType()
				&& AutoCanBusType.eCBT_RAISE_TOYOTA_P16 != CanApp.getCanBusType()
				&& AutoCanBusType.eCBT_RAISE_TOYOTA_P18 != CanApp.getCanBusType()
				&& AutoCanBusType.eCBT_RAISE_TOYOTA_18CAMRY != CanApp.getCanBusType()
		) {
			Menu[7][0] = 0;
			Menu[8][0] = 0;
		}
		if (AutoCanBusType.eCBT_RAISE_TOYOTA_18CAMRY == CanApp.getCanBusType()){
			Menu[4][0] = 0;
			Menu[6][0] = 0;
			Menu[7][0] = 0;
			Menu[8][0] = 0;
		}
		
	}

	public Decoder_Raise_Toyota(Context mContext) {
		super(mContext);
		air_obj = new AIR();
		air_obj_rear = new AIR();
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_LandCruiser
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_24_Camry){
			air_obj.setInvisibleID(AIR_INVISIBLE_ID_ABC);
		}else {
			air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_P17
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_13CROWN
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_09_IS300C){
			if(Util.isPort()) {
				air_obj_rear.setVisibleID_REAR(VISIBLE_ID_REAR_13CROWN);
				air_obj_rear.setInvisibleID_REAR(INVISIBLE_ID_REAR_13CROWN);
				air_obj.setVisibleID(VISIBLE_ID_13CROWN_P);
			}else{
				air_obj.setVisibleID(VISIBLE_ID_13CROWN);
			}
			air_obj.setFilter(0);
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_LEXUS_17NX200){
			air_obj.setVisibleID(VISIBLE_ID_LEXUS);
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_LandCruiser) {
			air_obj.setVisibleID(VISIBLE_ID_LandCruiser_ABC);
		} else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_H
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_T
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_22LUFANG == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_Veloz ==  CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_22_23_Voxy == CanApp.getCanBusType()
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_ML){
			air_obj.setVisibleID(VISIBLE_ID_R13);
			air_obj_rear.setVisibleID(VISIBLE_ID_R13_REAR);
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_LS430
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_Prius_HOST
		){
			if(Util.isPort()) {
				air_obj_rear.setVisibleID_REAR(VISIBLE_ID_REAR_13CROWN);
				air_obj_rear.setInvisibleID_REAR(INVISIBLE_ID_REAR_13CROWN);
				air_obj.setVisibleID(VISIBLE_ID_13CROWN_P);
			}else{
				air_obj_rear.setVisibleID_REAR(VISIBLE_ID_REAR_LS430);
				air_obj_rear.setInvisibleID_REAR(INVISIBLE_ID_REAR_13CROWN);
				air_obj.setVisibleID(VISIBLE_ID_LS430);
			}
			air_obj.setFilter(0);
		} else {
			if(Util.isPort()) {
				if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_P23){
					air_obj.setInvisibleID(INVISIBLE_ID_AURIS);
					air_obj.setVisibleID(VISIBLE_ID_P_AURIS);
					air_obj_rear.setVisibleID(VISIBLE_ID_REAR_P);
					air_obj_rear.setInvisibleID_REAR(INVISIBLE_ID_REAR_P);
				}else {
					air_obj.setInvisibleID(INVISIBLE_ID_P);
					air_obj.setVisibleID(VISIBLE_ID_P);
					air_obj_rear.setVisibleID(VISIBLE_ID_REAR_P);
					air_obj_rear.setInvisibleID_REAR(INVISIBLE_ID_REAR_P);
				}
			} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_24_Camry) {
				air_obj.setVisibleID(VISIBLE_ID_24_camry);
			} else {
				air_obj.setVisibleID(VISIBLE_ID);
			}
		}

		if (AutoCanBusType.eCBT_RAISE_TOYOTA_P_VERSO == CanApp.getCanBusType()){
			air_obj.windLevelMax(10);
		}else {
			air_obj.windLevelMax(7);
		}


		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all,
				air_obj_rear);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,
				this);
		mRadarVedioView.SetRadarDisplay(0, true);

		mRadarOnClick = new ChangAnRadarOnClick();
		mRadarVedioView.setRadarOnClick(mRadarOnClick);
		mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {
			//
			@Override
			public void OnTouch(View v, MotionEvent event) {
				if(event.getAction() == MotionEvent.ACTION_MOVE){
					return;
				}


				layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
				layout_360_ctrl.setVisibility(View.GONE);
				layout_360_ctrl = null;
				ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
				camera_close.setVisibility(View.VISIBLE);
				mHandler.removeMessages(DISMISS_ICON);
				mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);



				int mX = (int) (event.getX() / Util.getResolutionX() * 1024);
				int mY = (int) (event.getY() / Util.getResolutionY() * 1000);

				byte[] data = new byte[8];
				data[0] = (byte) 0x98;
				data[1] = 0x06;
				data[3] = (byte) (mX / 256);
				data[4] = (byte) (mX % 256);
				data[5] = (byte) (mY / 256);
				data[6] = (byte) (mY % 256);
				data[7] = 0x00;// 保留
				if (event.getAction() == MotionEvent.ACTION_UP) {
					data[2] = 0x00;
				}else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = 0x01;
				}
				sendCmdToCan(data, data.length);
				sendXYInfo(event);
			}
//			}
		});

		mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
		mDoorView = new CanDoorWindow(R.layout.door_layout);

		if (mCanbusData == null) {
			mCanbusData = new CanbusData_Raise_Toyota();
		}
		mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);


//		if( isDomesticVersion() ) {
//			initSetting_13crown();
//		}else{
			initSetting();
//		}

		initUsbData();
		initRadio();
		initVirtualButton();
	}

	private void sendXYInfo(MotionEvent event){
		int mX = (int) (event.getX() / Util.getResolutionX() * 1024);
		int mY = (int) (event.getY() / Util.getResolutionY() * 1000);
		byte[] cmdArr=new byte[10];
		cmdArr[0]= (byte) 0xEF;
		cmdArr[1]=0x09;
		cmdArr[2]=0x7D;
		cmdArr[3]= (byte) 0xF2;
		cmdArr[4]= (byte) 0x00;
		cmdArr[5] = (byte) (mX / 256);
		cmdArr[6] = (byte) (mX % 256);
		cmdArr[7] = (byte) (mY / 256);
		cmdArr[8] = (byte) (mY % 256);
		if (event.getAction() == MotionEvent.ACTION_UP) {
			cmdArr[4] = 0x00;
		}else if (event.getAction() == MotionEvent.ACTION_DOWN) {
			cmdArr[4] = 0x01;
		}
		sendCmdToCan(cmdArr,cmdArr.length);
	}

	private VirtualButtonData mVBData;
	private void initVirtualButton(){
		mVBData = new VirtualButtonData();
		mVBData.buttonText = new ArrayList<>();
		mVBData.buttonText.add("Vol+");
		mVBData.buttonText.add("Vol-");
		mVBData.buttonText.add("Tune+");
		mVBData.buttonText.add("Tune-");
		mVBData.buttonText.add("CH Track+");
		mVBData.buttonText.add("CH Track-");
		mVBData.buttonText.add("Power");
		mVBData.buttonText.add("Home");
		mVBData.buttonText.add("Menu");
		mVBData.buttonText.add("Phone");
		mVBData.buttonText.add("Info");
		mVBData.buttonText.add("MAP");
		mVBData.buttonText.add("Audio");
		mVBData.hasButton = new ArrayList<>();
		for(int i=0; i<mVBData.buttonText.size(); i++){
			mVBData.hasButton.add(true);
		}
	}

	@Override
	public VirtualButtonData getVirtualButtonData() {
		return mVBData;
	}

	//原车收音
	RadioData mRadioData;
	@Override
	public RadioData getRadioData() {
		return mRadioData;
	}
	private void initRadio() {
		mRadioData = new RadioData();
		//频点显示
		mRadioData.setItem_tv_freq(new RadioItem());
		mRadioData.getItem_tv_freq().setVisible(true);
		//stereo
		mRadioData.setItem_status_stereo(new RadioItem());
		mRadioData.getItem_status_stereo().setVisible(true);
		//波段显示
		mRadioData.setItem_tv_type(new RadioItem());
		mRadioData.getItem_tv_type().setVisible(true);

		mRadioData.setItem_status_scan(new RadioItem());
		mRadioData.getItem_status_scan().setVisible(true);
		//单位显示
		mRadioData.setItem_tv_unit(new RadioItem());
		mRadioData.getItem_tv_unit().setVisible(true);
		//预存台 设置6个并显示
		mRadioData.setNum_preset(6);
		ArrayList<I_Radio_Item> list_pre_item=new ArrayList<I_Radio_Item>();
		for(int index =0;index<mRadioData.getNum_preset();index++){
			I_Radio_Item item=new RadioItem();
			item.setText("p"+(index+1));
			item.setVisible(true);
			list_pre_item.add(item);
		}
		mRadioData.setList_preset_item(list_pre_item);
	}

	@Override
	public void RequestData() {
		sendStringCmd("90023000");
		sendStringCmd("84020801");
//		if ((Integer)mSharedPreferencesUtil.get("raise_eq_power_flag",0) == 1) {
//			sendStringCmd("84020801");
//		}else {
//			sendStringCmd("84020800");
//		}


		if(	(Integer)mSharedPreferencesUtil.get("raise_driver_position",0) == 1){
			sendStringCmd("83023901");
		}else {
			sendStringCmd("83023900");
		}
	}

	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if (mCanbusData == null) {
			mCanbusData = new CanbusData_Raise_Toyota();
		}
		return mCanbusData;
	}

	private byte[] carinfoArr = null;
	private byte[] airArr = null;
	private byte[] setArr = null;
	private byte[] airArr2 = null;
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
			ReadCarInfo(pData, size);
			carinfoArr = pData;
			break;
		case 0x21:
			ReadOilInfo(pData, size);
			break;
		case 0x22:
			ReadOilInfo(pData, size);
			break;
		case 0x23:
			ReadOilInfo(pData, size);
			break;
		case 0x24:
			ReadDoorInfo(pData, size);
			if(Util.getData(pData[3],3) != item_driver_position.getItemIndex()){
				item_driver_position.setItemIndex(Util.getData(pData[3],3));
				mSharedPreferencesUtil.put("raise_driver_position", item_driver_position.getItemIndex());
				mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
				NotifyUI(mCanbusData, pData[0]);
			}
			break;
		case (byte) 0x25:
			ReadTPMSInfo(pData, size);
			break;
		case 0x26:
		case 0x50:
		case 0x52:
			//售后 设置界面一直回到最上面 屏蔽相同数据
			if (!Util.checkDiff(pData, setArr , pData[1], 2)) {
				return false;
			}
			ReadSettingInfo(pData, size);
			setArr = pData;
			break;
		case 0x27:
			ReadOilInfo(pData, size);
			break;
		case 0x28:
			try{
				if(Util.checkDiff(pData,airArr,pData[1],8)){
					ReadAirInfo_Rear(pData, size);
				}else{
					if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
						return false;
					}
					ReadAirInfo(pData, size);
				}
				airArr=pData;
				mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
				NotifyUI(mCanbusData, pData[0]);
			}catch (Exception e){
				Log.i(TAG,""+e.getMessage());
			}

			break;
		case 0x1F:
			ReadPowerInfo(pData, size);
			break;
		case 0x1D:
		case 0x1E:
			ReadRadarInfo(pData, size);
			break;
		case 0x2A:
			readPanelButton(pData);
			break;
		case 0x29:
			ReadAngleInfo(pData, size);
			break;
		case 0x2F:
			ReadMonitorKey(pData, size);
			break;
		case (byte) 0x30:
			ReadVersionInfo(pData, size);
			break;
		case (byte) 0x32:
			ReadEQCTRLInfo(pData, size);
			break;
		case (byte) 0x31:
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_LEXUS_17NX200){
				if(!Util.isForeground(mServiceContext,"CanActivity")){
					Util.goToFragment(mServiceContext, Raise_ToyotaEQFragment.class.getName());
					flag_auto_eq = 1;
				}
				mHandler.removeMessages(RETURN_HOME);
				mHandler.sendEmptyMessageDelayed(RETURN_HOME,3000);
			}
			ReadEQValueInfo(pData, size);
			break;
		case 0x4A:
			readCarMsg(pData, size);
			break;
		case 0x51:
			int temp = pData[2] & 0xff;
			if (temp == 0x81 || temp == 0x82 || temp == 0x85 || temp == 0x86) {
				switch (pData[2] & 0xff) {
				case 0x81:
					goToOffset(pData[3], OpandoraKeyIndex.KEY_VOL_ADD);
					break;
				case 0x82:
					goToOffset(pData[3], OpandoraKeyIndex.KEY_VOL_DEC);
					break;
				case 0x85:
					goToOffset(pData[3], OpandoraKeyIndex.KEY_SMART_CCW);
					break;
				case 0x86:
					goToOffset(pData[3], OpandoraKeyIndex.KEY_SMART_CW);
					break;
				}
				return false;
			} else {
				if (!Util.checkDiff(pData, carinfoArr, pData[1], 2)) {
					return false;
				}
				ReadCarInfo(pData, size);
				carinfoArr = pData;
			}
			break;
		case (byte)0x58:
			if (!Util.checkDiff(pData, airArr2, pData[1], 2)) {
				return false;
			}
			ReadAirInfo2(pData, size);
			airArr2 = pData;
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, pData[0]);

			break;
		case (byte) 0x61:
		case (byte) 0x62:
			doCDInfo(pData, size);
			break;
		case (byte) 0x66:
			doScreenInfo(pData, size);
			break;
		case 0x2B:
			if (CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_T
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_TOYOTA_CHR_EV
					|| AutoCanBusType.eCBT_RAISE_TOYOTA_22LUFANG == CanApp.getCanBusType()){
				ReadCarMsg(pData, size);
			}
			break;
		case 0x33:
			//雷克萨斯的才支持触摸板功能
			/*
			if(AutoCanBusType.eCBT_RAISE_LEXUS_17NX200==CanApp.getCanBusType()){
				try{
					readPanalPosition(pData);
				}catch (Exception e){
					Log.i(TAG,"read position err "+e.getMessage());
				}
			}
			*/
			break;
		case 0x7D:
			readVehicleInfo(pData);
			readAHDInfo(pData);
			break;
		case 0x41:
//			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_17_Alpharo){
//				readAHDInfo(pData);
//			}
			break;
		}
		return false;
	}

	private void readAHDInfo(byte[] pData) {
		if (Util.getData(pData[2],0,7) == 0xf1) {
			if (Util.getData(pData[3],0,7) == 0 && Util.getTopActivityName(CanApp.GetInstance().getApplicationContext()).equals("com.auto.hcamera.VideoInActivity")){
				PerformSWCKey(K_BACK);
			} else if (Util.getData(pData[3],0,7) == 1 && !Util.getTopActivityName(CanApp.GetInstance().getApplicationContext()).equals("com.auto.hcamera.VideoInActivity")) {
				PerformSWCKey(OpandoraKeyIndex.KEY_UICC_AUX);
			}
		}else if (Util.getData(pData[2],0,7) == 0xf0){
			item_0xC603.setItemIndex(Util.getData(pData[4],0,7));
			if (Util.getData(pData[5],0,7) == 1) {
				item_0xC605.setItemIndex(0);
			} else if (Util.getData(pData[5],0,7) == 2) {
				item_0xC605.setItemIndex(1);
			}
			if (Util.getData(pData[6],0,7) == 6) {
				item_0xC606.setItemIndex(0);
			} else if (Util.getData(pData[6],0,7) == 7) {
				item_0xC606.setItemIndex(1);
			}
			if (Util.getData(pData[7],7) == 1) {
				item_0xC607.setShowValue("-"+(256-(pData[7]&0xff)));
			}else {
				item_0xC607.setShowValue("+"+(pData[7]&0xff));
			}
			mSharedPreferencesUtil.put("raise_honda_ahd_horizontal", item_0xC607.getShowValue());
			if (Util.getData(pData[8],7) == 1) {
				item_0xC608.setShowValue("-"+(256-(pData[8]&0xff)));
			}else {
				item_0xC608.setShowValue("+"+(pData[8]&0xff));
			}
			mSharedPreferencesUtil.put("raise_honda_ahd_vertical", item_0xC608.getShowValue());
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, pData[0]);

		}
	}

	//附件协议的车门与转角
	private void readVehicleInfo(byte[] pData){
		if(pData[2] == 0x05){
			//车门
			readDoorInfo0x7D(pData);
		}
		if(pData[2] == 0x08){
			//转角
			readAngleInfo0x7D(pData);
		}
	}

	private int old_door_data_0x7d;
	private void readDoorInfo0x7D(byte[] pData){
		mDoorView.mFront = Util.getData(pData[3], 2);
		mDoorView.mRear = Util.getData(pData[3], 3);
		mDoorView.mRearLeft = Util.getData(pData[3], 4);
		mDoorView.mRearRight = Util.getData(pData[3], 5);
		mDoorView.mFrontLeft = Util.getData(pData[3], 6);
		mDoorView.mFrontRight = Util.getData(pData[3], 7);

		int nIsHasOneOpen =
				mDoorView.mFront + mDoorView.mRear
						+ mDoorView.mFrontLeft + mDoorView.mFrontRight
						+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		} else {
			if (old_door_data_0x7d != Util.getData(pData[3], 2,7)) {
				mDoorView.RefreshWithoutTimeout();
			}
		}
		old_door_data_0x7d = Util.getData(pData[3], 2, 7);
	}

	private void readAngleInfo0x7D(byte[] pData){
		int direction;
		int eps = Util.get2byteToInt(pData[4], pData[3]);
		if(Util.getData(pData[4],7) == 0){
			direction = -1;
			eps = eps/10;
		}else{
			direction = 1;
			eps = (65536 - eps)/10;
		}
		if(eps > 54){
			eps = 54;
		}
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
	}

	boolean release_click=true;
	int status=-1;
	public final int ORI_UP=1;
	public final int ORI_DOWN=2;
	public final int ORI_LEFT=3;
	public final int ORI_RIGHT=4;
	/*
	private void readPanalPosition(byte[] pData) {
		if(mInputController==null){
			mInputController=new InputController();
			mInputController.setHaveTouchPad(true);
		}
		switch(pData[2]){
			case 0x00:
					switch (status){
						case ORI_UP:
							mInputController.sendTouchEventMove(0,-10);
							break;
						case ORI_DOWN:
							mInputController.sendTouchEventMove(0,10);
							break;
						case ORI_LEFT:
							mInputController.sendTouchEventMove(-10,0);
							break;
						case ORI_RIGHT:
							mInputController.sendTouchEventMove(10,0);
							break;
					}
				break;
			case 0x01:
				status=ORI_UP;
				break;
			case 0x02:
				status=ORI_DOWN;
				break;
			case 0x03:
				status=ORI_LEFT;
				break;
			case 0x04:
				status=ORI_RIGHT;
				break;
			case 0x05:
				status=-1;
				mInputController.sendTouchEventDown();
				mInputController.sendTouchEventUp();
				break;
		} 

	}
*/
	ICarInfoItem item_water_temp = new CarInfoItem();
	ICarInfoItem item_direction = new CarInfoItem();
	ICarInfoItem item_angle = new CarInfoItem();
	ICarInfoItem item_direction_hor = new CarInfoItem();
	ICarInfoItem item_angle_hor=new CarInfoItem();//左右倾斜角度
	ICarInfoItem item_intensity=new CarInfoItem();//油门踏板力度
	ICarInfoItem item_accelerator_pedal=new CarInfoItem();//油门踏板
	ICarInfoItem item_front_axle_differential_lock=new CarInfoItem();//车头前桥差速锁
	ICarInfoItem item_central_differential_lock=new CarInfoItem();//车身中央差速锁
	ICarInfoItem item_Rear_axle_differential_lock=new CarInfoItem();//车尾后桥差速锁
	ICarInfoItem item_Four_wheel_drive_mode=new CarInfoItem();//四驱模式
	ICarInfoItem item_driver_mode=new CarInfoItem();//驾驶模式
	ICarInfoItem item_Multi_road_off_road_mode =new CarInfoItem();//多路况越野模式
	private void readCarMsg(byte[] pData, int size){
		if (myCarInfoList == null) {
			myCarInfoList = new ArrayList<ICarInfoItem>();
		}
		if (CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_TOYOTA_23_YarisCross){
			item_water_temp.setTitle(getStr(R.string.bnr_zotye_water_temperature));
			int tempValue = (pData[3] & 0xff) - 40;
			item_water_temp.setValue(tempValue + getStr(R.string.Centigrade));
			if(!myCarInfoList.contains(item_water_temp)){
				myCarInfoList.add(item_water_temp);
			}
		}
		if (CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_TOYOTA_23_YarisCross||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_TOYOTA_24_Prado){
			item_direction.setTitle(getStr(R.string.vehicle_pitch));
			int directionValue = Util.getData(pData[4],7);
			if(directionValue == 1) {
				item_direction.setValue(getStr(R.string.baic_overlook_view));
			}else {
				item_direction.setValue(getStr(R.string.str_look_up));
			}
			if(!myCarInfoList.contains(item_direction)){
				myCarInfoList.add(item_direction);
			}

			item_angle.setTitle(getStr(R.string.Angle));
			int angleValue = Util.getData(pData[4],0,6);
			item_angle.setValue(angleValue + getStr(R.string.Degree));
			if(!myCarInfoList.contains(item_angle)){
				myCarInfoList.add(item_angle);
			}
		}
		if (CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_TOYOTA_24_Prado){
			//车辆左右倾斜
			//角度
			item_direction_hor.setTitle(getStr(R.string.vehicle_tilts_lr));
			int hor_directionValue=Util.getData(pData[5],7);
			if(hor_directionValue == 1) {
				item_direction_hor.setValue(getStr(R.string.tilts_l));
			}else {
				item_direction_hor.setValue(getStr(R.string.tilts_r));
			}
			if(!myCarInfoList.contains(item_direction_hor)){
				myCarInfoList.add(item_direction_hor);
			}
			item_angle_hor.setTitle(getStr(R.string.Angle));
			int hor_angleValue = Util.getData(pData[5],0,6);
			item_angle_hor.setValue(hor_angleValue + getStr(R.string.Degree));
			if(!myCarInfoList.contains(item_angle_hor)){
				myCarInfoList.add(item_angle_hor);
			}

			//刹车踏板力度
			item_intensity.setTitle(getStr(R.string.brake_pedal_force));
			int forceValue=(pData[6]& 0xff);
			item_intensity.setValue(forceValue+"%");
			if(!myCarInfoList.contains(item_intensity)){
				myCarInfoList.add(item_intensity);
			}
			//油门踏板
			item_accelerator_pedal.setTitle(getStr(R.string.accelerator_pedal));
			int acc_forceValue=(pData[7]& 0xff);
			item_accelerator_pedal.setValue(acc_forceValue+"%");
			if(!myCarInfoList.contains(item_accelerator_pedal)){
				myCarInfoList.add(item_accelerator_pedal);
			}
			//车头前桥差速锁
			item_front_axle_differential_lock.setTitle(getStr(R.string.Front_axle_differential_lock));
			int front_lock_value=Util.getData(pData[8],7);
			if (front_lock_value==1){
				item_front_axle_differential_lock.setValue(getStr(R.string.open));
			}else {
				item_front_axle_differential_lock.setValue(getStr(R.string.close));
			}
			if(!myCarInfoList.contains(item_front_axle_differential_lock)){
				myCarInfoList.add(item_front_axle_differential_lock);
			}
			//车身中央差速锁
			item_central_differential_lock.setTitle(getStr(R.string.Central_differential_lock));
			int central_lock_value=Util.getData(pData[8],6);
			if (central_lock_value==1){
				item_central_differential_lock.setValue(getStr(R.string.open));
			}else {
				item_central_differential_lock.setValue(getStr(R.string.close));
			}
			if(!myCarInfoList.contains(item_central_differential_lock)){
				myCarInfoList.add(item_central_differential_lock);
			}
			//车尾后桥差速锁
			item_Rear_axle_differential_lock.setTitle(getStr(R.string.Rear_axle_differential_lock));
			int Rear_lock_value=Util.getData(pData[8],5);
			if (Rear_lock_value==1){
				item_Rear_axle_differential_lock.setValue(getStr(R.string.open));
			}else {
				item_Rear_axle_differential_lock.setValue(getStr(R.string.close));
			}
			if(!myCarInfoList.contains(item_Rear_axle_differential_lock)){
				myCarInfoList.add(item_Rear_axle_differential_lock);
			}
			//四驱模式
			item_Four_wheel_drive_mode.setTitle(getStr(R.string.Four_wheel_drive_mode));
			int four_wheel_mode_value=Util.getData(pData[8],0,2);
			if (four_wheel_mode_value==02){
				item_Four_wheel_drive_mode.setValue(getStr(R.string.high_four_wheel_drive_mode));
			}else {
				item_Four_wheel_drive_mode.setValue(getStr(R.string.low_four_wheel_drive_mode));
			}
			if(!myCarInfoList.contains(item_Four_wheel_drive_mode)){
				myCarInfoList.add(item_Four_wheel_drive_mode);
			}
			//mode driver
			item_driver_mode.setTitle(getStr(R.string.rzc_drive_mode));
			int drive_mode_value=Util.getData(pData[9],4,7);
			switch (drive_mode_value){
				case 01:
					item_driver_mode.setValue(getStr(R.string.ECOMode));
					break;
				case 02:
					item_driver_mode.setValue(getStr(R.string.NormalMode));
					break;
				case 03:
					item_driver_mode.setValue(getStr(R.string.SportMode));
					break;
				default:
			}
			if(!myCarInfoList.contains(item_driver_mode)){
				myCarInfoList.add(item_driver_mode);
			}

			//多路况越野模式
			item_Multi_road_off_road_mode.setTitle(getStr(R.string.Multi_road_off_road_mode));
			int off_road_value=Util.getData(pData[9],0,3);
			switch (off_road_value){
				case 01:
					item_Multi_road_off_road_mode.setValue(getStr(R.string.off_road_mode_Mud_ground_mode));
					break;
				case 02:
					item_Multi_road_off_road_mode.setValue(getStr(R.string.off_road_mode_auto_mode));
					break;
				case 03:
					item_Multi_road_off_road_mode.setValue(getStr(R.string.off_road_mode_Mud_mode));
					break;
				case 04:
					item_Multi_road_off_road_mode.setValue(getStr(R.string.off_road_mode_desert_mode));
					break;
				case 05:
					item_Multi_road_off_road_mode.setValue(getStr(R.string.off_road_mode_deep_snow_mode));
					break;
				default:
			}
			if(!myCarInfoList.contains(item_Multi_road_off_road_mode)){
				myCarInfoList.add(item_Multi_road_off_road_mode);
			}
		}

		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 0);
	}

	private void ReadSettingInfo(byte[] pData, int size) {
		if (pData[0] == 0x26) {
			item_Auto_Lock_By_Speed.setItemIndex(Util.getData(pData[3], 7));
			item_Auto_Lock_By_Shift_FromP.setItemIndex(Util
					.getData(pData[3], 6));
			item_Auto_Unlock_By_Shift_ToP.setItemIndex(Util
					.getData(pData[3], 5));
			item_Remote_2Press_Unlock.setItemIndex(Util.getData(pData[3], 4));
			item_DayTime_Running_light.setItemIndex(Util.getData(pData[2], 7));
			item_Lock_Unlock_Feedback_Tone.setItemIndex(Util.getData(pData[3],
					0, 2));
			item_HeadLamps_On_Sensitivity.setItemIndex(Util.getData(pData[2],
					4, 6));
			item_HeadLamps_Auto_Off_Timer.setItemIndex(Util.getData(pData[2],
					0, 1));
			item_Inside_Light_Off_Time.setItemIndex(Util
					.getData(pData[2], 2, 3));
			item_Key_2Press_Unlock.setItemIndex(Util.getData(pData[4], 7));
			item_Driver_Side_Door_Open_Unlock.setItemIndex(Util.getData(
					pData[4], 6));
			item_Smart_Door_Unlock.setItemIndex(Util.getData(pData[4], 5));
			item_SmartLock_OneKeyStart.setItemIndex(Util.getData(pData[4], 4));
			item_Lock_Unlock_Light_Feedback.setItemIndex(Util.getData(pData[4],
					3));
			item_AirWithAutoKey.setItemIndex(Util.getData(pData[5], 7));
			item_RecycleWithAutoKey.setItemIndex(Util.getData(pData[5], 6));
			item_AutoRelockTimer.setItemIndex(Util.getData(pData[5], 0, 1));
			item_CameraSetting.setItemIndex(Util.getData(pData[5], 2, 3));
			item_ElectricityDoor.setItemIndex(Util.getData(pData[4], 0, 2));
			item_0x8333.setItemIndex(Util.getData(pData[5],5));
			item_0x8370.setItemIndex(Util.getData(pData[5],4));
		}
		if (pData[0] == 0x50) {
			item_0x833d.setItemIndex(Util.getData(pData[2],4));
			item_Convenient_Service.setItemIndex(Util.getData(pData[2], 2, 3));
			item_Exterior_Light_Off_Time.setItemIndex(Util.getData(pData[2], 0,
					1));
			if(pData[3] <= 0x1B) {
				item_CarLanguage.setItemIndex(pData[3]);
			}
//			if (Util.get1byteToShort(pData[1])==4){
			try {
				item_0x3A.setItemIndex(Util.get1byteToShort(pData[4]));
				item_0x3B.setItemIndex(Util.get1byteToShort(pData[5]));
				item_0x3C.setItemIndex(Util.getData(pData[6],0,3));
			}catch (Exception e){
				e.printStackTrace();
			}

//			}
		}
		if (pData[0] == 0x52) {
			// item_ScreenOilUnit.setItemIndex(Util.getData(pData[3], 7));
			item_RadarFrontDistance.setItemIndex(Util.getData(pData[2], 7));
			item_0x8330.setItemIndex(Util.getData(pData[2], 4,6));
			if(Util.getData(pData[4],4,7) >0 ) {
				item_SmokeSensitivity.setItemIndex(Util.getData(pData[4], 4, 7) - 1);
			}
			item_ScreenColor.setItemIndex(Util.getData(pData[4], 0, 2));

			if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_LEXUS_17NX200) {
				item_steering_stem.setItemIndex(Util.getData(pData[3], 4, 6));
				item_touch_panel_feedback.setItemIndex(Util.getData(pData[3], 0, 3));
				int left_seat_temp_value=Util.getData(pData[5],4,7);
				int right_seat_temp_value=Util.getData(pData[5],0,3);
				if(left_seat_temp_value>=0x03&&left_seat_temp_value<=0x07) {
					item_left_front_seat_temp_auto.setItemIndex(left_seat_temp_value-3);
				}
				if(right_seat_temp_value>=0x03&&right_seat_temp_value<=0x07) {
					item_right_front_seat_temp_auto.setItemIndex(right_seat_temp_value-3);
				}
			}
			//可能长度会越界
			try {
				item_0x8327.setItemIndex(Util.getData(pData[6],4));
				item_0x8328.setItemIndex(Util.getData(pData[6],0,1));
				item_0x8329.setItemIndex(Util.getData(pData[6],2,3));
				item_0x34.setItemIndex(Util.getData(pData[7],5,7)-1);
				item_0x35.setItemIndex(Util.getData(pData[7],2,4)-1);
				item_0x36.setItemIndex(Util.getData(pData[8],6,7)-1);
				item_0x37.setItemIndex(Util.getData(pData[8],4,5)-1);
			}catch (Exception e){
				Log.e(TAG,e.getMessage());
			}
		}

		// TODO Auto-generated method stub

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	private void ReadEQValueInfo(byte[] pData, int size) {
		if (mCanbusData.m_bFad != (byte) Util.getData(pData[2], 4, 7)) {
			mCanbusData.m_bFad = (byte) Util.getData(pData[2], 4, 7);
		}

		if (mCanbusData.m_bBal != (byte) Util.getData(pData[2], 0, 3)) {
			mCanbusData.m_bBal = (byte) Util.getData(pData[2], 0, 3);
		}

		if (mCanbusData.m_bBass != (byte) Util.getData(pData[3], 4, 7)) {
			mCanbusData.m_bBass = (byte) Util.getData(pData[3], 4, 7);
		}

		if (mCanbusData.m_bTre != (byte) Util.getData(pData[3], 0, 3)) {
			mCanbusData.m_bTre = (byte) Util.getData(pData[3], 0, 3);
		}

		if (mCanbusData.m_bMid != (byte) Util.getData(pData[4], 4, 7)) {
			mCanbusData.m_bMid = (byte) Util.getData(pData[4], 4, 7);
		}

		if (mCanbusData.m_bAsl != (byte) Util.getData(pData[4], 0, 3)) {
			mCanbusData.m_bAsl = (byte) Util.getData(pData[4], 0, 3);
		}

		if (mCanbusData.m_bCurrVol != pData[5]) {
			mCanbusData.m_bCurrVol = pData[5];
		}

		if (mCanbusData.m_bSoundSwitch != (byte) Util.getData(pData[6], 0, 0)) {
			mCanbusData.m_bSoundSwitch = (byte) Util.getData(pData[6], 0, 0);
		}

		mCanbusData.setRefreshType(CanBaseData.CanEQType);
		NotifyUI(mCanbusData, pData[0]);
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void Read360Info(byte[] pData, int size) {
	}

	@Override
	public void goToOffset(int counter, int keyCode) {
		for (int i = 0; i < counter; i++) {
			PerformSWCKey(keyCode);
		}
	}

	// 车门数据有变化才刷新
	int old_door_data;

	private void ReadDoorInfo(byte[] pData, int size) {
		mCanbusData.m_bIG = (byte) Util.getData(pData[3], 1, 1);
		mDoorView.mRear = Util.getData(pData[2], 3, 3);
		mDoorView.mRearLeft = Util.getData(pData[2], 4, 4);
		mDoorView.mRearRight = Util.getData(pData[2], 5, 5);
		mDoorView.mFrontLeft = Util.getData(pData[2], 6, 6);
		mDoorView.mFrontRight = Util.getData(pData[2], 7, 7);
		mDoorView.mFront = Util.getData(pData[3], 7, 7);

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		} else {
			if (old_door_data != (Util.getData(pData[2], 2, 7) + 256 *  Util.getData(pData[3], 7, 7))  ) {
				mDoorView.RefreshWithoutTimeout();
			}
		}
		old_door_data = (Util.getData(pData[2], 2, 7) + 256 *  Util.getData(pData[3], 7, 7));
	}

	private void ReadTPMSInfo(byte[] pData, int size) {
		mCanbusData.m_unit_ppa = (byte) Util.getData(pData[2], 0, 1);
		mCanbusData.m_display_mode = (byte) Util.getData(pData[2], 2, 2);
		mCanbusData.m_sp_show = (byte) Util.getData(pData[2], 5, 5);
		mCanbusData.m_warn_flag = (byte) Util.getData(pData[2], 6, 6);
		mCanbusData.m_tpms_have = (byte) Util.getData(pData[2], 7, 7);

		mCanbusData.m_fl_ppa = (int) (Util.get1byteToShort(pData[3]));
		mCanbusData.m_fr_ppa = (int) (Util.get1byteToShort(pData[4]));
		mCanbusData.m_rl_ppa = (int) (Util.get1byteToShort(pData[5]));
		mCanbusData.m_rr_ppa = (int) (Util.get1byteToShort(pData[6]));
		mCanbusData.m_sp_ppa = (int) (Util.get1byteToShort(pData[7]));

		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		NotifyUI(mCanbusData, 0);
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

			if(pData.length >= 10){
				if (myCarInfoList == null) {
					myCarInfoList = new ArrayList<ICarInfoItem>();
				}
				item_mile.setTitle(getStr(R.string.mileage));
				if( (pData[8] & 0xff) == 0x01) {
					item_mile.setValue(Util.get2byteToInt(pData[9],pData[10]) + " MILE");
				}else if( (pData[8] & 0xff) == 0x02){
					item_mile.setValue(Util.get2byteToInt(pData[9],pData[10]) + " KM");
				}else {
					item_mile.setValue(Util.get2byteToInt(pData[9],pData[10]) +  "");
				}
				if(!myCarInfoList.contains(item_mile)) {
					myCarInfoList.add(item_mile);
				}
				mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
				NotifyUI(mCanbusData, pData[0]);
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
				item_ScreenOilUnit.setItemIndex(pData[2]);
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
			Menu[3][0] = R.drawable.can_power_n;
		} else {
			Menu[3][0] = 0;
		}
		mCanbusData.mBattery = Util.getData(pData[2], 0, 3);
		mCanbusData.mMotorToBattery = Util.getData(pData[3], 0);
		mCanbusData.mMotorToWheel = Util.getData(pData[3], 1);
		mCanbusData.mEngineToMotor = Util.getData(pData[3], 2);
		mCanbusData.mEngineToWheel = Util.getData(pData[3], 3);
		mCanbusData.mBatteryToMotor = Util.getData(pData[3], 4);
		mCanbusData.mWheelToMotor = Util.getData(pData[3], 5);
		mCanbusData.setRefreshType(CanBaseData.CanRefreshMainIcon);
		NotifyUI(mCanbusData, pData[0]);
	}

	private void ReadRadarInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub

		if (pData[0] == 0x1E) {
			mRadarVedioView.mRearLeft = getRadarLevel(pData[2], 5);
			mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3], 5);
			mRadarVedioView.mRearMidRight = getRadarLevel(pData[4], 5);
			mRadarVedioView.mRearRight = getRadarLevel(pData[5], 5);
			mFrontRadarView.mRearLeft = getRadarLevel(pData[2], 5);
			mFrontRadarView.mRearMidLeft = getRadarLevel(pData[3], 5);
			mFrontRadarView.mRearMidRight = getRadarLevel(pData[4], 5);
			mFrontRadarView.mRearRight = getRadarLevel(pData[5], 5);
			if (Util.getData(pData[6], 0, 2) >= 1
					&& Util.getData(pData[6], 0, 2) <= 5) {
				item_RadarVolume.setItemIndex(Util.getData(pData[6], 0, 2) - 1);
			}
			item_RadarDisplay.setItemIndex(Util.getData(pData[6], 7, 7));
			item_RadarDistance.setItemIndex(Util.getData(pData[6], 6, 6));
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, pData[0]);
		}
		if (pData[0] == 0x1D) {
			mRadarVedioView.mFrontLeft = getRadarLevel(pData[2], 5);
			mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3], 5);
			mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4], 5);
			mRadarVedioView.mFrontRight = getRadarLevel(pData[5], 5);
			mFrontRadarView.mFrontLeft = getRadarLevel(pData[2], 5);
			mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[3], 5);
			mFrontRadarView.mFrontMidRight = getRadarLevel(pData[4], 5);
			mFrontRadarView.mFrontRight = getRadarLevel(pData[5], 5);
		}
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
			} else if (radarData >= 2 && radarData <= 6) {
				level_temp = 6;
			} else if (radarData >= 7 && radarData <= 11) {
				level_temp = 5;
			} else if (radarData >= 12 && radarData <= 16) {
				level_temp = 4;
			} else if (radarData >= 17 && radarData <= 21) {
				level_temp = 3;
			} else if (radarData >= 22 && radarData <= 26) {
				level_temp = 2;
			} else if (radarData >= 27 && radarData <= 31) {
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
		byte[] data = new byte[size];
		for (int i = 0; i < size - 2; i++) {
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
		NotifyUI(mCanbusData, pData[0]);
	}

	/**
	 * @param pData
	 * @param size
	 */
	float old_outdoor_data = 0;
	int temp_unit = 0;
	float step = 0.5f;

	private void ReadAirInfo(byte[] pData, int size) {
		air_obj.airPower(Util.getData(pData[2], 7, 7));
		air_obj.AC(Util.getData(pData[2], 6, 6));
		if (Util.getData(pData[2], 5, 5) == 0) {
			air_obj.cycleMode(2);
		} else if (Util.getData(pData[2], 5, 5) == 1) {
			air_obj.cycleMode(1);
		}

		if (Util.getData(pData[6], 5, 5) == 1) {
			air_obj.cycleMode(3);
		}

		air_obj.BigAuto(Util.getData(pData[2], 4, 4));
		air_obj.autoMode(Util.getData(pData[2], 4, 4));
//		air_obj.SmallAuto(Util.getData(pData[2], 3, 3));
		air_obj.dual(Util.getData(pData[2], 2, 2));
		air_obj.maxFront(Util.getData(pData[2], 1, 1));
		air_obj.rear(Util.getData(pData[2],0));

		air_obj.windMode(dealWindMode(Util.getData(pData[3], 5, 7)));
		air_obj.windLevel(Util.getData(pData[3], 0, 3));


		air_obj.rearDisFog(Util.getData(pData[6], 6, 6));
		air_obj.frontDisFog(Util.getData(pData[6], 7, 7));
		air_obj.setEcon(Util.getData(pData[6], 4, 4));
		if(Util.getData(pData[6],3) == 1){
			air_obj.ACMax(2);
		}else {
			air_obj.ACMax(0);
		}


		// air_obj.setHeatSteer(Util.getData(pData[6], 3, 3));
		if (1 == Util.getData(pData[6], 3, 3)) {
			air_obj.ACMax(2);
		} else {
			air_obj.ACMax(0);
		}
		air_obj.setManual(Util.getData(pData[6], 1, 1));
		air_obj.rear(Util.getData(pData[6], 2));

		temp_unit = Util.getData(pData[6], 0, 0); // 0 摄氏度 1 华氏度
		step = 0.5f;

		air_obj_rear.airPower(Util.getData(pData[9],7));
		air_obj_rear.windMode(Util.getData(pData[9],5,6));
		air_obj_rear.autoMode(Util.getData(pData[9],4));
		air_obj_rear.windLevel(Util.getData(pData[9],0,3));

		if(item_driver_position != null && item_driver_position.getItemIndex() == 0){
			if (temp_unit == 0) {
				if ((pData[4] & 0xFF) == 0x00) {
					air_obj.setLeftTemp("LOW");
				} else if ((pData[4] & 0xFF) == 0x1F) {
					air_obj.setLeftTemp("HI");
				} else {
					float leftTemp = 0;
					if (Util.get1byteToShort(pData[4]) == 0x20
							|| Util.get1byteToShort(pData[4]) == 0x21
							|| Util.get1byteToShort(pData[4]) == 0x22
							|| Util.get1byteToShort(pData[4]) == 0x23) {
						leftTemp = Util.get1byteToShort(pData[4]) * step;
					}else if(Util.get1byteToShort(pData[4]) == 0x24){
						leftTemp = 15.0f;
					}else if(Util.get1byteToShort(pData[4]) == 0x25){
						leftTemp = 15.5f;
					} else if(Util.get1byteToShort(pData[4]) >= 0x01 && Util.get1byteToShort(pData[4]) <= 0x1D){
						leftTemp = (float) (17.5 + Util.get1byteToShort(pData[4])
								* step);
					}
					air_obj.setLeftTemp("" + leftTemp + "℃");
				}
			} else {
				if ((pData[4] & 0xFF) == 0x00) {
					air_obj.setLeftTemp("LOW");
				} else if ((pData[4] & 0xFF) == 0xFF) {
					air_obj.setLeftTemp("HI");
				} else {
					float temp = Util.get1byteToShort(pData[4]);
					air_obj.setLeftTemp("" + temp + "℉");
				}
			}

			if (temp_unit == 0) {
				if ((pData[5] & 0xFF) == 0x00) {
					air_obj.setRightTemp("LOW");
				} else if ((pData[5] & 0xFF) == 0x1F) {
					air_obj.setRightTemp("HI");
				} else {
					float temp = 0;
					if (Util.get1byteToShort(pData[5]) == 0x20
							|| Util.get1byteToShort(pData[5]) == 0x21
							|| Util.get1byteToShort(pData[5]) == 0x22
							|| Util.get1byteToShort(pData[5]) == 0x23) {
						temp = Util.get1byteToShort(pData[5]) * step;
					}else if(Util.get1byteToShort(pData[5]) == 0x24){
						temp = 15.0f;
					}else if(Util.get1byteToShort(pData[5]) == 0x25){
						temp = 15.5f;
					} else if(Util.get1byteToShort(pData[5]) >= 0x01 && Util.get1byteToShort(pData[5]) <= 0x1D){
						temp = (float) (17.5 + Util.get1byteToShort(pData[5])
								* step);
					}
					air_obj.setRightTemp("" + temp + "℃");
				}
			} else {
				if ((pData[5] & 0xFF) == 0x00) {
					air_obj.setRightTemp("LOW");
				} else if ((pData[5] & 0xFF) == 0xFF) {
					air_obj.setRightTemp("HI");
				} else {
					float temp = Util.get1byteToShort(pData[5]);
					air_obj.setRightTemp("" + temp + "℉");
				}
			}
		}else {
			if (temp_unit == 0) {
				if ((pData[4] & 0xFF) == 0x00) {
					air_obj.setRightTemp("LOW");
				} else if ((pData[4] & 0xFF) == 0x1F) {
					air_obj.setRightTemp("HI");
				} else {
					float leftTemp = 0;
					if (Util.get1byteToShort(pData[4]) == 0x20
							|| Util.get1byteToShort(pData[4]) == 0x21
							|| Util.get1byteToShort(pData[4]) == 0x22
							|| Util.get1byteToShort(pData[4]) == 0x23) {
						leftTemp = Util.get1byteToShort(pData[4]) * step;
					}else if(Util.get1byteToShort(pData[4]) == 0x24){
						leftTemp = 15.0f;
					}else if(Util.get1byteToShort(pData[4]) == 0x25){
						leftTemp = 15.5f;
					} else if(Util.get1byteToShort(pData[4]) >= 0x01 && Util.get1byteToShort(pData[4]) <= 0x1D){
						leftTemp = (float) (17.5 + Util.get1byteToShort(pData[4])
								* step);
					}
					air_obj.setRightTemp("" + leftTemp + "℃");
				}
			} else {
				if ((pData[4] & 0xFF) == 0x00) {
					air_obj.setRightTemp("LOW");
				} else if ((pData[4] & 0xFF) == 0xFF) {
					air_obj.setRightTemp("HI");
				} else {
					float temp = Util.get1byteToShort(pData[4]);
					air_obj.setRightTemp("" + temp + "℉");
				}
			}

			if (temp_unit == 0) {
				if ((pData[5] & 0xFF) == 0x00) {
					air_obj.setLeftTemp("LOW");
				} else if ((pData[5] & 0xFF) == 0x1F) {
					air_obj.setLeftTemp("HI");
				} else {
					float temp = 0;
					if (Util.get1byteToShort(pData[5]) == 0x20
							|| Util.get1byteToShort(pData[5]) == 0x21
							|| Util.get1byteToShort(pData[5]) == 0x22
							|| Util.get1byteToShort(pData[5]) == 0x23) {
						temp = Util.get1byteToShort(pData[5]) * step;
					}else if(Util.get1byteToShort(pData[5]) == 0x24){
						temp = 15.0f;
					}else if(Util.get1byteToShort(pData[5]) == 0x25){
						temp = 15.5f;
					} else if(Util.get1byteToShort(pData[5]) >= 0x01 && Util.get1byteToShort(pData[5]) <= 0x1D){
						temp = (float) (17.5 + Util.get1byteToShort(pData[5])
								* step);
					}
					air_obj.setLeftTemp("" + temp + "℃");
				}
			} else {
				if ((pData[5] & 0xFF) == 0x00) {
					air_obj.setLeftTemp("LOW");
				} else if ((pData[5] & 0xFF) == 0xFF) {
					air_obj.setLeftTemp("HI");
				} else {
					float temp = Util.get1byteToShort(pData[5]);
					air_obj.setLeftTemp("" + temp + "℉");
				}
			}
		}

		// int leftChairHeat = Util.getData(pData[10], 0, 3);
		// if (0 == leftChairHeat) {
		// air_obj.leftChairHeat(0);
		// } else if (4 <= leftChairHeat && 6 >= leftChairHeat) {
		// air_obj.leftChairHeat(leftChairHeat - 3);
		// }
		// if (1 <= leftChairHeat && 3 >= leftChairHeat) {
		// air_obj.leftChairWind(leftChairHeat);
		// }
		//
		// int rightChairHeat = Util.getData(pData[10], 4, 7);
		// if (0 == rightChairHeat) {
		// air_obj.rightChairHeat(0);
		// } else if (4 <= rightChairHeat && 6 >= rightChairHeat) {
		// air_obj.rightChairHeat(rightChairHeat - 3);
		// }
		// if (1 <= rightChairHeat && 3 >= rightChairHeat) {
		// air_obj.rightChairWind(leftChairHeat);
		// }
		if(pData[1]>=6) {
			float outdoorTemp = Util.get1byteToShort(pData[7]) * step - 40;
			float outdoorData = Util.get1byteToShort(pData[7]) * step - 40;

			if (outdoorData != old_outdoor_data) {
				if (temp_unit == 0) {
					mCanbusData.outdoortemp = outdoorTemp
							+ mServiceContext.getString(R.string.Centigrade);
				} else if (temp_unit == 1) {
					mCanbusData.outdoortemp = String.format("%.1f",(((float) outdoorTemp) * 1.8f + 32))
							+ mServiceContext.getString(R.string.Fahrenheit);
				}
				if (Util.get1byteToShort(pData[7]) == 0xFF) {
					mCanbusData.outdoortemp = null;
				}
				mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
				NotifyUI(mCanbusData, pData[0]);
				old_outdoor_data = outdoorData;
				return;
			}
		}

		if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)
				&& CanApp.air_show ) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
	}

	private int getRearWindMode(int data){
		switch (data){
			case 1:
				return MyContants.WM_DOWN;
			case 2:
				return MyContants.WM_PARALLEL;
			case 3:
				return MyContants.WM_PARALLEL_DOWN;
		}
		return MyContants.WM_NULL;
	}

	boolean leftChairHeatSubFlag = false;
	boolean rightChairHeatSubFlag = false;
	int old_rear_data = 0;
	private void ReadAirInfo2(byte[] pData, int size){

		air_obj.leftChairHeat(Util.getData(pData[2], 4, 7));
		air_obj.rightChairHeat(Util.getData(pData[2], 0, 3));
        air_obj.setWindModeRight(dealWindMode(Util.getData(pData[3], 5, 7)));
		air_obj.windLevel(7);
		air_obj.windLevel(Util.getData(pData[3],0,3));
		air_obj.leftChairWind(Util.getData(pData[4], 4, 7));
		air_obj.rightChairWind(Util.getData(pData[4], 0, 3));
		air_obj.setNanoe(Util.getData(pData[5], 7));
		air_obj.setAutoSwing(Util.getData(pData[5], 6));
		air_obj.setFilter(Util.getData(pData[5], 5));
		air_obj.GlassFrontGlass(Util.getData(pData[5],4));
		air_obj.rear(Util.getData(pData[5],3));
		air_obj.setEcon(Util.getData(pData[5],2));
		//方向盘加热
		//可能长度越界
		try {
			air_obj_rear.leftChairHeat(Util.getData(pData[6],6,7));
			air_obj_rear.rightChairHeat(Util.getData(pData[6],4,5));
			air_obj_rear.leftChairWind(Util.getData(pData[6],2,3));
			air_obj_rear.rightChairWind(Util.getData(pData[6],0,1));
			air_obj.steerChairHeat(Util.getData(pData[7], 0, 2)==0?0:1);
		}catch (Exception e){
			Log.e(TAG,e.getMessage());
		}

		if(air_obj.getLeftChairHeat() == 4){
			leftChairHeatSubFlag = true;
		}else if(air_obj.getLeftChairHeat() == 0){
			leftChairHeatSubFlag = false;
		}

		if(air_obj.getRightChairHeat() == 4){
			rightChairHeatSubFlag = true;
		}else if(air_obj.getRightChairHeat() == 0){
			rightChairHeatSubFlag = false;
		}
		int rearData = Util.get1byteToShort(pData[6]);
		if (rearData != old_rear_data && CanApp.air_show){
			mAirView_rear.Refresh();
			mAirView.HideMsg();
			old_rear_data = rearData;
			return;
		}

		if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)
				&& CanApp.air_show) {
			mAirView.Refresh();
			mAirView_rear.HideMsg();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
	}
	
	private int dealWindMode(int data) {
		switch(data) {
		case 0x00:
			return MyContants.WM_NULL;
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

	private void ReadAirInfo_Rear(byte[] pData, int size) {
		if(pData[1]<8){
			return;
		}
		try{
			if( CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_LS430  || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_Prius_HOST){
				air_obj.setAirQuality(Util.getData(pData[12],7));
			}
			air_obj.setWindModeRight(dealWindMode(Util.getData(pData[11],2,3)));
			if(Util.getData(pData[11],4) == 1){
				air_obj.setWindModeRight(5);
				air_obj.windMode(5);
			}
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_21_SIENNA||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_24_Camry
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_24_Prado){
				if( Util.getData(pData[12],6) == 1) {
					air_obj.windMode(MyContants.WM_AUTO);
				}else {
					air_obj.windMode(dealWindMode(Util.getData(pData[3], 5, 7)));
				}
			}
			air_obj_rear.airPower(Util.getData(pData[9], 7));
			air_obj_rear.autoMode(Util.getData(pData[9], 4));
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_LS430
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_Prius_HOST){
				air_obj.windMode(dealWindMode(Util.getData(pData[9], 5, 6)));
			}else {
				air_obj_rear.windMode(dealWindMode(Util.getData(pData[9], 5, 6)));
			}


			if(Util.getData(pData[11],5,7) == 0){
				air_obj.setSoft(0);
			}else {
				air_obj.setSoft(1);
			}

			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_LS430
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_Prius_HOST){
				int leftWindMode = (Util.getData(pData[11],4) << 2) | Util.getData(pData[11],2,3);
				int rightWindMode = (Util.getData(pData[11],4) << 2) | Util.getData(pData[11],0,1);
				air_obj.windMode(getLS430WinMode(leftWindMode));
				air_obj.setWindModeRight(getLS430WinMode(rightWindMode));
			}
			air_obj.setFilter(Util.getData(pData[12],7));
			if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_TOYOTA_24_Camry||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_TOYOTA_24_Prado
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_TOYOTA_21_SIENNA){
				if(Util.getData(pData[12],6) == 1){
					air_obj.windMode(MyContants.WM_AUTO);
				}
			}

			if (CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_TOYOTA_24_Camry||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_TOYOTA_24_Prado
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_TOYOTA_21_SIENNA){
				//风速自动
				air_obj.SmallAuto(Util.getData(pData[13], 7));
			}


			air_obj_rear.windLevelMax(7);
			air_obj_rear.windLevel(Util.getData(pData[9], 0, 3));
			air_obj_rear.setFrontSeatBlower(Util.getData(pData[12],5));
			air_obj_rear.setManualStatus(Util.getData(pData[12],2,3));
			temp_unit = Util.getData(pData[6], 0, 0); // 0 摄氏度 1 华氏度
			step = 0.5f;

			if (temp_unit == 0) {
				if ((pData[8] & 0xFF) == 0x00) {
					air_obj_rear.setLeftTemp("LOW");
				} else if ((pData[8] & 0xFF) == 0x1F) {
					air_obj_rear.setLeftTemp("HI");
				} else {
					float leftTemp = 0;
					if (Util.get1byteToShort(pData[8]) >= 0x20) {
						leftTemp = (float) (Util.get1byteToShort(pData[8]) * step - 1.5);
					} else {
						leftTemp = (float) (17.5 + Util.get1byteToShort(pData[8])
								* step);
					}
					air_obj_rear.setLeftTemp("" + leftTemp + "℃");
				}
			} else {
				if ((pData[8] & 0xFF) == 0x00) {
					air_obj_rear.setLeftTemp("LOW");
				} else if ((pData[8] & 0xFF) == 0xFF) {
					air_obj_rear.setLeftTemp("HI");
				} else {

						float temp = Util.get1byteToShort(pData[8]) ;
						air_obj_rear.setLeftTemp("" + temp + "℉");
					}
			}

			if (temp_unit == 0) {
				if ((pData[10] & 0xFF) == 0x00) {
					air_obj_rear.setRightTemp("LOW");
				} else if ((pData[10] & 0xFF) == 0x1F) {
					air_obj_rear.setRightTemp("HI");
				} else {
					float temp = 0;
					if (Util.get1byteToShort(pData[10]) >= 0x20) {
						temp = (float) (Util.get1byteToShort(pData[10]) * step - 1.5);
					} else {
						temp = (float) (17.5 + Util.get1byteToShort(pData[10])
								* step);
					}
					air_obj_rear.setRightTemp("" + temp + "℃");
				}
			} else {
				if ((pData[10] & 0xFF) == 0x00) {
					air_obj_rear.setRightTemp("LOW");
				} else if ((pData[10] & 0xFF) == 0xFF) {
					air_obj_rear.setRightTemp("HI");
				} else {
						float temp = Util.get1byteToShort(pData[10]);
						air_obj_rear.setRightTemp("" + temp + "℉");
				}
			}

			air_obj_rear.AC(Util.getData(pData[12],3));

//			int oldrearData = Util.get3byteToInt(pData[8],pData[9],pData[10]);
			if ( CanApp.air_show) {
				mAirView_rear.Refresh();
				mAirView.HideMsg();
			}else if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() >= 0) && CanApp.air_show) {
				mAirView.Refresh();
				mAirView_rear.HideMsg();
			} else {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
			}

		}catch (Exception e){
			Log.i(TAG,"e xx "+e.getMessage());
		}


	}

	private int getLS430WinMode(int data){
		switch (data){
			case 1:
				return MyContants.WM_PARALLEL;
			case 2:
				return MyContants.WM_PARALLEL_DOWN;
			case 3:
				return MyContants.WM_DOWN;
			case 4:
			case 7:
				return MyContants.WM_UP_DOWN;
			case 5:
			case 6:
				return MyContants.WM_UP_PARALLEL_DOWN;
		}
		return MyContants.WM_NULL;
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
		case 0x83:
		case 0x14:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x04:
		case 0x84:
		case 0x13:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x07:
		case 0x88:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x08:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
			break;
		case 0x09:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x0A:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			break;
		case 0x0B:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
			break;
		case 0x86:// 上
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CW;
			break;
		case 0x85:// 下
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CCW;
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
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mbSWCLongPress = true;
		switch (mCurrentSWCKeyCode) {
		case OpandoraKeyIndex.KEY_VOL_ADD:// 
			PerformSWCKey(OpandoraKeyIndex.KEY_VOL_ADD,
					CallbackConstant.KeyStatus.KeyLongPress);
			break;
		case OpandoraKeyIndex.KEY_VOL_DEC:// 
			PerformSWCKey(OpandoraKeyIndex.KEY_VOL_DEC,
					CallbackConstant.KeyStatus.KeyLongPress);
			break;
		case OpandoraKeyIndex.KEY_SEEK_DOWN:// 
			PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_DOWN,
					CallbackConstant.KeyStatus.KeyLongPress);
			break;
		case OpandoraKeyIndex.KEY_SEEK_UP:// 
			PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_UP,
					CallbackConstant.KeyStatus.KeyLongPress);
			break;
		case OpandoraKeyIndex.KEY_MODE:// 
			PerformSWCKey(OpandoraKeyIndex.KEY_MUTE,
					CallbackConstant.KeyStatus.KeyLongPress);
			break;
		case OpandoraKeyIndex.KEY_POWER:// 
			PerformSWCKey(OpandoraKeyIndex.KEY_POWER,
					CallbackConstant.KeyStatus.KeyLongPress);
			break;
		case OpandoraKeyIndex.KEY_CALL_ON:// 长按为挂电话
			PerformSWCKey(OpandoraKeyIndex.KEY_CALL_OFF);
			break;
		default:
			break;
		}
	}

	@Override
	public String getStr(int str_id) {
		return CanApp.GetInstance().getApplicationContext().getResources()
				.getString(str_id);
	}

	/**
	 * 0到54 范围 -1 右 1 左 右视不显示轨迹
	 * 
	 * @param pData
	 */
	private void ReadAngleInfo(byte[] pData, int size) {
		/*
		if (mCanbusData.m_bHaveAVM == 0x01) {// 有全景不显示雷达 主机不区分，车主可以手动隐藏轨迹
			return;
		}
		*/


		char eps = 0;
		int direction;
		int data;
		data = Util.get2byteToInt(pData[3], pData[2]);
		if (pData[3] > 5) {
			direction = -1;// right
			data = 0xFFF - Util.get2byteToInt(pData[3], pData[2]);
		} else {
			direction = 1; // left
		}
		if (data >= 380) {
			data = 380;
		}
		eps = (char) (data / 7);
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, eps);
	}

	private void ReadMonitorKey(byte[] pData, int size) {
		int keyCode = 0;
		switch (pData[2]) {
			case 0x01:
				keyCode = OpandoraKeyIndex.KEY_CALL_ON;
				break;
			case 0x02:
				keyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				break;
			case 0x03:
				keyCode = 0;
				break;
			case 0x04:
				keyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				break;
			case 0x11://AM
				keyCode = OpandoraKeyIndex.KEY_BAND;
				break;
			case 0x12://FM
				keyCode = OpandoraKeyIndex.KEY_BAND;
				break;
			case 0x13://BT
				keyCode = OpandoraKeyIndex.KEY_UICC_A2DP;
				break;
			case 0x14://USB
				keyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x15://AUX
				keyCode = OpandoraKeyIndex.KEY_UICC_AUX;
				break;
			case 0x20://
				keyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
				break;
			default:
				break;
		}
		if (keyCode != 0) {
			PerformSWCKey(keyCode);
		}
	}

	private void ReadEQCTRLInfo(byte[] pData, int size) {
		mCanbusData.m_bRearPANode = (byte) Util.getData(pData[2], 1);
		mCanbusData.m_bHaveAVM = (byte) Util.getData(pData[2], 2);// 有无全景
		mCanbusData.m_bInAVM = (byte) Util.getData(pData[2], 3);// 是否切入全景
		mCanbusData.m_bAux = (byte) Util.getData(pData[2], 4);// 是否右视切入
		if (Util.getData(pData[2], 4) == 1) {
			handleRightVideo(true);
		}else {
			handleRightVideo(false);
		}
		
		if((AutoCanBusType.eCBT_RAISE_TOYOTA_PRADO == CanApp.getCanBusType()) 
		        || (AutoCanBusType.eCBT_RAISE_TOYOTA_PRADO_360 == CanApp.getCanBusType())
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_20RAV4==CanApp.getCanBusType()
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_21_SIENNA
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_H==CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_T==CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_22LUFANG == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_Veloz ==  CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_22_23_Voxy == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_23_Granvia == CanApp.getCanBusType()
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_24_Camry
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_23_VOXY == CanApp.getCanBusType()
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_LandCruiser
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_ML
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_P16
		        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_19AVALON
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_Alpharo35
		){
			if(mCanbusData.m_bInAVM==1  && !SystemInfo.getInstance().hasAVM() ){
				handle360Video(true);
			}else{
				handle360Video(false);
			}
		}
		mCanbusData.m_bPAPower = (byte) Util.getData(pData[2], 6);
		mSharedPreferencesUtil.put("raise_eq_power_flag", Util.getData(pData[2], 6));
		mCanbusData.m_bMute = (byte) Util.getData(pData[2], 7, 7);
		mCanbusData.setRefreshType(CanBaseData.CanEQType);
		NotifyUI(mCanbusData, pData[0]);

		//售后20220120 不根据全景标志位隐藏雷达，协议盒上报会有误，非360的也上报了360机型，导致雷达不显示，雷达隐藏与否由客户手动点击隐藏。
		/*
		if (mCanbusData.m_bHaveAVM == 0x01) {// 有全景不显示雷达
			if (mRadarVedioView != null) {
				mRadarVedioView.SetRadarDisplay(2, true);
			}
		} else {
			if (mRadarVedioView != null) {
				mRadarVedioView.SetRadarDisplay(0, true);
			}
		}*/

	}

	private void doCDInfo(byte[] pData, int size) {
		if (pData[0] == (byte) 0x61) {
			mCanbusData.disk1Status = Util.getData(pData[2], 0);
			mCanbusData.disk2Status = Util.getData(pData[2], 1);
			mCanbusData.disk3Status = Util.getData(pData[2], 2);
			mCanbusData.disk4Status = Util.getData(pData[2], 3);
			mCanbusData.disk5Status = Util.getData(pData[2], 4);
			mCanbusData.disk6Status = Util.getData(pData[2], 5);
			mCanbusData.changeStatus = Util.getData(pData[3], 4, 7);
			mCanbusData.errStatus = Util.getData(pData[3], 0, 3);
			mCanbusData.diskNo = Util.getData(pData[4], 0, 3);

			mCanbusData.setRefreshType(CanBaseData.CanCDType);
			NotifyUI(mCanbusData, pData[0]);
		}
		if (pData[0] == (byte) 0x62) {

			if( isOriginalCD() ) {
				if (pData[2] == 0x02) {

					if(mCurrSource != 0x02 ){
						mCurrSource = 0x02;
						if (mServiceContext != null) {
							Util.goToFragment(mServiceContext,
									Raise_ToyotaCDFragment.class.getName());
						}
						sendStringCmd("85022004");
					}

					if (pData[3] == 0x00) {
						mCanbusData.currentDisk = Util.get2byteToInt(pData[9],
								pData[8]);
						mCanbusData.currentTimeH = pData[13] & 0xff;
						mCanbusData.currentTimeM = pData[14] & 0xff;
						mCanbusData.currentTimeS = pData[15] & 0xff;
						if (Util.getData(pData[5], 7) == 1){
							mCanbusData.repeatState = 3;
						}else {
							mCanbusData.repeatState = Util.getData(pData[5], 4, 6);
						}
						mCanbusData.randomState = Util.getData(pData[5], 0, 3);
						mCanbusData.diskNo = Util.getData(pData[4], 0, 3);
					} else if (pData[3] == 0x01) {
						byte[] title = Arrays.copyOfRange(pData, 3,
								pData.length - 1);
						try {
							mCanbusData.cdTitle = new String(title, "GBK");
						} catch (UnsupportedEncodingException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
					} else if (pData[3] == 0x02) {
						byte[] title = Arrays.copyOfRange(pData, 3,
								pData.length - 1);
						try {
							mCanbusData.cdArtist = new String(title, "GBK");
						} catch (UnsupportedEncodingException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
					}
					mCanbusData.setRefreshType(CanBaseData.CanCDType);
					NotifyUI(mCanbusData, pData[0]);
				}
				//usb
				if (pData[2] == 0x04) {

					if(mCurrSource != 0x04 ){
						mCurrSource = 0x04;
						if (mServiceContext != null) {
							Util.goToFragment(mServiceContext,
									CanUSBFragment.class.getName());
						}
						sendStringCmd("85022008");
					}

					int playStatue = Util.getData(pData[4], 0, 3);
					if (playStatue == 0) {
						mUSB_data.getItem_status().setText(getStr(R.string.raise_device_disconnected));
						mUSB_data.getItem_btn_play().setBackground(R.drawable.radio_preset_n);
						mUSB_data.getItem_btn_pause().setBackground(R.drawable.radio_preset_n);
					} else if (playStatue == 1) {
						mUSB_data.getItem_status().setText(getStr(R.string.bnr_jp_play));
						mUSB_data.getItem_btn_play().setBackground(R.drawable.radio_preset_p);
						mUSB_data.getItem_btn_pause().setBackground(R.drawable.radio_preset_n);
					} else if (playStatue == 2) {
						mUSB_data.getItem_status().setText(getStr(R.string.bnr_jp_pause));
						mUSB_data.getItem_btn_play().setBackground(R.drawable.radio_preset_n);
						mUSB_data.getItem_btn_pause().setBackground(R.drawable.radio_preset_p);
					}

					int cycleStatue = Util.getData(pData[5], 4, 7);
					if (cycleStatue == 0) {
						mUSB_data.getItem_btn_repeat().setText(getStr(R.string.repeat_1));
						mUSB_data.getItem_btn_repeat().setBackground(R.drawable.radio_preset_n);
					} else if (cycleStatue == 1) {
						mUSB_data.getItem_btn_repeat().setText(getStr(R.string.repeat_list));
						mUSB_data.getItem_btn_repeat().setBackground(R.drawable.radio_preset_p);
					} else if (cycleStatue == 2) {
						mUSB_data.getItem_btn_repeat().setText(getStr(R.string.repeat_file));
						mUSB_data.getItem_btn_repeat().setBackground(R.drawable.radio_preset_p);
					}

					int randomStatue = Util.getData(pData[5], 0, 3);
					if (randomStatue == 0) {
						mUSB_data.getItem_btn_random().setText(getStr(R.string.kia_close));
						mUSB_data.getItem_btn_random().setBackground(R.drawable.radio_preset_n);
					} else if (randomStatue == 1) {
						mUSB_data.getItem_btn_random().setText(getStr(R.string.str_key_random_open));
						mUSB_data.getItem_btn_random().setBackground(R.drawable.radio_preset_p);
					} else if (randomStatue == 2) {
						mUSB_data.getItem_btn_random().setText(getStr(R.string.str_key_random_file));
						mUSB_data.getItem_btn_random().setBackground(R.drawable.radio_preset_p);
					}
					String curTrack = Util.get1byteToShort(pData[8]) + Util.get1byteToShort(pData[9]) * 256 + "";
					mUSB_data.getItem_tv_id3_index_msg().setText(getStr(R.string.oudi_current_song) + curTrack);

					String totalTime = Util.get1byteToShort(pData[11]) + ":" + Util.get1byteToShort(pData[12]) + "";
					mUSB_data.getItem_tv_total_time().setText(totalTime);

					String curTime = Util.get1byteToShort(pData[14]) + ":" + Util.get1byteToShort(pData[15]) + "";
					mUSB_data.getItem_tv_current_time().setText(curTime);

					mCanbusData.setRefreshType(CanBaseData.CanUsbType);
					NotifyUI(mCanbusData, 0);
				}
				if (pData[2] == (byte) 0x01) {
					if( mCurrSource != 0x01 ) {
						mCurrSource = 0x01;
						PerformSWCKey(OpandoraKeyIndex.KEY_BAND);
					}
				}
				if (pData[2] == (byte) 0x03) {
					if( mCurrSource != 0x03 ) {
						mCurrSource = 0x03;
						PerformSWCKey(OpandoraKeyIndex.KEY_UICC_AUX);
					}
				}
				if (pData[2] == (byte) 0x81) {

					if(mCurrSource != 0x81 ){
						mCurrSource = 0x81;
						if (mServiceContext != null) {
							Util.goToFragment(mServiceContext,
									CanRadioFragment.class.getName());
						}
						if(mCurBand != (pData[4] & 0xff) ){
							mCurBand = (pData[4] & 0xff);
							if(mCurBand == 0x01) {
								sendStringCmd("85022086");
							}else if(mCurBand == 0x02){
								sendStringCmd("85022087");
							}else if(mCurBand == 0x10){
								sendStringCmd("85022083");
							}
						}
					}

					if (pData[3] == (byte) 0x00) {
						int Frequency = ((pData[7] & 0xFF) << 8) | (pData[6] & 0xFF);
						if (pData[4] == (byte) 0x01 || pData[4] == (byte) 0x02) {
							float freq = Frequency * 0.01f;
							mRadioData.getItem_tv_type().setText("FM");
							mRadioData.getItem_tv_freq().setText("" + freq);
							mRadioData.getItem_tv_unit().setText("MHz");
						} else {
							mRadioData.getItem_tv_type().setText("AM");
							mRadioData.getItem_tv_freq().setText("" + Frequency);
							mRadioData.getItem_tv_unit().setText("KHz");
						}

						int st = Util.getData(pData[5], 7);
						if (st == 1) {
							mRadioData.getItem_status_stereo().setBackground(R.drawable.btn_status_stereo_p);
						} else {
							mRadioData.getItem_status_stereo().setBackground(R.drawable.btn_status_stereo_n);
						}

						int scaneStatus = Util.getData(pData[5], 5);
						if (scaneStatus == 1) {
							mRadioData.getItem_status_scan().setBackground(R.drawable.btn_status_scan_p);
						} else {
							mRadioData.getItem_status_scan().setBackground(R.drawable.btn_status_scan_n);
						}

						int presetRadio= Util.getData(pData[5], 0,3);
						if (presetRadio<=6){
							mRadioData.setNum_preset(presetRadio);
						}
					} else {
						String radio_type = dealChannel(Util.get1byteToShort(pData[4]));
						mRadioData.getItem_tv_type().setText(radio_type);
						float unit = 0.01f;
						if (radio_type.contains("FM")) {
							unit = 0.01f;
						} else {
							unit = 1f;
						}
						ArrayList<I_Radio_Item> list = mRadioData.getList_preset_item();
						list.get(0).setText((((pData[6] & 0xFF) << 8) | (pData[5] & 0xFF)) * unit + "");
						list.get(1).setText((((pData[8] & 0xFF) << 8) | (pData[7] & 0xFF)) * unit + "");
						list.get(2).setText((((pData[10] & 0xFF) << 8) | (pData[9] & 0xFF)) * unit + "");
						list.get(3).setText((((pData[12] & 0xFF) << 8) | (pData[11] & 0xFF)) * unit + "");
						list.get(4).setText((((pData[14] & 0xFF) << 8) | (pData[13] & 0xFF)) * unit + "");
						list.get(5).setText((((pData[16] & 0xFF) << 8) | (pData[15] & 0xFF)) * unit + "");
					}
					mCanbusData.setRefreshType(CanBaseData.CanRefreshRadio);
					NotifyUI(mCanbusData, 0);
				}
			}
		}

		/*
		 * if(pData[9]==0x02){ mICBMManager.request(AppMode.AUX); }else
		 * if(pData[9]==0x01 || pData[9]==0x06){
		 * mICBMManager.release(AppMode.AUX); }
		 */
	}

	public String dealChannel(int channel) {
		String radio_type = "FM";
		if (channel == 0x01) {
			radio_type = "FM1";
		} else if (channel == 0x02) {
			radio_type = "FM2";
		} else if (channel == 0x10) {
			radio_type = "AM";
		}
		return radio_type;
	}

	private void doScreenInfo(byte[] pData, int size) {
		mCanbusData.screen_status = pData[2];
		mCanbusData.screen_media_status = Util.getData(pData[3], 4, 7);
		mCanbusData.screen_errStatus = Util.getData(pData[3], 0, 3);
		mCanbusData.screen_power = Util.getData(pData[4], 7);
		mCanbusData.screen_lock = Util.getData(pData[4], 6);
		mCanbusData.setRefreshType(CanBaseData.CanScreen);
		NotifyUI(mCanbusData, pData[0]);
		/*
		 * if(pData[9]==0x02){ mICBMManager.request(AppMode.AUX); }else
		 * if(pData[9]==0x01 || pData[9]==0x06){
		 * mICBMManager.release(AppMode.AUX); }
		 */
	}

	@Override
	public IAir getAirBean() {
		if (air_obj == null) {
			air_obj = new AIR();
		}
		return air_obj;
	}

	@Override
	public IAir getAirBean_rear(){
	    if (air_obj_rear == null) {
            air_obj_rear = new AIR();
        }
        return air_obj_rear;
	}

	@Override
	public CanAirWindowDisp getAirWindow() {
		if (mAirView == null) {
			mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		}
		return mAirView;
	}

	@Override
	public CanAirWindowDisp getAirWindow_rear() {
		if (mAirView_rear == null) {
			mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all,
					air_obj_rear);
		}
		return mAirView_rear;
	}


	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
			int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
			String mTitle, String mAlbum, String mArtist, String mDisplayname,
			int mHour, int mMinute, int mSecond) {
		// TODO Auto-generated method stub

		byte[] tem = null;
		int temp = 0;
		int i = 0;
		byte[] ID3_candata = new byte[0X24];
		ID3_candata[0] = (byte) 0x99;
		ID3_candata[1] = 0x22;
		ID3_candata[2] = 0x04;
		try {
			tem = new byte[mTitle.getBytes("UTF-16LE").length];
		} catch (UnsupportedEncodingException e) {
			// // TODO Auto-generated catch block
			e.printStackTrace();
		}
		try {
			tem = mTitle.getBytes("UTF-16LE");
		} catch (UnsupportedEncodingException e) {
			// // TODO Auto-generated catch block
			e.printStackTrace();
		}
		if (tem.length > 0x20) {
			temp = 0x20;
		} else {
			temp = tem.length;
		}
		for (i = 0; i < temp; i++) {
			ID3_candata[i + 3] = tem[i];
		}
		for (; (i + 3) < 0x23; i++) {
			ID3_candata[i + 3] = (byte) 0x0;
		}
		//售后20211214 屏蔽 ID3 避免仪表乱跳。
			sendCmdToCan(ID3_candata, ID3_candata.length);

	}

	@Override
	public void BtInfo(int type) {
		// TODO Auto-generated method stub
		super.BtInfo(type);
		byte[] bt_candata = new byte[0X24];
		bt_candata[0] = (byte) 0x99;
		bt_candata[1] = 0x22;
		bt_candata[2] = (byte) 0x85;
		//售后20211214 屏蔽 ID3 避免仪表乱跳。
		sendCmdToCan(bt_candata, bt_candata.length);
		sendCallStatus();

		if (BTinfo.mBTCALLUser == null) {
			BTinfo.mBTCALLUser = "";
		}
		byte[] tem = null;
		int i = 0;
		byte[] ID3_candata = new byte[0X22];
		ID3_candata[0] = (byte) 0x9A;
		ID3_candata[1] = 0x20;
		try {
			Log.i(TAG, "lhr bt user " + BTinfo.mBTCALLUser);

			if (BTinfo.mBTCALLUser.length() > 16) {
				BTinfo.mBTCALLUser = BTinfo.mBTCALLUser.substring(0, 13)
						+ "...";
			}
			tem = new byte[BTinfo.mBTCALLUser.getBytes("UTF-16LE").length];
		} catch (UnsupportedEncodingException e1) {
			// // TODO Auto-generated catch block
			e1.printStackTrace();
		}
		try {
			tem = BTinfo.mBTCALLUser.getBytes("UTF-16LE");
		} catch (UnsupportedEncodingException e1) {
			// // TODO Auto-generated catch block
			e1.printStackTrace();
		}

		for (i = 0; i < tem.length; i++) {
			ID3_candata[i + 2] = tem[i];
		}
		for (; (i + 2) < 0x22; i++) {
			ID3_candata[i + 2] = (byte) 0x0;
		}
		//售后20211214 屏蔽 ID3 避免仪表乱跳。
		sendCmdToCan(ID3_candata, ID3_candata.length);


	}

	public void sendCallStatus() {
		if (BTinfo.mBTCALLNumber == null) {
			BTinfo.mBTCALLNumber = "";
		}
		byte[] tem = null;
		int i = 0;
		byte[] ID3_candata = new byte[0X1C];
		ID3_candata[0] = (byte) 0x9B;
		ID3_candata[1] = 0x19;

		if (BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING
				|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
				|| BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING) {
				ID3_candata[2] = 0x02;
			} else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
				ID3_candata[2] = 0x01;// CALL_STATE_RINGING
			} else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
				ID3_candata[2] = 0x03;
			}
			try {
				Log.i(TAG, "lhr bt num " + BTinfo.mBTCALLNumber);
				tem = new byte[BTinfo.mBTCALLNumber.getBytes("UTF-16LE").length];
			} catch (UnsupportedEncodingException e1) {
				// // TODO Auto-generated catch block
				e1.printStackTrace();
			}
			try {
				tem = BTinfo.mBTCALLNumber.getBytes("UTF-16LE");
			} catch (UnsupportedEncodingException e1) {
				// // TODO Auto-generated catch block
				e1.printStackTrace();
			}

			for (i = 0; i < tem.length; i++) {
				if(i==ID3_candata.length-4){
					break;
				}
				ID3_candata[i + 3] = tem[i];
			}
			for (; (i + 3) < 0x1C; i++) {
				ID3_candata[i + 3] = (byte) 0x0;
			}
		}
		if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
				|| BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING
				|| BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
			sendCmdToCan(ID3_candata, ID3_candata.length);
		} else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
			if (BTinfo.state == BTinfo2.BT_CONNECT_CONNECTED) {
				ID3_candata = new byte[0X1C];
				ID3_candata[0] = (byte) 0x9B;
				ID3_candata[1] = 0x19;
				ID3_candata[2] = 0x06;
				//售后20211214 屏蔽 ID3 避免仪表乱跳。
				sendCmdToCan(ID3_candata, ID3_candata.length);
			}else if (BTinfo.state == BTinfo2.BT_CONNECT_DISCONNECT) {
				ID3_candata = new byte[0X1C];
				ID3_candata[0] = (byte) 0x9B;
				ID3_candata[1] = 0x19;
				ID3_candata[2] = 0x05;
				//售后20211214 屏蔽 ID3 避免仪表乱跳。
				sendCmdToCan(ID3_candata, ID3_candata.length);
			} else {
				ID3_candata = new byte[0X1C];
				ID3_candata[0] = (byte) 0x9B;
				ID3_candata[1] = 0x19;
				ID3_candata[2] = 0x04;
				//售后20211214 屏蔽 ID3 避免仪表乱跳。
				sendCmdToCan(ID3_candata, ID3_candata.length);
			}
		}
	}

	/**
	 * 
	 * @param srcCmd
	 *            所有数据
	 * @param cmd
	 *            真实数据字符串
	 * @param offset
	 */
	@Override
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
			if (tem.length > srcCmd.length - offset) {
				temp = srcCmd.length - offset;
			} else {
				temp = tem.length;
			}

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
		if (tem.length > srcCmd.length - offset) {
			temp = srcCmd.length - offset;
		} else {
			temp = tem.length;
		}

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
		if (tem.length > srcCmd.length - offset) {
			temp = srcCmd.length - offset;
		} else {
			temp = tem.length;
		}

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
			RadioInfo();
			sendStringCmd("c6020100");
			if (CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_TOYOTA_Alpharo35){
				sendStringCmd("8502200553");
			}
			break;
		case AppMode.MUSIC:
		case AppMode.VIDEO:

			sendStringCmd("c6020100");
			if (CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_TOYOTA_Alpharo35){
				sendStringCmd("8502200553");
			}else {
				sendStringCmd("85022005");
			}
			break;
		case AppMode.AUX:
			byte[] ID3_candata = new byte[0X24];
			ID3_candata[0] = (byte) 0x99;
			ID3_candata[1] = 0x22;
			ID3_candata[2] = 0x07;
			sendCmdToCan(ID3_candata, ID3_candata.length);

			if (CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_TOYOTA_Alpharo35){
				sendStringCmd("8502200454");
			}else {
				sendStringCmd("85022005");
			}
			sendStringCmd("c6020101");
			break;
		case AppMode.NAVI:
			byte[] navi_candata = new byte[0X24];
			navi_candata[0] = (byte) 0x99;
			navi_candata[1] = 0x22;
			navi_candata[2] = 0x08;
			sendCmdToCan(navi_candata, navi_candata.length);
			sendStringCmd("85022005");
			sendStringCmd("c6020100");
			break;
		case AppMode.BTA2DP:
			byte[] bt_candata = new byte[0X24];
			bt_candata[0] = (byte) 0x99;
			bt_candata[1] = 0x22;
			bt_candata[2] = (byte) 0x85;
			sendCmdToCan(bt_candata, bt_candata.length);
			sendStringCmd("85022005");
			sendStringCmd("c6020100");
			break;
		default:
			sendStringCmd("c6020100");
			break;
		}
	}

	@Override
	public boolean RadioInfo() {
		String freq = Integer.toString(RadioInfoData.RadioInfo_Freq);
		byte[] tem = null;
		int temp = 0;
		int i = 0;
		byte[] ID3_candata = new byte[0X23];
		ID3_candata[0] = (byte) 0x99;
		ID3_candata[1] = 0x21;

		if (RadioInfoData.RadioInfo_band == 0){
			sendStringCmd("85022006");
		}else if(RadioInfoData.RadioInfo_band == 1
		|| RadioInfoData.RadioInfo_band == 2){
			sendStringCmd("85022007");
		}else {
			sendStringCmd("85022003");
		}

		if (RadioInfoData.RadioInfo_band < 3) // fm
		{
			ID3_candata[2] = 0x01;

			if (freq.length() < 2) {
				return false;
			}

			freq = freq.substring(0, freq.length() - 2) + "."
					+ freq.substring(freq.length() - 2, freq.length()) + " MHz";
			Log.i(TAG, "freq str " + freq);
		}
		if (RadioInfoData.RadioInfo_band == 3)// am
		{
			ID3_candata[2] = 0x02;
			freq = freq + " KHz";
		}

		try {
			tem = new byte[freq.getBytes("UTF-16LE").length];
		} catch (UnsupportedEncodingException e) {
			// // TODO Auto-generated catch block
			e.printStackTrace();
		}
		try {
			tem = freq.getBytes("UTF-16LE");
		} catch (UnsupportedEncodingException e) {
			// // TODO Auto-generated catch block
			e.printStackTrace();
		}
		if (tem.length > 0x20) {
			temp = 0x20;
		} else {
			temp = tem.length;
		}
		for (i = 0; i < temp; i++) {
			ID3_candata[i + 3] = tem[i];
		}
		for (; (i + 3) < 0x23; i++) {
			ID3_candata[i + 3] = (byte) 0x0;
		}


		sendCmdToCan(ID3_candata, ID3_candata.length);
		return false;
	}


	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {

		byte[] volumeArr = new byte[4];
		volumeArr[0] = (byte)0x84;
		volumeArr[1] = (byte)0x02;
		volumeArr[2] = (byte)0x10;
		volumeArr[3] = (byte)vol;
		sendCmdToCan(volumeArr,volumeArr.length);
	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub

	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub

		if (Util.isPort()) {
			return dealPortAir(v, event);
		}
		byte[] dataAir = new byte[9];
		dataAir[0] = (byte) 0xC7;
		dataAir[1] = (byte) 0x07;
		switch (v.getId()) {
			case R.id.air_set_steer_heat:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[6] = (byte) 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[6] = (byte) 0x80;
				}
				break;
			case R.id.air_set_air_off_on:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[2] = (byte) (dataAir[2] | 0x80);
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[2] = (byte) (dataAir[2] & 0x7F);
				}
				break;
			case R.id.air_set_quality:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[2] = (byte) (dataAir[2] | 0x04);
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[2] = (byte) (dataAir[2] & 0xF8);
				}
				break;
			case R.id.air_set_wind_mode:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[2] = (byte) (dataAir[2] & 0xBF);
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[2] = (byte) (dataAir[2] | 0x40);
				}
				break;
			case R.id.air_set_wind_mode_left:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[2] = (byte) (dataAir[2] | 0x40);
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[2] = (byte) (dataAir[2] & 0xAF);
				}
				break;
			case R.id.air_set_auto:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[2] = (byte) (dataAir[2] & 0xDF);
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[2] = (byte) (dataAir[2] | 0x20);
				}
				break;
			case R.id.air_set_wind_mode_right:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[2] = (byte) 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[2] = (byte) 0x08;
				}
				break;
			case R.id.air_set_fornt_heat:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[2] = (byte) (dataAir[2] & 0xEF);
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[2] = (byte) (dataAir[2] | 0x10);
				}
				break;
			case R.id.air_set_ac:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[2] = (byte) 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[2] = (byte) 0x02;
				}
				break;
			case R.id.air_set_nanoe:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[3] = (byte) 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[3] = (byte) 0x80;
				}
				break;
			case R.id.air_set_auto_swing:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[3] = (byte) (dataAir[3] & 0xBF);
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[3] = (byte) (dataAir[3] | 0x40);
				}
				break;
			case R.id.air_set_filter:
				if( isDomesticVersion() ){
					if (event.getAction() == MotionEvent.ACTION_UP) {
						dataAir[2] = (byte) (dataAir[3] & 0xFE);
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						dataAir[2] = (byte) (dataAir[3] | 0x02);
					}
				}else {
					if (event.getAction() == MotionEvent.ACTION_UP) {
						dataAir[2] = (byte)0x00;
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						dataAir[2] = (byte) 0x04;
					}
				}
				break;
			case R.id.air_set_front_glass:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[3] = (byte) (dataAir[3] & 0xEF);
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[3] = (byte) (dataAir[3] | 0x10);
				}
				break;
			case R.id.air_set_dual:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[3] = (byte) (dataAir[3] & 0xF7);
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[3] = (byte) (dataAir[3] | 0x08);
				}
				break;
			case R.id.air_set_back_heat:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[3] = (byte) (dataAir[3] & 0xFB);
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[3] = (byte) (dataAir[3] | 0x04);
				}
				break;
			case R.id.air_set_fan_add:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[3] = (byte) (dataAir[3] & 0x0D);
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[3] = (byte) (dataAir[3] | 0x02);
				}
				break;
			case R.id.air_set_fan_dec:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[3] = (byte) (dataAir[3] & 0xFE);
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[3] = (byte) (dataAir[3] | 0x01);
				}
				break;
			case R.id.air_set_left_chair_wind:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[4] = (byte) (dataAir[4] & 0xBF);
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[4] = (byte) (dataAir[4] | 0x40);
				}
				break;
			case R.id.air_set_right_chair_wind:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[4] = (byte) (dataAir[4] & 0xDF);
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[4] = (byte) (dataAir[4] | 0x20);
				}
				break;
			case R.id.air_set_left_heat:
				if(leftChairHeatSubFlag){
					//--
					if (event.getAction() == MotionEvent.ACTION_UP) {
						dataAir[4] = (byte) (dataAir[4] & 0xF7);
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						dataAir[4] = (byte) (dataAir[4] | 0x08);
					}
				}else{
					//++
					if (event.getAction() == MotionEvent.ACTION_UP) {
						dataAir[4] = (byte) (dataAir[4] & 0xEF);
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						dataAir[4] = (byte) (dataAir[4] | 0x10);
					}
				}

				break;
			case R.id.air_set_right_heat:
				if(rightChairHeatSubFlag){
					//--
					if (event.getAction() == MotionEvent.ACTION_UP) {
						dataAir[4] = (byte) (dataAir[4] & 0x0D);
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						dataAir[4] = (byte) (dataAir[4] | 0x02);
					}

				}else{
					//++
					if (event.getAction() == MotionEvent.ACTION_UP) {
						dataAir[4] = (byte) (dataAir[4] & 0xFB);
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						dataAir[4] = (byte) (dataAir[4] | 0x04);
					}
				}

				break;
			case R.id.air_set_wind_down_rear:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[8] = (byte) 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[8] = (byte) 0x02;
				}
				break;
			case R.id.air_set_wind_pall_down_rear:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[8] = (byte) 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[8] = (byte) 0x04;
				}
				break;
			case R.id.air_set_wind_palle_rear:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[8] = (byte) 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[8] = (byte) 0x08;
				}
				break;
			case R.id.air_set_wind_up_down:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[8] = (byte) 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[8] = (byte) 0x10;
				}
				break;
			case R.id.air_set_wind_down:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[8] = (byte) 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[8] = (byte) 0x20;
				}
				break;
			case R.id.air_set_wind_pall_down:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[8] = (byte) 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[8] = (byte) 0x40;
				}
				break;
			case R.id.air_set_wind_palle:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[8] = (byte) 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[8] = (byte) 0x80;
				}
				break;
			case R.id.air_set_cycle_btn:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[4] = (byte) (dataAir[4] & 0xFE);
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[4] = (byte) (dataAir[4] | 0x01);
				}
				break;
			case R.id.air_set_left_t_add:
				if(item_driver_position != null && item_driver_position.getItemIndex() == 0) {
					if (event.getAction() == MotionEvent.ACTION_UP) {
						dataAir[5] = (byte) (dataAir[5] & 0x0D);
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						dataAir[5] = (byte) (dataAir[5] | 0x02);
					}
				}else {
					if (event.getAction() == MotionEvent.ACTION_UP) {
						dataAir[6] = (byte) (dataAir[6] & 0xFD);
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						dataAir[6] = (byte) (dataAir[6] | 0x02);
					}
				}
				break;
			case R.id.air_set_left_t_dec:
				if(item_driver_position != null && item_driver_position.getItemIndex() == 0) {
					if (event.getAction() == MotionEvent.ACTION_UP) {
						dataAir[5] = (byte) (dataAir[5] & 0xFE);
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						dataAir[5] = (byte) (dataAir[5] | 0x01);
					}
				}else {
					if (event.getAction() == MotionEvent.ACTION_UP) {
						dataAir[6] = (byte) (dataAir[6] & 0xFE);
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						dataAir[6] = (byte) (dataAir[6] | 0x01);
					}
				}
				break;
			case R.id.air_set_rear_switch:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[6] = (byte) 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[6] = (byte) 0x08;
				}
				break;
			case R.id.air_set_front_sear_blower:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[6] = (byte) (dataAir[6] & 0xF7);
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[6] = (byte) (dataAir[6] | 0x40);
				}
				break;
			case R.id.air_set_right_t_add:
				if(item_driver_position != null && item_driver_position.getItemIndex() == 0) {
					if (event.getAction() == MotionEvent.ACTION_UP) {
						dataAir[6] = (byte) (dataAir[6] & 0xFD);
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						dataAir[6] = (byte) (dataAir[6] | 0x02);
					}
				}else {
					if (event.getAction() == MotionEvent.ACTION_UP) {
						dataAir[5] = (byte) (dataAir[5] & 0x0D);
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						dataAir[5] = (byte) (dataAir[5] | 0x02);
					}
				}
				break;
			case R.id.air_set_right_t_dec:
				if(item_driver_position != null && item_driver_position.getItemIndex() == 0) {
					if (event.getAction() == MotionEvent.ACTION_UP) {
						dataAir[6] = (byte) (dataAir[6] & 0xFE);
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						dataAir[6] = (byte) (dataAir[6] | 0x01);
					}
				}else {
					if (event.getAction() == MotionEvent.ACTION_UP) {
						dataAir[5] = (byte) (dataAir[5] & 0xFE);
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						dataAir[5] = (byte) (dataAir[5] | 0x01);
					}
				}
				break;
			case R.id.air_set_eco:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[6] = (byte) (dataAir[6] & 0xFB);
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[6] = (byte) (dataAir[6] | 0x04);
				}
				break;
	//		case R.id.air_manual:
	//			if (event.getAction() == MotionEvent.ACTION_UP) {
	//				dataAir[7] = (byte) 0x00;
	//			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
	//				dataAir[7] = (byte) 0x80;
	//			}
	//				break;
			case R.id.air_set_air_off_on_rear:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[7] = (byte) (dataAir[7] & 0xBF);
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[7] = (byte) (dataAir[7] | 0x40);
				}
				break;
			case R.id.air_set_fan_add_rear:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[7] = (byte) (dataAir[7] & 0xDF);
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[7] = (byte) (dataAir[7] | 0x20);
				}
				break;
			case R.id.air_set_fan_dec_rear:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[7] = (byte) (dataAir[7] & 0xEF);
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[7] = (byte) (dataAir[7] | 0x10);
				}
				break;
			case R.id.air_set_wind_mode_rear:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[7] = (byte) (dataAir[7] & 0xF7);
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[7] = (byte) (dataAir[7] | 0x08);
				}
				break;
			case R.id.air_set_auto_rear:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[7] = (byte) (dataAir[7] & 0xFB);
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[7] = (byte) (dataAir[7] | 0x04);
				}
				break;
			case R.id.air_set_left_t_add_rear:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[7] = (byte) (dataAir[7] & 0x0D);
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[7] = (byte) (dataAir[7] | 0x02);
				}
				break;
			case R.id.air_set_left_t_dec_rear:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[7] = (byte) (dataAir[7] & 0xFE);
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[7] = (byte) (dataAir[7] | 0x01);
				}
				break;
			case R.id.air_set_right_t_add_rear:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[6] = (byte) (dataAir[6] & 0xCF);
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[6] = (byte) (dataAir[6] | 0x20);
				}
				break;
			case R.id.air_set_right_t_dec_rear:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[6] = (byte) (dataAir[6] & 0xEF);
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[6] = (byte) (dataAir[6] | 0x10);
				}
				break;
			case R.id.air_set_manual_status_rear:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[7] = (byte) (dataAir[7] | 0x80);
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[7] = (byte) (dataAir[7] & 0x7F);
				}
				break;
			case R.id.air_set_left_heat_rear:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[5] = (byte) 0x80;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[5] = (byte) 0x00;
				}
				break;
			case R.id.air_set_left_chair_wind_rear:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[5] = (byte) 0x20;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[5] = (byte) 0x00;
				}
				break;
			case R.id.air_set_right_heat_rear:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[5] = (byte) 0x40;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[5] = (byte) 0x00;
				}
				break;
			case R.id.air_set_right_chair_wind_rear:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					dataAir[5] = (byte) 0x10;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					dataAir[5] = (byte) 0x00;
				}
				break;
		}
		if (event.getAction() != MotionEvent.ACTION_MOVE) {
			sendCmdToCan(dataAir, dataAir.length);
			dataAir = null;
		}

		return super.callBackOnTouch(v, event);
	}

	public boolean dealPortAir(View v, MotionEvent event) {

		byte[] cmdByte = new byte[4];
		cmdByte[0] = (byte) 0xE0;
		cmdByte[1] = (byte) 0x02;
		switch (v.getId()) {
		case R.id.air_set_air_off_on:
			cmdByte[2] = 0x01;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_left_t_dec:
			cmdByte[2] = 0x02;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_left_t_add:
			cmdByte[2] = 0x03;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_right_t_dec:
			cmdByte[2] = 0x04;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_right_t_add:
			cmdByte[2] = 0x05;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_mode_sub:
			cmdByte[2] = 0x07;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_mode_add:
			cmdByte[2] = 0x08;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_fan_dec:
			cmdByte[2] = 0x09;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_fan_add:
			cmdByte[2] = 0x0A;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_left_heat:
			cmdByte[2] = 0x0B;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_left_chair_wind:
			cmdByte[2] = 0x0C;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_right_heat:
			cmdByte[2] = 0x0D;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_front_sear_blower:
			cmdByte[2] = 0x47;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_eco:
			cmdByte[2] = 0x49;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
				break;
		case R.id.air_set_right_chair_wind:
			cmdByte[2] = 0x0E;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_dual:
			cmdByte[2] = 0x10;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_fornt_heat:
			cmdByte[2] = 0x13;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_back_heat:
			cmdByte[2] = 0x14;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_auto:
			cmdByte[2] = 0x15;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_ac:
			cmdByte[2] = 0x17;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_cycle_btn:
			cmdByte[2] = 0x19;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_filter:
			cmdByte[2] = 0x20;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_nanoe:
			cmdByte[2] = 0x21;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_left_t_dec_rear:
			cmdByte[2] = 0x26;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_left_t_add_rear:
			cmdByte[2] = 0x27;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_fan_dec_rear:
			cmdByte[2] = 0x28;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_fan_add_rear:
			cmdByte[2] = 0x29;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_rear_switch:
			cmdByte[2] = 0x2A;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_mode_rear:
			cmdByte[2] = 0x2B;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_air_off_on_rear:
			cmdByte[2] = 0x2C;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_auto_rear:
			cmdByte[2] = 0x2D;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_right_t_dec_rear:
			cmdByte[2] = 0x41;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_right_t_add_rear:
			cmdByte[2] = 0x42;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_wind_mode:
			cmdByte[2] = 0x43;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_wind_up_down:
			cmdByte[2] = 0x44;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_wind_mode_right:
			cmdByte[2] = 0x45;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
				break;
		case R.id.air_set_soft:
			cmdByte[2] = 0x46;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_front_glass:
			cmdByte[2] = 0x48;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[3] = 0x01;
			}
			break;
			//13 CROWN
		case R.id.air_set_auto_swing:
			cmdByte[2] = 0x50;
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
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
		if (AccOn == 1&&CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_TOYOTA_13CROWN
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_09_IS300C) {
			int value = (Integer) mSharedPreferencesUtil.get("raise_13crown_src_flag", 0);
			changeSrc(value);
		}
		if (AccOn == 1){
			//acc上电发送功放打开命令
			sendStringCmd("84020801");
			int airStatus = (Integer) mSharedPreferencesUtil.get("raise_toyota_air_status", 0);
			if (airStatus == 0){
				sendStringCmd("83023200");
			}else {
				sendStringCmd("83023201");
			}
		}
		super.AccOffOnStatus(AccOn);
		// acc 上电时，发送时间信息。

	}

	@Override
	public void TimeChangCallBack() {
		// TODO Auto-generated method stub
		super.TimeChangCallBack();
		Time t = new Time();
		t.setToNow();
		if (t.second % 0x03 == 0) {
			sendPortType();
		}
		sendTimeInfo();

		if (Util.getTopActivityName(CanApp.GetInstance().getApplicationContext()).equals("com.auto.hcamera.VideoInActivity")){
			sendStringCmd("EF037DF101");
		}else {
			sendStringCmd("EF037DF10F");
		}
	}

  public void sendPortType(){
	if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_TOYOTA_18_H){
		sendStringCmd("E20180");
	}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_TOYOTA_18_21_H){
		sendStringCmd("E20180");
	}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_TOYOTA_21ASIANLION_H){
		sendStringCmd("E20181");
	}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_T){
		sendStringCmd("E20182");
	}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_ML){
		sendStringCmd("E20183");
	}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_H){
		sendStringCmd("E20184");
	}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_05_09REIZ_L){
		sendStringCmd("E20160");
	}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_05_09REIZ_H){
		sendStringCmd("E20161");
	}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_20SIENTA){
		sendStringCmd("E20192");
	} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_23_VOXY) {
		sendStringCmd("E20184");
	} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_23_VOXY_Low) {
		sendStringCmd("E20185");
	}else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_22_CorollaCross) {
		sendStringCmd("E20193");
	}else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_24_Prado) {
		sendStringCmd("E20184");
	} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_2022_Corolla_cross_hybrid) {
		sendStringCmd("E20190");
	} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_2022_Corolla_sedan) {
		sendStringCmd("E20191");
	} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_2006_LEXUS_IS_LOW) {
		sendStringCmd("E20120");
	} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_2006_LEXUS_IS_HIGH) {
		sendStringCmd("E20121");
	} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_06_12_ES_LOW) {
		sendStringCmd("E20130");
	} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_06_12_ES_HIGH) {
		sendStringCmd("E20131");
	} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_02_09_Proda_LOW) {
		sendStringCmd("E20140");
	} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_02_09_Proda_HIGH) {
		sendStringCmd("E20141");
	} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_09_LEXUS_RX_LOW) {
		sendStringCmd("E20150");
	} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_09_LEXUS_RX_HIGH) {
		sendStringCmd("E20151");
	} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_05_09_REIZ_LOW) {
		sendStringCmd("E20160");
	} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_05_09_REIZ_HIGH) {
		sendStringCmd("E20161");
	} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_LC100_LOW) {
		sendStringCmd("E20162");
	} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_LC100_HIGH) {
		sendStringCmd("E20163");
	} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_LS460_LOW) {
		sendStringCmd("E20164");
	} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_LS460_HIGH) {
		sendStringCmd("E20165");
	}

	  if (Util.isPort()) {
					if (AutoCanBusType.eCBT_RAISE_TOYOTA_P00 == CanApp .getCanBusType()) {
						sendStringCmd("E20100");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P01 == CanApp.getCanBusType()) {
						sendStringCmd("E20101");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P02 == CanApp.getCanBusType()) {
						sendStringCmd("E20102");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P03 == CanApp.getCanBusType()) {
						sendStringCmd("E20103");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P05 == CanApp.getCanBusType()) {
						sendStringCmd("E20105");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P06 == CanApp.getCanBusType()) {
						sendStringCmd("E20106");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P08 == CanApp.getCanBusType()) {
						sendStringCmd("E20108");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P09 == CanApp.getCanBusType()) {
						sendStringCmd("E20109");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P0A == CanApp.getCanBusType()) {
						sendStringCmd("E2010A");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P0B == CanApp.getCanBusType()) {
						sendStringCmd("E2010B");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P0C == CanApp.getCanBusType()) {
						sendStringCmd("E2010C");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P0D == CanApp.getCanBusType()) {
						sendStringCmd("E2010D");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P0E == CanApp.getCanBusType()) {
						sendStringCmd("E2010E");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P0F == CanApp.getCanBusType()) {
						sendStringCmd("E2010F");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P10 == CanApp.getCanBusType()) {
						sendStringCmd("E20110");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P11 == CanApp.getCanBusType()) {
						sendStringCmd("E20111");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P12 == CanApp.getCanBusType()) {
						sendStringCmd("E20112");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P13 == CanApp.getCanBusType()) {
						sendStringCmd("E20113");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P14 == CanApp.getCanBusType()) {
						sendStringCmd("E20114");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P15 == CanApp.getCanBusType()) {
						sendStringCmd("E20115");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P16 == CanApp.getCanBusType()) {
						sendStringCmd("E20116");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P17 == CanApp.getCanBusType()) {
						sendStringCmd("E20117");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P18 == CanApp.getCanBusType()) {
						sendStringCmd("E20118");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P19 == CanApp.getCanBusType()) {
						sendStringCmd("E20119");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P20 == CanApp.getCanBusType()) {
						sendStringCmd("E2011A");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P21 == CanApp.getCanBusType()) {
						sendStringCmd("E2011B");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P22 == CanApp.getCanBusType()) {
						sendStringCmd("E2011C");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P23 == CanApp.getCanBusType()) {
						sendStringCmd("E2011D");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P24 == CanApp.getCanBusType()) {
						sendStringCmd("E2011E");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P_VERSO == CanApp.getCanBusType()) {
						sendStringCmd("E2011F");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P_Prous == CanApp.getCanBusType()) {
						sendStringCmd("E20122");
					}else if (AutoCanBusType.eCBT_RAISE_TOYOTA_P_16Prous == CanApp.getCanBusType()
					||AutoCanBusType.eCBT_RAISE_TOYOTA_2016_Prius_Auto_AC == CanApp.getCanBusType()) {
						sendStringCmd("E20123");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_2021_Tacoma_P_Manul == CanApp.getCanBusType()) {
						sendStringCmd("E20124");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_2021_Tacoma_P_Auto == CanApp.getCanBusType()) {
						sendStringCmd("E20125");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_2024_Majesty_P_Auto == CanApp.getCanBusType()) {
						sendStringCmd("E20126");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_Alpharo_30_P == CanApp.getCanBusType()) {
						sendStringCmd("E20127");
					} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_Alpharo_20_P == CanApp.getCanBusType()) {
						sendStringCmd("E20128");
					}
	  }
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
			timeFormat = 0x80;
		}

		time = new Time();
		time.setToNow();
		if (old_minute == time.minute) {
			time = null;
			return;
		}

		byte[] srcCmd = new byte[5];
		srcCmd[0] = (byte) 0x9D;
		srcCmd[1] = (byte) 0x03;
		srcCmd[2] = (byte) time.hour;
		srcCmd[3] = (byte) time.minute;
		srcCmd[4] = (byte) timeFormat;
		old_minute = time.minute;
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

	ISettingItem item_Auto_Lock_By_Speed = new SettingItem();
	ISettingItem item_Auto_Lock_By_Shift_FromP = new SettingItem();
	ISettingItem item_Auto_Unlock_By_Shift_ToP = new SettingItem();
	ISettingItem item_Remote_2Press_Unlock = new SettingItem();
	ISettingItem item_DayTime_Running_light = new SettingItem();
	ISettingItem item_Lock_Unlock_Feedback_Tone = new SettingItem();
	ISettingItem item_HeadLamps_On_Sensitivity = new SettingItem();
	ISettingItem item_HeadLamps_Auto_Off_Timer = new SettingItem();
	ISettingItem item_Inside_Light_Off_Time = new SettingItem();
	ISettingItem item_Key_2Press_Unlock = new SettingItem();
	ISettingItem item_Driver_Side_Door_Open_Unlock = new SettingItem();
	ISettingItem item_Smart_Door_Unlock = new SettingItem();
	ISettingItem item_SmartLock_OneKeyStart = new SettingItem();
	ISettingItem item_Lock_Unlock_Light_Feedback = new SettingItem();
	ISettingItem item_AirWithAutoKey = new SettingItem();
	ISettingItem item_RecycleWithAutoKey = new SettingItem();
	ISettingItem item_AutoRelockTimer = new SettingItem();
	ISettingItem item_RadarVolume = new SettingItem();
	ISettingItem item_RadarDisplay = new SettingItem();
	ISettingItem item_RadarDistance = new SettingItem();
	ISettingItem item_RadarFrontDistance = new SettingItem();
	ISettingItem item_SmokeSensitivity = new SettingItem();
	ISettingItem item_ScreenColor = new SettingItem();
	ISettingItem item_ScreenOilUnit = new SettingItem();
	//下车时驾驶员座椅滑动调节
	ISettingItem item_0x8330 = new SettingItem();
	ISettingItem item_PanoramaSetting = new SettingItem();
	ISettingItem item_CameraSetting = new SettingItem();
	ISettingItem item_ElectricityDoor = new SettingItem();
	ISettingItem item_Convenient_Service = new SettingItem();
	ISettingItem item_Exterior_Light_Off_Time = new SettingItem();
	ISettingItem item_CarLanguage = new SettingItem();
	ISettingItem item_TACHOMETER_SET = new SettingItem();
	// 右视开关，与协议无关：打开右视开关的时候才支持右视切换。
	// 因为有的车 打右转向等 也出发了 右视。但他的车不带右视功能的（作用）
	ISettingItem item_right_vedio = new SettingItem();
	/////车速&转速主动上报间隔////////////V2.37开始取消此功能
	ISettingItem item_rotation_time = new SettingItem();
	ISettingItem item_speed_time = new SettingItem();

	//
	ISettingItem itemAirInfoShow = new SettingItem();

	ISettingItem item_steering_stem=new SettingItem();
	ISettingItem item_touch_panel_feedback=new SettingItem();
	ISettingItem item_left_front_seat_temp_auto=new SettingItem();
	ISettingItem item_right_front_seat_temp_auto=new SettingItem();
	ISettingItem item_time_set=new SettingItem();
	ISettingItem item_time_info=new SettingItem();
	ISettingItem item_eq_position = new SettingItem();

	ISettingItem item_wireless_lock = new SettingItem();
	ISettingItem item_driver_position = new SettingItem();
	ISettingItem item_0x3A = new SettingItem();//氛围灯设置
	ISettingItem item_0x3B = new SettingItem();//氛围灯亮度设置
	ISettingItem item_0x3C = new SettingItem();// 脚窝灯亮度
	ISettingItem item_0x34 = new SettingItem();
	ISettingItem item_0x35 = new SettingItem();
	ISettingItem item_0x36 = new SettingItem();
	ISettingItem item_0x37 = new SettingItem();

	ISettingItem item_0x3E = new SettingItem();
	ISettingItem item_0xC603 = new SettingItem();
	ISettingItem item_0xC605 = new SettingItem();
	ISettingItem item_0xC606 = new SettingItem();
	ISettingItem item_0xC607 = new SettingItem();
	ISettingItem item_0xC608 = new SettingItem();
	ISettingItem item_0x8333 = new SettingItem();
	ISettingItem item_0x8370 = new SettingItem();
	ISettingItem item_0x8364 = new SettingItem();
	ISettingItem item_0x8327 = new SettingItem();
	ISettingItem item_0x8328 = new SettingItem();
	ISettingItem item_0x8329 = new SettingItem();
	ISettingItem item_0x833d = new SettingItem();

	ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
	IMenuItem menuSetting = new MenuItem();

	private void initSetting() {
		Object[][] rotation_time= {{"0"}
						, {"000000"  }};
		item_rotation_time.setItemDialogObject(rotation_time);
		item_rotation_time.setItemTitleRid(R.string.bnr_ford_rotation_time);
		item_rotation_time.setItemTitle(getStr(R.string.bnr_ford_rotation_time));
		item_rotation_time.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_rotation_time.setItemIndexMax(255);
		item_rotation_time.setItemIndexMin(0);
		item_rotation_time.setUnit("ms");
		Object[][] speed_time= {{"0"}
				, {"000000"  }};
		item_speed_time.setItemDialogObject(speed_time);
		item_speed_time.setItemTitleRid(R.string.bnr_ford_speed_time);
		item_speed_time.setItemTitle(getStr(R.string.bnr_ford_speed_time));
		item_speed_time.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_speed_time.setItemIndexMax(255);
		item_speed_time.setItemIndexMin(0);
		item_speed_time.setUnit("ms");

		item_Auto_Lock_By_Speed.setItemTitle(getStr(R.string.E_Auto_Speed));
		String[][] str_sport = { { getStr(R.string.OFF), getStr(R.string.ON) },
				{ "83020000", "83020001" } };
		item_Auto_Lock_By_Speed.setItemDialogStr(str_sport);

		item_Auto_Lock_By_Shift_FromP
				.setItemTitle(getStr(R.string.E_Auto_From_P));
		String[][] str_light = { { getStr(R.string.OFF), getStr(R.string.ON) },
				{ "83020100", "83020101" } };
		item_Auto_Lock_By_Shift_FromP.setItemDialogStr(str_light);

		item_Auto_Unlock_By_Shift_ToP
				.setItemTitle(getStr(R.string.E_Auto_To_P));
		String[][] ford_msg = { { getStr(R.string.OFF), getStr(R.string.ON) },
				{ "83020200", "83020201" } };
		item_Auto_Unlock_By_Shift_ToP.setItemDialogStr(ford_msg);

		item_Remote_2Press_Unlock
				.setItemTitle(getStr(R.string.E_Remote_2_Press_Unlock));
		String[][] warn = { { getStr(R.string.OFF), getStr(R.string.ON) },
				{ "83020300", "83020301" } };
		item_Remote_2Press_Unlock.setItemDialogStr(warn);

		item_DayTime_Running_light
				.setItemTitle(getStr(R.string.daytime_driving_light));
		String[][] str_parkingaid = {
				{ getStr(R.string.OFF), getStr(R.string.ON) },
				{ "83020400", "83020401" } };
		item_DayTime_Running_light.setItemDialogStr(str_parkingaid);

		item_Lock_Unlock_Feedback_Tone
				.setItemTitle(getStr(R.string.E_Lock_Unlock_Feedback_By_l));
		String[][] str_video_zoom = {
				{ getStr(R.string.zero), getStr(R.string.minute_oil_1),
						getStr(R.string.minute_oil_2),
						getStr(R.string.minute_oil_3),
						getStr(R.string.minute_oil_4),
						getStr(R.string.minute_oil_5),
						getStr(R.string.minute_oil_6),
						getStr(R.string.minute_oil_7),},
				{ "83020500", "83020501", "83020502", "83020503", "83020504",
						"83020505", "83020506","83020507" } };
		item_Lock_Unlock_Feedback_Tone.setItemDialogStr(str_video_zoom);

		item_HeadLamps_On_Sensitivity
				.setItemTitle(getStr(R.string.headlight_on_sensitivity));
		String[][] dialogStr_0x8306 = {
				{ getStr(R.string.zero), getStr(R.string.minute_oil_1),
						getStr(R.string.minute_oil_2),
						getStr(R.string.minute_oil_3),
						getStr(R.string.minute_oil_4), },
				{ "83020600", "83020601", "83020602", "83020603", "83020604" } };
		String[][] dialogStr_0x8306_1 = {
				{ getStr(R.string.HDF1_f2), getStr(R.string.HDF1_f1),
						getStr(R.string.HDF1_0),
						getStr(R.string.HDF1_1),
						getStr(R.string.HDF1_2), },
				{ "83020600", "83020601", "83020602", "83020603", "83020604" } };


		if (AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_H == CanApp.getCanBusType()
		|| AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_T == CanApp.getCanBusType()
		|| AutoCanBusType.eCBT_RAISE_TOYOTA_22LUFANG == CanApp.getCanBusType()
		|| AutoCanBusType.eCBT_RAISE_TOYOTA_Veloz ==  CanApp.getCanBusType()
		|| AutoCanBusType.eCBT_RAISE_TOYOTA_22_23_Voxy == CanApp.getCanBusType()
		|| AutoCanBusType.eCBT_RAISE_TOYOTA_23_VOXY_Low == CanApp.getCanBusType()
		|| AutoCanBusType.eCBT_RAISE_TOYOTA_23_VOXY == CanApp.getCanBusType()) {
			item_HeadLamps_On_Sensitivity.setItemDialogStr(dialogStr_0x8306_1);
		}else{
			item_HeadLamps_On_Sensitivity.setItemDialogStr(dialogStr_0x8306);

		}
		item_HeadLamps_Auto_Off_Timer
				.setItemTitle(getStr(R.string.E_HeadLamps_Auto_off));
		String[][] headLamps_Auto_Off_Timer = {
				{ getStr(R.string.OFF), getStr(R.string.Peugeot_30seconds),
						getStr(R.string.Peugeot_60seconds),
						getStr(R.string.time90s), },
				{ "83020700", "83020701", "83020702", "83020703" } };
		item_HeadLamps_Auto_Off_Timer
				.setItemDialogStr(headLamps_Auto_Off_Timer);

		item_Inside_Light_Off_Time
				.setItemTitle(getStr(R.string.E_Light_Open_Close_Time));
		String[][] mile_unit = {
				{ getStr(R.string.OFF), getStr(R.string.Peugeot_7seconds),
						getStr(R.string.Peugeot_15seconds),
						getStr(R.string.Peugeot_30seconds) },
				{ "83020C00", "83020C01", "83020C02", "83020C03", } };
		item_Inside_Light_Off_Time.setItemDialogStr(mile_unit);

		item_Key_2Press_Unlock
				.setItemTitle(getStr(R.string.E_Key_2_Press_Unlock));
		String[][] split_screen = {
				{ getStr(R.string.OFF), getStr(R.string.ON) },
				{ "83020D00", "83020D01" } };
		item_Key_2Press_Unlock.setItemDialogStr(split_screen);

		item_Driver_Side_Door_Open_Unlock
				.setItemTitle(getStr(R.string.E_Open_Door_main));
		String[][] env_light = { { getStr(R.string.OFF), getStr(R.string.ON) },
				{ "83020E00", "83020E01" } };
		item_Driver_Side_Door_Open_Unlock.setItemDialogStr(env_light);

		item_Smart_Door_Unlock.setItemTitle(getStr(R.string.E_Open_Door_Auto));
		String[][] str_language = {
				{ getStr(R.string.toyota_all_seats),
						getStr(R.string.toyota_driving_seats) },
				{ "83020F00", "83020F01" } };
		item_Smart_Door_Unlock.setItemDialogStr(str_language);

		item_SmartLock_OneKeyStart
				.setItemTitle(getStr(R.string.E_Lock_And_One_Start));
		String[][] str_beep = { { getStr(R.string.OFF), getStr(R.string.ON) },
				{ "83021000", "83021001" } };
		item_SmartLock_OneKeyStart.setItemDialogStr(str_beep);

		item_Lock_Unlock_Light_Feedback
				.setItemTitle(getStr(R.string.hw_toyota_Lock_Emergency_Lights_On));
		String[][] rain_sensor = {
				{ getStr(R.string.OFF), getStr(R.string.ON) },
				{ "83021100", "83021101" } };
		item_Lock_Unlock_Light_Feedback.setItemDialogStr(rain_sensor);

		item_AirWithAutoKey
				.setItemTitle(getStr(R.string.hw_toyota_AutoKey_Link_HVAC));
		String[][] airWithAutoKey = {
				{ getStr(R.string.OFF), getStr(R.string.ON) },
				{ "83021200", "83021201" } };
		item_AirWithAutoKey.setItemDialogStr(airWithAutoKey);

		item_RecycleWithAutoKey
				.setItemTitle(getStr(R.string.hw_toyota_AutoKey_Link_Cycle));
		String[][] recycleWithAutoKey = {
				{ getStr(R.string.OFF), getStr(R.string.ON) },
				{ "83021300", "83021301" } };
		item_RecycleWithAutoKey.setItemDialogStr(recycleWithAutoKey);

		item_AutoRelockTimer.setItemTitle(getStr(R.string.E_AutoRelock));
		//V2.37以前的协议显示和反控不统一，分别为120s 90s，参照比纳瑞丰田90s
		String[][] autoRelockTimer = {
				{ getStr(R.string.OFF), getStr(R.string.Peugeot_30seconds),
						getStr(R.string.Peugeot_60seconds),
						getStr(R.string.time90s)},
				{ "83021400", "83021401", "83021402", "83021403"} };
		item_AutoRelockTimer.setItemDialogStr(autoRelockTimer);

		item_RadarVolume.setItemTitle(getStr(R.string.radar_volume));
		String[][] radarVolume = {
				{ getStr(R.string.minute_oil_1), getStr(R.string.minute_oil_2),
						getStr(R.string.minute_oil_3),
						getStr(R.string.minute_oil_4),
						getStr(R.string.minute_oil_5), },
				{ "83021501", "83021502", "83021503", "83021504", "83021505" } };
		item_RadarVolume.setItemDialogStr(radarVolume);

		item_RadarDisplay.setItemTitle(getStr(R.string.ParkAssistSwitch));
		String[][] radarDisplay = {
				{ getStr(R.string.OFF), getStr(R.string.ON) },
				{ "83021600", "83021601" } };
		item_RadarDisplay.setItemDialogStr(radarDisplay);

		item_RadarDistance.setItemTitle(getStr(R.string.RadarDistance_rear));
		String[][] radarDistance = {
				{ getStr(R.string.near), getStr(R.string.far) },
				{ "83021700", "83021701" } };
		item_RadarDistance.setItemDialogStr(radarDistance);

		item_RadarFrontDistance
				.setItemTitle(getStr(R.string.RadarFrontDistance));
		String[][] radarFrontDistance = {
				{ getStr(R.string.near), getStr(R.string.far) },
				{ "83021702", "83021703" } };
		item_RadarFrontDistance.setItemDialogStr(radarFrontDistance);

		item_SmokeSensitivity.setItemTitle(getStr(R.string.smoke_sensor_sensitivity));
		String[][] smokeSensitivity = {
				{ "1","2","3","4","5","6","7" },
				{ "83021801", "83021802","83021803", "83021804",
						"83021805", "83021806","83021807",}
		};
		item_SmokeSensitivity.setItemDialogStr(smokeSensitivity);

		item_ScreenColor.setItemTitle(getStr(R.string.DisplayColor));
		String[][] screenColor = {
				{ getStr(R.string.ClearBlue), getStr(R.string.ClearTurquoise),
						getStr(R.string.DeepOrange),
						getStr(R.string.RadiantOrange) },
				{ "83023800", "83023801", "83023802", "83023803" } };
		item_ScreenColor.setItemDialogStr(screenColor);

		item_ScreenOilUnit.setItemTitle(getStr(R.string.Peugeot_OilUnit));
		String[][] screenOilUnit = {
				{ getStr(R.string.raise_oil_unit_mgp), getStr(R.string.kmL),
						getStr(R.string.L100km) },
				{ "83022400", "83022401", "83022402" } };
		item_ScreenOilUnit.setItemDialogStr(screenOilUnit);

		item_0x8330.setItemTitle(getStr(R.string.left_heat_stem));
		String[][] dialogStr_0x8330 = {
				{ getStr(R.string.OFF),getStr(R.string.left_part_move), getStr(R.string.left_all_move)
						 },
				{ "83021D00", "83021D01", "83021D02" } };
		item_0x8330.setItemDialogStr(dialogStr_0x8330);

		item_CameraSetting.setItemTitle(getStr(R.string.reverse_trajectory));
		String[][] cameraSetting = {
				{ getStr(R.string.reverse_trajectory_1),
						getStr(R.string.reverse_trajectory_2),
						getStr(R.string.reverse_trajectory_3) },
				{ "83022200", "83022201", "83022202" } };
		item_CameraSetting.setItemDialogStr(cameraSetting);

		item_PanoramaSetting.setItemTitle(getStr(R.string.panorama_trajectory));
		String[][] panorama = {
				{ getStr(R.string.panorama_trajectory_1),
						getStr(R.string.panorama_trajectory_2),
						getStr(R.string.panorama_trajectory_3),
						getStr(R.string.panorama_trajectory_4),
						getStr(R.string.panorama_trajectory_5),
						getStr(R.string.panorama_trajectory_6),
						getStr(R.string.panorama_trajectory_7) },
				{ "83022100", "83022101", "83022102", "83022103", "83022104",
						"83022105", "83022106" } };
		item_PanoramaSetting.setItemDialogStr(panorama);

		item_ElectricityDoor.setItemTitle(getStr(R.string.E_AUTOTrunk));
		String[][] electricityDoor = {
				{ getStr(R.string.minute_oil_1), getStr(R.string.minute_oil_2),
						getStr(R.string.minute_oil_3),
						getStr(R.string.minute_oil_4),
						getStr(R.string.minute_oil_5) },
				{ "83022300", "83022301", "83022302", "83022303", "83022304" } };
		item_ElectricityDoor.setItemDialogStr(electricityDoor);

		item_Convenient_Service
				.setItemTitle(getStr(R.string.convenient_service));
		String[][] convenient_Service = {
				{ getStr(R.string.OFF), getStr(R.string.ON),
						getStr(R.string.convenient_service_1) },
				{ "83022500", "83022501", "83022502" } };
		item_Convenient_Service.setItemDialogStr(convenient_Service);

		item_Exterior_Light_Off_Time
				.setItemTitle(getStr(R.string.hw_toyota_Exterior_Light_Off_Time));
		String[][] autoDoorLock = {
				{ getStr(R.string.OFF), getStr(R.string.Peugeot_7seconds),
						getStr(R.string.Peugeot_15seconds),
						getStr(R.string.Peugeot_30seconds) },
				{ "83020C04", "83020C05", "83020C06", "83020C07", } };
		item_Exterior_Light_Off_Time.setItemDialogStr(autoDoorLock);

		item_CarLanguage.setItemTitle(getStr(R.string.CarLanguage));
		String[][] language = {
				{ getStr(R.string.Chinese), getStr(R.string.ChineseTW),
						getStr(R.string.bnr_lang_english_uk),getStr(R.string.German),
						getStr(R.string.French),getStr(R.string.Spanish),
						getStr(R.string.Italian), getStr(R.string.Portuguese),
						getStr(R.string.Dutch), getStr(R.string.Swedish),
						getStr(R.string.Norwegian), getStr(R.string.danish),
						getStr(R.string.Russian), getStr(R.string.finnish),
						getStr(R.string.greek), getStr(R.string.Polish),
						getStr(R.string.ykpaihcbka), getStr(R.string.Turkish),
						getStr(R.string.magyar), getStr(R.string.cesky),
						getStr(R.string.slovak), getStr(R.string.romanian),
						getStr(R.string.bnr_lang_english_us),getStr(R.string.raise_language_arabic),
						getStr(R.string.str_valance),getStr(R.string.tailand),
						getStr(R.string.viet),getStr(R.string.Indonesian),getStr(R.string.Malaysian)},
				{ "83022600", "83022601",
						"83022602", "83022603",
						"83022604", "83022605",
						"83022606", "83022607",
						"83022608", "83022609",
						"8302260A", "8302260B",
						"8302260C", "8302260D",
						"8302260E", "8302260F",
						"83022610", "83022611",
						"83022612", "83022613",
						"83022614", "83022615",
						"83022616", "83022617",
						"83022618", "83022619",
						"8302261A", "8302261B","8302261C"} };
		item_CarLanguage.setItemDialogStr(language);

		item_TACHOMETER_SET.setItemTitle(getStr(R.string.honda_TACHOMETER_SET));
		String[][] TACHOMETER = {
				{ getStr(R.string.DD_South), getStr(R.string.DD_Southwest),
						getStr(R.string.DD_west),
						getStr(R.string.DD_Northwest),
						getStr(R.string.DD_North),
						getStr(R.string.DD_Northeast),
						getStr(R.string.DD_East),
						getStr(R.string.DD_Southeast),
						getStr(R.string.TD_South),
						getStr(R.string.TD_Southwest),
						getStr(R.string.TD_west),
						getStr(R.string.TD_Northwest),
						getStr(R.string.TD_North),
						getStr(R.string.TD_Northeast),
						getStr(R.string.TD_East), getStr(R.string.TD_Southeast) },
				{ "83023000", "83023001", "83023002", "83023003", "83023004",
						"83023005", "83023006", "83023007", "83023080",
						"83023081", "83023082", "83023083", "83023084",
						"83023085", "83023086", "83023087" } };
		item_TACHOMETER_SET.setItemDialogStr(TACHOMETER);

		String[][] right_vedio = {
				{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
				{ "", "" } };
		int value = (Integer) mSharedPreferencesUtil.get("honda_right_vedio", 0);
		item_right_vedio.setItemDialogStr(right_vedio);
		item_right_vedio.setItemIndex(value);
		mHaveRightVedio = value;
		item_right_vedio.setItemTitle(getStr(R.string.honda_right_video));
		item_right_vedio.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);

		//丰田所有车型，空调信息显示
		itemAirInfoShow.setItemTitle(getStr(R.string.show_air_info));
		String[][] strAirShow = {
				{getStr(R.string.xbs_hide), getStr(R.string.xbs_show)},
				{"83023200", "83023201"},
		};
		itemAirInfoShow.setItemDialogStr(strAirShow);
		int airStatus = (Integer) mSharedPreferencesUtil.get("raise_toyota_air_status", 0);
		itemAirInfoShow.setItemIndex(airStatus);

		item_steering_stem.setItemTitle(getStr(R.string.steering_stem));
		String[][] steering_stem = {
				{getStr(R.string.close), getStr(R.string.Tilt_And_Expansion) ,
				 getStr(R.string.Tilt_only), getStr(R.string.Expansion_only)},
				{"83021C00", "83021C01", "83021C02", "83021C03"},
		};
		item_steering_stem.setItemDialogStr(steering_stem);

		item_touch_panel_feedback.setItemTitle(getStr(R.string.str_touch_panel_feedback));
		String[][] touch_panel_feedback = {
				{"0","1","2","3"},
				{"83021900", "83021901", "83021902", "83021903"},
		};
		item_touch_panel_feedback.setItemDialogStr(touch_panel_feedback);

		item_left_front_seat_temp_auto.setItemTitle(getStr(R.string.left_front_seat_temp_auto));
		String[][] left_front_seat_temp_auto = {
				{"-2","-1","0","+1","+2"},
				{"83021A03","83021A04","83021A05","83021A06","83021A07"},
		};
		item_left_front_seat_temp_auto.setItemDialogStr(left_front_seat_temp_auto);

		item_right_front_seat_temp_auto.setItemTitle(getStr(R.string.right_front_seat_temp_auto));
		String[][] right_front_seat_temp_auto = {
				{"-2","-1","0","+1","+2"},
				{"83021B03","83021B04","83021B05","83021B06","83021B07"},
		};
		item_right_front_seat_temp_auto.setItemDialogStr(right_front_seat_temp_auto);

		item_time_set.setItemTitle(getStr(R.string.hw_mzd_conset_time));
		String[][] time_set = {
				{getStr(R.string.hw_mzd_conset_min)+"+",getStr(R.string.hw_mzd_conset_min)+"-",getStr(R.string.str_minute_reset),
						getStr(R.string.hw_mzd_conset_hour)+"+",getStr(R.string.hw_mzd_conset_hour)+"-",
						getStr(R.string.hw_mzd_gps_automatic_adjustment)+getStr(R.string.raise_hd_on),
						getStr(R.string.hw_mzd_gps_automatic_adjustment)+getStr(R.string.raise_hd_off)},
				{"83024101","83024102","83024103","83024110","83024111","83024120","83024121"},
		};
		item_time_set.setItemDialogStr(time_set);

		item_eq_position.setItemTitle(getStr(R.string.str_eq_position));
		String[][] str_eq_position = {
				{getStr(R.string.ALL),getStr(R.string.str_forward)
					,getStr(R.string.str_rear),getStr(R.string.Driver)},
				{"84020C00","84020C01","84020C02","84020C03"},
		};
		item_eq_position.setItemDialogStr(str_eq_position);

		item_driver_position.setItemTitle(getStr(R.string.str_main_position));
		String[][] str_driver_position = {
				{getStr(R.string.str_left),getStr(R.string.str_right)},
				{"83023900","83023901"},
		};
		item_driver_position.setItemDialogStr(str_driver_position);
		int valuePostion = (Integer)mSharedPreferencesUtil.get("raise_driver_position",0);
		item_driver_position.setItemIndex(valuePostion);

		item_0x3A.setItemTitle(getStr(R.string.hw_ford_envcolor));
		String[][] str_0x3A = {
				{getStr(R.string.LightColorSelection4),getStr(R.string.str_beige),getStr(R.string.yellow),getStr(R.string.golf_orange),getStr(R.string.golf_c_red),
				getStr(R.string.str_magenta),getStr(R.string.pink_red),getStr(R.string.purple),getStr(R.string.str_blue_purple),getStr(R.string.LightColorSelection3),
				getStr(R.string.light_blue),getStr(R.string.ClearTurquoise),getStr(R.string.green),getStr(R.string.str_light_green)},
				{"83023A00","83023A01","83023A02","83023A03","83023A04","83023A05","83023A06","83023A07","83023A08","83023A09","83023A0A","83023A0B","83023A0C","83023A0D"}
		};
		item_0x3A.setItemDialogStr(str_0x3A);

		item_0x3B.setItemTitle(getStr(R.string.hw_chAn_atmos_light));
		String[][] str_0x3B = {
				{getStr(R.string.OFF),getStr(R.string.raise_nis_level_1),getStr(R.string.raise_nis_level_2),getStr(R.string.raise_nis_level_3)},
				{"83023B00","83023B01","83023B02","83023B03"}
		};
		item_0x3B.setItemDialogStr(str_0x3B);
		item_0x3C.setItemTitle(getStr(R.string.Foot_socket_light_brightness));
		String[][] str_0x3C = {
				{getStr(R.string.OFF),getStr(R.string.raise_nis_level_1),getStr(R.string.raise_nis_level_2),getStr(R.string.raise_nis_level_3),getStr(R.string.raise_nis_level_4)
						,getStr(R.string.raise_nis_level_5),getStr(R.string.raise_nis_level_6),getStr(R.string.raise_nis_level_7),getStr(R.string.raise_nis_level_8),getStr(R.string.raise_nis_level_9)},
				{"83023C00","83023C01","83023C02","83023C03","83023C04","83023C05","83023C06","83023C07","83023C08","83023C09"}
		};
		item_0x3C.setItemDialogStr(str_0x3C);

		item_0x34.setItemTitle(getStr(R.string.GolfDriveMode));
		String[][] str_0x34 = {
				{getStr(R.string.kmrRevesinglin2),getStr(R.string.economic),getStr(R.string.sports),getStr(R.string.jeep_custom)},
				{"83023401","83023402","83023403","83023404"}
		};
		item_0x34.setItemDialogStr(str_0x34);

		item_0x35.setItemTitle(getStr(R.string.power_system_set));
		String[][] str_0x35 = {
				{getStr(R.string.kmrRevesinglin2),getStr(R.string.economic),getStr(R.string.sports)},
				{"83023501","83023502","83023503"}
		};
		item_0x35.setItemDialogStr(str_0x35);

		item_0x36.setItemTitle(getStr(R.string.raise_vw_div_trun));
		String[][] str_0x36 = {
				{getStr(R.string.kmrRevesinglin2),getStr(R.string.sports)},
				{"83023601","83023602"}
		};
		item_0x36.setItemDialogStr(str_0x36);

		item_0x37.setItemTitle(getStr(R.string.hw_gm_air_mode));
		String[][] str_0x37 = {
				{getStr(R.string.kmrRevesinglin2),getStr(R.string.economic)},
				{"83023701","83023702"}
		};
		item_0x37.setItemDialogStr(str_0x37);

		item_0x3E.setItemTitle(getStr(R.string.smart_scene));
		String[][] str_0x3E = {
				{getStr(R.string.alert_mode),getStr(R.string.do_not_disturb_mode),getStr(R.string.default_mode_RI),getStr(R.string.ventilate_mode_RI),getStr(R.string.smoking_mode),
						getStr(R.string.harsh_weather_mode),getStr(R.string.quick_cool_mode),getStr(R.string.quick_warm_mode)},
				{"83023E01","83023E02","83023E03","83023E04","83023E05","83023E06","83023E07","83023E08"}
		};
		item_0x3E.setItemDialogStr(str_0x3E);

		item_0xC603.setItemTitle(getStr(R.string.str_screen_size_set));
		String[][] str_0xC603 = {
				{getStr(R.string.str_set_default),"1","2","3","4","5"},
				{"", "", "", "", "", "", }
		};
		item_0xC603.setItemDialogStr(str_0xC603);

		item_0xC605.setItemTitle(getStr(R.string.str_ahd_mode_setting));
		String[][] str_0xC605 = {
				{getStr(R.string.str_center_display),getStr(R.string.str_full_screen_display)},
				{"", ""}
		};
		item_0xC605.setItemDialogStr(str_0xC605);

		item_0xC606.setItemTitle(getStr(R.string.str_ahd_resolution_setting));
		String[][] str_0xC606 = {
				{"1920x1080@30Hz", "1920x1080@25Hz","1280x720@30HZ","1280x720@25HZ"},
				{"", "", "", ""}
		};
		item_0xC606.setItemDialogStr(str_0xC606);

		item_0xC607.setItemTitle(getStr(R.string.str_ahd_horizontal_value));
		item_0xC607.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		String str07 = (String) mSharedPreferencesUtil.get("raise_ahd_horizontal", "+0");
		item_0xC607.setShowValue(str07);

		item_0xC608.setItemTitle(getStr(R.string.str_ahd_vertical_value));
		item_0xC608.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		String str08 = (String) mSharedPreferencesUtil.get("raise_ahd_vertical", "+0");
		item_0xC608.setShowValue(str08);

		item_0x8333.setItemTitle(getStr(R.string.pvm_sounds));
		String[][] str_0x8333 = {
				{getStr(R.string.OFF),getStr(R.string.ON)},
				{"83023300", "83023301"}
		};
		item_0x8333.setItemDialogStr(str_0x8333);

		item_0x8370.setItemTitle(getStr(R.string.corner_radar));
		String[][] str_0x8370 = {
				{getStr(R.string.OFF),getStr(R.string.ON)},
				{"83027000", "83027001"}
		};
		item_0x8370.setItemDialogStr(str_0x8370);

		item_0x8364.setItemTitle(getStr(R.string.IPA_upgrade_device));
		String[][] str_0x8364 = {
				{getStr(R.string.default_CANBox),getStr(R.string.upgrade_device1)},
				{"83026400", "83026401"}
		};
		item_0x8364.setItemDialogStr(str_0x8364);

		item_0x8327.setItemTitle(getStr(R.string.Remote_Lock_When_Door_Opens));
		String[][] str_0x8327 = {
				{getStr(R.string.OFF),getStr(R.string.ON)},
				{"83022700", "83022701"}
		};
		item_0x8327.setItemDialogStr(str_0x8327);

		item_0x8328.setItemTitle(getStr(R.string.raise_hd_door_auto_lock));
		String[][] str_0x8328 = {
				{getStr(R.string.OFF),getStr(R.string.HDF1_LiandongP),getStr(R.string.raise_hd_veh_speed)},
				{"83022800", "83022801","83022802"}
		};
		item_0x8328.setItemDialogStr(str_0x8328);

		item_0x8329.setItemTitle(getStr(R.string.raise_hd_auto_door_unlock));
		String[][] str_0x8329 = {
				{getStr(R.string.OFF),getStr(R.string.hw_toyota_sub_diver_door_only),getStr(R.string.HDF1_LiandongP)},
				{"83022900", "83022901","83022902"}
		};
		item_0x8329.setItemDialogStr(str_0x8329);

		item_0x833d.setItemTitle(getStr(R.string.Automatic_Detection_and_Purification));
		String[][] str_0x833d = {
				{getStr(R.string.OFF),getStr(R.string.ON)},
				{"83023d00", "83023d01"}
		};
		item_0x833d.setItemDialogStr(str_0x833d);

		settingList.clear();

		if( isDomesticVersion() ) {
			int flag = (Integer) mSharedPreferencesUtil.get("raise_13crown_src_flag", 0);
			changeSrc(flag);

			item_src.setItemDialogStr(str_src);
			item_src.setItemIndex(value);
			item_src.setItemTitle(getStr(R.string.hw_str_src_change));
			item_src.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);

			settingList.clear();
			settingList=addToSettingItem(settingList, item_src);
		}

		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_LEXUS_17NX200){
			settingList = addToSettingItem(settingList, item_CarLanguage);
			settingList = addToSettingItem(settingList, item_Auto_Lock_By_Speed);
			settingList = addToSettingItem(settingList, item_Auto_Lock_By_Shift_FromP);
			settingList = addToSettingItem(settingList, item_Auto_Unlock_By_Shift_ToP);
			settingList = addToSettingItem(settingList, item_Remote_2Press_Unlock);
			settingList = addToSettingItem(settingList, item_DayTime_Running_light);
			settingList = addToSettingItem(settingList, item_Lock_Unlock_Feedback_Tone);
			settingList = addToSettingItem(settingList, item_HeadLamps_On_Sensitivity);
			settingList = addToSettingItem(settingList, item_HeadLamps_Auto_Off_Timer);
			settingList = addToSettingItem(settingList, item_Inside_Light_Off_Time);
			settingList = addToSettingItem(settingList, item_Key_2Press_Unlock);
			settingList = addToSettingItem(settingList, item_Driver_Side_Door_Open_Unlock);
			settingList = addToSettingItem(settingList, item_Smart_Door_Unlock);
			settingList = addToSettingItem(settingList, item_SmartLock_OneKeyStart);
			settingList = addToSettingItem(settingList, item_Lock_Unlock_Light_Feedback);
			settingList = addToSettingItem(settingList, item_AirWithAutoKey);
			settingList = addToSettingItem(settingList, item_RecycleWithAutoKey);
			settingList = addToSettingItem(settingList, item_AutoRelockTimer);
			settingList = addToSettingItem(settingList, item_RadarVolume);
			settingList = addToSettingItem(settingList, item_RadarDisplay);
			settingList = addToSettingItem(settingList, item_RadarDistance);
			settingList = addToSettingItem(settingList, item_RadarFrontDistance);
			settingList = addToSettingItem(settingList, item_SmokeSensitivity);
			settingList = addToSettingItem(settingList, item_ScreenColor);
			settingList = addToSettingItem(settingList, item_ScreenOilUnit);
			settingList = addToSettingItem(settingList, item_PanoramaSetting);
			settingList = addToSettingItem(settingList, item_CameraSetting);
			settingList = addToSettingItem(settingList, item_ElectricityDoor);
			settingList = addToSettingItem(settingList, item_Convenient_Service);
			settingList = addToSettingItem(settingList, item_Exterior_Light_Off_Time);
			settingList = addToSettingItem(settingList, item_right_vedio);
			settingList = addToSettingItem(settingList, itemAirInfoShow);
			settingList = addToSettingItem(settingList, item_steering_stem);
			settingList = addToSettingItem(settingList, item_touch_panel_feedback);
			settingList = addToSettingItem(settingList, item_left_front_seat_temp_auto);
			settingList = addToSettingItem(settingList, item_right_front_seat_temp_auto);
			settingList = addToSettingItem(settingList, item_time_set);
		}else {
			settingList = addToSettingItem(settingList, item_Auto_Lock_By_Speed);
			settingList = addToSettingItem(settingList, item_Auto_Lock_By_Shift_FromP);
			settingList = addToSettingItem(settingList, item_Auto_Unlock_By_Shift_ToP);
			settingList = addToSettingItem(settingList, item_Remote_2Press_Unlock);
			settingList = addToSettingItem(settingList, item_DayTime_Running_light);
			settingList = addToSettingItem(settingList, item_Lock_Unlock_Feedback_Tone);
			settingList = addToSettingItem(settingList, item_HeadLamps_On_Sensitivity);
			settingList = addToSettingItem(settingList, item_HeadLamps_Auto_Off_Timer);
			settingList = addToSettingItem(settingList, item_Inside_Light_Off_Time);
			settingList = addToSettingItem(settingList, item_Key_2Press_Unlock);
			settingList = addToSettingItem(settingList, item_Driver_Side_Door_Open_Unlock);
			settingList = addToSettingItem(settingList, item_Smart_Door_Unlock);
			settingList = addToSettingItem(settingList, item_SmartLock_OneKeyStart);
			settingList = addToSettingItem(settingList, item_Lock_Unlock_Light_Feedback);
			settingList = addToSettingItem(settingList, item_AirWithAutoKey);
			settingList = addToSettingItem(settingList, item_RecycleWithAutoKey);
			settingList = addToSettingItem(settingList, item_AutoRelockTimer);
			settingList = addToSettingItem(settingList, item_RadarVolume);
			settingList = addToSettingItem(settingList, item_RadarDisplay);
			settingList = addToSettingItem(settingList, item_RadarDistance);
			settingList = addToSettingItem(settingList, item_RadarFrontDistance);
			settingList = addToSettingItem(settingList, item_SmokeSensitivity);
			settingList = addToSettingItem(settingList, item_ScreenColor);
			settingList = addToSettingItem(settingList, item_ScreenOilUnit);
			settingList = addToSettingItem(settingList, item_PanoramaSetting);
			settingList = addToSettingItem(settingList, item_CameraSetting);
			settingList = addToSettingItem(settingList, item_ElectricityDoor);
			settingList = addToSettingItem(settingList, item_Convenient_Service);
			settingList = addToSettingItem(settingList, item_Exterior_Light_Off_Time);
			settingList = addToSettingItem(settingList, item_CarLanguage);
			settingList = addToSettingItem(settingList, item_0x8333);
			settingList = addToSettingItem(settingList, item_0x8370);
			settingList = addToSettingItem(settingList, item_0x8364);
			settingList = addToSettingItem(settingList, item_0x8327);
			settingList = addToSettingItem(settingList, item_0x8328);
			settingList = addToSettingItem(settingList, item_0x8329);
			settingList = addToSettingItem(settingList, item_right_vedio);
			settingList = addToSettingItem(settingList, itemAirInfoShow);

		}

		if (AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_H == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_ML == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_T == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_22LUFANG == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_Veloz == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_22_23_Voxy == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_23_Granvia == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_24_Camry == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_23_VOXY == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_23_VOXY_Low == CanApp.getCanBusType()) {
			settingList = addToSettingItem(settingList, item_0x8330);
		} else if (AutoCanBusType.eCBT_RAISE_TOYOTA_PRADO_T == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_20RAV4 == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_CHR_EV == CanApp.getCanBusType()) {
			settingList = addToSettingItem(settingList, item_TACHOMETER_SET);
		} else if (AutoCanBusType.eCBT_RAISE_LEXUS_17NX200 == CanApp.getCanBusType()
				|| carSort_5_all()
				|| carSort_1_high()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_24_Prado == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_PRADO_T == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_PRADO == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_T == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_ML == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_COROLLA == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_22LUFANG == CanApp.getCanBusType()) {
			settingList = addToSettingItem(settingList, item_eq_position);
			settingList = addToSettingItem(settingList, item_0x3E);
		}
		if (AutoCanBusType.eCBT_RAISE_TOYOTA_24_Camry == CanApp.getCanBusType()) {
			settingList = addToSettingItem(settingList, item_0x34);
			settingList = addToSettingItem(settingList, item_0x35);
			settingList = addToSettingItem(settingList, item_0x36);
			settingList = addToSettingItem(settingList, item_0x37);
			settingList = addToSettingItem(settingList, item_0x3E);
		}

		settingList = addToSettingItem(settingList, item_driver_position);
		settingList = addToSettingItem(settingList, item_0x3A);
		settingList = addToSettingItem(settingList, item_0x3B);
		settingList = addToSettingItem(settingList, item_0x3C);
		settingList = addToSettingItem(settingList, item_0xC603);
		settingList = addToSettingItem(settingList, item_0xC605);
		settingList = addToSettingItem(settingList, item_0xC606);
		settingList = addToSettingItem(settingList, item_0xC607);
		settingList = addToSettingItem(settingList, item_0xC608);

		if (AutoCanBusType.eCBT_RAISE_TOYOTA_24_Prado == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_23_VOXY == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_TOYOTA_23_VOXY_Low == CanApp.getCanBusType()) {
			settingList = addToSettingItem(settingList, item_0x833d);
		}
		menuSetting.setMenuTitle("setting");
		menuSetting.setSettingItem(settingList);

		allMenu = addToMenu(allMenu, menuSetting);
	}

	public boolean carSort_5_all(){
		switch (CanApp.getCanBusType()){
			case AutoCanBusType.eCBT_RAISE_TOYOTA_Prius_HOST:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_LS430:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_13CROWN:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P17:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_05_09REIZ_H:
			case AutoCanBusType.eCBT_RAISE_LEXUS_17NX200:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_1_LEXUS:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_19AVALON:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_LandCruiser:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_2006_LEXUS_IS_LOW:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_2006_LEXUS_IS_HIGH:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_06_12_ES_LOW:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_06_12_ES_HIGH:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_02_09_Proda_LOW:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_02_09_Proda_HIGH:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_09_LEXUS_RX_LOW:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_09_LEXUS_RX_HIGH:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_05_09_REIZ_LOW:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_05_09_REIZ_HIGH:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_LC100_LOW:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_LC100_HIGH:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_LS460_LOW:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_LS460_HIGH:
				return true;
			default:
				return false;
		}
	}

	public boolean carSort_5_high(){
		switch (CanApp.getCanBusType()){
			case AutoCanBusType.eCBT_RAISE_TOYOTA_05_09REIZ_H:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_1_LEXUS:
				return true;
			default:
				return false;
		}
	}

	public boolean carSort_1_high(){
		switch (CanApp.getCanBusType()){
			case AutoCanBusType.eCBT_RAISE_TOYOTA_23_VOXY:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_H:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_05_09REIZ_H:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_18_21_H:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_PRADO_T:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_21ASIANLION_H:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_18_H:
				return true;
			default:
				return false;
		}
	}

	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		// TODO Auto-generated method stub
		super.callBackSetClick(iSettingItem, which);
		if (iSettingItem.getItemTitle().equals(
				getStr(R.string.panorama_trajectory))) {
			item_PanoramaSetting.setItemIndex(which);
		} else if (iSettingItem.getItemTitle().equals(
				getStr(R.string.honda_TACHOMETER_SET))) {
			item_TACHOMETER_SET.setItemIndex(which);
		} else if (iSettingItem.getItemTitle().equals(
				getStr(R.string.honda_right_video))) {
			item_right_vedio.setItemIndex(which);
			mSharedPreferencesUtil.put("honda_right_vedio", which);
			mHaveRightVedio = which;
		} else if(iSettingItem.getItemTitle().equals(getStr(R.string.show_air_info))){
			itemAirInfoShow.setItemIndex(which);
			mSharedPreferencesUtil.put("raise_toyota_air_status", which);
		} else if (iSettingItem.getItemTitle().equals(getStr(R.string.hw_str_src_change))) {
			item_src.setItemIndex(which);
			mSharedPreferencesUtil.put("raise_13crown_src_flag", which);
			changeSrc(which);
		}else if(iSettingItem.getItemTitle().equals(getStr(R.string.hw_mzd_conset_time))){
			item_time_set.setItemIndex(which);
		}else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_eq_position))){
			item_eq_position.setItemIndex(which);
		} else if (iSettingItem.getItemTitle().equals(getStr(R.string.smart_scene))) {
			item_0x3E.setItemIndex(which);
		}else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_screen_size_set))) {
			iSettingItem.setItemIndex(which);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
			sendAHDdata(0,0);
		} else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_ahd_mode_setting))) {
			iSettingItem.setItemIndex(which);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
			sendAHDdata(0,0);
		} else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_ahd_resolution_setting))) {
			iSettingItem.setItemIndex(which);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
			sendAHDdata(0,0);
		}else if (iSettingItem.getItemTitle().equals(getStr(R.string.IPA_upgrade_device))) {
			item_0x8364.setItemIndex(which);
		}
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	@Override
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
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
	boolean key_press = false;
	boolean key_release = false;
	int right_v = 0;
	@Override
	public void sendStringCmd(String str) {
		byte[] cmdArr = null;
		cmdArr = ConvertHelper.hexString2ByteArray(str);
		sendCmdToCan(cmdArr, cmdArr.length);
		cmdArr = null;
	}

	private ImageButton imgv = null;
	private LinearLayout layout_360_ctrl = null;
	private RelativeLayout rav4_prado_avm = null;
	private Button btn_left_bottom = null;
	private Button btn_mid_bottom = null;
	private Button btn_right_bottom = null;
	private Button btn_left_top = null;
	private Button btn_mid_top = null;
	private Button btn_right_top = null;

	class ChangAnRadarOnClick implements RadarOnClick {
		@Override
		public void OnClick(View v, int value, boolean fromUser) {
			switch (v.getId()) {
		         case R.id.btn_rav4_prado_avm_left_top:
		             if((mCanbusData.m_bInAVM == 1)
		                 && ( AutoCanBusType.eCBT_RAISE_TOYOTA_PRADO_360 == CanApp.getCanBusType()
		                     || AutoCanBusType.eCBT_RAISE_TOYOTA_PRADO == CanApp.getCanBusType()
							 || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_21_SIENNA
					 		 || AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_H == CanApp.getCanBusType()
				             || AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_T == CanApp.getCanBusType()
							 || AutoCanBusType.eCBT_RAISE_TOYOTA_22LUFANG == CanApp.getCanBusType()
							 || AutoCanBusType.eCBT_RAISE_TOYOTA_Veloz ==  CanApp.getCanBusType()
							 || AutoCanBusType.eCBT_RAISE_TOYOTA_22_23_Voxy == CanApp.getCanBusType()
							 || AutoCanBusType.eCBT_RAISE_TOYOTA_23_Granvia == CanApp.getCanBusType()
							 || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_24_Camry
							 || AutoCanBusType.eCBT_RAISE_TOYOTA_23_VOXY == CanApp.getCanBusType()
							 || AutoCanBusType.eCBT_RAISE_TOYOTA_23_VOXY_Low == CanApp.getCanBusType())
					 		 || AutoCanBusType.eCBT_RAISE_TOYOTA_20RAV4==CanApp.getCanBusType()) {    //全景切入
		                 sendStringCmd("83022101");   //001
		             }
		             break;
	             case R.id.btn_rav4_prado_avm_left_bottom:
	                 Log.d("LWL", "ChangAnRadarOnClick btn_rav4_prado_avm_left_bottom");
	                  if((mCanbusData.m_bInAVM == 1)
	                          && ( AutoCanBusType.eCBT_RAISE_TOYOTA_PRADO_360 == CanApp.getCanBusType()
							  || AutoCanBusType.eCBT_RAISE_TOYOTA_PRADO == CanApp.getCanBusType()
							  || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_21_SIENNA
							  || AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_H == CanApp.getCanBusType()
			                  || AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_T == CanApp.getCanBusType()
							  || AutoCanBusType.eCBT_RAISE_TOYOTA_22LUFANG == CanApp.getCanBusType()
							  || AutoCanBusType.eCBT_RAISE_TOYOTA_Veloz ==  CanApp.getCanBusType()
							  || AutoCanBusType.eCBT_RAISE_TOYOTA_22_23_Voxy == CanApp.getCanBusType()
							  || AutoCanBusType.eCBT_RAISE_TOYOTA_23_Granvia == CanApp.getCanBusType()
							  || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_24_Camry
							  || AutoCanBusType.eCBT_RAISE_TOYOTA_23_VOXY == CanApp.getCanBusType()
							  || AutoCanBusType.eCBT_RAISE_TOYOTA_23_VOXY_Low == CanApp.getCanBusType())
							  ||AutoCanBusType.eCBT_RAISE_TOYOTA_20RAV4==CanApp.getCanBusType()) {    //全景切入
	                     sendStringCmd("83022102");   //010
	                  }else {
	                      sendStringCmd("83022104");   //100 
	                  }
	                  break;	    
                 case R.id.btn_rav4_prado_avm_mid_bottom:
                     if(AutoCanBusType.eCBT_RAISE_TOYOTA_PRADO_360 == CanApp.getCanBusType()
                        	 || AutoCanBusType.eCBT_RAISE_TOYOTA_PRADO == CanApp.getCanBusType()
							 || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_21_SIENNA
							 || AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_H == CanApp.getCanBusType()
		                     || AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_T == CanApp.getCanBusType()
							 || AutoCanBusType.eCBT_RAISE_TOYOTA_22LUFANG == CanApp.getCanBusType()
							 || AutoCanBusType.eCBT_RAISE_TOYOTA_Veloz ==  CanApp.getCanBusType()
							 || AutoCanBusType.eCBT_RAISE_TOYOTA_22_23_Voxy == CanApp.getCanBusType()
							 || AutoCanBusType.eCBT_RAISE_TOYOTA_23_Granvia == CanApp.getCanBusType()
							 || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_24_Camry
							 || AutoCanBusType.eCBT_RAISE_TOYOTA_23_VOXY == CanApp.getCanBusType()
							 || AutoCanBusType.eCBT_RAISE_TOYOTA_23_VOXY_Low == CanApp.getCanBusType()
							 ||AutoCanBusType.eCBT_RAISE_TOYOTA_20RAV4==CanApp.getCanBusType()) {
                         sendStringCmd("83022107");   //111 
                     }
                     break;
                 case R.id.btn_rav4_prado_avm_right_bottom:
                     if((mCanbusData.m_bInAVM == 0)
                             && ( AutoCanBusType.eCBT_RAISE_TOYOTA_PRADO_360 == CanApp.getCanBusType()
                                 || AutoCanBusType.eCBT_RAISE_TOYOTA_PRADO == CanApp.getCanBusType()
							     || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_21_SIENNA
							 	 || AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_H == CanApp.getCanBusType()
		                     || AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_T == CanApp.getCanBusType()
							 || AutoCanBusType.eCBT_RAISE_TOYOTA_22LUFANG == CanApp.getCanBusType()
							 || AutoCanBusType.eCBT_RAISE_TOYOTA_Veloz ==  CanApp.getCanBusType()
							 || AutoCanBusType.eCBT_RAISE_TOYOTA_22_23_Voxy == CanApp.getCanBusType()
							 || AutoCanBusType.eCBT_RAISE_TOYOTA_23_Granvia == CanApp.getCanBusType()
							 || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_24_Camry
							 || AutoCanBusType.eCBT_RAISE_TOYOTA_23_VOXY == CanApp.getCanBusType()
							 || AutoCanBusType.eCBT_RAISE_TOYOTA_23_VOXY_Low == CanApp.getCanBusType())
							 ||AutoCanBusType.eCBT_RAISE_TOYOTA_20RAV4==CanApp.getCanBusType()) {    //倒挡切入
                         sendStringCmd("83022103");   //001
                     }
                     break;	                  
	                  
			case R.id.camera_change: {
			}
				break;
			case R.id.crtl_360_left:
				sendStringCmd("83020A03");
				break;
			case R.id.crtl_360_right:
				sendStringCmd("83020A04");
				break;
			case R.id.crtl_360_vision_set:
				sendStringCmd("83020A05");
				break;
			case R.id.crtl_360_rear:
				sendStringCmd("83020A02");
				break;
			case R.id.crtl_360_front:
				sendStringCmd("83020A01");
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
	private static final int RETURN_HOME = 3;
	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub
		switch (msg.what) {
			case DISMISS_ICON: 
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
			case RETURN_HOME:
				if(Util.isForeground(mServiceContext, "CanActivity") && flag_auto_eq == 1){
					PerformSWCKey(OpandoraKeyIndex.KEY_UICC_HOME);
					flag_auto_eq = 0;
				}
				break;
		}
	}

	ArrayList<ICarInfoItem> myCarInfoList = null;
	@Override
	public ArrayList<ICarInfoItem> getCarInfoList() {
		return myCarInfoList;
	}

	ICarInfoItem item_power_cons_unit = new CarInfoItem();
	ICarInfoItem item_power_cons = new CarInfoItem();
	ICarInfoItem item_instance = new CarInfoItem();
	ICarInfoItem item_mile = new CarInfoItem();

	private void ReadCarMsg(byte[] pData, int size) {
		if (myCarInfoList == null) {
			myCarInfoList = new ArrayList<ICarInfoItem>();
		}

		item_power_cons_unit.setTitle(getStr(R.string.power_cons)+"-"+getStr(R.string.bnr_jp_unit));
		if(pData[2] == 0) {
			mCanbusData.m_power_cons_unit = " KWh/100km";
		}else if(pData[2] == 1) {
			mCanbusData.m_power_cons_unit = " KWh/km";
		}
		item_power_cons_unit.setValue(mCanbusData.m_power_cons_unit);
		if(!myCarInfoList.contains(item_power_cons_unit)) {
			myCarInfoList.add(item_power_cons_unit);
		}

		item_power_cons.setTitle(getStr(R.string.power_cons));
		if(Util.get2byteToInt(pData[3],pData[4]) > 300) {
			item_power_cons.setValue("30+ " + mCanbusData.m_power_cons_unit);
		}else  {
			item_power_cons.setValue(Util.get2byteToInt(pData[3],pData[4])*0.1f + mCanbusData.m_power_cons_unit);
		}
		if(!myCarInfoList.contains(item_power_cons)) {
			myCarInfoList.add(item_power_cons);
		}

		item_instance.setTitle(getStr(R.string.one_way_distance));
		item_instance.setValue(Util.get2byteToInt(pData[5],pData[6])*0.1f + getDistanceUnit(mCanbusData.m_unitType));
		if(!myCarInfoList.contains(item_instance)) {
			myCarInfoList.add(item_instance);
		}
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, pData[0]);
	}

	private String getDistanceUnit(int index) {
		String distanceUnit = "";
		switch (index) {
			case 0:
				distanceUnit = "";
				break;
			case 1:
				distanceUnit = getStr(R.string.imperial);
				break;
			case 2:
				distanceUnit = getStr(R.string.metric);
				break;
		}
		return distanceUnit;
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

	private void readPanelButton(byte[] pData){
		//面板按键
		release_type = 2;
		if ((pData[3] & 0xff) == 1) {
			press_type = 2;
			handlePanelPress(pData[2] & 0xFF);
		} else if ((pData[3] & 0xff) == 0) {
			handleSWCRelease(mCurrentSWCKeyCode);
		}
	}

		private void handlePanelPress(int keycode){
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
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x04:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x05:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x06:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x07:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x08:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x09:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
				break;
			case 0x0A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
				break;
			case 0x0B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
				break;
			case 0x0C://CD/DISC
				Util.goToFragment(mServiceContext, Raise_ToyotaCDFragment.class.getName());
				sendStringCmd("85022004");
				break;
			case 0x0D:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_TIME_SET;
				break;
			case 0x0E:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x0F:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;
			case 0x10:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
				break;
			case 0x11:
//				if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_19AVALON
//				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_23_YarisCross){
//					Util.goToFragment(mServiceContext, Raise_ToyotaOilFragment.class.getName());
//				}else {
//					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
//				}
				Util.goToFragment(mServiceContext, Raise_ToyotaOilFragment.class.getName());
				break;
			case 0x12:
				handleBrightnessChange(true);
				break;
			case 0x13:
				handleBrightnessChange(false);
				break;
			case 0x14:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x15:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				break;
			case 0x16:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x17:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				break;
			case 0x18:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				break;
			case 0x19:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x1A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
				break;
			case 0x1B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x20://AMP进入功放,3s后自动返回Home
				Util.goToFragment(mServiceContext, Raise_ToyotaEQFragment.class.getName());
				flag_auto_eq = 1;
				mHandler.removeMessages(RETURN_HOME);
				mHandler.sendEmptyMessageDelayed(RETURN_HOME,3000);
				break;
			case 0x21:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x22:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x23:
				dealAirSet();
				break;
			case 0x24:
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
						|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x25:
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_SEEK_DOWN;
				break;
			case 0x26:
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_SEEK_UP;
				break;
			case 0x27:
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_PAUSE;
				break;
			default:
				break;
		}
	}//handlePanelPress

	private void handleBrightnessChange(boolean isAdd){
		if (isAutoBrightness(mServiceContext)) {
			autoBrightness(mServiceContext, false);
		}
		int brightness = getScreenBrightness(mServiceContext);
		if(isAdd){
			if(brightness < 255){
				brightness++;
			}else{
				return;
			}
		}else{
			if(brightness > 0){
				brightness--;
			}else{
				return;
			}
		}
		saveBrightness(mServiceContext,brightness);
	}

	public static boolean isAutoBrightness(Context context) {
		ContentResolver resolver = context.getContentResolver();
		boolean automicBrightness = false;
		try {
			automicBrightness = Settings.System.getInt(resolver,
					Settings.System.SCREEN_BRIGHTNESS_MODE) == Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC;
		} catch (Settings.SettingNotFoundException e) {
			e.printStackTrace();
		}
		return automicBrightness;
	}

	public static boolean autoBrightness(Context context, boolean flag) {
		int value = 0;
		if (flag) {
			value = Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC; //开启
		} else {
			value = Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL;//关闭
		}
		return Settings.System.putInt(context.getContentResolver(),
				Settings.System.SCREEN_BRIGHTNESS_MODE,
				value);
	}

	public static int getScreenBrightness(Context context) {
		int nowBrightnessValue = 0;
		ContentResolver resolver = context.getContentResolver();
		try {
			nowBrightnessValue = android.provider.Settings.System.getInt(resolver, Settings.System.SCREEN_BRIGHTNESS);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return nowBrightnessValue;
	}

	public static void saveBrightness(Context context, int brightness) {
		ContentResolver resolver = context.getContentResolver();
		Uri uri = android.provider.Settings.System.getUriFor(Settings.System.SCREEN_BRIGHTNESS);
		android.provider.Settings.System.putInt(resolver, Settings.System.SCREEN_BRIGHTNESS, brightness);
		resolver.notifyChange(uri, null);
	}

	@Override
	public void callBackSetClickLeft(ISettingItem iSettingItem) {
		// TODO Auto-generated method stub
		super.callBackSetClickLeft(iSettingItem);
		int currentValue_rotation = 0;
		byte[] cmdArr_rotation = new byte[3];
		cmdArr_rotation[0] = (byte) 0x89;
		cmdArr_rotation[1] = 0x01;

		int currentValue_speed = 0;
		byte[] cmdArr_speed = new byte[3];
		cmdArr_speed[0] = (byte) 0x8A;
		cmdArr_speed[1] = 0x01;

		if (iSettingItem.getItemTitle().equals(getStr(R.string.bnr_ford_rotation_time))) {
			currentValue_rotation = item_rotation_time.getItemIndex();
			if (currentValue_rotation > 0) {
				item_rotation_time.setItemIndex(currentValue_rotation - 1);
				cmdArr_rotation[2] = (byte) (currentValue_rotation - 1);
				sendCmdToCan(cmdArr_rotation, cmdArr_rotation.length);
			}
			item_rotation_time.setShowValue("" + item_rotation_time.getItemIndex() * 100 + "ms");
			cmdArr_rotation = null;
		} else if (iSettingItem.getItemTitle().equals(getStr(R.string.bnr_ford_speed_time))) {
			currentValue_speed = item_speed_time.getItemIndex();
			if (currentValue_speed > 0) {
				item_speed_time.setItemIndex(currentValue_speed - 1);
				cmdArr_speed[2] = (byte) (currentValue_speed - 1);
				sendCmdToCan(cmdArr_speed, cmdArr_speed.length);
			}
			item_speed_time.setShowValue("" + item_speed_time.getItemIndex() * 100 + "ms");
			cmdArr_speed = null;
		}else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_ahd_horizontal_value))) {
			sendAHDdata(1,0);
			sendAHDdata(0,0);
			int showValue = Integer.parseInt(iSettingItem.getShowValue());
			if (showValue > -127) {
				showValue = showValue - 1;
				if (showValue >= 0) {
					iSettingItem.setShowValue("+" + showValue);
				} else {
					iSettingItem.setShowValue("" + showValue);
				}
			}
		} else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_ahd_vertical_value))) {
			sendAHDdata(0,1);
			sendAHDdata(0,0);
			int showValue = Integer.parseInt(iSettingItem.getShowValue());
			if (showValue > -127) {
				showValue = showValue - 1;
				if (showValue >= 0) {
					iSettingItem.setShowValue("+" + showValue);
				} else {
					iSettingItem.setShowValue("" + showValue);
				}
			}
		}
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
	}


	@Override
	public void callBackSetClickRight(ISettingItem iSettingItem) {
		// TODO Auto-generated method stub
		super.callBackSetClickRight(iSettingItem);
		int currentValue_rotation = 0;
		byte[] cmdArr_rotation = new byte[3];
		cmdArr_rotation[0] = (byte) 0x89;
		cmdArr_rotation[1] = 0x01;

		int currentValue_speed = 0;
		byte[] cmdArr_speed = new byte[3];
		cmdArr_speed[0] = (byte) 0x8A;
		cmdArr_speed[1] = 0x01;

		if(iSettingItem.getItemTitle().equals(getStr(R.string.bnr_ford_rotation_time))) {
			currentValue_rotation = item_rotation_time.getItemIndex();
			if(currentValue_rotation < 255) {
				item_rotation_time.setItemIndex(currentValue_rotation + 1);
				cmdArr_rotation[2] = (byte) (currentValue_rotation + 1);
				sendCmdToCan(cmdArr_rotation, cmdArr_rotation.length);
			}
			item_rotation_time.setShowValue("" + item_rotation_time.getItemIndex()*100 + "ms");
			cmdArr_rotation = null;
		}else if(iSettingItem.getItemTitle().equals(getStr(R.string.bnr_ford_speed_time))) {
			currentValue_speed = item_speed_time.getItemIndex();
			if (currentValue_speed < 255) {
				item_speed_time.setItemIndex(currentValue_speed + 1);
				cmdArr_speed[2] = (byte) (currentValue_speed + 1);
				sendCmdToCan(cmdArr_speed, cmdArr_speed.length);
			}
			item_speed_time.setShowValue("" + item_speed_time.getItemIndex() * 100 + "ms");
			cmdArr_speed = null;
		} else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_ahd_horizontal_value))) {
			sendAHDdata(2,0);
			sendAHDdata(0,0);
			int showValue = Integer.parseInt(iSettingItem.getShowValue());
			if (showValue<127){
				showValue = showValue + 1;
				if (showValue>=0){
					iSettingItem.setShowValue("+"+showValue);
				}else {
					iSettingItem.setShowValue(""+showValue);
				}
			}
		} else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_ahd_vertical_value))) {
			sendAHDdata(0,2);
			sendAHDdata(0,0);
			int showValue = Integer.parseInt(iSettingItem.getShowValue());
			if (showValue<127){
				showValue = showValue + 1;
				if (showValue>=0){
					iSettingItem.setShowValue("+"+showValue);
				}else {
					iSettingItem.setShowValue(""+showValue);
				}
			}
		}
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	private void sendAHDdata(int data1, int data2) {
		byte[] AHDdata = new byte[10];
		AHDdata[0] = (byte) 0xef;
		AHDdata[1] = (byte) 0x08;
		AHDdata[2] = (byte) 0x7d;
		AHDdata[3] = (byte) 0xf0;
		AHDdata[4] = (byte) 0x01;
		AHDdata[5] = (byte) item_0xC603.getItemIndex();
		AHDdata[6] = (byte) (item_0xC605.getItemIndex()+1);
		AHDdata[7] = (byte) (item_0xC606.getItemIndex()+4);
		AHDdata[8] = (byte) data1;
		AHDdata[9] = (byte) data2;
		sendCmdToCan(AHDdata,AHDdata.length);
	}

	@Override
	public void voiceStatus(int voiceStatus) {
		super.voiceStatus(voiceStatus);
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_TOYOTA_CHR_EV){
			if(voiceStatus==1){
				sendStringCmd("83023101");
			}else if(voiceStatus==0){
				sendStringCmd("83023100");
			}
		}
	}

	@Override
	public void NaviInfoChange(Intent intent) {
		//只有20荣放/20威兰达支持/18-21凯美瑞顶配支持/
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_TOYOTA_20RAV4
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_TOYOTA_CHR_EV
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_TOYOTA_18_21_H
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_LEXUS_17NX200){
			if(intent.getIntExtra("KEY_TYPE",0) != 10001){
				return;
			}
			byte[] mSendNaviRaodInfo = new byte[24];
			mSendNaviRaodInfo[0] = (byte) 0x9C;
			mSendNaviRaodInfo[1] = 0x16;
			int naviDirection = intent.getIntExtra(GuideInfoExtraKey.ICON, -1);
			mSendNaviRaodInfo[2] = (byte) getNaviDirection(naviDirection);
			mSendNaviRaodInfo[3] = 0x00;
			//当前导航路段剩余距离（到一个点的距离）
			int nextPotDistance = intent.getIntExtra(GuideInfoExtraKey.SEG_REMAIN_DIS,0);
			if(nextPotDistance >= 1000){
				int kiloDistance = nextPotDistance/100;
				mSendNaviRaodInfo[4] = (byte) (kiloDistance >> 8);
				mSendNaviRaodInfo[5] = (byte) (kiloDistance);
				mSendNaviRaodInfo[6] = 0x01;
			}else {
				mSendNaviRaodInfo[4] = (byte) ((nextPotDistance*10) >> 8);
				mSendNaviRaodInfo[5] = (byte) (nextPotDistance*10);
				mSendNaviRaodInfo[6] = 0x00;
			}
			String curnaviRoad = intent.getStringExtra(GuideInfoExtraKey.CUR_ROAD_NAME);

			if (curnaviRoad == null || curnaviRoad.isEmpty()) {

			} else {
		//			getString(mSendNaviRaodInfo,3,curnaviRoad);
				sendSrcCmdByCharSet(mSendNaviRaodInfo, curnaviRoad, 7, "UTF-16LE");
			}
			sendCmdToCan(mSendNaviRaodInfo, mSendNaviRaodInfo.length);
			}
}

	private int getNaviDirection(int direction){
		int ndirection=-1;
		switch(direction){
			case GuideInfoExtraKey.ICON_GO_STRAIGHT_LINE:
				ndirection=0x01;
				break;
			case GuideInfoExtraKey.ICON_LEFT_FRONT:
				ndirection=0x02;
				break;
			case GuideInfoExtraKey.ICON_RIGHT_FRONT:
				ndirection=0x03;
				break;
			case GuideInfoExtraKey.ICON_TURN_LEFT:
				ndirection=0x04;
				break;
			case GuideInfoExtraKey.ICON_TURN_RIGHT:
				ndirection=0x05;
				break;
			case GuideInfoExtraKey.ICON_LEFT_TURN_AROUNT:
				ndirection=0x08;
				break;
			case GuideInfoExtraKey.ICON_TURN_AROUND_RIGHT:
				ndirection=0x09;
				break;
		}
		return ndirection;
	}

	@Override
	public void voiceCtrl(int voice_key) {
		super.voiceCtrl(voice_key);
		switch (voice_key){
			case VoiceCtrlContants.AIR_OPEN_ALL_WINDOWS:
				sendStringCmd("87020101");
				break;
			case VoiceCtrlContants.AIR_CLOSE_ALL_WINDOWS:
				sendStringCmd("87020100");
				break;
			case VoiceCtrlContants.AIR_OPEN_FRONT_RIGHT_WINDOW:
				sendStringCmd("87020301");
				break;
			case VoiceCtrlContants.AIR_CLOSE_FRONT_RIGHT_WINDOW:
				sendStringCmd("87020300");
				break;
			case VoiceCtrlContants.AIR_OPEN_FRONT_LEFT_WINDOW:
				sendStringCmd("87020201");
				break;
			case VoiceCtrlContants.AIR_CLOSE_FRONT_LEFT_WINDOW:
				sendStringCmd("87020200");
				break;
			case VoiceCtrlContants.AIR_OPEN_REAR_RIGHT_WINDOW:
				sendStringCmd("87020501");
				break;
			case VoiceCtrlContants.AIR_CLOSE_REAR_RIGHT_WINDOW:
				sendStringCmd("87020500");
				break;
			case VoiceCtrlContants.AIR_OPEN_REAR_LEFT_WINDOW:
				sendStringCmd("87020401");
				break;
			case VoiceCtrlContants.AIR_CLOSE_REAR_LEFT_WINDOW:
				sendStringCmd("87020400");
				break;
			case VoiceCtrlContants.AIR_OPEN_SKY_WINDOW:
				sendStringCmd("87020601");
				break;
			case VoiceCtrlContants.AIR_CLOSE_SKY_WINDOW:
				sendStringCmd("87020600");
				break;
			case VoiceCtrlContants.AIR_OPEN_AIR:
				sendStringCmd("87020701");
				break;
			case VoiceCtrlContants.AIR_CLOSE_AIR:
				sendStringCmd("87020700");
				break;
			case VoiceCtrlContants.AIR_OPEN_AC:
				sendStringCmd("87020801");
				break;
			case VoiceCtrlContants.AIR_CLOSE_AC:
				sendStringCmd("87020800");
				break;
			case VoiceCtrlContants.AIR_FAN_ADD:
				sendStringCmd("87020901");
				break;
			case VoiceCtrlContants.AIR_FAN_DEC:
				sendStringCmd("87020900");
				break;
			case VoiceCtrlContants.AIR_LEFT_TEMP_ADD:
				sendStringCmd("87020B01");
				break;
			case VoiceCtrlContants.AIR_LEFT_TEMP_DEC:
				sendStringCmd("87020B00");
				break;
			case VoiceCtrlContants.AIR_RIGHT_TEMP_ADD:
				sendStringCmd("87020D01");
				break;
			case VoiceCtrlContants.AIR_RIGHT_TEMP_DEC:
				sendStringCmd("87020D00");
				break;
			case VoiceCtrlContants.AIR_OPEN_AUTO:
				sendStringCmd("87020F01");
				break;
			case VoiceCtrlContants.AIR_CLOSE_AUTO:
				sendStringCmd("87020F00");
				break;
			case VoiceCtrlContants.AIR_INNER_CYCLE:
				sendStringCmd("87021000");
				break;
			case VoiceCtrlContants.AIR_OUT_CYCLE:
				sendStringCmd("87021001");
				break;
			case VoiceCtrlContants.AIR_OPEN_FRONT_DEFOGER:
				sendStringCmd("87021101");
				break;
			case VoiceCtrlContants.AIR_CLOSE_FRONT_DEFOGER:
				sendStringCmd("87021100");
				break;
			case VoiceCtrlContants.AIR_OPEN_REAR_DEFOGER:
				sendStringCmd("87021201");
				break;
			case VoiceCtrlContants.AIR_CLOSE_REAR_DEFOGER:
				sendStringCmd("87021200");
				break;
			case VoiceCtrlContants.AIR_OPEN_DUAL:
				sendStringCmd("87021301");
				break;
			case VoiceCtrlContants.AIR_CLOSE_DUAL:
				sendStringCmd("87021300");
				break;
			case VoiceCtrlContants.AIR_PALL_WIND_MODE:
				sendStringCmd("87021400");
				break;
			case VoiceCtrlContants.AIR_PALL_DOWN_WIND_MODE:
				sendStringCmd("87021401");
				break;
			case VoiceCtrlContants.AIR_DOWN_WIND_MODE:
				sendStringCmd("87021402");
				break;
			case VoiceCtrlContants.AIR_UP_DOWN_WIND_MODE:
				sendStringCmd("87021403");
				break;
			case VoiceCtrlContants.AIR_CLOSE_AIR_REAR:
				sendStringCmd("87021500");
				break;
			case VoiceCtrlContants.AIR_OPEN_AIR_REAR:
				sendStringCmd("87021501");
				break;
			case VoiceCtrlContants.AIR_FAN_DEC_REAR:
				sendStringCmd("87021600");
				break;
			case VoiceCtrlContants.AIR_FAN_ADD_REAR:
				sendStringCmd("87021601");
				break;
			case VoiceCtrlContants.AIR_TEMP_DEC_REAR:
				sendStringCmd("87021800");
				break;
			case VoiceCtrlContants.AIR_TEMP_ADD_REAR:
				sendStringCmd("87021801");
				break;

		}
	}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if (canActivity == null) {
			return;
		}
		if (imageID == R.drawable.can_setting) {
			((CanActivity) canActivity).switchFragment(HW_SettingFragmet.class.getName());
		}else if (imageID == R.drawable.can_oil) {
			((CanActivity) canActivity).switchFragment(Raise_ToyotaOilFragment.class.getName());
		} else if(imageID==R.drawable.can_power_n){
			((CanActivity) canActivity).switchFragment(Raise_ToyotaPowerFragment.class.getName());
		}else if (imageID == R.drawable.can_tpms) {
			((CanActivity) canActivity).switchFragment(Raise_ToyotaTPMSFragment.class.getName());
		} else if (imageID == R.drawable.can_eq) {
			((CanActivity) canActivity).switchFragment(Raise_ToyotaEQFragment.class.getName());
		}else if (imageID == R.drawable.can_air) {
			((CanActivity) canActivity).switchFragment(Fragment_AirSetMondeo.class.getName());
		} else if (imageID == R.drawable.can_cd) {
			((CanActivity) canActivity).switchFragment(Raise_ToyotaCDFragment.class.getName());
			sendStringCmd("85022004");
		} else if (imageID == R.drawable.can_usb) {
			((CanActivity) canActivity).switchFragment(CanUSBFragment.class.getName());
			sendStringCmd("85022008");
		} else if (imageID == R.drawable.can_screen) {
			((CanActivity) canActivity).switchFragment(Raise_ToyotaScreenFragment.class.getName());
		}else if( imageID == R.drawable.can_info) {
			canActivity.switchFragment(CarInfoUIFragment.class.getName());
		}else if( imageID == R.drawable.can_radio ){
			canActivity.switchFragment(CanRadioFragment.class.getName());
			if (RadioInfoData.RadioInfo_band == 1){
				sendStringCmd("85022086");
			}else if(RadioInfoData.RadioInfo_band == 2){
				sendStringCmd("85022087");
			}else {
				sendStringCmd("85022083");
			}
		}else if (imageID == R.drawable.can_car_pc) {
			canActivity.switchFragment(VirtualButtonFragment.class.getName());
		}
	}

	//原车控制切换
	ISettingItem item_src = new SettingItem();
	String[][] str_src = {
			{ "AM", "Disc", getStr(R.string.post_installed_host), "FM", "FM2",getStr(R.string.main_usb),
				getStr(R.string.str_original_car_am),getStr(R.string.str_original_car_fm),getStr(R.string.str_original_car_fm2)},
			{ "", "", "", "", "", "","","",""} };
	private void initSetting_13crown() {
		int value = (Integer) mSharedPreferencesUtil.get("raise_13crown_src_flag", 0);
		changeSrc(value);

		item_src.setItemDialogStr(str_src);
		item_src.setItemIndex(value);
		item_src.setItemTitle(getStr(R.string.hw_str_src_change));
		item_src.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);

		settingList.clear();
		settingList=addToSettingItem(settingList, item_src);

		menuSetting.setMenuTitle(getStr(R.string.hw_chAn_menu_setting));
		menuSetting.setSettingItem(settingList);
		allMenu=addToMenu(allMenu, menuSetting);
	}
	private void changeSrc(int index) {
		// TODO Auto-generated method stub
		if( !isDomesticVersion() ){
			return;
		}
		byte[] pData = new byte[4];
		pData[0]=(byte)0x85;
		pData[1]=(byte) 0x02;
		pData[2]=(byte) 0x20;
		if(index >= 0 && index <= 5){
			pData[3]=(byte)(index+3);
		}else if( index == 6 ){
			pData[3]=(byte)0x83;
		}else if( index == 7 ){
			pData[3]=(byte)0x86;
		}else {
			pData[3]=(byte)0x87;
		}
		sendCmdToCan(pData, pData.length);
	}

	//原车USB
	private USB_Data mUSB_data;
	@Override
	public USB_Data getUsbData() {
		return mUSB_data;
	}

	private void initUsbData(){
		mUSB_data=new USB_Data();
		mUSB_data.setItem_status(new USB_Item());
		mUSB_data.getItem_status().setVisible(true);
		mUSB_data.getItem_status().setText(getStr(R.string.raise_device_disconnected));

		mUSB_data.setItem_tv_current_time(new USB_Item());
		mUSB_data.getItem_tv_current_time().setVisible(true);

		mUSB_data.setItem_tv_total_time(new USB_Item());
		mUSB_data.getItem_tv_total_time().setVisible(true);

		mUSB_data.setItem_progressbar_time(new USB_Item_Bar());
		mUSB_data.getItem_progressbar_time().setVisible(true);

		mUSB_data.setItem_other_msg(new USB_Item());
		mUSB_data.getItem_other_msg().setVisible(true);

		mUSB_data.setItem_tv_id3_index_msg(new USB_Item());
		mUSB_data.getItem_tv_id3_index_msg().setVisible(true);

		mUSB_data.setItem_btn_play(new USB_Item());
		mUSB_data.getItem_btn_play().setVisible(true);

		mUSB_data.setItem_btn_pause(new USB_Item());
		mUSB_data.getItem_btn_pause().setVisible(true);

		mUSB_data.setItem_btn_pre(new USB_Item());
		mUSB_data.getItem_btn_pre().setVisible(true);

		mUSB_data.setItem_btn_next(new USB_Item());
		mUSB_data.getItem_btn_next().setVisible(true);

		mUSB_data.setItem_btn_seek_up(new USB_Item());
		mUSB_data.getItem_btn_seek_up().setVisible(true);

		mUSB_data.setItem_btn_seek_down(new USB_Item());
		mUSB_data.getItem_btn_seek_down().setVisible(true);

		mUSB_data.setItem_btn_repeat(new USB_Item());
		mUSB_data.getItem_btn_repeat().setVisible(true);

		mUSB_data.setItem_btn_random(new USB_Item());
		mUSB_data.getItem_btn_random().setVisible(true);

	}

	@Override
	public void callBackOnUSBTouch(View v, MotionEvent event) {
		super.callBackOnUSBTouch(v,event);
		// TODO Auto-generated method stub
		byte[] cmdByte = new byte[4];
		cmdByte[0] = (byte) 0x85;
		cmdByte[1] = 0x02;
		cmdByte[2] = 0x00;
		cmdByte[3] = 0x00;
		switch (v.getId()) {
			case R.id.btn_play://PLAY
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x03;
					sendCmdToCan(cmdByte, cmdByte.length);
				}
				break;
			case R.id.btn_pause://PAUSE
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x03;
					sendCmdToCan(cmdByte, cmdByte.length);
				}
				break;
			case R.id.btn_pre://上一曲
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x05;
					sendCmdToCan(cmdByte, cmdByte.length);
				}
				break;
			case R.id.btn_next://下一曲
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x04;
					sendCmdToCan(cmdByte, cmdByte.length);
				}
				break;
			case R.id.btn_random://Random模式
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x01;
					sendCmdToCan(cmdByte, cmdByte.length);
				}
				break;
			case R.id.btn_repeat://Repeat模式
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x02;
					sendCmdToCan(cmdByte, cmdByte.length);
				}
				break;
			case R.id.btn_seek_up: //快退
				cmdByte[2]=0x0A;
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] =0x01;
					sendCmdToCan(cmdByte, cmdByte.length);
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] =0x00;
					sendCmdToCan(cmdByte, cmdByte.length);
				}
				break;
			case R.id.btn_seek_down: //快进
				cmdByte[2]=0x09;
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] =0x01;
					sendCmdToCan(cmdByte, cmdByte.length);
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] =0x00;
					sendCmdToCan(cmdByte, cmdByte.length);
				}
				break;
		}
	}

	/**
	 * 保留原车CD的车型判断
	 * @return
	 */
	private boolean isOriginalCD(){
		if( CanApp.getCanBusType()== AutoCanBusType.eCBT_RAISE_TOYOTA_13CROWN
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_LEXUS_17NX200
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_LS430
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_Prius_HOST
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_09_IS300C
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_LandCruiser
		){
			return true;
		}
		return false;
	}

	private boolean isDomesticVersion(){
		if( CanApp.getCanBusType()== AutoCanBusType.eCBT_RAISE_TOYOTA_13CROWN
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_LS430
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_Prius_HOST
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TOYOTA_09_IS300C
				){
			return true;
		}
		return false;
	}

	int selectRadioItem = 1;
	@Override
	public void callBackOnRadioClick(View v) {
		super.callBackOnRadioClick(v);
		byte[] data = new byte[4];
		data[0] = (byte) 0x85;
		data[1] = (byte)0x02;
		data[2] = 0x00;
		data[3] = 0x00;
		switch (v.getId()){
			case R.id.btn_pre_set_1:
				data[2] = 0x10;
				data[3] = 0x01;
				selectRadioItem = 1;
				break;
			case R.id.btn_pre_set_2:
				data[2] = 0x10;
				data[3] = 0x02;
				selectRadioItem = 2;
				break;
			case R.id.btn_pre_set_3:
				data[2] = 0x10;
				data[3] = 0x03;
				selectRadioItem = 3;
				break;
			case R.id.btn_pre_set_4:
				data[2] = 0x10;
				data[3] = 0x04;
				selectRadioItem = 4;
				break;
			case R.id.btn_pre_set_5:
				data[2] = 0x10;
				data[3] = 0x05;
				selectRadioItem = 5;
				break;
			case R.id.btn_pre_set_6:
				data[2] = 0x10;
				data[3] = 0x06;
				selectRadioItem = 6;
				break;
			case R.id.btn_save:
				data[2] = (byte) 0x11;
				data[3] = (byte) selectRadioItem;
				break;
			case R.id.btn_radio_seek_down:
				data[2] = (byte) 0x12;
				data[3] = 0x00;
				break;
			case R.id.btn_radio_seek_up:
				data[2] = (byte) 0x13;
				data[3] = 0x00;
				break;
			case R.id.btn_scan:
				data[2] = 0x14;
				data[3] = 0x00;
				break;
		}
		sendCmdToCan(data, data.length);
	}

	@Override
	public void deal360() {
		super.deal360();
		sendStringCmd("83022C01");
		handle360Video(true);
	}

	@Override
	public void onTouchVirtualButton(View v, MotionEvent event) {
		super.onTouchVirtualButton(v, event);
		switch (v.getId()){
			case R.id.button1:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					sendStringCmd("85023001");
				}else if (event.getAction()==MotionEvent.ACTION_UP){
					sendStringCmd("85023000");
				}
				break;
			case R.id.button2:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					sendStringCmd("85023002");
				}else if (event.getAction()==MotionEvent.ACTION_UP){
					sendStringCmd("85023000");
				}
				break;
			case R.id.button3:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					sendStringCmd("85023003");
				}else if (event.getAction()==MotionEvent.ACTION_UP){
					sendStringCmd("85023000");
				}
				break;
			case R.id.button4:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					sendStringCmd("85023004");
				}else if (event.getAction()==MotionEvent.ACTION_UP){
					sendStringCmd("85023000");
				}
				break;
			case R.id.button5:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					sendStringCmd("85023005");
				}else if (event.getAction()==MotionEvent.ACTION_UP){
					sendStringCmd("85023000");
				}
				break;
			case R.id.button6:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					sendStringCmd("85023006");
				}else if (event.getAction()==MotionEvent.ACTION_UP){
					sendStringCmd("85023000");
				}
				break;
			case R.id.button7:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					sendStringCmd("85023011");
				}else if (event.getAction()==MotionEvent.ACTION_UP){
					sendStringCmd("85023000");
				}
				break;
			case R.id.button8:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					sendStringCmd("85023012");
				}else if (event.getAction()==MotionEvent.ACTION_UP){
					sendStringCmd("85023000");
				}
				break;
			case R.id.button9:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					sendStringCmd("85023013");
				}else if (event.getAction()==MotionEvent.ACTION_UP){
					sendStringCmd("85023000");
				}
				break;
			case R.id.buttonA:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					sendStringCmd("85023014");
				}else if (event.getAction()==MotionEvent.ACTION_UP){
					sendStringCmd("85023000");
				}
				break;
			case R.id.buttonB:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					sendStringCmd("85023015");
				}else if (event.getAction()==MotionEvent.ACTION_UP){
					sendStringCmd("85023000");
				}
				break;
			case R.id.buttonC:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					sendStringCmd("85023016");
				}else if (event.getAction()==MotionEvent.ACTION_UP){
					sendStringCmd("85023000");
				}
				break;
			case R.id.buttonD:
				if (event.getAction()==MotionEvent.ACTION_DOWN){
					sendStringCmd("85023017");
				}else if (event.getAction()==MotionEvent.ACTION_UP){
					sendStringCmd("85023000");
				}
				break;
			default:
				break;
		}
	}
}
