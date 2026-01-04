package top.allone.app.rfid_demo.utils.baseutils;

import cn.hutool.core.util.StrUtil;

import top.allone.app.mylibrary.util.JsonUtil;
import top.allone.app.mylibrary.util.LogUtil;
import top.allone.app.mylibrary.util.SpUtil;
import top.allone.app.mylibrary.util.http.HttpMode;
import top.allone.app.mylibrary.util.http.HttpSender;
import top.allone.app.mylibrary.util.http.callback.StringCallback;
import top.allone.app.rfid_demo.bean.HandeldInfoBean;
import top.allone.app.rfid_demo.common.Constants;
import top.allone.app.rfid_demo.common.MyUrl;

public class DataUtils {
    public static void getMerchantInfo() {
        HttpSender.getInstance()
                .setUrl(MyUrl.handeldInfo)
                .setHttpMode(HttpMode.GET)
                .setCallback(new StringCallback() {
                    @Override
                    public void onResponse(String response) {
                        super.onResponse(response);
                        LogUtil.e("获取的数据：" + response);
                        if (StrUtil.isBlank(response)) return;
                        HandeldInfoBean infoBean = JsonUtil.json2Bean(response, HandeldInfoBean.class);

                        SpUtil.put(Constants.MERCHANT_INFO, response);


                    }

                    @Override
                    public void onAfter() {
                        super.onAfter();
                        LogUtil.e("获取的数据：" + "onAfter");
                    }


                }).send();
    }

    public static HandeldInfoBean getMerchantInfoBean() {
        String info = SpUtil.get(Constants.MERCHANT_INFO);
        if (StrUtil.isBlank(info)) return null;
        return JsonUtil.json2Bean(info, HandeldInfoBean.class);
    }
}
