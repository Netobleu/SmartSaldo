package br.com.smartsaldo.service;

import br.com.smartsaldo.dto.OrganizacaoMensalDtos.OrganizacaoMensalResponse;
import br.com.smartsaldo.dto.RelatorioDtos.TotalPorDiaResponse;
import br.com.smartsaldo.dto.RelatorioDtos.TotalPorNomeResponse;
import br.com.smartsaldo.dto.RelatorioDtos.TotalPorSemanaResponse;
import br.com.smartsaldo.repository.GastoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.WeekFields;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class RelatorioService {

    private final GastoRepository gastoRepository;
    private final OrganizacaoMensalService organizacaoMensalService;
    private final CurrentUserService currentUserService;

    public RelatorioService(
            GastoRepository gastoRepository,
            OrganizacaoMensalService organizacaoMensalService,
            CurrentUserService currentUserService
    ) {
        this.gastoRepository = gastoRepository;
        this.organizacaoMensalService = organizacaoMensalService;
        this.currentUserService = currentUserService;
    }

    public OrganizacaoMensalResponse resumoMensal(Integer mes, Integer ano) {
        return organizacaoMensalService.list(mes, ano).stream()
                .findFirst()
                .orElseThrow(() -> new br.com.smartsaldo.exception.ApiException(org.springframework.http.HttpStatus.NOT_FOUND, "Organizacao mensal nao encontrada"));
    }

    public List<TotalPorNomeResponse> gastosPorCategoria(Integer mes, Integer ano) {
        LocalDate[] periodo = periodo(mes, ano);
        return gastoRepository.sumPorCategoria(currentUserService.id(), periodo[0], periodo[1]).stream()
                .map(row -> new TotalPorNomeResponse((String) row[0], (BigDecimal) row[1]))
                .toList();
    }

    public List<TotalPorNomeResponse> gastosPorFormaPagamento(Integer mes, Integer ano) {
        LocalDate[] periodo = periodo(mes, ano);
        return gastoRepository.sumPorFormaPagamento(currentUserService.id(), periodo[0], periodo[1]).stream()
                .map(row -> new TotalPorNomeResponse((String) row[0], (BigDecimal) row[1]))
                .toList();
    }

    public List<TotalPorDiaResponse> gastosPorDia(Integer mes, Integer ano) {
        LocalDate[] periodo = periodo(mes, ano);
        return gastoRepository.sumPorDia(currentUserService.id(), periodo[0], periodo[1]).stream()
                .map(row -> new TotalPorDiaResponse((LocalDate) row[0], (BigDecimal) row[1]))
                .toList();
    }

    public List<TotalPorSemanaResponse> gastosPorSemana(Integer mes, Integer ano) {
        WeekFields weekFields = WeekFields.of(new Locale("pt", "BR"));
        Map<Integer, BigDecimal> totais = new LinkedHashMap<>();
        for (TotalPorDiaResponse dia : gastosPorDia(mes, ano)) {
            int semana = dia.data().get(weekFields.weekOfMonth());
            totais.merge(semana, dia.total(), BigDecimal::add);
        }
        return totais.entrySet().stream()
                .map(entry -> new TotalPorSemanaResponse(entry.getKey(), entry.getValue()))
                .toList();
    }

    private LocalDate[] periodo(Integer mes, Integer ano) {
        YearMonth yearMonth = YearMonth.of(ano, mes);
        return new LocalDate[]{yearMonth.atDay(1), yearMonth.atEndOfMonth()};
    }
}
