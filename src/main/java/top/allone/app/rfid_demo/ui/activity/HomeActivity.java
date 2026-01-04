package top.allone.app.rfid_demo.ui.activity;

import android.text.TextPaint;
import android.view.LayoutInflater;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

import top.allone.app.rfid_demo.base.BaseActivity;
import top.allone.app.rfid_demo.databinding.ActivityHomeBinding;
import top.allone.app.rfid_demo.ui.adapter.HomePageAdapter;
import top.allone.app.rfid_demo.ui.fragment.AppsFragment;
import top.allone.app.rfid_demo.ui.fragment.HomeFragment;
import top.allone.app.rfid_demo.ui.fragment.MyFragment;
import top.allone.app.rfid_demo.R;


public class HomeActivity extends BaseActivity<ActivityHomeBinding> {
    private List<Fragment> fragments;
    private List<String> titleBeans;
    private HomePageAdapter homePageAdapter;

    @Override
    public int setLayoutresourceid() {
        return R.layout.activity_home;
    }

    @Override
    protected ActivityHomeBinding inflateViewBinding(LayoutInflater inflater) {
        return ActivityHomeBinding.inflate(inflater);
    }

    @Override
    public void init() {
        super.init();
        fragments = new ArrayList<>();

        fragments.add(HomeFragment.newInstance());
        fragments.add(AppsFragment.newInstance());
        fragments.add(MyFragment.newInstance());

        titleBeans = new ArrayList<>();
        titleBeans.add(getString(R.string.home_tab));
        titleBeans.add(getString(R.string.apps_tab));
        titleBeans.add(getString(R.string.account_tab));


        homePageAdapter = new HomePageAdapter(getSupportFragmentManager(), titleBeans, fragments, this);
        binding.viewPager.setAdapter(homePageAdapter);
        binding.viewPager.setOffscreenPageLimit(titleBeans.size());
        binding.tabLayout.setupWithViewPager(binding.viewPager);

        for (int i = 0; i < binding.tabLayout.getTabCount(); i++) {
            TabLayout.Tab tab = binding.tabLayout.getTabAt(i);
            tab.setCustomView(homePageAdapter.getTabView(i, i == 0 ? true : false));
        }

        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getCustomView() != null) {
                    TextView textView = tab.getCustomView().findViewById(R.id.tv_tab_title);
                    textView.setText(titleBeans.get(tab.getPosition()));

                    textView.setTextColor(ContextCompat.getColor(HomeActivity.this, top.allone.app.mylibrary.R.color.blue));
                    TextPaint paint = textView.getPaint();
                    paint.setFakeBoldText(true);

                    ImageView imageView = tab.getCustomView().findViewById(R.id.im_tab_ic);
                    imageView.setImageResource(homePageAdapter.iconSelected[tab.getPosition()]);
                }


            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
                TextView textView = tab.getCustomView().findViewById(R.id.tv_tab_title);
                textView.setText(titleBeans.get(tab.getPosition()));

                textView.setTextColor(ContextCompat.getColor(HomeActivity.this, top.allone.app.mylibrary.R.color.text_gray_666));
                TextPaint paint = textView.getPaint();
                paint.setFakeBoldText(false);

                ImageView imageView = tab.getCustomView().findViewById(R.id.im_tab_ic);
                imageView.setImageResource(homePageAdapter.iconUnSelected[tab.getPosition()]);


            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });


    }
}
