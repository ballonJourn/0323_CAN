package com.hcn.autocan.hiworld.gm.setting;
 
import java.util.ArrayList;

import com.hcn.autocan.R;

import android.content.Context; 
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View; 
import android.view.ViewGroup;
import android.widget.BaseAdapter; 
import android.widget.TextView; 

public class MenuAdapter extends BaseAdapter{

	private String TAG=MyContants.TAG+"menuAdapter";
	private ArrayList<IMenuItem> menuItemList=null;
	private Context context;
	private LayoutInflater infater;
	public MenuAdapter(Context context,ArrayList<IMenuItem>  list)
	{
		menuItemList=list;
		this.context=context;
		infater = (LayoutInflater)this.context.getSystemService(this.context.LAYOUT_INFLATER_SERVICE);

	}
	@Override
	public int getCount() {
		// TODO Auto-generated method stub
		return menuItemList.size();
	}

	@Override
	public Object getItem(int position) {
		// TODO Auto-generated method stub
		return menuItemList.get(position);
	}

	@Override
	public long getItemId(int position) {
		// TODO Auto-generated method stub
		return position;
	}

	@Override
	public View getView(int position, View convertView, ViewGroup parent) {
		// TODO Auto-generated method stub
	//	Log.i(TAG, "position "+position);
		View view = null;
		ViewHolder holder = null;
		if (convertView == null || convertView.getTag() == null) {
			view = infater.inflate(R.layout.item_menu, null);
			holder = new ViewHolder(view);
			view.setTag(holder);
		} 
		else{
			view = convertView ;
			holder = (ViewHolder) convertView.getTag() ;
		} 
		
		try {
			holder.tv_menu.setText(menuItemList.get(position).getMenuTitle());
		} catch (Exception e) {
			Log.i(TAG, "hodler err");
		}
	
		if (position == selectItem) {   
			view.setBackgroundColor(Color.BLUE);   
        }else {
        	view.setBackgroundColor(Color.TRANSPARENT);   
        }
		return view;
	}
	class ViewHolder {
		TextView tv_menu; 
		public ViewHolder(View view) {
			this.tv_menu = (TextView) view.findViewById(R.id.tv_menu); 
		}
	}
	
	   public  void setSelectItem(int selectItem) {   
	        this.selectItem = selectItem;   
	   }   
	   private int  selectItem=-1;  
}
