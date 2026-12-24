package vn.edu.vhu.ltdd.a12sqlite;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * DAO (Data Access Object) — nơi DUY NHẤT trong ứng dụng biết tới SQL.
 * Activity chỉ gọi themMoi(), layTatCa()… chứ không tự viết câu lệnh SQL.
 * Nhờ vậy, sau này đổi sang Room hay sang API mạng thì chỉ sửa lớp này.
 */
public class SinhVienDao {

    private static final String TAG = "A12_231A290104";

    private final DbHelper helper;

    public SinhVienDao(Context context) {
        this.helper = new DbHelper(context.getApplicationContext());
    }

    /**
     * Thêm một sinh viên.
     * - Dùng ContentValues (cặp tên cột → giá trị) thay cho việc nối chuỗi SQL.
     * - NC3: tự tìm/tạo dòng trong bảng lop theo tên lớp rồi ghi lop_id.
     *
     * @return id vừa được SQLite cấp, hoặc -1 nếu thất bại (ví dụ trùng mã sinh viên).
     */
    public long themMoi(SinhVien sv) {
        SQLiteDatabase db = helper.getWritableDatabase();

        ContentValues v = new ContentValues();
        v.put(DbHelper.COL_MA_SV, sv.getMaSv());
        v.put(DbHelper.COL_HO_TEN, sv.getHoTen());
        v.put(DbHelper.COL_LOP, sv.getLop());
        v.put(DbHelper.COL_DIEM, sv.getDiem());
        if (sv.getEmail() != null) {
            v.put(DbHelper.COL_EMAIL, sv.getEmail());
        }
        long lopId = layHoacTaoLop(db, sv.getLop());     // NC3
        if (lopId > 0) {
            v.put(DbHelper.COL_LOP_ID, lopId);
        }

        // insert trả về -1 khi vi phạm ràng buộc (ở đây là UNIQUE của ma_sv)
        long id;
        try {
            id = db.insert(DbHelper.TABLE, null, v);
        } catch (SQLiteException e) {
            // Chỉ xảy ra khi tệp .db cũ chưa được nâng cấp (ví dụ thiếu cột email)
            Log.e(TAG, "themMoi lỗi SQLite: " + e.getMessage());
            return -1;
        }
        if (id != -1) {
            sv.setId(id);
            sv.setLopId(lopId);
        } else {
            Log.w(TAG, "themMoi trả về -1: vi phạm ràng buộc (ma_sv='" + sv.getMaSv() + "')");
        }
        return id;
    }

    /**
     * NC3: tìm lớp theo ten_lop (hoặc ma_lop); nếu chưa có thì tạo mới trong bảng lop.
     * @return id của dòng trong bảng lop, hoặc -1 nếu tên lớp rỗng.
     */
    private long layHoacTaoLop(SQLiteDatabase db, String tenLop) {
        if (tenLop == null || tenLop.trim().isEmpty()) return -1;
        String ten = tenLop.trim();

        Cursor c = db.rawQuery("SELECT " + DbHelper.COL_ID + " FROM " + DbHelper.TABLE_LOP
                + " WHERE " + DbHelper.COL_LOP_TEN + " = ? OR " + DbHelper.COL_LOP_MA + " = ? LIMIT 1",
                new String[]{ten, ten});
        try {
            if (c.moveToFirst()) return c.getLong(0);
        } finally {
            c.close();
        }

        ContentValues lv = new ContentValues();
        lv.put(DbHelper.COL_LOP_MA, ten.toUpperCase(Locale.ROOT));
        lv.put(DbHelper.COL_LOP_TEN, ten);
        long idMoi = db.insertWithOnConflict(DbHelper.TABLE_LOP, null, lv, SQLiteDatabase.CONFLICT_IGNORE);

        // Nếu một tiến trình khác vừa chèn cùng ma_lop thì đọc lại id hiện có
        Cursor c2 = db.rawQuery("SELECT " + DbHelper.COL_ID + " FROM " + DbHelper.TABLE_LOP
                + " WHERE " + DbHelper.COL_LOP_TEN + " = ? LIMIT 1", new String[]{ten});
        try {
            if (c2.moveToFirst()) return c2.getLong(0);
        } finally {
            c2.close();
        }
        return idMoi;
    }

    /**
     * Lấy toàn bộ danh sách, sắp xếp theo họ tên.
     * NC3: JOIN bảng sinh_vien với bảng lop để lấy ten_lop.
     */
    public List<SinhVien> layTatCa() {
        List<SinhVien> ds = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();

        // rawQuery cho truy vấn JOIN (query(...) không làm được JOIN)
        String sql = "SELECT sv." + DbHelper.COL_ID + " AS id, sv." + DbHelper.COL_MA_SV
                + " AS ma_sv, sv." + DbHelper.COL_HO_TEN + " AS ho_ten, sv." + DbHelper.COL_LOP
                + " AS lop, sv." + DbHelper.COL_DIEM + " AS diem, sv." + DbHelper.COL_EMAIL
                + " AS email, sv." + DbHelper.COL_LOP_ID + " AS lop_id, l." + DbHelper.COL_LOP_TEN
                + " AS ten_lop FROM " + DbHelper.TABLE + " sv LEFT JOIN " + DbHelper.TABLE_LOP
                + " l ON sv." + DbHelper.COL_LOP_ID + " = l." + DbHelper.COL_ID
                + " ORDER BY sv." + DbHelper.COL_HO_TEN + " ASC, sv." + DbHelper.COL_ID + " ASC";
        Cursor c = db.rawQuery(sql, null);

        // try-finally để Cursor LUÔN được đóng, kể cả khi có lỗi giữa chừng
        try {
            // Lấy chỉ số cột MỘT LẦN trước vòng lặp cho nhanh
            int iId = c.getColumnIndexOrThrow(DbHelper.COL_ID);
            int iMa = c.getColumnIndexOrThrow(DbHelper.COL_MA_SV);
            int iTen = c.getColumnIndexOrThrow(DbHelper.COL_HO_TEN);
            int iLop = c.getColumnIndexOrThrow(DbHelper.COL_LOP);
            int iDiem = c.getColumnIndexOrThrow(DbHelper.COL_DIEM);
            int iEmail = c.getColumnIndexOrThrow(DbHelper.COL_EMAIL);
            int iLopId = c.getColumnIndexOrThrow(DbHelper.COL_LOP_ID);
            int iTenLop = c.getColumnIndexOrThrow("ten_lop");

            while (c.moveToNext()) {       // con trỏ bắt đầu TRƯỚC dòng đầu tiên
                ds.add(new SinhVien(
                        c.getLong(iId),
                        c.getString(iMa),
                        c.getString(iTen),
                        c.getString(iLop),
                        c.getDouble(iDiem),
                        c.isNull(iEmail) ? null : c.getString(iEmail),
                        c.isNull(iLopId) ? -1 : c.getLong(iLopId),
                        c.isNull(iTenLop) ? null : c.getString(iTenLop)));
            }
        } finally {
            c.close();
        }
        return ds;
    }

    /** Đếm số dòng bằng câu truy vấn thô — minh họa rawQuery. */
    public int dem() {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + DbHelper.TABLE, null);
        try {
            return c.moveToFirst() ? c.getInt(0) : 0;
        } finally {
            c.close();
        }
    }

    /** Điểm trung bình của cả lớp — minh họa hàm tổng hợp AVG của SQL. */
    public double diemTrungBinh() {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT AVG(" + DbHelper.COL_DIEM + ") FROM " + DbHelper.TABLE, null);
        try {
            if (c.moveToFirst() && !c.isNull(0)) return c.getDouble(0);
            return 0;
        } finally {
            c.close();
        }
    }

    /** NC2: số sinh viên đạt (điểm ≥ 5) — COUNT(*) có điều kiện WHERE. */
    public int demDat() {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + DbHelper.TABLE
                + " WHERE " + DbHelper.COL_DIEM + " >= ?", new String[]{"5"});
        try {
            return c.moveToFirst() ? c.getInt(0) : 0;
        } finally {
            c.close();
        }
    }

    /** NC2: điểm cao nhất — hàm tổng hợp MAX(diem); bảng rỗng thì MAX trả về NULL → 0. */
    public double diemCaoNhat() {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT MAX(" + DbHelper.COL_DIEM + ") FROM " + DbHelper.TABLE, null);
        try {
            if (c.moveToFirst() && !c.isNull(0)) return c.getDouble(0);
            return 0;
        } finally {
            c.close();
        }
    }

    /** Gọi khi không dùng nữa (ví dụ trong onDestroy của Activity). */
    public void dong() {
        helper.close();
    }
}
