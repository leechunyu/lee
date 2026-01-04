package top.allone.app.rfid_demo.ui.activity.cw;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.viewholder.BaseViewHolder;

import java.util.List;

import top.allone.app.rfid_demo.R;
import top.allone.app.rfid_demo.ui.activity.cw.ModeBean;

public class ModeBeanAdapter extends BaseQuickAdapter<ModeBean, BaseViewHolder> {
    public ModeBeanAdapter(int layoutResId, @Nullable List<ModeBean> data) {
        super(layoutResId, data);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder viewHolder, ModeBean modeBean) {
        String portNames = "";
        for (PortBean bean : modeBean.getPortBeans()) {
            portNames = portNames + bean.getPortName() + " ";
        }
        viewHolder.setText(R.id.tv_mode_name, modeBean.getName())
                .setText(R.id.tvMark, portNames);


    }
}
