package com.cafeteria.mobile.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.cafeteria.mobile.R;
import com.cafeteria.mobile.model.MenuItem;

import java.util.List;

public class MenuAdapter extends RecyclerView.Adapter<MenuAdapter.MenuViewHolder> {
    private List<MenuItem> menuList;

    public MenuAdapter(List<MenuItem> menuList) {
        this.menuList = menuList;
    }

    @NonNull
    @Override
    public MenuViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_menu, parent, false);
        return new MenuViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MenuViewHolder holder, int position) {
        MenuItem item = menuList.get(position);
        
        String day = item.getDay() != null ? item.getDay().toUpperCase() : "UNKNOWN";
        String type = item.getType() != null ? item.getType().toUpperCase() : "UNKNOWN";
        
        holder.txtDayType.setText(day + " - " + type);
        holder.txtDescription.setText(item.getDesc());
        holder.txtTime.setText("Time: " + item.getTime());

        // LOAD IMAGE FROM SERVER (Professional Way)
        // Using the same BASE_URL from RetrofitClient to ensure port consistency
        String imageUrl = com.cafeteria.mobile.api.RetrofitClient.BASE_URL + item.getPhoto();
        
        Glide.with(holder.itemView.getContext())
                .load(imageUrl)
                .placeholder(R.drawable.placeholder_food)
                .error(R.drawable.placeholder_food) // Fallback in case of error
                .into(holder.imgMenu);
    }

    @Override
    public int getItemCount() {
        return menuList.size();
    }

    public static class MenuViewHolder extends RecyclerView.ViewHolder {
        ImageView imgMenu;
        TextView txtDayType, txtDescription, txtTime;

        public MenuViewHolder(@NonNull View itemView) {
            super(itemView);
            imgMenu = itemView.findViewById(R.id.imgMenu);
            txtDayType = itemView.findViewById(R.id.txtDayType);
            txtDescription = itemView.findViewById(R.id.txtDescription);
            txtTime = itemView.findViewById(R.id.txtTime);
        }
    }
}
