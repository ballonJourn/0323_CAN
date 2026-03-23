package com.hcn.autocan.hiworld.ford;

import static android.content.Context.LAYOUT_INFLATER_SERVICE;

import static com.hcn.base.CanBaseData.CanSetUIType2;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by xieyuguang
 * Date: 2020/4/25
 * Description:
 */
public class HiworldFordRadioFragment extends BaseFragment implements View.OnClickListener,
        View.OnLongClickListener {
    HWCanBusData_ford mCanbusData = null;

    Button btnBand, btnTuneFreq, btnPresetPage,
            btnTuneDown,btnTuneUp, btnSeekDown, btnSeekUp, btnScan;
    List<Button> presets =  new ArrayList<>();
    TextView frequency, state;
    LinearLayout page1, page2, page3;
    private int currentPresetPage = 1;
    private int mScan = 0;

    @Override
    protected int setLayoutResouceId() {
        return R.layout.layout_ford_radio_frag;
    }

    @Override
    protected void initView() {
        if(mActivity.getCanService() != null){
            mCanbusData = (HWCanBusData_ford) mActivity.getCanService().getBaseDecorder().getCanbusData();
        }
        frequency = (TextView) findViewById(R.id.frequency);
        frequency.setText("90.00");
        state = (TextView) findViewById(R.id.state);
        //
        btnBand = (Button) findViewById(R.id.band);
        btnBand.setText("FM");
        btnBand.setOnClickListener(this);
        btnTuneFreq = (Button) findViewById(R.id.tuneFreq);
        btnTuneFreq.setOnClickListener(this);
        btnPresetPage = (Button) findViewById(R.id.presetPage);
        btnPresetPage.setText(getString(R.string.preset_station)+"-page1");
        btnPresetPage.setOnClickListener(this);
        page1 = (LinearLayout)findViewById(R.id.page1);
        page2 = (LinearLayout)findViewById(R.id.page2);
        page3 = (LinearLayout)findViewById(R.id.page3);
        //
        btnTuneDown = (Button) findViewById(R.id.tuneDown);
        btnTuneDown.setText("TuneDown");
        btnTuneDown.setOnClickListener(this);
        btnTuneUp = (Button) findViewById(R.id.tuneUp);
        btnTuneUp.setText("TuneUp");
        btnTuneUp.setOnClickListener(this);
        btnSeekDown = (Button) findViewById(R.id.seekDown);
        btnSeekDown.setText("SeekDown");
        btnSeekDown.setOnClickListener(this);
        btnSeekUp = (Button) findViewById(R.id.seekUp);
        btnSeekUp.setText("SeekUp");
        btnSeekUp.setOnClickListener(this);
        btnScan = (Button) findViewById(R.id.scan);
        btnScan.setText("Scan");
        btnScan.setOnClickListener(this);
        //
        presets.add((Button)findViewById(R.id.preset1));
        presets.add((Button)findViewById(R.id.preset2));
        presets.add((Button)findViewById(R.id.preset3));
        presets.add((Button)findViewById(R.id.preset4));
        presets.add((Button)findViewById(R.id.preset5));
        presets.add((Button)findViewById(R.id.preset6));
        presets.add((Button)findViewById(R.id.preset7));
        presets.add((Button)findViewById(R.id.preset8));
        presets.add((Button)findViewById(R.id.preset9));
        presets.add((Button)findViewById(R.id.preset10));
        presets.add((Button)findViewById(R.id.preset11));
        presets.add((Button)findViewById(R.id.preset12));
        presets.add((Button)findViewById(R.id.preset13));
        presets.add((Button)findViewById(R.id.preset14));
        presets.add((Button)findViewById(R.id.preset15));
        presets.add((Button)findViewById(R.id.preset16));
        presets.add((Button)findViewById(R.id.preset17));
        presets.add((Button)findViewById(R.id.preset18));
        for (Button item:presets) {
            item.setText("108.00");
            item.setOnClickListener(this);
            item.setOnLongClickListener(this);
        }
    }

    @Override
    protected void initData(Bundle arguments) {

    }

    @Override
    public void Refresh(int type, int canID) {
        if(type == CanSetUIType2){
            updateUI();
        }
    }

    private int band = 0;
    private void updateUI(){
        band = mCanbusData.band;
        if(band == 1){
            btnBand.setText("AM");
            frequency.setText(""+mCanbusData.frequency);
            if(currentPresetPage == 3){
                page1.setVisibility(View.VISIBLE);
                page2.setVisibility(View.GONE);
                page3.setVisibility(View.GONE);
                currentPresetPage = 1;
                btnPresetPage.setText(getString(R.string.preset_station)+"-page1");
            }
        }else{
            btnBand.setText("FM");
            frequency.setText(String.format("%.1f", (mCanbusData.frequency/10.0f)));
        }
//        mCanbusData.presetIndex
        if(mCanbusData.radioState == 0){
            state.setText(getString(R.string.idle));
            mScan = 0;
            btnScan.setBackgroundResource(R.drawable.air_btn_bg_2);
        }else if(mCanbusData.radioState == 1){
            state.setText(getString(R.string.scanning));
            mScan = 1;
            btnScan.setBackgroundResource(R.drawable.air_btn_bg_1);
        }else if(mCanbusData.radioState == 2){
            state.setText(getString(R.string.refreshing));
        }
        if(band == 1) {
            presets.get(0).setText(mCanbusData.preset1 + "");
            presets.get(1).setText(mCanbusData.preset2 + "");
            presets.get(2).setText(mCanbusData.preset3 + "");
            presets.get(3).setText(mCanbusData.preset4 + "");
            presets.get(4).setText(mCanbusData.preset5 + "");
            presets.get(5).setText(mCanbusData.preset6 + "");
            presets.get(6).setText(mCanbusData.preset7 + "");
            presets.get(7).setText(mCanbusData.preset8 + "");
            presets.get(8).setText(mCanbusData.preset9 + "");
            presets.get(9).setText(mCanbusData.preset10 + "");
            presets.get(10).setText(mCanbusData.preset11 + "");
            presets.get(11).setText(mCanbusData.preset12 + "");
            presets.get(12).setText(mCanbusData.preset13 + "");
            presets.get(13).setText(mCanbusData.preset14 + "");
            presets.get(14).setText(mCanbusData.preset15 + "");
            presets.get(15).setText(mCanbusData.preset16 + "");
            presets.get(16).setText(mCanbusData.preset17 + "");
            presets.get(17).setText(mCanbusData.preset18 + "");
        }else{
            presets.get(0).setText(mCanbusData.preset1/10.0f + "");
            presets.get(1).setText(mCanbusData.preset2/10.0f + "");
            presets.get(2).setText(mCanbusData.preset3/10.0f + "");
            presets.get(3).setText(mCanbusData.preset4/10.0f + "");
            presets.get(4).setText(mCanbusData.preset5/10.0f + "");
            presets.get(5).setText(mCanbusData.preset6/10.0f + "");
            presets.get(6).setText(mCanbusData.preset7/10.0f + "");
            presets.get(7).setText(mCanbusData.preset8/10.0f + "");
            presets.get(8).setText(mCanbusData.preset9/10.0f + "");
            presets.get(9).setText(mCanbusData.preset10/10.0f + "");
            presets.get(10).setText(mCanbusData.preset11/10.0f + "");
            presets.get(11).setText(mCanbusData.preset12/10.0f + "");
            presets.get(12).setText(mCanbusData.preset13/10.0f + "");
            presets.get(13).setText(mCanbusData.preset14/10.0f + "");
            presets.get(14).setText(mCanbusData.preset15/10.0f + "");
            presets.get(15).setText(mCanbusData.preset16/10.0f + "");
            presets.get(16).setText(mCanbusData.preset17/10.0f + "");
            presets.get(17).setText(mCanbusData.preset18/10.0f + "");
        }
    }


    @Override
    public void onClick(View v) {
        byte[] data = new byte[6];
        data[0] = 0x04;
        data[1] = (byte) 0xF1;
        data[4] = 0x00;
        data[5] = 0x00;
        switch(v.getId()){
            case R.id.band:
                data[2] = 0x03;
                if(mCanbusData.band == 0x00){//当前FM
                    data[3] = 0x00;
                }else{
                    data[3] = 0x01;
                }
                break;
            case R.id.tuneFreq:
                popDialog();
                return;
            case R.id.presetPage:
                if(currentPresetPage == 1){
                    page1.setVisibility(View.GONE);
                    page2.setVisibility(View.VISIBLE);
                    page3.setVisibility(View.GONE);
                    currentPresetPage = 2;
                    btnPresetPage.setText(getString(R.string.preset_station)+"-page2");
                }else if(currentPresetPage == 2 && band == 0){//FM
                    page1.setVisibility(View.GONE);
                    page2.setVisibility(View.GONE);
                    page3.setVisibility(View.VISIBLE);
                    currentPresetPage = 3;
                    btnPresetPage.setText(getString(R.string.preset_station)+"-page3");
                }else if(currentPresetPage == 2 && band == 1){//AM
                    page1.setVisibility(View.VISIBLE);
                    page2.setVisibility(View.GONE);
                    page3.setVisibility(View.GONE);
                    currentPresetPage = 1;
                    btnPresetPage.setText(getString(R.string.preset_station)+"-page1");
                }
                else if(currentPresetPage == 3){
                    page1.setVisibility(View.VISIBLE);
                    page2.setVisibility(View.GONE);
                    page3.setVisibility(View.GONE);
                    currentPresetPage = 1;
                    btnPresetPage.setText(getString(R.string.preset_station)+"-page1");
                }
                break;
            case R.id.scan:
                if(mScan == 0){
                    btnScan.setBackgroundResource(R.drawable.air_btn_bg_1);
                    mScan = 1;
                    data[2] = 0x05;
                    data[3] = 0x01;
                }else{
                    btnScan.setBackgroundResource(R.drawable.air_btn_bg_2);
                    mScan = 0;
                    data[2] = 0x05;
                    data[3] = 0x00;
                }
                break;
            case R.id.tuneDown:
                data[2] = 0x01;
                data[3] = 0x00;
                break;
            case R.id.tuneUp:
                data[2] = 0x01;
                data[3] = 0x01;
                break;
            case R.id.seekDown:
                data[2] = 0x02;
                data[3] = 0x00;
                break;
            case R.id.seekUp:
                data[2] = 0x02;
                data[3] = 0x01;
                break;
            case R.id.preset1:
                data[2] = 0x04;
                data[3] = 0x01;
                break;
            case R.id.preset2:
                data[2] = 0x04;
                data[3] = 0x02;
                break;
            case R.id.preset3:
                data[2] = 0x04;
                data[3] = 0x03;
                break;
            case R.id.preset4:
                data[2] = 0x04;
                data[3] = 0x04;
                break;
            case R.id.preset5:
                data[2] = 0x04;
                data[3] = 0x05;
                break;
            case R.id.preset6:
                data[2] = 0x04;
                data[3] = 0x06;
                break;
            case R.id.preset7:
                data[2] = 0x04;
                data[3] = 0x07;
                break;
            case R.id.preset8:
                data[2] = 0x04;
                data[3] = 0x08;
                break;
            case R.id.preset9:
                data[2] = 0x04;
                data[3] = 0x09;
                break;
            case R.id.preset10:
                data[2] = 0x04;
                data[3] = 0x10;
                break;
            case R.id.preset11:
                data[2] = 0x04;
                data[3] = 0x11;
                break;
            case R.id.preset12:
                data[2] = 0x04;
                data[3] = 0x12;
                break;
            case R.id.preset13:
                data[2] = 0x04;
                data[3] = 0x13;
                break;
            case R.id.preset14:
                data[2] = 0x04;
                data[3] = 0x14;
                break;
            case R.id.preset15:
                data[2] = 0x04;
                data[3] = 0x15;
                break;
            case R.id.preset16:
                data[2] = 0x04;
                data[3] = 0x16;
                break;
            case R.id.preset17:
                data[2] = 0x04;
                data[3] = 0x17;
                break;
            case R.id.preset18:
                data[2] = 0x04;
                data[3] = 0x18;
                break;
        }
        if (mActivity.getCanService()!=null && v.getId()!=R.id.presetPage) {
            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
        }
    }

    @Override
    public boolean onLongClick(View v) {
        byte[] data = new byte[6];
        data[0] = 0x04;
        data[1] = (byte) 0xF1;
        data[4] = 0x00;
        data[5] = 0x00;
        switch(v.getId()){
            case R.id.preset1:
                data[2] = 0x08;
                data[3] = 0x01;
                break;
            case R.id.preset2:
                data[2] = 0x08;
                data[3] = 0x02;
                break;
            case R.id.preset3:
                data[2] = 0x08;
                data[3] = 0x03;
                break;
            case R.id.preset4:
                data[2] = 0x08;
                data[3] = 0x04;
                break;
            case R.id.preset5:
                data[2] = 0x08;
                data[3] = 0x05;
                break;
            case R.id.preset6:
                data[2] = 0x08;
                data[3] = 0x06;
                break;
            case R.id.preset7:
                data[2] = 0x08;
                data[3] = 0x07;
                break;
            case R.id.preset8:
                data[2] = 0x08;
                data[3] = 0x08;
                break;
            case R.id.preset9:
                data[2] = 0x08;
                data[3] = 0x09;
                break;
            case R.id.preset10:
                data[2] = 0x08;
                data[3] = 0x10;
                break;
            case R.id.preset11:
                data[2] = 0x08;
                data[3] = 0x11;
                break;
            case R.id.preset12:
                data[2] = 0x08;
                data[3] = 0x12;
                break;
            case R.id.preset13:
                data[2] = 0x08;
                data[3] = 0x13;
                break;
            case R.id.preset14:
                data[2] = 0x08;
                data[3] = 0x14;
                break;
            case R.id.preset15:
                data[2] = 0x08;
                data[3] = 0x15;
                break;
            case R.id.preset16:
                data[2] = 0x08;
                data[3] = 0x16;
                break;
            case R.id.preset17:
                data[2] = 0x08;
                data[3] = 0x17;
                break;
            case R.id.preset18:
                data[2] = 0x08;
                data[3] = 0x18;
                break;
        }
        if (mActivity.getCanService()!=null) {
            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
        }
        return true;
    }

    private void popDialog(){
        AlertDialog.Builder builder = new AlertDialog.Builder(CanApp.GetInstance().getActivity());
        LayoutInflater inflater =
                (LayoutInflater) CanApp.GetInstance().getActivity().getSystemService(LAYOUT_INFLATER_SERVICE);
        final View view = inflater.inflate(R.layout.layout_hw_ford_dialog, null);
        if(band == 0) {
            builder.setTitle("FM"+getString(R.string.tune_frequency));
        }else{
            builder.setTitle("AM"+getString(R.string.tune_frequency));
        }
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
                            if (band == 0) {//FM
                                BigDecimal temp = BigDecimal.valueOf(Double.valueOf(userMsg));
                                temp = temp.multiply(BigDecimal.valueOf(10));
                                int result = temp.intValue();

                                if(result>=0 && result <=1080) {
                                    sendFreq(result);
                                }else{
                                    showToast();
                                }
                            }else{
                                int result = Integer.valueOf(userMsg);
                                if(result>=0 && result <=99999) {
                                    sendFreq(result);
                                }else{
                                    showToast();
                                }
                            }
                        }catch (Exception e){
                            showToast();
                        }
                    }
                });
        builder.show();

    }

    private void sendFreq(int result){
        byte[] data = new byte[6];
        data[0] = 0x04;
        data[1] = (byte) 0xF1;
        data[2] = 0x0A;
        data[3] = (byte) result;
        data[4] = (byte) (result >> 8);
        data[5] = 0x00;
        if (mActivity.getCanService()!=null) {
            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
        }
    }

    private void showToast(){
        Toast.makeText(CanApp.GetInstance().getActivity(),getString(R.string.error_input),Toast.LENGTH_SHORT).show();
    }

}
