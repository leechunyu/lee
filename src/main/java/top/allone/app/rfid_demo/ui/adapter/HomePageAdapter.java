package top.allone.app.rfid_demo.ui.adapter;

import android.content.Context;
import android.text.TextPaint;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import java.util.List;

import top.allone.app.rfid_demo.R;


public class HomePageAdapter extends FragmentPagerAdapter {

    private List<String> titles;
    private Context context;
    private List<Fragment> fragments;
    public int[] iconSelected = {
            R.drawable.ic_home_selected,
            R.drawable.ic_apps_selscted,
            R.drawable.ic_user_selected
    };

    public int[] iconUnSelected = {
            R.drawable.ic_home,
            R.drawable.ic_apps,
            R.drawable.ic_user
    };

    public HomePageAdapter(@NonNull FragmentManager fm, List<String> titles, List<Fragment> fragments, Context context) {
        super(fm);
        this.titles = titles;
        this.fragments = fragments;
        this.context = context;
    }

    public View getTabView(int position, boolean isSelected) {
        View view = LayoutInflater.from(context).inflate(R.layout.home_tabview, null);


        TextView textView = view.findViewById(R.id.tv_tab_title);
        textView.setText(titles.get(position));


        textView.setTextColor(ContextCompat.getColor(context, isSelected ? top.allone.app.mylibrary.R.color.blue : top.allone.app.mylibrary.R.color.gray));
        TextPaint paint = textView.getPaint();
        paint.setFakeBoldText(isSelected);

        ImageView imageView = view.findViewById(R.id.im_tab_ic);
        imageView.setImageResource(isSelected ? iconSelected[position] : iconUnSelected[position]);

        LinearLayout ll_tab = view.findViewById(R.id.ll_tab);


        return view;
    }

    @NonNull
    @Override
    public Fragment getItem(int position) {
        return fragments.get(position);
    }

    @Override
    public int getCount() {
        return titles.size();
    }
}
