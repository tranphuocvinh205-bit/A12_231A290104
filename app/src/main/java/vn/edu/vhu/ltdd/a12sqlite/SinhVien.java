package vn.edu.vhu.ltdd.a12sqlite;

/**
 * Một dòng trong bảng sinh_vien.
 *
 * Ngoài các cột của bảng sinh_vien (id, ma_sv, ho_ten, lop, diem, email, lop_id),
 * đối tượng còn mang theo ten_lop do truy vấn JOIN với bảng lop trả về (NC3).
 */
public class SinhVien {

    private long id;            // khóa chính, do SQLite tự sinh
    private String maSv;
    private String hoTen;
    private String lop;
    private double diem;
    private String email;       // NC4: cột thêm bằng ALTER TABLE khi nâng DB_VERSION lên 2
    private long lopId;         // NC3: khóa ngoại trỏ tới lop(id), -1 nếu chưa gắn lớp
    private String tenLop;      // NC3: ten_lop lấy từ bảng lop qua JOIN

    public SinhVien(long id, String maSv, String hoTen, String lop, double diem) {
        this(id, maSv, hoTen, lop, diem, null, -1, null);
    }

    public SinhVien(long id, String maSv, String hoTen, String lop, double diem,
                    String email, long lopId, String tenLop) {
        this.id = id;
        this.maSv = maSv;
        this.hoTen = hoTen;
        this.lop = lop;
        this.diem = diem;
        this.email = email;
        this.lopId = lopId;
        this.tenLop = tenLop;
    }

    /** Dùng khi tạo mới: chưa có id vì SQLite sẽ cấp. */
    public SinhVien(String maSv, String hoTen, String lop, double diem) {
        this(-1, maSv, hoTen, lop, diem, null, -1, null);
    }

    /** Dùng khi tạo mới kèm email (NC4). */
    public SinhVien(String maSv, String hoTen, String lop, double diem, String email) {
        this(-1, maSv, hoTen, lop, diem, email, -1, null);
    }

    public long getId() { return id; }
    public String getMaSv() { return maSv; }
    public String getHoTen() { return hoTen; }
    public String getLop() { return lop; }
    public double getDiem() { return diem; }
    public String getEmail() { return email; }
    public long getLopId() { return lopId; }
    public String getTenLop() { return tenLop; }

    public void setId(long id) { this.id = id; }
    public void setLopId(long lopId) { this.lopId = lopId; }
    public void setTenLop(String tenLop) { this.tenLop = tenLop; }

    /** Tên lớp để hiển thị: ưu tiên ten_lop từ bảng lop (JOIN), nếu chưa có thì dùng cột lop. */
    public String lopHienThi() {
        return (tenLop != null && !tenLop.isEmpty()) ? tenLop : lop;
    }
}
