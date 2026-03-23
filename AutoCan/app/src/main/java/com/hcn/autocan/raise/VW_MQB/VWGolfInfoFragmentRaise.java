package com.hcn.autocan.raise.VW_MQB;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.SimpleAdapter;
import android.widget.TabHost;
import android.widget.TextView;

import com.hcn.autocan.hiworld.VWGolfMQB.VW_GOLF_TYPES;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanDataBaseDecorder;

public class VWGolfInfoFragmentRaise extends BaseFragment {
	View mDrrvingDataView = null;
	Data_Raise_VW_MQB mCanbusData=null;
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
	TextView TextDisplayStatus = null;
	TextView TextDisplayOil= null;
	
	TextView Report;
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.golftap;
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		if (mActivity.getCanService()!=null) {
			mCanbusData=(Data_Raise_VW_MQB) mActivity.getCanService().getBaseDecorder().getCanbusData();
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
//		tabHost.addTab(tabHost.newTabSpec("tab4")
//				.setIndicator(getString(R.string.ReportInfo))
//				.setContent(R.id.ReportInfo));
		tabHost.addTab(tabHost.newTabSpec("tab4")
				.setIndicator(getString(R.string.golf_Maintenance_info))
				.setContent(R.id.volkswagenGolfVehicleInfo));
		for (int i = 0; i < tabHost.getTabWidget().getChildCount(); i++) {
			TextView tabs_title = (TextView)tabHost.getTabWidget().getChildAt(i).findViewById(android.R.id.title);
			tabs_title.setTextSize(18);
			tabs_title.setGravity(Gravity.CENTER);
			tabs_title.getLayoutParams().height = MATCH_PARENT;
			tabs_title.getLayoutParams().width = MATCH_PARENT;
		}
		Report = findViewById(R.id.Report);
		Report.setVisibility(View.GONE);
		listSelfstarting = findViewById(R.id.listSelfstarting);
		listSelfrefueling = findViewById(R.id.listSelfrefueling);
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
		TextDisplayStatus = (TextView) mlayoutVehicleInfo.findViewById(R.id.text_oil_status);
		TextDisplayOil = (TextView) mlayoutVehicleInfo.findViewById(R.id.text_oil_display);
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
      			if (mCanbusData.m_ChangeDisUnit == 0) {
      				TextReplacementOfOilMaintenanceMileage.setText(getString(R.string.Distancereplacementmaintenancemileage) + String.valueOf(mCanbusData.m_ChangeSerDis)+ getString(R.string.km));
  				}
      			else if (mCanbusData.m_ChangeDisUnit == 1){
      				TextReplacementOfOilMaintenanceMileage.setText(getString(R.string.Distancereplacementmaintenancemileage) + String.valueOf(mCanbusData.m_ChangeSerDis)+ getString(R.string.mile));
  				}
      			
  			}
      		else if (mCanbusData.m_ChangeSerDisUnit == 2){
      			if (mCanbusData.m_ChangeDisUnit == 0) {
      				TextReplacementOfOilMaintenanceMileage.setText(getString(R.string.Replacementmaintenancedaterange) + String.valueOf(mCanbusData.m_ChangeSerDis)+ getString(R.string.km));
  				}
      			else if (mCanbusData.m_ChangeDisUnit == 1){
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
		
		if (mCanbusData.m_ConvConsumerUnit == 0) {
			textViewUnitTextView.setText(String.valueOf(mCanbusData.m_ConvConsumer)
					+ "gal/h");
			progressBarShushiBar.setMax(250);
			progressBarShushiBar.setProgress(mCanbusData.m_ConvConsumer);
		} else if (mCanbusData.m_ConvConsumerUnit == 1) {
			textViewUnitTextView.setText(String.valueOf(mCanbusData.m_ConvConsumer)
					+ "l/h");
			progressBarShushiBar.setMax(1000);
			progressBarShushiBar.setProgress(mCanbusData.m_ConvConsumer);
		}

	}

	void RefreshReportInfoData() {
		if (listReportInfoData != null) {
			listReportInfoData.clear();
		}

		if (mCanbusData.m_TotalReports == 1) {
			listReportInfoData.add(findReportString(mCanbusData.m_Report1));
		} else if (mCanbusData.m_TotalReports == 2) {
			listReportInfoData.add(findReportString(mCanbusData.m_Report1));
			listReportInfoData.add(findReportString(mCanbusData.m_Report2));
		} else if (mCanbusData.m_TotalReports == 3) {
			listReportInfoData.add(findReportString(mCanbusData.m_Report1));
			listReportInfoData.add(findReportString(mCanbusData.m_Report2));
			listReportInfoData.add(findReportString(mCanbusData.m_Report3));
		} else if (mCanbusData.m_TotalReports == 4) {
			listReportInfoData.add(findReportString(mCanbusData.m_Report1));
			listReportInfoData.add(findReportString(mCanbusData.m_Report2));
			listReportInfoData.add(findReportString(mCanbusData.m_Report3));
			listReportInfoData.add(findReportString(mCanbusData.m_Report4));
		} else if (mCanbusData.m_TotalReports == 5) {
			listReportInfoData.add(findReportString(mCanbusData.m_Report1));
			listReportInfoData.add(findReportString(mCanbusData.m_Report2));
			listReportInfoData.add(findReportString(mCanbusData.m_Report3));
			listReportInfoData.add(findReportString(mCanbusData.m_Report4));
			listReportInfoData.add(findReportString(mCanbusData.m_Report5));

		} else if (mCanbusData.m_TotalReports == 6) {
			listReportInfoData.add(findReportString(mCanbusData.m_Report1));
			listReportInfoData.add(findReportString(mCanbusData.m_Report2));
			listReportInfoData.add(findReportString(mCanbusData.m_Report3));
			listReportInfoData.add(findReportString(mCanbusData.m_Report4));
			listReportInfoData.add(findReportString(mCanbusData.m_Report5));
			listReportInfoData.add(findReportString(mCanbusData.m_Report6));
		}
		adapterReportInfo.notifyDataSetInvalidated();

	}

	void RefreshStarStopInfoData() {
		if (listWarnInfoData != null) {
			listWarnInfoData.clear();
		}

		if (mCanbusData.m_TotalTips == 0) {
			if(mCanbusData.m_Start_Stop==0) {
				listWarnInfoData.add(getString(R.string.raise_vw_start_stop_deactivated));
			}else if(mCanbusData.m_Start_Stop==1) {
				listWarnInfoData.add(getString( R.string.raise_vw_start_stop_activated));
			}
		
		} else if (mCanbusData.m_TotalTips == 1) {
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip1)));
		} else if (mCanbusData.m_TotalTips == 2) {
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip1)));
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip2)));
		} else if (mCanbusData.m_TotalTips == 3) {
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip1)));
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip2)));
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip3)));
		} else if (mCanbusData.m_TotalTips == 4) {
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip1)));
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip2)));
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip3)));
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip4)));
		} else if (mCanbusData.m_TotalTips == 5) {
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip1)));
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip2)));
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip3)));
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip4)));
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip5)));

		} else if (mCanbusData.m_TotalTips == 6) {
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip1)));
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip2)));
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip3)));
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip4)));
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip5)));
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip6)));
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
		}
		adapterconsumers.notifyDataSetInvalidated();
	}

	int findConsumersId(int index) {
		switch (index) {
			case 0x01:
				return R.string.GolfAirCondition;
			case 0x02:
				return R.string.GolfAuxiliarySystems;
			case 0x03:
				return R.string.GolfRearwindowhearting;
			case 0x04:
				return R.string.GolfLeftseatheating;
			case 0x05:
				return R.string.GolfRightseatheating;
			case 0x06:
				return R.string.GolfLeftseatventilation;
			case 0x07:
				return R.string.GolfRightseatventilation;
			case 0x08:
				return R.string.GolfLeftheadareaheating;
			case 0x09:
				return R.string.GolfRightFrontheadareaheating;
			case 0x0a:
				return R.string.GolfFrontfoglight;
			case 0x0b:
				return R.string.GolfRearfoglight;
			case 0x0c:
				return R.string.GolfWindscreenheating;
			case 0x0d:
				return R.string.GolfSteerwheelheating;
			case 0x0e:
				return R.string.GolfMirrorheating;
			case 0x0f:
				return R.string.GolfRearseatheating;
			case 0x10:
				return R.string.GolfRearseatventilation;
			case 0x11:
				return R.string.GolfSocket;
			case 0x12:
				return R.string.GolfDrinkholder;
			default:
				return R.string.GolfAirCondition;


		}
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


		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_HYBRID){
		 	//混动版
			map = new HashMap<String, Object>();// //
			map.put("name", getString(R.string.RangeOilXuHang));
			map.put("value", "--");
			listSelfstartingData.add(map);
			map = new HashMap<String, Object>();// //
			map.put("name", getString(R.string.RangeEletricXuHang));
			map.put("value", "--");
			listSelfstartingData.add(map);
			map = new HashMap<String, Object>();// //
			map.put("name", getString(R.string.RangeTotalXuHang));
			map.put("value", "--");
			listSelfstartingData.add(map);
			map = new HashMap<String, Object>();// //
			map.put("name", getString(R.string.AverageEletricity));
			map.put("value", "--");
			listSelfstartingData.add(map);

		}else{
			map = new HashMap<String, Object>();// //
			map.put("name", getString(R.string.RangeXuHang));
			map.put("value", "--");
			listSelfstartingData.add(map);
		}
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

		map = new HashMap<String, Object>();// //
		map.put("name", getString(R.string.AverageEletricity));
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

		map = new HashMap<String, Object>();// //
		map.put("name", getString(R.string.AverageEletricity));
		map.put("value", "--");
		listLongriveData.add(map);

		return listLongriveData;
	}

	void RefreshDrivingData() {

		if (mCanbusData.m_AvgSpeedStartUnit == 0) {
			listSelfstartingData.get(0).put("value",
					mCanbusData.m_AvgSpeedStart / 10 + "Km/h");
		} else {
			listSelfstartingData.get(0).put("value",
					mCanbusData.m_AvgSpeedStart / 10 + "mph");
		}

		if (mCanbusData.m_AvgSpeedRefulUnit == 0) {
			listSelfrefuelingData.get(0).put("value",
					mCanbusData.m_AvgSpeedReful / 10 + "Km/h");
		} else {
			listSelfrefuelingData.get(0).put("value",
					mCanbusData.m_AvgSpeedReful / 10 + "mph");
		}

		if (mCanbusData.m_AvgSpeedLongUnit == 0) {
			listLongriveData.get(0).put("value",
					mCanbusData.m_AvgSpeedLong / 10 + "Km/h");
		} else {
			listLongriveData.get(0).put("value",
					mCanbusData.m_AvgSpeedLong / 10 + "mph");
		}

		if (mCanbusData.m_DistanceStartUint == 0) {
			listSelfstartingData.get(1).put("value",
					mCanbusData.m_DistanceStart / 10 + "Km");
		} else {
			listSelfstartingData.get(1).put("value",
					mCanbusData.m_DistanceStart / 10 + "mile");
		}

		if (mCanbusData.m_DistanceRefuelUnit == 0) {
			listSelfrefuelingData.get(1).put("value",
					mCanbusData.m_DistanceRefuel / 10 + "Km");
		} else {
			listSelfrefuelingData.get(1).put("value",
					mCanbusData.m_DistanceRefuel / 10 + "mile");
		}

		if (mCanbusData.m_DistanceLongTermUnit == 0) {
			listLongriveData.get(1).put("value",
					mCanbusData.m_DistanceLongTerm / 10 + "Km");
		} else {
			listLongriveData.get(1).put("value",
					mCanbusData.m_DistanceLongTerm / 10 + "mile");
		}

		listSelfstartingData.get(2)
				.put("value", mCanbusData.m_TravelTimeStart + "min");
		listSelfrefuelingData.get(2).put("value",
				mCanbusData.m_TravelTimeReful + "min");
		listLongriveData.get(2).put("value", mCanbusData.m_TravelTimeLong + "min");

		if (mCanbusData.m_AvgConsumStartUnit == 0) {
			listSelfstartingData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumStart) + "L/100Km");
		} else if (mCanbusData.m_AvgConsumStartUnit == 1) {
			listSelfstartingData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumStart) + "Km/L");
		} else if (mCanbusData.m_AvgConsumStartUnit == 2) {
			listSelfstartingData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumStart) + "mpg(UK)");
		} else if (mCanbusData.m_AvgConsumStartUnit == 3){
			listSelfstartingData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumStart) + "mpg(US)");
		}else if (mCanbusData.m_AvgConsumStartUnit == 4){
			listSelfstartingData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumStart) + "l/h");
		}else if (mCanbusData.m_AvgConsumStartUnit == 0x12){
			listSelfstartingData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumStart) + "kWh/100km");
		}else if (mCanbusData.m_AvgConsumStartUnit == 0x13){
			listSelfstartingData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumStart) + "km/KWh");
		}
		else if (mCanbusData.m_AvgConsumStartUnit == 0x14){
			listSelfstartingData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumStart) + "kWh/mi");
		}else if (mCanbusData.m_AvgConsumStartUnit == 0x15){
			listSelfstartingData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumStart) + "mi/KWh");
		}

		if (mCanbusData.m_AvgConsumRefulUnit == 0) {
			listSelfrefuelingData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumReful) + "L/100Km");
		} else if (mCanbusData.m_AvgConsumRefulUnit == 1) {
			listSelfrefuelingData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumReful) + "Km/L");
		} else if (mCanbusData.m_AvgConsumRefulUnit == 2) {
			listSelfrefuelingData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumReful) + "mpg(UK)");
		} else if (mCanbusData.m_AvgConsumRefulUnit == 3){
			listSelfrefuelingData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumReful) + "mpg(US)");
		}else if (mCanbusData.m_AvgConsumRefulUnit == 4){
			listSelfrefuelingData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumReful) + "l/h");
		}else if (mCanbusData.m_AvgConsumRefulUnit == 0x12){
			listSelfrefuelingData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumReful) + "kWh/100km");
		}
		else if (mCanbusData.m_AvgConsumRefulUnit == 0x13){
			listSelfrefuelingData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumReful) + "km/kWh");
		}
		else if (mCanbusData.m_AvgConsumRefulUnit == 0x14){
			listSelfrefuelingData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumReful) + "kWh/mi");
		}
		else if (mCanbusData.m_AvgConsumRefulUnit == 0x15){
			listSelfrefuelingData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumReful) + "mi/kWh");
		}

		if (mCanbusData.m_AvgConsumLongUnit == 0) {
			listLongriveData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumLong) + "L/100Km");
		} else if (mCanbusData.m_AvgConsumLongUnit == 1) {
			listLongriveData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumLong) + "Km/L");
		} else if (mCanbusData.m_AvgConsumLongUnit == 2) {
			listLongriveData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumLong) + "mpg(UK)");
		} else if (mCanbusData.m_AvgConsumLongUnit == 3){
			listLongriveData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumLong) + "mpg(US)");
		}else if (mCanbusData.m_AvgConsumLongUnit == 4){
			listLongriveData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumLong) + "l/h");
		}else if (mCanbusData.m_AvgConsumLongUnit == 0x12){
			listLongriveData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumLong) + "kWh/100km");
		}else if (mCanbusData.m_AvgConsumLongUnit == 0x13){
			listLongriveData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumLong) + "km/kWh");
		}else if (mCanbusData.m_AvgConsumLongUnit == 0x14){
			listLongriveData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumLong) + "kWh/mi");
		}else if (mCanbusData.m_AvgConsumLongUnit == 0x15){
			listLongriveData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumLong) + "mi/kWh");
		}


		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_HYBRID){
			if (mCanbusData.m_RangeUint == 0) {
				listSelfstartingData.get(4).put("value", mCanbusData.m_RangeOilXuHang + "Km");
				listSelfstartingData.get(5).put("value", mCanbusData.m_RangeEletricXuHang + "Km");
				listSelfstartingData.get(6).put("value", mCanbusData.m_RangeTotalXuHang + "Km");
			} else {
				listSelfstartingData.get(4).put("value", mCanbusData.m_RangeOilXuHang + "mile");
				listSelfstartingData.get(5).put("value", mCanbusData.m_RangeEletricXuHang + "mile");
				listSelfstartingData.get(6).put("value", mCanbusData.m_RangeTotalXuHang + "mile");
			}
		}else{
			if (mCanbusData.m_RangeUint == 0) {
				listSelfstartingData.get(4).put("value", mCanbusData.m_RangeXuHang + "Km");
			} else {
				listSelfstartingData.get(4).put("value",
						mCanbusData.m_RangeXuHang + "mile");
			}
		}

		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_MQB_HYBRID){
			if (mCanbusData.m0x70Unit == 0) {
				listSelfstartingData.get(7).put("value",
						(mCanbusData.m0x70AvgEletric*0.1f) + "Kmh/100km");
			} else {
				listSelfstartingData.get(7).put("value",
						(mCanbusData.m0x70AvgEletric*0.1f) + "km/kwh");
			}
			//
			if (mCanbusData.m0x71Unit == 0) {
				listSelfrefuelingData.get(4).put("value",
						(mCanbusData.m0x71AvgEletric*0.1f) + "Kmh/100km");
			} else {
				listSelfrefuelingData.get(4).put("value",
						(mCanbusData.m0x71AvgEletric*0.1f) + "km/kwh");
			}
			//
			if (mCanbusData.m0x72Unit == 0) {
				listLongriveData.get(4).put("value",
						(mCanbusData.m0x72AvgEletric*0.1f) + "Kmh/100km");
			} else {
				listLongriveData.get(4).put("value",
						(mCanbusData.m0x72AvgEletric*0.1f) + "km/kwh");
			}

		}

		if(TextDisplayStatus != null){
			switch(mCanbusData.mOilStatus){
				case 0x01:
					TextDisplayStatus.setText(getString(R.string.oil_state_normal));
					break;
				case 0x03:
					TextDisplayStatus.setText(getString(R.string.engine_should_at_working_temperature));
					break;
				case 0x05:
					TextDisplayStatus.setText(getString(R.string.plz_lower_oil_level));
					break;
				case 0x09:
					TextDisplayStatus.setText(getString(R.string.cannot_show_oil_level_when_engine_running));
					break;
				default:
					TextDisplayStatus.setText(getString(R.string.fuction_unavailable));
					break;
			}
			/*
			if (mCanbusData.mOilDisplay == 0) {
				TextDisplayStatus.setText(getString(R.string.HDF1_lowest));
			}else if (mCanbusData.mOilDisplay == 8) {
				TextDisplayStatus.setText(getString(R.string.raise_hd_max));
			}else{
				TextDisplayStatus.setText(mCanbusData.mOilDisplay + getString(R.string.raise_rank));
			}
			*/
		}
		if(TextDisplayOil!=null){
			if(mCanbusData.mOilDisplay>=0&&mCanbusData.mOilDisplay<=9) {
				TextDisplayOil.setText("" + mCanbusData.mOilDisplay);
			}else{
				TextDisplayOil.setText("Err");
			}
		}
		adapterSelfstarting.notifyDataSetInvalidated();
		adapterSelfrefueling.notifyDataSetInvalidated();
		adapterLongrive.notifyDataSetInvalidated();
		setConsumersTextViewText();
	}

	String Avgdata(double dataIn) {
		dataIn = dataIn / 10;
		if (dataIn == 6553.5) {
			return "----";
		} else if (dataIn / 100 >= 1) {
			return (int) dataIn + "";
		} else {
			return dataIn + "";
		}
	}

	public void Refresh(int type, int canID) {
		if (canID == 0x0c) {
			RefreshDrivingData();
		} else if (canID == 0x0f) {
			RefreshConsumersInfoData();
		} else if (canID == 0x0e) {
			RefreshReportInfoData();
		} else if (canID == 0x0d) {
			RefreshStarStopInfoData();
			} else if (canID == VW_GOLF_TYPES.RefreshType_CarNumOther) {
				updateVehicleInfo();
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
