package com.hcn.util;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.widget.ProgressBar;
import com.hcn.autocan.CanApp;
import java.lang.reflect.Method;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Utility {
	
	public static void setProgressDrawable(ProgressBar bar,int resId) {
        Drawable layerDrawable = bar.getResources().getDrawable(resId);
        Drawable d = getMethod("tileify", bar, new Object[] { layerDrawable, false });
        bar.setProgressDrawable(d);
    }
    
    private static Drawable getMethod(String methodName, Object o, Object[] paras) {
        Drawable newDrawable = null;
        try {
            Class<?> c[] = new Class[2];
            c[0] = Drawable.class;
            c[1] = boolean.class;
            Method method = ProgressBar.class.getDeclaredMethod(methodName, c);
            method.setAccessible(true);
            newDrawable = (Drawable) method.invoke(o, paras);
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        return newDrawable;
    }
	
	public static String getSystemProperty(String property, String defaultValue) {
		String ret = null;
		try {
			Class<?> SystemProperties = Class
					.forName("android.os.SystemProperties");
			Method get = SystemProperties.getMethod("get", String.class,
					String.class);
			Object[] params = new Object[] { new String(property), defaultValue };
			ret = (String) (get.invoke(SystemProperties, params));
		} catch (Exception ignore) {
		}
		return ret;
	}

	public static void setSystemProperty(String property, String value) {
		try {
			Class<?> SystemProperties = Class
					.forName("android.os.SystemProperties");
			Method set = SystemProperties.getMethod("set", String.class,
					String.class);
			Object[] params = new Object[] { new String(property), value };
			set.invoke(SystemProperties, params);
		} catch (Exception ignore) {
		}
	}
	
	public static boolean isNumeric(String str){ 
		   Pattern pattern = Pattern.compile("[0-9]*"); 
		   Matcher isNum = pattern.matcher(str);
		   if( !isNum.matches() ){
		       return false; 
		   } 
		   return true; 
		}
	
	
	
	
	public static String getCutString(String txtTitle,Paint paint,int width){ 
		   //Log.d("xcj", "----------------------getCutString  txtTitle="+txtTitle);
		   String strRes=txtTitle;
		   Rect textRect =null;
		   boolean bingo=false;
		   for (int i = txtTitle.length(); i > 0; i--) {
			   textRect = new Rect();
			   strRes=txtTitle.substring(0, i);
			   if (bingo) {
				   strRes+="...";
			   }
			   paint.getTextBounds(strRes, 0, strRes.length(), textRect); 
			   if (textRect.width() <= width) { 
				   Log.d("xcj", "-------------- no long getCutString  strRes="+strRes);
			  	   break;
			   }  
			   //Log.d("xcj", "--------------bingo getCutString  strRes="+strRes);
			   if (!bingo) {
				   bingo=true;
			   }
		   } 
		   return strRes; 
	 }
	/**
	 *  ℃ to ℉
	 * @param c   ℃
	 * @return
	 */
	public static float getCtoF(float c){ 
	           float tp=(c*1.8f+ 32); 
		   return tp; 
	}

	public static void runRadioApp(String packageName, String className, String key, int value) {
//		Log.d("Utility", "RunApp:" + packageName + "--" + className);
		PackageInfo pi;
		try {
			PackageManager pManager = CanApp.GetInstance()
					.getApplicationContext().getPackageManager();
			pi = pManager.getPackageInfo(packageName, 0);
			Intent resolveIntent = new Intent(Intent.ACTION_MAIN, null);
			// resolveIntent.addCategory(Intent.CATEGORY_LAUNCHER);
			resolveIntent.setPackage(pi.packageName);
			List<ResolveInfo> apps = pManager.queryIntentActivities(
					resolveIntent, 0);
			ResolveInfo ri = apps.iterator().next();
			if (ri != null) {
				String pName = ri.activityInfo.packageName;
				String cName = ri.activityInfo.name;

				Intent intent = new Intent(Intent.ACTION_MAIN);
				intent.addCategory(Intent.CATEGORY_LAUNCHER);
				intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

				Bundle bundle = new Bundle();
				bundle.putInt(key, value);
				intent.putExtras(bundle);
				ComponentName cn = new ComponentName(pName, cName);
				intent.setComponent(cn);

				CanApp.GetInstance().getApplicationContext().startActivity(intent);
			}
		} catch (PackageManager.NameNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	public static boolean isAppInstalled(Context context, String packageName) {
		PackageManager packageManager = context.getPackageManager();
		try {
			packageManager.getPackageInfo(packageName, PackageManager.GET_ACTIVITIES);
			return true;
		} catch (PackageManager.NameNotFoundException e) {
			return false;
		}
	}

}
