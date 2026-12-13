# AuctionUET – Hệ thống đấu giá trực tuyến

## Yêu cầu
JDK 21 hoặc 25, Maven 3.9+, có mạng ở lần build đầu (tải JavaFX, Gson, JUnit).

## Cách chạy
```bash
./run.sh                 # server + 1 client
./run.sh server          # chỉ server (cổng 5050)
./run.sh client [host]   # mở thêm client
./run.sh test            # unit test
```
Tài khoản Admin mặc định: `admin` / `admin123`. Dữ liệu nằm ở `data/auction.dat` (xóa để làm lại).

## Kịch bản demo (chạy 1 server, 3 client)
1. Đăng ký một Seller và hai Bidder.
2. Seller: thêm sản phẩm, chọn nó, mở phiên (bắt đầu sau 1 phút, kéo dài 3 phút).
3. Hai Bidder: nạp tiền, chọn phiên, bấm **Tham gia** trước khi phiên kết thúc.
4. Khi phiên RUNNING: hai bên đặt giá, màn hình bên kia tự cập nhật.
5. Hết giờ: phiên tự FINISHED, người thắng bấm **Thanh toán** → PAID.

## Kiến trúc
```
client: FXML (View) ─ *Controller ─ ClientModel ─ ServerConnection
                                                     │ socket, JSON từng dòng
server: ClientHandler ─ AuctionController ─ Service ─ Model/Manager
                                  └─ DataStore (DAO, file Serialization)
```

## Design pattern
| Pattern | Vị trí |
|---|---|
| Singleton | `manager/*Manager`, `service/*Service` |
| Factory Method | `factory/*Factory` |
| Observer | `AuctionObserver`/`Bidder`; `ServerApp.broadcast` đẩy sự kiện; `ObservableList` ở client |
| Command | bảng `commands` trong `AuctionController` |

## Quy tắc nghiệp vụ
- Đặt cọc để tham gia khi phiên OPEN hoặc RUNNING; chỉ rời được khi còn OPEN.
- Trạng thái: OPEN → RUNNING → FINISHED → PAID / CANCELED.
- Không ai đặt giá: tự CANCELED, hoàn cọc.
- Người thắng không trả tiền: Admin hủy phiên, cọc bị tịch thu, người khác được hoàn.

## Giới hạn
- Chưa làm Auto-bid, Anti-sniping, biểu đồ giá (chức năng nâng cao).
- "Database" là một file Serialization; đổi cấu trúc lớp thì phải xóa file cũ.
- Mật khẩu băm SHA-256 không salt, kết nối không mã hóa: chỉ phù hợp bài tập.
