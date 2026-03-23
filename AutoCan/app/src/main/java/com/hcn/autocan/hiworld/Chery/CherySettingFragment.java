package com.hcn.autocan.hiworld.Chery;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.util.SettingItem;

import java.util.ArrayList;
import java.util.List;

public class CherySettingFragment extends BaseFragment implements CherySettingAdapt.OnSetTextListener {
    private HW_CanData_Chery mCanData = null;

    private ListView listView = null;
    private CherySettingAdapt adapter = null;

    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.kmrsetting;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        if (mActivity.getCanService() != null) {
            mCanData = (HW_CanData_Chery) mActivity.getCanService().getBaseDecorder().getCanbusData();
        }
        listView = findViewById(R.id.kmrcansetlistView);
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub
        List<SettingItem> list1 = new ArrayList<SettingItem>();
        for (int i = 0; i < mCanData.itemData.length; i++) {
            if (mCanData.itemData[i][mCanData.Display] == 0x01) {
                SettingItem aItem = new SettingItem(
                    mCanData.itemData[i][mCanData.StringID],
                    mCanData.itemData[i][mCanData.Id]);
                list1.add(aItem);
            }
        }
        adapter = new CherySettingAdapt(list1, mInflater);
        adapter.setOnSetTextListener(this);
        listView.setAdapter(adapter);
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                onCreateDialog(adapter.getItem(position).index);
            }
        });
        UpdateList();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        // TODO Auto-generated method stub
        super.onHiddenChanged(hidden);
        if (hidden) {

        } else {
            UpdateList();
        }
    }

    public void UpdateList() {
        adapter.notifyDataSetChanged();
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        if (CanBaseData.CanSetUIType1 == type) {
            UpdateList();
        }else if(CanBaseData.CanSetUIType2 == type){
            initData(null);
        }
    }

    @Override
    public void OnSetTextListen(CherySettingAdapt.AdapterViewHolder v, int indexId) {
        if (indexId >= 0 && indexId < mCanData.itemData.length) {
            v.mTitle.setText(mCanData.itemData[indexId][mCanData.StringID]);
            try {
                if (mCanData.itemData[indexId][mCanData.DialogType] == 0) {
                    v.mValue.setVisibility(View.VISIBLE);
                    if (indexId == mCanData.CheryVolumeSet){
                        v.mValue.setText(String.valueOf(mCanData.itemData[indexId][mCanData.CurSel]));
                    }else if (indexId == mCanData.CheryInstrumentBacklight){
                        v.mValue.setText(String.valueOf(mCanData.itemData[indexId][mCanData.CurSel]+1));
                    }else if (indexId == mCanData.CherySpeedAlarm){
                        if (mCanData.itemData[indexId][mCanData.CurSel]==0x00){
                            v.mValue.setText(getResources().getString(R.string.OFF));
                        }else{
                            v.mValue.setText((30+(mCanData.itemData[indexId][mCanData.CurSel]-1)*5+getResources().getString(R.string.KmH)));
                        }
                    }else {
                        v.mValue.setText(mCanData.itemData[indexId][mCanData.Total + 1
                            + mCanData.itemData[indexId][mCanData.CurSel]]);
                    }
                } else {
                    v.mValue.setVisibility(View.GONE);
                }
            } catch (Exception e) {
                // TODO: handle exception
                e.printStackTrace();
            }
        }
    }

    protected Dialog onCreateDialog(final int id) {
        Dialog dialog = null;
        if (id < 0 || id >= mCanData.itemData.length) {
            return null;
        }

        switch (mCanData.itemData[id][mCanData.DialogType]) {
            case 0: {
                AlertDialog.Builder builder = new AlertDialog.Builder(mActivity, AlertDialog.THEME_HOLO_DARK);
                builder.setIcon(android.R.drawable.ic_dialog_info);
                builder.setTitle(mCanData.itemData[id][mCanData.StringID]);
                final String[] strings = new String[mCanData.itemData[id][mCanData.Total]];
                if (id == mCanData.CheryVolumeSet){
                    for (int i = 0; i < mCanData.itemData[id][mCanData.Total]; i++){
                        strings[i]=String.valueOf(i);
                    }
                }else if (id == mCanData.CheryInstrumentBacklight){
                    for (int i = 0; i < mCanData.itemData[id][mCanData.Total]; i++){
                        strings[i]=String.valueOf(i+1);
                    }
                }else if (id == mCanData.CherySpeedAlarm){
                    strings[0]=getResources().getString(R.string.OFF);
                    for (int i = 1; i < mCanData.itemData[id][mCanData.Total]; i++){
                        strings[i]=String.valueOf(30+(i-1)*5)+getResources().getString(R.string.KmH);;
                    }
                }else{
                    for (int i = 0; i < mCanData.itemData[id][mCanData.Total]; i++) {
                        strings[i] = getResources().getString(mCanData.itemData[id][mCanData.Total + 1 + i]);
                    }
                }

                builder.setSingleChoiceItems(strings,
                    mCanData.itemData[id][mCanData.CurSel],
                    new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            if (mActivity.getCanService() != null) {
                                byte[] data = null;
                                data = new byte[4];
                                data[0] = 0x02;
                                data[1] = (byte) mCanData.itemData[id][mCanData.DataType];
                                data[2] = (byte) mCanData.itemData[id][mCanData.Param];
                                if (id == mCanData.CherySetLanguage) {//no reply
                                    data[3] = (byte) (which + 1);
                                    mCanData.itemData[mCanData.CherySetLanguage][6] =which;
                                    UpdateList();
                                } else if(id == mCanData.CheryVolumeSet){//no reply
                                    data[3] = (byte) which;
                                    mCanData.itemData[mCanData.CheryVolumeSet][6] =which;
                                    UpdateList();

                                } else if(id == mCanData.CheryVoiceControl){//no reply++
                                    data[3] = (byte) which;
                                    mCanData.itemData[mCanData.CheryVoiceControl][6] =which;
                                    UpdateList();

                                } else if (id == mCanData.CheryInstrumentBacklight) {
                                    data[3] = (byte) (which + 1);
                                } else {
                                    data[3] = (byte) which;
                                }

                                mActivity
                                    .getCanService()
                                    .getBaseDecorder().sendCmdToCan(data, data.length);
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
            case 0x01: {//Factory reset
                AlertDialog.Builder builder = new AlertDialog.Builder(getActivity(), AlertDialog.THEME_HOLO_DARK);
                builder.setIcon(android.R.drawable.ic_dialog_alert);
                builder.setMessage(R.string.Doblo_ResetTip);
                builder.setPositiveButton(R.string.OK,
                    new DialogInterface.OnClickListener() {

                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            // // TODO Auto-generated method stub
                            if (mActivity.getCanService() != null) {
                                byte[] data = null;
                                data = new byte[4];
                                data[0] = 0x03;
                                data[1] = (byte) mCanData.itemData[id][mCanData.DataType];
                                data[2] = (byte) mCanData.itemData[id][mCanData.Param];
                                data[3] = (byte) which;
                                mActivity
                                    .getCanService()
                                    .getBaseDecorder().sendCmdToCan(data, data.length);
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
            }
            break;
        }
        return dialog;
    }
}
