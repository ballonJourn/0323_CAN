package com.hcn.util;

import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;

import android.Configures.HConfig;
import android.content.ContentResolver;
import android.content.Context;
import android.provider.Settings;

/**
 * Created by lhr on 2019/9/7.
 */

public class SetUpData {
	public final static String dynamic_line_direction="set_direction";
    public class Utility{
        public final static int STATUS_OFF = 0;
        public final static int STATUS_ON = 1;
    }

    private Context mContext;
    private ContentResolver mContentResolver = null;

    private static SetUpData instance ;
    private SetUpData(Context context){
        mContext = context.getApplicationContext();
        mContentResolver = mContext.getContentResolver();
    }
    public static SetUpData getInstance(Context context){
        if(instance==null){
            instance=new SetUpData(context);
        }
        return  instance;
    }
    public void setCandoorinfo(int showinfo) {
       setIntValue(HConfig.can_ignore_doorinfo, showinfo);
    }

    public int getCandoorinfo() {
        return getIntValue(HConfig.can_ignore_doorinfo, Utility.STATUS_OFF);
    }

    public void setCanAirinfo(int showinfo) {
        setIntValue(CanDataBaseDecorder.AIR_INFO_SHOW, showinfo);
    }

    public int getCanAirinfo() {
        return getIntValue(CanDataBaseDecorder.AIR_INFO_SHOW, Utility.STATUS_ON);
    }

    public void setCanTempUnit(int tempUnit){
        MyContants.SYSTEM_TEMP_F = tempUnit;
        setIntValue(CanDataBaseDecorder.CAN_TEMP_UNIT, tempUnit);
    }

    public int getCanTempUnit(){
        return getIntValue(CanDataBaseDecorder.CAN_TEMP_UNIT, Utility.STATUS_OFF);
    }

    public void setCanRearAirWind(int show){
        setIntValue(CanDataBaseDecorder.AIR_SHOW_REAR_WINDOW, show);
    }

    public int getCanRearAirWind() {
        return getIntValue(CanDataBaseDecorder.AIR_SHOW_REAR_WINDOW, 0);
    }

    public void setPanoramainfo(int pInfo) {
        setIntValue(CanDataBaseDecorder.WHJ_PANORAMIC_VIEW, pInfo);
    }

    public int getPanoramainfo() {
        return getIntValue(CanDataBaseDecorder.WHJ_PANORAMIC_VIEW, CanDataBaseDecorder.default_radar_panoram_value);
    }
	
	 public void setDynamicLineDirection(int info) {
        setIntValue(dynamic_line_direction, info);
    }

    public int getDynamicLineDirection() {
        return getIntValue(dynamic_line_direction, Utility.STATUS_OFF);
    }
    public void setRadarInfo(int pInfo) {
        setIntValue(CanDataBaseDecorder.HIDE_RADAR_NAME_FLAG, pInfo);
    }

    public int getRadarInfo() {
        return getIntValue(CanDataBaseDecorder.HIDE_RADAR_NAME_FLAG, CanDataBaseDecorder.default_radar_disp_value);
    }

    public void setAirReverseInfo(int pInfo) {
        setIntValue(CanDataBaseDecorder.AIR_TEMP_REVERSE_FLAG, pInfo);
    }

    public int getAirReverseInfo() {
        return getIntValue(CanDataBaseDecorder.AIR_TEMP_REVERSE_FLAG, 0);
    }
    public void setAirFloatBtnInfo(int pInfo) {
        setIntValue(CanDataBaseDecorder.AIR_FLOAT_BTN_DISP, pInfo);
    }
    public int getAirFloatBtnInfo() {
        return getIntValue(CanDataBaseDecorder.AIR_FLOAT_BTN_DISP, CanDataBaseDecorder.default_air_float_btn);
    }

    public void setCameraFloatBtnInfo(int pInfo) {
        setIntValue(CanDataBaseDecorder.CAMERA_FLOAT_BTN_DISP, pInfo);
    }

    public int getCameraFloatBtnInfo() {
        return getIntValue(CanDataBaseDecorder.CAMERA_FLOAT_BTN_DISP, 0);
    }

    public void setParkRadarFlag(int pInfo) {
        setIntValue(CanDataBaseDecorder.PARK_RADAR, pInfo);
    }
    public int getParkRadarFlag() {
        return getIntValue(CanDataBaseDecorder.PARK_RADAR, CanDataBaseDecorder.default_park_radar_value);
    }

    public void setAirNavigationbarData(int pInfo) {
        setIntValue(CanDataBaseDecorder.AIR_NAVIGATIONBAR_DATA, pInfo);
    }

    public int getAirNavigationbarData() {
        return getIntValue(CanDataBaseDecorder.AIR_NAVIGATIONBAR_DATA, Utility.STATUS_ON);
    }

    public void setOutdoorTempbarData(int pInfo) {
        setIntValue(CanDataBaseDecorder.OUTDOOR_TEMP_SHOW, pInfo);
    }

    public int getOutdoorTempbarData() {
        return getIntValue(CanDataBaseDecorder.OUTDOOR_TEMP_SHOW, Utility.STATUS_ON);
    }

    public void setAirSerialCtrl(int pInfo) {
        setIntValue(CanDataBaseDecorder.AIR_SERIAL_CTRL_FLAG, pInfo);
    }

    public int getAirSerialCtrl() {
        return getIntValue(CanDataBaseDecorder.AIR_SERIAL_CTRL_FLAG, Utility.STATUS_OFF);
    }

    public int getCloseAvmDoor() {
        return getIntValue(CanDataBaseDecorder.CLOSE_AVM_DOOR_FLAG, Utility.STATUS_OFF);
    }

    public void setCloseAvmDoor(int pInfo) {
        setIntValue(CanDataBaseDecorder.CLOSE_AVM_DOOR_FLAG, pInfo);
    }

    public int getCloseRightVideo() {
        return getIntValue(CanDataBaseDecorder.CLOSE_RIGHT_VIDEO_FLAG, Utility.STATUS_OFF);
    }

    public void setCloseRightVideo(int pInfo) {
        setIntValue(CanDataBaseDecorder.CLOSE_RIGHT_VIDEO_FLAG, pInfo);
    }

    public int getOriginRearView() {
        return getIntValue(CanDataBaseDecorder.ORIGIN_REAR_VIEW, Utility.STATUS_OFF);
    }

    public void setOriginRearView(int originRearVaule) {
        setIntValue(CanDataBaseDecorder.ORIGIN_REAR_VIEW, originRearVaule);
    }

    public void setReverseLineValue(boolean bValue) {
        setIntValue(HConfig.rev_static_line, bValue ? Utility.STATUS_ON:Utility.STATUS_OFF);
    }

    public boolean getReverseLineValue() {
        return Utility.STATUS_ON==getIntValue(HConfig.rev_static_line, Utility.STATUS_OFF);
    }

    public void setDynamicReverseAuxLineValue(boolean bValue) {
        setIntValue(HConfig.rev_dynamic_line, bValue ? Utility.STATUS_ON:Utility.STATUS_OFF);
    }

    public boolean getDynamicReverseAuxLineValue() {
        return Utility.STATUS_ON==getIntValue(HConfig.rev_dynamic_line, Utility.STATUS_OFF);
    }
    public void setIllumineDetectValue(boolean bValue) {
        setIntValue(HConfig.headlight_setting, bValue ? Utility.STATUS_ON:Utility.STATUS_OFF);
    }

    public boolean getIllumineDetectValue() {
        int bValue = getIntValue(HConfig.headlight_setting, Utility.STATUS_ON);
        return Utility.STATUS_ON==bValue;
    }
    public void setCanPwminfo(int hideinfo) {
        setIntValue(HConfig.can_ignore_pwminfo, hideinfo);
    }

    public int getCanPwminfo() {
        return getIntValue(HConfig.can_ignore_pwminfo, Utility.STATUS_OFF);
    }
    /**
     * @return void
     * @Author C.Wong
     * @Description Used to Settings.System//TODO
     * @Date 上午11:13 19-3-6
     * @Param [key, value]
     **/
    private void setIntValue(String key, int value) {
        Settings.System.putInt(mContentResolver, key, value);
    }

    private int getIntValue(String key, int defValue) {
        return Settings.System.getInt(mContentResolver, key, defValue);
    }

    private void setStringValue(String key, String value) {
        Settings.System.putString(mContentResolver, key, value);
    }

    private String getStringValue(String key) {
        return Settings.System.getString(mContentResolver, key);
    }
}
