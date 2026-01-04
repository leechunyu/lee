package top.allone.app.rfid_demo.ui.activity.cw;

import android.view.LayoutInflater;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.viewbinding.ViewBinding;

import com.scwang.smart.refresh.layout.api.RefreshLayout;
import com.scwang.smart.refresh.layout.listener.OnLoadMoreListener;
import com.scwang.smart.refresh.layout.listener.OnRefreshListener;

import java.util.ArrayList;
import java.util.List;

import cn.hutool.core.collection.CollUtil;
import top.allone.app.rfid_demo.R;
import top.allone.app.rfid_demo.base.BaseActivity;
import top.allone.app.rfid_demo.dao.entity.UserEntity;
import top.allone.app.rfid_demo.databinding.ActivityUpdateDarBinding;
import top.allone.app.rfid_demo.manager.UserEntityManager;
import top.allone.app.mylibrary.util.LogUtil;
import top.allone.app.rfid_demo.ui.activity.cw.UserAdapter;

public class UpdateActivity extends BaseActivity<ActivityUpdateDarBinding> {

    List<UserEntity> userEntities;
    private UserAdapter userAdapter;

    private UserEntityManager userEntityManager;
    private int page;
    private int size = 30;

    @Override
    public int setLayoutresourceid() {
        return R.layout.activity_update_dar;
    }

    @Override
    protected ActivityUpdateDarBinding inflateViewBinding(LayoutInflater inflater) {
        return ActivityUpdateDarBinding.inflate(inflater);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
//        userEntityManager.close();
    }

    @Override
    public void init() {
        super.init();
        userEntityManager = UserEntityManager.getInstance(this);

        userEntities = new ArrayList<>();
        binding.ryUpdate.setLayoutManager(new LinearLayoutManager(this));
        binding.ryUpdate.setAdapter(userAdapter = new UserAdapter(R.layout.item_user, userEntities));
    }

    @Override
    public void initData() {
        super.initData();

        getRecords(page);


    }

    @Override
    public void initListener() {
        super.initListener();
        binding.refreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                getRecords(page = 0);
            }
        });

        binding.refreshLayout.setOnLoadMoreListener(new OnLoadMoreListener() {
            @Override
            public void onLoadMore(@NonNull RefreshLayout refreshLayout) {
                getRecords(page);
            }
        });

        binding.tvUpdate.setOnClickListener(v -> {
            showLoading("正在删除...", false);
            userEntityManager.deleteAllUsers(new UserEntityManager.UserOperationCallback<Integer>() {
                @Override
                public void onSuccess(Integer result) {
                    runOnUiThread(() -> {
                        getRecords(page = 0);
                        hideLoading();
                    });

                }

                @Override
                public void onError(Exception e) {
                    runOnUiThread(() -> {
                        // 处理错误情况
                        if (page == 0 && binding.refreshLayout.isRefreshing()) {
                            binding.refreshLayout.finishRefresh(false);
                        } else if (page > 0) {
                            binding.refreshLayout.finishLoadMore(false);
                        }
                    });
                }
            });
        });

        binding.tvBack.setOnClickListener(v -> finishThis());
    }

    private void getRecords(int page) {

        LogUtil.e("page:" + page);

        userEntityManager.getUsersWithPagination(size, page * size, new UserEntityManager.UserListCallback() {
            @Override
            public void onSuccess(List<UserEntity> users) {

                runOnUiThread(() -> {
                    updateUI(users);
                });

            }

            @Override
            public void onError(Exception e) {
                // 处理错误情况
                if (page == 0 && binding.refreshLayout.isRefreshing()) {
                    binding.refreshLayout.finishRefresh(false);
                } else if (page > 0) {
                    binding.refreshLayout.finishLoadMore(false);
                }
            }
        });
    }

    private void updateUI(List<UserEntity> users) {
        if (CollUtil.isNotEmpty(users)) {
            if (page == 0) {
                binding.refreshLayout.resetNoMoreData();
                if (binding.refreshLayout.isRefreshing()) {
                    binding.refreshLayout.finishRefresh();
                }
                userEntities.clear();
                userEntities = users;
                userAdapter.setNewInstance(userEntities);
            } else {
                userEntities.addAll(users);
                userAdapter.notifyDataSetChanged();
                binding.refreshLayout.finishLoadMore();
            }

            page++;
        } else {
            if (page != 0) {
                binding.refreshLayout.finishLoadMoreWithNoMoreData();
            } else {
                userEntities.clear();
                userAdapter.notifyDataSetChanged();
            }
        }


    }
}
