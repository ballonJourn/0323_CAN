package com.hcn.autocan.SimpleSoft.VWGolfMQB;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.hcn.autocan.SimpleSoft.VWGolfMQB.VWGolfSettingView.InitGolfListItemData;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanDataBaseDecorder;

public class VWGolfSettingFragment extends BaseFragment {

	private final int VehicleStateAndSettingListID = 0;
	private final int TiresAndAuxiliaryDrivingListID = 1;
	private final int MultifunctionalDisplayListID = 2;
	private final int InTheCarAndShuntingListID = 3;
	private final int AutomativeLightingListID = 4;
	private final int UnitListID = 5;
	private final int CarlockListID = 6;
	private final int VehicleMaintenanceListID = 7;
	private final int DriveInfoID = 8;
	private final int DriveInfoShowID = 9;

	private final int ViewTypeListNoFouce = 0;
	private final int ViewTypeBtnListFouce = 1;

	private final static int DiaLogTypeSwitch = 0;
	private final static int DiaLogTypePro = 1;
	private final static int DiaLogTypeNone = 2;
	// //
	public final static int DialogTypeProLanguage = 0; // //
	public final static int DialogTypeProCarSpeedWarn = 1; // //
	public final static int DialogTypeFrontVol = 2; // //
	public final static int DialogTypeFrontToneSet = 3; // //
	public final static int DialogTypeRearVol = 4; // //
	public final static int DialogTypeRearToneSet = 5; // //
	public final static int DialogTypeInstrumentLight = 6; // //
	public final static int DialogTypeComeHomeFun = 7; // //
	public final static int DialogTypeLeaveHomeFun = 8; // //
	public final static int DialogTypeDoorEnvLight = 9; // //
	public final static int DialogTypeFootEnvLight = 10; // //
	public final static int DialogTypeDomeLightControlLighting = 11; // //
	public final static int DialogTypeProDriveMode = 12;
	// //
	private int mCurIndex = -1;
	private boolean mCurindexPress = false;
	private int mCurValue = -1;
	private int mArrayValueIndex = 6;
	private View mMyDialogView;
	long time = 0;
	int VehicleStateAndSettingList[][] = new int[][] {
			// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_car,
					R.string.CarLanguage, DiaLogTypePro, 0x8a, 0x00, 0, 1,
					DialogTypeProLanguage, 0, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_car,
					R.string.ESCSystem, DiaLogTypeSwitch, 0x8a, 0x10, 0, 2,
					R.string.Close, R.string.Activation,
					R.string.Movement_pattern, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_car,
					R.string.SynAdjust, DiaLogTypeSwitch, 0x8a, 0x60, 0, 2,
					R.string.Close, R.string.Open, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_car,
					R.string.Lowerrever, DiaLogTypeSwitch, 0x8a, 0x61, 0, 2,
					R.string.Close, R.string.Open, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_car,
					R.string.AutoWiping, DiaLogTypeSwitch, 0x8a, 0x62, 0, 2,
					R.string.Close, R.string.Open, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_car,
					R.string.RearWindowWip, DiaLogTypeSwitch, 0x8a, 0x63, 0, 2,
					R.string.Close, R.string.Open, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_car,
					R.string.Incarrearviewmirrorinsidethefold,
					DiaLogTypeSwitch, 0x8a, 0x64, 0, 2, R.string.Close,
					R.string.Open, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_car,
					R.string.CarReadarVol, DiaLogTypeSwitch, 0x8A, 0xAB, 0, 2,
					R.string.Close, R.string.Open, 0, 0 },// //�״�����

			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_car,
					R.string.AutoAQS, DiaLogTypeSwitch, 0x8A, 0xB0, 0, 2,
					R.string.Close, R.string.Open, 0, 0 },
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_car,
					R.string.AirAcProfile, DiaLogTypeSwitch, 0x8A, 0xB1, 0, 3,
					R.string.Weak, R.string.medium, R.string.strong, 0 },
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_car,
					R.string.AirSwitch, DiaLogTypeSwitch, 0x8A, 0xB2, 0, 2,
					R.string.Close, R.string.Open, 0, 0 },
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_car,
					R.string.ChairSWSyncHeating, DiaLogTypeSwitch, 0x8A, 0xB3,
					0, 2, R.string.Close, R.string.Open, 0, 0 },
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_car,
					R.string.AutoWindscreenHeating, DiaLogTypeSwitch, 0x8a,
					0xA7, 0, 2, R.string.Close, R.string.Open, 0, 0 },

			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_car,
					R.string.Heatingsetting, DiaLogTypeSwitch, 0x8a, 0xA9, 0,
					3, R.string.Weak, R.string.medium, R.string.strong, 0 },

			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_car,
					R.string.AllSetting, DiaLogTypeSwitch, 0x8a, 0xC7, 1, 1,
					R.string.Restorefactorysettings, 0, 0, 0 },// //

			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_car,
					R.string.DriverAssistance, DiaLogTypeSwitch, 0x8a, 0xc1, 1,
					1, R.string.Restorefactorysettings, 0, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_car,
					R.string.InTheCarAndShunting, DiaLogTypeSwitch, 0x8a, 0xc2,
					1, 1, R.string.Restorefactorysettings, 0, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_car,
					R.string.AutomativeLighting, DiaLogTypeSwitch, 0x8a, 0xc3,
					1, 1, R.string.Restorefactorysettings, 0, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_car,
					R.string.MirrWipReversed, DiaLogTypeSwitch, 0x8a, 0xc4, 1,
					1, R.string.Restorefactorysettings, 0, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_car,
					R.string.DoorAndWindowSwitch, DiaLogTypeSwitch, 0x8a, 0xc5,
					1, 1, R.string.Restorefactorysettings, 0, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_car,
					R.string.MultifunctionalDisplay, DiaLogTypeSwitch, 0x8a,
					0xc6, 1, 1, R.string.Restorefactorysettings, 0, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_car,
					R.string.Environment_lighting, DiaLogTypeSwitch, 0x8a,
					0xc8, 1, 1, R.string.Restorefactorysettings, 0, 0, 0 },// //

	};
	// //
	int TiresAndAuxiliaryDrivingList[][] = new int[][] {
			// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_tpms,
					R.string.SpeedWarning, DiaLogTypeSwitch, 0x8A, 0x20, 0, 2,
					R.string.Close, R.string.Open, 0, 0, 0 },// //
			// {ViewTypeListNoFouce,R.drawable.volkswagengolf_tpms,R.string.SpeedUnit,DiaLogTypeSwitch,0x8A,0x91,0,2,R.string.KmH,R.string.mph,0,0,0},////
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_tpms,
					R.string.SpeedWarningData, DiaLogTypePro, 0x8A, 0x21, 0, 1,
					DialogTypeProCarSpeedWarn, 0, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_tpms,
					R.string.LaneAssist, DiaLogTypeSwitch, 0x8A, 0x30, 0, 2,
					R.string.Close, R.string.Open, 0, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_tpms,
					R.string.DriveAlertSys, DiaLogTypeSwitch, 0x8A, 0x38, 0, 2,
					R.string.Close, R.string.Open, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_tpms,
					R.string.Adaptivelaneorientation, DiaLogTypeSwitch, 0x8A,
					0x39, 0, 2, R.string.Close, R.string.Open, 0, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_tpms,
					R.string.SafeWarnSys, DiaLogTypeSwitch, 0x8A, 0x31, 0, 2,
					R.string.Close, R.string.Open, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_tpms,
					R.string.AcConSysSelDis, DiaLogTypeSwitch, 0x8A, 0x33, 0,
					2, R.string.Close, R.string.Open, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_tpms,
					R.string.AcConSysPro, DiaLogTypeSwitch, 0x8A, 0x32, 0, 3,
					R.string.Standard, R.string.sports, R.string.economic, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_tpms,
					R.string.AcConSysDis, DiaLogTypeSwitch, 0x8A, 0x34, 0, 5,
					R.string.Minimum, R.string.Small, R.string.Medium,
					R.string.Big, R.string.maximum },// //锟斤拷锟斤拷
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_tpms,
					R.string.FontAssSys, DiaLogTypeSwitch, 0x8A, 0x35, 0, 2,
					R.string.Close, R.string.Open, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_tpms,
					R.string.FrontAssWarn, DiaLogTypeSwitch, 0x8A, 0x36, 0, 2,
					R.string.Close, R.string.Open, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_tpms,
					R.string.DisplayDistanceAlarm, DiaLogTypeSwitch, 0x8A,
					0x37, 0, 2, R.string.Close, R.string.Open, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_tpms,
					R.string.TPMS, DiaLogTypeSwitch, 0x8A, 0x22, 1, 1,
					R.string.TPMSSET, 0, 0, 0 },// //

	};
	// //
	int MultifunctionalDisplayList[][] = new int[][] {
			// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_dvr,
					R.string.CurConsum, DiaLogTypeSwitch, 0x8A, 0x80, 0, 2,
					R.string.Close, R.string.OK, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_dvr,
					R.string.AverConsum, DiaLogTypeSwitch, 0x8A, 0x81, 0, 2,
					R.string.Close, R.string.OK, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_dvr,
					R.string.CovenienceConsum, DiaLogTypeSwitch, 0x8A, 0x82, 0,
					2, R.string.Close, R.string.OK, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_dvr,
					R.string.EcoTips, DiaLogTypeSwitch, 0x8A, 0x83, 0, 2,
					R.string.Close, R.string.OK, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_dvr,
					R.string.TravelTime, DiaLogTypeSwitch, 0x8A, 0x84, 0, 2,
					R.string.Close, R.string.OK, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_dvr,
					R.string.Distance, DiaLogTypeSwitch, 0x8A, 0x85, 0, 2,
					R.string.Close, R.string.OK, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_dvr,
					R.string.AverSpeed, DiaLogTypeSwitch, 0x8A, 0x86, 0, 2,
					R.string.Close, R.string.OK, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_dvr,
					R.string.DigSpeedDisPlay, DiaLogTypeSwitch, 0x8A, 0x87, 0,
					2, R.string.Close, R.string.OK, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_dvr,
					R.string.SpeedWarningDisplay, DiaLogTypeSwitch, 0x8A, 0x88,
					0, 2, R.string.Close, R.string.OK, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_dvr,
					R.string.OilTempeture, DiaLogTypeSwitch, 0x8A, 0x89, 0, 2,
					R.string.Close, R.string.OK, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_dvr,
					R.string.ResetSincetartdrivingData, DiaLogTypeSwitch, 0x8A,
					0x8a, 1, 1, R.string.Restorefactorysettings, 0, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_dvr,
					R.string.ResetSinceLongtermdrivingdata, DiaLogTypeSwitch,
					0x8A, 0x8b, 1, 1, R.string.Restorefactorysettings, 0, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_dvr,
					R.string.SeatKeyMatching, DiaLogTypeSwitch, 0x8A, 0xA1, 0,
					2, R.string.Close, R.string.OK, 0, 0 }, };
	// //
	int InTheCarAndShuntingList[][] = new int[][] {
			// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_park,
					R.string.ActiveAuto, DiaLogTypeSwitch, 0x8A, 0x40, 0, 2,
					R.string.Close, R.string.Activation, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_park,
					R.string.FrontVol, DiaLogTypePro, 0x8A, 0x41, 0, 1,
					DialogTypeFrontVol, 0, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_park,
					R.string.FrontToneSet, DiaLogTypePro, 0x8A, 0x42, 0, 1,
					DialogTypeFrontToneSet, 0, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_park,
					R.string.RearVol, DiaLogTypePro, 0x8A, 0x43, 0, 1,
					DialogTypeRearVol, 0, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_park,
					R.string.RearToneSet, DiaLogTypePro, 0x8A, 0x44, 0, 1,
					DialogTypeRearToneSet, 0, 0, 0 },// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_park,
					R.string.DriveAid, DiaLogTypeSwitch, 0x8A, 0x46, 0, 2,
					R.string.Close, R.string.OK, 0, 0 }, };

	// //
	int AutomativeLightingList[][] = new int[][] {
			// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_light,
					R.string.LightFuZu, DiaLogTypeSwitch, 0x8A, 0x50, 0, 3,
					R.string.Advance, R.string.Timely, R.string.Delayed, 0 },// //����ʱ��
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_light,
					R.string.AutoHeadLight, DiaLogTypeSwitch, 0x8A, 0x51, 0, 2,
					R.string.Close, R.string.Open, 0, 0 },// //�����Զ��г���
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_light,
					R.string.LaneChangeLight, DiaLogTypeSwitch, 0x8A, 0x52, 0,
					2, R.string.Close, R.string.Open, 0, 0 },// //���ת���
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_light,
					R.string.InstrumentLight, DiaLogTypePro, 0x8A, 0x53, 0, 1,
					DialogTypeInstrumentLight, R.string.Activation, 0, 0 },// //������������
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_light,
					R.string.ComeHomeFun, DiaLogTypePro, 0x8A, 0x54, 0, 1,
					DialogTypeComeHomeFun, 0, 0, 0 },// //�ؼ�ģʽ
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_light,
					R.string.LeaveHomeFun, DiaLogTypePro, 0x8A, 0x55, 0, 1,
					DialogTypeLeaveHomeFun, 0, 0, 0 },// //���ģʽ
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_light,
					R.string.TravelMode, DiaLogTypeSwitch, 0x8A, 0x58, 0, 2,
					R.string.DrivingOnTheRight, R.string.DrivingOnTheLeft, 0, 0 },// //����ģʽ
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_light,
					R.string.DoorEnvLight, DiaLogTypePro, 0x8A, 0x56, 0, 1,
					DialogTypeDoorEnvLight, 0, 0, 0 },// //���Ż�������
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_light,
					R.string.FootEnvLight, DiaLogTypePro, 0x8A, 0x57, 0, 1,
					DialogTypeFootEnvLight, 0, 0, 0 },// //�Ų���������
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_light,
					R.string.Dynamicheadlightfollowup, DiaLogTypeSwitch, 0x8A,
					0x5A, 0, 2, R.string.Close, R.string.Open, 0, 0 },// //�����Զ��г���
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_light,
					R.string.Dynamiclightauxiliary, DiaLogTypeSwitch, 0x8A,
					0x59, 0, 2, R.string.Close, R.string.Open, 0, 0 },// //���ת���
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_light,
					R.string.DomeLightControlLighting, DiaLogTypePro, 0x8A,
					0x5B, 0, 1, DialogTypeDomeLightControlLighting, 0, 0, 0 },// //顶灯照明
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_light,
					R.string.DaytimeRunningLight, DiaLogTypeSwitch, 0x8A, 0x5C,
					0, 2, R.string.Close, R.string.Open, 0, 0 },// 日间照明灯
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_light,
					R.string.LightingColorSelection, DiaLogTypeSwitch, 0x8A,
					0x5E, 0, 5, R.string.Close, R.string.LightColorSelection1,
					R.string.LightColorSelection2,
					R.string.LightColorSelection3,
					R.string.LightColorSelection4 },// 环境灯颜色选择
	};
	// //
	int UnitList[][] = new int[][] {
			// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_wiper_s,
					R.string.UnitDistance, DiaLogTypeSwitch, 0x8A, 0x90, 0, 2,
					R.string.km, R.string.mile, 0, 0 },// //���
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_wiper_s,
					R.string.UnitSpeed, DiaLogTypeSwitch, 0x8A, 0x91, 0, 2,
					R.string.KmH, R.string.mph, 0, 0 },// //����
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_wiper_s,
					R.string.UnitTemp, DiaLogTypeSwitch, 0x8A, 0x92, 0, 2,
					R.string.Centigrade, R.string.Fahrenheit, 0, 0 },// //�¶�
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_wiper_s,
					R.string.UnitVolm, DiaLogTypeSwitch, 0x8A, 0x93, 0, 3,
					R.string.L, R.string.galUK, R.string.galUS, 0 },// //�ݻ�
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_wiper_s,
					R.string.UnitConsum, DiaLogTypeSwitch, 0x8A, 0x94, 0, 4,
					R.string.mpgUK, R.string.L100km, R.string.mpgUS,
					R.string.kmL },// //�ͺ�
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_wiper_s,
					R.string.UnitPress, DiaLogTypeSwitch, 0x8A, 0x95, 0, 3,
					R.string.bar, R.string.psi, R.string.kPa, 0 },// //̥ѹ
	// //{ViewTypeListNoFouce,R.drawable.volkswagengolf_wiper_s,R.string.CarReadarVol,DiaLogTypeSwitch,0x8A,0xAB,0,2,R.string.Close,R.string.Open,0,0},////�״�����
	// //{ViewTypeListNoFouce,R.drawable.volkswagengolf_wiper_s,R.string.AirAcProfile,DiaLogTypeSwitch,0x8A,0xB0,0,2,R.string.Close,R.string.Open,0,0},////�յ��Զ�ģʽ����
	// //{ViewTypeListNoFouce,R.drawable.volkswagengolf_wiper_s,R.string.AutoAQS,DiaLogTypeSwitch,0x8A,0xB1,0,3,R.string.Weak,R.string.medium,R.string.strong,0},////�Զ�����ѭ��
	// //{ViewTypeListNoFouce,R.drawable.volkswagengolf_wiper_s,R.string.AirSwitch,DiaLogTypeSwitch,0x8A,0xB2,0,2,R.string.Close,R.string.Open,0,0},////�յ�����

	};
	// //
	int CarlockList[][] = new int[][] {
			// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_lock,
					R.string.ConvOpen, DiaLogTypeSwitch, 0x8A, 0x70, 0, 3,
					R.string.Close, R.string.DriverSideWindow,
					R.string.AllWindows, 0 },// //������ݿ���
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_lock,
					R.string.DoorUnlock, DiaLogTypeSwitch, 0x8A, 0x71, 0, 3,
					R.string.OneDoor, R.string.VehicleSide, R.string.AllDoor, 0 },// //���Ž���
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_lock,
					R.string.AutoLock, DiaLogTypeSwitch, 0x8A, 0x72, 0, 2,
					R.string.Close, R.string.Open, 0, 0 },// //�Զ���ֹ
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_lock,
					R.string.InductiveTrunk, DiaLogTypeSwitch, 0x8A, 0x73, 0,
					2, R.string.Close, R.string.Open, 0, 0 } // 感应式行李箱盖
	};
	// //
	int VehicleMaintenanceList[][] = new int[][] {
			// //
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_oil,
					R.string.VehicleIdentificationCode, DiaLogTypeNone, 0xC6,
					0x10, 0, 2, R.string.Close, R.string.Activation, 0, 0 },// //����ʶ����
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_oil,
					R.string.CheckTheConditionNumberOfDays, DiaLogTypeNone,
					0xC6, 0x10, 1, 2, R.string.Close, R.string.Activation, 0, 0 },// //�����������
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_oil,
					R.string.CheckTheVehicleMileage, DiaLogTypeNone, 0xC6,
					0x10, 0, 2, R.string.Close, R.string.Activation, 0, 0 },// //����������
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_oil,
					R.string.ReplacingOilMaintenanceDay, DiaLogTypeNone, 0xC6,
					0x10, 1, 2, R.string.Close, R.string.Activation, 0, 0 },// //����ͱ�������
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_oil,
					R.string.ReplacementOfOilMaintenanceMileage,
					DiaLogTypeNone, 0xC6, 0x10, 0, 2, R.string.Close,
					R.string.Activation, 0, 0 },// //����ͱ������

	};

	int DriveInfoList[][] = new int[][] {
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_drive,
					R.string.GolfDriveMode, DiaLogTypePro, 0x90, 0x01, 1, 1,
					DialogTypeProDriveMode, 0, 0, 0 },
			// {ViewTypeListNoFouce,R.drawable.volkswagengolf_drive,R.string.DCC,DiaLogTypeSwitch,0x90,0x02,0,3,R.string.Confort,R.string.Standard,R.string.sports,0},
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_drive,
					R.string.DynamicHeadlight, DiaLogTypeSwitch, 0x90, 0x03, 0,
					3, R.string.Standard, R.string.sports, R.string.economic, 0 },
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_drive,
					R.string.DrivingDevice, DiaLogTypeSwitch, 0x90, 0x04, 0, 3,
					R.string.Standard, R.string.sports, R.string.economic, 0 },
			// {ViewTypeListNoFouce,R.drawable.volkswagengolf_drive,R.string.ACCAdaptiveCruise,DiaLogTypeSwitch,0x90,0x05,0,3,R.string.Standard,R.string.sports,R.string.economic,0},
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_drive,
					R.string.air, DiaLogTypeSwitch, 0x90, 0x08, 0, 2,
					R.string.Standard, R.string.economic, 0, 0 },
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_drive,
					R.string.SteeringWheel, DiaLogTypeSwitch, 0x90, 0x06, 0, 2,
					R.string.Standard, R.string.sports, 0, 0 },
			// {ViewTypeListNoFouce,R.drawable.volkswagengolf_drive,R.string.FourwheelDrive,DiaLogTypeSwitch,0x90,0x07,0,2,R.string.Standard,R.string.sports,0,0},
			// {ViewTypeListNoFouce,R.drawable.volkswagengolf_drive,R.string.DownhillAssistSystem,DiaLogTypeSwitch,0x90,0x09,0,2,R.string.close,R.string.open,0,0},
			// {ViewTypeListNoFouce,R.drawable.volkswagengolf_drive,R.string.RampAssist,DiaLogTypeSwitch,0x90,0x0A,0,2,R.string.close,R.string.open,0,0},
			// {ViewTypeListNoFouce,R.drawable.volkswagengolf_drive,R.string.ParkingAssist,DiaLogTypeSwitch,0x90,0x0B,0,2,R.string.close,R.string.open,0,0},
			// {ViewTypeListNoFouce,R.drawable.volkswagengolf_drive,R.string.OFFROAD_Key,DiaLogTypeSwitch,0x90,0x02,0,2,R.string.close,R.string.open,0,0},
			// {ViewTypeListNoFouce,R.drawable.volkswagengolf_drive,R.string.OFFROAD_Icon,DiaLogTypeSwitch,0x8A,0x47,0,2,R.string.close,R.string.open,0,0},
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_drive,
					R.string.Restorefactorysettings, DiaLogTypeSwitch, 0x90,
					0x0C, 1, 1, R.string.Restorefactorysettings, 0, 0, 0 }, };

	int DriveInfoShowList[][] = new int[][] {
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_drive,
					R.string.OilTemperature, DiaLogTypeNone, 0xC6, 0x10, 0, 2,
					R.string.Close, R.string.Activation, 0, 0 },
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_drive,
					R.string.WaterTemperature, DiaLogTypeNone, 0xC6, 0x10, 0,
					2, R.string.Close, R.string.Activation, 0, 0 },
			// {ViewTypeListNoFouce,R.drawable.volkswagengolf_drive,R.string.Altitude,DiaLogTypeNone,0xC6,0x10,0,2,R.string.Close,R.string.Activation,0,0},
			{ ViewTypeListNoFouce, R.drawable.volkswagengolf_drive,
					R.string.TireTrackAngle, DiaLogTypeNone, 0xC6, 0x10, 0, 2,
					R.string.Close, R.string.Activation, 0, 0 }, };

	private final static int SetButListTatal = 10;
	int SetBtnList[][] = new int[][] {
			{ ViewTypeBtnListFouce, R.drawable.volkswagengolf_car,
					R.string.VehicleStatusSndSettings, 0, 0, 0, 0 }, // //����״̬������
			{ ViewTypeBtnListFouce, R.drawable.volkswagengolf_tpms,
					R.string.TiresAndAuxiliaryDriving, 0, 0, 0, 0 }, // //��̥�ͼ�ʻ����
			{ ViewTypeBtnListFouce, R.drawable.volkswagengolf_dvr,
					R.string.MultifunctionalDisplay, 0, 0, 0, 0 }, // //�๦����ʾ
			{ ViewTypeBtnListFouce, R.drawable.volkswagengolf_park,
					R.string.InTheCarAndShunting, 0, 0, 0, 0 }, // //פ���͵���
			{ ViewTypeBtnListFouce, R.drawable.volkswagengolf_light,
					R.string.AutomativeLighting, 0, 0, 0, 0 }, // //����
			{ ViewTypeBtnListFouce, R.drawable.volkswagengolf_wiper_s,
					R.string.unit, 0, 0, 0, 0 }, // //��λ
			{ ViewTypeBtnListFouce, R.drawable.volkswagengolf_lock,
					R.string.Carlock, 0, 0, 0, 0 }, // //����
			{ ViewTypeBtnListFouce, R.drawable.volkswagengolf_oil,
					R.string.VehicleMaintenance, 0, 0, 0, 0 }, // //��������
			{ ViewTypeBtnListFouce, R.drawable.volkswagengolf_drive,
					R.string.GolfDriveInfo, 0, 0, 0, 0 },
	// {ViewTypeBtnListFouce,R.drawable.volkswagengolf_drive,R.string.GolfCrossCountryInfo,0,0,0,0}
	};

	private Context mContext;
	private ListView mlistBtnView;
	private ListView mlistView;
	// // private final int VehicleStateAndSetting = 0;
	// // private final int VehicleStateAndSetting = 0;
	// // private final int VehicleStateAndSetting = 0;
	// // private final int VehicleStateAndSetting = 0;
	// // private final int VehicleStateAndSetting = 0;

	private VWGolfSettingAdapter mAppAdapter;
	private VWGolfSettingAdapter mAppAdapterBtn;
	int mCurSwitchBtnItem = 0;
	int mMyCurListItem = 0;
	View mlayoutVehicleInfo = null;

	TextView TextVehicleIdentificationCode = null;
	TextView TextCheckTheConditionNumberOfDays = null;
	TextView TextCheckTheVehicleMileage = null;
	TextView TextReplacingOilMaintenanceDay = null;
	TextView TextReplacementOfOilMaintenanceMileage = null;

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.volkswagengolfset;
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub

		initDataBtn();
		initListData();
		RefreshAll();
		if (mActivity.getCanService() != null) {
			{
				mActivity
						.getCanService()
						.getBaseDecorder()
						.SendData(CanDataBaseDecorder.canBusSomeDataRequest,
								0x40, 0xFF);
			}
		}

	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		mlayoutVehicleInfo = findViewById(R.id.volkswagenGolfVehicleInfo);
		if (mlayoutVehicleInfo != null) {
			TextVehicleIdentificationCode = findViewById(R.id.TextVehicleIdentificationCode);
			TextCheckTheConditionNumberOfDays = findViewById(R.id.TextCheckTheConditionNumberOfDays);
			TextCheckTheVehicleMileage = findViewById(R.id.TextCheckTheVehicleMileage);
			TextReplacingOilMaintenanceDay = findViewById(R.id.TextReplacingOilMaintenanceDay);
			TextReplacementOfOilMaintenanceMileage = findViewById(R.id.TextReplacementOfOilMaintenanceMileage);
		}

	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if (!hidden) {
			RefreshAll();
		}
	}

	Runnable timeValidTask = new Runnable() {
		public void run() {

			Message msg = Message.obtain();
			msg.what = 1004;
			handler.sendMessage(msg);
		}
	};

	void ShowSome(boolean showView) {
		if (mlistView != null) {
			if (showView) {
				mlistView.setVisibility(View.VISIBLE);
			} else {
				mlistView.setVisibility(View.GONE);
			}

		}
		if (mlayoutVehicleInfo != null) {
			if (!showView) {
				mlayoutVehicleInfo.setVisibility(View.VISIBLE);
			} else {
				mlayoutVehicleInfo.setVisibility(View.GONE);
			}
		}
	}

	void ShowSomeEx(boolean showView) {
		if (mlistView != null) {
			if (showView) {
				mlistView.setVisibility(View.VISIBLE);
			} else {
				mlistView.setVisibility(View.GONE);
			}

		}
		if (mlayoutVehicleInfo != null) {
			mlayoutVehicleInfo.setVisibility(View.GONE);
		}
	}

	private void initListData() {
		mCurIndex = -1;
		mCurValue = -1;
		mCurindexPress = false;
		mlistView = findViewById(R.id.volkswagenGolflistView);
		switch (mCurSwitchBtnItem) {
		case TiresAndAuxiliaryDrivingListID:
			mAppAdapter = new VWGolfSettingAdapter(getActivity(),
					TiresAndAuxiliaryDrivingList, 14);
			ShowSome(true);
			break;
		case InTheCarAndShuntingListID:
			mAppAdapter = new VWGolfSettingAdapter(getActivity(),
					InTheCarAndShuntingList, 6);
			ShowSome(true);
			break;
		case MultifunctionalDisplayListID:
			mAppAdapter = new VWGolfSettingAdapter(getActivity(),
					MultifunctionalDisplayList, 13);
			ShowSome(true);
			break;
		case AutomativeLightingListID:
			mAppAdapter = new VWGolfSettingAdapter(getActivity(),
					AutomativeLightingList, 13);
			ShowSome(true);
			break;
		case UnitListID:
			mAppAdapter = new VWGolfSettingAdapter(getActivity(), UnitList, 6);
			ShowSome(true);
			break;
		case CarlockListID:
			mAppAdapter = new VWGolfSettingAdapter(getActivity(), CarlockList,
					4);
			ShowSome(true);
			break;
		case VehicleMaintenanceListID:
			// mAppAdapter = new
			// VolkswagenGolfAppAdapter(getActivity(),VehicleMaintenanceList,9);
			ShowSome(false);
			break;
		case DriveInfoID:
			mAppAdapter = new VWGolfSettingAdapter(getActivity(),
					DriveInfoList, 8);
			ShowSome(true);
			break;
		case DriveInfoShowID:
			ShowSomeEx(false);
			break;
		case VehicleStateAndSettingListID:
		default:
			mAppAdapter = new VWGolfSettingAdapter(getActivity(),
					VehicleStateAndSettingList, 19);
			ShowSome(true);
			break;

		}
		mlistView.setAdapter(mAppAdapter);
		mlistView.setOnItemClickListener(new OnItemClickListener() {

			@Override
			public void onItemClick(AdapterView<?> parent, View view,
					int position, long id) {
				// // TODO Auto-generated method stub
				onCreateDialog((InitGolfListItemData) view.getTag());
			}
		});

	}

	private void isValid() {
		long curtimes = System.currentTimeMillis();

		if ((curtimes - time) >= 1500) {
			if (mCurindexPress) {
				mCurindexPress = false;
				switch (mCurSwitchBtnItem) {
				case TiresAndAuxiliaryDrivingListID:
					if (mCurIndex > -1 && mCurIndex <= 11) {
						if (TiresAndAuxiliaryDrivingList[mCurIndex][mArrayValueIndex] == mCurValue) {
							Toast toast = Toast.makeText(getActivity(),
									getString(R.string.CurFunctionNull), 5000);
							toast.setGravity(Gravity.TOP
									| Gravity.CENTER_HORIZONTAL, 0, 20);
							toast.show();
						}
						mCurIndex = -1;
					}

					break;
				case InTheCarAndShuntingListID:
					if (mCurIndex > -1 && mCurIndex <= 9) {
						if (InTheCarAndShuntingList[mCurIndex][mArrayValueIndex] == mCurValue) {
							Toast toast = Toast.makeText(getActivity(),
									getString(R.string.CurFunctionNull), Toast.LENGTH_SHORT);
							toast.setGravity(Gravity.TOP
									| Gravity.CENTER_HORIZONTAL, 0, 20);
							toast.show();
						}
						mCurIndex = -1;
					}
					break;
				case MultifunctionalDisplayListID:
					if (mCurIndex > -1 && mCurIndex <= 9) {
						if (MultifunctionalDisplayList[mCurIndex][mArrayValueIndex] == mCurValue) {
							Toast toast = Toast.makeText(getActivity(),
									getString(R.string.CurFunctionNull), 5000);
							toast.setGravity(Gravity.TOP
									| Gravity.CENTER_HORIZONTAL, 0, 20);
							toast.show();
						}
						mCurIndex = -1;
					}
					break;
				case AutomativeLightingListID:
					if (mCurIndex > -1) {
						if (AutomativeLightingList[mCurIndex][mArrayValueIndex] == mCurValue) {
							Toast toast = Toast.makeText(getActivity(),
									getString(R.string.CurFunctionNull), 5000);
							toast.setGravity(Gravity.TOP
									| Gravity.CENTER_HORIZONTAL, 0, 20);
							toast.show();
						}
						mCurIndex = -1;
					}
					break;
				case UnitListID:
					if (mCurIndex > -1) {
						if (UnitList[mCurIndex][mArrayValueIndex] == mCurValue) {
							Toast toast = Toast.makeText(getActivity(),
									getString(R.string.CurFunctionNull), 5000);
							toast.setGravity(Gravity.TOP
									| Gravity.CENTER_HORIZONTAL, 0, 20);
							toast.show();
						}
						mCurIndex = -1;
					}
					break;
				case CarlockListID:
					if (mCurIndex > -1) {
						if (CarlockList[mCurIndex][mArrayValueIndex] == mCurValue) {
							Toast toast = Toast.makeText(getActivity(),
									getString(R.string.CurFunctionNull), 5000);
							toast.setGravity(Gravity.TOP
									| Gravity.CENTER_HORIZONTAL, 0, 20);
							toast.show();
						}
						mCurIndex = -1;
					}

					break;
				case VehicleMaintenanceListID:
					// mAppAdapter = new
					// VolkswagenGolfAppAdapter(getActivity(),VehicleMaintenanceList,5);
					// ShowSome(false);
					break;
				case DriveInfoID:
					break;
				case VehicleStateAndSettingListID:
				default:
					if (mCurIndex > -1 && mCurIndex <= 13) {
						if (VehicleStateAndSettingList[mCurIndex][mArrayValueIndex] == mCurValue) {
							Toast toast = Toast.makeText(getActivity(),
									getString(R.string.CurFunctionNull), 5000);
							toast.setGravity(Gravity.TOP
									| Gravity.CENTER_HORIZONTAL, 0, 20);
							toast.show();
						}
						mCurIndex = -1;
					}

					break;

				}
			}
		}

	}

	private void initDataBtn() {
		mlistBtnView = findViewById(R.id.volkswagenGolfBtnListView);
		// //mlistBtnView.setSelector(0);
		mAppAdapterBtn = new VWGolfSettingAdapter(getActivity(), SetBtnList,
				SetButListTatal);
		mlistBtnView.setAdapter(mAppAdapterBtn);
		mlistBtnView.setOnItemClickListener(new OnItemClickListener() {

			@Override
			public void onItemClick(AdapterView<?> parent, View view,
					int position, long id) {
				// // TODO Auto-generated method stub
				if (mCurSwitchBtnItem != position) {
					// //
					mAppAdapterBtn.updateSingleView(mCurSwitchBtnItem, false);
					mCurSwitchBtnItem = position;
					initListData();
					mAppAdapterBtn.setSelector(position);
					mAppAdapterBtn.updateSingleView(mCurSwitchBtnItem, true);
					// //mAppAdapterBtn.notifyDataSetInvalidated();
					// //handler.sendEmptyMessage(1);

				}

			}
		});
	}

	Handler handler = new Handler() {
		public void handleMessage(Message msg) {
			switch (msg.what) {
			case 1004:
				isValid();
				break;
			default:
				break;
			}
			super.handleMessage(msg);
		};
	};

	protected Dialog onCreateDialog(final InitGolfListItemData data) {
		Dialog dialog = null;
		mCurIndex = -1;
		mCurindexPress = false;
		mCurValue = -1;
		time = System.currentTimeMillis();
		switch (data.dialogType) {
		case DiaLogTypeSwitch:
			AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
			builder.setIcon(data.iconId);
			builder.setTitle(data.nameId);
			final String[] strings = new String[data.valueTatal];
			for (int i = 0; i < data.valueTatal; i++) {
				strings[i] = getResources().getString(data.valueArray[i]);
			}

			builder.setSingleChoiceItems(strings, data.curValueIndex,
					new DialogInterface.OnClickListener() {
						@Override
						public void onClick(DialogInterface dialog, int which) {
							// //data.curValueIndex = which;
							// CanbusProcessProxy.getInstance().getProtocol().SendData(CanProtocol.canBusSendSetData,
							// data.carCommand,which);

							// //Message msg = new Message();

							// // msg.what = 1000;
							// // msg.arg1 = data.listIndex;
							// // handler.sendMessage(msg);
							if (data.curValueIndex != which) {
								mCurIndex = data.listIndex;
								mCurindexPress = true;
								mCurValue = data.curValueIndex;
								time = System.currentTimeMillis();
								handler.postDelayed(timeValidTask, 1500);
							}

							if (mActivity.getCanService() != null) {
								mActivity
										.getCanService()
										.getBaseDecorder()
										.SendData(data.carCommandHead,
												data.carCommand, which);
							}

							if (data.carCommand == 0x22) {
								Toast toast = Toast.makeText(getActivity(),
										getString(R.string.TpmsWaringinfo),
										5000);
								toast.setGravity(Gravity.TOP
										| Gravity.CENTER_HORIZONTAL, 0, 20);
								toast.show();
							}
							dialog.cancel();
						}
					});
			builder.setNegativeButton(R.string.Cancel,
					new DialogInterface.OnClickListener() {
						@Override
						public void onClick(DialogInterface dialog, int which) {

						}
					});
			builder.show();

			break;
		case DiaLogTypePro:
			mMyDialogView = mInflater.inflate(R.layout.volkswagengolfdialog,
					null);
			AlertDialog.Builder builder1 = new AlertDialog.Builder(
					getActivity());
			builder1.setIcon(data.iconId);
			builder1.setTitle(data.nameId);
			mMyCurListItem = data.valueArray[0];
			builder1.setPositiveButton(R.string.OK,
					new DialogInterface.OnClickListener() {

						@Override
						public void onClick(DialogInterface dialog, int which) {
							// TODO Auto-generated method stub
							if (mActivity.getCanService() != null) {
								mActivity
										.getCanService()
										.getBaseDecorder()
										.SendData(data.carCommandHead,
												data.carCommand,
												mdialogOtherOnclickIndexdata);
							}
						}
					});

			builder1.setNegativeButton(R.string.Cancel,
					new DialogInterface.OnClickListener() {
						@Override
						public void onClick(DialogInterface dialog, int which) {
							mdialogOtherOnclickIndexdata = 0;
						}
					});
			builder1.setView(mMyDialogView);
			builder1.show();
			// // builder1.setView(view);
			initDialogDataValue();
			initDialogOther(mMyDialogView);
			break;
		}
		return dialog;

	}

	public void Refresh(int type, int canID) {
		Refresh(type, canID, isVisible());
	}

	public void Refresh(int type, int canID, boolean isVisable) {
		if (mActivity.getCanService() == null) {
			return;
		}
		CanbusData_VWGolfMQB data = (CanbusData_VWGolfMQB) mActivity
				.getCanService().getBaseDecorder().getCanbusData();
		switch (canID) {
		case 0x00:
			VehicleStateAndSettingList[0][mArrayValueIndex] = data.m_CarLanguage;
			break;
		case 0x10:
			VehicleStateAndSettingList[1][mArrayValueIndex] = data.m_ESCSystem;
			break;
		case 0x20:
			TiresAndAuxiliaryDrivingList[0][mArrayValueIndex] = data.m_SpeedWarning;
			TiresAndAuxiliaryDrivingList[1][mArrayValueIndex] = data.m_SpeedWarningData;
			break;
		case 0x30:
			TiresAndAuxiliaryDrivingList[2][mArrayValueIndex] = data.m_LaneAssist;
			TiresAndAuxiliaryDrivingList[3][mArrayValueIndex] = data.m_DriveAlertSys;
			TiresAndAuxiliaryDrivingList[5][mArrayValueIndex] = data.m_SafeWarnSys;// //
																					// ��ȫ����ϵͳ
			if (data.m_AcConSysPro == -1) {
				data.m_AcConSysPro = 0;
			}
			TiresAndAuxiliaryDrivingList[4][mArrayValueIndex] = data.m_Adaptivelaneorientation; // //自适应车道导向
			TiresAndAuxiliaryDrivingList[6][mArrayValueIndex] = data.m_AcConSysPro;
			TiresAndAuxiliaryDrivingList[7][mArrayValueIndex] = data.m_AcConSysSelDis; // on
			TiresAndAuxiliaryDrivingList[8][mArrayValueIndex] = data.m_AcConSysDis;
			TiresAndAuxiliaryDrivingList[9][mArrayValueIndex] = data.m_FontAssSys;
			TiresAndAuxiliaryDrivingList[10][mArrayValueIndex] = data.m_FrontAssWarn;
			TiresAndAuxiliaryDrivingList[11][mArrayValueIndex] = data.m_FrontAssDis;
			break;
		case 0x40:
			InTheCarAndShuntingList[0][mArrayValueIndex] = data.m_ActiveAuto;
			InTheCarAndShuntingList[1][mArrayValueIndex] = data.m_FrontVol;
			InTheCarAndShuntingList[2][mArrayValueIndex] = data.m_FrontToneSet;
			InTheCarAndShuntingList[3][mArrayValueIndex] = data.m_RearVol;
			InTheCarAndShuntingList[4][mArrayValueIndex] = data.m_RearToneSet;
			InTheCarAndShuntingList[5][mArrayValueIndex] = data.m_DriveAid;
			break;

		case 0x50:
			AutomativeLightingList[0][mArrayValueIndex] = data.m_LightFuZu;
			AutomativeLightingList[1][mArrayValueIndex] = data.m_AutoHeadLight;
			AutomativeLightingList[2][mArrayValueIndex] = data.m_LaneChangeLight;
			AutomativeLightingList[3][mArrayValueIndex] = data.m_InstrumentLight;
			AutomativeLightingList[4][mArrayValueIndex] = data.m_ComeHomeFun;
			AutomativeLightingList[5][mArrayValueIndex] = data.m_LeaveHomeFun;
			AutomativeLightingList[6][mArrayValueIndex] = data.m_TravelMode;
			AutomativeLightingList[12][mArrayValueIndex] = data.m_DaytimeRunningLight;// by
																						// bli
																						// XP
			break;
		case 0x51:
			AutomativeLightingList[6][mArrayValueIndex] = data.m_TravelMode;// by
																			// bli
																			// XP
			AutomativeLightingList[7][mArrayValueIndex] = data.m_DoorEnvLight;
			AutomativeLightingList[8][mArrayValueIndex] = data.m_FootEnvLight;
			AutomativeLightingList[9][mArrayValueIndex] = data.m_Dynamicheadlightfollowup;
			AutomativeLightingList[10][mArrayValueIndex] = data.m_Dynamiclightauxiliary;
			AutomativeLightingList[11][mArrayValueIndex] = data.m_DomeLightControlLighting;
			AutomativeLightingList[12][mArrayValueIndex] = data.m_DaytimeRunningLight;
			break;
		case 0x52:
			AutomativeLightingList[13][mArrayValueIndex] = data.m_IncarLightingColorSelection;// by
																								// bli
																								// XP
			AutomativeLightingList[11][mArrayValueIndex] = data.m_DomeLightControlLighting;// by
																							// bli
																							// XP
			break;
		case 0x60:
			VehicleStateAndSettingList[2][mArrayValueIndex] = data.m_SynAdjust;
			VehicleStateAndSettingList[3][mArrayValueIndex] = data.m_Lowerrever;
			VehicleStateAndSettingList[4][mArrayValueIndex] = data.m_AutoWiping;
			VehicleStateAndSettingList[5][mArrayValueIndex] = data.m_RearWindowWip;
			VehicleStateAndSettingList[6][mArrayValueIndex] = data.m_Incarrearviewmirrorinsidethefold;
			break;
		case 0x63:
			if (TextVehicleIdentificationCode != null) {
				if (data.m_CarNoInfo != null) {
					TextVehicleIdentificationCode.setText(data.m_CarNoInfo);
				}
			}
			CharSequence string = new String();
			if (TextCheckTheConditionNumberOfDays != null) {
				if (data.m_VolInspecTionDaysUnit == 0) {
					TextCheckTheConditionNumberOfDays.setText("--");
				} else if (data.m_VolInspecTionDaysUnit == 1) {
					string = getString(R.string.Distancecheckthenumberofdays)
							+ String.valueOf(data.m_VolInspecTionDays);
					TextCheckTheConditionNumberOfDays.setText(string);
				} else if (data.m_VolInspecTionDaysUnit == 2) {

					string = getString(R.string.Checkthedaysoverdue)
							+ String.valueOf(data.m_VolInspecTionDays);
					TextCheckTheConditionNumberOfDays.setText(string);
				}
			}

			if (TextCheckTheVehicleMileage != null) {
				if (data.m_VolInspecTionDisUnit == 0) {
					TextCheckTheVehicleMileage.setText("--");
				} else if (data.m_VolInspecTionDisUnit == 1) {
					if (data.m_VolDisUnit == 0) {
						TextCheckTheVehicleMileage
								.setText(getString(R.string.Distancecheckmileage)
										+ String.valueOf(data.m_VolInspecDistance)
										+ getString(R.string.km));
					} else if (data.m_VolDisUnit == 1) {
						TextCheckTheVehicleMileage
								.setText(getString(R.string.Distancecheckmileage)
										+ String.valueOf(data.m_VolInspecDistance)
										+ getString(R.string.mile));
					}
				} else if (data.m_VolInspecTionDisUnit == 2) {
					if (data.m_VolDisUnit == 0) {
						TextCheckTheVehicleMileage
								.setText(getString(R.string.Checkexpirationmileage)
										+ String.valueOf(data.m_VolInspecDistance)
										+ getString(R.string.km));
					} else if (data.m_VolDisUnit == 1) {
						TextCheckTheVehicleMileage
								.setText(getString(R.string.Checkexpirationmileage)
										+ String.valueOf(data.m_VolInspecDistance)
										+ getString(R.string.mile));
					}
				}
			}

			if (TextReplacingOilMaintenanceDay != null) {
				if (data.m_ChangeSerDayUnit == 0) {
					TextReplacingOilMaintenanceDay.setText("--");
				} else if (data.m_ChangeSerDayUnit == 1) {
					TextReplacingOilMaintenanceDay
							.setText(getString(R.string.Distancechangeofmaintenancedays)
									+ String.valueOf(data.m_ChangeSerDay));
				} else if (data.m_ChangeSerDayUnit == 2) {
					TextReplacingOilMaintenanceDay
							.setText(getString(R.string.Replacethemaintenancedaysoverdue)
									+ String.valueOf(data.m_ChangeSerDay));
				}

			}

			if (TextReplacementOfOilMaintenanceMileage != null) {
				if (data.m_ChangeSerDisUnit == 0) {
					TextReplacementOfOilMaintenanceMileage.setText("--");
				} else if (data.m_ChangeSerDisUnit == 1) {
					if (data.m_ChangeDisUnit == 0) {
						TextReplacementOfOilMaintenanceMileage
								.setText(getString(R.string.Distancereplacementmaintenancemileage)
										+ String.valueOf(data.m_ChangeSerDis)
										+ getString(R.string.km));
					} else if (data.m_ChangeDisUnit == 1) {
						TextReplacementOfOilMaintenanceMileage
								.setText(getString(R.string.Distancereplacementmaintenancemileage)
										+ String.valueOf(data.m_ChangeSerDis)
										+ getString(R.string.mile));
					}
				} else if (data.m_ChangeSerDisUnit == 2) {
					if (data.m_ChangeDisUnit == 0) {
						TextReplacementOfOilMaintenanceMileage
								.setText(getString(R.string.Replacementmaintenancedaterange)
										+ String.valueOf(data.m_ChangeSerDis)
										+ getString(R.string.km));
					} else if (data.m_ChangeDisUnit == 1) {
						TextReplacementOfOilMaintenanceMileage
								.setText(getString(R.string.Replacementmaintenancedaterange)
										+ String.valueOf(data.m_ChangeSerDis)
										+ getString(R.string.mile));
					}
				}
			}
			break;
		case 0x70:
			CarlockList[0][mArrayValueIndex] = data.m_ConvOpen; // //
			CarlockList[1][mArrayValueIndex] = data.m_DoorUnlock; // //
			CarlockList[2][mArrayValueIndex] = data.m_AutoLock; // //
			CarlockList[3][mArrayValueIndex] = data.m_InductiveTrunk; // //
			break;
		case 0x80:
			MultifunctionalDisplayList[0][mArrayValueIndex] = data.m_CurConsum; // //
			MultifunctionalDisplayList[1][mArrayValueIndex] = data.m_AverConsum; // //
			MultifunctionalDisplayList[2][mArrayValueIndex] = data.m_CovenienceConsum; // //
			MultifunctionalDisplayList[3][mArrayValueIndex] = data.m_EcoTips; // //
			MultifunctionalDisplayList[4][mArrayValueIndex] = data.m_TravelTime; // //
			MultifunctionalDisplayList[5][mArrayValueIndex] = data.m_Distance; // //
			MultifunctionalDisplayList[6][mArrayValueIndex] = data.m_AverSpeed; // //
			MultifunctionalDisplayList[7][mArrayValueIndex] = data.m_DigSpeedDisPlay;// //
			MultifunctionalDisplayList[8][mArrayValueIndex] = data.m_SpeedWarningDisplay;
			MultifunctionalDisplayList[9][mArrayValueIndex] = data.m_OilTempeture;
			break;
		case 0x90:
			UnitList[0][mArrayValueIndex] = data.m_UnitDistance;
			UnitList[1][mArrayValueIndex] = data.m_UnitSpeed; // //
			UnitList[2][mArrayValueIndex] = data.m_UnitTemp; // //
			UnitList[3][mArrayValueIndex] = data.m_UnitVolm; // //
			UnitList[4][mArrayValueIndex] = data.m_UnitConsum; // //
			UnitList[5][mArrayValueIndex] = data.m_UnitPress; // //
			data.m_SpeedUnit = data.m_UnitSpeed;
			VWGolfSettingView.setUnit(data.m_UnitSpeed);
			// TiresAndAuxiliaryDrivingList[1][mArrayValueIndex] =
			// data.m_SpeedUnit;
			break;
		case 0xB0:
			MultifunctionalDisplayList[12][mArrayValueIndex] = data.m_SeatKeyMatching;
			break;
		case 0xff:
			VehicleStateAndSettingList[7][mArrayValueIndex] = data.m_CarReadarVol;
			VehicleStateAndSettingList[8][mArrayValueIndex] = data.m_AutoAQS;
			VehicleStateAndSettingList[9][mArrayValueIndex] = data.m_AirAcProfile; // //
			VehicleStateAndSettingList[10][mArrayValueIndex] = data.m_AirSwitch; // //
			VehicleStateAndSettingList[11][mArrayValueIndex] = data.m_ChairSWSyncHeating; // //
			VehicleStateAndSettingList[12][mArrayValueIndex] = data.mAutoWindscreenHeating;
			VehicleStateAndSettingList[13][mArrayValueIndex] = data.mHeatLevel;

			break;
		case 0x17:
			DriveInfoList[0][mArrayValueIndex] = data.m_bDriveMode;
			// DriveInfoList[1][mArrayValueIndex] = data.m_bDCCSet;
			DriveInfoList[1][mArrayValueIndex] = data.m_bDynamicHeadlightSet;
			DriveInfoList[2][mArrayValueIndex] = data.m_bDrivingDeviceSet;
			// DriveInfoList[3][mArrayValueIndex] =
			// data.m_bACCAdaptiveCruiseSet;
			DriveInfoList[3][mArrayValueIndex] = data.m_bAirSet;
			DriveInfoList[4][mArrayValueIndex] = data.m_bSteeringSet;
			// DriveInfoList[5][mArrayValueIndex] = data.m_bOFFROADIcon;
			// DriveInfoList[7][mArrayValueIndex] = data.m_bFourWheelDriveSet;
			// DriveInfoList[8][mArrayValueIndex] =
			// data.m_bDownhillAssistSysSet;
			// DriveInfoList[9][mArrayValueIndex] = data.m_bRampAssistSet;
			// DriveInfoList[10][mArrayValueIndex] = data.m_bParkingAssistSet;
			break;
		case 0x18:
			// DriveInfoList[11][mArrayValueIndex] = data.m_bOFFROADKey;
			// DriveInfoList[6][mArrayValueIndex] = data.m_bOFFROADIcon;
			break;
		default:
			break;
		}
		if (isVisable) {
			mAppAdapter.notifyDataSetInvalidated();
		}
	}

	public void RefreshAll() {
		Refresh(0x00, 0x00, false);
		Refresh(0x00, 0x10, false);
		Refresh(0x00, 0x17, false);
		Refresh(0x00, 0x20, false);
		Refresh(0x00, 0x30, false);
		Refresh(0x00, 0x40, false);
		Refresh(0x00, 0x50, false);
		Refresh(0x00, 0x51, false);
		Refresh(0x00, 0x52, false);
		Refresh(0x00, 0x60, false);
		Refresh(0x00, 0x63, false);
		Refresh(0x00, 0x70, false);
		Refresh(0x00, 0x80, false);
		Refresh(0x00, 0x90, false);
		Refresh(0x00, 0xB0, false);
		Refresh(0x00, 0xFF, false);
		if (isVisible()) {
			mAppAdapter.notifyDataSetInvalidated();
		}
	}

	void initDialogOtherText(View view) {
		switch (mMyCurListItem) {
		case DialogTypeProLanguage:
			setTextLanguage(VehicleStateAndSettingList[0][mArrayValueIndex]);
			break;
		case DialogTypeProCarSpeedWarn:
			setTextCarSpeedWarn(TiresAndAuxiliaryDrivingList[1][mArrayValueIndex]);
			break;
		case DialogTypeFrontVol:
			setTextVolAnd(InTheCarAndShuntingList[1][mArrayValueIndex]);

			break;
		case DialogTypeFrontToneSet:
			setTextVolAnd(InTheCarAndShuntingList[2][mArrayValueIndex]);

			break;
		case DialogTypeRearVol:
			setTextVolAnd(InTheCarAndShuntingList[3][mArrayValueIndex]);

			break;
		case DialogTypeRearToneSet:
			setTextVolAnd(InTheCarAndShuntingList[4][mArrayValueIndex]);

			break;
		case DialogTypeInstrumentLight:

			setTextLight(AutomativeLightingList[3][mArrayValueIndex]);
			break;
		case DialogTypeComeHomeFun:
			setTextLight_s(AutomativeLightingList[4][mArrayValueIndex]);
			break;
		case DialogTypeLeaveHomeFun:
			setTextLight_s(AutomativeLightingList[5][mArrayValueIndex]);
			break;
		case DialogTypeDoorEnvLight:
			setTextLight(AutomativeLightingList[7][mArrayValueIndex]);
			break;
		case DialogTypeFootEnvLight:
			setTextLight(AutomativeLightingList[8][mArrayValueIndex]);
			break;
		case DialogTypeDomeLightControlLighting:
			setTextLight(AutomativeLightingList[11][mArrayValueIndex]);
			break;
		case DialogTypeProDriveMode:
			setTextDriveMode(DriveInfoList[0][mArrayValueIndex]);
			break;
		default:
			break;
		}
	}

	void initDialogDataValue() {
		switch (mMyCurListItem) {
		case DialogTypeProLanguage:
			mdialogOtherOnclickIndexdata = VehicleStateAndSettingList[0][mArrayValueIndex];
			break;
		case DialogTypeProCarSpeedWarn:
			mdialogOtherOnclickIndexdata = TiresAndAuxiliaryDrivingList[1][mArrayValueIndex];
			break;
		case DialogTypeFrontVol:
			mdialogOtherOnclickIndexdata = InTheCarAndShuntingList[1][mArrayValueIndex];

			break;
		case DialogTypeFrontToneSet:
			mdialogOtherOnclickIndexdata = InTheCarAndShuntingList[2][mArrayValueIndex];

			break;
		case DialogTypeRearVol:
			mdialogOtherOnclickIndexdata = InTheCarAndShuntingList[3][mArrayValueIndex];

			break;
		case DialogTypeRearToneSet:
			mdialogOtherOnclickIndexdata = InTheCarAndShuntingList[4][mArrayValueIndex];

			break;
		case DialogTypeInstrumentLight:

			mdialogOtherOnclickIndexdata = AutomativeLightingList[3][mArrayValueIndex];
			break;
		case DialogTypeComeHomeFun:
			mdialogOtherOnclickIndexdata = AutomativeLightingList[4][mArrayValueIndex];
			break;
		case DialogTypeLeaveHomeFun:
			mdialogOtherOnclickIndexdata = AutomativeLightingList[5][mArrayValueIndex];
			break;
		case DialogTypeDoorEnvLight:
			mdialogOtherOnclickIndexdata = AutomativeLightingList[7][mArrayValueIndex];
			break;
		case DialogTypeFootEnvLight:
			mdialogOtherOnclickIndexdata = AutomativeLightingList[8][mArrayValueIndex];
			break;
		case DialogTypeDomeLightControlLighting:
			mdialogOtherOnclickIndexdata = AutomativeLightingList[11][mArrayValueIndex];
			break;
		case DialogTypeProDriveMode:
			mdialogOtherOnclickIndexdata = DriveInfoList[0][mArrayValueIndex];
			break;
		default:
			break;
		}
	}

	void setTextLight(int indexId) {
		TextView dialogTextview = (TextView) mMyDialogView
				.findViewById(R.id.textValue);
		if (dialogTextview != null) {
			dialogTextview.setText(indexId + "%");
		}

	}

	void setTextLight_s(int indexId) {
		TextView dialogTextview = (TextView) mMyDialogView
				.findViewById(R.id.textValue);
		if (dialogTextview != null) {
			dialogTextview.setText(indexId + "s");
		}

	}

	void setTextVolAnd(int indexId) {
		TextView dialogTextview = (TextView) mMyDialogView
				.findViewById(R.id.textValue);
		if (dialogTextview != null) {
			dialogTextview.setText(String.valueOf(indexId));
		}
	}

	void setTextCarSpeedWarn(int indexId) {
		TextView dialogTextview = (TextView) mMyDialogView
				.findViewById(R.id.textValue);
		int index = 0;
		String ste = new String();
		if (UnitList[1][mArrayValueIndex] == 0) {
			// index = indexId*10;

			ste = indexId + getString(R.string.KmH);
			dialogTextview.setText(ste);
		} else if (UnitList[1][mArrayValueIndex] == 1) {
			// index = indexId*5;

			ste = indexId + getString(R.string.mph);
			dialogTextview.setText(ste);
		}
	}

	void setTextLanguage(int indexId) {
		TextView dialogTextview = (TextView) mMyDialogView
				.findViewById(R.id.textValue);
		int index = 0;
		switch (indexId) {
		case 0x00:
			index = R.string.German;
			break;
		case 0x01:
			index = R.string.English;
			break;
		case 0x02:
			index = R.string.EnglishCh;
			break;
		case 0x03:
			index = R.string.French;
			break;
		case 0x04:
			index = R.string.Italian;
			break;
		case 0x05:
			index = R.string.Spanish;
			break;
		case 0x06:
			index = R.string.Portuguese;
			break;
		case 0x07:
			index = R.string.Polish;
			break;
		case 0x08:
			index = R.string.Czech;
			break;
		case 0x0b:
			index = R.string.Swedish;
			break;
		case 0x0d:
			index = R.string.Dutch;
			break;
		case 0x10:
			index = R.string.Russian;
			break;
		case 0x16:
			index = R.string.Turkish;
			break;
		case 0x17:
			index = R.string.Chinese;
			break;
		case 0x1D:
			index = R.string.Norwegian;
			break;
		}
		dialogTextview.setText(index);
	}

	void setTextDriveMode(int indexId) {
		TextView dialogTextview = (TextView) mMyDialogView
				.findViewById(R.id.textValue);
		int index = 0;
		Log.e("xyl", "	indexId:	" + indexId);

		switch (indexId) {
		case 0x01:
			index = R.string.ComfortMode;
			break;
		case 0x02:
			index = R.string.NormalMode;
			break;
		case 0x03:
			index = R.string.SportMode;
			break;
		case 0x04:
			index = R.string.ECOMode;
			break;
		case 0x05:
			index = R.string.IndivdualMode;
			break;
		case 0x06:
			index = R.string.SnowMode;
			break;
		// case 0x07:
		// index = R.string.CrossCountryMode;
		// break;
		// case 0x08:
		// index = R.string.CrossCountryIndivdual;
		// break;
		default:
			index = R.string.ComfortMode;
			break;
		}
		dialogTextview.setText(index);
	}

	private int mdialogOtherOnclickIndexdata = 0;

	void initDialogOther(View view) {
		initDialogOtherText(view);
		ImageButton imageButtonRight = (ImageButton) view
				.findViewById(R.id.imageButtonright);
		if (imageButtonRight != null) {
			imageButtonRight.setOnClickListener(new OnClickListener() {
				@Override
				public void onClick(View v) {
					// // TODO Auto-generated method stub
					switch (mMyCurListItem) {
					case DialogTypeProLanguage:
						// //mdialogOtherOnclickIndexdata =
						// VehicleStateAndSettingList[0][mArrayValueIndex]+1;
						mdialogOtherOnclickIndexdata++;
						if (mdialogOtherOnclickIndexdata > 0x08
								&& mdialogOtherOnclickIndexdata < 0x0b) {
							mdialogOtherOnclickIndexdata = 0x0b;
						} else if (mdialogOtherOnclickIndexdata == 0x0c) {
							mdialogOtherOnclickIndexdata = 0x0D;
						} else if (mdialogOtherOnclickIndexdata > 0x0D
								&& mdialogOtherOnclickIndexdata < 0x10) {
							mdialogOtherOnclickIndexdata = 0x10;
						} else if (mdialogOtherOnclickIndexdata > 0x10
								&& mdialogOtherOnclickIndexdata < 0x16) {
							mdialogOtherOnclickIndexdata = 0x16;
						} else if (mdialogOtherOnclickIndexdata > 0x17
								&& mdialogOtherOnclickIndexdata < 0x1D) {
							mdialogOtherOnclickIndexdata = 0x1D;
						}
						if (mdialogOtherOnclickIndexdata > 0x1D) {
							mdialogOtherOnclickIndexdata = 0X1D;
						}
						setTextLanguage(mdialogOtherOnclickIndexdata);
						break;
					case DialogTypeProCarSpeedWarn:
						// //mdialogOtherOnclickIndexdata =
						// TiresAndAuxiliaryDrivingList[2][mArrayValueIndex]+1;
						// mdialogOtherOnclickIndexdata++;
						if (UnitList[1][mArrayValueIndex] == 0) {
							mdialogOtherOnclickIndexdata = mdialogOtherOnclickIndexdata + 10;
							if (mdialogOtherOnclickIndexdata < 30) {
								mdialogOtherOnclickIndexdata = 30;
							}
							if (mdialogOtherOnclickIndexdata > 240) {
								mdialogOtherOnclickIndexdata = 240;
							}
						} else if (UnitList[1][mArrayValueIndex] == 1) {
							mdialogOtherOnclickIndexdata = mdialogOtherOnclickIndexdata + 5;
							if (mdialogOtherOnclickIndexdata > 150) {
								mdialogOtherOnclickIndexdata = 150;
							}
							if (mdialogOtherOnclickIndexdata < 20) {
								mdialogOtherOnclickIndexdata = 20;
							}
						}
						setTextCarSpeedWarn(mdialogOtherOnclickIndexdata);
						break;
					case DialogTypeFrontVol:
						// //mdialogOtherOnclickIndexdata =
						// InTheCarAndShuntingList[1][mArrayValueIndex]+1;
						mdialogOtherOnclickIndexdata++;
						if (mdialogOtherOnclickIndexdata > 9) {
							mdialogOtherOnclickIndexdata = 9;
						}
						setTextVolAnd(mdialogOtherOnclickIndexdata);
						break;
					case DialogTypeFrontToneSet:
						// //mdialogOtherOnclickIndexdata =
						// InTheCarAndShuntingList[2][mArrayValueIndex]+1;
						mdialogOtherOnclickIndexdata++;
						if (mdialogOtherOnclickIndexdata > 9) {
							mdialogOtherOnclickIndexdata = 9;
						}
						setTextVolAnd(mdialogOtherOnclickIndexdata);
						break;
					case DialogTypeRearVol:
						// //mdialogOtherOnclickIndexdata =
						// InTheCarAndShuntingList[3][mArrayValueIndex]+1;
						mdialogOtherOnclickIndexdata++;
						if (mdialogOtherOnclickIndexdata > 9) {
							mdialogOtherOnclickIndexdata = 9;
						}
						setTextVolAnd(mdialogOtherOnclickIndexdata);
						break;
					case DialogTypeRearToneSet:
						// //mdialogOtherOnclickIndexdata =
						// InTheCarAndShuntingList[4][mArrayValueIndex]+1;
						mdialogOtherOnclickIndexdata++;
						if (mdialogOtherOnclickIndexdata > 9) {
							mdialogOtherOnclickIndexdata = 9;
						}
						setTextVolAnd(mdialogOtherOnclickIndexdata);
						break;
					case DialogTypeInstrumentLight:
						// //mdialogOtherOnclickIndexdata =
						// AutomativeLightingList[3][mArrayValueIndex]+10;
						mdialogOtherOnclickIndexdata += 10;
						if (mdialogOtherOnclickIndexdata > 100) {
							mdialogOtherOnclickIndexdata = 100;
						}
						setTextLight(mdialogOtherOnclickIndexdata);
						break;
					case DialogTypeComeHomeFun:

						// //mdialogOtherOnclickIndexdata =
						// AutomativeLightingList[4][mArrayValueIndex]+5;
						mdialogOtherOnclickIndexdata += 5;
						if (mdialogOtherOnclickIndexdata > 30) {
							mdialogOtherOnclickIndexdata = 30;
						}
						setTextLight_s(mdialogOtherOnclickIndexdata);
						break;
					case DialogTypeLeaveHomeFun:
						// //mdialogOtherOnclickIndexdata =
						// AutomativeLightingList[5][mArrayValueIndex]+5;
						mdialogOtherOnclickIndexdata += 5;
						if (mdialogOtherOnclickIndexdata > 30) {
							mdialogOtherOnclickIndexdata = 30;
						}
						setTextLight_s(mdialogOtherOnclickIndexdata);
						break;
					case DialogTypeDoorEnvLight:
						// //mdialogOtherOnclickIndexdata =
						// AutomativeLightingList[7][mArrayValueIndex]+ 10;
						mdialogOtherOnclickIndexdata += 10;
						if (mdialogOtherOnclickIndexdata > 100) {
							mdialogOtherOnclickIndexdata = 100;
						}
						setTextLight(mdialogOtherOnclickIndexdata);
						break;
					case DialogTypeFootEnvLight:
						// //mdialogOtherOnclickIndexdata =
						// AutomativeLightingList[8][mArrayValueIndex]+ 10;
						mdialogOtherOnclickIndexdata += 10;
						if (mdialogOtherOnclickIndexdata > 100) {
							mdialogOtherOnclickIndexdata = 100;
						}
						setTextLight(mdialogOtherOnclickIndexdata);
						break;
					case DialogTypeDomeLightControlLighting:
						// //mdialogOtherOnclickIndexdata =
						// AutomativeLightingList[8][mArrayValueIndex]+ 10;
						mdialogOtherOnclickIndexdata += 10;
						if (mdialogOtherOnclickIndexdata > 100) {
							mdialogOtherOnclickIndexdata = 100;
						}
						setTextLight(mdialogOtherOnclickIndexdata);
						break;
					case DialogTypeProDriveMode:
						{
							mdialogOtherOnclickIndexdata++;
							if (mdialogOtherOnclickIndexdata > 5) {
								mdialogOtherOnclickIndexdata = 5;
							}
							setTextDriveMode(mdialogOtherOnclickIndexdata);
						}
						break;
					default:
						break;
					}

				}
			});
		}
		ImageButton imageButtonLeft = (ImageButton) view
				.findViewById(R.id.imageButtonleft);
		if (imageButtonLeft != null) {
			imageButtonLeft.setOnClickListener(new OnClickListener() {
				@Override
				public void onClick(View v) {
					// // TODO Auto-generated method stub
					switch (mMyCurListItem) {
					case DialogTypeProLanguage:
						mdialogOtherOnclickIndexdata = mdialogOtherOnclickIndexdata - 1;
						if (mdialogOtherOnclickIndexdata < 0) {
							mdialogOtherOnclickIndexdata = 0;
						}
						if (mdialogOtherOnclickIndexdata > 0x08
								&& mdialogOtherOnclickIndexdata < 0x0b) {
							mdialogOtherOnclickIndexdata = 0x08;
						} else if (mdialogOtherOnclickIndexdata == 0x0c) {
							mdialogOtherOnclickIndexdata = 0x0b;
						} else if (mdialogOtherOnclickIndexdata > 0x0D
								&& mdialogOtherOnclickIndexdata < 0x10) {
							mdialogOtherOnclickIndexdata = 0x0d;
						} else if (mdialogOtherOnclickIndexdata > 0x10
								&& mdialogOtherOnclickIndexdata < 0x16) {
							mdialogOtherOnclickIndexdata = 0x10;
						} else if (mdialogOtherOnclickIndexdata > 0x17
								&& mdialogOtherOnclickIndexdata < 0x1D) {
							mdialogOtherOnclickIndexdata = 0x17;
						}
						if (mdialogOtherOnclickIndexdata > 0x1D) {
							mdialogOtherOnclickIndexdata = 0X1D;
						}
						setTextLanguage(mdialogOtherOnclickIndexdata);
						break;
					case DialogTypeProCarSpeedWarn:

						if (UnitList[1][mArrayValueIndex] == 0) {
							mdialogOtherOnclickIndexdata = mdialogOtherOnclickIndexdata - 10;
							if (mdialogOtherOnclickIndexdata < 30) {
								mdialogOtherOnclickIndexdata = 30;
							}
							if (mdialogOtherOnclickIndexdata > 240) {
								mdialogOtherOnclickIndexdata = 240;
							}
						} else if (UnitList[1][mArrayValueIndex] == 1) {
							mdialogOtherOnclickIndexdata = mdialogOtherOnclickIndexdata - 5;
							if (mdialogOtherOnclickIndexdata > 150) {
								mdialogOtherOnclickIndexdata = 150;
							}
							if (mdialogOtherOnclickIndexdata < 20) {
								mdialogOtherOnclickIndexdata = 20;
							}
						}
						setTextCarSpeedWarn(mdialogOtherOnclickIndexdata);
						break;
					case DialogTypeFrontVol:
						mdialogOtherOnclickIndexdata = mdialogOtherOnclickIndexdata - 1;
						if (mdialogOtherOnclickIndexdata < 1) {
							mdialogOtherOnclickIndexdata = 1;
						}
						setTextVolAnd(mdialogOtherOnclickIndexdata);
						break;
					case DialogTypeFrontToneSet:
						mdialogOtherOnclickIndexdata = mdialogOtherOnclickIndexdata - 1;
						if (mdialogOtherOnclickIndexdata < 1) {
							mdialogOtherOnclickIndexdata = 1;
						}
						setTextVolAnd(mdialogOtherOnclickIndexdata);
						break;
					case DialogTypeRearVol:
						mdialogOtherOnclickIndexdata = mdialogOtherOnclickIndexdata - 1;
						if (mdialogOtherOnclickIndexdata < 1) {
							mdialogOtherOnclickIndexdata = 1;
						}
						setTextVolAnd(mdialogOtherOnclickIndexdata);
						break;
					case DialogTypeRearToneSet:
						mdialogOtherOnclickIndexdata = mdialogOtherOnclickIndexdata - 1;
						if (mdialogOtherOnclickIndexdata < 1) {
							mdialogOtherOnclickIndexdata = 1;
						}
						setTextVolAnd(mdialogOtherOnclickIndexdata);
						break;
					case DialogTypeInstrumentLight:
						mdialogOtherOnclickIndexdata = mdialogOtherOnclickIndexdata - 10;
						if (mdialogOtherOnclickIndexdata < 0) {
							mdialogOtherOnclickIndexdata = 0;
						}
						setTextLight(mdialogOtherOnclickIndexdata);
						break;
					case DialogTypeComeHomeFun:
						mdialogOtherOnclickIndexdata = mdialogOtherOnclickIndexdata - 5;
						if (mdialogOtherOnclickIndexdata < 0) {
							mdialogOtherOnclickIndexdata = 0;
						}
						setTextLight_s(mdialogOtherOnclickIndexdata);
						break;
					case DialogTypeLeaveHomeFun:
						mdialogOtherOnclickIndexdata = mdialogOtherOnclickIndexdata - 5;
						if (mdialogOtherOnclickIndexdata < 0) {
							mdialogOtherOnclickIndexdata = 0;
						}
						setTextLight_s(mdialogOtherOnclickIndexdata);
						break;
					case DialogTypeDoorEnvLight:
						mdialogOtherOnclickIndexdata = mdialogOtherOnclickIndexdata - 10;
						if (mdialogOtherOnclickIndexdata < 0) {
							mdialogOtherOnclickIndexdata = 0;
						}
						setTextLight(mdialogOtherOnclickIndexdata);
						break;
					case DialogTypeFootEnvLight:
						mdialogOtherOnclickIndexdata = mdialogOtherOnclickIndexdata - 10;
						if (mdialogOtherOnclickIndexdata < 0) {
							mdialogOtherOnclickIndexdata = 0;
						}
						setTextLight(mdialogOtherOnclickIndexdata);
						break;
					case DialogTypeDomeLightControlLighting:
						mdialogOtherOnclickIndexdata = mdialogOtherOnclickIndexdata - 10;
						if (mdialogOtherOnclickIndexdata < 0) {
							mdialogOtherOnclickIndexdata = 0;
						}
						setTextLight(mdialogOtherOnclickIndexdata);
						break;
					case DialogTypeProDriveMode:
						{
							mdialogOtherOnclickIndexdata = mdialogOtherOnclickIndexdata - 1;
							if (mdialogOtherOnclickIndexdata < 2) {
								mdialogOtherOnclickIndexdata = 2;
							}
							setTextDriveMode(mdialogOtherOnclickIndexdata);
						}
						break;
					default:
						break;
					}
				}
			});

		}
	}
}
