package com.client.api.dolar;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cotizaciones")
public class  DolarController {

    private final DolarClient dolarClient;

    public DolarController(DolarClient dolarClient) {
        this.dolarClient = dolarClient;
    }

    @Operation(summary = "Obtener cotizacion del dolar MEP")
    @GetMapping("/dolar-mep")
    public Dolar getDolarMep() {
        return dolarClient.getDolarMep();
    }
}
