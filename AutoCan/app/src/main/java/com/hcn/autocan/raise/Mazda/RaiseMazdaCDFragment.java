package com.hcn.autocan.raise.Mazda;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

/**
 * Created by xieyuguang
 * Date: 2019/8/13
 * Description:新马自达协议2E
 */
public class RaiseMazdaCDFragment extends BaseFragment implements View.OnClickListener {

    Mazda_CanbusData mCanbusData = null;

    TextView cdState,workState,track,disc_type,currtime, totaltime,singer,disk,song,list_num,list_content;

    Button random, repeat, scan, play, pause, prev, next, cd_list;

    @Override
    protected int setLayoutResouceId() {
        return R.layout.layout_mazda_cd;
    }

    @Override
    protected void initView() {

        if(mActivity.getCanService() != null){
            mCanbusData = (Mazda_CanbusData) mActivity.getCanService().getBaseDecorder().getCanbusData();
        }
        cdState = findViewById(R.id.cdState);
        workState = findViewById(R.id.workState);
        track = findViewById(R.id.track);
        disc_type = findViewById(R.id.disc_type);
        currtime = findViewById(R.id.currtime);
        totaltime = findViewById(R.id.totaltime);
        singer = findViewById(R.id.singer);
        disk = findViewById(R.id.disk);
        song = findViewById(R.id.song);
        list_num = findViewById(R.id.list_num);
        list_content = findViewById(R.id.list_content);

        random = findViewById(R.id.random);
        random.setOnClickListener(this);
        repeat = findViewById(R.id.repeat);
        repeat.setOnClickListener(this);
        scan = findViewById(R.id.scan);
        scan.setOnClickListener(this);
        play = findViewById(R.id.play);
        play.setOnClickListener(this);
        pause = findViewById(R.id.pause);
        pause.setOnClickListener(this);
        prev = findViewById(R.id.prev);
        prev.setOnClickListener(this);
        next = findViewById(R.id.next);
        next.setOnClickListener(this);
        cd_list = findViewById(R.id.play_list);
        cd_list.setOnClickListener(this);

    }

    @Override
    protected void initData(Bundle arguments) {

    }

    @Override
    public void Refresh(int type, int canID) {
        if(type == CanBaseData.CanCDType){
            updateUI();
        }
    }

    private void updateUI(){
        cdState.setText( (mCanbusData.cdState==0? getString(R.string.hw_gm_no):getString(R.string.hw_gm_has)) + "CD");
        switch(mCanbusData.workState){
            case 0x00:
                workState.setText(getString(R.string.mazda_stop));
                break;
            case 0x01:
                workState.setText(getString(R.string.bnr_jp_pause));
                break;
            case 0x02:
                workState.setText(getString(R.string.bnr_jp_play));
                break;
            case 0x03:
                workState.setText(getString(R.string.bnr_jp_reading));
                break;
            case 0x04:
                workState.setText(getString(R.string.mazda_disk_pop));
                break;
            case 0x05:
                workState.setText(getString(R.string.mazda_disk_insert));
                break;
            case 0x06:
                workState.setText(getString(R.string.str_refresh_display));
                break;
        }
        track.setText(mCanbusData.currTrack+"/"+mCanbusData.totalTrack);
        if(mCanbusData.discType == 0){
            disc_type.setText("CD");
        }else if(mCanbusData.discType == 1){
            disc_type.setText("DVD");
        }else{
            disc_type.setText("");
        }
        currtime.setText(mCanbusData.currTimeHour+":"+mCanbusData.currTimeMin+":"+mCanbusData.currTimeSec);
        totaltime.setText(mCanbusData.totalTimeHour+":"+mCanbusData.totalTimeMin+":"+mCanbusData.totalTimeSec);
        if(mCanbusData.textType == 1){
            singer.setText(mCanbusData.textContent);
        }else if(mCanbusData.textType == 2){
            disk.setText(mCanbusData.textContent);
        }else if(mCanbusData.textType == 3){
            song.setText(mCanbusData.textContent);
        }
        list_num.setText(""+mCanbusData.trackNum);
        list_content.setText(mCanbusData.trackContent);

        if(mCanbusData.randomMode == 1){
            random.setBackgroundResource(R.drawable.air_btn_bg_1);
        }else{
            random.setBackgroundResource(R.drawable.air_btn_bg);
        }
        if(mCanbusData.repeatMode == 1){
            repeat.setBackgroundResource(R.drawable.air_btn_bg_1);
        }else{
            repeat.setBackgroundResource(R.drawable.air_btn_bg);
        }
        if(mCanbusData.scanMode == 1){
            scan.setBackgroundResource(R.drawable.air_btn_bg_1);
        }else{
            scan.setBackgroundResource(R.drawable.air_btn_bg);
        }
    }

    @Override
    public void onClick(View v) {
        byte[] data = new byte[3];
        data[0] = (byte) 0x82;
        data[1] = 0x01;
        switch(v.getId()){
            case R.id.random:
                if(mCanbusData.randomMode == 0){//需要打开
                    data[2] = (byte)0x85;
                }else{
                    data[2] = (byte)0x86;
                }
                break;
            case R.id.repeat:
                if(mCanbusData.repeatMode == 0){//需要打开
                    data[2] = (byte)0x87;
                }else{
                    data[2] = (byte)0x88;
                }
                break;
            case R.id.scan:
                if(mCanbusData.scanMode == 0){//需要打开
                    data[2] = (byte)0x89;
                }else{
                    data[2] = (byte)0x8A;
                }
                break;
            case R.id.play:
                data[2]=(byte)0x80;
                break;
            case R.id.pause:
                data[2]=(byte)0x81;
                break;
            case R.id.prev:
                data[2]=(byte)0x83;
                break;
            case R.id.next:
                data[2]=(byte)0x84;
                break;
            case R.id.play_list:
                data[2]=(byte)0x82;
                break;
        }
        if (mActivity.getCanService()!=null) {
            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
        }
    }


}
