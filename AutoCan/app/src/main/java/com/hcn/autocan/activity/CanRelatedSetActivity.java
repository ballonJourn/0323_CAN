package com.hcn.autocan.activity;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.AirCtrlFloatWindowManager;
import com.hcn.autocan.hiworld.gm.setting.IMenuItem;
import com.hcn.autocan.hiworld.gm.setting.ISettingItem;
import com.hcn.autocan.hiworld.gm.setting.MenuItem;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.gm.setting.SettingItem;
import com.hcn.autocan.hiworld.gm.setting.SettingItemAdapter;
import com.hcn.autocan.service.CanService;
import com.hcn.canset.CansetActivity;
import com.hcn.keymap.DialogUtils;
import com.hcn.keymap.DoorMapActivity;
import com.hcn.keymap.KeyMapActivity;
import com.hcn.util.HCNConstants;
import com.hcn.util.SetUpData;
import com.hcn.util.SystemInfo;
import com.hcn.util.Util;
import com.hcn.util.Utility;
import com.hcn.util.VoiceCtrlContants;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import java.util.ArrayList;

/**
 * Created by lhr on 2019/9/7.
 */

public class CanRelatedSetActivity extends Activity implements  DialogUtils.i_dialog_click{

    private String TAG= MyContants.TAG+"CanRelatedSetActivity->";
    private ListView list_can_set;
    private SettingItemAdapter itemAdapter;
    private Context mContext;

    private DialogUtils dialogUtils=null;
    private SetUpData setupData;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.can_related_set_layout);
        mContext=this;
        dialogUtils=DialogUtils.getInstance();
        dialogUtils.init(CanRelatedSetActivity.this);
        dialogUtils.setDialogClickListener(this);
        setupData=SetUpData.getInstance(mContext);
        initMenu();

        list_can_set=(ListView)findViewById(R.id.list_can_set);
        itemAdapter=new SettingItemAdapter(mContext, allMenu.get(0).getSettingItem());
        list_can_set.setAdapter(itemAdapter);

        list_can_set.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                dialogUtils.showDialog(allMenu.get(0).getSettingItem(),i);
            }
        });

    }

    private ArrayList<IMenuItem> allMenu;
    private IMenuItem menuSetting ;
    ArrayList<ISettingItem> settingList;
    /**
     * 车门显示
     */
    ISettingItem item_door_ignore ;
    /**
     * pwm 屏蔽
     */
    ISettingItem item_shield_pwm;
    /**
     * 动态轨迹线控制
     */
    ISettingItem item_dynamic_lin;
    /**
     * 方控映射
     */
    ISettingItem item_key_map;
    /**
     * 车门映射
     */
    ISettingItem item_door_map;
    /**
     * 改装全景 隐藏倒车界面所有CAN相关信息
     */
    ISettingItem item_panorama;
	ISettingItem item_direction;
	
    /**
     * 雷达显示控制
     */
    ISettingItem item_radar_disp;
    /**
     * 空调温度左右对调
     */
    ISettingItem item_air_temp_reverse;
    /**
     * 悬浮球显示空调跳转
     */
    ISettingItem item_air_float_btn_disp;
    /**
     * 悬浮球显示360跳转
     */
    ISettingItem item_cam_float_btn_disp;
    /**
     * 泊车开关 ，默认为开  0 为默认状态。1为关闭。
     */
    ISettingItem item_park_radar;
    /**
     * 语音控制空调开关
     */
    ISettingItem item_voice_ctrl_air;
    /**
     * 竖屏状态栏空调数据显示
     */
    ISettingItem item_air_navigationbar_data ;

    /**
     * 竖屏空调器开关 开启第二路串口支持空调板
     */
    ISettingItem item_air_serial_ctrl;

    /**
     * 加装360 车门屏蔽 AC8257 才有
     */
    ISettingItem item_avm_door_close;

    /**
     * 屏蔽右视功能
     */
    ISettingItem item_right_video_close;

    /**
     * 空调显示
     */
    ISettingItem item_air_ignore ;

    /**
     * 温度单位设置
     */
    ISettingItem item_temp_unit;

    /**
     * 状态栏室外温度显示
     */
    ISettingItem item_outdoor_temp_data ;

    /**
     * 屏蔽后空调的弹窗显示
     */
    ISettingItem item_show_rear_airWindow;

    /**
     * 原车后视，解决后视没有静态轨迹线的问题
     */
    ISettingItem item_original_rear;

    String[][] str_off_on =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"", ""}};

    String[][] str_temp_unit =
            {{getStr(R.string.Centigrade), getStr(R.string.Fahrenheit)}
                    , {"", ""}};

    String[][] str_off_on_default =
            {{getStr(R.string.str_set_default),getStr(R.string.hw_gm_close)}
                    , {"",""}};
    String[][] str_null =
            {{"", ""}
              , {"", ""}};



    private void initMenu() {
        allMenu=new ArrayList<IMenuItem>();
        menuSetting = new MenuItem();
        settingList = new ArrayList<ISettingItem>();

        item_door_ignore = new SettingItem();
        item_shield_pwm = new SettingItem();
        item_dynamic_lin=new SettingItem();
        item_key_map= new SettingItem();
        item_door_map = new SettingItem();
        item_panorama = new SettingItem();
		item_direction=new SettingItem();
        item_radar_disp = new SettingItem();
        item_air_temp_reverse = new SettingItem();
        item_air_float_btn_disp = new SettingItem();
        item_cam_float_btn_disp = new SettingItem();
        item_park_radar=new SettingItem();
        item_voice_ctrl_air=new SettingItem();
        item_air_navigationbar_data = new SettingItem();
        item_outdoor_temp_data = new SettingItem();
        item_air_serial_ctrl =new SettingItem();
        item_avm_door_close=new SettingItem();
        item_right_video_close = new SettingItem();
        item_air_ignore = new SettingItem();
        item_temp_unit = new SettingItem();
        item_show_rear_airWindow = new SettingItem();
        item_original_rear = new SettingItem();
        //车门显示
        item_door_ignore.setItemTitle(getStr(R.string.str_show_door_info));
        item_door_ignore.setItemDialogStr(str_off_on);
        item_door_ignore.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);
        if(setupData.getCandoorinfo()==SetUpData.Utility.STATUS_OFF){
            item_door_ignore.setItemIndex(SetUpData.Utility.STATUS_OFF);
        }else{
            item_door_ignore.setItemIndex(SetUpData.Utility.STATUS_ON);
        }
        //屏蔽pwm
        item_shield_pwm.setItemTitle(getStr(R.string.str_shield_pwd));
        item_shield_pwm.setItemDialogStr(str_off_on);
        item_shield_pwm.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);
        if(setupData.getCanPwminfo()==SetUpData.Utility.STATUS_OFF){
            item_shield_pwm.setItemIndex(SetUpData.Utility.STATUS_OFF);
        }else{
            item_shield_pwm.setItemIndex(SetUpData.Utility.STATUS_ON);
        }
        //动态轨迹
        item_dynamic_lin.setItemTitle(getStr(R.string.str_dynamic_line));
        item_dynamic_lin.setItemDialogStr(str_off_on);
        item_dynamic_lin.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);
        if(setupData.getDynamicReverseAuxLineValue()){
            item_dynamic_lin.setItemIndex(SetUpData.Utility.STATUS_ON);
        }else{
            item_dynamic_lin.setItemIndex(SetUpData.Utility.STATUS_OFF);
        }
        //改装全景
        item_panorama.setItemTitle(getStr(R.string.str_shield_bc_view));
        item_panorama.setItemDialogStr(str_off_on);
        item_panorama.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);
        if(setupData.getPanoramainfo()==SetUpData.Utility.STATUS_ON){
            item_panorama.setItemIndex(SetUpData.Utility.STATUS_ON);
        }else{
            item_panorama.setItemIndex(SetUpData.Utility.STATUS_OFF);
        }
		        //动态轨迹反向 默认正向
        item_direction.setItemTitle(getStr(R.string.str_set_direction));
        item_direction.setItemDialogStr(str_off_on);
        item_direction.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);
        if(setupData.getDynamicLineDirection()==SetUpData.Utility.STATUS_ON){
            item_direction.setItemIndex(SetUpData.Utility.STATUS_ON);
        }else{
            item_direction.setItemIndex(SetUpData.Utility.STATUS_OFF);
        }
		
        //雷达显示 0 ：默认。1：隐藏雷达。
        item_radar_disp.setItemTitle(getStr(R.string.str_radar_disp));
        item_radar_disp.setItemDialogStr(str_off_on_default);
        item_radar_disp.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);
        item_radar_disp.setItemIndex(setupData.getRadarInfo());

        item_air_temp_reverse.setItemTitle(getStr(R.string.str_air_temp_reverse));
        item_air_temp_reverse.setItemDialogStr(str_off_on);
        item_air_temp_reverse.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);
        item_air_temp_reverse.setItemIndex(setupData.getAirReverseInfo());

        item_air_float_btn_disp.setItemTitle(getStr(R.string.str_air_float_btn));
        item_air_float_btn_disp.setItemDialogStr(str_off_on);
        item_air_float_btn_disp.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);
        item_air_float_btn_disp.setItemIndex(setupData.getAirFloatBtnInfo());

        item_cam_float_btn_disp.setItemTitle(getStr(R.string.str_camera_float_btn));
        item_cam_float_btn_disp.setItemDialogStr(str_off_on);
        item_cam_float_btn_disp.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);
        item_cam_float_btn_disp.setItemIndex(setupData.getCameraFloatBtnInfo());


        item_park_radar.setItemTitle(getStr(R.string.str_park_radar));
        item_park_radar.setItemDialogStr(str_off_on_default);
        item_park_radar.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);
        item_park_radar.setItemIndex(setupData.getParkRadarFlag());

        String str_value_ctrl_air= Utility.getSystemProperty(VoiceCtrlContants.KEY_VOICE_CTRL_AIR,"0");
        item_voice_ctrl_air.setItemTitle(getStr(R.string.str_voice_ctrl_air));
        item_voice_ctrl_air.setItemDialogStr(str_off_on);
        if(str_value_ctrl_air.equals("0")){
            item_voice_ctrl_air.setItemIndex(0);
        }else{
            item_voice_ctrl_air.setItemIndex(1);
        }

        item_air_navigationbar_data.setItemTitle(getStr(R.string.str_air_navigationbar_data));
        item_air_navigationbar_data.setItemDialogStr(str_off_on);
        item_air_navigationbar_data.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);
        item_air_navigationbar_data.setItemIndex(setupData.getAirNavigationbarData());

        //显示室外温度
        item_outdoor_temp_data.setItemTitle(getStr(R.string.str_outdoor_temp_data));
        item_outdoor_temp_data.setItemDialogStr(str_off_on);
        item_outdoor_temp_data.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);
        item_outdoor_temp_data.setItemIndex(setupData.getOutdoorTempbarData());

        item_temp_unit.setItemTitle(getStr(R.string.bnr_gz_unit_temp));
        item_temp_unit.setItemDialogStr(str_temp_unit);
        item_temp_unit.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);
        item_temp_unit.setItemIndex(setupData.getCanTempUnit());

        item_air_serial_ctrl.setItemTitle(getStr(R.string.str_air_board_port));
        item_air_serial_ctrl.setItemDialogStr(str_off_on);
        item_air_serial_ctrl.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);
        item_air_serial_ctrl.setItemIndex(setupData.getAirSerialCtrl());

        item_avm_door_close.setItemTitle(getStr(R.string.str_avm_door_close));
        item_avm_door_close.setItemDialogStr(str_off_on);
        item_avm_door_close.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);
        item_avm_door_close.setItemIndex(setupData.getCloseAvmDoor());

        item_right_video_close.setItemTitle(getStr(R.string.str_close_right_video));
        item_right_video_close.setItemDialogStr(str_off_on);
        item_right_video_close.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);
        item_right_video_close.setItemIndex(setupData.getCloseRightVideo());

        //方控映射
        item_key_map.setItemTitle(getStr(R.string.str_can_key_map));
        item_key_map.setItemDialogStr(str_null);
        item_key_map.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);
        item_key_map.setShowValue("");
        //车门对调
        item_door_map.setItemTitle(getStr(R.string.str_door_map));
        item_door_map.setItemDialogStr(str_null);
        item_door_map.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);
        item_door_map.setShowValue("");

        item_air_ignore.setItemTitle(getStr(R.string.str_show_air_info));
        item_air_ignore.setItemDialogStr(str_off_on);
        item_air_ignore.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);
        if(setupData.getCanAirinfo()==SetUpData.Utility.STATUS_OFF){
            item_air_ignore.setItemIndex(SetUpData.Utility.STATUS_OFF);
        }else{
            item_air_ignore.setItemIndex(SetUpData.Utility.STATUS_ON);
        }

        item_show_rear_airWindow.setItemTitle(getStr(R.string.str_rear_air_window_tip));
        item_show_rear_airWindow.setItemDialogStr(str_off_on);
        item_show_rear_airWindow.setItemIndex(setupData.getCanRearAirWind());

        item_original_rear.setItemTitle(getStr(R.string.str_original_car_rear));
        item_original_rear.setItemDialogStr(str_off_on);
        item_original_rear.setItemIndex(setupData.getOriginRearView());

        //添加item 到list
        settingList.add(item_door_ignore);
        settingList.add(item_air_ignore);
        settingList.add(item_shield_pwm);
        settingList.add(item_dynamic_lin);
        settingList.add(item_panorama);
		settingList.add(item_direction);
        settingList.add(item_radar_disp);
        settingList.add(item_air_temp_reverse);
        settingList.add(item_air_float_btn_disp);
        settingList.add(item_cam_float_btn_disp);
        settingList.add(item_park_radar);
        settingList.add(item_voice_ctrl_air);
        settingList.add(item_outdoor_temp_data);
        settingList.add(item_temp_unit);
        settingList.add(item_show_rear_airWindow);
        settingList.add(item_original_rear);

        if(Util.isPort()){
            settingList.add(item_air_navigationbar_data);
            settingList.add(item_air_serial_ctrl);
        }
        if(SystemInfo.getInstance().isAC8257()){
            settingList.add(item_avm_door_close);
        }
        settingList.add(item_right_video_close);
        settingList.add(item_key_map);
        settingList.add(item_door_map);

        menuSetting.setMenuTitle(getStr(R.string.hw_gm_light_setting));
        menuSetting.setSettingItem(settingList);
        allMenu = dialogUtils.addToMenu(allMenu, menuSetting);

    }
    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        if (iSettingItem.getItemTitle().equals(getStr(R.string.str_show_door_info))) {
            item_door_ignore.setItemIndex(which);
            setupData.setCandoorinfo(which);
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_shield_pwd))){
            item_shield_pwm.setItemIndex(which);
            setupData.setCanPwminfo(which);
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_dynamic_line))){
            item_dynamic_lin.setItemIndex(which);
            setupData.setDynamicReverseAuxLineValue(which==1);
            Utility.setSystemProperty(HCNConstants.DYNAMIC_LINE_ANGLE, "0");
            Util.setProperties();
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_can_key_map))){
           Intent intent_key=new Intent(mContext, KeyMapActivity.class);
           startActivity(intent_key);
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_door_map))){
            Intent intent_door=new Intent(mContext, DoorMapActivity.class);
            startActivity(intent_door);
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_shield_bc_view))){
            item_panorama.setItemIndex(which);
            setupData.setPanoramainfo(which);
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_set_direction))){
            item_direction.setItemIndex(which);
            setupData.setDynamicLineDirection(which);
        }
		else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_radar_disp))){
            item_radar_disp.setItemIndex(which);
            setupData.setRadarInfo(which);
            resetCan();
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_air_temp_reverse))){
            item_air_temp_reverse.setItemIndex(which);
            setupData.setAirReverseInfo(which);
            resetCan();
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_air_float_btn))){
            if(which==1){
                item_air_float_btn_disp.setItemIndex(which);
                setupData.setAirFloatBtnInfo(which);
                Util.showAirCtrlFloatWin();
            }else if(which==0){
                Log.i(TAG,"which in air "+which);
                Util.hideAirCtrlWin();
                item_air_float_btn_disp.setItemIndex(which);
                setupData.setAirFloatBtnInfo(which);
            }
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_camera_float_btn))){
            if(which==1){
                item_cam_float_btn_disp.setItemIndex(which);
                setupData.setCameraFloatBtnInfo(which);
                Util.showCameraCtrlFloatWin();
            }else if(which==0){
                Log.i(TAG,"which in camera "+which);
                Util.hideCameraCtrlWin();
                item_cam_float_btn_disp.setItemIndex(which);
                setupData.setCameraFloatBtnInfo(which);
            }
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_air_navigationbar_data))){
            item_air_navigationbar_data.setItemIndex(which);
            setupData.setAirNavigationbarData(which);
            Util.sendAirNavigationbarData(which);
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_outdoor_temp_data))){
            item_outdoor_temp_data.setItemIndex(which);
            setupData.setOutdoorTempbarData(which);
            Util.sendOutDoorTempShowData(which);
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_air_board_port))){
            item_air_serial_ctrl.setItemIndex(which);
            setupData.setAirSerialCtrl(which);
            resetCan();
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_avm_door_close))){
		   if(which==1){
               Util.cleanAvmDoor();
           }
            item_avm_door_close.setItemIndex(which);
            setupData.setCloseAvmDoor(which);
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_close_right_video))){
            item_right_video_close.setItemIndex(which);
            setupData.setCloseRightVideo(which);
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_park_radar))){
            item_park_radar.setItemIndex(which);
            setupData.setParkRadarFlag(which);
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.bnr_gz_unit_temp))){
            item_temp_unit.setItemIndex(which);
            setupData.setCanTempUnit(which);
            resetCan();
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_rear_air_window_tip))){
            item_show_rear_airWindow.setItemIndex(which);
            setupData.setCanRearAirWind(which);
        }
        else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_voice_ctrl_air))){
             item_voice_ctrl_air.setItemIndex(which);
             if(which==0){
                 Utility.setSystemProperty(VoiceCtrlContants.KEY_VOICE_CTRL_AIR,"0");
             }else {
                 Utility.setSystemProperty(VoiceCtrlContants.KEY_VOICE_CTRL_AIR,"1");
             }
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_show_air_info))) {
            item_air_ignore.setItemIndex(which);
            setupData.setCanAirinfo(which);
        } else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_original_car_rear))){
            item_original_rear.setItemIndex(which);
            setupData.setOriginRearView(which);
        }
        itemAdapter.notifyDataSetChanged();
    }

    private AirCtrlFloatWindowManager mAirFloatWindowManager;
    @Override
    public void callBackSetClickRight(ISettingItem iSettingItem) {

    }

    @Override
    public void callBackSetClickLeft(ISettingItem iSettingItem) {

    }

    public String getStr(int str_id) {
        return CanApp.GetInstance().getApplicationContext().getResources().getString(str_id);
    }

    private void resetCan(){
        Intent intent=new Intent();
        intent.setComponent(new ComponentName(getPackageName(),CanService.class.getName()));
        stopService(intent);
        if (CanApp.getCanBusType()!=0) {
            Intent i = new Intent(this, CanService.class);
            Util.startServiceDependOnSDK(i);
        }
        if(CanApp.GetInstance().getActivity()!=null) {
            CanApp.GetInstance().getActivity().finish();
        }
    }
}
