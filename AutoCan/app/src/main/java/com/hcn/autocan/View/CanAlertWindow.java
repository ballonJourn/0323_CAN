package com.hcn.autocan.View;

import android.view.Gravity;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ImageButton;
import android.widget.TextView;

import com.hcn.autocan.R;

public class CanAlertWindow extends CanWindowBase {
    public String alertStr;

    public CanAlertWindow(int resource) {
        super();
        SetLayout(resource, Gravity.CENTER);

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
    }

    @Override
    protected void Update() {
        // TODO Auto-generated method stub
        TextView alertText = (TextView) mLayout.findViewById(R.id.alertText);
        if (alertText == null) {
            return;
        }

        alertText.setText(alertStr);
    }
}
