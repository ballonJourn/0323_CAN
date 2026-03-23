package com.hcn.autocan.hiworld.proton;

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

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.Nissan.HW_NissanRuiqi6CanData;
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
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.SystemInfo;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;

public class HW_ProtonDecoder extends CanDataBaseDecorder {

	CanBaseData mCanbusData = null;

	int[][] mMenuItemData = {
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_air, R.string.main_carAir},
			{R.drawable.can_info, R.string.main_carinfo},
	};

	int[][] menu_setting = {
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_info, R.string.main_carinfo},
	};


	int[] AIR_INVISIBLE_ID= {
			R.id.air_set_wind_up,
			R.id.air_set_max_front,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_up_down,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down,
			R.id.air_set_back_heat,

	};

	int[] VISIBLE_ID = {
			R.id.air_set_fornt_heat,
			R.id.air_set_back_heat,
			R.id.air_set_dual,
			R.id.air_set_wind_mode,
			R.id.air_set_ac_max,
			R.id.air_set_auto,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down,
			R.id.air_set_wind_up,
	};

	int[] AIR_INVISIBLE_ID_S70= {
			R.id.air_set_wind_up,
			R.id.air_set_max_front,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_up_down,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down,
			R.id.air_set_back_heat,
			R.id.air_set_auto,
	};

	int[] VISIBLE_ID_S70 = {
			R.id.air_set_fornt_heat,
			R.id.air_set_back_heat,
			R.id.air_set_dual,
			R.id.air_set_wind_mode,
			R.id.air_set_ac_max,
			R.id.air_set_auto,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down,
			R.id.air_set_wind_up,
			R.id.air_set_eco,
	};

	int[] AIR_INVISIBLE_ID_X90= {
			R.id.air_set_wind_up,
			R.id.air_set_max_front,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_up_down,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down,
			R.id.air_set_back_heat,
			R.id.air_set_auto,
	};

	int[] VISIBLE_ID_X90 = {
			R.id.air_set_fornt_heat,
			R.id.air_set_back_heat,
			R.id.air_set_dual,
			R.id.air_set_wind_mode,
			R.id.air_set_ac_max,
			R.id.air_set_auto,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down,
			R.id.air_set_wind_up,
			R.id.air_set_rear_switch,
			R.id.air_set_ion,
			R.id.air_set_eco,
			R.id.air_set_g_clean,
	};

	private IAir air_obj;
	private IAir air_obj_rear;
	protected CanAirWindowDisp mAirView = null;
	protected CanAirWindowDisp mAirView_rear = null;
	private LinearLayout layout_360_ctrl = null;
	private ImageButton imgv = null;
	private ProtonRadarOnClick mRadarOnClick = null;

	public HW_ProtonDecoder(Context mContext) {
		super(mContext);
		// TODO Auto-generated constructor stub
		mDoorView = new CanDoorWindow(R.layout.door_layout);

		mRadarView = new CanRadarWindow(R.layout.radar_layout);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
		mRadarVedioView.SetRadarDisplay(0, false);

		mCanbusData = getCanbusData();
		mCanbusData.RefreshType = CanBaseData.CanUINoneType;

		air_obj = new AIR();
		air_obj_rear = new AIR();
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PROTON_24S70_H || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PROTON_24S70_L){
			air_obj.setVisibleID(VISIBLE_ID_S70);
			air_obj.setInvisibleID(AIR_INVISIBLE_ID_S70);
		}else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PROTON_24X90_H || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PROTON_24X90_L){
			air_obj.setVisibleID(VISIBLE_ID_X90);
			air_obj.setInvisibleID(AIR_INVISIBLE_ID_X90);
		}else {
			air_obj.setVisibleID(VISIBLE_ID);
			air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		}

		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
		mRadarOnClick = new ProtonRadarOnClick();
		mRadarVedioView.setRadarOnClick(mRadarOnClick);
		mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
			@Override
			public void OnTouch(View v, MotionEvent event) {
				switch (event.getAction()) {
					case MotionEvent.ACTION_DOWN:
						layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
						if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PROTON_22X50) {
							layout_360_ctrl.setVisibility(View.VISIBLE);
						}else {
							layout_360_ctrl.setVisibility(View.GONE);
						}
						layout_360_ctrl=null;

						imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
						imgv.setVisibility(View.GONE);
						ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
						camera_close.setVisibility(View.VISIBLE);
						camera_close=null;

						Button btn_temp;
						btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
						btn_temp.setVisibility(View.VISIBLE );
						btn_temp.setText(R.string.str_baic_front);

						btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
						btn_temp.setVisibility(View.VISIBLE );
						btn_temp.setText(R.string.str_baic_rear);

						btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
						btn_temp.setVisibility(View.VISIBLE );
						btn_temp.setText(R.string.str_baic_left);

						btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
						btn_temp.setVisibility(View.VISIBLE );
						btn_temp.setText(R.string.str_baic_right);

						btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
						btn_temp.setVisibility(View.VISIBLE );
						btn_temp.setText(R.string.str_hw_anterior_side_view);

						btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
						btn_temp.setVisibility(View.VISIBLE );
						btn_temp.setText(R.string.str_hw_posterior_side_view);

						btn_temp=(Button)mRadarVedioView.getLayout().findViewById(R.id.ctrl_360_serven);
						btn_temp.setVisibility(View.VISIBLE );
						btn_temp.setText(R.string.dynamic_locus_line);

						btn_temp=(Button)mRadarVedioView.getLayout().findViewById(R.id.ctrl_360_eight);
						btn_temp.setVisibility(View.VISIBLE );
						btn_temp.setTextSize(14);
						btn_temp.setText(R.string.auto360_when_turninglight_at_low_speed);

						myHandler.removeMessages(DISMISS_ICON);
						myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
						break;
					case MotionEvent.ACTION_MOVE:
						break;
					case MotionEvent.ACTION_UP:
						float mX = 0,mY =0;
						mX = (char)(event.getX()/Util.getResolutionX() * 1280);
						mY = (char)(event.getY()/Util.getResolutionY() * 720);
						byte[] data_up = new byte[8];
						data_up[0] = 0x06;
						data_up[1] = (byte) 0x2C;
						data_up[2] = 0x01;
						data_up[3] = Util.HiByte((char) mX);
						data_up[4] = Util.LoByte((char) mX);
						data_up[5] = Util.HiByte((char) mY);
						data_up[6] = Util.LoByte((char) mY);
						data_up[7] = 0x00;// 保留
						if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PROTON_22X70) {
							sendCmdToCan(data_up, data_up.length);
						}
						break;
				}
			}
		});

		initSetting();
	}

	private static final int DISMISS_ICON = 2;
	private static final int SHOW_DIALOG = 3;
	private static final int CHANG_BG = 1;
	Handler myHandler = new Handler() {
		@Override
		public void handleMessage(Message msg) {
			switch (msg.what) {
				case CHANG_BG:

					break;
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
				case SHOW_DIALOG:

					break;
			}
		};
	};

	//设置
	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();

	@Override
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}

	ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
	IMenuItem menuSetting = new MenuItem();

	ISettingItem item_0x01 = new SettingItem();
	String[][] str_01 = {
			{getStr(R.string.hw_gm_light_speaker), getStr(R.string.only_light)},
			{"046F0100FFFF", "046F0101FFFF"}};

	ISettingItem item_0x04 = new SettingItem();
	String[][] str_04 = {
			{getStr(R.string.lighting_time_30s), getStr(R.string.lighting_time_60s),getStr(R.string.lighting_time_90s)},
			{"046F0400FFFF", "046F0401FFFF", "046F0402FFFF"}};

	ISettingItem item_0x06 = new SettingItem();
	String[][] str_06 = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F0600FFFF", "046F0601FFFF"}};

	ISettingItem item_0x07 = new SettingItem();
	String[][] str_07 = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F0700FFFF", "046F0701FFFF"}};

	ISettingItem item_0x08 = new SettingItem();
	String[][] str_08 = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F0800FFFF", "046F0801FFFF"}
	};

	ISettingItem item_0x09 = new SettingItem();
	String[][] str_09 = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F0900FFFF", "046F0901FFFF"}
	};

	ISettingItem item_0x0A = new SettingItem();
	String[][] str_0A = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F0A00FFFF", "046F0A01FFFF"}
	};

	ISettingItem item_0x0B = new SettingItem();
	String[][] str_0B = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F0B00FFFF", "046F0B01FFFF"}
	};

	ISettingItem item_0x0C = new SettingItem();
	String[][] str_0C = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F0C00FFFF", "046F0C01FFFF"}
	};

	ISettingItem item_0x0D = new SettingItem();
	String[][] str_0D = {
			{getStr(R.string.hw_cq_comfort), getStr(R.string.hw_cq_sport)},
			{"046F0D00FFFF", "046F0D01FFFF"}
	};

	ISettingItem item_0x10 = new SettingItem();
	String[][] str_10 = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F1000FFFF", "046F1001FFFF"}
	};

	ISettingItem item_0x11 = new SettingItem();
	String[][] str_11 = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F1100FFFF", "046F1101FFFF"}
	};

	ISettingItem item_0x12 = new SettingItem();
	String[][] str_12 = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F1200FFFF", "046F1201FFFF"}
	};

	ISettingItem item_0x13 = new SettingItem();
	String[][] str_13 = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F1300FFFF", "046F1301FFFF"}
	};

	ISettingItem item_0x14 = new SettingItem();
	String[][] str_14 = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F1400FFFF", "046F1401FFFF"}
	};

	ISettingItem item_0x21 = new SettingItem();
	String[][] str_21 = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F2100FFFF", "046F2101FFFF"}
	};

	ISettingItem item_0x22 = new SettingItem();
	String[][] str_22 = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F2200FFFF", "046F2201FFFF"}
	};

	ISettingItem item_0x23 = new SettingItem();
	String[][] str_23 = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F2300FFFF", "046F2301FFFF"}
	};

	ISettingItem item_0x24 = new SettingItem();
	String[][] str_24 = {
			{getStr(R.string.Low), getStr(R.string.Middle),getStr(R.string.High)},
			{"046F2400FFFF", "046F2401FFFF", "046F2402FFFF"}
	};

	ISettingItem item_0x25 = new SettingItem();
	String[][] str_25 = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F2500FFFF", "046F2501FFFF"}
	};

	ISettingItem item_0x26 = new SettingItem();
	String[][] str_26 = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F2600FFFF", "046F2601FFFF"}
	};

	ISettingItem item_0x27 = new SettingItem();
	String[][] str_27 = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F2700FFFF", "046F2701FFFF"}
	};

	ISettingItem item_0x28 = new SettingItem();
	String[][] str_28 = {
			{getStr(R.string.GMLeftHand), getStr(R.string.GMRightHand)},
			{"046F2800FFFF", "046F2801FFFF"}
	};

	ISettingItem item_0x29 = new SettingItem();
	String[][] str_29 = {
			{getStr(R.string.red), getStr(R.string.yellow), getStr(R.string.blue)},
			{"046F2900FFFF", "046F2901FFFF", "046F2902FFFF"}
	};

	ISettingItem item_0x30 = new SettingItem();
	String[][] str_30 = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F3000FFFF", "046F3001FFFF"}
	};
	ISettingItem item_0x31 = new SettingItem();
	String[][] str_31 = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F3100FFFF", "046F3101FFFF"}
	};
	ISettingItem item_0x32 = new SettingItem();
	String[][] str_32 = {
			{getStr(R.string.HDF1_INVALUE), getStr(R.string.height)+"1",getStr(R.string.height)+"2", getStr(R.string.height)+"3", getStr(R.string.height)+"4", getStr(R.string.height)+"5"},
			{"046F3200FFFF", "046F3201FFFF","046F3202FFFF", "046F3203FFFF","046F3204FFFF", "046F3205FFFF"}
	};
	ISettingItem item_0x33 = new SettingItem();
	String[][] str_33 = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F3300FFFF", "046F3301FFFF"}
	};
	ISettingItem item_0x34 = new SettingItem();
	String[][] str_34 = {
			{getStr(R.string.kmrAutoDoor), getStr(R.string.kmrAutoDoorE)},
			{"046F3400FFFF", "046F3401FFFF"}
	};
	ISettingItem item_0x35 = new SettingItem();
	String[][] str_35 = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F3500FFFF", "046F3501FFFF"}
	};
	ISettingItem item_0x36 = new SettingItem();
	String[][] str_36 = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F3600FFFF", "046F3601FFFF"}
	};
	ISettingItem item_0x37 = new SettingItem();
	String[][] str_37 = {
			{getStr(R.string.ECOMode), getStr(R.string.exercise), getStr(R.string.jp_Comf)},
			{"046F3700FFFF", "046F3701FFFF", "046F3702FFFF"}
	};
	ISettingItem item_0x38 = new SettingItem();
	String[][] str_38 = {
			{getStr(R.string.OFF), 10+getStr(R.string.KmH), 20+getStr(R.string.KmH)},
			{"046F3800FFFF", "046F3801FFFF", "046F3802FFFF"}
	};
	ISettingItem item_0x39 = new SettingItem();
	String[][] str_39 = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F3900FFFF", "046F3901FFFF"}
	};
	ISettingItem item_0x3A = new SettingItem();
	String[][] str_3A = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F3A00FFFF", "046F3A01FFFF"}
	};
	ISettingItem item_0x3B = new SettingItem();
	String[][] str_3B = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F3B00FFFF", "046F3B01FFFF"}
	};
	ISettingItem item_0x3C = new SettingItem();
	String[][] str_3C = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F3C00FFFF", "046F3C01FFFF"}
	};
	ISettingItem item_0x3D = new SettingItem();
	String[][] str_3D = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F3D00FFFF", "046F3D01FFFF"}
	};
	ISettingItem item_0x3E = new SettingItem();
	String[][] str_3E = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F3E00FFFF", "046F3E01FFFF"}
	};
	ISettingItem item_0x3F = new SettingItem();
	String[][] str_3F = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F3F00FFFF", "046F3F01FFFF"}
	};
	ISettingItem item_0x40 = new SettingItem();
	String[][] str_40 = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F4000FFFF", "046F4001FFFF"}
	};
	ISettingItem item_0x41 = new SettingItem();
	String[][] str_41 = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F4100FFFF", "046F4101FFFF"}
	};
	ISettingItem item_0x42 = new SettingItem();
	String[][] str_42 = {
			{getStr(R.string.oudi_soft), getStr(R.string.medium_), getStr(R.string.strong)},
			{"046F4200FFFF", "046F4201FFFF", "046F4202FFFF"}
	};
	ISettingItem item_0x43 = new SettingItem();
	String[][] str_43 = {
			{"0","1","2","3","4","5","6","7","8","9","10"},
			{"046F4300FFFF", "046F4301FFFF", "046F4302FFFF",
			"046F4303FFFF", "046F4304FFFF", "046F4305FFFF",
			"046F4306FFFF", "046F4307FFFF", "046F4308FFFF",
			"046F4309FFFF","046F430AFFFF"}
	};
	ISettingItem item_0x44 = new SettingItem();
	String[][] str_44 = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F4400FFFF", "046F4401FFFF"}
	};
	ISettingItem item_0x45 = new SettingItem();
	String[][] str_45 = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F4500FFFF", "046F4501FFFF"}
	};
	ISettingItem item_0x46 = new SettingItem();
	String[][] str_46 = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F4600FFFF", "046F4601FFFF"}
	};
	ISettingItem item_0x47 = new SettingItem();
	String[][] str_47 = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F4700FFFF", "046F4701FFFF"}
	};
	ISettingItem item_0x48 = new SettingItem();
	String[][] str_48 = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F4800FFFF", "046F4801FFFF"}
	};
	ISettingItem item_0x49 = new SettingItem();
	String[][] str_49 = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F4900FFFF", "046F4901FFFF"}
	};
	ISettingItem item_0x4A = new SettingItem();
	ISettingItem item_0x4B = new SettingItem();
	String[][] str_4B = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F4B00FFFF", "046F4B01FFFF"}
	};
	ISettingItem item_0x4C = new SettingItem();
	String[][] str_4C = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F4C00FFFF", "046F4C01FFFF"}
	};
	ISettingItem item_0x4D = new SettingItem();
	String[][] str_4D = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F4D00FFFF", "046F4D01FFFF"}
	};
	ISettingItem item_0x4E = new SettingItem();
	String[][] str_4E = {
			{"ICC", "ACC"},
			{"046F4E00FFFF", "046F4E01FFFF"}
	};
	ISettingItem item_0x4F = new SettingItem();
	String[][] str_4F = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F4F00FFFF", "046F4F01FFFF"}
	};
	ISettingItem item_0x50 = new SettingItem();
	String[][] str_50 = {
			{getStr(R.string.warning_only), getStr(R.string.departure_prevention), getStr(R.string.str_centering_control)},
			{"046F5000FFFF", "046F5001FFFF", "046F5002FFFF"}
	};
	ISettingItem item_0x51 = new SettingItem();
	String[][] str_51 = {
			{getStr(R.string.str_btn_audio), getStr(R.string.tactile), getStr(R.string.str_btn_audio)+" & "+getStr(R.string.tactile)},
			{"046F5100FFFF", "046F5101FFFF", "046F5102FFFF"}
	};
	ISettingItem item_0x52 = new SettingItem();
	String[][] str_52 = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"046F5200FFFF", "046F5201FFFF"}
	};

	private void initSetting() {
		item_0x01.setItemTitle(getStr(R.string.str_hw_lock_unlock_notification));
		item_0x01.setItemDialogStr(str_01);

		item_0x04.setItemTitle(getStr(R.string.str_hw_head_light_delay_off));
		item_0x04.setItemDialogStr(str_04);

		item_0x06.setItemTitle(getStr(R.string.str_hw_auto_close_window));
		item_0x06.setItemDialogStr(str_06);

		item_0x07.setItemTitle(getStr(R.string.str_hw_rear_wiper_linkage));
		item_0x07.setItemDialogStr(str_07);

		item_0x08.setItemTitle(getStr(R.string.str_hw_auto_fold_door_mirrors));
		item_0x08.setItemDialogStr(str_08);

		item_0x09.setItemTitle(getStr(R.string.str_hw_audible_lock_notification));
		item_0x09.setItemDialogStr(str_09);

		item_0x0A.setItemTitle(getStr(R.string.RCheryDaytimeLight));
		item_0x0A.setItemDialogStr(str_0A);

		item_0x0B.setItemTitle(getStr(R.string.str_hw_close_sunroof_sunshade));
		item_0x0B.setItemDialogStr(str_0B);

		item_0x0C.setItemTitle(getStr(R.string.str_hw_windows_ventilation_mode));
		item_0x0C.setItemDialogStr(str_0C);

		item_0x0D.setItemTitle(getStr(R.string.hw_cq_turn_mode));
		item_0x0D.setItemDialogStr(str_0D);

		item_0x10.setItemTitle(getStr(R.string.str_front_left_window));
		item_0x10.setItemDialogStr(str_10);

		item_0x11.setItemTitle(getStr(R.string.str_front_right_window));
		item_0x11.setItemDialogStr(str_11);

		item_0x12.setItemTitle(getStr(R.string.str_rear_left_window));
		item_0x12.setItemDialogStr(str_12);

		item_0x13.setItemTitle(getStr(R.string.str_rear_right_window));
		item_0x13.setItemDialogStr(str_13);

		item_0x14.setItemTitle(getStr(R.string.str_sunroof));
		item_0x14.setItemDialogStr(str_14);

		item_0x21.setItemTitle(getStr(R.string.str_hw_autonomous_emergency_break));
		item_0x21.setItemDialogStr(str_21);

		item_0x22.setItemTitle(getStr(R.string.str_hw_forward_collision_Warning));
		item_0x22.setItemDialogStr(str_22);

		item_0x23.setItemTitle(getStr(R.string.str_hw_lane_departure_warning));
		item_0x23.setItemDialogStr(str_23);

		item_0x24.setItemTitle(getStr(R.string.str_hw_ldw_sensitivity));
		item_0x24.setItemDialogStr(str_24);

		item_0x25.setItemTitle(getStr(R.string.str_hw_blind_spot_informaiton));
		item_0x25.setItemDialogStr(str_25);

		item_0x26.setItemTitle(getStr(R.string.str_hw_door_opening_warning));
		item_0x26.setItemDialogStr(str_26);

		item_0x27.setItemTitle(getStr(R.string.str_hw_intelligent_high_beam));
		item_0x27.setItemDialogStr(str_27);

		item_0x28.setItemTitle(getStr(R.string.str_hw_left_right_rudder_setting));
		item_0x28.setItemDialogStr(str_28);

		item_0x29.setItemTitle(getStr(R.string.SystemInstrumentDisplayColor));
		item_0x29.setItemDialogStr(str_29);

		item_0x30.setItemTitle(getStr(R.string.blind_spot_warning_M));
		item_0x30.setItemDialogStr(str_30);

		item_0x31.setItemTitle(getStr(R.string.instrument_panel_color_change));
		item_0x31.setItemDialogStr(str_31);

		item_0x32.setItemTitle(getStr(R.string.rear_trunk_opening_height));
		item_0x32.setItemDialogStr(str_32);

		item_0x33.setItemTitle(getStr(R.string.raise_peugeot_esc));
		item_0x33.setItemDialogStr(str_33);

		item_0x34.setItemTitle(getStr(R.string.honda_DoorUnlockMode));
		item_0x34.setItemDialogStr(str_34);

		item_0x35.setItemTitle(getStr(R.string.front_wiper_speed_control));
		item_0x35.setItemDialogStr(str_35);

		item_0x36.setItemTitle(getStr(R.string.auto_unlock_off_mode));
		item_0x36.setItemDialogStr(str_36);

		item_0x37.setItemTitle(getStr(R.string.GolfDriveMode));
		item_0x37.setItemDialogStr(str_37);

		item_0x38.setItemTitle(getStr(R.string.jac_autospeed_lock));
		item_0x38.setItemDialogStr(str_38);

		item_0x39.setItemTitle(getStr(R.string.door_control_light));
		item_0x39.setItemDialogStr(str_39);

		item_0x3A.setItemTitle(getStr(R.string.parking_distance_control));
		item_0x3A.setItemDialogStr(str_3A);

		item_0x3B.setItemTitle(getStr(R.string.rear_cross_traffic_alert));
		item_0x3B.setItemDialogStr(str_3B);

		item_0x3C.setItemTitle(getStr(R.string.lane_changing_assist));
		item_0x3C.setItemDialogStr(str_3C);

		item_0x3D.setItemTitle(getStr(R.string.JeepSoundOnly));
		item_0x3D.setItemDialogStr(str_3D);

		item_0x3E.setItemTitle(getStr(R.string.rear_collision_warning));
		item_0x3E.setItemDialogStr(str_3E);

		item_0x3F.setItemTitle(getStr(R.string.set_self_drying_ac));
		item_0x3F.setItemDialogStr(str_3F);

		item_0x40.setItemTitle(getStr(R.string.str_active_cabin_cleaning));
		item_0x40.setItemDialogStr(str_40);

		item_0x41.setItemTitle(getStr(R.string.active_ventilation));
		item_0x41.setItemDialogStr(str_41);

		item_0x42.setItemTitle(getStr(R.string.ac_auto_mode));
		item_0x42.setItemDialogStr(str_42);



		item_0x43.setItemTitle(getStr(R.string.meter_switch_brightness));
		item_0x43.setItemDialogStr(str_43);

		item_0x44.setItemTitle(getStr(R.string.nearby_auto_unlock_trunk));
		item_0x44.setItemDialogStr(str_44);

		item_0x45.setItemTitle(getStr(R.string.smart_glide));
		item_0x45.setItemDialogStr(str_45);

		item_0x46.setItemTitle(getStr(R.string.start_stop));
		item_0x46.setItemDialogStr(str_46);

		item_0x47.setItemTitle(getStr(R.string.nearby_auto_unlock_door));
		item_0x47.setItemDialogStr(str_47);

		item_0x48.setItemTitle(getStr(R.string.honda_WALK_AWAY_AUTO_LOCK));
		item_0x48.setItemDialogStr(str_48);

		item_0x49.setItemTitle(getStr(R.string.sunroof_ventilation));
		item_0x49.setItemDialogStr(str_49);

		item_0x4A.setItemTitle(getStr(R.string.sunroof_stop));


		item_0x4B.setItemTitle(getStr(R.string.speed_limit_reminder));
		item_0x4B.setItemDialogStr(str_4B);

		item_0x4C.setItemTitle(getStr(R.string.speed_limit_warning));
		item_0x4C.setItemDialogStr(str_4C);

		item_0x4D.setItemTitle(getStr(R.string.traffic_sign_info_reminder));
		item_0x4D.setItemDialogStr(str_4D);

		item_0x4E.setItemTitle(getStr(R.string.cruise_control_function));
		item_0x4E.setItemDialogStr(str_4E);



		item_0x4F.setItemTitle(getStr(R.string.lane_keep_assist));
		item_0x4F.setItemDialogStr(str_4F);

		item_0x50.setItemTitle(getStr(R.string.lka_assist_mode));
		item_0x50.setItemDialogStr(str_50);

		item_0x51.setItemTitle(getStr(R.string.lka_feedback_warning));
		item_0x51.setItemDialogStr(str_51);

		item_0x52.setItemTitle(getStr(R.string.wireless_charging));
		item_0x52.setItemDialogStr(str_52);

		settingList.clear();
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PROTON_22X50){
			settingList = addToSettingItem(settingList, item_0x01);
			settingList = addToSettingItem(settingList, item_0x04);
			settingList = addToSettingItem(settingList, item_0x06);
			settingList = addToSettingItem(settingList, item_0x07);
			settingList = addToSettingItem(settingList, item_0x08);
			settingList = addToSettingItem(settingList, item_0x10);
			settingList = addToSettingItem(settingList, item_0x11);
			settingList = addToSettingItem(settingList, item_0x12);
			settingList = addToSettingItem(settingList, item_0x13);
			settingList = addToSettingItem(settingList, item_0x14);
			settingList = addToSettingItem(settingList, item_0x28);
			settingList = addToSettingItem(settingList, item_0x29);
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PROTON_22X70) {
			settingList = addToSettingItem(settingList, item_0x08);
			settingList = addToSettingItem(settingList, item_0x09);
			settingList = addToSettingItem(settingList, item_0x0A);
			settingList = addToSettingItem(settingList, item_0x0B);
			settingList = addToSettingItem(settingList, item_0x0C);
			settingList = addToSettingItem(settingList, item_0x0D);
			settingList = addToSettingItem(settingList, item_0x10);
			settingList = addToSettingItem(settingList, item_0x11);
			settingList = addToSettingItem(settingList, item_0x12);
			settingList = addToSettingItem(settingList, item_0x13);
			settingList = addToSettingItem(settingList, item_0x14);
			settingList = addToSettingItem(settingList, item_0x21);
			settingList = addToSettingItem(settingList, item_0x22);
			settingList = addToSettingItem(settingList, item_0x23);
			settingList = addToSettingItem(settingList, item_0x24);
			settingList = addToSettingItem(settingList, item_0x25);
			settingList = addToSettingItem(settingList, item_0x26);
			settingList = addToSettingItem(settingList, item_0x27);
			settingList = addToSettingItem(settingList, item_0x28);
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PROTON_24S70_H || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PROTON_24S70_L) {
			settingList = addToSettingItem(settingList, item_0x01);
			settingList = addToSettingItem(settingList, item_0x04);
			settingList = addToSettingItem(settingList, item_0x06);
			settingList = addToSettingItem(settingList, item_0x08);
			settingList = addToSettingItem(settingList, item_0x14);
			settingList = addToSettingItem(settingList, item_0x21);
			settingList = addToSettingItem(settingList, item_0x22);
			settingList = addToSettingItem(settingList, item_0x23);
			settingList = addToSettingItem(settingList, item_0x24);
			settingList = addToSettingItem(settingList, item_0x26);
			settingList = addToSettingItem(settingList, item_0x33);
			settingList = addToSettingItem(settingList, item_0x34);
			settingList = addToSettingItem(settingList, item_0x35);
			settingList = addToSettingItem(settingList, item_0x36);
			settingList = addToSettingItem(settingList, item_0x37);
			settingList = addToSettingItem(settingList, item_0x38);
			settingList = addToSettingItem(settingList, item_0x39);
			settingList = addToSettingItem(settingList, item_0x3A);
			settingList = addToSettingItem(settingList, item_0x3B);
			settingList = addToSettingItem(settingList, item_0x3C);
			settingList = addToSettingItem(settingList, item_0x3E);
			settingList = addToSettingItem(settingList, item_0x3F);
			settingList = addToSettingItem(settingList, item_0x40);
			settingList = addToSettingItem(settingList, item_0x41);
			settingList = addToSettingItem(settingList, item_0x42);
			settingList = addToSettingItem(settingList, item_0x43);
			settingList = addToSettingItem(settingList, item_0x44);
			settingList = addToSettingItem(settingList, item_0x49);
			settingList = addToSettingItem(settingList, item_0x4A);
			settingList = addToSettingItem(settingList, item_0x4B);
			settingList = addToSettingItem(settingList, item_0x4C);
			settingList = addToSettingItem(settingList, item_0x4D);
			settingList = addToSettingItem(settingList, item_0x4E);
			settingList = addToSettingItem(settingList, item_0x4F);
			settingList = addToSettingItem(settingList, item_0x50);
			settingList = addToSettingItem(settingList, item_0x51);
			settingList = addToSettingItem(settingList, item_0x52);

		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PROTON_24X90_H || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PROTON_24X90_L) {
			settingList = addToSettingItem(settingList, item_0x01);
			settingList = addToSettingItem(settingList, item_0x04);
			settingList = addToSettingItem(settingList, item_0x07);
			settingList = addToSettingItem(settingList, item_0x08);

			settingList = addToSettingItem(settingList, item_0x26);
			settingList = addToSettingItem(settingList, item_0x32);
			settingList = addToSettingItem(settingList, item_0x34);
			settingList = addToSettingItem(settingList, item_0x35);
			settingList = addToSettingItem(settingList, item_0x36);
			settingList = addToSettingItem(settingList, item_0x37);
			settingList = addToSettingItem(settingList, item_0x38);
			settingList = addToSettingItem(settingList, item_0x3A);
			settingList = addToSettingItem(settingList, item_0x3B);
			settingList = addToSettingItem(settingList, item_0x3C);
			settingList = addToSettingItem(settingList, item_0x3D);
			settingList = addToSettingItem(settingList, item_0x3E);
			settingList = addToSettingItem(settingList, item_0x3F);
			settingList = addToSettingItem(settingList, item_0x40);
			settingList = addToSettingItem(settingList, item_0x41);
			settingList = addToSettingItem(settingList, item_0x42);
			settingList = addToSettingItem(settingList, item_0x44);
			settingList = addToSettingItem(settingList, item_0x45);
			settingList = addToSettingItem(settingList, item_0x46);
			settingList = addToSettingItem(settingList, item_0x47);
			settingList = addToSettingItem(settingList, item_0x48);

		} else {
			settingList = addToSettingItem(settingList, item_0x28);
		}

		menuSetting.setMenuTitle("setting");
		menuSetting.setSettingItem(settingList);
		allMenu = addToMenu(allMenu, menuSetting);
	}

	@Override
	public void RequestData() {
		// TODO Auto-generated method stub
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PROTON_22X50){
			sendStringCmd("02240131");
		}else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PROTON_22X70){
			sendStringCmd("02240231");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PROTON_22Persona) {
			sendStringCmd("02240331");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PROTON_24S70_H) {
			sendStringCmd("02240431");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PROTON_24X90_H) {
			sendStringCmd("02240531");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PROTON_24S70_L) {
			sendStringCmd("02240931");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PROTON_24X90_L) {
			sendStringCmd("02240A31");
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
	public IAir getAirBean_rear(){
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
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if (mCanbusData == null) {
			mCanbusData = new CanBaseData() {
			};
		}
		return mCanbusData;
	}

	@Override
	public int[][] getMainMenuItemData() {
		// TODO Auto-generated method stub
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PROTON_22Persona){
			return menu_setting;
		}
		return mMenuItemData;
	}

	private byte[] airArr = null;

	@Override
	public boolean ParseData(byte[] pData, int size) {
		switch (pData[1] & 0xFF) {
			case 0x11:
				isHasAngleInfo = true;
				readSWCInfo(pData, size);
				readAngleInfo(pData);
				break;
			case 0x12:
				isHasDoorInfo = true;
				readDoorInfo(pData, size);
				readWindowsInfo(pData,size);
				break;
			case 0x18:
				readTurnLightInfo(pData);
				break;
			case 0x21:
				readPanelInfo(pData);
				break;
			case 0x22:
				readKnobInfo(pData);
				break;
			case 0x31:
				if (!Util.checkDiff(pData, airArr, pData[0], 2)) {
					return false;
				}
				readAirInfo(pData);
				airArr = pData;
				break;
			case 0x32:
				readCarMsg(pData,size);
				break;
			case 0x61:
				readCarSetting(pData, size);
				break;
			case 0x62:
				readCarSetting2(pData, size);
				break;
			case 0xF0:
				updateVersionInfo(mCanbusData, pData, size);
				break;
			case (byte)0x1A:
				read360Info(pData, size);
				break;
			case 0x41:
				readRadarInfo(pData,size);
				break;
			case 0xE8:
				readCameraInfo(pData,size);
				break;
			default:
				break;
		}
		return false;
	}

	private void readTurnLightInfo(byte[] pData) {
		// 20241118 屏蔽
//		if( Util.getData(pData[3],7) == 1){
//			//处理右转向灯
//			handleRightVideo(true);
//		}else {
//			handleRightVideo(false);
//		}
	}
	private void readCameraInfo(byte[] pData, int size){
		if(Util.getData(pData[2],7) == 1
		 && Util.getData(pData[5],0) == 1){
			handle360Video(true);
		}else {
			handle360Video(false);
		}
	}

	private boolean isHasDoorInfo = false;
	private boolean isHasAngleInfo = false;

	private void read360Info(byte[] pData, int size){
		if( !isHasDoorInfo ){
			read360DoorInfo(pData, size);
		}

		if( !isHasAngleInfo ){
			readAngleInfo(pData);
		}

		if( (pData[10] & 0xff) == 1){
			handle360Video(true);
		}else {
			handle360Video(false);
		}
	}

	int old_door_data_360;
	private void read360DoorInfo(byte[] pData, int size) {

		mDoorView.mFrontLeft = Util.getData(pData[3], 7);
		mDoorView.mFrontRight = Util.getData(pData[3], 6);
		mDoorView.mRearLeft = Util.getData(pData[3], 5);
		mDoorView.mRearRight = Util.getData(pData[3], 4);
		mDoorView.mRear = Util.getData(pData[3], 3);
		mDoorView.mFront = Util.getData(pData[3], 2);

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;

		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		} else {
			if (old_door_data_360 != Util.getData(pData[3], 2, 7)) {
				mDoorView.RefreshWithoutTimeout();
			}
		}
		old_door_data_360 = Util.getData(pData[3], 2, 7);
	}

	ICarInfoItem itemEngineSpeed = new CarInfoItem(); //发动机转速
	ICarInfoItem itemSpeed = new CarInfoItem();
	ICarInfoItem itemInPM25 = new CarInfoItem();
	ICarInfoItem itemOutPM25 = new CarInfoItem();
	private void readCarMsg(byte[] pData, int size){
		if(myCarInfoList == null){
			myCarInfoList=new ArrayList<ICarInfoItem>();
		}
		itemEngineSpeed.setTitle(getStr(R.string.enginespeed));
		if(Util.get2byteToInt(pData[4],pData[5]) == 0xffff){
			itemEngineSpeed.setValue("--");
		}else {
			itemEngineSpeed.setValue(Util.get2byteToInt(pData[4],pData[5]) + " r");
		}
		if(!myCarInfoList.contains(itemEngineSpeed)){
			myCarInfoList.add(itemEngineSpeed);
		}

		itemSpeed.setTitle(getStr(R.string.hw_cq_speed));
		if(Util.get2byteToInt(pData[6],pData[7]) == 0xffff){
			itemSpeed.setValue("--");
		}else {
			itemSpeed.setValue(Util.get2byteToInt(pData[6],pData[7]) + " KM/H");
		}
		if(!myCarInfoList.contains(itemSpeed)){
			myCarInfoList.add(itemSpeed);
		}

		itemInPM25.setTitle(getStr(R.string.byd_inside) + "PM2.5");
		itemInPM25.setValue( (pData[8] & 0xff) + "");
		if(!myCarInfoList.contains(itemInPM25)){
			myCarInfoList.add(itemInPM25);
		}

		itemOutPM25.setTitle(getStr(R.string.byd_outside) + "PM2.5");
		itemOutPM25.setValue( (pData[8] & 0xff) + "");
		if(!myCarInfoList.contains(itemOutPM25)){
			myCarInfoList.add(itemOutPM25);
		}

		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 0);
	}

	private void readRadarInfo(byte[] pData,int size){
		mRadarView.mRearLeft = getRadarLevel(pData[2],3);
		mRadarView.mRearMidLeft = getRadarLevel(pData[3],7);
		mRadarView.mRearMidRight = getRadarLevel(pData[4],7);
		mRadarView.mRearRight = getRadarLevel(pData[5],3);
		mRadarVedioView.mRearLeft = getRadarLevel(pData[2],3);
		mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3],7);
		mRadarVedioView.mRearMidRight = getRadarLevel(pData[4],7);
		mRadarVedioView.mRearRight = getRadarLevel(pData[5],3);

		mRadarView.mFrontLeft = getRadarLevel(pData[6],3);
		mRadarView.mFrontMidLeft = getRadarLevel(pData[7],7);
		mRadarView.mFrontMidRight = getRadarLevel(pData[8],7);
		mRadarView.mFrontRight = getRadarLevel(pData[9],3);
		mRadarVedioView.mFrontLeft = getRadarLevel(pData[6],3);
		mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[7],7);
		mRadarVedioView.mFrontMidRight = getRadarLevel(pData[8],7);
		mRadarVedioView.mFrontRight = getRadarLevel(pData[9],3);

		if (mbackCarStatus == START) {
			if (mRadarVedioView.getShow()) {
				mRadarVedioView.RefreshUpdata();
			}
		} else {
			if (mRadarView.getShow()) {
				mRadarView.RefreshUpdata();
			}
		}

	}

	private void readPanelInfo(byte[] pData) {
		if (pData[3] == 0x00) {
			handleSWCRelease(mCurrentSWCKeyCode);
			prekeycode = 0x00;
		} else {
			setPanelInfo(pData[2] & 0xFF);
		}
	}

	private void setPanelInfo(int keycode) {
		if (keycode == prekeycode) {
			return;
		}
		prekeycode = keycode;
		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);
		switch (keycode) {
			case 0x01:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x45:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
				break;
			case 0x46:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
				break;
			default:
				break;
		}
	}

	// 0x22 面板旋钮
	private byte preKnobValue = 0x00;
	private void readKnobInfo(byte[] pData) {
		int currKnobValue = pData[3] - preKnobValue;
		if (pData[2] == 0x01) {
			if (currKnobValue > 0) {
				goToOffset(currKnobValue, OpandoraKeyIndex.KEY_VOL_ADD);
			} else {
				goToOffset(-currKnobValue, OpandoraKeyIndex.KEY_VOL_DEC);
			}
		} else if (pData[2] == 0x02) {
			if (currKnobValue > 0) {
				goToOffset(currKnobValue, OpandoraKeyIndex.KEY_SMART_CCW);
			} else {
				goToOffset(-currKnobValue, OpandoraKeyIndex.KEY_SMART_CW);
			}
		}
		preKnobValue = pData[3];
	}
	int old_rear_heat_data = 0;
	private void readAirInfo(byte[] pData) {
		air_obj.airPower(Util.getData(pData[2], 6));
		if(Util.getData(pData[2],5) == 1){
			air_obj.ACMax(2);
		}else {
			air_obj.ACMax(0);
		}
		air_obj.rear(Util.getData(pData[2],4));
		air_obj.autoMode(Util.getData(pData[2],3));
		air_obj.setIon(Util.getData(pData[3],7));
		air_obj.AC(Util.getData(pData[3],6));
		air_obj.setEcon(Util.getData(pData[3],5));
		if (Util.getData(pData[3], 4) == 1) {
			air_obj.cycleMode(1);
		} else {
			air_obj.cycleMode(2);
		}
		if(Util.getData(pData[3],3) == 1){
			air_obj.cycleMode(3);
		}
		air_obj.dual(Util.getData(pData[3],2));
		air_obj.setGCleanStatus(Util.getData(pData[3],1));
		if (Util.getData(pData[4],7)==1){
			air_obj.rightChairWind(Util.getData(pData[4],2,3));
		}else {
			air_obj.rightChairHeat(Util.getData(pData[4],2,3));
		}

		if (Util.getData(pData[4],6)==1){
			air_obj.leftChairWind(Util.getData(pData[4],0,1));
		}else {
			air_obj.leftChairHeat(Util.getData(pData[4],0,1));
		}
		air_obj.rearDisFog(Util.getData(pData[4], 5));
		air_obj.frontDisFog(Util.getData(pData[4], 4));

		air_obj.windMode(dealWindMode(pData[6] & 0xff));
		air_obj.windLevelMax(8);
		air_obj.windLevel(pData[7] & 0xff);

		if ((pData[8] & 0xff) == 0xFE) {
			air_obj.setLeftTemp("LO");
		} else if ((pData[8] & 0xff) == 0xFF) {
			air_obj.setLeftTemp("HI");
		} else {
			float leftTempValue = (pData[8] & 0xff) * 0.5f;
			air_obj.setLeftTemp(leftTempValue + getStr(R.string.Centigrade));
		}

		if ((pData[9] & 0xff) == 0xFE) {
			air_obj.setRightTemp("LO");
		} else if ((pData[9] & 0xff) == 0xFF) {
			air_obj.setRightTemp("HI");
		} else {
			float leftTempValue = (pData[9] & 0xff) * 0.5f;
			air_obj.setRightTemp(leftTempValue + getStr(R.string.Centigrade));
		}
		air_obj_rear.windLevelMax(6);
		air_obj_rear.windLevel(Util.get1byteToShort(pData[11]));

		air_obj_rear.setRightTemp("REAR");
		int oldRearHeatData = Util.getData(pData[11], 0, 7);
		if (oldRearHeatData != old_rear_heat_data) {
			if (mAirView.getShow() == true) {
				mAirView.HideMsg();
			}
			mAirView_rear.mIsRearUpdate = true;
			mAirView_rear.Refresh();
			old_rear_heat_data = oldRearHeatData;
			return;
		}
		if (CanApp.air_show && air_obj.getPowerFlag() == 1) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
		mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mCanbusData, 0);
	}

	private int dealWindMode(int data) {
		switch (data) {
			case 0x03:
				return MyContants.WM_DOWN;
			case 0x05:
				return MyContants.WM_PARALLEL_DOWN;
			case 0x06:
				return MyContants.WM_PARALLEL;
			case 0x0B:
				return MyContants.WM_UP;
			case 0x0C:
				return MyContants.WM_UP_DOWN;
			default:
				return MyContants.WM_NULL;
		}
	}

	private int prekeycode = 0x00;

	@Override
	public void handleSWCPress(int keycode) {
		// TODO Auto-generated method stub
		if (keycode == prekeycode) {
			return;
		}
		prekeycode = keycode;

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
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x04:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				break;
			case 0x05:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x06:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				break;
			case 0x08:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x09:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x0C:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x0F:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x2B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
				break;
			default:
				break;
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
	public void handleSWCLongPress() {
		// TODO Auto-generated method stub
		mSWCKeyIntervalTime = System.currentTimeMillis();
		super.handleSWCLongPress();
	}

	@Override
	public void handleSWCRelease(int keycode) {
		// TODO Auto-generated method stub
		if (mbSWCLongPress) {
			mbSWCLongPress = false;
			mHandler.removeMessages(SWC_LONG_PRESS);
			mCurrentSWCKeyCode = 0;
			mSWCKeyIntervalTime = 0;
			return;
		}
		mHandler.removeMessages(SWC_LONG_PRESS);
		if (keycode == OpandoraKeyIndex.KEY_POWER) {
			keycode = OpandoraKeyIndex.KEY_MUTE;
		}
		if (keycode != 0x00) {
			PerformSWCKey(keycode);
		}
		mCurrentSWCKeyCode = 0;
		mSWCKeyIntervalTime = 0;
	}

	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub

	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
		// TODO Auto-generated method stub

	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub

	}

	/**
	 * ============================================================
	 */

	private void readCarSetting(byte[] pData, int size) {

		item_0x01.setItemIndex(Util.getData(pData[2], 7));
		item_0x29.setItemIndex(Util.getData(pData[2], 4,5));
		item_0x04.setItemIndex(Util.getData(pData[2], 2,3));
		item_0x06.setItemIndex(Util.getData(pData[3], 7));
		item_0x07.setItemIndex(Util.getData(pData[3], 6));
		item_0x08.setItemIndex(Util.getData(pData[3], 5));
		item_0x09.setItemIndex(Util.getData(pData[3], 4));
		item_0x0A.setItemIndex(Util.getData(pData[3], 3));
		item_0x0B.setItemIndex(Util.getData(pData[3], 2));
		item_0x0C.setItemIndex(Util.getData(pData[3], 1));
		item_0x0D.setItemIndex(Util.getData(pData[3], 0));

		item_0x21.setItemIndex(Util.getData(pData[4], 6));
		item_0x22.setItemIndex(Util.getData(pData[4], 5));
		item_0x23.setItemIndex(Util.getData(pData[4], 4));
		item_0x24.setItemIndex(Util.getData(pData[4], 2,3));
		item_0x25.setItemIndex(Util.getData(pData[4], 1));
		item_0x26.setItemIndex(Util.getData(pData[4], 0));
		item_0x27.setItemIndex(Util.getData(pData[5], 7));
		item_0x28.setItemIndex(Util.getData(pData[5], 6));
		item_0x30.setItemIndex(Util.getData(pData[4],7));
		item_0x31.setItemIndex(Util.getData(pData[2],6));
		item_0x32.setItemIndex(Util.getData(pData[6], 5,7));
		item_0x33.setItemIndex(Util.getData(pData[5], 5));
		item_0x34.setItemIndex(Util.getData(pData[5], 4));
		item_0x35.setItemIndex(Util.getData(pData[5], 3));
		item_0x36.setItemIndex(Util.getData(pData[5], 2));
		item_0x37.setItemIndex(Util.getData(pData[5], 0,1));
		item_0x38.setItemIndex(Util.getData(pData[6], 3,4));
		item_0x39.setItemIndex(Util.getData(pData[6], 2));
		item_0x3A.setItemIndex(Util.getData(pData[6],1));
		item_0x3B.setItemIndex(Util.getData(pData[6],0));
		item_0x3C.setItemIndex(Util.getData(pData[7], 7));
		item_0x3D.setItemIndex(Util.getData(pData[7], 6));
		item_0x3E.setItemIndex(Util.getData(pData[7], 5));
		item_0x3F.setItemIndex(Util.getData(pData[8], 7));
		item_0x40.setItemIndex(Util.getData(pData[8],6));
		item_0x41.setItemIndex(Util.getData(pData[8],5));

		item_0x42.setItemIndex(Util.getData(pData[8], 3,4));
		item_0x43.setItemIndex(Util.getData(pData[8], 0,3));
		item_0x44.setItemIndex(Util.getData(pData[7], 4));
		item_0x45.setItemIndex(Util.getData(pData[9], 7));
		item_0x46.setItemIndex(Util.getData(pData[9], 6));
		item_0x47.setItemIndex(Util.getData(pData[9], 5));
		item_0x48.setItemIndex(Util.getData(pData[9],4));
		item_0x49.setItemIndex(Util.getData(pData[9],3));
		item_0x4A.setItemIndex(Util.getData(pData[9], 2));
		item_0x4E.setItemIndex(Util.getData(pData[9],1));
		item_0x52.setItemIndex(Util.getData(pData[9],0));

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);

	}

	private void readCarSetting2(byte[] pData, int size) {

		item_0x4B.setItemIndex(Util.getData(pData[2], 7));
		item_0x4C.setItemIndex(Util.getData(pData[2], 6));
		item_0x4D.setItemIndex(Util.getData(pData[2], 5));
		item_0x4F.setItemIndex(Util.getData(pData[3],7));
		item_0x50.setItemIndex(Util.getData(pData[3],5,6));
		item_0x51.setItemIndex(Util.getData(pData[3], 3,4));
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	private void readSWCInfo(byte[] pData, int size) {
		if ((pData[5] & 0xFF) == 0x01) {
			handleSWCPress(pData[4] & 0xFF);
		} else {
			handleSWCRelease(mCurrentSWCKeyCode);
			prekeycode = 0x00;
		}
	}

	private int mPreCarDoor = -1;

	private void readDoorInfo(byte[] pData, int size) {

		if (mPreCarDoor == Util.getData(pData[4], 4, 7)) {
			return;
		}

		mPreCarDoor = Util.getData(pData[4], 2, 7);

		mDoorView.mFrontLeft = Util.getData(pData[4], 7);
		mDoorView.mFrontRight = Util.getData(pData[4], 6);
		mDoorView.mRearLeft = Util.getData(pData[4], 5);
		mDoorView.mRearRight = Util.getData(pData[4], 4);
		mDoorView.mRear = Util.getData(pData[4], 3);
		mDoorView.mFront = Util.getData(pData[4], 2);

		int nIsHasOneOpen = mDoorView.mFrontLeft
				+ mDoorView.mFrontRight
				+ mDoorView.mRearLeft
				+ mDoorView.mRearRight
				+ mDoorView.mRear
				+ mDoorView.mFront;

		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		} else {
			mDoorView.RefreshWithoutTimeout();
		}
	}

	private void readWindowsInfo(byte[] pData,int size){
		item_0x10.setItemIndex(Util.getData(pData[5],7));
		item_0x11.setItemIndex(Util.getData(pData[5],6));
		item_0x12.setItemIndex(Util.getData(pData[5],5));
		item_0x13.setItemIndex(Util.getData(pData[5],4));
		item_0x14.setItemIndex(Util.getData(pData[5],3));

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	ArrayList<ICarInfoItem> myCarInfoList = new ArrayList<ICarInfoItem>();

	@Override
	public ArrayList<ICarInfoItem> getCarInfoList() {
		// TODO Auto-generated method stub
		return myCarInfoList;
	}

	@Override
	public String getStr(int str_id) {
		return CanApp.GetInstance().getApplicationContext().getResources().getString(str_id);
	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		byte[] data = new byte[4];
		data[0] = 0x02;
		data[1] = (byte) 0x3D;
		data[2] = 0x00;
		data[3] = 0x00;
		switch (v.getId()) {
			case R.id.air_set_air_off_on:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					data[2] = 0x01;
					data[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = 0x01;
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_ac:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					data[2] = 0x02;
					data[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = 0x02;
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_auto:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					data[2] = 0x04;
					data[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = 0x04;
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_fornt_heat:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					data[2] = 0x05;
					data[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = 0x05;
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_back_heat:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					data[2] = 0x06;
					data[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = 0x06;
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_cycle_btn:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					data[2] = 0x07;
					data[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = 0x07;
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_wind_up:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					data[2] = 0x08;
					data[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = 0x08;
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_wind_palle:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					data[2] = 0x09;
					data[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = 0x09;
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_wind_down:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					data[2] = 0x0A;
					data[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = 0x0A;
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_fan_add:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					data[2] = 0x0B;
					data[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = 0x0B;
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_fan_dec:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					data[2] = 0x0C;
					data[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = 0x0C;
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_left_t_add:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					data[2] = 0x0D;
					data[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = 0x0D;
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_left_t_dec:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					data[2] = 0x0E;
					data[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = 0x0E;
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_right_t_add:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					data[2] = 0x0F;
					data[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = 0x0F;
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_right_t_dec:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					data[2] = 0x10;
					data[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = 0x10;
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_left_heat:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					data[2] = 0x11;
					data[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = 0x11;
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_right_heat:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					data[2] = 0x12;
					data[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = 0x12;
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_rear_switch:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					data[2] = 0x13;
					data[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = 0x13;
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_wind_mode:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					data[2] = 0x15;
					data[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = 0x15;
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_left_chair_wind:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					data[2] = 0x17;
					data[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = 0x17;
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_right_chair_wind:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					data[2] = 0x18;
					data[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = 0x18;
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_ion:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					data[2] = 0x19;
					data[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = 0x19;
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_ac_max:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					data[2] = 0x1E;
					data[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = 0x1E;
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_eco:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					data[2] = 0x1F;
					data[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = 0x1F;
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_dual:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					data[2] = 0x29;
					data[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = 0x29;
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_g_clean:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					data[2] = 0x3F;
					data[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					data[2] = 0x3F;
					data[3] = 0x01;
				}
				break;
		}
		if (event.getAction() == MotionEvent.ACTION_DOWN
				|| event.getAction() == MotionEvent.ACTION_UP) {
			sendCmdToCan(data, data.length);
		}
		return super.callBackOnTouch(v, event);
	}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if (canActivity == null) {
			return;
		}
		if (imageID == R.drawable.can_setting) {
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		} else if (imageID == R.drawable.can_air) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		} else if (imageID == R.drawable.can_info) {
			canActivity.switchFragment(CarInfoUIFragment.class.getName());
		}
	}

	/**
	 * 5135 - 3025
	 * @param pData
	 */
	private void readAngleInfo(byte[] pData){
		int eps;
		int direction;
		eps = Util.get2byteToInt(pData[8],pData[9]);
		if (Util.getData(pData[8],7) == 1) {//右转
			direction = 1;
			eps = 0xffff - eps;
		} else {//左转
			direction = -1;
		}
		eps/=10;
		if(eps > 54) {//防止错误数据过大
			eps = 54;
		}
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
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
		if (old_minute == time.minute) {
			time = null;
			return;
		}

		byte[] srcCmd = new byte[12];
		for (int index = 0; index < srcCmd.length; index++) {
			srcCmd[index] = 0x00;
		}
		srcCmd[0] = (byte) 0x0A;
		srcCmd[1] = (byte) 0xCB;
		srcCmd[2] = (byte) 0x01;
		srcCmd[3] = (byte) time.hour;
		srcCmd[4] = (byte) time.minute;
		srcCmd[5] = (byte) time.second;
		srcCmd[6] = (byte) 0xff;
		srcCmd[7] = (byte) timeFormat;
		srcCmd[8] = (byte) (time.year - 2000);
		srcCmd[9] = (byte) (time.month + 1);
		srcCmd[10] = (byte) time.monthDay;
		srcCmd[11] = (byte) 0x01;
		old_minute = time.minute;
		sendCmdToCan(srcCmd, srcCmd.length);
		srcCmd = null;
		time = null;
	}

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
				if (radarData < 8) {
					level_temp = 8 - radarData;
				}
				break;
		}
		return level_temp;
	}

	@Override
	public boolean RadioInfo() {
		byte[] pData = new byte[15];
		String sendData = null;
		if (RadioInfoData.RadioInfo_band == 0) {
			pData[2] = 0x01;
			if (RadioInfoData.RadioInfo_Freq >= 10000) {
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + " ";
			} else {
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + "  ";
			}
			BigDecimal bd = new BigDecimal(100);
			BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
			float freq = bdFreq.divide(bd).floatValue();
			sendData = sendData + freq;
		} else if (RadioInfoData.RadioInfo_band == 1) {
			pData[2] = 0x02;
			if (RadioInfoData.RadioInfo_Freq >= 10000) {
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + " ";
			} else {
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + "  ";
			}
			BigDecimal bd = new BigDecimal(100);
			BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
			float freq = bdFreq.divide(bd).floatValue();
			sendData = sendData + freq;
		} else if (RadioInfoData.RadioInfo_band == 2) {
			pData[2] = 0x03;
			if (RadioInfoData.RadioInfo_Freq >= 10000) {
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + " ";
			} else {
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + "  ";
			}
			BigDecimal bd = new BigDecimal(100);
			BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
			float freq = bdFreq.divide(bd).floatValue();
			sendData = sendData + freq;
		} else if (RadioInfoData.RadioInfo_band == 3) {
			pData[2] = 0x04;
			sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + " "
					+ RadioInfoData.RadioInfo_Freq;
		} else if (RadioInfoData.RadioInfo_band == 4) {
			pData[2] = 0x05;
			sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + " "
					+ RadioInfoData.RadioInfo_Freq;
		}
		pData[0] = 0x0d;
		pData[1] = (byte) 0x91;

		for (int i = 0; i < sendData.length(); i++) {
			pData[i + 3] = (byte) sendData.charAt(i);
		}

		if (mCurMode == AppMode.TUNER) {
			sendCmdToCan(pData, pData.length);
		}
		return false;
	}

	public void  sendSrcCmd(byte [] srcCmd,String cmd) {
		byte[] tem=null;
		int temp=0;
		int i=0;
		try {
			tem=new byte[cmd.getBytes("ISO-8859-1").length];
		} catch (UnsupportedEncodingException e) {
			//// TODO Auto-generated catch block
			e.printStackTrace();
		}
		try {
			tem=cmd.getBytes("ISO-8859-1");
		} catch (UnsupportedEncodingException e) {
			//// TODO Auto-generated catch block
			e.printStackTrace();
		}
		if(tem.length>12) {
			temp = 12;
		} else {
			temp = tem.length;
		}
		for(i=0;i<temp;i++) {
			srcCmd[i+3]= tem[i];
		}
		sendCmdToCan(srcCmd, srcCmd.length);
	}

	@Override
	public void ModeChangCallBack(int curMode, String packageName) {
		super.ModeChangCallBack(curMode, packageName);
		byte[] MediaData = new byte[15];
		MediaData[0] = 0x0D;
		MediaData[1] = (byte) 0x91;
		switch (curMode){
			case AppMode.MUSIC:
				MediaData[2] = 0x0D;
				sendCmdToCan(MediaData, MediaData.length);
				break;
		}
	}

	private String strMusicName = "";
	private String strSingerName = "";
	private String strAlumName = "";
	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
	                         int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
	                         String mTitle, String mAlbum, String mArtist, String mDisplayname,
	                         int mHour, int mMinute, int mSecond) {
		// TODO Auto-generated method stub
		byte[] ID3data = new byte[34];
		ID3data[0] = (byte) 0x20;//length
		ID3data[1] = (byte) 0x92;//comId 歌曲名

		//歌曲名相同返回
		if(MediaInfo.MediaInfo_mTitle.equals(strMusicName)){
			return;
		}
		strMusicName = MediaInfo.MediaInfo_mTitle;

		if (MediaInfo.MediaInfo_mTitle.length() > 0) {
			try {
				int len = MediaInfo.MediaInfo_mTitle.getBytes("UTF-16LE").length;
				byte[] TitleArray = new byte[len];
				if (TitleArray != null) {
					TitleArray = MediaInfo.MediaInfo_mTitle.getBytes("UTF-16LE");
					if (TitleArray.length > 31) {
						System.arraycopy(TitleArray, 0, ID3data, 2, 31);
					} else {
						System.arraycopy(TitleArray, 0, ID3data, 2,TitleArray.length);
					}
				}
			} catch (UnsupportedEncodingException e) {
				// // TODO Auto-generated catch block
				e.printStackTrace();
			}
		} else {
			for (int j = 2; j < ID3data.length; j++) {
				ID3data[j] = 0x00;
			}
		}
		if (mCurMode == AppMode.MUSIC) {
			sendCmdToCan(ID3data, ID3data.length);

		}
		Arrays.fill(ID3data, (byte) 0x00);
		ID3data[0] = (byte) 0x20;//length
		ID3data[1] = (byte) 0x93;// 专辑 comId

		if (MediaInfo.MediaInfo_mAlbum.length() > 0) {
			try {
				int len = MediaInfo.MediaInfo_mAlbum.getBytes("UTF-16LE").length;
				byte[] AlbumArray = new byte[len];
				if (AlbumArray != null) {
					AlbumArray = MediaInfo.MediaInfo_mAlbum
							.getBytes("UTF-16LE");
					if (AlbumArray.length > 32) {
						System.arraycopy(AlbumArray, 0, ID3data, 2, 31);
					} else {
						System.arraycopy(AlbumArray, 0, ID3data, 2, AlbumArray.length);
					}
				}
			} catch (UnsupportedEncodingException e) {
				// // TODO Auto-generated catch block
				e.printStackTrace();
			}

		} else {
			for (int j = 2; j < ID3data.length; j++) {
				ID3data[j] = 0x00;
			}
		}
		if (mCurMode == AppMode.MUSIC) {
			sendCmdToCan(ID3data, ID3data.length);
		}

		Arrays.fill(ID3data, (byte) 0x00);
		ID3data[0] = (byte) 0x20;//length
		ID3data[1] = (byte) 0x94;//歌手名
		if (MediaInfo.MediaInfo_mArts.length() > 0) {
			try {
				int len = MediaInfo.MediaInfo_mArts.getBytes("UTF-16LE").length;
				byte[] NameArray = new byte[len];
				if (NameArray != null) {
					NameArray = MediaInfo.MediaInfo_mArts
							.getBytes("UTF-16LE");
					if (NameArray.length > 32) {
						System.arraycopy(NameArray, 0, ID3data, 2, 31);
					} else {
						System.arraycopy(NameArray, 0, ID3data, 2, NameArray.length);
					}
				}
			} catch (UnsupportedEncodingException e) {
				// // TODO Auto-generated catch block
				e.printStackTrace();
			}

		} else {
			for (int j = 2; j < ID3data.length; j++) {
				ID3data[j] = 0x00;
			}
		}
		if (mCurMode == AppMode.MUSIC) {
			sendCmdToCan(ID3data, ID3data.length);
		}
	}

	private boolean isTrail = false;
	private boolean is360 = false;
	class ProtonRadarOnClick implements CanRadarVedioWindow.RadarOnClick {
		@Override
		public void OnClick(View v, int value, boolean fromUser) {
			// TODO Auto-generated method stub
			switch (v.getId()) {
				case R.id.crtl_360_front:
					sendStringCmd("02FD0201");
					sendStringCmd("02FD0200");
					break;
				case R.id.crtl_360_rear:
					sendStringCmd("02FD0301");
					sendStringCmd("02FD0300");
					break;
				case R.id.crtl_360_left:
					sendStringCmd("02FD0401");
					sendStringCmd("02FD0400");
					break;
				case R.id.crtl_360_right:
					sendStringCmd("02FD0501");
					sendStringCmd("02FD0500");
					break;
				case R.id.crtl_360_left_right:
					sendStringCmd("02FD0601");
					sendStringCmd("02FD0600");
					break;
				case R.id.crtl_360_vision_set:
					sendStringCmd("02FD0701");
					sendStringCmd("02FD0700");
					break;
				case R.id.ctrl_360_serven:
					if(!isTrail){
						isTrail = true;
						sendStringCmd("02FD0801");
					}else {
						isTrail = false;
						sendStringCmd("02FD0800");
					}
					break;
				case R.id.ctrl_360_eight:
					if(!is360) {
						is360 = true;
						sendStringCmd("02FD0901");
					}else {
						is360 = false;
						sendStringCmd("02FD0900");
					}
					break;
				case R.id.camera_close:
					handleRightVideo(false);
					mRadarVedioView.SetRadarDisplay(0, true);
					showRadarPage(0);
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
			mHandler.removeMessages(DISMISS_ICON);
			mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
		}
	}


}
