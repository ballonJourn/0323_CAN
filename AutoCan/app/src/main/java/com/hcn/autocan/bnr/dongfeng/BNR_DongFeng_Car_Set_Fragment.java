package com.hcn.autocan.bnr.dongfeng;


import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;

/**
 * A simple {@link Fragment} subclass.
 */
public class BNR_DongFeng_Car_Set_Fragment extends BaseFragment  {

    private Button turn_to_turn_side_view,automatic_conversion_perspective;
    private CanDataBaseDecorder decorder;

    public BNR_DongFeng_Car_Set_Fragment() {

    }

    @Override
    protected int setLayoutResouceId() {
        decorder= CanApp.GetInstance().getCanService().getBaseDecorder();
        return R.layout.fragment_bnr__dong_feng_car_set;
    }

    @Override
    protected void initView() {
        turn_to_turn_side_view = findViewById(R.id.turn_to_turn_side_view);
        automatic_conversion_perspective = findViewById(R.id.automatic_conversion_perspective);

        turn_to_turn_side_view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(getString(R.string.bnr_dong_feng_close).contentEquals(turn_to_turn_side_view.getText())){
                    turn_to_turn_side_view.setText(R.string.bnr_dong_feng_open);
                    byte[] pData = new byte[3];
                    pData[0] = (byte) 0x8B;
                    pData[1] = 0x01;
                    pData[2] = 0x01;
                    decorder.sendCmdToCan(pData, pData.length);
                }else {
                    turn_to_turn_side_view.setText(R.string.bnr_dong_feng_close);
                    byte[] pData = new byte[3];
                    pData[0] = (byte) 0x8B;
                    pData[1] = 0x01;
                    pData[2] = 0x00;
                    decorder.sendCmdToCan(pData, pData.length);
                }
            }
        });

        automatic_conversion_perspective.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {

                switch (event.getAction()) {

                    case MotionEvent.ACTION_DOWN: {
                        byte[] pData = new byte[3];
                        pData[0] = (byte) 0x8C;
                        pData[1] = 0x01;
                        pData[2] = 0x01;
                        decorder.sendCmdToCan(pData, pData.length);
                        automatic_conversion_perspective.setText(getString(R.string.bnr_down));
                    }

                    break;

                    case MotionEvent.ACTION_UP: {
                        byte[] pData = new byte[3];
                        pData[0] = (byte) 0x8C;
                        pData[1] = 0x01;
                        pData[2] = 0x00;
                        decorder.sendCmdToCan(pData, pData.length);
                        automatic_conversion_perspective.setText(getString(R.string.bnr_up));
                    }

                    break;
                }

                return false;
            }
        });
    }

    @Override
    protected void initData(Bundle arguments) {

    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if(!hidden) {
            updateUI();
        }
    }


    @Override
    public void Refresh(int type, int canID) {
        if (type == CanBaseData.CanSetUIType1) {
            updateUI();
        }
    }

    private void updateUI() {

    }
}
