# Lab A12 – SQLite: tạo CSDL, thêm & truy vấn dữ liệu

**Sinh viên:** Trần Phước Vinh – MSSV **231A290104**
**Học phần:** INT4211 – Lập trình trên các thiết bị di động (Android, Java) · Trường Đại học Văn Hiến
**Hình thức:** bài cá nhân · Tuần 12

Ứng dụng Android **A12_231A290104** quản lý sinh viên bằng SQLite: tạo CSDL bằng `SQLiteOpenHelper`, thêm dữ liệu bằng `ContentValues`, đọc dữ liệu bằng `Cursor`, hiển thị danh sách bằng `RecyclerView`, thống kê tổng / điểm trung bình và làm **cả 4 bài nâng cao** (SharedPreferences, thống kê đạt & điểm cao nhất, bảng `lop` + JOIN, nâng `DB_VERSION` lên 2 thêm cột `email` bằng `ALTER TABLE`).

| Màn hình lần đầu | Sau khi thêm đủ 8 sinh viên |
| --- | --- |
| ![Mở app lần đầu](docs/screenshots/01_mo_app_lan_dau.png) | ![Danh sách cuối](docs/screenshots/08b_danh_sach_cuoi.png) |

---

## 1. Chức năng

**Cơ bản (theo hướng dẫn Lab A12)**

- Mở app lần đầu: `DbHelper.onCreate()` tạo bảng `lop`, `sinh_vien` và chèn 4 lớp mẫu + 3 sinh viên mẫu.
- Form nhập: MSSV (đúng 10 chữ số), Họ tên, Lớp, Điểm, Email (tùy chọn).
- Nút **Thêm vào CSDL**: kiểm tra dữ liệu đầu vào → `SinhVienDao.themMoi()` dùng `ContentValues` + `db.insert()` → kiểm tra `id == -1` để báo lỗi trùng MSSV tại ô nhập, giữ nguyên form; nếu thành công thì Toast “Đã thêm, id = …”, xóa form, đọc lại danh sách.
- Danh sách `RecyclerView`: mỗi dòng gồm MSSV · tên lớp, Họ tên, email (ẩn nếu trống), Điểm; sắp theo họ tên.
- Dòng thống kê: Tổng số sinh viên · Điểm trung bình · Đạt (≥ 5) · Điểm cao nhất.
- Dữ liệu nằm trên đĩa (`quanlysv.db`): tắt hẳn app rồi mở lại vẫn còn.

**Bài nâng cao (làm cả 4/4, yêu cầu tối thiểu 2)**

| Bài | Nội dung | Cài đặt |
| --- | --- | --- |
| **NC1** | Lưu tên lớp mặc định bằng `SharedPreferences` | File `cai_dat`, khóa `lop_mac_dinh`: đọc trong `onCreate` (mặc định “CNTT K22”), điền sẵn ô Lớp; ghi lại sau mỗi lần thêm thành công; để trống ô Lớp thì dùng lớp mặc định. |
| **NC2** | Thống kê số sinh viên đạt (≥ 5) và điểm cao nhất | `SinhVienDao.demDat()` → `SELECT COUNT(*) … WHERE diem >= ?`; `diemCaoNhat()` → `SELECT MAX(diem)` (bảng rỗng → 0). |
| **NC3** | Bảng thứ hai `lop` + truy vấn JOIN | Bảng `lop(id, ma_lop, ten_lop)` + cột `sinh_vien.lop_id REFERENCES lop(id)`; `layHoacTaoLop()` tìm/tạo lớp; `layTatCa()` dùng `LEFT JOIN lop` để lấy `ten_lop`. |
| **NC4** | Nâng `DB_VERSION` lên 2, thêm cột `email` bằng `ALTER TABLE` (giữ dữ liệu cũ) | `DB_VERSION = 2`; `onUpgrade` (khi `oldVersion < 2`): `ALTER TABLE sinh_vien ADD COLUMN email TEXT` — dòng cũ nhận `NULL`, dòng mới lưu email thật; **không** `DROP TABLE`. |

---

## 2. Công nghệ & môi trường

| Thành phần | Phiên bản |
| --- | --- |
| Ngôn ngữ | Java 11 · Android Studio (AI-261.26222.65.2614.16204760) |
| Android Gradle Plugin / Gradle | 9.4.1 / 9.6.0 (wrapper có sẵn) |
| compileSdk / targetSdk / minSdk | 37 / 37 / 24 |
| Thư viện | appcompat 1.8.0, material 1.14.0, activity-ktx 1.13.0, constraintlayout 2.2.2 |
| Ứng dụng | `vn.edu.vhu.ltdd.a12sqlite` · tên app `A12_231A290104` · log tag `A12_231A290104` |
| Thiết bị kiểm thử | AVD Pixel 6 – **Android 15 (API 35)**, 1080×2400, 420 dpi, x86_64 |
| Công cụ kiểm chứng | `adb`, `sqlite3` (platform-tools), `logcat`, `ffmpeg` (dựng video) |

> `local.properties`, `.gradle/`, `build/`, `app/build/`, `.idea/` không đưa lên Git (xem `.gitignore`). Sau khi clone, mở bằng Android Studio hoặc tạo `local.properties` trỏ tới SDK của máy rồi build.

---

## 3. Cấu trúc project

```
A12_231A290104/
├── app/src/main/
│   ├── java/vn/edu/vhu/ltdd/a12sqlite/
│   │   ├── DbHelper.java          # SQLiteOpenHelper: onCreate, onUpgrade (DB_VERSION = 2), hằng số bảng/cột
│   │   ├── SinhVienDao.java       # DAO – nơi DUY NHẤT chứa SQL (insert, query, Cursor try–finally, NC2, NC3)
│   │   ├── SinhVien.java          # model 1 dòng sinh_vien (+ ten_lop từ JOIN)
│   │   ├── SinhVienAdapter.java   # RecyclerView.Adapter
│   │   └── MainActivity.java      # giao diện, kiểm tra dữ liệu, NC1 SharedPreferences – KHÔNG có SQL
│   ├── res/layout/activity_main.xml, item_sinh_vien.xml
│   └── res/values/strings.xml     # chuỗi tiếng Việt
├── gradle/libs.versions.toml, gradle/wrapper/, gradlew, gradlew.bat
├── build.gradle.kts, settings.gradle.kts, gradle.properties
├── docs/
│   ├── BaoCao_LabA12_TranPhuocVinh_231A290104.docx / .pdf     # báo cáo (bản PDF 52 trang, 27 hình, 55 bảng)
│   ├── report.html                                            # bản HTML tự chứa của báo cáo (ảnh nhúng base64, mở bằng trình duyệt)
│   ├── A12_231A290104_demo.mp4                                # video demo 1 phút 31 giây (91 s)
│   ├── screenshots/      28 ảnh PNG minh chứng
│   ├── sql/              01…08 – output thô của sqlite3 trên tệp .db thật
│   ├── db/               quanlysv_final_8sv.db, quanlysv_upgrade_4sv.db
│   ├── apk/              A12_231A290104_debug.apk (bản v2 cuối)
│   └── logcat_*.txt      logcat app (38 dòng) + 3 logcat kịch bản nâng cấp
└── README.md
```

**Mẫu DAO:** `MainActivity` chỉ gọi `dao.themMoi()`, `dao.layTatCa()`, `dao.dem()`, `dao.diemTrungBinh()`, `dao.demDat()`, `dao.diemCaoNhat()` — không có chuỗi `SELECT`/`INSERT` nào trong Activity. Mọi `Cursor` đều nằm trong `try { … } finally { c.close(); }`; duyệt danh sách bằng `while (c.moveToNext())`.

---

## 4. Cơ sở dữ liệu

Tệp: `/data/data/vn.edu.vhu.ltdd.a12sqlite/databases/quanlysv.db` · `DB_VERSION = 2` (`PRAGMA user_version = 2`)

```sql
CREATE TABLE lop (
    id      INTEGER PRIMARY KEY AUTOINCREMENT,
    ma_lop  TEXT NOT NULL UNIQUE,
    ten_lop TEXT NOT NULL
);

CREATE TABLE sinh_vien (
    id      INTEGER PRIMARY KEY AUTOINCREMENT,
    ma_sv   TEXT NOT NULL UNIQUE,          -- chống trùng MSSV: insert() trả về -1
    ho_ten  TEXT NOT NULL,
    lop     TEXT,                          -- tên lớp dạng chuỗi (cột cũ, vẫn lưu để tương thích)
    diem    REAL DEFAULT 0,
    email   TEXT,                          -- NC4: thêm ở version 2 bằng ALTER TABLE
    lop_id  INTEGER REFERENCES lop(id)     -- NC3: khóa ngoại, thêm ở version 2
);
```

- **Dữ liệu mẫu** (chỉ khi tạo mới): 4 lớp `CNTT / HTTT / KTPM / ATTT` (K22) và 3 sinh viên Nguyễn Văn A (8.5), Trần Thị B (7.0), Lê Văn C (9.2), đều thuộc `CNTT K22`, có email mẫu.
- **`onCreate`** chỉ chạy một lần lúc tệp `.db` chưa tồn tại; **`onUpgrade(db, old, new)`** chỉ chạy khi `DB_VERSION` trong code lớn hơn `user_version` của tệp:

```java
@Override
public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    if (oldVersion < 2) {
        db.execSQL("ALTER TABLE sinh_vien ADD COLUMN email TEXT");             // NC4 – dòng cũ nhận NULL
        db.execSQL(SQL_CREATE_LOP);                                            // NC3
        db.execSQL("ALTER TABLE sinh_vien ADD COLUMN lop_id INTEGER REFERENCES lop(id)");
        for (String[] l : LOP_MAU) { /* INSERT 4 lớp mẫu */ }
        db.execSQL("UPDATE sinh_vien SET lop_id = (SELECT id FROM lop WHERE lop.ten_lop = sinh_vien.lop)"
                 + " WHERE lop_id IS NULL");                                   // gắn lớp cho dòng cũ
    }
}
```

---

## 5. Build & chạy

**Cách 1 – Android Studio:** mở thư mục project, đợi Gradle sync, chọn AVD (API 35) rồi Run.

**Cách 2 – dòng lệnh (Windows):**

```bat
gradlew.bat assembleDebug
adb install -r app\build\outputs\apk\debug\app-debug.apk
adb shell am start -n vn.edu.vhu.ltdd.a12sqlite/.MainActivity
```

APK đã build sẵn: [`docs/apk/A12_231A290104_debug.apk`](docs/apk/A12_231A290104_debug.apk).

**Xem CSDL / logcat trên thiết bị thật hoặc máy ảo debug:**

```bat
:: logcat của app
adb logcat -d -v time | findstr A12_231A290104

:: kéo tệp .db về máy để mở bằng sqlite3 / DB Browser for SQLite
adb exec-out run-as vn.edu.vhu.ltdd.a12sqlite cat databases/quanlysv.db > quanlysv.db
sqlite3 -header -column quanlysv.db "SELECT * FROM sinh_vien;"

:: hoặc truy vấn ngay trên thiết bị
adb shell "run-as vn.edu.vhu.ltdd.a12sqlite sqlite3 -header -column databases/quanlysv.db 'SELECT * FROM sinh_vien WHERE diem >= 8;'"

:: buộc dừng hẳn app (kịch bản 3)
adb shell am force-stop vn.edu.vhu.ltdd.a12sqlite
```

Hai tệp `.db` thật kéo từ thiết bị có sẵn trong [`docs/db/`](docs/db): `quanlysv_final_8sv.db` (bản cài sạch, 8 SV) và `quanlysv_upgrade_4sv.db` (sau khi nâng cấp v1 → v2, 4 SV).

---

## 6. Kết quả kiểm thử 8 kịch bản

Tất cả chạy trên AVD Pixel 6 API 35, bản cài sạch; ảnh gốc trong [`docs/screenshots/`](docs/screenshots), chi tiết + hình trong báo cáo (Bảng 6.1, Hình 1–17).

| # | Kịch bản | Kết quả mong đợi | Kết quả thực tế |
| --- | --- | --- | --- |
| 1 | Mở app lần đầu | 3 SV mẫu, thống kê đúng | ✅ 3 SV (Nguyễn Văn A 8.5, Trần Thị B 7.0, Lê Văn C 9.2) · TB 8.23 · ô Lớp “CNTT K22” · logcat `DbHelper.onCreate` (PID 9192) |
| 2 | Thêm SV hợp lệ: 2310000001 – Phạm Minh Anh – HTTT K22 – 8.0 – minhanh@vhu.edu.vn | Dòng mới + Toast id + thống kê cập nhật | ✅ Toast “Đã thêm, id = 4” · 4 SV · TB 8.18 · đạt 4 · cao nhất 9.2 · lớp mặc định NC1 đổi thành HTTT K22 |
| 3 | Tắt hẳn app rồi mở lại | SV vừa thêm vẫn còn | ✅ `am force-stop` → về launcher → mở lại: vẫn 4 SV; logcat PID 9414 **không** có `DbHelper.onCreate` |
| 4 | Thêm trùng MSSV 2310000001 | Báo lỗi tại ô MSSV, không thêm dòng | ✅ `insert()` trả **−1**; lỗi đỏ “MSSV này đã tồn tại trong CSDL” + Toast; vẫn 4 SV; form giữ nguyên; logcat 2 dòng `W` |
| 5 | Nhập điểm 15 | Báo lỗi 0…10 | ✅ “Điểm phải từ 0 đến 10”, không ghi CSDL |
| 6 | Nhập điểm “abc” | Báo lỗi không phải số, không crash | ✅ “Điểm phải là số” (`NumberFormatException` được bắt), app chạy bình thường |
| 7 | Xem bảng `sinh_vien` trong CSDL | Thấy đúng các dòng, id tăng dần | ✅ (kiểm chứng bằng `sqlite3` trên đúng tệp `.db`, xem ghi chú bên dưới) 8 dòng id 1→8; `.schema` 7 cột + bảng `lop`; `PRAGMA user_version = 2`; `PRAGMA integrity_check = ok` |
| 8 | Thêm 5 SV, kiểm tra thống kê | Tổng và TB tính đúng | ✅ 8 SV: TB 7.28 · đạt 7 (≥ 5) · cao nhất 9.5; Toast cuối “Đã thêm, id = 8”; SQL: `8 / 7.28 / 7 / 9.5` |

**Tự chấm theo 8 tiêu chí của hướng dẫn: 10/10** (bảng chi tiết ở mục 8.3 của báo cáo).

---

## 7. Câu hỏi phân tích (tóm tắt — chi tiết ở mục 6.4 báo cáo)

1. **Kịch bản 4: vì sao `insert()` trả về −1? Ràng buộc nào đang bảo vệ?**
   Cột `ma_sv` có ràng buộc **`UNIQUE`** nên SQLite từ chối dòng trùng MSSV `2310000001`: `SQLiteConstraintException: UNIQUE constraint failed: sinh_vien.ma_sv (code 2067 SQLITE_CONSTRAINT_UNIQUE)`. `SQLiteDatabase.insert()` bắt ngoại lệ này, ghi log `E/SQLiteDatabase: Error inserting …` và trả về **−1** thay vì ném lên; app kiểm tra `id == -1` để báo lỗi tại ô MSSV. Lần thêm thất bại không ghi dòng và cũng không tiêu tốn id AUTOINCREMENT (SV kế tiếp nhận đúng id = 5).
2. **Thêm cột `email` vào `CREATE TABLE` rồi chạy lại mà không tăng `DB_VERSION`?**
   Tệp đã có `user_version = 1` bằng `DB_VERSION = 1` nên `SQLiteOpenHelper` **bỏ qua cả `onCreate` lẫn `onUpgrade`**; bảng trên đĩa vẫn 5 cột. Khi `SinhVienDao.layTatCa()` chạy câu `SELECT … sv.email …`, SQLite báo **`no such column: sv.email (code 1 SQLITE_ERROR)`** → `SQLiteException` không được bắt → `FATAL EXCEPTION: main` (PID 5972, minh chứng: `docs/logcat_A12_nangcap_02_v15b_crash.txt`, Hình 20). Cách đúng: tăng `DB_VERSION` lên 2 và dùng `ALTER TABLE … ADD COLUMN email TEXT` trong `onUpgrade` (giữ dữ liệu cũ).
3. **`SELECT * FROM sinh_vien WHERE diem >= 8`** (trên tệp thật, 8 sinh viên — [`docs/sql/03_select_diem_ge_8.txt`](docs/sql/03_select_diem_ge_8.txt)):

   | id | ma_sv | ho_ten | lop | diem | email | lop_id |
   | --- | --- | --- | --- | --- | --- | --- |
   | 1 | 2201234567 | Nguyễn Văn A | CNTT K22 | 8.5 | nguyenvana@vhu.edu.vn | 1 |
   | 3 | 2201234569 | Lê Văn C | CNTT K22 | 9.2 | levanc@vhu.edu.vn | 1 |
   | 4 | 2310000001 | Phạm Minh Anh | HTTT K22 | 8.0 | minhanh@vhu.edu.vn | 2 |
   | 6 | 2310000003 | Đặng Quốc Bảo | ATTT K22 | 9.5 | qbao@vhu.edu.vn | 4 |

   **4 dòng** — `>=` lấy cả điểm đúng bằng 8.0 (Phạm Minh Anh); không có `ORDER BY` nên SQLite trả theo rowid tăng dần.

---

## 8. Kịch bản nâng cấp CSDL v1 → v1.5b (lỗi) → v2

Thí nghiệm thật cho câu hỏi 2 và NC4: cài đè liên tiếp **không gỡ app**, không xóa dữ liệu (báo cáo: Bảng 6.3, Hình 18–23).

| Bước | Việc làm | Kết quả thật |
| --- | --- | --- |
| 1 | Cài `A12_v1` (`DB_VERSION = 1`), mở app | `onCreate`: bảng 5 cột + 3 SV mẫu (PID 2649) |
| 2 | Thêm Phạm Minh Anh trên bản v1 | Thành công, **id = 4** (dữ liệu phải còn sau nâng cấp) |
| 3 | Cài đè `A12_v15b` (code đọc `sv.email`, `sv.lop_id` nhưng **quên tăng `DB_VERSION`**) | **Crash:** `SQLiteException: no such column: sv.email` → `FATAL EXCEPTION: main` (PID 5972), stack `SinhVienDao.layTatCa:119 ← MainActivity.napDanhSach:84 ← MainActivity.onCreate:76` |
| 4 | Cài đè `A12_v2_final` (`DB_VERSION = 2`), mở app | `onUpgrade(1 → 2)` chạy; app mở bình thường, **vẫn đủ 4 SV cũ** (cả Phạm Minh Anh), TB 8.18, đạt 4, cao nhất 9.2 |
| 5 | Đọc logcat v2 | `DbHelper.onUpgrade: 1 → 2` → `ALTER TABLE sinh_vien ADD COLUMN email TEXT` → tạo bảng `lop` + thêm cột `lop_id` → gắn lớp cho dữ liệu cũ (PID 6119) |
| 6 | `sqlite3` trên tệp sau nâng cấp | `user_version = 2`; 4 dòng cũ còn nguyên (id 1–4), `email = NULL`, `lop_id = 1, 1, 1, 2`; bảng `lop` có 4 lớp |

---

## 9. Sản phẩm nộp

| # | Sản phẩm | Vị trí |
| --- | --- | --- |
| 1 | Mã nguồn Android Studio đầy đủ | thư mục gốc repo này (5 commit: mã nguồn → minh chứng → báo cáo & video → bản HTML tự chứa → rà soát, hoàn thiện) |
| 2 | Báo cáo Word + PDF (bản PDF 52 trang, 27 hình, 55 bảng) | [`docs/BaoCao_LabA12_TranPhuocVinh_231A290104.docx`](docs/BaoCao_LabA12_TranPhuocVinh_231A290104.docx) · [`.pdf`](docs/BaoCao_LabA12_TranPhuocVinh_231A290104.pdf) · bản HTML tự chứa [`docs/report.html`](docs/report.html) |
| 3 | Video demo **1 phút 31 giây (91 s ≤ 2 phút)**, có cảnh tắt hẳn app (force-stop) rồi mở lại dữ liệu vẫn còn (khoảng 0:13–0:20) | [`docs/A12_231A290104_demo.mp4`](docs/A12_231A290104_demo.mp4) |
| 4 | APK bản cuối (v2) | [`docs/apk/A12_231A290104_debug.apk`](docs/apk/A12_231A290104_debug.apk) |
| 5 | Ảnh minh chứng (28 PNG) | [`docs/screenshots/`](docs/screenshots) |
| 6 | Kết quả SQL thô (01–08) | [`docs/sql/`](docs/sql) |
| 7 | Logcat app (38 dòng) + 3 logcat nâng cấp | [`docs/logcat_A12_231A290104.txt`](docs/logcat_A12_231A290104.txt) · [`01_v1`](docs/logcat_A12_nangcap_01_v1.txt) · [`02_v15b_crash`](docs/logcat_A12_nangcap_02_v15b_crash.txt) · [`03_v2_onupgrade`](docs/logcat_A12_nangcap_03_v2_onupgrade.txt) |
| 8 | Hai tệp CSDL thật | [`docs/db/`](docs/db) |

Báo cáo gồm: Phần 1–5 (cơ sở lý thuyết, phân tích đề, `DbHelper`, DAO, giao diện), Phần 6 (kịch bản kiểm thử, kiểm chứng CSDL, 3 câu hỏi phân tích), Phần 7 (4 bài nâng cao NC1–NC4), Phần 8 (nộp bài, video, tự chấm), Phần 9 (ôn tập), Phụ lục A (xử lý sự cố), Phụ lục B (38 dòng logcat), Phụ lục C (danh mục minh chứng).

---

## 10. Ghi chú trung thực về minh chứng

Các điểm dưới đây cũng được nêu rõ trong báo cáo (mục 6.2 và Phụ lục C):

- **Database Inspector:** máy ảo chạy không giao diện (`-no-window`) nên không mở được cửa sổ Database Inspector. Báo cáo **không có và không giả mạo** ảnh Database Inspector; thay vào đó là kéo **đúng tệp `quanlysv.db`** từ thiết bị về và chạy **`sqlite3`** (cùng engine SQLite, cùng tệp dữ liệu). Output thô ở `docs/sql/`; các ảnh Hình 13–15, 24–27 được render lại từ chính output đó (chỉ tô màu/phóng to, không sửa nội dung).
- **Hộp thoại crash của bản v1.5b:** trên máy ảo headless hộp thoại “keeps stopping” không hiện trong ảnh chụp màn hình, nên minh chứng là **logcat thật** (PID 5972, `FATAL EXCEPTION`, stack trace — Hình 20).
- **Video:** dựng từ ảnh chụp màn hình thật + các thẻ kết quả render từ output `sqlite3`/logcat thật; **không có âm thanh**, thuyết minh bằng phụ đề tiếng Việt; mỗi thẻ ghi rõ nguồn.
- **Mã hóa tiếng Việt:** `sqlite3.exe` trên Windows chuyển output sang bảng mã console khi ghi qua pipe, làm hỏng dấu tiếng Việt trong vài tệp ban đầu. Các tệp `docs/sql/03`, `08` và logcat nâng cấp đã được tạo lại bằng output UTF-8 lấy từ `sqlite3` chạy trên máy ảo qua `adb`, và ảnh tương ứng được render lại (nội dung lệnh và kết quả không đổi).
- **Phiên bản Android:** AVD là **Pixel 6 – Android 15 (API 35)**.

---

## 11. Liên hệ

- GitHub: [tranphuocvinh205-bit](https://github.com/tranphuocvinh205-bit) · Repo: `A12_231A290104`
- Trần Phước Vinh – MSSV 231A290104 – Văn Hiến University
