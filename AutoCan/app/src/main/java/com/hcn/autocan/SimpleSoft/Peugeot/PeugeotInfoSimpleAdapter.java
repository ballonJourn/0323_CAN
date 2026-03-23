package com.hcn.autocan.SimpleSoft.Peugeot;

import java.util.List;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.util.SettingItem;

public class PeugeotInfoSimpleAdapter extends BaseAdapter{
    private List<SettingItem> mList ;
    private LayoutInflater mInflater;
    public PeugeotInfoSimpleAdapter(List<SettingItem> nlisItems){
    	mList = nlisItems;
    	mInflater = (LayoutInflater)CanApp.GetInstance().getApplicationContext().getSystemService(CanApp.GetInstance().getApplicationContext().LAYOUT_INFLATER_SERVICE);
    }
	@Override
	public int getCount() {
		// TODO Auto-generated method stub
		return mList.size();
	}

	@Override
	public Object getItem(int position) {
		// TODO Auto-generated method stub
		return mList.get(position);
	}

	@Override
	public long getItemId(int position) {
		// TODO Auto-generated method stub
		return position;
	}
	@Override
	public boolean isEnabled(int position) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public View getView(int position, View convertView, ViewGroup parent) {
		// TODO Auto-generated method stub
		SettingView settingHold = null;
		if (convertView == null) 
		{
			convertView = mInflater.inflate(R.layout.peugeot_list_item, parent, false);	
			TextView name = (TextView) convertView.findViewById(R.id.textname);
			TextView value = (TextView) convertView.findViewById(R.id.textvalue);
            
			settingHold = new SettingView(name, value);
			convertView.setTag(settingHold);
		} 
		else 
		{
			settingHold = (SettingView)convertView.getTag();
		}
		SettingItem settingItem  = mList.get(position);
		
		mSetTextInterface.onSetTextListen(settingHold, settingItem.index);
		return convertView;
	}
	
	
	public class SettingView {
		
		public TextView textname;
		public TextView textValue;
	
		
		public SettingView(TextView name,TextView value) {
			textname = name;
			textValue = value;
			// TODO Auto-generated constructor stub
		}


	}
	private onSetTextInterface mSetTextInterface = null;
	public interface onSetTextInterface{
		public void onSetTextListen(SettingView views,int id);
	}
	public void setSetTextInterface(onSetTextInterface setTextInterface){
		mSetTextInterface = setTextInterface;
	}
}
