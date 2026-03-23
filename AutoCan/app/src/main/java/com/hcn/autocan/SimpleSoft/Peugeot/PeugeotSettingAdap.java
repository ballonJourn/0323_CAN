package com.hcn.autocan.SimpleSoft.Peugeot;

import java.util.List;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.util.SettingItem;



public class PeugeotSettingAdap extends BaseAdapter{
	
	private static final String TAG = "Doblo";
	private LayoutInflater mInflater;
	private List<SettingItem> mItems;
	public PeugeotSettingAdap(List<SettingItem> list,LayoutInflater inflater) {
		mInflater = inflater;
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
	
	public void initView(SettingHoldEx settingHold, SettingItem settingItem, int pos){
		settingHold.button.setOnClickListener(new CarSettingOnClickListener(settingItem.index));
		
	}
	private OnBtnClickListener mGroupCtrlClickListener = null;
	public void setBtnClickListen(OnBtnClickListener listener)
	{
		mGroupCtrlClickListener = listener;
	}
	public interface OnBtnClickListener{
		void OnBtnClickListen(int id);
	}
	class CarSettingOnClickListener implements View.OnClickListener{
		private int sethold;
		public CarSettingOnClickListener(int Hold)
		{
			sethold = Hold;
		}
		@Override
		public void onClick(View v) {
			
			mGroupCtrlClickListener.OnBtnClickListen(sethold);
			
			//// TODO Auto-generated method stub
			
		}
	}

	@Override
	public View getView(int position, View convertView, ViewGroup parent) {
		//// TODO Auto-generated method stub
		SettingHoldEx settingHold = null;
		if (convertView == null) 
		{
			convertView = mInflater.inflate(R.layout.doblo15_set_listitem, parent, false);	
			Button info = (Button) convertView.findViewById(R.id.doblo15_set_item_btn);
			TextView state = (TextView) convertView.findViewById(R.id.doblo15_set_item_text);
            
			settingHold = new SettingHoldEx(state, info);
			convertView.setTag(settingHold);
		} 
		else 
		{
			settingHold = (SettingHoldEx)convertView.getTag();
		}
		SettingItem settingItem  = mItems.get(position);

		initView(settingHold, settingItem, position);
		mOnSetTextListener.OnSetTextListen(settingHold, settingItem.index);
		return convertView;
	}
	
	public static class SettingHoldEx
	{
		public TextView textView;
		public Button button;
		SettingHoldEx(TextView txt, Button btn)
		{
			textView = txt;
			button = btn;
		}	
	}
	
	public interface OnBtnCListener
	{
		void onGroupCtrlListen(int pos);	
	}
	private OnSetTextListener mOnSetTextListener = null;
	public interface OnSetTextListener
	{
		void OnSetTextListen(SettingHoldEx v,int indexId);
	}
	public void setOnSetTextListener(OnSetTextListener listener){
		mOnSetTextListener = listener;
	}

}
