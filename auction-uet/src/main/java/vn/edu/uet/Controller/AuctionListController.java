package vn.edu.uet.Controller;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import vn.edu.uet.manager.AuctionManager;
import vn.edu.uet.model.Auction;
import vn.edu.uet.model.AuctionStatus;
import vn.edu.uet.model.Bid;
import vn.edu.uet.model.Item;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

public class AuctionListController {

        private static final DateTimeFormatter CLOCK_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");
        private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        private static final NumberFormat CURRENCY_FORMAT = NumberFormat.getInstance(new Locale("vi", "VN"));

        /** Đại diện cho một lựa chọn trong ComboBox. status = null nghĩa là "Tất cả". */
        private record StatusOption(AuctionStatus status, String label) {
            @Override
            public String toString() {
                return label;
            }
        }

        @FXML private TextField searchField;
        @FXML private ComboBox<StatusOption> statusCombo;
        @FXML private Button refreshButton;
        @FXML private TableView<Auction> auctionTable;
        @FXML private TableColumn<Auction, String> colName;
        @FXML private TableColumn<Auction, Number> colStartPrice;
        @FXML private TableColumn<Auction, Number> colCurrentPrice;
        @FXML private TableColumn<Auction, LocalDateTime> colStartTime;
        @FXML private TableColumn<Auction, LocalDateTime> colEndTime;
        @FXML private TableColumn<Auction, AuctionStatus> colStatus;
        @FXML private Label errorLabel;
        @FXML private Label countLabel;
        @FXML private Label lastUpdatedLabel;
        @FXML private Button detailButton;
        @FXML private Label welcomeLabel;

        private final ObservableList<Auction> auctions = FXCollections.observableArrayList();
        private FilteredList<Auction> filteredAuctions;

        @FXML
        private void initialize() {
            hideError();
            setupColumns();
            setupFilterControls();
            setupTable();
            loadAuctions();
        }

        private void setupColumns() {
            // Ánh xạ các thuộc tính vào cột
            colName.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getItem().getName()));
            colStartPrice.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getStartPrice()));
            colCurrentPrice.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getCurrentPrice()));
            colStartTime.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getStartTime()));
            colEndTime.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getEndTime()));
            colStatus.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getStatusAuction()));

            // Định dạng hiển thị tiền tệ và ngày giờ nhưng vẫn giữ kiểu gốc để sắp xếp cột chuẩn xác
            formatColumn(colStartPrice, price -> CURRENCY_FORMAT.format(price) + " đ", Pos.CENTER_RIGHT);
            formatColumn(colCurrentPrice, price -> CURRENCY_FORMAT.format(price) + " đ", Pos.CENTER_RIGHT);
            formatColumn(colStartTime, time -> time.format(DATE_TIME_FORMAT), Pos.CENTER_LEFT);
            formatColumn(colEndTime, time -> time.format(DATE_TIME_FORMAT), Pos.CENTER_LEFT);
            colCurrentPrice.setStyle("-fx-font-weight: bold;");

            // Hiển thị trạng thái dạng nhãn (badge)
            colStatus.setCellFactory(col -> new TableCell<>() {
                private final Label badge = new Label();

                @Override
                protected void updateItem(AuctionStatus status, boolean empty) {
                    super.updateItem(status, empty);
                    setText(null);
                    if (empty || status == null) {
                        setGraphic(null);
                        return;
                    }
                    badge.setText(status.name());
                    badge.getStyleClass().setAll("status-badge", "status-" + status.name().toLowerCase());
                    setGraphic(badge);
                    setAlignment(Pos.CENTER_LEFT);
                }
            });
        }

        private static <T> void formatColumn(
                TableColumn<Auction, T> column, Function<T, String> formatter, Pos alignment) {
            column.setCellFactory(c -> new TableCell<>() {
                @Override
                protected void updateItem(T item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : formatter.apply(item));
                    setAlignment(alignment);
                }
            });
        }

        private void setupFilterControls() {
            statusCombo.getItems().add(new StatusOption(null, "Tất cả trạng thái"));
            for (AuctionStatus status : AuctionStatus.values()) {
                statusCombo.getItems().add(new StatusOption(status, status.name()));
            }
            statusCombo.getSelectionModel().selectFirst();

            searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilter());
            statusCombo.valueProperty().addListener((obs, oldVal, newVal) -> applyFilter());
        }

        private void setupTable() {
            filteredAuctions = new FilteredList<>(auctions, a -> true);
            SortedList<Auction> sorted = new SortedList<>(filteredAuctions);
            sorted.comparatorProperty().bind(auctionTable.comparatorProperty());
            auctionTable.setItems(sorted);
            auctionTable.setPlaceholder(new Label("Không có phiên đấu giá nào phù hợp."));

            // Nhấp đúp chuột hoặc nhấn Enter để xem chi tiết
            auctionTable.setRowFactory(table -> {
                TableRow<Auction> row = new TableRow<>();
                row.setOnMouseClicked(event -> {
                    if (event.getClickCount() == 2 && !row.isEmpty()) {
                        openDetail(row.getItem());
                    }
                });
                return row;
            });

            auctionTable.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ENTER) {
                    openDetail(auctionTable.getSelectionModel().getSelectedItem());
                }
            });

            // Khóa nút "Xem chi tiết" khi chưa chọn dòng nào
            detailButton.disableProperty().bind(auctionTable.getSelectionModel().selectedItemProperty().isNull());
        }

        // ------------------------------------------------------------------ 2. Tìm kiếm & Lọc

        private void applyFilter() {
            String keyword = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
            StatusOption option = statusCombo.getValue();
            AuctionStatus selectedStatus = (option == null) ? null : option.status();

            filteredAuctions.setPredicate(auction -> {
                boolean matchKeyword = keyword.isEmpty()
                        || auction.getItem().getName().toLowerCase().contains(keyword)
                        || auction.getId().toLowerCase().contains(keyword);

                boolean matchStatus = (selectedStatus == null)
                        || auction.getStatusAuction() == selectedStatus;

                return matchKeyword && matchStatus;
            });
            updateCount();
        }

        private void updateCount() {
            countLabel.setText("Hiển thị " + filteredAuctions.size() + " / " + auctions.size() + " phiên");
        }

        @FXML
        private void handleResetFilter() {
            searchField.clear();
            statusCombo.getSelectionModel().selectFirst();
            hideError();
        }

        // ------------------------------------------------------------------ 3. Tải & Làm mới dữ liệu

        @FXML
        private void handleRefresh() {
            hideError();
            loadAuctions();
        }

        private void loadAuctions() {
            List<Auction> data = new ArrayList<>(AuctionManager.getInstance().getAllAuctions().values());
            showAuctions(data);
        }

        private void showAuctions(List<Auction> newAuctions) {
            Auction selected = auctionTable.getSelectionModel().getSelectedItem();
            String selectedId = (selected == null) ? null : selected.getId();

            auctions.setAll(newAuctions);

            // Giữ lại dòng đang chọn nếu nó vẫn tồn tại sau khi làm mới
            if (selectedId != null) {
                auctionTable.getItems().stream()
                        .filter(a -> a.getId().equals(selectedId))
                        .findFirst()
                        .ifPresent(a -> auctionTable.getSelectionModel().select(a));
            }
            updateCount();
            lastUpdatedLabel.setText("Cập nhật lúc " + LocalDateTime.now().format(CLOCK_FORMAT));
        }

        // ------------------------------------------------------------------ 4. Chuyển màn hình & Thông báo

        @FXML
        private void handleOpenDetail() {
            openDetail(auctionTable.getSelectionModel().getSelectedItem());
        }

        private void openDetail(Auction auction) {
            if (auction == null) {
                return;
            }
            // Tạm hiển thị để test
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Kiểm tra chọn phiên");
            alert.setHeaderText("Đã bắt được phiên đấu giá");
            alert.setContentText("Mã phiên : " + auction.getId() + "\n Sản Phẩm : " + auction.getItem().getName());
            alert.showAndWait();
        }

        private void showError(String message) {
            errorLabel.setText(message);
            errorLabel.setVisible(true);
            errorLabel.setManaged(true);
        }

        private void hideError() {
            errorLabel.setText("");
            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
        }
        // Hàm xử lý đăng xuất
        @FXML
        private void handleLogout(){
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Đăng xuất");
            alert.setHeaderText(null);
            alert.setContentText("Đã bấm nút Đăng xuất!");
            alert.showAndWait();
        }
}
