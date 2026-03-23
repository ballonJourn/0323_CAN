package com.hcn.autocan.raise.VW_MQB;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.util.Util;

import java.util.ArrayList;
import java.util.Calendar;

public class ElectricManagementFragment extends BaseFragment {
    private static final String TAG = ElectricManagementFragment.class.getName();
    TextView tv_electric_management_next_time;
    TextView tv_electric_management_temp;
    TextView tv_electric_management_charge_electricity;
    ImageView iv_electric_management_charge;
    ImageView iv_electric_management_airctrl;
    View electric_management_status_item1;
    View electric_management_status_item2;
    View electric_management_status_item3;

    int currentSettingItemID = 0;
    private CheckBox cb_electric_management_item1;
    private TextView tv_time_electric_managgement_item1;
    private TextView tv_repeat_electric_management_item1;
    private TextView tv_status_electric_management_item1;
    private ImageView iv_status_charger_electric_management_item1;
    private ImageView iv_status_airctrl_electric_management_item1;

    private ImageButton ib_settings_electric_management_item1;
    private CheckBox cb_electric_management_item2;
    private TextView tv_time_electric_managgement_item2;
    private TextView tv_repeat_electric_management_item2;
    private TextView tv_status_electric_management_item2;
    private ImageView iv_status_charger_electric_management_item2;
    private ImageView iv_status_airctrl_electric_management_item2;
    private ImageButton ib_settings_electric_management_item2;
    private CheckBox cb_electric_management_item3;
    private TextView tv_time_electric_managgement_item3;
    private TextView tv_repeat_electric_management_item3;
    private TextView tv_status_electric_management_item3;
    private ImageView iv_status_charger_electric_management_item3;
    private ImageView iv_status_airctrl_electric_management_item3;
    private ImageButton ib_settings_electric_management_item3;
    private TimeSetView start_time_time_set_view;
    private CheckBox cb_charge_start_time;
    private CheckBox cb_airctrl_start_time;
    private CheckBox cb_night_start_time;
    private Spinner spinner_repetition_selects;
    private Button week1;
    private Button week2;
    private Button week3;
    private Button week4;
    private Button week5;
    private Button week6;
    private Button week7;
    private TimeSetView night_start_time_time_set_view;
    private TimeSetView night_end_time_time_set_view;
    private TextView tv_night_start_time;
    private Button btn_electric_start_time_confirm;
    private Button btn_electric_night_time_confirm;
    private ElectricManagementBaseDecoder myDecoder;
    private int nextStartItemId;


    private ImageView iv_time_update_item1;
    private ImageView iv_time_update_item2;
    private ImageView iv_time_update_item3;

    @Override
    protected int setLayoutResouceId() {
        return R.layout.electric_management_fragment;
    }

    @Override
    protected void initView() {
        myDecoder =(ElectricManagementBaseDecoder)mActivity.getCanService().getBaseDecorder();
        setElectricManagementCallBack(myDecoder.getElectricManagementCallBack());
        initMainLayout();
        initStartTimeLayout();
        initNightTImeLayout();
        Refresh(0, 0);
    }


    View electric_management_main_container;
    View electric_management_start_time_layout;
    View electric_management_night_time_layout;


   private ElectricManagementCallBack mElectricManagementCallBack=null;

//    public ElectricManagementCallBack getmElectricManagementCallBack() {
//        return mElectricManagementCallBack;
//    }

    public void setElectricManagementCallBack(ElectricManagementCallBack emc) {
        this.mElectricManagementCallBack = emc;
    }

    private void initNightTImeLayout() {
        electric_management_night_time_layout = findViewById(R.id.electric_management_night_time_layout);
        night_start_time_time_set_view = electric_management_night_time_layout.findViewById(R.id.night_start_time_time_set_view);
        night_end_time_time_set_view = electric_management_night_time_layout.findViewById(R.id.night_end_time_time_set_view);
        night_end_time_time_set_view.setMinuteStep(ElectricManagementInfo.night_charge_minute_step);
        night_start_time_time_set_view.setMinuteStep(ElectricManagementInfo.night_charge_minute_step);
        btn_electric_night_time_confirm = electric_management_night_time_layout.findViewById(R.id.btn_electric_night_time_confirm);
//        Log.e(TAG, "btn_electric_start_time_confirm" + (btn_electric_night_time_confirm == null));
        btn_electric_night_time_confirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switch (currentSettingItemID) {
                    case 1:
                        ElectricManagementInfo.item1_night_start_time_hour = night_start_time_time_set_view.getHour();
                        ElectricManagementInfo.item1_night_start_time_minute = night_start_time_time_set_view.getMinute();
                        ElectricManagementInfo.item1_night_end_time_hour = night_end_time_time_set_view.getHour();
                        ElectricManagementInfo.item1_night_end_time_minute = night_end_time_time_set_view.getMinute();
                        break;
                    case 2:
                        ElectricManagementInfo.item2_night_start_time_hour = night_start_time_time_set_view.getHour();
                        ElectricManagementInfo.item2_night_start_time_minute = night_start_time_time_set_view.getMinute();
                        ElectricManagementInfo.item2_night_end_time_hour = night_end_time_time_set_view.getHour();
                        ElectricManagementInfo.item2_night_end_time_minute = night_end_time_time_set_view.getMinute();

                        break;
                    case 3:
                        ElectricManagementInfo.item3_night_start_time_hour = night_start_time_time_set_view.getHour();
                        ElectricManagementInfo.item3_night_start_time_minute = night_start_time_time_set_view.getMinute();
                        ElectricManagementInfo.item3_night_end_time_hour = night_end_time_time_set_view.getHour();
                        ElectricManagementInfo.item3_night_end_time_minute = night_end_time_time_set_view.getMinute();
                        break;
                }
                Refresh(0, 0);
                setStartTimeLayoutVisible();
            }
        });
    }

    private void initStartTimeLayout() {
        electric_management_start_time_layout = findViewById(R.id.electric_management_start_time_layout);
        btn_electric_start_time_confirm = electric_management_start_time_layout.findViewById(R.id.btn_confirm_start_time);
        btn_electric_start_time_confirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                switch (currentSettingItemID) {
                    case 1:
                        ElectricManagementInfo.item1_start_time_hour = start_time_time_set_view.getHour();
                        ElectricManagementInfo.item1_start_time_minute = start_time_time_set_view.getMinute();
                        break;
                    case 2:
                        ElectricManagementInfo.item2_start_time_hour = start_time_time_set_view.getHour();
                        ElectricManagementInfo.item2_start_time_minute = start_time_time_set_view.getMinute();
                        break;
                    case 3:
                        ElectricManagementInfo.item3_start_time_hour = start_time_time_set_view.getHour();
                        ElectricManagementInfo.item3_start_time_minute = start_time_time_set_view.getMinute();
                        break;
                }
                tv_electric_management_next_time.setText(getNextStartTime());
                setMainLayoutVisible();
                if (mElectricManagementCallBack != null) {
                    mElectricManagementCallBack.onCallBackClick(v);
                } else {
                    myDecoder.sendCmdToCan(getStartTimeData(currentSettingItemID), 12);
                }
            }
        });
        tv_night_start_time = electric_management_start_time_layout.findViewById(R.id.tv_night_start_time);
        tv_night_start_time.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setNightTimeLayoutVisible();
            }
        });
        spinner_repetition_selects = findViewById(R.id.spinner_repetition_selects);
        String[] repetition = {getString(R.string.str_single), getString(R.string.str_repeat)};
        spinner_repetition_selects.setAdapter(new ArrayAdapter<String>(getActivity(), android.R.layout.simple_spinner_dropdown_item, repetition));

        spinner_repetition_selects.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                switch (currentSettingItemID) {
                    case 1:
                        ElectricManagementInfo.item1_repeat_mode = position;
                        getWeeksRepeatInfo(ElectricManagementInfo.item1_repeat_weeks);
                        selectItemRepeatModel = ElectricManagementInfo.item1_repeat_mode;
                        break;
                    case 2:
                        ElectricManagementInfo.item2_repeat_mode = position;
                        getWeeksRepeatInfo(ElectricManagementInfo.item2_repeat_weeks);
                        selectItemRepeatModel = ElectricManagementInfo.item2_repeat_mode;
                        break;
                    case 3:
                        ElectricManagementInfo.item3_repeat_mode = position;
                        getWeeksRepeatInfo(ElectricManagementInfo.item3_repeat_weeks);
                        selectItemRepeatModel = ElectricManagementInfo.item3_repeat_mode;
                        break;
                }
                if (selectItemRepeatModel == 0) {
                    for (int i = 0; i <= 6; i++) {
                        weekselect[i] = false;
                    }
                }
                updateWeekSelect();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        start_time_time_set_view = electric_management_start_time_layout.findViewById(R.id.start_time_time_set_view);
        cb_charge_start_time = electric_management_start_time_layout.findViewById(R.id.cb_charge_start_time);
        cb_charge_start_time.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                switch (currentSettingItemID) {
                    case 1:
                        ElectricManagementInfo.item1_is_charge = isChecked ? 1 : 0;

                        break;
                    case 2:
                        ElectricManagementInfo.item2_is_charge = isChecked ? 1 : 0;
                        break;
                    case 3:
                        ElectricManagementInfo.item3_is_charge = isChecked ? 1 : 0;
                        break;
                }
                if (!isChecked) {
                    if (!cb_airctrl_start_time.isChecked()) {
                        cb_airctrl_start_time.setChecked(true);
                    }
                }
            }
        });
        cb_airctrl_start_time = electric_management_start_time_layout.findViewById(R.id.cb_airctrl_start_time);
        cb_airctrl_start_time.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                switch (currentSettingItemID) {
                    case 1:
                        ElectricManagementInfo.item1_is_air_control = isChecked ? 1 : 0;
                        break;
                    case 2:
                        ElectricManagementInfo.item2_is_air_control = isChecked ? 1 : 0;
                        break;
                    case 3:
                        ElectricManagementInfo.item3_is_air_control = isChecked ? 1 : 0;
                        break;
                }
                if (!isChecked) {
                    if (!cb_charge_start_time.isChecked()) {
                        cb_charge_start_time.setChecked(true);
                    }
                }
            }
        });
        cb_night_start_time = electric_management_start_time_layout.findViewById(R.id.cb_night_start_time);
        cb_night_start_time.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                switch (currentSettingItemID) {
                    case 1:
                        ElectricManagementInfo.item1_is_night_charge_select = isChecked ? 1 : 0;
                        break;
                    case 2:
                        ElectricManagementInfo.item2_is_night_charge_select = isChecked ? 1 : 0;
                        break;
                    case 3:
                        ElectricManagementInfo.item3_is_night_charge_select = isChecked ? 1 : 0;
                        break;
                }
            }
        });

        week1 = electric_management_start_time_layout.findViewById(R.id.week1);
        week2 = electric_management_start_time_layout.findViewById(R.id.week2);
        week3 = electric_management_start_time_layout.findViewById(R.id.week3);
        week4 = electric_management_start_time_layout.findViewById(R.id.week4);
        week5 = electric_management_start_time_layout.findViewById(R.id.week5);
        week6 = electric_management_start_time_layout.findViewById(R.id.week6);
        week7 = electric_management_start_time_layout.findViewById(R.id.week7);
        week1.setOnClickListener(weeksClickListener);
        week2.setOnClickListener(weeksClickListener);
        week3.setOnClickListener(weeksClickListener);
        week4.setOnClickListener(weeksClickListener);
        week5.setOnClickListener(weeksClickListener);
        week6.setOnClickListener(weeksClickListener);
        week7.setOnClickListener(weeksClickListener);
    }

    private View.OnClickListener weeksClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            int index = 0;
            switch (v.getId()) {
                case R.id.week1:
                    weekselect[0] = weekselect[0] ? false : true;
                    index = 0;
                    break;
                case R.id.week2:
                    weekselect[1] = weekselect[1] ? false : true;
                    index = 1;
                    break;
                case R.id.week3:
                    index = 2;
                    weekselect[2] = weekselect[2] ? false : true;
                    break;
                case R.id.week4:
                    index = 3;
                    weekselect[3] = weekselect[3] ? false : true;
                    break;
                case R.id.week5:
                    index = 4;
                    weekselect[4] = weekselect[4] ? false : true;
                    break;
                case R.id.week6:
                    index = 5;
                    weekselect[5] = weekselect[5] ? false : true;
                    break;
                case R.id.week7:
                    index = 6;
                    weekselect[6] = weekselect[6] ? false : true;
                    break;
            }
            if (selectItemRepeatModel == 0) {
                setOtherWeekUnselected(index);
            }
//            for (int i = 0; i <= 6; i++) {
//                Log.e(TAG, "weekselect[" + i + "]=" + weekselect[i]);
//            }
            switch (currentSettingItemID) {
                case 1:
                    ElectricManagementInfo.item1_repeat_weeks = (byte) (
                            (weekselect[0] ? 1 << 1 : 0 << 1) |
                                    (weekselect[1] ? 1 << 2 : 0 << 2) |
                                    (weekselect[2] ? 1 << 3 : 0 << 3) |
                                    (weekselect[3] ? 1 << 4 : 0 << 4) |
                                    (weekselect[4] ? 1 << 5 : 0 << 5) |
                                    (weekselect[5] ? 1 << 6 : 0 << 6) |
                                    (weekselect[6] ? 1 << 7 : 0 << 7)
                    );
                    break;
                case 2:
                    ElectricManagementInfo.item2_repeat_weeks = (byte) (
                            (weekselect[0] ? 1 << 1 : 0 << 1) |
                                    (weekselect[1] ? 1 << 2 : 0 << 2) |
                                    (weekselect[2] ? 1 << 3 : 0 << 3) |
                                    (weekselect[3] ? 1 << 4 : 0 << 4) |
                                    (weekselect[4] ? 1 << 5 : 0 << 5) |
                                    (weekselect[5] ? 1 << 6 : 0 << 6) |
                                    (weekselect[6] ? 1 << 7 : 0 << 7)
                    );
                    break;
                case 3:
                    ElectricManagementInfo.item3_repeat_weeks = (byte) (
                            (weekselect[0] ? 1 << 1 : 0 << 1) |
                                    (weekselect[1] ? 1 << 2 : 0 << 2) |
                                    (weekselect[2] ? 1 << 3 : 0 << 3) |
                                    (weekselect[3] ? 1 << 4 : 0 << 4) |
                                    (weekselect[4] ? 1 << 5 : 0 << 5) |
                                    (weekselect[5] ? 1 << 6 : 0 << 6) |
                                    (weekselect[6] ? 1 << 7 : 0 << 7)
                    );
                    break;
            }
            updateWeekSelect();
        }
    };

    private void setOtherWeekUnselected(int index) {
        for (int i = 0; i <= 6; i++) {
            if (i != index)
                weekselect[i] = false;
        }
    }

    int selectItemRepeatModel = 0;

    private void updateWeekSelect() {
        week1.setBackgroundColor(weekselect[0] ? Color.GREEN : Color.GRAY);
        week2.setBackgroundColor(weekselect[1] ? Color.GREEN : Color.GRAY);
        week3.setBackgroundColor(weekselect[2] ? Color.GREEN : Color.GRAY);
        week4.setBackgroundColor(weekselect[3] ? Color.GREEN : Color.GRAY);
        week5.setBackgroundColor(weekselect[4] ? Color.GREEN : Color.GRAY);
        week6.setBackgroundColor(weekselect[5] ? Color.GREEN : Color.GRAY);
        week7.setBackgroundColor(weekselect[6] ? Color.GREEN : Color.GRAY);
        tv_electric_management_next_time.setText(getNextStartTime());
    }

    private int getFirstSelectWeekIndex() {
        int index = 0;
        for (int i = 0; i <= 6; i++) {
            if (weekselect[i]) index = i;
        }
        return index;
    }

    private byte[] getStartTimeData(int itemID) {
        byte[] data = new byte[12];
        data[0] = (byte) 0xA5;
        data[1] = (byte) 10;
        switch (itemID) {
            case 1:
                data[2] = (byte) 0X01;
                data[3] = (byte) ElectricManagementInfo.item1_start_time_hour;
                data[4] = (byte) ElectricManagementInfo.item1_start_time_minute;
                data[5] = (byte) (ElectricManagementInfo.item1_repeat_mode << 7
                        | ElectricManagementInfo.item1_is_charge << 6
                        | ElectricManagementInfo.item1_is_air_control << 5
                        | ElectricManagementInfo.item1_is_night_charge_select << 4
                        | ElectricManagementInfo.item1_is_night_charge_electric << 1);
                data[6] = ElectricManagementInfo.item1_repeat_weeks;
                data[7] = (byte) ElectricManagementInfo.item1_night_start_time_hour;
                data[8] = (byte) ElectricManagementInfo.item1_night_start_time_minute;
                data[9] = (byte) ElectricManagementInfo.item1_night_end_time_hour;
                data[10] = (byte) ElectricManagementInfo.item1_night_end_time_minute;
                data[11] = (byte) ElectricManagementInfo.item1_charge_max;
                break;
            case 2:
                data[2] = (byte) 0X02;
                data[3] = (byte) ElectricManagementInfo.item2_start_time_hour;
                data[4] = (byte) ElectricManagementInfo.item2_start_time_minute;
                data[5] = (byte) (ElectricManagementInfo.item2_repeat_mode << 7
                        | ElectricManagementInfo.item2_is_charge << 6
                        | ElectricManagementInfo.item2_is_air_control << 5
                        | ElectricManagementInfo.item2_is_night_charge_select << 4
                        | ElectricManagementInfo.item2_is_night_charge_electric << 1);
                data[6] = ElectricManagementInfo.item2_repeat_weeks;
                data[7] = (byte) ElectricManagementInfo.item2_night_start_time_hour;
                data[8] = (byte) ElectricManagementInfo.item2_night_start_time_minute;
                data[9] = (byte) ElectricManagementInfo.item2_night_end_time_hour;
                data[10] = (byte) ElectricManagementInfo.item2_night_end_time_minute;
                data[11] = (byte) ElectricManagementInfo.item2_charge_max;
                break;
            case 3:
                data[2] = (byte) 0X03;
                data[3] = (byte) ElectricManagementInfo.item3_start_time_hour;
                data[4] = (byte) ElectricManagementInfo.item3_start_time_minute;
                data[5] = (byte) (ElectricManagementInfo.item3_repeat_mode << 7
                        | ElectricManagementInfo.item3_is_charge << 6
                        | ElectricManagementInfo.item3_is_air_control << 5
                        | ElectricManagementInfo.item3_is_night_charge_select << 4
                        | ElectricManagementInfo.item3_is_night_charge_electric << 1);
                data[6] = ElectricManagementInfo.item3_repeat_weeks;
                data[7] = (byte) ElectricManagementInfo.item3_night_start_time_hour;
                data[8] = (byte) ElectricManagementInfo.item3_night_start_time_minute;
                data[9] = (byte) ElectricManagementInfo.item3_night_end_time_hour;
                data[10] = (byte) ElectricManagementInfo.item3_night_end_time_minute;
                data[11] = (byte) ElectricManagementInfo.item3_charge_max;
                break;
        }
        return data;
    }

    private void initMainLayout() {
        electric_management_main_container = findViewById(R.id.electric_management_main_container);
        tv_electric_management_next_time = findViewById(R.id.tv_electric_management_next_time);
        tv_electric_management_next_time.setText(getNextStartTime());
        iv_electric_management_charge = findViewById(R.id.iv_electric_management_charge);
        iv_electric_management_airctrl = findViewById(R.id.iv_electric_management_airctrl);
        tv_electric_management_temp = findViewById(R.id.tv_electric_management_temp);
        tv_electric_management_charge_electricity = findViewById(R.id.tv_electric_management_charge_electricity);

        electric_management_status_item1 = findViewById(R.id.electric_management_status_item1);
        iv_time_update_item1 =electric_management_status_item1.findViewById(R.id.iv_time_update);
        iv_time_update_item1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if( ElectricManagementInfo.item1_update_status == 1){
                    ElectricManagementInfo.item1_update_status = 0;
                }else if( ElectricManagementInfo.item1_update_status == 0){
                    ElectricManagementInfo.item1_update_status = 1;
                }
                if (mElectricManagementCallBack != null) {
                    mElectricManagementCallBack.onCallBackClick(v);
                }
            }
        });
//        iv_time_update_item1.setBackground(getContext().getDrawable(R.drawable.icon_repeat_time));
        cb_electric_management_item1 = electric_management_status_item1.findViewById(R.id.cb_electric_management_item);
        cb_electric_management_item1.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
//                Log.e(TAG, "isChecked-" + isChecked);
                if (isChecked) {
                    ElectricManagementInfo.item1_is_select = 1;
                } else {
                    ElectricManagementInfo.item1_is_select = 0;
                }
                if (mElectricManagementCallBack != null) {
                    mElectricManagementCallBack.onCallBackChecked( buttonView,  isChecked);
                } else {
                    myDecoder.sendCmdToCan(getItemData(), 5);
                }
            }
        });
        tv_time_electric_managgement_item1 = electric_management_status_item1.findViewById(R.id.tv_time_electric_management_item);
        tv_repeat_electric_management_item1 = electric_management_status_item1.findViewById(R.id.tv_repeat_electric_management_item);
        tv_status_electric_management_item1 = electric_management_status_item1.findViewById(R.id.tv_status_electric_management_item);
        iv_status_charger_electric_management_item1 = electric_management_status_item1.findViewById(R.id.iv_status_charger_electric_management_item);
        iv_status_airctrl_electric_management_item1 = electric_management_status_item1.findViewById(R.id.iv_status_airctrl_electric_management_item);
        iv_status_airctrl_electric_management_item1 = electric_management_status_item1.findViewById(R.id.iv_status_airctrl_electric_management_item);
        ib_settings_electric_management_item1 = electric_management_status_item1.findViewById(R.id.ib_settings_electric_management_item);
        ib_settings_electric_management_item1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                Toast.makeText(getActivity(), "ITEM1", Toast.LENGTH_SHORT).show();
                currentSettingItemID = 1;
                setStartTimeLayoutVisible();
                Refresh(0, 0);
            }
        });
        electric_management_status_item2 = findViewById(R.id.electric_management_status_item2);
        iv_time_update_item2 =electric_management_status_item2.findViewById(R.id.iv_time_update);
        iv_time_update_item2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if( ElectricManagementInfo.item2_update_status == 1){
                    ElectricManagementInfo.item2_update_status = 0;
                }else if( ElectricManagementInfo.item2_update_status == 0){
                    ElectricManagementInfo.item2_update_status = 1;
                }
                if(mElectricManagementCallBack!=null){
                    mElectricManagementCallBack.onCallBackClick(v);
                }
            }
        });
        cb_electric_management_item2 = electric_management_status_item2.findViewById(R.id.cb_electric_management_item);
        cb_electric_management_item2.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    ElectricManagementInfo.item2_is_select = 1;
                } else {
                    ElectricManagementInfo.item2_is_select = 0;
                }
                if (mElectricManagementCallBack != null) {
                    mElectricManagementCallBack.onCallBackChecked( buttonView,  isChecked);
                } else {
                    myDecoder.sendCmdToCan(getItemData(), 5);
                }
            }
        });
        tv_time_electric_managgement_item2 = electric_management_status_item2.findViewById(R.id.tv_time_electric_management_item);
        tv_repeat_electric_management_item2 = electric_management_status_item2.findViewById(R.id.tv_repeat_electric_management_item);
        tv_status_electric_management_item2 = electric_management_status_item2.findViewById(R.id.tv_status_electric_management_item);
        iv_status_charger_electric_management_item2 = electric_management_status_item2.findViewById(R.id.iv_status_charger_electric_management_item);
        iv_status_airctrl_electric_management_item2 = electric_management_status_item2.findViewById(R.id.iv_status_airctrl_electric_management_item);
        ib_settings_electric_management_item2 = electric_management_status_item2.findViewById(R.id.ib_settings_electric_management_item);
        ib_settings_electric_management_item2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                Toast.makeText(getActivity(), "ITEM2", Toast.LENGTH_SHORT).show();
                currentSettingItemID = 2;
                setStartTimeLayoutVisible();
                Refresh(0, 0);
            }
        });
        electric_management_status_item3 = findViewById(R.id.electric_management_status_item3);
        iv_time_update_item3 =electric_management_status_item3.findViewById(R.id.iv_time_update);
        iv_time_update_item3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if( ElectricManagementInfo.item3_update_status == 1){
                    ElectricManagementInfo.item3_update_status = 0;
                }else if( ElectricManagementInfo.item3_update_status == 0){
                    ElectricManagementInfo.item3_update_status = 1;
                }
                if (mElectricManagementCallBack != null) {
                    mElectricManagementCallBack.onCallBackClick(v);
                }
            }
        });
        cb_electric_management_item3 = electric_management_status_item3.findViewById(R.id.cb_electric_management_item);
        cb_electric_management_item3.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
//                Log.e(TAG, "isChecked-" + isChecked);
                if (isChecked) {
                    ElectricManagementInfo.item3_is_select = 1;
                } else {
                    ElectricManagementInfo.item3_is_select = 0;
                }
                if (mElectricManagementCallBack != null) {
                    mElectricManagementCallBack.onCallBackChecked( buttonView,  isChecked);
                } else {
                    myDecoder.sendCmdToCan(getItemData(), 5);
                }
            }
        });
        tv_time_electric_managgement_item3 = electric_management_status_item3.findViewById(R.id.tv_time_electric_management_item);
        tv_repeat_electric_management_item3 = electric_management_status_item3.findViewById(R.id.tv_repeat_electric_management_item);
        tv_status_electric_management_item3 = electric_management_status_item3.findViewById(R.id.tv_status_electric_management_item);
        iv_status_charger_electric_management_item3 = electric_management_status_item3.findViewById(R.id.iv_status_charger_electric_management_item);
        iv_status_airctrl_electric_management_item3 = electric_management_status_item3.findViewById(R.id.iv_status_airctrl_electric_management_item);
        ib_settings_electric_management_item3 = electric_management_status_item3.findViewById(R.id.ib_settings_electric_management_item);
        ib_settings_electric_management_item3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                currentSettingItemID = 3;
                setStartTimeLayoutVisible();
                Refresh(0, 0);
//                Toast.makeText(getActivity(), "ITEM3", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private byte[] getItemData() {
        byte[] data = new byte[5];
        data[0] = (byte) 0xA5;
        data[1] = (byte) 3;
        data[2] = (byte) 0X00;
        data[3] = (byte) (ElectricManagementInfo.item1_is_select |
                ElectricManagementInfo.item2_is_select << 1 |
                ElectricManagementInfo.item3_is_select << 2);
//        Log.e(TAG, " data[2]-" + data[2] + "ElectricManagementInfo.item1_is_select- " + ElectricManagementInfo.item1_is_select
//                + "ElectricManagementInfo.item2_is_select-" + ElectricManagementInfo.item2_is_select +
//                " ElectricManagementInfo.item3_is_select- " + ElectricManagementInfo.item3_is_select);
        data[4] = (byte) 0X00;
        return data;
    }

    private void setMainLayoutVisible() {
        electric_management_start_time_layout.setVisibility(View.GONE);
        electric_management_main_container.setVisibility(View.VISIBLE);
        electric_management_night_time_layout.setVisibility(View.GONE);
    }

    private void setStartTimeLayoutVisible() {
        electric_management_start_time_layout.setVisibility(View.VISIBLE);
        electric_management_main_container.setVisibility(View.GONE);
        electric_management_night_time_layout.setVisibility(View.GONE);
    }

    private void setNightTimeLayoutVisible() {
        electric_management_start_time_layout.setVisibility(View.GONE);
        electric_management_main_container.setVisibility(View.GONE);
        electric_management_night_time_layout.setVisibility(View.VISIBLE);
    }

    @Override
    protected void initData(Bundle arguments) {

    }
    String night_charge_electric_maxValue = "0A";
    @Override
    public void Refresh(int type, int canID) {
//        Log.e(TAG, "Refresh");
        tv_electric_management_next_time.setText(getNextStartTime());
        cb_electric_management_item1.setChecked(ElectricManagementInfo.item1_is_select == 1);
        cb_electric_management_item2.setChecked(ElectricManagementInfo.item2_is_select == 1);
        cb_electric_management_item3.setChecked(ElectricManagementInfo.item3_is_select == 1);
        tv_electric_management_charge_electricity.setVisibility(ElectricManagementInfo.tv_charge_electricity_visible==0?View.VISIBLE:View.GONE);
//        iv_electric_management_charge.set
        switch (nextStartItemId) {
            case 1:
                if (ElectricManagementInfo.item1_is_night_charge_electric == 0x00) {
                    night_charge_electric_maxValue = "5A";
                } else if (ElectricManagementInfo.item1_is_night_charge_electric == 0x01) {
                    night_charge_electric_maxValue = "10A";
                } else if (ElectricManagementInfo.item1_is_night_charge_electric == 0x02) {
                    night_charge_electric_maxValue = "13A";
                }else{
                    night_charge_electric_maxValue = "MAX";
                }
                tv_electric_management_charge_electricity.setText(getString(R.string.str_electric_management_night_charge) + night_charge_electric_maxValue);
                iv_electric_management_charge.setVisibility((ElectricManagementInfo.item1_is_charge == 1) ? View.VISIBLE : View.GONE);
                iv_electric_management_airctrl.setVisibility((ElectricManagementInfo.item1_is_air_control == 1) ? View.VISIBLE : View.GONE);
                break;
            case 2:
                if (ElectricManagementInfo.item2_is_night_charge_electric == 0x00) {
                    night_charge_electric_maxValue = "5A";
                } else if (ElectricManagementInfo.item2_is_night_charge_electric == 0x01) {
                    night_charge_electric_maxValue = "10A";
                } else if (ElectricManagementInfo.item2_is_night_charge_electric == 0x02) {
                    night_charge_electric_maxValue = "13A";
                }else{
                    night_charge_electric_maxValue = "MAX";
                }
                tv_electric_management_charge_electricity.setText(getString(R.string.str_electric_management_night_charge) + night_charge_electric_maxValue);
                iv_electric_management_charge.setVisibility((ElectricManagementInfo.item2_is_charge == 1) ? View.VISIBLE : View.GONE);
                iv_electric_management_airctrl.setVisibility((ElectricManagementInfo.item2_is_air_control == 1) ? View.VISIBLE : View.GONE);
                break;
            case 3:
                if (ElectricManagementInfo.item3_is_night_charge_electric == 0x00) {
                    night_charge_electric_maxValue = "5A";
                } else if (ElectricManagementInfo.item3_is_night_charge_electric == 0x01) {
                    night_charge_electric_maxValue = "10A";
                } else if (ElectricManagementInfo.item3_is_night_charge_electric == 0x02) {
                    night_charge_electric_maxValue = "13A";
                }else{
                    night_charge_electric_maxValue = "MAX";
                }
                tv_electric_management_charge_electricity.setText(getString(R.string.str_electric_management_night_charge) + night_charge_electric_maxValue);
                iv_electric_management_charge.setVisibility((ElectricManagementInfo.item3_is_charge == 1) ? View.VISIBLE : View.GONE);
                iv_electric_management_airctrl.setVisibility((ElectricManagementInfo.item3_is_air_control == 1) ? View.VISIBLE : View.GONE);
                break;
        }
//        tv_time_electric_managgement_item1.setText(ElectricManagementInfo.item1_start_time_hour
//                + ":" + ElectricManagementInfo.item1_start_time_minute);
        tv_time_electric_managgement_item1.setText(getTimeString(ElectricManagementInfo.item1_start_time_hour
                , ElectricManagementInfo.item1_start_time_minute));

//        tv_time_electric_managgement_item2.setText(ElectricManagementInfo.item2_start_time_hour
//                + ":" + ElectricManagementInfo.item2_start_time_minute);
        tv_time_electric_managgement_item2.setText(getTimeString(ElectricManagementInfo.item2_start_time_hour
                , ElectricManagementInfo.item2_start_time_minute));


//        tv_time_electric_managgement_item3.setText(ElectricManagementInfo.item3_start_time_hour
//                + ":" + ElectricManagementInfo.item3_start_time_minute);
        tv_time_electric_managgement_item3.setText(getTimeString(ElectricManagementInfo.item3_start_time_hour
                , ElectricManagementInfo.item3_start_time_minute));

        tv_repeat_electric_management_item1.setText(getWeeksRepeatInfo(ElectricManagementInfo.item1_repeat_weeks));
        tv_repeat_electric_management_item2.setText(getWeeksRepeatInfo(ElectricManagementInfo.item2_repeat_weeks));
        tv_repeat_electric_management_item3.setText(getWeeksRepeatInfo(ElectricManagementInfo.item3_repeat_weeks));

        iv_time_update_item1.setBackground((ElectricManagementInfo.item1_update_status == 1) ? getContext().getDrawable(R.drawable.icon_repeat_time)
                : getContext().getDrawable(R.drawable.icon_repeat_time_p));
        iv_time_update_item2.setBackground((ElectricManagementInfo.item2_update_status == 1) ? getContext().getDrawable(R.drawable.icon_repeat_time)
                : getContext().getDrawable(R.drawable.icon_repeat_time_p));
        iv_time_update_item3.setBackground((ElectricManagementInfo.item3_update_status == 1) ? getContext().getDrawable(R.drawable.icon_repeat_time)
                : getContext().getDrawable(R.drawable.icon_repeat_time_p));

        tv_status_electric_management_item1.setText(getControlStatus(ElectricManagementInfo.item1_is_charge, ElectricManagementInfo.item1_is_air_control));
        tv_status_electric_management_item2.setText(getControlStatus(ElectricManagementInfo.item2_is_charge, ElectricManagementInfo.item2_is_air_control));
        tv_status_electric_management_item3.setText(getControlStatus(ElectricManagementInfo.item3_is_charge, ElectricManagementInfo.item3_is_air_control));

        iv_status_airctrl_electric_management_item1.setVisibility(ElectricManagementInfo.item1_is_air_control == 1 ? View.VISIBLE : View.GONE);
        iv_status_charger_electric_management_item1.setVisibility(ElectricManagementInfo.item1_is_charge == 1 ? View.VISIBLE : View.GONE);
        iv_status_airctrl_electric_management_item2.setVisibility(ElectricManagementInfo.item2_is_air_control == 1 ? View.VISIBLE : View.GONE);
        iv_status_charger_electric_management_item2.setVisibility(ElectricManagementInfo.item2_is_charge == 1 ? View.VISIBLE : View.GONE);
        iv_status_airctrl_electric_management_item3.setVisibility(ElectricManagementInfo.item3_is_air_control == 1 ? View.VISIBLE : View.GONE);
        iv_status_charger_electric_management_item3.setVisibility(ElectricManagementInfo.item3_is_charge == 1 ? View.VISIBLE : View.GONE);
        night_end_time_time_set_view.setMinuteStep(ElectricManagementInfo.night_charge_minute_step);
        night_start_time_time_set_view.setMinuteStep(ElectricManagementInfo.night_charge_minute_step);
//        start_time_time_set_view.set
        switch (currentSettingItemID) {
            case 1:
                start_time_time_set_view.setHour(ElectricManagementInfo.item1_start_time_hour);
                start_time_time_set_view.setMinute(ElectricManagementInfo.item1_start_time_minute);
                cb_charge_start_time.setChecked(ElectricManagementInfo.item1_is_charge == 1);
                cb_airctrl_start_time.setChecked(ElectricManagementInfo.item1_is_air_control == 1);
                cb_night_start_time.setChecked(ElectricManagementInfo.item1_is_night_charge_select == 1);
                tv_night_start_time.setText(getTimeString(ElectricManagementInfo.item1_night_start_time_hour, ElectricManagementInfo.item1_night_start_time_minute)
                        + " ~ " + getTimeString(ElectricManagementInfo.item1_night_end_time_hour, ElectricManagementInfo.item1_night_end_time_minute));
                spinner_repetition_selects.setSelection(ElectricManagementInfo.item1_repeat_mode, true);
                getWeeksRepeatInfo(ElectricManagementInfo.item1_repeat_weeks);
                night_start_time_time_set_view.setHour(ElectricManagementInfo.item1_night_start_time_hour);
                night_start_time_time_set_view.setMinute(ElectricManagementInfo.item1_night_start_time_minute);
                night_end_time_time_set_view.setHour(ElectricManagementInfo.item1_night_end_time_hour);
                night_end_time_time_set_view.setMinute(ElectricManagementInfo.item1_night_end_time_minute);
                break;
            case 2:
                start_time_time_set_view.setHour(ElectricManagementInfo.item2_start_time_hour);
                start_time_time_set_view.setMinute(ElectricManagementInfo.item2_start_time_minute);
                tv_night_start_time.setText(getTimeString(ElectricManagementInfo.item2_night_start_time_hour, ElectricManagementInfo.item2_night_start_time_minute)
                        + " ~ " + getTimeString(ElectricManagementInfo.item2_night_end_time_hour, ElectricManagementInfo.item2_night_end_time_minute));
                cb_charge_start_time.setChecked(ElectricManagementInfo.item2_is_charge == 1);
                cb_airctrl_start_time.setChecked(ElectricManagementInfo.item2_is_air_control == 1);
                cb_night_start_time.setChecked(ElectricManagementInfo.item2_is_night_charge_select == 1);
                spinner_repetition_selects.setSelection(ElectricManagementInfo.item2_repeat_mode, true);
                getWeeksRepeatInfo(ElectricManagementInfo.item2_repeat_weeks);

                night_start_time_time_set_view.setHour(ElectricManagementInfo.item2_night_start_time_hour);
                night_start_time_time_set_view.setMinute(ElectricManagementInfo.item2_night_start_time_minute);
                night_end_time_time_set_view.setHour(ElectricManagementInfo.item2_night_end_time_hour);
                night_end_time_time_set_view.setMinute(ElectricManagementInfo.item2_night_end_time_minute);
                break;
            case 3:
                start_time_time_set_view.setHour(ElectricManagementInfo.item3_start_time_hour);
                start_time_time_set_view.setMinute(ElectricManagementInfo.item3_start_time_minute);
                tv_night_start_time.setText(getTimeString(ElectricManagementInfo.item3_night_start_time_hour, ElectricManagementInfo.item3_night_start_time_minute)
                        + " ~ " + getTimeString(ElectricManagementInfo.item3_night_end_time_hour, ElectricManagementInfo.item3_night_end_time_minute));
                cb_charge_start_time.setChecked(ElectricManagementInfo.item3_is_charge == 1);
                cb_airctrl_start_time.setChecked(ElectricManagementInfo.item3_is_air_control == 1);
                cb_night_start_time.setChecked(ElectricManagementInfo.item3_is_night_charge_select == 1);
                spinner_repetition_selects.setSelection(ElectricManagementInfo.item3_repeat_mode, true);
                getWeeksRepeatInfo(ElectricManagementInfo.item3_repeat_weeks);
                night_start_time_time_set_view.setHour(ElectricManagementInfo.item3_night_start_time_hour);
                night_start_time_time_set_view.setMinute(ElectricManagementInfo.item3_night_start_time_minute);
                night_end_time_time_set_view.setHour(ElectricManagementInfo.item3_night_end_time_hour);
                night_end_time_time_set_view.setMinute(ElectricManagementInfo.item3_night_end_time_minute);
                break;
        }
        updateWeekSelect();
    }

    private String getControlStatus(int is_charge, int is_air_control) {
        String s = "";
        if (is_charge == 1) {
            s += (getString(R.string.str_electric_management_is_charge) + " ");
        }
        if (is_air_control == 1)
            s += getString(R.string.str_electric_management_is_air);
        return s;
    }

    //     CanApp.GetInstance().getActivity()
    int[] weeks = {
            R.string.monday, R.string.tuesday,
            R.string.wednesday, R.string.thursday,
            R.string.friday, R.string.saturday,
            R.string.sunday
    };
    boolean[] weekselect = {false, false, false, false, false, false, false};

    private String getWeeksRepeatInfo(byte repeat_weeks) {
        String s = "";
        for (int i = 1; i <= 7; i++) {
            if (Util.getData(repeat_weeks, i) == 1) {
                weekselect[i - 1] = true;
                s += (CanApp.GetInstance().getActivity().getString(weeks[i - 1]) + " ");
            } else {
                weekselect[i - 1] = false;
            }
        }
        getNextStartTime();
        return s;
    }

    public String getNextStartTime() {
        Calendar calendar = Calendar.getInstance();
        String s = "";
        int arr[][] = {
                {ElectricManagementInfo.item1_start_time_hour, ElectricManagementInfo.item1_start_time_hour},
                {ElectricManagementInfo.item2_start_time_hour, ElectricManagementInfo.item2_start_time_hour},
                {ElectricManagementInfo.item3_start_time_hour, ElectricManagementInfo.item3_start_time_hour}
        };
        int currentHour = calendar.get(Calendar.HOUR_OF_DAY);
        int currentMinute = calendar.get(Calendar.MINUTE);
        int currentWeekday = calendar.get(Calendar.DAY_OF_WEEK) - 1;
        if (currentWeekday == 0)
            currentWeekday = 7;
        //判断勾选的选项
        ArrayList<Integer> itemList = new ArrayList<>();
        if (ElectricManagementInfo.item1_is_select == 1) {
            itemList.add(1);
        }
        if (ElectricManagementInfo.item2_is_select == 1) {
            itemList.add(2);
        }
        if (ElectricManagementInfo.item3_is_select == 1) {
            itemList.add(3);
        }
//        for (int i :
//                itemList) {
//            Log.e(TAG, i + "---itemList");
//
//        }
        ArrayList<Integer> itemStartTimeList = new ArrayList<>();//存储所有勾选时间的秒值
        //周一到周日计算,周一晚上23点10分的秒值为 1*100000+23*1000+10*10+itemid
        for (int itemId
                : itemList) {
            switch (itemId) {
                case 1:
                    for (int i = 1; i <= 7; i++) {
                        if (Util.getData(ElectricManagementInfo.item1_repeat_weeks, i) == 1) {
                            itemStartTimeList.add(i * 100000
                                    + ElectricManagementInfo.item1_start_time_hour * 1000
                                    + ElectricManagementInfo.item1_start_time_minute * 10
                                    + itemId);
                        }
                    }
                    break;
                case 2:
                    for (int j = 1; j <= 7; j++) {
                        if (Util.getData(ElectricManagementInfo.item2_repeat_weeks, j) == 1) {
                            itemStartTimeList.add(j * 100000
                                    + ElectricManagementInfo.item2_start_time_hour * 1000
                                    + ElectricManagementInfo.item2_start_time_minute * 10
                                    + itemId);
                        }
                    }
                    break;
                case 3:
                    for (int k = 1; k <= 7; k++) {
                        if (Util.getData(ElectricManagementInfo.item3_repeat_weeks, k) == 1) {
                            itemStartTimeList.add(k * 100000
                                    + ElectricManagementInfo.item3_start_time_hour * 1000
                                    + ElectricManagementInfo.item3_start_time_minute * 10
                                    + itemId);
                        }
                    }
                    break;

            }
        }

//        for (int i :
//                itemStartTimeList) {
//            Log.e(TAG, i + "---itemStartTimeList");
//
//        }
        //获取当前的时间秒值
        int nextStartTime = 0;
        int maxTime = 0;
        int minTime = 0;
//        int currentSeconds = currentWeekday * 24 * 60 * 60 + currentHour * 60 * 60 + currentMinute * 60;
        int currentSeconds = currentWeekday * 100000 + currentHour * 1000 + currentMinute * 10;
        for (int repeatTime : itemStartTimeList) {
            //两种情况
            if (nextStartTime == 0) {
                nextStartTime = repeatTime;
            }
            if (minTime == 0) {
                minTime = repeatTime;
            }
            if (repeatTime < minTime) {
                minTime = repeatTime;//获取最小时间
            }
            if (maxTime == 0) {
                maxTime = repeatTime;
            }
            if (repeatTime > maxTime) {
                maxTime = repeatTime;//获取最大时间
            }
            //正常比大小,有时间大余当前时间
//            Log.e(TAG, repeatTime + "---repeatTime");
            if (repeatTime > currentSeconds) {
                if ((repeatTime - currentSeconds) < (nextStartTime - currentSeconds)) {
                    nextStartTime = repeatTime;
//                    Log.e(TAG, nextStartTime + "---nextStartTime--1");
                } else if (nextStartTime - currentSeconds < 0) {
                    nextStartTime = repeatTime;
                }
            }

        }
//                    Log.e(TAG, nextStartTime + "---nextStartTime--2");
        //无大余当前的时间则比小,越小的越接近
        if (maxTime < currentSeconds) {
            nextStartTime = minTime;
        }
//        Log.e(TAG, "currentHour-" + currentHour + "- currentMinute -" + currentMinute + "- currentWeekday -" + currentWeekday);
        //把时间还原,转化为字符串
        int week = nextStartTime / 100000;
        int hour = nextStartTime % 100000 / 1000;
        int minute = nextStartTime % 100000 % 1000 / 10;
        nextStartItemId = nextStartTime % 100000 % 1000 % 10;
        String weekday = "";
        switch (week) {
            case 1:
                weekday = getString(R.string.monday);
                break;
            case 2:
                weekday = getString(R.string.tuesday);
                break;
            case 3:
                weekday = getString(R.string.wednesday);
                break;
            case 4:
                weekday = getString(R.string.thursday);
                break;
            case 5:
                weekday = getString(R.string.friday);
                break;
            case 6:
                weekday = getString(R.string.saturday);
                break;
            case 7:
                weekday = getString(R.string.sunday);
                break;
        }
        s = getString(R.string.str_electric_management_next_start_time) + "\n" + weekday + "\n" + (hour >= 10 ? hour : ("0" + hour)) + ":" + (minute >= 10 ? minute : ("0" + minute));
//        Log.e(TAG, "Max:" + maxTime + " mintime-" + minTime + "-currentTime-" + currentSeconds + s);
        return s;
    }

    private String getTimeString(int hour, int minute) {
        String s = "";
        s = "" + ((hour < 10) ? ("0" + hour) : hour) + ":" + ((minute < 10) ? ("0" + minute) : minute);
        return s;
    }
    public interface ElectricManagementCallBack {
        public void onCallBackClick(View v);
        public void onCallBackChecked(View v,boolean checked);
    }
}
