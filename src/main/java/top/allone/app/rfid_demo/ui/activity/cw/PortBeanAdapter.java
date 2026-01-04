package top.allone.app.rfid_demo.ui.activity.cw;

import android.view.View;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.viewholder.BaseViewHolder;

import java.util.List;

import top.allone.app.rfid_demo.R;
import top.allone.app.mylibrary.util.LogUtil;
import top.allone.app.rfid_demo.ui.activity.cw.PortBean;

public class PortBeanAdapter extends BaseQuickAdapter<PortBean, BaseViewHolder> {
    public PortBeanAdapter(int layoutResId, @Nullable List<PortBean> data) {
        super(layoutResId, data);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder viewHolder, PortBean portBean) {
        viewHolder.setText(R.id.tvName, portBean.getPortName());
        ImageView rb = viewHolder.getView(R.id.rb);
        if (portBean.getStatus() == 1) {
            rb.setVisibility(View.VISIBLE);
            rb.setImageDrawable(ContextCompat.getDrawable(getContext(), R.mipmap.ic_chose_si));
        } else if (portBean.getStatus() == 0) {
            rb.setVisibility(View.VISIBLE);
            rb.setImageDrawable(ContextCompat.getDrawable(getContext(), R.mipmap.no_chose));
        } else {
            rb.setVisibility(View.GONE);
        }
        rb.setOnClickListener(v -> {
            if (portBean.getStatus() == 1) {
                portBean.setStatus(0);
            } else {
                portBean.setStatus(1);
            }

            if (portBean.getStatus() == 1) {
                rb.setImageDrawable(ContextCompat.getDrawable(getContext(), R.mipmap.ic_chose_si));
            } else {
                rb.setImageDrawable(ContextCompat.getDrawable(getContext(), R.mipmap.no_chose));

            }
        });

    }
}
