package br.com.cepapp.cep;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/cep") public class CepController { private final CepService service; public CepController(CepService service){this.service=service;} @GetMapping("/{cep}") CepService.Result lookup(@PathVariable String cep){return service.lookup(cep);} }
