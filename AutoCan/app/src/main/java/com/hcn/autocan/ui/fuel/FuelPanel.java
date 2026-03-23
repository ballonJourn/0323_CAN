package com.hcn.autocan.ui.fuel;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.hcn.autocan.R;

import java.util.ArrayList;


/**
 * 每分钟油耗条形图
 */
public class FuelPanel extends FrameLayout {

	private LinearLayout diagram;
	private TextView tvTitle;
	private ArrayList<DiagramItem> itemList;

	public FuelPanel(@NonNull Context context) {
		super(context);
		initView();
	}

	public FuelPanel(@NonNull Context context,
			@Nullable AttributeSet attrs) {
		super(context, attrs);
		initView();
	}

	public FuelPanel(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
		super(context, attrs, defStyleAttr);
		initView();
	}

	public FuelPanel(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr,
			int defStyleRes) {
		super(context, attrs, defStyleAttr, defStyleRes);
		initView();
	}


	public void initData(ArrayList<Integer> list){
		if(itemList == null) {
			itemList = new ArrayList<>();
		}else{
			return;
		}
		for(int i=0; i<list.size(); i++){
			DiagramItem item = new DiagramItem(getContext());
			item.setValue(list.get(i)+"");
			item.setTitle(" "+(i+1)+" Min");
			itemList.add(item);
		}
		itemList.forEach(diagramItem -> {
			diagram.addView(diagramItem);
		});
	}

	private void initView(){
		LayoutInflater.from(getContext()).inflate(R.layout.layout_fuel_diagram, this, true);
		diagram = (LinearLayout) findViewById(R.id.diagram_list);
		tvTitle = (TextView) findViewById(R.id.diagram_title);
	}

	public void updateData(int index, String value, int progress){
		if(itemList==null || itemList.get(index)==null){
			return;
		}
		itemList.get(index).setValue(value);
		itemList.get(index).setProgress(progress);
	}

	public void setDiagramTitle(String title){
		if(tvTitle != null){
			tvTitle.setText(title);
		}
	}
}
