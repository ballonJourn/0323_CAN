
package com.hcn.autocan.hiworld.ford;

import java.util.ArrayList;
import java.util.List;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.AbsListView;
import android.widget.ListView;

import com.hcn.autocan.SimpleSoft.FIAT15Doblo.FIAT_Doblo15SettingAdapt;
import com.hcn.autocan.SimpleSoft.FIAT15Doblo.FIAT_Doblo15SettingAdapt.OnBtnClickListener;
import com.hcn.autocan.SimpleSoft.FIAT15Doblo.FIAT_Doblo15SettingAdapt.OnSetTextListener;
import com.hcn.autocan.SimpleSoft.FIAT15Doblo.FIAT_Doblo15SettingAdapt.SettingHoldEx;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.util.SettingItem;

public class Ford12FiestaSettingFragment extends BaseFragment implements
        OnSetTextListener, OnBtnClickListener, OnClickListener{

    public HWCanBusData_ford mCanbusData = null;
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

    
    @Override
    protected void initView() {
        if (mActivity.getCanService() != null) {
            mCanbusData = (HWCanBusData_ford) mActivity.getCanService().getBaseDecorder() .getCanbusData();
            List<SettingItem> list1 = new ArrayList<SettingItem>();
            for (int i = 0; i < mCanbusData.itemData.length; i++) {
                if (mCanbusData.itemData[i][guizhe_have] != 0) {
                    SettingItem aItem = new SettingItem(
                            mCanbusData.itemData[i][guizhe_name],
                            mCanbusData.itemData[i][guizhe_Id]);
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
      
        }
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub

    }

    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.doblo15setting;
    }

    void updataUI() {

    }

    @Override
    public void OnSetTextListen(SettingHoldEx v, int indexId) {
        // TODO Auto-generated method stub
        if (indexId >= 0 && indexId < mCanbusData.itemData.length) {
            v.button.setText(mCanbusData.itemData[indexId][guizhe_name]);
            v.button.setTextColor(getResources().getColorStateList(R.color.button_text_color_n));

            try {
                if (mCanbusData.itemData[indexId][guizhe_dialog] == 0
                        || mCanbusData.itemData[indexId][guizhe_dialog] == 2) {
                    v.textView.setText(mCanbusData.itemData[indexId][guizhe_total_num + 1
                            + mCanbusData.itemData[indexId][guizhe_cur_num]]);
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
        if (id < 0 || id >= mCanbusData.itemData.length) {
            return null;
        }

        mCurDataIndex = id;
        switch (mCanbusData.itemData[id][guizhe_dialog]) {
            case 0: {
                AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
                builder.setTitle(mCanbusData.itemData[id][guizhe_name]);

                final String[] strings = new String[mCanbusData.itemData[id][guizhe_total_num]];

                for (int i = 0; i < mCanbusData.itemData[id][guizhe_total_num]; i++) {
                    strings[i] = getResources().getString(
                            mCanbusData.itemData[id][guizhe_total_num + 1 + i]);
                }

                builder.setSingleChoiceItems(strings,
                        mCanbusData.itemData[id][guizhe_cur_num],
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                if (mActivity.getCanService() != null) {
                                        mCanbusData.itemData[mCurDataIndex][6] = which;
                                        if (adapter != null) {
                                            adapter.notifyDataSetChanged();
                                        }
                                        byte[] data = new byte[6];
                                        data[0] = 0x04;
                                        data[1] = (byte) 0xA2;
                                        data[2] = (byte)(mCanbusData.itemData[0][6]*16 +
                                                mCanbusData.itemData[1][6]*8 +
                                                mCanbusData.itemData[2][6]*4 +
                                                mCanbusData.itemData[3][6]*2 +
                                                mCanbusData.itemData[4][6]);

                                        data[3] = (byte)(mCanbusData.itemData[5][6]*2 +
                                                mCanbusData.itemData[6][6]);
                                        data[4] = 0x00;
                                        data[5] = 0x00;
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
                builder.setTitle(mCanbusData.itemData[id][guizhe_name]);

                final String[] strings = new String[mCanbusData.itemData[id][guizhe_total_num]];

                for (int i = 0; i < mCanbusData.itemData[id][guizhe_total_num]; i++) {
                    strings[i] = getResources().getString(
                            mCanbusData.itemData[id][guizhe_total_num + 1 + i]);
                }

                builder.setSingleChoiceItems(strings,
                        mCanbusData.itemData[id][guizhe_cur_num],
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                if (mActivity.getCanService() != null) {
                                    
                                    
                                    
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

    }

    @Override
    public void onClick(View button) {
        // TODO Auto-generated method stub
        switch(button.getId()){
            
            
            
        }
    }
}
