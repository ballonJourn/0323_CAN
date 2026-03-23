package com.hcn.autocan.raise.baic;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.TextView;

import com.hcn.autocan.hiworld.baic.CanbusData_Baic;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

/**
 * Created by xieyuguang
 * Date: 2019/9/3
 * Description:
 */
public class BaicEC5PowerFragment extends BaseFragment {

    CanbusData_Baic mCanbusData = null;
    ListView powerList = null;
    BaseAdapter adapter = null;

    @Override
    protected int setLayoutResouceId() {
        return R.layout.baic_ec5_power_frag;
    }

    @Override
    protected void initView() {
        if(mActivity.getCanService() != null){
            mCanbusData = (CanbusData_Baic) mActivity.getCanService().getBaseDecorder().getCanbusData();
        }
        powerList = findViewById(R.id.power_list);
        adapter = new BaseAdapter() {
            @Override
            public int getCount() {
                return mCanbusData.power.size();
            }

            @Override
            public Object getItem(int position) {
                return mCanbusData.power.get(position);
            }

            @Override
            public long getItemId(int position) {
                return position;
            }

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                LayoutInflater inflater = mActivity.getLayoutInflater();
                View view;
                if (convertView==null) {
                    //因为getView()返回的对象，adapter会自动赋给ListView
                    view = inflater.inflate(R.layout.item_info_list, null);
                }else{
                    view=convertView;
                }
                TextView tv1 = (TextView) view.findViewById(R.id.tv_set_title);
                tv1.setText(mCanbusData.power.get(position).getTitle());
                TextView tv2 = (TextView) view.findViewById(R.id.tv_show_value);
                tv2.setText(mCanbusData.power.get(position).getValue());
                return view;
            }
        };
        powerList.setAdapter(adapter);
    }

    @Override
    protected void initData(Bundle arguments) {

    }

    @Override
    public void Refresh(int type, int canID) {
        if(type == CanBaseData.CanSetUIType2){
            if(mCanbusData.power == null || mCanbusData.power.size() == 0 ){
                return;
            }
            adapter.notifyDataSetChanged();
        }
    }

}
