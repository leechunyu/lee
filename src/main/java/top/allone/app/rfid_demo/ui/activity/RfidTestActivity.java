package top.allone.app.rfid_demo.ui.activity;

import android.view.LayoutInflater;

import androidx.viewbinding.ViewBinding;

import top.allone.app.rfid_demo.R;
import top.allone.app.rfid_demo.base.BaseActivity;
import top.allone.app.rfid_demo.databinding.ActivityRfidTestBinding;
import top.allone.app.rfid_demo.utils.baseutils.BarcodeSanUtil;
import top.allone.app.rfid_demo.utils.baseutils.RfidUtil;

public class RfidTestActivity extends BaseActivity<ActivityRfidTestBinding> {
    @Override
    public int setLayoutresourceid() {
        return R.layout.activity_rfid_test;
    }

    @Override
    protected ActivityRfidTestBinding inflateViewBinding(LayoutInflater inflater) {
        return ActivityRfidTestBinding.inflate(inflater);
    }

    @Override
    public void init() {
        super.init();
    }

    @Override
    public void initListener() {
        super.initListener();

        binding.tvUpdate.setOnClickListener(v -> {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        RfidUtil.getInstance().initRfid();
                        BarcodeSanUtil.getInstance().initBarcodeDecoder();
                    } catch (Exception | Error e) {

                    }
                }
            }).start();
        });
    }
}
