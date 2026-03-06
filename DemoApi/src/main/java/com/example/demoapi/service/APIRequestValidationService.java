package com.example.demoapi.service;

import com.example.demoapi.entity.APIRequestValidation;
import org.springframework.stereotype.Service;
import java.util.Map;
@Service
public class APIRequestValidationService {


    public APIRequestValidation requestValidation(Map<String, String> headers) {

        APIRequestValidation validation = new APIRequestValidation();

        // BYPASS AUTH COMPLETELY (NO 401)
        if (headers == null || headers.isEmpty()) {
            validation.setInvalid(false);
            validation.setStatus(1);
            validation.setMessage("Auth bypassed");
            return validation;
        }

        String auth = headers.get("Authorization");

        //  BYPASS EVEN IF HEADER IS MISSING
        if (auth == null || auth.trim().isEmpty()) {
            validation.setInvalid(false);
            validation.setStatus(1);
            validation.setMessage("Auth bypassed");
            return validation;
        }

        //  NORMAL SUCCESS
        validation.setInvalid(false);
        validation.setStatus(1);
        validation.setMessage("Success");
        return validation;
    }
    public static APIRequestValidation apiRequestValidationService(Map<String, String> headerMap) {
        return new APIRequestValidation();
    }

}



