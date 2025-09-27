package com.example.a1786_coursework.view.adapter;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import com.example.a1786_coursework.R;
import com.example.a1786_coursework.model.Type;
import java.util.List;

public class TypeAdapter extends RecyclerView.Adapter<TypeAdapter.TypeViewHolder> {
    private List<Type> types;
    private OnTypeListener onTypeListener;
    public TypeAdapter(List<Type> types, OnTypeListener listener) {
        this.types = types;
        this.onTypeListener = listener;
    }

    @NonNull
    @Override
    public TypeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_type, parent, false);
        return new TypeViewHolder(view, onTypeListener);
    }

    @Override
    public void onBindViewHolder(@NonNull TypeAdapter.TypeViewHolder holder, int position) {
        Type type = types.get(position);
        holder.name.setText("Name: "+type.getName());
        holder.des.setText("Description: "+type.getDescription());
    }
    public void updateType(List<Type> newTypes) {
        types.clear();
        types.addAll(newTypes);
        notifyDataSetChanged();
    }
    @Override
    public int getItemCount() {
        return types.size();
    }

    public static class  TypeViewHolder extends RecyclerView.ViewHolder {
        TextView name, des;
        Button editButton, deleteButton;
        public TypeViewHolder(@NonNull View itemView, TypeAdapter.OnTypeListener listener) {
            super(itemView);
            name = itemView.findViewById(R.id.name);
            des = itemView.findViewById(R.id.des);
            editButton = itemView.findViewById(R.id.editButton);
            deleteButton = itemView.findViewById(R.id.deleteButton);
            editButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onEditClick(position);
                    }
                }
            });
            deleteButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onDeleteClick(position);
                    }
                }
            });
        }
    }
    public interface OnTypeListener {
        void onEditClick(int position);
        void onDeleteClick(int position);
    }

}