package com.example.project;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.MediaController;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ToggleButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;

public class MediaPlayerFragment extends Fragment {
    private final String[] NAME = {
            "코난", "Lemon tree", "풍문으로 들었소", "헤어졌다 만났다"};
    private TextView title;
    private SeekBar seekBar;
    private Button button;
    private TextView current;
    private TextView end;
    private ToggleButton toggleButton;
    private View customLayout;
    private View controlView;
    private MediaController controller;
    private MediaPlayerManager manager;
    private boolean prepared;
    private int type = 1;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable updater = new Runnable() {
        @Override
        public void run() {
            if (prepared && manager.isPlaying()) {
                updateUI();
                handler.postDelayed(this, 500);
            }
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        manager = new MediaPlayerManager();
        View view = inflater.inflate(R.layout.mediaplayer_fragment, container, false);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        toggleButton = view.findViewById(R.id.toggle);
        title = view.findViewById(R.id.textView);
        current = view.findViewById(R.id.current);
        end = view.findViewById(R.id.end);
        seekBar = view.findViewById(R.id.seekBar);
        button = view.findViewById(R.id.button);
        customLayout = view.findViewById(R.id.customLayout);
        controlView = view.findViewById(R.id.controller);

        setupController();
        setupToggleButton();
        setupButton();     // 반드시 추가
        setupSeekBar();
        addMenu();
        loadSource(type);
    }

    private void setupController() {
        MediaController.MediaPlayerControl control = new MediaController.MediaPlayerControl() {
            @Override
            public void start() {
                manager.play();
                updateUI();
            }

            @Override
            public void pause() {
                manager.pause();
                updateUI();
            }

            @Override
            public int getDuration() {
                return manager.getDuration();
            }

            @Override
            public int getCurrentPosition() {
                return manager.getCurrentPosition();
            }

            @Override
            public void seekTo(int pos) {
                manager.seekTo(pos);
            }

            @Override
            public boolean isPlaying() {
                return manager.isPlaying();
            }

            @Override
            public int getBufferPercentage() {
                return 100;
            }

            @Override
            public boolean canPause() {
                return true;
            }

            @Override
            public boolean canSeekBackward() {
                return true;
            }

            @Override
            public boolean canSeekForward() {
                return true;
            }

            @Override
            public int getAudioSessionId() {
                return manager.getAudioSessionId();
            }
        };
        controller = new MediaController(requireContext());
        controller.setAnchorView(controlView);
        controller.setMediaPlayer(control);
        controlView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                controller.show(0);
            }
        });
    }

    private void setupToggleButton() {
        toggleButton.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    customLayout.setVisibility(View.GONE);
                    controlView.setVisibility(View.VISIBLE);
                    controller.show(0);
                } else {
                    customLayout.setVisibility(View.VISIBLE);
                    controlView.setVisibility(View.GONE);
                    controller.hide();
                }
            }
        });
    }

    private void setupButton() {
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (prepared) {
                    if (manager.isPlaying()) {
                        manager.pause();
                        handler.removeCallbacks(updater);
                    } else {
                        manager.play();
                        handler.post(updater);
                    }
                    updateUI();
                }
            }
        });
    }

    private void setupSeekBar() {
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && prepared) {
                    manager.seekTo(progress);
                    current.setText(TimeUtil.convert(progress));
                    title.setText(NAME[type - 1]);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
    }

    private void loadSource(int type) {
        try {
            manager.load(requireContext(), type, new MediaPlayer.OnPreparedListener() {
                @Override
                public void onPrepared(MediaPlayer mediaPlayer) {
                    prepared = true;
                    title.setText(NAME[type - 1]);
                    updateUI();
                }
            });
        } catch (Exception e) {
            Toast.makeText(requireContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void updateUI() {
        if (prepared) {
            int duration = manager.getDuration();
            int position = manager.getCurrentPosition();
            seekBar.setMax(duration);
            seekBar.setProgress(position);
            current.setText(TimeUtil.convert(position));
            end.setText(TimeUtil.convert(duration));
            button.setText(manager.isPlaying() ? "정지" : "재생");
        }
    }

    private void addMenu() {
        requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
                inflater.inflate(R.menu.menu, menu);
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.item1)
                        type = 1;
                 else if (id == R.id.item2)
                        type = 2;
                 else if (id == R.id.item3)
                        type = 3;
                 else if (id == R.id.item4)
                        type = 4;

                item.setChecked(true);
                loadSource(type);
                return true;
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacks(updater);
        manager.release();
    }
}
