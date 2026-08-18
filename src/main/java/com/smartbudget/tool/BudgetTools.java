package com.smartbudget.tool;

import com.smartbudget.dto.BudgetRequest;
import com.smartbudget.dto.BudgetStatusResponse;
import com.smartbudget.model.Budget;
import com.smartbudget.model.Category;
import com.smartbudget.service.BudgetService;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Locale;

@Component
public class BudgetTools {

    private final BudgetService service;

    public BudgetTools(
            BudgetService service
    ) {
        this.service = service;
    }

    @Tool(
        description =
            "Define ou atualiza um limite mensal de orçamento " +
            "para uma categoria financeira."
    )
    public String definirOrcamento(

            @ToolParam(
                description =
                    "Categoria financeira"
            )
            String category,

            @ToolParam(
                description =
                    "Valor limite positivo do orçamento"
            )
            BigDecimal limitAmount,

            @ToolParam(
                description =
                    "Mes numerico entre 1 e 12"
            )
            Integer month,

            @ToolParam(
                description =
                    "Ano com quatro digitos"
            )
            Integer year
    ) {

        Category parsedCategory =
                parseCategory(category);

        Budget budget =
                service.save(
                        new BudgetRequest(
                                parsedCategory,
                                limitAmount,
                                month,
                                year
                        )
                );

        return "Orcamento definido. ID=" +
                budget.getId() +
                ", categoria=" +
                budget.getCategory() +
                ", limite=" +
                budget.getLimitAmount() +
                ", mes=" +
                budget.getMonth() +
                ", ano=" +
                budget.getYear();
    }

    @Tool(
        description =
            "Consulta o limite, gasto e valor restante " +
            "de um orçamento mensal."
    )
    public BudgetStatusResponse consultarOrcamento(

            @ToolParam(
                description =
                    "Categoria financeira"
            )
            String category,

            @ToolParam(
                description =
                    "Mes numerico entre 1 e 12"
            )
            Integer month,

            @ToolParam(
                description =
                    "Ano com quatro digitos"
            )
            Integer year
    ) {

        return service.getStatus(
                parseCategory(category),
                month,
                year
        );
    }

    private Category parseCategory(
            String value
    ) {

        if (value == null) {
            return Category.OUTROS;
        }

        String normalized =
                value
                    .trim()
                    .toUpperCase(Locale.ROOT);

        try {
            return Category.valueOf(normalized);
        }
        catch (IllegalArgumentException exception) {
            return Category.OUTROS;
        }
    }
}