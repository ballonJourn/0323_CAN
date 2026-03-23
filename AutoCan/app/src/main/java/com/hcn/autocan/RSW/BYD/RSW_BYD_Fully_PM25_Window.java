package com.hcn.autocan.RSW.BYD;

import android.view.Gravity;
import android.view.View;
import android.widget.ImageButton;

import com.hcn.autocan.View.CanWindowBase;
import com.hcn.autocan.R;

public class RSW_BYD_Fully_PM25_Window extends CanWindowBase {

    public RSW_BYD_Fully_PM25_Window(int resource){
        super();
        SetLayout(resource, Gravity.CENTER);
        ImageButton closeBtn = (ImageButton) mLayout.findViewById(R.id.rsw_pm25_window_close_btn);
        if(closeBtn != null){
            closeBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    HideMsg();
                }
            });
        }
    }


    @Override
    protected void Update() {

    }
}
