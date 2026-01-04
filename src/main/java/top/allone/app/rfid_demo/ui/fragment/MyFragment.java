package top.allone.app.rfid_demo.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;

import top.allone.app.rfid_demo.R;
import top.allone.app.rfid_demo.base.BaseFragment;
import top.allone.app.rfid_demo.databinding.FragmentAccountBinding;


public class MyFragment extends BaseFragment<FragmentAccountBinding> {

    public static MyFragment newInstance() {

        Bundle args = new Bundle();

        MyFragment fragment = new MyFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    protected FragmentAccountBinding inflateViewBinding(LayoutInflater inflater) {
        return FragmentAccountBinding.inflate(inflater);
    }

    @Override
    public int setLayoutresourceid() {
        return R.layout.fragment_account;
    }
}
