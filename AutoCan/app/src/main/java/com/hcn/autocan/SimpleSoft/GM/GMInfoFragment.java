package com.hcn.autocan.SimpleSoft.GM;

import java.util.Locale;

import android.content.res.Resources;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class GMInfoFragment extends BaseFragment {
    public CanbusData_GM mData=null;
    private Resources mResources;
    private GridView gridView;
    String[] str = new String[13];
    private GridAdapter mAdapter;
    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.kmrodbinfoex;
    }
    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub
        RequestCarinfoData();
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        mResources = this.getActivity().getResources();
        mData= (CanbusData_GM) mActivity.getCanService().getBaseDecorder().getCanbusData();

        gridView = findViewById(R.id.kmrgridView);
        mAdapter = new GridAdapter(mData.mInfoData,mInflater);
        gridView.setAdapter(mAdapter);

        str[0] = mResources.getString(R.string.ODB_fasten);
        str[1] = mResources.getString(R.string.ODB_Notfasten);
        str[2] = mResources.getString(R.string.kmrODB_unkeynear);
        str[3] = mResources.getString(R.string.kmrODB_keynear);
        str[4] = mResources.getString(R.string.kmrODB_handebrake);
        str[5] = mResources.getString(R.string.kmrODB_unhandebrake);
        str[6] = mResources.getString(R.string.kmrODB_windowdown);
        str[7] = mResources.getString(R.string.ODB_Open);
        str[8] = mResources.getString(R.string.kmrODB_close);
        str[9] = mResources.getString(R.string.kmrODB_brakepedal);
        str[10] = mResources.getString(R.string.kmrODB_unbrakepedal);
        str[11] = mResources.getString(R.string.kmrODB_lock);
        str[12] = mResources.getString(R.string.kmrODB_unlock);
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        // TODO Auto-generated method stub
        super.onHiddenChanged(hidden);
        if (hidden) {

        } else {
            RequestCarinfoData();
        }
    }

    public void RequestCarinfoData(){
        byte[] data={(byte) 0x90,0x01,0x31};
        if (mActivity.getCanService()!=null) {
            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
            data[2]=0x32;
            mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
        }
    }

    protected void SetViewTextByID(int id, int nResID) {
        TextView view = findViewById(id);
        if (view != null) {
            view.setText(nResID);
        }
    }

    protected void SetViewTextByID(int id, String textsource) {
        TextView view = findViewById(id);
        if (view != null) {
            view.setText(textsource);
        }
    }

    protected void SetViewVisible(int id, boolean bVisible) {
        View view = findViewById(id);
        if (view != null) {
            if (bVisible) {
                view.setVisibility(View.VISIBLE);
            } else {
                view.setVisibility(View.INVISIBLE);
            }
        }
    }

    public class GridAdapter extends BaseAdapter {
        private LayoutInflater mInflater;
        private int[][] mItems;

        public GridAdapter(int[][] Items,LayoutInflater inflater) {
            mInflater = inflater;
            mItems = Items;
        }

        @Override
        public int getCount() {

            // // TODO Auto-generated method stub
            return mItems.length;
        }

        @Override
        public Object getItem(int position) {
            // // TODO Auto-generated method stub
            return mItems[position];
        }

        @Override
        public long getItemId(int position) {
            // // TODO Auto-generated method stub
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            // // TODO Auto-generated method stub
            ViewHolder settingHold = null;
            if (convertView == null) {
                convertView = mInflater.inflate(R.layout.kmrgridview_item,
                        parent, false);
                TextView info = (TextView) convertView
                        .findViewById(R.id.obditemText);
                TextView info2 = (TextView) convertView
                        .findViewById(R.id.obditemTextinfo);
                ImageView state = (ImageView) convertView
                        .findViewById(R.id.obditemImage);

                settingHold = new ViewHolder(info, info2, state);
                convertView.setTag(settingHold);
            } else {
                settingHold = (ViewHolder) convertView.getTag();
            }
            switch (position){
                case 0x00:
                    settingHold.imageView.setImageResource(mItems[position][1]);
                    settingHold.textView2.setText(mItems[position][0]);
                    settingHold.textView.setText(String.format(Locale.ENGLISH,"%.1f L",mData.mFuelConsumption));
                    break;
                case 0x01:
                    settingHold.imageView.setImageResource(mItems[position][1]);
                    settingHold.textView2.setText(mItems[position][0]);
                    settingHold.textView.setText(String.format(Locale.ENGLISH,"%d KM",mData.mDistance));
                    break;
                case 0x02:
                    settingHold.imageView.setImageResource(mItems[position][1]);
                    settingHold.textView2.setText(mItems[position][0]);
                    settingHold.textView.setText(String.format(Locale.ENGLISH,"%.1f V",mData.mBattery));
                    break;
                case 0x03:
                    settingHold.imageView.setImageResource(mItems[position][1]);
                    settingHold.textView2.setText(mItems[position][0]);
                    settingHold.textView.setText(String.format(Locale.ENGLISH,"%d RPM",mData.mTransmitter));
                    break;
                case 0x04:
                    settingHold.imageView.setImageResource(mItems[position][1]);
                    settingHold.textView2.setText(mItems[position][0]);
                    settingHold.textView.setText(mData.mLeftTurnLamp==0x01?R.string.ON:R.string.OFF);
                    break;
                case 0x05:
                    settingHold.imageView.setImageResource(mItems[position][1]);
                    settingHold.textView2.setText(mItems[position][0]);
                    settingHold.textView.setText(mData.mRightTurnLamp==0x01?R.string.ON:R.string.OFF);
                    break;
                case 0x06:
                    settingHold.imageView.setImageResource(0);
                    settingHold.textView2.setText(mItems[position][0]);
                    settingHold.textView.setText(mData.window_rf==0x01?R.string.ON:R.string.OFF);
                    break;
                case 0x07:
                    settingHold.imageView.setImageResource(0);
                    settingHold.textView2.setText(mItems[position][0]);
                    settingHold.textView.setText(mData.window_lf==0x01?R.string.ON:R.string.OFF);
                    break;
                case 0x08:
                    settingHold.imageView.setImageResource(0);
                    settingHold.textView2.setText(mItems[position][0]);
                    settingHold.textView.setText(mData.window_rr==0x01?R.string.ON:R.string.OFF);
                    break;
                case 0x09:
                    settingHold.imageView.setImageResource(0);
                    settingHold.textView2.setText(mItems[position][0]);
                    settingHold.textView.setText(mData.window_lr==0x01?R.string.ON:R.string.OFF);
                    break;
                case 0x0A:
                    settingHold.imageView.setImageResource(0);
                    settingHold.textView2.setText(mItems[position][0]);
                    settingHold.textView.setText(mData.park_info+"%");
                    break;
                case 0x0B:
                    settingHold.imageView.setImageResource(0);
                    settingHold.textView2.setText(mItems[position][0]);
                    settingHold.textView.setText(mData.onstart_wireless_network_info);
                    break;
                case 0x0C:
                    settingHold.imageView.setImageResource(0);
                    settingHold.textView2.setText(mItems[position][0]);
                    settingHold.textView.setText(mData.onstart_link_point);
                    break;
                case 0x0D:
                    settingHold.imageView.setImageResource(0);
                    settingHold.textView2.setText(mItems[position][0]);
                    settingHold.textView.setText(mData.onstart_link_pwd);
                    break;
                default:
                    settingHold.imageView.setImageResource(0);
                    settingHold.textView2.setText("");
                    settingHold.textView.setText("");
                    break;
            }


            return convertView;
        }

    }

    public static class ViewHolder {
        public TextView textView;
        public TextView textView2;
        public ImageView imageView;

        ViewHolder(TextView txt, TextView tView, ImageView iView) {
            textView = txt;
            imageView = iView;
            textView2 = tView;
        }
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        if (CanBaseData.CanCarInfo == type) {
            if (mAdapter != null) {
                mAdapter.notifyDataSetChanged();
            }
        }

    }

}
