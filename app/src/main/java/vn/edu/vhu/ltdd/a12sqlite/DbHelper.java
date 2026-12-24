package vn.edu.vhu.ltdd.a12sqlite;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import androidx.annotation.Nullable;

/**
 * Lớp quản lý tệp cơ sở dữ liệu.
 *
 * SQLiteOpenHelper lo giúp ta ba việc:
 *   - Tạo tệp .db lần đầu ứng dụng cần tới (gọi onCreate).
 *   - Gọi onUpgrade khi DB_VERSION tăng lên.
 *   - Mở sẵn kết nối và giữ lại để dùng nhiều lần.
 *
 * Tệp nằm ở /data/data/<package>/databases/quanlysv.db — chỉ ứng dụng của bạn đọc được.
 *
 * Lịch sử phiên bản:
 *   - Version 1: bảng sinh_vien(id, ma_sv, ho_ten, lop, diem) + 3 dòng mẫu.
 *   - Version 2 (NC4 + NC3): thêm cột email bằng ALTER TABLE, thêm bảng lop và cột
 *     lop_id (khóa ngoại) — dữ liệu cũ được giữ nguyên, không xóa bảng.
 */
public class DbHelper extends SQLiteOpenHelper {

    private static final String TAG = "A12_231A290104";

    public static final String DB_NAME = "quanlysv.db";
    public static final int DB_VERSION = 2;   // TĂNG số này mỗi khi đổi cấu trúc bảng

    public static final String TABLE = "sinh_vien";
    public static final String COL_ID = "id";
    public static final String COL_MA_SV = "ma_sv";
    public static final String COL_HO_TEN = "ho_ten";
    public static final String COL_LOP = "lop";
    public static final String COL_DIEM = "diem";
    public static final String COL_EMAIL = "email";      // NC4 (thêm ở version 2)
    public static final String COL_LOP_ID = "lop_id";    // NC3 (thêm ở version 2)

    public static final String TABLE_LOP = "lop";
    public static final String COL_LOP_MA = "ma_lop";
    public static final String COL_LOP_TEN = "ten_lop";

    /** Câu lệnh tạo bảng sinh_vien (cấu trúc version 2 đầy đủ). */
    private static final String SQL_CREATE_SV =
            "CREATE TABLE " + TABLE + " (" +
            COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_MA_SV + " TEXT NOT NULL UNIQUE, " +   // UNIQUE: không cho trùng MSSV
            COL_HO_TEN + " TEXT NOT NULL, " +
            COL_LOP + " TEXT, " +
            COL_DIEM + " REAL DEFAULT 0, " +
            COL_EMAIL + " TEXT, " +
            COL_LOP_ID + " INTEGER REFERENCES " + TABLE_LOP + "(" + COL_ID + "))";

    /** Câu lệnh tạo bảng lop (NC3). */
    private static final String SQL_CREATE_LOP =
            "CREATE TABLE " + TABLE_LOP + " (" +
            COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_LOP_MA + " TEXT NOT NULL UNIQUE, " +
            COL_LOP_TEN + " TEXT NOT NULL)";

    /** Dữ liệu lớp mẫu cho NC3. */
    private static final String[][] LOP_MAU = {
            {"CNTT", "CNTT K22"},
            {"HTTT", "HTTT K22"},
            {"KTPM", "KTPM K22"},
            {"ATTT", "ATTT K22"}
    };

    public DbHelper(@Nullable Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    /** Chỉ chạy MỘT LẦN, lúc tệp .db chưa tồn tại. */
    @Override
    public void onCreate(SQLiteDatabase db) {
        Log.d(TAG, "DbHelper.onCreate: tạo bảng " + TABLE_LOP + " và " + TABLE);
        db.execSQL(SQL_CREATE_LOP);
        db.execSQL(SQL_CREATE_SV);
        chenDuLieuMau(db);
    }

    /** Thêm lớp mẫu + 3 sinh viên mẫu để màn hình không trống trơn lần đầu chạy. */
    private void chenDuLieuMau(SQLiteDatabase db) {
        for (String[] l : LOP_MAU) {
            db.execSQL("INSERT INTO " + TABLE_LOP + " (" + COL_LOP_MA + ", " + COL_LOP_TEN
                            + ") VALUES (?, ?)",
                    new Object[]{l[0], l[1]});
        }

        // 3 sinh viên mẫu, gắn lop_id = 1 (CNTT K22) và có email mẫu
        db.execSQL("INSERT INTO " + TABLE + " (" + COL_MA_SV + ", " + COL_HO_TEN
                + ", " + COL_LOP + ", " + COL_DIEM + ", " + COL_EMAIL + ", " + COL_LOP_ID + ") VALUES "
                + "('2201234567', 'Nguyễn Văn A', 'CNTT K22', 8.5, 'nguyenvana@vhu.edu.vn', 1), "
                + "('2201234568', 'Trần Thị B', 'CNTT K22', 7.0, 'tranthib@vhu.edu.vn', 1), "
                + "('2201234569', 'Lê Văn C', 'CNTT K22', 9.2, 'levanc@vhu.edu.vn', 1)");
    }

    /**
     * Chạy khi DB_VERSION tăng.
     *
     * NC4: nâng cấp từ version 1 lên version 2 KHÔNG xóa bảng mà dùng ALTER TABLE
     * để giữ lại toàn bộ dữ liệu người dùng đã thêm ở version 1.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w(TAG, "DbHelper.onUpgrade: " + oldVersion + " → " + newVersion);

        if (oldVersion < 2) {
            // NC4: thêm cột email — SQLite tự gán NULL cho các dòng cũ, dữ liệu còn nguyên
            db.execSQL("ALTER TABLE " + TABLE + " ADD COLUMN " + COL_EMAIL + " TEXT");
            Log.d(TAG, "onUpgrade: ALTER TABLE " + TABLE + " ADD COLUMN " + COL_EMAIL + " TEXT");

            // NC3: thêm bảng lop + cột lop_id, sau đó gắn các dòng cũ vào lớp tương ứng
            db.execSQL(SQL_CREATE_LOP);
            db.execSQL("ALTER TABLE " + TABLE + " ADD COLUMN " + COL_LOP_ID + " INTEGER REFERENCES " + TABLE_LOP + "(" + COL_ID + ")");
            Log.d(TAG, "onUpgrade: tạo bảng " + TABLE_LOP + " + thêm cột " + COL_LOP_ID);
            for (String[] l : LOP_MAU) {
                db.execSQL("INSERT INTO " + TABLE_LOP + " (" + COL_LOP_MA + ", " + COL_LOP_TEN
                                + ") VALUES (?, ?)",
                        new Object[]{l[0], l[1]});
            }
            // Gắn các dòng cũ (version 1) với bảng lop theo đúng tên lớp trong cột lop
            db.execSQL("UPDATE " + TABLE + " SET " + COL_LOP_ID + " = (SELECT " + COL_ID
                    + " FROM " + TABLE_LOP + " WHERE " + TABLE_LOP + "." + COL_LOP_TEN
                    + " = " + TABLE + "." + COL_LOP + ") WHERE " + COL_LOP_ID + " IS NULL");
            Log.d(TAG, "onUpgrade: đã gắn " + COL_LOP_ID + " cho dữ liệu cũ, giữ nguyên các dòng");
        }
    }

    /**
     * Không dùng trong bài lab này: onUpgrade đã được viết theo kiểu giữ dữ liệu (ALTER TABLE)
     * nên không cần onDowngrade xóa bảng.
     */
    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w(TAG, "DbHelper.onDowngrade: bỏ qua " + oldVersion + " → " + newVersion);
    }
}
