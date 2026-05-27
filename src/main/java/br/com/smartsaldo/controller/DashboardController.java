package br.com.smartsaldo.controller;

import br.com.smartsaldo.dto.OrganizacaoMensalDtos.OrganizacaoMensalResponse;
import br.com.smartsaldo.service.RelatorioService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    private final RelatorioService relatorioService;

    public DashboardController(RelatorioService relatorioService) {
        this.relatorioService = relatorioService;
    }

    @GetMapping("/resumo-mensal")
    public OrganizacaoMensalResponse resumoMensal(@RequestParam Integer mes, @RequestParam Integer ano) {
        return relatorioService.resumoMensal(mes, ano);
    }
}
