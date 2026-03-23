package com.hcn.keymap;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.util.SharedPreferencesUtil;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import java.util.ArrayList;


/**
 * Created by lhr on 2019/9/5.
 */
public class DoorMapActivity extends Activity implements  View.OnClickListener{
    private String TAG= MyContants.TAG+"DoorMapActivity->";
    private ListView listView_key;
    private Context mContext;
    private ArrayList<String> key_list=null;
    private SharedPreferencesUtil mSharedPreferencesUtil = null;
    private Button btn_clean_data;
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.key_map_layout);

        mContext=this;
        btn_clean_data=(Button)findViewById(R.id.btn_clean_data);
        btn_clean_data.setVisibility(View.VISIBLE);
        btn_clean_data.setOnClickListener(this);
        mSharedPreferencesUtil = new SharedPreferencesUtil(this);
        listView_key=(ListView)findViewById(R.id.listView_key);
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                DoorMapActivity.this, android.R.layout.simple_list_item_1, getResources().getStringArray(R.array.doop_map)
        );
        listView_key.setAdapter(adapter);
        listView_key.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                //记录需要映射的按键索引
                index_study=i;
                showList( getResources().getStringArray(R.array.doop_map));
            }
        });

    }

    private int index_study=-1;
    private AlertDialog.Builder builder;
    private void showList(String [] items) {
        builder = new AlertDialog.Builder(this)
                .setTitle(R.string.str_door_map)
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        mSharedPreferencesUtil.put("door_"+MyContants.DOOT_MAP[index_study][1],MyContants.DOOT_MAP[i][1]);
                    }
                });
        builder.create().show();
    }

    @Override
    public void onClick(View view) {
        switch(view.getId()){
            case R.id.btn_clean_data:
                showNormalDialog();
                break;
        }
    }
    private void cleanData(){
        for(int i=0;i<MyContants.DOOT_MAP.length;i++) {
            mSharedPreferencesUtil.put("door_" + MyContants.DOOT_MAP[i][1], -1);
        }
        CanDoorWindow door= CanApp.GetInstance().getCanService().getBaseDecorder().getDoorView();
        if(door!=null){
            door.cleanData();
        }
    }
    private void showNormalDialog(){
        final AlertDialog.Builder normalDialog =
                new AlertDialog.Builder(DoorMapActivity.this);
        normalDialog.setTitle(R.string.hw_bk_set_reset);
        normalDialog.setMessage(R.string.str_key_reset);
        normalDialog.setPositiveButton(R.string.hw_bk_set_sure,
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        cleanData();
                    }
                });
        normalDialog.setNegativeButton(R.string.hw_bk_cancle,
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {

                    }
                });
        normalDialog.show();
    }
}
