# HƯỚNG DẪN THAO TÁC CI -- ONLINE AUCTION SYSTEM

Tài liệu này hướng dẫn thành viên nhóm chạy kiểm tra, Push code và tạo
Pull Request. Thực hiện lần lượt đúng các bước dưới đây.

## A. Trước khi Push code

### Bước 1. Mở dự án

Mở thư mục dự án `AuctionUET` bằng IntelliJ IDEA.

### Bước 2. Mở Terminal

Trong IntelliJ, chọn tab **Terminal** ở cạnh dưới cửa sổ. Đảm bảo
Terminal đang ở thư mục gốc `AuctionUET` (thư mục có file `mvnw` và
`pom.xml`).

### Bước 3. Chạy kiểm tra

Nếu dùng Git Bash, chạy:

``` bash
./mvnw -B clean verify
```

Nếu dùng Windows PowerShell, chạy:

``` powershell
.\mvnw.cmd -B clean verify
```

### Bước 4. Xác nhận kết quả

-   Nếu hiện `BUILD SUCCESS`: chuyển sang phần B.
-   Nếu hiện `BUILD FAILURE`: dừng lại, chưa Push code. Gửi log lỗi cho
    người phụ trách nhóm.

## B. Commit và Push code

### Bước 5. Kiểm tra branch

Trong IntelliJ, nhìn tên branch hiện tại ở góc dưới bên phải. Đảm bảo
bạn đang làm việc trên branch cá nhân/branch tính năng đã được nhóm
thống nhất, không commit trực tiếp vào nhánh chính nếu nhóm không yêu
cầu.

### Bước 6. Commit

1.  Mở **Git → Commit** hoặc cửa sổ Commit.
2.  Chọn các file bạn muốn đưa vào commit.
3.  Nhập nội dung mô tả ngắn gọn cho commit.
4.  Nhấn **Commit**.

### Bước 7. Push

1.  Chọn **Git → Push**.
2.  Kiểm tra branch đích.
3.  Nhấn **Push** để đưa commit lên GitHub.

## C. Tạo Pull Request

### Bước 8. Mở repository

Truy cập:

https://github.com/vuhuuduy27/BAI_TAP_LON

### Bước 9. Tạo Pull Request

1.  Mở tab **Pull requests**.
2.  Nhấn **New pull request**.
3.  Chọn branch vừa Push ở phần **compare**.
4.  Chọn đúng nhánh nhận code ở phần **base** theo quy ước của nhóm.
5.  Nhấn **Create pull request**.
6.  Nhập tiêu đề và mô tả ngắn gọn.
7.  Nhấn **Create pull request** lần nữa.

## D. Kiểm tra CI

### Bước 10. Mở kết quả CI

1.  Mở Pull Request vừa tạo.
2.  Tìm phần **Checks** hoặc trạng thái kiểm tra ở cuối Pull Request.
3.  Chờ workflow **CI** chạy xong.
4.  Kiểm tra hai job:
    -   Job chạy với Java 21.
    -   Job chạy với Java 25.

### Bước 11. Xử lý kết quả

-   Nếu cả hai job đều thành công: CI đã đạt. Tiếp tục chờ review và
    thực hiện quy trình merge của nhóm.
-   Nếu có job thất bại: không merge. Mở job thất bại và gửi đường
    dẫn/log cho người phụ trách nhóm. Sau khi code được sửa, Push commit
    mới lên cùng branch; CI sẽ tự chạy lại.

## E. Tải báo cáo kiểm thử

### Bước 12. Mở Artifacts

1.  Vào repository trên GitHub.
2.  Chọn tab **Actions**.
3.  Chọn lần chạy workflow CI tương ứng với Pull Request hoặc commit của
    bạn.
4.  Kéo xuống phần **Artifacts**.
5.  Tải `test-reports-java-21` hoặc `test-reports-java-25`.
6.  Giải nén file ZIP để xem báo cáo kiểm thử.

Báo cáo được lưu tối đa 7 ngày.

## F. Quy định cần tuân thủ

1.  Luôn chạy `clean verify` trước khi Push.
2.  Không tự ý xóa hoặc sửa `mvnw`, `mvnw.cmd`, `.mvn/wrapper/`.
3.  Không tự ý sửa `.github/workflows/ci.yml`.
4.  Không merge Pull Request khi CI chưa thành công hoặc chưa được nhóm
    chấp thuận.
5.  Khi CI thất bại, gửi link lần chạy CI và log lỗi cho người phụ trách
    nhóm.

------------------------------------------------------------------------

## Thông tin CI của dự án

  Nội dung                Giá trị
  ----------------------- -------------------------------------------
  Repository              https://github.com/vuhuuduy27/BAI_TAP_LON
  Workflow                `.github/workflows/ci.yml`
  Trigger                 Push và Pull Request
  Java kiểm tra           21 và 25
  Build tool              Maven Wrapper 3.10.1
  Lệnh kiểm tra           `./mvnw -B clean verify`
  Báo cáo                 Surefire test reports
  Thời gian lưu báo cáo   7 ngày

**Lưu ý:** Quy trình trên áp dụng sau khi cấu hình CI mới được cập nhật
và xác nhận chạy thành công trên GitHub.
