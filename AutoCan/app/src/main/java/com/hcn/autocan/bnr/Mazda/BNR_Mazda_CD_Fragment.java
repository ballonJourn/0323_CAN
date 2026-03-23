package com.hcn.autocan.bnr.Mazda;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class BNR_Mazda_CD_Fragment extends BaseFragment implements View.OnClickListener {

    public static final String TAG = BNR_Mazda_CD_Fragment.class.getSimpleName();

    private BNR_Mazda_Data bnr_mazda_data;
    private BNR_Mazda_Decoder bnr_mazda_decoder;

    private FlowView flowView;

    @Override
    protected int setLayoutResouceId() {
        bnr_mazda_decoder= (BNR_Mazda_Decoder)mActivity.getCanService().getBaseDecorder();
        bnr_mazda_data=( BNR_Mazda_Data )bnr_mazda_decoder.getCanbusData();
        return R.layout.bnr_mazda_cd_fragment;
    }

    @Override
    protected void initView() {

        cd_status_txt = (TextView) findViewById(R.id.bnr_mazda_cd_status_txt);
        cd_error_txt = (TextView) findViewById(R.id.bnr_mazda_cd_error_txt);
        play_status_txt =(TextView)  findViewById(R.id.bnr_mazda_play_status_txt);

        current_folder_txt = (TextView) findViewById(R.id.bnr_mazda_current_folder_txt);
        song_name_txt = (TextView) findViewById(R.id.bnr_mazda_song_name_txt);

        current_track_txt = (TextView) findViewById(R.id.bnr_mazda_current_track_txt);
        total_track_txt = (TextView) findViewById(R.id.bnr_mazda_total_track_txt);
        cd_name_txt = (TextView) findViewById(R.id.bnr_mazda_cd_name_txt);

        current_time_txt = (TextView) findViewById(R.id.bnr_mazda_current_time_txt);
        total_time_txt= (TextView) findViewById(R.id.bnr_mazda_total_time_txt);
        actor_name_txt= (TextView) findViewById(R.id.bnr_mazda_actor_name_txt);

        play_mode_rpt_txt = (TextView) findViewById(R.id.bnr_mazda_play_mode_rpt_txt);
        play_mode_rdm_txt = (TextView) findViewById(R.id.bnr_mazda_play_mode_rdm_txt);

        flowView = (FlowView) findViewById(R.id.flowView);
        for (int i = 0; i < flowView.getChildCount(); i++) {
            flowView.getChildAt(i).setOnClickListener(this);
        }
    }

    @Override
    protected void initData(Bundle arguments) {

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
        bnr_mazda_decoder.callBackOnCDClick(v);
    }

    private TextView cd_status_txt,cd_error_txt,play_status_txt;
    private TextView current_folder_txt,song_name_txt;
    private TextView current_track_txt,total_track_txt,cd_name_txt;
    private TextView current_time_txt,total_time_txt,actor_name_txt;
    private TextView play_mode_rpt_txt,play_mode_rdm_txt;


    private void updateUI(){

        Log.d(TAG, "updateUI: ");

        if(bnr_mazda_data.getCd_dvd_status() == 0){
            cd_status_txt.setText(getString(R.string.bnr_mazda_cd_status_0));
        }else if(bnr_mazda_data.getCd_dvd_status() == 1){
            cd_status_txt.setText(getString(R.string.bnr_mazda_cd_status_1));
        }else if(bnr_mazda_data.getCd_dvd_status() == 2){
            cd_status_txt.setText(getString(R.string.bnr_mazda_cd_status_2));
        }else {
            cd_status_txt.setText(getString(R.string.bnr_mazda_null));
        }

        if(bnr_mazda_data.getCd_dvd_error() == 0){
            cd_error_txt.setText(getString(R.string.bnr_mazda_cd_error_0));
        }else if(bnr_mazda_data.getCd_dvd_error() == 1){
            cd_error_txt.setText(getString(R.string.bnr_mazda_cd_error_1));
        }else {
            cd_status_txt.setText(getString(R.string.bnr_mazda_null));
        }

        if(bnr_mazda_data.getPlay_status() == 0){
            play_status_txt.setText(getString(R.string.bnr_mazda_play_status_0));
        }else if(bnr_mazda_data.getPlay_status() == 1){
            play_status_txt.setText(getString(R.string.bnr_mazda_play_status_1));
        }else if(bnr_mazda_data.getPlay_status() == 2){
            play_status_txt.setText(getString(R.string.bnr_mazda_play_status_2));
        }else if(bnr_mazda_data.getPlay_status() == 3){
            play_status_txt.setText(getString(R.string.bnr_mazda_play_status_3));
        }else if(bnr_mazda_data.getPlay_status() == 4){
            play_status_txt.setText(getString(R.string.bnr_mazda_play_status_4));
        }

        current_folder_txt.setText(String.valueOf(bnr_mazda_data.getCurrent_folder()));
        song_name_txt.setText(bnr_mazda_data.getSong_name());

        current_track_txt.setText(String.valueOf(bnr_mazda_data.getCurrent_song()));
        total_track_txt.setText(String.valueOf(bnr_mazda_data.getCd_total_song()));
        cd_name_txt.setText(bnr_mazda_data.getCd_name());

        current_time_txt.setText(secToTime(bnr_mazda_data.getCurrent_time()));
        total_time_txt.setText(secToTime(bnr_mazda_data.getTotal_time()));
        actor_name_txt.setText(bnr_mazda_data.getActor_name());

        if(bnr_mazda_data.getPlay_mode_rpt() == 0){
            play_mode_rpt_txt.setText(getString(R.string.bnr_mazda_play_mode_rpt_0));
        }else if(bnr_mazda_data.getPlay_mode_rpt() == 1){
            play_mode_rpt_txt.setText(getString(R.string.bnr_mazda_play_mode_rpt_1));
        }else if(bnr_mazda_data.getPlay_mode_rpt() == 2){
            play_mode_rpt_txt.setText(getString(R.string.bnr_mazda_play_mode_rpt_2));
        }
        if(bnr_mazda_data.getPlay_mode_rdm() == 0){
            play_mode_rdm_txt.setText(getString(R.string.bnr_mazda_play_mode_rdm_0));
        }else if(bnr_mazda_data.getPlay_mode_rdm() == 1){
            play_mode_rdm_txt.setText(getString(R.string.bnr_mazda_play_mode_rdm_1));
        }else if(bnr_mazda_data.getPlay_mode_rdm() == 2){
            play_mode_rdm_txt.setText(getString(R.string.bnr_mazda_play_mode_rdm_2));
        }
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
