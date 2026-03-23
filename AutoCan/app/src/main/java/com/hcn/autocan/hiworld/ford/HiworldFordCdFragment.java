package com.hcn.autocan.hiworld.ford;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by xieyuguang
 * Date: 2019/12/20
 * Description:
 */
public class HiworldFordCdFragment extends BaseFragment implements View.OnClickListener {

    HWCanBusData_ford mCanbusData = null;
    TextView cdState,track,currtime, totaltime,singer,disk,song,list_num;

    Button random, repeat, play, pause, prev, next;
    Button quickNext, quickPrev, quickLook,cdList;

    @Override
    protected int setLayoutResouceId() {
        return R.layout.layout_mazda_cd;
    }

    @Override
    protected void initView() {
        if(mActivity.getCanService() != null){
            mCanbusData = (HWCanBusData_ford) mActivity.getCanService().getBaseDecorder().getCanbusData();
        }
        cdState = findViewById(R.id.cdState);
        findViewById(R.id.text_workState).setVisibility(View.GONE);
        track = findViewById(R.id.track);
        findViewById(R.id.text_discType).setVisibility(View.GONE);
        currtime = findViewById(R.id.currtime);
        totaltime = findViewById(R.id.totaltime);
        singer = findViewById(R.id.singer);
        findViewById(R.id.disk).setVisibility(View.GONE);
        song = findViewById(R.id.song);
        findViewById(R.id.ll_list).setVisibility(View.GONE);
        findViewById(R.id.ll_diskname).setVisibility(View.GONE);

        random = findViewById(R.id.random);
        random.setOnClickListener(this);
        repeat = findViewById(R.id.repeat);
        repeat.setText(R.string.bnr_jp_cycle);
        repeat.setOnClickListener(this);
//        findViewById(R.id.scan).setVisibility(View.GONE);
        play = findViewById(R.id.play);
        play.setOnClickListener(this);
        pause = findViewById(R.id.pause);
        pause.setOnClickListener(this);
        prev = findViewById(R.id.prev);
        prev.setOnClickListener(this);
        next = findViewById(R.id.next);
        next.setOnClickListener(this);

        //
        quickLook = findViewById(R.id.scan);
        quickLook.setOnClickListener(this);
        quickLook.setText(getString(R.string.fast_browsing));
        quickLook.setVisibility(View.VISIBLE);
        quickNext = findViewById(R.id.quick_next);
        quickNext.setOnClickListener(this);
        quickNext.setVisibility(View.VISIBLE);
        quickPrev = findViewById(R.id.quick_prev);
        quickPrev.setOnClickListener(this);
        quickPrev.setVisibility(View.VISIBLE);
        cdList = findViewById(R.id.play_list);
        cdList.setOnClickListener(this);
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
                cdState.setText(getString(R.string.bnr_jp_play));
                break;
            case 0x02:
                cdState.setText(getString(R.string.Jeep_IntoDish));
                break;
            case 0x03:
                cdState.setText(getString(R.string.rom_read));
                break;
            case 0x04:
                cdState.setText(getString(R.string.hw_mzd_conset_diskout));
                break;
            case 0x05:
                cdState.setText(getString(R.string.bnr_jp_pause));
                break;
            case 0x06:
                cdState.setText(getString(R.string.bnr_jp_cd_stop));
                break;
            case 0x07:
                cdState.setText(getString(R.string.HWN_Invailue));
                break;
            case 0x08:
                cdState.setText(getString(R.string.bnr_jp_cd_change));
                break;
            case 0x09:
                cdState.setText(getString(R.string.hw_mzd_conset_diskmistake));
                break;
        }
        track.setText(mCanbusData.currTrack+"/"+mCanbusData.totalTrack);

        currtime.setText(mCanbusData.currTimeHour+":"+mCanbusData.currTimeMin+":"+mCanbusData.currTimeSec);
        totaltime.setText(mCanbusData.totalTimeHour+":"+mCanbusData.totalTimeMin+":"+mCanbusData.totalTimeSec);
        if(mCanbusData.textType == 2){
            singer.setText(mCanbusData.textContent);
        }else if(mCanbusData.textType == 1){
            song.setText(mCanbusData.textContent);
        }
//        list_num.setText(""+mCanbusData.trackNum);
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
        if(mCanbusData.scanMode == 1){
            quickLook.setBackgroundResource(R.drawable.air_btn_bg_1);
        }else{
            quickLook.setBackgroundResource(R.drawable.air_btn_bg);
        }
    }

    @Override
    public void onClick(View v) {
        byte[] data = new byte[4];
        data[0] = 0x02;
        data[1] = (byte) 0xAF;
        switch(v.getId()){
            case R.id.random:
                data[2] = 0x05;
                if(mCanbusData.randomMode == 0){//需要打开
                    mCanbusData.randomMode = data[3] = (byte)0x01;
                }else{
                    mCanbusData.randomMode = data[3] = (byte)0x00;
                }
                break;
            case R.id.repeat:
                data[2] = 0x03;
                if(mCanbusData.repeatMode == 0){//需要打开
                    mCanbusData.repeatMode = data[3] = (byte)0x01;
                }else{
                    mCanbusData.repeatMode = data[3] = (byte)0x00;
                }
                break;
            case R.id.play:
                data[2]=(byte)0x01;
                break;
            case R.id.pause:
                data[2]=(byte)0x02;
                break;
            case R.id.prev:
                data[2]=(byte)0x07;
                data[3]=0x01;
                break;
            case R.id.next:
                data[2]=(byte)0x07;
                data[3]=0x00;
                break;
            case R.id.quick_next:
                data[2]=(byte)0x08;
                data[3]=0x00;
                break;
            case R.id.quick_prev:
                data[2]=(byte)0x08;
                data[3]=0x01;
                break;
            case R.id.scan://实际是快速浏览开关
                data[2] = 0x0F;
                if(mCanbusData.scanMode == 0){//需要打开
                    mCanbusData.scanMode = data[3] = (byte)0x01;
                }else{
                    mCanbusData.scanMode = data[3] = (byte)0x00;
                }
                break;
            case R.id.play_list:
                popCdListWindow();
                break;
        }
        if (mActivity.getCanService()!=null) {
            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
        }
    }

    private void popCdListWindow(){
        if(getActivity() == null){
            return;
        }
        Context context = getActivity();
        if(mCanbusData.totalTrack <= 1){
            Toast.makeText(context,getString(R.string.total_track_less),Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            final Dialog dialog = new AlertDialog.Builder(context).create();
            //设置可点击对话框外 对话框关闭
            dialog.setCanceledOnTouchOutside(true);
            dialog.setTitle("");
            dialog.show();
            Window window = dialog.getWindow();
            //得到屏幕信息
            DisplayMetrics dm = getResources().getDisplayMetrics();
            WindowManager.LayoutParams p = window.getAttributes();
            //背景变暗
            p.dimAmount = 0.1f;
            p.height = (int) (dm.heightPixels * 0.5);
            p.width = (int) (dm.widthPixels * 0.5);
            // 设置对话框大小
            window.setAttributes(p);
            //设置显示位置
            window.setGravity(Gravity.CENTER);
            window.setBackgroundDrawableResource(R.drawable.bg);
            //自定义布局
            window.setContentView(R.layout.cd_listview_window);
            ListView listView = window.findViewById(R.id.jeep_cd_list);
            List<String> data = new ArrayList<>();
            for (int i = 1; i <= mCanbusData.totalTrack; i++) {
                data.add(getString(R.string.mazda_qumu) + i);
            }
            listView.setAdapter(
                    new ArrayAdapter<String>(context, android.R.layout.simple_list_item_1, data));
            listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                    byte[] data = new byte[4];
                    data[0] = 0x02;
                    data[1] = (byte) 0xAF;
                    data[2] = 0x0D;
                    data[3] = (byte) ((position+1) >> 8);
                    mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                    data[2] = 0x0E;
                    data[3] = (byte) (position+1);
                    mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                    dialog.dismiss();
                }
            });
            dialog.dismiss();
            dialog.show();
        }catch (Exception e){
            Log.e("HW_FORD_CD",e.toString());
        }
    }

}
