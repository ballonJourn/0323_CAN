/**
 * 
 */
package com.hcn.autocan.oudi.changan;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.DialogInterface.OnClickListener;
import android.os.Handler;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
 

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
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.base.CanDataBaseDecorder.BTinfo2;
import com.hcn.util.ConvertHelper;
import com.hcn.util.Util;
import com.hcn.util.Utility;

import com.hcn.common.*;
import static android.carsource.McuConstant.*;
/**
 * @author wanzhicheng 20190809
 * 
 * 长安 科赛串口通信协议v11
 */
public class ChangAnCSDecoder extends CanDataBaseDecorder {

	String TAG = "ChangAnCSDecoder";
	int[][] Menu = { { R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_air, R.string.main_carAir },
			{ R.drawable.can_panorama, R.string.raz_chAn_cam },
			{ R.drawable.can_tpms, R.string.TPMS}};
	
	int[][] Menu_YIDONG = { { R.drawable.can_setting, R.string.main_canset },
			};
	int[][] Menu_17CS75 = { { R.drawable.can_air, R.string.main_carAir },
			{ R.drawable.can_setting, R.string.main_canset },
	};
	
	int[][] Menu_16CS75_360 = { { R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_air, R.string.main_carAir },
			{ R.drawable.can_panorama, R.string.raz_chAn_cam }};
	
	
	int[][] Menu_16CS75_N0_360 = { { R.drawable.can_air, R.string.main_carAir },
			{ R.drawable.can_setting, R.string.main_canset },
	}; 

	private FrontRadarWindow mFrontRadarView = null;
	protected CanAirWindowDisp mAirView = null;
	private ChangAnData mCanbusData;
	private IAir air_obj;
	int[] AIR_INVISIBLE_ID = { R.id.air_set_right_heat, R.id.air_set_left_heat,
			R.id.air_set_ac_max, R.id.air_set_dual ,R.id.air_set_wind_up,R.id.air_set_wind_down,R.id.air_set_wind_palle};
	int[] AIR_VISIBLE_ID = { R.id.air_set_wind_mode };
	
	int[] AIR_VISIBLE_ID_CS95 = { R.id.air_set_wind_mode};
	int[] AIR_INVISIBLE_ID_CS95 = { R.id.air_set_right_heat, R.id.air_set_left_heat,
			R.id.air_set_ac_max ,R.id.air_set_wind_up,R.id.air_set_wind_down,R.id.air_set_wind_palle};
	
	private ITpms front_left_tpms;
	private ITpms front_right_tpms;
	private ITpms rear_left_tpms;
	private ITpms rear_right_tpms;
	private ITpms bk_tpms;
	private ArrayList<ITpms> tpmsList=new ArrayList<ITpms>();

	private ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();

	private RadarOnClick mRadarOnClick = null;

	public ChangAnCSDecoder(Context mContext) {
		super(mContext);
		mCanbusData = (ChangAnData) getCanbusData();
		air_obj = new AIR();
		
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_CS95){
			air_obj.setInvisibleID(AIR_INVISIBLE_ID_CS95);
			air_obj.setVisibleID(AIR_VISIBLE_ID_CS95);
		}else {
			air_obj.setInvisibleID(AIR_INVISIBLE_ID);
			air_obj.setVisibleID(AIR_VISIBLE_ID);
		}
		
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		mDoorView = new CanDoorWindow(R.layout.door_layout);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
		
		mRadarVedioView.SetRadarDisplay(0, true);
		mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
		mRadarOnClick = new ChangAnRadarOnClick();
		mRadarVedioView.setRadarOnClick(mRadarOnClick);
		mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {
			@Override
			public void OnTouch(View v, MotionEvent event) {
				switch (event.getAction()) {
				case MotionEvent.ACTION_DOWN:
					if (mCanbusData.getRightVideo() == 1) // 右视隐藏倒车的东西
						return;
					layout_360_ctrl = (LinearLayout) mRadarVedioView
							.getLayout().findViewById(R.id.layout_360_ctrl);
					layout_360_ctrl.setVisibility(View.GONE);
					layout_360_ctrl = null;
					imgv = (ImageButton) mRadarVedioView.getLayout()
							.findViewById(R.id.camera_change);
					imgv.setVisibility(View.VISIBLE);
					ImageButton camera_close = (ImageButton) mRadarVedioView
							.getLayout().findViewById(R.id.camera_close);
					camera_close.setVisibility(View.VISIBLE);
					camera_close = null;

					myHandler.removeMessages(DISMISS_ICON);
					myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
					if(CanApp.getCanBusType() != AutoCanBusType.eCBT_OD_CHANGAN_YIDONG){
						byte[] data_down = new byte[8];
						data_down[0] = (byte) 0xE3;
						data_down[1] = 0x05;
						data_down[2] = 0x01;
						data_down[3] = Util.HiByte((char) ((800 / 1024) * event
								.getX()));
						data_down[4] = Util.LoByte((char) ((800 / 1024) * event
								.getX()));
						data_down[5] = Util.HiByte((char) ((480 / 1024) * event
								.getY()));
						data_down[6] = Util.LoByte((char) ((480 / 1024) * event
								.getY()));
						data_down[7] = 0x00;// 保留
						Log.i(TAG,
								"touch msg "
										+ ConvertHelper.byte2HexString(data_down));// Hextochar
						sendCmdToCan(data_down, data_down.length);
					}
					break;
				case MotionEvent.ACTION_MOVE:

					break;
				case MotionEvent.ACTION_UP:
					if(CanApp.getCanBusType() != AutoCanBusType.eCBT_OD_CHANGAN_YIDONG){
						byte[] data_up = new byte[8];
						data_up[0] = (byte) 0xE3;
						data_up[1] = 0x05;
						data_up[2] = 0x00;
						data_up[3] = Util.HiByte((char) ((800 / 1024) * event
								.getX()));
						data_up[4] = Util.LoByte((char) ((800 / 1024) * event
								.getX()));
						data_up[5] = Util.HiByte((char) ((480 / 1024) * event
								.getY()));
						data_up[6] = Util.LoByte((char) ((480 / 1024) * event
								.getY()));
						data_up[7] = 0x00;// 保留
						sendCmdToCan(data_up, data_up.length);
					}
					break;
				}
			}
		});
		
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_YIDONG){
			mRadarVedioView.SetRadarDisplay(2, true);
			mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
		}
		
	    front_left_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
    	front_right_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
    	rear_left_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
    	rear_right_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
    	bk_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
		
		initSetting();
		initLight();
	}
	
	
	private ISettingItem item_light_info =new SettingItem(); 
	
	private IMenuItem menu_light_info =new MenuItem();
	private ArrayList<ISettingItem> lightList=new ArrayList<ISettingItem>();
	
	private String light_info[][]=
	{{getStr(R.string.hw_gm_close),getStr(R.string.hw_chAn_left_light) ,
	getStr(R.string.hw_chAn_right_light),getStr(R.string.HWN_DoubleFlash)}
	,{"670100","670101","670110" ,"670111"}};
	
	private void initLight() {	
		item_light_info.setItemTitle(getStr(R.string.hw_gm_turn_light ));
		item_light_info.setItemDialogStr(light_info);
		item_light_info.setItemType(MyContants.SETTING_NO_DIALOG);
		
		lightList.clear();
		lightList=addToSettingItem(lightList, item_light_info);
		 
		menu_light_info.setMenuTitle(getStr(R.string.hw_chAn_menu_light));
		menu_light_info.setSettingItem(lightList);
			
		allMenu = addToMenu(allMenu, menu_light_info);
	}

	// /////////////////////////////车身设置//////////////////////
	private ISettingItem item_reset = new SettingItem();
	private ISettingItem item_reset_maintain = new SettingItem(); // 保养信息重置
	private ISettingItem item_maintain_info = new SettingItem(); // 保养提醒：只有发送命令无回调，主动刷UI
	private ISettingItem item_rear_mirror = new SettingItem(); // 后视镜
	private ISettingItem item_wiper_help = new SettingItem(); // 舒适操作->倒车后雨刮辅助
	private ISettingItem item_elec_unlock = new SettingItem(); // 门窗->遥控解锁
	private ISettingItem item_run_auto_lock = new SettingItem(); // 门窗->行车自动落
	private ISettingItem item_off_auto_lock = new SettingItem(); // 门窗->熄火自动解
	private ISettingItem item_unlock_auto_gas = new SettingItem(); // 空调自动通风-锁主动换气
	private ISettingItem item_unlock_fall_win = new SettingItem(); // 空调自动通风->解锁降窗通风
	private ISettingItem item_front_light_delay = new SettingItem(); // 灯光->前照灯延时
	private ISettingItem item_light_turn = new SettingItem(); // 灯光->一键转向
	private ISettingItem item_air_auto_clean = new SettingItem(); // 空调自动通风->智能空气净化

	private IMenuItem menuSetting = new MenuItem();
	private ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();

	private String private_reset[][] = { { "" }, { "8802ff00" } };
	private String private_reset_maintain[][] = { { "" }, { "88020A00" } };

	private String maintain_notice[][] = {
			{ getStr(R.string.bnr_changan_maintain_unnotice),
					getStr(R.string.bnr_changan_maintain_notice) }, { "", "" } }; // 组合命令在callsetonClick中发送
	private String rear_miroor[][] = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "", "" } }; // 组合命令在callsetonClick中发送

	private String wiper_help[][] = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "88020600", "88020601" } };
	private String lec_unlock[][] = {
			{ getStr(R.string.hw_gm_all_door),
					getStr(R.string.hw_gm_driver_door) },
			{ "88020000", "88020001" } };
	private String un_auto_lock[][] = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "88020100", "88020101" } };
	private String off_auto_lock[][] = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "88020200", "88020201" } };
	private String unlock_auto_gas[][] = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "88020700", "88020701" } };
	private String unlock_fall_win[][] = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "88020800", "88020801" } };
	private String air_clean_sys[][] = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "88020900", "88020901" } };
	private String front_light_delay[][] = {
			{ getStr(R.string.hw_gm_close),
					"10" + getStr(R.string.hw_time_unit_sec),
					"30" + getStr(R.string.hw_time_unit_sec),
					"60" + getStr(R.string.hw_time_unit_sec),
					"120" + getStr(R.string.hw_time_unit_sec) },
			{ "88020300", "88020301", "88020302", "88020303", "88020304" } };
	private String light_turn[][] = {
			{ getStr(R.string.hw_gm_close),
					"3" + getStr(R.string.hw_unit_times),
					"5" + getStr(R.string.hw_unit_times),
					"7" + getStr(R.string.hw_unit_times) },
			{ "88020400", "88020401", "88020402", "88020403" } };
	private String air_auto_clean[][] = {
			{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
			{ "88020900", "88020901" } };

    private void initSetting() {
		item_reset.setItemTitle(getStr(R.string.hw_chAn_reset));
		item_reset.setItemDialogStr(private_reset);
		item_reset.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);

		item_reset_maintain
				.setItemTitle(getStr(R.string.raise_hd_reset_maintenan)); // 保养信息重置
		item_reset_maintain.setItemDialogStr(private_reset_maintain);
		item_reset_maintain.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);

		item_maintain_info
				.setItemTitle(getStr(R.string.bnr_changan_maintain_infor));
		item_maintain_info.setItemDialogStr(maintain_notice);

		item_rear_mirror.setItemTitle(getStr(R.string.hw_chAn_rear_mirror));
		item_rear_mirror.setItemDialogStr(rear_miroor);

		item_wiper_help.setItemTitle(getStr(R.string.hw_chAn_bkc_wriper_help));
		item_wiper_help.setItemDialogStr(wiper_help);

		item_elec_unlock.setItemTitle(getStr(R.string.hw_chAn_elec_unlock));
		item_elec_unlock.setItemDialogStr(lec_unlock);

		item_run_auto_lock.setItemTitle(getStr(R.string.hw_chAn_run_auto_lock));
		item_run_auto_lock.setItemDialogStr(un_auto_lock);

		item_off_auto_lock.setItemTitle(getStr(R.string.hw_chAn_off_auto_lock));
		item_off_auto_lock.setItemDialogStr(off_auto_lock);

		item_unlock_auto_gas
				.setItemTitle(getStr(R.string.UnlockAirExchange));
		item_unlock_auto_gas.setItemDialogStr(unlock_auto_gas);

		item_unlock_fall_win
				.setItemTitle(getStr(R.string.hw_chAn_unlock_fall_win));
		item_unlock_fall_win.setItemDialogStr(unlock_fall_win);

		item_front_light_delay
				.setItemTitle(getStr(R.string.hw_chAn_front_light_delay));
		item_front_light_delay.setItemDialogStr(front_light_delay);

		item_light_turn.setItemTitle(getStr(R.string.hw_chAn_turn));
		item_light_turn.setItemDialogStr(light_turn);

		item_air_auto_clean
				.setItemTitle(getStr(R.string.hw_chAn_air_clean_sys));
		item_air_auto_clean.setItemDialogStr(air_auto_clean);

		settingList.clear();
		
		if(CanApp.getCanBusType() != AutoCanBusType.eCBT_OD_CHANGAN_CX70s){
			settingList = addToSettingItem(settingList, item_maintain_info);
		}	
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_17CS75 ||
				CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_17CS35||
				CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_19COS) {
			settingList = addToSettingItem(settingList, item_reset);
			settingList = addToSettingItem(settingList, item_reset_maintain);
			settingList = addToSettingItem(settingList, item_maintain_info);
			
			settingList = addToSettingItem(settingList, item_wiper_help);
			settingList = addToSettingItem(settingList, item_elec_unlock);
			settingList = addToSettingItem(settingList, item_run_auto_lock);
			settingList = addToSettingItem(settingList, item_off_auto_lock);
			settingList = addToSettingItem(settingList, item_air_auto_clean);
			settingList = addToSettingItem(settingList, item_unlock_auto_gas);
			settingList = addToSettingItem(settingList, item_unlock_fall_win);
			settingList = addToSettingItem(settingList, item_front_light_delay);
			settingList = addToSettingItem(settingList, item_light_turn);
		}
		
		if(CanApp.getCanBusType() != AutoCanBusType.eCBT_OD_CHANGAN_CX70s &&
				CanApp.getCanBusType() != AutoCanBusType.eCBT_OD_CHANGAN_YIDONG &&
				CanApp.getCanBusType() != AutoCanBusType.eCBT_OD_CHANGAN_17CS35){
			settingList = addToSettingItem(settingList, item_rear_mirror);
		}
		
		menuSetting.setMenuTitle(getStr(R.string.hw_chAn_menu_setting));
		menuSetting.setSettingItem(settingList);

		allMenu = addToMenu(allMenu, menuSetting);
	}
	
	@Override
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}

	private void dialog(int textId) {
		AlertDialog.Builder builder = new AlertDialog.Builder(CanApp.GetInstance().getActivity());

		builder.setPositiveButton(R.string.hw_gm_sure, new OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				dialog.dismiss();
			}
		});
		builder.setTitle(textId);
		builder.show();
	}

	private ImageButton imgv = null;
	private LinearLayout layout_360_ctrl = null;

	class ChangAnRadarOnClick implements RadarOnClick {
		@Override
		public void OnClick(View v, int value, boolean fromUser) {
			switch (v.getId()) {
			case R.id.camera_change:
				{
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
			case R.id.camera_close:
				handle360Video(false);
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

	private static final int DIALOG_SHOW = 1;
	private static final int DISMISS_ICON = 2;
	private Handler myHandler = new Handler() {
		public void handleMessage(Message msg) {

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
		};
	};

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
	public void RequestData() {
		
	}
	
	@Override
	public void TimeChangCallBack() {
		// TODO Auto-generated method stub
		super.TimeChangCallBack();
		byte cmdByte[] = new byte[3];
		cmdByte[0]=(byte) 0xe2;
		cmdByte[1]=0x01;
		cmdByte[2]=0x00;
		Time t = new Time();
		t.setToNow();
		if (t.second % 0x03 == 0){
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_BEFORE_16CS75_LOW) {
				cmdByte[2] = 0x00;
			} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_BEFORE_16CS75_MID) {
				cmdByte[2] = 0x01;
			} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_BEFORE_16CS75_HI_RIGHT_VIDEO) {
				cmdByte[2] = 0x02;
			} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_BEFORE_16CS75_LOW_360_VIDEO) {
				cmdByte[2] = 0x03;
			} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_17CS75) {
				cmdByte[2] = 0x04;
			} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_17CS35) {
				cmdByte[2] = 0x05;
			}
			sendCmdToCan(cmdByte,cmdByte.length);
		}
	}

	@Override
	public CanBaseData getCanbusData() {
		if (mCanbusData == null) {
			mCanbusData = new ChangAnData();
			return mCanbusData;
		}
		return mCanbusData;
	}

	private byte[] airArr = null;

	@Override
	public boolean ParseData(byte[] pData, int size) {
		Log.e(TAG, "pData>>> " + (pData[0] & 0xff) + "  size: " + size);
		switch (pData[0] & 0xff) {
		case 0x20:
			ReadKeyInfo(pData, size);
			break;
		// case 0x22:
		// ReadPanelnfo(pData, size);
		// break;
		case 0x21:
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_17CS35
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_YIDONG) {
				return false;
			}
			if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
				return false;
			}
			airArr = pData;
			ReadAirInfo(pData, size);
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, pData[1]);
			break;

		case 0x22:
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_17CS35
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_YIDONG) {
				return false;
			}

			ReadRearRadar(pData, size);
			break;
		case 0x23:
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_17CS35
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_YIDONG) {
				return false;
			}
			ReadFrontRadar(pData, size);
			break;
		case 0x29:
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_19COS || 
					CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_BEFORE_16CS75_LOW_360_VIDEO){
				return false;
			}
			// 如果是右视。则不显示 轨迹。
			if (mCanbusData.getRightVideo() == 1) {
				CanRadarVedioWindow.getInst().UpdateBackCarView(1, (char) 0);
				return false;
			}
			readAngleInfo(pData);
			break;
		case 0x30:
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_17CS75
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_YIDONG) {
				return false;
			}
			read360Video(pData);
			break;
		case 0x38:	
			ReadTpmsInfo(pData, size);
			ReadTpmsWarnInfo(pData, size);
			break;
		case 0x3a:
			ReadDoorInfo(pData, size);
			 mCanbusData.setRefreshType(CanBaseData.CanVersionType);
		    NotifyUI(mCanbusData, pData[1]);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, pData[1]);
			break;
		case 0x66:
//			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_BEFORE_16CS75
//				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_CX70s
//				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_YIDONG) {
//		      return false;
//	        } 
			ReadSettingInfo(pData, size);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, pData[1]);
			break;
			
		case 0x67:
			ReadLightInfo(pData, size);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, pData[1]);
			break;
		
		case  0xff:	//附加信息未加
			ReadVersionInfo(pData, size);
			break;

		}
		return false;
	}
	
	/**
	 * @param pData
	 * @param size
	 */
	private void ReadLightInfo(byte[] pData, int size) {
		Log.d(TAG, "ReadLightInfo item_light_info"+Util.getData(pData[2],0,1));
		item_light_info.setItemIndex(Util.getData(pData[2],0,1));
		initLight();
	}
	
	/**
	 * @param pData
	 * @param size
	 */
	private void ReadSettingInfo(byte[] pData, int size) {
		Log.d(TAG, "ReadSettingInfo pData=="+pData);
		item_elec_unlock.setItemIndex(Util.getData(pData[2],7,7));	//位置相反，未调
		item_run_auto_lock.setItemIndex(Util.getData(pData[2],6,6));
		item_off_auto_lock.setItemIndex(Util.getData(pData[2],5,5));
		
		item_front_light_delay.setItemIndex(Util.getData(pData[3],5,7));
		item_light_turn.setItemIndex(Util.getData(pData[3],3,4));
		
		item_wiper_help.setItemIndex(Util.getData(pData[4],6,6));
		
		item_unlock_auto_gas.setItemIndex(Util.getData(pData[5],7,7));
		Log.d(TAG, "ReadSettingInfo Util.getData(pData[5],5,6)=="
				+Util.getData(pData[5],5,6));
		if(Util.getData(pData[5],5,6) < 2) {
			item_unlock_fall_win.setItemIndex(Util.getData(pData[5],5,6));	//去掉了4S
		}
		item_air_auto_clean.setItemIndex(Util.getData(pData[5],4,4));
		
		initSetting();
	}

	/**
	 * 0到54 范围 -1 右 1 左
	 * 
	 * @param pData
	 */
	private void readAngleInfo(byte[] pData) {
		int eps = Util.get2byteToInt(pData[3], pData[2]);
		int direction = 0;
		if (Util.getData(pData[3], 7, 7) == 0) {
			direction = 1;
			eps = eps / 118;
		} else {
			direction = -1;
			eps = (0xff00 - eps) / 118;
		}

		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
	}

	// 车门数据有变化才刷新
	int old_door_data;

	private void ReadDoorInfo(byte[] pData, int size) {
		mDoorView.mFront = Util.getData(pData[2], 0, 0);
		mDoorView.mRear = Util.getData(pData[2], 1, 1);
		mDoorView.mRearRight = Util.getData(pData[2], 2, 2);
		mDoorView.mRearLeft = Util.getData(pData[2], 3, 3);
		mDoorView.mFrontRight = Util.getData(pData[2], 4, 4);
		mDoorView.mFrontLeft = Util.getData(pData[2], 5, 5);

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		} else {
			if (old_door_data != pData[2]) mDoorView.RefreshWithoutTimeout();
		}
		old_door_data = pData[2];
		
		mCanbusData.setRemindMile(Util.get2byteToInt(pData[3], pData[4]));
		Log.d(TAG, "ReadDoorInfo mCanbusData.getRemindMile()="+mCanbusData.getRemindMile());
		if(mCanbusData.getRemindMile() != 0){
			  mCanbusData.CanVersion = versionString +  "     "+getStr(R.string.changan_remain_oil) + mCanbusData.getRemindMile()+"KM";
		} else{
			   mCanbusData.CanVersion = versionString;
		}
		item_rear_mirror.setItemIndex(Util.getData(pData[5],7,7));
		initSetting();
		
	}

	private void read360Video(byte[] pData) {
		mCanbusData.setCam_360(Util.getData(pData[2], 7, 7));
		Log.i(TAG, "Read360Info cam 360 "+mCanbusData.getCam_360());
		Log.i(TAG, "Read360Info mbackCarStatus"+mbackCarStatus);	//别过滤，否则关不了倒车
		
		if(mCanbusData.getCam_360()==1) {
			handle360Video(true);
		}else {
			handle360Video(false);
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

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadFrontRadar(byte[] pData, int size) {
		mRadarVedioView.mFrontLeft = getRadarLevel(pData[2]);
		mRadarVedioView.mFrontRight = getRadarLevel(pData[5]);
		mFrontRadarView.mFrontLeft = getRadarLevel(pData[2]);
		mFrontRadarView.mFrontRight = getRadarLevel(pData[5]);
		Log.e(TAG, "mRadarVedioView.getShow(): " + mRadarVedioView.getShow());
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

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadKeyInfo(byte[] pData, int size) {
		release_type = 1;
		if ((pData[3] & 0xff) == 1) {
			press_type = 1;
			handleSWCPress(pData[2] & 0xFF);
		} else if ((pData[3] & 0xff) == 0) {
			handleSWCRelease(mCurrentSWCKeyCode);
		}

	}

	private void ReadAirInfo(byte[] pData, int size) {
		air_obj.dual(Util.getData(pData[2], 7, 7));//CS95
		air_obj.autoMode(Util.getData(pData[2], 4, 4));
		air_obj.AC(Util.getData(pData[2], 3, 3));
		if (Util.getData(pData[2], 2, 2) == 1) {
			air_obj.cycleMode(1);
		} else {
			air_obj.cycleMode(2);
		}
		air_obj.frontDisFog(Util.getData(pData[2], 1, 1));
		air_obj.rearDisFog(Util.getData(pData[2], 0, 0));
		air_obj.windMode(dealWindMode(pData[4]));
		air_obj.windLevelMax(8);
		air_obj.windLevel(pData[3]);

		if (air_obj.getWind_level() > 0) {
			air_obj.airPower(1);
		} else {
			air_obj.airPower(0);
		}
		
		if ((pData[5] & 0xFF) == 0x00) {
			air_obj.setLeftTemp("LO");
		} else if ((pData[5] & 0xFF) == 0xff) {
			air_obj.setLeftTemp("HI");
		} else {
			air_obj.setLeftTemp(0.5 + (pData[5] + 34) * 0.5 + "℃");
		}
		
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_CS95){
            if ((pData[6] & 0xFF) == 0x00) {
                air_obj.setRightTemp("LO");
            } else if ((pData[6] & 0xFF) == 0xFF) {
                air_obj.setRightTemp("HI");
            } else {
                float temp = (float)(float) (18 + (pData[6] - 1) * 0.5);
                air_obj.setRightTemp("" + temp + "℃");
            }
		}else {
			air_obj.setRightTemp("ONE");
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

	private int dealWindMode(int data) {
		switch (data) {
		case 0x00:
			return MyContants.WM_PARALLEL;
		case 0x01:
			return MyContants.WM_PARALLEL_DOWN;
		case 0x02:
			return MyContants.WM_DOWN;
		case 0x3:
			return MyContants.WM_UP;
		case 0x04:
			return MyContants.WM_UP_DOWN;

		}
		return 0;
	}

	/**
	 * @param pData
	 * @param size
	 */
	String versionString = "";
	private void ReadVersionInfo(byte[] pData, int size) {
		  byte[] data  = new byte[size];
			for(int i = 0;i < size - 2;i++) {
				data[i] = pData[i+2];
			}
			String isoString = "";
			try {
				isoString = new String(data,"ISO-8859-1");
			} catch (UnsupportedEncodingException e) {
				e.printStackTrace();
			}
			if(mCanbusData.getRemindMile() != 0) {
			    mCanbusData.CanVersion = isoString + "     "+getStr(R.string.changan_remain_oil) + mCanbusData.getRemindMile()+"KM";
			    Log.d(TAG, "ReadVersionInfo mCanbusData.CanVersion=="+mCanbusData.CanVersion);
			} else
			 mCanbusData.CanVersion = isoString;
			 mCanbusData.setRefreshType(CanBaseData.CanVersionType);
		     NotifyUI(mCanbusData, pData[1]);
		     versionString = isoString;
		     Log.d(TAG, "ReadVersionInfo isoString=="+isoString);
	} 

	@Override
	public void HandleCanbusMessage(Message msg) {
	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
			int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
			String mTitle, String mAlbum, String mArtist, String mDisplayname,
			int mHour, int mMinute, int mSecond) {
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

	@Override
	public void AccOffOnStatus(int AccOn) {
		super.AccOffOnStatus(AccOn);
		if (AccOn == 0) {
			old_door_data = 0;
		}
	}

	@Override
	public int[][] getMainMenuItemData() {
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_YIDONG){
			return 	Menu_YIDONG;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_17CS75){
			return 	Menu_17CS75;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_BEFORE_16CS75_LOW_360_VIDEO){
			return 	Menu_16CS75_360;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_BEFORE_16CS75_LOW ||
				CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_BEFORE_16CS75_HI_RIGHT_VIDEO||
				CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_BEFORE_16CS75_MID){
			return 	Menu_16CS75_N0_360;
		}
		return Menu;
	}

	public void handlePannelPress(byte[] pData) {
		if (mCurrentSWCKeyCode != 0 || mbSWCLongPress == true) {
			return;
		}
		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);

		switch (pData[2] & 0xff) {
		case 0x01:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x05:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
			break;
		case 0x21:
			goToOffset(pData[3] & 0xff, OpandoraKeyIndex.KEY_VOL_ADD);
			break;
		case 0x22:
			goToOffset(pData[3] & 0xff, OpandoraKeyIndex.KEY_VOL_DEC);
			break;
		case 0x29:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x30:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x35:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
			break;
		case 0x36:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
			break;
		case 0x37:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
			break;
		case 0x38:
		case 0x39:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
			break;
		case 0x40:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
			PerformSWCKey(mCurrentSWCKeyCode);
			mCurrentSWCKeyCode = 0;
			break;
		case 0x41:
			if (Utility.getSystemProperty("persist.sys.radiotype", "0").equals(
					"0")) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SCAN;
			} else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			}
			break;
		case 0x42:
			Util.startFileManager(mServiceContext);
			break;
		case 0x43:
			goToOffset(pData[3], OpandoraKeyIndex.KEY_SEEK_DOWN);
			break;
		case 0x44:
			goToOffset(pData[3], OpandoraKeyIndex.KEY_SEEK_UP);
			break;
		case 0x45:
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
					|| BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			} else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x46:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
			break;
		case 0x47:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			break;
		default:
			mCurrentSWCKeyCode = 0;
			break;
		}

	}

	public void goToOffset(int counter, int keyCode) {
		for (int i = 0; i < counter; i++) {
			PerformSWCKey(keyCode);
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

		case 0x05:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			break;
		case 0x06:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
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
		case 0x07:
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
			|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			} else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x08:
			 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			break;
		case 0x14:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
			break;
		case 0x0a:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x15://cs95
			// 0 普通收音。1内置收音。
		 
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
			break;
		case 0x16: //cs95
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
			break;
		case 0x17://cs95
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
			break;
		case 0x18://cs95
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
			break;
		case 0x19://cs95背光
			break;
		case 0x1A://cs95
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_SETTINGS;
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
		if (mCurrentSWCKeyCode == 0 || press_type != release_type) {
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

	// private ImageButton imgv;
	// class ChangAnRadarOnClick implements RadarOnClick{
	//
	// @Override
	// public void OnClick(View v, int value, boolean fromUser) {
	// // TODO Auto-generated method stub
	// byte [] cmdChange =new byte[4];
	// cmdChange[0]=(byte) 0x85;
	// cmdChange[1]=0x02;
	// cmdChange[2]=0x01;
	// cmdChange[3]=0x00;
	//
	// switch (v.getId()) {
	// case R.id.camera_change:
	// if(mRadarVedioView.getLayout()!=null)
	// {
	// if(mCanbusData.getCamDirection()==2)
	// {
	// imgv.setImageResource(R.drawable.cam_horiz);
	// mCanbusData.setCamDirection(0);
	// cmdChange[2]=0x02;
	// }else if(mCanbusData.getCamDirection()==0)
	// {
	// imgv.setImageResource(R.drawable.cam_vertical);
	// mCanbusData.setCamDirection(1);
	// cmdChange[2]=0x01;
	// }else if(mCanbusData.getCamDirection()==1)
	// {
	// imgv.setImageResource(R.drawable.cam_no_line);
	// mCanbusData.setCamDirection(2);
	// CanRadarVedioWindow.getInst().UpdateBackCarView(1, (char) 0);
	// cmdChange[2]=0x03;
	// }
	// }
	// break;
	//
	// default:
	// break;
	// }
	// sendCmdToCan(cmdChange, cmdChange.length);
	// cmdChange=null;
	// }
	// }

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		switch (v.getId()) {
		case R.id.air_set_air_off_on:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				sendStringCmd("e0020101");
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				sendStringCmd("e0020100");
			}
			break;
		case R.id.air_set_left_t_dec:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				sendStringCmd("e0020201");
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				sendStringCmd("e0020200");
			}
			break;
		case R.id.air_set_left_t_add:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				sendStringCmd("e0020301");
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				sendStringCmd("e0020300");
			}
			break;
		case R.id.air_set_fan_dec:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				sendStringCmd("e0020901");
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				sendStringCmd("e0020900");
			}
			break;
		case R.id.air_set_fan_add:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				sendStringCmd("e0020A01");
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				sendStringCmd("e0020A00");
			}
			break;
		case R.id.air_set_fornt_heat:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				sendStringCmd("e0021301");
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				sendStringCmd("e0021300");
			}
			break;
		case R.id.air_set_back_heat:
			Log.d(TAG, "air_set_back_heat on click!!");
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				sendStringCmd("e0021401");
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				sendStringCmd("e0021400");
			}
			break;
		case R.id.air_set_auto:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				sendStringCmd("e0021501");
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				sendStringCmd("e0021500");
			}
			break;
		case R.id.air_set_ac:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				sendStringCmd("e0021701");
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				sendStringCmd("e0021700");
			}
			break;
		case R.id.air_set_cycle_btn:
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_CX70s) {
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("e0021901");
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("e0021900");
				}
			} else {
				if (air_obj.getCycleMode() == 1) {// 内循环
					if (event.getAction() == MotionEvent.ACTION_DOWN) {
						sendStringCmd("e0022301");
					} else if (event.getAction() == MotionEvent.ACTION_UP) {
						sendStringCmd("e0022300");
					}
				} else if (air_obj.getCycleMode() == 2) {// 外循环
					if (event.getAction() == MotionEvent.ACTION_DOWN) {
						sendStringCmd("e0022201");
					} else if (event.getAction() == MotionEvent.ACTION_UP) {
						sendStringCmd("e0022200");
					}
				}
			}

			break;
		case R.id.air_set_wind_mode:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				sendStringCmd("e0022401");
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				sendStringCmd("e0022400");
			}
			break;
		case R.id.air_set_dual://CS95
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				sendStringCmd("e0021001");
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				sendStringCmd("e0021000");
			}
			break;
		case R.id.air_set_right_t_add:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				sendStringCmd("e0020501");
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				sendStringCmd("e0020500");
			}
			break;
		case R.id.air_set_right_t_dec:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				sendStringCmd("e0020401");
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				sendStringCmd("e0020400");
			}
			break;
		}

		return super.callBackOnTouch(v, event);
	}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		if (canActivity == null) {
			return;
		}
	   if (imageID == R.drawable.can_setting){
			((CanActivity) canActivity).switchFragment(HW_SettingFragmet.class.getName());
        }else if (imageID == R.drawable.can_air){
			((CanActivity) canActivity).switchFragment(Fragment_AirSetMondeo.class.getName());
        }else if (imageID == R.drawable.can_panorama) {
			 byte [] cmdChange =new byte[4];
			 cmdChange[0]=(byte) 0x85;
			 cmdChange[1]=0x02;
			 cmdChange[2]=0x00; 
			 cmdChange[3]=0x00; 
			 sendCmdToCan(cmdChange, cmdChange.length);
			 handle360Video(true);
        }else if (imageID == R.drawable.can_tpms) {
        	((CanActivity) canActivity).switchFragment(TpmsFragment.class.getName());
		}
	}

	public void sendStringCmd(String str) {
		byte[] cmdArr = null;
		cmdArr = ConvertHelper.hexString2ByteArray(str);
		sendCmdToCan(cmdArr, cmdArr.length);
		cmdArr = null;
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
		
		front_left_tpms.setPressureStr(dealTheBar(pData[3])+" bar");
		front_left_tpms.setTempStr(dealTheTemp(pData[4])+"℃");
		front_left_tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
		tpmsList.add(front_left_tpms);
		
		front_right_tpms.setPressureStr(dealTheBar(pData[5])+" bar");
		front_right_tpms.setTempStr(dealTheTemp(pData[6])+"℃");
		front_right_tpms.setTpmsIndex(MyContants.TYRE_FRONT_RIGHT);
		tpmsList.add(front_right_tpms);
		
		rear_left_tpms.setPressureStr(dealTheBar((pData[7]))+" bar");
		rear_left_tpms.setTempStr(dealTheTemp(pData[8])+"℃");
		rear_left_tpms.setTpmsIndex(MyContants.TYRE_REAR_LEFT);
		tpmsList.add(rear_left_tpms);
		
		rear_right_tpms.setPressureStr(dealTheBar((pData[9]))+" bar");
		rear_right_tpms.setTempStr(dealTheTemp(pData[10])+"℃");
		rear_right_tpms.setTpmsIndex(MyContants.TYRE_REAR_RIGHT);
		tpmsList.add(rear_right_tpms);
		
		
		bk_tpms.setPressureStr("_._");
		bk_tpms.setTpmsIndex(MyContants.TYRE_BK);
		tpmsList.add(bk_tpms);
		
		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		NotifyUI(mCanbusData, MyContants.TYRE_BK);
	}
	
	private int dealTheBar(byte pData) {
		int last = -1;
		if((pData&0x3f)>0x00 && (pData&0x3f)<0x3f) {
			last = pData&0x3f;
		}
		return last;
	}
	
	private float dealTheTemp(byte pData) {
		return  Util.floatCutOne(Util.get1byteToShort(pData)-40);
	}
	
	/**
	 * @param pData
	 * @param size
	 */
	private void ReadTpmsWarnInfo(byte[] pData, int size) {
		if(tpmsList.size()<5) return;
		 try {
			 dealTpmsWarn(pData[3],MyContants.TYRE_FRONT_LEFT);	//2
			 dealTpmsWarn(pData[5],MyContants.TYRE_FRONT_RIGHT);
			 dealTpmsWarn(pData[7],MyContants.TYRE_REAR_LEFT);
			 dealTpmsWarn(pData[9],MyContants.TYRE_REAR_RIGHT);	//5
		} catch (Exception e) {
			Log.i(TAG, "ReadTpmsWarnInfo tpms err "+e.getMessage());
		}
	}
	
	private void dealTpmsWarn(byte warn,int index) {
		String msg="";
		 if(Util.getData(warn,7,7)==0x01)  {	
			 msg=msg+getStr(R.string.hw_tire_bar_high)+'\n';
		 }
		 if(Util.getData(warn,6,6)==0x01)  {
			 msg=msg+getStr(R.string.hw_tire_bar_low)+'\n';
 		 } 
		 tpmsList.get(index).setTyrePressMsg(msg);
		 mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		 NotifyUI(mCanbusData, MyContants.TYRE_BK);
	}
	
	public ArrayList<ITpms> getTpms() {
		return tpmsList;
	}
	
	
	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		super.callBackSetClick(iSettingItem, which);
		Log.e(TAG,"callBackSetClick:" + iSettingItem.getItemTitle());
		if(iSettingItem.getItemTitle().			//保养信息，无回调，主动刷UI+向下发送命令
				equals(getStr(R.string.bnr_changan_maintain_infor))) {	
			 byte [] cmd_maintain = new byte[4];
			 cmd_maintain[0]=(byte) 0x85;
			 cmd_maintain[1]=0x02;
			 cmd_maintain[2]=(byte) mCanbusData.getCamDirection(); //平行模式等
			 cmd_maintain[3]=0x00;
			int mirror_state = item_rear_mirror.getItemIndex();
			Log.e(TAG, "which: " + which);
			if(which == 0) {
				cmd_maintain[3]=(byte) (0x00<<7|mirror_state<<6);
			}else { 
				
				cmd_maintain[3]=(byte) (0x01<<7|mirror_state<<6);
			}
			Log.d(TAG, "callBackSetClick bnr_changan_maintain_infor!!");
			sendCmdToCan(cmd_maintain, cmd_maintain.length);
			item_maintain_info.setItemIndex(which);		//没有回调接收，主动刷UI
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
			
		}else if (iSettingItem.getItemTitle().
				equals(getStr(R.string.hw_chAn_rear_mirror))) {
			 byte [] cmd_miorr = new byte[4];
			 cmd_miorr[0]=(byte) 0x85;
			 cmd_miorr[1]=0x02;
			 cmd_miorr[2]=(byte) mCanbusData.getCamDirection(); //平行模式等
			 cmd_miorr[3]=0x00;
			int maintain_state = item_maintain_info.getItemIndex();
			if(which == 0) {
				cmd_miorr[3]=(byte) (maintain_state<<7|0x00<<6);
			}else {  
				cmd_miorr[3]=(byte) (maintain_state<<7|0x01<<6);
			}
			sendCmdToCan(cmd_miorr, cmd_miorr.length);
			Log.d(TAG, "callBackSetClick hw_chAn_rear_mirror!!");
//			item_maintain_info.setItemIndex(which);		//回调接收，被动刷UI
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		}else if (iSettingItem.getItemTitle().equals(getStr(R.string.honda_carinfo_reset))) {
			 byte [] cmd_maintain = new byte[4];
			 cmd_maintain[0]=(byte) 0x88;
			 cmd_maintain[1]=0x02;
			 cmd_maintain[2]=0x0a; 
			 cmd_maintain[3]=0x00;
			sendCmdToCan(cmd_maintain, cmd_maintain.length);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		}else if (iSettingItem.getItemTitle().equals(getStr(R.string.hw_chAn_reset))) {
			 byte [] cmd_maintain = new byte[4];
			 cmd_maintain[0]=(byte) 0x88;
			 cmd_maintain[1]=0x02;
			 cmd_maintain[2]=(byte)0xff; 
			 cmd_maintain[3]=0x00;
			 sendCmdToCan(cmd_maintain, cmd_maintain.length);
			 mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			 NotifyUI(mCanbusData, 0);
		}
		
	}
	
	@Override
	public void dealAirSet() {
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_YIDONG){
			super.dealAirSet();
			return;
		}
		if (Util.isPort()) {
			if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
				CanApp.GetInstance().getActivity().finish();
			} else {
				Util.goToFragment(mServiceContext,
						Fragment_AirSetMondeo.class.getName());
			}
		}
	}
}
