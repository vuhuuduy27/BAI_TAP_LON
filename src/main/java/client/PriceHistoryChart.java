package client;

import common.Protocol.AuctionDto;
import common.Protocol.BidDto;
import java.util.List;
import javafx.scene.Node;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Tooltip;

/** Quản lý dữ liệu và giao diện biểu đồ miền lịch sử giá trong màn hình phòng đấu giá. */
public class PriceHistoryChart {
    private static final String SOLID_DOT_STYLE =
            "-fx-background-color: #2f7bd8; -fx-background-insets: 0; -fx-background-radius: 5px; -fx-padding: 5px;";

    private static final String BLUE_AREA_CSS =
            ".chart-plot-background { -fx-background-color: rgb(255, 255, 255); } "
                    + ".chart-alternative-row-fill { -fx-fill: transparent; -fx-stroke: transparent; } "
                    + ".chart-horizontal-grid-lines { -fx-stroke: rgb(203, 213, 225); -fx-stroke-width: 1px; -fx-stroke-dash-array: null; } "
                    + ".chart-vertical-grid-lines { -fx-stroke: rgb(241, 245, 249); -fx-stroke-width: 1px; -fx-stroke-dash-array: null; } "
                    + ".chart-series-area-line { -fx-stroke: rgb(47, 123, 216); -fx-stroke-width: 2px; } "
                    + ".chart-series-area-fill { -fx-fill: linear-gradient(to bottom, rgba(47, 123, 216, 0.32), rgba(47, 123, 216, 0.03)); } "
                    + ".axis { -fx-tick-label-fill: rgb(51, 65, 85); -fx-font-size: 11px; } "
                    + ".axis-label { -fx-text-fill: rgb(15, 23, 42); -fx-font-weight: bold; } "
                    + ".axis-tick-mark { -fx-stroke: rgb(148, 163, 184); }";

    private final AreaChart<String, Number> chart;

    public PriceHistoryChart(AreaChart<String, Number> chart) {
        this.chart = chart;
        if (this.chart != null) {
            this.chart.getStylesheets().add("data:text/css," + BLUE_AREA_CSS.replace(" ", "%20"));
        }
    }

    public void update(AuctionDto a) {
        if (chart == null) {
            return;
        }
        chart.getData().clear();
        if (a == null) {
            return;
        }

        XYChart.Series<String, Number> series = new XYChart.Series<>();

        // Mốc đầu tiên: Giá khởi điểm
        XYChart.Data<String, Number> startPoint =
                new XYChart.Data<>("Khởi điểm", a.startingPrice());
        series.getData().add(startPoint);

        // Các mốc tiếp theo: Từng lượt đặt giá theo thứ tự thời gian
        List<BidDto> bids = a.bids() == null ? List.of() : a.bids();
        for (int i = 0; i < bids.size(); i++) {
            BidDto b = bids.get(i);
            series.getData().add(new XYChart.Data<>("#" + (i + 1), b.amount()));
        }

        chart.getData().add(series);
        chart.applyCss();
        chart.layout();

        // Tô đặc dấu chấm và gắn Tooltip chi tiết cho từng điểm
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