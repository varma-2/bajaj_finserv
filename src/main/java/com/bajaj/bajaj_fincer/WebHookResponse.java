package com.bajaj.bajaj_fincer;

import com.fasterxml.jackson.annotation.JsonProperty;

public class WebHookResponse {

  @JsonProperty("webhookUrl")
  private String webhookUrl;

  @JsonProperty("accessToken")
  private String accessToken;

  public String getWebhookUrl() {
    return webhookUrl;
  }

  public void setWebhookUrl(String webhookUrl) {
    this.webhookUrl = webhookUrl;
  }

  public String getAccessToken() {
    return accessToken;
  }

  public void setAccessToken(String accessToken) {
    this.accessToken = accessToken;
  }
}
