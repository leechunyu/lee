package top.allone.app.rfid_demo.ui.adapter;

import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentActivity;

import com.bumptech.glide.load.model.GlideUrl;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.viewholder.BaseViewHolder;

import java.util.List;

import cn.hutool.core.util.StrUtil;
import top.allone.app.rfid_demo.R;
import top.allone.app.rfid_demo.bean.GoodsBean;
import top.allone.app.mylibrary.util.AndroidUtil;
import top.allone.app.mylibrary.util.image.ImageUtil;

public class GoodsAdapter extends BaseQuickAdapter<GoodsBean, BaseViewHolder> {
    public GoodsAdapter(int layoutResId, @Nullable List<GoodsBean> data) {
        super(layoutResId, data);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder viewHolder, GoodsBean goodsBean) {
        viewHolder.setText(R.id.goodsName, AndroidUtil.getValue(goodsBean.getProdName(), ""))
                .setText(R.id.tvNum, goodsBean.getQuantity() + "")
                .setText(R.id.tvPrice, "$" + AndroidUtil.getValue(goodsBean.getPrice(), "0"));

        ImageView imageView = viewHolder.getView(R.id.goodsIm);
        if (StrUtil.isNotEmpty(goodsBean.getMainPic())) {
            ImageUtil.showActivityImage((FragmentActivity) getContext(), goodsBean.getMainPic(), imageView);
        }


    }
}
