package top.allone.app.rfid_demo.ui.activity.cw;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.viewholder.BaseViewHolder;

import java.util.Date;
import java.util.List;

import cn.hutool.core.date.DateUtil;
import top.allone.app.rfid_demo.R;

public class ResultBeanAdapter extends BaseQuickAdapter<EpcBean, BaseViewHolder> {

    public ResultBeanAdapter(int layoutResId, @Nullable List<EpcBean> data) {
        super(layoutResId, data);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder viewHolder, EpcBean epcBean) {
        viewHolder.setText(R.id.tvEpc, epcBean.getEpcHex())
                .setText(R.id.tvRemark, epcBean.getReMark())
                .setText(R.id.tvRTime, DateUtil.format(new Date(epcBean.getTimestamp()), "MM-dd HH:mm:ss"));

    }
}
