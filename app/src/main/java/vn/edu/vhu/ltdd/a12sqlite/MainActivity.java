package vn.edu.vhu.ltdd.a12sqlite;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // MSSV 231A290104: dùng làm TAG log và tên app A12_231A290104
    private static final String TAG = "A12_231A290104";

    // NC1: SharedPreferences lưu tên lớp mặc định
    private static final String PREFS_NAME = "cai_dat";
    private static final String KEY_LOP_MAC_DINH = "lop_mac_dinh";

    private SinhVienDao dao;
    private final List<SinhVien> danhSach = new ArrayList<>();
    private SinhVienAdapter adapter;

    private EditText edtMaSv, edtHoTen, edtLop, edtDiem, edtEmail;
    private TextView tvThongKe, tvLopMacDinh;

    private SharedPreferences prefs;
    private String lopMacDinh;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        edtMaSv = findViewById(R.id.edtMaSv);
        edtHoTen = findViewById(R.id.edtHoTen);
        edtLop = findViewById(R.id.edtLop);
        edtDiem = findViewById(R.id.edtDiem);
        edtEmail = findViewById(R.id.edtEmail);
        tvThongKe = findViewById(R.id.tvThongKe);
        tvLopMacDinh = findViewById(R.id.tvLopMacDinh);
        Button btnThem = findViewById(R.id.btnThem);

        RecyclerView rv = findViewById(R.id.rvSinhVien);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SinhVienAdapter(danhSach);
        rv.setAdapter(adapter);

        // NC1: đọc tên lớp mặc định đã lưu trong SharedPreferences (file "cai_dat")
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        lopMacDinh = prefs.getString(KEY_LOP_MAC_DINH, getString(R.string.default_lop));
        edtLop.setText(lopMacDinh);
        tvLopMacDinh.setText(getString(R.string.lop_mac_dinh, lopMacDinh));
        Log.d(TAG, "onCreate: NC1 SharedPreferences lopMacDinh='" + lopMacDinh + "'");

        // Tạo DAO — chính lúc này tệp .db được tạo nếu chưa có
        dao = new SinhVienDao(this);
        napDanhSach();

        btnThem.setOnClickListener(v -> themSinhVien());
    }

    /** Đọc lại toàn bộ dữ liệu từ CSDL và vẽ lại danh sách. */
    private void napDanhSach() {
        danhSach.clear();
        danhSach.addAll(dao.layTatCa());
        adapter.notifyDataSetChanged();

        int tong = dao.dem();
        double diemTb = dao.diemTrungBinh();
        int dat = dao.demDat();            // NC2: COUNT(*) WHERE diem >= 5
        double caoNhat = dao.diemCaoNhat(); // NC2: MAX(diem)
        tvThongKe.setText(getString(R.string.thong_ke, tong, diemTb)
                + "\n" + getString(R.string.thong_ke_nc2, dat, caoNhat));

        Log.d(TAG, "napDanhSach: " + danhSach.size() + " sinh viên (JOIN lop) | tổng=" + tong
                + ", điểm TB=" + String.format(Locale.US, "%.2f", diemTb)
                + ", đạt=" + dat + ", cao nhất=" + String.format(Locale.US, "%.1f", caoNhat));
    }

    private void themSinhVien() {
        String maSv = edtMaSv.getText().toString().trim();
        String hoTen = edtHoTen.getText().toString().trim();
        String lop = edtLop.getText().toString().trim();
        String diemStr = edtDiem.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();

        if (!maSv.matches("\\d{10}")) {
            edtMaSv.setError(getString(R.string.err_ma_sv));
            edtMaSv.requestFocus();
            return;
        }
        if (hoTen.isEmpty()) {
            edtHoTen.setError(getString(R.string.err_ho_ten));
            edtHoTen.requestFocus();
            return;
        }
        double diem;
        try {
            diem = Double.parseDouble(diemStr);
        } catch (NumberFormatException e) {
            edtDiem.setError(getString(R.string.err_diem));
            edtDiem.requestFocus();
            return;
        }
        if (Double.isNaN(diem) || diem < 0 || diem > 10) {
            edtDiem.setError(getString(R.string.err_diem_range));
            edtDiem.requestFocus();
            return;
        }
        if (!email.isEmpty() && !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            edtEmail.setError(getString(R.string.err_email));
            edtEmail.requestFocus();
            return;
        }
        // NC1: lớp để trống thì dùng lớp mặc định đã lưu trong SharedPreferences
        if (lop.isEmpty()) {
            lop = lopMacDinh;
        }

        long id = dao.themMoi(new SinhVien(maSv, hoTen, lop, diem, email.isEmpty() ? null : email));
        if (id == -1) {
            // Vi phạm ràng buộc UNIQUE của cột ma_sv (hoặc lỗi SQLite khác)
            edtMaSv.setError(getString(R.string.err_trung_ma));
            edtMaSv.requestFocus();
            Toast.makeText(this, R.string.err_trung_ma, Toast.LENGTH_SHORT).show();
            Log.w(TAG, "themSinhVien thất bại: id = -1 (trùng ma_sv='" + maSv + "')");
            return;
        }

        Log.d(TAG, "themSinhVien OK: id=" + id + ", ma_sv='" + maSv + "', ho_ten='" + hoTen
                + "', lop='" + lop + "', diem=" + diemStr + ", email='" + email + "'");
        Toast.makeText(this, getString(R.string.da_them, id), Toast.LENGTH_SHORT).show();

        // NC1: ghi lại tên lớp vừa dùng làm lớp mặc định cho lần sau
        lopMacDinh = lop;
        prefs.edit().putString(KEY_LOP_MAC_DINH, lopMacDinh).apply();
        tvLopMacDinh.setText(getString(R.string.lop_mac_dinh, lopMacDinh));
        Log.d(TAG, "NC1 SharedPreferences: lưu lop_mac_dinh='" + lopMacDinh + "'");

        edtMaSv.setText("");
        edtHoTen.setText("");
        edtDiem.setText("");
        edtEmail.setText("");
        edtMaSv.requestFocus();

        napDanhSach();   // đọc lại từ CSDL để chắc chắn màn hình khớp dữ liệu thật
    }

    @Override
    protected void onDestroy() {
        dao.dong();      // trả lại kết nối CSDL
        super.onDestroy();
    }
}
