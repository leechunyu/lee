package top.allone.app.rfid_demo.ui.activity.cw;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.viewholder.BaseViewHolder;

import java.util.Date;
import java.util.List;

import cn.hutool.core.date.DateUtil;
import top.allone.app.rfid_demo.R;
import top.allone.app.rfid_demo.dao.entity.UserEntity;

public class UserAdapter extends BaseQuickAdapter<UserEntity, BaseViewHolder> {

    public UserAdapter(int layoutResId, @Nullable List<UserEntity> data) {
        super(layoutResId, data);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder viewHolder, UserEntity userEntity) {
        viewHolder.setText(R.id.tvEpc, userEntity.getEpcHex())
                .setText(R.id.tvRemark, userEntity.getReMark())
                .setText(R.id.tvRTime, userEntity.getTimestamp() != null ? DateUtil.format(new Date(Long.parseLong(userEntity.getTimestamp())), "MM-dd HH:mm:ss") : "--");

    }
}
