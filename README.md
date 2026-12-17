# AuctionUET – Hệ Thống Đấu Giá Trực Tuyến

> Bài tập lớn môn **Lập trình nâng cao** – Trường Đại học Công nghệ, ĐHQGHN (UET) – Học kỳ II, năm học 2025–2026.

![Java](https://img.shields.io/badge/Java-21-orange)
![JavaFX](https://img.shields.io/badge/JavaFX-21-blue)
![Maven](https://img.shields.io/badge/Build-Maven-red)
![JUnit](https://img.shields.io/badge/Test-JUnit%205-green)
![CI](https://img.shields.io/badge/CI-GitHub%20Actions-black)

## Mục lục

1. [Giới thiệu](#1-giới-thiệu)
2. [Công nghệ, môi trường chạy và yêu cầu cài đặt](#2-công-nghệ-sử-dụng-môi-trường-chạy-và-yêu-cầu-cài-đặt)
3. [Chức năng của hệ thống](#3-chức-năng-của-hệ-thống)
4. [Cấu hình ứng dụng](#4-cấu-hình-ứng-dụng)
5. [Tải và chạy chương trình](#5-tải-và-chạy-chương-trình)
6. [Hướng dẫn sử dụng](#6-hướng-dẫn-sử-dụng)
7. [Kiến trúc hệ thống](#7-kiến-trúc-hệ-thống)
8. [Thiết kế hướng đối tượng và Design Pattern](#8-thiết-kế-hướng-đối-tượng-và-design-pattern)
9. [Xử lý đồng thời và cập nhật realtime](#9-xử-lý-đồng-thời-và-cập-nhật-realtime)
10. [Xử lý lỗi và ngoại lệ](#10-xử-lý-lỗi-và-ngoại-lệ)
11. [Lưu trữ dữ liệu](#11-lưu-trữ-dữ-liệu)
12. [Kiểm thử, chất lượng mã và CI/CD](#12-kiểm-thử-chất-lượng-mã-và-cicd)
13. [Build và chạy từ mã nguồn](#13-build-và-chạy-từ-mã-nguồn)
14. [Cấu trúc thư mục](#14-cấu-trúc-thư-mục)
15. [Đối chiếu với yêu cầu đề bài](#15-đối-chiếu-với-yêu-cầu-đề-bài)
16. [Hạn chế và hướng phát triển](#16-hạn-chế-và-hướng-phát-triển)
17. [Thành viên nhóm](#17-thành-viên-nhóm)

---

## 1. Giới Thiệu

**AuctionUET** là hệ thống đấu giá trực tuyến theo kiến trúc **Client – Server**, cho phép nhiều người dùng cùng tham gia cạnh tranh giá để mua một sản phẩm trong một khoảng thời gian xác định. Người bán đưa sản phẩm lên hệ thống, người mua đặt giá theo thời gian thực và giá bán cuối cùng được xác định thông qua quá trình đấu giá.

Dự án được xây dựng bằng **Java 21**, giao diện **JavaFX + FXML**, giao tiếp qua **Java Socket (TCP)** với dữ liệu **JSON**, nhằm vận dụng các kiến thức của môn học: lập trình hướng đối tượng, Design Pattern, lập trình đa luồng, lập trình mạng, kiểm thử và tích hợp liên tục.

### Điểm nổi bật

- Ba vai trò người dùng: **Bidder** (người đấu giá), **Seller** (người bán), **Admin** (quản trị viên), phân quyền ngay tại Server.
- Ba loại sản phẩm: **Electronics**, **Art**, **Vehicle**, tạo bằng **Factory Method**.
- Vòng đời phiên đấu giá đầy đủ: `OPEN → RUNNING → FINISHED → PAID / CANCELED`, **tự động đóng phiên** khi hết giờ.
- Có **cơ chế đặt cọc và ví tiền**: Bidder nạp tiền, đặt cọc để tham gia phiên, thanh toán khi thắng; Seller nhận tiền và rút về.
- **Xử lý đấu giá đồng thời an toàn**: kiểm tra và cập nhật giá nằm trong cùng một vùng khóa, không xảy ra lost update, giá bị rollback hay hai người cùng thắng.
- **Cập nhật realtime** bằng Socket theo mô hình server đẩy sự kiện, client không polling.
- **Anti-sniping**: bid trong những giây cuối sẽ tự động gia hạn phiên.
- **Biểu đồ lịch sử giá** và **bộ đếm ngược** ngay trong phòng đấu giá.
- Mật khẩu được băm (SHA-256), dữ liệu lưu bền vững bằng Serialization, có Unit Test và CI/CD bằng GitHub Actions.

---

## 2. Công Nghệ Sử Dụng, Môi Trường Chạy Và Yêu Cầu Cài Đặt

### Công nghệ sử dụng

| Nhóm | Công nghệ |
|---|---|
| Ngôn ngữ lập trình | Java 21 |
| Giao diện | JavaFX 21, FXML, CSS |
| Build tool | Maven |
| Giao tiếp mạng | Java Socket TCP |
| Xử lý dữ liệu | JSON, Gson |
| Kiến trúc | Client - Server |
| Kiểm thử | JUnit 5 |
| Đóng gói ứng dụng | jpackage |
| Quản lý phiên bản | Git, GitHub |

### Môi trường chạy

- Hệ điều hành: Windows 10/11 64-bit.
- Ứng dụng Client và Server được đóng gói riêng biệt.
- Mỗi gói phát hành đã tích hợp Java Runtime đi kèm.
- Giao tiếp giữa Client và Server thông qua giao thức TCP.
- Cổng kết nối mặc định: `5050`.
- Client cần có môi trường desktop để hiển thị giao diện JavaFX.

### Yêu cầu cài đặt

Đối với người sử dụng bản phát hành:

- Không cần cài đặt Java hoặc JDK.
- Không cần cài đặt Maven.
- Không cần cài đặt IntelliJ IDEA.
- Chỉ cần tải file ZIP tương ứng, giải nén và chạy file `.exe`.

Đối với người muốn chạy hoặc phát triển từ mã nguồn:

- Cài đặt JDK tương thích với cấu hình dự án.
- Sử dụng Maven Wrapper (`mvnw.cmd`) có sẵn trong project để build.
- Có thể sử dụng IntelliJ IDEA để mở và phát triển dự án.

---

## 3. Chức Năng Của Hệ Thống

### 3.1. Chức năng theo vai trò

| Chức năng | Bidder | Seller | Admin |
|---|:---:|:---:|:---:|
| Đăng ký, đăng nhập, đăng xuất | ✔ | ✔ | ✔ (đăng nhập) |
| Xem danh sách phiên đấu giá và chi tiết phiên | ✔ | ✔ | ✔ |
| Nạp tiền vào ví | ✔ | | |
| Tham gia phiên (đặt cọc) / rời phiên | ✔ | | |
| Đặt giá | ✔ | | |
| Thanh toán khi thắng phiên | ✔ | | |
| Thêm / sửa / xóa sản phẩm | | ✔ | |
| Tạo phiên đấu giá cho sản phẩm của mình | | ✔ | |
| Rút tiền | | ✔ | |
| Hủy phiên | | ✔ (phiên của mình, khi còn `OPEN`) | ✔ (`OPEN` hoặc `RUNNING`) |
| Xem danh sách người dùng, khóa / mở khóa tài khoản | | | ✔ |

Giao diện tự ẩn/hiện các tab và nút theo vai trò, đồng thời Server **kiểm tra quyền lại ở mọi yêu cầu**, nên không thể vượt quyền bằng cách giả mạo Client.

### 3.2. Quản lý người dùng

- Đăng ký tài khoản với vai trò **Bidder** hoặc **Seller**; đăng nhập bằng tên đăng nhập và mật khẩu.
- Mật khẩu không lưu dạng văn bản thuần mà được băm bằng SHA-256.
- Tài khoản Admin mặc định được Server tạo tự động ở lần chạy đầu tiên (xem [mục 6](#6-hướng-dẫn-sử-dụng)).
- Admin có thể **khóa / mở khóa** tài khoản; tài khoản bị khóa không thể thực hiện bất kỳ thao tác nào.

### 3.3. Quản lý sản phẩm (Seller)

- **Thêm / sửa / xóa** sản phẩm của chính mình.
- Mỗi sản phẩm có tên, mô tả và thuộc tính riêng theo loại:

| Loại | Thuộc tính riêng |
|---|---|
| Electronics | Thương hiệu, thời hạn bảo hành |
| Art | Tác giả, năm sáng tác |
| Vehicle | Hãng, năm sản xuất, số km đã đi |

- Không thể xóa sản phẩm đang nằm trong phiên `OPEN` / `RUNNING`, hoặc phiên đã kết thúc nhưng chưa quyết toán.

### 3.4. Phiên đấu giá và đặt giá

- Seller tạo phiên với **giá khởi điểm**, **tiền đặt cọc bắt buộc**, **thời gian chờ trước khi bắt đầu** và **thời lượng** (tính theo phút). Mỗi sản phẩm chỉ có một phiên dở dang tại một thời điểm.
- Bidder phải **tham gia phiên (đặt cọc)** trước khi đặt giá. Nếu chưa từng đặt giá, Bidder có thể rời phiên và được hoàn cọc.
- Mỗi lượt đặt giá được kiểm tra: phiên phải đang `RUNNING`, người đặt phải là người đã tham gia, và **giá phải cao hơn giá hiện tại**. Nếu hợp lệ, giá hiện tại và người dẫn đầu được cập nhật ngay.
- Lịch sử đặt giá của phiên được hiển thị dạng bảng và dạng biểu đồ.

### 3.5. Vòng đời phiên đấu giá

```
OPEN ──(đến giờ bắt đầu)──► RUNNING ──(hết giờ)──► FINISHED ──(người thắng thanh toán)──► PAID
  │                            │
  └──────── hủy phiên ─────────┴──────────► CANCELED
```

| Trạng thái | Ý nghĩa |
|---|---|
| `OPEN` | Phiên vừa tạo, chưa đến giờ đấu giá |
| `RUNNING` | Đang trong thời gian đấu giá, cho phép đặt giá |
| `FINISHED` | Đã hết giờ, xác định được người thắng |
| `PAID` | Người thắng đã thanh toán, tiền được chuyển cho Seller |
| `CANCELED` | Phiên bị hủy, hoặc kết thúc mà không có lượt đặt giá nào |

- Phiên **tự động chuyển trạng thái** theo thời gian: Server có một bộ hẹn giờ chạy mỗi giây để đóng phiên đúng hạn và báo cho các Client.
- Khi phiên kết thúc mà không ai đặt giá, Server tự hoàn cọc và chuyển phiên sang `CANCELED`.
- Khi người thắng thanh toán, tiền được chuyển cho Seller và **tiền cọc của những người không thắng được hoàn lại**.
- Khi phiên bị hủy, **tiền cọc của tất cả người tham gia được hoàn lại**.

### 3.6. Chức năng nâng cao đã triển khai

| Chức năng | Mô tả |
|---|---|
| **Anti-sniping** | Nếu có bid hợp lệ trong **30 giây cuối**, phiên tự động được gia hạn thêm **60 giây** (có thể cấu hình qua `Auction.configureAntiSniping`). Bid đặt sớm không làm thay đổi giờ kết thúc. |
| **Biểu đồ lịch sử giá realtime** | Biểu đồ trong phòng đấu giá hiển thị diễn biến giá: mốc đầu là giá khởi điểm, các mốc tiếp theo là từng lượt đặt giá. Biểu đồ tự cập nhật mỗi khi có bid mới, không cần làm mới thủ công. |
| **Đếm ngược thời gian** | Mỗi phiên có bộ đếm ngược riêng, tự điều chỉnh khi phiên được gia hạn. |
| **Ví tiền, đặt cọc và thanh toán** | Nạp tiền, đặt cọc, hoàn cọc, thanh toán cho người bán, rút tiền. Việc cộng/trừ tiền được đồng bộ để không sai lệch số dư. |
| **Khóa / mở khóa tài khoản** | Admin quản lý trạng thái hoạt động của người dùng. |
| **Đóng gói ứng dụng** | Client và Server được đóng gói riêng bằng `jpackage`, đi kèm Java Runtime, chạy được mà không cần cài Java. |

---

## 4. Cấu Hình Ứng Dụng

### 4.1. Cấu hình Server

Server sử dụng cổng TCP mặc định `5050` để tiếp nhận kết nối từ các Client.

Thông tin cấu hình mặc định:

| Thành phần | Giá trị |
|---|---|
| Port | `5050` |
| Địa chỉ lắng nghe | Theo cấu hình của Server |
| File dữ liệu | `data/auction.dat` |

Khi khởi động, Server sử dụng file dữ liệu để lưu trữ và khôi phục trạng thái hệ thống.

Nếu muốn thay đổi cổng hoặc đường dẫn file dữ liệu, có thể truyền tham số khi khởi chạy Server.

### 4.2. Cấu hình Client

Client sử dụng file cấu hình:

`app/AuctionUET-Client.cfg`

Trong đó, tham số kết nối Server có dạng:

```ini
app.arguments=192.168.10.97 5050
```

Ý nghĩa:

- `192.168.10.97`: Địa chỉ IP của máy chạy Server.
- `5050`: Cổng kết nối của Server.

Khi chạy trên máy khác, cần thay địa chỉ IP trên bằng địa chỉ IP LAN thực tế của máy chạy Server.

### 4.3. Kết nối trong mạng LAN

- Máy Client và Server cần kết nối cùng một mạng LAN.
- Server phải được khởi động trước khi Client kết nối.
- Nếu Windows Firewall chặn kết nối, cần cho phép kết nối TCP qua cổng `5050` trên máy Server.

---

## 5. Tải Và Chạy Chương Trình

Project cung cấp hai gói ứng dụng độc lập trong GitHub Releases. Mỗi gói đã được đóng gói bằng `jpackage` và tích hợp Java Runtime, do đó người dùng không cần cài đặt Java trước khi sử dụng.

### 5.1. Tải ứng dụng

Truy cập mục Releases của repository:

`https://github.com/vuhuuduy27/BAI_TAP_LON/releases`

Tải hai file tương ứng:

| File | Mục đích |
|---|---|
| `AuctionUET-Server.zip` | Dành cho máy chạy Server |
| `AuctionUET-Client.zip` | Dành cho máy chạy Client |

Sau khi tải về, giải nén từng file ZIP. Không di chuyển riêng file `.exe` ra khỏi thư mục ứng dụng vì chương trình cần các thư viện và Java Runtime đi kèm.

### 5.2. Chạy trên cùng một máy

**Bước 1: Khởi động Server**

- Giải nén `AuctionUET-Server.zip`.
- Mở thư mục `AuctionUET-Server`.
- Chạy file `AuctionUET-Server.exe`.
- Cửa sổ Console xuất hiện và hiển thị thông tin hoạt động của Server.

**Bước 2: Khởi động Client**

- Giải nén `AuctionUET-Client.zip`.
- Mở thư mục `AuctionUET-Client`.
- Chạy file `AuctionUET-Client.exe`.
- Giao diện ứng dụng sẽ được mở và Client kết nối tới Server theo địa chỉ đã cấu hình.

Trong trường hợp chạy Client và Server trên cùng máy, cấu hình địa chỉ Client thành `localhost 5050` trong file `app/AuctionUET-Client.cfg`.

### 5.3. Chạy trên nhiều máy trong cùng mạng LAN

Mô hình triển khai:

- Một máy tính đóng vai trò Server.
- Các máy tính còn lại chạy Client.
- Tất cả máy tính cần kết nối cùng mạng LAN.

**Trên máy Server:**

1. Giải nén `AuctionUET-Server.zip`.
2. Chạy `AuctionUET-Server.exe`.
3. Mở CMD và nhập lệnh:

```cmd
ipconfig
```

4. Tìm địa chỉ IPv4 của card mạng đang sử dụng. Ví dụ:

```text
192.168.10.97
```

**Trên máy Client:**

1. Giải nén `AuctionUET-Client.zip`.
2. Mở file `app/AuctionUET-Client.cfg` bằng Notepad.
3. Tìm dòng cấu hình:

```ini
app.arguments=192.168.10.97 5050
```

4. Thay `192.168.10.97` bằng địa chỉ IPv4 thực tế của máy Server.
5. Lưu file cấu hình.
6. Chạy `AuctionUET-Client.exe`.

Lặp lại các bước trên đối với những máy Client khác.

**Lưu ý:**
- Luôn khởi động Server trước Client.
- Máy Server cần cho phép kết nối TCP qua cổng `5050` trong Windows Firewall.
- Nếu địa chỉ IP của máy Server thay đổi, cần cập nhật lại địa chỉ trong file cấu hình Client.
- Không đóng chương trình Server trong quá trình các Client đang sử dụng hệ thống.
- Dữ liệu hệ thống được lưu tại thư mục dữ liệu của Server. Cần giữ lại dữ liệu này khi tiếp tục sử dụng ứng dụng.

---

## 6. Hướng Dẫn Sử Dụng

### 6.1. Tài khoản mặc định

Ở lần chạy đầu tiên, Server tự tạo tài khoản quản trị:

| Vai trò | Tên đăng nhập | Mật khẩu |
|---|---|---|
| Admin | `admin` | `admin123` |

Bidder và Seller tự đăng ký trên màn hình **Đăng ký**.

> ⚠️ Nên đổi mật khẩu Admin mặc định nếu triển khai ngoài mục đích demo.

### 6.2. Các màn hình chính

| Màn hình | Mô tả |
|---|---|
| Đăng nhập / Đăng ký | Xác thực người dùng, chọn vai trò khi đăng ký |
| Danh sách phiên đấu giá | Xem toàn bộ phiên cùng trạng thái, giá hiện tại và thời gian |
| Chi tiết phòng đấu giá | Thông tin sản phẩm, giá hiện tại, người dẫn đầu, đếm ngược, tham gia/rời phiên, đặt giá, thanh toán, lịch sử đặt giá và biểu đồ giá |
| Quản lý sản phẩm (Seller) | Thêm, sửa, xóa sản phẩm và tạo phiên đấu giá |
| Quản trị (Admin) | Danh sách người dùng, khóa / mở khóa tài khoản |

### 6.3. Kịch bản demo gợi ý

1. Khởi động **Server**, sau đó mở **2–3 Client** (có thể trên nhiều máy, xem [mục 5.3](#53-chạy-trên-nhiều-máy-trong-cùng-mạng-lan)).
2. **Client 1**: đăng ký tài khoản **Seller** → vào tab *Quản lý sản phẩm* → thêm sản phẩm → tạo phiên đấu giá (đặt giá khởi điểm, tiền cọc, thời gian chờ và thời lượng ngắn để dễ quan sát).
3. **Client 2, 3**: đăng ký tài khoản **Bidder** → **nạp tiền** → mở phiên → **Tham gia** (đặt cọc).
4. Khi phiên chuyển sang `RUNNING`, các Bidder **đặt giá** luân phiên. Quan sát giá, người dẫn đầu, lịch sử và biểu đồ được cập nhật **đồng thời trên tất cả Client** mà không cần làm mới.
5. Đặt giá trong những giây cuối để thấy **anti-sniping** gia hạn phiên.
6. Khi hết giờ, phiên chuyển sang `FINISHED`; người thắng bấm **Thanh toán** → phiên chuyển sang `PAID`, Seller nhận tiền, người thua được hoàn cọc.
7. Đăng nhập **Admin** để xem danh sách người dùng và thử khóa/mở khóa tài khoản.

---

## 7. Kiến Trúc Hệ Thống

### 7.1. Mô hình Client – Server

```mermaid
flowchart LR
    subgraph C1["Client (JavaFX)"]
        V1["View (FXML + CSS)"] --> CT1["Controller"] --> M1["ClientModel"] --> SC1["ServerConnection"]
    end
    subgraph C2["Client khác ..."]
        SC2["ServerConnection"]
    end
    SC1 <-->|"TCP Socket - JSON, 1 dòng / thông điệp"| SRV
    SC2 <-->|"TCP Socket"| SRV
    subgraph S["Server"]
        SRV["ServerApp + ClientHandler"] --> AC["AuctionController"]
        AC --> SV["Service (Auth / Item / Auction / Payment)"]
        SV --> MG["Manager (Singleton)"]
        MG --> MD["Model (Auction, Item, User, Bid)"]
        AC --> DAO["DataStore (DAO)"]
    end
    DAO --> F[("data/auction.dat")]
```

- **Chỉ Server** truy cập dữ liệu; Client chỉ gửi yêu cầu và nhận kết quả qua mạng.
- Mỗi Client được Server phục vụ bởi một luồng riêng (virtual thread), nên Server xử lý **nhiều Client đồng thời**.
- Mỗi Client có một luồng đọc nền để nhận phản hồi và sự kiện do Server đẩy xuống; giao diện luôn được cập nhật trên luồng JavaFX (`Platform.runLater`).

### 7.2. Giao thức giao tiếp

Mỗi thông điệp là **một dòng JSON** (xem `common.Protocol`).

| Loại | Cấu trúc | Ghi chú |
|---|---|---|
| Yêu cầu (Client → Server) | `Request(id, action, params)` | `id` dùng để ghép với phản hồi tương ứng |
| Phản hồi (Server → Client) | `Message(id, ok, error, event, data)` | `ok = false` kèm thông báo lỗi nếu thất bại |
| Sự kiện (Server → Client) | `Message` có `event != null` (ví dụ `CHANGED`) | Server tự đẩy khi dữ liệu thay đổi |

Các hành động được hỗ trợ: `register`, `login`, `logout`, `listAuctions`, `listItems`, `createItem`, `updateItem`, `deleteItem`, `createAuction`, `topUp`, `withdraw`, `join`, `leave`, `bid`, `pay`, `cancel`, `listUsers`, `setActive`, ...

Dữ liệu trả về dùng các DTO (`UserDto`, `ItemDto`, `AuctionDto`, `BidDto`) nên Client không nhận trực tiếp đối tượng nghiệp vụ của Server.

### 7.3. Mô hình MVC

| Phía | Model | View | Controller |
|---|---|---|---|
| **Client** | `ClientModel` (trạng thái người dùng, dữ liệu phiên, gửi yêu cầu) | Các file FXML trong `resources/view` và `Style.css` | `LoginController`, `RegisterController`, `MainController`, `AuctionListController`, `AuctionRoomController`, `ProductController`, `AdminController` |
| **Server** | `model.*` (Auction, Item, User, Bid) cùng `service` và `manager` | Dữ liệu JSON trả về Client | `AuctionController` (điều phối các hành động) |

Tầng truy cập dữ liệu (DAO) của Server là `dao.DataStore`. Luồng xử lý một yêu cầu phía Server: `ClientHandler → AuctionController → Service → Manager / Model → DataStore`.

---

## 8. Thiết Kế Hướng Đối Tượng Và Design Pattern

### 8.1. Cây kế thừa

```mermaid
classDiagram
    class User {
        <<abstract>>
        +getRole() UserRole
    }
    User <|-- Bidder
    User <|-- Seller
    User <|-- Admin
    class Item {
        <<abstract>>
        +getInfo() String
    }
    Item <|-- Electronics
    Item <|-- Art
    Item <|-- Vehicle
    class AuctionObserver {
        <<interface>>
        +onNewBid(Auction, Bid)
    }
    AuctionObserver <|.. Bidder
    class ItemFactory {
        <<abstract>>
        +createItem() Item
    }
    ItemFactory <|-- ElectronicsFactory
    ItemFactory <|-- ArtFactory
    ItemFactory <|-- VehicleFactory
    Auction "1" o-- "1" Item
    Auction "1" *-- "*" Bid
    Auction "1" o-- "*" Bidder
```

> Nhóm có thể chèn thêm sơ đồ lớp chi tiết dạng ảnh tại đây: `docs/class-diagram.png` *(thay bằng đường dẫn thực tế của nhóm)*.

| Lớp | Vai trò |
|---|---|
| `User` (abstract) | Lớp cơ sở của người dùng: định danh, tài khoản, mật khẩu băm, trạng thái hoạt động |
| `Bidder` | Người đấu giá: số dư, tiền đặt cọc theo từng phiên, thanh toán; đồng thời là `AuctionObserver` |
| `Seller` | Người bán: số dư nhận được, rút tiền |
| `Admin` | Quản trị hệ thống |
| `Item` (abstract) | Sản phẩm đấu giá; các lớp con `Electronics`, `Art`, `Vehicle` bổ sung thuộc tính riêng |
| `Auction` | Lớp trung tâm: giá, thời gian, trạng thái, người tham gia, lịch sử bid, Observer |
| `Bid` | Một lượt đặt giá (bất biến): mã phiên, người đặt, số tiền, thời điểm |

### 8.2. Bốn nguyên tắc OOP

| Nguyên tắc | Áp dụng trong dự án |
|---|---|
| **Encapsulation** (đóng gói) | Thuộc tính `private` / `final`, truy cập qua getter; thay đổi trạng thái chỉ qua phương thức nghiệp vụ có kiểm tra (`addBid`, `cancel`, `placeDeposit`, ...). `Bid` là đối tượng bất biến; các getter trả về bản sao chỉ đọc (`List.copyOf`). |
| **Inheritance** (kế thừa) | `User → Bidder / Seller / Admin`; `Item → Electronics / Art / Vehicle`; `ItemFactory → ...Factory`. |
| **Polymorphism** (đa hình) | `Item.getInfo()` được override ở từng loại sản phẩm; `User.getRole()` trả về vai trò khác nhau; `AuctionObserver.onNewBid()` được cài đặt riêng ở từng Observer. |
| **Abstraction** (trừu tượng) | Lớp trừu tượng `User`, `Item`, `ItemFactory`; interface `AuctionObserver`; interface hàm `Command` cho các hành động của Server. |

### 8.3. Design Pattern

| Pattern | Vị trí áp dụng | Mục đích |
|---|---|---|
| **Singleton** | `UserManager`, `ItemManager`, `AuctionManager`, `AuthService`, `ItemService`, `AuctionService`, `PaymentService` (khởi tạo theo kiểu *Holder*, an toàn đa luồng) | Mỗi dịch vụ/bộ quản lý chỉ có một thể hiện dùng chung trên Server |
| **Factory Method** | `ItemFactory` cùng `ElectronicsFactory`, `ArtFactory`, `VehicleFactory` | Tạo đúng loại `Item` mà không để lớp gọi phụ thuộc vào lớp cụ thể; dễ thêm loại sản phẩm mới |
| **Observer** | `AuctionObserver` / `Auction.addObserver` (Bidder tham gia phiên được đăng ký làm Observer); Server broadcast sự kiện `CHANGED` tới các Client | Thông báo cho các bên quan tâm mỗi khi có bid mới hoặc trạng thái thay đổi |
| **Command** | Bảng `Map<String, Command>` trong `AuctionController` | Mỗi hành động của Client là một lệnh riêng, thêm hành động mới không phải sửa khối `if/else` lớn |
| **DTO** | `Protocol.UserDto`, `ItemDto`, `AuctionDto`, `BidDto` | Tách mô hình nghiệp vụ khỏi dữ liệu truyền qua mạng |

---

## 9. Xử Lý Đồng Thời Và Cập Nhật Realtime

### 9.1. Đấu giá đồng thời an toàn

Bài toán: nhiều Bidder đặt giá cùng lúc không được gây ra **lost update**, **giá bị rollback** hay **hai người cùng thắng**.

Giải pháp nhiều lớp bảo vệ:

1. **Khóa trong `Auction`**: toàn bộ chuỗi *kiểm tra trạng thái → kiểm tra người tham gia → so sánh giá → cập nhật giá và người dẫn đầu → ghi lịch sử → xét gia hạn* nằm trong **cùng một khối `synchronized`**, nên mỗi lượt đặt giá là một thao tác nguyên tử.
2. **Không gọi mã bên ngoài khi đang giữ khóa**: danh sách Observer được sao chép trong vùng khóa, việc thông báo thực hiện **sau khi nhả khóa** để tránh deadlock; một Observer lỗi không làm hỏng lượt đặt giá đã ghi nhận.
3. **Khóa tiền**: `Bidder` và `Seller` đồng bộ mọi thao tác trên số dư (`fundsLock`, `balanceLock`), tránh sai lệch khi nạp, cọc, hoàn, thanh toán diễn ra cùng lúc.
4. **Service đồng bộ**: các thao tác nhiều bước như `joinAuction`, `leaveAuction`, `cancelAuction`, thanh toán và quyết toán được đặt trong phương thức `synchronized`; thanh toán có **bù trừ** (hoàn tác khoản cộng cho Seller nếu trừ tiền Bidder thất bại).
5. **Tuần tự hóa ở Controller**: `AuctionController.handle` được đồng bộ, đảm bảo mỗi thay đổi và việc **lưu file** diễn ra tuần tự.

Tính đúng đắn được kiểm chứng bằng test `concurrentBidsNeverLoseOrRollBack` (nhiều luồng đặt giá cùng lúc).

### 9.2. Cập nhật realtime, không polling

- Mỗi Client giữ **một kết nối Socket liên tục** tới Server.
- Khi có thay đổi (bid mới, đổi trạng thái, tạo/hủy phiên, ...), Server **đẩy sự kiện** `CHANGED` đến tất cả Client đã đăng nhập thông qua hàng đợi gửi riêng của từng kết nối (luồng ghi tách biệt, thread-safe).
- Client nhận sự kiện trên luồng đọc nền rồi cập nhật giao diện bằng `Platform.runLater`, nên **danh sách phiên, giá, lịch sử và biểu đồ đổi ngay** mà không có vòng lặp hỏi định kỳ.
- Bộ hẹn giờ phía Server (mỗi giây) phát hiện phiên đổi trạng thái và phát sự kiện tương tự, nên khi hết giờ mọi Client đều thấy kết quả cùng lúc.

---

## 10. Xử Lý Lỗi Và Ngoại Lệ

Hệ thống định nghĩa các ngoại lệ riêng trong package `exception`:

| Ngoại lệ | Khi nào xảy ra |
|---|---|
| `AuctionException` | Ngoại lệ gốc của nghiệp vụ đấu giá |
| `InvalidBidException` | Đặt giá thấp hơn hoặc bằng giá hiện tại; bid không thuộc phiên; Bidder chưa tham gia phiên |
| `AuctionClosedException` | Đặt giá khi phiên chưa chạy hoặc đã đóng |
| `AuthenticationException` | Sai thông tin đăng nhập, tài khoản bị khóa |
| `DataAccessException` | Lỗi đọc/ghi file dữ liệu |

Các tình huống được xử lý:

- **Đặt giá không hợp lệ** (thấp hơn giá hiện tại, phiên đã đóng, chưa tham gia): Server từ chối và trả thông báo lỗi rõ ràng về Client.
- **Dữ liệu đầu vào sai** (giá, cọc, thời gian không hợp lệ; số tiền không phải số): bị chặn ở tầng Server và hiển thị thông báo.
- **Phân quyền**: thao tác không đúng vai trò bị từ chối.
- **Lỗi dữ liệu**: file dữ liệu hỏng hoặc không ghi được sẽ ném `DataAccessException`.
- **Lỗi kết nối**: Client hiển thị thông báo khi không kết nối được Server hoặc khi mất kết nối giữa chừng; Server dọn dẹp phiên đăng nhập khi Client thoát đột ngột.
- **Bộ hẹn giờ**: lỗi bất ngờ trong mỗi vòng quét được bắt lại để bộ hẹn giờ không bị dừng.

---

## 11. Lưu Trữ Dữ Liệu

- Dữ liệu (người dùng, sản phẩm, phiên đấu giá cùng lịch sử bid) được lưu bằng **Java Serialization** vào một file duy nhất, mặc định `data/auction.dat`.
- Dữ liệu được lưu **sau mỗi thao tác ghi** và được nạp lại khi Server khởi động, nên trạng thái hệ thống được **khôi phục sau khi khởi động lại**.
- Các thành phần chỉ có ý nghĩa lúc chạy (danh sách Observer gắn với kết nối) được đánh dấu `transient` và được khôi phục sau khi đọc file.
- Toàn bộ dữ liệu được ghi chung trong một snapshot để các tham chiếu (phiên → sản phẩm, người tham gia) không bị nhân bản.
- **Ghi an toàn**: dữ liệu được ghi ra file tạm rồi mới đổi tên thành file chính, tránh hỏng dữ liệu nếu Server tắt giữa chừng.
- Chỉ **Server** truy cập file dữ liệu thông qua lớp DAO `DataStore`.

---

## 12. Kiểm Thử, Chất Lượng Mã Và CI/CD

### 12.1. Unit Test và Integration Test (JUnit 5)

| File test | Nội dung kiểm thử |
|---|---|
| `AuctionTest` | Đặt giá cao hơn cập nhật giá và người dẫn đầu; từ chối giá thấp hơn hoặc bằng; từ chối bid sau khi phiên kết thúc; **đặt giá đồng thời không mất cập nhật, không rollback**; tham gia phiên khi đang chạy nhưng không được sau khi kết thúc; phiên chuyển sang `FINISHED`; **anti-sniping** (bid sát giờ được gia hạn, bid sớm thì không) |
| `PaymentTest` | Người thắng thanh toán cho Seller, người thua được hoàn cọc |
| `ServerIntegrationTest` | Chạy Server thật qua Socket: luồng đăng nhập – đặt giá, phân quyền, **sự kiện realtime** và **lưu/khôi phục dữ liệu** |

Chạy toàn bộ test:

```bash
./mvnw test        # Linux / macOS / Git Bash
mvnw.cmd test      # Windows CMD / PowerShell
```

### 12.2. Chất lượng mã

- **Maven** quản lý phụ thuộc và vòng đời build (kèm **Maven Wrapper**, không cần cài Maven).
- **Checkstyle** được tích hợp vào pha `verify`, kiểm tra cả mã nguồn lẫn mã test theo cấu hình `checkstyle.xml`; vi phạm sẽ làm build thất bại.
- Mã nguồn có chú thích Javadoc cho các lớp/phương thức chính, tách lớp theo trách nhiệm (model, service, manager, dao, server, client).

### 12.3. CI/CD với GitHub Actions

Workflow `.github/workflows/ci.yml` chạy mỗi khi `push` hoặc `pull_request`:

| Job | Nội dung |
|---|---|
| **CI – test** | Build và chạy `./mvnw clean verify` (biên dịch, test, Checkstyle) trên Ubuntu với **Java 21 và Java 25**; lưu báo cáo test (surefire) làm artifact |
| **CD – package** | Sau khi test xanh trên nhánh được push, build gói ứng dụng trên Windows (`mvnw.cmd package`) và đăng tải artifact |

### 12.4. Quản lý mã nguồn

Nhóm làm việc trên GitHub theo nhánh tính năng (`dev`, `dev-new`, `feature/...`, ...), commit thường xuyên và gộp nhánh vào nhánh chính sau khi kiểm tra.

---

## 13. Build Và Chạy Từ Mã Nguồn

### 13.1. Yêu cầu

- JDK 21 trở lên.
- Không cần cài Maven (đã có Maven Wrapper `mvnw` / `mvnw.cmd`).

### 13.2. Clone và build

```bash
git clone https://github.com/vuhuuduy27/BAI_TAP_LON.git
cd BAI_TAP_LON
./mvnw clean verify      # Windows: mvnw.cmd clean verify
```

> Nếu tên repository hoặc đường dẫn khác, thay bằng đường dẫn thực tế của nhóm.

### 13.3. Chạy nhanh bằng `run.sh` (Linux / macOS / Git Bash)

```bash
./run.sh                 # build, chạy Server và 1 Client
./run.sh server          # chỉ chạy Server
./run.sh client [host]   # chỉ chạy Client, mặc định host = localhost
./run.sh test            # chạy test
```

### 13.4. Chạy thủ công

Sau khi build (`./mvnw -DskipTests package`):

```bash
# Server (Windows dùng dấu ; thay cho dấu : trong classpath)
java -cp "target/classes:target/lib/*" server.ServerMain

# Client: tham số tùy chọn là địa chỉ Server và cổng
java -cp "target/classes:target/lib/*" client.ClientMain localhost 5050
```

Phần `package/` của repository chứa gói Server dựng sẵn (JAR kèm thư viện) và các bản đóng gói `AuctionUET-Server`, `AuctionUET-Client` bằng `jpackage`.

---

## 14. Cấu Trúc Thư Mục

```text
AuctionUET-BTL
├── .github/workflows/ci.yml     # CI/CD (GitHub Actions)
├── checkstyle.xml               # Quy tắc coding convention
├── pom.xml                      # Cấu hình Maven
├── mvnw, mvnw.cmd, .mvn/        # Maven Wrapper
├── run.sh                       # Script build + chạy nhanh
├── package/                     # Gói Server/Client đã đóng gói
├── data/                        # File dữ liệu của Server (auction.dat)
└── src
    ├── main
    │   ├── java
    │   │   ├── client/          # JavaFX: Controller, ClientModel, ServerConnection, biểu đồ, đếm ngược
    │   │   ├── server/          # ServerMain, ServerApp, ClientHandler, AuctionController
    │   │   ├── common/          # Protocol (thông điệp + DTO) dùng chung Client/Server
    │   │   ├── model/           # Auction, Bid, AuctionStatus, AuctionObserver, UserRole
    │   │   │   ├── user/        # User, Bidder, Seller, Admin
    │   │   │   └── item/        # Item, Electronics, Art, Vehicle
    │   │   ├── factory/         # ItemFactory và các Factory cụ thể
    │   │   ├── manager/         # UserManager, ItemManager, AuctionManager (Singleton)
    │   │   ├── service/         # AuthService, ItemService, AuctionService, PaymentService
    │   │   ├── dao/             # DataStore (lưu/đọc dữ liệu)
    │   │   ├── exception/       # Các ngoại lệ tùy chỉnh
    │   │   └── util/            # PasswordHasher
    │   └── resources
    │       ├── view/            # Các màn hình FXML
    │       ├── css/             # Style.css
    │       └── images/          # Biểu tượng ứng dụng
    └── test/java                # AuctionTest, PaymentTest, ServerIntegrationTest
```

---

## 15. Đối Chiếu Với Yêu Cầu Đề Bài

| Yêu cầu | Trạng thái | Triển khai |
|---|:---:|---|
| Quản lý người dùng (Bidder / Seller / Admin) | ✅ | `AuthService`, `UserManager`, tab Quản trị |
| Quản lý sản phẩm (thêm / sửa / xóa) | ✅ | `ItemService`, màn hình Quản lý sản phẩm |
| Tham gia đấu giá, kiểm tra giá hợp lệ, cập nhật người dẫn đầu | ✅ | `Auction.addBid`, `AuctionService.placeBid` |
| Tự động đóng phiên, xác định người thắng | ✅ | Bộ hẹn giờ Server + `Auction.refreshStatus` |
| Trạng thái `OPEN → RUNNING → FINISHED → PAID / CANCELED` | ✅ | `AuctionStatus` |
| Xử lý lỗi và ngoại lệ | ✅ | Package `exception`, thông báo lỗi tại Client |
| Giao diện JavaFX (danh sách, chi tiết, đấu giá trực tiếp, quản lý sản phẩm) | ✅ | FXML + Controller |
| Thiết kế OOP (Entity/Item/User, kế thừa, đa hình, trừu tượng, đóng gói) | ✅ | Mục 8 |
| Design Pattern (Singleton, Factory Method, Observer) | ✅ | Mục 8.3 |
| Kiến trúc Client – Server, Socket + JSON | ✅ | Mục 7 |
| MVC (JavaFX + FXML phía Client, Controller → Model → DAO phía Server) | ✅ | Mục 7.3 |
| Chỉ Server truy cập dữ liệu | ✅ | `DataStore` |
| Đấu giá đồng thời (không lost update / rollback / hai người thắng) | ✅ | Mục 9.1 và test đồng thời |
| Realtime update, không polling | ✅ | Mục 9.2 |
| Maven, Checkstyle, JUnit | ✅ | `pom.xml`, `checkstyle.xml`, `src/test` |
| CI/CD GitHub Actions + test tự động | ✅ | `ci.yml` |
| Serialization lưu trữ dữ liệu | ✅ | Mục 11 |
| **Nâng cao:** Anti-sniping | ✅ | `Auction.addBid`, `AuctionTest` |
| **Nâng cao:** Biểu đồ lịch sử giá realtime | ✅ | `PriceHistoryChart` |
| **Nâng cao (tự sáng tạo):** ví tiền, đặt cọc, thanh toán, đếm ngược, khóa tài khoản, đóng gói `jpackage` | ✅ | Mục 3.6 |
| **Nâng cao:** Auto-Bidding | ⏳ | Chưa triển khai (xem mục 16) |

---

## 16. Hạn Chế Và Hướng Phát Triển

**Hạn chế hiện tại**

- Dữ liệu lưu bằng Serialization trong một file; chưa dùng cơ sở dữ liệu quan hệ nên chưa phù hợp với quy mô lớn.
- Giao tiếp qua TCP thuần, chưa mã hóa đường truyền (TLS).
- Biểu đồ giá hiển thị theo thứ tự các lượt đặt giá (mốc đầu là giá khởi điểm), chưa vẽ theo trục thời gian thực.
- Khi có thay đổi, Server báo "có cập nhật" và Client tự tải lại dữ liệu mới nhất thay vì nhận từng bid riêng lẻ.

**Hướng phát triển**

- **Auto-Bidding**: đặt `maxBid` và bước giá, hệ thống tự trả giá thay người dùng, xử lý nhiều auto-bid cùng lúc theo thứ tự đăng ký.
- Chuyển lưu trữ sang cơ sở dữ liệu (SQLite / MySQL / PostgreSQL) thông qua DAO.
- Mã hóa kênh truyền bằng TLS, băm mật khẩu có salt bằng thuật toán chuyên dụng (BCrypt / Argon2).
- Đẩy dữ liệu bid theo từng sự kiện chi tiết, vẽ biểu đồ theo trục thời gian.
- Bổ sung đo độ bao phủ mã (JaCoCo) và thêm test cho tầng giao diện/mạng.
- Thêm tìm kiếm, lọc theo loại sản phẩm và thông báo cho người dùng khi bị vượt giá.

---

**Giảng viên hướng dẫn:** 
`Thầy: Nguyễn Vũ Bình Dương và Thầy Phạm Bảo Phúc`

### Tài liệu và demo
- 📦 Bản phát hành: `https://github.com/vuhuuduy27/BAI_TAP_LON/releases`

---

<p align="center"><i>AuctionUET – Bài tập lớn Lập trình nâng cao, Trường Đại học Công nghệ – ĐHQGHN</i></p>