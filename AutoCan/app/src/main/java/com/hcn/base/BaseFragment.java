package com.hcn.base;

import com.hcn.autocan.activity.CanActivity;

import android.R.integer;
import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentActivity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

public abstract class BaseFragment extends Fragment {
	/**
     * 贴附的activity
     */
    protected CanActivity mActivity;
    protected LayoutInflater mInflater;

    /**
     * 根view
     */
    protected View mRootView;

    /**
     * 是否对用户可见
     */
    protected boolean mIsVisible;
    /**
     * 是否加载完成
     * 当执行完oncreatview,View的初始化方法后即为true
     */
    protected boolean mIsPrepare;

    @Override
    public void onAttach(Activity context)
    {
        super.onAttach(context);

        mActivity = (CanActivity) getActivity();
    }

    @Override
    @Nullable
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState)
    {
    	mInflater=inflater;
        mRootView = inflater.inflate(setLayoutResouceId(), container, false);

        initView();
        
        initData(getArguments());
        mIsPrepare = true;

        onLazyLoad();

        setListener();

        return mRootView;
    }
    /**
     * 设置根布局资源id
     * @return
     */
    protected abstract int setLayoutResouceId();
    /**
     * 初始化View
     */
    protected abstract void initView();
    
    /**
     * 初始化数据
     * @param arguments 接收到的从其他地方传递过来的参数
     */
    protected abstract void initData(Bundle arguments);
    
    /**
     * 系统按键
     */
  	public boolean OnSystemKeyDown(int keyCode, KeyEvent event){
  		return false;
  	}
  	
    /**
     * 设置监听事件
     */
    protected void setListener()
    {

    }

    @Override
    public void setUserVisibleHint(boolean isVisibleToUser)
    {
        super.setUserVisibleHint(isVisibleToUser);

        this.mIsVisible = isVisibleToUser;

        if (isVisibleToUser)
        {
            onVisibleToUser();
        }
    }

    /**
     * 用户可见时执行的操作
     */
    protected void onVisibleToUser()
    {
        if (mIsPrepare && mIsVisible)
        {
            onLazyLoad();
        }
    }

    /**
     * 懒加载，仅当用户可见切view初始化结束后才会执行
     */
    protected void onLazyLoad()
    {

    }

    @SuppressWarnings("unchecked")
    protected <T extends View> T findViewById(int id)
    {
        if (mRootView == null)
        {
            return null;
        }

        return (T) mRootView.findViewById(id);
    }
    
    public abstract void Refresh(int type,int canID);
    Handler mUIHandler = new Handler(){
    	public void handleMessage(android.os.Message msg) {
    		
    		if (msg.what == 6666) {
    			RefreshInfo info = (RefreshInfo) msg.obj;
    			Refresh(info.type,info.canID);
			}
    	};
    };
    class RefreshInfo{
    	public int type = 0;
    	public int canID = 0;
    };
    public void RefreshUI(int type,int canID){
    	Message message = new Message();
    	RefreshInfo info = new RefreshInfo();
    	info.type = type;
    	info.canID = canID;
    	message.obj = info;
    	message.what = 6666;
    	mUIHandler.sendMessage(message);
    }
}
