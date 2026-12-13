package service;

import java.util.List;
import manager.AuctionManager;
import manager.UserManager;
import model.Auction;
import model.AuctionStatus;
import model.Bid;
import model.user.Bidder;
import model.user.Seller;
import model.user.User;

public class PaymentService {
  private final AuctionManager auctionManager = AuctionManager.getInstance();
  private final UserManager userManager = UserManager.getInstance();

  /** Khởi tạo dịch vụ thanh toán; constructor private để áp dụng Singleton. */
  private PaymentService() {}

  private static class Holder {
    private static final PaymentService INSTANCE = new PaymentService();
  }

  /** Trả về thể hiện Singleton dùng chung của lớp. */
  public static PaymentService getInstance() {
    return Holder.INSTANCE;
  }

  public synchronized boolean payForAuction(Bidder bidder, String auctionId) {
    if (bidder == null || !bidder.isActive() || auctionId == null || auctionId.isBlank())
      return false;
    Auction auction = auctionManager.getAuctionById(auctionId);
    if (auction == null
        || auction.getStatus() != AuctionStatus.FINISHED
        || auction.isPaymentCompleted()
        || auction.isSettled()
        || !bidder.getId().equals(auction.getLeadingBidderId())) return false;

    Bid highestBid = auction.getHighestBid();
    if (highestBid == null || !auction.isParticipant(bidder.getId())) return false;
    User owner = userManager.getUserById(auction.getItem().getSellerId());
    if (!(owner instanceof Seller seller) || !seller.isActive()) return false;

    long price = highestBid.getAmount();
    // Credit seller first; if buyer payment fails, roll back the credit.
    if (!seller.addBalance(price)) return false;
    if (!bidder.completePayment(auctionId, price)) {
      seller.withdraw(price);
      return false;
    }
    auction.markPaymentCompleted();
    return true;
  }

  /** Chuyển tiền thắng cho Seller và hoàn/tịch thu tiền cọc theo kết quả phiên. */
  public synchronized boolean settleAuction(String auctionId) {
    if (auctionId == null || auctionId.isBlank()) return false;
    Auction auction = auctionManager.getAuctionById(auctionId);
    if (auction == null
        || (auction.getStatus() != AuctionStatus.FINISHED
            && auction.getStatus() != AuctionStatus.PAID)
        || auction.isSettled()) return false;

    List<Bidder> participants = auction.getParticipants();
    String winnerId = auction.getLeadingBidderId();

    if (winnerId == null) {
      for (Bidder bidder : participants) {
        if (bidder.getDepositByAuction(auctionId) > 0 && !bidder.refundDeposit(auctionId))
          return false;
      }
      auction.markSettled();
      return true;
    }

    Bidder winner =
        participants.stream().filter(b -> b.getId().equals(winnerId)).findFirst().orElse(null);
    if (winner == null) return false;

    if (!auction.isPaymentCompleted()) {
      if (!winner.forfeitDeposit(auctionId)) return false;
    }

    for (Bidder bidder : participants) {
      if (!bidder.getId().equals(winnerId)
          && bidder.getDepositByAuction(auctionId) > 0
          && !bidder.refundDeposit(auctionId)) return false;
    }
    auction.markSettled();
    return true;
  }
}
