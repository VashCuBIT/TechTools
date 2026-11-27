package com.techtools.app;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import com.techtools.app.databinding.ActivityMainBinding;
import com.techtools.app.ui.dashboard.DashboardFragment;
import com.techtools.app.ui.tools.CompassFragment;
import com.techtools.app.ui.tools.SoundFragment;
import com.techtools.app.ui.tools.NetworkFragment;
import com.techtools.app.ui.tools.GpsFragment;
import com.techtools.app.ui.tools.PhotoFragment;
import com.techtools.app.ui.tools.FlashlightFragment;
import com.techtools.app.ui.tools.CalculatorFragment;
import com.techtools.app.ui.inclinometer.LevelFragment;
import com.techtools.app.data.model.ToolModule;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (view, insets) -> {
            androidx.core.graphics.Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        binding.toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        getSupportFragmentManager().addOnBackStackChangedListener(this::updateToolbar);
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new DashboardFragment(), "dashboard").commitNow();
        }
        updateToolbar();
    }

    public void openModule(ToolModule module) {
        Fragment fragment = switch (module) {
            case LEVEL -> new LevelFragment();
            case COMPASS -> new CompassFragment();
            case SOUND -> new SoundFragment();
            case NETWORK -> new NetworkFragment();
            case GPS -> new GpsFragment();
            case CAMERA -> new PhotoFragment();
            case FLASHLIGHT -> new FlashlightFragment();
            case CALCULATOR -> new CalculatorFragment();
        };
        getSupportFragmentManager().beginTransaction().setReorderingAllowed(true)
                .replace(R.id.fragment_container, fragment, module.name())
                .addToBackStack(module.name()).commit();
    }

    private void updateToolbar() {
        boolean home = getSupportFragmentManager().getBackStackEntryCount() == 0;
        binding.toolbar.setTitle(home ? R.string.app_name : currentTitle());
        binding.toolbar.setLogo(home ? AppCompatResources.getDrawable(this, R.drawable.ic_tool_brand) : null);
        binding.toolbar.setNavigationIcon(home ? null : AppCompatResources.getDrawable(this, R.drawable.ic_back));
        binding.toolbar.setNavigationContentDescription(R.string.back);
    }

    private int currentTitle() {
        int index = getSupportFragmentManager().getBackStackEntryCount() - 1;
        String name = getSupportFragmentManager().getBackStackEntryAt(index).getName();
        return ToolModule.valueOf(name).title;
    }
}
