package com.hcn.autocan.SimpleSoft.GM;

import java.util.ArrayList;
import java.util.List;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.util.SettingItem;

public class GMSettingFragment extends BaseFragment implements GMSettingAdapt.OnSetTextListener {
    private CanbusData_GM mCanData=null;
    private ListView mTabList=null;
    private TabListAdapter mTabListAdapter=null;

    private ListView mSettingList=null;
    private GMSettingAdapt mSettingAdapter=null;
    private int[][] mCurDataArray=null;
    /**
     * 设置根布局资源id
     *
     * @return
     */
    @Override
    protected int setLayoutResouceId() {
        return R.layout.gm_settingfragment;
    }
    /**
     * 初始化View
     */
    @Override
    protected void initView() {
        mCanData=(CanbusData_GM) mActivity.getCanService().getBaseDecorder().getCanbusData();
        mTabList=findViewById(R.id.TabList);
        mSettingList=findViewById(R.id.SettingList);
    }

    /**
     * 初始化数据
     *
     * @param arguments 接收到的从其他地方传递过来的参数
     */
    @Override
    protected void initData(Bundle arguments) {
        mTabListAdapter=new TabListAdapter(mCanData.mTabData,mInflater);
        mTabList.setAdapter(mTabListAdapter);
        mTabList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (mTabListAdapter.getSelPos()!=position) {
                    mTabListAdapter.setSelPos(position);
                    mTabListAdapter.notifyDataSetChanged();
                    UpdateSettingListData();
                }
            }
        });

        UpdateSettingListData();
    }

    public void UpdateSettingListData(){
        switch (mTabListAdapter.getSelPos()){
            case 0x00:
                mCurDataArray=mCanData.mAirSetData;
                break;
            case 0x01:
                mCurDataArray=mCanData.mLightLock;
                break;
            case 0x02:
                mCurDataArray=mCanData.mRemote;
                break;
            case 0x03:
                mCurDataArray=mCanData.mParking;
                break;
            case 0x04:
                mCurDataArray=mCanData.mComfortable;
                break;
        }
        if(mCurDataArray==null){
            return;
        }
        List<SettingItem> list1 = new ArrayList<SettingItem>();
        for (int i = 0; i < mCurDataArray.length; i++) {
            if (mCurDataArray[i][mCanData.Display]==0x01) {
                SettingItem aItem = new SettingItem(
                        mCurDataArray[i][mCanData.StringID],
                        mCurDataArray[i][mCanData.Id]);
                list1.add(aItem);
            }
        }
        mSettingAdapter=new GMSettingAdapt(list1,mInflater);
        mSettingAdapter.setOnSetTextListener(this);
        mSettingList.setAdapter(mSettingAdapter);
        mSettingList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                onCreateDialog(mSettingAdapter.getItem(position).index);
            }
        });
    }

    @Override
    public void Refresh(int type, int canID) {
        if (type==mCanData.CanSetUIType1 || type==mCanData.CanSetUIType2){
            mSettingAdapter.notifyDataSetChanged();
        }else if (type==mCanData.CanDriveInfo){
            UpdateSettingListData();
        }
    }

    @Override
    public void OnSetTextListen(GMSettingAdapt.AdapterViewHolder v, int indexId) {
        if (indexId >= 0 && indexId < mCurDataArray.length) {
            v.mTitle.setText(mCurDataArray[indexId][mCanData.StringID]);
            try {
                if (mCurDataArray[indexId][mCanData.DialogType] == 0 ||mCurDataArray[indexId][mCanData.DialogType] == 2 ) {
                    v.mValue.setVisibility(View.VISIBLE);
                    v.mValue.setText(mCurDataArray[indexId][mCanData.Total + 1
                                    + mCurDataArray[indexId][mCanData.CurSel]]);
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
        if (id < 0 || id >= mCurDataArray.length) {
            return null;
        }

        //mCurDataIndex = id;
        switch (mCurDataArray[id][mCanData.DialogType]) {
            case 0: {
                AlertDialog.Builder builder = new AlertDialog.Builder(mActivity,AlertDialog.THEME_HOLO_DARK);
                builder.setIcon(android.R.drawable.ic_dialog_info);
                builder.setTitle(mCurDataArray[id][mCanData.StringID]);
                final String[] strings = new String[mCurDataArray[id][mCanData.Total]];
                for (int i = 0; i < mCurDataArray[id][mCanData.Total]; i++) {
                    strings[i] = getResources().getString(
                            mCurDataArray[id][mCanData.Total + 1 + i]);
                }

                builder.setSingleChoiceItems(strings,
                        mCurDataArray[id][mCanData.CurSel],
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                if (mActivity.getCanService() != null) {
                                    byte[] data=null;
                                    if (mCurDataArray==mCanData.mParking && id==mCanData.RadarSwitch){
                                        data = new byte[3];
                                        data[0] = (byte) mCurDataArray[id][mCanData.DataType];
                                        data[1] = 0x01;
                                        data[2] = (byte) which;
                                    }else if (mCurDataArray==mCanData.mComfortable && id==mCanData.ChimelVolume){
                                        data = new byte[3];
                                        data[0] = (byte) mCurDataArray[id][mCanData.DataType];
                                        data[1] = 0x01;
                                        if (which==0x00){
                                            data[2] =0x03;
                                        }else if (which==0x01){
                                            data[2] =0x06;
                                        }else if (which==0x02){
                                            data[2] =0x0C;
                                        }
                                    }else if (mCurDataArray==mCanData.mComfortable && id==mCanData.item_language){
                                        data = new byte[3];
                                        data[0] = (byte) mCurDataArray[id][mCanData.DataType];
                                        data[1] = 0x01;
                                        data[2] = (byte) which;
                                    }else{
                                        data = new byte[4];
                                        data[0] = (byte) mCurDataArray[id][mCanData.DataType];
                                        data[1] = 0x02;
                                        data[2] = (byte) mCurDataArray[id][mCanData.Param];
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
                AlertDialog.Builder builder = new AlertDialog.Builder(getActivity(),AlertDialog.THEME_HOLO_DARK);
                builder.setIcon(android.R.drawable.ic_dialog_alert);
                builder.setMessage(R.string.Doblo_ResetTip);
                builder.setPositiveButton(R.string.OK,
                        new DialogInterface.OnClickListener() {

                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                // // TODO Auto-generated method stub
                                if (mActivity.getCanService() != null) {
                                    byte[] data=new byte[4];
                                    data[0]=(byte) mCurDataArray[id][mCanData.DataType];
                                    data[1]=0x02;
                                    data[2]=(byte) mCurDataArray[id][mCanData.Param];
                                    data[3]=0x01;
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
            case 0x02: {//Left_right_temp_sync
                AlertDialog.Builder builder = new AlertDialog.Builder(getActivity(),AlertDialog.THEME_HOLO_DARK);
                builder.setIcon(android.R.drawable.ic_dialog_info);
                builder.setMessage(R.string.camera_switch);
                builder.setPositiveButton(R.string.OK,
                        new DialogInterface.OnClickListener() {

                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                // // TODO Auto-generated method stub
                                if (mActivity.getCanService() != null) {
                                    byte[] data=new byte[4];
                                    data[0]=(byte) mCurDataArray[id][mCanData.DataType];
                                    data[1]=0x02;
                                    data[2]=(byte) mCurDataArray[id][mCanData.Param];
                                    data[3]=0x0D;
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

    public class TabListAdapter extends BaseAdapter{
        private int[][] mData;
        private int mSelPos=0;
        private LayoutInflater mInflater;

        public TabListAdapter(int[][] data, LayoutInflater inflater) {
            mData=data;
            mInflater=inflater;
        }

        public void setSelPos(int mSelPos) {
            this.mSelPos = mSelPos;
        }

        public int getSelPos() {
            return mSelPos;
        }
        @Override
        public int getCount() {
            return mData.length;
        }

        @Override
        public Object getItem(int position) {
            return mData[position];
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView==null){
                convertView=new TextView(mActivity);
            }
            Drawable left = getResources().getDrawable(mData[position][1]);
            ((TextView)convertView).setCompoundDrawablesWithIntrinsicBounds(left,null,null,null);
            ((TextView)convertView).setText(mData[position][0]);
            ((TextView)convertView).setTextSize(25f);
            ((TextView)convertView).setPadding(20,0,0,0);
            ((TextView)convertView).setGravity(Gravity.CENTER_VERTICAL);
            if (mSelPos==position){
                convertView.setBackgroundResource(R.drawable.volkswagengolf_list_s);
            }else{
                convertView.setBackgroundResource(R.drawable.volkswagengolf_list_n);
            }
            return convertView;
        }
    }
}
