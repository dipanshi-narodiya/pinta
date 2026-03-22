package com.pinta.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.DocumentSnapshot;
import com.pinta.app.R;
import com.pinta.app.adapters.CommentAdapter;
import com.pinta.app.models.Comment;
import com.pinta.app.models.Pin;
import com.pinta.app.utils.FirebaseHelper;
import de.hdodenhof.circleimageview.CircleImageView;

import java.util.ArrayList;
import java.util.List;

public class PinDetailActivity extends AppCompatActivity {

    public static final String EXTRA_PIN_ID = "extra_pin_id";

    private ImageView ivPinImage;
    private CircleImageView ivUserAvatar;
    private TextView tvTitle, tvDescription, tvUserName, tvSaveCount, tvCommentCount;
    private MaterialButton btnSave, btnFollow;
    private ChipGroup chipGroupTags;
    private RecyclerView rvComments;
    private TextInputEditText etComment;
    private MaterialButton btnSendComment;
    private MaterialToolbar toolbar;

    private final FirebaseHelper firebase = FirebaseHelper.getInstance();
    private CommentAdapter commentAdapter;
    private final List<Comment> comments = new ArrayList<>();
    private Pin currentPin;
    private String pinId;
    private boolean isSaved = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pin_detail);

        pinId = getIntent().getStringExtra(EXTRA_PIN_ID);
        if (pinId == null) { finish(); return; }

        initViews();
        loadPin();
        loadComments();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        ivPinImage = findViewById(R.id.iv_pin_image);
        ivUserAvatar = findViewById(R.id.iv_user_avatar);
        tvTitle = findViewById(R.id.tv_title);
        tvDescription = findViewById(R.id.tv_description);
        tvUserName = findViewById(R.id.tv_user_name);
        tvSaveCount = findViewById(R.id.tv_save_count);
        tvCommentCount = findViewById(R.id.tv_comment_count);
        btnSave = findViewById(R.id.btn_save);
        btnFollow = findViewById(R.id.btn_follow);
        chipGroupTags = findViewById(R.id.chip_group_tags);
        rvComments = findViewById(R.id.rv_comments);
        etComment = findViewById(R.id.et_comment);
        btnSendComment = findViewById(R.id.btn_send_comment);

        commentAdapter = new CommentAdapter(comments, this);
        rvComments.setLayoutManager(new LinearLayoutManager(this));
        rvComments.setAdapter(commentAdapter);

        btnSave.setOnClickListener(v -> toggleSave());
        btnSendComment.setOnClickListener(v -> postComment());

        ivUserAvatar.setOnClickListener(v -> openProfile());
        tvUserName.setOnClickListener(v -> openProfile());
    }

    private void loadPin() {
        firebase.getHomeFeed(new FirebaseHelper.OnCompleteListener<List<DocumentSnapshot>>() {
            @Override public void onSuccess(List<DocumentSnapshot> result) {}
            @Override public void onFailure(String error) {}
        });

        // Direct document fetch
        com.google.firebase.firestore.FirebaseFirestore.getInstance()
            .collection(FirebaseHelper.PINS_COL)
            .document(pinId)
            .get()
            .addOnSuccessListener(doc -> {
                currentPin = doc.toObject(Pin.class);
                if (currentPin != null) {
                    currentPin.setId(doc.getId());
                    bindPin();
                }
            });
    }

    private void bindPin() {
        tvTitle.setText(currentPin.getTitle());
        tvDescription.setText(currentPin.getDescription());
        tvUserName.setText(currentPin.getUserName());
        tvSaveCount.setText(currentPin.getSaveCount() + " saves");
        tvCommentCount.setText(currentPin.getCommentCount() + " comments");

        Glide.with(this)
            .load(currentPin.getImageUrl())
            .transition(DrawableTransitionOptions.withCrossFade())
            .into(ivPinImage);

        if (currentPin.getUserAvatar() != null && !currentPin.getUserAvatar().isEmpty()) {
            Glide.with(this).load(currentPin.getUserAvatar()).circleCrop().into(ivUserAvatar);
        }

        String uid = firebase.getCurrentUser() != null ? firebase.getCurrentUser().getUid() : "";
        isSaved = currentPin.getSavedBy() != null && currentPin.getSavedBy().contains(uid);
        updateSaveButton();

        // Tags
        chipGroupTags.removeAllViews();
        if (currentPin.getTags() != null) {
            for (String tag : currentPin.getTags()) {
                Chip chip = new Chip(this);
                chip.setText(tag);
                chip.setClickable(false);
                chipGroupTags.addView(chip);
            }
        }
    }

    private void toggleSave() {
        if (currentPin == null) return;
        if (isSaved) {
            firebase.unsavePin(pinId, new FirebaseHelper.OnCompleteListener<Void>() {
                @Override public void onSuccess(Void r) { isSaved = false; updateSaveButton(); }
                @Override public void onFailure(String e) { showToast(e); }
            });
        } else {
            firebase.savePin(pinId, new FirebaseHelper.OnCompleteListener<Void>() {
                @Override public void onSuccess(Void r) { isSaved = true; updateSaveButton(); }
                @Override public void onFailure(String e) { showToast(e); }
            });
        }
    }

    private void updateSaveButton() {
        if (isSaved) {
            btnSave.setText("Saved");
            btnSave.setBackgroundColor(getColor(R.color.color_saved));
        } else {
            btnSave.setText("Save");
            btnSave.setBackgroundColor(getColor(R.color.pinta_red));
        }
    }

    private void postComment() {
        String text = etComment.getText() != null ? etComment.getText().toString().trim() : "";
        if (TextUtils.isEmpty(text)) return;

        com.google.firebase.auth.FirebaseUser user = firebase.getCurrentUser();
        if (user == null) return;

        Comment comment = new Comment(
            pinId,
            user.getUid(),
            user.getDisplayName() != null ? user.getDisplayName() : "User",
            user.getPhotoUrl() != null ? user.getPhotoUrl().toString() : "",
            text
        );

        firebase.addComment(comment, new FirebaseHelper.OnCompleteListener<String>() {
            @Override public void onSuccess(String id) {
                comment.setId(id);
                comments.add(comment);
                commentAdapter.notifyItemInserted(comments.size() - 1);
                rvComments.scrollToPosition(comments.size() - 1);
                etComment.setText("");
            }
            @Override public void onFailure(String e) { showToast(e); }
        });
    }

    private void loadComments() {
        firebase.getComments(pinId, new FirebaseHelper.OnCompleteListener<List<DocumentSnapshot>>() {
            @Override public void onSuccess(List<DocumentSnapshot> docs) {
                comments.clear();
                for (DocumentSnapshot doc : docs) {
                    Comment c = doc.toObject(Comment.class);
                    if (c != null) { c.setId(doc.getId()); comments.add(c); }
                }
                commentAdapter.notifyDataSetChanged();
            }
            @Override public void onFailure(String e) {}
        });
    }

    private void openProfile() {
        if (currentPin == null) return;
        Intent intent = new Intent(this, ProfileActivity.class);
        intent.putExtra(ProfileActivity.EXTRA_USER_ID, currentPin.getUserId());
        startActivity(intent);
    }

    private void showToast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}
