package com.example.noteapp.GUI;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.example.noteapp.BUS.NoteBUS;
import com.example.noteapp.DTO.Note;
import com.example.noteapp.R;

import java.util.List;

public class TrashAdapter extends RecyclerView.Adapter<TrashAdapter.ViewHolder> {

    public interface OnTrashChangedListener {
        void onChanged();     // gọi lại để TrashActivity checkEmpty()
    }

    private final Context context;
    private final List<Note> trashList;
    private final NoteBUS noteBUS;
    private final OnTrashChangedListener listener;

    public TrashAdapter(Context context,
                        List<Note> trashList,
                        NoteBUS noteBUS,
                        OnTrashChangedListener listener) {
        this.context = context;
        this.trashList = trashList;
        this.noteBUS = noteBUS;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.note_item, parent, false);   // dùng lại layout note_item
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Note note = trashList.get(position);

        // hiển thị giống NoteAdapter
        String title = note.getTitle();
        holder.titleText.setText(
                (title == null || title.trim().isEmpty()) ? "Không có tiêu đề" : title
        );

        String content = note.getContent();
        holder.contentText.setText(content == null ? "" : content);

        String updatedAt = note.getUpdatedAt();
        String createdAt = note.getCreatedAt();
        if (updatedAt != null && !updatedAt.trim().isEmpty()) {
            holder.dateText.setText(updatedAt);
        } else if (createdAt != null) {
            holder.dateText.setText(createdAt);
        } else {
            holder.dateText.setText("");
        }

        // NHẤN LÂU để xóa vĩnh viễn
        holder.itemView.setOnLongClickListener(v -> {
            showDeleteForeverDialog(holder.getAdapterPosition());
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return trashList == null ? 0 : trashList.size();
    }

    private void showDeleteForeverDialog(int position) {
        if (position == RecyclerView.NO_POSITION) return;

        Note note = trashList.get(position);

        new AlertDialog.Builder(context)
                .setTitle("Xóa vĩnh viễn")
                .setMessage("Ghi chú sẽ bị xóa vĩnh viễn, không thể khôi phục.")
                .setNegativeButton("HỦY", null)
                .setPositiveButton("XÓA", (d, w) -> {
                    boolean ok = noteBUS.deleteForever(note.getId());
                    if (ok) {
                        trashList.remove(position);
                        notifyItemRemoved(position);
                        if (listener != null) listener.onChanged();
                        Toast.makeText(context,
                                "Đã xóa vĩnh viễn", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context,
                                "Không thể xóa", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView titleText, contentText, dateText, reminderText;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            titleText    = itemView.findViewById(R.id.titleText);
            contentText  = itemView.findViewById(R.id.contentText);
            dateText     = itemView.findViewById(R.id.dateText);
            reminderText = itemView.findViewById(R.id.reminderText);
        }
    }
}

