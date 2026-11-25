package com.example.vehicleregulationproject.customer;

import com.example.vehicleregulationproject.shared.Coordinates;

/**
 * v2 shape of a customer update: same fields as v2 responses
 * ("fullName" instead of "name", flat latitude/longitude instead of a nested "coordinates").
 * It is translated to the version-independent UpdateCustomerRequest, so v1 and v2
 * share one service and one set of business rules.
 */
public record UpdateCustomerRequestV2(
        String fullName,
        String phone,
        String address,
        Double latitude,
        Double longitude
) {
    public UpdateCustomerRequest toUpdateRequest() {
        return new UpdateCustomerRequest(fullName, phone, address, new Coordinates(latitude, longitude));
    }
}
