package com.pinta.app.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.DocumentSnapshot;
import com.pinta.app.R;
import com.pinta.app.adapters.PinsAdapter;
import com.pinta.app.models.Pin;
import com.pinta.app.models.User;
import com.pinta.app.utils.FirebaseHelper;
import de.hdodenhof.circleimageview.CircleImageView;

import java.util.ArrayList;
import java.util.List;

public class ProfileActivity extends AppCompatActivity {

    public static final String EXTRA_USER_ID = "extra_user_id";

    private CircleImageView ivAvatar;
    private TextView tvName, tvBio, tvFollowers, tvFollowing, tvPinCount;
    private MaterialButton btnFollowEdit;
    private RecyclerView rvPins;
    private MaterialToolbar toolbar;

    private final FirebaseHelper firebase = FirebaseHelper.getInstance();
    private PinsAdapter pinsAdapter;
    private final List<Pin> pins = new ArrayList<>();
    private String targetUserId;
    private User targetUser;
    private boolean isFollowing = false;
    private boolean isOwnProfile = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        targetUserId = getIntent().getStringExtra(EXTRA_USER_ID);
        if (targetUserId == null && firebase.getCurrentUser() != null) {
            targetUserId = firebase.getCurrentUser().getUid();
        }
        if (targetUserId == null) { finish(); return; }

        isOwnProfile = firebase.getCurrentUser() != null &&
            targetUserId.equals(firebase.getCurrentUser().getUid());

        initViews();
        loadUser();
        loadPins();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        ivAvatar = findViewById(R.id.iv_avatar);
        tvName = findViewById(R.id.tv_name);
        tvBio = findViewById(R.id.tv_bio);
        tvFollowers = findViewById(R.id.tv_followers);
        tvFollowing = findViewById(R.id.tv_following);
        tvPinCount = findViewById(R.id.tv_pin_count);
        btnFollowEdit = findViewById(R.id.btn_follow_edit);
        rvPins = findViewById(R.id.rv_pins);

        pinsAdapter = new PinsAdapter(pins, this);
        rvPins.setLayoutManager(new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));
        rvPins.setAdapter(pinsAdapter);

        btnFollowEdit.setOnClickListener(v -> {
            if (isOwnProfile) return; // TODO: open edit profile
            if (isFollowing) {
                firebase.unfollowUser(targetUserId, new FirebaseHelper.OnCompleteListener<Void>() {
                    @Override public void onSuccess(Void r) { isFollowing = false; updateFollowBtn(); }
                    @Override public void onFailure(String e) {}
                });
            } else {
                firebase.followUser(targetUserId, new FirebaseHelper.OnCompleteListener<Void>() {
                    @Override public void onSuccess(Void r) { isFollowing = true; updateFollowBtn(); }
                    @Override public void onFailure(String e) {}
                });
            }
        });
    }

    private void loadUser() {
        firebase.getUser(targetUserId, new FirebaseHelper.OnCompleteListener<User>() {
            @Override public void onSuccess(User user) {
                targetUser = user;
                bindUser();
            }
            @Override public void onFailure(String e) {}
        });
    }

    private void bindUser() {
        if (targetUser == null) return;
        tvName.setText(targetUser.getDisplayName());
        tvBio.setText(targetUser.getBio() != null ? targetUser.getBio() : "");
        tvFollowers.setText(targetUser.getFollowers() != null ? String.valueOf(targetUser.getFollowers().size()) : "0");
        tvFollowing.setText(targetUser.getFollowing() != null ? String.valueOf(targetUser.getFollowing().size()) : "0");
        tvPinCount.setText(String.valueOf(targetUser.getPinCount()));
        toolbar.setTitle(targetUser.getDisplayName());

        if (targetUser.getAvatarUrl() != null && !targetUser.getAvatarUrl().isEmpty()) {
            Glide.with(this).load(targetUser.getAvatarUrl()).circleCrop().into(ivAvatar);
        }

        if (isOwnProfile) {
            btnFollowEdit.setText("Edit Profile");
        } else {
            String myUid = firebase.getCurrentUser().getUid();
            isFollowing = targetUser.getFollowers() != null && targetUser.getFollowers().contains(myUid);
            updateFollowBtn();
        }
    }

    private void updateFollowBtn() {
        btnFollowEdit.setText(isFollowing ? "Following" : "Follow");
        btnFollowEdit.setStrokeWidth(isFollowing ? 2 : 0);
    }

    private void loadPins() {
        firebase.getPinsByUser(targetUserId, new FirebaseHelper.OnCompleteListener<List<DocumentSnapshot>>() {
            @Override public void onSuccess(List<DocumentSnapshot> docs) {
                pins.clear();
                for (DocumentSnapshot doc : docs) {
                    Pin p = doc.toObject(Pin.class);
                    if (p != null) { p.setId(doc.getId()); pins.add(p); }
                }
                pinsAdapter.notifyDataSetChanged();
            }
            @Override public void onFailure(String e) {}
        });
    }
}
