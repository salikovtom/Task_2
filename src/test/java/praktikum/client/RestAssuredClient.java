package praktikum.client;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;

import static io.restassured.http.ContentType.JSON;

public class RestAssuredClient {

    protected static final String BASE_URI = "https://stellarburgers.education-services.ru";
    protected static final String BASE_PATH = "/api";

    protected RequestSpecification spec() {
        return new RequestSpecBuilder()
                .setBaseUri(BASE_URI)
                .setBasePath(BASE_PATH)
                .setContentType(JSON)
                .setAccept(JSON)
                .addFilter(new AllureRestAssured())
                .build();
    }
}
