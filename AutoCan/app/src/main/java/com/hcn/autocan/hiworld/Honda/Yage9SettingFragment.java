
package com.hcn.autocan.hiworld.Honda;

import java.util.ArrayList;
import java.util.List;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.AbsListView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import com.hcn.autocan.SimpleSoft.FIAT15Doblo.FIAT_Doblo15SettingAdapt;
import com.hcn.autocan.SimpleSoft.FIAT15Doblo.FIAT_Doblo15SettingAdapt.OnBtnClickListener;
import com.hcn.autocan.SimpleSoft.FIAT15Doblo.FIAT_Doblo15SettingAdapt.OnSetTextListener;
import com.hcn.autocan.SimpleSoft.FIAT15Doblo.FIAT_Doblo15SettingAdapt.SettingHoldEx;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.util.SettingItem;

public class Yage9SettingFragment extends BaseFragment implements
        OnSetTextListener, OnBtnClickListener, OnClickListener{

    public CanbusData_Yage9 mCanbusData = null;
    public ListView listView = null;
    public FIAT_Doblo15SettingAdapt adapter = null;

    public byte stepcount = 4;
    public int countsinit = 0;
    public byte stepcountex = 7;

    public boolean bDownLast = false;
    public boolean bUplast = false;
    public boolean bUpdateListItem = false;
    private int mCurDataIndex = 0;

    AlertDialog.Builder mBuilder = null;

    // {唯一序号，单行名称,是否存在，dialog类型，协议发送data
    // Type0x8a，指令，当前数值，总共数值，各个数值对应的string。。。。}
    private final int guizhe_Id = 0;
    private final int guizhe_name = 1;
    private final int guizhe_have = 2;
    private final int guizhe_dialog = 3;
    private final int guizhe_data = 4;
    private final int guizhe_cmd = 5;
    private final int guizhe_cur_num = 6;
    private final int guizhe_total_num = 7;

    private Button btnAdd = null;
    private Button btnDec = null;
    private TextView tvBrightness = null;
    
    @Override
    protected void initView() {
        if (mActivity.getCanService() != null) {
            mCanbusData = (CanbusData_Yage9) mActivity.getCanService().getBaseDecorder() .getCanbusData();
            List<SettingItem> list1 = new ArrayList<SettingItem>();
            for (int i = 0; i < mCanbusData.itemsYage.length; i++) {
                if (mCanbusData.itemsYage[i][guizhe_have] != 0) {
                    SettingItem aItem = new SettingItem(
                            mCanbusData.itemsYage[i][guizhe_name],
                            mCanbusData.itemsYage[i][guizhe_Id]);
                    list1.add(aItem);
                }
            }

            adapter = new FIAT_Doblo15SettingAdapt(list1, mInflater);
            adapter.setBtnClickListen(this);
            adapter.setOnSetTextListener(this);
            listView = findViewById(R.id.kmrcansetlistView);
            if (listView != null) {
                listView.setAdapter(adapter);
                listView.setOnScrollListener(new AbsListView.OnScrollListener() {

                    @Override
                    public void onScrollStateChanged(AbsListView view,
                            int scrollState) {

                    }

                    @Override
                    public void onScroll(AbsListView view,
                            int firstVisibleItem, int visibleItemCount,
                            int totalItemCount) {

                        if (firstVisibleItem == 0
                                || visibleItemCount + firstVisibleItem < totalItemCount) {
                            bDownLast = false;
                            if (firstVisibleItem == 0) {

                            }

                        }
                        if (visibleItemCount + firstVisibleItem == totalItemCount) {
                            bUplast = false;
                            bDownLast = true;

                        }
                    }
                });

            }
            
            btnAdd = findViewById(R.id.yage_add);
            btnDec = findViewById(R.id.yage_dec);
            tvBrightness = findViewById(R.id.yage_brightness);
            if(btnAdd != null && btnDec != null ){
                btnAdd.setOnClickListener(this);
                btnDec.setOnClickListener(this);
            }
            
            
        }
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub

    }

    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.yage9setting;
    }

    void updataUI() {
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
        if(tvBrightness!= null){
            tvBrightness.setText(""+mCanbusData.YageBrightness);
        }
    }

    @Override
    public void OnSetTextListen(SettingHoldEx v, int indexId) {
        // TODO Auto-generated method stub
        if (indexId >= 0 && indexId < mCanbusData.itemsYage.length) {
            v.button.setText(mCanbusData.itemsYage[indexId][guizhe_name]);
            v.button.setTextColor(getResources().getColorStateList(R.color.button_text_color_n));

            try {
                if (mCanbusData.itemsYage[indexId][guizhe_dialog] == 0
                        || mCanbusData.itemsYage[indexId][guizhe_dialog] == 2) {
                    v.textView.setText(mCanbusData.itemsYage[indexId][guizhe_total_num + 1
                            + mCanbusData.itemsYage[indexId][guizhe_cur_num]]);
                } else {
                    v.textView.setText("");
                }
                // }
            } catch (Exception e) {
                // TODO: handle exception
                e.printStackTrace();
            }

        }
    }

    @Override
    public void OnBtnClickListen(int id) {
        // TODO Auto-generated method stub
        onCreateDialog(id);
    }

    protected Dialog onCreateDialog(int id) {
        Dialog dialog = null;
        if (id < 0 || id >= mCanbusData.itemsYage.length) {
            return null;
        }

        mCurDataIndex = id;
        switch (mCanbusData.itemsYage[id][guizhe_dialog]) {
            case 0: {
                AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
                builder.setTitle(mCanbusData.itemsYage[id][guizhe_name]);

                final String[] strings = new String[mCanbusData.itemsYage[id][guizhe_total_num]];

                for (int i = 0; i < mCanbusData.itemsYage[id][guizhe_total_num]; i++) {
                    strings[i] = getResources().getString(
                            mCanbusData.itemsYage[id][guizhe_total_num + 1 + i]);
                }

                builder.setSingleChoiceItems(strings,
                        mCanbusData.itemsYage[id][guizhe_cur_num],
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                if (mActivity.getCanService() != null) {
                                        // 参数就是which的情形
                                        byte[] data = new byte[4];
                                        data[0] = 0x02;
                                        data[1] = (byte) mCanbusData.itemsYage[mCurDataIndex][guizhe_data];
                                        data[2] = (byte) mCanbusData.itemsYage[mCurDataIndex][guizhe_cmd];
                                        data[3] = (byte) which;
                                        mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                                }

                                dialog.cancel();
                            }
                        });
                builder.setNegativeButton(R.string.Cancel,
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {

                            }
                        });
                builder.show();
            }
                break;
            case 0x01: {// 询问是否确定类指令
                AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
                builder.setMessage(R.string.Doblo_ResetTip);
                builder.setPositiveButton(R.string.OK,
                        new DialogInterface.OnClickListener() {

                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                // // TODO Auto-generated method stub
                                if (mActivity.getCanService() != null) {
                                    
                                    if (mCurDataIndex == mCanbusData.Yage_FactoryReset){
                                        byte[] data = new byte[4];
                                        data[0] = 0x02;// 长度
                                        data[1] = (byte) mCanbusData.itemsYage[mCurDataIndex][guizhe_data];// ComId
                                        data[2] = (byte) mCanbusData.itemsYage[mCurDataIndex][guizhe_cmd];// command
                                        data[3] = 0x00;
                                        mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                                    }else if( mCurDataIndex == mCanbusData.Yage_CleanTripAHistory
                                            || mCurDataIndex == mCanbusData.Yage_CleanTripBHistory){
                                        byte[] data = new byte[6];
                                        data[0] = 0x04;// 长度
                                        data[1] = (byte) mCanbusData.itemsYage[mCurDataIndex][guizhe_data];// ComId
                                        data[2] = (byte) mCanbusData.itemsYage[mCurDataIndex][guizhe_cmd];// command
                                        data[3] = 0x01;
                                        data[4] = 0x01;
                                        data[5] = (byte) 0xFF;
                                        mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                                    }                               
                                }
                            }
                        });

                builder.setNegativeButton(R.string.Cancel,
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {

                            }
                        });
                builder.show();
                break;
            }

            case 2: {
                AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
                builder.setTitle(mCanbusData.itemsYage[id][guizhe_name]);

                final String[] strings = new String[mCanbusData.itemsYage[id][guizhe_total_num]];

                for (int i = 0; i < mCanbusData.itemsYage[id][guizhe_total_num]; i++) {
                    strings[i] = getResources().getString(
                            mCanbusData.itemsYage[id][guizhe_total_num + 1 + i]);
                }

                builder.setSingleChoiceItems(strings,
                        mCanbusData.itemsYage[id][guizhe_cur_num],
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                if (mActivity.getCanService() != null) {
                                    //特殊参数处理
                                    if(mCurDataIndex == mCanbusData.Yage_OutdoorTempreture){
                                        byte[] data=new byte[4];
                                        data[0]=0x02;
                                        data[1]=(byte) mCanbusData.itemsYage[mCurDataIndex][guizhe_data];
                                        data[2]=(byte) mCanbusData.itemsYage[mCurDataIndex][guizhe_cmd];
                                        data[3] = (byte) (which+2);
                                        mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                                    }
                                    else if(mCurDataIndex == mCanbusData.Yage_Contrast
                                            || mCurDataIndex == mCanbusData.Yage_Satisfaction){
                                        byte[] data=new byte[4];
                                        data[0]=0x02;
                                        data[1]=(byte) mCanbusData.itemsYage[mCurDataIndex][guizhe_data];
                                        data[2]=(byte) mCanbusData.itemsYage[mCurDataIndex][guizhe_cmd];
                                        byte para = 0x00;
                                        switch(which){
                                            case 0:
                                                para = (byte) 0xFB;
                                                break;
                                            case 1:
                                                para = (byte) 0xFC;
                                                break;
                                            case 2:
                                                para = (byte) 0xFD;
                                                break;
                                            case 3:
                                                para = (byte) 0xFE;
                                                break;
                                            case 4:
                                                para = (byte) 0xFF;
                                                break;
                                            case 5:
                                                para = (byte) 0x00;
                                                break;
                                            case 6:
                                                para = (byte) 0x01;
                                                break;
                                            case 7:
                                                para = (byte) 0x02;
                                                break;
                                            case 8:
                                                para = (byte) 0x03;
                                                break;
                                            case 9:
                                                para = (byte) 0x04;
                                                break;
                                            case 10:
                                                para = (byte) 0x05;
                                                break;
                                                default:
                                                    break;
                                             
                                        }
                                        data[3] = para;
                                        mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                                    }
                                    else if(mCurDataIndex == mCanbusData.Yage_RightCameraSwitch){
                                      //右视开关 不做进右视仅标记状态
                                        mCanbusData.itemsYage[mCurDataIndex][6] = which;
                                        updataUI();
                                    }
                                    if(mCurDataIndex == mCanbusData.Yage_TPMSCheck){
                                               //没有结果返回，设置后自己更新UI
                                               byte[] data=new byte[4];
                                               data[0]=0x02;
                                               data[1]=(byte) mCanbusData.itemsYage[mCurDataIndex][guizhe_data];
                                               data[2]=(byte) mCanbusData.itemsYage[mCurDataIndex][guizhe_cmd];
                                               data[3] = (byte) which;
                                               mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                                               mCanbusData.itemsYage[mCurDataIndex][6] = which;
                                               updataUI();
                                          }
                                }
                                dialog.cancel();
                            }
                        });
                builder.setNegativeButton(R.string.Cancel,
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {

                            }
                        });
                builder.show();
            }
                break;

        }
        return dialog;
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        // TODO Auto-generated method stub
        super.onHiddenChanged(hidden);
        if (hidden) {

        } else {
            updataUI();
        }
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        if (CanbusData_HDF1.CanSetUIType1 == type) {
            updataUI();
        }
    }

    @Override
    public void onClick(View button) {
        // TODO Auto-generated method stub
        switch(button.getId()){
            case R.id.yage_add:
                if(mCanbusData.YageBrightness < 255){
                    mCanbusData.YageBrightness ++;
                    byte[] data = new byte[4];
                    data[0] = 0x02;
                    data[1] = (byte) 0xF2;
                    data[2] = (byte) 0x01;
                    data[3] = (byte) mCanbusData.YageBrightness;
                    mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                }
                break;
            case R.id.yage_dec:
                if(mCanbusData.YageBrightness >0){
                    mCanbusData.YageBrightness --;
                    byte[] data = new byte[4];
                    data[0] = 0x02;
                    data[1] = (byte) 0xF2;
                    data[2] = (byte) 0x01;
                    data[3] = (byte) mCanbusData.YageBrightness;
                    mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                }
                break;
        }
    }
}
