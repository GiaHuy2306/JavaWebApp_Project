package com.project.validation;

import com.project.model.dto.BookingDTO;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDateTime;

public class ValidSessionTimeValidator
        implements ConstraintValidator<ValidSessionTime, BookingDTO> {

    @Override
    public boolean isValid(BookingDTO dto,
                           ConstraintValidatorContext context) {

        if (dto.getStartDate() == null ||
                dto.getEndDate() == null) {
            return true;
        }

        boolean valid = true;

        context.disableDefaultConstraintViolation();

        // start < end
        if (!dto.getStartDate().isBefore(dto.getEndDate())) {

            context.buildConstraintViolationWithTemplate(
                            "Ngày bắt đầu phải trước ngày kết thúc"
                    ).addPropertyNode("startDate")
                    .addConstraintViolation();

            valid = false;
        }

        // không cho đặt lịch quá khứ
        if (dto.getStartDate().isBefore(LocalDateTime.now())) {

            context.buildConstraintViolationWithTemplate(
                            "Không được đặt lịch trong quá khứ"
                    ).addPropertyNode("startDate")
                    .addConstraintViolation();

            valid = false;
        }

        return valid;
    }
}