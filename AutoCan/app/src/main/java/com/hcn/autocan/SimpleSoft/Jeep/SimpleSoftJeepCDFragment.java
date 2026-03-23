package com.hcn.autocan.SimpleSoft.Jeep;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.hcn.autocan.raise.Mazda.Mazda_CanbusData;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

/**
 * Created by xieyuguang
 * Date: 2019/12/13
 * Description:
 */
public class SimpleSoftJeepCDFragment extends BaseFragment implements View.OnClickListener {

    Mazda_CanbusData mCanbusData = null;
    TextView cdState,track,currtime, totaltime,singer,disk,song,list_num;

    Button random, repeat, play, pause, prev, next, cd_list, fastPrev, fastNext;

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
        findViewById(R.id.text_workState).setVisibility(View.GONE);
        track = findViewById(R.id.track);
        findViewById(R.id.text_discType).setVisibility(View.GONE);
        currtime = findViewById(R.id.currtime);
        totaltime = findViewById(R.id.totaltime);
        singer = findViewById(R.id.singer);
        disk = findViewById(R.id.disk);
        song = findViewById(R.id.song);
        list_num = findViewById(R.id.list_num);
        findViewById(R.id.text_content).setVisibility(View.GONE);

        random = findViewById(R.id.random);
        random.setOnClickListener(this);
        repeat = findViewById(R.id.repeat);
        repeat.setText(R.string.bnr_jp_cycle);
        repeat.setOnClickListener(this);
        findViewById(R.id.scan).setVisibility(View.GONE);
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
        //
        fastPrev = findViewById(R.id.quick_prev);
        fastPrev.setVisibility(View.VISIBLE);
        fastPrev.setOnClickListener(this);
        fastNext = findViewById(R.id.quick_next);
        fastNext.setVisibility(View.VISIBLE);
        fastNext.setOnClickListener(this);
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

        switch(mCanbusData.cdState){
            case 0x00:
                cdState.setText(getString(R.string.hw_mzd_conset_diskless));
                break;
            case 0x01:
                cdState.setText(getString(R.string.bnr_jp_loading));
                break;
            case 0x02:
                cdState.setText(getString(R.string.bnr_jp_reading));
                break;
            case 0x03:
                cdState.setText(getString(R.string.bnr_jp_play_now));
                break;
            case 0x04:
                cdState.setText(getString(R.string.bnr_jp_cd_pause));
                break;
            case 0x05:
                cdState.setText(getString(R.string.eject));
                break;
        }
        track.setText(mCanbusData.currTrack+"/"+mCanbusData.totalTrack);

        currtime.setText(mCanbusData.currTimeHour+":"+mCanbusData.currTimeMin+":"+mCanbusData.currTimeSec);
        totaltime.setText(mCanbusData.totalTimeHour+":"+mCanbusData.totalTimeMin+":"+mCanbusData.totalTimeSec);
        if(mCanbusData.textType == 3){
            singer.setText(mCanbusData.textContent);
        }else if(mCanbusData.textType == 2){
            disk.setText(mCanbusData.textContent);
        }else if(mCanbusData.textType == 1){
            song.setText(mCanbusData.textContent);
        }else if(mCanbusData.textType == 4){
            //
        }
        list_num.setText(""+mCanbusData.trackNum);
//        list_content.setText(mCanbusData.trackContent);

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
    }

    @Override
    public void onClick(View v) {
        byte[] data = new byte[4];
        data[0] = (byte) 0xC8;
        data[1] = 0x02;
        switch(v.getId()){
            case R.id.random:
                if(mCanbusData.randomMode == 0){//需要打开
                    data[2] = (byte)0x09;
                }else{
                    data[2] = (byte)0x0A;
                }
                break;
            case R.id.repeat:
                if(mCanbusData.repeatMode == 0){//需要打开
                    data[2] = (byte)0x0E;
                }else{
                    data[2] = (byte)0x0F;
                }
                break;
            case R.id.play:
                data[2]=(byte)0x02;
                break;
            case R.id.pause:
                data[2]=(byte)0x01;
                break;
            case R.id.prev:
                data[2]=(byte)0x03;
                break;
            case R.id.next:
                data[2]=(byte)0x04;
                break;
            case R.id.play_list:
                data[2]=(byte)0x10;
                data[3] =0x01;//播放第一首
                break;
            case R.id.quick_prev:
                data[2]=(byte)0x06;
                break;
            case R.id.quick_next:
                data[2]=(byte)0x05;
                break;
        }
        if (mActivity.getCanService()!=null) {
            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
        }
    }
}
