package com.hcn.autocan.hiworld.VWGolfMQB;



import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Locale;

import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import com.hcn.autocan.hiworld.ford.Fragment_AirSetMondeo;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.common.*;
import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.RadarView;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarUpdateAndInit;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanWindowBase;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.VW.VWInfoFragment_hiworld;
import com.hcn.autocan.hiworld.gm.setting.HW_SettingFragmet;
import com.hcn.autocan.hiworld.gm.setting.IMenuItem;
import com.hcn.autocan.hiworld.gm.setting.ISettingItem;
import com.hcn.autocan.hiworld.gm.setting.MenuItem;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.gm.setting.SettingItem;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.LogUtil;
import com.hcn.util.SystemInfo;
import com.hcn.util.Util;


public class VW_Golf7_LY_DataDecorder_Hiwold extends CanDataBaseDecorder {

	private static final String TAG = "Golf";

	CanbusData_VWGolfMQB_Hiwold mCanbusData = null;
	CanDrivingModeSelect_Hiwold mCanDrivingModeSelect = null;
	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>(); 
	DrivingModeInfo mDrivingModeInfo = null;
	int[][] GolfMenuItemData = {
			{ R.drawable.can_setting, R.string.main_canset },
			{R.drawable.can_info, R.string.main_carinfo},  //车身显示 油量
			{ R.drawable.can_air_set, R.string.main_carAir } 
			};
	
	private boolean isCalling=false;
	private boolean isHaveTPMS = false;
	public int mRightTemp = 0;
	public int mLeftTemp = 0;
	byte[] pDataRadio = new byte[30];
	byte[] mAirArray = new byte[20];
	byte[] mDataTemp = new byte[20];
	byte[] mDataCarInfo_1 = new byte[20];
	byte[] mDataCarInfo_2 = new byte[20];
	byte[] mDataTPMS = null;
	byte[] mDataDrving = null;
	
	byte[] mSendRadioInfo = null;
	private VW_GolfRadarUpdateAndInit mvGolfRadarUpdateAndInit = null;
	VWRadarOnClick mRadarOnClick = null;


	//空调相关
	protected CanAirWindowDisp mAirView = null;
	private IAir air_obj;
	int [] AIR_INVISIBLE_ID= {
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_ac_max,
			R.id.air_set_ac,
			R.id.air_set_back_heat,
			R.id.air_set_dual,
			R.id.air_set_cycle_btn,
	};
	int [] VISIBLE_ID= {
			R.id.air_set_auto_level,
			R.id.air_set_steer,
	};


	public VW_Golf7_LY_DataDecorder_Hiwold(Context mContext) {
		super(mContext);
		// // 
		RadarView.setIsRardar_16(true);

		mDoorView = new CanDoorWindow(R.layout.door_layout);

		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
		mRadarVedioView.setMisRardar_16(true);
		mRadarView = new CanRadarWindow(R.layout.radar_layout);

		air_obj=new AIR();
		air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		air_obj.setVisibleID(VISIBLE_ID);
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);

		mCanbusData = new CanbusData_VWGolfMQB_Hiwold();
		if(SystemInfo.getInstance().hasAVM()){
			mRadarVedioView.SetRadarDisplay(2, true);
		}else {
			mRadarVedioView.SetRadarDisplay(0, true);
		}
		mCanbusData.RefreshType = CanBaseData.CanUINoneType;
		InitSetResetSetting();
		//initSetLanguage();

		SetISettingGetView(mISettingGetView);
		mCanbusData.CanVersion = "";
	}

	@Override
	public void RequestData() {
		// TODO Auto-generated method stub
		// 请求数据
	
	}

	@Override
	public boolean ParseData(byte[] pData, int size) {

		// // TODO Auto-generated method stub
		Log.i(TAG, pData[0] + " " + pData[1] + " " + pData[2] + " " + pData[3]);
		
		switch (pData[1]) {
		case 0x11:
			ReadBaseInfo(pData,size);
			break;
		case 0x31:
			ReadAirInfo(pData, size);
			break;
		case 0x46: // //
			ReadSetTyreSetting(pData, size);
			break;
		case (byte) 0x48: // //
			ReadAuxiliarySystemSetting(pData, size) ;
			break;	
		case 0x41:
			ReadRearFrontRadarInfo (pData, size);
			break;
		case 0x68: // //
			ReadSetLightInfo1(pData,size);
			break;
		case 0x64: // //
			ReadSetOpenAndClose(pData, size);
			break;
		case 0x71:
			ReadSetParkingAndManoeuvringSetting(pData, size);
			break;
		case (byte) 0xC1: // //
			ReadSetUnitInfo(pData, size) ;
			break;
		case (byte) 0xc3:
			ReadCarOtherInfo(pData, size);
			break;
		case (byte) 0xC4:
			
			break;
		default:
			break;
		}
		
		return false;
	}
	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub
	
	}
	IMenuItem CarOtherInfoMenuItem = null;
	private byte[] mDataCarOtherInfo = null;
	private void ReadCarOtherInfo(byte[] data,int size){
		if (mDataCarOtherInfo == null) {
			mDataCarOtherInfo = new byte[13];
            }
		boolean isChange = ! isSame(mDataCarOtherInfo,data);
		mCanbusData.m_MaintainUnit = data[4]; // //保养里程单位
		mCanbusData.m_MaintainCheckDis = Util.get2byteToInt(data[5],data[6])*100; // //保养检查于里程
		mCanbusData.m_MaintainCheckDay = Util.get2byteToInt(data[7],data[8]); // //保养检查于天数

		mCanbusData.m_MaintaincycleDis = Util.byteToInt(data[9])*100; // //保养周期于里程
		mCanbusData.m_MaintaincycleDay = Util.byteToInt(data[10]); // //保养周期于天数
		
		mCanbusData.m_WiperIsInMaintenancePosition = Util.getData(data[11], 7);  // //雨刷器在维护位置
		mCanbusData.m_OilQuantity = data[2];// //机油油量
		if (isChange) {
			updateOil();
			if (CarOtherInfoMenuItem == null) {
				CarOtherInfoMenuItem = new MenuItem();
            }
			CarOtherInfoMenuItem.setMenuTitle(getStr(R.string.maintenanceInformation));
			CarOtherInfoMenuItem.setMenuListtype(MenuItem.ListType_VIEW);
			allMenu = addToMenu(allMenu, CarOtherInfoMenuItem);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData,0);
            }
		
	}
	
	boolean isSame(byte [] data1 ,byte[] data2){
		boolean issame = true;
		//避免数组越界
		int len=data1.length>data2.length?data2.length:data1.length;
		for (int i = 0; i < len; i++) {
			if (data1[i] != data2[i]) {
	                  issame = false;
	                  data1[i] = data2[i];
                  }
            }
		return issame;
	}

	
	//单位设置-距离
	ISettingItem item_Unit_Distance = null;
	//单位设置-速度
	ISettingItem item_Unit_Speed = null;
	//单位设置-温度
	ISettingItem item_Unit_Temperature = null;
	//单位设置-容积
	ISettingItem item_Unit_Volume = null;
	//单位设置-油耗
	ISettingItem item_Unit_Consurmption = null;
	//单位设置-轮胎压力
	ISettingItem item_Unit_Pressure = null;
		
	ArrayList<ISettingItem> UnitList = null;
	IMenuItem Unitmenu = null;
	private byte[] mDataUnitInfo = null;	 
		
	private void ReadSetUnitInfo(byte[] data,int size){
		boolean isChange = false;
		 if (mDataUnitInfo == null) {
			 mDataUnitInfo = new byte[5];
			 isChange = true;
		 }
		 else {
		 	isChange = !isSame(mDataUnitInfo, data);
		 }
		 if (!isChange) {
	            return;
		 }
		//单位设置-距离里程
		if (item_Unit_Distance == null){
			item_Unit_Distance = new SettingItem();
			Object  nObject[][]  =
				 {{R.string.mile,R.string.km , } 
				 , {"02CA0102","02CA0101" }};
			item_Unit_Distance.setItemDialogObject(nObject);
			item_Unit_Distance.setItemTitleRid(R.string.UnitDistance);
			item_Unit_Distance.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
	
		item_Unit_Distance.setItemIndex(Util.getData(data[3], 7));
		
		
		
		item_Unit_Distance.setVisible(Util.getData(data[2], 7) == 1);
		if (UnitList == null) {
			UnitList = new ArrayList<ISettingItem>();
            }
		UnitList = addToSettingItem(UnitList, item_Unit_Distance);
		//单位设置-速度

		if (item_Unit_Speed == null){
			item_Unit_Speed = new SettingItem();
			Object  nObject[][]  =
				 {{R.string.mph,R.string.mileHour } 
				 , {"02CA0202" , "02CA0201" }};
			item_Unit_Speed.setItemDialogObject(nObject);
			item_Unit_Speed.setItemTitleRid(R.string.UnitSpeed);
			item_Unit_Speed.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_Unit_Speed.setItemIndex(Util.getData(data[3], 6));
		item_Unit_Speed.setVisible(Util.getData(data[2], 6) == 1);
		UnitList = addToSettingItem(UnitList, item_Unit_Speed);
		//单位设置-温度
		if (item_Unit_Temperature == null){
			item_Unit_Temperature = new SettingItem();
			Object  nObject[][]  =
				 {{R.string.Fahrenheit,R.string.Centigrade} 
				 , {"02CA0302","02CA0301"  }};
			item_Unit_Temperature.setItemDialogObject(nObject);
			item_Unit_Temperature.setItemTitleRid(R.string.UnitTemp);
			item_Unit_Temperature.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_Unit_Temperature.setItemIndex(Util.getData(data[3], 5));
		item_Unit_Temperature.setVisible(Util.getData(data[2], 5) == 1);
		UnitList = addToSettingItem(UnitList, item_Unit_Temperature);
		
		//单位设置-容积
		if (item_Unit_Volume == null){
			item_Unit_Volume = new SettingItem();
			Object  nObject[][]  =
				 {{R.string.L , R.string.galUS,R.string.galUK} 
				 , {"02CA0401" , "02CA0402","02CA0403" }};
			item_Unit_Volume.setItemDialogObject(nObject);
			item_Unit_Volume.setItemTitleRid(R.string.UnitVolm);
			item_Unit_Volume.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_Unit_Volume.setItemIndex(Util.getData(data[3],3,4));
		item_Unit_Volume.setVisible(Util.getData(data[2], 4) == 1);
		UnitList = addToSettingItem(UnitList, item_Unit_Volume);
		//单位设置-油耗
		if (item_Unit_Consurmption == null){
			item_Unit_Consurmption = new SettingItem();
			Object  nObject[][]  =
				 {{R.string.L100km , R.string.kmL,R.string.mpgUS,R.string.mpgUK} 
				 , {"02CA0501" , "02CA0502" ,"02CA0503" , "02CA0504" }};
			item_Unit_Consurmption.setItemDialogObject(nObject);
			item_Unit_Consurmption.setItemTitleRid(R.string.UnitConsum);
			item_Unit_Consurmption.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_Unit_Consurmption.setItemIndex(Util.getData(data[3],1,2));
		item_Unit_Consurmption.setVisible(Util.getData(data[2], 3) == 1);
		UnitList = addToSettingItem(UnitList, item_Unit_Consurmption);
		//单位设置-轮胎压力	
		if (item_Unit_Pressure == null){
			item_Unit_Pressure = new SettingItem();
			Object  nObject[][]  =
				 {{R.string.kPa , R.string.bar,R.string.psi} 
				 , {"02CA0601" , "02CA0602" ,"02CA0603"  }};
			item_Unit_Pressure.setItemDialogObject(nObject);
			item_Unit_Pressure.setItemTitleRid(R.string.UnitPress);
			item_Unit_Pressure.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_Unit_Pressure.setItemIndex(Util.getData(data[4],6,7));
		item_Unit_Pressure.setVisible(Util.getData(data[2], 2) == 1);
		UnitList = addToSettingItem(UnitList, item_Unit_Pressure);
		if (Unitmenu == null) {
			Unitmenu = new MenuItem();
            }
		Unitmenu.setMenuTitle(getStr(R.string.Doblo_Unit));
		Unitmenu.setSettingItem(UnitList);
		allMenu = addToMenu(allMenu, Unitmenu);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData,0);
	}
	
	//前部车窗
	ISettingItem item_open_FrontWindow  = null;
	//后部车窗
	ISettingItem item_open_RearWindow  = null;
	//滑动天窗
	ISettingItem item_open_SunRoof  = null;
	//自动上锁
	ISettingItem item_open_AutoLock  = null;
	//翻折后视镜
	ISettingItem item_open_FoldingRearviewMirror  = null;
	//车门解锁
	ISettingItem item_open_DoorUnlock  = null;
	//单独为行李箱解锁
	ISettingItem item_open_UnlockingTheTrunkSeparately  = null;

	ArrayList<ISettingItem> openList = null;
	IMenuItem openmenu = null;
	
	private byte[] mDataOpenAndClose = null;	 
	private void ReadSetOpenAndClose(byte[] data,int size){
		boolean isChange = false;
		 if (mDataOpenAndClose == null) {
			 mDataOpenAndClose = new byte[6];
			 isChange = true;
           }
		 else {
			isChange = !isSame(mDataOpenAndClose, data);
		}
		 if (!isChange) {
	            return;
           }
		if (item_open_FrontWindow == null){
			item_open_FrontWindow = new SettingItem();
			Object  nobject[][]=
				 {{R.string.close , R.string.open  } 
				 , {"026F0100" , "026F0101"}};
			item_open_FrontWindow.setItemDialogObject(nobject);
			item_open_FrontWindow.setItemTitleRid(R.string.FrontWindow);
			item_open_FrontWindow.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_open_FrontWindow.setItemIndex(Util.getData(data[4], 7));
		item_open_FrontWindow.setVisible(Util.getData(data[2], 7) == 1);
		if (openList == null) {
			openList = new ArrayList<ISettingItem>();
            }
		openList = addToSettingItem(openList, item_open_FrontWindow);
		
		if (item_open_RearWindow == null){
			item_open_RearWindow = new SettingItem();
			Object  nobject[][]=
				 {{R.string.close , R.string.open  } 
				 , {"026F0200" , "026F0201"}};
			item_open_RearWindow.setItemDialogObject(nobject);
			item_open_RearWindow.setItemTitleRid(R.string.RearWindow);
			item_open_RearWindow.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_open_RearWindow.setItemIndex(Util.getData(data[4], 6));
		item_open_RearWindow.setVisible(Util.getData(data[2], 6) == 1);
	
		openList = addToSettingItem(openList, item_open_RearWindow);
		
		if (item_open_SunRoof == null){
			item_open_SunRoof = new SettingItem();
			Object  nobject[][]=
				 {{R.string.close , R.string.open  } 
				 , {"026F0300" , "026F0301"}};
			item_open_SunRoof.setItemDialogObject(nobject);
			item_open_SunRoof.setItemTitleRid(R.string.sunRoof);
			item_open_SunRoof.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_open_SunRoof.setItemIndex(Util.getData(data[4], 5));
		item_open_SunRoof.setVisible(Util.getData(data[2], 5) == 1);
	
		openList = addToSettingItem(openList, item_open_SunRoof);
		//车门解锁;
		if (item_open_DoorUnlock == null){
			item_open_DoorUnlock = new SettingItem();
			Object  nobject[][]=
				 {{R.string.VehicleSide ,R.string.AllDoor } 
				 , {"026F0700" , "026F0701"}};
			item_open_DoorUnlock.setItemDialogObject(nobject);
			item_open_DoorUnlock.setItemTitleRid(R.string.DoorUnlock);
			item_open_DoorUnlock.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_open_DoorUnlock.setItemIndex(Util.getData(data[5], 5));
		item_open_DoorUnlock.setVisible(Util.getData(data[3], 5) == 1);

		openList = addToSettingItem(openList, item_open_DoorUnlock);
		//自动上锁
		if (item_open_AutoLock == null){
			item_open_AutoLock = new SettingItem();
			Object  nobject[][]=
				 {{R.string.close , R.string.open,   } 
				 , {"026F0500" , "026F0501"}};
			item_open_AutoLock.setItemDialogObject(nobject);
			item_open_AutoLock.setItemTitleRid(R.string.AutoLock);
			item_open_AutoLock.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_open_AutoLock.setItemIndex(Util.getData(data[5], 7));
		item_open_AutoLock.setVisible(Util.getData(data[3], 7) == 1);

		openList = addToSettingItem(openList, item_open_AutoLock);
		
		//翻折后视镜
		if (item_open_FoldingRearviewMirror == null){
			item_open_FoldingRearviewMirror = new SettingItem();
			Object  nobject[][]=
				 {{R.string.close , R.string.open,   } 
				 , {"026F0600" , "026F0601"}};
			item_open_FoldingRearviewMirror.setItemDialogObject(nobject);
			item_open_FoldingRearviewMirror.setItemTitleRid(R.string.FoldingRearviewMirror);
			item_open_FoldingRearviewMirror.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_open_FoldingRearviewMirror.setItemIndex(Util.getData(data[5], 6));
		item_open_FoldingRearviewMirror.setVisible(Util.getData(data[3], 6) == 1);

		openList = addToSettingItem(openList, item_open_FoldingRearviewMirror);
		
		//单独为行李箱解锁
		if (item_open_UnlockingTheTrunkSeparately == null){
			item_open_UnlockingTheTrunkSeparately = new SettingItem();
			Object  nobject[][]=
				 {{R.string.close , R.string.open,   } 
				 , {"026F0800" , "026F0801"}};
			item_open_UnlockingTheTrunkSeparately.setItemDialogObject(nobject);
			item_open_UnlockingTheTrunkSeparately.setItemTitleRid(R.string.UnlockingTheTrunkSeparately);
			item_open_UnlockingTheTrunkSeparately.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_open_UnlockingTheTrunkSeparately.setItemIndex(Util.getData(data[5], 4));
		item_open_UnlockingTheTrunkSeparately.setVisible(Util.getData(data[3], 4) == 1);

		openList = addToSettingItem(openList, item_open_UnlockingTheTrunkSeparately);
		
	
		if (openmenu == null) {
			openmenu = new MenuItem();
            }
		openmenu.setMenuTitle(getStr(R.string.openAndClose));
		openmenu.setSettingItem(openList);
		allMenu = addToMenu(allMenu, openmenu);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData,0);
	}

	//靠左行驶匹配
	ISettingItem item_light_Left_DrivingMatching = null;
	//智能大灯
	ISettingItem item_light_IntelligentLamp = null;
	
	//日间行车灯
	ISettingItem item_light_DayLight = null;
	//脚步空间照明
	ISettingItem item_light_Footwell = null;
	//车内照明
	ISettingItem item_light_CarInnei = null;
	//回家照明
	ISettingItem item_light_comingHome = null;
	//离家照明
	ISettingItem item_light_Leaving = null;
	
	private byte[] mDataLightInfo1 = null;
	ArrayList<ISettingItem> lightList = null;
	IMenuItem lightmenu = null;
	private void ReadSetLightInfo1(byte[] data,int size){
		 boolean isChange = false;
		 if (mDataLightInfo1 == null) {
			 mDataLightInfo1 = new byte[11];
			 isChange = true;
            }
		 else {
			isChange = !isSame(mDataLightInfo1, data);
		}
		 if (!isChange) {
	            return;
            }
		//靠左行驶匹配
		if (item_light_Left_DrivingMatching == null){
			item_light_Left_DrivingMatching = new SettingItem();
			Object object[][]=
				 {{R.string.close , R.string.open } 
				 , {"026D1300" , "026D1301" }};
			item_light_Left_DrivingMatching.setItemDialogObject(object);
			item_light_Left_DrivingMatching.setItemTitleRid(R.string.LeftDrivingMatching);
			item_light_Left_DrivingMatching.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_light_Left_DrivingMatching.setItemIndex(Util.getData(data[5], 6));
		item_light_Left_DrivingMatching.setVisible(Util.getData(data[2],5) == 1);
		if (lightList == null) {
			lightList = new ArrayList<ISettingItem>();
		}
		lightList = addToSettingItem(lightList, item_light_Left_DrivingMatching);
		//智能大灯
		if (item_light_IntelligentLamp == null){
			item_light_IntelligentLamp = new SettingItem();
			Object object[][]=
				 {{R.string.close , R.string.open } 
				 , {"026D1200" , "026D1201" }};
			item_light_IntelligentLamp.setItemDialogObject(object);
			item_light_IntelligentLamp.setItemTitleRid(R.string.IntelligentLamp);
			item_light_IntelligentLamp.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_light_IntelligentLamp.setItemIndex(Util.getData(data[5], 5));
		item_light_IntelligentLamp.setVisible(Util.getData(data[2],4) == 1);
		lightList = addToSettingItem(lightList, item_light_IntelligentLamp);
		//日间行车灯
		if (item_light_DayLight == null){
			item_light_DayLight = new SettingItem();
			Object light_DayLight[][]=
				 {{R.string.close , R.string.open } 
				 , {"026D1000" , "026D1001" }};
			item_light_DayLight.setItemDialogObject(light_DayLight);
			item_light_DayLight.setItemTitleRid(R.string.DaytimeRunningLight);
			item_light_DayLight.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_light_DayLight.setItemIndex(Util.getData(data[5], 4));
		item_light_DayLight.setVisible(Util.getData(data[2], 3) == 1);
		lightList = addToSettingItem(lightList, item_light_DayLight);
		
		//脚步空间照明
		if (item_light_Footwell == null){
			item_light_Footwell = new SettingItem();
			Object light_Footwell[][]=
				 {{R.string.golf_Minimum} 
				 , {"026D0F"  }};
			item_light_Footwell.setItemDialogObject(light_Footwell);
			item_light_Footwell.setItemTitleRid(R.string.FootEnvLight);
			item_light_Footwell.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
			item_light_Footwell.setItemIndexMax(100);
			item_light_Footwell.setItemIndexMin(0);
			item_light_Footwell.setItemIndexSetup(10);
			item_light_Footwell.setUnit("%");
		}
		item_light_Footwell.setItemIndex(data[6]);
		item_light_Footwell.setVisible(Util.getData(data[2], 2) == 1);
		lightList = addToSettingItem(lightList, item_light_Footwell);
		//车内照明
		if (item_light_CarInnei == null){
			item_light_CarInnei = new SettingItem();
			Object object[][]=
				 {{R.string.golf_Minimum} 
				 , {"026D11"  }};
			item_light_CarInnei.setItemDialogObject(object);
			item_light_CarInnei.setItemTitleRid(R.string.carinner);
			item_light_CarInnei.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
			item_light_CarInnei.setItemIndexMax(100);
			item_light_CarInnei.setItemIndexMin(0);
			item_light_CarInnei.setItemIndexSetup(10);
			item_light_CarInnei.setUnit("%");
		}
		item_light_CarInnei.setItemIndex(data[7]);
		item_light_CarInnei.setVisible(true);
		lightList = addToSettingItem(lightList, item_light_CarInnei);
		
		//回家照明
		if (item_light_comingHome == null){
			item_light_comingHome = new SettingItem();
			Object  light_comingHome[][]=
				 {{R.string.golr_10s,R.string.golr_20s,R.string.golr_30s} 
				 , {"026D0D01", "026D0D02", "026D0D03" }};
			item_light_comingHome.setItemDialogObject(light_comingHome);
			item_light_comingHome.setItemTitleRid(R.string.ComeHomeFun);
			item_light_comingHome.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		int value = 0;
		if (Util.getData(data[5], 2,3) == 0) {
			value = 0;
            }
		else {
			value = Util.getData(data[5], 2,3) -1;
		}
		item_light_comingHome.setItemIndex(value);
		item_light_comingHome.setVisible(Util.getData(data[2], 1) == 1);
		lightList = addToSettingItem(lightList, item_light_comingHome);
		
		//离家照明
		if (item_light_Leaving == null){
			item_light_Leaving = new SettingItem();
			Object  light_Leaving[][]=
				 {{R.string.close,R.string.golr_10s,R.string.golr_20s,R.string.golr_30s} 
				 , {"026D0E00","026D0E01", "026D0E02", "026D0E03" }};
			item_light_Leaving.setItemDialogObject(light_Leaving);
			item_light_Leaving.setItemTitleRid(R.string.LeaveHomeFun);
			item_light_Leaving.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		item_light_Leaving.setItemIndex(Util.getData(data[5], 0,1));
		item_light_Leaving.setVisible(Util.getData(data[2], 0) == 1);
		lightList = addToSettingItem(lightList, item_light_Leaving);
		
		if (lightmenu == null) {
			lightmenu = new MenuItem();
            }
		lightmenu.setMenuTitle(getStr(R.string.golf_Light_info));
		lightmenu.setSettingItem(lightList);
		allMenu = addToMenu(allMenu, lightmenu);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData,0);
	}
	
	//轮胎压力监控显示
		ISettingItem item_AuxiliarySystem_rainsensor  = null;

		ArrayList<ISettingItem> AuxiliarySystemList = null;
		IMenuItem AuxiliarySystemmenu = null;
		
		private byte[] mDataAuxiliarySystemSetting = null;
		//辅助系统
		private void ReadAuxiliarySystemSetting(byte[] data,int size){
			 boolean isChange = false;
			 if (mDataAuxiliarySystemSetting == null) {
				 mDataAuxiliarySystemSetting = new byte[4];
				 isChange = true;
	            }
			 else {
				isChange = !isSame(mDataAuxiliarySystemSetting, data);
			}
			 if (!isChange) {
		            return;
	            }

			if (item_AuxiliarySystem_rainsensor == null){
				item_AuxiliarySystem_rainsensor = new SettingItem();
				Object object[][]=
					 {{R.string.close , R.string.open } 
					 , {"024D0100" , "024D0101" }};
				item_AuxiliarySystem_rainsensor.setItemDialogObject(object);
				item_AuxiliarySystem_rainsensor.setItemTitleRid(R.string.rainsensor);
				item_AuxiliarySystem_rainsensor.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
			}
			item_AuxiliarySystem_rainsensor.setItemIndex(Util.getData(data[3], 7));
			item_AuxiliarySystem_rainsensor.setVisible(Util.getData(data[2], 7) == 1);
			 if (AuxiliarySystemList == null) {
				 AuxiliarySystemList=new ArrayList<ISettingItem>();
			 }
			 AuxiliarySystemList = addToSettingItem(AuxiliarySystemList,item_AuxiliarySystem_rainsensor);
		
			 if (AuxiliarySystemmenu == null) {
				 AuxiliarySystemmenu = new MenuItem();
			 }
			 AuxiliarySystemmenu.setMenuTitle(getStr(R.string.AuxiliarySystem));
			 AuxiliarySystemmenu.setSettingItem(AuxiliarySystemList);
			 allMenu = addToMenu(allMenu, AuxiliarySystemmenu);
			 mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData,0);
		}
	
	//轮胎压力监控显示
	ISettingItem item_tyre_pressure  = null;
	//冬季轮胎车速报警
	ISettingItem item_tyre_Winter_speed_alarm  = null;
	//车速报警值
	ISettingItem item_tyre_alarm_value  = null;
	//直接式胎压检测
	ISettingItem item_tyre_pressure_check  = null;
	ArrayList<ISettingItem> tyreList = null;
	IMenuItem tyremenu = null;
	
	private byte[] mDataTyreSetting = null;
	//轮胎设定信息
	private void ReadSetTyreSetting(byte[] data,int size){
		 boolean isChange = false;
		 if (mDataTyreSetting == null) {
			 mDataTyreSetting = new byte[5];
			 isChange = true;
            }
		 else {
			isChange = !isSame(mDataTyreSetting, data);
		}
		 if (!isChange) {
	            return;
            }
		//冬季轮胎车速报警
		Object tyre_Winter_speed_alarm[][]=
			 {{ R.string.hw_gm_close , R.string.hw_gm_open }
			 ,{"024B0200","024B0201"}};
		item_tyre_Winter_speed_alarm = initItem(item_tyre_Winter_speed_alarm, R.string.SpeedWarning ,tyre_Winter_speed_alarm,
					MyContants.SETTING_ITEM_TYPE_MULTI,Util.getData(data[2], 6),
					Util.getData(data[3], 7));
		 if (tyreList == null) {
			 tyreList=new ArrayList<ISettingItem>();
		 }
		 tyreList = addToSettingItem(tyreList,item_tyre_Winter_speed_alarm);
		//车速报警值
		Object tyre_alarm_value[][]=
			 {{R.string.space}
			 ,{"024B03"}};
		item_tyre_alarm_value = initItem(item_tyre_alarm_value, R.string.SpeedWarningData ,tyre_alarm_value,
					MyContants.SETTING_ITEM_TYPE_OTHERS_BIG,Util.getData(data[2], 6),
					Util.get1byteToShort(data[4]));
		 item_tyre_alarm_value.setItemIndexMax(240);
		 item_tyre_alarm_value.setItemIndexMin(30);
		 item_tyre_alarm_value.setItemIndexSetup(10);
		 item_tyre_alarm_value.setUnit("Km/h");
		 tyreList = addToSettingItem(tyreList,item_tyre_alarm_value);

		 if (tyremenu == null) {
			 tyremenu = new MenuItem();
		 }
		 mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		 NotifyUI(mCanbusData,0);
		 tyremenu.setMenuTitle(getStr(R.string.tireSetting));
		 tyremenu.setSettingItem(tyreList);
		 allMenu = addToMenu(allMenu, tyremenu);
		 mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData,0);
	}
	
	//自动激活
	ISettingItem item_parking_ActivateAuto = null;
	//前部音量
	ISettingItem item_parking_FrontVol = null;
	//前部提示音调
	ISettingItem item_parking_FrontTone = null;
	//后部提示音量
	ISettingItem item_parking_RearVol = null;
	//后部提示音调
	ISettingItem item_parking_RearToneVol = null;
	
	ArrayList<ISettingItem> parkingList = null;
	IMenuItem parkingmenu = null;
		
	private byte[] mDataParkingAndManoeuvringSetting = null;
	//泊车和驶出辅助
	private void ReadSetParkingAndManoeuvringSetting(byte[] data,int size){
		//自动激活
		 boolean isChange = false;
		 if (mDataParkingAndManoeuvringSetting == null) {
			 mDataParkingAndManoeuvringSetting = new byte[9];
			 isChange = true;
            }
		 else {
			isChange = !isSame(mDataParkingAndManoeuvringSetting, data);
		}
		 if (!isChange) {
	            return;
            }
		 
		 Object parking_ActivateAuto[][]=
			 {{ R.string.hw_gm_close , R.string.hw_gm_open }
			 ,{"027A0500","027A0501"}};
		 item_parking_ActivateAuto = initItem(item_parking_ActivateAuto, R.string.ActiveAuto ,parking_ActivateAuto,
					MyContants.SETTING_ITEM_TYPE_MULTI,Util.getData(data[2], 7),
					Util.getData(data[3], 7));
		if (parkingList == null) {
			parkingList = new ArrayList<ISettingItem>();
            }
		 parkingList=addToSettingItem(parkingList, item_parking_ActivateAuto);
		//前部音量
		 Object parking_FrontVol[][]=
			 {{R.string.space}
			 ,{"027A01" }};
		 item_parking_FrontVol = initItem(item_parking_FrontVol, R.string.FrontVol ,parking_FrontVol,
					MyContants.SETTING_ITEM_TYPE_OTHERS_BIG,Util.getData(data[2], 7),
							data[4]);
		 item_parking_FrontVol.setItemIndexMax(9);
		 item_parking_FrontVol.setItemIndexMin(1);
		 item_parking_FrontVol.setItemIndexSetup(1);
		 parkingList=addToSettingItem(parkingList, item_parking_FrontVol);
		 //前部提示音调

		 Object parking_FrontTone[][]=
			 {{R.string.space}
			 ,{"027A02" }};
		 item_parking_FrontTone  = initItem(item_parking_FrontTone, R.string.FrontToneSet ,parking_FrontTone,
					MyContants.SETTING_ITEM_TYPE_OTHERS_BIG,Util.getData(data[2], 7),
							data[5]);
		 item_parking_FrontTone.setItemIndexMax(9);
		 item_parking_FrontTone.setItemIndexMin(1);
		 item_parking_FrontTone.setItemIndexSetup(1);
		 parkingList=addToSettingItem(parkingList, item_parking_FrontTone);
		 //后部提示音量
		 Object parking_RearVol[][]=
			 {{R.string.space}
			 ,{"027A03" }};
		 item_parking_RearVol = initItem(item_parking_RearVol, R.string.RearVol,parking_RearVol,
					MyContants.SETTING_ITEM_TYPE_OTHERS_BIG,Util.getData(data[2], 7),
							data[6]);
		 item_parking_RearVol.setItemIndexMax(9);
		 item_parking_RearVol.setItemIndexMin(1);
		 item_parking_RearVol.setItemIndexSetup(1);
		 parkingList=addToSettingItem(parkingList, item_parking_RearVol);
		//后部提示音调
		 Object parking_RearToneVol[][]=
			 {{R.string.space}
			 ,{"027A04"}};
		 item_parking_RearToneVol = initItem(item_parking_RearToneVol,R.string.RearToneSet,parking_RearToneVol,
					MyContants.SETTING_ITEM_TYPE_OTHERS_BIG,Util.getData(data[2],7),
					data[7]);
		 item_parking_RearToneVol.setItemIndexMax(9);
		 item_parking_RearToneVol.setItemIndexMin(1);
		 item_parking_RearToneVol.setItemIndexSetup(1);
		 parkingList=addToSettingItem(parkingList, item_parking_RearToneVol);
		if (parkingmenu == null) {
			parkingmenu = new MenuItem();
            }
		 parkingmenu.setMenuTitle(getStr(R.string.parkandmanoeuvring));
		 parkingmenu.setSettingItem(parkingList);
		 
		 allMenu = addToMenu(allMenu, parkingmenu);
		 mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData,0);
	}
	
	//所有设置
	ISettingItem item_all_setting_reset =  null;
	
	ArrayList<ISettingItem> resetListMenu =  null;
	IMenuItem resetmenuMeter = null;
	
	
	
	public String getStr(int str_id)
	{
		return mServiceContext.getResources().getString(str_id);
	}
	
	private ISettingItem initItem(ISettingItem settingItem,int itemTitle,Object[][]settings,int dialogtype,int have
			,int curValue){
		if (settingItem == null) {
			settingItem = new  SettingItem();
			settingItem.setItemTitleRid(itemTitle);
			settingItem.setItemType(dialogtype);
			settingItem.setItemDialogObject(settings);
            }
		
		settingItem.setVisible(have == 1 ? true:false);
	
		 settingItem.setItemIndex(curValue);
		 return settingItem;
	}
	
	private void InitSetResetSetting(){
		//所有设置
		 Object all_setting[][]=
				{{R.string.space}
			 ,{"001A" }};
		 
		 item_all_setting_reset = initItem(item_all_setting_reset, R.string.AllSetting,all_setting,
				MyContants.SETTING_ITEM_TYPE_SINGLE,1,0);
		
		
		 
		 if (resetListMenu == null) {
			 resetListMenu = new ArrayList<ISettingItem>();
	      }
		 resetListMenu=addToSettingItem(resetListMenu, item_all_setting_reset);
		 if (resetmenuMeter == null) {
			 resetmenuMeter = new MenuItem();
		 }
		 
		 resetmenuMeter.setMenuTitle(getStr(R.string.Restorefactorysettings));
		 resetmenuMeter.setSettingItem(resetListMenu); 
		if (allMenu == null) {
			allMenu = new ArrayList<IMenuItem>();
            }
		allMenu=addToMenu(allMenu, resetmenuMeter);
		 
	}

	private byte[] preData = null;
	private int leftTemp, rightTemp;
	private void ReadAirInfo(byte[] pData, int size) {
		if(!Util.checkDiff(pData,preData,size,2)){
			return;
		}
		preData = pData;
		//
		air_obj.airPower(Util.getData(pData[2],6));
		air_obj.AC(Util.getData(pData[2],2));
		air_obj.setAutoLevel(Util.getData(pData[2],0,1)+1);

		air_obj.Sync(Util.getData(pData[2],7));
		air_obj.setHeatSteer(Util.getData(pData[3],7));
		air_obj.frontDisFog(Util.getData(pData[3],6));
		air_obj.autoMode(Util.getData(pData[3],3));
		air_obj.rearDisFog(Util.getData(pData[4],5));
		air_obj.frontDisFog(Util.getData(pData[4],4));
		air_obj.leftChairHeat(Util.getData(pData[4],2,3));
		air_obj.rightChairHeat(Util.getData(pData[4],0,1));
		air_obj.leftChairWind(Util.getData(pData[5],2,3));
		air_obj.rightChairWind(Util.getData(pData[5],0,1));
		switch(pData[6]){
			case 0x01:
				air_obj.windMode(MyContants.WM_AUTO);
				break;
			case 0x03:
				air_obj.windMode(MyContants.WM_DOWN);
				break;
			case 0x05:
				air_obj.windMode(MyContants.WM_PARALLEL_DOWN);
				break;
			case 0x06:
				air_obj.windMode(MyContants.WM_PARALLEL);
				break;
			case 0x0B:
				air_obj.windMode(MyContants.WM_UP);
				break;
			case 0x0C:
				air_obj.windMode(MyContants.WM_UP_DOWN);
				break;
			case 0x0D:
				air_obj.windMode(MyContants.WM_UP_PARALLEL);
				break;
			case 0x0E:
				air_obj.windMode(MyContants.WM_UP_PARALLEL_DOWN);
				break;
			default:
				air_obj.windMode(MyContants.WM_NULL);
				break;
		}
		air_obj.windLevelMax(7);
		air_obj.windLevel(pData[7]&0xFF);
		if(pData[8] == (byte)0xFE){
			air_obj.setLeftTemp("LO");
		}else if(pData[8] == (byte)0xFF){
			air_obj.setLeftTemp("HI");
		}else{
			air_obj.setLeftTemp((pData[8]&0xFF)*0.5f +"℃");
		}
		leftTemp = pData[8]&0xFF;
		if(pData[9] == (byte)0xFE){
			air_obj.setRightTemp("LO");
		}else if(pData[9] == (byte)0xFF){
			air_obj.setRightTemp("HI");
		}else{
			air_obj.setRightTemp((pData[9]&0xFF)*0.5f +"℃");
		}
		rightTemp = pData[9]&0xFF;
		if(Util.isPort()){
			mAirView.Refresh();
		}else{
			if(CanApp.air_show && (air_obj.getPowerFlag()==1 || air_obj.getWind_level()>0)){
				mAirView.Refresh();
			}else{
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
			}
		}
		mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mCanbusData, 0);
	}
	
	
	private String LeftRightTemp(int unit,float temperature){
		String string = "";
		if (temperature == 0xFE) {
			 string = "Low";
            }
		else if (temperature ==  0xFF) {
			string = "Hi";
		}
		else {
			if (unit == 1) {
				string = String.format(Locale.ENGLISH,"%.1f",temperature/2.0f)
						+ CanApp.GetInstance().getApplicationContext().getString(R.string.Centigrade);
			} else {
				string = (String.format("%d", (int)temperature/2)
						+ CanApp.GetInstance().getApplicationContext().getString(R.string.Fahrenheit));
			}
		}
		return string;
	}

	int old_door_data;
	ICarInfoItem item_turn_left=new CarInfoItem();
	ICarInfoItem item_turn_right=new CarInfoItem();

	private void ReadBaseInfo(byte[] pData, int size) {
		if (myCarInfoList==null){
			myCarInfoList=new ArrayList<>();
		}

		String mString = "";
		for (int i = 0; i < size; i++) {
			mString = Integer.toHexString(pData[i] & 0xff)+" ";
		}
		LogUtil.i("whj", mString);
		boolean haveradarChange = false;
		if (mDataTemp[0] != pData[2]) {
			mDataTemp[0] = pData[2];
			haveradarChange = Util.getData(pData[2], 5) == 1 ? true:false;
			if (haveradarChange != mCanbusData.mHaveRadar) {
				mCanbusData.mHaveRadar = haveradarChange;
				haveradarChange = true;
			}
			  
			if (!mCanbusData.mHaveRadar) {
				if (mRadarVedioView.getShow()) {
					mRadarVedioView.HideMsg();
				}
				if (mRadarView.getShow()) {
					mRadarView.HideMsg();
				}
			} else {
				if (!mRadarView.getShow() && haveradarChange&&!SystemInfo.getInstance().hasAVM()) {
					mRadarView.RefreshWithoutTimeout();
				}
				if (mbackCarStatus == START) {
					if (!mRadarVedioView.getShow()&&!SystemInfo.getInstance().hasAVM()) {
						mRadarVedioView.RefreshWithoutTimeout();
					}
				}
			}
			mCanbusData.misPark = (byte) Util.getData(pData[2], 3);		
			mCanbusData.misRev = Util.getData(pData[2], 2) == 1 ? true:false;
			mCanbusData.mIllState = (byte) Util.getData(pData[2], 1);
			mCanbusData.mAccState = (byte) Util.getData(pData[2], 0);
		}
		
		
		if (mDataTemp[2] != pData[4]) {
			mDataTemp[2] = pData[4];
			if ((pData[4] & 0xFF) != 0) {
				handleSWCPress(pData[4] & 0xFF);
			} else {// 释放按键
				handleSWCRelease(mCurrentSWCKeyCode);
			}
		}
		
		if (mDataTemp[5] != pData[7]) {
			int brightness = (pData[7] & 0xFF);
			handleCanIlluminPWM(brightness);
			mDataTemp[5] = pData[7];
		}
		
		if (mDataTemp[6] != pData[8] || mDataTemp[7] != pData[9]) {
			mDataTemp[6] = pData[8];
			mDataTemp[7] = pData[9];
			ReadAngleInfo(pData[8], pData[9]);
		}
		if (mDataTemp[9] != pData[11]) {
			mDataTemp[9] = pData[11];
			mDoorView.mFront = Util.getData(pData[11], 2);
			mDoorView.mRear = Util.getData(pData[11], 3);
			mDoorView.mFrontLeft = Util.getData(pData[11], 7);
			mDoorView.mFrontRight = Util.getData(pData[11], 6);
			mDoorView.mRearLeft = Util.getData(pData[11], 5);
			mDoorView.mRearRight = Util.getData(pData[11], 4);
			if (Util.getData(pData[11],1) == 1){
				handleRightVideo(true);
			}else {
				handleRightVideo(false);
			}
		
			int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
					+ mDoorView.mFrontLeft + mDoorView.mFrontRight
					+ mDoorView.mRearLeft + mDoorView.mRearRight;
			if (nIsHasOneOpen == 0) {
				mDoorView.HideMsg();
			} else {
				if(old_door_data != Util.getData(pData[11],2,7)) {
					mDoorView.RefreshWithoutTimeout();
				}

			}
			old_door_data=Util.getData(pData[11], 2, 7);
            }
		item_turn_left.setTitle(getStr(R.string.turn_left));
		if (Util.getData(pData[11],0)==1){
			item_turn_left.setValue(getStr(R.string.ON));
		}else {
			item_turn_left.setValue(getStr(R.string.OFF));
		}
		if (!myCarInfoList.contains(item_turn_left)){
			myCarInfoList.add(item_turn_left);
		}
		item_turn_right.setTitle(getStr(R.string.turn_right));
		if (Util.getData(pData[11],1)==1){
			item_turn_right.setValue(getStr(R.string.ON));
		}else {
			item_turn_right.setValue(getStr(R.string.OFF));
		}
		if (!myCarInfoList.contains(item_turn_right)){
			myCarInfoList.add(item_turn_right);
		}
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData,0);
	}

	@Override
	public void handleSWCPress(int keycode) {
		mbSWCLongPress = false;
		mSWCKeyIntervalTime = 0;
		mHandler.removeMessages(SWC_LONG_PRESS);
		Log.i("whj_key", "handleSWCPress " + keycode + "  mbSWCLongPress " + mbSWCLongPress);
		mSWCKeyIntervalTime = System.currentTimeMillis();
		switch (keycode) {
		case 0x00:
			break;
		case 0x01:// 音量长按500MS
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
			PerformSWCKey(OpandoraKeyIndex.KEY_VOL_ADD);
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
			break;
		case 0x02:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
			PerformSWCKey(OpandoraKeyIndex.KEY_VOL_DEC);
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
			break;
		case 0x03:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			PerformSWCKey(OpandoraKeyIndex.KEY_MUTE);
			break;
		case 0x04:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			PerformSWCKey(OpandoraKeyIndex.KEY_MUTE);
			break;
		case 0x05:
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
			BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			}else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			PerformSWCKey(mCurrentSWCKeyCode);
			break;
		case 0x06:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			PerformSWCKey(mCurrentSWCKeyCode);
			break;
		case 0x09:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x08:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x0A:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
			PerformSWCKey(OpandoraKeyIndex.KEY_MODE);
			break;
		default:
			mCurrentSWCKeyCode = 0;
			break;
		}
		
	}

	@Override
	public void handleSWCRelease(int keycode) {
		Log.i("whj_key", "handleSWCRelease removeMessages SWC_LONG_PRESS" + keycode + "  mbSWCLongPress " + mbSWCLongPress);
		mHandler.removeMessages(SWC_LONG_PRESS);
		mCurrentSWCKeyCode = -1;
		mSWCKeyIntervalTime = 0;
		Log.i("whj_key", "handleSWCRelease keycode" + mCurrentSWCKeyCode + "  mbSWCLongPress " + mbSWCLongPress);

		if (mbSWCLongPress) {
			mbSWCLongPress = false;
			return;
		}
		switch(keycode){
			case OpandoraKeyIndex.KEY_SEEK_UP:
				PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_UP);
				break;
			case OpandoraKeyIndex.KEY_SEEK_DOWN:
				PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_DOWN);
				break;
		}
	
	}
	
	public void handleSWCLongPress() {
		Log.i("whj_key", "handleSWCLongPress"  + "  mbSWCLongPress " + mbSWCLongPress);
		mbSWCLongPress = true;
		switch (mCurrentSWCKeyCode) {
		case OpandoraKeyIndex.KEY_VOL_ADD:
			PerformSWCKey(OpandoraKeyIndex.KEY_VOL_ADD);
			break;
		case OpandoraKeyIndex.KEY_VOL_DEC:
			PerformSWCKey(OpandoraKeyIndex.KEY_VOL_DEC);
			break;
		case OpandoraKeyIndex.KEY_SEEK_UP:
			PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_UP,CallbackConstant.KeyStatus.KeyLongPress);
			mHandler.removeMessages(SWC_LONG_PRESS);
			break;
		case OpandoraKeyIndex.KEY_SEEK_DOWN:
			PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_DOWN,CallbackConstant.KeyStatus.KeyLongPress);
			mHandler.removeMessages(SWC_LONG_PRESS);
			break;
		default:
			mbSWCLongPress = false;
			break;
		}
		mSWCKeyIntervalTime = System.currentTimeMillis();
	}

	private void ReadAngleInfo(byte pHData,byte pLdata) {
		int eps = 0;
		
		int direction=0;
		short data = Util.MakeWordShort(pLdata, pHData);
		if (data < 0) {
			eps = ~data - 1;
			eps = Math.abs(eps);
			direction = 1;
		}
		else {
			direction = -1;
			eps = data;
		}
		
		if (eps > 540) {
			eps = 540;
		}
		eps = eps*54/540;
		LogUtil.i("whj", "direction = " + direction+" eps = " + eps);
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
	}


	@Override
	public int[][] getMainMenuItemData() {
		// TODO Auto-generated method stub
		return GolfMenuItemData;
	}

	private byte[] mDataRearFrontRadarInfo = null;
	private void ReadRearFrontRadarInfo(byte[] pData, int size) {
		boolean isChange = false;
		if (mDataRearFrontRadarInfo == null) {
			mDataRearFrontRadarInfo = new byte[18];
			isChange = true;
            }
		else {
			isChange = !isSame(mDataRearFrontRadarInfo, pData);
		}
		if (!isChange) {
	            return;
            }
		mRadarView.mRearLeft = mCanbusData.mHaveRadar?GetRadarLevel_6(Util.get1byteToShort(pData[2])):0;
		mRadarView.mRearMidLeft = mCanbusData.mHaveRadar?GetRadarLevel_8(Util.get1byteToShort(pData[3])):0;
		mRadarView.mRearMidRight = mCanbusData.mHaveRadar?GetRadarLevel_8(Util.get1byteToShort(pData[4])):0;
		mRadarView.mRearRight = mCanbusData.mHaveRadar?GetRadarLevel_6(Util.get1byteToShort(pData[5])):0;
		
		mRadarVedioView.mRearLeft = mCanbusData.mHaveRadar?GetRadarLevel_6(Util.get1byteToShort(pData[2])):0;
		mRadarVedioView.mRearMidLeft = mCanbusData.mHaveRadar?GetRadarLevel_8(Util.get1byteToShort(pData[3])):0;
		mRadarVedioView.mRearMidRight = mCanbusData.mHaveRadar?GetRadarLevel_8(Util.get1byteToShort(pData[4])):0;
		mRadarVedioView.mRearRight = mCanbusData.mHaveRadar?GetRadarLevel_6(Util.get1byteToShort(pData[5])):0;
		int frontLeft = Util.get1byteToShort(pData[6]);
		int frontMidleft = Util.get1byteToShort(pData[7]);
		int frontMidRight = Util.get1byteToShort(pData[8]);
		int frontFrontRight = Util.get1byteToShort(pData[9]);
		
		mRadarView.mFrontLeft = mCanbusData.mHaveRadar?GetRadarLevel_6(frontLeft):0;
		mRadarView.mFrontMidLeft = mCanbusData.mHaveRadar?GetRadarLevel_8(frontMidleft):0;
		mRadarView.mFrontMidRight = mCanbusData.mHaveRadar?GetRadarLevel_8(frontMidRight):0;
		mRadarView.mFrontRight = mCanbusData.mHaveRadar?GetRadarLevel_6(frontFrontRight):0;
		
		mRadarVedioView.mFrontLeft = mCanbusData.mHaveRadar?GetRadarLevel_6(frontLeft):0;
		mRadarVedioView.mFrontMidLeft = mCanbusData.mHaveRadar?GetRadarLevel_8(frontMidleft):0;
		mRadarVedioView.mFrontMidRight = mCanbusData.mHaveRadar?GetRadarLevel_8(frontMidRight):0;
		mRadarVedioView.mFrontRight = mCanbusData.mHaveRadar?GetRadarLevel_6(frontFrontRight):0;

		if (mbackCarStatus == START) {
			if (mRadarVedioView.getShow()&&!SystemInfo.getInstance().hasAVM()) {// //更新
				mRadarVedioView.RefreshUpdata();
				mRadarView.RefreshUpdata();
			}
		} else {
			if (mCanbusData.mHaveRadar) {
				if (mRadarView.getShow()) {
					mRadarView.RefreshUpdata();
				}
				else if (!mRadarView.isManualClosed) {
					mRadarView.RefreshWithoutTimeout();
				}
			}
			else {
				if (mRadarView.getShow()) {
					mRadarView.HideMsg();
				}
			}
		}
	}
	
	

	private int GetRadarLevel_8(int data) {

		int level = 0;
		if (0xff == data) {
			return 0;
		} else if (data >= 0x1 && data <= 0x1e) {
			level = 1;
		} else if (data > 0x1e && data <= 0x30) {
			level = 2;
		} else if (data > 0x30 && data <= 0x38) {
			level = 3;
		} else if (data > 0x38 && data <= 0x40) {
			level = 4;
		} else if (data > 0x40 && data <= 0x48) {
			level = 5;
		} else if (data > 0x48 && data <= 0x58) {
			level = 6;
		} else if (data > 0x58 && data <= 0x68) {
			level = 7;
		} else if (data > 0x68 && data <= 0x7f) {
			level = 8;
		}
		else {
			return 0;
		}
		return level;
	}
	
	private int GetRadarLevel_6(int data) {
		int level = 0;
		if (0xff == data) {
			return 0;
		} else if (data >= 0x1 && data <= 0x2e) {
			level = 1;
		} else if (data > 0x2e && data <= 0x38) {
			level = 2;
		} else if (data > 0x38 && data <= 0x44) {
			level = 3;
		} else if (data > 0x44 && data <= 0x56) {
			level = 4;
		} else if (data > 0x56 && data <= 0x68) {
			level = 5;
		} else if (data > 0x68 && data <= 0x7f) {
			level = 6;
		}
		else {
			return 0;
		}
	
		return level;
	}


	byte[] mSendData = new byte[50];
	public synchronized boolean SendData(int wParam, int lParamH, int lParamL) {

		
		int len = 0;
		
		switch (wParam) {
		case canBusSource:
			if (lParamH != AppMode.MUSIC && lParamH != AppMode.VIDEO) {
				MediaInfo.Clear();
			}
			if (lParamH == AppMode.BACKCAR) {
				len = 0;
				break;
			} else if (lParamH == AppMode.TUNER) {
				RadioInfo();
				break;
			}

			len = SendSource(mSendData, 30);
			break;

		case canBusMediaInfo:
			if (mCurMode == AppMode.MUSIC || mCurMode == AppMode.VIDEO) {
				len = SendMedioInfo(mSendData, 50);
			}
			break;
		case canBusSendSetData:
			
			mSendData[0] = 0x03;
			mSendData[1] = (byte) Util.HiByte((char)lParamH);
			mSendData[2] = (byte) Util.LoByte((char)lParamH);
			mSendData[3] = (byte) Util.HiByte((char)lParamL);
			mSendData[4] = (byte) Util.LoByte((char)lParamL);
			len = 5;
			break;
		case canBusSwitchView:
			mSendData[0] = 0x02;
			mSendData[1] = (byte) 0xf2;
			mSendData[2] = (byte)lParamH;
			mSendData[3] = (byte) lParamL;
			len = 4;
			break;
		case canBusAir_Set: {
				mSendData[0] = 0x02;
				mSendData[1] = 0x3a;
				mSendData[2] = (byte)lParamH;
				mSendData[3] = (byte) lParamL;
				len = 4;
			}
			break;
		}
		if (len == 0) {
			return false;
		}
		sendCmdToCan(mSendData, len);
		return true;
	}

	@Override
	public CanBaseData getCanbusData() {
		if (mCanbusData == null) {
			mCanbusData = new CanbusData_VWGolfMQB_Hiwold();
		}
		return mCanbusData;
	}

	public void ModeChangCallBack(int arg0, String arg1) {
		Log.i("whj", "ClientMcuCBMCallback " + arg0);
		switch (arg0) {
		case AppMode.TUNER:

			break;
		case AppMode.MUSIC:

			break;
		case AppMode.VIDEO:

			break;
		case AppMode.DVD:

			break;
		case AppMode.NAVI:

			break;
		case AppMode.AUX:

			break;
		case AppMode.FRONT_AUX:

			break;
		case AppMode.TV:

			break;
		case AppMode.BACKCAR:

			break;
		case AppMode.BTHFP:

			break;
		case AppMode.BTA2DP:

			break;
		case AppMode.IPOD:

			break;
		case POWER_OFF:

		default:
			break;
		}
		SendData(canBusSource, arg0, 0);
	}

	void zeroByte(byte[] data){
		for (int i = 0; i < data.length; i++) {
			data[i] = 0;
            }
	}
	
	// //
	@Override
	public boolean RadioInfo() {
		// // TODO Auto-generated method stub
	
		if (mSendRadioInfo == null) {
			mSendRadioInfo = new byte[15];
            }
		
		if (mCurMode != AppMode.TUNER) {
			return false;
		}
		String freq = String.format("%02d ",RadioInfoData.RadioInfo_FreqNum);
		if (RadioInfoData.RadioInfo_band < 3) {
			freq += (RadioInfoData.RadioInfo_Freq / 100) + "." + (RadioInfoData.RadioInfo_Freq % 100/10);
		}
		else {
			freq += RadioInfoData.RadioInfo_Freq + "";
		}
		
		zeroByte(mSendRadioInfo);
		mSendRadioInfo[0] = 0x0d;
		mSendRadioInfo[1] = (byte) 0xE1;
		mSendRadioInfo[2] = (byte) (RadioInfoData.RadioInfo_band+1);
		getString(mSendRadioInfo, 3, freq);
		sendCmdToCan(mSendRadioInfo, 15);
	
		return false;
	}

	private int SendSource(byte[] pData, int len) {

		int len2 = 0;
		if (mCurMode == AppMode.MUSIC || mCurMode == AppMode.VIDEO) {
			len2 = SendMedioInfo(pData, len);
		} else {
			zeroByte(pData);
			switch (mCurMode) {
			case AppMode.BTA2DP: // //
				pData[2] = 0x0a;
				break;
			case POWER_OFF:
				pData[2] = 0x00;
				break;
			default:
				pData[2] = 0x0c;
				break;
			}
		
			
			pData[0] = 0x0d;
			pData[1] = (byte) 0xE1;
	
			sendCmdToCan(pData, 15);
			
			len2 = 0;
		}
		return len2;
	}
	
	public  String mMusicDisplayname = "";
	public  String mMusicArts = "";
	public  String mMusicAlbum = "";

	
	private int SendMedioInfo(byte[] pData, int len) {
		
		String stringMusicArts = "File";
		if (MediaInfo.mCurrentIndex >= 1000) {
			stringMusicArts = stringMusicArts + MediaInfo.mCurrentIndex;
		}
		else {
			stringMusicArts = stringMusicArts + " " + MediaInfo.mCurrentIndex;
		}
		zeroByte(pData);
		pData[0] = 0x0d;
		pData[1] = (byte) 0xE1;
		pData[2] = 0x0d;
		getString(pData, 3, stringMusicArts);
		sendCmdToCan(pData, 15);
		
		return 0;
	}
	
	byte[] ptimeData = new byte[12];
	int curminute = -1;
	public void TimeChangCallBack() {
		Time t = new Time();
		t.setToNow(); // 
		if (curminute == t.minute) {
			return;
		}
		curminute = t.minute;
		ptimeData[0] = (byte) 0x0a;
		
		ptimeData[1] = (byte) 0xcb;
		ptimeData[2] = (byte) 0x80;
		ptimeData[3] = (byte) t.hour;
		ptimeData[4] = (byte) t.minute; // // 0-23
		ptimeData[5] = (byte) 0;
		ptimeData[6] = (byte) 0;
		ContentResolver cv = mServiceContext.getContentResolver();
		String strTimeFormat = android.provider.Settings.System.getString(cv,
				android.provider.Settings.System.TIME_12_24);

		if (strTimeFormat == null || strTimeFormat.equals("12")) {
			ptimeData[7] = (byte) 0;
		}
		else
		{
			ptimeData[7] = (byte) 1;
		}
		ptimeData[8] = (byte) (t.year - 2000 + 208);	
		ptimeData[9] = (byte) (t.month + 1);
		ptimeData[10] = (byte) (t.monthDay);

		ptimeData[11] = 0;
		sendCmdToCan(ptimeData, ptimeData.length);
	}
	
	private byte[] mSendCarIconInfo = null;
	
	
	
	
	public void beforeBack() {
		mRadarVedioView.firstpark = true;
		LogUtil.i("whj", "beforeBack");
	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
			int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
			String mTitle, String mAlbum, String mArtist, String mDisplayname,
			int mHour, int mMinute, int mSecond) {
		// TODO Auto-generated method stub
		SendData(canBusMediaInfo, 0, 0);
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
	public void callBackAirInit(IAirSetInterface isAirSetInterface) {
	      // TODO Auto-generated method stub
		if (isAirSetInterface == null) {
	            return;
            }
		isAirSetInterface.initBelowBtn(true);
	      isAirSetInterface.initAirFenLevel(true);
	      isAirSetInterface.initAirFenLow(true);
	    	isAirSetInterface.initAirOffOn();
	     
	    	isAirSetInterface.initViewLeftT(false);
		isAirSetInterface.initViewRightT(false);
		isAirSetInterface.initWind_7();
		isAirSetInterface.initUpHorizontalDown();
		mIAirSetInterface = isAirSetInterface;
	}
	private IAirSetInterface mIAirSetInterface = null;
	@Override
	public void callBackAirUpdate(IAirSetInterface isAirSetInterface) {
	      // TODO Auto-generated method stub
	}
	
	int getTemp(float mLeftTemperature,boolean isAdd){
		int data = 0;
	
	 if (isAdd) {
            	if (mLeftTemperature == 0xfe) {
            		data = 32;
                  }else  if (mLeftTemperature >= 59) {
                  	data = 0xff; 
                  }
                  else {
                  	data = (int) (mLeftTemperature + 1);
			}
            }
            else {
            	if (mLeftTemperature == 0xff) {
            		data = 59;
                  }else  if (mLeftTemperature <= 32) {
                  	data = 0xfe; 
                  }
                  else if (mLeftTemperature == 0xfe){
                  	data = 0xfe;
                  }else {
                  	data = (int) (mLeftTemperature - 1);
			}
		}

		return data;
	}
	
	@Override
	public void callBackOnClick(View v) {
	      // TODO Auto-generated method stub
		Log.i("whj", "air callBackOnClick  :" + v.getId());
	    super.callBackOnClick(v);
	}
	
	void setImageBtViewSrc(View v,int id){
		((ImageButton)v).setImageResource(id);
	}
	
	void setImageBtViewBg(View v,int id){
		((ImageButton)v).setBackgroundResource(id);
	}
	
	void setImageBtViewBg(View v,int action,int value){
		if (action== MotionEvent.ACTION_DOWN) {
			setImageBtViewBg(v,R.drawable.air_btn_p);
		}else if (action == MotionEvent.ACTION_UP) {
			if (value == 0x00) {
				setImageBtViewBg(v,R.drawable.air_btn_n);
			}
			else {
				setImageBtViewBg(v,R.drawable.air_btn_1_n);
			}
		}
	}

	//
	public IAir getAirBean() {
		if(air_obj==null) {
			air_obj=new AIR();
		}
		return air_obj;
	}
	public CanAirWindowDisp getAirWindow() {
		if(mAirView==null) {
			mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
		}
		return  mAirView;
	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
	      // TODO Auto-generated method stub
		byte[] data = new byte[4];
		data[0] = 0x02;
		data[1] = 0x3A;
		switch(v.getId()) {
			case R.id.air_set_auto:
				data[2] = 0x01;
				data[3] = (byte) (1 - air_obj.getAutoMode());
				break;
			case R.id.air_set_auto_level:
				data[2] = 0x02;
				if(air_obj.getAutoLevel() == 1){
					data[3] = 0x01;
				}else if(air_obj.getAutoLevel() == 2){
					data[3] = 0x02;
				}
				else if(air_obj.getAutoLevel() == 3){
					data[3] = 0x00;
				}
				break;
			case R.id.air_set_wind_up:
				data[2] = 0x03;
				if(air_obj.getWindMode() == MyContants.WM_UP_DOWN
					|| air_obj.getWindMode() == MyContants.WM_UP_PARALLEL_DOWN
					|| air_obj.getWindMode() == MyContants.WM_UP
						|| air_obj.getWindMode() == MyContants.WM_UP_PARALLEL){
					data[3] = 0x00;
				}else{
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_wind_palle:
				data[2] = 0x04;
				if(air_obj.getWindMode() == MyContants.WM_UP_PARALLEL
						|| air_obj.getWindMode() == MyContants.WM_UP_PARALLEL_DOWN
						|| air_obj.getWindMode() == MyContants.WM_PARALLEL
						|| air_obj.getWindMode() == MyContants.WM_PARALLEL_DOWN){
					data[3] = 0x00;
				}else{
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_wind_down:
				data[2] = 0x05;
				if(air_obj.getWindMode() == MyContants.WM_UP_DOWN
						|| air_obj.getWindMode() == MyContants.WM_UP_PARALLEL_DOWN
						|| air_obj.getWindMode() == MyContants.WM_DOWN
						|| air_obj.getWindMode() == MyContants.WM_PARALLEL_DOWN){
					data[3] = 0x00;
				}else{
					data[3] = 0x01;
				}
				break;
			case R.id.air_set_air_off_on:
				data[2] = 0x06;
				data[3] = (byte) (1 - air_obj.getPowerFlag());
				break;
			case R.id.air_set_fan_add:
				data[2] = 0x07;
				if(air_obj.getWind_level() < 7) {
					data[3] = (byte) (air_obj.getWind_level() + 1);
				}else{
					return false;
				}
				break;
			case R.id.air_set_fan_dec:
				data[2] = 0x07;
				if(air_obj.getWind_level() > 0) {
					data[3] = (byte) (air_obj.getWind_level() - 1);
				}else{
					return false;
				}
				break;
			case R.id.air_set_left_t_add:
				data[2] = 0x08;
				if(leftTemp >= 34 && leftTemp < 62) {
					data[3] = (byte) (leftTemp + 1);
				}else if(leftTemp == 0xFE){
					data[3] = (byte) 34;
				}else{
					data[3] = (byte) 0xFF;
				}
				break;
			case R.id.air_set_left_t_dec:
				data[2] = 0x08;
				if(leftTemp > 34 && leftTemp <= 62) {
					data[3] = (byte) (leftTemp - 1);
				}else if(leftTemp == 0xFF){
					data[3] = (byte)62;
				}else{
					data[3] = (byte) 0xFE;
				}
				break;
			case R.id.air_set_right_t_add:
				data[2] = 0x09;
				if(rightTemp >= 34 && rightTemp < 62) {
					data[3] = (byte) (rightTemp + 1);
				}else if(rightTemp == 0xFE){
					data[3] = (byte) 34;
				}else{
					data[3] = (byte) 0xFF;
				}
				break;
			case R.id.air_set_right_t_dec:
				data[2] = 0x09;
				if(rightTemp > 34 && rightTemp <= 62) {
					data[3] = (byte) (rightTemp - 1);
				}else if(rightTemp == 0xFF){
					data[3] = (byte)62;
				}else{
					data[3] = (byte) 0xFE;
				}
				break;
			case R.id.air_set_steer:
				data[2] = 0x0A;
				data[3] = (byte) (1 - air_obj.getHeatSteer());
				break;
			case R.id.air_set_fornt_heat:
				data[2] = 0x0B;
				data[3] = (byte) (1 - air_obj.getFrontDisFog());
				break;
		}
		if (event.getAction() == MotionEvent.ACTION_UP) {
			sendCmdToCan(data, data.length);
		}
	    return super.callBackOnTouch(v, event);
	}

	public void OnItemClickCanMenuFragment(CanActivity canActivity,int imageID) {
		if (canActivity == null) {
	            return;
            }
		if(imageID == R.drawable.can_info){
			canActivity.switchFragment(CarInfoUIFragment.class.getName());
		}else if(imageID == R.drawable.can_setting){
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		}else if(imageID == R.drawable.can_kmrodb){
			canActivity.switchFragment(VWGolfInfoFragment_Hiwold.class.getName());
		}
		else if(imageID == R.drawable.can_air_set){
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		}
		else if(imageID == R.drawable.can_tpms){
			canActivity.switchFragment(VW_GolfTPMSFragment.class.getName());
		}
	}
	
	void getString(byte[]data,int begin, String string){
		if (string == null || string.isEmpty()) {
	            string = "   ";
            }
		 byte[] stringByte = getStringByte(string);
		 int indexLen = 0;
		 if (stringByte.length >= data.length - begin) {
			 indexLen = data.length - begin;
            }
		 else {
			 indexLen = stringByte.length;
		}
		 for (int i = 0; i < indexLen; i++) {
			 data[begin+i]  = stringByte[i];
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
	 
	 String getStringByteWileShow(String string,int maxlen,int Stringbegin){
		byte[] b = getStringByte(string);
		if (b.length <= maxlen) {
	            return string;
            }
		string += "    ";
		Stringbegin = Stringbegin % string.length();
		String stringfront = string.substring(0,Stringbegin);
		String stringRear = string.substring(Stringbegin);
		String stringShow = stringRear + stringfront;
		int len = 0;
		int index = 0;
		for (index = 0; index < stringShow.length(); index++) {
			len += getStringByte(stringShow.substring(index,index+1)).length;
			if (len > maxlen) {
	                  break;
                  }
		}
		
		stringShow = stringShow.substring(0,index);
		return stringShow;
	 }
	 

	byte[] sendRardar = new byte[5];
 	
	class VWRadarOnClick implements RadarOnClick{

		@Override
		public void OnClick(View v,int value,boolean fromUser) {
			// TODO Auto-generated method stub
		}
		
	};
	
	class VW_GolfRadarUpdateAndInit implements RadarUpdateAndInit{

		@Override
            public void update() {
	            // TODO Auto-generated method stub
			if (mRadarVedioView.firstpark&&!SystemInfo.getInstance().hasAVM() ) {
				
				if (mRadarVedioView.mHaveOrginalCarCamera == 1) {
					mRadarVedioView.initDZMTbtn();
					mRadarVedioView.hcnSendEmptyMessageDelayed(CanWindowBase.MessageOthers, 4000);
					mRadarVedioView.camera_showpageId = 0;
					mRadarVedioView.showTonePage(false, true);
					mRadarVedioView.showVideoSetViewPage(true);

				} else {
					mRadarVedioView.showTonePage(false, true);
					mRadarVedioView.showVideoSetViewPage(false);
				}
				mRadarVedioView.firstpark = false;
                  }
			
            }

		@Override
            public void initView() {
	            // TODO Auto-generated method stub
	            mRadarVedioView.initDZMTbtn();
            }

		@Override
		public void initView(View layout, Context context) {

		}
	};
	
	public void fragmentHidden(String fragmentname ,boolean isHide){
		if (fragmentname.equals(AirSetFragment_Golf_Hiwold.class.getName())) {
	            if (isHide) {
	            	SendData(canBusAir_Set, 0xf0,0x00);//空调设置退出
                  }
            }
	}
	
	public ArrayList<IMenuItem> getMenuItemList()
	{
		return allMenu;
	}
	
	
	
	@Override
	public void AccOffOnStatus(int AccOn) {
		//super.AccOffOnStatus(AccOn);
		if (AccOn == 1){
			 byte[] data = new byte[5];
	           	  data[0] = (byte) 0x03;
	           	  data[1] = (byte) 0x6a;
	           	  data[2] = (byte) 0x05;
	           	  data[3] = (byte) 1;
	           	  data[4] = (byte) 0;
	           	  sendCmdToCan(data, 5);
		}
		
	}
	
	 public ArrayList<ISettingItem> addToSettingItem(ArrayList<ISettingItem> itemList,ISettingItem settingItem )
	   {
		 
		 for (int i = 0; i < itemList.size(); i++) {
			 if (settingItem.getItemTitleRid() == 0) {
				
				 if(itemList.get(i).getItemTitle().equals(settingItem.getItemTitle())){
					 //Log.i(TAG, "lhr item is exist "+settingItem.getItemTitle());
					 if (!settingItem.getVisible()) {
						 itemList.remove(i);
						 return itemList;
					 }
					 else {
						 return itemList;
					}
					
				 }
			}
			else {
				 if(itemList.get(i).getItemTitleRid() == settingItem.getItemTitleRid()) {
					 //Log.i(TAG, "lhr item is exist "+settingItem.getItemTitle());
					 if (!settingItem.getVisible()) {
						 itemList.remove(i);
						 return itemList;
					 }
					 else {
						 return itemList;
					}
					
				 }
			}
		  }
		   if(settingItem.getVisible()==false)
		   {
			   return itemList;
		   }
		   else {
			   itemList.add(settingItem);
			   return itemList;
		   }

	   }
	 
	 public void ConnectCanBox(boolean connect) {
		if (connect) {
			
			// 请求数据
			RequestData();
		} else {
			
		}
	}
	 
	 ISettingGetView mISettingGetView = new ISettingGetView(){
		 private TextView mTextMaintenancecheckDis = null;
		 private TextView mTextMaintenancecheckOfDays = null;
		 private TextView mTextMaintenanceCycleDis = null;
		 private TextView mTextMaintenanceCycleDay = null;
		 private Button mWiperIsInMaintenancePosition = null;
		 private Button mRest = null;
		 private Context mContext = null;
		@Override
            public View getView(IMenuItem menuItem, Context context) {
	            // TODO Auto-generated method stub
			if (menuItem.getMenuListtype() == MenuItem.ListType_LIST) {
	                  return null;
                  }
			mContext = context;
			LayoutInflater inflater=(LayoutInflater)CanApp.GetInstance().getApplicationContext().getSystemService(CanApp.GetInstance().getApplicationContext().LAYOUT_INFLATER_SERVICE);
			View view = inflater.inflate( R.layout.golf_info, null);
			mTextMaintenancecheckDis = (TextView)view.findViewById(R.id.TextMaintenancecheckDis);
			mTextMaintenancecheckOfDays = (TextView)view.findViewById(R.id.TextMaintenancecheckOfDays);
			mTextMaintenanceCycleDis = (TextView)view.findViewById(R.id.TextMaintenanceCycleDis);
			mTextMaintenanceCycleDay = (TextView)view.findViewById(R.id.TextMaintenanceCycleDay);
			mWiperIsInMaintenancePosition = (Button)view.findViewById(R.id.WiperIsInMaintenancePosition);
			if (mWiperIsInMaintenancePosition != null) {
				mWiperIsInMaintenancePosition.setOnClickListener(new OnClickListener() {
					
					@Override
					public void onClick(View v) {
						// TODO Auto-generated method stub
						createDialog();
					}
				});
                  }
			mRest = (Button)view.findViewById(R.id.rest);
			if (mRest != null) {
	                  mRest.setOnClickListener(new OnClickListener() {
					
					@Override
					public void onClick(View v) {
						// TODO Auto-generated method stub
						 byte[] data = new byte[4];
		                  	  data[0] = (byte) 0x02;
		                  	  data[1] = (byte) 0xcc;
		                  	  data[2] = (byte) 0x01;
		                  	  data[3] = (byte) 1;
		                  	  sendCmdToCan(data, 4);
					}
				});
                  }
			
			updateView();
	            return view;
            }

		@Override
            public void updateView() {
	            // TODO Auto-generated method stub
			String unitString = "KM";
			if (mCanbusData.m_MaintainUnit == 1) {
				unitString = "Mile";
                  }
			else {
				unitString = "KM";
			}
	            if (mTextMaintenancecheckDis != null) {
	            	mTextMaintenancecheckDis.setText(mCanbusData.m_MaintainCheckDis+unitString);
                  }
	            if (mTextMaintenancecheckOfDays != null) {
	            	mTextMaintenancecheckOfDays.setText(mCanbusData.m_MaintainCheckDay+"Day");
                  }
	            if (mTextMaintenanceCycleDis != null) {
	            	mTextMaintenanceCycleDis.setText(mCanbusData.m_MaintaincycleDis +unitString);
                  }
	            if (mTextMaintenanceCycleDay != null) {
	            	mTextMaintenanceCycleDay.setText(mCanbusData.m_MaintaincycleDay+"Day");
                  }
            }
		 
		void createDialog(){
				if (CanApp.GetInstance().getActivity() == null) {
					return;
				}
			    AlertDialog.Builder builder = new AlertDialog.Builder(CanApp.GetInstance().getActivity());
	               // builder.setIcon(R.drawable.ic_launcher);
	                builder.setTitle(R.string.WiperIsInMaintenancePosition); 
	                String[] strings = {CanApp.GetInstance().getActivity().getString(R.string.notexist),CanApp.GetInstance().getActivity().getString(R.string.exist)};
	                builder.setSingleChoiceItems(strings,	mCanbusData.m_WiperIsInMaintenancePosition,new DialogInterface.OnClickListener()
	                {
	                    @Override
	                    public void onClick(DialogInterface dialog, int which)
	                    {  
	                  	  byte[] data = new byte[4];
	                  	  data[0] = (byte) 0x02;
	                  	  data[1] = (byte) 0xcc;
	                  	  data[2] = (byte) 0x02;
	                  	  data[3] = (byte) which;
	                  	  sendCmdToCan(data, 4);
	                    	 dialog.dismiss();
	                    }
	                });
	 
	                builder.show();
		}
	 };
	 
	 /**
		 * 如果有差异，则需子类复写实现跳转
		 */
	 public void dealAirSet() {
			if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
				CanApp.GetInstance().getActivity().finish();
			} else {
				Util.goToFragment(mServiceContext,
						AirSetFragment_Golf_Hiwold.class.getName());
			}
		}
		//carinfo
		ArrayList<ICarInfoItem> myCarInfoList =null;
	ICarInfoItem item_oil= new CarInfoItem();
	private void updateOil() {
		if(mCanbusData.m_OilQuantity==-1){
			return;
		}
		Log.d(TAG, "update oil: "+mCanbusData.m_OilQuantity);
		if (myCarInfoList == null) {
			myCarInfoList = new ArrayList<ICarInfoItem>();
		}

		myCarInfoList.clear();
		item_oil.setValue(mCanbusData.m_OilQuantity+getStr(R.string.battery_unit));

		item_oil.setTitle(getStr(R.string.OilQuantity));
		if(!myCarInfoList.contains(item_oil)){
			myCarInfoList.add(item_oil);
		}

		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 1);
	}
	@Override
	public ArrayList<ICarInfoItem> getCarInfoList() { 
		return myCarInfoList;
	}

}
