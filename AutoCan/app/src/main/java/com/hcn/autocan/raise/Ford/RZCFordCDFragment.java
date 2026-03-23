package com.hcn.autocan.raise.Ford;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.raise.Mazda.Mazda_CanbusData;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

import java.math.BigDecimal;

import static android.content.Context.LAYOUT_INFLATER_SERVICE;

/**
 * Created by longwenling
 * Date: 2020/05/26
 * Description:
 */
public class RZCFordCDFragment extends BaseFragment implements View.OnClickListener {

    CanData_Raise_Ford mCanbusData = null;
    private TextView cdState, track, currtime, totaltime, singer, disk, song, cd_dis_num, cd_list_num, list_content;
    private Button random, repeat, pause_play, prev, next, fastPrev, fastNext, look_cd_list, eject, device_off;
    private Button play_tract;

    @Override
    protected int setLayoutResouceId() {
        return R.layout.layout_ford_cd;
    }

    @Override
    protected void initView() {
        if (mActivity.getCanService() != null) {
            mCanbusData = (CanData_Raise_Ford) mActivity.getCanService().getBaseDecorder().getCanbusData();
        }
        cdState = (TextView) findViewById(R.id.cdState);
        currtime = (TextView) findViewById(R.id.currtime);
        totaltime = (TextView) findViewById(R.id.totaltime);
        track = (TextView) findViewById(R.id.track);   //曲目

        singer = (TextView) findViewById(R.id.singer);
        disk = (TextView) findViewById(R.id.disk);
        song = (TextView) findViewById(R.id.song);
        cd_dis_num = (TextView) findViewById(R.id.cd_dis_num);
        cd_list_num = (TextView) findViewById(R.id.cd_list_num);
        list_content = (TextView) findViewById(R.id.list_content);
        //
        random = (Button) findViewById(R.id.random);
        random.setOnClickListener(this);
        repeat = (Button) findViewById(R.id.repeat);
        repeat.setOnClickListener(this);
        pause_play = (Button) findViewById(R.id.play_pause);
        pause_play.setOnClickListener(this);
        fastPrev = (Button) findViewById(R.id.quick_prev);
        fastPrev.setOnClickListener(this);
        fastNext = (Button) findViewById(R.id.quick_next);
        fastNext.setOnClickListener(this);
        prev = (Button) findViewById(R.id.prev);
        prev.setOnClickListener(this);
        next = (Button) findViewById(R.id.next);
        next.setOnClickListener(this);
        look_cd_list = (Button) findViewById(R.id.look_cd_list);
        look_cd_list.setOnClickListener(this);
        eject = (Button) findViewById(R.id.eject);
        eject.setOnClickListener(this);
        device_off = (Button) findViewById(R.id.device_off);
        device_off.setOnClickListener(this);

        play_tract = (Button) findViewById(R.id.play_tract);
        play_tract.setOnClickListener(this);
    }


    @Override
    protected void initData(Bundle arguments) {
        if(mCanbusData == null) {
            initView();
        }
    }

    @Override
    public void Refresh(int type, int canID) {
        if(type == CanBaseData.CanCDType){
            updateUI();
        }
    }

    private void updateUI(){
        if(mCanbusData == null) {
            initView();
        }
        switch(mCanbusData.cdState){
            case 0x00:
                cdState.setText(getString(R.string.no_display));
                break;
            case 0x01:
                cdState.setText(getString(R.string.no_cd));
                break;
            case 0x02:
                cdState.setText(getString(R.string.cd_reading));
                break;
            case 0x03:
                cdState.setText(getString(R.string.cd_pop_up));
                break;
            case 0xFF:
                cdState.setText(getString(R.string.disk_error));
                break;
        }

        if(mCanbusData.mIsRandomMode == 1){
            random.setBackground(getResources().getDrawable(R.drawable.air_btn_bg_1));
        }else{
            random.setBackground(getResources().getDrawable(R.drawable.air_btn_bg));
        }
        if(mCanbusData.mIsRepeatMode == 1){
            repeat.setBackground(getResources().getDrawable(R.drawable.air_btn_bg_1));
        }else{
            repeat.setBackground(getResources().getDrawable(R.drawable.air_btn_bg));
        }
        if(mCanbusData.mIsPlay == 1){
            pause_play.setText(getString(R.string.media_mdi_play));
        }else{
            pause_play.setText(getString(R.string.media_mdi_pause));
        }

        track.setText(mCanbusData.currTrack+"/"+mCanbusData.totalTrack);
        currtime.setText(mCanbusData.currTimeHour+":"+mCanbusData.currTimeMin+":"+mCanbusData.currTimeSec);
        totaltime.setText(mCanbusData.totalTimeHour+":"+mCanbusData.totalTimeMin+":"+mCanbusData.totalTimeSec);

        cd_dis_num.setText(getString(R.string.cd_dis_row)+" "+mCanbusData.mDisRow);
        cd_list_num.setText(getString(R.string.cd_list_row)+" "+mCanbusData.mListRow);
        if(mCanbusData.mIsDisRow) {
            cd_dis_num.setVisibility(View.VISIBLE);
            cd_list_num.setVisibility(View.GONE);
        }else {
            cd_dis_num.setVisibility(View.GONE);
            cd_list_num.setVisibility(View.VISIBLE);
        }

        list_content.setText(": "+mCanbusData.trackContent);
    }

    @Override
    public void onClick(View v) {
        byte[] data = new byte[5];
        data[0] = (byte) 0xC6;
        data[1] = 0x03;
        data[2] = (byte) 0xA9;
        data[3] = 0x00;
        data[4] = 0x00;
        switch(v.getId()){
            case R.id.random:
                if(mCanbusData.mIsRandomMode == 0){ //off
                    data[3] = (byte)0x26;   //on
                }else{
                    data[3] = (byte)0x25;
                }
                break;
            case R.id.repeat:
                if(mCanbusData.mIsRepeatMode == 0){ //off
                    data[3] = (byte)0x28;   //on
                }else{
                    data[3] = (byte)0x27;
                }
                break;
            case R.id.prev:
                data[3]=(byte)0x21;
                break;
            case R.id.next:
                data[3]=(byte)0x22;
                break;
            case R.id.play_pause:
                if(mCanbusData.mIsPlay == 0) {  //暂停
                        data[3]=(byte)0x24; //播放
                    }else {
                        data[3]=(byte)0x23;
                    }
                break;
            case R.id.quick_prev:
                data[3]=(byte)0x2A;
                break;
            case R.id.quick_next:
                data[3]=(byte)0x2B;
                break;
            case R.id.look_cd_list:
                data[3]=(byte)0x29;
                break;
            case R.id.eject:
                data[3]=(byte)0x2C;
                break;
            case R.id.device_off:
                data[3]=(byte)0x80;
                break;
            case R.id.play_tract:
                popDialog();
                return;
        }
        if (mActivity.getCanService()!=null) {
            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
        }
    }

    private void popDialog(){
        AlertDialog.Builder builder = new AlertDialog.Builder(CanApp.GetInstance().getActivity());
        LayoutInflater inflater =
                (LayoutInflater) CanApp.GetInstance().getActivity().getSystemService(LAYOUT_INFLATER_SERVICE);
        final View view = inflater.inflate(R.layout.layout_hw_ford_dialog, null);
        TextView tv_hint = (TextView) view.findViewById(R.id.tv_hint);
        tv_hint.setVisibility(View.GONE);
        builder.setTitle(getString(R.string.input_play_tract));
        builder.setView(view ).setPositiveButton(
                R.string.ok, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        EditText et = (EditText) view.findViewById(R.id.edit_text);
                        String userMsg = et.getText().toString();
                        if(userMsg == null){
                            return;
                        }
                        try {
                                BigDecimal temp = BigDecimal.valueOf(Double.valueOf(userMsg));
//                                temp = temp.multiply(BigDecimal.valueOf(10));
                                int result = temp.intValue();
                                if(result>=0 && result <=255) {
                                    sendCDNum(result);
                                }else{
                                    showToast();
                                }
                        }catch (Exception e){
                            showToast();
                        }
                    }
                });
        builder.show();

    }

    private void sendCDNum(int result){
        byte[] data = new byte[5];
        data[0] = (byte) 0xC6;
        data[1] = 0x03;
        data[2] = (byte) 0xA9;
        data[3] = (byte) 0x2D;
        data[4] = (byte) result;
        if (mActivity.getCanService()!=null) {
            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
        }
    }

    private void showToast(){
        Toast.makeText(CanApp.GetInstance().getActivity(),getString(R.string.input_error),Toast.LENGTH_SHORT).show();
    }

}
