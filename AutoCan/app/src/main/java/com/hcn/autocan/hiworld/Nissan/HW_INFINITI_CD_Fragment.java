package com.hcn.autocan.hiworld.Nissan;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class HW_INFINITI_CD_Fragment extends BaseFragment implements View.OnClickListener {

    public static final String TAG = HW_INFINITI_CD_Fragment.class.getSimpleName();

    private HW_Nissan_INFINITICanData mCandata;
    private Decoder_HW_INFINITI mDecoder;

    private Button btn_play,btn_stop,btn_ok,btn_cycle_mode;
    private Button btn_up,btn_down,btn_left,btn_right;
    private Button btn_jump_left,btn_jump_right,btn_cm_left,btn_cm_right;
    private Button btn_main_menu,btn_title_menu,btn_up_title,btn_next_title;
    private Button btn_car_media_source_cutting;
    private TextView tv_song_name_txt,tv_current_track_txt,tv_total_track_txt,tv_current_time_txt;

    @Override
    protected int setLayoutResouceId() {
        return R.layout.hw_infiniti_cd_fragment;
    }

    @Override
    protected void initView() {
        tv_song_name_txt = (TextView) findViewById(R.id.tv_song_name_txt);
        tv_current_track_txt = (TextView) findViewById(R.id.tv_current_track_txt);
        tv_total_track_txt = (TextView) findViewById(R.id.tv_total_track_txt);
        tv_current_time_txt = (TextView) findViewById(R.id.tv_current_time_txt);

        btn_play = (Button) findViewById(R.id.btn_play);
        btn_stop = (Button) findViewById(R.id.btn_stop);
        btn_ok = (Button) findViewById(R.id.btn_ok);
        btn_cycle_mode = (Button) findViewById(R.id.btn_cycle_mode);
        btn_up = (Button) findViewById(R.id.btn_up);
        btn_down = (Button) findViewById(R.id.btn_down);
        btn_left = (Button) findViewById(R.id.btn_left);
        btn_right = (Button) findViewById(R.id.btn_right);
        btn_jump_left = (Button) findViewById(R.id.btn_jump_left);
        btn_jump_right = (Button) findViewById(R.id.btn_jump_right);
        btn_cm_left = (Button) findViewById(R.id.btn_cm_left);
        btn_cm_right = (Button) findViewById(R.id.btn_cm_right);
        btn_main_menu = (Button) findViewById(R.id.btn_main_menu);
        btn_title_menu = (Button) findViewById(R.id.btn_title_menu);
        btn_up_title = (Button) findViewById(R.id.btn_up_title);
        btn_next_title = (Button) findViewById(R.id.btn_next_title);
        btn_car_media_source_cutting=(Button)findViewById(R.id.btn_car_media_source_cutting) ;
        btn_play.setOnClickListener(this);
        btn_stop.setOnClickListener(this);
        btn_ok.setOnClickListener(this);
        btn_cycle_mode.setOnClickListener(this);
        btn_up.setOnClickListener(this);
        btn_down.setOnClickListener(this);
        btn_left.setOnClickListener(this);
        btn_right.setOnClickListener(this);
        btn_jump_left.setOnClickListener(this);
        btn_jump_right.setOnClickListener(this);
        btn_cm_left.setOnClickListener(this);
        btn_cm_right.setOnClickListener(this);
        btn_main_menu.setOnClickListener(this);
        btn_title_menu.setOnClickListener(this);
        btn_up_title.setOnClickListener(this);
        btn_next_title.setOnClickListener(this);
        btn_car_media_source_cutting.setOnClickListener(this);
    }

    @Override
    protected void initData(Bundle arguments) {
        if(mActivity.getCanService() != null){
            mDecoder = (Decoder_HW_INFINITI) mActivity.getCanService().getBaseDecorder();
            mCandata = (HW_Nissan_INFINITICanData) mActivity.getCanService().getBaseDecorder().getCanbusData();
        }
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if(!hidden) {
            updateUI();
        }
    }

    @Override
    public void Refresh(int type, int canID) {
        if(type== CanBaseData.CanCDType) {
            updateUI();
        }
    }

    @Override
    public void onClick(View v) {
//        mDecoder.callBackOnCDClick(v);
        switch (v.getId()) {
            case R.id.btn_play:
                if(btn_play.getText().equals(getString(R.string.bnr_mazda_play))) {
                    btn_play.setText(R.string.bnr_mazda_pause);
                    mDecoder.sendStringCmd("02AC0100");
                    break;
                }else {
                    btn_play.setText(R.string.bnr_mazda_play);
                    mDecoder.sendStringCmd("02AC0101");
                }
                break;
            case R.id.btn_stop:
                mDecoder.sendStringCmd("02AC0200");
                break;
            case R.id.btn_up:
                mDecoder.sendStringCmd("02AC0301");
                break;
            case R.id.btn_down:
                mDecoder.sendStringCmd("02AC0302");
                break;
            case R.id.btn_left:
                mDecoder.sendStringCmd("02AC0303");
                break;
            case R.id.btn_right:
                mDecoder.sendStringCmd("02AC0304");
                break;
            case R.id.btn_ok:
                mDecoder.sendStringCmd("02AC0305");
                break;
            case R.id.btn_jump_left:
                mDecoder.sendStringCmd("02AC0400");
                break;
            case R.id.btn_jump_right:
                mDecoder.sendStringCmd("02AC0500");
                break;
            case R.id.btn_cm_left:
                mDecoder.sendStringCmd("02AC0600");
                break;
            case R.id.btn_cm_right:
                mDecoder.sendStringCmd("02AC0700");
                break;
            case R.id.btn_main_menu:
                mDecoder.sendStringCmd("02AC0800");
                break;
            case R.id.btn_title_menu:
                mDecoder.sendStringCmd("02AC0900");
                break;
            case R.id.btn_up_title:
                mDecoder.sendStringCmd("02AC0A00");
                break;
            case R.id.btn_next_title:
                mDecoder.sendStringCmd("02AC0B00");
                break;
            case R.id.btn_cycle_mode:
                if(btn_cycle_mode.getText().equals(getString(R.string.cycle_mode_on))) {
                    btn_cycle_mode.setText(R.string.cycle_mode_off);
                    mDecoder.sendStringCmd("02AC0C01");
                    break;
                }else {
                    btn_cycle_mode.setText(R.string.cycle_mode_on);
                    mDecoder.sendStringCmd("02AC0C00");
                }
                break;
            case R.id.btn_car_media_source_cutting:
                if(btn_car_media_source_cutting.getText().equals(getString(R.string.str_car_radio))) {
                    btn_car_media_source_cutting.setText(R.string.main_carcd);
                    mDecoder.sendStringCmd("02AC0D01");
                    break;
                }else {
                    btn_car_media_source_cutting.setText(R.string.str_car_radio);
                    mDecoder.sendStringCmd("02AC0D00");
                }
                break;
                default:
                    break;
        }
    }

    private void updateUI(){
        tv_song_name_txt.setText(mCandata.getSong_name());
        tv_current_track_txt.setText(String.valueOf(mCandata.getCurrent_song()));
        tv_total_track_txt.setText(String.valueOf(mCandata.getCd_total_song()));
        tv_current_time_txt.setText(secToTime(mCandata.getCurrent_time()));
    }

    private  String secToTime(int time) {
        String timeStr = null;
        int hour = 0;
        int minute = 0;
        int second = 0;
        if (time <= 0)
            return "00:00";
        else {
            minute = time / 60;
            if (minute < 60) {
                second = time % 60;
                timeStr = unitFormat(minute) + ":" + unitFormat(second);
            } else {
                hour = minute / 60;
                if (hour > 99)
                    return "99:59:59";
                minute = minute % 60;
                second = time - hour * 3600 - minute * 60;
                timeStr = unitFormat(hour) + ":" + unitFormat(minute) + ":" + unitFormat(second);
            }
        }
        return timeStr;
    }

    private String unitFormat(int i) {
        String retStr = null;
        if (i >= 0 && i < 10)
            retStr = "0" + Integer.toString(i);
        else
            retStr = "" + i;
        return retStr;
    }
}
