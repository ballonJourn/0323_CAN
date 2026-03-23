package com.hcn.util;

import android.app.ActivityManager;
import android.app.backup.BackupManager;
import android.audio.AudioEffect;
import android.carsource.McuManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.AssetFileDescriptor;
import android.content.res.Configuration;
import android.graphics.drawable.Drawable;
import android.media.MediaPlayer;
import android.os.LocaleList;
import android.provider.Settings;
import android.sourceservice.ExtAudioMuxer;
import android.text.TextUtils;
import android.util.Log;
import android.widget.ProgressBar;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.View.AirCtrlFloatWindowManager;
import com.hcn.autocan.View.CameraCtrlFloatWindowManager;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.service.CanService;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.HCNConstants.SettingsConstant;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigInteger;
import java.util.List;

public class Util {
    public static String TAG=HCNConstants.TAG+"Util_";
    public static final String ACTION_FULL_STATUS = "reset_full_status";
    public static final String ACTION_SRCTUNER = "SRCtuner";
    private static AirCtrlFloatWindowManager mAirFloatWindowManager;
    private static CameraCtrlFloatWindowManager mCameraCtrlFloatWindowManager;

    public static void full_screen(Context context) {
        if (Utility.getSystemProperty("persist.sys.hcnport", "0").equals("1")) {
            Intent nIntent = new Intent(ACTION_FULL_STATUS);
            context.sendBroadcast(nIntent);
            return;
        }
    }

    public static int getData(byte data, int pos) {
        int value = 0;
        int rate = 1 << pos;
        value = (0xFF & data) & rate;
        if (value != 0) {
            return 1;
        } else {
            return 0;
        }
    }

    /* param[in]:   nBegin/nEnd： range 0 ~ 7
     * return   :   result include nBegin and nEnd bit
     */
    public static int getData(byte nByte, int nBegin, int nEnd) {
        int byteNum = 1;
        int dataTemp = 1;

        for (int i = 1; i < (byteNum + (nEnd - nBegin)); i++) {
            dataTemp = dataTemp | (1 << i);
        }

        int temp = nByte >> nBegin;
        return temp & dataTemp;
    }

    public static short get1byteToShort(int i) {
        int dataTemp = 0;
        dataTemp = (0x000000FF & ((int) i));
        return (short) (dataTemp);
    }

    /**
     * @param data  高八位
     * @param data2 低八位
     * @return
     */
    public static int get2byteToInt(byte data, byte data2) {
        int dataTemp = 0;
        int dataTemp2 = 0;
        dataTemp = (0x000000FF & ((int) data));
        dataTemp2 = (0x000000FF & ((int) data2));
        return (int) (dataTemp << 8 | dataTemp2);
    }

    /**
     * @param data  高八位
     * @param data2 中八位
     * @param data3 低八位
     * @return
     */
    public static int get3byteToInt(byte data, byte data2, byte data3) {
        int dataTemp = 0;
        int dataTemp2 = 0;
        int dataTemp3 = 0;
        dataTemp = (0x000000FF & ((int) data));
        dataTemp2 = (0x000000FF & ((int) data2));
        dataTemp3 = (0x000000FF & ((int) data3));
        return (int) (dataTemp << 16 | dataTemp2 << 8 | dataTemp3);
    }

    /**
     * @param data  高八位
     * @param data2 中八位
     * @param data3 低八位
     * @return
     */
    public static float get3byteTofloat(byte data, byte data2, byte data3) {
        int dataTemp = 0;
        int dataTemp2 = 0;
        int dataTemp3 = 0;
        dataTemp = (0x000000FF & ((int) data));
        dataTemp2 = (0x000000FF & ((int) data2));
        dataTemp3 = (0x000000FF & ((int) data3));
        return (float) (dataTemp << 16 | dataTemp2 << 8 | dataTemp3);
    }

    public static int get4byteToInt(byte data, byte data2, byte data3, byte data4) {
        int dataTemp = 0;
        int dataTemp2 = 0;
        int dataTemp3 = 0;
        int dataTemp4 = 0;
        dataTemp = (0x000000FF & ((int) data));
        dataTemp2 = (0x000000FF & ((int) data2));
        dataTemp3 = (0x000000FF & ((int) data3));
        dataTemp4 = (0x000000FF & ((int) data4));
        return (int) (dataTemp << 24 | dataTemp2 << 16 | dataTemp3 << 8 | dataTemp4);
    }

    public static char MakeWord(byte loByte, byte hiByte) {
        int loB = (loByte & 0xFF);
        int hiB = (hiByte & 0xFF);
        return (char) (0xFFFF & (loB | hiB << 8));
    }

    public static short MakeWordShort(byte loByte, byte hiByte) {
        int loB = (loByte & 0xFF);
        int hiB = (hiByte & 0xFF);
        return (short) (0xFFFF & (loB | hiB << 8));
    }

    public static byte LoByte(char word) {
        return (byte) word;
    }

    public static byte HiByte(char word) {
        return (byte) ((word >> 8) & 0xFF);
    }

    public static int byteToInt(byte b) {
        return (0xFF & b);
    }

    public static int byteToIntR(byte b) {
        String hex = Integer.toHexString(b);
        BigInteger bi = new BigInteger(hex, 16);
        return bi.intValue();
    }

    public static String UnitCtoF(float c) {
        int temp = (int) (32 + c * 1.8f + 0.5f);//四舍五入
        return String.format("%d", temp);
    }

    /**
     * Get the value for the given key.
     *
     * @return an empty string if the key isn't found
     * @throws IllegalArgumentException if the key exceeds 32 characters
     */
    public static String getProp(String key, String defaultValue) {
        String result = "";
        try {
            Class<?> SystemProperties = Class.forName("android.os.SystemProperties");

            Method get = SystemProperties.getMethod("get", String.class, String.class);
            Object[] params = new Object[]{key, defaultValue};
            result = (String) get.invoke(SystemProperties, params);

        } catch (ClassNotFoundException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (NoSuchMethodException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return result;
    }

    /**
     * Set the value for the given key.
     *
     * @throws IllegalArgumentException if the key exceeds 32 characters
     * @throws IllegalArgumentException if the value exceeds 92 characters
     */
    public static void setProp(String key, String val) {
        try {
            Class<?> SystemProperties = Class.forName("android.os.SystemProperties");
            Method set = SystemProperties.getMethod("set", String.class, String.class);
            set.invoke(SystemProperties, key, val);
        } catch (ClassNotFoundException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (NoSuchMethodException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

    }

    public static void setProgressDrawable(ProgressBar bar, int resId) {
        Drawable layerDrawable = bar.getResources().getDrawable(resId);
        Drawable d = getMethod("tileify", bar, new Object[]{layerDrawable, false});
        bar.setProgressDrawable(d);
    }

    private static Drawable getMethod(String methodName, Object o, Object[] paras) {
        Drawable newDrawable = null;
        try {
            Class<?> c[] = new Class[2];
            c[0] = Drawable.class;
            c[1] = boolean.class;
            Method method = ProgressBar.class.getDeclaredMethod(methodName, c);
            method.setAccessible(true);
            newDrawable = (Drawable) method.invoke(o, paras);
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        return newDrawable;
    }

    /**
     * 获取由ISO-8859-1 ASIIC 编码的字符串。
     *
     * @param pData
     * @param size
     * @return
     */
    public static String getStrFromASCII(byte[] pData, int size) {
        byte[] data = new byte[size];
        for (int i = 0; i < size - 2; i++) {
            data[i] = pData[i + 2];
        }
        String isoString = "";
        try {
            isoString = new String(data, "ISO-8859-1");
        } catch (UnsupportedEncodingException e) {
            //// TODO Auto-generated catch block
            e.printStackTrace();
        }

        return isoString;
    }

    public static void goToFragment(Context context, String fragmentName) {
        if (context == null) {
            return;
        }
        Intent it = new Intent(Intent.ACTION_MAIN);
        it.addCategory(Intent.CATEGORY_LAUNCHER);
        it.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        it.putExtra("ToFragment", fragmentName);
        ComponentName cn = new ComponentName("com.hcn.autocan",
                "com.hcn.autocan.activity.CanActivity");
        it.setComponent(cn);
        context.startActivity(it);
    }

    public static void startAPP(Context context, String pkgName, String pkg_activity) {
        try {
            Intent it = new Intent(Intent.ACTION_MAIN);
            it.addCategory(Intent.CATEGORY_LAUNCHER);
            it.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP
                    | Intent.FLAG_ACTIVITY_NEW_TASK);
            ComponentName cn = new ComponentName(pkgName,
                    pkg_activity);
            it.setComponent(cn);
            context.startActivity(it);
        } catch (Exception e) {
            // TODO: handle exception
            Log.i(MyContants.TAG, "start app err");
        }

    }

    public static void startFileManager(Context context) {
        startAPP(context, "com.mediatek.filemanager",
                "com.mediatek.filemanager.FileManagerOperationActivity");
    }

    public static void startA2Dp(Context context) {
        startAPP(context, "com.autochips.bluetooth",
                "com.autochips.bluetooth.BtMusicActivity");
    }

    public static void startEQ(Context context) {
        if (ExtAudioMuxer.ExtAudioAvailable) {
            startAPP(context, "com.hcn.autoeq", "com.hcn.autoeq.EqUIMain");
        } else {
            startAPP(context, "com.hcn.AutoMediaPlayer", "com.hcn.eq.EQMainUI");
        }
    }

    /**
     * 对比
     *
     * @param real   真实数据
     * @param temp   上一次缓存的数据
     * @param length 要对比的数据长度
     * @param offset 偏移量，一般是2 。舍弃数据类型与长度信息。只对比数据内容。
     * @return 不一致返回true。
     * 一致 返回false。
     */
    public static boolean checkDiff(byte[] real, byte[] temp, int length, int offset) {
        if (real == null || temp == null) {
            return true;
        }

        try {
            for (int i = offset; i < real.length; i++) {//
                if (real[i] != temp[i]) {
                    Log.i(MyContants.TAG, "diff");
                    return true;
                }
            }
        } catch (Exception e) {
            return true;
        }
        return false;
    }

    public static float floatCutOne(float flt) {
        float b = (float) (Math.round(flt * 10)) / 10;
        return b;
    }

    public static void goToBand(Context context) {
        if (Utility.getSystemProperty("persist.sys.radiotype", "0").equals("0")) {
            Util.startAPP(context, "com.hcn.autoradio", "com.hcn.autoradio.RadioMain");
        } else {
            Util.startAPP(context, "com.android.fmradio", "com.android.fmradio.FmMainActivity");
        }

    }

    public static void sendAirInfo(int follower, int rest, int manual, int autoDisFog, int bigAutoFlag, int smallAutoFlag, int wind_level, int windMax,
                                   int windMode, int windMode_right, String leftTempNum, String rightTempNum, int cycleMode, int frontDisFog, int rearDisFog
            , int leftChairHeat, int rightChairHeat, int steerChairHeat, int leftChairWind, int rightChairWind, int leftWaist, int rightWaist
            , int leftMassge, int rightMassge, int dual, int flow, int ion, int zone, int steerHeat, int sync, int soft, int nomal, int fast, int temp, int ACMax
            , int acFlag, int Profile, int eco,int low,int high, int glassFront,int mirrorBack,int aq, int rear, int maxFront, int autoLevel, int windIntensity, int rearLock, int nanoe, int autoSwing, int para
            , int ptc, int heat, int manualStatus,int rightAuto,int mono,int gClean, int dualZoneWindFlag, int rightWindSpeed,int forest, int autoPostDefrost
            , int freshAir, int warmHands, int coolFeet, int warmFeet, int defogWindow, int rapidCooling,int warmMode ,int coolMode,int smokeMode,int rainMode ,int frontSeatBlower) {
        Intent nIntent = new Intent("ACTION_AIR_INFO");
        nIntent.putExtra("KEY_VALUE_FOLLOWER", follower);
        nIntent.putExtra("KEY_VALUE_REST", rest);
        nIntent.putExtra("KEY_VALUE_MANUAL", manual);
        nIntent.putExtra("KEY_VALUE_AUTODISFOG", autoDisFog);
        nIntent.putExtra("KEY_VALUE_BIGAUTOFLAG", bigAutoFlag);
        nIntent.putExtra("KEY_VALUE_SMALLAUTOFLAG", smallAutoFlag);
        nIntent.putExtra("KEY_VALUE_WIND_LEVEL", wind_level);
        nIntent.putExtra("KEY_VALUE_WINDMAX", windMax);
        nIntent.putExtra("KEY_VALUE_WINDMODE", windMode);
        nIntent.putExtra("KEY_VALUE_WINDMODE_RIGHT", windMode_right);
        nIntent.putExtra("KEY_VALUE_CYCLEMODE", cycleMode);
        nIntent.putExtra("KEY_VALUE_FRONTDISFOG", frontDisFog);
        nIntent.putExtra("KEY_VALUE_REARDISFOG", rearDisFog);
        nIntent.putExtra("KEY_VALUE_LEFTCHAIRHEAT", leftChairHeat);
        nIntent.putExtra("KEY_VALUE_RIGHTCHAIRHEAT", rightChairHeat);
        nIntent.putExtra("KEY_VALUE_STEERCHAIRHEAT", steerChairHeat);
        nIntent.putExtra("KEY_VALUE_LEFTCHAIRWIND", leftChairWind);
        nIntent.putExtra("KEY_VALUE_RIGHTCHAIRWIND", rightChairWind);
        nIntent.putExtra("KEY_VALUE_LEFTWAIST", leftWaist);
        nIntent.putExtra("KEY_VALUE_RIGHTWAIST", rightWaist);
        nIntent.putExtra("KEY_VALUE_LEFTMASSGE", leftMassge);
        nIntent.putExtra("KEY_VALUE_RIGHTMASSGE", rightMassge);
        nIntent.putExtra("KEY_VALUE_DUAL", dual);
        nIntent.putExtra("KEY_VALUE_Flow", flow);
        nIntent.putExtra("KEY_VALUE_ION", ion);
        nIntent.putExtra("KEY_VALUE_ZONE", zone);
        nIntent.putExtra("KEY_VALUE_STEERHEAT", steerHeat);
        nIntent.putExtra("KEY_VALUE_SYNC", sync);
        nIntent.putExtra("KEY_VALUE_SOFT", soft);
        nIntent.putExtra("KEY_VALUE_NOMAL", nomal);
        nIntent.putExtra("KEY_VALUE_FAST", fast);
        nIntent.putExtra("KEY_VALUE_TEMP", temp);
        nIntent.putExtra("KEY_VALUE_ACMAX", ACMax);
        nIntent.putExtra("KEY_VALUE_ACFLAG", acFlag);
        nIntent.putExtra("KEY_VALUE_PROFILE", Profile);
        nIntent.putExtra("KEY_VALUE_ECO", eco);
        nIntent.putExtra("KEY_VALUE_GLASSFRONT", glassFront);
        nIntent.putExtra("KEY_VALUE_MIRRORBACK", mirrorBack);
        nIntent.putExtra("KEY_VALUE_LOW", low);
        nIntent.putExtra("KEY_VALUE_HIGH", high);
        nIntent.putExtra("KEY_VALUE_AQ", aq);
        nIntent.putExtra("KEY_VALUE_REAR", rear);
        nIntent.putExtra("KEY_VALUE_MAXFRONT", maxFront);
        nIntent.putExtra("KEY_VALUE_AUTOLEVEL", autoLevel);
        nIntent.putExtra("KEY_VALUE_WINDINTENSITY", windIntensity);
        nIntent.putExtra("KEY_VALUE_REARLOCK", rearLock);
        nIntent.putExtra("KEY_VALUE_NANOE", nanoe);
        nIntent.putExtra("KEY_VALUE_AUTOSWING", autoSwing);
        nIntent.putExtra("KEY_VALUE_PARA", para);
        nIntent.putExtra("KEY_VALUE_PTC", ptc);
        nIntent.putExtra("KEY_VALUE_HEAT", heat);
        nIntent.putExtra("KEY_VALUE_LEFT_TEMP", (getAirReverseFlag() == 0) ? leftTempNum : rightTempNum);
        nIntent.putExtra("KEY_VALUE_RIGHT_TEMP", (getAirReverseFlag() == 0) ? rightTempNum : leftTempNum);
        nIntent.putExtra("KEY_VALUE_MANUAL_STATUS", manualStatus);
        nIntent.putExtra("KEY_VALUE_RIGHT_AUTO", rightAuto);
        nIntent.putExtra("KEY_VALUE_MONO", mono);
        nIntent.putExtra("KEY_VALUE_GCLEAN", gClean);
        nIntent.putExtra("KEY_VALUE_DUAL_FLAG",dualZoneWindFlag);
        nIntent.putExtra("KEY_VALUE_RIGHT_SPEED",rightWindSpeed);
        nIntent.putExtra("KEY_VALUE_FOREST",forest);
        nIntent.putExtra("KEY_VALUE_AUTO_POST_DEFROST",autoPostDefrost);
        nIntent.putExtra("KEY_VALUE_FRESH_AIR",freshAir);
        nIntent.putExtra("KEY_VALUE_WARM_HANDS",warmHands);
        nIntent.putExtra("KEY_VALUE_COOL_FEET",coolFeet);
        nIntent.putExtra("KEY_VALUE_WARM_FEET",warmFeet);
        nIntent.putExtra("KEY_VALUE_DEFOG_WINDOW",defogWindow);
        nIntent.putExtra("KEY_VALUE_RAPID_COOLING",rapidCooling);
        nIntent.putExtra("KEY_VALUE_WARM_MODE",warmMode);
        nIntent.putExtra("KEY_VALUE_COOL_MODE",coolMode);
        nIntent.putExtra("KEY_VALUE_SMOKE_MODE",smokeMode);
        nIntent.putExtra("KEY_VALUE_RAIN_MODE",rainMode);
        nIntent.putExtra("KEY_VALUE_FRONT_SEAT_BLOWER",frontSeatBlower);
        CanApp.GetInstance().sendBroadcast(nIntent);
    }

    public static void sendAirNavigationbarData(int which) {
        Intent nIntent = new Intent("ACTION_AIR_NAVIGATIONBAR_DATA");
        nIntent.putExtra("SHOW", (which == 0) ? false : true);
        CanApp.GetInstance().sendBroadcast(nIntent);
    }

    public static void sendOutDoorTempShowData(int which) {
        Intent nIntent = new Intent("ACTION_OUTDOOR_TEMP_DATA");
        nIntent.putExtra("SHOW_OUTDOOR_TEMP", (which == 0) ? false : true);
        CanApp.GetInstance().sendBroadcast(nIntent);
    }

    public static boolean isPort() {
        Configuration mConfiguration = CanApp.GetInstance().getResources().getConfiguration(); //获取设置的配置信息
        int ori = mConfiguration.orientation ; //获取屏幕方向
        if(ori == Configuration.ORIENTATION_LANDSCAPE){
            //横屏
            return false;
        }else if(ori == Configuration.ORIENTATION_PORTRAIT){
            //竖屏
            return true;
        }
        return false;
    }

    public static int getAirReverseFlag() {
        int air_reverse_flag = Settings.System.getInt(CanApp.GetInstance()
                .getContentResolver(), CanDataBaseDecorder.AIR_TEMP_REVERSE_FLAG, 0);
        return air_reverse_flag;
    }

    public static int getAirNavigationbarData() {
        int air_navigationbar_data = Settings.System.getInt(CanApp.GetInstance()
                .getContentResolver(), CanDataBaseDecorder.AIR_NAVIGATIONBAR_DATA, 1);
        return air_navigationbar_data;
    }
    public static int getAvmCloseDoors() {
        int avm_close_door_flag = Settings.System.getInt(CanApp.GetInstance()
                .getContentResolver(), CanDataBaseDecorder.CLOSE_AVM_DOOR_FLAG, 0);
        return avm_close_door_flag;
    }

    public static void showAirCtrlFloatWin() {
        int air_ctrl_flag = Settings.System.getInt(CanApp.GetInstance()
                .getContentResolver(), CanDataBaseDecorder.AIR_FLOAT_BTN_DISP, CanDataBaseDecorder.default_air_float_btn);
        //只有 悬浮开关 打开的时候才进行相关操作
        if (air_ctrl_flag != 1) {
            return;
        }
        if (mAirFloatWindowManager == null) {
            mAirFloatWindowManager = AirCtrlFloatWindowManager.getInstance();
            mAirFloatWindowManager.init(CanApp.GetInstance().getApplicationContext());
        }
        mAirFloatWindowManager.createFloatWin(CanApp.GetInstance().getApplicationContext());
    }

    /**
     * 只是remove 视图 不改变move 的参数
     */
    public static void hideAirCtrlWin() {
        int air_ctrl_flag = Settings.System.getInt(CanApp.GetInstance()
                .getContentResolver(), CanDataBaseDecorder.AIR_FLOAT_BTN_DISP, 0);
        //只有 悬浮开关 打开的时候才进行相关操作
        if (air_ctrl_flag != 1) {
            return;
        }
        if (mAirFloatWindowManager != null) {
            mAirFloatWindowManager.removeAllFloatWindow();
        }
    }

    public static void showCameraCtrlFloatWin() {
        int air_ctrl_flag = Settings.System.getInt(CanApp.GetInstance()
                .getContentResolver(), CanDataBaseDecorder.CAMERA_FLOAT_BTN_DISP, 0);
        //只有 悬浮开关 打开的时候才进行相关操作
        if (air_ctrl_flag != 1) {
            return;
        }
        if (mCameraCtrlFloatWindowManager == null) {
            mCameraCtrlFloatWindowManager = CameraCtrlFloatWindowManager.getInstance();
            mCameraCtrlFloatWindowManager.init(CanApp.GetInstance().getApplicationContext());
        }
        mCameraCtrlFloatWindowManager.createFloatWin(CanApp.GetInstance().getApplicationContext());
    }

    /**
     * 只是remove 视图 不改变move 的参数
     */
    public static void hideCameraCtrlWin() {
        int air_ctrl_flag = Settings.System.getInt(CanApp.GetInstance()
                .getContentResolver(), CanDataBaseDecorder.CAMERA_FLOAT_BTN_DISP, 0);
        //只有 悬浮开关 打开的时候才进行相关操作
        if (air_ctrl_flag != 1) {
            return;
        }
        if (mCameraCtrlFloatWindowManager != null) {
            mCameraCtrlFloatWindowManager.removeAllFloatWindow();
        }
    }


    public static boolean openWeChat(Context mContext) {
        PackageInfo packageInfo;
        try {
            packageInfo = mContext.getPackageManager().getPackageInfo("com.txznet.webchat", 0);
        } catch (PackageManager.NameNotFoundException e) {
            packageInfo = null;
            e.printStackTrace();
        }
        if (packageInfo == null) {//微信助手未安装
            return false;
        } else {//启动微信助手
            PackageManager packageManager = mContext.getPackageManager();
            Intent intent = packageManager.getLaunchIntentForPackage("com.txznet.webchat");
            try {
                mContext.startActivity(intent);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return true;
        }
    }

    /**
     * 判断某个界面是否在前台
     *
     * @param context   Context
     * @param className 界面的类名
     * @return 是否在前台显示
     */
    @SuppressWarnings("deprecation")
    public static boolean isForeground(Context context, String className) {
        if (context == null || TextUtils.isEmpty(className)) {
            return false;
        }
        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        List<ActivityManager.RunningTaskInfo> list = am.getRunningTasks(1);
//        boolean flag=false;
        for (ActivityManager.RunningTaskInfo taskInfo : list) {
            if (taskInfo.topActivity.getShortClassName().contains(className)) { // 说明它已经启动了
//                flag = true;
                return true;
            }
        }
        return false;
    }
    @SuppressWarnings("deprecation")
    public static boolean isForegroundWithFullName(Context context,String className) {
        if (context == null || TextUtils.isEmpty(className)) {
            return false;
        }
        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        List<ActivityManager.RunningTaskInfo> list = am.getRunningTasks(1);
//        boolean flag=false;
        for (ActivityManager.RunningTaskInfo taskInfo : list) {
            if (taskInfo.topActivity.getClassName().contains(className)) { // 说明它已经启动了
//                flag = true;
                return true;
            }
        }
        return false;
    }
    /**
     * 考虑到低版本没有startForegroundService 方法。做以下说明：
     * 1、MT3561 用 startService 需注释 startForegroundService 启动服务
     * 2、MT2712 AC8227L 大于安卓O的 用 startForegroundService启动服务 不能注释startForegroundService(i);
     * 3、同步此段代码需注意 !!!!
     */
    public static void startServiceDependOnSDK(Intent i) {
        if (android.os.Build.VERSION.SDK_INT >= HCNConstants.VERSION_CODES.O) {
            Log.i(HCNConstants.TAG, "startServiceDependOnSDK startForegroundService ");
            CanApp.GetInstance().getApplicationContext().startForegroundService(i);
        } else {
            Log.i(HCNConstants.TAG, "startServiceDependOnSDK  startService ");
            CanApp.GetInstance().getApplicationContext().startService(i);
        }
    }

    /**
     * 屏幕亮度加减接口
     */
    public static void addBrightness() {
        if (getScreenBrightness() < 255) {
            saveScreenBrightness(getScreenBrightness() + 1);
        }
    }

    public static void subBrightness() {
        if (getScreenBrightness() > 0) {
            saveScreenBrightness(getScreenBrightness() - 1);
        }
    }

    private static int getScreenBrightness() {
        int screenBrightness = 30;
        try {
            screenBrightness = Settings.System.getInt(CanApp.GetInstance()
                            .getApplicationContext().getContentResolver(),
                    Settings.System.SCREEN_BRIGHTNESS);
        } catch (Exception localException) {

        }
        return screenBrightness;
    }

    public static void saveScreenBrightness(int paramInt) {
        try {
            Settings.System.putInt(CanApp.GetInstance().getApplicationContext()
                            .getContentResolver(), Settings.System.SCREEN_BRIGHTNESS,
                    paramInt);
        } catch (Exception localException) {
            localException.printStackTrace();
        }
    }

    /**
     * 是否支持竖屏空调的第二路串口控制
     * 1、打开了第二路空调控制，则截断原有的空调解析，空调解析和控制走第二路串口
     *
     * @return
     */
    public static boolean isSupportPortSecondSerialCtrl() {
        int serial_ctrl_flag = Settings.System.getInt(CanApp.GetInstance()
                .getContentResolver(), CanDataBaseDecorder.AIR_SERIAL_CTRL_FLAG, 0);
        if (isPort() && serial_ctrl_flag == 1) {
            return true;
        }
        return false;
    }

    /**
     * 1 关闭右视
     * 0 默认 不关闭右视
     * @return
     */
    public static boolean isCloseRightVideo() {
        int close_rv_flag = Settings.System.getInt(CanApp.GetInstance()
                .getContentResolver(), CanDataBaseDecorder.CLOSE_RIGHT_VIDEO_FLAG, 0);
        if (close_rv_flag == 1) {
            return true;
        }
        return false;
    }
    public static void resetCan(Context context){
        Intent intent=new Intent();
        intent.setComponent(new ComponentName(context.getPackageName(), CanService.class.getName()));
        context.stopService(intent);

        if (CanApp.getCanBusType()!=0) {
            Intent i = new Intent(context, CanService.class);
             startServiceDependOnSDK(i);
        }
        if(CanApp.GetInstance().getActivity()!=null) {
            CanApp.GetInstance().getActivity().finish();
        }
    }

    public static void cleanAvmDoor(){
        Utility.setSystemProperty(HCNConstants.DOOR_REAR,1+"");
        Utility.setSystemProperty(HCNConstants.DOOR_LEFT_FRONT,1+"");
        Utility.setSystemProperty(HCNConstants.DOOR_RIGHT_FRONT,1+"");
        Utility.setSystemProperty(HCNConstants.DOOR_LEFT_REAR,1+"");
        Utility.setSystemProperty(HCNConstants.DOOR_RIGHT_REAR,1+"");

        Util.setProperties();
    }

    static MediaPlayer mediaPlayer = null;
    public static void setMediaPlayer(String filePath){
        if( mediaPlayer != null && mediaPlayer.isPlaying()){
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
        }
        mediaPlayer = new MediaPlayer();
        try {
            AssetFileDescriptor assetFileDescriptor = null;
            assetFileDescriptor = CanApp.GetInstance().getAssets().openFd(filePath);

            mediaPlayer.setDataSource(assetFileDescriptor);
            mediaPlayer.setLooping(false);
            mediaPlayer.prepare();
            mediaPlayer.start();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static Intent intent_outdoor_temp=null;
    public static void sendOutdoorTemp(String outdoor_temp){
        if(intent_outdoor_temp==null){
            intent_outdoor_temp=new Intent(HCNConstants.ACTION_HCN_OUTDOOR_TEMP);
        }
        intent_outdoor_temp.putExtra(HCNConstants.KEY_EXTRA_OUTDOOR_TEMP,outdoor_temp);
        CanApp.GetInstance().sendBroadcast(intent_outdoor_temp);
    }

    public static String WECHAT_PACKAGE_NAME = "com.tencent.mm";
    public static String WECHAT_CLASS_NAME = "com.tencent.mm.ui.LauncherUI";

    /**
     * author yuhaifeng
     * 判断app是否安装
     * @param context
     * @param packageName
     * @return
     */
    public static boolean isAppInstalled(Context context,String packageName){
        PackageManager pm = context.getPackageManager();
        try {
            pm.getPackageInfo(packageName,PackageManager.GET_ACTIVITIES);
            return true;
        }catch (Exception e){
            return false;
        }
    }

    /**
     * author yuhaifeng
     * 跳转到对应app
     * @param context
     * @param packName
     * @param className
     */
    public static void JumpToApp(Context context,String packName,String className){
        Intent intent = new Intent();
        intent.setClassName(packName,className);
        context.startActivity(intent);
    }

    /**
     * author yuhaifeng
     * 获取系统温度标志位，显示温度
     * @param strTemp
     * @return
     */
    public static String getSystemTemp(String strTemp){
        int air_show_flag = Settings.System.getInt(CanApp.GetInstance().getContentResolver(), CanDataBaseDecorder.CAN_TEMP_UNIT,0);
        try{
            if(air_show_flag == 1){
                if(strTemp != null && strTemp.length() != 0){
                    if(strTemp.contains("℃")){
                        int unitIndex = strTemp.indexOf("℃");
                        String strValue = strTemp.substring(0,unitIndex);
                        int tempValue = (int) (Float.parseFloat(strValue) * 1.8f + 32);
                        return tempValue + "℉";
                    }
                }
            }else {
                return strTemp;
            }
        }catch (Exception e){
            Log.v( "Util Error",e.getMessage());
        }
        return strTemp;
    }

    public static boolean getRearWindFlag(){
        return Settings.System.getInt(CanApp.GetInstance().getContentResolver(), CanDataBaseDecorder.AIR_SHOW_REAR_WINDOW,0) == 1;
    }

    /**
     * @author yuhaifeng
     * 获取系统电压值
     */
    public static float getVoltage(){
        McuManager mcuManager = McuManager.getsInstance();
        return mcuManager.getBattery();
    }

    /**
     * @author yuhaifeng
     * 设置系统语言
     * @param
     */
    /*public static void setLanguage(Locale setLocaleLauguage) {
        try{
            Class classActivityManagerNative = Class.forName("android.app.ActivityManagerNative");
            Method getDefault = classActivityManagerNative.getDeclaredMethod("getDefault");
            Object objIActivityManager  = getDefault.invoke(classActivityManagerNative);
            Class classIActivityManager = Class.forName("android.app.IActivityManager");
            Method getConfiguration = classIActivityManager.getDeclaredMethod("getConfiguration");
            Configuration config = (Configuration) getConfiguration.invoke(objIActivityManager);
            config.setLocale(setLocaleLauguage);

            Class clzConfig = Class.forName("android.content.res.Configuration");
            Field userSetLocale = clzConfig.getField("userSetLocale");
            userSetLocale.set(config, true);
            Class[] clzParams = new Class[]{Configuration.class};
            Method updateConfiguration = classIActivityManager.getDeclaredMethod("updateConfiguration", clzParams);
            updateConfiguration.invoke(objIActivityManager, config);
            BackupManager.dataChanged("com.android.providers.settings");
        }catch (Exception var12) {

        }
    }*/

    public static void setLanguage(LocaleList list) {
        try{
            Class classActivityManagerNative = Class.forName("android.app.ActivityManagerNative");
            Method getDefault = classActivityManagerNative.getDeclaredMethod("getDefault");
            Object objIActivityManager  = getDefault.invoke(classActivityManagerNative);
            Class classIActivityManager = Class.forName("android.app.IActivityManager");
            Method getConfiguration = classIActivityManager.getDeclaredMethod("getConfiguration");
            Configuration config = (Configuration) getConfiguration.invoke(objIActivityManager);
            config.setLocales(list);

            Class clzConfig = Class.forName("android.content.res.Configuration");
            Field userSetLocale = clzConfig.getField("userSetLocale");
            userSetLocale.set(config, true);
            Class[] clzParams = new Class[]{Configuration.class};
            Method updateConfiguration = classIActivityManager.getDeclaredMethod("updateConfiguration", clzParams);
            updateConfiguration.invoke(objIActivityManager, config);
            BackupManager.dataChanged("com.android.providers.settings");
        }catch (Exception var12) {

        }
    }

    /**
     * @author yuhaifeng
     * 响应不同声道
     */
    public static void setAudioBalance(int fl, int fr, int rl, int rr){
        AudioEffect audioEffect = AudioEffect.getInstance();
        audioEffect.setBalance(fl,fr,rl,rr);
    }

    public final static String byte2HexString(byte[] b,int size) {
        char[] hex = {'0', '1', '2', '3', '4', '5', '6', '7',
                '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'};
        char[] newChar = new char[size * 2];
        for(int i = 0; i < size; i++) {
            newChar[2 * i] = hex[(b[i] & 0xf0) >> 4];
            newChar[2 * i + 1] = hex[b[i] & 0xf];
        }
        return new String(newChar);
    }

    public static void setProperties(){


        File file = new File("/tmp/caninfo/canbus.kv");
        if(!file.exists()){
            try {
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
                return;
            }
        }

        UtilProperties pData = new UtilProperties();//获取properties对象
        pData.setProperty("AVM_SPEED",Utility.getSystemProperty(HCNConstants.AVM_SPEED, "0"));
        pData.setProperty("AVM_TURN_LEFT", Utility.getSystemProperty(HCNConstants.AVM_TURN_LEFT,"0"));
        pData.setProperty("AVM_TURN_RIGHT", Utility.getSystemProperty(HCNConstants.AVM_TURN_RIGHT,"0"));
        pData.setProperty("AVM_TURN_WARN", Utility.getSystemProperty(HCNConstants.AVM_TURN_WARN,"0"));
        pData.setProperty("AVM_LF_RADAR", Utility.getSystemProperty(HCNConstants.AVM_LF_RADAR,"0"));
        pData.setProperty("AVM_LMF_RADAR", Utility.getSystemProperty(HCNConstants.AVM_LMF_RADAR,"0"));
        pData.setProperty("AVM_RMF_RADAR", Utility.getSystemProperty(HCNConstants.AVM_RMF_RADAR,"0"));
        pData.setProperty("AVM_RF_RADAR", Utility.getSystemProperty(HCNConstants.AVM_RF_RADAR,"0"));
        pData.setProperty("AVM_LB_RADAR", Utility.getSystemProperty(HCNConstants.AVM_LB_RADAR,"0"));
        pData.setProperty("AVM_LMB_RADAR", Utility.getSystemProperty(HCNConstants.AVM_LMB_RADAR,"0"));
        pData.setProperty("AVM_RMB_RADAR", Utility.getSystemProperty(HCNConstants.AVM_RMB_RADAR,"0"));
        pData.setProperty("AVM_RB_RADAR", Utility.getSystemProperty(HCNConstants.AVM_RB_RADAR,"0"));
        pData.setProperty("DOOR_LEFT_FRONT",Utility.getSystemProperty(HCNConstants.DOOR_LEFT_FRONT,"0"));
        pData.setProperty("DOOR_RIGHT_FRONT",Utility.getSystemProperty(HCNConstants.DOOR_RIGHT_FRONT,"0"));
        pData.setProperty("DOOR_LEFT_REAR",Utility.getSystemProperty(HCNConstants.DOOR_LEFT_REAR,"0"));
        pData.setProperty("DOOR_RIGHT_REAR",Utility.getSystemProperty(HCNConstants.DOOR_RIGHT_REAR,"0"));
        pData.setProperty("DOOR_REAR",Utility.getSystemProperty(HCNConstants.DOOR_REAR,"0"));
        pData.setProperty("DYNAMIC_LINE_ANGLE",Utility.getSystemProperty(HCNConstants.DYNAMIC_LINE_ANGLE,"0"));
        pData.setProperty("AVM_TYPE",Utility.getSystemProperty(HCNConstants.AVM_TYPE,"0"));
        pData.setProperty("SPEED_FROM_CAN",Utility.getSystemProperty(HCNConstants.SPEED_FROM_CAN,"0"));
        try {
            pData.store(new FileWriter("/tmp/caninfo/canbus.kv"),"");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static int getResolutionX(){
        if(SystemInfo.getInstance().is1280X720()) {
            return 1280;
        }else if(SystemInfo.getInstance().is2000x1200()){
            return 2000;
        }else if(SystemInfo.getInstance().is1920x720()
        || SystemInfo.getInstance().is1920x1200()
        || SystemInfo.getInstance().is1920x860()){
            return 1920;
        }else if(SystemInfo.getInstance().is1600x720()
        || SystemInfo.getInstance().is1600x600()){
            return 1600;
        }else if(SystemInfo.getInstance().is1560x720()){
            return 1560;
        }else if(SystemInfo.getInstance().is1280X720()
        || SystemInfo.getInstance().is1280x800()
        || SystemInfo.getInstance().is1280x480()){
            return 1280;
        }else if(SystemInfo.getInstance().is800x480()){
            return 800;
        }else if(SystemInfo.getInstance().is960x360()
        || SystemInfo.getInstance().is960x1280()){
            return 960;
        } else if (SystemInfo.getInstance().is768x1024()) {
            return 768;
        } else {
            return 1024;
        }
    }

    public static int getResolutionY(){
        if(SystemInfo.getInstance().is800x480()
        || SystemInfo.getInstance().is1280x480()){
            return 480;
        }else if(SystemInfo.getInstance().is1024x600()
        || SystemInfo.getInstance().is1600x600()){
            return 600;
        }else if(SystemInfo.getInstance().is1280x800()){
            return 800;
        }else if(SystemInfo.getInstance().is1920x860()){
            return 860;
        }else if(SystemInfo.getInstance().is960x1280()){
            return 1280;
        } else if(SystemInfo.getInstance().is2000x1200()
        || SystemInfo.getInstance().is1920x1200()){
            return 1200;
        }else if(SystemInfo.getInstance().is960x360()){
			return 360;
		} else if (SystemInfo.getInstance().is768x1024()) {
            return 1024;
        } else {
            return 720;
        }
    }

    public static boolean checkApkExist(Context context, String packageName) {
        if (packageName == null || "".equals(packageName)) {
            return false;
        }
        try {
            ApplicationInfo info = context.getPackageManager()
                    .getApplicationInfo(packageName,
                            PackageManager.GET_UNINSTALLED_PACKAGES);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    private static int lastGear=-1;
    private static String gearDisp="";
    public static void DealGearTarget(int gearModeTarget) {
        if(!"true".equals(is_certificate)){
            return;
        }
        if(lastGear!=gearModeTarget) {
            Log.i(TAG, "gearModeTarget is " + gearModeTarget);
            switch(gearModeTarget){
                case -1:
                    gearDisp="invaluable";
                    break;
                case 0:
                    gearDisp="N";
                    break;
                case 100:
                    gearDisp="D";
                    break;
                case 101:
                    gearDisp="P";
                    break;
                case 102:
                    gearDisp="R";
                    break;
                case 103:
                    gearDisp="S";
                    break;
                case 104:
                    gearDisp="L";
                    break;
            }
            if(gearModeTarget>=1&&gearModeTarget<=10){
                gearDisp=""+gearModeTarget;
            }
            Log.i(TAG, "gearDisp is " + gearDisp);

            Settings.System.putInt(CanApp.GetInstance().getContentResolver(),
                SettingsConstant.KEY_GEAR_MODE, gearModeTarget);

        }
        lastGear=gearModeTarget;
    }

    /**
     * @param instantSpeed 瞬时速度
     * @param averageSpeed 平均速度
     * @param unit 速度单位
     */
    private static int lastInstantSpeed;
    private static int lastAverageSpeed;
    private static int lastUnit;

    static String is_certificate = Utility.getSystemProperty("ro.vendor.certificate", "");
    public static void dealSpeed(int instantSpeed, int averageSpeed, int unit) {
        if(!"true".equals(is_certificate)){
            return;
        }
        Log.i(TAG, "instantSpeed " + instantSpeed
            + '\n' + "averageSpeed " + averageSpeed
            + '\n' + "speedUnit " + unit);
        if (lastInstantSpeed != instantSpeed) {
            Settings.System.putInt(CanApp.GetInstance().getContentResolver(),
                SettingsConstant.KEY_INSTANT_SPEED, instantSpeed);
        }

        if (lastAverageSpeed != averageSpeed) {
            Settings.System.putInt(CanApp.GetInstance().getContentResolver(),
                SettingsConstant.KEY_AVERAGE_SPEED, averageSpeed);
        }

        if (lastUnit != unit) {
            Settings.System.putInt(CanApp.GetInstance().getContentResolver(),
                SettingsConstant.KEY_INSTANT_SPEED_UNIT, unit);
        }

        lastInstantSpeed = instantSpeed;
        lastAverageSpeed = averageSpeed;
        lastUnit = unit;
    }

    public static String getTopActivityName(Context context){
        ActivityManager activityManager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        List<ActivityManager.RunningTaskInfo> runningTasks = activityManager.getRunningTasks(1);
        if (runningTasks != null && !runningTasks.isEmpty()) {
            ComponentName topActivity = runningTasks.get(0).topActivity;
            String packageName = topActivity.getPackageName();
            String className = topActivity.getClassName();
            return className;
        }
        return "";
    }

    //校验和SUM(DataType+Length+Data0+„Datan )&0xFF
    public static byte calculateChecksumFDStrand(byte[] data) {
        short checksum = 0x00;
        for (int i = 1; i <= data.length-2; i++) {
            checksum += data[i];
        }
        return (byte) (checksum);
    }


    //校验和SUM(DataType、Length、Data0、„Datan )^0xFF
    public static byte calculateChecksum2EStrand(byte[] data) {
        short checksum = 0x00;
        for (int i = 1; i <= data.length-2; i++) {
            checksum += data[i];
        }
        return (byte) (checksum ^ 0xFF);
    }
}
