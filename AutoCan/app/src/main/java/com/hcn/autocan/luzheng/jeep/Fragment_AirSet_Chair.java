package com.hcn.autocan.luzheng.jeep;

import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.Util;
/**
*适用仅座椅加热通风，方向盘加热功能，无弹窗显示
**/
public class Fragment_AirSet_Chair extends BaseFragment implements View.OnTouchListener, View.OnClickListener {
    private CanDataBaseDecorder myDecoder;
    private IAir air_obj = null; //用于刷新UI

    ImageButton air_wind_right=null;
    ImageButton air_chair_heat_left=null;
    ImageButton air_steer_heat=null;
    ImageButton air_chair_heat_right=null;
    ImageButton air_wind_left=null;

    @Override
    protected int setLayoutResouceId() {
        if (Util.isSupportPortSecondSerialCtrl()
                && CanApp.GetInstance().getCanService().getBaseSecondDecorder() != null) {
            myDecoder = CanApp.GetInstance().getCanService().getBaseSecondDecorder();
        } else {
            myDecoder = CanApp.GetInstance().getCanService().getBaseDecorder();
        }
        air_obj = myDecoder.getAirBean();
        return R.layout.luzheng_jeep_air_set;
    }

    @Override
    protected void initView() {
        initAir();
        updateAirUI();

    }

    private void initAir(){
        air_wind_right=findViewById(R.id.air_wind_right);
        initListener(air_wind_right);
        air_chair_heat_left=findViewById(R.id.air_chair_heat_left);
        initListener(air_chair_heat_left);
        air_steer_heat=findViewById(R.id.air_steer_heat);
        initListener(air_steer_heat);
        air_chair_heat_right=findViewById(R.id.air_chair_heat_right);
        initListener(air_chair_heat_right);
        air_wind_left=findViewById(R.id.air_wind_left);
        initListener(air_wind_left);
    }

    private void initListener(ImageButton btn){
        if(btn != null){
            btn.setOnClickListener(this);
            btn.setOnTouchListener(this);
        }
    }

    @Override
    protected void initData(Bundle arguments) {

    }

    @Override
    public void Refresh(int type, int canID) {
        if (type == CanBaseData.OutdoorTempType) {
            updateAirUI();
        }
    }
    public void updateAirUI() {
        air_chair_heat_left.setImageResource(getHeatLeftSrcId(air_obj.getLeftChairHeat()));
        if (air_obj.getLeftChairHeat()==0){
            air_chair_heat_left.setBackgroundResource(R.drawable.icon_ac_bg_n);
        }else {
            air_chair_heat_left.setBackgroundResource(R.drawable.icon_ac_bg_s);
        }

        air_chair_heat_right.setImageResource(getHeatRightSrcId(air_obj.getRightChairHeat()));
        if (air_obj.getRightChairHeat()==0){
            air_chair_heat_right.setBackgroundResource(R.drawable.icon_ac_bg_n);
        }else {
            air_chair_heat_right.setBackgroundResource(R.drawable.icon_ac_bg_s);
        }


        air_wind_left.setImageResource(getWindLeftSrcId(air_obj.getLeftChairWind()));
        if (air_obj.getLeftChairWind()==0){
            air_wind_left.setBackgroundResource(R.drawable.icon_ac_bg_n);
        }else {
            air_wind_left.setBackgroundResource(R.drawable.icon_ac_bg_s);
        }

        air_wind_right.setImageResource(getWindRightSrcId(air_obj.getRightChairWind()));
        if (air_obj.getRightChairWind()==0){
            air_wind_right.setBackgroundResource(R.drawable.icon_ac_bg_n);
        }else {
            air_wind_right.setBackgroundResource(R.drawable.icon_ac_bg_s);
        }

        if (air_obj.getHeatSteer()==0){
            air_steer_heat.setBackgroundResource(R.drawable.icon_ac_bg_n);
        }else {
            air_steer_heat.setBackgroundResource(R.drawable.icon_ac_bg_s);
        }

    }

    private int getHeatLeftSrcId(int index) {
        int id = R.drawable.jeep_chair_heat_left0;
        switch (index) {
            case 0:
                id = R.drawable.jeep_chair_heat_left0;
                break;
            case 1:
                id = R.drawable.jeep_chair_heat_left1;
                break;
            case 2:
                id = R.drawable.jeep_chair_heat_left2;
                break;
            case 3:
                id = R.drawable.jeep_chair_heat_left3;
                break;
            default:
                break;
        }
        return id;
    }

    private int getHeatRightSrcId(int index) {
        int id = R.drawable.jeep_chair_heat_right0;
        switch (index) {
            case 0:
                id = R.drawable.jeep_chair_heat_right0;
                break;
            case 1:
                id = R.drawable.jeep_chair_heat_right1;
                break;
            case 2:
                id = R.drawable.jeep_chair_heat_right2;
                break;
            case 3:
                id = R.drawable.jeep_chair_heat_right3;
                break;
            default:
                break;
        }
        return id;
    }

    private int getWindRightSrcId(int index) {
        int id = R.drawable.jeep_aerationright_0;
        switch (index) {
            case 0:
                id = R.drawable.jeep_aerationright_0;
                break;
            case 1:
                id = R.drawable.jeep_aerationright_1;
                break;
            case 2:
                id = R.drawable.jeep_aerationright_2;
                break;
            case 3:
                id = R.drawable.jeep_aerationright_3;
                break;
            default:
                break;
        }
        return id;
    }

    private int getWindLeftSrcId(int index) {
        int id = R.drawable.jeep_aerationleft_0;
        switch (index) {
            case 0:
                id = R.drawable.jeep_aerationleft_0;
                break;
            case 1:
                id = R.drawable.jeep_aerationleft_1;
                break;
            case 2:
                id = R.drawable.jeep_aerationleft_2;
                break;
            case 3:
                id = R.drawable.jeep_aerationleft_3;
                break;
            default:
                break;
        }
        return id;
    }

    @Override
    public void onClick(View view) {
    }

    @Override
    public boolean onTouch(View view, MotionEvent motionEvent) {
        myDecoder.callBackOnAirSetChairTouch(view,motionEvent);
        return false;
    }

}
