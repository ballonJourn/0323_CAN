package com.hcn.canset;
import com.hcn.autocan.R;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.util.Util;
import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import java.util.ArrayList;

public class TypeInfoAdapter extends BaseAdapter {

    private String TAG= MyContants.TAG+"TypeInfoAdapter";
    private ArrayList<TypeInfoItem> infoItem=null;
    private Context context;
    private LayoutInflater infater;
    public TypeInfoAdapter(Context context,ArrayList<TypeInfoItem>  list)
    {
        infoItem=list;
        this.context=context;
        infater = (LayoutInflater)this.context.getSystemService(this.context.LAYOUT_INFLATER_SERVICE);

    }
    @Override
    public int getCount() {
        // TODO Auto-generated method stub
        return infoItem.size();
    }

    @Override
    public Object getItem(int position) {
        // TODO Auto-generated method stub
        return infoItem.get(position);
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
            view = infater.inflate(R.layout.item_car_type_display, null);
            holder = new ViewHolder(view);
            view.setTag(holder);
        }
        else{
            view = convertView ;
            holder = (ViewHolder) convertView.getTag() ;
        }
        if(infoItem.get(position).getItem_attribute_name()!=null) {
            String name=infoItem.get(position).getItem_name();
            String attribute_name=infoItem.get(position).getItem_attribute_name();
            if("car".equals(name)){
                String id=infoItem.get(position).getItem_attribute_id();
                holder.tv_title.setText(attribute_name+"("+id+")");
                holder.tv_title.setTextSize(22);
            }else {
                holder.tv_title.setText(attribute_name);
            }
        }

//        if(Util.isPort()){
//            holder.tv_title.setTextColor(Color.BLACK);
//        }
        if (position == selectItem) {
            view.setBackgroundColor(context.getResources().getColor(R.color.cartype_click_color));
        }
        else {
            view.setBackgroundColor(Color.TRANSPARENT);
        }
        return view;
    }
    class ViewHolder {
        TextView tv_title;
        public ViewHolder(View view) {
            this.tv_title = (TextView) view.findViewById(R.id.tv_set_title);
        }
    }

    public  void setSelectItem(int selectItem) {
        this.selectItem = selectItem;
    }
    private int  selectItem=-1;
}
