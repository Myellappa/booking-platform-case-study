package com.bookingplatform.offer;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OfferServiceTest {

    @Test
    void appliesThirdTicketAndAfternoonDiscounts() {
        OfferService service = new OfferService(List.of(
                new ThirdTicketDiscountStrategy(),
                new AfternoonShowDiscountStrategy()
        ));

        OfferService.OfferResult result = service.applyOffers(new OfferContext(
                List.of(new BigDecimal("250.00"), new BigDecimal("250.00"), new BigDecimal("250.00")),
                LocalTime.of(14, 30)
        ));

        assertThat(result.totalDiscount()).isEqualByComparingTo("275.00");
        assertThat(result.appliedOffers()).hasSize(2);
    }
}
