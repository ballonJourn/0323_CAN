package com.hcn.autocan.View.layout;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

/**
 * 该类用于动态构造 多个TextView 多个进度条 多个Button 等场景。
 * 适用于任意需要 批量设置进度或者按钮控制的场景。
 * 用法：
 * 在decoder 类 配置参数：
 * Created by lhr on 2019/11/13.
 */

public class CustomizedFragment  extends BaseFragment implements View.OnTouchListener,View.OnClickListener {

    private String TAG="CustomizedFragment_";
    private RelativeLayout layout_content;
    private CanDataBaseDecorder myDecoder;
    private TextView tv_title;
    @Override
    public void onClick(View view) {
        myDecoder.callBackCustomizedClick(view);
    }

    @Override
    public boolean onTouch(View view, MotionEvent motionEvent) {
        return false;
    }

    /**
     * 设置根布局资源id
     */
    @Override
    protected int setLayoutResouceId() {
        myDecoder= CanApp.GetInstance().getCanService().getBaseDecorder();

        return R.layout.layout_customized;
    }

    /**
     * 初始化View
     */
    @Override
    protected void initView() {

        layout_content=findViewById(R.id.layout_content);
        tv_title=findViewById(R.id.tv_title);
        myDecoder.setClick(this);
        myDecoder.setCustomizedLayout(layout_content);
    }

    /**
     * 初始化数据
     *
     * @param arguments 接收到的从其他地方传递过来的参数
     */
    @Override
    protected void initData(Bundle arguments) {

    }

    @Override
    public void Refresh(int type, int canID) {
        if(type!= CanBaseData.CanOilType)
            return;
        if(myDecoder!=null&&myDecoder.getCustomizedTitle()!=null) {
            tv_title.setText(myDecoder.getCustomizedTitle().getText()+"");
            tv_title.setTextSize(myDecoder.getCustomizedTitle().getTextSize());
        }
    }
}
