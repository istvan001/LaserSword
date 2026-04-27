package com.example.myapplication;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private LinearLayout sideSelectionLayout;
    private LinearLayout characterSelectionLayout;
    private LinearLayout saberLayout;

    private ImageView imgLightSide;
    private ImageView imgDarkSide;
    private LinearLayout characterContainer;
    private ImageView lightsaberImage;
    private TextView tvCharacterTitle;
    private TextView tvSelectedName;

    private Button btnBackToSides;
    private Button btnBackToCharacters;
    private Button btnBackToStart;

    private boolean isLightSideSelected = true;
    private boolean isOn = false;

    private int selectedOffImage = 0;
    private int selectedOnImage = 0;

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private static final float SHAKE_THRESHOLD = 8.0f;

    private SoundPool soundPool;
    private int soundSwing;
    private int soundOn;

    private long lastSwingTime = 0;
    private static final long SWING_COOLDOWN = 150;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sideSelectionLayout = findViewById(R.id.sideSelectionLayout);
        characterSelectionLayout = findViewById(R.id.characterSelectionLayout);
        saberLayout = findViewById(R.id.saberLayout);

        imgLightSide = findViewById(R.id.imgLightSide);
        imgDarkSide = findViewById(R.id.imgDarkSide);
        characterContainer = findViewById(R.id.characterContainer);
        lightsaberImage = findViewById(R.id.lightsaberImage);
        tvCharacterTitle = findViewById(R.id.tvCharacterTitle);
        tvSelectedName = findViewById(R.id.tvSelectedName);

        btnBackToSides = findViewById(R.id.btnBackToSides);
        btnBackToCharacters = findViewById(R.id.btnBackToCharacters);
        btnBackToStart = findViewById(R.id.btnBackToStart);

        AudioAttributes audioAttributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        soundPool = new SoundPool.Builder()
                .setMaxStreams(5)
                .setAudioAttributes(audioAttributes)
                .build();

        soundSwing = soundPool.load(this, R.raw.swing2, 1);
        soundOn = soundPool.load(this, R.raw.saber_on, 1);

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }

        imgLightSide.setOnClickListener(v -> {
            isLightSideSelected = true;
            showCharacters();
            showLightSideCharacters();
        });

        imgDarkSide.setOnClickListener(v -> {
            isLightSideSelected = false;
            showCharacters();
            showDarkSideCharacters();
        });

        btnBackToSides.setOnClickListener(v -> showStartScreen());

        btnBackToCharacters.setOnClickListener(v -> {
            isOn = false;
            showCharacters();
            if (isLightSideSelected) {
                showLightSideCharacters();
            } else {
                showDarkSideCharacters();
            }
        });

        btnBackToStart.setOnClickListener(v -> {
            isOn = false;
            showStartScreen();
        });

        lightsaberImage.setOnClickListener(v -> {
            if (selectedOffImage == 0 || selectedOnImage == 0) {
                return;
            }

            if (isOn) {
                lightsaberImage.setImageResource(selectedOffImage);
                isOn = false;
            } else {
                // BEKAPCSOLVA: Teljes kard - vegyük el a paddinget
                lightsaberImage.setImageResource(selectedOnImage);
                isOn = true;
                if (soundPool != null) {
                    soundPool.play(soundOn, 1, 1, 0, 0, 1);
                }
            }
        });

        showStartScreen();
    }

    private void showStartScreen() {
        sideSelectionLayout.setVisibility(View.VISIBLE);
        characterSelectionLayout.setVisibility(View.GONE);
        saberLayout.setVisibility(View.GONE);

        characterContainer.removeAllViews();
        selectedOffImage = 0;
        selectedOnImage = 0;
        isOn = false;
    }

    private void showCharacters() {
        sideSelectionLayout.setVisibility(View.GONE);
        characterSelectionLayout.setVisibility(View.VISIBLE);
        saberLayout.setVisibility(View.GONE);
    }

    private void showSaberScreen(String characterName, int offImage, int onImage) {
        sideSelectionLayout.setVisibility(View.GONE);
        characterSelectionLayout.setVisibility(View.GONE);
        saberLayout.setVisibility(View.VISIBLE);

        selectedOffImage = offImage;
        selectedOnImage = onImage;
        isOn = false;

        tvSelectedName.setText(characterName);
        lightsaberImage.setImageResource(selectedOffImage);
        // Alapból kikapcsolva, markolatként jelenik meg
        lightsaberImage.setPadding(120, 120, 120, 120);
    }

    private void showLightSideCharacters() {
        characterContainer.removeAllViews();
        tvCharacterTitle.setText("Válassz jedi karaktert");

        addCharacterCard("Luke Skywalker", R.drawable.luke_saber, R.drawable.luke_off, R.drawable.luke_on);
        addCharacterCard("Obi-Wan Kenobi", R.drawable.obiwan_saber, R.drawable.obiwan_off, R.drawable.obiwan_on);
        addCharacterCard("Yoda", R.drawable.yoda_saber, R.drawable.yoda_off, R.drawable.yoda_on);
    }

    private void showDarkSideCharacters() {
        characterContainer.removeAllViews();
        tvCharacterTitle.setText("Válassz sith karaktert");

        addCharacterCard("Darth Vader", R.drawable.vader_saber, R.drawable.vader_off, R.drawable.vader_on);
        addCharacterCard("Darth Maul", R.drawable.maul_saber, R.drawable.maul_off, R.drawable.maul_on);
        addCharacterCard("Kylo Ren", R.drawable.kylo_saber, R.drawable.kylo_off, R.drawable.kylo_on);
    }

    private void addCharacterCard(String name, int characterImageRes, int saberOffRes, int saberOnRes) {
        View card = LayoutInflater.from(this).inflate(R.layout.item_character, characterContainer, false);

        ImageView characterImage = card.findViewById(R.id.characterImage);
        TextView characterName = card.findViewById(R.id.characterName);

        characterImage.setImageResource(characterImageRes);
        characterName.setText(name);

        card.setOnClickListener(v -> showSaberScreen(name, saberOffRes, saberOnRes));

        characterContainer.addView(card);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER && isOn) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];

            double acceleration = Math.abs(
                    Math.sqrt(x * x + y * y + z * z) - SensorManager.GRAVITY_EARTH
            );

            long currentTime = SystemClock.elapsedRealtime();

            if (acceleration > SHAKE_THRESHOLD && currentTime - lastSwingTime > SWING_COOLDOWN) {
                if (soundPool != null) {
                    soundPool.play(soundSwing, 1, 1, 0, 0, 1);
                }
                lastSwingTime = currentTime;
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sensorManager != null && accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }
    }
}