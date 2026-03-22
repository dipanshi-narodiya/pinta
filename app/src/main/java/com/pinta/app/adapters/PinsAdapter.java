package com.pinta.app.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.google.android.material.button.MaterialButton;
import com.pinta.app.R;
import com.pinta.app.activities.PinDetailActivity;
import com.pinta.app.models.Pin;
import com.pinta.app.utils.FirebaseHelper;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class PinsAdapter extends RecyclerView.Adapter<PinsAdapter.PinViewHolder> {

    private final List<Pin> pins;
    private final Context context;
    private final FirebaseHelper firebase = FirebaseHelper.getInstance();

    public PinsAdapter(List<Pin> pins, Context context) {
        this.pins = pins;
        this.context = context;
    }

    @NonNull
    @Override
    public PinViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_pin, parent, false);
        return new PinViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PinViewHolder holder, int position) {
        Pin pin = pins.get(position);
        holder.bind(pin);
    }

    @Override
    public int getItemCount() { return pins.size(); }

    class PinViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPin;
        CircleImageView ivAvatar;
        TextView tvTitle, tvUserName;
        MaterialButton btnSave;
        View overlayView;

        PinViewHolder(View itemView) {
            super(itemView);
            ivPin = itemView.findViewById(R.id.iv_pin);
            ivAvatar = itemView.findViewById(R.id.iv_avatar);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvUserName = itemView.findViewById(R.id.tv_user_name);
            btnSave = itemView.findViewById(R.id.btn_save);
            overlayView = itemView.findViewById(R.id.overlay_view);
        }

        void bind(Pin pin) {
            // Load pin image
            Glide.with(context)
                .load(pin.getImageUrl())
                .transition(DrawableTransitionOptions.withCrossFade(200))
                .placeholder(R.drawable.placeholder_pin)
                .into(ivPin);

            // User avatar
            if (pin.getUserAvatar() != null && !pin.getUserAvatar().isEmpty()) {
                Glide.with(context).load(pin.getUserAvatar())
                    .circleCrop()
                    .placeholder(R.drawable.ic_person_placeholder)
                    .into(ivAvatar);
            } else {
                ivAvatar.setImageResource(R.drawable.ic_person_placeholder);
            }

            tvTitle.setText(pin.getTitle());
            tvUserName.setText(pin.getUserName());

            // Save button state
            String myUid = firebase.getCurrentUser() != null
                ? firebase.getCurrentUser().getUid() : "";
            boolean isSaved = pin.getSavedBy() != null && pin.getSavedBy().contains(myUid);
            updateSaveButton(isSaved, pin);

            // Click to open detail
            itemView.setOnClickListener(v -> {
                Intent intent = new Intent(context, PinDetailActivity.class);
                intent.putExtra(PinDetailActivity.EXTRA_PIN_ID, pin.getId());
                context.startActivity(intent);
            });
        }

        void updateSaveButton(boolean isSaved, Pin pin) {
            btnSave.setText(isSaved ? "Saved" : "Save");
            btnSave.setBackgroundTintList(context.getColorStateList(
                isSaved ? R.color.color_saved : R.color.pinta_red));

            btnSave.setOnClickListener(v -> {
                boolean currentlySaved = pin.getSavedBy() != null &&
                    pin.getSavedBy().contains(firebase.getCurrentUser() != null
                        ? firebase.getCurrentUser().getUid() : "");

                if (currentlySaved) {
                    firebase.unsavePin(pin.getId(), new FirebaseHelper.OnCompleteListener<Void>() {
                        @Override public void onSuccess(Void r) {
                            if (pin.getSavedBy() != null && firebase.getCurrentUser() != null)
                                pin.getSavedBy().remove(firebase.getCurrentUser().getUid());
                            updateSaveButton(false, pin);
                        }
                        @Override public void onFailure(String e) {}
                    });
                } else {
                    firebase.savePin(pin.getId(), new FirebaseHelper.OnCompleteListener<Void>() {
                        @Override public void onSuccess(Void r) {
                            if (pin.getSavedBy() != null && firebase.getCurrentUser() != null)
                                pin.getSavedBy().add(firebase.getCurrentUser().getUid());
                            updateSaveButton(true, pin);
                        }
                        @Override public void onFailure(String e) {}
                    });
                }
            });
        }
    }
}
