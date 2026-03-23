package com.hcn.autocan.raise.VW_MQB;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import android.app.AlertDialog;
import android.app.AlertDialog.Builder;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.View.OnClickListener;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import com.hcn.autocan.View.CanWindowBase;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanDataBaseDecorder;
public class CanDrivingModeWin extends CanWindowBase {

    private static final String TAG = "lhr_golf";
    CanDataBaseDecorder mDataDecorder=null;
    DrivingModeInfo mdata=null;
    private int[] Ridcomfort_Standard_sports = {R.string.comfort,R.string.Standard,R.string.sports};
    private int[] Ridsports_Standard = {R.string.sports , R.string.Standard};
    private int[] RidStandard_sports_economic = {R.string.Standard,R.string.sports,R.string.economic};
    private int[] Rideconomic_Standard = {R.string.economic , R.string.Standard};
    private int[] RidStandard_crosscountry = {R.string.Standard,R.string.crosscountry};
    private int[] RidCloseOpen = {R.string.Close,R.string.Open};

    private RelativeLayout m_pageMode=null;
    private ImageButton m_IvClose=null;
    private ImageButton m_IvInfo=null;
    private ImageButton m_Ivset = null;
    private GridView mModeGridView = null;
    private int m_selectMode;
    private ListView mListView = null;
    private MylistAdapter mLMylistAdapter = null;
    private List<Map<String, Object>> mListMaps = null;
    //pageinfo
    private RelativeLayout m_pageInfo=null;
    private ImageButton m_IvPageInfoReturn=null;
    private TextView m_TvPageInfoTitle=null;
    //pageIndividual
    private LinearLayout m_pageIndividual=null;
    private ImageButton m_IvPage_individual_Return=null;
    private LinearLayout mline_SteeringWheel=null;
    private LinearLayout mline_DrivingDevice=null;
    private LinearLayout mline_DynamicHeadlight=null;
    private LinearLayout mline_AirCondition=null;
    private LinearLayout mline_DCC=null;
    private LinearLayout line_ACC=null;
    private LinearLayout line_FourwheelDrive=null;
    private LinearLayout line_DownhillAssistSystem=null;
    private LinearLayout line_RampAssist=null;
    private LinearLayout line_ParkingAssist=null;
    private LinearLayout line_ResetMode=null;
    private Spinner spinnerSteeringWheel=null;
    private Spinner spinnerDrivingDevice=null;
    private Spinner spinnerDynamicHeadlight=null;
    private Spinner spinnerAirCondition=null;
    private Spinner spinnerDCC=null;
    private Spinner spinnerACC=null;
    private Spinner spinnerFourwheelDrive=null;
    private Spinner spinnerDownhillAssistSystem=null;
    private Spinner spinnerRampAssist=null;
    private Spinner spinnerParkingAssist=null;
    private AlertDialog dialog=null;

    private View.OnClickListener onClickListener=new OnClickListener() {

        @Override
        public void onClick(View v) {
            // TODO Auto-generated method stub
            switch (v.getId()) {
                case R.id.btn_close:
                    HideMsg();
                    break;
                case R.id.btn_info:
                    m_pageMode.setVisibility(View.GONE);
                    m_pageIndividual.setVisibility(View.GONE);
                    m_pageInfo.setVisibility(View.VISIBLE);
                    updateInfoPage();
                    RefreshWithoutTimeout();
                    break;
                case R.id.btn_set:
                    updateIndividualPage();
                    m_pageMode.setVisibility(View.GONE);
                    m_pageInfo.setVisibility(View.GONE);
                    m_pageIndividual.setVisibility(View.VISIBLE);
                    RefreshWithoutTimeout();
                    break;
                case R.id.page_info_return:
                case R.id.page_individual_return:
                    m_pageMode.setVisibility(View.VISIBLE);
                    m_pageInfo.setVisibility(View.GONE);
                    m_pageIndividual.setVisibility(View.GONE);
                    RefreshWithoutTimeout();
                    break;
                case R.id.line_ResetMode:
                    createDialog();
                    break;
                case R.id.line_SteeringWheel:
                case R.id.line_DrivingDevice:
                case R.id.line_DynamicHeadlight:
                case R.id.line_AirCondition:
//                case R.id.line_DCC:
//                case R.id.line_ACC:
                case R.id.line_FourwheelDrive:
                case R.id.line_DownhillAssistSystem:
                case R.id.line_RampAssist:
                case R.id.line_ParkingAssist:
                    Log.i(TAG,"show multi dialog "+v.getId());
                    MultiDialog(v.getId());
                    break;
                default:
                    break;
            }
        }
    };

    public void createDialog(){
        RefreshWithoutTimeout();
        Builder builder=new Builder(CanApp.GetInstance().getApplicationContext());
        builder.setMessage(R.string.ResetTip);
        builder.setPositiveButton(R.string.Reset,new DialogInterface.OnClickListener() {

            @Override
            public void onClick(DialogInterface arg0, int arg1) {
                // TODO Auto-generated method stub
                if (mdata.mcaBack != null) {
                    mdata.mcaBack.onClickDiving(R.id.line_ResetMode, 0);
                }
            }
        });
        builder.setNegativeButton(R.string.Cancel, new DialogInterface.OnClickListener(){

            @Override
            public void onClick(DialogInterface arg0, int arg1) {
                // TODO Auto-generated method stub

            }

        });
        dialog=builder.create();
        dialog.getWindow().setType(WindowManager.LayoutParams.TYPE_SYSTEM_ALERT);
        dialog.show();
    }

    OnItemSelectedListener itemSelectedListener=new OnItemSelectedListener() {

        @Override
        public void onItemSelected(AdapterView<?> parent, View arg1, int position,
                                   long arg3) {
            // TODO Auto-generated method stub
            if (arg3 == 0) {
                return;
            }
            if (mdata.mcaBack != null) {
                mdata.mcaBack.onClickDiving(parent.getId(), position);
            }
        }

        @Override
        public void onNothingSelected(AdapterView<?> arg0) {
            // TODO Auto-generated method stub

        }
    };

    private Handler handler=new Handler(){

        @Override
        public void handleMessage(Message msg) {
            // TODO Auto-generated method stub
            super.handleMessage(msg);
            if (msg.what==0x01) {
                if(dialog!=null && dialog.isShowing()){
                    dialog.dismiss();
                    dialog=null;
                }
                HideMsg();
            }
        }
    };

    private ArrayList<Map<String, Object>> mListData = null;
    private GridGolfDrivingAdapter mAdapter = null;
    private int curMode = 0;
    private void initGridView(){
        if (mdata == null) {
            return;
        }

        Log.i("whj", "mdata.m_bComfortMode  = " + mdata.m_bComfortMode );
        mListData = new ArrayList<Map<String, Object>>();
//        if (mdata.m_bComfortMode == 1) {
//            Map<String, Object> map = new HashMap<String, Object>();
//            map.put("image", R.drawable.drive_mode_comfort);
//            map.put("text", R.string.ComfortMode);
//            map.put("index", DrivingModeInfo.MODE_Comfort);
//            if (mdata.m_bDriveMode == DrivingModeInfo.MODE_Comfort) {
//                map.put("isMode", true);
//            }
//            else {
//                map.put("isMode", false);
//            }
//            mListData.add(map);
//        }
        Log.i("whj", "mdata.m_bNormalMode  = " + mdata.m_bNormalMode );
        if (mdata.m_bNormalMode == 1) {
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("image", R.drawable.drive_mode_normal);
            map.put("text", R.string.NormalMode);
            map.put("index", DrivingModeInfo.MODE_normal);
            if (mdata.m_bDriveMode == DrivingModeInfo.MODE_normal) {
                map.put("isMode", true);
            }
            else {
                map.put("isMode", false);
            }
            mListData.add(map);
        }
        Log.i("whj", "mdata.m_bSportMode  = " + mdata.m_bSportMode );
        if (mdata.m_bSportMode == 1) {
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("image", R.drawable.drive_mode_sport);
            map.put("text", R.string.SportMode);
            map.put("index", DrivingModeInfo.MODE_Sport);
            if (mdata.m_bDriveMode == DrivingModeInfo.MODE_Sport) {
                map.put("isMode", true);
            }
            else {
                map.put("isMode", false);
            }
            mListData.add(map);
        }
        Log.i("whj", "mdata.m_bEcoMode  = " + mdata.m_bEcoMode );
        if (mdata.m_bEcoMode == 1) {
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("image", R.drawable.drive_mode_eco);
            map.put("text", R.string.ECOMode);
            map.put("index", DrivingModeInfo.MODE_Eco);
            if (mdata.m_bDriveMode == DrivingModeInfo.MODE_Eco) {
                map.put("isMode", true);
            }
            else {
                map.put("isMode", false);
            }
            mListData.add(map);
        }
        Log.i("whj", "mdata.m_bIndivdualMode  = " + mdata.m_bIndivdualMode );
        if (mdata.m_bIndivdualMode == 1) {
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("image", R.drawable.drive_mode_individual);
            map.put("text", R.string.IndivdualMode);
            map.put("index", DrivingModeInfo.MODE_Individual);
            if (mdata.m_bDriveMode == DrivingModeInfo.MODE_Individual) {
                map.put("isMode", true);
            }
            else {
                map.put("isMode", false);
            }
            mListData.add(map);
        }
        Log.i("whj", "mdata.m_bSnowfieldMode  = " + mdata.m_bSnowfieldMode );
        if (mdata.m_bSnowfieldMode == 1) {
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("image", R.drawable.drive_mode_snowfield);
            map.put("text", R.string.SnowMode);
            map.put("index", DrivingModeInfo.MODE_SnowLand);
            if (mdata.m_bDriveMode == DrivingModeInfo.MODE_SnowLand) {
                map.put("isMode", true);
            }
            else {
                map.put("isMode", false);
            }
            mListData.add(map);
        }
        Log.i("whj", "mdata.m_bCrossCountryMode  = " + mdata.m_bCrossCountryMode );
        if (mdata.m_bCrossCountryMode == 1) {
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("image", R.drawable.drive_mode_crosscountry);
            map.put("text", R.string.crosscountry);
            map.put("index", DrivingModeInfo.MODE_CrossCountry);
            if (mdata.m_bDriveMode == DrivingModeInfo.MODE_CrossCountry) {
                map.put("isMode", true);
            }
            else {
                map.put("isMode", false);
            }
            mListData.add(map);
        }
        Log.i("whj", "mdata.m_bCrossCountryPersonalization  = " + mdata.m_bCrossCountryPersonalization );
        if (mdata.m_bCrossCountryPersonalization == 1) {
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("image", R.drawable.drive_mode_crosscountryindivdual);
            map.put("text", R.string.CrossCountryIndivdual);
            map.put("index", DrivingModeInfo.MODE_CrossCountryIndividual);
            if (mdata.m_bDriveMode == DrivingModeInfo.MODE_CrossCountryIndividual) {
                map.put("isMode", true);
            }
            else {
                map.put("isMode", false);
            }
            mListData.add(map);
        }
        mModeGridView = (GridView) mLayout.findViewById(R.id.gridview);
        mAdapter = new GridGolfDrivingAdapter(mListData);
        mModeGridView.setAdapter(mAdapter);

    }

    private void updateGrid(){
        Log.i(TAG, "updateGrid"  );
        if (mModeGridView != null && mAdapter != null) {
            for (int i = 0; i < mListData.size(); i++) {
                if ((Integer)mListData.get(i).get("index") == mdata.m_bDriveMode) {
                    mListData.get(i).put("isMode", true);
                    Log.i("whj", "updateGrid isMode true  :"  + mdata.m_bDriveMode);
                }
                else {
                    mListData.get(i).put("isMode", false);
                }
            }
            mAdapter.notifyDataSetChanged();
        }
    }

    public CanDrivingModeWin(int resource,CanDataBaseDecorder dataDecorder,Context context) {

        super();
        mContext = context;
        SetLayout(resource,Gravity.CENTER);
        mDataDecorder = dataDecorder;
        mdata = (DrivingModeInfo) dataDecorder.getPageDataInfoOfMode();
        m_pageMode=(RelativeLayout) mLayout.findViewById(R.id.page_driver_mode);
        m_IvClose=(ImageButton) mLayout.findViewById(R.id.btn_close);
        m_IvInfo=(ImageButton) mLayout.findViewById(R.id.btn_info);
        m_Ivset =(ImageButton) mLayout.findViewById(R.id.btn_set);
        mModeGridView = (GridView) mLayout.findViewById(R.id.gridview);

        //pageinfo
        m_pageInfo=(RelativeLayout) mLayout.findViewById(R.id.page_info);
        m_IvPageInfoReturn=(ImageButton) mLayout.findViewById(R.id.page_info_return);
        m_TvPageInfoTitle=(TextView) mLayout.findViewById(R.id.page_info_title);
        mListView = (ListView)mLayout.findViewById(R.id.listinfo);
        if (mListMaps == null) {
            mListMaps = new ArrayList<Map<String,Object>>();
        }
        mLMylistAdapter = new MylistAdapter(mListMaps);
        mListView.setAdapter(mLMylistAdapter);

        //pageIndividual
        m_pageIndividual=(LinearLayout) mLayout.findViewById(R.id.page_individual);
        m_IvPage_individual_Return=(ImageButton) mLayout.findViewById(R.id.page_individual_return);
        mline_SteeringWheel = (LinearLayout) mLayout.findViewById(R.id.line_SteeringWheel);
        mline_DrivingDevice = (LinearLayout) mLayout.findViewById(R.id.line_DrivingDevice);
        mline_DynamicHeadlight = (LinearLayout) mLayout.findViewById(R.id.line_DynamicHeadlight);
        mline_AirCondition = (LinearLayout) mLayout.findViewById(R.id.line_AirCondition);
        mline_DCC = (LinearLayout) mLayout.findViewById(R.id.line_DCC);
        line_ACC = (LinearLayout) mLayout.findViewById(R.id.line_ACC);
        line_FourwheelDrive = (LinearLayout) mLayout.findViewById(R.id.line_FourwheelDrive);
        line_DownhillAssistSystem = (LinearLayout) mLayout.findViewById(R.id.line_DownhillAssistSystem);
        line_RampAssist = (LinearLayout) mLayout.findViewById(R.id.line_RampAssist);
        line_ParkingAssist = (LinearLayout) mLayout.findViewById(R.id.line_ParkingAssist);
        line_ResetMode = (LinearLayout) mLayout.findViewById(R.id.line_ResetMode);
        mline_SteeringWheel.setOnClickListener(onClickListener);
        mline_DrivingDevice.setOnClickListener(onClickListener);
        mline_DynamicHeadlight.setOnClickListener(onClickListener);
        mline_AirCondition.setOnClickListener(onClickListener);
        mline_DCC.setOnClickListener(onClickListener);
        line_ACC.setOnClickListener(onClickListener);
        line_FourwheelDrive.setOnClickListener(onClickListener);
        line_DownhillAssistSystem.setOnClickListener(onClickListener);
        line_RampAssist.setOnClickListener(onClickListener);
        line_ParkingAssist.setOnClickListener(onClickListener);
        line_ResetMode.setOnClickListener(onClickListener);

        spinnerSteeringWheel = (Spinner) mLayout.findViewById(R.id.spinnerSteeringWheel);
        spinnerSteeringWheel.setEnabled(false);
        spinnerDrivingDevice = (Spinner) mLayout.findViewById(R.id.spinnerDrivingDevice);
        spinnerDrivingDevice.setEnabled(false);
        spinnerDynamicHeadlight = (Spinner) mLayout.findViewById(R.id.spinnerDynamicHeadlight);
        spinnerDynamicHeadlight.setEnabled(false);
        spinnerAirCondition = (Spinner) mLayout.findViewById(R.id.spinnerAirCondition);
        spinnerAirCondition.setEnabled(false);
        spinnerDCC = (Spinner) mLayout.findViewById(R.id.spinnerDCC);
        spinnerDCC.setEnabled(false);
        spinnerACC = (Spinner) mLayout.findViewById(R.id.spinnerACC);
        spinnerACC.setEnabled(false);
        spinnerFourwheelDrive = (Spinner) mLayout.findViewById(R.id.spinnerFourwheelDrive);
        spinnerFourwheelDrive.setEnabled(false);
        spinnerDownhillAssistSystem = (Spinner) mLayout.findViewById(R.id.spinnerDownhillAssistSystem);
        spinnerDownhillAssistSystem.setEnabled(false);
        spinnerRampAssist = (Spinner) mLayout.findViewById(R.id.spinnerRampAssist);
        spinnerRampAssist.setEnabled(false);

        spinnerParkingAssist = (Spinner) mLayout.findViewById(R.id.spinnerParkingAssist);
        spinnerParkingAssist.setEnabled(false);
        m_IvClose.setOnClickListener(onClickListener);
        m_IvInfo.setOnClickListener(onClickListener);
        m_Ivset.setOnClickListener(onClickListener);
        m_IvPageInfoReturn.setOnClickListener(onClickListener);
        m_IvPage_individual_Return.setOnClickListener(onClickListener);
        initGridView();
        Update();
    }




    private void initspinner(){
        ArrayAdapter<CharSequence> adapter1 = ArrayAdapter.createFromResource (CanApp.GetInstance().getApplicationContext(),
                R.array.modearray5,
                R.layout.spinner_layout );
        adapter1.setDropDownViewResource(R.layout.spinner_layout);
        spinnerDCC.setAdapter(adapter1);
        spinnerDCC.setOnItemSelectedListener(itemSelectedListener);

        ArrayAdapter<CharSequence> adapter2 = ArrayAdapter.createFromResource (CanApp.GetInstance().getApplicationContext(),
                R.array.modearray2,
                R.layout.spinner_layout );
        adapter2.setDropDownViewResource(R.layout.spinner_layout);
        if (m_selectMode == DrivingModeInfo.MODE_CrossCountryIndividual) {
            ArrayAdapter<CharSequence> adapter5 = ArrayAdapter.createFromResource (CanApp.GetInstance().getApplicationContext(),
                    R.array.modearray4,
                    R.layout.spinner_layout );
            adapter5.setDropDownViewResource(R.layout.spinner_layout);
            spinnerDrivingDevice.setAdapter(adapter5);
            spinnerDrivingDevice.setOnItemSelectedListener(itemSelectedListener);
            spinnerFourwheelDrive.setAdapter(adapter5);
            spinnerFourwheelDrive.setOnItemSelectedListener(itemSelectedListener);
        }
        else {
            spinnerDrivingDevice.setAdapter(adapter2);
            spinnerDrivingDevice.setOnItemSelectedListener(itemSelectedListener);
        }
        spinnerDynamicHeadlight.setAdapter(adapter2);
        spinnerDynamicHeadlight.setOnItemSelectedListener(itemSelectedListener);
        spinnerACC.setAdapter(adapter2);
        spinnerACC.setOnItemSelectedListener(itemSelectedListener);
        ArrayAdapter<CharSequence> adapter3 = ArrayAdapter.createFromResource (CanApp.GetInstance().getApplicationContext(),
                R.array.modearray3_1,
                R.layout.spinner_layout );
        adapter3.setDropDownViewResource(R.layout.spinner_layout);
        spinnerAirCondition.setAdapter(adapter3);
        spinnerAirCondition.setOnItemSelectedListener(itemSelectedListener);
        ArrayAdapter<CharSequence> adapter4 = ArrayAdapter.createFromResource (CanApp.GetInstance().getApplicationContext(),
                R.array.modearray1_1,
                R.layout.spinner_layout );
        adapter4.setDropDownViewResource(R.layout.spinner_layout);
        spinnerSteeringWheel.setAdapter(adapter4);
        spinnerSteeringWheel.setOnItemSelectedListener(itemSelectedListener);

        ArrayAdapter<CharSequence> adapter6 = ArrayAdapter.createFromResource (CanApp.GetInstance().getApplicationContext(),
                R.array.modearrayCloseOpen,
                R.layout.spinner_layout );
        adapter6.setDropDownViewResource(R.layout.spinner_layout);
        spinnerDownhillAssistSystem.setAdapter(adapter6);
        spinnerDownhillAssistSystem.setOnItemSelectedListener(itemSelectedListener);
        spinnerRampAssist.setAdapter(adapter6);
        spinnerRampAssist.setOnItemSelectedListener(itemSelectedListener);
        spinnerParkingAssist.setAdapter(adapter6);
        spinnerParkingAssist.setOnItemSelectedListener(itemSelectedListener);
    }

    public void updateIndividualPage(){

        if (m_selectMode != DrivingModeInfo.MODE_CrossCountry &&
                m_selectMode != DrivingModeInfo.MODE_CrossCountryIndividual) {
            Log.i(TAG,"updateIndividualPage");
            if (mdata.m_bDCCSetHave == 1) {
                spinnerDCC.setSelection(mdata.m_bDCCSet);
                mline_DCC.setVisibility(View.VISIBLE);
            }
            else {
                mline_DCC.setVisibility(View.GONE);
            }

            if (mdata.m_bSteeringSetHave == 1) {
                Log.i(TAG,"update steer in idv "+mdata.m_bSteeringSet);
                spinnerSteeringWheel.setSelection(mdata.m_bSteeringSet);
                mline_SteeringWheel.setVisibility(View.VISIBLE);
            }
            else {
                mline_SteeringWheel.setVisibility(View.GONE);
            }
            if (mdata.m_bDrivingDeviceSetHave == 1) {
                spinnerDrivingDevice.setSelection( mdata.m_bDrivingDeviceSet );
                mline_DrivingDevice.setVisibility(View.VISIBLE);
            }
            else {
                mline_DrivingDevice.setVisibility(View.GONE);
            }
            if (mdata.m_bDynamicHeadlightSetHave == 1) {
                spinnerDynamicHeadlight.setSelection( mdata.m_bDynamicHeadlightSet );
                mline_DynamicHeadlight.setVisibility(View.VISIBLE);
            }
            else {
                mline_DynamicHeadlight.setVisibility(View.GONE);
            }
            if (mdata.m_bAirSetHave == 1) {
                spinnerAirCondition.setSelection( mdata.m_bAirSet );
                mline_AirCondition.setVisibility(View.VISIBLE);
            }
            else {
                mline_AirCondition.setVisibility(View.GONE);
            }
            if (mdata.m_bACCAdaptiveCruiseSetHave == 1) {
                spinnerACC.setSelection( mdata.m_bACCAdaptiveCruiseSet );
                line_ACC.setVisibility(View.VISIBLE);
            }
            else {
                line_ACC.setVisibility(View.GONE);
            }
            line_FourwheelDrive.setVisibility(View.GONE);
            line_DownhillAssistSystem.setVisibility(View.GONE);
            line_RampAssist.setVisibility(View.GONE);
            line_ParkingAssist.setVisibility(View.GONE);
        }
        else {
            Log.i(TAG,"updateIndividualPage cross country");
            mline_DCC.setVisibility(View.GONE);
            if (mdata.m_bSteeringSet_CrossCountryHave == 1) {
                Log.i(TAG,"in win updateIndividualPage mdata.m_bSteeringSet_CrossCountry  "+mdata.m_bSteeringSet_CrossCountry );
                spinnerSteeringWheel.setSelection( mdata.m_bSteeringSet_CrossCountry );
                mline_SteeringWheel.setVisibility(View.VISIBLE);
            }
            else {
                mline_SteeringWheel.setVisibility(View.GONE);
            }
            if (mdata.m_bDrivingDeviceSet_CrossCountryHave == 1) {
                spinnerDrivingDevice.setSelection( mdata.m_bDrivingDeviceSet_CrossCountry );
                mline_DrivingDevice.setVisibility(View.VISIBLE);
            }
            else {
                mline_DrivingDevice.setVisibility(View.GONE);
            }
            if (mdata.m_bDynamicHeadlightSet_CrossCountryHave == 1) {
                spinnerDynamicHeadlight.setSelection( mdata.m_bDynamicHeadlightSet_CrossCountry );
                mline_DynamicHeadlight.setVisibility(View.VISIBLE);
            }
            else {
                mline_DynamicHeadlight.setVisibility(View.GONE);
            }
            if (mdata.m_bAirSet_CrossCountryHave == 1) {
                spinnerAirCondition.setSelection( mdata.m_bAirSet_CrossCountry );
                mline_AirCondition.setVisibility(View.VISIBLE);
            }
            else {
                mline_AirCondition.setVisibility(View.GONE);
            }
            if (mdata.m_bACCAdaptiveCruiseSet_CrossCountryHave == 1) {
                spinnerACC.setSelection( mdata.m_bACCAdaptiveCruiseSet_CrossCountry );
                line_ACC.setVisibility(View.VISIBLE);
            }
            else {
                line_ACC.setVisibility(View.GONE);
            }
            if (mdata.m_bFourWheelDriveSet_CrossCountryHave == 1) {
                spinnerFourwheelDrive.setSelection( mdata.m_bFourWheelDriveSet_CrossCountry );
                line_FourwheelDrive.setVisibility(View.VISIBLE);
            }
            else {
                line_FourwheelDrive.setVisibility(View.GONE);
            }

            if (mdata.m_bDownhillAssistSysSet_CrossCountryHave == 1) {
                spinnerDownhillAssistSystem.setSelection( mdata.m_bDownhillAssistSysSet_CrossCountry );
                line_DownhillAssistSystem.setVisibility(View.VISIBLE);
            }
            else {
                line_DownhillAssistSystem.setVisibility(View.GONE);
            }

            if (mdata.m_bRampAssistSet_CrossCountryHave == 1) {
                spinnerRampAssist.setSelection( mdata.m_bRampAssistSet_CrossCountry );
                line_RampAssist.setVisibility(View.VISIBLE);
            }
            else {
                line_RampAssist.setVisibility(View.GONE);
            }

            if (mdata.m_bParkingAssistSet_CrossCountryHave == 1) {
                spinnerParkingAssist.setSelection( mdata.m_bParkingAssistSet_CrossCountry );
                line_ParkingAssist.setVisibility(View.VISIBLE);
            }
            else {
                line_ParkingAssist.setVisibility(View.GONE);
            }
        }
    }

    public void prepareForUpdate(){
        m_selectMode=mdata.m_bDriveMode;
        Log.i(TAG,"prepareForUpdate mode "+m_selectMode);
        m_pageMode.setVisibility(View.VISIBLE);
        m_pageInfo.setVisibility(View.GONE);
        m_pageIndividual.setVisibility(View.GONE);
        if(dialog!=null && dialog.isShowing()){
            dialog.dismiss();
            dialog=null;
        }
    }

    private void updatePageInfoTitle(){
        if (m_TvPageInfoTitle != null ) {
//            if (mdata.m_bDriveMode == DrivingModeInfo.MODE_Comfort) {
//                m_TvPageInfoTitle.setText(R.string.ComfortMode);
//            }
//            else
            if (mdata.m_bDriveMode == DrivingModeInfo.MODE_normal) {
                m_TvPageInfoTitle.setText(R.string.NormalMode);
            }
            else if (mdata.m_bDriveMode == DrivingModeInfo.MODE_Sport) {
                m_TvPageInfoTitle.setText(R.string.SportMode);
            }
            else if (mdata.m_bDriveMode == DrivingModeInfo.MODE_Eco) {
                m_TvPageInfoTitle.setText(R.string.ECOMode);
            }
            else if (mdata.m_bDriveMode == DrivingModeInfo.MODE_Individual) {
                m_TvPageInfoTitle.setText(R.string.IndivdualMode);
            }
            else if (mdata.m_bDriveMode == DrivingModeInfo.MODE_SnowLand) {
                m_TvPageInfoTitle.setText(R.string.SnowMode);
            }
            else if (mdata.m_bDriveMode == DrivingModeInfo.MODE_CrossCountry) {
                m_TvPageInfoTitle.setText(R.string.CrossCountryMode);
            }
            else if (mdata.m_bDriveMode == DrivingModeInfo.MODE_CrossCountryIndividual) {
                m_TvPageInfoTitle.setText(R.string.CrossCountryIndivdual);
            }
        }
    }

    private void updateInfoPage(){
        Log.i(TAG,"updateInfoPage");
        updatePageInfoTitle();
        if (mListMaps == null) {
            mListMaps = new ArrayList<Map<String,Object>>();
        }
        mListMaps.clear();
        if (m_selectMode != DrivingModeInfo.MODE_CrossCountry &&
                m_selectMode != DrivingModeInfo.MODE_CrossCountryIndividual) {

            if (mdata.m_bDCCSetHave == 1) {
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("name", R.string.DCC);
                map.put("value", Ridcomfort_Standard_sports[mdata.m_bDCCSet]);
                mListMaps.add(map);
            }

            if (mdata.m_bSteeringSetHave == 1) {
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("name", R.string.SteeringWheel);
                Log.i(TAG,"steer in win "+mdata.m_bSteeringSet);
                map.put("value", Ridsports_Standard [mdata.m_bSteeringSet]);
                mListMaps.add(map);
            }

            if (mdata.m_bDrivingDeviceSetHave == 1) {
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("name", R.string.DrivingDevice);
                map.put("value", RidStandard_sports_economic [mdata.m_bDrivingDeviceSet]);
                mListMaps.add(map);
            }
            if (mdata.m_bDynamicHeadlightSetHave == 1) {
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("name", R.string.DynamicHeadlight);
                map.put("value", RidStandard_sports_economic [mdata.m_bDynamicHeadlightSet]);
                mListMaps.add(map);
            }

            if (mdata.m_bAirSetHave == 1) {
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("name", R.string.AirCondition);
                map.put("value", Rideconomic_Standard [mdata.m_bAirSet]);
                mListMaps.add(map);

            }

            if (mdata.m_bACCAdaptiveCruiseSetHave == 1) {
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("name", R.string.ACCAdaptiveCruise);
                map.put("value", RidStandard_sports_economic [mdata.m_bACCAdaptiveCruiseSet]);
                mListMaps.add(map);
            }
        }
        else {
            if (mdata.m_bSteeringSet_CrossCountryHave == 1) {
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("name", R.string.SteeringWheel);
                map.put("value", Ridsports_Standard [mdata.m_bSteeringSet_CrossCountry]);
                mListMaps.add(map);
            }

            if (mdata.m_bDrivingDeviceSet_CrossCountryHave == 1) {
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("name", R.string.DrivingDevice);
                map.put("value", RidStandard_crosscountry [mdata.m_bDrivingDeviceSet_CrossCountry]);
                mListMaps.add(map);
            }

            if (mdata.m_bDynamicHeadlightSet_CrossCountryHave == 1) {
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("name", R.string.DynamicHeadlight);
                map.put("value", RidStandard_sports_economic [mdata.m_bDynamicHeadlightSet_CrossCountry]);
                mListMaps.add(map);
            }

            if (mdata.m_bAirSet_CrossCountryHave == 1) {

                Map<String, Object> map = new HashMap<String, Object>();
                map.put("name", R.string.AirCondition);
                map.put("value", Rideconomic_Standard [mdata.m_bAirSet_CrossCountry]);
                mListMaps.add(map);
            }

            if (mdata.m_bACCAdaptiveCruiseSet_CrossCountryHave == 1) {
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("name", R.string.ACCAdaptiveCruise);
                map.put("value", RidStandard_sports_economic [mdata.m_bACCAdaptiveCruiseSet_CrossCountry]);
                mListMaps.add(map);

            }

            if (mdata.m_bFourWheelDriveSet_CrossCountryHave == 1) {
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("name", R.string.FourwheelDrive);
                map.put("value", RidStandard_crosscountry [mdata.m_bFourWheelDriveSet_CrossCountry]);
                mListMaps.add(map);
            }

            if (mdata.m_bDownhillAssistSysSet_CrossCountryHave == 1) {
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("name", R.string.DownhillAssistSystem);
                map.put("value", RidCloseOpen [mdata.m_bDownhillAssistSysSet_CrossCountry]);
                mListMaps.add(map);
            }


            if (mdata.m_bRampAssistSet_CrossCountryHave == 1) {
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("name", R.string.RampAssist);
                map.put("value", RidCloseOpen [mdata.m_bRampAssistSet_CrossCountry]);
                mListMaps.add(map);
            }

            if (mdata.m_bParkingAssistSet_CrossCountry == 1) {
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("name", R.string.ParkingAssist);
                map.put("value", RidCloseOpen [mdata.m_bParkingAssistSet_CrossCountry]);
                mListMaps.add(map);
            }
        }
        if (mLMylistAdapter != null) {
            mLMylistAdapter.notifyDataSetInvalidated();
        }

    }

    @Override
    protected void Update() {
        Log.i(TAG, "Update mdata.mIsModeChange "  + mdata.mIsModeChange);
        if (mdata.mIsModeChange) {
            initGridView();
            mdata.mIsModeChange = false;
        }
        if (m_selectMode != mdata.m_bDriveMode) {

            updateGrid();
            prepareForUpdate();
            if (m_selectMode == DrivingModeInfo.MODE_Individual
                    || m_selectMode == DrivingModeInfo.MODE_CrossCountryIndividual) {
                initspinner();
                updateIndividualPage();
                m_IvInfo.setVisibility(View.GONE);
                m_Ivset.setVisibility(View.VISIBLE);
            }
            else {
                updateInfoPage();
                m_IvInfo.setVisibility(View.VISIBLE);
                m_Ivset.setVisibility(View.GONE);
            }

        }
        else {
            if (m_selectMode == DrivingModeInfo.MODE_Individual
                    || m_selectMode == DrivingModeInfo.MODE_CrossCountryIndividual) {
                updateIndividualPage();
                m_IvInfo.setVisibility(View.GONE);
                m_Ivset.setVisibility(View.VISIBLE);
            }
            else {
                updateInfoPage();
                m_IvInfo.setVisibility(View.VISIBLE);
                m_Ivset.setVisibility(View.GONE);
            }
        }

        handler.removeMessages(0x01);
        handler.sendEmptyMessageDelayed(0x01, 6000);
    }

    class GridGolfDrivingAdapter extends BaseAdapter{
        ViewHolder holder = null;
        private List<Map<String, Object>> mdataList = null;
        public GridGolfDrivingAdapter(List<Map<String, Object>> dataList){
            mdataList = dataList;
        }
        @Override
        public int getCount() {
            if (mdataList != null) {
                return mdataList.size();
            } else {
                return 0;
            }
        }

        @Override
        public Object getItem(int arg0) {
            return arg0;
        }

        @Override
        public long getItemId(int arg0) {
            return arg0;
        }

        @Override
        public View getView(int pos, View view, ViewGroup arg2) {
            if (view == null) {
                holder = new ViewHolder();
                LayoutInflater inflater=(LayoutInflater)CanApp.GetInstance().getApplicationContext().getSystemService(CanApp.GetInstance().getApplicationContext().LAYOUT_INFLATER_SERVICE);
                view = inflater.inflate( R.layout.drive_mode_gridview_item, null);
                holder.ivImageView = (ImageView) view
                        .findViewById(R.id.iv_drive);
                holder.tvTextView = (TextView) view
                        .findViewById(R.id.tv_drive);
                view.setTag(holder);
            } else {
                holder = (ViewHolder) view.getTag();
            }
            holder.ivImageView.setBackgroundResource((Integer) (mdataList.get(pos)
                    .get("image")));
            holder.ivImageView
                    .setTag((Integer) (mdataList.get(pos).get("image")));
            changeViewBg(holder.ivImageView,(Boolean)(mdataList.get(pos).get("isMode")));
            holder.ivImageView.setOnClickListener(onClickListener);
            holder.tvTextView
                    .setText((Integer) (mdataList.get(pos).get("text")));

            return view;
        }

        class ViewHolder {
            ImageView ivImageView;
            TextView tvTextView;
        }
        private OnClickListener onClickListener = new OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                OnItemClick(v);
            }
        };

        public void OnItemClick(View v) {
            changeViewBg((ImageView)v,true);
            if (mdata.mcaBack != null) {

                mdata.mcaBack.onClickDiving((Integer)v.getTag(), 0);
            }
        }

        private void changeViewBg(ImageView imageview, boolean select) {
            if (select) {
                imageview.setImageResource(R.drawable.drive_mode_selected);
            }
            else {
                imageview.setImageResource(0);
            }

        }
    }

    private class  MylistAdapter extends BaseAdapter {
        List<Map<String, Object>> mMaps = null;
        public MylistAdapter(List<Map<String, Object>> maps){
            mMaps = maps;
        };
        @Override
        public int getCount() {
            // TODO Auto-generated method stub
            if (mMaps == null) {
                return 0;
            }
            return mMaps.size();
        }

        @Override
        public Object getItem(int position) {
            // TODO Auto-generated method stub
            if (mMaps == null) {
                return null;
            }
            return mMaps.get(position);
        }

        @Override
        public long getItemId(int position) {
            // TODO Auto-generated method stub

            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            // TODO Auto-generated method stub
            if (convertView == null) {
                LayoutInflater inflater=(LayoutInflater)CanApp.GetInstance().getApplicationContext().getSystemService(CanApp.GetInstance().getApplicationContext().LAYOUT_INFLATER_SERVICE);
                convertView = inflater.inflate( R.layout.listitem, null);
                TextView textView = (TextView) convertView.findViewById(R.id.listname);
                textView.setText((Integer)mMaps.get(position).get("name"));
                textView = (TextView) convertView.findViewById(R.id.Listvalue);
                textView.setText((Integer)mMaps.get(position).get("value"));
            }
            else {
                TextView textView = (TextView) convertView.findViewById(R.id.listname);
                textView.setText((Integer)mMaps.get(position).get("name"));
                textView = (TextView) convertView.findViewById(R.id.Listvalue);
                textView.setText((Integer)mMaps.get(position).get("value"));
            }
            return convertView;
        }

    };

    int getCurValue(int id){
        int data = 0;
        if (m_selectMode != DrivingModeInfo.MODE_CrossCountry &&
                m_selectMode != DrivingModeInfo.MODE_CrossCountryIndividual) {
            switch (id) {
                case R.id.line_SteeringWheel:
                    data = mdata.m_bSteeringSet;
                    break;
                case R.id.line_DrivingDevice:
                    data = mdata.m_bDrivingDeviceSet;
                    break;
                case R.id.line_DynamicHeadlight:
                    data = mdata.m_bDynamicHeadlightSet;
                    break;
                case R.id.line_AirCondition:
                    data =  mdata.m_bAirSet;
                    break;
                case R.id.line_DCC:
                    data = mdata.m_bDCCSet;
                    break;
                case R.id.line_ACC:
                    data = mdata.m_bACCAdaptiveCruiseSet;
                    break;
                default:
                    break;
            }
        }
        else {
            switch (id) {
                case R.id.line_SteeringWheel:
                    data = mdata.m_bSteeringSet_CrossCountry;
                    break;
                case R.id.line_DrivingDevice:
                    data = mdata.m_bDrivingDeviceSet_CrossCountry;
                    break;
                case R.id.line_DynamicHeadlight:
                    data = mdata.m_bDynamicHeadlightSet_CrossCountry;
                    break;
                case R.id.line_AirCondition:
                    data = mdata.m_bAirSet_CrossCountry;
                    break;
                case R.id.line_ACC:
                    data = mdata.m_bACCAdaptiveCruiseSet_CrossCountry;
                    break;
                case R.id.line_FourwheelDrive:
                    data = mdata.m_bFourWheelDriveSet_CrossCountry;
                    break;
                case R.id.line_DownhillAssistSystem:
                    data = mdata.m_bDownhillAssistSysSet_CrossCountry;
                    break;
                case R.id.line_RampAssist:
                    data = mdata.m_bRampAssistSet_CrossCountry;
                    break;
                case R.id.line_ParkingAssist:
                    data = mdata.m_bParkingAssistSet_CrossCountry;
                    break;
                default:
                    break;
            }
        }
        return  data;
    }

    private int mCurrId = 0;
    private int[] getStrrings(int id){
        switch (id) {
            case R.id.line_SteeringWheel:
                Log.i(TAG,"get str of steer");
                return Ridsports_Standard;
            case R.id.line_DrivingDevice:
                if (m_selectMode == DrivingModeInfo.MODE_CrossCountryIndividual){
                    return RidStandard_crosscountry;
                }
                else {
                    return RidStandard_sports_economic;
                }
            case R.id.line_DynamicHeadlight:
                return RidStandard_sports_economic;
            case R.id.line_AirCondition:
                return Rideconomic_Standard;
            case R.id.line_DCC:
                return Ridcomfort_Standard_sports;
            case R.id.line_ACC:
                return RidStandard_sports_economic;
            case R.id.line_FourwheelDrive:
                return RidStandard_crosscountry;
            case R.id.line_DownhillAssistSystem:
            case R.id.line_RampAssist:
            case R.id.line_ParkingAssist:
                return RidCloseOpen;
            default:
                break;
        }
        return null;
    }



    public void MultiDialog(int id)
    {
        RefreshWithoutTimeout();
        mCurrId = id;
        AlertDialog.Builder builder = new AlertDialog.Builder(CanApp.GetInstance().getApplicationContext());
        Log.i(TAG,"CanApp.GetInstance().getActivity() "+CanApp.GetInstance().getActivity());
        if (getStrrings(mCurrId) != null) {
            String[] strings = new String[getStrrings(mCurrId).length];
            for (int i = 0; i < getStrrings(mCurrId).length; i++) {
                strings[i] = CanApp.GetInstance().getCanService().getString(getStrrings(mCurrId)[i]);
            }
            builder.setSingleChoiceItems(strings,getCurValue(mCurrId) , new DialogInterface.OnClickListener()
            {
                @Override
                public void onClick(DialogInterface dialog, int which)
                {
                    if (mdata.mcaBack != null) {
                        mdata.mcaBack.onClickDiving(mCurrId, which);
                    }
                    dialog.dismiss();
                }
            });
        }
        dialog=builder.create();
        dialog.getWindow().setType(WindowManager.LayoutParams.TYPE_SYSTEM_ALERT);
        dialog.show();

    }

}
