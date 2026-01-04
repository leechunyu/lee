package top.allone.app.rfid_demo.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;

import top.allone.app.rfid_demo.R;
import top.allone.app.rfid_demo.base.BaseFragment;
import top.allone.app.rfid_demo.databinding.FragmentHomeBinding;


public class HomeFragment extends BaseFragment<FragmentHomeBinding> {

    public static HomeFragment newInstance() {

        Bundle args = new Bundle();

        HomeFragment fragment = new HomeFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public int setLayoutresourceid() {
        return R.layout.fragment_home;
    }

    @Override
    protected FragmentHomeBinding inflateViewBinding(LayoutInflater inflater) {
        return FragmentHomeBinding.inflate(inflater);
    }
}
