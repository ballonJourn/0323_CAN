package com.hcn.autocan.dogen.gm;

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
import com.hcn.autocan.hiworld.Honda.CanbusData_HDF1;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.util.SettingItem;

public class DogenGMSettingFrag extends BaseFragment implements
        OnSetTextListener, OnBtnClickListener, OnClickListener{
        
        public DogenGMCanData mCanbusData = null;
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
            mCanbusData = (DogenGMCanData) mActivity.getCanService().getBaseDecorder() .getCanbusData();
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
        if (adapter != null) {
            adapter.notifyDataSetChanged();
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
                                        data[0] = (byte) mCanbusData.itemsYage[mCurDataIndex][guizhe_data];
                                        data[1] =   0x02;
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
                                    if(mCurDataIndex == mCanbusData.FactoryReset){
                                        byte[] data = new byte[4];
                                        data[0] = (byte) 0x83;
                                        data[1] = (byte) 0x02;
                                        data[2] = (byte) 0x80;
                                        data[3] = (byte) 0x01;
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
                                    if(mCurDataIndex == mCanbusData.RadarSwitch){
                                               //没有结果返回，设置后自己更新UI
                                               byte[] data=new byte[3];
                                               data[0]=(byte) 0x84;
                                               data[1]=(byte) 0x01;
                                               data[2]=(byte) which;
                                               mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                                               mCanbusData.itemsYage[mCurDataIndex][6] = which;
                                               updataUI();
                                          }
                                    if(mCurDataIndex == mCanbusData.Language){
                                        //没有结果返回，设置后自己更新UI
                                        byte[] data=new byte[3];
                                        data[0]=(byte) 0x87;
                                        data[1]=(byte) 0x01;
                                        data[2]=(byte) which;
                                        mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                                        mCanbusData.itemsYage[mCurDataIndex][6] = which;
                                        updataUI();
                                   }
                                    if(mCurDataIndex == mCanbusData.AlarmVolume){
                                        //没有结果返回，设置后自己更新UI
                                        byte[] data=new byte[3];
                                        data[0]=(byte) 0x88;
                                        data[1]=(byte) 0x01;
                                        if(which == 0)
                                            data[2]=(byte) 0;
                                        else if(which == 1)
                                            data[2]=(byte) 6;
                                        else if(which == 2)
                                            data[2]=(byte) 0x0C;
                                        else if(which == 3)
                                            data[2]=(byte) 0x0F;
                                        mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                                        mCanbusData.itemsYage[mCurDataIndex][6] = which;
                                        updataUI();
                                   }
                                    if(mCurDataIndex == mCanbusData.AutoWondow){
                                        //没有结果返回，设置后自己更新UI
                                        byte[] data=new byte[4];
                                        data[0]=(byte) 0x83;
                                        data[1]=(byte) 0x02;
                                        data[2]=(byte) 0x77;
                                        data[3] = (byte) which;
                                        mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                                        mCanbusData.itemsYage[mCurDataIndex][6] = which;
                                        updataUI();
                                   }
                                    if(mCurDataIndex == mCanbusData.RemoteStartCar){
                                        //没有结果返回，设置后自己更新UI
                                        byte[] data=new byte[4];
                                        data[0]=(byte) 0x83;
                                        data[1]=(byte) 0x02;
                                        data[2]=(byte) 0x0B;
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
            else if(CanbusData_HDF1.CanSetUIType2 == type){
                initView();
            }
        }
        
        @Override
        public void onClick(View button) {

        }
}
