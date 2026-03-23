package com.hcn.autocan.hiworld.VWGolfMQB;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.SimpleAdapter;
import android.widget.TabHost;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class VWGolfInfoFragment_Hiwold extends BaseFragment {
	View mDrrvingDataView = null;
	CanbusData_VWGolfMQB_Hiwold mCanbusData=null;
	private ListView listSelfstarting = null;
	private ListView listSelfrefueling = null;
	private ListView listLongrive = null;
	private ListView listViewWarnInfo = null;
	private ListView listViewReport = null;
	private ListView listconsumers = null;
	SimpleAdapter adapterSelfstarting = null;
	SimpleAdapter adapterSelfrefueling = null;
	SimpleAdapter adapterLongrive = null;
	ArrayAdapter<String> adapterconsumers = null;
	ArrayAdapter<String> adapterWarnInfo = null;
	ArrayAdapter<String> adapterReportInfo = null;

	// private TextView textViewReportInfoTextView = null;
	private TextView textViewUnitTextView = null;
	private TextView textViewValueTextView = null;
	private TextView textViewValueTextView1 = null;
	private TextView textViewValueTextView2 = null;
	private ProgressBar progressBarShushiBar = null;

	List<String> listWarnInfoData = new ArrayList<String>();
	List<String> listReportInfoData = new ArrayList<String>();
	List<String> listconsumersData = new ArrayList<String>();
	List<Map<String, Object>> listSelfstartingData = new ArrayList<Map<String, Object>>();
	List<Map<String, Object>> listSelfrefuelingData = new ArrayList<Map<String, Object>>();
	List<Map<String, Object>> listLongriveData = new ArrayList<Map<String, Object>>();

	View mlayoutVehicleInfo = null;
	TextView TextVehicleIdentificationCode = null;
	TextView TextCheckTheConditionNumberOfDays = null;
	TextView TextCheckTheVehicleMileage = null;
	TextView TextReplacingOilMaintenanceDay = null;
	TextView TextReplacementOfOilMaintenanceMileage = null;
	TextView Selfrefueling = null;
	
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.golftap;
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		if (mActivity.getCanService()!=null) {
			mCanbusData=(CanbusData_VWGolfMQB_Hiwold) mActivity.getCanService().getBaseDecorder().getCanbusData();
		}
		RefreshAll();
		
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		TabHost tabHost = findViewById(R.id.myTabHost);
		tabHost.setup();
		tabHost.addTab(tabHost.newTabSpec("tab1")
				.setIndicator(getString(R.string.DrivingataStr))
				.setContent(R.id.DrvingInfo));
		tabHost.addTab(tabHost.newTabSpec("tab2")
				.setIndicator(getString(R.string.CovenienceConsum))
				.setContent(R.id.dianqi));
		tabHost.addTab(tabHost.newTabSpec("tab3")
				.setIndicator(getString(R.string.StartStopinfo))
				.setContent(R.id.wranInfo));
		tabHost.addTab(tabHost.newTabSpec("tab4")
				.setIndicator(getString(R.string.ReportInfo))
				.setContent(R.id.ReportInfo));
		tabHost.addTab(tabHost.newTabSpec("tab5")
				.setIndicator(getString(R.string.golf_Maintenance_info))
				.setContent(R.id.volkswagenGolfVehicleInfo));

		listSelfstarting = findViewById(R.id.listSelfstarting);
		listSelfrefueling = findViewById(R.id.listSelfrefueling);
		Selfrefueling = findViewById(R.id.Selfrefueling);
		//西班牙语适配
		Locale currentLocale = getResources().getConfiguration().locale;
		String language = currentLocale.getLanguage();
		if (language.equals("es")) {
			Selfrefueling.setTextSize(25);
		}
		listLongrive = findViewById(R.id.listLongrive);
		adapterSelfstarting = new SimpleAdapter(getActivity(),
				getDataSelfstarting(), R.layout.golfstateadapter, new String[] {
						"name", "value" }, new int[] { R.id.textViewName,
						R.id.textViewValue });
		listSelfstarting.setAdapter(adapterSelfstarting);
		adapterSelfrefueling = new SimpleAdapter(getActivity(),
				getDataSelfrefueling(), R.layout.golfstateadapter,
				new String[] { "name", "value" }, new int[] {
						R.id.textViewName, R.id.textViewValue });
		listSelfrefueling.setAdapter(adapterSelfrefueling);
		adapterLongrive = new SimpleAdapter(getActivity(), getDataLongrive(),
				R.layout.golfstateadapter, new String[] { "name", "value" },
				new int[] { R.id.textViewName, R.id.textViewValue });
		listLongrive.setAdapter(adapterLongrive);

		listViewWarnInfo = findViewById(R.id.listwarninfo);
		adapterWarnInfo = new ArrayAdapter<String>(getActivity(),
				android.R.layout.simple_expandable_list_item_1,
				getWarnIfoData());
		listViewWarnInfo.setAdapter(adapterWarnInfo);

		listViewReport = findViewById(R.id.listReport);
		adapterReportInfo = new ArrayAdapter<String>(getActivity(),
				android.R.layout.simple_expandable_list_item_1,
				getReportIfoData());
		listViewReport.setAdapter(adapterReportInfo);

		progressBarShushiBar = findViewById(R.id.progressBarshushi);
		if (progressBarShushiBar != null) {
			progressBarShushiBar.setMax(100);
			progressBarShushiBar.setProgress(0);
		}

		textViewUnitTextView = findViewById(R.id.textviewUnit);
		textViewValueTextView = findViewById(R.id.textviewvalue);
		textViewValueTextView1 = findViewById(R.id.textviewvalue1);
		textViewValueTextView2 = findViewById(R.id.textviewvalue2);
		listconsumers = findViewById(R.id.listconsumers);
		adapterconsumers = new ArrayAdapter<String>(getActivity(),
				android.R.layout.simple_expandable_list_item_1,
				getConsumersData());
		listconsumers.setAdapter(adapterconsumers);
		
		mlayoutVehicleInfo = findViewById(R.id.volkswagenGolfVehicleInfo);
		TextVehicleIdentificationCode = (TextView) mlayoutVehicleInfo.findViewById(R.id.TextVehicleIdentificationCode);
		TextCheckTheConditionNumberOfDays = (TextView) mlayoutVehicleInfo.findViewById(R.id.TextCheckTheConditionNumberOfDays);
		TextCheckTheVehicleMileage = (TextView) mlayoutVehicleInfo.findViewById(R.id.TextCheckTheVehicleMileage);
		TextReplacingOilMaintenanceDay = (TextView) mlayoutVehicleInfo.findViewById(R.id.TextReplacingOilMaintenanceDay);
		TextReplacementOfOilMaintenanceMileage = (TextView) mlayoutVehicleInfo.findViewById(R.id.TextReplacementOfOilMaintenanceMileage);
	}

	private void updateVehicleInfo(){
		if(TextVehicleIdentificationCode != null)
      	{
      		if (mCanbusData.m_CarNoInfo != null) {
      			TextVehicleIdentificationCode.setText(mCanbusData.m_CarNoInfo);
  			}
      		
      	}
      	CharSequence string = new String();
      	if (TextCheckTheConditionNumberOfDays != null) {
      		if (mCanbusData.m_VolInspecTionDaysUnit == 0) {
      			TextCheckTheConditionNumberOfDays.setText("--");
  			}
      		else if (mCanbusData.m_VolInspecTionDaysUnit == 1){
      			string = getString(R.string.Distancecheckthenumberofdays) + String.valueOf(mCanbusData.m_VolInspecTionDays);
      			TextCheckTheConditionNumberOfDays.setText(string);
  			}
      		else if (mCanbusData.m_VolInspecTionDaysUnit == 2){

      			string = getString(R.string.Checkthedaysoverdue) + String.valueOf(mCanbusData.m_VolInspecTionDays);
      			TextCheckTheConditionNumberOfDays.setText(string);
      		}
      		
  		}
      	
  		if (TextCheckTheVehicleMileage != null) {
  			if (mCanbusData.m_VolInspecTionDisUnit == 0) {
  				TextCheckTheVehicleMileage.setText("--");
  			}
      		else if (mCanbusData.m_VolInspecTionDisUnit == 1){
      			if (mCanbusData.m_VolDisUnit == 0) {
      				TextCheckTheVehicleMileage.setText(getString(R.string.Distancecheckmileage) + String.valueOf(mCanbusData.m_VolInspecDistance)+ getString(R.string.km));
  				}
      			else if (mCanbusData.m_VolDisUnit == 1){
      				TextCheckTheVehicleMileage.setText(getString(R.string.Distancecheckmileage) + String.valueOf(mCanbusData.m_VolInspecDistance)+ getString(R.string.mile));
  				}
      			
  			}
      		else if (mCanbusData.m_VolInspecTionDisUnit == 2){
      			if (mCanbusData.m_VolDisUnit == 0) {
      				TextCheckTheVehicleMileage.setText(getString(R.string.Checkexpirationmileage) + String.valueOf(mCanbusData.m_VolInspecDistance)+ getString(R.string.km));
  				}
      			else if (mCanbusData.m_VolDisUnit == 1){
      				TextCheckTheVehicleMileage.setText(getString(R.string.Checkexpirationmileage) + String.valueOf(mCanbusData.m_VolInspecDistance)+ getString(R.string.mile));
  				}
  			}
  		}
  		
  		if (TextReplacingOilMaintenanceDay != null) {
      		if (mCanbusData.m_ChangeSerDayUnit == 0) {
      			TextReplacingOilMaintenanceDay.setText("--");
  			}
      		else if (mCanbusData.m_ChangeSerDayUnit == 1){
      			TextReplacingOilMaintenanceDay.setText(getString(R.string.Distancechangeofmaintenancedays) + String.valueOf(mCanbusData.m_ChangeSerDay));
  			}
      		else if (mCanbusData.m_ChangeSerDayUnit == 2){
      			TextReplacingOilMaintenanceDay.setText(getString(R.string.Replacethemaintenancedaysoverdue) + String.valueOf(mCanbusData.m_ChangeSerDay));
  			}
      		
  		}

  		if (TextReplacementOfOilMaintenanceMileage != null) {
  			if (mCanbusData.m_ChangeSerDisUnit == 0) {
  				TextReplacementOfOilMaintenanceMileage.setText("--");
  			}
      		else if (mCanbusData.m_ChangeSerDisUnit == 1){
      			if (mCanbusData.m_VolDisUnit == 0) {
      				TextReplacementOfOilMaintenanceMileage.setText(getString(R.string.Distancereplacementmaintenancemileage) + String.valueOf(mCanbusData.m_ChangeSerDis)+ getString(R.string.km));
  				}
      			else if (mCanbusData.m_VolDisUnit == 1){
      				TextReplacementOfOilMaintenanceMileage.setText(getString(R.string.Distancereplacementmaintenancemileage) + String.valueOf(mCanbusData.m_ChangeSerDis)+ getString(R.string.mile));
  				}
      			
  			}
      		else if (mCanbusData.m_ChangeSerDisUnit == 2){
      			if (mCanbusData.m_VolDisUnit == 0) {
      				TextReplacementOfOilMaintenanceMileage.setText(getString(R.string.Replacementmaintenancedaterange) + String.valueOf(mCanbusData.m_ChangeSerDis)+ getString(R.string.km));
  				}
      			else if (mCanbusData.m_VolDisUnit == 1){
      				TextReplacementOfOilMaintenanceMileage.setText(getString(R.string.Replacementmaintenancedaterange) + String.valueOf(mCanbusData.m_ChangeSerDis)+ getString(R.string.mile));
  				}
  			}
  		}
	}
	
	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if (!hidden) {
			RefreshAll();
		}
	}

	private List<String> getConsumersData() {
		return listconsumersData;
	}

	private List<String> getWarnIfoData() {

		return listWarnInfoData;
	}

	private List<String> getReportIfoData() {
		return listReportInfoData;
	}

	private void setConsumersTextViewText() {
		textViewUnitTextView.setText(mCanbusData.m_ConvConsumerUnit);	
		if (textViewValueTextView != null) {
			textViewValueTextView.setText("0");
		}
		if (textViewValueTextView1 != null) {
			if (mCanbusData.m_ConvConsumerValue.equals("1/4")) {
				textViewValueTextView1.setText("1/8");
			}else if (mCanbusData.m_ConvConsumerValue.equals("3/8")) {
				textViewValueTextView1.setText("3/16");
			}else if (mCanbusData.m_ConvConsumerValue.equals("1/2")) {
				textViewValueTextView1.setText("1/4");
			}else if (mCanbusData.m_ConvConsumerValue.equals("1")) {
				textViewValueTextView1.setText("1/2");
			}else if (mCanbusData.m_ConvConsumerValue.equals("3/2")) {
				textViewValueTextView1.setText("3/4");
			}else if (mCanbusData.m_ConvConsumerValue.equals("2")) {
				textViewValueTextView1.setText("1");
			}
		}

		if (textViewValueTextView2 != null) {
			textViewValueTextView2.setText(mCanbusData.m_ConvConsumerValue);
		}
		
		
		progressBarShushiBar.setMax(100);
		progressBarShushiBar.setProgress(mCanbusData.m_ConvConsumer);
	}

	void RefreshReportInfoData() {
		if (listReportInfoData != null) {
			listReportInfoData.clear();
		}
		for (int i = 0; i < mCanbusData.m_TotalWariings; i++) {
			listReportInfoData.add(findReportString_Hiworld(mCanbusData.m_Wariings[i]));
		}

		adapterReportInfo.notifyDataSetInvalidated();

	}

	void RefreshStarStopInfoData() {
		if (listWarnInfoData != null) {
			listWarnInfoData.clear();
		}

		if (mCanbusData.m_TotalTips == 1) {
			listWarnInfoData.add(getString(findStartstopId_Hiwold(mCanbusData.m_Tip1)));
		} else if (mCanbusData.m_TotalTips == 2) {
			listWarnInfoData.add(getString(findStartstopId_Hiwold(mCanbusData.m_Tip1)));
			listWarnInfoData.add(getString(findStartstopId_Hiwold(mCanbusData.m_Tip2)));
		} else if (mCanbusData.m_TotalTips == 3) {
			listWarnInfoData.add(getString(findStartstopId_Hiwold(mCanbusData.m_Tip1)));
			listWarnInfoData.add(getString(findStartstopId_Hiwold(mCanbusData.m_Tip2)));
			listWarnInfoData.add(getString(findStartstopId_Hiwold(mCanbusData.m_Tip3)));
		} else if (mCanbusData.m_TotalTips == 4) {
			listWarnInfoData.add(getString(findStartstopId_Hiwold(mCanbusData.m_Tip1)));
			listWarnInfoData.add(getString(findStartstopId_Hiwold(mCanbusData.m_Tip2)));
			listWarnInfoData.add(getString(findStartstopId_Hiwold(mCanbusData.m_Tip3)));
			listWarnInfoData.add(getString(findStartstopId_Hiwold(mCanbusData.m_Tip4)));
		} else if (mCanbusData.m_TotalTips == 5) {
			listWarnInfoData.add(getString(findStartstopId_Hiwold(mCanbusData.m_Tip1)));
			listWarnInfoData.add(getString(findStartstopId_Hiwold(mCanbusData.m_Tip2)));
			listWarnInfoData.add(getString(findStartstopId_Hiwold(mCanbusData.m_Tip3)));
			listWarnInfoData.add(getString(findStartstopId_Hiwold(mCanbusData.m_Tip4)));
			listWarnInfoData.add(getString(findStartstopId_Hiwold(mCanbusData.m_Tip5)));

		} else if (mCanbusData.m_TotalTips == 6) {
			listWarnInfoData.add(getString(findStartstopId_Hiwold(mCanbusData.m_Tip1)));
			listWarnInfoData.add(getString(findStartstopId_Hiwold(mCanbusData.m_Tip2)));
			listWarnInfoData.add(getString(findStartstopId_Hiwold(mCanbusData.m_Tip3)));
			listWarnInfoData.add(getString(findStartstopId_Hiwold(mCanbusData.m_Tip4)));
			listWarnInfoData.add(getString(findStartstopId_Hiwold(mCanbusData.m_Tip5)));
			listWarnInfoData.add(getString(findStartstopId_Hiwold(mCanbusData.m_Tip6)));
		}else if (mCanbusData.m_TotalTips == 7) {
			listWarnInfoData.add(getString(findStartstopId_Hiwold(mCanbusData.m_Tip1)));
			listWarnInfoData.add(getString(findStartstopId_Hiwold(mCanbusData.m_Tip2)));
			listWarnInfoData.add(getString(findStartstopId_Hiwold(mCanbusData.m_Tip3)));
			listWarnInfoData.add(getString(findStartstopId_Hiwold(mCanbusData.m_Tip4)));
			listWarnInfoData.add(getString(findStartstopId_Hiwold(mCanbusData.m_Tip5)));
			listWarnInfoData.add(getString(findStartstopId_Hiwold(mCanbusData.m_Tip6)));
			listWarnInfoData.add(getString(findStartstopId_Hiwold(mCanbusData.m_Start_Stop)));
		}  
		adapterWarnInfo.notifyDataSetInvalidated();

	}

	void RefreshConsumersInfoData() {
		if (listconsumersData != null) {
			listconsumersData.clear();
		}

		if (mCanbusData.m_TotalInfo == 1) {
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo1)));
		} else if (mCanbusData.m_TotalInfo == 2) {
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo1)));
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo2)));
		} else if (mCanbusData.m_TotalInfo == 3) {
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo1)));
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo2)));
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo3)));
		} else if (mCanbusData.m_TotalInfo == 4) {
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo1)));
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo2)));
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo3)));
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo4)));
		} else if (mCanbusData.m_TotalInfo == 5) {
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo1)));
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo2)));
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo3)));
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo4)));
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo5)));
		} else if (mCanbusData.m_TotalInfo == 6) {
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo1)));
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo2)));
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo3)));
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo4)));
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo5)));
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo6)));
		} else if (mCanbusData.m_TotalInfo == 7) {
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo1)));
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo2)));
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo3)));
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo4)));
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo5)));
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo6)));
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo7)));
		}
		adapterconsumers.notifyDataSetInvalidated();
		setConsumersTextViewText();
	}

	int findConsumersId(int index) {
		return (R.string.GolfAirCondition + index - 1);
	}

	int findStartstopId(int index) {
		int id = 0;
		if (index >= 0x30 && index <= 0x38) {// by bli
			id = R.string.GolfstartStop00 + index;
		} else {
			id = R.string.GolfstartStop00 + index;
		}
		return id;
	}
	
	int findStartstopId_Hiwold(int index) {
		int id = 0;
		if (index >= 1 && index <= 0x15) {
			id = R.string.GolfstartStopHiwold00 + index;
			 
		}
		else if (index >= 0x20 && index <= 0x35) {
			id = R.string.GolfstartStopHiwold20 + index - 0x20;
		}
		else if (index >= 0xE0 && index <= 0xE9) {
			id = R.string.GolfstartStopHiwoldE0 + index - 0xE0;
		}
		else {
			id = R.string.space;
		}
		return id;
	}
	
	String findReportString_Hiworld(int index) {
		int Rid = 0;
		Rid = R.string.GolfReportHiwold01 + index - 1;
		if (index == 0) {
			return " ";
		}
		if (Rid == 0) {
			return " ";
		}
		return getString(Rid);
	}
	

	String findReportString(int index) {
		int Rid = 0;
		if (index == 0) {
			Rid = R.string.GolfReport00;
		} else if (index == 1) {
			Rid = R.string.GolfReport01;
		} else if (index == 0x22) {
			Rid = R.string.GolfReport34;
		} else if (index == 0x94) {
			Rid = R.string.GolfReport148;
		} else if (index == 0x9a) {
			Rid = R.string.GolfReport154;
		}
		if (Rid == 0) {
			return " ";
		}
		return getString(Rid);
	}

	private List<Map<String, Object>> getDataSelfstarting() {

		Map<String, Object> map = new HashMap<String, Object>();// //

		map.put("name", getString(R.string.AverSpeed));
		map.put("value", "--");
		listSelfstartingData.add(map);

		map = new HashMap<String, Object>();// //
		map.put("name", getString(R.string.Distance));
		map.put("value", "--");
		listSelfstartingData.add(map);

		map = new HashMap<String, Object>();// //
		map.put("name", getString(R.string.TravelTime));
		map.put("value", "--");
		listSelfstartingData.add(map);

		map = new HashMap<String, Object>();// //
		map.put("name", getString(R.string.AverConsum));
		map.put("value", "--");
		listSelfstartingData.add(map);
		map = new HashMap<String, Object>();// //
		map.put("name", getString(R.string.RangeXuHang));
		map.put("value", "--");
		listSelfstartingData.add(map);
		return listSelfstartingData;
	}

	private List<Map<String, Object>> getDataSelfrefueling() {

		Map<String, Object> map = new HashMap<String, Object>(); // //

		map.put("name", getString(R.string.AverSpeed));
		map.put("value", "--");
		listSelfrefuelingData.add(map);

		map = new HashMap<String, Object>();// //
		map.put("name", getString(R.string.Distance));
		map.put("value", "--");
		listSelfrefuelingData.add(map);

		map = new HashMap<String, Object>();// //
		map.put("name", getString(R.string.TravelTime));
		map.put("value", "--");
		listSelfrefuelingData.add(map);

		map = new HashMap<String, Object>();// //
		map.put("name", getString(R.string.AverConsum));
		map.put("value", "--");
		listSelfrefuelingData.add(map);

		return listSelfrefuelingData;
	}

	private List<Map<String, Object>> getDataLongrive() {

		Map<String, Object> map = new HashMap<String, Object>();// //
		map.put("name", getString(R.string.AverSpeed));
		map.put("value", "--");
		listLongriveData.add(map);

		map = new HashMap<String, Object>();// //
		map.put("name", getString(R.string.Distance));
		map.put("value", "--");
		listLongriveData.add(map);

		map = new HashMap<String, Object>();// //
		map.put("name", getString(R.string.TravelTime));
		map.put("value", "--");
		listLongriveData.add(map);

		map = new HashMap<String, Object>();// ////
		map.put("name", getString(R.string.AverConsum));
		map.put("value", "--");

		listLongriveData.add(map);

		return listLongriveData;
	}

	void RefreshDrivingData() {

		listSelfstartingData.get(0).put("value" ,mCanbusData.m_AvgSpeedStart);
		listSelfrefuelingData.get(0).put("value" ,mCanbusData.m_AvgSpeedReful);
		listLongriveData.get(0).put("value" ,mCanbusData.m_AvgSpeedLong);
		listSelfstartingData.get(1).put("value" ,mCanbusData.m_DistanceStart);
		listSelfrefuelingData.get(1).put("value" ,mCanbusData.m_DistanceRefuel);
		listLongriveData.get(1).put("value" ,mCanbusData.m_DistanceLongTerm);
	
		listSelfstartingData.get(2).put("value", mCanbusData.m_TravelTimeStart);
		listSelfrefuelingData.get(2).put("value",mCanbusData.m_TravelTimeReful);
		listLongriveData.get(2).put("value", mCanbusData.m_TravelTimeLong);

		listSelfstartingData.get(3).put("value", mCanbusData.m_AvgConsumStart);
		listSelfrefuelingData.get(3).put("value",mCanbusData.m_AvgConsumReful);
		listLongriveData.get(3).put("value",mCanbusData.m_AvgConsumLong);
		listSelfstartingData.get(4).put("value", mCanbusData.m_RangeXuHang);
		
		adapterSelfstarting.notifyDataSetInvalidated();
		adapterSelfrefueling.notifyDataSetInvalidated();
		adapterLongrive.notifyDataSetInvalidated();
		
	}


	public void Refresh(int type, int canID) {
		if (type == CanBaseData.CanDrivingData) {
			if (canID == VW_GOLF_TYPES.RefreshType_CarDrivingInfo) {
				RefreshDrivingData();
			} else if (canID == VW_GOLF_TYPES.RefreshType_ConunmInfo) {
				RefreshConsumersInfoData();
			} else if (canID == VW_GOLF_TYPES.RefreshType_REPORTINFO) {
				RefreshReportInfoData();
			} else if (canID == VW_GOLF_TYPES.RefreshType_START_STOPINFO) {
				RefreshStarStopInfoData();
			} else if (canID == VW_GOLF_TYPES.RefreshType_CarNumOther) {
				updateVehicleInfo();
			}
            }
		
	}

	public void RefreshAll() {
		RefreshConsumersInfoData();
		RefreshDrivingData();
		RefreshReportInfoData();
		RefreshStarStopInfoData();
		updateVehicleInfo();
	}
}
