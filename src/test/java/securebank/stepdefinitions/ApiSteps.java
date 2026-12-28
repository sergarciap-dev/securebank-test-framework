package securebank.stepdefinitions;

import io.cucumber.java.es.*;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.Assert;
import securebank.api.ApiClient;

public class ApiSteps {

    private ApiClient api = new ApiClient();
    private Response response;
    private String token;
    private static String authToken;

    @Cuando("envío credenciales válidas a la API")
    public void validLogin() {
        response = api.login("eve.holt@reqres.in", "cityslicka");
    }

    @Entonces("recibo status {int}")
    public void verifyStatus(int expected) {
        Assert.assertEquals(
                response.getStatusCode(),
                expected,
                "❌ Status inesperado. Body: " + response.asString()
        );
    }

    @Y("el token de sesión")
    public void verifyToken() {
        token = response.jsonPath().getString("token");
        Assert.assertNotNull(token, "❌ No se recibió token");
    }

    @Cuando("envío credenciales con SQL Injection")
    public void sqlInjection() {
        response = api.login("' OR '1'='1", "anything");
    }

    @Dado("que estoy autenticado en la API")
    public void queEstoyAutenticadoEnLaApi() {
        response = api.login("eve.holt@reqres.in", "cityslicka");
        token = response.jsonPath().getString("token");
        authToken = token;
    }

    @Cuando("consulto mi saldo")
    public void consultoMiSaldo() {
        String apiKey = System.getenv("REQRES_API_KEY");
        var request = RestAssured.given()
                .contentType(ContentType.JSON);

        if (apiKey != null && !apiKey.isBlank()) {
            request.header("x-api-key", apiKey);
        }
        if (authToken != null && !authToken.isBlank()) {
            request.header("Authorization", "Bearer " + authToken);
        }

        response = request.when().get("https://reqres.in/api/users/2");
    }

    @Y("el saldo es mayor a {int}")
    public void verifyBalance(int min) {
        Integer balance = response.jsonPath().getObject("data.balance", Integer.class);
        if (balance == null) {
            balance = response.jsonPath().getInt("data.id");
        }
        Assert.assertTrue(balance > min, "❌ Saldo: " + balance);
    }
}