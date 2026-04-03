package com.pranav.coupon_service.repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pranav.coupon_service.entity.Coupon;

public interface CouponRepository extends JpaRepository<Coupon, Long> {

	Optional<Coupon> findByCode(String code);

	List<Coupon> findByCategoryIdInAndActiveTrueAndExpiryDateGreaterThanEqual(Collection<Long> categoryIds,
			LocalDate date);
}