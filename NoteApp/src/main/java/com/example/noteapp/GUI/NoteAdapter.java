package com.example.noteapp.GUI;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.noteapp.BUS.NoteBUS;
import com.example.noteapp.DTO.Note;
import com.example.noteapp.R;
import com.example.noteapp.Util.ItemClickListener;

import java.util.List;
import java.util.Random;

import android.widget.TextView;
import android.widget.ImageButton;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.ViewHolder> {

    private List<Note> noteList;
    private final Context context;
    private final NoteBUS noteBUS;

    public interface OnNoteListener {
        void onClick(Note note);
        void onDelete(Note note);
    }

    private OnNoteListener listener;
    public static String colorList[] = {
            "#DC3545", "#28A745", "#007BFF", "#17A2B8", "#FD7E14", "#6F42C1"
    };

    public NoteAdapter(Context context, List<Note> noteList, NoteBUS noteBUS) {
        this.context = context;
        this.noteList = noteList;
        this.noteBUS = noteBUS;
    }

    public interface OnNoteActionListener {
        void onDelete(Note note);
    }

    public void setList(List<Note> list) {
        this.noteList = list;
        notifyDataSetChanged();
    }
    // tiện cho MainActivity xóa 1 note sau khi server/DB xóa xong
    public void removeNoteById(int id) {
        for (int i = 0; i < noteList.size(); i++) {
            if (noteList.get(i).getId() == id) {
                noteList.remove(i);
                notifyItemRemoved(i);
                return;
            }
        }
    }
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(
                LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.note_item, parent, false)

        );
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Note note = noteList.get(position);

        String title = note.getTitle();
        if (title == null || title.trim().isEmpty()) {
            holder.titleText.setText("Không có tiêu đề");
        } else {
            holder.titleText.setText(title);
        }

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

        String reminder = note.getReminderTime();
        if (reminder != null && !reminder.trim().isEmpty()) {
            holder.reminderText.setVisibility(View.VISIBLE);
            holder.reminderText.setText(reminder);
        } else {
            holder.reminderText.setVisibility(View.GONE);
            ViewGroup.MarginLayoutParams layoutParams =
                    (ViewGroup.MarginLayoutParams) holder.dateText.getLayoutParams();
            layoutParams.bottomMargin = 10;
            holder.dateText.setLayoutParams(layoutParams);
        }

        holder.color.setBackgroundColor(
                Color.parseColor(colorList[new Random().nextInt(colorList.length)])
        );


        holder.setItemClickListener((view, pos, isLongClick) -> {
            int realPos = holder.getAdapterPosition();
            if (realPos == RecyclerView.NO_POSITION) return;

            if (isLongClick) {
                processDeleteItem(realPos);
            } else {
                processClickItem(realPos);
            }
        });
    }


    @Override
    public int getItemCount() {
        return noteList == null ? 0 : noteList.size();
    }
    public void removeNote(Note note) {
        int index = noteList.indexOf(note);
        if (index != -1) {
            noteList.remove(index);
            notifyItemRemoved(index);
        }
    }
    class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvContent;
        Button btnDelete;

        NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle   = itemView.findViewById(R.id.tvTitle);
/*            tvContent = itemView.findViewById(R.id.tvContent);
            btnDelete = itemView.findViewById(R.id.btnDelete);*/

            btnDelete.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos == RecyclerView.NO_POSITION) return;
                if (listener == null) return;

                Note note = noteList.get(pos);
                listener.onDelete(note);   // chỉ callback ra ngoài
            });
        }
    }

    private void processClickItem(int position) {
        Note note = noteList.get(position);

        Intent intent = new Intent(context, NewNote.class);
        intent.putExtra("action", "edit");
        intent.putExtra("id", note.getId());
        intent.putExtra("title", note.getTitle());
        intent.putExtra("content", note.getContent());
        intent.putExtra("img_path", note.getPathImage());
        intent.putExtra("reminder_time", note.getReminderTime());
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }


    private void processDeleteItem(int position) {
        AlertDialog.Builder alert = new AlertDialog.Builder(context);

        alert.setTitle("Xóa ghi chú");
        alert.setMessage("Bạn có chắc muốn xóa ghi chú này?");

        alert.setPositiveButton(android.R.string.yes, (dialog, which) -> {
            if (position < 0 || position >= noteList.size()) return;

            int noteId = noteList.get(position).getId();

            // DÙNG SOFT DELETE → CHUYỂN VÀO THÙNG RÁC
            boolean result = noteBUS != null && noteBUS.moveToTrash(noteId);

            if (result) {
                Toast.makeText(context, "Đã chuyển vào thùng rác", Toast.LENGTH_SHORT).show();
                noteList.remove(position);
                notifyItemRemoved(position);
                notifyItemRangeChanged(position, noteList.size());
            } else {
                Toast.makeText(context, "Không thể xóa ghi chú", Toast.LENGTH_SHORT).show();
            }
        });

        alert.setNegativeButton(android.R.string.no, (dialog, which) -> dialog.cancel());
        alert.show();
    }


    class ViewHolder extends RecyclerView.ViewHolder
            implements View.OnClickListener, View.OnLongClickListener {

        private final TextView titleText, contentText, dateText, reminderText;
        private final View color;
        private ItemClickListener itemClickListener;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.titleText);
            contentText = itemView.findViewById(R.id.contentText);
            dateText = itemView.findViewById(R.id.dateText);
            reminderText = itemView.findViewById(R.id.reminderText);
            color = itemView.findViewById(R.id.color);

            itemView.setOnClickListener(this);
            itemView.setOnLongClickListener(this);
        }

        public void setItemClickListener(ItemClickListener itemClickListener) {
            this.itemClickListener = itemClickListener;
        }

        @Override
        public void onClick(View v) {
            if (itemClickListener != null) {
                itemClickListener.onItemClick(v, getAdapterPosition(), false);
            }
        }

        @Override
        public boolean onLongClick(View v) {
            if (itemClickListener != null) {
                itemClickListener.onItemClick(v, getAdapterPosition(), true);
            }
            return true;
        }
    }
}
