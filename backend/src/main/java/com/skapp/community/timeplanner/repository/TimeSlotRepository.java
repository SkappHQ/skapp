package com.skapp.community.timeplanner.repository;

import com.skapp.community.timeplanner.model.TimeRecord;
import com.skapp.community.timeplanner.model.TimeSlot;
import com.skapp.community.timeplanner.payload.request.TimeSlotFilterDto;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TimeSlotRepository {

	Page<TimeSlot> getTimeSlotsByTimePeriod(TimeSlotFilterDto timeSlotFilterDto);

	Optional<TimeSlot> findByTimeRecordAndIsActiveRightNow(TimeRecord timeRecord, boolean isActive);

}
