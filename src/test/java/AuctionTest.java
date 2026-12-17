import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import exception.AuctionClosedException;
import exception.InvalidBidException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.Auction;
import model.AuctionStatus;
import model.Bid;
import model.item.Electronics;
import model.user.Bidder;
import org.junit.jupiter.api.Test;

class AuctionTest {
  private final Bidder bidder = new Bidder("an", "123", "an@uet.vn", "An");

  private Auction running(long durationMillis) throws InterruptedException {
    LocalDateTime start = LocalDateTime.now().plusNanos(100_000_000);
    Auction auction =
        new Auction(
            new Electronics("s", "Laptop", "Mới", "Dell", 12),
            100,
            10,
            start,
            start.plusNanos(durationMillis * 1_000_000));
    assertTrue(auction.addParticipant(bidder));
    Thread.sleep(150);
    return auction;
  }

  private Bid bid(Auction auction, long amount) {
    return new Bid(auction.getId(), bidder.getId(), amount);
  }

  @Test
  void higherBidUpdatesPriceAndLeader() throws InterruptedException {
    Auction auction = running(5_000);
    auction.addBid(bid(auction, 150));
    assertEquals(150, auction.getCurrentPrice());
    assertEquals(bidder.getId(), auction.getLeadingBidderId());
  }

  @Test
  void lowOrEqualBidIsRejected() throws InterruptedException {
    Auction auction = running(5_000);
    assertThrows(InvalidBidException.class, () -> auction.addBid(bid(auction, 100)));
    assertThrows(InvalidBidException.class, () -> auction.addBid(bid(auction, 50)));
  }

  @Test
  void bidAfterEndIsRejected() throws InterruptedException {
    Auction auction = running(200);
    Thread.sleep(200);
    assertThrows(AuctionClosedException.class, () -> auction.addBid(bid(auction, 150)));
    assertEquals(AuctionStatus.FINISHED, auction.getStatus());
  }

  @Test
  void concurrentBidsNeverLoseOrRollBack() throws InterruptedException {
    Auction auction = running(10_000);
    List<Thread> threads = new ArrayList<>();
    for (int i = 1; i <= 200; i++) {
      long amount = 100 + i;
      threads.add(
          new Thread(
              () -> {
                try {
                  auction.addBid(bid(auction, amount));
                } catch (InvalidBidException expected) {
                  // giá đến sau nhưng thấp hơn thì bị từ chối là đúng
                }
              }));
    }
    threads.forEach(Thread::start);
    for (Thread thread : threads) {
      thread.join();
    }
    assertEquals(300, auction.getCurrentPrice());
    List<Bid> bids = auction.getBids();
    for (int i = 1; i < bids.size(); i++) {
      assertTrue(bids.get(i).getAmount() > bids.get(i - 1).getAmount());
    }
  }

  @Test
  void canJoinWhileRunningButNotAfterEnd() throws InterruptedException {
    Auction auction = running(300);
    assertTrue(auction.addParticipant(new Bidder("binh", "123", "b@uet.vn", "Binh")));
    Thread.sleep(300);
    assertFalse(auction.addParticipant(new Bidder("chi", "123", "c@uet.vn", "Chi")));
  }


  @Test
  void finishAuctionChangesStatusToFinished() {
    LocalDateTime start = LocalDateTime.now().minusMinutes(10);
    LocalDateTime end = LocalDateTime.now().minusMinutes(5);

    Auction auction =
            new Auction(
                    new Electronics("s", "Laptop", "Mới", "Dell", 12),
                    100,
                    10,
                    start,
                    end);

    assertTrue(auction.finish());
    assertEquals(AuctionStatus.FINISHED, auction.getStatus());

    // Gọi kết thúc lần nữa thì không còn chuyển trạng thái mới.
    assertFalse(auction.finish());
  }

  @Test
  void bidNearEndExtendsAuction() throws InterruptedException {
    Auction auction = running(5_000);
    LocalDateTime before = auction.getEndTime();
    auction.addBid(bid(auction, 150));
    assertEquals(before.plusSeconds(60), auction.getEndTime());
  }

  @Test
  void earlyBidDoesNotExtend() throws InterruptedException {
    Auction auction = running(120_000);
    LocalDateTime before = auction.getEndTime();
    auction.addBid(bid(auction, 150));
    assertEquals(before, auction.getEndTime());
  }
}
