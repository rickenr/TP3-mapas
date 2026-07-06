package com.client.api.dolar;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "dolar-client", url = "${dolar.api.url}")
public interface DolarClient {

    @GetMapping
    Dolar getDolarMep();
}
