package com.smartbudget.tool;

import com.smartbudget.dto.TransactionRequest;
import com.smartbudget.model.Category;
import com.smartbudget.model.TransactionType;
import com.smartbudget.service.TransactionService;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Locale;

@Component
public class TransactionTools {

    private final TransactionService transactionService;

    public TransactionTools(
            TransactionService transactionService
    ) {
        this.transactionService = transactionService;
    }

    @Tool(
        description =
            "Registra uma despesa financeira real na aplicacao."
    )
    public String registrarDespesa(
            @ToolParam(description = "Descricao da despesa.")
            String description,

            @ToolParam(description = "Valor positivo da despesa.")
            BigDecimal amount,

            @ToolParam(description = "Categoria da despesa.")
            String category
    ) {
        Category parsedCategory =
                parseCategory(category);

        TransactionRequest request =
                new TransactionRequest(
                        description,
                        amount,
                        TransactionType.EXPENSE,
                        parsedCategory
                );

        transactionService.createIdempotent(request);

        return String.format(
                Locale.forLanguageTag("pt-BR"),
                "Despesa de R$ %.2f em %s registrada com sucesso na categoria %s.",
                amount,
                description,
                parsedCategory
        );
    }

    @Tool(
        description =
            "Registra uma receita financeira real na aplicacao."
    )
    public String registrarReceita(
            @ToolParam(description = "Descricao da receita.")
            String description,

            @ToolParam(description = "Valor positivo da receita.")
            BigDecimal amount,

            @ToolParam(description = "Categoria da receita.")
            String category
    ) {
        Category parsedCategory =
                parseCategory(category);

        TransactionRequest request =
                new TransactionRequest(
                        description,
                        amount,
                        TransactionType.INCOME,
                        parsedCategory
                );

        transactionService.createIdempotent(request);

        return String.format(
                Locale.forLanguageTag("pt-BR"),
                "Receita de R$ %.2f em %s registrada com sucesso na categoria %s.",
                amount,
                description,
                parsedCategory
        );
    }

    @Tool(
        description =
            "Consulta o saldo financeiro real da aplicacao."
    )
    public String consultarSaldo() {
        BigDecimal balance =
                transactionService.calculateBalance();

        return String.format(
                Locale.forLanguageTag("pt-BR"),
                "Saldo atual: R$ %.2f",
                balance
        );
    }

    private Category parseCategory(
            String category
    ) {
        if (
            category == null ||
            category.isBlank()
        ) {
            return Category.OUTROS;
        }

        try {
            return Category.valueOf(
                    category
                        .trim()
                        .toUpperCase(Locale.ROOT)
            );
        }
        catch (IllegalArgumentException exception) {
            return Category.OUTROS;
        }
    }
}