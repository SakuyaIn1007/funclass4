package com.example.funclass2.utils;

import android.content.Context;
import android.util.Log;

import com.example.funclass2.utils.GestureListener;

/**
 * 继承GestureListener，重写left和right方法
 */

public class MyGestureListener extends GestureListener {
    public MyGestureListener(Context context) {
        super(context);
    }

    @Override
    public boolean left() {
        Log.e("testttt", "向左滑");
        return super.left();

    }
    @Override
    public boolean right() {
        Log.e("testttt", "向右滑");
        return super.right();

    }

}
