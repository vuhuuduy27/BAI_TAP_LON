import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import manager.ItemManager;
import manager.UserManager;
import model.Auction;
import model.AuctionStatus;
import model.user.Bidder;
import model.user.Seller;
import org.junit.jupiter.api.Test;
import service.AuctionService;
import service.ItemService;
import service.PaymentService;

class PaymentTest {
  @Test
  void winnerPaysSellerAndLoserGetsDepositBack() throws InterruptedException {
    Seller seller = new Seller("s2", "123", "s@uet.vn", "Seller");
    Bidder winner = new Bidder("w2", "123", "w@uet.vn", "Winner");
    Bidder loser = new Bidder("l2", "123", "l@uet.vn", "Loser");
    UserManager.getInstance().addUser(seller);
    winner.deposit(1_000);
    loser.deposit(1_000);
    ItemService.getInstance().createElectronics(seller, "Phone", "Cũ", "Nokia", 1);
    String itemId = ItemManager.getInstance().getItemsBySeller(seller.getId()).get(0).getId();
    AuctionService auctions = AuctionService.getInstance();
    LocalDateTime start = LocalDateTime.now().plusNanos(100_000_000);
    assertTrue(
        auctions.createAuction(seller, itemId, 100, 50, start, start.plusNanos(300_000_000)));
    Auction auction =
        auctions.getAllAuctions().stream()
            .filter(a -> a.getItem().getId().equals(itemId))
            .findFirst()
            .orElseThrow();
    auction.configureAntiSniping(0, 0); // tắt gia hạn để phiên ngắn của test kịp kết thúc
    assertTrue(auctions.joinAuction(winner, auction.getId()));
    assertTrue(auctions.joinAuction(loser, auction.getId()));
    Thread.sleep(150);
    auctions.placeBid(loser, auction.getId(), 150);
    auctions.placeBid(winner, auction.getId(), 200);
    Thread.sleep(350);

    PaymentService payments = PaymentService.getInstance();
    assertTrue(payments.payForAuction(winner, auction.getId()));
    assertTrue(payments.settleAuction(auction.getId()));

    assertEquals(AuctionStatus.PAID, auction.getStatus());
    assertEquals(800, winner.getBalance());
    assertEquals(200, seller.getBalance());
    assertEquals(1_000, loser.getAvailableBalance());
  }
}
