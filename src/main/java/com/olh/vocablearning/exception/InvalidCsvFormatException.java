package com.olh.vocablearning.exception;

import com.olh.vocablearning.exception.base.BadRequestException;

public class InvalidCsvFormatException extends BadRequestException {
    public InvalidCsvFormatException(String message) {
        super(message);
    }
} 