package br.com.smartsaldo.controller;

import br.com.smartsaldo.dto.RelatorioDtos.TotalPorDiaResponse;
import br.com.smartsaldo.dto.RelatorioDtos.TotalPorNomeResponse;
import br.com.smartsaldo.dto.RelatorioDtos.TotalPorSemanaResponse;
import br.com.smartsaldo.service.RelatorioService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/relatorios")
public class RelatorioController {

    private final RelatorioService service;

    public RelatorioController(RelatorioService service) {
        this.service = service;
    }

    @GetMapping("/gastos-por-categoria")
    public List<TotalPorNomeResponse> gastosPorCategoria(@RequestParam Integer mes, @RequestParam Integer ano) {
        return service.gastosPorCategoria(mes, ano);
    }

    @GetMapping("/gastos-por-forma-pagamento")
    public List<TotalPorNomeResponse> gastosPorFormaPagamento(@RequestParam Integer mes, @RequestParam Integer ano) {
        return service.gastosPorFormaPagamento(mes, ano);
    }

    @GetMapping("/gastos-por-dia")
    public List<TotalPorDiaResponse> gastosPorDia(@RequestParam Integer mes, @RequestParam Integer ano) {
        return service.gastosPorDia(mes, ano);
    }

    @GetMapping("/gastos-por-semana")
    public List<TotalPorSemanaResponse> gastosPorSemana(@RequestParam Integer mes, @RequestParam Integer ano) {
        return service.gastosPorSemana(mes, ano);
    }
}
