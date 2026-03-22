package com.pinta.app.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;

import com.pinta.app.R;
import com.pinta.app.activities.ProfileActivity;
import com.pinta.app.utils.FirebaseHelper;

public class ProfileFragment extends Fragment {
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Redirect to ProfileActivity with current user's ID
        if (FirebaseHelper.getInstance().getCurrentUser() != null) {
            Intent intent = new Intent(requireContext(), ProfileActivity.class);
            intent.putExtra(ProfileActivity.EXTRA_USER_ID,
                FirebaseHelper.getInstance().getCurrentUser().getUid());
            startActivity(intent);
        }
        return inflater.inflate(R.layout.fragment_notifications, container, false);
    }
}
