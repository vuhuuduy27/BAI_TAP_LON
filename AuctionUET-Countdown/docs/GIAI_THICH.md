# Đọc trước khi vấn đáp

## Một lượt đặt giá đi qua đâu?
1. `AuctionRoomController.bid()` gọi `ClientModel.send("bid", ...)`.
2. `ServerConnection.send` ghi một dòng JSON có `id` vào socket.
3. `ClientHandler.process` đọc dòng đó, gọi `AuctionController.handle`.
4. Lệnh `bid` kiểm tra vai trò, gọi `AuctionService.placeBid` → `Auction.addBid`.
5. Hợp lệ thì `DataStore.save()`, rồi `ServerApp.broadcast()` gửi `CHANGED`.
6. Mỗi client nhận `CHANGED`, gọi `ClientModel.refresh()`, bảng tự cập nhật.

## Câu hỏi hay gặp
**Làm sao tránh lost update?** `handle` và `addBid` đều `synchronized`: việc so sánh giá và ghi giá
không bị luồng khác chen vào. Thử bỏ `synchronized` và chạy `concurrentBidsNeverLoseOrRollBack`
nhiều lần để tự quan sát (không phải lần nào cũng lỗi).

**Sao không phải polling?** Client không hỏi định kỳ; server chủ động đẩy `CHANGED` khi có thay đổi.
Timer mỗi giây ở server chỉ để đóng phiên đúng giờ.

**Sao có hàng đợi `outbox`?** Để một client mạng chậm không chặn việc gửi cho client khác.

**Sao gọi Observer ngoài khối `synchronized` trong `addBid`?** Tránh giữ khóa khi chạy code bên ngoài.

**Sao lưu cả Snapshot một lần?** Serialization giữ nguyên tham chiếu chung: `Bidder` trong phiên và
trong danh sách user vẫn là một đối tượng sau khi nạp lại.

**Đánh đổi của thiết kế này?** Một khóa chung và tải lại toàn bộ dữ liệu sau mỗi thay đổi: đơn giản,
đúng, nhưng chậm nếu có rất nhiều người dùng.

## Nên tự thử
- Thêm một loại `Item` mới (cần sửa: lớp mới, factory, `ItemService`, `AuctionController`, ComboBox).
- Mỗi thành viên nhận một phần (model/service, server/DAO, client, test/CI) và giải thích cho nhau.
