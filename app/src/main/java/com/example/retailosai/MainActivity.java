package com.example.retailosai;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.example.retailosai.databinding.ActivityMainBinding;
import com.example.retailosai.features.ai.dialogs.AiCopilotBottomSheetDialogFragment;
import com.example.retailosai.features.auth.LoginActivity;
import com.example.retailosai.features.sync.SyncQueueActivity;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);

        if (navHostFragment != null) {
            NavController navController = navHostFragment.getNavController();
            NavigationUI.setupWithNavController(binding.bottomNavigation, navController);

            navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
                if (destination.getLabel() != null) {
                    binding.tvHeaderTitle.setText(destination.getLabel());
                }
            });
        }

        binding.chipStatus.setOnClickListener(v -> {
            startActivity(new Intent(this, SyncQueueActivity.class));
        });

        binding.tvHeaderGreeting.setOnClickListener(v -> {
            AiCopilotBottomSheetDialogFragment copilotDialog = AiCopilotBottomSheetDialogFragment.newInstance();
            copilotDialog.show(getSupportFragmentManager(), "ai_copilot");
        });
    }

    public void navigateToDestination(int destinationId) {
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment != null) {
            navHostFragment.getNavController().navigate(destinationId);
        }
    }

    public void signOut() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}