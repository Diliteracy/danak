package org.onebillion.onecourse.mainui.menu;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatImageButton;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.onebillion.onecourse.R;
import org.onebillion.onecourse.core.database.entity.UserWithActivenessEntity;
import org.onebillion.onecourse.mainui.activity.MainActivity;
import org.onebillion.onecourse.mainui.controller.SessionController;

import java.util.ArrayList;
import java.util.List;

public class UserMenu extends DialogFragment implements IUserMenu {
    public static String ClassName = "UserMenu";
    private static UserMenu instance;
    private List<UserWithActivenessEntity> users = new ArrayList<>();
    private long currentUserId = -1;
    private OnUserSelectListener onUserSelectListener;
    private OnSaveButtonClickListener onSaveButtonClickListener;
    private UserListAdapter adapter;
    private AppCompatImageButton backButton;

    public static UserMenu getInstance() {
        if (instance == null)
            instance = new UserMenu();
        return instance;
    }

    @Override
    public void open(int buttonFlags, String parameters) {
        if (MainActivity.mainActivity.getSupportFragmentManager()
                .findFragmentByTag(ClassName) == null) {
            getInstance().show(MainActivity.mainActivity.getSupportFragmentManager(), ClassName);
        }
    }

    @Override
    public void close(Runnable success) {
        dismiss();
        MainActivity.mainActivity.getSupportFragmentManager()
                .beginTransaction().remove(getInstance()).commit();
        success.run();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        if (getDialog() != null)
            getDialog().requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCancelable(false);
        getDialog().setCanceledOnTouchOutside(false);
        getDialog().getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        View root = inflater.inflate(R.layout.fragment_user_menu, container, false);

        // back button
        backButton = root.findViewById(R.id.back_button);
        backButton.setOnClickListener((view) ->
                SessionController.getInstance().onBackButtonClicked(ClassName));

        // form title
        AppCompatTextView formTitle = root.findViewById(R.id.form_title);

        // form edit texts
        AppCompatEditText formFirstName = root.findViewById(R.id.form_first_name);
        AppCompatEditText formLastName = root.findViewById(R.id.form_last_name);

        // form save button
        AppCompatButton formSaveButton = root.findViewById(R.id.form_save);
        formSaveButton.setOnClickListener((view) -> {
            onSaveButtonClickListener.onClick(
                    currentUserId,
                    formFirstName.getText().toString(),
                    formLastName.getText().toString()
            );
            formFirstName.setEnabled(false);
            formLastName.setEnabled(false);
            formSaveButton.setEnabled(false);
            formTitle.setText("");
            formFirstName.setText("");
            formLastName.setText("");
        });

        // add button
        AppCompatButton addButton = root.findViewById(R.id.add_user);
        addButton.setOnClickListener((view) -> {
            currentUserId = -1;
            formTitle.setText("افزودن کاربر");
            formFirstName.setEnabled(true);
            formLastName.setEnabled(true);
            formSaveButton.setEnabled(true);
            formFirstName.setText("");
            formLastName.setText("");
        });

        // recycler view
        RecyclerView recyclerView = root.findViewById(R.id.user_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        recyclerView.addItemDecoration(new DividerItemDecoration(getActivity(),
                DividerItemDecoration.VERTICAL));
        adapter = new UserListAdapter(new UserListAdapter.DiffCallback());
        adapter.setOnItemClickListener((index) -> {
            UserWithActivenessEntity item = users.get(index);
            currentUserId = item.getUserEntity().getId();

            formTitle.setText("ویرایش کاربر");
            formFirstName.setEnabled(true);
            formLastName.setEnabled(true);
            formSaveButton.setEnabled(true);
            formFirstName.setText(item.getUserEntity().getFirstName());
            formLastName.setText(item.getUserEntity().getLastName());

            onUserSelectListener.onSelect(currentUserId);
        });
        recyclerView.setAdapter(adapter);
        adapter.submitList(users);

        SessionController.getInstance().onSectionStarted(ClassName);

        return root;
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null) {
            Window window = getDialog().getWindow();
            int width = ViewGroup.LayoutParams.MATCH_PARENT;
            int height = ViewGroup.LayoutParams.MATCH_PARENT;
            window.setLayout(width, height);
            window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                    WindowManager.LayoutParams.FLAG_FULLSCREEN);
            int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_FULLSCREEN |
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
            window.getDecorView().setSystemUiVisibility(uiOptions);
            window.getDecorView().setOnSystemUiVisibilityChangeListener((l) -> {
                window.getDecorView().setSystemUiVisibility(uiOptions);
            });
        }
    }

    @Override
    public void setUsers(List<UserWithActivenessEntity> users) {
        this.users = users;
        adapter.submitList(users);
    }

    @Override
    public void setBackButtonVisibility(boolean visible) {
        backButton.setVisibility(visible ? View.VISIBLE : View.INVISIBLE);
    }

    @Override
    public void setOnUserSelectListener(OnUserSelectListener onUserSelectListener) {
        this.onUserSelectListener = onUserSelectListener;
    }

    @Override
    public void setOnSaveButtonClickListener(OnSaveButtonClickListener action) {
        this.onSaveButtonClickListener = action;
    }
}
