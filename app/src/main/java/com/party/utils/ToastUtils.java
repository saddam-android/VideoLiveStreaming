package com.party.utils;

import android.content.Context;
import android.widget.Toast;

public class ToastUtils {

    /**
     * @param context
     * @param message
     * @return
     */
    public static void showToastShort(Context context, String message) {
        try {
            if (context!=null&&!StringUtils.isBlank(message))
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
