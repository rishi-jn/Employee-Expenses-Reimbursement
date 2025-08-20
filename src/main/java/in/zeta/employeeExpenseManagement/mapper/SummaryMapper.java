package in.zeta.employeeExpenseManagement.mapper;

import in.zeta.employeeExpenseManagement.dto.MonthlyTotalDTO;
import in.zeta.employeeExpenseManagement.dto.TypeBreakdownDTO;
import in.zeta.employeeExpenseManagement.projection.MonthlyTotalView;
import in.zeta.employeeExpenseManagement.projection.TypeBreakdownView;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SummaryMapper {

    public List<MonthlyTotalDTO> toMonthlyTotals(List<MonthlyTotalView> views) {
        return views.stream()
                .map(v -> new MonthlyTotalDTO(v.getMonth(), v.getTotal()))
                .toList();
    }

    public List<TypeBreakdownDTO> toTypeBreakdown(List<TypeBreakdownView> views) {
        return views.stream()
                .map(v -> new TypeBreakdownDTO(v.getType(), v.getTotal(), v.getCnt()))
                .toList();
    }
}
