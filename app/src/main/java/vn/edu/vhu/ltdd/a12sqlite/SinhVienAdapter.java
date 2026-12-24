package vn.edu.vhu.ltdd.a12sqlite;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

/** Adapter RecyclerView — đúng mẫu đã học ở Lab A10. */
public class SinhVienAdapter extends RecyclerView.Adapter<SinhVienAdapter.SvViewHolder> {

    static class SvViewHolder extends RecyclerView.ViewHolder {
        final TextView tvHoTen, tvMaLop, tvEmail, tvDiem;

        SvViewHolder(@NonNull View itemView) {
            super(itemView);
            tvHoTen = itemView.findViewById(R.id.tvHoTen);
            tvMaLop = itemView.findViewById(R.id.tvMaLop);
            tvEmail = itemView.findViewById(R.id.tvEmail);
            tvDiem = itemView.findViewById(R.id.tvDiem);
        }
    }

    private final List<SinhVien> danhSach;

    public SinhVienAdapter(List<SinhVien> danhSach) {
        this.danhSach = danhSach;
    }

    @NonNull
    @Override
    public SvViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_sinh_vien, parent, false);
        return new SvViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull SvViewHolder holder, int position) {
        SinhVien sv = danhSach.get(position);
        holder.tvHoTen.setText(sv.getHoTen());
        // NC3: lớp lấy từ bảng lop qua JOIN (ten_lop), nếu chưa có thì hiện cột lop
        holder.tvMaLop.setText(holder.itemView.getContext()
                .getString(R.string.ma_lop_format, sv.getMaSv(), sv.lopHienThi()));
        // NC4: email thêm ở DB_VERSION 2 — dòng cũ chưa có email thì ẩn đi
        String email = sv.getEmail();
        if (email != null && !email.trim().isEmpty()) {
            holder.tvEmail.setVisibility(View.VISIBLE);
            holder.tvEmail.setText(email);
        } else {
            holder.tvEmail.setVisibility(View.GONE);
        }
        holder.tvDiem.setText(String.format(Locale.US, "%.1f", sv.getDiem()));
    }

    @Override
    public int getItemCount() {
        return danhSach.size();
    }
}
