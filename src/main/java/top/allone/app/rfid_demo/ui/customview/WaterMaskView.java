package top.allone.app.rfid_demo.ui.customview;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.RelativeLayout;
import android.widget.TextView;

import top.allone.app.rfid_demo.R;


/**
 * 自定义水印view
 */
public class WaterMaskView extends RelativeLayout {

    private TextView tv_date;
    private TextView tv_ebh;
    private TextView tv_stationName;
    private TextView tv_long;
    private TextView tv_lat;
    private TextView tv_address;


    public WaterMaskView(Context context) {
        this(context, null);
    }

    public WaterMaskView(Context context, AttributeSet attrs) {
        super(context, attrs);
        LayoutInflater.from(context).inflate(R.layout.layout_watermask, this, true);
        tv_date = (TextView) findViewById(R.id.tv_date);
        tv_ebh = (TextView) findViewById(R.id.tv_ebh);
        tv_stationName = (TextView) findViewById(R.id.tv_stationName);
        tv_long = (TextView) findViewById(R.id.tv_long);
        tv_lat = (TextView) findViewById(R.id.tv_lat);
        tv_address = (TextView) findViewById(R.id.tv_address);

    }

    public void setInfoDate(String content) {
        tv_date.setText(content);
    }

    public void setEbh(String content) {
        tv_ebh.setText(content);
    }

    public void setInfoAddress(String content) {
        tv_address.setText(content);
    }

    public void setInfoLat(String content) {
        tv_lat.setText(content);
    }

    public void setInfoLon(String content) {
        tv_long.setText(content);
    }

    public void setInfoStationName(String content) {
        tv_stationName.setText(content);
    }

}