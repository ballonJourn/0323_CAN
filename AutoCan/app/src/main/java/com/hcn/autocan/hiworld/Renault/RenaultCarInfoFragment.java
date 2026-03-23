package com.hcn.autocan.hiworld.Renault;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.util.SettingItem;

import java.util.ArrayList;
import java.util.List;

public class RenaultCarInfoFragment extends BaseFragment {
    private GridView gridView;
    private GridCarInfoAdapter mCarinfoAdapter;
    private HW_CanData_Renault mCanData=null;
    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub
        if (mCarinfoAdapter != null) {
            mCarinfoAdapter.notifyDataSetChanged();
        }
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        mCanData=(HW_CanData_Renault) CanApp.GetInstance().getCanService().getBaseDecorder().getCanbusData();
        gridView = findViewById(R.id.kmrgridView);

        List<SettingItem> list1 = new ArrayList<SettingItem>();

        int[] value = {CarInfoItem.E_car_RightBelt, CarInfoItem.E_car_AirBagWarning,
            CarInfoItem.E_car_AirBagWorkState,};

        for (int i = 0; i < value.length; i++) {
            SettingItem aItem = new SettingItem(value[i], value[i]);
            list1.add(aItem);
        }
        mCarinfoAdapter = new GridCarInfoAdapter(list1);
        gridView.setAdapter(mCarinfoAdapter);
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        // TODO Auto-generated method stub
        super.onHiddenChanged(hidden);
        if (hidden) {

        } else {
            if (mCarinfoAdapter != null) {
                mCarinfoAdapter.notifyDataSetChanged();
            }
        }
    }

    public class GridCarInfoAdapter extends BaseAdapter {
        private LayoutInflater mInflater;
        private List<SettingItem> mItems;

        public GridCarInfoAdapter(List<SettingItem> list) {
            mInflater = (LayoutInflater) mActivity.getSystemService(
                    CanApp.GetInstance().getApplicationContext().LAYOUT_INFLATER_SERVICE);
            mItems = list;
        }

        @Override
        public int getCount() {
            // TODO Auto-generated method stub
            return mItems.size();
        }

        @Override
        public Object getItem(int position) {
            // TODO Auto-generated method stub
            return mItems.get(position);
        }

        @Override
        public long getItemId(int position) {
            // TODO Auto-generated method stub
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            // // TODO Auto-generated method stub
            SettingHoldOdbEx settingHold = null;
            if (convertView == null) {
                convertView = mInflater.inflate(R.layout.kmrgridview_item,
                    parent, false);
                TextView info = (TextView) convertView
                    .findViewById(R.id.obditemText);
                TextView info2 = (TextView) convertView
                    .findViewById(R.id.obditemTextinfo);
                ImageView state = (ImageView) convertView
                    .findViewById(R.id.obditemImage);

                settingHold = new SettingHoldOdbEx(info, info2, state);
                convertView.setTag(settingHold);
            } else {
                settingHold = (SettingHoldOdbEx) convertView.getTag();
            }
            SettingItem settingItem = mItems.get(position);
            RefreshUI(settingHold, settingItem, position);

            return convertView;
        }

        public void RefreshUI(SettingHoldOdbEx settingHold, SettingItem settingItem, int pos) {
            switch (settingItem.index) {
                case CarInfoItem.E_car_RightBelt:
                    settingHold.imageView.setImageResource(R.drawable.car_belt);
                    settingHold.textView.setText(R.string.CheryPassengerBelt);
                    if (mCanData.RightBelt == 1) {
                        settingHold.textView2.setText(R.string.ODB_Notfasten);
                        settingHold.textView2.setTextColor(Color.RED);
                    } else {
                        settingHold.textView2.setText(R.string.ODB_fasten);
                        settingHold.textView2.setTextColor(Color.WHITE);
                    }
                    break;
                case CarInfoItem.E_car_AirBagWarning:
                    settingHold.imageView.setImageResource(R.drawable.car_airbag);
                    settingHold.textView.setText(R.string.airbag_alarm);
                    if (mCanData.AirBagWarning==0x01){
                        settingHold.textView2.setText(R.string.RenaultAbnormal);
                        settingHold.textView2.setTextColor(Color.RED);
                    }else {
                        settingHold.textView2.setText(R.string.ODB_Normal);
                        settingHold.textView2.setTextColor(Color.WHITE);
                    }
                    break;
                case CarInfoItem.E_car_AirBagWorkState:
                    settingHold.imageView.setImageResource(R.drawable.car_airbag);
                    settingHold.textView.setText(R.string.RenaultAirBagState);
                    if (mCanData.AirBagWorkState==0x01){
                        settingHold.textView2.setText(R.string.RenaultAbnormal);
                        settingHold.textView2.setTextColor(Color.RED);
                    }else{
                        settingHold.textView2.setText(R.string.ODB_Normal);
                        settingHold.textView2.setTextColor(Color.WHITE);
                    }
                    break;
                default:
                    break;
            }
        }

    }

    public static class SettingHoldOdbEx {
        public TextView textView;
        public TextView textView2;
        public ImageView imageView;

        SettingHoldOdbEx(TextView txt, TextView tView, ImageView iView) {
            textView = txt;
            imageView = iView;
            textView2 = tView;
        }
    }

    public static class CarInfoItem {
        public final static byte E_car_RightBelt = 1;
        public final static byte E_car_AirBagWarning = 2;
        public final static byte E_car_AirBagWorkState = 3;
    }

    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.kmrodbinfoex;
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        if (CanBaseData.OdbInfoType == type)
            if (mCarinfoAdapter != null) {
                mCarinfoAdapter.notifyDataSetChanged();
            }
    }

}
