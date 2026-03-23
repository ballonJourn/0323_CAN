package com.hcn.autocan.hiworld.Chery;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;

import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.util.SettingItem;

import java.util.ArrayList;
import java.util.List;

public class CheryCarInfoFragment extends BaseFragment {
    private GridView gridView;
    private GridCarInfoAdapter mCarinfoAdapter;
    private HW_CanData_Chery mCanData=null;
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
        mCanData=(HW_CanData_Chery) CanApp.GetInstance().getCanService().getBaseDecorder().getCanbusData();
        gridView = findViewById(R.id.kmrgridView);

        List<SettingItem> list1 = new ArrayList<SettingItem>();

        int[] value = { CarInfoItem.E_car_LeftBelt,CarInfoItem.E_car_RightBelt,
                                CarInfoItem.E_car_enginespeed,CarInfoItem.E_car_velocity, 
                                CarInfoItem.E_enter_360, CarInfoItem.E_enter_dvr};
        if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_CHERY_JT_X70){
            for (int i = 0; i < value.length; i++) {
                SettingItem aItem = new SettingItem(value[i], value[i]);
                list1.add(aItem);
            }
        }
        else{
            for (int i = 0; i < 4; i++) {//
                SettingItem aItem = new SettingItem(value[i], value[i]);
                list1.add(aItem);
            }
        }
        
        mCarinfoAdapter = new GridCarInfoAdapter(list1);
        gridView.setAdapter(mCarinfoAdapter);
        gridView.setOnItemClickListener(new OnItemClickListener() {

            @Override
            public void onItemClick(AdapterView<?> arg0, View arg1, int position, long arg3) {
                // TODO Auto-generated method stub
               if( position == 4){
                   sendCmd( 0x01);
               }
               else if( position == 5){
                   sendCmd( 0x08);
               }
               
            }
        });

        //str[0] = mResources.getString(R.string.ODB_fasten);
        //str[1] = mResources.getString(R.string.ODB_Notfasten);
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
                case CarInfoItem.E_car_LeftBelt:
                    settingHold.imageView.setImageResource(R.drawable.car_belt);
                    settingHold.textView.setText(R.string.CheryDriverBelt);
                    if (mCanData.LeftBelt == 1) {
                        settingHold.textView2.setText(R.string.ODB_fasten);
                        settingHold.textView2.setTextColor(Color.WHITE);
                    } else {
                        settingHold.textView2.setText(R.string.ODB_Notfasten);
                        settingHold.textView2.setTextColor(Color.RED);
                    }
                    break;
                case CarInfoItem.E_car_RightBelt:
                    settingHold.imageView.setImageResource(R.drawable.car_belt);
                    settingHold.textView.setText(R.string.CheryPassengerBelt);
                    if (mCanData.RightBelt == 1) {
                        settingHold.textView2.setText(R.string.ODB_fasten);
                        settingHold.textView2.setTextColor(Color.WHITE);
                    } else {
                        settingHold.textView2.setText(R.string.ODB_Notfasten);
                        settingHold.textView2.setTextColor(Color.RED);
                    }
                    break;
                case CarInfoItem.E_car_velocity:
                    settingHold.imageView.setImageResource(R.drawable.car_velocity);
                    settingHold.textView.setText(R.string.velocity);
                    settingHold.textView2.setText(String.format("%dkm/h", mCanData.CurrentSpeed));
                    settingHold.textView2.setTextColor(Color.WHITE);
                    break;
                case CarInfoItem.E_car_enginespeed:
                    settingHold.imageView.setImageResource(R.drawable.car_enginespeed);
                    settingHold.textView.setText(R.string.enginespeed);
                    settingHold.textView2.setText(String.format("%drmp", mCanData.EngineSpeed));
                    settingHold.textView2.setTextColor(Color.WHITE);
                    break;
                case CarInfoItem.E_enter_360:
                    settingHold.imageView.setImageResource(R.drawable.a360_home_n);
                    settingHold.textView.setText(R.string.Chery360);
//                    settingHold.textView2.setText(String.format("%drmp", mCanData.EngineSpeed));
                    settingHold.textView2.setTextColor(Color.WHITE);
                    break;
                case CarInfoItem.E_enter_dvr:
                    settingHold.imageView.setImageResource(R.drawable.car_mileage);
                    settingHold.textView.setText(R.string.CheryDVR);
//                    settingHold.textView2.setText(String.format("%drmp", mCanData.EngineSpeed));
                    settingHold.textView2.setTextColor(Color.WHITE);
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
        public final static byte E_car_LeftBelt = 1;
        public final static byte E_car_RightBelt = 2;
        public final static byte E_car_velocity = 18;
        public final static byte E_car_enginespeed = 22;
        
        public final static byte E_enter_360 = 100;
        public final static byte E_enter_dvr = 101;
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

    private void sendCmd(int param){
        
        byte[] data = new byte[4];
        data[0] = (byte) 0x02;
        data[1] = (byte) 0xFD;
        data[2] = (byte) 0x04;
        data[3]= (byte) param;
        mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
    }
    
}
