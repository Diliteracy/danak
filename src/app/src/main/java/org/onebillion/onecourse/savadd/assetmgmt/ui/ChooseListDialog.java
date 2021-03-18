package org.onebillion.onecourse.savadd.assetmgmt.ui;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import org.onebillion.onecourse.BuildConfig;
import org.onebillion.onecourse.R;
import org.onebillion.onecourse.mainui.MainActivity;
import org.onebillion.onecourse.savadd.assetmgmt.dbstorage.AssetService;

import static android.content.Context.MODE_PRIVATE;

public class ChooseListDialog extends DialogFragment {
    AppCompatButton danakYek;
    AppCompatButton danakDo;
    AppCompatTextView message;
    View.OnClickListener onDanakYekClickListener;
    View.OnClickListener onDanakDoClickListener;

    private static ChooseListDialog instance;

    public static ChooseListDialog getInstance() {
        if (instance == null)
            instance = new ChooseListDialog();
        return instance;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        if (getDialog() != null)
            getDialog().requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCancelable(false);
        getDialog().setCanceledOnTouchOutside(false);

        View view = inflater.inflate(R.layout.fragment_choose_list, container, false);

        danakYek = view.findViewById(R.id.danakYek);
        danakDo = view.findViewById(R.id.danakDo);
        message = view.findViewById(R.id.message);

        danakYek.setOnClickListener(onDanakYekClickListener);
        danakDo.setOnClickListener(onDanakDoClickListener);

        SharedPreferences sharedPreferences = getContext().getSharedPreferences("chooseList", MODE_PRIVATE);
        boolean isAppUpdated =
                sharedPreferences.getBoolean("isAppUpdated", false);

        if (isAppUpdated) {
            danakYek.setText("ادامه داناک ۱");
            danakDo.setText("آغاز داناک ۲");
            message.setVisibility(View.VISIBLE);
        } else {
            danakYek.setText("آغاز داناک ۱");
            danakDo.setText("آغاز داناک ۲");
            message.setVisibility(View.INVISIBLE);
        }

        return view;
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null) {
            int width = ViewGroup.LayoutParams.MATCH_PARENT;
            int height = ViewGroup.LayoutParams.MATCH_PARENT;
            getDialog().getWindow().setLayout(width, height);
        }
    }

    public void setOnDanakYekClickListener(View.OnClickListener listener) {
        onDanakYekClickListener = listener;
    }

    public void setOnDanakDoClickListener(View.OnClickListener listener) {
        onDanakDoClickListener = listener;
    }
}
