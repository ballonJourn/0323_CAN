package com.hcn.autocan.hiworld.gm.setting;
 
import java.util.ArrayList;

import com.hcn.autocan.R;

import android.content.Context; 
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View; 
import android.view.ViewGroup;
import android.widget.BaseAdapter; 
import android.widget.TextView; 

public class SettingItemAdapter extends BaseAdapter{

	private String TAG=MyContants.TAG+"SettingItemAdapter";
	private ArrayList<ISettingItem> ISettingItem=null;
	private Context context;
	private LayoutInflater infater;
	public SettingItemAdapter(Context context,ArrayList<ISettingItem>  list)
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
			view = infater.inflate(R.layout.item_setting_all, null);
			holder = new ViewHolder(view);
			view.setTag(holder);
		} 
		else{
			view = convertView ;
			holder = (ViewHolder) convertView.getTag() ;
		}  
		if (ISettingItem.get(position).getItemTitleRid() == 0) {
			holder.tv_menu.setText(ISettingItem.get(position).getItemTitle());
		}
		else {
			holder.tv_menu.setText(ISettingItem.get(position).getItemTitleRid());
		}
		if(ISettingItem.get(position).getValueVisible()==false) {
			holder.tv_value.setVisibility(View.GONE);
		}
		if (ISettingItem.get(position).getItemType() == MyContants.SETTING_ITEM_TYPE_OTHERS_BIG
				|| ISettingItem.get(position).getItemType() == MyContants.SETTING_ITEM_TYPE_OTHERS_BIG_plus1
				||ISettingItem.get(position).getItemType() == MyContants.SETTING_ITEM_TYPE_OTHERS_BIG_EX) {
			if (ISettingItem.get(position).getItemIndex() == ISettingItem.get(position).getItemIndexMin()) {
				if ((Integer)ISettingItem.get(position).getItemDialogObject()[0][0] != R.string.space) {
					holder.tv_value.setText((Integer)ISettingItem.get(position).getItemDialogObject()[0][0]);
				}
				else {
					int value = ISettingItem.get(position).getItemIndex()*ISettingItem.get(position).getItemShowTextSetup();
					holder.tv_value.setText(value + ISettingItem.get(position).getUnit());
				}
			}
			else {
				int value = ISettingItem.get(position).getItemIndex()*ISettingItem.get(position).getItemShowTextSetup();
				holder.tv_value.setText(value + ISettingItem.get(position).getUnit());
			}
        }else if(ISettingItem.get(position).getItemType() == MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT) {
        	holder.tv_value.setText(ISettingItem.get(position).getShowValue());
        }else if(ISettingItem.get(position).getItemType() == MyContants.SETTING_NO_DIALOG_CALLBACK) {
			//针对不弹窗的自定义处理，适配使用setShowValue()
			holder.tv_value.setText(ISettingItem.get(position).getShowValue());
		}else if(ISettingItem.get(position).getItemType() == MyContants.SETTING_ITEM_TYPE_SINGLE) {
			//只弹对话框类型的 可以改变show value
			holder.tv_value.setText(ISettingItem.get(position).getShowValue());
		}
		else {
			if (ISettingItem.get(position).getItemDialogObject() != null) {
				if (ISettingItem.get(position).getItemStringEx() != null) {
					holder.tv_value.setText(ISettingItem.get(position).getItemStringEx());
				}
				else {
					if ((Integer) ISettingItem.get(position).getItemDialogObject()[0][ISettingItem.get(position).getItemIndex()] == 0) {
						holder.tv_value.setText(R.string.space);
					}
					else {
						holder.tv_value.setText((Integer) ISettingItem.get(position).getItemDialogObject()[0][ISettingItem.get(position).getItemIndex()]);
					}
				}
				
				
            }
			else {
				try {
					holder.tv_value.setText(ISettingItem.get(position).getItemDialogStr()[0][ISettingItem.get(position).getItemIndex()]);
				}catch (ArrayIndexOutOfBoundsException e){
					e.printStackTrace();
				}
			}
			
		}
		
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
