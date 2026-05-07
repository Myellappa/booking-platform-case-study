package com.bookingplatform.offer;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OfferService {

    private final List<OfferStrategy> offerStrategies;

    public OfferService(List<OfferStrategy> offerStrategies) {
        this.offerStrategies = offerStrategies;
    }

    public OfferResult applyOffers(OfferContext context) {
        List<AppliedOffer> appliedOffers = offerStrategies.stream()
                .map(strategy -> new AppliedOffer(strategy.name(), strategy.calculateDiscount(context)))
                .filter(offer -> offer.discount().compareTo(BigDecimal.ZERO) > 0)
                .toList();
        BigDecimal totalDiscount = appliedOffers.stream()
                .map(AppliedOffer::discount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new OfferResult(totalDiscount, appliedOffers);
    }

    public record OfferResult(BigDecimal totalDiscount, List<AppliedOffer> appliedOffers) {
    }

    public record AppliedOffer(String name, BigDecimal discount) {
    }
}
