package top.allone.app.rfid_demo.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;

import top.allone.app.rfid_demo.R;
import top.allone.app.rfid_demo.base.BaseFragment;
import top.allone.app.rfid_demo.databinding.FragmentAppsBinding;


public class AppsFragment extends BaseFragment<FragmentAppsBinding> {
    public static AppsFragment newInstance() {

        Bundle args = new Bundle();

        AppsFragment fragment = new AppsFragment();
        fragment.setArguments(args);
        return fragment;
    }


    @Override
    protected FragmentAppsBinding inflateViewBinding(LayoutInflater inflater) {
        return FragmentAppsBinding.inflate(inflater);
    }

    @Override
    public int setLayoutresourceid() {
        return R.layout.fragment_apps;
    }
}
