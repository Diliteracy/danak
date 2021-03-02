package org.onebillion.onecourse.savadd.assetmgmt.ui;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import org.apache.commons.io.FilenameUtils;
import org.onebillion.onecourse.R;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import pl.droidsonroids.gif.GifDrawable;
import pl.droidsonroids.gif.GifImageView;

/**
 * Mohammad Hanifi: Dialog for showing download progress
 */
public class DownloadDialog extends DialogFragment implements IDownloadUI {
    private static final String TAG = "download_dialog";
    private AppCompatTextView messageView;
    private AppCompatTextView percentageView;
    private AppCompatTextView progressView;
    private ProgressBar progressBar;
    private AppCompatButton retryView;
    private AppCompatButton firstDanakButton;
    private AppCompatButton secondDanakButton;
    private AppCompatButton thirdDanakButton;
    private AppCompatTextView titleView;
    private boolean closed;

    private GifImageView gifView;
    // only gifs and images are supported as media
    private List<Integer> medias = new ArrayList(Arrays.asList(
            R.drawable.loading_a,
            R.drawable.loading_b,
            R.drawable.loading_c,
            R.drawable.loading_d,
            R.drawable.loading_e,
            R.drawable.loading_f,
            R.drawable.loading_g,
            R.drawable.loading_h,
            R.drawable.loading_i,
            R.drawable.loading_j,
            R.drawable.loading_k,
            R.drawable.loading_l,
            R.drawable.loading_m,
            R.drawable.loading_n,
            R.drawable.loading_o,
            R.drawable.loading_p,
            R.drawable.loading_q,
            R.drawable.loading_r,
            R.drawable.loading_s,
            R.drawable.loading_t
    ));
    private int currentMediaIndex = 0;
    private final int LOADING_IMAGE_DISPLAY_MS = 10000;

    private Runnable onRetryClickListener;

    public static IDownloadUI newInstance() {
        Bundle args = new Bundle();
        DownloadDialog fragment = new DownloadDialog();
        return fragment;
    }

    public static void show(IDownloadUI dialog, FragmentManager fragmentManager) {
        Fragment fragment = fragmentManager.findFragmentByTag(TAG);
        if (fragment != null)
            fragmentManager.beginTransaction().remove(fragment).commit();
        ((DownloadDialog) dialog).show(fragmentManager, TAG);
    }

    public IDownloadUI setRetryListener(Runnable callback) {
        onRetryClickListener = callback;
        return this;
    }

    public IDownloadUI hideRetryButton() {
        retryView.setVisibility(View.INVISIBLE);
        return this;
    }

    public IDownloadUI showRetryButton() {
        retryView.setVisibility(View.VISIBLE);
        return this;
    }

    public IDownloadUI setTitle(String title) {
        this.titleView.setText(title);
        return this;
    }

    @SuppressLint("SetTextI18n")
    public IDownloadUI setProgress(int progressPercentage, String progressText) {
        progressBar.setProgress(progressPercentage);
        percentageView.setText(progressPercentage + "%");
        progressView.setText(progressText);
        return this;
    }

    @Override
    public IDownloadUI setDanakButtonsVisibility(boolean shouldShow) {
        int visibility = shouldShow ? View.VISIBLE : View.GONE;
        firstDanakButton.setVisibility(visibility);
        secondDanakButton.setVisibility(visibility);
        thirdDanakButton.setVisibility(visibility);
        return this;
    }


    @Override
    public IDownloadUI setFirstDanakOnClickListener(Runnable callback) {
        firstDanakButton.setOnClickListener(button -> callback.run());
        return this;
    }

    @Override
    public IDownloadUI setSecondDanakOnClickListener(Runnable callback) {
        secondDanakButton.setOnClickListener(button -> callback.run());
        return this;
    }

    @Override
    public IDownloadUI setThirdDanakOnClickListener(Runnable callback) {
        thirdDanakButton.setOnClickListener(button -> callback.run());
        return this;
    }


    public IDownloadUI setIndeterminateProgress(boolean indeterminate) {
        progressBar.setIndeterminate(indeterminate);
        return this;
    }

    public IDownloadUI setMessage(String message, int color) {
        messageView.setText(message);
        messageView.setTextColor(color);
        return this;
    }

    public IDownloadUI hideMessage() {
        messageView.setVisibility(View.INVISIBLE);
        return this;
    }

    public IDownloadUI showMessage() {
        messageView.setVisibility(View.VISIBLE);
        return this;
    }

    public IDownloadUI hideGif() {
        gifView.setVisibility(View.INVISIBLE);
        return this;
    }

    public IDownloadUI showGif() {
        gifView.setVisibility(View.VISIBLE);
        return this;
    }

    public void close() {
        if (closed) {
            return;
        }
        closed = true;
        dismissAllowingStateLoss();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        if (getDialog() != null)
            getDialog().requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCancelable(false);
        getDialog().setCanceledOnTouchOutside(false);

        View view = inflater.inflate(R.layout.fragment_download_dialog, container, false);

        messageView = view.findViewById(R.id.message_textview);
        percentageView = view.findViewById(R.id.percentage_textview);
        progressView = view.findViewById(R.id.progress_textview);
        progressBar = view.findViewById(R.id.download_progressbar);
        retryView = view.findViewById(R.id.retry_button);
        gifView = view.findViewById(R.id.gifview);

        // start media cycle. if dialog starts while device doesn't have internet connection,
        // this cycle stops immediately. so we avoid potential memory leaks or crashes
        // check updateData()
        playNext();

        retryView.setOnClickListener(v -> {
            if (onRetryClickListener != null) {
                onRetryClickListener.run();
            }
        });


        // initial view
        hideRetryButton()
                .setMessage("در حال بررسی فایل های مورد نیاز...", Color.BLACK)
                .setProgress(0, "-/-")
                .setIndeterminateProgress(true)
                .hideGif();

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

    @Override
    public void show(@NonNull FragmentManager manager, @Nullable String tag) {
        FragmentTransaction ft = manager.beginTransaction();
        ft.add(this, TAG);
        ft.commitAllowingStateLoss();
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    private void playNext() {
        if (!(currentMediaIndex < medias.size()))
            currentMediaIndex = 0;
        int nextMedia = medias.get(currentMediaIndex);

        try {
            TypedValue value = new TypedValue();
            getResources().getValue(nextMedia, value, true);
            if (FilenameUtils.getExtension(value.string.toString()).equals("gif"))
                gifView.setImageDrawable(new GifDrawable(getResources(), nextMedia));
            else
                gifView.setImageDrawable(getActivity().getDrawable(nextMedia));
        } catch (IOException e) {
            e.printStackTrace();
        }

        // show media for 6 seconds
        new CountDownTimer(LOADING_IMAGE_DISPLAY_MS, 1) {
            @Override
            public void onTick(long millisUntilFinished) {
            }

            @Override
            public void onFinish() {
                currentMediaIndex += 1;
                if (!closed) {
                    playNext();
                }
            }
        }.start();
    }

//    public static class FragmentData {
//        public int progress;
//        public String status;
//        public String downloadSize;
//        public Boolean shouldRetryVisible;
//        public Boolean isDownloading;
//
//        public FragmentData(int progress, String status, String downloadSize, Boolean shouldRetryVisible, Boolean isDownloading) {
//            this.progress = progress;
//            this.status = status;
//            this.downloadSize = downloadSize;
//            this.shouldRetryVisible = shouldRetryVisible;
//            this.isDownloading = isDownloading;
//        }
//    }
}
