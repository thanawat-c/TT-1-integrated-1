package int221.integratedBackend.dtos.response;

import lombok.Data;

@Data
public class SellerProfileResponse extends BuyerProfileResponse {
    private String bankAccount;
    private String bankName;
}
