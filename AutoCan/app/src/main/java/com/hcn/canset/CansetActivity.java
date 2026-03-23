package com.hcn.canset;

import android.Configures.HConfig;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.RemoteException;
import android.provider.Settings;
import android.support.annotation.NonNull;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ListView;
import android.widget.TextView;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.avm.AvmContants;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.service.CanService;
import com.hcn.util.HCNConstants;
import com.hcn.util.PackageUtils;
import com.hcn.util.SystemInfo;
import com.hcn.util.Util;
import com.hcn.util.Utility;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;

public class CansetActivity extends Activity implements View.OnClickListener, View.OnLongClickListener {

    String TAG = HCNConstants.TAG + "CansetActivity_";
    private ListView mListView;
    private ListView listview_can_box;
    private ListView listview_car_type;
    private ListView listview_car_childType;
    private ListView listview_car_subtype;

    private ArrayList<TypeInfoItem> list_can_box;
    private ArrayList<TypeInfoItem> list_car_type;
    //新增子车系
    private ArrayList<TypeInfoItem> list_car_childType;
    private ArrayList<TypeInfoItem> list_car_subtype;

    private TypeInfoAdapter can_box_adapter;
    private TypeInfoAdapter car_type_adapter;
    private TypeInfoAdapter car_childType_adapter;
    private TypeInfoAdapter car_subtype_adapter;

    private TextView mTvInfo = null;
    private Button btn_app_update;
    private TextView tv_app_version;
    private ProgressDialog mProgressDialog;
    private Context mContext;
    private final static int DELAY_CARTYPE_SET = 1;
    private final static int CLICK_CAN_BOX = 2;
    private final static int CLICK_CAR_TYPE = 3;
    private final static int CLICK_CAR_SUB_TYPE = 4;
    private final static int INIT_CAR_TYPE_FILE = 5;
    private final static int INIT_CAR_TYPE_FILE_HORIZONTAL = 6;
    private final static int CLICK_CAR_CHILD_TYPE = 7;
    List<Element> childElements;
    private int position;
    TypeInfoItem item_car_type;
    TypeInfoItem item_car_child_type;
    TypeInfoItem item_can_box;
    //只有竖屏才有该功能 用于竖屏切换横屏协议
    private CheckBox cb_car_type;
    Handler myHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            position = msg.arg1;
            switch (msg.what) {
                case DELAY_CARTYPE_SET:


                    Intent intent = new Intent();
                    intent.setComponent(new ComponentName(getPackageName(), CanService.class.getName()));
                    stopService(intent);
                    int model = msg.arg1;
                    if (model != 0) {
                        Intent i = new Intent(CansetActivity.this, CanService.class);
                        Util.startServiceDependOnSDK(i);
                    }
                    CansetActivity.this.finish();
                    break;
                case CLICK_CAN_BOX:
                    //监听到点击了协议厂后 刷新对应协议厂的车系
                    if (childElements == null || childElements.size() <= 0) {
                        return;
                    }
                    item_can_box = list_can_box.get(msg.arg1);
                    String id = item_can_box.getItem_attribute_id();
                    Log.i(TAG, "click can box id is " + id);
                    //无协议 处理
                    if ("NO".equals(id)) {
                        listview_car_type.setVisibility(View.GONE);
                        listview_car_subtype.setVisibility(View.GONE);
                        dealNoCarTypeDialog();
                        return;
                    }
                    listview_car_type.setVisibility(View.VISIBLE);
                    listview_car_subtype.setVisibility(View.VISIBLE);
                    list_car_type.clear();
                    dealCarType(childElements, "brand", id, list_car_type);
                    car_type_adapter.notifyDataSetChanged();
                    car_type_adapter = new TypeInfoAdapter(mContext, list_car_type);
                    listview_car_type.setAdapter(car_type_adapter);
                    listview_car_childType.setVisibility(View.GONE);
                    listview_car_subtype.setVisibility(View.GONE);
                    break;
                case CLICK_CAR_TYPE:
                    //监听到车系点击后，刷新对应车系的子车型
                    if (childElements == null || childElements.size() <= 0) {
                        return;
                    }
                    list_car_childType.clear();
                    item_car_type = list_car_type.get(msg.arg1);
                    String car_child_type_id = item_car_type.getItem_attribute_id();
                    Log.i(TAG, "click car child type  id is " + car_child_type_id);
                    dealCarType(childElements, "brandType", car_child_type_id, list_car_childType);
                    //通过点击的车系 显示对应的子车型
                    car_childType_adapter.notifyDataSetChanged();
                    car_childType_adapter = new TypeInfoAdapter(mContext, list_car_childType);
                    listview_car_childType.setAdapter(car_childType_adapter);
                    listview_car_childType.setVisibility(View.VISIBLE);
                    listview_car_subtype.setVisibility(View.GONE);
                    break;
                case CLICK_CAR_CHILD_TYPE:
                    //监听到车系点击后，刷新对应车系的子车型
                    if (childElements == null || childElements.size() <= 0) {
                        return;
                    }
                    list_car_subtype.clear();
                    item_car_child_type = list_car_childType.get(msg.arg1);
                    String car_type_id = item_car_child_type.getItem_attribute_id();
                    Log.i(TAG, "click car child type  id is " + car_type_id);
                    dealCarType(childElements, "car", car_type_id, list_car_subtype);
                    //通过点击的车系 显示对应的子车型
                    car_subtype_adapter.notifyDataSetChanged();
                    car_subtype_adapter = new TypeInfoAdapter(mContext, list_car_subtype);
                    listview_car_subtype.setAdapter(car_subtype_adapter);
                    listview_car_subtype.setVisibility(View.VISIBLE);
                    break;
                case CLICK_CAR_SUB_TYPE:
                    if (childElements == null || childElements.size() <= 0) {
                        return;
                    }
                    dialog_change_cartype();
                    break;
                case INIT_CAR_TYPE_FILE:
                    if (isOverSea()) {
                        if (Util.isPort()) {
                            childElements = initCarType("CarType_p_en.xml");
                        } else {
                            childElements = initCarType("CarType_en.xml");
                        }
                    } else {
                        if (Util.isPort()) {
                            childElements = initCarType("CarType_p.xml");
                        } else {
                            childElements = initCarType("CarType.xml");
                        }
                    }
                    if (childElements == null || childElements.size() <= 0) {
                        return;
                    }
                    list_can_box.clear();
                    dealCarType(childElements, "company", list_can_box);
                    can_box_adapter = new TypeInfoAdapter(mContext, list_can_box);
                    listview_can_box.setAdapter(can_box_adapter);
                    mProgressDialog.dismiss();
                    break;
                case INIT_CAR_TYPE_FILE_HORIZONTAL:
                    mProgressDialog.show();
                    if (isOverSea()) {
                        childElements = initCarType("CarType_en.xml");
                    } else {
                        childElements = initCarType("CarType.xml");
                    }
                    if (childElements == null || childElements.size() <= 0) {
                        return;
                    }
                    list_can_box.clear();
                    dealCarType(childElements, "company", list_can_box);
                    can_box_adapter = new TypeInfoAdapter(mContext, list_can_box);
                    listview_can_box.setAdapter(can_box_adapter);
                    mProgressDialog.dismiss();
                    break;
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_canset_listview);
        mContext = this;
        if (Build.VERSION.SDK_INT >= HCNConstants.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            window.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.TRANSPARENT);
        }
        mProgressDialog = new ProgressDialog(this, ProgressDialog.THEME_HOLO_LIGHT);
        mProgressDialog.setCancelable(false);
        mProgressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
        mProgressDialog.setMessage("Loading...");
        mProgressDialog.show();

        mListView = (ListView) findViewById(R.id.listview);
        mTvInfo = (TextView) findViewById(R.id.info);
        btn_app_update = (Button) findViewById(R.id.btn_app_update);
        tv_app_version = (TextView) findViewById(R.id.tv_app_version);
        if(Locale.getDefault().getLanguage().toUpperCase().contains("RU") ){
            tv_app_version.setTextSize(17);
        }
        if (btn_app_update != null) {
            btn_app_update.setOnClickListener(this);
            btn_app_update.setOnLongClickListener(this);
        }

        listview_can_box = (ListView) findViewById(R.id.listview_can_box);
        listview_car_type = (ListView) findViewById(R.id.listview_car_type);
        listview_car_childType = (ListView) findViewById(R.id.listview_car_childType);
        listview_car_subtype = (ListView) findViewById(R.id.listview_car_subtype);

        list_can_box = new ArrayList<TypeInfoItem>();
        list_car_type = new ArrayList<TypeInfoItem>();
        list_car_childType = new ArrayList<TypeInfoItem>();
        list_car_subtype = new ArrayList<TypeInfoItem>();

        can_box_adapter = new TypeInfoAdapter(mContext, list_can_box);
        car_type_adapter = new TypeInfoAdapter(mContext, list_car_type);
        car_childType_adapter = new TypeInfoAdapter(mContext, list_car_childType);
        car_subtype_adapter = new TypeInfoAdapter(mContext, list_car_subtype);

        listview_can_box.setAdapter(can_box_adapter);
        listview_car_type.setAdapter(car_type_adapter);
        listview_car_childType.setAdapter(car_childType_adapter);
        listview_car_subtype.setAdapter(car_subtype_adapter);

        mListView.setVisibility(View.GONE);
        listview_can_box.setVisibility(View.VISIBLE);
        listview_car_type.setVisibility(View.VISIBLE);
        listview_car_childType.setVisibility(View.VISIBLE);
        listview_car_subtype.setVisibility(View.VISIBLE);
        myHandler.sendEmptyMessage(INIT_CAR_TYPE_FILE);
        String msg = Settings.System.getString(getContentResolver(), HCNConstants.SETTINGS_CAN_MSG);
        if (msg == null || msg.length() <= 0) {
            msg = Settings.System.getString(getContentResolver(), HConfig.can_type_settings);
            mTvInfo.setText(msg);
        } else {
            mTvInfo.setText(msg);
        }
        listview_can_box.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                Log.i(TAG, "click can box" + list_can_box.get(i).getItem_name());
                Message obj = Message.obtain();
                obj.what = CLICK_CAN_BOX;
                obj.arg1 = i;
                myHandler.sendMessage(obj);
                if (can_box_adapter != null) {
                    can_box_adapter.setSelectItem(i);
                }
                can_box_adapter.notifyDataSetChanged();
            }
        });

        listview_car_type.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                Log.i(TAG, "click car type " + list_car_type.get(i).getItem_name());
                Message obj = Message.obtain();
                obj.what = CLICK_CAR_TYPE;
                obj.arg1 = i;
                myHandler.sendMessage(obj);
                if (car_type_adapter != null) {
                    car_type_adapter.setSelectItem(i);
                }
                car_type_adapter.notifyDataSetChanged();
            }
        });

        listview_car_childType.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                Log.i(TAG, "click car childType " + list_car_childType.get(i).getItem_name());
                Message obj = Message.obtain();
                obj.what = CLICK_CAR_CHILD_TYPE;
                obj.arg1 = i;
                myHandler.sendMessage(obj);
                if (car_childType_adapter != null) {
                    car_childType_adapter.setSelectItem(i);
                }
                car_childType_adapter.notifyDataSetChanged();
            }
        });

        listview_car_subtype.setAdapter(new TypeInfoAdapter(this, list_car_subtype));
        listview_car_subtype.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                Log.i(TAG, "click car subtype " + list_car_subtype.get(i).getItem_name());
                Message obj = Message.obtain();
                obj.what = CLICK_CAR_SUB_TYPE;
                obj.arg1 = i;
                myHandler.sendMessage(obj);
            }
        });

        cb_car_type = (CheckBox) findViewById(R.id.cb_car_type);
        if (cb_car_type != null && Util.isPort()) {
            cb_car_type.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                    listview_car_type.setVisibility(View.GONE);
                    listview_car_subtype.setVisibility(View.GONE);
                    if (b) {
                        myHandler.removeMessages(INIT_CAR_TYPE_FILE_HORIZONTAL);
                        myHandler.sendEmptyMessage(INIT_CAR_TYPE_FILE_HORIZONTAL);
                    } else {
                        myHandler.removeMessages(INIT_CAR_TYPE_FILE);
                        myHandler.sendEmptyMessage(INIT_CAR_TYPE_FILE);
                    }
                }
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (CanApp.GetInstance().getActivity() != null) {
            CanApp.GetInstance().getActivity().finish();
        }
        if (tv_app_version != null) {
            String title = getResources().getString(R.string.str_app_version);
            String version = PackageUtils.getVersionName(CansetActivity.this);
            if (version == null) {
                version = "null";
            }
            tv_app_version.setText(title + version);
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.i(TAG, "activity OnDestroy need to release resource");
        childElements.clear();
        childElements = null;

        mContext = null;

        mListView = null;
        listview_can_box = null;
        listview_car_type = null;
        listview_car_childType = null;
        listview_car_subtype = null;

        list_can_box.clear();
        list_can_box = null;
        list_car_type.clear();
        list_car_type = null;
        list_car_childType.clear();
        list_car_childType = null;
        list_car_subtype.clear();
        list_car_subtype = null;

        can_box_adapter = null;
        car_type_adapter = null;
        car_childType_adapter = null;
        car_subtype_adapter = null;

        mTvInfo = null;
        btn_app_update = null;
        tv_app_version = null;
        mProgressDialog = null;

        item_car_type = null;
        item_can_box = null;
        item_car_child_type = null;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 0x10) {
            if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission Granted
            } else {
                // Permission Denied
            }
        }
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.btn_app_update:
                if (SystemInfo.getInstance().isMT3561()) {
                    startCanUpdateActivity(CansetActivity.this, "MT3561");
                } else if (SystemInfo.getInstance().isMT2712()) {
                    startCanUpdateActivity(CansetActivity.this, "MT2712");
                } else if (SystemInfo.getInstance().isMT8163()) {
                    startCanUpdateActivity(CansetActivity.this, "MT8163");
                }  else if (SystemInfo.getInstance().isMT8321()) {
                    startCanUpdateActivity(CansetActivity.this, "MT8321");
                }  else if (SystemInfo.getInstance().isAC8257()) {
                    startCanUpdateActivity(CansetActivity.this, "AC8257");
                } else if (SystemInfo.getInstance().isUIS8581()) {
                    startCanUpdateActivity(CansetActivity.this, "UIS8581");
                } else if (SystemInfo.getInstance().isSM6225()){
                    startCanUpdateActivity(CansetActivity.this, "SM6225");
                } else if (SystemInfo.getInstance().isRK3326()){
                    startCanUpdateActivity(CansetActivity.this, "RK3326");
                } else if (SystemInfo.getInstance().isT527()) {
                    startCanUpdateActivity(CansetActivity.this, "T527");
                } else if (SystemInfo.getInstance().isAC8227L()) {
                    Util.startAPP(CansetActivity.this, "com.hcn.appupdate", "com.hcn.appupdate.activity.MainActivity");
                }
                break;
        }
    }


    @Override
    public boolean onLongClick(View view) {
        switch (view.getId()) {
            case R.id.btn_app_update:
                String url = HCNConstants.CAN_UPDATE_URL_HEAD + "can.apk";
                if (SystemInfo.getInstance().isMT3561()) {
                    url = HCNConstants.CAN_UPDATE_URL_HEAD + "MT3561_RELEASE/MT3561_CAN_Release.apk";
                } else if (SystemInfo.getInstance().isMT2712()) {
                    url = HCNConstants.CAN_UPDATE_URL_HEAD + "MT2712_RELEASE/MT2712_CAN_Release.apk";
                } else if (SystemInfo.getInstance().isAC8227L()) {
                    url = HCNConstants.CAN_UPDATE_URL_HEAD + "can.apk";
                }
                Log.i(HCNConstants.TAG, "can url is " + url);
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(browserIntent);
                break;
        }
        return false;
    }

    private void startCanUpdateActivity(Context context, String platform) {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.putExtra("Title", "CAN APK");
        intent.putExtra("Package", "com.hcn.autocan");
        intent.putExtra("Changelog", platform + "_ChangeLog_Release.txt");
        intent.putExtra("Apk", platform + "_CAN_Release.apk");
        intent.putExtra("Version", platform + "_JSON_Release.json");
        intent.putExtra("Platform", platform + "_RELEASE");

        ComponentName cn = new ComponentName("com.hcn.appupdate", "com.hcn.appupdate.activity.MainActivity");
        intent.setComponent(cn);
        context.startActivity(intent);
    }

    public List<Element> initCarType(String file_name) {
        SAXReader reader = new SAXReader();
        InputStream in = null;
        Document document = null;
        try {
            in = getResources().getAssets().open(file_name);
        } catch (IOException e) {
            e.printStackTrace();
        }
        try {
            document = reader.read(in);

        } catch (DocumentException e) {
            e.printStackTrace();
        }
        try {
            in.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        Element root = document.getRootElement();
        List<Element> childElements = root.elements();

        document.clearContent();
        reader = null;
        document = null;
        return childElements;
    }

    public void dealCarType(List<Element> childElements, String item_name, ArrayList<TypeInfoItem> list_item) {
        if (item_name == null) {
            return;
        }
        if (childElements == null || childElements.size() <= 0) {
            return;
        }
        //此部分挪到后台 优先解析好
        for (int i = 0; i < childElements.size(); i++) {
            Element eTemp = childElements.get(i);
            if (item_name.equals(eTemp.getName())) {
                TypeInfoItem item = new TypeInfoItem();
                item.setItem_name(eTemp.getName());
                item.setItem_attribute_name(eTemp.attributeValue("name"));
                item.setItem_attribute_id(eTemp.attributeValue("id"));
                item.setItem_attribute_pid(eTemp.attributeValue("pid"));
                item.setItem_attribute_value(eTemp.attributeValue("value"));
                list_item.add(item);
            }
        }
    }

    /**
     * 通过 name 和属性id 匹配 到相关的pid 显示
     *
     * @param childElements
     * @param item_name
     * @param id
     * @param list_item
     */
    public void dealCarType(List<Element> childElements, String item_name, String id, ArrayList<TypeInfoItem> list_item) {
        if (item_name == null) {
            return;
        }
        if (childElements == null || childElements.size() <= 0) {
            return;
        }
        //此部分挪到后台 优先解析好
        for (int i = 0; i < childElements.size(); i++) {
            Element eTemp = childElements.get(i);
            if (item_name.equals(eTemp.getName()) && id.equals(eTemp.attributeValue("pid"))) {
                TypeInfoItem item = new TypeInfoItem();
                item.setItem_name(eTemp.getName());
                item.setItem_attribute_name(eTemp.attributeValue("name"));
                item.setItem_attribute_id(eTemp.attributeValue("id"));
                item.setItem_attribute_pid(eTemp.attributeValue("pid"));
                item.setItem_attribute_value(eTemp.attributeValue("value"));
                list_item.add(item);
            }
        }
    }

    private void dialog_change_cartype() {
        AlertDialog.Builder builder = new AlertDialog.Builder(CansetActivity.this, AlertDialog.THEME_HOLO_DARK);
        builder.setIcon(android.R.drawable.ic_dialog_alert);
        builder.setTitle(R.string.app_name);
        builder.setMessage(R.string.canset_tip);
        builder.setPositiveButton(R.string.OK,
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // TODO Auto-generated method stub
                        if (Build.VERSION.SDK_INT >= HCNConstants.VERSION_CODES.M) {
                            if (!Settings.System.canWrite(CansetActivity.this)) {
                                Intent intent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS,
                                        Uri.parse("package:" + getPackageName()));
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivityForResult(intent, 0x10);
                                return;
                            }
                        }
                        TypeInfoItem item_car_subtype = list_car_subtype.get(position);
                        String car_subtype_id = item_car_subtype.getItem_attribute_id();
                        String car_subtype_value = item_car_subtype.getItem_attribute_value();
                        String car_subtype_pid = item_car_subtype.getItem_attribute_pid();

                        Log.i(TAG, "click car type  id is " + car_subtype_id);
                        Log.i(TAG, "click  car_subtype_value is " + car_subtype_value);
                        Log.i(TAG, "click  car_subtype_pid is " + car_subtype_pid);
                        //协议厂
                        int company = Integer.valueOf(item_can_box.getItem_attribute_value());
                        String company_name = item_can_box.getItem_attribute_name();
                        String car_type_name = item_car_type.getItem_attribute_name();
                        String car_child_type_name = item_car_child_type.getItem_attribute_name();
                        String car_sub_type_key = item_car_subtype.getItem_attribute_id();
                        String can_msg = company_name + "->" + car_type_name + "->"  + car_sub_type_key;
                        Log.i(TAG, "can_msg is " + can_msg);
                        Settings.System.putString(getContentResolver(), HCNConstants.SETTINGS_CAN_MSG, can_msg);
                        Log.i(TAG, "company is " + company);
                        //唯一型号 id 对应 AutoCanBusType
                        int model = Integer.valueOf(car_subtype_value);
                        Log.i(TAG, "model is " + model);

                        Settings.System.putString(getContentResolver(), HConfig.can_type_settings, String.format(Locale.ENGLISH, "%d:%s", company, car_subtype_id));
                        Settings.System.putInt(getContentResolver(), HConfig.car_model_settings, model);
                        //方控类型  带协议的 方控类型为0x01
                        Settings.System.putInt(getContentResolver(), HConfig.swc_type_predefined, 0x01);

                        //clean radar and turn signal data of AC8257 when change carType
                        if (SystemInfo.getInstance().hasAVM()) {
                            cleanAVMData();
                        }
                        clearStatus();
                        //delay 1000ms when change car type ,the type may not be changed successfully if not delay .
                        Message msg = new Message();
                        msg.what = DELAY_CARTYPE_SET;
                        msg.arg1 = model;
                        myHandler.sendMessageDelayed(msg, 1500);
                    }
                });

        builder.setNegativeButton(R.string.Cancel,
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {

                    }
                });
        builder.show();
    }

    private void dealNoCarTypeDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(CansetActivity.this, AlertDialog.THEME_HOLO_DARK);
        builder.setIcon(android.R.drawable.ic_dialog_alert);
        builder.setTitle(R.string.app_name);
        builder.setMessage(R.string.canset_tip);
        builder.setPositiveButton(R.string.OK,
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // TODO Auto-generated method stub
                        if (Build.VERSION.SDK_INT >= HCNConstants.VERSION_CODES.M) {
                            if (!Settings.System.canWrite(CansetActivity.this)) {
                                Intent intent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS,
                                        Uri.parse("package:" + getPackageName()));
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivityForResult(intent, 0x10);
                                return;
                            }
                        }
                        //无协议的时候 除了型号 其他 默认值为0
                        String nodeId = "CVD1810_WJ";
                        if (SystemInfo.getInstance().isAC8257()) {
                            nodeId = "CVD1900_MD";
                        }
                        Settings.System.putString(getContentResolver(), HConfig.can_type_settings, String.format(Locale.ENGLISH, "%d:%s", 0, nodeId));
                        Settings.System.putInt(getContentResolver(), HConfig.car_model_settings, 0);
                        Settings.System.putInt(getContentResolver(), HConfig.swc_type_predefined, 0x00);
                        Settings.System.putString(getContentResolver(), HCNConstants.SETTINGS_CAN_MSG, item_can_box.getItem_attribute_name());
                        //delay 1000ms when change car type ,the type may not be changed successfully if not delay .
                        clearStatus();

                        Message msg = new Message();
                        msg.what = DELAY_CARTYPE_SET;
                        msg.arg1 = 0;
                        myHandler.sendMessageDelayed(msg, 1000);
                    }
                });

        builder.setNegativeButton(R.string.Cancel,
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {

                    }
                });
        builder.show();
    }
    public void clearStatus(){
        try {
            if(CanApp.GetInstance().getCanService()!=null) {
                CanApp.GetInstance().getCanService().updateAirMsg((new AIR()));
            }
        } catch (RemoteException e) {
            Log.i(TAG,"e "+e.getMessage());
        }
        Intent  intent_unbind_can=new Intent(HCNConstants.ACTION_UNBIND_CAN);
        CanApp.GetInstance().sendBroadcast(intent_unbind_can);
    }
    public void cleanAVMData() {
        String radar_default_distance = "151"; //隐藏雷达显示
        Utility.setSystemProperty(HCNConstants.AVM_LF_RADAR, radar_default_distance);
        Utility.setSystemProperty(HCNConstants.AVM_RF_RADAR, radar_default_distance);
        Utility.setSystemProperty(HCNConstants.AVM_LMF_RADAR, radar_default_distance);
        Utility.setSystemProperty(HCNConstants.AVM_RMF_RADAR, radar_default_distance);
        Utility.setSystemProperty(HCNConstants.AVM_LB_RADAR, radar_default_distance);
        Utility.setSystemProperty(HCNConstants.AVM_RB_RADAR, radar_default_distance);
        Utility.setSystemProperty(HCNConstants.AVM_LMB_RADAR, radar_default_distance);
        Utility.setSystemProperty(HCNConstants.AVM_RMB_RADAR, radar_default_distance);

        AvmContants.CAR_RAISE_ANGEL_DATA_FROM_0X7D = false;
        Utility.setSystemProperty(HCNConstants.AVM_TURN_RIGHT, "0");
        Utility.setSystemProperty(HCNConstants.AVM_TURN_LEFT, "0");
        Utility.setSystemProperty(HCNConstants.AVM_TURN_WARN, "0");

        Util.setProperties();
    }

    private boolean isOverSea() {
        boolean old_oversea_flag = Settings.System.getInt(getContentResolver(), "version_by_market", 0x00) == 0x01;
        boolean isOversea = Util.getProp("ro.com.google.gmsversion", "").length() > 0;
        if (old_oversea_flag || isOversea) {
            return true;
        }
        return false;
    }
}
