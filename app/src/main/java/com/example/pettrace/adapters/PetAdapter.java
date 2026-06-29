package com.example.pettrace.adapters;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.pettrace.R;
import com.example.pettrace.models.Pet;

import java.util.List;

public class PetAdapter extends RecyclerView.Adapter<PetAdapter.PetViewHolder> {

    private final List<Pet> pets;

    public PetAdapter(List<Pet> pets) {
        this.pets = pets;
    }

    @NonNull
    @Override
    public PetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_report, parent, false);
        return new PetViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull PetViewHolder h, int position) {
        Pet pet = pets.get(position);

        String name = !TextUtils.isEmpty(pet.getPetName()) ? pet.getPetName() : pet.getBreed();
        h.tvName.setText(name);
        h.tvLocation.setText(pet.getBreed());
        h.tvUrgent.setVisibility(View.GONE);

        String status = pet.getStatus() == null ? "" : pet.getStatus();
        h.tvBadge.setText(status);
        if ("MISSING".equalsIgnoreCase(status)) {
            h.tvBadge.setBackgroundResource(R.drawable.bg_badge_missing);
            h.tvBadge.setTextColor(0xFFC2185B);
        } else {
            h.tvBadge.setBackgroundResource(R.drawable.bg_badge_stray);
            h.tvBadge.setTextColor(0xFF9A7B00);
        }

        if (!TextUtils.isEmpty(pet.getImageUrl())) {
            Glide.with(h.itemView.getContext())
                    .load(pet.getImageUrl())
                    .centerCrop()
                    .into(h.ivThumb);
        } else {
            h.ivThumb.setImageResource(R.drawable.ic_paw);
        }

        h.ivFavorite.setColorFilter(pet.isFavorite() ? 0xFFDD2A7B : 0xFFD0C8DC);
        h.ivFavorite.setOnClickListener(v -> {
            pet.setFavorite(!pet.isFavorite());
            notifyItemChanged(position);
        });
    }

    @Override
    public int getItemCount() {
        return pets.size();
    }

    static class PetViewHolder extends RecyclerView.ViewHolder {
        TextView tvUrgent, tvBadge, tvName, tvLocation;
        ImageView ivThumb, ivFavorite;

        PetViewHolder(@NonNull View v) {
            super(v);
            tvUrgent = v.findViewById(R.id.tvUrgent);
            tvBadge = v.findViewById(R.id.tvBadge);
            tvName = v.findViewById(R.id.tvName);
            tvLocation = v.findViewById(R.id.tvLocation);
            ivThumb = v.findViewById(R.id.ivThumb);
            ivFavorite = v.findViewById(R.id.ivFavorite);
        }
    }
}