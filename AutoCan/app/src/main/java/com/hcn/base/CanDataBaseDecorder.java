package com.hcn.base;

import java.io.UnsupportedEncodingException;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import android.Manifest;
import android.app.ActivityManager;
import android.app.ActivityManager.RunningTaskInfo;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothHeadsetClientCall;
import android.bluetooth.BluetoothProfile;
import android.carsource.McuManager;
import android.carstatus.CarStatus;
import android.Configures.HConfig;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.media.AudioManager;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.provider.Settings;
import android.radio.RadioInfo;
import android.radio.RadioPlayer;
import android.sourceservice.MusicInfo;
import android.sourceservice.SourceInfo;
import android.support.v4.app.ActivityCompat;
import android.text.TextUtils;
import android.text.format.Time;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import static android.carsource.McuConstant.*;
import static android.carstatus.CarStatus.ACTION_ACC;
import static android.carstatus.CarStatus.ACTION_REVSTATUS;
import static android.carstatus.CarStatus.EXTRA_ACC;
import static android.carstatus.CarStatus.EXTRA_REVSTATUS;
import static com.hcn.autocan.tc.AutoCanBusType.XP;
import static android.bluetooth.BluetoothHeadsetClientCall.*;

import com.auto.serialport.PacketManager;
import com.autochips.bluetooth.BluetoothCallback;
import com.autochips.bluetooth.BluetoothContacts;
import com.autochips.bluetooth.BluetoothContactsData;
import com.autochips.bluetooth.CachedBluetoothDevice;
import com.autochips.bluetooth.HeadsetClientProfile;
import com.autochips.bluetooth.LocalBluetoothManager;
import com.hcn.audioinputsource.AuxAudioManager;
import com.autochips.bluetooth.AvrcpControllerProfile;
import com.autochips.bluetooth.LocalBluetoothManager;
import com.autochips.bluetooth.LocalBluetoothProfileManager;
import com.hcn.autocan.SimpleSoft.GM.CanOnstarWindow_SimpleSoft;
import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanOnstarWindow;
import com.hcn.autocan.View.CanOnstarWindow_Port;
import com.hcn.autocan.View.CanOnstarWindow_Raise;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.View.RadarView;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.avm.AvmContants;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.service.CanService;
import com.hcn.autocan.hiworld.VWGolfMQB.IAirSetInterface;
import com.hcn.autocan.hiworld.besturn.Besturn16B50Decoder;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.IMenuItem;
import com.hcn.autocan.hiworld.gm.setting.ISettingItem;
import com.hcn.autocan.hiworld.gm.setting.MenuItem;
import com.hcn.autocan.hiworld.gm.tpms.ITpms;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.ui.cd.CD_Data;
import com.hcn.autocan.ui.display.Display_Data;
import com.hcn.autocan.ui.oil.OIL_Data;
import com.hcn.autocan.ui.radio.RadioData;
import com.hcn.autocan.ui.selftest.SelfTestData;
import com.hcn.autocan.ui.sync.SyncData;
import com.hcn.autocan.ui.sync.SyncItem;
import com.hcn.autocan.ui.turnsignal.TurnSignalDataManager;
import com.hcn.autocan.ui.usb.USB_Data;
import com.hcn.autocan.ui.virtual_button.VirtualButtonData;
import com.hcn.bluetooth.api.BluetoothDeviceInfo;
import com.hcn.bluetooth.api.ConnectionListener;
import com.hcn.bluetooth.api.LocalBTMusicManager;
import com.hcn.bluetooth.api.MusicPlayState;
import com.hcn.bluetooth.service.IMusicCallback;
import com.hcn.util.ConvertHelper;
import com.hcn.util.HCNConstants;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.SystemInfo;
import com.hcn.util.Util;
import com.hcn.util.Utility;

public abstract class CanDataBaseDecorder {
	private String TAG = MyContants.TAG + "CanDataBaseDecorder->";
	public CanService mServiceContext = null;
	public static final String WHJ_PANORAMIC_VIEW = "whj_panoramic_view";
	public static int default_radar_panoram_value = 0;
	public static final String HIDE_RADAR_NAME_FLAG = "hcn_radar_disp_flag";
	public static int default_radar_disp_value = 0;
	public static final String AIR_TEMP_REVERSE_FLAG = "air_temp_reverse_flag";
	public static final String AIR_FLOAT_BTN_DISP = "air_float_btn_disp";
	public static final String CAMERA_FLOAT_BTN_DISP = "camera_float_btn_disp";
	public static final String AIR_INFO_SHOW = "air_info_show";
	public static final String OUTDOOR_TEMP_SHOW = "outdoor_temp_show";
	public static final String PARK_RADAR = "can_park_radar";
	public static final String CAN_VERSION="hcn_can_version";
	public static final String CAN_TEMP_UNIT = "can_temp_unit";
	public static int default_park_radar_value = 0;
	public static final String AIR_NAVIGATIONBAR_DATA = "air_navigationbar_data";
	public static int default_air_float_btn = 0;
	public static final String AIR_SHOW_REAR_WINDOW = "air_show_rear_window";
	/**
	 * 竖屏空调控制器开关标志位
	 */
	public static final String AIR_SERIAL_CTRL_FLAG = "air_serial_ctrl_flag";
	public static final String CLOSE_AVM_DOOR_FLAG = "close_avm_door_flag";
	public static final String CLOSE_RIGHT_VIDEO_FLAG = "close_right_video_flag";
	public static final String ORIGIN_REAR_VIEW = "origin_rear_view";

    public final static int canBusVersionDataRequest = 1;
    public final static int canBusSomeDataRequest = 2;
    public final static int canBusSendSetData = 3;
    public final static int canBusSendTimeSetData = 4;
    public final static int canBusMediaInfo = 5;
    public final static int canBusSource = 6;
    public final static int canBusA2DPInfo = 7;
    public final static int canBusBTInfo = 8;
    public final static int canBusA2DPID3 = 9;
    public final static int canBusSwitchView = 10;
    public final static int canBusEQ = 11;
    public final static int canBusPWE_REQ = 12;
    public final static int canBusAir_Set = 13;
    public final static int canBusCD_Set = 14;
    public final static int canBusCalibration_Set = 15;// 校准设置
    public final static int canBusNavi_Info = 16;// 导航信息
    public final static int canBusLanguage_Info = 17;// 语言信息
    public final static int canBusUSBCTRL = 18;//USB 控制指令
    public final static int canBusSet2 = 19;
    public final static int canBusSetCartype = 20;
    public final static int canBusSet360Camera = 21;
    public final static int canBusConnect = 22;
    public final static int languageCH = 0;
    public final static int languageTW = 1;
    public final static int languageEn = 2;
    public final static int languageGeman = 3;
    public final static int languageItalian = 4;
    public final static int languageFrench = 5;
    public final static int languageSpanish = 7;
    public final static int languageDutch = 8;
    public final static int languagePortug = 9;
    public final static int languageTurkish = 0x10;
    public final static int languagePolish = 0x15;
    public final static int languageArab = 0x0F;
    public final static int languageRussian = 0x12;
    public final static int languageCanadian = 0x2A;

    private static final String VOLUME_CHANGED_ACTION = "android.media.VOLUME_CHANGED_ACTION";
    private static final String EXTRA_VOLUME_STREAM_TYPE = "android.media.EXTRA_VOLUME_STREAM_TYPE";

    public static final String STREAM_MUTE_CHANGED_ACTION = "android.media.STREAM_MUTE_CHANGED_ACTION";


    private static final String ACTION_LOCALE_CHANGED = "android.intent.action.LOCALE_CHANGED";

    //-----------------------------------------------------------------------------------------
    // EQ
    private final String ACTION_UPDATE_BALANCEINFO = "com.hcn.balance.CANCMD";

    public static final String ACTION_OTHER_CALLBACK = "com.hcn.automediaplayer.action.ACTION_OTHER_CALLBACK";

    // BT mic status
    public static final String ACTION_MIC_STATUS_UPDATE = "com.hcn.autobt.service.ACTION_MIC_STATUS_UPDATE";
    public static final String EXTRA_MIC_STATUS = " com.hcn.autobt.service.EXTRA_MIC_STATUS";

	/**
	 * includes two extras:
	 */
	public static final String ACTION_CONNECTION_STATE_CHANGED =
			"android.bluetooth.headsetclient.profile.action.CONNECTION_STATE_CHANGED";

	/**
	 * Contains two extras BluetoothProfile.EXTRA_STATE BluetoothProfile.EXTRA_PREVIOUS_STATE
	 */
	public static final String ACTION_AUDIO_STATE_CHANGED =
			"android.bluetooth.headsetclient.profile.action.AUDIO_STATE_CHANGED";
	/**
	 * BT AUDIO STATE
	 */
	public static final int STATE_AUDIO_DISCONNECTED = 0;
	public static final int STATE_AUDIO_CONNECTING = 1;
	public static final int STATE_AUDIO_CONNECTED = 2;
	/**
	 * Contains one extra BluetoothHeadsetClientCall {@link }
	 */
	public static final String ACTION_CALL_CHANGED =
			"android.bluetooth.headsetclient.profile.action.AG_CALL_CHANGED";
	public static final String EXTRA_CALL =
			"android.bluetooth.headsetclient.extra.CALL";


	//AutoMap Navi Info
	private static final String ACTION_AUTO_MAP_NAV_INFO = "AUTONAVI_STANDARD_BROADCAST_SEND";

	public static final String ACTION_START_AIR_CONDITION = "StartAirCondition";

	public static final String ACTION_SPEECH_CONTROL_AIR = "com.hcn.autocan.air.speech_control";

	public static final String AIR_INT_EXTRA = "com.hcn.autocan.air.int_extra";

	/**
	 * 广播获取按键状态
	 */
	public static final String ACTION_SILENCE_BUTTON = "android.mcu.device.action.SILENCE_BUTTON";

	/**
	 * 3D车模显示的情况下隐藏或者显示车门信息
	 */
	public static final String ACTION_3D_DRIVING_SHOW = "action.hcn.driving.show";
	public static final String ACTION_3D_DRIVING_HIDE = "action.hcn.driving.hide";
	public static final String DRIVING_APP_STATUS = "DRIVING_APP_STATUS";
	private DataReceiver dataReceiver;

    public final static int START = 1;
    public final static int STOP = 0;

    public final static int POWER_OFF = 100;// PowerOff模式
    public static int mCurMode = -1;// 当前模式
    private final static String ID3_UNKNOWN = "Unknown";
    protected CarStatus mCarStatus = null;

    public int mVol = 0;
    public boolean mIsMute = false;
    // ***************************************************************************************
    protected CanAirWindow mAirView = null;
    protected CanDoorWindow mDoorView = null;
    protected CanRadarWindow mRadarView = null;
    protected CanRadarVedioWindow mRadarVedioView = null;
    protected CanOnstarWindow mOnstarWindow = null;
    protected CanOnstarWindow_Port mOnstarWindow_P = null;
    protected CanOnstarWindow_Raise mOnstarWindow_R = null;
    protected CanOnstarWindow_SimpleSoft mOnstarWindow_XP = null;
    public static int mbackCarStatus = STOP; //
    public boolean mFirstIntoRadar = true;

	String PATH_USB_PREFIX = "/storage/udisk";
	String PATH_FLASH = "/storage/emulated/0";
	String PATH_SD = "/storage/ext_sdcard1";
	String PATH_SD2 = "/storage/sdcard2";

	public CanRadarVedioWindow getRadarVideoView() {
		return mRadarVedioView;
	}
	//menu list
	/**
	 * 只有设置功能
	 */
	protected int[][] menu_set = {
			{R.drawable.can_setting, R.string.main_canset},
	};
	/**
	 * 只有车辆信息功能
	 */
	protected int[][] menu_info = {
			{R.drawable.can_info, R.string.main_carinfo},
	};
	/**
	 * 只有设置、原车信息功能
	 */
	protected int[][] menu_set_info = {
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_info, R.string.main_carinfo},
	};
	/**
	 * 设置、胎压功能
	 */
	protected int[][] menu_set_tpms = {
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_tpms, R.string.TPMS},
	};
	/**
	 * 设置、EQ功能
	 */
	protected int[][] menu_set_eq = {
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_eq, R.string.main_caneq},
	};
	/**
	 * 设置、油耗
	 */
	protected int[][] menu_set_oil = {
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_oil, R.string.main_canoil},
	};

    /**
     * 设置、胎压、空调功能
     */
    protected int[][] menu_set_tpms_air = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_tpms, R.string.TPMS},
            {R.drawable.can_air, R.string.main_carAir},
    };
    /**
     * 设置、空调功能
     */
    protected int[][] menu_set_air = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air, R.string.main_carAir},
    };
    /**
     * 设置、空调、原车信息功能
     */
    protected int[][] menu_set_air_info = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
    };
    /**
     * 设置、360 功能
     */
    protected int[][] menu_set_360 = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_panorama, R.string.panoram},
    };

    //
    public CanDataBaseDecorder(Context mContext) {
        // TODO Auto-generated constructor stub
        mServiceContext = (CanService) mContext;
        mHandler = new CanbusHandler(this);
        mCarStatus = new CarStatus();
    }

    private final String TEST_AUX_KEY = "test_can_aux";
    private final String TEST_AUX_EXTRA = "test_can_aux_type";

    public void onCreate() {
        ConnectCanBox(true);
        HandleVolumeinfo();

        dataReceiver = new DataReceiver();
        IntentFilter filter = new IntentFilter();//
        filter.addAction(ACTION_UPDATE_BALANCEINFO);
        filter.addAction(ACTION_OTHER_CALLBACK);
        filter.addAction(Intent.ACTION_TIME_CHANGED);

        filter.addAction(ACTION_MIC_STATUS_UPDATE);
        filter.addAction(VOLUME_CHANGED_ACTION);// 音量状态广播
        filter.addAction(STREAM_MUTE_CHANGED_ACTION);//系统静音广播
        filter.addAction(ACTION_AUTO_MAP_NAV_INFO);
        filter.addAction(ACTION_START_AIR_CONDITION);
        filter.addAction(HCNConstants.ACTION_START_CAMERA);

		filter.addAction(Intent.ACTION_LOCALE_CHANGED);
		filter.addAction(ACTION_REVSTATUS);
		filter.addAction(ACTION_ACC);
		filter.addAction(Intent.ACTION_SCREEN_ON);
		filter.addAction(Intent.ACTION_SCREEN_OFF);
		filter.addAction(VOICE_WINDOW_DISMISS);
		filter.addAction(VOICE_WINDOW_SHOW);
		filter.addAction(TEST_AUX_KEY);
		filter.addAction(ACTION_SPEECH_CONTROL_AIR);
		//BT
		filter.addAction(ACTION_CONNECTION_STATE_CHANGED);
		filter.addAction(ACTION_AUDIO_STATE_CHANGED);
		filter.addAction(ACTION_CALL_CHANGED);
		filter.addAction(ACTION_SILENCE_BUTTON);
		filter.addAction(ACTION_3D_DRIVING_HIDE);
		filter.addAction(ACTION_3D_DRIVING_SHOW);
		mServiceContext.registerReceiver(dataReceiver, filter);//

        SourceInfo.getInstance().setOnEventListener(mSourceInfoListener);
        RadioPlayer.getRadioPlayer().setOnEventListener(mRadioListener);
        HandleSourceInfo(SourceInfo.getInstance().getSourcePackage());
        HandleMusicInfo(SourceInfo.getInstance().getMusicInfo());
        mHandler.sendEmptyMessage(INIT_BT_EVENT);
		initAvrcpControllerProfile();
    }

    public void onDestroy() {
        if (dataReceiver != null) {
            mServiceContext.unregisterReceiver(dataReceiver);
        }
        SourceInfo.getInstance().setOnEventListener(null);
        RadioPlayer.getRadioPlayer().setOnEventListener(null);
        LocalBluetoothManager.getInstance(mServiceContext).getEventManager().unregisterCallback(mBluetoothCallback);
        HeadsetClientProfile mHeadsetProfile = LocalBluetoothManager.getInstance(mServiceContext).getProfileManager().getHeadsetClientProfile();
        if (mHeadsetProfile != null && mHeadsetProfile.isProfileReady()) {
            mHeadsetProfile.unregisterHeadsetClientCallCallback(mHeadsetClientCallCallback);
        }
        mServiceContext = null;
        mRadarVedioView = null;
        mRadarView = null;
        mAirView = null;
        mDoorView = null;
        mOnstarWindow = null;
        mOnstarWindow_P = null;
        mOnstarWindow_R = null;
        mOnstarWindow_XP = null;
        speed_from_can = false;
        RadarView.setIsRardar_16(false);
		unregisterBtReceiver();
        Log.i(TAG, "onDestroy decoder finished");
        AuxAudioManager.getInstance().onDestroy();
    }

    /**
     * 连接协议盒
     *
     * @param connect true：连接 false：断开
     */
    public void ConnectCanBox(boolean connect) {
        if (connect) {
            if (mServiceContext.getPacketManager().getPacketType() == PacketManager.HEAD_2E_STANDARD) {
                if (3 != CanApp.GetInstance().getCarCompany()) {
                    byte[] data = {(byte) 0x81, 0x01, 0x00};
                    sendCmdToCan(data, 0x03);
                    data[2] = 0x01;
                    sendCmdToCan(data, 0x03);
                }
            }
            // 请求数据
            RequestData();
        } else {
            if (mServiceContext.getPacketManager().getPacketType() == PacketManager.HEAD_2E_STANDARD) {
                if (3 != CanApp.GetInstance().getCarCompany()) {
                    byte[] data = {(byte) 0x81, 0x01, 0x00};
                    sendCmdToCan(data, 0x03);
                }
            }
        }
    }

    /**
     * 连接成功后请求当前状态数据
     */
    public abstract void RequestData();

    /**
     * 每隔200ms被调用一次，主要用于请求倒车轨迹数据
     * 如果只需要倒车时被调用，需要自行判断倒车状态
     */
    public void RequestEvery200ms() {

    }

    // ***************************************************************************************

    /**
     * 返回当前CanBaseData
     *
     * @return
     */
    public abstract CanBaseData getCanbusData();

    /**
     * @param data 要发送的数据数组
     * @param len  数据长度
     */
    public synchronized void sendCmdToCan(byte[] data, int len) {
        if (mServiceContext != null) {
            mServiceContext.sendData(data, len);
        }
    }

    public synchronized boolean SendData(int wParam, int lParamH, int lParamL) {
        return false;
    }

    /**
     * 接收解析Can数据
     *
     * @param pData
     * @param size
     * @return
     */
    public abstract boolean ParseData(byte[] pData, int size);

    /**
     * 通知更新UI
     *
     * @param canbusdata
     * @param otherSingnal
     */
    public void NotifyUI(CanBaseData canbusdata, int otherSingnal) {
        if(canbusdata.getRefreshType()==CanBaseData.OutdoorTempType){
            Util.sendOutdoorTemp(Util.getSystemTemp(canbusdata.outdoortemp));
        }

        if(canbusdata.getRefreshType()==CanBaseData.CanVersionType
        &&mServiceContext!=null){
            Settings.System.putString(mServiceContext.getContentResolver(),
                CanDataBaseDecorder.CAN_VERSION, canbusdata.getCanVersion() + "");
        }
        CanActivity mActivity = (CanActivity) CanApp.GetInstance().getActivity();
        if (mActivity != null && CanApp.mCurActivityStat != CanApp.stat_onDestroy) {
            mActivity.onProcessCanData(canbusdata, otherSingnal);
        }
    }

    /**
     * 用于协议 版本数据偏移为2 的版本号读取和更新。适用于绝大多数协议版本号解析
     * 原则上不允许修改该方法的实现。如需修改，需子类复写该方法。
     *
     * @param mCanbusData
     * @param pData
     * @param size
     */
    public void updateVersionInfo(CanBaseData mCanbusData, byte[] pData, int size) {
        // TODO Auto-generated method stub
        if (size <= 2) {
            Log.i(TAG, "version size err");
            return;
        }

        byte[] data = new byte[size];
        for (int i = 0; i < size - 2; i++) {
            data[i] = pData[i + 2];
        }
        String isoString = "";
        try {
            isoString = new String(data, "ISO-8859-1");
        } catch (UnsupportedEncodingException e) {
            //// TODO Auto-generated catch block
            Log.i(TAG, "version err " + e.getMessage());
            e.printStackTrace();
        }
        if (isoString == null) {
            Log.i(TAG, "isoString is null set version to nothing");
            isoString = "";
        }
        if (mCanbusData != null) {
            mCanbusData.CanVersion = isoString;
            mCanbusData.setRefreshType(CanBaseData.CanVersionType);
            NotifyUI(mCanbusData, pData[1]);
        }
    }

    /**
     * 用于版本号 为字符串形式的更新
     *
     * @param
     * @param
     */
    public void updateVersionInfo(CanBaseData mCanbusData, String version) {
        // TODO Auto-generated method stub
        if (mCanbusData != null) {
            mCanbusData.CanVersion = version;
            mCanbusData.setRefreshType(CanBaseData.CanVersionType);
            NotifyUI(mCanbusData, 0);
        }
    }

    /**
     * 获取当前显示Activity的包名
     *
     * @return
     */
    public String getTopActivityPackageName() {
        if (mServiceContext != null) {
            String topActivity = "";
            if (Build.VERSION.SDK_INT >= HCNConstants.VERSION_CODES.LOLLIPOP) {
                UsageStatsManager m = (UsageStatsManager) mServiceContext.getSystemService(Context.USAGE_STATS_SERVICE);
                if (m != null) {
                    long now = System.currentTimeMillis();
                    //获取60秒之内的应用数据
                    List<UsageStats> stats = m.queryUsageStats(UsageStatsManager.INTERVAL_BEST,
                            now - 60 * 1000, now);

                    //取得最近运行的一个app，即当前运行的app
                    if ((stats != null) && (!stats.isEmpty())) {
                        int j = 0;
                        for (int i = 0; i < stats.size(); i++) {
                            if (stats.get(i).getLastTimeUsed() > stats.get(j).getLastTimeUsed()) {
                                j = i;
                            }
                        }
                        topActivity = stats.get(j).getPackageName();
                    }
                }
            }
            return topActivity;
        } else {
            return null;
        }
    }

    public String getTopActivityClassName() {
        if (mServiceContext != null) {
            ActivityManager manager = (ActivityManager) mServiceContext
                    .getSystemService(Context.ACTIVITY_SERVICE);
            List<RunningTaskInfo> runningTaskInfos = manager.getRunningTasks(1);
            if (runningTaskInfos != null) {
                String className = runningTaskInfos.get(0).topActivity.getClassName();
                return className;
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    // ***************************************************************************************
    // SWC相关
    protected long mSWCKeyIntervalTime = 0;// 按键间隔时间
    protected int mCurrentSWCKeyCode = 0;
    protected boolean mbSWCLongPress = false;

    public static final int KEY_SHORT_PRESS = 0x00;
    public static final int KEY_LONG_PRESS = 0x01;

    /**
     * 对SWC按键按下的处理
     *
     * @param keycode
     */
    public abstract void handleSWCPress(int keycode);

    /**
     * 按键连续按下处理
     */
    public void handleSWCContinuePress() {
        if ((mCurrentSWCKeyCode == K_VOLUME_INC || mCurrentSWCKeyCode == K_VOLUME_DEC)
                && mSWCKeyIntervalTime != 0
                && System.currentTimeMillis() - mSWCKeyIntervalTime > 1000) {
            mSWCKeyIntervalTime = 0;
        } else {
            mSWCKeyIntervalTime = System.currentTimeMillis();
        }
    }

    /**
     * 对SWC按键释放的处理
     *
     * @param keycode
     */
    public abstract void handleSWCRelease(int keycode);

    public void handleSWCLongPress() {
        mbSWCLongPress = true;
        switch (mCurrentSWCKeyCode) {
            case K_VOLUME_INC:
                PerformSWCKey(K_VOLUME_INC);
                break;
            case K_VOLUME_DEC:
                PerformSWCKey(K_VOLUME_DEC);
                break;
            case K_PREV:
                PerformSWCKey(K_PREV, KEY_LONG_PRESS);
                break;
            case K_NEXT:
                PerformSWCKey(K_NEXT, KEY_LONG_PRESS);
                break;
            case K_STEP_BACKWARD:
                PerformSWCKey(K_PREV);
                break;
            case K_STEP_FORWARD:
                PerformSWCKey(K_NEXT);
                break;
            case K_POWER:// Power键
                PerformSWCKey(K_POWER, KEY_LONG_PRESS);
                break;
            case K_BT:// 长按为挂电话
                PerformSWCKey(K_HANGDOWN);
                break;
            case K_SOURCE:// 长按切源为进设置
                PerformSWCKey(K_SETUP);
                break;
            case Besturn16B50Decoder.SHORT_PRESS_RPT:// 长按RPT进导航
                PerformSWCKey(K_NAVI);
                break;
            default:
                break;
        }
    }

    /**
     * 封装Handler默认处理SWC长按事件
     */
    public CanbusHandler mHandler = null;
    public static final int SWC_LONG_PRESS = 0x1000;// handler使用处理长按
    public static final int INIT_BT_EVENT = 0x1001;// handler初始化BT回调

    /**
     * 供子类处理mHandler发送的事件
     *
     * @param msg
     */
    public abstract void HandleCanbusMessage(Message msg);

    public static class CanbusHandler extends Handler {
        private final WeakReference<CanDataBaseDecorder> mProtocolReference;

        public CanbusHandler(CanDataBaseDecorder protocol) {
            mProtocolReference = new WeakReference<CanDataBaseDecorder>(protocol);
        }

        @Override
        public void handleMessage(Message msg) {
            CanDataBaseDecorder mProtocol = mProtocolReference.get();
            if (mProtocol != null) {
                if (msg.what == SWC_LONG_PRESS) {
                    mProtocol.handleSWCLongPress();
                    if (mProtocol.mCurrentSWCKeyCode == K_VOLUME_INC
                            || mProtocol.mCurrentSWCKeyCode == K_VOLUME_DEC) {
                        if (System.currentTimeMillis() - mProtocol.mSWCKeyIntervalTime < 1000) {
                            mProtocol.mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
                        }
                    }
                } else if (msg.what == INIT_BT_EVENT) {
                    LocalBluetoothManager mLocalBtManager = LocalBluetoothManager.getInstance(mProtocol.mServiceContext);
                    HeadsetClientProfile mHeadsetProfile = mLocalBtManager.getProfileManager().getHeadsetClientProfile();
                    if (mHeadsetProfile != null && mHeadsetProfile.isProfileReady()) {
                        mLocalBtManager.getEventManager().registerCallback(mProtocol.mBluetoothCallback);
                        mHeadsetProfile.registerHeadsetClientCallCallback(mProtocol.mHeadsetClientCallCallback);
                    } else {
                        mProtocol.mHandler.sendEmptyMessageDelayed(INIT_BT_EVENT, 500);
                    }
                } else {
                    mProtocol.HandleCanbusMessage(msg);
                }
            }
        }
    }

    /**
     * 实现按键功能，最终由Framework实现
     *
     * @param keyCode
     */
    public void PerformSWCKey(int keyCode) {
        //change keycode
        keyCode = changeKeyCode(keyCode);
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        McuManager.getsInstance().injectKeyEventTimeout(keyCode, 5);
    }

    /**
     * 实现按键功能，最终由Framework实现
     *
     * @param keyCode
     * @param keyStatus 0： 短按 1：长按
     */
    public void PerformSWCKey(int keyCode, int keyStatus) {
        //change keycode
        keyCode = changeKeyCode(keyCode);
        if (keyStatus == 0x01) {
            McuManager.getsInstance().injectKeyEventTimeout(keyCode, 550);
        } else {
            PerformSWCKey(keyCode);
        }
    }

    private SharedPreferencesUtil mSharedPreferencesUtil = null;

    public int changeKeyCode(int key) {
        if (mSharedPreferencesUtil == null) {
            mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
        }
        //没映射过的按键用其本身键值，映射过则用映射的键值 名字格式为key_map_键值
        key = (Integer) mSharedPreferencesUtil.get("key_map_" + key, key);
        if (key == K_ASSISTANT && HConfig.isOverseaVersion()) {//处理海外版本没有语音的情况
			if(mServiceContext!=null){
				boolean is_install_voicesystem =Utility.isAppInstalled(mServiceContext,"com.hcn.voicesystem");
				boolean is_install_txz =Utility.isAppInstalled(mServiceContext,"com.txznet.txz");
				boolean is_install_google = Utility.isAppInstalled(mServiceContext, "com.google.android.googlequicksearchbox");//google语音包名？？
				//如果安装了同行者 google语音，则触发语音按键
				if( is_install_voicesystem || is_install_txz || is_install_google){
					return key;
				}
				//如果没安装同行者，则触发mute 按键
				if (Integer.parseInt(Util.getProp("persist.sys.voice_assis", "0")) <= 0) {
					key = K_MUTE;
				}
			}
        }
        return key;
    }

    /**
     * 接收面板按键、方控、触摸按键，
     * 主要用于处理原车USB模式上下曲和播放暂停按键
     *
     * @param keyCode
     * @param keyStatus
     */
    public void OnKeyEvent(int keyCode, int keyStatus) {

    }

    // ***************************************************************************************
    //蓝牙相关
    public static class BTinfo {
        public static int state = 0;

        public static int time = 0;
        public static String mPhoneName = new String("");
        public static String mBTCALLNumber = new String("");
        public static String mBTCALLUser = new String("");

        public static int mTotleIndex = 0;
        public static int mCurrentIndex = 0;
        public static int mProgress = 0;
        public static int mCallSecond = 0;
        public static int mUpdateType = 0;
        // end
    }

    public static class BTinfo2 {
        public static final int CALL_STATE_FREE = 10;
        /**
         * 去电
         */
        public static final int CALL_STATE_DIALING = 11;
        /**
         * 通话中
         */
        public static final int CALL_STATE_INCALL = 12;
        /**
         * 来电
         */
        public static final int CALL_STATE_RINGING = 13;

        public static final int BT_SIGNAL_BATTERY = 0;
        public static final int BT_MIC = 1;
        public static final int BT_STATUS = 2;
        public static final int BT_CONNECT = 3;
        public static final int BT_INFO = 4;
        public static final int BT_PHONE_NAME = 5;
        public static final int BT_CALL_NUM_NAME = 6;

        public static final int BT_CONNECT_DISCONNECT = 0;
        public static final int BT_CONNECT_CONNECTING = 1;
        public static final int BT_CONNECT_DISCONNECTING = 2;
        public static final int BT_CONNECT_CONNECTED = 3;

        public static int bt_status = CALL_STATE_FREE;// 状态
        public static int bt_mic = 0;// mic状态
        public static int bt_audio = 1;// audio phone or BT
        public static int bt_battery = -1;// 电量
        public static int bt_signal = -1;// 信号
    }

    /**
     * 蓝牙信息回调接口，被动调用
     *
     * @param type 0x01:mic status 0x02:audio status 0x03:Connect status
     *             0x04:Call status 0x05:手机型号 0x06:号码和联系人姓名
     */
    public void BtInfo(int type) {

    }

    BluetoothCallback mBluetoothCallback = new BluetoothCallback() {
        @Override
        public void onBluetoothStateChanged(int state) {
            switch (state) {
                case BluetoothAdapter.STATE_ON:
                    break;
                case BluetoothAdapter.STATE_OFF:
                    break;
                default:
                    break;
            }
        }

        @Override
        public void onScanningStateChanged(boolean b) {

        }

        @Override
        public void onDeviceAdded(CachedBluetoothDevice device) {

        }

        @Override
        public void onDeviceDeleted(CachedBluetoothDevice device) {

        }

        @Override
        public void onDeviceBondStateChanged(CachedBluetoothDevice device, int state) {

        }

        @Override
        public void onConnectionStateChanged(CachedBluetoothDevice device, int state) {
            if (device != null) {
                switch (state) {
                    case BluetoothProfile.STATE_DISCONNECTED:
                        BTinfo.state = BTinfo2.BT_CONNECT_DISCONNECT;
                        BtInfo(BTinfo2.BT_CONNECT);
                        break;
                    case BluetoothProfile.STATE_CONNECTING:
                        break;
                    case BluetoothProfile.STATE_CONNECTED:
                        BTinfo.state = BTinfo2.BT_CONNECT_CONNECTED;
                        BTinfo.mPhoneName = device.getName();
                        BtInfo(BTinfo2.BT_CONNECT);
                        BtInfo(BTinfo2.BT_PHONE_NAME);
                        break;
                    case BluetoothProfile.STATE_DISCONNECTING:
                        break;
                    default:
                        break;
                }
            }
        }
    };
    HeadsetClientProfile.HeadsetClientCallCallback mHeadsetClientCallCallback = new HeadsetClientProfile.HeadsetClientCallCallback() {
        @Override
        public void onCallStateChanged(Intent intent) {
            BluetoothHeadsetClientCall call = intent.getParcelableExtra("android.bluetooth.headsetclient.extra.CALL");
            if (null == call) {
                return;
            }
            switch (call.getState()) {
                case CALL_STATE_ACTIVE:
                    if (BTinfo2.bt_status != BTinfo2.CALL_STATE_INCALL) {
                        BTinfo2.bt_status = BTinfo2.CALL_STATE_INCALL;
                        BTinfo.mBTCALLNumber = call.getNumber();
                        if (BTinfo.mBTCALLUser.length() <= 0) {
                            BTinfo.mBTCALLUser = getContactByNumber(BTinfo.mBTCALLNumber);
                        }
                        BtInfo(BTinfo2.BT_INFO);
                        BtInfo(BTinfo2.BT_CALL_NUM_NAME);
                    }
                    break;
                case CALL_STATE_HELD:
                    break;
                case CALL_STATE_DIALING:
                    if (BTinfo2.bt_status != BTinfo2.CALL_STATE_DIALING) {
                        BTinfo2.bt_status = BTinfo2.CALL_STATE_DIALING;
                        BTinfo.mBTCALLNumber = call.getNumber();
                        if (BTinfo.mBTCALLUser.length() <= 0) {
                            BTinfo.mBTCALLUser = getContactByNumber(BTinfo.mBTCALLNumber);
                        }
                        BtInfo(BTinfo2.BT_INFO);
                        BtInfo(BTinfo2.BT_CALL_NUM_NAME);
                    }
                    break;
                case CALL_STATE_ALERTING:
                    break;
                case CALL_STATE_INCOMING:
                    if (BTinfo2.bt_status != BTinfo2.CALL_STATE_RINGING) {
                        BTinfo2.bt_status = BTinfo2.CALL_STATE_RINGING;
                        BTinfo.mBTCALLNumber = call.getNumber();
                        if (BTinfo.mBTCALLUser.length() <= 0) {
                            BTinfo.mBTCALLUser = getContactByNumber(BTinfo.mBTCALLNumber);
                        }
                        BtInfo(BTinfo2.BT_INFO);
                        BtInfo(BTinfo2.BT_CALL_NUM_NAME);
                    }
                    break;
                case CALL_STATE_WAITING:
                    break;
                case CALL_STATE_HELD_BY_RESPONSE_AND_HOLD:
                    break;
                case CALL_STATE_TERMINATED:
                    BTinfo2.bt_status = BTinfo2.CALL_STATE_FREE;
                    BTinfo.mBTCALLNumber = "";
                    BTinfo.mBTCALLUser = "";
                    BtInfo(BTinfo2.BT_INFO);
                    break;
                default:
                    break;
            }
        }

        @Override
        public void onAudioStatusChanged(Intent intent) {
            int newState = intent.getIntExtra(BluetoothProfile.EXTRA_STATE,
                    BluetoothProfile.STATE_DISCONNECTED);
            if (newState == 0x02) {//STATE_AUDIO_CONNECTED
                BTinfo2.bt_audio = 0x01;//Car
            } else {
                BTinfo2.bt_audio = 0x00;//Phone
            }
            BtInfo(BTinfo2.BT_STATUS);
        }
    };

	 public void onConnectionStateChanged(BluetoothDevice device, int state) {
        if (device != null) {
            switch (state) {
                case BluetoothProfile.STATE_DISCONNECTED:
                    BTinfo.state = BTinfo2.BT_CONNECT_DISCONNECT;
                    BtInfo(BTinfo2.BT_CONNECT);
                    break;
                case BluetoothProfile.STATE_CONNECTING:
                    break;
                case BluetoothProfile.STATE_CONNECTED:
                    BTinfo.state = BTinfo2.BT_CONNECT_CONNECTED;
                    BTinfo.mPhoneName = device.getName();
                    BtInfo(BTinfo2.BT_CONNECT);
                    BtInfo(BTinfo2.BT_PHONE_NAME);
                    break;
                case BluetoothProfile.STATE_DISCONNECTING:
                    break;
                default:
                    break;
            }
        }
    }

    private String getContactByNumber(String number) {
        String contactName = "";
        int contactID = -1;
        String remoteAddr = "";
        String recordAddr = "";

        HeadsetClientProfile hfProfile = LocalBluetoothManager.getInstance(mServiceContext).getProfileManager().getHeadsetClientProfile();
        if (hfProfile == null) {
            return contactName;
        }

        List<BluetoothDevice> deviceList = hfProfile.getConnectedDevices();
        if (deviceList == null || deviceList.size() == 0) {
            return contactName;
        }
        remoteAddr = deviceList.get(0).getAddress();

        ContentResolver resolver = mServiceContext.getContentResolver();
        //query from BtContactsData table, to find number.
        Cursor cursor = resolver.query(BluetoothContactsData.CONTENT_URI,
                new String[]{BluetoothContactsData.CONTACTS_ID, BluetoothContactsData.DISPLAY_NAME},
                BluetoothContactsData.DATA1 + "=?",
                new String[]{number},
                null);

        if (cursor.moveToNext()) {
            contactName = cursor.getString(cursor.getColumnIndex(BluetoothContactsData.DISPLAY_NAME));
            contactID = cursor.getInt(cursor.getColumnIndex(BluetoothContactsData.CONTACTS_ID));
        }
        cursor.close();

        //check this contact whether is from this remote device(Phone)
        //query from BtContacts table, find this device addr whether is connected device addr?
        cursor = resolver.query(BluetoothContacts.CONTENT_URI,
                new String[]{BluetoothContacts.REMOTE_ADDR},
                BluetoothContacts.ID + "=?",
                new String[]{String.valueOf(contactID)},
                null);

        if (cursor.moveToNext()) {
            recordAddr = cursor.getString(cursor.getColumnIndex(BluetoothContacts.REMOTE_ADDR));
        }
        cursor.close();

        // if this contact is not from this device, not find contactName.
        if (!recordAddr.equals(remoteAddr)) {
            contactName = "";
        }

        return contactName;
    }

    // ***************************************************************************************
    SourceInfo.OnEventListener mSourceInfoListener = new SourceInfo.OnEventListener() {
        @Override
        public void onMusicEvent(MusicInfo musicInfo) {
            HandleMusicInfo(musicInfo);
        }

        @Override
        public void onSourceChanged(String packageName) {
            HandleSourceInfo(packageName);
        }
    };

    /**
     * 媒体信息回调接口，被动调用 信息存放在MediaInfo
     */
    public abstract void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
                                      int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
                                      String mTitle, String mAlbum, String mArtist, String mDisplayname,
                                      int mHour, int mMinute, int mSecond);
    // 媒体信息
    public static class MediaInfo {
        public static int MediaInfo_CurDuration = 0;
        public static int MediaInfo_AudioSessionId = 0;
        public static int MediaInfo_PlayState = 0; //0 暂停   1 播放   2 stop
        public static int MediaInfo_CurPlayMode = 1;  //0
        public static int MediaInfo_TotalNum = 0;
        public static int MediaInfo_CurPos = 0;
        public static int MediaInfo_IsUsbMedia = 0;
		/**
		 * 0 USB
		 * 1 SD卡 SD2
		 * 2 本地
		 */
		public static int MediaInfo_MediaType = 0;

        public static int mCurrentIndex = 0;
        public static int mProgress = 0;
        public static int mHour = 0;
        public static int mMinute = 0;
        public static int mSecond = 0;
        public static int mUpdateType = 0;

        public static void Clear() {
            MediaInfo_CurDuration = 0;
            MediaInfo_AudioSessionId = 0;
            MediaInfo_PlayState = 0;
            MediaInfo_CurPlayMode = 1;
            MediaInfo_TotalNum = 0;
            MediaInfo_CurPos = 0;
            MediaInfo_IsUsbMedia = 0;
            mCurrentIndex = 0;
            MediaInfo_mDisplayname = ID3_UNKNOWN;
            MediaInfo_mTitle = ID3_UNKNOWN;
            MediaInfo_mArts = ID3_UNKNOWN;
            MediaInfo_mAlbum = ID3_UNKNOWN;
            MediaInfo_mFilePath = "";
        }

        public static String MediaInfo_mDisplayname = ID3_UNKNOWN;
        public static String MediaInfo_mTitle = ID3_UNKNOWN;
        public static String MediaInfo_mArts = ID3_UNKNOWN;
        public static String MediaInfo_mAlbum = ID3_UNKNOWN;
        public static String MediaInfo_mFilePath = "";
    }

    public void HandleMusicInfo(MusicInfo info) {
        boolean bNeedUpdate = false;
        if (info.className != null) {
            if (mCurMode != AppMode.MUSIC && info.className.equals("com.hcn.MediaActivity.MusicPlayerUiActivity")) {
                mCurMode = AppMode.MUSIC;
                ModeChangCallBack(mCurMode, info.className);
            } else if (mCurMode != AppMode.VIDEO && info.className.equals("com.hcn.MediaActivity.VideoPlayerUiActivity")) {
                mCurMode = AppMode.VIDEO;
				ModeChangCallBack(mCurMode, info.className);
			} else if (mCurMode != AppMode.YOUTUBE && info.className.equals("com.google.android.youtube")){
				mCurMode = AppMode.YOUTUBE;
				ModeChangCallBack(mCurMode, info.className);
			}
		}
		if (info != null && info.fileName != null && info.fileName.length() > 0) {
			int newUsbMedia = info.fileName.contains("udisk") ? 1 : 0;
			if (MediaInfo.MediaInfo_IsUsbMedia != newUsbMedia) {
				MediaInfo.MediaInfo_IsUsbMedia = newUsbMedia;
			}
			if(info.fileName.contains(PATH_USB_PREFIX)) {
				MediaInfo.MediaInfo_MediaType = 0;
			}else if(info.fileName.contains(PATH_FLASH)) {
				MediaInfo.MediaInfo_MediaType = 2;
			}else {
				MediaInfo.MediaInfo_MediaType = 1;
			}

            int newDuration = (int) (info.duration * 0.001);
            if (MediaInfo.MediaInfo_CurDuration != newDuration) {
                bNeedUpdate = true;
                MediaInfo.MediaInfo_CurDuration = newDuration;
            }

            int newPosition = (int) (info.position * 0.001);
            if (MediaInfo.MediaInfo_CurPos != newPosition) {
                bNeedUpdate = true;
                MediaInfo.MediaInfo_CurPos = newPosition;

                MediaInfo.mHour = MediaInfo.MediaInfo_CurPos / 3600;
                MediaInfo.mMinute = (MediaInfo.MediaInfo_CurPos % 3600) / 60;
                MediaInfo.mSecond = MediaInfo.MediaInfo_CurPos % 60;

                if (MediaInfo.MediaInfo_CurDuration != 0) {
                    MediaInfo.mProgress = (int) (MediaInfo.MediaInfo_CurPos * 100.0f / MediaInfo.MediaInfo_CurDuration);
                } else {
                    MediaInfo.mProgress = (byte) 0;
                }

                if (MediaInfo.mProgress == 0) {
                    MediaInfo.mProgress = 1;
                }
            }

            int newState = -1;
            if ("paused".equals(info.state)) {
                newState = 0;
            } else if ("start".equals(info.state)) {
                newState = 1;
            } else if ("stopped".equals(info.state)) {
                newState = 2;
            }
            if (MediaInfo.MediaInfo_PlayState != newState) {
                bNeedUpdate = true;
                MediaInfo.MediaInfo_PlayState = newState;
            }

            if (!MediaInfo.MediaInfo_mFilePath.equals(info.fileName)) {
                bNeedUpdate = true;
                MediaMetadataRetriever mediaMetadataRetriever = new MediaMetadataRetriever();
                try {
                    MediaInfo.MediaInfo_mFilePath = info.fileName;
                    int pos = info.fileName.lastIndexOf('/');
                    if (pos != -1) {
                        MediaInfo.MediaInfo_mDisplayname = info.fileName.substring(pos + 1);
                    } else {
                        MediaInfo.MediaInfo_mDisplayname = ID3_UNKNOWN;
                    }

                    mediaMetadataRetriever.setDataSource(info.fileName);
                    MediaInfo.MediaInfo_mTitle = mediaMetadataRetriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE);
                    if (MediaInfo.MediaInfo_mTitle == null) {
                        MediaInfo.MediaInfo_mTitle = MediaInfo.MediaInfo_mDisplayname;
                    }
                    MediaInfo.MediaInfo_mAlbum = mediaMetadataRetriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM);
                    if (MediaInfo.MediaInfo_mAlbum == null) {
                        MediaInfo.MediaInfo_mAlbum = ID3_UNKNOWN;
                    }
                    MediaInfo.MediaInfo_mArts = mediaMetadataRetriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST);
                    if (MediaInfo.MediaInfo_mArts == null) {
                        MediaInfo.MediaInfo_mArts = ID3_UNKNOWN;
                    }
                    //String mime = mediaMetadataRetriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_MIMETYPE);
                    //String duration = mediaMetadataRetriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
                    //String bitrate = mediaMetadataRetriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE);
                    //String date = mediaMetadataRetriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DATE);
                } catch (IllegalArgumentException e) {
                    Log.e(TAG, "BaseDecorder IllegalArgumentException");
                    bNeedUpdate = true;
                    MediaInfo.MediaInfo_mDisplayname = ID3_UNKNOWN;
                    MediaInfo.MediaInfo_mTitle = ID3_UNKNOWN;
                    MediaInfo.MediaInfo_mArts = ID3_UNKNOWN;
                    MediaInfo.MediaInfo_mAlbum = ID3_UNKNOWN;
                } catch (StringIndexOutOfBoundsException e) {
                    Log.e(TAG, "BaseDecorder StringIndexOutOfBoundsException");
                    bNeedUpdate = true;
                    MediaInfo.MediaInfo_mDisplayname = ID3_UNKNOWN;
                    MediaInfo.MediaInfo_mTitle = ID3_UNKNOWN;
                    MediaInfo.MediaInfo_mArts = ID3_UNKNOWN;
                    MediaInfo.MediaInfo_mAlbum = ID3_UNKNOWN;
                } catch (RuntimeException e) {
                    Log.e(TAG, "BaseDecorder RuntimeException");
                    bNeedUpdate = true;
                    MediaInfo.MediaInfo_mDisplayname = ID3_UNKNOWN;
                    MediaInfo.MediaInfo_mTitle = ID3_UNKNOWN;
                    MediaInfo.MediaInfo_mArts = ID3_UNKNOWN;
                    MediaInfo.MediaInfo_mAlbum = ID3_UNKNOWN;
                } finally {
                    if (null != mediaMetadataRetriever) {
                        mediaMetadataRetriever.release();
                    }
                }
            }
			if(mCurMode == AppMode.YOUTUBE){
				return;
			}
            if (bNeedUpdate) {
                USBMusicInfo(0x00, MediaInfo.MediaInfo_IsUsbMedia, MediaInfo.MediaInfo_PlayState,
                        MediaInfo.MediaInfo_CurPlayMode, MediaInfo.MediaInfo_TotalNum, MediaInfo.mCurrentIndex,
                        MediaInfo.mProgress, MediaInfo.MediaInfo_mTitle, MediaInfo.MediaInfo_mAlbum, MediaInfo.MediaInfo_mArts,
                        MediaInfo.MediaInfo_mDisplayname, MediaInfo.mHour, MediaInfo.mMinute, MediaInfo.mSecond);
            }
        }
    }

    public void HandleSourceInfo(String packageName) {
        if (null == packageName) {
            return;
        }
        if (mCurMode == AppMode.MUSIC || mCurMode == AppMode.VIDEO) {
            MediaInfo.Clear();
            USBMusicInfo(0x00, MediaInfo.MediaInfo_IsUsbMedia, MediaInfo.MediaInfo_PlayState,
                    MediaInfo.MediaInfo_CurPlayMode, MediaInfo.MediaInfo_TotalNum, MediaInfo.mCurrentIndex,
                    MediaInfo.mProgress, MediaInfo.MediaInfo_mTitle, MediaInfo.MediaInfo_mAlbum, MediaInfo.MediaInfo_mArts,
                    MediaInfo.MediaInfo_mDisplayname, MediaInfo.mHour, MediaInfo.mMinute, MediaInfo.mSecond);
        }
        if (packageName.equals("com.autochips.bluetooth")) {//A2dp
			if( Util.getTopActivityName(CanApp.GetInstance().getApplicationContext()).contains("zlink") ) {
				mCurMode = AppMode.ZLINK;
			}else {
				mCurMode = AppMode.BTA2DP;
			}
		} else if (packageName.equals("com.auto.hcamera")
		|| packageName.equals("com.hcn.audioinputsource")) {//Aux
			mCurMode = AppMode.AUX;
		} else if (packageName.equals("com.hcn.autoradio")) {//Radio
			mCurMode = AppMode.TUNER;
		} else if (packageName.equals("com.hcn.AutoMediaPlayer")) {

		} else if (packageName.equals("com.google.android.youtube")){
			mCurMode = AppMode.YOUTUBE;
		} else if (packageName.equals("com.zjinnova.zlink")) {
			mCurMode = AppMode.ZLINK;
		}
		else {
			mCurMode = AppMode.ARM;
		}
		ModeChangCallBack(mCurMode, packageName);
	}

    // ***************************************************************************************

    /**
     * 收音信息回调接口，被动调用
     *
     * @return
     */
    public abstract boolean RadioInfo();

    public static class RadioInfoData {
        public static int RadioInfo_Freq; //
        public static int RadioInfo_band; // FM1,2,3 AM1
        public static int RadioInfo_FreqNum;//0 no preset   1-18 preset
        public static int RadioInfo_Stereo;
        public static int RadioInfo_Scan;

        public static void Clear() {
            RadioInfo_Freq = 875;
            RadioInfo_band = 0;
            RadioInfo_FreqNum = 0;
            RadioInfo_Stereo = 0;
            RadioInfo_Scan = 0;
        }
    }

    RadioPlayer.OnEventListener mRadioListener = new RadioPlayer.OnEventListener() {

        @Override
        public void onEvent(int i, RadioInfo radioInfo) {
            RadioInfoData.RadioInfo_Scan = radioInfo.mScanType;
            RadioInfoData.RadioInfo_FreqNum = radioInfo.mIndexof + 1;
            if ("FM-1".equals(radioInfo.mUiBand)) {
                RadioInfoData.RadioInfo_Freq = (int) (radioInfo.mFreq * 0.1f);
                RadioInfoData.RadioInfo_band = 0;
            } else if ("FM-2".equals(radioInfo.mUiBand)) {
                RadioInfoData.RadioInfo_Freq = (int) (radioInfo.mFreq * 0.1f);
                RadioInfoData.RadioInfo_band = 1;
            } else if ("FM-3".equals(radioInfo.mUiBand)) {
                RadioInfoData.RadioInfo_Freq = (int) (radioInfo.mFreq * 0.1f);
                RadioInfoData.RadioInfo_band = 2;
            } else if ("AM-1".equals(radioInfo.mUiBand)) {
                RadioInfoData.RadioInfo_Freq = radioInfo.mFreq;
                RadioInfoData.RadioInfo_band = 3;
            }
            if (radioInfo.mIsStereo) {
                RadioInfoData.RadioInfo_Stereo = 1;
            } else {
                RadioInfoData.RadioInfo_Stereo = 0;
            }
            RadioInfo();
        }

        @Override
        public void onEvent(int i, String s) {

        }
    };
    // ***************************************************************************************
    //

    /**
     * 时间信息回调接口，被动调用，每秒回调一次，不需要秒可以判minute是否变化
     */
    public void TimeChangCallBack() {

    }

    // ***************************************************************************************
    //

	public interface AppMode {
		short TUNER = 0x01;
		short MUSIC = 0x02;
		short VIDEO = 0x03;
		short DVD = 0x04;
		short TV = 0x05;
		short NAVI = 0x06;
		short IPOD = 0x07;
		short AUX = 0x08;
		short FRONT_AUX = 0x09;
		short BTA2DP = 0x0A;
		short BTHFP = 0x0B;
		short BACKCAR = 0x0C;
		short ARM = 0x0D;
		short YOUTUBE = 0x0E;
		short ZLINK = 0x0F;
	}

    /**
     * 模式信息回调接口，被动调用
     *
     * @param curMode
     * @param packageName
     */
    public void ModeChangCallBack(int curMode, String packageName) {

    }

    // ***************************************************************************************

    /**
     * 倒车状态回调接口
     *
     * @param status
     */
    public void onReverseStatus(boolean status) {
        if (status) {
            int radar_flag = Settings.System.getInt(CanApp.GetInstance()
                    .getContentResolver(), CanDataBaseDecorder.HIDE_RADAR_NAME_FLAG, CanDataBaseDecorder.default_radar_disp_value);
            if (radar_flag != 0 && mRadarVedioView != null) {
                mRadarVedioView.SetRadarDisplay(2, true);
            }
        }

        if (status == true) {
            beforeBack();
            if (mbackCarStatus == STOP) {
                mbackCarStatus = START;
                mFirstIntoRadar = true;
            }
            showRadarPage(1);
        } else {
            afterBack();
            mbackCarStatus = STOP;
            if (m360VideoStatus != 0x01) {
                showRadarPage(0);
            }
            //8257 带360 的每次退出倒车清掉轨迹
            if (SystemInfo.getInstance().hasAVM()) {
                Utility.setSystemProperty(HCNConstants.DYNAMIC_LINE_ANGLE, "0");
            }
        }
    }

    /**
     * 倒车前的接口，不可以做耗时操作
     */
    public void beforeBack() {

    }

    /**
     * 倒车后的接口，不可以做耗时操作
     */
    public void afterBack() {

    }

    // ***************************************************************************************
    String mAuxClass = "com.auto.hcamera.VideoInActivity";

    /**
     * 右视接口
     *
     * @return
     */
    public boolean getRightVideoStatus() {
        String className = getTopActivityClassName();
        if (className != null && className.equals(mAuxClass)) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * true 进入右视  false 退出右视
     *
     * @param status
     */
    public void handleRightVideo(boolean status) {

        if(Util.isCloseRightVideo()){
            return;
        }

        String className = getTopActivityClassName();
        if (status) {
            if (mbackCarStatus != START && className != null && !className.equals(mAuxClass)) {
                Intent intent = new Intent(Intent.ACTION_MAIN);
                intent.addCategory(Intent.CATEGORY_LAUNCHER);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                ComponentName cn = new ComponentName("com.auto.hcamera", mAuxClass);
                intent.setComponent(cn);
                intent.putExtra("VIDEO_TYPE", 2);
                mServiceContext.startActivity(intent);
            }
        } else {
            if (mbackCarStatus != START && className != null && className.equals(mAuxClass)) {
                PerformSWCKey(K_BACK);
            }
        }
    }

    /*
     * For overseas customer Dual
     */
    public void handleDualAuxinVideo(boolean status, int videoType) {
        String className = getTopActivityClassName();
        if (status) {
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_LAUNCHER);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ComponentName cn = new ComponentName("com.auto.hcamera", "com.auto.hcamera.DualVideoInActivity");
            intent.setComponent(cn);
            intent.putExtra("VIDEO_TYPE", videoType);
            mServiceContext.startActivity(intent);
        } else {
            if (mbackCarStatus != START && className != null && className.equals("com.auto.hcamera.DualVideoInActivity")) {
                PerformSWCKey(K_BACK);
            }
        }
    }

    // ***************************************************************************************
    private int m360VideoStatus = 0;

    public int get360VideoStatus() {
        return m360VideoStatus;
    }

    /**
     * true 进入全景倒车通道  false 退出全景
     *
     * @param status
     */
    long time_counter_one;
    long time_counter_two;
    long index;

    public void handle360Video(boolean status) {
	    String className = getTopActivityClassName();

	    try {
		    Thread.sleep(200);
	    } catch (InterruptedException e) {
		    // TODO Auto-generated catch block
		    e.printStackTrace();
	    }
	    if (status) {
		    if (index % 2 == 0) {
			    time_counter_one = System.currentTimeMillis();
		    } else {
			    time_counter_two = System.currentTimeMillis();
		    }
		    index++;
		    Log.i(TAG, "ctrl_360 time ? " + (time_counter_two - time_counter_one));
		    Log.i("lhr", "ctrl_360 time ? " + (Math.abs(time_counter_two - time_counter_one)));
		    if (Math.abs(time_counter_two - time_counter_one) < 1500) {
			    return;
		    }

		    if (mbackCarStatus != START && className != null && !className.equals(mAuxClass)) {
			    mCarStatus.setReversing(0x04);
			    m360VideoStatus = 0x01;
			    Intent intent = new Intent(Intent.ACTION_MAIN);
			    intent.addCategory(Intent.CATEGORY_LAUNCHER);
			    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
					    | Intent.FLAG_ACTIVITY_CLEAR_TOP
					    | Intent.FLAG_ACTIVITY_SINGLE_TOP);
			    ComponentName cn = new ComponentName("com.auto.hcamera", mAuxClass);
			    intent.setComponent(cn);
			    intent.putExtra("VIDEO_TYPE", 3);
			    mServiceContext.startActivity(intent);
			    showRadarPage(1);
		    }
	    } else {
		    if (className != null && className.equals(mAuxClass)) {
			    mCarStatus.setReversing(0x00);
			    m360VideoStatus = 0x00;
			    showRadarPage(0);
			    for (int i = 0; i < 20; i++) {
				    try {
					    //	Log.i(TAG,"ctrl_360 reversing flag is  "+mCarStatus.getReversing());
					    Thread.sleep(50);
					    if (mCarStatus.getReversing() == 0) {
						    break;
					    }
				    } catch (InterruptedException e) {
					    e.printStackTrace();
				    }
			    }
//                try {
//                    Thread.sleep(1000);
//                } catch (InterruptedException e) {
//                    e.printStackTrace();
//                }
			    Log.i(TAG, "ctrl_360  key back exit camera");
			    PerformSWCKey(K_BACK);
		    }
	    }
    }
    // ***************************************************************************************
    public void HandleVolumeinfo() {
        AudioManager mAudioManager = (AudioManager) mServiceContext.getSystemService(Context.AUDIO_SERVICE);
        int mVolume = mAudioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
        boolean isMute = mAudioManager.isStreamMute(AudioManager.STREAM_MUSIC);

        if (mVol != mVolume || mIsMute != isMute) {
            mVol = mVolume;
            mIsMute = isMute;
            VolumeInfoChangCallBack(isMute, mVolume);
        }
    }

    /**
     * 音量回调接口
     *
     * @param isMute 是否静音
     * @param vol    当前音量值
     */
    public abstract void VolumeInfoChangCallBack(boolean isMute, int vol);
    // ***************************************************************************************

    /**
     * EQ信息变化时回调
     */
    public abstract void eqBalanceInfoChang();

    /**
     * 导航信息变化
     */
    public void NaviInfoChange(Intent intent) {

    }
    // ***************************************************************************************

    /**
     * ACC状态
     *
     * @param AccOn 0x01：ACC ON 0x00：ACC OFF
     */
    public void AccOffOnStatus(int AccOn) {
        if (AccOn == 0x01) {// Acc On更新声音状态
            ConnectCanBox(true);
            HandleVolumeinfo();
        } else {
            ConnectCanBox(false);
            if (m360VideoStatus == 0x01) {
                handle360Video(false);
            }
        }
    }

    // ***************************************************************************************

    /**
     * 0 :voice app dismiss
     * 1 :voice app show
     *
     * @param voiceStatus
     */
    public void voiceStatus(int voiceStatus) {

    }

    /**
     *
     */
    public void voiceCtrl(int voice_key) {

    }

    /**
     * 获取用户设置的系统时间
     * @param time
     */
    public void timeSet(Time time){

    }

	/**
	 * 获取按键事件状态
	 * @param keyEvent
	 */
	public void getKeyEvent(KeyEvent keyEvent){

	}


	/**
	 * 处理PWM亮度的方法 亮度值范围（0-100）
	 *
	 * @param value
	 */
	public void handleCanIlluminPWM(int value) {
		if (CanApp.GetInstance().getCarCompany() != XP) {
			return;
		}
		mCarStatus.setDashboardBrightness(value);
	}

    // ***************************************************************************************

    /**
     * 设置菜单按钮数据,返回图片和文字资源数组 不使用CanMenuFragment返回null
     *
     * @return
     */
    public int[][] getMainMenuItemData() {
        return null;
    }

    public static final String VOICE_WINDOW_DISMISS = "com.txznet.txz.record.dismiss";
    public static final String VOICE_WINDOW_SHOW = "com.txznet.txz.record.show";

    private class DataReceiver extends BroadcastReceiver {

        @Override
        public void onReceive(Context context, Intent intent) {
            // TODO Auto-generated method stub
            String action = intent.getAction();
            if (action.equals(TEST_AUX_KEY)) {
                int extra = intent.getIntExtra(TEST_AUX_EXTRA, AudioManager.STREAM_MUSIC);
                //music 3 .notification 5
                Log.i(TAG, "get the extra is " + extra);
                stopAuxAudio();
                requestAuxAudio(extra);
            }
            if (action.equals(ACTION_UPDATE_BALANCEINFO)) {
                //eqBalanceInfoChang();
            } else if (action.equals(ACTION_OTHER_CALLBACK)) {
                MediaInfo.mCurrentIndex = intent.getIntExtra("CurrentIndex", 0) + 1;
                MediaInfo.MediaInfo_TotalNum = intent.getIntExtra("TotleNum", 0);
            } else if (action.equals(VOLUME_CHANGED_ACTION) || action.equals(STREAM_MUTE_CHANGED_ACTION)) {
                if (AudioManager.STREAM_MUSIC == intent.getIntExtra(EXTRA_VOLUME_STREAM_TYPE, -1)) {
                    HandleVolumeinfo();
                }
            }
//			else if (action.equals(AutoBroadcastEvent.ACTION_KEY_EVENT)) {
//				// 系统按键广播
//				Bundle keyInfo = intent.getBundleExtra(AutoBroadcastEvent.KEY_INFO);
//				int keyCode = keyInfo.getInt(AutoBroadcastEvent.KEY_CODE);
//				int keyStatus = keyInfo.getInt(AutoBroadcastEvent.KEY_STATUS);
//				OnKeyEvent(keyCode, keyStatus);
//			}
            else if (action.equals(ACTION_MIC_STATUS_UPDATE)) {
                int data = intent.getIntExtra(EXTRA_MIC_STATUS, 0);
                BTinfo2.bt_mic = data;// 0 unmute //1 mute
                BtInfo(BTinfo2.BT_MIC);
            } else if (action.equals(ACTION_AUTO_MAP_NAV_INFO)) {
                NaviInfoChange(intent);
            } else if (action.equals(ACTION_START_AIR_CONDITION)) {
                CanApp.GetInstance().getCanService().getBaseDecorder().dealAirSet();
            }else if(HCNConstants.ACTION_START_CAMERA.equals(action)){
                CanApp.GetInstance().getCanService().getBaseDecorder().deal360();
            } else if (intent.getAction().equals(Intent.ACTION_LOCALE_CHANGED)) {
                int id = languageCH;
                String language = Locale.getDefault().getLanguage();
                String country = Locale.getDefault().getCountry();
                if (language.compareTo("zh") == 0) {
                    if (country.compareTo("TW") == 0) {
                        id = languageTW;
                    } else {
                        id = languageCH;
                    }
                } else {
                    id = languageEn;
                }
                if ((CanApp.GetInstance().getActivity() != null)) {
                    CanApp.GetInstance().getActivity().finish();
                }
                languageChang(id);
            } else if (intent.getAction().equals(ACTION_REVSTATUS)) {
                boolean bRevstatus = intent.getBooleanExtra(EXTRA_REVSTATUS, false);
                onReverseStatus(bRevstatus);
                if (bRevstatus) {
                    Util.hideAirCtrlWin();
                } else {
                    Util.showAirCtrlFloatWin();
                }
            } else if (intent.getAction().equals(ACTION_ACC)) {
                boolean accstatus = intent.getBooleanExtra(EXTRA_ACC, true);
            } else if (intent.getAction().equals(Intent.ACTION_SCREEN_ON)) {
                AccOffOnStatus(0x01);
                //show air ctrl window ?
                Util.showAirCtrlFloatWin();
				Utility.setSystemProperty(HCNConstants.DYNAMIC_LINE_ANGLE, "0");
				Util.setProperties();
            } else if (intent.getAction().equals(Intent.ACTION_SCREEN_OFF)) {
                AccOffOnStatus(0x00);
                Util.hideAirCtrlWin();
            } else if (intent.getAction().equals(VOICE_WINDOW_SHOW)) {
                voiceStatus(1);
            } else if (intent.getAction().equals(VOICE_WINDOW_DISMISS)) {
                voiceStatus(0);
            } else if (intent.getAction().equals(ACTION_SPEECH_CONTROL_AIR)) {
                int ctrl_key = intent.getIntExtra(AIR_INT_EXTRA, -1);
                Log.i(TAG, "voice key " + ctrl_key);
                voiceCtrl(ctrl_key);
			} else if (intent.getAction().equals(ACTION_CONNECTION_STATE_CHANGED)) {
				BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
				int state = intent.getIntExtra(BluetoothProfile.EXTRA_STATE,
						BluetoothProfile.STATE_DISCONNECTED);
				onConnectionStateChanged(device, state);
            } else if(intent.getAction().equals(Intent.ACTION_TIME_CHANGED)){
                Time time = new Time();
                time.setToNow();
                timeSet(time);
			} else if(intent.getAction().equals(ACTION_SILENCE_BUTTON)){
				KeyEvent keyEvent = intent.getParcelableExtra(Intent.EXTRA_KEY_EVENT);
				getKeyEvent(keyEvent);
			} else if(intent.getAction().equals(ACTION_3D_DRIVING_HIDE)) {
				if(mDoorView != null){
					if(mDoorView.isOpenDoor()) {
						mDoorView.RefreshWithoutTimeout();
					}
				}
				Settings.System.putInt(mServiceContext.getContentResolver(), DRIVING_APP_STATUS, 0);
			} else if(intent.getAction().equals(ACTION_3D_DRIVING_SHOW)) {
				if(mDoorView != null){
					mDoorView.HideMsg();
				}
				Settings.System.putInt(mServiceContext.getContentResolver(), DRIVING_APP_STATUS, 1);
			}
		}
	}

    public synchronized void showRadarPage(int indexshow) {
        if (SystemInfo.getInstance().hasAVM()) {
            return;
        }
        if (indexshow == 1) {
            if (mRadarVedioView != null) {
                mRadarVedioView.setIsSetVedio(false);
                if (Settings.System.getInt(CanApp.GetInstance()
                        .getContentResolver(), WHJ_PANORAMIC_VIEW, CanDataBaseDecorder.default_radar_panoram_value) == 1) {
                    mRadarVedioView.HideMsg();
                } else {
                    mRadarVedioView.RefreshWithoutTimeout();
                    mRadarVedioView.RefreshDelayUpdata(1000);
                    mRadarVedioView.RefreshDelayUpdata(1500);
                }
            }
        } else {
            if (mRadarVedioView != null) {
                mRadarVedioView.setIsSetVedio(false);
                mRadarVedioView.HideMsg();
                mRadarVedioView.clearData();
            }
        }
    }

    boolean airSetShow = false;

    public boolean getAirSetShow() {
        return airSetShow;
    }

    public void setAirSetShow(boolean airSetShow) {
        this.airSetShow = airSetShow;
    }


    /**
     * 如果有差异，则需子类复写实现跳转
     */
    public void dealAirSet() {
        airHandler.sendEmptyMessage(TOAST_AIR_ERR);
    }
    /**
     * 如果有差异，则需子类复写实现跳转
     */
    public void deal360() {
        airHandler.sendEmptyMessage(TOAST_CAM_ERR);
    }
    private static final int TOAST_AIR_ERR = 1;
    private static final int TOAST_CAM_ERR=2;
    Handler airHandler = new Handler() {
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case TOAST_AIR_ERR:
                    Toast.makeText(mServiceContext, getStr(R.string.air_conditioning_not_support), Toast.LENGTH_SHORT).show();
                    break;
                case TOAST_CAM_ERR:
                    Toast.makeText(mServiceContext, getStr(R.string.camera_not_support), Toast.LENGTH_SHORT).show();
                    break;
            }
        }
    };

    public static boolean isAppTopRunning(String packageName) {
        boolean isAppTopRunning = false;
        ActivityManager am = (ActivityManager) CanApp.GetInstance().getCanService().getApplicationContext()
                .getSystemService(Context.ACTIVITY_SERVICE);
        List<RunningTaskInfo> list = am.getRunningTasks(1);
        for (RunningTaskInfo info : list) {
            if (null != info && null != info.topActivity) {
                if (info.topActivity.getPackageName().equals(packageName)) {
                    isAppTopRunning = true;
                    // find it, break
                    break;
                }
            }
        }
        return isAppTopRunning;
    }

    //add lhr

    /**
     * 子类需实现具体功能
     *
     * @return
     */
    public ArrayList<IMenuItem> getMenuItemList() {
        return null;
    }

	/**
	 * 设置子项目自定义事件
	 * @param iSettingItem
	 */
	public void callBackSetCustomize(ISettingItem iSettingItem) {

	}
	/**
	 * 子类需实现具体功能
	 *
	 * @param iSettingItem
	 * @param which
	 */
	public void callBackSetClick(ISettingItem iSettingItem, int which) {

    }

    public void callBackSetClickRight(ISettingItem iSettingItem) {

    }

    public void callBackSetClickLeft(ISettingItem iSettingItem) {

    }

    /**
     * 子类需实现具体功能
     *
     * @return
     */
    public IAir getAirBean() {
        return null;
    }

    /**
     * 子类需实现具体功能
     *
     * @return
     */
    public IAir getAirBean_rear() {
        return null;
    }

    /**
     * 子类需实现具体功能
     *
     * @param v
     */
    public void airCallBackInitView(View v) {

    }

    /**
     * 手动空调初始化界面
     */
    public void callBackAirInit(IAirSetInterface isAirSetInterface) {

    }

    /**
     * 手动空调update界面
     */
    public void callBackAirUpdate(IAirSetInterface isAirSetInterface) {

    }

    /**
     * 子类需实现具体功能
     *
     * @param v
     */
    public void callBackOnClick(View v) {

    }

    /**
     * 子类需实现具体功能
     *
     * @param v
     */
    public void callBackOnCDClick(View v) {

    }

    /**
     * 子类需实现具体功能
     *
     * @param v
     */
    public void callBackOnUSBTouch(View v, MotionEvent event) {

    }

    /**
     * 子类需实现具体功能
     *
     * @param v
     */
    public void callBackOnOILClick(View v) {

    }

    /**
     * 子类需实现具体功能
     *
     * @param v
     */
    public void callBackOnOILTouch(View v, MotionEvent event) {

    }

    /**
     * 子类需实现具体功能
     *
     * @param v
     */
    public void callBackOnUSBClick(View v) {

    }

    /**
     * 子类需实现具体功能
     *
     * @param v
     */
    public void callBackOnCDTouch(View v, MotionEvent event) {

    }

    /**
     * 子类需实现具体功能
     *
     * @param v
     */
    public void callBackOndisplayClick(View v) {

    }

    /**
     * 子类需实现具体功能
     *
     * @param v
     */
    public void callBackOndisplayTouch(View v, MotionEvent event) {

    }
  /**
   * 子类需实现具体功能
   *
   * @param v
   */
  public void callBackOnAirSetChairTouch(View v, MotionEvent event) {

  }

    /**
     * 子类需实现具体功能
     *
     * @return
     */
    public CD_Data getCdData() {
        return null;
    }

    /**
     * 子类需实现具体功能
     *
     * @return
     */
    public USB_Data getUsbData() {
        return null;
    }

    /**
     * 子类需实现具体功能
     *
     * @return
     */
    public OIL_Data getOilData() {
        return null;
    }

    /**
     * 子类需实现具体功能
     *
     * @return
     */
    public RadioData getRadioData() {
        return null;
    }

    /**
     * 子类需实现具体功能
     *
     * @return
     */
    public Display_Data getDisplayData() {
        return null;
    }

    /**
     * 子类需实现具体功能
     *
     * @param v
     */
    public void callBackOnRadioClick(View v) {

    }

	/**
	 * fragment 隐藏时回调
	 *子类需实现具体功能
	 *
	 */
	public void onHideCallBack(){}


    /**
     * 子类需实现具体功能
     *
     * @param v
     */
    public void callBackOnRadioLongClick(View v) {

    }

    /**
     * 子类需实现具体功能
     *
     * @param v
     */
    public void callBackOnRadioTouch(View v, MotionEvent event) {

    }

    /**
     * 获取虚拟按键数据
     * 子类需实现具体功能
     */
    public VirtualButtonData getVirtualButtonData() {
        return null;
    }

	/**
	 * 获取空调自检功能数据
	 */
	public SelfTestData getAirSelfTest() {
		return null;
	}

	/**
	 * 回调虚拟按键Touch事件
	 */
	public void onTouchVirtualButton(View v, MotionEvent event) {

    }

    /**
     * 需要回调Sync界面的事件处理要重写
     *
     * @param v
     * @param event
     */
    public void onTouchSyncEvent(View v, MotionEvent event) {

    }

	/**
	 * 充电界面点击事件回调 子类要重写该方法
	 */
	public void onChargeFragmentClickListen(){

	}

    /**
     * 需要回调Sync列表选项点击事件要重写
     */
    public void onClickSyncItem(int position) {

    }

    /**
     * 需要返回Sync数据的decoder要重写
     *
     * @return
     */
    public SyncData getSyncData() {
        return null;
    }

    /**
     * SYNC界面进入退出时回调
     */
    public void onSyncFragmentIn() {

    }

    public void onSyncFragmentOut() {

    }

    /**
     * 子类需实现具体功能
     *
     * @return
     */
    public boolean callBackOnTouch(View v, MotionEvent event) {
        // TODO Auto-generated method stub
        return false;
    }

    /**
     * 子类需实现具体功能
     *
     * @return
     */
    public CanAirWindowDisp getAirWindow() {
        return null;
    }

    /**
     * 子类需实现具体功能
     *
     * @return
     */
    public CanAirWindowDisp getAirWindow_rear() {
        return null;
    }

    /**
     * 重复则不添加。不存在才添加到列表。
     * 父类已经实现功能，如需拓展则通过子类实现
     */
    public ArrayList<ISettingItem> addToSettingItem(ArrayList<ISettingItem> itemList, ISettingItem settingItem) {
        //如果item 属性是不可见。则不添加到二级列表
        if (settingItem.getVisible() == false) {
            return itemList;
        }
        if (itemList.size() == 0) {
            itemList.add(settingItem);
            return itemList;
        }
        if (settingItem.getItemTitleRid() == 0) {
            for (int i = 0; i < itemList.size(); i++) {
                if (itemList.get(i).getItemTitle().equals(settingItem.getItemTitle())) {
                    //Log.i(TAG, "lhr item is exist "+settingItem.getItemTitle());
                    return itemList;
                }
            }
        } else {
            for (int i = 0; i < itemList.size(); i++) {
                if (itemList.get(i).getItemTitleRid() == settingItem.getItemTitleRid()) {
                    //Log.i(TAG, "lhr item is exist "+settingItem.getItemTitle());
                    return itemList;
                }
            }
        }

        itemList.add(settingItem);
        return itemList;
    }

    /**
     * 父类已经实现功能，如需拓展则通过子类实现
     *
     * @param menuList
     * @param menu
     * @return
     */
    public ArrayList<IMenuItem> addToMenu(ArrayList<IMenuItem> menuList, IMenuItem menu) {
        if (menuList == null) {
            menuList = new ArrayList<IMenuItem>();
        }
        //元素不为空，且一级菜单为空，则直接添加
        if (menuList.size() == 0) {
            menuList.add(menu);
            return menuList;
        }

        //菜单已经存在，则不添加。
        for (int i = 0; i < menuList.size(); i++) {
            if (menuList.get(i).getMenuTitle().equals(menu.getMenuTitle())) {
                //Log.i(TAG, "lhr menu is exist "+menu.getMenuTitle());
                //存在，但是元素个数为0 则移除
                // Log.i(TAG, "item num "+menu.getSettingItem().size());
                if (menu.getMenuListtype() == MenuItem.ListType_LIST && menu.getSettingItem().size() == 0) {
                    menuList.remove(i);
                }
                return menuList;
            }
        }
        //有元素才添加
        if (menu.getMenuListtype() == MenuItem.ListType_VIEW) {
            menuList.add(menu);
            return menuList;
        }

        if (menu.getSettingItem().size() != 0) menuList.add(menu);

        return menuList;
    }

    public ArrayList<ITpms> getTpms() {
        return null;
    }
    //end

    public String getTestStringOtherDialogFromSetting(ISettingItem iSettingItem) {
        return null;
    }

    /**
     * CanMenuFragment 中的OnItemClick 回调这个切换fragment
     *
     * @param imageID 资源ID
     * @return
     */
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {

    }

    public Object getPageDataInfo() {
        return null;
    }

    public Object getPageDataInfoOfMode() {
        return null;
    }

    public void fragmentHidden(String fragmentname, boolean isHide) {

    }

    public void languageChang(int language) {

    }

    private ISettingGetView mISettingGetView = null;

    public void SetISettingGetView(ISettingGetView settingGetView) {
        mISettingGetView = settingGetView;
    }

    public ISettingGetView getISettingGetView() {
        return mISettingGetView;
    }

    public interface ISettingGetView {
        public View getView(IMenuItem menuItem, Context context);

        public void updateView();
    }

    public ArrayList<ICarInfoItem> getCarInfoList() {
        return null;
    }

    public ArrayList<ICarInfoItem> getCarFaultList() {
        return null;
    }

    public String getStr(int str_id) {
        return CanApp.GetInstance().getApplicationContext().getResources().getString(str_id);
    }

    public CanRadarVedioWindow.RadarUpdateAndInit getRadarUpdateAndInit() {
        return null;
    }

    public void goToOffset(int counter, int keyCode) {
        for (int i = 0; i < counter; i++) {
            PerformSWCKey(keyCode);
        }
    }

    public CanDoorWindow getDoorView() {
        return mDoorView;
    }

    private RelativeLayout customizedLayout;
    View.OnClickListener click;
    private TextView customizedTitle;

    public RelativeLayout getCustomizedLayout() {
        return customizedLayout;
    }

    public void setCustomizedLayout(RelativeLayout customizedLayout) {
        this.customizedLayout = customizedLayout;
    }

    public View.OnClickListener getClick() {
        return click;
    }

    public void setClick(View.OnClickListener click) {
        this.click = click;
    }

    public void callBackCustomizedClick(View view) {

    }

    public TextView getCustomizedTitle() {
        return customizedTitle;
    }

    public void setCustomizedTitle(TextView customizedTitle) {
        this.customizedTitle = customizedTitle;
    }

    /**
     * 增加直接发送十六进制字符串指令的方法
     *
     * @param str
     */
    public void sendStringCmd(String str) {
        byte[] cmdArr = null;
        cmdArr = ConvertHelper.hexString2ByteArray(str);
        if (cmdArr != null && cmdArr.length > 0) {
            sendCmdToCan(cmdArr, cmdArr.length);
        }
        cmdArr = null;
    }

    /**
     * 公用方法请勿改动，需改动则子类重写。
     *
     * @param srcCmd  所有数据
     * @param cmd     真实数据字符串
     * @param offset  偏移量。无需要转码字符串的数据个数
     * @param charSet 编码格式："UTF-8","UTF-16LE","UTF-16BE,"ISO-8859-1""等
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

    public void sendToSecondPort(byte[] data, int len) {

    }

    public void requestAuxAudio(int stream_type) {
        AuxAudioManager.getInstance().startAuxRecord(stream_type);
    }

    public void stopAuxAudio() {
        AuxAudioManager.getInstance().stopAuxRecord();
    }

    boolean speed_from_can = false;

    /**
     * 刷新速度值 ，并且只写一次判断是否数据源来自can 的属性
     * 速度大于0 才表示有来自CAN的数据刷新
     *
     * @param speed
     */
    public void updateSpeed(int speed) {
        if (speed > 0 && !speed_from_can) {
            speed_from_can = true;
            Utility.setSystemProperty(HCNConstants.SPEED_FROM_CAN, "1");
        }

        Utility.setSystemProperty(HCNConstants.AVM_SPEED, speed + "");
    }

    /**
     *
     */
    private final String TAG_GPS = "GPS";
    private LocationManager locationManager;

    public boolean initGPS() {
        locationManager = (LocationManager) mServiceContext.getSystemService(Context.LOCATION_SERVICE);
        if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            Log.i(TAG_GPS, "GPS_PROVIDER Enable");
            if (ActivityCompat.checkSelfPermission(mServiceContext, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                    && ActivityCompat.checkSelfPermission(mServiceContext, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                Log.i(TAG_GPS, "ACCESS_FINE_LOCATION Permission deny");
                return false;
            }
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, mLocationListener);
            Log.i(TAG_GPS, "Init GPS success");
            return true;
        } else {
            Log.i(TAG_GPS, "GPS_PROVIDER Disable");
            return false;
        }
    }

    private LocationListener mLocationListener = new LocationListener() {
        @Override
        public void onLocationChanged(Location location) {
            handleGPS(location);
        }

        @Override
        public void onStatusChanged(String provider, int status, Bundle extras) {

        }

        @Override
        public void onProviderEnabled(String provider) {

        }

        @Override
        public void onProviderDisabled(String provider) {

        }
    };

    /**
     * initGPS()后，重写该方法，自定义处理location
     *
     * @param location
     */
    public void handleGPS(Location location) {

	}


	/**
	 * YHF 蓝牙库
	 */

	private IMusicCallback.Stub iMusicCallback;
	private LocalBTMusicManager mBluetoothMusicManager;
	private ConnectionListener mConnectionListener;

	public void registerBtEvent() {
		Log.d(TAG, "registerBtEvent");
		mBluetoothMusicManager = LocalBTMusicManager.getInstance().init(mServiceContext);
		iMusicCallback = new IMusicCallback.Stub() {

			@Override
			public void onA2dpConnectStateChanged(final int state) {
				mHandler.post(new Runnable() {
					@Override
					public void run() {
						mHandler.post(new Runnable() {
							@Override
							public void run() {
							}
						});
					}
				});
			}

			@Override
			public void onAvrcpConnectStateChanged(final int state) {
//
			}

			@Override
			public void onMetadataChanged(String title, String artist, String album) {
				Log.d(TAG, "onMetadataChanged title : " + title + ", artist : " + artist + ", album : " + album);
				if (title.isEmpty() && artist.isEmpty() && album.isEmpty()) {
					return;
				}

				String[] iphoneId3 = null;
				if (null != artist && artist.contains("—")) {
					iphoneId3 = artist.split("—");
					if (null != iphoneId3 && iphoneId3.length == 2) {
						title = iphoneId3[0];
						artist = iphoneId3[1];
					}
				}
				if (null != artist && artist.contains("-")) {
					iphoneId3 = artist.split("-");
					if (null != iphoneId3 && iphoneId3.length == 2) {
						title = iphoneId3[1];
						artist = iphoneId3[0];
					}
				}

				final String _title = title;
				final String _artist = artist;
				final String _album = album;
			}

			@Override
			public void onPlayStatusChanged(final MusicPlayState musicPlayState) {
				Log.d(TAG, "onPlayStatusChanged:" + musicPlayState.toString());

				mHandler.post(new Runnable() {
					@Override
					public void run() {
						btMusicChange(musicPlayState.getState());
					}
				});
			}


		};
		mConnectionListener = new ConnectionListener() {
			@Override
			public void onServiceConnected() {
				Log.d(TAG, "onServiceConnected");
				mBluetoothMusicManager.registerBTMusicCallback(iMusicCallback);

				mHandler.post(new Runnable() {
					@Override
					public void run() {
						btConnectStatus(true);
					}
				});
			}

			@Override
			public void onServiceDisconnected() {
				Log.d(TAG, "onServiceDisconnected");
				mHandler.post(new Runnable() {
					@Override
					public void run() {
						btConnectStatus(false);
					}
				});
			}
		};
		mBluetoothMusicManager.addConnectListener(mConnectionListener);
		if (mBluetoothMusicManager.isReady()) {
			mBluetoothMusicManager.registerBTMusicCallback(iMusicCallback);
		}
		registerBtReceiver();
	}

	private BroadcastReceiver btReceiver;
	private void registerBtReceiver() {
		IntentFilter intentFilter = new IntentFilter();
		intentFilter.addAction("android.bluetooth.headsetclient.profile.action.CONNECTION_STATE_CHANGED");
		btReceiver = new BroadcastReceiver() {
			@Override
			public void onReceive(Context context, Intent intent) {
				String action = intent.getAction();
				if ("android.bluetooth.headsetclient.profile.action.CONNECTION_STATE_CHANGED".equals(action)) {
					BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
					int state = intent.getIntExtra(BluetoothProfile.EXTRA_STATE, -1);
					btConnectStatus(state == 1);
					if (device != null) {
						onConnectionStateChanged(device, state);
					}
				}
			}
		};
		Log.d(TAG, "registerBtReceiver");
		mServiceContext.registerReceiver(btReceiver, intentFilter);
	}

	public void unregisterBtReceiver() {
		Log.d(TAG, "unregisterBtReceiver");
		if (mServiceContext != null && btReceiver != null) {
			try {
				mServiceContext.unregisterReceiver(btReceiver);
			} catch (IllegalArgumentException e) {
			} catch (Exception e) {
			}
		}
	}

	public void btMusicChange(int state){

	}

	public void btConnectStatus(boolean isConnect){

	}

	public void btMusicInfo(String title, String artist, String album){

	}

	private LocalBluetoothManager localBluetoothManager;
	private LocalBluetoothProfileManager localBluetoothProfileManager;
	private AvrcpControllerProfile avrcpControllerProfile;

	private void initAvrcpControllerProfile() {
		localBluetoothManager = LocalBluetoothManager.getInstance(mServiceContext);
		localBluetoothProfileManager = localBluetoothManager.getProfileManager();
		if (localBluetoothProfileManager != null) {
			avrcpControllerProfile = localBluetoothProfileManager.getAvrcpCtProfile();
			//if app contain bt player, call regPlayerUtility or  else discard
			if (avrcpControllerProfile != null) {
				avrcpControllerProfile.regPlayerUtility();
				AvrcpControllerProfile.MetadataCallback metadataCallback = new AvrcpControllerProfile.MetadataCallback() {

					@Override
					public void onMetadataChanged(String title, String artist, String album) {
						btMusicInfo(title,artist,album);
					}

					@Override
					public void onPlayStatusChanged(byte playStatus, int songLen, int songPos) {
						btMusicChange(playStatus);
					}

				};
				avrcpControllerProfile.regMetaCallback(metadataCallback);
				avrcpControllerProfile.flushMetadata();
			}
		}
	}

	public void MessageType(int type){

	}
	
	public void setParkingStatus(int park){
		if(mCarStatus!=null){
			mCarStatus.setParkingStatus(park);
		}
	}
}
