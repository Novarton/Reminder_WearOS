package com.example.reminder;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import androidx.wear.widget.WearableRecyclerView;

public class WearableAdapter extends WearableRecyclerView.Adapter<WearableAdapter.ViewHolder> {
    private final ArrayAdapter<String> adapter;

    public WearableAdapter(ArrayAdapter<String> adapter) {
        this.adapter = adapter;
    }

    public static class ViewHolder extends WearableRecyclerView.ViewHolder {
        TextView textView;
        public ViewHolder(View view) {
            super(view);
            textView = view.findViewById(android.R.id.text1);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_1, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        holder.textView.setText(adapter.getItem(position));
    }

    @Override
    public int getItemCount() {
        return adapter.getCount();
    }
}
