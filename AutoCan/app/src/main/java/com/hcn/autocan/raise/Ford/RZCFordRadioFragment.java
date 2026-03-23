package com.hcn.autocan.raise.Ford;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanDataBaseDecorder;

import java.math.BigDecimal;

import static android.content.Context.LAYOUT_INFLATER_SERVICE;
import static com.hcn.base.CanBaseData.CanRadioUI;

/**
 * Created by longwenling
 * Date: 2020/5/26
 * Description:
 */
public class RZCFordRadioFragment extends BaseFragment implements View.OnClickListener {

    private static final String TAG = "RZCFordRadioFragment";

    CanData_Raise_Ford mCanbusData = null;
    CanDataBaseDecorder mDecorder = null;

    Button btn_fine_tuning_add, btn_fine_tuning_dec, btn_search_taiwan_add, btn_search_taiwan_dec,btnTuneFreq,btn_look_radio;
    TextView tv_frequency;
    Spinner sp_fm_am,sp_resert;

    @Override
    protected int setLayoutResouceId() {
        return R.layout.raise_layout_ford_radio;
    }

    @Override
    protected void initView() {
        if(mActivity.getCanService() != null){
            mDecorder = (Decoder_Raise_Ford)mActivity.getCanService().getBaseDecorder();
            mCanbusData = (CanData_Raise_Ford)mActivity.getCanService().getBaseDecorder().getCanbusData();
        }
        tv_frequency = (TextView) findViewById(R.id.tv_frequency);
        tv_frequency.setText("90.00");

        btn_fine_tuning_add = (Button) findViewById(R.id.btn_fine_tuning_add);
        btn_fine_tuning_add.setOnClickListener(this);
        btn_fine_tuning_dec = (Button) findViewById(R.id.btn_fine_tuning_dec);
        btn_fine_tuning_dec.setOnClickListener(this);
        btn_search_taiwan_add = (Button) findViewById(R.id.btn_search_taiwan_add);
        btn_search_taiwan_add.setOnClickListener(this);
        btn_search_taiwan_dec = (Button) findViewById(R.id.btn_search_taiwan_dec);
        btn_search_taiwan_dec.setOnClickListener(this);

        sp_fm_am = (Spinner) findViewById(R.id.sp_fm_am);
        sp_fm_am.setOnItemSelectedListener(itemSelectedListener);
        sp_resert = (Spinner) findViewById(R.id.sp_resert);
        sp_resert.setOnItemSelectedListener(itemSelectedListener);

        btnTuneFreq = (Button) findViewById(R.id.btn_tuneFreq);
        btnTuneFreq.setOnClickListener(this);
        btn_look_radio = (Button) findViewById(R.id.btn_look_radio);
        btn_look_radio.setOnClickListener(this);

        ArrayAdapter<CharSequence> adapter_am_fm = ArrayAdapter.createFromResource (CanApp.GetInstance().getApplicationContext(),
                R.array.radio_am_fm,
                R.layout.spinner_style );
        sp_fm_am.setAdapter(adapter_am_fm);
        sp_fm_am.setOnItemSelectedListener(itemSelectedListener);
        adapter_am_fm.setDropDownViewResource(R.layout.spinner_style);

        ArrayAdapter<CharSequence> adapter_resert = ArrayAdapter.createFromResource (CanApp.GetInstance().getApplicationContext(),
                R.array.radio_resert,
                R.layout.spinner_style );
        sp_resert.setAdapter(adapter_resert);
        sp_resert.setOnItemSelectedListener(itemSelectedListener);
        adapter_resert.setDropDownViewResource(R.layout.spinner_style);
    }

    AdapterView.OnItemSelectedListener itemSelectedListener=new AdapterView.OnItemSelectedListener() {
        @Override
        public void onItemSelected(AdapterView<?> parent, View arg1, int position,
                                   long arg3) {
            byte[] data = new byte[5];
            data[0] = (byte) 0xC6;
            data[1] = 0x03;
            data[2] = (byte) 0xA9;
            data[4] = 0x00;
            if (parent == sp_fm_am) {
                data[3] = (byte) (position+1);
                if (mActivity.getCanService()!=null) {
                    mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                }
            }else if (parent == sp_resert) {
                data[3] = (byte) (position+10);
                if (mActivity.getCanService()!=null) {
                    mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                }
            }
        }
        @Override
        public void onNothingSelected(AdapterView<?> arg0) {

        }
    };

    @Override
    protected void initData(Bundle arguments) {

    }

    @Override
    public void Refresh(int type, int canID) {
        if(type == CanRadioUI){
            updateUI();
        }
    }

    private void updateUI(){
        if(mCanbusData == null) {
            initView();
        }
        if(mCanbusData.mRadioFMAM <= 3) {
            sp_fm_am.setSelection(mCanbusData.mRadioFMAM - 1);
            tv_frequency.setText(mCanbusData.mRadioFreq + " MHz");
        }else if(mCanbusData.mRadioFMAM == 0x10) {
            sp_fm_am.setSelection(3);
            tv_frequency.setText(mCanbusData.mRadioFreq + " KHz");
        }else if(mCanbusData.mRadioFMAM == 0x11) {
            sp_fm_am.setSelection(4);
            tv_frequency.setText(mCanbusData.mRadioFreq + " KHz");
        }
        sp_resert.setSelection(mCanbusData.mRadioResertID);

    }

    @Override
    public void onClick(View v) {
        byte[] data = new byte[5];
        data[0] = (byte) 0xC6;
        data[1] = 0x03;
        data[2] = (byte) 0xA9;
        data[4] = 0x00;
        switch(v.getId()){
            case R.id.btn_fine_tuning_add:
                data[3] = 0x06;
                break;
            case R.id.btn_fine_tuning_dec:
                data[3] = 0x07;
                break;
            case R.id.btn_search_taiwan_add:
                data[3] = 0x08;
                break;
            case R.id.btn_search_taiwan_dec:
                data[3] = 0x09;
                break;
            case R.id.btn_look_radio:
                data[3] = 0x16;
                break;
            case R.id.btn_tuneFreq:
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
        if(mCanbusData.mRadioFMAM <= 3) {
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
                            if (mCanbusData.mRadioFMAM <= 3) {//FM
                                BigDecimal temp = BigDecimal.valueOf(Double.valueOf(userMsg));
                                //temp = temp.multiply(BigDecimal.valueOf(0.2));
                                float result = temp.floatValue();
                                Log.d(TAG,"onClick FM result="+result);
                                if(result>=87.5 && result <=108) {
                                    sendFreq((int) result);
                                }else{
                                    showToast();
                                }
                            }else{
                                BigDecimal temp = BigDecimal.valueOf(Double.valueOf(userMsg));
                                //temp = temp.multiply(BigDecimal.valueOf(10));
                                int result = temp.intValue();
                                Log.d(TAG,"onClick AM result="+result);
                                if(result>=530 && result <=1710) {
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
        byte[] data = new byte[5];
        data[0] = (byte) 0xC6;
        data[1] = 0x03;
        data[2] = (byte) 0xAA;
        if(mCanbusData.mRadioFMAM <= 3) {
            result = result/100;
        }
        data[3] = (byte) (result >> 8);
        data[4] = (byte) result;
        if (mActivity.getCanService()!=null) {
            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
        }
    }

    private void showToast(){
        Toast.makeText(CanApp.GetInstance().getActivity(),getString(R.string.error_input),Toast.LENGTH_SHORT).show();
    }

}
