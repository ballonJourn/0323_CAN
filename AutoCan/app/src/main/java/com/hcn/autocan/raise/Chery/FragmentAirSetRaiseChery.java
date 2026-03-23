package com.hcn.autocan.raise.Chery;

import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.HCNConstants;
import com.hcn.util.Util;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnTouchListener;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

/**
睿志诚奇瑞前装定制
 eCBT_RAISE_CHERY_21Ruihu3X_customed = 6615

 专用UI界面。实车了的 不允许修改。
 */
public class FragmentAirSetRaiseChery extends BaseFragment implements OnTouchListener, OnClickListener {

    private String TAG = MyContants.TAG + "air set all->";
    private CanDataBaseDecorder myDecoder;
    private CanAirWindowDisp airWin;
    private CanAirWindowDisp airWin_rear;
    private LinearLayout air_layout_front;
    private LinearLayout air_layout_rear;
    private ImageButton air_set_rear;
    private ImageButton air_set_front;
    private IAir air_obj = null; //用于刷新UI
    private IAir air_obj_rear = null; //用于刷新UI

    TextView mAir_set_left_t_show = null;
    TextView mAir_set_left_t_show_rear = null;
    ImageButton mAir_set_left_t_add = null;
    ImageButton mAir_set_left_t_dec = null;
    ImageButton mAir_set_fan_dec = null;
    ImageView mAir_set_fan_view = null;
    ImageButton mAir_set_fan_add = null;
    ImageView mAir_set_fan_view_rear = null;
    ImageButton mAir_set_left_t_add_rear = null;
    ImageButton mAir_set_left_t_dec_rear = null;
    ImageButton mAir_set_right_t_add_rear = null;
    ImageButton mAir_set_right_t_dec_rear = null;
    ImageButton mAir_set_fan_dec_rear = null;
    ImageButton mAir_set_fan_add_rear = null;
    ImageButton mAir_set_left_heat = null;
    ImageButton air_set_rear_lock = null;
    ImageButton air_set_left_chair_wind = null;
    ImageButton air_set_right_chair_wind = null;
    ImageButton mAir_set_cycle_btn = null;
    ImageButton air_set_steer_heat_rank = null;
    ImageButton mAir_set_cycle_btn_rear = null;
    ImageButton air_set_mode_rear = null;
    ImageButton mAir_set_WindIntensity = null;
    ImageButton air_set_auto_level = null;
    ImageButton mAir_set_wind_mode = null;
    ImageButton mAir_set_wind_mode_rear = null;
    ImageButton mAir_set_right_heat = null;
    ImageButton mAir_set_up_1_btn = null;
    ImageButton mAir_set_up_2_btn = null;
    ImageButton mAir_set_down_1_btn = null;
    ImageButton mAir_set_down_2_btn = null;
    ImageButton mAir_set_right_t_add = null;
    TextView mAir_set_right_t_show = null;
    ImageButton mAir_set_right_t_dec = null;
    ImageButton mAir_set_air_off_on = null;
    ImageButton mAir_set_dual = null;
    ImageButton mAir_set_sync = null;
    ImageButton mAir_set_info = null;
    ImageButton mAir_set_filter = null;
    ImageButton mAir_set_nanoe = null;
    ImageButton mAir_set_autoswing = null;
    ImageButton air_set_steer = null;
    ImageButton air_set_heat = null;
    ImageButton air_set_steer_heat = null;
    ImageButton air_set_mode_add = null;
    ImageButton air_set_mode_sub = null;
    ImageButton air_set_soft = null;
    ImageButton air_set_nomal = null;
    ImageButton air_set_fast = null;
    ImageButton air_set_follower = null;
    ImageButton air_set_windice = null;
    ImageButton air_set_rest = null;
    ImageButton mAir_set_auto = null;
    ImageButton mAir_aqs = null;
    ImageButton mAir_set_ac = null;
    ImageButton mAir_set_ac_max = null;
    ImageButton mAir_set_my_temp = null;
    ImageButton mAir_set_front_glass = null;
    ImageButton mAir_set_back_mirror = null;
    ImageButton mAir_set_ptc = null;
    ImageButton mAir_set_uvc = null;
    ImageButton air_set_cool = null;
    ImageButton mAir_set_aar = null;
    ImageButton mAir_set_beep = null;
    ImageButton mAir_set_comfort = null;
    ImageButton mAir_set_max_front = null;
    ImageButton mAir_set_fornt_heat = null;
    ImageButton air_set_fornt_heat_sp = null;
    ImageButton mAir_set_back_heat = null;
    ImageButton air_set_ion = null;
    ImageButton air_set_eco = null;
    ImageButton air_set_zone = null;
    ImageButton air_set_sync = null;
    ImageButton air_manual = null;
    ImageButton air_set_inner_cycle = null;
    ImageButton air_set_out_cycle = null;
    ImageButton mAir_set_up_btn = null;
    ImageButton mAir_set_horizontal_btn = null;
    ImageButton mAir_set_down_btn = null;
    ImageButton mAir_set_left_waist = null;
    ImageButton mAir_set_left_massage = null;
    ImageButton mAir_set_right_waist = null;
    ImageButton mAir_set_right_massage = null;

    ImageButton air_set_wind_pall_down = null;
    ImageButton air_set_wind_up_down = null;
    ImageButton air_set_wind_up_horizontal = null;
    TextView mAir_set_right_t_show_rear = null;
    ImageButton mAir_set_dec_rear_t = null;
    TextView mAir_set_rear_t_show = null;
    ImageButton mAir_set_add_rear_t = null;
    ImageButton mAir_set_ac_cycle = null;
    ImageButton mAir_set_fen_level = null;
    ImageButton mAir_set_wind_up = null;
    ImageButton mAir_set_wind_down = null;
    ImageButton mAir_set_wind_palle = null; //平行送风

    ImageButton mAir_set_air_off_on_rear = null;
    ImageButton mAir_set_lock_rear = null;
    ImageButton mAir_set_dual_rear = null;
    ImageButton mAir_set_auto_rear = null;
    //		ImageButton mAir_set_ac_rear = null;
//		ImageButton mAir_set_ac_max_rear = null;
//		ImageButton mAir_set_fornt_heat_rear = null; 
//		ImageButton mAir_set_back_heat_rear = null; 
    ImageButton mAir_set_up_btn_rear = null;
    ImageButton mAir_set_horizontal_btn_rear = null;
    ImageButton mAir_set_down_btn_rear = null;
    ImageButton air_set_wind_pall_down_rear = null;
    ImageButton air_set_wind_up_down_rear = null;
    ImageButton mAir_set_sync_rear = null;
    ImageButton mAir_set_steer_rear = null;

    ImageButton mAir_set_fen_level_rear = null;
    ImageButton mAir_set_wind_up_rear = null;
    ImageButton mAir_set_wind_down_rear = null;
    ImageButton mAir_set_wind_palle_rear = null; //平行送风
    ImageButton mAir_set_wind_mode_right;
    ImageButton mAir_set_wind_mode_left;
    ImageButton mAir_set_refrigeration;
    ImageButton air_set_cycle_auto;
    ImageButton air_set_quality = null;
    ImageButton btn_temp;
    ImageButton air_set_rear_switch;
    View mFan_8 = null;
    View mFan_12 = null;
    ImageButton mAir_set_fan_dec12 = null;
    ImageButton mAir_set_fan_add12 = null;
    ImageButton mAir_set_auto_upper_vent = null;
    ProgressBar mAir_set_fan_view12 = null;

    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        if (Util.isSupportPortSecondSerialCtrl()
                && CanApp.GetInstance().getCanService().getBaseSecondDecorder() != null) {
            myDecoder = CanApp.GetInstance().getCanService().getBaseSecondDecorder();
        } else {
            myDecoder = CanApp.GetInstance().getCanService().getBaseDecorder();
        }
        air_obj = myDecoder.getAirBean();
        air_obj_rear = myDecoder.getAirBean_rear();
        airWin = myDecoder.getAirWindow();
        airWin_rear = myDecoder.getAirWindow_rear();

        return R.layout.layout_air_chery_before_market;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        //根据ID 隐藏 特定功能
        updateBtnUI();
        initAir();
        UpdateAirUI();

        /**
         * 不为空 则表示有后座空调功能
         */
        if (air_obj_rear != null) {
          //  initRearAir();
          //  UpdateAirUI_Rear();
        }
    }

    public void updateBtnUI() {
        if (air_obj.getInvisibleID() != null) {
            for (int i = 0; i < air_obj.getInvisibleID().length; i++) {
                btn_temp = (ImageButton) findViewById(air_obj.getInvisibleID()[i]);
                btn_temp.setVisibility(View.GONE);
            }
        }
        if (air_obj.getVisibleID() != null) {
            for (int i = 0; i < air_obj.getVisibleID().length; i++) {
                btn_temp = (ImageButton) findViewById(air_obj.getVisibleID()[i]);
                if (btn_temp != null) {
                    btn_temp.setVisibility(View.VISIBLE);
                }
            }
        }

        if (air_obj.getInvisibleID_REAR() != null) {
            for (int i = 0; i < air_obj.getInvisibleID_REAR().length; i++) {
                btn_temp = (ImageButton) findViewById(air_obj.getInvisibleID_REAR()[i]);
                btn_temp.setVisibility(View.GONE);
            }
        }

        if (air_obj != null && air_obj.getVisibleID_REAR() != null) {
            for (int i = 0; i < air_obj.getVisibleID_REAR().length; i++) {
                btn_temp = (ImageButton) findViewById(air_obj.getVisibleID_REAR()[i]);
                btn_temp.setVisibility(View.VISIBLE);
            }
        }
    }

    public void initAir() {
//        air_layout_front = (LinearLayout) findViewById(R.id.air_layout_front);
//        air_layout_rear = (LinearLayout) findViewById(R.id.air_layout_rear);
//        air_set_rear = (ImageButton) findViewById(R.id.air_set_rear);
//        air_set_front = (ImageButton) findViewById(R.id.air_set_front);
//        air_set_rear.setOnClickListener(new OnClickListener() {
//
//            @Override
//            public void onClick(View v) {
//                air_layout_front.setVisibility(View.GONE);
//                air_layout_rear.setVisibility(View.VISIBLE);
//            }
//        });
//
//        air_set_front.setOnClickListener(new OnClickListener() {
//
//            @Override
//            public void onClick(View v) {
//                // TODO Auto-generated method stub
//
//                air_layout_front.setVisibility(View.VISIBLE);
//                air_layout_rear.setVisibility(View.GONE);
//            }
//        });

        mAir_set_left_t_add = (ImageButton) findViewById(R.id.air_set_left_t_add);
        initListener(mAir_set_left_t_add);

        mAir_set_left_t_add_rear = (ImageButton) findViewById(R.id.air_set_left_t_add_rear);
        initListener(mAir_set_left_t_add_rear);

        mAir_set_left_t_show = (TextView) findViewById(R.id.air_set_left_t_show);

        mAir_set_left_t_dec = (ImageButton) findViewById(R.id.air_set_left_t_dec);
        initListener(mAir_set_left_t_dec);

        mAir_set_fan_dec = (ImageButton) findViewById(R.id.air_set_fan_dec);
        initListener(mAir_set_fan_dec);

        mAir_set_front_glass = (ImageButton) findViewById(R.id.air_set_front_glass);
        initListener(mAir_set_front_glass);

        mAir_set_back_mirror = (ImageButton) findViewById(R.id.air_set_back_mirror);
        initListener(mAir_set_back_mirror);

        mAir_set_left_t_dec_rear = (ImageButton) findViewById(R.id.air_set_left_t_dec_rear);
        initListener(mAir_set_left_t_dec_rear);

        mAir_set_right_t_add_rear = (ImageButton) findViewById(R.id.air_set_right_t_add_rear);
        initListener(mAir_set_right_t_add_rear);

        mAir_set_right_t_dec_rear = (ImageButton) findViewById(R.id.air_set_right_t_dec_rear);
        initListener(mAir_set_right_t_dec_rear);

        mAir_set_fan_dec_rear = (ImageButton) findViewById(R.id.air_set_fan_dec_rear);
        initListener(mAir_set_fan_dec_rear);

        mAir_set_fan_view = (ImageView) findViewById(R.id.air_set_fan_view);
        mAir_set_fan_view_rear = (ImageView) findViewById(R.id.air_set_fan_view_rear);


        mAir_set_fan_add = (ImageButton) findViewById(R.id.air_set_fan_add);
        initListener(mAir_set_fan_add);

        mAir_set_fan_add_rear = (ImageButton) findViewById(R.id.air_set_fan_add_rear);
        initListener(mAir_set_fan_add_rear);

        mFan_8 = findViewById(R.id.air_set_fun_layout_8);
        mFan_12 = findViewById(R.id.air_set_fun_layout_12);
        if (air_obj.getWindLevMax() > 8) {
            if (mFan_8 != null && mFan_12 != null) {
                mFan_8.setVisibility(View.GONE);
                mFan_12.setVisibility(View.VISIBLE);
            }
        }

        mAir_set_fan_view12 = (ProgressBar) findViewById(R.id.air_set_fan_view12);

        mAir_set_fan_add12 = (ImageButton) findViewById(R.id.air_set_fan_add12);
        initListener(mAir_set_fan_add12);

        mAir_set_fan_dec12 = (ImageButton) findViewById(R.id.air_set_fan_dec12);
        initListener(mAir_set_fan_dec12);

        mAir_set_left_heat = (ImageButton) findViewById(R.id.air_set_left_heat);
        initListener(mAir_set_left_heat);

        air_set_left_chair_wind = (ImageButton) findViewById(R.id.air_set_left_chair_wind);
        initListener(air_set_left_chair_wind);


        air_set_right_chair_wind = (ImageButton) findViewById(R.id.air_set_right_chair_wind);
        initListener(air_set_right_chair_wind);

        mAir_set_left_waist = (ImageButton) findViewById(R.id.air_set_left_waist);
        initListener(mAir_set_left_waist);

        mAir_set_right_waist = (ImageButton) findViewById(R.id.air_set_right_waist);
        initListener(mAir_set_right_waist);

        mAir_set_left_massage = (ImageButton) findViewById(R.id.air_set_left_massage);
        initListener(mAir_set_left_massage);

        mAir_set_right_massage = (ImageButton) findViewById(R.id.air_set_right_massage);
        initListener(mAir_set_right_massage);

        mAir_set_cycle_btn = (ImageButton) findViewById(R.id.air_set_cycle_btn);
        initListener(mAir_set_cycle_btn);

        mAir_set_cycle_btn_rear = (ImageButton) findViewById(R.id.air_set_cycle_btn_rear);
        initListener(mAir_set_cycle_btn_rear);

        air_set_steer_heat_rank = (ImageButton) findViewById(R.id.air_set_steer_heat_rank);
        initListener(air_set_steer_heat_rank);

        air_set_mode_rear = (ImageButton) findViewById(R.id.air_set_mode_rear);
        initListener(air_set_mode_rear);

        mAir_set_WindIntensity = (ImageButton) findViewById(R.id.air_set_WindIntensity);
        initListener(mAir_set_WindIntensity);

        air_set_auto_level = (ImageButton) findViewById(R.id.air_set_auto_level);
        initListener(air_set_auto_level);

        mAir_set_wind_mode = (ImageButton) findViewById(R.id.air_set_wind_mode);
        initListener(mAir_set_wind_mode);

        mAir_set_wind_mode_rear = (ImageButton) findViewById(R.id.air_set_wind_mode_rear);
        initListener(mAir_set_wind_mode_rear);

        air_set_rear_lock = (ImageButton) findViewById(R.id.air_set_rear_lock);
        initListener(air_set_rear_lock);

        mAir_set_right_heat = (ImageButton) findViewById(R.id.air_set_right_heat);
        initListener(mAir_set_right_heat);

        mAir_set_up_1_btn = (ImageButton) findViewById(R.id.air_set_up_1_btn);
        initListener(mAir_set_up_1_btn);

        mAir_set_up_2_btn = (ImageButton) findViewById(R.id.air_set_up_2_btn);
        initListener(mAir_set_up_2_btn);

        mAir_set_down_1_btn = (ImageButton) findViewById(R.id.air_set_down_1_btn);
        initListener(mAir_set_down_1_btn);

        mAir_set_down_2_btn = (ImageButton) findViewById(R.id.air_set_down_2_btn);
        initListener(mAir_set_down_2_btn);

        mAir_set_right_t_add = (ImageButton) findViewById(R.id.air_set_right_t_add);
        initListener(mAir_set_right_t_add);

        mAir_set_right_t_show = (TextView) findViewById(R.id.air_set_right_t_show);
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OUDI_DONGFENG_19AX7_20YX) {
            mAir_set_right_t_show.setTextSize(24);
        }


        mAir_set_right_t_dec = (ImageButton) findViewById(R.id.air_set_right_t_dec);
        initListener(mAir_set_right_t_dec);

        mAir_set_air_off_on = (ImageButton) findViewById(R.id.air_set_air_off_on);
        initListener(mAir_set_air_off_on);

        air_set_steer = (ImageButton) findViewById(R.id.air_set_steer);
        initListener(air_set_steer);

        air_set_steer_heat = (ImageButton) findViewById(R.id.air_set_steer_heat);
        initListener(air_set_steer_heat);

        air_set_heat = (ImageButton) findViewById(R.id.air_set_heat);
        initListener(air_set_heat);

        air_set_mode_add = (ImageButton) findViewById(R.id.air_set_mode_add);
        initListener(air_set_mode_add);

        air_set_mode_sub = (ImageButton) findViewById(R.id.air_set_mode_sub);
        initListener(air_set_mode_sub);

        air_set_soft = (ImageButton) findViewById(R.id.air_set_soft);
        initListener(air_set_soft);

        air_set_nomal = (ImageButton) findViewById(R.id.air_set_nomal);
        initListener(air_set_nomal);

        air_set_fast = (ImageButton) findViewById(R.id.air_set_fast);
        initListener(air_set_fast);

        air_set_follower = (ImageButton) findViewById(R.id.air_set_follower);
        initListener(air_set_follower);

        air_set_windice = (ImageButton) findViewById(R.id.air_set_windIce);
        initListener(air_set_windice);

        air_set_rest = (ImageButton) findViewById(R.id.air_set_rest);
        initListener(air_set_rest);

        air_set_cycle_auto = (ImageButton) findViewById(R.id.air_set_cycle_auto);
        initListener(air_set_cycle_auto);

        mAir_set_dual = (ImageButton) findViewById(R.id.air_set_dual);
        initListener(mAir_set_dual);

        air_set_rear_switch = (ImageButton) findViewById(R.id.air_set_rear_switch);
        initListener(air_set_rear_switch);

        mAir_set_sync = (ImageButton) findViewById(R.id.air_set_sync);
        initListener(mAir_set_sync);

        mAir_set_filter = (ImageButton) findViewById(R.id.air_set_filter);
        mAir_set_filter.setSelected(true);
        initListener(mAir_set_filter);

        mAir_set_nanoe = (ImageButton) findViewById(R.id.air_set_nanoe);
        mAir_set_nanoe.setSelected(true);
        initListener(mAir_set_nanoe);

        mAir_set_autoswing = (ImageButton) findViewById(R.id.air_set_auto_swing);
        mAir_set_autoswing.setSelected(true);
        initListener(mAir_set_autoswing);

        mAir_set_info = (ImageButton) findViewById(R.id.air_set_info);
        initListener(mAir_set_info);

        mAir_set_wind_up = (ImageButton) findViewById(R.id.air_set_wind_up);
        initListener(mAir_set_wind_up);

        mAir_set_wind_down = (ImageButton) findViewById(R.id.air_set_wind_down);
        initListener(mAir_set_wind_down);

        mAir_set_wind_palle = (ImageButton) findViewById(R.id.air_set_wind_palle);
        initListener(mAir_set_wind_palle);

        air_set_wind_pall_down = (ImageButton) findViewById(R.id.air_set_wind_pall_down);
        initListener(air_set_wind_pall_down);

        air_set_wind_up_down = (ImageButton) findViewById(R.id.air_set_wind_up_down);
        initListener(air_set_wind_up_down);

        air_set_wind_up_horizontal = (ImageButton) findViewById(R.id.air_set_wind_up_horizontal);
        initListener(air_set_wind_up_horizontal);

        mAir_set_auto = (ImageButton) findViewById(R.id.air_set_auto);
        initListener(mAir_set_auto);

        mAir_aqs = (ImageButton) findViewById(R.id.air_aqs);
        initListener(mAir_aqs);

        mAir_set_ac = (ImageButton) findViewById(R.id.air_set_ac);
        initListener(mAir_set_ac);

        mAir_set_ac_max = (ImageButton) findViewById(R.id.air_set_ac_max);
        initListener(mAir_set_ac_max);

        mAir_set_my_temp = (ImageButton) findViewById(R.id.air_set_my_temp);
        initListener(mAir_set_my_temp);

        mAir_set_ptc = (ImageButton) findViewById(R.id.air_set_ptc);
        initListener(mAir_set_ptc);

        mAir_set_uvc = (ImageButton) findViewById(R.id.air_set_uvc);
        initListener(mAir_set_uvc);

        air_set_cool = (ImageButton) findViewById(R.id.air_set_cool);
        initListener(air_set_cool);

        mAir_set_aar = (ImageButton) findViewById(R.id.air_set_aar);
        initListener(mAir_set_aar);

        mAir_set_beep = (ImageButton) findViewById(R.id.air_set_beep);
        initListener(mAir_set_beep);

        mAir_set_comfort = (ImageButton) findViewById(R.id.air_set_comfort);
        initListener(mAir_set_comfort);

        mAir_set_max_front = (ImageButton) findViewById(R.id.air_set_max_front);
        initListener(mAir_set_max_front);

        air_set_fornt_heat_sp = (ImageButton) findViewById(R.id.air_set_fornt_heat_sp);
        initListener(air_set_fornt_heat_sp);


        mAir_set_fornt_heat = (ImageButton) findViewById(R.id.air_set_fornt_heat);
        initListener(mAir_set_fornt_heat);

        mAir_set_back_heat = (ImageButton) findViewById(R.id.air_set_back_heat);
        initListener(mAir_set_back_heat);

        air_set_sync = (ImageButton) findViewById(R.id.air_set_sync);
        initListener(air_set_sync);

        air_manual = (ImageButton) findViewById(R.id.air_manual);
        initListener(air_manual);

        air_set_ion = (ImageButton) findViewById(R.id.air_set_ion);
        initListener(air_set_ion);

        air_set_eco = (ImageButton) findViewById(R.id.air_set_eco);
        initListener(air_set_eco);

        air_set_zone = (ImageButton) findViewById(R.id.air_set_zone);
        initListener(air_set_zone);

        air_set_quality = (ImageButton) findViewById(R.id.air_set_quality);
        initListener(air_set_quality);

        air_set_out_cycle = (ImageButton) findViewById(R.id.air_set_out_cycle);
        initListener(air_set_out_cycle);

        air_set_inner_cycle = (ImageButton) findViewById(R.id.air_set_inner_cycle);
        initListener(air_set_inner_cycle);

        mAir_set_wind_mode_right = (ImageButton) findViewById(R.id.air_set_wind_mode_right);
        initListener(mAir_set_wind_mode_right);

        mAir_set_wind_mode_left = (ImageButton) findViewById(R.id.air_set_wind_mode_left);
        initListener(mAir_set_wind_mode_left);

        mAir_set_auto_upper_vent = (ImageButton)findViewById(R.id.air_set_auto_upper_vent);
        initListener(mAir_set_auto_upper_vent);

        mAir_set_refrigeration = (ImageButton) findViewById(R.id.air_set_refrigeration);
        initListener(mAir_set_refrigeration);
    }
    private void initListener(ImageButton btn){
        if(btn != null){
            btn.setOnClickListener(this);
            btn.setOnTouchListener(this);
        }
    }

    public void initRearAir() {

        mAir_set_left_t_add_rear = (ImageButton) findViewById(R.id.air_set_left_t_add_rear);
        initListener(mAir_set_left_t_add_rear);

        mAir_set_left_t_show_rear = (TextView) findViewById(R.id.air_set_left_t_show_rear);
        mAir_set_right_t_show_rear = (TextView) findViewById(R.id.air_set_right_t_show_rear);

        mAir_set_left_t_dec_rear = (ImageButton) findViewById(R.id.air_set_left_t_dec_rear);
        initListener(mAir_set_left_t_dec_rear);

        mAir_set_fan_dec_rear = (ImageButton) findViewById(R.id.air_set_fan_dec_rear);
        initListener(mAir_set_fan_dec_rear);

        mAir_set_fan_view_rear = (ImageView) findViewById(R.id.air_set_fan_view_rear);
        mAir_set_fan_add_rear = (ImageButton) findViewById(R.id.air_set_fan_add_rear);
        initListener(mAir_set_fan_add_rear);

        mAir_set_cycle_btn_rear = (ImageButton) findViewById(R.id.air_set_cycle_btn_rear);
        initListener(mAir_set_cycle_btn_rear);

        mAir_set_wind_mode_rear = (ImageButton) findViewById(R.id.air_set_wind_mode_rear);
        initListener(mAir_set_wind_mode_rear);


        mAir_set_air_off_on_rear = (ImageButton) findViewById(R.id.air_set_air_off_on_rear);
        initListener(mAir_set_air_off_on_rear);

        mAir_set_lock_rear = (ImageButton) findViewById(R.id.air_set_air_lock_rear);
        initListener(mAir_set_lock_rear);

        mAir_set_dual_rear = (ImageButton) findViewById(R.id.air_set_dual_rear);
        initListener(mAir_set_dual_rear);

        mAir_set_sync_rear = (ImageButton) findViewById(R.id.air_set_sync_rear);
        initListener(mAir_set_sync_rear);

        mAir_set_steer_rear = (ImageButton) findViewById(R.id.air_set_steer_rear);
        initListener(mAir_set_steer_rear);

        mAir_set_wind_up_rear = (ImageButton) findViewById(R.id.air_set_wind_up_rear);
        initListener(mAir_set_wind_up_rear);

        mAir_set_wind_down_rear = (ImageButton) findViewById(R.id.air_set_wind_down_rear);
        initListener(mAir_set_wind_down_rear);

        mAir_set_wind_palle_rear = (ImageButton) findViewById(R.id.air_set_wind_palle_rear);
        initListener(mAir_set_wind_palle_rear);

        air_set_wind_pall_down_rear = (ImageButton) findViewById(R.id.air_set_wind_pall_down_rear);
        initListener(air_set_wind_pall_down_rear);

        air_set_wind_up_down_rear = (ImageButton) findViewById(R.id.air_set_wind_up_down_rear);
        initListener(air_set_wind_up_down_rear);

        mAir_set_auto_rear = (ImageButton) findViewById(R.id.air_set_auto_rear);
        initListener(mAir_set_auto_rear);

    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub
        if (airWin != null) {
            airWin.mCanShowAirWindow = false;
            airWin.HideMsg();
        }
        if (airWin_rear != null) {
            airWin_rear.mCanShowAirWindow = false;
            airWin_rear.HideMsg();
        }
    }

    @Override
    public void onStart() {
        // TODO Auto-generated method stub
        super.onStart();
        airWin.mCanShowAirWindow = false;
        if (airWin.getShow()) {
            airWin.HideMsg();
        }
        if (airWin_rear != null) {
            airWin_rear.mCanShowAirWindow = false;
            if (airWin_rear.getShow()) {
                airWin_rear.HideMsg();
            }
        }
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        Log.d("LBW", " onHiddenChanged " + hidden);
        if (hidden) {
            airWin.mCanShowAirWindow = true;
            if (airWin_rear != null) {
                airWin_rear.mCanShowAirWindow = true;
            }
            myDecoder.setAirSetShow(false);
            myHandler.removeMessages(MSG_DISMISS_AIR_VIEW);
        } else {
            myDecoder.setAirSetShow(true);
            airWin.mCanShowAirWindow = false;
            if (airWin.getShow()) {
                airWin.HideMsg();
            }
            if (airWin_rear != null) {
                airWin_rear.mCanShowAirWindow = false;
                if (airWin_rear.getShow()) {
                    airWin_rear.HideMsg();
                }
            }
            myHandler.removeMessages(MSG_DISMISS_AIR_VIEW);
            myHandler.sendEmptyMessageDelayed(MSG_DISMISS_AIR_VIEW,HCNConstants.DISSMISS_AIR_CTRL_TIME);
        }
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        if (type == CanBaseData.OutdoorTempType) {
            UpdateAirUI();
            if (air_obj_rear != null) {
               // initRearAir();
               // UpdateAirUI_Rear();
            }
        } else if (type == CanBaseData.CanAirBtn) {
            updateBtnUI();
        }

    }

    @Override
    public void onClick(View v) {
        // TODO Auto-generated method stub
        myDecoder.callBackOnClick(v);
        myHandler.removeMessages(MSG_DISMISS_AIR_VIEW);
        myHandler.sendEmptyMessageDelayed(MSG_DISMISS_AIR_VIEW,HCNConstants.DISSMISS_AIR_CTRL_TIME);
    }

    @Override
    public boolean onTouch(View v, MotionEvent event) {
        // TODO Auto-generated method stub
        myDecoder.callBackOnTouch(v, event);

        if(event.getAction()==MotionEvent.ACTION_UP){
            myHandler.removeMessages(MSG_DISMISS_AIR_VIEW);
            myHandler.sendEmptyMessageDelayed(MSG_DISMISS_AIR_VIEW,HCNConstants.DISSMISS_AIR_CTRL_TIME);
        }
        return false;
    }

    public void UpdateAirUI() {
        // on off
        if (air_obj.getPowerFlag() == 0) {
            mAir_set_air_off_on.setBackgroundResource(R.drawable.air_btn_n);
            mAir_set_air_off_on.setImageResource(R.drawable.air_off);
        } else {
            mAir_set_air_off_on.setBackgroundResource(R.drawable.air_btn_1_n);
            mAir_set_air_off_on.setImageResource(R.drawable.air_on);
        }

        //前除霜
        if (air_obj.getFrontDisFog() == 0) {
            mAir_set_fornt_heat.setBackgroundResource(R.drawable.air_btn_n);
            if (air_obj.getMaxFront() == 0) {
                mAir_set_fornt_heat.setBackgroundResource(R.drawable.air_btn_n);
            } else {
                mAir_set_fornt_heat.setBackgroundResource(R.drawable.air_btn_1_n);
            }
        } else {
            mAir_set_fornt_heat.setBackgroundResource(R.drawable.air_btn_1_n);
        }

        if (air_obj.getFrontWindHeatSp() == 0) {
            air_set_fornt_heat_sp.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            air_set_fornt_heat_sp.setBackgroundResource(R.drawable.air_btn_1_n);
        }

        if (air_obj.getIon() == 0) {
            air_set_ion.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            air_set_ion.setBackgroundResource(R.drawable.air_btn_1_n);
        }

        if (air_obj.getEcon() == 0) {
            air_set_eco.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            air_set_eco.setBackgroundResource(R.drawable.air_btn_1_n);
        }

        if (air_obj.getZone() == 0) {
            air_set_zone.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            air_set_zone.setBackgroundResource(R.drawable.air_btn_1_n);
        }

        if (air_obj.getAirQuality() == 0) {
            air_set_quality.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            air_set_quality.setBackgroundResource(R.drawable.air_btn_1_n);
        }

        if (air_obj.getSyncFlag() == 0) {
            air_set_sync.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            air_set_sync.setBackgroundResource(R.drawable.air_btn_1_n);
        }
        if (air_obj.getManual() == 0) {
            air_manual.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            air_manual.setBackgroundResource(R.drawable.air_btn_1_n);
        }
        if (air_obj.getInnerCycle() == 0) {
            air_set_inner_cycle.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            air_set_inner_cycle.setBackgroundResource(R.drawable.air_btn_1_n);
        }
        if (air_obj.getOuterCycle() == 0) {
            air_set_out_cycle.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            air_set_out_cycle.setBackgroundResource(R.drawable.air_btn_1_n);
        }
        //后除霜
        if (air_obj.getRearDisFog() == 0) {
            mAir_set_back_heat.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            mAir_set_back_heat.setBackgroundResource(R.drawable.air_btn_1_n);
        }

        //dual & sync
        Log.i(TAG, "dual " + air_obj.getDual());
        if (air_obj.getDual() == 0) {
            mAir_set_dual.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            mAir_set_dual.setBackgroundResource(R.drawable.air_btn_1_n);
        }

        if (air_obj.getRear() == 0) {
            air_set_rear_switch.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            air_set_rear_switch.setBackgroundResource(R.drawable.air_btn_1_n);
        }

        if (air_obj.getSyncFlag() == 0) {
            mAir_set_sync.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            mAir_set_sync.setBackgroundResource(R.drawable.air_btn_1_n);
        }

        if (air_obj.getSoft() == 0) {
            air_set_soft.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            air_set_soft.setBackgroundResource(R.drawable.air_btn_1_n);
        }

        if (air_obj.getNomal() == 0) {
            air_set_nomal.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            air_set_nomal.setBackgroundResource(R.drawable.air_btn_1_n);
        }
        if (air_obj.getFast() == 0) {
            air_set_fast.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            air_set_fast.setBackgroundResource(R.drawable.air_btn_1_n);
        }
        if (air_obj.getFollower() == 0) {
            air_set_follower.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            air_set_follower.setBackgroundResource(R.drawable.air_btn_1_n);
        }
        if(air_obj.getWindIce() == 0){
            air_set_windice.setBackgroundResource(R.drawable.air_btn_n);
        }else{
            air_set_windice.setBackgroundResource(R.drawable.air_btn_1_n);
        }
        if(air_obj.getRefrigeration() == 0){
            mAir_set_refrigeration.setBackgroundResource(R.drawable.air_btn_n);
        }else {
            mAir_set_refrigeration.setBackgroundResource(R.drawable.air_btn_1_n);
        }

        if (air_obj.getRest() == 0) {
            air_set_rest.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            air_set_rest.setBackgroundResource(R.drawable.air_btn_1_n);
        }
        if (air_obj.getCycleMode() == 3) {
            air_set_cycle_auto.setBackgroundResource(R.drawable.air_btn_1_n);
        } else {
            air_set_cycle_auto.setBackgroundResource(R.drawable.air_btn_n);
        }
        if (air_obj.getFilter() == 0) {
            mAir_set_filter.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            mAir_set_filter.setBackgroundResource(R.drawable.air_btn_1_n);
        }

        if (air_obj.getNanoe() == 0) {
            mAir_set_nanoe.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            mAir_set_nanoe.setBackgroundResource(R.drawable.air_btn_1_n);
        }

        if (air_obj.getAutoSwing() == 0) {
            mAir_set_autoswing.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            mAir_set_autoswing.setBackgroundResource(R.drawable.air_btn_1_n);
        }

        if (air_obj.getInfo() == 0) {
            mAir_set_info.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            mAir_set_info.setBackgroundResource(R.drawable.air_btn_1_n);
        }

        if (air_obj.getHeatSteer() == 0) {
            air_set_steer.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            air_set_steer.setBackgroundResource(R.drawable.air_btn_1_n);
        }

        if (air_obj.getHeat() == 0) {
            air_set_heat.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            air_set_heat.setBackgroundResource(R.drawable.air_btn_1_n);
        }

        if (air_obj.getACFlag() == 0) {
            mAir_set_ac.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            mAir_set_ac.setBackgroundResource(R.drawable.air_btn_1_n);
        }
        if (air_obj.getCycleMode() == 3) {
            mAir_aqs.setBackgroundResource(R.drawable.air_btn_1_n);
        } else {
            mAir_aqs.setBackgroundResource(R.drawable.air_btn_n);
        }
        //显示 已选择，且是ac max 图标。
        if (air_obj.getACMax() == 2) {
            mAir_set_ac_max.setBackgroundResource(R.drawable.air_btn_1_n);
        } else {
            mAir_set_ac_max.setBackgroundResource(R.drawable.air_btn_n);
        }

        if (air_obj.getTemp() == 1) {
            mAir_set_my_temp.setBackgroundResource(R.drawable.air_btn_1_n);
        } else {
            mAir_set_my_temp.setBackgroundResource(R.drawable.air_btn_n);
        }

        if (air_obj.getPTC() == 1) {
            mAir_set_ptc.setBackgroundResource(R.drawable.air_btn_1_n);
        } else {
            mAir_set_ptc.setBackgroundResource(R.drawable.air_btn_n);
        }

        if (air_obj.getUVC() == 1) {
            mAir_set_uvc.setBackgroundResource(R.drawable.air_btn_1_n);
        } else {
            mAir_set_uvc.setBackgroundResource(R.drawable.air_btn_n);
        }

        if (air_obj.getCool() == 1) {
            air_set_cool.setBackgroundResource(R.drawable.air_btn_1_n);
        } else {
            air_set_cool.setBackgroundResource(R.drawable.air_btn_n);
        }


        if (air_obj.getBeep() == 1) {
            mAir_set_beep.setBackgroundResource(R.drawable.air_btn_1_n);
        } else {
            mAir_set_beep.setBackgroundResource(R.drawable.air_btn_n);
        }

        if (air_obj.getComfort() == 1) {
            mAir_set_comfort.setBackgroundResource(R.drawable.air_btn_1_n);
        } else {
            mAir_set_comfort.setBackgroundResource(R.drawable.air_btn_n);
        }

        if (air_obj.getMaxFront() == 1) {
            mAir_set_max_front.setBackgroundResource(R.drawable.air_btn_1_n);
        } else {
            mAir_set_max_front.setBackgroundResource(R.drawable.air_btn_n);
        }

        if (air_obj.getGlassFrontFlag()==0){
            mAir_set_front_glass.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            mAir_set_front_glass.setBackgroundResource(R.drawable.air_btn_1_n);
        }

        if (air_obj.getMirrorBackFlag()==0){
            mAir_set_back_mirror.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            mAir_set_back_mirror.setBackgroundResource(R.drawable.air_btn_1_n);
        }

        Log.i(TAG, "auto " + air_obj.getBigAutoFlag());
        if (air_obj.getCycleMode() != 3) {
            mAir_set_auto.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            mAir_set_auto.setBackgroundResource(R.drawable.air_btn_1_n);
        }

        if (air_obj.getAutoMode() == 0 && air_obj.getBigAutoFlag() == 0 && air_obj.getSmallAutoFlag() == 0) {//Auto, AutoBig, AutoSmall are OFF
            mAir_set_auto.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            mAir_set_auto.setBackgroundResource(R.drawable.air_btn_1_n);
        }
        //循环按钮
        if (air_obj.getCycleMode() == 2) {
            mAir_set_cycle_btn.setImageResource(R.drawable.raise_cycle_out);
        } else if (air_obj.getCycleMode() == 1) {
            mAir_set_cycle_btn.setImageResource(R.drawable.raise_cycle_in);
        } else if (air_obj.getCycleMode() == 3) {
            mAir_set_cycle_btn.setImageResource(R.drawable.cycle_in_auto_gm);
        }

        if (air_obj.getSteerChairHeat() == 1) {
            air_set_steer_heat_rank.setImageResource(R.drawable.steer_chair_heat1);
            air_set_steer_heat.setBackgroundResource(R.drawable.air_btn_1_n);
        } else if (air_obj.getSteerChairHeat() == 2) {
            air_set_steer_heat_rank.setImageResource(R.drawable.steer_chair_heat2);
            air_set_steer_heat.setBackgroundResource(R.drawable.air_btn_1_n);
        } else if (air_obj.getSteerChairHeat() == 3) {
            air_set_steer_heat_rank.setImageResource(R.drawable.steer_chair_heat3);
            air_set_steer_heat.setBackgroundResource(R.drawable.air_btn_1_n);
        } else {
            air_set_steer_heat_rank.setImageResource(R.drawable.steer_chair_heat0);
            air_set_steer_heat.setBackgroundResource(R.drawable.air_btn_n);
        }

        if (air_obj.getAutoLevel() == 1) {
            air_set_auto_level.setImageResource(R.drawable.autof_low);
        } else if (air_obj.getAutoLevel() == 2) {
            air_set_auto_level.setImageResource(R.drawable.autof_m);
        } else if (air_obj.getAutoLevel() == 3) {
            air_set_auto_level.setImageResource(R.drawable.autof_s);
        }

        if (air_obj.getWindIntensity() == 1) {
            mAir_set_WindIntensity.setImageResource(R.drawable.autof_low_1);
        } else if (air_obj.getWindIntensity() == 2) {
            mAir_set_WindIntensity.setImageResource(R.drawable.autof_m_1);
        } else if (air_obj.getWindIntensity() == 3) {
            mAir_set_WindIntensity.setImageResource(R.drawable.autof_s_1);
        }
        //风速UI刷新
        mAir_set_fan_view.setImageResource(getWindSrcId(air_obj.getWind_level()));
        if (mAir_set_fan_view12 != null) {
            mAir_set_fan_view12.setProgress(air_obj.getWind_level());
        }

        mAir_set_left_t_show.setText(air_obj.getLeftTempNum());
        //   Log.i(TAG, "right temp"+air_obj.getRightTempNum());
        mAir_set_right_t_show.setText(air_obj.getRightTempNum());
        Log.i(TAG, "wind mode " + air_obj.getWindMode());
        // UpdateDirection(air_obj.getWindMode());
        if (air_obj.getWindMode() == MyContants.WM_DOWN) {
            mAir_set_wind_down.setBackgroundResource(R.drawable.air_btn_1_n);
        } else {
            mAir_set_wind_down.setBackgroundResource(R.drawable.air_btn_n);
        }

        if (air_obj.getWindMode() == MyContants.WM_UP) {
            mAir_set_wind_up.setBackgroundResource(R.drawable.air_btn_1_n);
        } else {
            mAir_set_wind_up.setBackgroundResource(R.drawable.air_btn_n);
        }

        if (air_obj.getWindMode() == MyContants.WM_PARALLEL) {
            mAir_set_wind_palle.setBackgroundResource(R.drawable.air_btn_1_n);
        } else {
            mAir_set_wind_palle.setBackgroundResource(R.drawable.air_btn_n);
        }

        if (air_obj.getWindMode() == MyContants.WM_PARALLEL_DOWN) {
            air_set_wind_pall_down.setBackgroundResource(R.drawable.air_btn_1_n);
        } else {
            air_set_wind_pall_down.setBackgroundResource(R.drawable.air_btn_n);
        }

        if (air_obj.getWindMode() == MyContants.WM_UP_DOWN) {
            air_set_wind_up_down.setBackgroundResource(R.drawable.air_btn_1_n);
        } else {
            air_set_wind_up_down.setBackgroundResource(R.drawable.air_btn_n);
        }
        if (air_obj.getWindMode() == MyContants.WM_UP_PARALLEL) {
            air_set_wind_up_horizontal.setBackgroundResource(R.drawable.air_btn_1_n);
        } else {
            air_set_wind_up_horizontal.setBackgroundResource(R.drawable.air_btn_n);
        }

        if (air_obj.getWindMode() == MyContants.WM_UP_PARALLEL_DOWN
                || air_obj.getWindMode() == MyContants.WM_UP_PARALLEL
                || air_obj.getWindMode() == MyContants.WM_PARALLEL
                || air_obj.getWindMode() == MyContants.WM_PARALLEL_DOWN) {
            mAir_set_wind_palle.setBackgroundResource(R.drawable.air_btn_1_n);
        } else {
            mAir_set_wind_palle.setBackgroundResource(R.drawable.air_btn_n);
        }

        if (air_obj.getWindMode() == MyContants.WM_UP_DOWN
                || air_obj.getWindMode() == MyContants.WM_UP
                || air_obj.getWindMode() == MyContants.WM_UP_PARALLEL_DOWN
                || air_obj.getWindMode() == MyContants.WM_UP_PARALLEL) {
            mAir_set_wind_up.setBackgroundResource(R.drawable.air_btn_1_n);
        } else {
            mAir_set_wind_up.setBackgroundResource(R.drawable.air_btn_n);
        }

        if (air_obj.getWindMode() == MyContants.WM_UP_DOWN
                || air_obj.getWindMode() == MyContants.WM_DOWN
                || air_obj.getWindMode() == MyContants.WM_PARALLEL_DOWN
                || air_obj.getWindMode() == MyContants.WM_UP_PARALLEL_DOWN) {
            mAir_set_wind_down.setBackgroundResource(R.drawable.air_btn_1_n);
        } else {
            mAir_set_wind_down.setBackgroundResource(R.drawable.air_btn_n);
        }

        if( mAir_set_auto_upper_vent != null){
            if (air_obj.getAutoUpperVent() == 1) {
                mAir_set_auto_upper_vent.setBackgroundResource(R.drawable.air_btn_1_n);
            } else {
                mAir_set_auto_upper_vent.setBackgroundResource(R.drawable.air_btn_n);
            }
        }

        //左右座椅加热 UI刷新
        mAir_set_left_heat.setImageResource(getheatleftSrcId(air_obj.getLeftChairHeat()));
        mAir_set_right_heat.setImageResource(getheatRightSrcId(air_obj.getRightChairHeat()));

        air_set_left_chair_wind.setImageResource(getheatleftWindSrcId(air_obj.getLeftChairWind()));
        air_set_right_chair_wind.setImageResource(getheatRightWindSrcId(air_obj.getRightChairWind()));

        //左右按摩托腰 UI刷新
        mAir_set_left_waist.setImageResource(getWaistLeftSrcId(air_obj.getLeftWaist()));
        mAir_set_right_waist.setImageResource(getWaistRightSrcId(air_obj.getRightWaist()));
        mAir_set_left_massage.setImageResource(getMassageLeftSrcId(air_obj.getLeftMassage()));
        mAir_set_right_massage.setImageResource(getMassageRightSrcId(air_obj.getRightMassage()));

        UpdateDirection(air_obj.getWindMode(), mAir_set_wind_mode);
        UpdateDirection(air_obj.getWindMode(), mAir_set_wind_mode_left);
        UpdateDirectionRight(air_obj.getWindModeRight(), mAir_set_wind_mode_right);
    }


    public void UpdateAirUI_Rear() {
        // on off
        if (air_obj_rear.getPowerFlag() == 0) {
            mAir_set_air_off_on_rear.setBackgroundResource(R.drawable.air_btn_n);
            mAir_set_air_off_on_rear.setImageResource(R.drawable.air_off);
        } else {
            mAir_set_air_off_on_rear.setBackgroundResource(R.drawable.air_btn_1_n);
            mAir_set_air_off_on_rear.setImageResource(R.drawable.air_on);
        }
        //rear lock
        if (air_obj_rear.getLockRear() == 0) {
            mAir_set_lock_rear.setBackgroundResource(R.drawable.air_btn_n);
            mAir_set_lock_rear.setImageResource(R.drawable.rear_lock);
        } else {
            mAir_set_lock_rear.setBackgroundResource(R.drawable.air_btn_1_n);
            mAir_set_lock_rear.setImageResource(R.drawable.rear_lock);
        }

        if (air_obj_rear.getRearLock() == 0) {
            air_set_rear_lock.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            air_set_rear_lock.setBackgroundResource(R.drawable.air_btn_1_n);
        }
        if (air_obj.getRearLock() == 0) {
            air_set_rear_lock.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            air_set_rear_lock.setBackgroundResource(R.drawable.air_btn_1_n);
        }
        //dual & sync
        Log.i(TAG, "dual " + air_obj.getDual());
        if (air_obj_rear.getDual() == 0) {
            mAir_set_dual_rear.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            mAir_set_dual_rear.setBackgroundResource(R.drawable.air_btn_1_n);
        }
        if (air_obj_rear.getSyncFlag() == 0) {
            mAir_set_sync_rear.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            mAir_set_sync_rear.setBackgroundResource(R.drawable.air_btn_1_n);
        }

        if (air_obj_rear.getHeatSteer() == 0) {
            mAir_set_steer_rear.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            mAir_set_steer_rear.setBackgroundResource(R.drawable.air_btn_1_n);
        }

        Log.i(TAG, "auto " + air_obj.getBigAutoFlag());
        if (air_obj.getCycleMode() != 3) {
            mAir_set_auto_rear.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            mAir_set_auto_rear.setBackgroundResource(R.drawable.air_btn_1_n);
        }

        if (air_obj_rear.getAutoMode() == 0) {
            mAir_set_auto_rear.setBackgroundResource(R.drawable.air_btn_n);
        } else {
            mAir_set_auto_rear.setBackgroundResource(R.drawable.air_btn_1_n);
        }
        //循环按钮
        if (air_obj_rear.getCycleMode() == 2) {
            mAir_set_cycle_btn_rear.setImageResource(R.drawable.raise_cycle_out);
        } else if (air_obj_rear.getCycleMode() == 1) {
            mAir_set_cycle_btn_rear.setImageResource(R.drawable.raise_cycle_in);
        } else if (air_obj_rear.getCycleMode() == 3) {
            mAir_set_cycle_btn_rear.setImageResource(R.drawable.cycle_in_auto_gm);
        }


        //风速UI刷新
        mAir_set_fan_view_rear.setImageResource(getWindSrcId(air_obj_rear.getWind_level()));
        Log.i(TAG, "left rear " + air_obj_rear.getLeftTempNum());
        mAir_set_left_t_show_rear.setText(air_obj_rear.getLeftTempNum());
        mAir_set_right_t_show_rear.setText(air_obj_rear.getRightTempNum());
        //   Log.i(TAG, "right temp"+air_obj.getRightTempNum());
        Log.i(TAG, "wind mode " + air_obj.getWindMode());

        if (air_obj_rear.getWindMode() == MyContants.WM_DOWN) {
            mAir_set_wind_down_rear.setBackgroundResource(R.drawable.air_btn_1_n);
        } else {
            mAir_set_wind_down_rear.setBackgroundResource(R.drawable.air_btn_n);
        }

        if (air_obj_rear.getWindMode() == MyContants.WM_UP) {
            mAir_set_wind_up_rear.setBackgroundResource(R.drawable.air_btn_1_n);
        } else {
            mAir_set_wind_up_rear.setBackgroundResource(R.drawable.air_btn_n);
        }

        if (air_obj_rear.getWindMode() == MyContants.WM_PARALLEL) {
            mAir_set_wind_palle_rear.setBackgroundResource(R.drawable.air_btn_1_n);
        } else {
            mAir_set_wind_palle_rear.setBackgroundResource(R.drawable.air_btn_n);
        }

        if (air_obj_rear.getWindMode() == MyContants.WM_PARALLEL_DOWN) {
            air_set_wind_pall_down_rear.setBackgroundResource(R.drawable.air_btn_1_n);
        } else {
            air_set_wind_pall_down_rear.setBackgroundResource(R.drawable.air_btn_n);
        }

        if (air_obj_rear.getWindMode() == MyContants.WM_UP_DOWN) {
            air_set_wind_up_down_rear.setBackgroundResource(R.drawable.air_btn_1_n);
        } else {
            air_set_wind_up_down_rear.setBackgroundResource(R.drawable.air_btn_n);
        }

        UpdateDirection(air_obj.getWindMode(), mAir_set_wind_mode);
    }

    private void UpdateDirection(int nShow, View view) {
        int nResID = 0;
        switch (nShow) {
            case MyContants.WM_NULL:
                nResID = R.drawable.raise_wind_null;
                break;
            case MyContants.WM_DOWN:
                nResID = R.drawable.raise_wind_down;
                break;
            case MyContants.WM_PARALLEL:
                nResID = R.drawable.raise_wind_horizontal;
                break;
            case MyContants.WM_PARALLEL_DOWN:
                nResID = R.drawable.raise_wind_horizontal_down;
                break;
            case MyContants.WM_UP:
                nResID = R.drawable.raise_wind_up;
                break;
            case MyContants.WM_UP_DOWN:
                nResID = R.drawable.raise_wind_up_down;
                break;
            case MyContants.WM_UP_PARALLEL:
                nResID = R.drawable.raise_wind_up_horizontal;
                break;
            case MyContants.WM_UP_PARALLEL_DOWN:
                nResID = R.drawable.raise_wind_up_all;
                break;
            case MyContants.WM_AUTO:
                nResID = R.drawable.raise_wind_auto;
                break;
            case MyContants.WM_MAX_FRONT:
                nResID = R.drawable.raise_wind_front_defog;
                break;
            default:
                break;
        }
        if (view instanceof ImageView) {
            ((ImageView) view).setImageResource(nResID);
        } else if (view instanceof ImageButton) {
            ((ImageButton) view).setImageResource(nResID);
        }

    }

    private void UpdateDirectionRight(int nShow, View view) {
        int nResID = 0;
        switch (nShow) {
            case MyContants.WM_NULL:
                nResID = R.drawable.raise_wind_right_null;
                break;
            case MyContants.WM_DOWN:
                nResID = R.drawable.raise_wind_right_down;
                break;
            case MyContants.WM_PARALLEL:
                nResID = R.drawable.raise_wind_right_horizontal;
                break;
            case MyContants.WM_PARALLEL_DOWN:
                nResID = R.drawable.raise_wind_horizontal_right_down;
                break;
            case MyContants.WM_UP:
                nResID = R.drawable.raise_wind_right_up;
                break;
            case MyContants.WM_UP_DOWN:
                nResID = R.drawable.raise_wind_up_right_down;
                break;
            case MyContants.WM_UP_PARALLEL:
                nResID = R.drawable.raise_wind_up_right_horizontal;
                break;
            case MyContants.WM_UP_PARALLEL_DOWN:
                nResID = R.drawable.raise_wind_up_right_all;
                break;
            case MyContants.WM_AUTO:
                nResID = R.drawable.raise_wind_up_right_auto;
                break;
            case MyContants.WM_MAX_FRONT:
                nResID = R.drawable.raise_wind_up_right_front_defog;
                break;
            default:
                break;
        }
        if (view instanceof ImageView) {
            ((ImageView) view).setImageResource(nResID);
        } else if (view instanceof ImageButton) {
            ((ImageButton) view).setImageResource(nResID);
        }

    }

    //获取左座椅加热
    private int getheatleftSrcId(int index) {
        int id = R.drawable.raise_vvv_heat_left0;
        switch (index) {
            case 0:
                id = R.drawable.raise_vvv_heat_left0;
                break;
            case 1:
                id = R.drawable.raise_vvv_heat_left1;
                break;
            case 2:
                id = R.drawable.raise_vvv_heat_left2;
                break;
            case 3:
                id = R.drawable.raise_vvv_heat_left3;
                break;
            case 4:
                id = R.drawable.raise_vvv_heat_left4;
                break;
            default:
                break;
        }
        return id;
    }

    //获取右座椅加热
    private int getheatRightSrcId(int index) {
        int id = R.drawable.raise_vvv_heat_right0;
        switch (index) {
            case 0:
                id = R.drawable.raise_vvv_heat_right0;
                break;
            case 1:
                id = R.drawable.raise_vvv_heat_right1;
                break;
            case 2:
                id = R.drawable.raise_vvv_heat_right2;
                break;
            case 3:
                id = R.drawable.raise_vvv_heat_right3;
                break;
            case 4:
                id = R.drawable.raise_vvv_heat_right4;
                break;
            default:
                break;
        }
        return id;
    }

    //获取左座椅加热
    private int getheatleftWindSrcId(int index) {
        int id = R.drawable.aerationleft_null;
        switch (index) {
            case 0:
                id = R.drawable.aerationleft_null;
                break;
            case 1:
                id = R.drawable.aerationleft_1;
                break;
            case 2:
                id = R.drawable.aerationleft_2;
                break;
            case 3:
                id = R.drawable.aerationleft_3;
                break;
            case 4:
                id = R.drawable.aerationleft_4;
                break;
            default:
                break;
        }
        return id;
    }

    //获取右座椅加热
    private int getheatRightWindSrcId(int index) {
        int id = R.drawable.aerationright_null;
        switch (index) {
            case 0:
                id = R.drawable.aerationright_null;
                break;
            case 1:
                id = R.drawable.aerationright_1;
                break;
            case 2:
                id = R.drawable.aerationright_2;
                break;
            case 3:
                id = R.drawable.aerationright_3;
                break;
            case 4:
                id = R.drawable.aerationright_4;
                break;
            default:
                break;
        }
        return id;
    }

    private int getWindSrcId(int index) {
        int id = R.drawable.air_fan_0;
        switch (index) {
            case 0:
                id = R.drawable.air_fan_0;
                break;
            case 1:
                id = R.drawable.air_fan_1;
                break;
            case 2:
                id = R.drawable.air_fan_2;
                break;
            case 3:
                id = R.drawable.air_fan_3;
                break;
            case 4:
                id = R.drawable.air_fan_4;
                break;
            case 5:
                id = R.drawable.air_fan_5;
                break;
            case 6:
                id = R.drawable.air_fan_6;
                break;
            case 7:
                id = R.drawable.air_fan_7;
                break;
            case 8:
                id = R.drawable.air_fan_8;
                break;

            default:
                break;
        }
        return id;
    }

    //获取左托腰
    private int getWaistLeftSrcId(int index) {
        int id = R.drawable.air_waist_left0;
        switch (index) {
            case 0:
                id = R.drawable.air_waist_left0;
                break;
            case 1:
                id = R.drawable.air_waist_left1;
                break;
            case 2:
                id = R.drawable.air_waist_left2;
                break;
            case 3:
                id = R.drawable.air_waist_left3;
                break;
            case 4:
                id = R.drawable.air_waist_left4;
                break;
            case 5:
                id = R.drawable.air_waist_left5;
                break;
            default:
                break;
        }
        return id;
    }

    //获取右托腰
    private int getWaistRightSrcId(int index) {
        int id = R.drawable.air_waist_right0;
        switch (index) {
            case 0:
                id = R.drawable.air_waist_right0;
                break;
            case 1:
                id = R.drawable.air_waist_right1;
                break;
            case 2:
                id = R.drawable.air_waist_right2;
                break;
            case 3:
                id = R.drawable.air_waist_right3;
                break;
            case 4:
                id = R.drawable.air_waist_right4;
                break;
            case 5:
                id = R.drawable.air_waist_right5;
                break;
            default:
                break;
        }
        return id;
    }

    //获取左按摩
    private int getMassageLeftSrcId(int index) {
        int id = R.drawable.air_massage_left0;
        switch (index) {
            case 0:
                id = R.drawable.air_massage_left0;
                break;
            case 1:
                id = R.drawable.air_massage_left1;
                break;
            case 2:
                id = R.drawable.air_massage_left2;
                break;
            default:
                break;
        }
        return id;
    }

    //获取右按摩
    private int getMassageRightSrcId(int index) {
        int id = R.drawable.air_massage_right0;
        switch (index) {
            case 0:
                id = R.drawable.air_massage_right0;
                break;
            case 1:
                id = R.drawable.air_massage_right1;
                break;
            case 2:
                id = R.drawable.air_massage_right2;
                break;
            default:
                break;
        }
        return id;
    }

    void setImageBtViewBg(View v, int id) {
        ((ImageButton) v).setBackgroundResource(id);
    }

    @Override
    public void onResume() {
        myDecoder.setAirSetShow(true);
        myHandler.removeMessages(MSG_DISMISS_AIR_VIEW);
        myHandler.sendEmptyMessageDelayed(MSG_DISMISS_AIR_VIEW,HCNConstants.DISSMISS_AIR_CTRL_TIME);
        super.onResume();
    }

    @Override
    public void onPause() {
        // TODO Auto-generated method stub
        super.onPause();
    }

    private static final int MSG_DISMISS_AIR_VIEW=0;
    private Handler myHandler=new Handler(){
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            switch (msg.what){
                case MSG_DISMISS_AIR_VIEW:
                    if(myDecoder!=null&&myDecoder.getAirSetShow()){
                            CanApp.GetInstance().getActivity().finish();
                    }
                    break;
            }
        }
    };
}
