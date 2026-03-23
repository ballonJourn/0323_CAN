package com.hcn.keymap;

import com.hcn.autocan.R;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.SharedPreferencesUtil;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import java.util.ArrayList;

import static android.carsource.McuConstant.K_RANDOM;

/**
 * Created by lhr on 2019/9/5.
 */
public class KeyMapActivity extends Activity{
    private String TAG= MyContants.TAG+"KeyMapActivity->";
    private ListView listView_key;
    private Context mContext;
    private ArrayList<String> key_list=null;
    private SharedPreferencesUtil mSharedPreferencesUtil = null;
    //用于listView 索引对应的键值 
    private int map_key[][]={{0,OpandoraKeyIndex.KEY_POWER},
            {1,OpandoraKeyIndex.KEY_MUTE},
            {2,OpandoraKeyIndex.KEY_SEEK_DOWN},
            {3,OpandoraKeyIndex.KEY_SEEK_UP},
            {4,OpandoraKeyIndex.KEY_VOL_ADD},
            {5,OpandoraKeyIndex.KEY_VOL_DEC},
            {6,OpandoraKeyIndex.KEY_UICC_HOME},
            {7,OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE},
            {8,OpandoraKeyIndex.KEY_CALL_ON},
            {9,OpandoraKeyIndex.KEY_CALL_OFF},
            {10,OpandoraKeyIndex.KEY_MODE},
            {11,OpandoraKeyIndex.KEY_BAND},
            {12,OpandoraKeyIndex.KEY_RETURN},
            {13,K_RANDOM},
            {14,OpandoraKeyIndex.KEY_REPEAT},
            {15,OpandoraKeyIndex.KEY_EQ},
            {16,OpandoraKeyIndex.KEY_NAV},
            {17,OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP},
            {18,OpandoraKeyIndex.KEY_UICC_AUX},
            {19,OpandoraKeyIndex.KEY_MENU},

    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.key_map_layout);
        mContext=this;
        mSharedPreferencesUtil = new SharedPreferencesUtil(this);
        listView_key=(ListView)findViewById(R.id.listView_key);
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                KeyMapActivity.this, android.R.layout.simple_list_item_1, getResources().getStringArray(R.array.key_map)
        );
        listView_key.setAdapter(adapter);
        listView_key.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                //记录需要映射的按键索引
                index_study=i;
                showList( getResources().getStringArray(R.array.sub_key_map));
            }
        });
    }

    private int index_study=-1;
    private AlertDialog.Builder builder;
    private void showList(String [] items) {
        builder = new AlertDialog.Builder(this)
                .setTitle(R.string.str_key_map_to)
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        //将映射值 写到对应的 sp 。sp 用key_map_按键值 命名。
                        mSharedPreferencesUtil.put("key_map_"+map_key[index_study][1],map_key[i][1]);
                    }
                });
        builder.create().show();
    }
}
