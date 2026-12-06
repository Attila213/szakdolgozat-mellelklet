package com.example.concert_follower_copy;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ArtistAdapter extends RecyclerView.Adapter<ArtistAdapter.MyViewHolder> {
    private final Context context;
    private final ArrayList<Event> originalList;
    private ArrayList<Event> filteredList;

    public ArtistAdapter(Context context, ArrayList<Event> list) {
        this.context = context;
        this.originalList = new ArrayList<>(list);
        this.filteredList = new ArrayList<>(list);
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.artist_entry, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        Event event = filteredList.get(position);
        holder.title.setText(event.getTitle());
        holder.date.setText(String.format("%02d/%02d/%d", event.getDay(), event.getMonth(), event.getYear()));
        holder.location.setText(event.getLocation());

        if(event.isNew()){
            holder.container.setBackgroundColor(ContextCompat.getColor(context,R.color.orange));
            holder.title.setTextColor(ContextCompat.getColor(context,R.color.white));
            holder.date.setTextColor(ContextCompat.getColor(context,R.color.white));
            holder.location.setTextColor(ContextCompat.getColor(context,R.color.white));
            holder.container.setRadius(70);
        }


        holder.openUrlButton.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(event.getUrl()));
            context.startActivity(intent);
        });

    }

    @Override
    public int getItemCount() {
        return filteredList.size();
    }

    // Filter the list based on user input
    public void filterList(String query) {
        filteredList.clear();
        if (query.isEmpty()) {
            filteredList.addAll(originalList);
        } else {
            for (Event event : originalList) {
                if (event.getTitle().toLowerCase().contains(query.toLowerCase())) {
                    filteredList.add(event);
                }
            }
        }
        notifyDataSetChanged();
    }

    public void filterList(ArrayList<Event> list) {
        filteredList.clear();

        for (Event event : list) {
            filteredList.add(event);
        }

        notifyDataSetChanged();
    }



    public static class MyViewHolder extends RecyclerView.ViewHolder {
        TextView title, date, location;
        CardView container;
        Button openUrlButton;
        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.textTitle);
            date = itemView.findViewById(R.id.textDate);
            location = itemView.findViewById(R.id.textLocation);
            container = itemView.findViewById(R.id.container);
            openUrlButton = itemView.findViewById(R.id.urlButton);
        }
    }
}
