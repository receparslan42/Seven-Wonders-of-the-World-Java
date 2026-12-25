package com.receparslan.sevenwondersoftheworld.views;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Layout;
import android.text.method.ScrollingMovementMethod;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.receparslan.sevenwondersoftheworld.R;
import com.receparslan.sevenwondersoftheworld.databinding.ActivityDetailBinding;

import java.util.Objects;

public class DetailActivity extends AppCompatActivity {

    private static final String KEY_TEXT_OFFSET = "textOffset";

    ActivityDetailBinding binding; // View Binding

    // Properties of the wonder
    ImageView wonderImageView;
    TextView nameTextView, countryTextView, informationTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT)); // Light status bar icons on the dark theme
        binding = ActivityDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Set the custom action bar
        Objects.requireNonNull(getSupportActionBar()).setDisplayOptions(ActionBar.DISPLAY_SHOW_CUSTOM);
        getSupportActionBar().setCustomView(R.layout.action_bar);

        // Inflate the layout for this activity
        wonderImageView = binding.wonderImageView;
        nameTextView = binding.nameTextView;
        countryTextView = binding.countryTextView;
        informationTextView = binding.informationTextView;

        // Set the properties of the information TextView
        informationTextView.setMovementMethod(new ScrollingMovementMethod()); // Set the movement method for the TextView

        // Set the wonder's properties
        Intent intent = getIntent();
        wonderImageView.setImageResource(intent.getIntExtra("wonderImage", 0));
        nameTextView.setText(intent.getStringExtra("wonderName"));
        countryTextView.setText(intent.getStringExtra("wonderCountry"));
        informationTextView.setText(intent.getStringExtra("wonderInformation"));

        // Return to the line that was being read before the activity was recreated
        if (savedInstanceState != null) {
            int textOffset = savedInstanceState.getInt(KEY_TEXT_OFFSET);
            informationTextView.post(() -> scrollToTextOffset(textOffset));
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);

        // Lines wrap differently after rotation, so save a text offset instead of a pixel position
        Layout layout = informationTextView.getLayout();
        if (layout != null) {
            int firstVisibleLine = layout.getLineForVertical(informationTextView.getScrollY());
            outState.putInt(KEY_TEXT_OFFSET, layout.getLineStart(firstVisibleLine));
        }
    }

    // Scroll the information text so that the line containing the given offset is at the top
    private void scrollToTextOffset(int textOffset) {
        Layout layout = informationTextView.getLayout();
        if (layout == null) return;

        int visibleHeight = informationTextView.getHeight()
                - informationTextView.getTotalPaddingTop() - informationTextView.getTotalPaddingBottom();
        int maxScroll = Math.max(0, layout.getHeight() - visibleHeight);
        int lineTop = layout.getLineTop(layout.getLineForOffset(textOffset));
        informationTextView.scrollTo(0, Math.min(lineTop, maxScroll));
    }
}