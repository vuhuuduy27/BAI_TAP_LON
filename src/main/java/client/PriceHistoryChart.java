package client;

import common.Protocol.AuctionDto;
import common.Protocol.BidDto;
import java.util.List;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/** Cửa sổ biểu đồ miền thống kê biến động giá theo từng lượt đặt. */
public class PriceHistoryChart {
    private static final String SOLID_DOT_STYLE =
            "-fx-background-color: #16a34a; -fx-background-insets: 0; -fx-background-radius: 5px; -fx-padding: 5px;";

    private Stage stage;
    private AreaChart<String, Number> chart;
    private AuctionDto currentAuction;

    /** Cập nhật dữ liệu phiên đang chọn; tự làm mới nếu cửa sổ biểu đồ đang mở. */
    public void setAuction(AuctionDto a) {
        this.currentAuction = a;
        if (stage != null && stage.isShowing()) {
            if (a == null) {
                stage.close();
            } else {
                render(a);
            }
        }
    }

    /** Mở cửa sổ biểu đồ khi bấm nút. */
    public void show() {
        if (currentAuction == null) {
            return;
        }
        if (stage == null) {
            CategoryAxis xAxis = new CategoryAxis();
            xAxis.setLabel("Lượt đặt giá");

            NumberAxis yAxis = new NumberAxis();
            yAxis.setLabel("Giá");
            yAxis.setForceZeroInRange(false);

            chart = new AreaChart<>(xAxis, yAxis);
            chart.setAnimated(false);
            chart.setLegendVisible(false);

            StackPane root = new StackPane(chart);
            root.setPadding(new Insets(12));

            Scene scene = new Scene(root, 680, 420);
            // Tạo hiệu ứng bóng màu chuyển sắc (gradient) mờ dần xuống đáy biểu đồ
            String areaCss =
                    ".chart-series-area-line { -fx-stroke: rgb(22, 163, 74); -fx-stroke-width: 2px; } "
                            + ".chart-series-area-fill { -fx-fill: linear-gradient(to bottom, rgba(22, 163, 74, 0.35), rgba(22, 163, 74, 0.03)); }";
            scene.getStylesheets().add("data:text/css," + areaCss.replace(" ", "%20"));

            stage = new Stage();
            stage.setScene(scene);
        }

        render(currentAuction);
        stage.show();
        stage.toFront();
    }

    private void render(AuctionDto a) {
        stage.setTitle("Biểu đồ lịch sử giá - " + a.itemName());
        chart.setTitle(a.itemName() + " (" + a.status() + ")");
        chart.getData().clear();

        XYChart.Series<String, Number> series = new XYChart.Series<>();

        // Mốc đầu tiên: Giá khởi điểm
        XYChart.Data<String, Number> startPoint =
                new XYChart.Data<>("Khởi điểm", a.startingPrice());
        series.getData().add(startPoint);

        // Các mốc tiếp theo: Từng lượt đặt giá theo thứ tự thời gian
        List<BidDto> bids = a.bids() == null ? List.of() : a.bids();
        for (int i = 0; i < bids.size(); i++) {
            BidDto b = bids.get(i);
            String label = "#" + (i + 1) + " (" + b.time() + ")";
            series.getData().add(new XYChart.Data<>(label, b.amount()));
        }

        chart.getData().add(series);

        // Tô đặc dấu chấm và gắn Tooltip cho từng điểm
        stylePoint(
                startPoint,
                "Giá khởi điểm: " + a.startingPrice() + "\nBắt đầu: " + a.start());

        for (int i = 0; i < bids.size(); i++) {
            BidDto b = bids.get(i);
            XYChart.Data<String, Number> point = series.getData().get(i + 1);
            stylePoint(
                    point,
                    "Lượt #" + (i + 1) + " - " + b.bidder()
                            + "\nGiá đặt: " + b.amount()
                            + "\nThời gian: " + b.time());
        }
    }

    private void stylePoint(XYChart.Data<String, Number> data, String tooltipText) {
        Node node = data.getNode();
        if (node != null) {
            node.setStyle(SOLID_DOT_STYLE);
            Tooltip.install(node, new Tooltip(tooltipText));
        }
    }
}