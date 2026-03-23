package com.hcn.autocan.View;

import android.view.Gravity;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ImageButton;

import com.hcn.autocan.R;

public class CanWarningWindow extends CanWindowBase{

    public int key_stil = 0;
    public int power_off = 0;
    public int oil_low = 0;
    public int release_hander = 0;
    public int high_temp = 0;
    public int light_off = 0;
    public int add_oil = 0;
    public int maintain = 0;
    public int over_speed =0;
    public int fixcar = 0;
    public int driver_belt = 0;
    public int passenger_belt = 0;
    //出门未关警报不做，会和车门信息弹窗重合
    
    public CanWarningWindow(int resource) {
        super();
        SetLayout(resource,Gravity.CENTER); 
        //add lhr shield door func:the default value is false.
        //shieldDoorInfo(); 
        //end
        ImageButton closedoorBtn = (ImageButton) mLayout.findViewById(R.id.closedoor);
        if (closedoorBtn != null) {
            closedoorBtn.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    //// TODO Auto-generated method stub
                    HideMsg();
                }
            });
        }
        
        
        if (isCanReUpdata) {
            
        }
        
    }
    
    @Override
    protected void Update() {
        // TODO Auto-generated method stub
        SetViewVisible(R.id.warn_key_still, (key_stil == 1));
        SetViewVisible(R.id.warn_power_off, (power_off == 1));
        SetViewVisible(R.id.warn_oil_low, (oil_low == 1));
        SetViewVisible(R.id.warn_hander, (release_hander == 1));
        SetViewVisible(R.id.warn_temp_high, (high_temp == 1));
        SetViewVisible(R.id.warn_light_off, (light_off == 1));
        SetViewVisible(R.id.warn_add_oil, (add_oil == 1));
        SetViewVisible(R.id.warn_maintain, (maintain == 1));
        SetViewVisible(R.id.warn_over_speed, (over_speed == 1));
        SetViewVisible(R.id.warn_fixcar, (fixcar == 1));
        SetViewVisible(R.id.warn_driver_belt, (driver_belt == 1));
        SetViewVisible(R.id.warn_passenger_belt, (passenger_belt == 1));
        
    }
    
    @Override
    public void SetViewVisible(int id, boolean bVisible) {
        if (mLayout != null) {
            View view = (View) mLayout.findViewById(id);
            if (view != null) {
                if (bVisible) {
                    view.setVisibility(View.VISIBLE);       
                } else {
                    view.setVisibility(View.GONE);
                }
            }
        }
    }

}
