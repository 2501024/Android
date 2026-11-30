package com.example.project;

import android.content.pm.PackageManager;
import android.content.res.AssetFileDescriptor;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;

import java.io.IOException;
import java.util.Locale;

public class MediaPlayerFragment1 extends Fragment {
    private static final String SITE = "http://192.168.88.1:8080/Audio/davichi.mp3";
    private static final String[] NAME = {"코난", "Lemontree", "풍문으로 들었소", "헤어졌다 만났다"};
    private static final AudioAttributes ATTRIBUTES = new AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build();

    private Button button;
    private SeekBar seekBar;
    private TextView start, position, end, title;
    private MediaPlayer player;
    private int duration;
    private int type = 1;

    // 기존 AudioThread 대신: 재생 중 0.5초마다 SeekBar와 현재 시간을 갱신 (뷰가 사라지면 중단)
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable updater = new Runnable() {
        @Override
        public void run() {
            if (player != null && player.isPlaying() && seekBar != null) {
                int current = player.getCurrentPosition();
                seekBar.setProgress(current);
                position.setText(convert(current));
                handler.postDelayed(this, 500);
            }
        }
    };

    // 기존 onRequestPermissionsResult 대신 Activity Result API 사용
    private final ActivityResultLauncher<String> permissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    Toast.makeText(requireContext(), "권한이 승인됨.", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(requireContext(), "권한이 승인 되지 않음", Toast.LENGTH_LONG).show();
                }
            });


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_mediaplayer, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        checkPermissions();
        start = view.findViewById(R.id.start);
        position = view.findViewById(R.id.duration);
        end = view.findViewById(R.id.end);
        title = view.findViewById(R.id.title);

        button = view.findViewById(R.id.button);
        button.setOnClickListener(v -> togglePlayback());

        seekBar = view.findViewById(R.id.seekBar);
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && player != null) {
                    player.seekTo(progress);
                    position.setText(convert(progress));
                }
            }
        });

        addMenu();
        loadSource(type);
    }

    // Fragment의 메뉴: 이 페이지가 화면에 보일 때(RESUMED)만 메뉴가 나타난다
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

    private void togglePlayback() {
        if (player == null) return;
        if (player.isPlaying()) {
            // 정지: 처음 위치로 되돌림 (stop()과 prepare() 없이 pause와 seekTo로 처리)
            pausePlayback();
            player.seekTo(0);
            seekBar.setProgress(0);
            position.setText(convert(0));
        } else {
            player.start();
            button.setText(R.string.stop);
            handler.post(updater);
        }
    }

    // 소리만 멈추고 위치는 유지 (탭을 벗어날 때도 사용)
    private void pausePlayback() {
        handler.removeCallbacks(updater);
        if (player != null && player.isPlaying()) {
            player.pause();
        }
        if (button != null) {
            button.setText(R.string.start);
        }
    }

    private MediaPlayer createPlayer() {
        MediaPlayer mp = new MediaPlayer();
        mp.setAudioAttributes(ATTRIBUTES);   // setAudioStreamType 대신 (prepare 전에 호출)
        mp.setLooping(false);
        // 기존에는 처음 만든 player에만 붙어 있었음 → 새로 만들 때마다 붙인다
        mp.setOnCompletionListener(m -> {
            handler.removeCallbacks(updater);
            m.seekTo(0);
            if (seekBar != null) seekBar.setProgress(0);
            if (button != null) button.setText(R.string.start);
        });
        return mp;
    }

    private void releasePlayer() {
        if (player != null) {
            player.release();
            player = null;
        }
    }

    // 기존 checkType(): 선택한 곡으로 player를 새로 만든다
    private void loadSource(int t) {
        pausePlayback();
        releasePlayer();   // 기존에는 이전 player를 해제하지 않아 메모리가 샜음
        button.setEnabled(true);

        MediaPlayer mp = createPlayer();
        try {
            switch (t) {
                case 1:   // res/raw
                    try (AssetFileDescriptor afd = getResources().openRawResourceFd(R.raw.konan)) {
                        mp.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
                    }
                    mp.prepare();
                    break;
                case 2:   // assets
                    try (AssetFileDescriptor afd = requireContext().getAssets().openFd("lemontree.mp3")) {
                        mp.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
                    }
                    mp.prepare();
                    break;
                case 3:   // 기기 저장소의 Music 폴더
                    String path = Environment.getExternalStorageDirectory().getAbsolutePath() + "/Music/";
                    mp.setDataSource(path + "davichi.mp3");
                    mp.prepare();
                    break;
                default:  // 네트워크: prepare()는 UI를 멈추므로 prepareAsync() 사용
                    mp.setDataSource(SITE);
                    mp.setOnPreparedListener(m -> {
                        if (button == null) return;
                        button.setEnabled(true);
                        display(t);
                    });
                    mp.setOnErrorListener((m, what, extra) -> {
                        Toast.makeText(requireContext(), "재생할 수 없습니다", Toast.LENGTH_SHORT).show();
                        return true;
                    });
                    button.setEnabled(false);   // 준비가 끝날 때까지 누를 수 없게
                    player = mp;
                    mp.prepareAsync();
                    return;
            }
            player = mp;
            display(t);
        } catch (IOException | IllegalStateException e) {
            mp.release();
            player = null;
            Toast.makeText(requireContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void display(int t) {
        duration = player.getDuration();
        seekBar.setMax(duration);
        seekBar.setProgress(0);
        start.setText("00:00");
        position.setText(convert(0));
        end.setText(convert(duration));
        title.setText(NAME[t - 1]);
    }

    protected static String convert(int millisecond) {
        int second = millisecond / 1000;
        int minute = second / 60;
        second %= 60;
        return String.format(Locale.KOREA, "%02d:%02d", minute, second);
    }

    private void checkPermissions() {
        // Android 13 이상은 READ_EXTERNAL_STORAGE 대신 READ_MEDIA_AUDIO
        String permission = android.Manifest.permission.READ_EXTERNAL_STORAGE;

        if (ContextCompat.checkSelfPermission(requireContext(), permission)
                == PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(requireContext(), "권한 있음", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(requireContext(), "권한 없음", Toast.LENGTH_LONG).show();
            if (shouldShowRequestPermissionRationale(permission)) {
                Toast.makeText(requireContext(), "권한 설명 필요함", Toast.LENGTH_LONG).show();
            }
            permissionLauncher.launch(permission);
        }
    }

    // 다른 탭으로 넘어가면 재생을 멈춘다
    @Override
    public void onPause() {
        super.onPause();
        pausePlayback();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacks(updater);
        releasePlayer();
        button = null;
        seekBar = null;
        start = null;
        position = null;
        end = null;
        title = null;
    }

}
