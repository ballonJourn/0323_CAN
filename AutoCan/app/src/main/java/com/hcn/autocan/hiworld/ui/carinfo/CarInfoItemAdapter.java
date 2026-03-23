package com.hcn.autocan.hiworld.ui.carinfo;
 
import java.util.ArrayList;

import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.R;

import android.content.Context; 
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View; 
import android.view.ViewGroup;
import android.widget.BaseAdapter; 
import android.widget.TextView; 

public class CarInfoItemAdapter extends BaseAdapter{

	private String TAG=MyContants.TAG+"CarInfoItemAdapter";
	private ArrayList<ICarInfoItem> ISettingItem=null;
	private Context context;
	private LayoutInflater infater;
	public CarInfoItemAdapter(Context context,ArrayList<ICarInfoItem>  list)
	{
		ISettingItem=list;
		this.context=context;
		infater = (LayoutInflater)this.context.getSystemService(this.context.LAYOUT_INFLATER_SERVICE);

	}
	@Override
	public int getCount() {
		// TODO Auto-generated method stub
		return ISettingItem.size();
	}

	@Override
	public Object getItem(int position) {
		// TODO Auto-generated method stub
		return ISettingItem.get(position);
	}

	@Override
	public long getItemId(int position) {
		// TODO Auto-generated method stub
		return position;
	}

	@Override
	public View getView(int position, View convertView, ViewGroup parent) {
		// TODO Auto-generated method stub
	 
		View view = null;
		ViewHolder holder = null;
		if (convertView == null || convertView.getTag() == null) {
			view = infater.inflate(R.layout.item_setting_carinfo, null);
			holder = new ViewHolder(view);
			view.setTag(holder);
		} 
		else{
			view = convertView ;
			holder = (ViewHolder) convertView.getTag() ;
		}  
	
			holder.tv_menu.setText(ISettingItem.get(position).getTitle());
			holder.tv_value.setText(ISettingItem.get(position).getValue());
		 
		if (position == selectItem) {   
			view.setBackgroundColor(Color.BLUE);   
        }    
        else {   
        	view.setBackgroundColor(Color.TRANSPARENT);   
        }
		return view;
	}
	class ViewHolder {
		TextView tv_menu; 
		TextView tv_value;
		public ViewHolder(View view) {
			this.tv_menu = (TextView) view.findViewById(R.id.tv_set_title); 
			this.tv_value = (TextView) view.findViewById(R.id.tv_show_value); 
		}
	}
	
	   public  void setSelectItem(int selectItem) {   
	        this.selectItem = selectItem;   
	   }   
	   private int  selectItem=-1;  
}
