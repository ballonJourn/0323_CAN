package com.hcn.autocan.hiworld.gm.air;

import android.os.RemoteException;
import android.provider.Settings;
import android.text.Layout;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.R;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.Util;

/**
 * @author linhuorong all data to obj this class do the ui only
 */
public class CanAirWindowDisp extends CanWindowBaseALL {

    private String TAG = MyContants.TAG + "CanAirWindow";
    public boolean mCanShowAirWindow = true;
    public boolean mIsRearUpdate = false;
    private int mFront_RZC = 0;
    private int mRearLock = 0;
    private IAir air_obj;

    public CanAirWindowDisp(int resource, IAir air_obj) {
        super();
        this.air_obj = air_obj;
        if (Util.getAirReverseFlag() != 0) {
            SetLayout(R.layout.ac_layout_all_reverse);
        } else {
            SetLayout(resource);
        }
    }

    int old_level_max = 7;

    public void UpdateSpeed(int nWind) {
        ProgressBar pro = null;

        if (old_level_max != air_obj.getWindLevMax()) {
            Log.i(TAG, "level max change hide " + old_level_max);
            getAirbar(old_level_max).setVisibility(View.INVISIBLE);
        }
        pro = getAirbar(air_obj.getWindLevMax());
        old_level_max = air_obj.getWindLevMax();
        if (pro != null) {
            /**
             * need to adapt the ui
             */
            pro.setMax(air_obj.getWindLevMax());
        }
        if (pro != null) {
            Log.i(TAG, "set progress bar " + nWind);
            pro.setProgress(nWind);
        }
    }

    private void UpdateDualZoneWindFlag(int dualZoneWind){
        if(dualZoneWind == 0){
            return;
        }
        RelativeLayout lyDualZoneWind = (RelativeLayout) mLayout.findViewById(R.id.ly_left_right_air);
        lyDualZoneWind.setVisibility(View.VISIBLE);
        RelativeLayout lyWindLevel = (RelativeLayout) mLayout.findViewById(R.id.ly_wind_level);
        lyWindLevel.setVisibility(View.GONE);
    }

    private void UpdateDualZoneWindValue(int leftWindValue , int RightWindValue){
        TextView tvLeftWind = (TextView) mLayout.findViewById(R.id.tv_left_wind);
        tvLeftWind.setText(leftWindValue + "");

        TextView tvRightWind = (TextView) mLayout.findViewById(R.id.tv_right_wind);
        tvRightWind.setText(RightWindValue + "");

    }

    private ProgressBar getAirbar(int max) {
        ProgressBar pro = (ProgressBar) mLayout.findViewById(R.id.progressBar1);
        pro.setVisibility(View.INVISIBLE);

        switch (max) {
            case 4:
                pro = (ProgressBar) mLayout.findViewById(R.id.progressBar4);
                break;
            case 5:
                pro = (ProgressBar) mLayout.findViewById(R.id.progressBar5);
                break;
            case 6:
                pro = (ProgressBar) mLayout.findViewById(R.id.progressBar6);
                break;
            case 8:
                pro = (ProgressBar) mLayout.findViewById(R.id.progressBar8);
                break;
            case 9:
                pro = (ProgressBar) mLayout.findViewById(R.id.progressBar9);
                break;
            case 12:
                pro = (ProgressBar) mLayout.findViewById(R.id.progressBar12);
                break;
            default:
                pro = (ProgressBar) mLayout.findViewById(R.id.progressBar1);
                break;
        }
        pro.setVisibility(View.VISIBLE);
        pro.setMax(max);
        return pro;
    }

    private void UpdateAirOnProfile2(int Profile) {
        ImageView imageView = (ImageView) mLayout.findViewById(R.id.autoModef);
        if (imageView != null) {

            imageView.setImageResource(R.drawable.air_auto);
            if (Profile == 1) {
                imageView.setVisibility(View.VISIBLE);
            } else {
                imageView.setVisibility(View.GONE);
            }
        }
    }

    /**
     * up horizontal down .[x x x]
     *
     * @param nShow 0:null 1:down 2:horizontal 3:horizontal down 4:up 5:up down 6:up
     *              horizontal 7:down up horizontal
     */
    private void UpdateDirection(int nShow) {
        Log.i(TAG, "show wind mode " + nShow);
        int nResID = 0;
        switch (nShow) {
            case 0:
                nResID = R.drawable.raise_wind_null;
                break;
            case 1:
                nResID = R.drawable.raise_wind_down;
                break;
            case 2:
                nResID = R.drawable.raise_wind_horizontal;
                break;
            case 3:
                nResID = R.drawable.raise_wind_horizontal_down;
                break;
            case 4:
                nResID = R.drawable.raise_wind_up;
                break;
            case 5:
                nResID = R.drawable.raise_wind_up_down;
                break;
            case 6:
                nResID = R.drawable.raise_wind_up_horizontal;
                break;
            case 7:
                nResID = R.drawable.raise_wind_up_all;
                break;
            case 8:
                nResID = R.drawable.raise_wind_auto;
                break;
            case 9:
                nResID = R.drawable.raise_wind_front_defog;
                break;
            default:
                break;
        }
        SetViewVisible(R.id.direction, true);
        SetViewImageByID(R.id.direction, nResID);
    }

    private void updataManualStatus(int nShow){
        Log.i(TAG, "updataManualStatus ");
        int nResID = 0;
        switch (nShow){
            /*case 0:
                nResID = R.drawable.air_manual_off;
                break;*/
            case 1:
                nResID = R.drawable.air_manual_lo;
                break;
            case 2:
                nResID = R.drawable.air_manual_lo_ac;
                break;
            case 3:
                nResID = R.drawable.air_manual_hi;
                break;
        }
        if (nResID == 0) {
            SetViewVisible(R.id.air_manual_status, 0);
        } else {
            SetViewVisible(R.id.air_manual_status, 1);
        }
        SetViewImageByID(R.id.air_manual_status, nResID);
    }

    private void updateRightDirection(int nShow) {
        Log.i(TAG, "show wind mode " + nShow);
        int nResID = 0;
        switch (nShow) {
            case 0:
                SetViewImageByID(R.id.direction_right, R.drawable.raise_wind_right_null);
                return;
            case 1:
                nResID = R.drawable.raise_wind_right_down;
                break;
            case 2:
                nResID = R.drawable.raise_wind_right_horizontal;
                break;
            case 3:
                nResID = R.drawable.raise_wind_horizontal_right_down;
                break;
            case 4:
                nResID = R.drawable.raise_wind_right_up;
                break;
            case 5:
                nResID = R.drawable.raise_wind_up_right_down;
                break;
            case 6:
                nResID = R.drawable.raise_wind_up_right_horizontal;
                break;
            case 7:
                nResID = R.drawable.raise_wind_up_right_all;
                break;
            case 8:
                nResID = R.drawable.raise_wind_right_auto;
                break;
            case 9:
                nResID = R.drawable.raise_wind_up_right_front_defog;
                break;
            default:
                break;
        }

        SetViewVisible(R.id.direction_right, true);
        SetViewImageByID(R.id.direction_right, nResID);
    }

    private final int cycle_Type_in = 1;
    private final int cycle_Type_out = 2;
    private final int cycle_Type_auto = 3;
    private final int cycle_Type_NULL = 0;

    /**
     * 1:in
     * 2:out
     * 3:auto
     *
     * @param nCycle
     */
    private void UpdateCycle(int nCycle) {
        Log.i(TAG, "nCycle " + nCycle);
        int nResID = 0;
        switch (nCycle) {
            case cycle_Type_in:
                nResID = R.drawable.raise_cycle_in;
                break;
            case cycle_Type_out:
                nResID = R.drawable.raise_cycle_out;
                break;
            case cycle_Type_auto:
                nResID = R.drawable.raise_cycle_in_auto;
                break;
            default:
                break;
        }
        if (cycle_Type_NULL == nCycle) {
            SetViewVisible(R.id.cycle, 0);
        } else {
            SetViewVisible(R.id.cycle, 1);
        }
        SetViewImageByID(R.id.cycle, nResID);
    }



    private void UpdateLeftTemp(String nStrTemp) {
        SetViewVisible(R.id.leftTemp, true);
        SetViewTextByID(R.id.leftTemp, nStrTemp);
    }

    private void UpdateRightTemp(String nStrTemp) {
        SetViewVisible(R.id.rightTemp, true);
        SetViewTextByID(R.id.rightTemp, nStrTemp);
    }

    private final int Auto_Type_big = 0;
    private final int Auto_Type_small = 1;
    private final int Auto_Type_null = 3;

    private void UpdateAuto(int nWind) {
        int nResID = 0;
        switch (nWind) {
            case Auto_Type_big:
                nResID = R.drawable.raise_vvv_autob;
                break;
            case Auto_Type_small:
                nResID = R.drawable.raise_vvv_autos;
                break;
            default:
                break;
        }
        if (nResID == 0) {
            SetViewVisible(R.id.wind, 0);
        } else {
            SetViewVisible(R.id.wind, 1);
        }

        SetViewImageByID(R.id.wind, nResID);
    }

    private void UpdateLeftSeatHeat(int nValue) {
        int nResID = 0;
        switch (nValue) {
            case 1:
                nResID = R.drawable.raise_vvv_heat_left1;
                break;
            case 2:
                nResID = R.drawable.raise_vvv_heat_left2;
                break;
            case 3:
                nResID = R.drawable.raise_vvv_heat_left3;
                break;
            case 4:
//			nResID = R.drawable.raise_vvv_heat_left0;
                nResID = R.drawable.raise_vvv_heat_left4;
                break;
            case 0x0f:
                nResID = R.drawable.raise_vvv_heat_left_auto;
                break;
            default:
                break;
        }

        if (nResID == 0) {
            SetViewVisible(R.id.leftSeat, 0);
        } else {
            SetViewVisible(R.id.leftSeat, 1);
        }
        SetViewImageByID(R.id.leftSeat, nResID);
    }

    private void UpdateChargeLevel(int nValue) {
        int nResID = 0;
        switch (nValue) {
            case 1:
                nResID = R.drawable.air_charge_1;
                break;
            case 2:
                nResID = R.drawable.air_charge_2;
                break;
            case 3:
                nResID = R.drawable.air_charge_3;
                break;
            default:
                break;
        }

        if (nResID == 0) {
            SetViewVisible(R.id.air_charge_level, 0);
        } else {
            SetViewVisible(R.id.air_charge_level, 1);
        }
        SetViewImageByID(R.id.air_charge_level, nResID);
    }

    private void UpdateSteerChairHeat(int nValue) {
        int nResID = 0;
        switch (nValue) {
            case 1:
                nResID = R.drawable.steer_chair_heat1;
                break;
            case 2:
                nResID = R.drawable.steer_chair_heat2;
                break;
            case 3:
                nResID = R.drawable.steer_chair_heat3;
                break;
            case 4:
                nResID = R.drawable.steer_chair_heat0;
                break;
            default:
                break;
        }

        if (nResID == 0) {
            SetViewVisible(R.id.steer_chair_heat, 0);
        } else {
            SetViewVisible(R.id.steer_chair_heat, 1);
        }
        SetViewImageByID(R.id.steer_chair_heat, nResID);
    }

    private void UpdateRightSeatHeat(int nValue) {
        int nResID = 0;
        switch (nValue) {
            case 1:
                nResID = R.drawable.raise_vvv_heat_right1;
                break;
            case 2:
                nResID = R.drawable.raise_vvv_heat_right2;
                break;
            case 3:
                nResID = R.drawable.raise_vvv_heat_right3;
                break;
            case 4:
//			nResID = R.drawable.raise_vvv_heat_right0;
                nResID = R.drawable.raise_vvv_heat_right4;
                break;
            case 0x0f:
                nResID = R.drawable.raise_vvv_heat_right_auto;
                break;
            default:
                break;
        }

        if (nResID == 0) {
            SetViewVisible(R.id.rightSeat, 0);
        } else {
            SetViewVisible(R.id.rightSeat, 1);
        }
        SetViewImageByID(R.id.rightSeat, nResID);
    }

    private void UpdateLeftSeatWind(int nValue) {
        int nResID = 0;
        switch (nValue) {
            case 1:
                nResID = R.drawable.aerationleft_1;
                break;
            case 2:
                nResID = R.drawable.aerationleft_2;
                break;
            case 3:
                nResID = R.drawable.aerationleft_3;
                break;
            case 4:
//			nResID = R.drawable.aerationleft_0;
                nResID = R.drawable.aerationleft_4;
                break;
            case 0x0f:
                nResID = R.drawable.aerationleft_auto;
                break;
            default:
                break;
        }

        if (nResID == 0) {
            SetViewVisible(R.id.leftWind, 0);
        } else {
            SetViewVisible(R.id.leftWind, 1);
        }
        SetViewImageByID(R.id.leftWind, nResID);
    }

    private void UpdateRightSeatWind(int nValue) {
        int nResID = 0;
        switch (nValue) {
            case 1:
                nResID = R.drawable.aerationright_1;
                break;
            case 2:
                nResID = R.drawable.aerationright_2;
                break;
            case 3:
                nResID = R.drawable.aerationright_3;
                break;
            case 4:
//			nResID = R.drawable.aerationright_0;
                nResID = R.drawable.aerationright_4;
                break;
            case 0x0f:
                nResID = R.drawable.aerationright_auto;
                break;
            default:
                break;
        }

        if (nResID == 0) {
            SetViewVisible(R.id.rightWind, 0);
        } else {
            SetViewVisible(R.id.rightWind, 1);
        }
        SetViewImageByID(R.id.rightWind, nResID);
    }

    private void UpdateLeftWaist(int nValue) {
        int nResID = 0;
        switch (nValue) {
            case 1:
                nResID = R.drawable.air_waist_left1;
                break;
            case 2:
                nResID = R.drawable.air_waist_left2;
                break;
            case 3:
                nResID = R.drawable.air_waist_left3;
                break;
            case 4:
                nResID = R.drawable.air_waist_left4;
                break;
            case 5:
                nResID = R.drawable.air_waist_left5;
                break;
            default:
                break;
        }
        if (nResID == 0) {
            SetViewVisible(R.id.air_left_waist, 0);
        } else {
            SetViewVisible(R.id.air_left_waist, 1);
        }
        SetViewImageByID(R.id.air_left_waist, nResID);
    }

    private void UpdateRightWaist(int nValue) {
        int nResID = 0;
        switch (nValue) {
            case 1:
                nResID = R.drawable.air_waist_right1;
                break;
            case 2:
                nResID = R.drawable.air_waist_right2;
                break;
            case 3:
                nResID = R.drawable.air_waist_right3;
                break;
            case 4:
                nResID = R.drawable.air_waist_right4;
                break;
            case 5:
                nResID = R.drawable.air_waist_right5;
                break;
            default:
                break;
        }
        if (nResID == 0) {
            SetViewVisible(R.id.air_right_waist, 0);
        } else {
            SetViewVisible(R.id.air_right_waist, 1);
        }
        SetViewImageByID(R.id.air_right_waist, nResID);
    }

    private void UpdateLeftMassage(int nValue) {
        int nResID = 0;
        switch (nValue) {
            case 1:
                nResID = R.drawable.air_massage_left1;
                break;
            case 2:
                nResID = R.drawable.air_massage_left2;
                break;
            default:
                break;
        }
        if (nResID == 0) {
            SetViewVisible(R.id.air_left_massage, 0);
        } else {
            SetViewVisible(R.id.air_left_massage, 1);
        }
        SetViewImageByID(R.id.air_left_massage, nResID);
    }

    private void UpdateRightMassage(int nValue) {
        int nResID = 0;
        switch (nValue) {
            case 1:
                nResID = R.drawable.air_massage_right1;
                break;
            case 2:
                nResID = R.drawable.air_massage_right2;
                break;
            default:
                break;
        }
        if (nResID == 0) {
            SetViewVisible(R.id.air_right_massage, 0);
        } else {
            SetViewVisible(R.id.air_right_massage, 1);
        }
        SetViewImageByID(R.id.air_right_massage, nResID);
    }

    private final int AC_Type_normal = 1;
    private final int AC_Type_max = 2;
    private final int AC_Type_null = 0;
    private final int AC_Type_acauto = 3;
    private final int AC_Type_econ = 4;

    /**
     * AC_Type_normal = 1;
     * AC_Type_max = 2;
     * AC_Type_null = 0;
     * AC_Type_acauto = 3;
     * AC_Type_econ = 4;
     *
     * @param nValue
     */
    private void UpdateACandACMax(int nValue) {
        int nResID = 0;
        switch (nValue) {
            case AC_Type_normal:
                nResID = R.drawable.raise_vvv_ac_n;
                break;
            case AC_Type_max:
                nResID = R.drawable.raise_vvv_acmax;
                break;
            case AC_Type_null:
                nResID = R.drawable.raise_vvv_ac;
                break;
            case AC_Type_acauto:
                nResID = R.drawable.raise_vvv_acauto;
                break;
            case AC_Type_econ:
                nResID = R.drawable.raise_vvv_econ;
                break;
            default:
                break;
        }
        SetViewVisible(R.id.ac, true);
        SetViewImageByID(R.id.ac, nResID);
    }

    private void UpdateECO(int nValue) {
        SetViewVisible(R.id.eco, nValue);
    }

    private void updateMono(int nValue) {
        SetViewVisible(R.id.mono, nValue);
    }

    private void updateRightAuto(int nValue) {
        SetViewVisible(R.id.right_auto, nValue);
    }

    private void updateGClean(int gClean) {
        SetViewVisible(R.id.gclean, gClean);
    }

    private void UpdateLOW(int nValue) {
        SetViewVisible(R.id.low, nValue);
    }
    private void UpdateHI(int nValue) {
        SetViewVisible(R.id.high, nValue);
    }
    private void UpdateGlassFront(int nValue) {
        SetViewVisible(R.id.front_glass, nValue);
    }
    private void UpdateMirrorBack(int nValue) {
        SetViewVisible(R.id.back_mirror, nValue);
    }

    private void UpdateAutoUpperVent(int nValue){
        SetViewVisible(R.id.auto_upper_vent, nValue);
    }

    /**
     * air quality
     *
     * @param nValue
     */
    private void UpdateAQ(int nValue) {
        SetViewVisible(R.id.air_quality, nValue);
    }
    private void updateAOS(int nValue){
        SetViewVisible(R.id.air_aos, nValue);
    }
    private void UpdateForntRZC(int nValue) {
        SetViewVisible(R.id.front_RZC, nValue);
    }

    private void UpdateRearRZC(int nValue) {
        SetViewVisible(R.id.rear_RZC, nValue);
    }

    private void UpdateAutoIcon(int nAuto) {
        SetViewVisible(R.id.auto, nAuto);
    }

    private void updateSync(int nValue) {
        SetViewVisible(R.id.raise_sync, nValue);
    }

    private void updateSoft(int nValue) {
        SetViewVisible(R.id.soft, nValue);
    }

    private void updateNomal(int nValue) {
        SetViewVisible(R.id.nomal, nValue);
    }

    private void updateFast(int nValue) {
        SetViewVisible(R.id.fast, nValue);
    }

    private void updateFollower(int nValue) {
        SetViewVisible(R.id.follower, nValue);
    }

    private void UpdateRest(int nValue) {
        SetViewVisible(R.id.rest, nValue);
    }

    private void updateTemp(int nValue) {
        SetViewVisible(R.id.temp, nValue);
    }

    private void updateSteerHeat(int steerHeat) {
        SetViewVisible(R.id.steer_heat, steerHeat);
    }

    private void upDataIon(int nValue) {
        SetViewVisible(R.id.ion, nValue);
    }

    private void upDataZone(int nValue) {
        SetViewVisible(R.id.zone, nValue);
    }
    private void updateAirBag(int airBag) {
        SetViewVisible(R.id.airBag, airBag);
    }
    private void UpdateDual(int nValue) {
        SetViewVisible(R.id.dual, nValue);
    }

    private void UpdateManual(int nValue) {
        SetViewVisible(R.id.air_manual, nValue);
    }

    private void UpdateAutoDisfog(int nValue) {
        SetViewVisible(R.id.air_auto_disfog, nValue);
    }

    private void UpdateMaxFront(int nValue) {
        SetViewVisible(R.id.front, nValue);
    }

    private void UpdateRear(int nValue) {
        SetViewVisible(R.id.rear, nValue);
    }

    private void UpdateRearLock(int nValue) {
        SetViewVisible(R.id.rearlock, nValue);
    }
    private void UpdateWarmMode(int nValue){
        SetViewVisible(R.id.air_warm_mode, nValue);
    }
    private void UpdateCoolMode(int nValue){
        SetViewVisible(R.id.air_cool_mode,nValue);
    }
    private void UpdateSmokeMode(int nValue){
        SetViewVisible(R.id.air_smoke_mode,nValue);
    }
    private void UpdateRainMode(int nValue){
        SetViewVisible(R.id.air_rain_mode,nValue);
    }
    private void UpdateFrontSearBlower(int nValue){
        SetViewVisible(R.id.air_front_sear_blower,nValue);
    }

    @Override
    protected void Update() throws RemoteException {
        UpdateManual(air_obj.getManual());
        UpdateAutoDisfog(air_obj.getAutoDisFog());

        if (air_obj.getBigAutoFlag() == 1)
            UpdateAuto(Auto_Type_big);
        else if (air_obj.getSmallAutoFlag() == 1)
            UpdateAuto(Auto_Type_small);
        else
            UpdateAuto(Auto_Type_null);

        UpdateSpeed(air_obj.getWind_level());
        UpdateDirection(air_obj.getWindMode());
        updateRightDirection(air_obj.getWindModeRight());

        UpdateLeftTemp(air_obj.getLeftTempNum());
        UpdateRightTemp(air_obj.getRightTempNum());

        UpdateCycle(air_obj.getCycleMode());

        UpdateMaxFront(air_obj.getFrontDisFog());

        UpdateRear(air_obj.getRearDisFog());
        UpdateLeftSeatHeat(air_obj.getLeftChairHeat());
        UpdateRightSeatHeat(air_obj.getRightChairHeat());
        UpdateSteerChairHeat(air_obj.getSteerChairHeat());

        UpdateLeftSeatWind(air_obj.getLeftChairWind());
        UpdateRightSeatWind(air_obj.getRightChairWind());

        UpdateLeftWaist(air_obj.getLeftWaist());
        UpdateRightWaist(air_obj.getRightWaist());
        UpdateLeftMassage(air_obj.getLeftMassage());
        UpdateRightMassage(air_obj.getRightMassage());

        UpdateDual(air_obj.getDual());
        UpdateFlow(air_obj.getFlow());
        upDataIon(air_obj.getIon());
        upDataZone(air_obj.getZone());
        updateSteerHeat(air_obj.getHeatSteer());
        updateSync(air_obj.getSyncFlag());
        updateSoft(air_obj.getSoft());
        updateNomal(air_obj.getNomal());
        updateFast(air_obj.getFast());
        updateFollower(air_obj.getFollower());
        UpdateRest(air_obj.getRest());
        updateTemp(air_obj.getTemp());
        updateAirBag(air_obj.getAirBag());
        updateMono(air_obj.getMono());
        updateRightAuto(air_obj.getRightAuto());
        updateGClean(air_obj.getGCleanStatus());

        UpdateRearLock(mRearLock);
        if (air_obj.getACMax() == 0) {
            UpdateACandACMax(air_obj.getACFlag());
        } else {
            UpdateACandACMax(AC_Type_max);
        }

        UpdateAirOnProfile2(air_obj.getAutoMode());
        UpdateECO(air_obj.getEcon());
        UpdateLOW(air_obj.getLOWFlag());
        UpdateHI(air_obj.getHIFlag());
        UpdateGlassFront(air_obj.getGlassFrontFlag());
        UpdateMirrorBack(air_obj.getMirrorBackFlag());
        UpdateAQ(air_obj.getAirQuality());
        updateAOS(air_obj.getAirAOS());
        UpdateForntRZC(mFront_RZC);
        UpdateRearRZC(air_obj.getRear());
        updateMaxIconFront(air_obj.getMaxFront());
        updateAutoLevel(air_obj.getAutoLevel());
        updateWindIntensity(air_obj.getWindIntensity());
        updateRearLock(air_obj.getLockRear());
        UpdateAirNanoe(air_obj.getNanoe());
        UpdateAirAutoSwing(air_obj.getAutoSwing());
        UpdateAirFilter(air_obj.getFilter());
        UpdateAirPTC(air_obj.getPTC());
        UpdateAirUVC(air_obj.getUVC());
        updateAirCool(air_obj.getCool());
        UpdateAirComfort(air_obj.getComfort());
        UpdateAirHeat(air_obj.getHeat());
        UpdateChargeLevel(air_obj.getChargeLevel());
        UpdateAutoUpperVent(air_obj.getAutoUpperVent());
        updataManualStatus(air_obj.getManualStatus());
        UpdateDualZoneWindFlag(air_obj.getDualZoneWindFlag());
        UpdateDualZoneWindValue(air_obj.getWind_level(),air_obj.getRightWindSpeed());
        UpdataForest(air_obj.getForest());
        UpdataAutoPostDefrost(air_obj.getAutoPostDefrost());
        UpdataFreshAir(air_obj.getFreshAir());
        UpdataWarmHands(air_obj.getWarmHands());
        UpdataCoolFeet(air_obj.getCoolFeet());
        UpdataWarmFeet(air_obj.getWarmFeet());
        UpdataDefogWindow(air_obj.getDefogWindow());
        UpdataRapidCooling(air_obj.getRapidCooling());
        UpdateWarmMode(air_obj.getWarmMode());
        UpdateCoolMode(air_obj.getCoolMode());
        UpdateSmokeMode(air_obj.getSmokeMode());
        UpdateRainMode(air_obj.getRainMode());
        UpdateFrontSearBlower(air_obj.getFrontSeatBlower());

        CanApp.GetInstance().getCanService().updateAirMsg((AIR)air_obj);

        if (Util.isPort() && Util.getAirNavigationbarData() == 1) {
            Util.sendAirInfo(air_obj.getFollower(), air_obj.getRest(), air_obj.getManual(), air_obj.getAutoDisFog(),
                    air_obj.getBigAutoFlag(), air_obj.getSmallAutoFlag(), air_obj.getWind_level()
                    , air_obj.getWindLevMax(), air_obj.getWindMode(), air_obj.getWindModeRight(), air_obj.getLeftTempNum(),
                    air_obj.getRightTempNum(), air_obj.getCycleMode(), air_obj.getFrontDisFog(), air_obj.getRearDisFog()
                    , air_obj.getLeftChairHeat(), air_obj.getRightChairHeat(), air_obj.getSteerChairHeat(), air_obj.getLeftChairWind()
                    , air_obj.getRightChairWind(), air_obj.getLeftWaist(), air_obj.getRightWaist(), air_obj.getLeftMassage(), air_obj.getRightMassage()
                    , air_obj.getDual(), air_obj.getFlow(), air_obj.getIon(), air_obj.getZone(), air_obj.getHeatSteer(), air_obj.getSyncFlag(), air_obj.getSoft(), air_obj.getNomal()
                    , air_obj.getFast(), air_obj.getTemp(), air_obj.getACMax(), air_obj.getACFlag(), air_obj.getAutoMode(), air_obj.getEcon()
                    ,air_obj.getLOWFlag(),air_obj.getHIFlag(),air_obj.getGlassFrontFlag(),air_obj.getMirrorBackFlag(),air_obj.getAirQuality()
                    , air_obj.getRear(), air_obj.getMaxFront(), air_obj.getAutoLevel(), air_obj.getWindIntensity(), air_obj.getLockRear(), air_obj.getNanoe()
                    , air_obj.getAutoSwing(), air_obj.getFilter(), air_obj.getPTC(), air_obj.getHeat(),air_obj.getManualStatus(),air_obj.getRightAuto(),air_obj.getMono(),air_obj.getGCleanStatus()
                    , air_obj.getDualZoneWindFlag(), air_obj.getRightWindSpeed(), air_obj.getForest(), air_obj.getAutoPostDefrost(), air_obj.getFreshAir()
                    , air_obj.getWarmHands(), air_obj.getCoolFeet(), air_obj.getWarmFeet(), air_obj.getDefogWindow(), air_obj.getRapidCooling(),air_obj.getWarmMode(),air_obj.getCoolMode(),air_obj.getSmokeMode()
                    , air_obj.getRainMode(), air_obj.getFrontSeatBlower()
                   );
        }
    }

    /**
     * @param autoLevel
     */
    private void updateAutoLevel(int autoLevel) {
        // TODO Auto-generated method stub
        int nResID = 0;
        switch (autoLevel) {
            case 1:
                nResID = R.drawable.autof_low;
                break;
            case 2:
                nResID = R.drawable.autof_m;
                break;
            case 3:
                nResID = R.drawable.autof_s;
                break;

            default:
                break;
        }

        if (nResID == 0) {
            SetViewVisible(R.id.auto_level, 0);
        } else {
            SetViewVisible(R.id.auto_level, 1);
        }
        SetViewImageByID(R.id.auto_level, nResID);
    }

    /**
     * @param autoLevel
     */
    private void updateWindIntensity(int autoLevel) {
        // TODO Auto-generated method stub
        int nResID = 0;
        switch (autoLevel) {
            case 1:
                nResID = R.drawable.autof_low_1;
                break;
            case 2:
                nResID = R.drawable.autof_m_1;
                break;
            case 3:
                nResID = R.drawable.autof_s_1;
                break;

            default:
                break;
        }

        if (nResID == 0) {
            SetViewVisible(R.id.wind_intensisy, 0);
        } else {
            SetViewVisible(R.id.wind_intensisy, 1);
        }
        SetViewImageByID(R.id.wind_intensisy, nResID);
    }

    /**
     * @param flow
     */
    private void UpdateFlow(int flow) {
        // TODO Auto-generated method stub
        int nResID = 0;
        switch (flow) {
            case 1:
                nResID = R.drawable.raise_vvv_diffuse;
                break;
            case 2:
                nResID = R.drawable.raise_vvv_medium;
                break;
            case 3:
                nResID = R.drawable.raise_vvv_focus;
                break;

            default:
                break;
        }

        if (nResID == 0) {
            SetViewVisible(R.id.flow, 0);
        } else {
            SetViewVisible(R.id.flow, 1);
        }
        SetViewImageByID(R.id.flow, nResID);
    }

    /**
     * @param maxFront
     */
    private void updateMaxIconFront(int maxFront) {
        // TODO Auto-generated method stub
        SetViewVisible(R.id.max_front, maxFront);
    }

    private void updateRearLock(int rearLock) {
        // TODO Auto-generated method stub
        SetViewVisible(R.id.rear_lock, rearLock);
    }

    void SetViewVisible(int id, int visibily) {
        if (mLayout != null) {
            View view = (View) mLayout.findViewById(id);
            if (view != null) {
                if (visibily == 1) {
                    view.setVisibility(View.VISIBLE);
                } else {
                    view.setVisibility(View.GONE);
                }
            }
        }
    }

    public void Refresh() {
        Log.i("lhr", "air Refresh back car flag " + CanDataBaseDecorder.mbackCarStatus);
        if (Util.isPort() && CanDataBaseDecorder.mbackCarStatus == CanDataBaseDecorder.START) {
            return;
        }
        if (CanDataBaseDecorder.mbackCarStatus == CanDataBaseDecorder.START) {
            return;
        }

        /**
         * 默认是1 ：
         * 0:不显示空调
         * 1：显示空调
         */
        int air_show_flag = Settings.System.getInt(CanApp.GetInstance().getContentResolver(),CanDataBaseDecorder.AIR_INFO_SHOW,1);
        Log.i("air_test","air_show_flag = " + air_show_flag);
        if(air_show_flag==0){
            return;
        }


        synchronized (this) {
            handler.sendEmptyMessage(MessageShow);
        }
    }

    public void RefreshWithoutTimeout() {
        Log.i("lhr", "air RefreshWithoutTimeout back car flag " + CanDataBaseDecorder.mbackCarStatus);
        if (Util.isPort() && CanDataBaseDecorder.mbackCarStatus == CanDataBaseDecorder.START) {
            return;
        }
        synchronized (this) {
            isCanReUpdata = true;
            handler.removeMessages(MessageShow);
            handler.removeMessages(MessageHide);
            handler.sendEmptyMessage(MessageShowWithoutTimeout);
        }
    }

    protected void Show(int Millis) throws RemoteException {
        Log.i("lhr", "back car flag " + CanDataBaseDecorder.mbackCarStatus);
        if (Util.isPort() && CanDataBaseDecorder.mbackCarStatus == CanDataBaseDecorder.START) {
            return;
        }
        ShowWithoutTimeout();
        if (Millis == 0x00) {
            handler.sendEmptyMessageDelayed(MessageHide, 3000);
        } else {
            handler.sendEmptyMessageDelayed(MessageHide, Millis);//
        }
    }

    private void UpdateAirNanoe(int nanoe) {
        ImageView imageView = (ImageView) mLayout.findViewById(R.id.air_nanoe);
        if (imageView != null) {
            imageView.setImageResource(R.drawable.air_nanoe);
            if (nanoe == 1) {
                imageView.setVisibility(View.VISIBLE);
            } else {
                imageView.setVisibility(View.GONE);
            }
        }
    }

    private void UpdateAirAutoSwing(int autoSwing) {
        ImageView imageView = (ImageView) mLayout.findViewById(R.id.air_autoswing);
        if (imageView != null) {
            imageView.setImageResource(R.drawable.air_autoswing);
            if (autoSwing == 1) {
                imageView.setVisibility(View.VISIBLE);
            } else {
                imageView.setVisibility(View.GONE);
            }
        }
    }

    private void UpdateAirFilter(int para) {
        ImageView imageView = (ImageView) mLayout.findViewById(R.id.air_filter);
        if (imageView != null) {
            imageView.setImageResource(R.drawable.clean);
            if (para == 1) {
                imageView.setVisibility(View.VISIBLE);
            } else {
                imageView.setVisibility(View.GONE);
            }
        }
    }

    private void UpdateAirPTC(int para) {
        ImageView imageView = (ImageView) mLayout.findViewById(R.id.air_ptc);
        if (imageView != null) {
            imageView.setImageResource(R.drawable.ptc);
            if (para == 1) {
                imageView.setVisibility(View.VISIBLE);
            } else {
                imageView.setVisibility(View.GONE);
            }
        }
    }

    private void UpdataForest(int forest){
        ImageView imageView = (ImageView) mLayout.findViewById(R.id.air_forest);
        if (imageView != null) {
            imageView.setImageResource(R.drawable.raise_vvv_forest);
            if (forest == 1) {
                imageView.setVisibility(View.VISIBLE);
            } else {
                imageView.setVisibility(View.GONE);
            }
        }
    }

    private void UpdataAutoPostDefrost(int autoPostDefrost){
        ImageView imageView = (ImageView) mLayout.findViewById(R.id.air_auto_post_defrost);
        if (imageView != null) {
            imageView.setImageResource(R.drawable.raise_vvv_auto_backheat);
            if (autoPostDefrost == 1) {
                imageView.setVisibility(View.VISIBLE);
            } else {
                imageView.setVisibility(View.GONE);
            }
        }
    }

    private void UpdataFreshAir(int freshAir){
        ImageView imageView = (ImageView) mLayout.findViewById(R.id.air_set_fresh_air);
        if (imageView != null) {
            imageView.setImageResource(R.drawable.air_freshair);
            if (freshAir == 1) {
                imageView.setVisibility(View.VISIBLE);
            } else {
                imageView.setVisibility(View.GONE);
            }
        }
    }

    private void UpdataWarmHands(int warmHands){
        ImageView imageView = (ImageView) mLayout.findViewById(R.id.air_set_warm_hands);
        if (imageView != null) {
            imageView.setImageResource(R.drawable.air_warmhands);
            if (warmHands == 1) {
                imageView.setVisibility(View.VISIBLE);
            } else {
                imageView.setVisibility(View.GONE);
            }
        }
    }

    private void UpdataCoolFeet(int coolFeet){
        ImageView imageView = (ImageView) mLayout.findViewById(R.id.air_set_cool_feet);
        if (imageView != null) {
            imageView.setImageResource(R.drawable.air_coolmyfeet);
            if (coolFeet == 1) {
                imageView.setVisibility(View.VISIBLE);
            } else {
                imageView.setVisibility(View.GONE);
            }
        }
    }

    private void UpdataWarmFeet(int warmFeet){
        ImageView imageView = (ImageView) mLayout.findViewById(R.id.air_set_warm_feet);
        if (imageView != null) {
            imageView.setImageResource(R.drawable.air_warmmyfeet);
            if (warmFeet == 1) {
                imageView.setVisibility(View.VISIBLE);
            } else {
                imageView.setVisibility(View.GONE);
            }
        }
    }

    private void UpdataDefogWindow(int defogWindow){
        ImageView imageView = (ImageView) mLayout.findViewById(R.id.air_set_defog_window);
        if (imageView != null) {
            imageView.setImageResource(R.drawable.air_defogwindow);
            if (defogWindow == 1) {
                imageView.setVisibility(View.VISIBLE);
            } else {
                imageView.setVisibility(View.GONE);
            }
        }
    }

    private void UpdataRapidCooling(int rapidCooling){
        ImageView imageView = (ImageView) mLayout.findViewById(R.id.air_set_rapid_cooling);
        if (imageView != null) {
            imageView.setImageResource(R.drawable.air_rapidcooling);
            if (rapidCooling == 1) {
                imageView.setVisibility(View.VISIBLE);
            } else {
                imageView.setVisibility(View.GONE);
            }
        }
    }

    private void UpdateAirUVC(int para) {
        ImageView imageView = (ImageView) mLayout.findViewById(R.id.air_uvc);
        if (imageView != null) {
            imageView.setImageResource(R.drawable.uvc);
            if (para == 1) {
                imageView.setVisibility(View.VISIBLE);
            } else {
                imageView.setVisibility(View.GONE);
            }
        }
    }

    private void updateAirCool(int para) {
        ImageView imageView = (ImageView) mLayout.findViewById(R.id.air_cool);
        if (imageView != null) {
            imageView.setImageResource(R.drawable.air_cool);
            if (para == 1) {
                imageView.setVisibility(View.VISIBLE);
            } else {
                imageView.setVisibility(View.GONE);
            }
        }
    }

    private void UpdateAirComfort(int para) {
        ImageView imageView = (ImageView) mLayout.findViewById(R.id.air_comfort);
        if (imageView != null) {
            if (para == 1) {
                imageView.setVisibility(View.VISIBLE);
            } else {
                imageView.setVisibility(View.GONE);
            }
        }
    }

    private void UpdateAirHeat(int para) {
        ImageView imageView = (ImageView) mLayout.findViewById(R.id.air_heat);
        if (imageView != null) {
            imageView.setImageResource(R.drawable.heat);
            if (para == 1) {
                imageView.setVisibility(View.VISIBLE);
            } else {
                imageView.setVisibility(View.GONE);
            }
        }
    }

    //R.id.textview_left_right
    public void setHasWindLR(int id) {
        mLayout.findViewById(id).setVisibility(View.VISIBLE);
    }

    public void setWindLevelLR(int direction) {
        TextView tv = (TextView) mLayout.findViewById(R.id.textview_left_right);
        if (direction == 0)
            tv.setText("L");
        else
            tv.setText("R");
    }
}
