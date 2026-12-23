package com.budgetwise.finance;
import com.fasterxml.jackson.databind.*;
import org.slf4j.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.math.*;
import java.net.URI;
import java.net.http.*;
import java.time.*;
@Service
public class ExchangeRateService {
 private static final Logger log=LoggerFactory.getLogger(ExchangeRateService.class);
 private final HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build();
 private final ObjectMapper mapper;
 private final URI endpoint;
 private JsonNode rates; private Instant updated; private Instant expires=Instant.EPOCH; private Instant retryAfter=Instant.EPOCH;
 public ExchangeRateService(ObjectMapper mapper,@Value("${app.exchange.endpoint:https://open.er-api.com/v6/latest/PHP}") String endpoint){
  this.mapper=mapper;this.endpoint=URI.create(endpoint);
 }
 public synchronized FinanceDtos.Quote quote(String code,BigDecimal amount){
  if(code==null||!code.matches("[A-Z]{3}")||amount==null||amount.signum()<=0||amount.scale()>2||amount.precision()-amount.scale()>12)throw new FinanceException(HttpStatus.BAD_REQUEST,"Enter a valid currency and positive amount.");
  if("PHP".equals(code))throw new FinanceException(HttpStatus.BAD_REQUEST,"Choose a foreign currency.");
  Instant now=Instant.now();
  if(rates==null||!now.isBefore(expires)){
   if(now.isBefore(retryAfter))throw unavailable();
   try{
    HttpRequest request=HttpRequest.newBuilder(endpoint).timeout(Duration.ofSeconds(7)).GET().build();
    HttpResponse<String> response=http.send(request,HttpResponse.BodyHandlers.ofString());
    if(response.statusCode()!=200)throw new IllegalStateException("HTTP "+response.statusCode());
    JsonNode body=mapper.readTree(response.body());
    if(!"success".equals(body.path("result").asText())||!"PHP".equals(body.path("base_code").asText())||!body.path("rates").isObject()||!body.path("time_last_update_unix").isIntegralNumber())throw new IllegalStateException("Invalid rate response");
    Instant last=Instant.ofEpochSecond(body.path("time_last_update_unix").asLong());
    if(last.isAfter(now.plusSeconds(300))||last.isBefore(now.minus(Duration.ofDays(3))))throw new IllegalStateException("Invalid or stale update date");
    rates=body.path("rates");updated=last;expires=now.plus(Duration.ofHours(1));
   }catch(InterruptedException e){Thread.currentThread().interrupt();retryAfter=now.plusSeconds(30);log.warn("Exchange rate request interrupted");throw unavailable();}
   catch(Exception e){retryAfter=now.plusSeconds(60);log.warn("ExchangeRate-API request failed ({})",e.getClass().getSimpleName());throw unavailable();}
  }
  JsonNode entry=rates.path(code);if(!entry.isNumber()||entry.decimalValue().signum()<=0)throw new FinanceException(HttpStatus.BAD_REQUEST,"Unsupported foreign currency.");
  BigDecimal rate=BigDecimal.ONE.divide(entry.decimalValue(),10,RoundingMode.HALF_UP);
  BigDecimal peso=amount.multiply(rate).setScale(2,RoundingMode.HALF_UP);
  if(peso.signum()<=0||peso.precision()-peso.scale()>12||rate.signum()<=0||rate.precision()-rate.scale()>10)throw new FinanceException(HttpStatus.BAD_REQUEST,"Converted amount is outside the supported range.");
  return new FinanceDtos.Quote(code,amount,rate,peso,updated);
 }
 private FinanceException unavailable(){return new FinanceException(HttpStatus.SERVICE_UNAVAILABLE,"Exchange rates are temporarily unavailable. No converted expense was saved. Please try again later.");}
}
